from pathlib import Path

ROOT = Path(r"D:\JANVO")
files = {}

files["core/designsystem/src/main/java/com/muzammil/jarvis/core/designsystem/components/JarvisCore.kt"] = r'''
package com.muzammil.jarvis.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors
import com.muzammil.jarvis.core.designsystem.theme.LocalReduceMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun JarvisIntelligenceCore(
    state: AssistantState,
    modifier: Modifier = Modifier,
    size: Dp = 220.dp,
    audioLevel: Float = 0f,
) {
    val reduceMotion = LocalReduceMotion.current
    val speed = when (state) {
        AssistantState.Listening -> 900
        AssistantState.Processing, AssistantState.Executing -> 700
        AssistantState.Speaking -> 1100
        AssistantState.Error -> 1600
        AssistantState.BatterySaving, AssistantState.Offline -> 4000
        else -> 2400
    }
    val accent = when (state) {
        AssistantState.Listening -> JarvisColors.ElectricCyan
        AssistantState.Processing -> JarvisColors.HoloBlue
        AssistantState.Executing -> JarvisColors.GlowTeal
        AssistantState.Speaking -> JarvisColors.CyanSoft
        AssistantState.TaskCompleted -> JarvisColors.SuccessGreen
        AssistantState.Error -> JarvisColors.AlertRed
        AssistantState.Offline -> JarvisColors.TextMuted
        AssistantState.BatterySaving -> JarvisColors.WarningAmber
        AssistantState.Standby -> JarvisColors.ElectricCyan
    }
    val transition = rememberInfiniteTransition(label = "core")
    val rot1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(if (reduceMotion) 1 else speed, easing = LinearEasing)),
        label = "r1",
    )
    val rot2 by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(if (reduceMotion) 1 else (speed * 1.4f).toInt(), easing = LinearEasing)),
        label = "r2",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(if (reduceMotion) 1 else 1200), RepeatMode.Reverse),
        label = "pulse",
    )

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Jarvis intelligence core state $state" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val base = this.size.minDimension / 2.2f
            drawCircle(
                brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.35f * pulse), Color.Transparent)),
                radius = base * (1.05f + audioLevel.coerceIn(0f, 1f) * 0.25f),
                center = c,
            )
            rotate(if (reduceMotion) 0f else rot1, c) {
                drawCircle(
                    color = accent.copy(alpha = 0.7f),
                    radius = base * 0.92f,
                    center = c,
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round),
                )
                for (i in 0 until 3) {
                    val a = (i * 120f) * (PI.toFloat() / 180f)
                    drawCircle(
                        color = accent,
                        radius = 4f,
                        center = Offset(c.x + cos(a) * base * 0.92f, c.y + sin(a) * base * 0.92f),
                    )
                }
            }
            rotate(if (reduceMotion) 0f else rot2, c) {
                drawCircle(
                    color = JarvisColors.HoloBlue.copy(alpha = 0.55f),
                    radius = base * 0.72f,
                    center = c,
                    style = Stroke(width = 1.8f),
                )
            }
            drawCircle(
                color = accent.copy(alpha = 0.35f),
                radius = base * 0.48f,
                center = c,
                style = Stroke(width = 1.4f),
            )
            val wave = audioLevel.coerceIn(0f, 1f)
            if (state == AssistantState.Listening || state == AssistantState.Speaking) {
                for (i in 0 until 12) {
                    val a = i / 12f * 2f * PI.toFloat()
                    val amp = base * (0.2f + wave * 0.25f) * (0.6f + (i % 3) * 0.15f)
                    drawLine(
                        color = accent.copy(alpha = 0.8f),
                        start = Offset(c.x + cos(a) * base * 0.18f, c.y + sin(a) * base * 0.18f),
                        end = Offset(c.x + cos(a) * (base * 0.18f + amp), c.y + sin(a) * (base * 0.18f + amp)),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round,
                    )
                }
            }
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), accent, accent.copy(alpha = 0.2f))),
                radius = base * 0.16f * pulse,
                center = c,
            )
        }
    }
}
'''

files["core/designsystem/src/main/java/com/muzammil/jarvis/core/designsystem/components/JarvisComponents.kt"] = r'''
package com.muzammil.jarvis.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors
import com.muzammil.jarvis.core.designsystem.theme.jarvisColors

@Composable
fun JarvisPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(jarvisColors().navySurface.copy(alpha = 0.92f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(JarvisColors.ElectricCyan.copy(alpha = 0.35f), JarvisColors.Outline),
                ),
                shape = shape,
            )
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun JarvisPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = JarvisColors.ElectricCyan,
            contentColor = JarvisColors.DeepBlack,
        ),
        contentPadding = PaddingValues(horizontal = 16.dp),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun JarvisSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(text = text)
    }
}

@Composable
fun JarvisLoading(message: String = "Initializing systems…") {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = JarvisColors.ElectricCyan)
        Spacer(Modifier.height(12.dp))
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun JarvisEmptyState(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun JarvisErrorState(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Something went wrong", style = MaterialTheme.typography.titleLarge, color = JarvisColors.AlertRed)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            JarvisPrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}
'''

files["core/preferences/src/main/java/com/muzammil/jarvis/core/preferences/UserPreferences.kt"] = r'''
package com.muzammil.jarvis.core.preferences

data class UserPreferences(
    val ownerName: String = "MUZAMMIL",
    val assistantName: String = "Jarvis",
    val darkTheme: Boolean = true,
    val reduceMotion: Boolean = false,
    val batterySaving: Boolean = false,
    val startupAnimationEnabled: Boolean = true,
    val startupAnimationDurationMs: Int = 2800,
    val nameAnimationEnabled: Boolean = true,
    val nameAnimationSpeed: Float = 1f,
    val floatingNameOverlayEnabled: Boolean = false,
    val floatingAssistantEnabled: Boolean = false,
    val overlayOpacity: Float = 0.9f,
    val overlaySize: Float = 1f,
    val voiceSpeechRate: Float = 1f,
    val voicePitch: Float = 1f,
    val wakeWordEnabled: Boolean = false,
    val languageCode: String = "en",
    val onboardingCompleted: Boolean = false,
    val businessModuleEnabled: Boolean = true,
    val localAiEnabled: Boolean = false,
    val pcHost: String = "",
    val pcPort: Int = 8765,
    val pcPaired: Boolean = false,
)
'''

files["core/preferences/src/main/java/com/muzammil/jarvis/core/preferences/PreferencesRepository.kt"] = r'''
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
'''

files["core/preferences/src/main/java/com/muzammil/jarvis/core/preferences/PreferencesModule.kt"] = r'''
package com.muzammil.jarvis.core.preferences

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule
'''

for rel, content in files.items():
    path = ROOT / rel
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content.lstrip("\n"), encoding="utf-8")
    print("wrote", rel)
print("BATCH1_OK", len(files))
