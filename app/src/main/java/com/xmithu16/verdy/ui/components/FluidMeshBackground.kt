package com.xmithu16.verdy.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.xmithu16.verdy.data.model.PaletteSwatches
import com.xmithu16.verdy.ui.theme.LocalAppSettings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Apple Music–inspired live animated multi-point mesh gradient ("lava lamp" blur)
 * driven by PaletteSwatches from the current track's album art.
 */
@Composable
fun FluidMeshBackground(
    swatches: PaletteSwatches,
    modifier: Modifier = Modifier,
    darkenForLyrics: Boolean = false
) {
    val speedMultiplier = LocalAppSettings.current.layoutConfig.meshAnimationSpeed.coerceIn(0.3f, 2.0f)
    val durationMs = (14_000f / speedMultiplier).toInt().coerceIn(5_000, 35_000)

    val c1 by animateColorAsState(Color(swatches.primary), tween(1200), label = "mesh1")
    val c2 by animateColorAsState(Color(swatches.secondary), tween(1200), label = "mesh2")
    val c3 by animateColorAsState(Color(swatches.tertiary), tween(1200), label = "mesh3")
    val c4 by animateColorAsState(Color(swatches.quaternary), tween(1200), label = "mesh4")
    val c5 by animateColorAsState(Color(swatches.accent), tween(1200), label = "mesh5")

    val infiniteTransition = rememberInfiniteTransition(label = "fluidMesh")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "meshPhase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07070A))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val maxDim = maxOf(w, h)

            // Blob 1: Primary vibrant orb
            val p1 = Offset(
                x = w * (0.28f + 0.24f * cos(phase)),
                y = h * (0.22f + 0.18f * sin(phase * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c1.copy(alpha = 0.78f), c1.copy(alpha = 0.22f), Color.Transparent),
                    center = p1,
                    radius = maxDim * 0.78f
                ),
                center = p1,
                radius = maxDim * 0.78f
            )

            // Blob 2: Secondary deep orb
            val p2 = Offset(
                x = w * (0.76f + 0.20f * sin(phase + 1.4f)),
                y = h * (0.34f + 0.22f * cos(phase * 0.9f + 0.5f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c2.copy(alpha = 0.74f), c2.copy(alpha = 0.18f), Color.Transparent),
                    center = p2,
                    radius = maxDim * 0.72f
                ),
                center = p2,
                radius = maxDim * 0.72f
            )

            // Blob 3: Tertiary warm/light orb
            val p3 = Offset(
                x = w * (0.35f + 0.28f * sin(phase * 1.1f + 2.6f)),
                y = h * (0.72f + 0.20f * cos(phase + 2.1f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c3.copy(alpha = 0.65f), c3.copy(alpha = 0.16f), Color.Transparent),
                    center = p3,
                    radius = maxDim * 0.75f
                ),
                center = p3,
                radius = maxDim * 0.75f
            )

            // Blob 4: Accent drift orb
            val p4 = Offset(
                x = w * (0.68f + 0.22f * cos(phase * 0.7f + 3.8f)),
                y = h * (0.80f + 0.16f * sin(phase * 1.2f + 1.0f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c5.copy(alpha = 0.55f), c4.copy(alpha = 0.20f), Color.Transparent),
                    center = p4,
                    radius = maxDim * 0.68f
                ),
                center = p4,
                radius = maxDim * 0.68f
            )
        }

        // Adaptive contrast scrim so white text & lyrics are always effortless to read
        val scrimAlphaTop = if (darkenForLyrics) 0.42f else 0.28f
        val scrimAlphaBottom = if (darkenForLyrics) 0.62f else 0.48f
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = scrimAlphaTop),
                            Color.Black.copy(alpha = 0.26f),
                            Color.Black.copy(alpha = scrimAlphaBottom)
                        )
                    )
                )
        )
    }
}
