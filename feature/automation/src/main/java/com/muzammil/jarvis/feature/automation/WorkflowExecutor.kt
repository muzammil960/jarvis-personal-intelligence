package com.muzammil.jarvis.feature.automation

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.muzammil.jarvis.core.database.entities.WorkflowRunEntity
import com.muzammil.jarvis.feature.devicecontrol.DeviceControlService
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Executes allowlisted workflow actions only — no arbitrary shell.
 */
@Singleton
class WorkflowExecutor @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: WorkflowRepository,
    private val deviceControl: DeviceControlService,
) {
    private val mutex = Mutex()

    suspend fun execute(workflowId: Long): WorkflowRunEntity = mutex.withLock {
        val detail = repository.getDetail(workflowId)
            ?: return WorkflowRunEntity(
                workflowId = workflowId,
                success = false,
                message = "Workflow not found.",
                finishedAt = System.currentTimeMillis(),
            )
        if (!detail.workflow.enabled) {
            return WorkflowRunEntity(
                workflowId = workflowId,
                success = false,
                message = "Workflow disabled.",
                finishedAt = System.currentTimeMillis(),
            )
        }

        val startedAt = System.currentTimeMillis()
        val runId = repository.recordRun(
            WorkflowRunEntity(workflowId = workflowId, startedAt = startedAt, message = "Running…"),
        )
        val messages = mutableListOf<String>()
        var success = true
        try {
            for (action in detail.actions.sortedBy { it.orderIndex }) {
                val type = WorkflowActionType.fromId(action.actionType)
                if (type == null) {
                    success = false
                    messages += "Unknown action: ${action.actionType}"
                    break
                }
                val payload = WorkflowJson.decode(action.payloadJson)
                val step = runAction(type, payload)
                messages += step
                if (step.startsWith("FAIL:")) {
                    success = false
                    break
                }
            }
        } catch (t: Throwable) {
            success = false
            messages += "FAIL: ${t.message ?: "execution error"}"
        }

        val finished = WorkflowRunEntity(
            id = runId,
            workflowId = workflowId,
            startedAt = startedAt,
            finishedAt = System.currentTimeMillis(),
            success = success,
            message = messages.joinToString(" | ").ifBlank { if (success) "OK" else "Failed" },
        )
        repository.updateRun(finished)
        finished
    }

    private suspend fun runAction(type: WorkflowActionType, payload: ActionPayload): String {
        return when (type) {
            WorkflowActionType.VOLUME -> {
                val percent = payload.percent ?: 50
                deviceControl.setVolumePercent(percent).fold(
                    onSuccess = { "Volume $it%" },
                    onFailure = { "FAIL: ${it.message}" },
                )
            }
            WorkflowActionType.OPEN_APP -> {
                val app = payload.app.orEmpty()
                deviceControl.openApp(app).fold(
                    onSuccess = { "Opened $it" },
                    onFailure = { "FAIL: ${it.message}" },
                )
            }
            WorkflowActionType.OPEN_URL -> {
                val url = payload.url.orEmpty()
                deviceControl.openUrl(url).fold(
                    onSuccess = { "Opened URL" },
                    onFailure = { "FAIL: ${it.message}" },
                )
            }
            WorkflowActionType.DELAY -> {
                val ms = (payload.millis ?: 1000L).coerceIn(0L, 60_000L)
                delay(ms)
                "Delayed ${ms}ms"
            }
            WorkflowActionType.SPEAK -> {
                val text = payload.text.orEmpty().ifBlank { return "FAIL: empty speak text" }
                speakBlocking(text)
                "Spoke"
            }
            WorkflowActionType.DND -> setDnd(payload.enabled == true)
            WorkflowActionType.TIMER_NOTE -> {
                val label = payload.label ?: payload.text ?: "Timer"
                val ms = (payload.millis ?: 0L).coerceIn(0L, 120_000L)
                if (ms > 0) delay(ms)
                "Timer note: $label"
            }
        }
    }

    private fun setDnd(enable: Boolean): String {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !nm.isNotificationPolicyAccessGranted) {
            return "FAIL: Notification policy access not granted"
        }
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                nm.setInterruptionFilter(
                    if (enable) NotificationManager.INTERRUPTION_FILTER_NONE
                    else NotificationManager.INTERRUPTION_FILTER_ALL,
                )
            } else {
                val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                @Suppress("DEPRECATION")
                am.ringerMode =
                    if (enable) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
            }
            if (enable) "DND on" else "DND off"
        } catch (t: Throwable) {
            "FAIL: ${t.message}"
        }
    }

    private fun speakBlocking(text: String) {
        val latch = CountDownLatch(1)
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            val tts = engine
            if (status != TextToSpeech.SUCCESS || tts == null) {
                latch.countDown()
                return@TextToSpeech
            }
            tts.language = Locale.US
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit
                override fun onDone(utteranceId: String?) {
                    latch.countDown()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    latch.countDown()
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    latch.countDown()
                }
            })
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "workflow-speak")
        }
        latch.await(8, TimeUnit.SECONDS)
        engine?.stop()
        engine?.shutdown()
    }
}
