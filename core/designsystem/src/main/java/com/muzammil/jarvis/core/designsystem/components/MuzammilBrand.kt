package com.muzammil.jarvis.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzammil.jarvis.core.designsystem.theme.JarvisColors
import com.muzammil.jarvis.core.designsystem.theme.LocalReduceMotion

@Composable
fun MuzammilBrand(
    modifier: Modifier = Modifier,
    name: String = "MUZAMMIL",
    compact: Boolean = false,
    animationSpeed: Float = 1f,
    enabled: Boolean = true,
) {
    val reduceMotion = LocalReduceMotion.current || !enabled
    val duration = (2800 / animationSpeed.coerceIn(0.4f, 2f)).toInt()
    val transition = rememberInfiniteTransition(label = "muzammil")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (reduceMotion) 1 else duration, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer",
    )
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (reduceMotion) 1 else (1800 / animationSpeed.coerceIn(0.4f, 2f)).toInt()),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            JarvisColors.CyanDim,
            JarvisColors.ElectricCyan,
            JarvisColors.CyanSoft,
            JarvisColors.HoloBlue,
            JarvisColors.ElectricCyan,
        ),
        start = Offset.Zero,
        end = Offset(600f * shimmer + 40f, 20f),
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Owner brand $name" }
            .padding(vertical = if (compact) 2.dp else 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.uppercase(),
            style = TextStyle(
                brush = brush,
                fontSize = if (compact) 14.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = if (compact) 3.sp else 5.sp,
                shadow = Shadow(
                    color = JarvisColors.ElectricCyan.copy(alpha = if (reduceMotion) 0.25f else 0.35f * pulse),
                    offset = Offset.Zero,
                    blurRadius = if (reduceMotion) 8f else 18f * pulse,
                ),
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.drawBehind {
                if (!reduceMotion) {
                    val y = size.height * 0.85f
                    val x = size.width * shimmer
                    drawCircle(
                        color = JarvisColors.ElectricCyan.copy(alpha = 0.18f),
                        radius = 18.dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            },
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 28.dp),
            )
        }
    }
}

fun Dp.safe(): Dp = this
