
package com.muzammil.jarvis.feature.voice

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer

@Singleton
class VoskSpeechRecognizer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val modelManager: VoskModelManager,
) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var job: Job? = null
    private var model: Model? = null

    private val _partial = MutableStateFlow("")
    val partial: StateFlow<String> = _partial.asStateFlow()

    private val _finalResults = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val finalResults: SharedFlow<String> = _finalResults.asSharedFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _listening = MutableStateFlow(false)
    val listening: StateFlow<Boolean> = _listening.asStateFlow()

    @Synchronized
    fun ensureModelLoaded(): Boolean {
        if (model != null) return true
        if (!modelManager.isModelReady()) return false
        return try {
            model = Model(modelManager.modelDir.absolutePath)
            true
        } catch (_: Throwable) {
            model = null
            false
        }
    }

    fun startListening(timeoutMs: Long = 12_000L) {
        if (_listening.value) return
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        if (!ensureModelLoaded()) return

        job?.cancel()
        job = scope.launch {
            _listening.value = true
            _partial.value = ""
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
            val startedAt = System.currentTimeMillis()
            try {
                recorder.startRecording()
                while (isActive && _listening.value) {
                    if (System.currentTimeMillis() - startedAt > timeoutMs) break
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read <= 0) continue
                    var sum = 0.0
                    for (i in 0 until read) {
                        val s = buffer[i].toDouble()
                        sum += s * s
                    }
                    val rms = kotlin.math.sqrt(sum / read) / Short.MAX_VALUE
                    _audioLevel.value = rms.toFloat().coerceIn(0f, 1f)

                    val bytes = ByteArray(read * 2)
                    for (i in 0 until read) {
                        bytes[i * 2] = (buffer[i].toInt() and 0xFF).toByte()
                        bytes[i * 2 + 1] = ((buffer[i].toInt() shr 8) and 0xFF).toByte()
                    }
                    if (recognizer.acceptWaveForm(bytes, bytes.size)) {
                        val text = extractText(recognizer.result)
                        if (text.isNotBlank()) {
                            _finalResults.emit(text)
                            _partial.value = text
                            break
                        }
                    } else {
                        val partialText = extractText(recognizer.partialResult)
                        if (partialText.isNotBlank()) _partial.value = partialText
                    }
                }
                val finalText = extractText(recognizer.finalResult)
                if (finalText.isNotBlank()) {
                    _finalResults.emit(finalText)
                    _partial.value = finalText
                }
            } catch (_: Throwable) {
                // mic / model failures leave listening false below
            } finally {
                try {
                    recorder.stop()
                } catch (_: Throwable) {
                }
                recorder.release()
                recognizer.close()
                _listening.value = false
                _audioLevel.value = 0f
            }
        }
    }

    fun stopListening() {
        _listening.value = false
        job?.cancel()
        job = null
        _audioLevel.value = 0f
    }

    fun release() {
        stopListening()
        model?.close()
        model = null
    }

    private fun extractText(json: String?): String {
        if (json.isNullOrBlank()) return ""
        return try {
            val obj = JSONObject(json)
            when {
                obj.has("text") -> obj.optString("text").trim()
                obj.has("partial") -> obj.optString("partial").trim()
                else -> ""
            }
        } catch (_: Throwable) {
            ""
        }
    }
}
