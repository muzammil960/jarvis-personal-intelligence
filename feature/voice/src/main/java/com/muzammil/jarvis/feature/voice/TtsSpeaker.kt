package com.muzammil.jarvis.feature.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@Singleton
class TtsSpeaker @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val ready = AtomicBoolean(false)
    private var tts: TextToSpeech? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _voices = MutableStateFlow<List<String>>(emptyList())
    val voices: StateFlow<List<String>> = _voices.asStateFlow()

    @Volatile
    private var speechRate: Float = 1f

    @Volatile
    private var pitch: Float = 1f

    fun initialize(onReady: ((Boolean) -> Unit)? = null) {
        if (tts != null) {
            onReady?.invoke(ready.get())
            return
        }
        tts = TextToSpeech(context) { status ->
            val ok = status == TextToSpeech.SUCCESS
            ready.set(ok)
            if (ok) {
                tts?.language = Locale.US
                applyVoiceParams()
                refreshVoices()
            }
            onReady?.invoke(ok)
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                _isSpeaking.value = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _isSpeaking.value = false
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _isSpeaking.value = false
            }
        })
    }

    fun setSpeechRate(rate: Float) {
        speechRate = rate.coerceIn(0.5f, 2f)
        applyVoiceParams()
    }

    fun setPitch(value: Float) {
        pitch = value.coerceIn(0.5f, 2f)
        applyVoiceParams()
    }

    fun setVoiceByName(name: String): Boolean {
        val engine = tts ?: return false
        val match = engine.voices?.firstOrNull { it.name == name } ?: return false
        engine.voice = match
        return true
    }

    fun speak(text: String, flush: Boolean = true): Boolean {
        val engine = tts ?: return false
        if (!ready.get() || text.isBlank()) return false
        applyVoiceParams()
        val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        val result = engine.speak(text, mode, null, UUID.randomUUID().toString())
        return result == TextToSpeech.SUCCESS
    }

    suspend fun speakAndWait(text: String): Boolean = suspendCancellableCoroutine { cont ->
        val engine = tts
        if (engine == null || !ready.get() || text.isBlank()) {
            cont.resume(false)
            return@suspendCancellableCoroutine
        }
        val id = UUID.randomUUID().toString()
        val listener = object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                if (utteranceId == id) _isSpeaking.value = true
            }

            override fun onDone(utteranceId: String?) {
                if (utteranceId == id) {
                    _isSpeaking.value = false
                    if (cont.isActive) cont.resume(true)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId == id) {
                    _isSpeaking.value = false
                    if (cont.isActive) cont.resume(false)
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                if (utteranceId == id) {
                    _isSpeaking.value = false
                    if (cont.isActive) cont.resume(false)
                }
            }
        }
        engine.setOnUtteranceProgressListener(listener)
        applyVoiceParams()
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        if (result != TextToSpeech.SUCCESS && cont.isActive) {
            cont.resume(false)
        }
        cont.invokeOnCancellation { engine.stop() }
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready.set(false)
        _isSpeaking.value = false
    }

    private fun applyVoiceParams() {
        tts?.setSpeechRate(speechRate)
        tts?.setPitch(pitch)
    }

    private fun refreshVoices() {
        _voices.value = tts?.voices
            ?.filter { it.locale.language.startsWith("en", ignoreCase = true) }
            ?.map { it.name }
            ?.sorted()
            .orEmpty()
    }
}
