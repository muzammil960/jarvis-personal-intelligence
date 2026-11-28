
package com.muzammil.jarvis.feature.localai

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LocalAiMode { Standard, Advanced }

data class LocalAiUiState(
    val mode: LocalAiMode = LocalAiMode.Standard,
    val advancedEnabled: Boolean = false,
    val availRamMb: Long = 0,
    val availStorageMb: Long = 0,
    val modelPresent: Boolean = false,
    val status: String = "",
)

@HiltViewModel
class LocalAiViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<LocalAiUiState> = preferencesRepository.preferences.map { prefs ->
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mem = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mem)
        val stat = StatFs(Environment.getDataDirectory().path)
        val availStorage = stat.availableBytes / (1024L * 1024L)
        val modelFile = context.getFileStreamPath("local-model.gguf")
        LocalAiUiState(
            mode = if (prefs.localAiEnabled) LocalAiMode.Advanced else LocalAiMode.Standard,
            advancedEnabled = prefs.localAiEnabled,
            availRamMb = mem.availMem / (1024L * 1024L),
            availStorageMb = availStorage,
            modelPresent = modelFile.exists() && modelFile.length() > 0,
            status = if (prefs.localAiEnabled) {
                "Advanced mode selected — GGUF runtime is optional and not bundled. " +
                    "Any model tool calls must still pass the validated command engine."
            } else {
                "Standard mode: deterministic command registry (always works offline)."
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocalAiUiState())

    fun setAdvanced(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(localAiEnabled = enabled) }
        }
    }
}
