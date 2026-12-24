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
import androidx.compose.ui.graphics.Shape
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
import dev.chrisbanes.haze.glass.GlassStyle
import dev.chrisbanes.haze.glass.hazeGlass

/**
 * Adaptive surface that renders:
 * - Liquid Glass (Haze 2 refraction + depth blur + specular rim + bilalgursen/liquid-glass spring swell)
 * - OR Material U3 (clean expressive Material 3 surface) when Liquid Glass is toggled off.
 */
@Composable
fun VerdyGlassContainer(
    hazeState: HazeState?,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(24.dp),
    tintColor: Color = Color.White.copy(alpha = 0.10f),
    blurRadius: Dp = 24.dp,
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
        targetValue = if (isPressed && onClick != null) 1.035f else 1f,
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
        val glassModifier = if (useRefractionGlass) {
            Modifier.hazeGlass(
                input = HazeInput.Sources(hazeState),
                style = GlassStyle.regular.then {
                    tint(tintColor)
                    shape(shape)
                },
                performanceMode = HazePerformanceMode.Default
            )
        } else {
            Modifier.hazeBlur(
                input = HazeInput.Sources(hazeState),
                style = HazeBlurStyle {
                    blurRadius(blurRadius)
                    backgroundColor(tintColor)
                },
                performanceMode = HazePerformanceMode.Default
            )
        }

        val rimBrush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.18f)
            )
        )

        Box(
            modifier = modifier
                .then(interactiveModifier)
                .clip(shape)
                .then(glassModifier)
                .border(BorderStroke(0.75.dp, rimBrush), shape),
            content = content
        )
    } else {
        // Material U3 mode (opaque/tonal Material 3 Expressive surface)
        Surface(
            modifier = modifier
                .then(interactiveModifier)
                .clip(shape),
            shape = shape,
            color = palette.surfaceElevated.copy(alpha = 0.94f),
            tonalElevation = 6.dp,
            border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.08f))
        ) {
            Box(content = content)
        }
    }
}
