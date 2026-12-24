package com.xmithu16.verdy.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.xmithu16.verdy.data.model.AppSettings
import com.xmithu16.verdy.data.model.AppThemePreset
import com.xmithu16.verdy.data.model.PaletteSwatches

data class VerdyPalette(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val accent: Color,
    val onBackground: Color,
    val onBackgroundMuted: Color
)

val LocalVerdyPalette = staticCompositionLocalOf {
    VerdyPalette(
        background = Color(0xFF0B0B0F),
        surface = Color(0xFF16161D),
        surfaceElevated = Color(0xFF22222C),
        accent = Color(0xFFFA2D48),
        onBackground = Color.White,
        onBackgroundMuted = Color(0x99FFFFFF)
    )
}

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

val TabularTimestampStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    fontFeatureSettings = "tnum"
)

private val VerdyTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun VerdyTheme(
    settings: AppSettings,
    swatches: PaletteSwatches,
    content: @Composable () -> Unit
) {
    val preset = settings.themePreset
    val targetAccent = if (preset == AppThemePreset.DYNAMIC_ALBUM) {
        Color(swatches.accent)
    } else {
        Color(preset.accentHex)
    }

    val bg by animateColorAsState(Color(preset.backgroundHex), tween(600), label = "bg")
    val surface by animateColorAsState(Color(preset.surfaceHex), tween(600), label = "surface")
    val accent by animateColorAsState(targetAccent, tween(700), label = "accent")

    val verdyPalette = VerdyPalette(
        background = bg,
        surface = surface,
        surfaceElevated = if (preset.isPureBlack) Color(0xFF141418) else surface.copy(alpha = 1f),
        accent = accent,
        onBackground = Color.White,
        onBackgroundMuted = Color(0xA6FFFFFF)
    )

    val colorScheme = darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        secondary = accent.copy(alpha = 0.85f),
        background = bg,
        onBackground = Color.White,
        surface = surface,
        onSurface = Color.White,
        surfaceVariant = verdyPalette.surfaceElevated,
        onSurfaceVariant = Color(0xB3FFFFFF)
    )

    CompositionLocalProvider(
        LocalVerdyPalette provides verdyPalette,
        LocalAppSettings provides settings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VerdyTypography,
            content = content
        )
    }
}
