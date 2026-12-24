package com.xmithu16.verdy.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.xmithu16.verdy.data.model.ScrubberStyle
import com.xmithu16.verdy.ui.theme.TabularTimestampStyle
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun VerdyScrubber(
    positionMs: Long,
    durationMs: Long,
    scrubberStyle: ScrubberStyle,
    showRemainingTime: Boolean,
    accentColor: Color,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val safeDuration = durationMs.coerceAtLeast(1L)
    val liveFraction = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val activeFraction = if (isDragging) dragFraction else liveFraction

    val trackHeightScale by animateFloatAsState(
        targetValue = if (isDragging) 1.75f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "scrubberSwell"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .pointerInput(safeDuration) {
                    detectTapGestures { offset ->
                        val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeek((f * safeDuration).toLong())
                    }
                }
                .pointerInput(safeDuration) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            onSeek((dragFraction * safeDuration).toLong())
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                }
        ) {
            val w = size.width
            val cy = size.height / 2f
            val activeX = w * activeFraction

            when (scrubberStyle) {
                ScrubberStyle.APPLE_CAPSULE -> {
                    val h = 6.dp.toPx() * trackHeightScale
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.24f),
                        topLeft = Offset(0f, cy - h / 2f),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.92f),
                        topLeft = Offset(0f, cy - h / 2f),
                        size = Size(activeX.coerceAtLeast(h), h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                }

                ScrubberStyle.VERDY_S_CURVE -> {
                    val strokeW = 3.5.dp.toPx() * (if (isDragging) 1.35f else 1f)
                    val amp = 4.dp.toPx()
                    val unplayedPath = Path()
                    val playedPath = Path()
                    val steps = 72
                    for (i in 0..steps) {
                        val t = i.toFloat() / steps
                        val x = w * t
                        val y = cy + sin(t * 6f * PI).toFloat() * amp
                        if (i == 0) {
                            unplayedPath.moveTo(x, y)
                            playedPath.moveTo(x, y)
                        } else {
                            unplayedPath.lineTo(x, y)
                            if (t <= activeFraction) {
                                playedPath.lineTo(x, y)
                            }
                        }
                    }
                    drawPath(
                        path = unplayedPath,
                        color = Color.White.copy(alpha = 0.22f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = playedPath,
                        color = accentColor,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round)
                    )
                    val thumbY = cy + sin(activeFraction * 6f * PI).toFloat() * amp
                    drawCircle(
                        color = Color.White,
                        radius = 6.dp.toPx() * trackHeightScale * 0.75f,
                        center = Offset(activeX, thumbY)
                    )
                }

                ScrubberStyle.WAVEFORM_BARS -> {
                    val barCount = 44
                    val gap = w / barCount
                    val barW = (gap * 0.52f).coerceAtLeast(2.dp.toPx())
                    for (i in 0 until barCount) {
                        val t = i.toFloat() / barCount
                        val barH = (6.dp.toPx() + 14.dp.toPx() * kotlin.math.abs(sin(i * 0.75f + 0.4f)))
                        val x = i * gap + (gap - barW) / 2f
                        val isPassed = t <= activeFraction
                        drawRoundRect(
                            color = if (isPassed) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.22f),
                            topLeft = Offset(x, cy - barH / 2f),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                        )
                    }
                }

                ScrubberStyle.MINIMAL_LINE -> {
                    val h = 2.5.dp.toPx() * trackHeightScale
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(0f, cy),
                        end = Offset(w, cy),
                        strokeWidth = h,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(0f, cy),
                        end = Offset(activeX, cy),
                        strokeWidth = h,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 5.dp.toPx() * trackHeightScale * 0.8f,
                        center = Offset(activeX, cy)
                    )
                }
            }
        }

        Spacer(Modifier.height(2.dp))

        val displayPos = if (isDragging) (dragFraction * safeDuration).toLong() else positionMs
        val elapsedStr = formatDuration(displayPos)
        val rightStr = if (showRemainingTime) {
            "-${formatDuration((durationMs - displayPos).coerceAtLeast(0L))}"
        } else {
            formatDuration(durationMs)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = elapsedStr,
                style = TabularTimestampStyle,
                color = Color.White.copy(alpha = 0.72f)
            )
            Text(
                text = rightStr,
                style = TabularTimestampStyle,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}
