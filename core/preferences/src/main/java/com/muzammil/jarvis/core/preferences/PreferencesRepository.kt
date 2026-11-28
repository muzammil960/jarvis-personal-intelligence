package com.muzammil.jarvis.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("jarvis_settings")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val ownerName = stringPreferencesKey("owner_name")
        val assistantName = stringPreferencesKey("assistant_name")
        val darkTheme = booleanPreferencesKey("dark_theme")
        val reduceMotion = booleanPreferencesKey("reduce_motion")
        val batterySaving = booleanPreferencesKey("battery_saving")
        val startupEnabled = booleanPreferencesKey("startup_enabled")
        val startupDuration = intPreferencesKey("startup_duration")
        val nameAnim = booleanPreferencesKey("name_anim")
        val nameSpeed = floatPreferencesKey("name_speed")
        val floatName = booleanPreferencesKey("float_name")
        val floatAssistant = booleanPreferencesKey("float_assistant")
        val overlayOpacity = floatPreferencesKey("overlay_opacity")
        val overlaySize = floatPreferencesKey("overlay_size")
        val speechRate = floatPreferencesKey("speech_rate")
        val speechPitch = floatPreferencesKey("speech_pitch")
        val wakeWord = booleanPreferencesKey("wake_word")
        val language = stringPreferencesKey("language")
        val onboarding = booleanPreferencesKey("onboarding")
        val business = booleanPreferencesKey("business")
        val localAi = booleanPreferencesKey("local_ai")
        val pcHost = stringPreferencesKey("pc_host")
        val pcPort = intPreferencesKey("pc_port")
        val pcPaired = booleanPreferencesKey("pc_paired")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { p ->
        UserPreferences(
            ownerName = p[Keys.ownerName] ?: "MUZAMMIL",
            assistantName = p[Keys.assistantName] ?: "Jarvis",
            darkTheme = p[Keys.darkTheme] ?: true,
            reduceMotion = p[Keys.reduceMotion] ?: false,
            batterySaving = p[Keys.batterySaving] ?: false,
            startupAnimationEnabled = p[Keys.startupEnabled] ?: true,
            startupAnimationDurationMs = p[Keys.startupDuration] ?: 2800,
            nameAnimationEnabled = p[Keys.nameAnim] ?: true,
            nameAnimationSpeed = p[Keys.nameSpeed] ?: 1f,
            floatingNameOverlayEnabled = p[Keys.floatName] ?: false,
            floatingAssistantEnabled = p[Keys.floatAssistant] ?: false,
            overlayOpacity = p[Keys.overlayOpacity] ?: 0.9f,
            overlaySize = p[Keys.overlaySize] ?: 1f,
            voiceSpeechRate = p[Keys.speechRate] ?: 1f,
            voicePitch = p[Keys.speechPitch] ?: 1f,
            wakeWordEnabled = p[Keys.wakeWord] ?: false,
            languageCode = p[Keys.language] ?: "en",
            onboardingCompleted = p[Keys.onboarding] ?: false,
            businessModuleEnabled = p[Keys.business] ?: true,
            localAiEnabled = p[Keys.localAi] ?: false,
            pcHost = p[Keys.pcHost] ?: "",
            pcPort = p[Keys.pcPort] ?: 8765,
            pcPaired = p[Keys.pcPaired] ?: false,
        )
    }

    suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        context.dataStore.edit { prefs ->
            val current = UserPreferences(
                ownerName = prefs[Keys.ownerName] ?: "MUZAMMIL",
                assistantName = prefs[Keys.assistantName] ?: "Jarvis",
                darkTheme = prefs[Keys.darkTheme] ?: true,
                reduceMotion = prefs[Keys.reduceMotion] ?: false,
                batterySaving = prefs[Keys.batterySaving] ?: false,
                startupAnimationEnabled = prefs[Keys.startupEnabled] ?: true,
                startupAnimationDurationMs = prefs[Keys.startupDuration] ?: 2800,
                nameAnimationEnabled = prefs[Keys.nameAnim] ?: true,
                nameAnimationSpeed = prefs[Keys.nameSpeed] ?: 1f,
                floatingNameOverlayEnabled = prefs[Keys.floatName] ?: false,
                floatingAssistantEnabled = prefs[Keys.floatAssistant] ?: false,
                overlayOpacity = prefs[Keys.overlayOpacity] ?: 0.9f,
                overlaySize = prefs[Keys.overlaySize] ?: 1f,
                voiceSpeechRate = prefs[Keys.speechRate] ?: 1f,
                voicePitch = prefs[Keys.speechPitch] ?: 1f,
                wakeWordEnabled = prefs[Keys.wakeWord] ?: false,
                languageCode = prefs[Keys.language] ?: "en",
                onboardingCompleted = prefs[Keys.onboarding] ?: false,
                businessModuleEnabled = prefs[Keys.business] ?: true,
                localAiEnabled = prefs[Keys.localAi] ?: false,
                pcHost = prefs[Keys.pcHost] ?: "",
                pcPort = prefs[Keys.pcPort] ?: 8765,
                pcPaired = prefs[Keys.pcPaired] ?: false,
            )
            val next = transform(current)
            prefs[Keys.ownerName] = next.ownerName
            prefs[Keys.assistantName] = next.assistantName
            prefs[Keys.darkTheme] = next.darkTheme
            prefs[Keys.reduceMotion] = next.reduceMotion
            prefs[Keys.batterySaving] = next.batterySaving
            prefs[Keys.startupEnabled] = next.startupAnimationEnabled
            prefs[Keys.startupDuration] = next.startupAnimationDurationMs
            prefs[Keys.nameAnim] = next.nameAnimationEnabled
            prefs[Keys.nameSpeed] = next.nameAnimationSpeed
            prefs[Keys.floatName] = next.floatingNameOverlayEnabled
            prefs[Keys.floatAssistant] = next.floatingAssistantEnabled
            prefs[Keys.overlayOpacity] = next.overlayOpacity
            prefs[Keys.overlaySize] = next.overlaySize
            prefs[Keys.speechRate] = next.voiceSpeechRate
            prefs[Keys.speechPitch] = next.voicePitch
            prefs[Keys.wakeWord] = next.wakeWordEnabled
            prefs[Keys.language] = next.languageCode
            prefs[Keys.onboarding] = next.onboardingCompleted
            prefs[Keys.business] = next.businessModuleEnabled
            prefs[Keys.localAi] = next.localAiEnabled
            prefs[Keys.pcHost] = next.pcHost
            prefs[Keys.pcPort] = next.pcPort
            prefs[Keys.pcPaired] = next.pcPaired
        }
    }
}
