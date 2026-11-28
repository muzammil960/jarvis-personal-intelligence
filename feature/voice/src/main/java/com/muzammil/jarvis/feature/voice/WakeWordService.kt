
package com.muzammil.jarvis.feature.voice

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.muzammil.jarvis.core.common.Constants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer

/**
 * Optional continuous Vosk listening filtered for "hey jarvis".
 * OEM battery optimizations may pause mic access — documented in UI.
 */
@AndroidEntryPoint
class WakeWordService : Service() {

    @Inject lateinit var modelManager: VoskModelManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            else -> startWakeLoop()
        }
        return START_STICKY
    }

    private fun startWakeLoop() {
        ensureChannel()
        val notification = buildNotification("Listening for “hey jarvis”…")
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        job?.cancel()
        job = scope.launch {
            if (!modelManager.isModelReady()) {
                updateNotification("Vosk model missing — wake word idle")
                return@launch
            }
            val model = try {
                Model(modelManager.modelDir.absolutePath)
            } catch (_: Throwable) {
                updateNotification("Failed to load Vosk model")
                return@launch
            }
            val sampleRate = 16_000
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val bufferSize = minBuf.coerceAtLeast(sampleRate / 2)
            val recorder = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize,
            )
            val recognizer = Recognizer(model, sampleRate.toFloat())
            val buffer = ShortArray(bufferSize / 2)
            try {
                recorder.startRecording()
                while (isActive) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read <= 0) continue
                    val bytes = ByteArray(read * 2)
                    for (i in 0 until read) {
                        bytes[i * 2] = (buffer[i].toInt() and 0xFF).toByte()
                        bytes[i * 2 + 1] = ((buffer[i].toInt() shr 8) and 0xFF).toByte()
                    }
                    val text = if (recognizer.acceptWaveForm(bytes, bytes.size)) {
                        extractText(recognizer.result)
                    } else {
                        extractText(recognizer.partialResult)
                    }
                    if (text.contains(Constants.WAKE_PHRASE, ignoreCase = true)) {
                        sendBroadcast(
                            Intent(ACTION_WAKE_DETECTED).setPackage(packageName),
                        )
                        updateNotification("Wake word detected")
                        // brief cooldown via draining final result
                        extractText(recognizer.finalResult)
                    }
                }
            } catch (_: Throwable) {
                updateNotification("Wake word paused (mic error / OEM limit)")
            } finally {
                try {
                    recorder.stop()
                } catch (_: Throwable) {
                }
                recorder.release()
                recognizer.close()
                model.close()
            }
        }
    }

    private fun extractText(json: String?): String {
        if (json.isNullOrBlank()) return ""
        return try {
            val obj = JSONObject(json)
            when {
                obj.has("text") -> obj.optString("text")
                obj.has("partial") -> obj.optString("partial")
                else -> ""
            }
        } catch (_: Throwable) {
            ""
        }
    }

    private fun ensureChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            Constants.NOTIFICATION_CHANNEL_ASSISTANT,
            "Jarvis Assistant",
            NotificationManager.IMPORTANCE_LOW,
        )
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        val stopIntent = Intent(this, WakeWordService::class.java).apply { action = ACTION_STOP }
        val stopPi = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_ASSISTANT)
            .setContentTitle("J.A.R.V.I.S. Wake Word")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .addAction(0, "Stop", stopPi)
            .build()
    }

    private fun updateNotification(text: String) {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, buildNotification(text))
    }

    override fun onDestroy() {
        job?.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.muzammil.jarvis.voice.STOP_WAKE"
        const val ACTION_WAKE_DETECTED = "com.muzammil.jarvis.voice.WAKE_DETECTED"
        private const val NOTIFICATION_ID = 4201

        fun start(context: Context) {
            val intent = Intent(context, WakeWordService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.startService(
                Intent(context, WakeWordService::class.java).apply { action = ACTION_STOP },
            )
        }
    }
}
