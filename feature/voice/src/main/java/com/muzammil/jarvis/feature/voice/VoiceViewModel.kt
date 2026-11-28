package com.muzammil.jarvis.feature.voice

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.common.model.CommandEngine
import com.muzammil.jarvis.core.common.model.CommandRequest
import com.muzammil.jarvis.core.common.model.CommandResult
import com.muzammil.jarvis.core.common.model.CommandSource
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import com.muzammil.jarvis.core.preferences.UserPreferences
import com.muzammil.jarvis.feature.assistant.AssistantStateManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VoiceHistoryItem(
    val transcript: String,
    val reply: String,
    val success: Boolean,
    val atMillis: Long = System.currentTimeMillis(),
)

data class VoiceUiState(
    val partial: String = "",
    val listening: Boolean = false,
    val speaking: Boolean = false,
    val audioLevel: Float = 0f,
    val assistantState: AssistantState = AssistantState.Standby,
    val modelState: VoskDownloadProgress = VoskDownloadProgress(),
    val wakeWordEnabled: Boolean = false,
    val speechRate: Float = 1f,
    val pitch: Float = 1f,
    val voices: List<String> = emptyList(),
    val selectedVoice: String? = null,
    val history: List<VoiceHistoryItem> = emptyList(),
    val statusMessage: String = "Tap the mic to speak. Wake word is optional.",
)

@HiltViewModel
class VoiceViewModel @Inject constructor(
    private val app: Application,
    private val tts: TtsSpeaker,
    private val modelManager: VoskModelManager,
    private val recognizer: VoskSpeechRecognizer,
    private val commandEngine: CommandEngine,
    private val stateManager: AssistantStateManager,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val history = MutableStateFlow<List<VoiceHistoryItem>>(emptyList())
    private val status = MutableStateFlow("Tap the mic to speak. Wake word is optional.")
    private val selectedVoice = MutableStateFlow<String?>(null)

    private data class VoiceCore(
        val partial: String,
        val listening: Boolean,
        val audioLevel: Float,
        val speaking: Boolean,
        val assistantState: AssistantState,
    )

    private data class VoiceSettings(
        val modelState: VoskDownloadProgress,
        val prefs: UserPreferences,
        val voices: List<String>,
        val history: List<VoiceHistoryItem>,
        val statusMessage: String,
        val selectedVoice: String?,
    )

    private val core = combine(
        recognizer.partial,
        recognizer.listening,
        recognizer.audioLevel,
        tts.isSpeaking,
        stateManager.state,
    ) { partial, listening, level, speaking, assistantState ->
        VoiceCore(partial, listening, level, speaking, assistantState)
    }

    private val settingsBase = combine(
        modelManager.progress,
        preferencesRepository.preferences,
        tts.voices,
        history,
        status,
    ) { model, prefs, voices, hist, statusMsg ->
        VoiceSettings(model, prefs, voices, hist, statusMsg, null)
    }

    private val settings = combine(settingsBase, selectedVoice) { base, voice ->
        base.copy(selectedVoice = voice)
    }

    val uiState: StateFlow<VoiceUiState> = combine(core, settings) { c, s ->
        VoiceUiState(
            partial = c.partial,
            listening = c.listening,
            speaking = c.speaking,
            audioLevel = c.audioLevel,
            assistantState = c.assistantState,
            modelState = s.modelState,
            wakeWordEnabled = s.prefs.wakeWordEnabled,
            speechRate = s.prefs.voiceSpeechRate,
            pitch = s.prefs.voicePitch,
            voices = s.voices,
            selectedVoice = s.selectedVoice,
            history = s.history,
            statusMessage = s.statusMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VoiceUiState())

    init {
        tts.initialize()
        modelManager.refreshState()
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                tts.setSpeechRate(prefs.voiceSpeechRate)
                tts.setPitch(prefs.voicePitch)
            }
        }
        viewModelScope.launch {
            recognizer.finalResults.collect { transcript ->
                handleTranscript(transcript)
            }
        }
    }

    fun toggleListen() {
        if (recognizer.listening.value) {
            recognizer.stopListening()
            stateManager.setState(AssistantState.Standby)
            return
        }
        if (!modelManager.isModelReady()) {
            status.value = "Download the English Vosk model first for offline STT."
            return
        }
        stateManager.setState(AssistantState.Listening)
        status.value = "Listening…"
        recognizer.startListening()
    }

    fun cancelListen() {
        recognizer.stopListening()
        tts.stop()
        stateManager.setState(AssistantState.Standby)
        status.value = "Cancelled."
    }

    fun downloadModel() {
        viewModelScope.launch {
            val ok = modelManager.downloadModel()
            status.value = if (ok) "Model ready." else modelManager.progress.value.message
        }
    }

    fun deleteModel() {
        viewModelScope.launch {
            modelManager.deleteModel()
            recognizer.release()
            status.value = "Model removed."
        }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(voiceSpeechRate = rate) }
            tts.setSpeechRate(rate)
        }
    }

    fun setPitch(value: Float) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(voicePitch = value) }
            tts.setPitch(value)
        }
    }

    fun selectVoice(name: String) {
        selectedVoice.value = name
        tts.setVoiceByName(name)
    }

    fun setWakeWordEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(wakeWordEnabled = enabled) }
            if (enabled) {
                if (!modelManager.isModelReady()) {
                    status.value = "Install the Vosk model before enabling wake word."
                    preferencesRepository.update { it.copy(wakeWordEnabled = false) }
                    return@launch
                }
                WakeWordService.start(app)
                status.value =
                    "Wake word enabled. Some OEMs pause background mic — keep notification visible."
            } else {
                WakeWordService.stop(app)
                status.value = "Wake word disabled."
            }
        }
    }

    fun speakSample() {
        stateManager.setState(AssistantState.Speaking)
        tts.speak("Systems online. Awaiting your command.")
        viewModelScope.launch {
            delay(1500)
            if (!tts.isSpeaking.value) stateManager.setState(AssistantState.Standby)
        }
    }

    private suspend fun handleTranscript(transcript: String) {
        if (transcript.isBlank()) {
            stateManager.setState(AssistantState.Standby)
            status.value = "No speech detected."
            return
        }
        status.value = "Processing: $transcript"
        val result = commandEngine.process(
            CommandRequest(rawText = transcript, source = CommandSource.Voice),
        )
        val reply = when (result) {
            is CommandResult.Success -> result.spokenMessage
            is CommandResult.Failure -> result.message
            is CommandResult.NeedsConfirmation -> result.message
            is CommandResult.Unknown -> result.message
        }
        val success = result is CommandResult.Success
        history.update { listOf(VoiceHistoryItem(transcript, reply, success)) + it.take(49) }
        stateManager.setState(AssistantState.Speaking)
        tts.speak(reply)
        status.value = reply
        delay(300)
        stateManager.setState(AssistantState.Standby)
    }

    override fun onCleared() {
        recognizer.stopListening()
        super.onCleared()
    }
}
