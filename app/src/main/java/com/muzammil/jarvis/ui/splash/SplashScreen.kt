package com.muzammil.jarvis.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.muzammil.jarvis.R
import com.muzammil.jarvis.core.common.Constants
import com.muzammil.jarvis.core.common.model.AssistantState
import com.muzammil.jarvis.core.designsystem.components.JarvisIntelligenceCore
import com.muzammil.jarvis.core.designsystem.components.MuzammilBrand
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors
import com.muzammil.jarvis.core.designsystem.theme.LocalReduceMotion
import com.muzammil.jarvis.core.preferences.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@HiltViewModel
class SplashViewModel @Inject constructor(
    preferencesRepository: PreferencesRepository,
) : ViewModel() {
    val preferences = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val reduceMotion = LocalReduceMotion.current
    val durationMs = prefs?.startupAnimationDurationMs ?: 2800
    val enabled = prefs?.startupAnimationEnabled ?: true
    val ownerName = prefs?.ownerName ?: Constants.DEFAULT_OWNER_NAME

    LaunchedEffect(prefs) {
        if (prefs == null) return@LaunchedEffect
        if (!enabled || reduceMotion) {
            onFinished()
            return@LaunchedEffect
        }
        delay(durationMs.toLong().coerceIn(800L, 8000L))
        onFinished()
    }

    val scan = remember { Animatable(0f) }
    LaunchedEffect(enabled, reduceMotion) {
        if (!enabled || reduceMotion) return@LaunchedEffect
        scan.animateTo(1f, tween(durationMs.coerceIn(800, 8000), easing = LinearEasing))
    }

    val ringTransition = rememberInfiniteTransition(label = "splashRings")
    val ringRot by ringTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(if (reduceMotion) 1 else 2400, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "ringRot",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(JarvisColors.DeepBlack, JarvisColors.MidnightNavy, JarvisColors.DeepBlack),
                ),
            )
            .semantics { contentDescription = "Jarvis startup sequence" },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            val maxR = size.minDimension * 0.42f
            rotate(if (reduceMotion) 0f else ringRot, Offset(cx, cy)) {
                for (i in 1..4) {
                    drawCircle(
                        color = JarvisColors.ElectricCyan.copy(alpha = 0.12f + i * 0.05f),
                        radius = maxR * (0.35f + i * 0.15f),
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.5f, cap = StrokeCap.Round),
                    )
                }
            }
            val sweep = scan.value
            for (i in 0 until 36) {
                val a = i / 36f * 2f * PI.toFloat()
                val active = (i / 36f) <= sweep
                if (!active) continue
                drawLine(
                    color = JarvisColors.HoloBlue.copy(alpha = 0.35f),
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(a) * maxR, cy + sin(a) * maxR),
                    strokeWidth = 1f,
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            JarvisIntelligenceCore(
                state = AssistantState.Processing,
                size = 180.dp,
            )
            Spacer(Modifier.height(28.dp))
            Text(
                text = Constants.APP_NAME,
                color = JarvisColors.TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.splash_status),
                color = JarvisColors.TextSecondary,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(20.dp))
            MuzammilBrand(
                name = ownerName,
                compact = false,
                animationSpeed = prefs?.nameAnimationSpeed ?: 1f,
                enabled = prefs?.nameAnimationEnabled ?: true,
            )
        }

        TextButton(
            onClick = onFinished,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp),
        ) {
            Text(stringResource(R.string.splash_skip), color = JarvisColors.ElectricCyan)
        }
    }
}
