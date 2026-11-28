
package com.muzammil.jarvis.feature.overlay

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import com.muzammil.jarvis.core.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class OverlayViewModel @Inject constructor(
    private val app: Application,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    fun canDrawOverlays(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(app) else true

    fun openOverlaySettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${app.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(intent)
        }
    }

    fun setNameOverlay(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled && !canDrawOverlays()) {
                preferencesRepository.update { it.copy(floatingNameOverlayEnabled = false) }
                openOverlaySettings()
                return@launch
            }
            preferencesRepository.update { it.copy(floatingNameOverlayEnabled = enabled) }
            if (enabled) NameOverlayService.start(app) else NameOverlayService.stop(app)
        }
    }

    fun setAssistantOverlay(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled && !canDrawOverlays()) {
                preferencesRepository.update { it.copy(floatingAssistantEnabled = false) }
                openOverlaySettings()
                return@launch
            }
            preferencesRepository.update { it.copy(floatingAssistantEnabled = enabled) }
            if (enabled) AssistantOverlayService.start(app) else AssistantOverlayService.stop(app)
        }
    }

    fun setOpacity(value: Float) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(overlayOpacity = value.coerceIn(0.3f, 1f)) }
        }
    }

    fun setSize(value: Float) {
        viewModelScope.launch {
            preferencesRepository.update { it.copy(overlaySize = value.coerceIn(0.6f, 2f)) }
        }
    }
}
