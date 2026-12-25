package com.xmithu16.verdy.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xmithu16.verdy.data.model.GlassMode
import com.xmithu16.verdy.ui.theme.LocalAppSettings
import com.xmithu16.verdy.ui.theme.LocalVerdyPalette
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Adaptive surface that renders:
 * - Liquid Glass: Crash-proof Haze 2 real-time background blur + luminous specular rim refraction
 *   + bilalgursen/liquid-glass spring swell press physics.
 * - Material U3: Clean expressive Material 3 opaque/tonal surface when Liquid Glass is toggled off.
 */
@Composable
fun VerdyGlassContainer(
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    tintColor: Color = Color(0xFF1A1C24).copy(alpha = 0.52f),
    blurRadius: Dp = 26.dp,
    useRefractionGlass: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val settings = LocalAppSettings.current
    val palette = LocalVerdyPalette.current
    val isLiquidGlass = settings.glassMode == GlassMode.LIQUID_GLASS

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 1.032f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassPressScale"
    )

    val interactiveModifier = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    } else {
        Modifier
    }

    if (isLiquidGlass && hazeState != null) {
        val blurMod = Modifier.hazeBlur(
            input = HazeInput.Sources(hazeState),
            style = HazeBlurStyle {
                blurRadius(blurRadius)
                backgroundColor(tintColor)
            },
            performanceMode = HazePerformanceMode.Default
        )

        val sheenBrush = if (useRefractionGlass) {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.16f),
                    Color.White.copy(alpha = 0.03f),
                    Color.White.copy(alpha = 0.08f)
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.08f),
                    Color.Transparent
                )
            )
        }

        val rimBrush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.42f),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.24f)
            )
        )

        Box(
            modifier = modifier
                .then(interactiveModifier)
                .clip(shape)
                .then(blurMod)
                .background(sheenBrush)
                .border(BorderStroke(0.85.dp, rimBrush), shape),
            content = content
        )
    } else {
        Surface(
            modifier = modifier
                .then(interactiveModifier)
                .clip(shape),
            shape = shape,
            color = palette.surfaceElevated.copy(alpha = 0.96f),
            tonalElevation = 6.dp,
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.09f))
        ) {
            Box(content = content)
        }
    }
}
