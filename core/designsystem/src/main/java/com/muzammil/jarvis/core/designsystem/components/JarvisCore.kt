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
