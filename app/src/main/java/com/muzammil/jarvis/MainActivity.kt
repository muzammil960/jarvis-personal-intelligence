package com.muzammil.jarvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muzammil.jarvis.core.designsystem.theme.JarvisTheme
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import com.muzammil.jarvis.ui.JarvisApp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by preferencesRepository.preferences.collectAsStateWithLifecycle(
                initialValue = com.muzammil.jarvis.core.preferences.UserPreferences(),
            )
            JarvisTheme(
                darkTheme = prefs.darkTheme,
                reduceMotion = prefs.reduceMotion || prefs.batterySaving,
            ) {
                JarvisApp(preferencesRepository = preferencesRepository)
            }
        }
    }
}
