package com.muzammil.jarvis.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class JarvisExtendedColors(
    val glow: Color,
    val glass: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val navySurface: Color,
)

val LocalJarvisColors = staticCompositionLocalOf {
    JarvisExtendedColors(
        glow = JarvisColors.ElectricCyan,
        glass = JarvisColors.Glass,
        success = JarvisColors.SuccessGreen,
        warning = JarvisColors.WarningAmber,
        danger = JarvisColors.AlertRed,
        navySurface = JarvisColors.SurfaceNavy,
    )
}

private val DarkColors = darkColorScheme(
    primary = JarvisColors.ElectricCyan,
    onPrimary = JarvisColors.DeepBlack,
    secondary = JarvisColors.HoloBlue,
    onSecondary = JarvisColors.TextPrimary,
    tertiary = JarvisColors.GlowTeal,
    background = JarvisColors.DeepBlack,
    onBackground = JarvisColors.TextPrimary,
    surface = JarvisColors.MidnightNavy,
    onSurface = JarvisColors.TextPrimary,
    surfaceVariant = JarvisColors.SurfaceNavy,
    onSurfaceVariant = JarvisColors.TextSecondary,
    outline = JarvisColors.Outline,
    error = JarvisColors.AlertRed,
)

private val LightColors = lightColorScheme(
    primary = JarvisColors.CyanDim,
    onPrimary = Color.White,
    secondary = JarvisColors.HoloBlue,
    onSecondary = Color.White,
    tertiary = JarvisColors.GlowTeal,
    background = JarvisColors.LightBackground,
    onBackground = JarvisColors.LightText,
    surface = JarvisColors.LightSurface,
    onSurface = JarvisColors.LightText,
    surfaceVariant = Color(0xFFE7EEF8),
    onSurfaceVariant = Color(0xFF445066),
    outline = Color(0xFFC5D0E0),
    error = JarvisColors.AlertRed,
)

@Composable
fun JarvisTheme(
    darkTheme: Boolean = true,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val extended = JarvisExtendedColors(
        glow = if (darkTheme) JarvisColors.ElectricCyan else JarvisColors.CyanDim,
        glass = if (darkTheme) JarvisColors.Glass else Color(0xCCFFFFFF),
        success = JarvisColors.SuccessGreen,
        warning = JarvisColors.WarningAmber,
        danger = JarvisColors.AlertRed,
        navySurface = if (darkTheme) JarvisColors.SurfaceNavy else Color(0xFFE7EEF8),
    )
    CompositionLocalProvider(
        LocalJarvisColors provides extended,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = JarvisTypography,
            content = content,
        )
    }
}

val LocalReduceMotion = staticCompositionLocalOf { false }

@Composable
fun jarvisColors(): JarvisExtendedColors = LocalJarvisColors.current
