package com.muzammil.jarvis.feature.onboarding

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.core.common.Constants
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.designsystem.components.JarvisIntelligenceCore
import com.muzammil.jarvis.core.designsystem.components.JarvisPanel
import com.muzammil.jarvis.core.designsystem.components.JarvisPrimaryButton
import com.muzammil.jarvis.core.designsystem.components.JarvisSecondaryButton
import com.muzammil.jarvis.core.designsystem.components.MuzammilBrand
import com.muzammil.jarvis.core.designsystem.components.SectionHeader
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {
    fun complete(ownerName: String, onDone: () -> Unit) {
        viewModelScope.launch {
            preferencesRepository.update {
                it.copy(
                    ownerName = ownerName.ifBlank { Constants.DEFAULT_OWNER_NAME },
                    onboardingCompleted = true,
                )
            }
            onDone()
        }
    }
}

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    OnboardingScreen(
        onComplete = { name -> viewModel.complete(name, onFinished) },
    )
}

@Composable
fun OnboardingScreen(
    onComplete: (ownerName: String) -> Unit,
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var ownerName by remember { mutableStateOf(Constants.DEFAULT_OWNER_NAME) }
    var micGranted by remember { mutableStateOf(false) }
    var notifGranted by remember { mutableStateOf(Build.VERSION.SDK_INT < 33) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        micGranted = result[Manifest.permission.RECORD_AUDIO] == true
        if (Build.VERSION.SDK_INT >= 33) {
            notifGranted = result[Manifest.permission.POST_NOTIFICATIONS] == true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MuzammilBrand(name = ownerName.ifBlank { Constants.DEFAULT_OWNER_NAME })
        when (step) {
            0 -> {
                SectionHeader(
                    title = "Welcome aboard",
                    subtitle = "J.A.R.V.I.S. is your offline-capable personal intelligence system.",
                )
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    JarvisIntelligenceCore(state = AssistantState.Standby, size = 160.dp)
                }
                JarvisPanel {
                    Text(
                        "Core features work without cloud AI. Voice uses on-device recognition when a model is installed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                JarvisPrimaryButton(text = "Continue", onClick = { step = 1 })
            }
            1 -> {
                SectionHeader(
                    title = "Identify the owner",
                    subtitle = "Your name appears as the permanent brand signal.",
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it.uppercase() },
                    label = { Text("Owner name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                JarvisPrimaryButton(text = "Continue", onClick = { step = 2 })
                JarvisSecondaryButton(text = "Back", onClick = { step = 0 })
            }
            2 -> {
                SectionHeader(
                    title = "Permissions",
                    subtitle = "Grant only what you need. Each permission has a clear purpose.",
                )
                JarvisPanel {
                    Text("Microphone — tap-to-speak and optional wake word", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Notifications — reminders, automation, PC link", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Overlay — optional floating name / assistant bubble (requested later in Settings)", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Mic: ${if (micGranted) "granted" else "not granted"} · Notifications: ${if (notifGranted) "granted" else "not granted"}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                JarvisPrimaryButton(
                    text = "Request permissions",
                    onClick = {
                        val perms = buildList {
                            add(Manifest.permission.RECORD_AUDIO)
                            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                        }.toTypedArray()
                        permissionLauncher.launch(perms)
                    },
                )
                JarvisSecondaryButton(
                    text = "Open app settings",
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        )
                        context.startActivity(intent)
                    },
                )
                JarvisPrimaryButton(text = "Continue", onClick = { step = 3 })
                JarvisSecondaryButton(text = "Back", onClick = { step = 1 })
            }
            else -> {
                SectionHeader(
                    title = "Systems ready",
                    subtitle = "You can change theme, voice, overlays, and PC link anytime in Settings.",
                )
                JarvisPanel {
                    Text(
                        "Standard mode uses the deterministic command engine offline. Advanced local AI is optional and never required.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                JarvisPrimaryButton(
                    text = "Enter J.A.R.V.I.S.",
                    onClick = { onComplete(ownerName) },
                )
                JarvisSecondaryButton(text = "Back", onClick = { step = 2 })
            }
        }
    }
}
