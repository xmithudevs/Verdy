package com.xmithu16.verdy.ui.lyrics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.xmithu16.verdy.data.model.LyricsAlignment
import com.xmithu16.verdy.lyrics.LyricLine
import com.xmithu16.verdy.lyrics.LyricsDocument
import com.xmithu16.verdy.ui.components.VerdyGlassContainer
import com.xmithu16.verdy.ui.theme.LocalAppSettings
import com.xmithu16.verdy.ui.theme.TabularTimestampStyle
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun AppleMusicLyricsView(
    lyrics: LyricsDocument?,
    positionMs: Long,
    repeatMode: Int,
    hazeState: HazeState?,
    onSeek: (Long) -> Unit,
    onOpenEditor: () -> Unit,
    onImportFile: () -> Unit,
    onOpenProviderSheet: () -> Unit,
    onOpenMoreSheet: () -> Unit,
    onOpenEqSheet: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSearchInBrowser: () -> Unit,
    onAdjustOffsetMs: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = LocalAppSettings.current
    val layout = settings.layoutConfig
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var manualOverride by remember { mutableStateOf(false) }
    var showTimingBar by remember { mutableStateOf(false) }
    var fluidMenuExpanded by remember { mutableStateOf(false) }

    val effectivePosMs = positionMs + (lyrics?.offsetMs ?: 0L)

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) {
            manualOverride = true
        } else if (manualOverride) {
            delay(3500L)
            manualOverride = false
        }
    }

    val activeLineIndex = remember(lyrics, effectivePosMs) {
        if (lyrics == null || !lyrics.isSynced || lyrics.lines.isEmpty()) -1
        else {
            var idx = -1
            for (i in lyrics.lines.indices) {
                if (effectivePosMs >= lyrics.lines[i].startMs) {
                    idx = i
                } else {
                    break
                }
            }
            idx
        }
    }

    LaunchedEffect(activeLineIndex, manualOverride) {
        if (!manualOverride && activeLineIndex >= 0) {
            runCatching {
                listState.animateScrollToItem(
                    index = activeLineIndex,
                    scrollOffset = -180
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Optional timing offset bar (toggled from fluid menu)
            AnimatedVisibility(visible = showTimingBar) {
                val currentOffset = lyrics?.offsetMs ?: 0L
                VerdyGlassContainer(
                    hazeState = hazeState,
                    shape = RoundedCornerShape(18.dp),
                    tintColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OffsetChip("-100ms") { onAdjustOffsetMs(-100L) }
                        OffsetChip("-10ms") { onAdjustOffsetMs(-10L) }
                        Text(
                            text = "${if (currentOffset >= 0) "+" else ""}${currentOffset} ms",
                            style = TabularTimestampStyle,
                            color = Color.White,
                            fontSize = 13.sp
                        )
                        OffsetChip("+10ms") { onAdjustOffsetMs(10L) }
                        OffsetChip("+100ms") { onAdjustOffsetMs(100L) }
                    }
                }
            }

            if (lyrics == null || lyrics.lines.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "No lyrics found",
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Tap below to import .ttml / .lrc, paste lyrics, or search LRCLIB, Better Lyrics, YouLyPlus & lrc.red.",
                            color = Color.White.copy(alpha = 0.50f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            VerdyGlassContainer(
                                hazeState = hazeState,
                                shape = RoundedCornerShape(50),
                                tintColor = Color.White.copy(alpha = 0.16f),
                                onClick = onImportFile
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.FileOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Import", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            VerdyGlassContainer(
                                hazeState = hazeState,
                                shape = RoundedCornerShape(50),
                                tintColor = Color.White.copy(alpha = 0.16f),
                                onClick = onOpenEditor
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Paste / Edit", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        VerdyGlassContainer(
                            hazeState = hazeState,
                            shape = RoundedCornerShape(50),
                            tintColor = Color.White.copy(alpha = 0.10f),
                            onClick = onSearchInBrowser
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Public, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Search Providers in Browser", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 42.dp, bottom = 140.dp, start = 24.dp, end = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(lyrics.lines) { index, line ->
                        val isActive = if (lyrics.isSynced) index == activeLineIndex else true
                        val distance = if (activeLineIndex < 0 || !lyrics.isSynced) 0 else abs(index - activeLineIndex)

                        LyricLineRow(
                            line = line,
                            isActive = isActive,
                            distanceFromActive = distance,
                            manualOverride = manualOverride,
                            effectivePosMs = effectivePosMs,
                            fontSizeSp = layout.lyricsFontSizeSp,
                            alignment = layout.lyricsAlignment,
                            blurIntensity = layout.lyricsBlurIntensity,
                            onSeekLine = { seekMs ->
                                if (seekMs >= 0L) {
                                    manualOverride = false
                                    onSeek((seekMs - lyrics.offsetMs).coerceAtLeast(0L))
                                }
                            }
                        )
                    }
                }
            }
        }

        // Floating "Resume Sync" pill during manual scroll
        AnimatedVisibility(
            visible = manualOverride && lyrics?.isSynced == true,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
        ) {
            VerdyGlassContainer(
                hazeState = hazeState,
                shape = RoundedCornerShape(50),
                tintColor = Color.White.copy(alpha = 0.18f),
                onClick = {
                    manualOverride = false
                    if (activeLineIndex >= 0) {
                        scope.launch {
                            runCatching { listState.animateScrollToItem(activeLineIndex, -180) }
                        }
                    }
                }
            ) {
                Text(
                    text = "Resume Sync",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                )
            }
        }

        // Fluid 3-Dot Action Menu (inspired by Screenshot 3)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnimatedVisibility(
                visible = fluidMenuExpanded,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.8f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                ) + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + scaleOut(targetScale = 0.85f) + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FluidMenuPill(
                        label = "Other menu",
                        icon = Icons.Rounded.MoreHoriz,
                        hazeState = hazeState,
                        onClick = {
                            fluidMenuExpanded = false
                            onOpenMoreSheet()
                        }
                    )
                    FluidMenuPill(
                        label = "Lyrics provider",
                        icon = Icons.Rounded.Lyrics,
                        hazeState = hazeState,
                        onClick = {
                            fluidMenuExpanded = false
                            onOpenProviderSheet()
                        }
                    )
                    FluidMenuPill(
                        label = "Timing offset (ms)",
                        icon = Icons.Rounded.Tune,
                        hazeState = hazeState,
                        onClick = {
                            showTimingBar = !showTimingBar
                            fluidMenuExpanded = false
                        }
                    )
                    FluidMenuPill(
                        label = "Sleep timer & EQ",
                        icon = Icons.Rounded.Timer,
                        hazeState = hazeState,
                        onClick = {
                            fluidMenuExpanded = false
                            onOpenEqSheet()
                        }
                    )
                    FluidMenuPill(
                        label = "Repeat",
                        icon = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        hazeState = hazeState,
                        onClick = onCycleRepeat
                    )
                }
            }

            // Trigger button: 3 horizontal dots -> chevron down when expanded
            VerdyGlassContainer(
                hazeState = hazeState,
                shape = CircleShape,
                tintColor = Color.White.copy(alpha = 0.18f),
                onClick = { fluidMenuExpanded = !fluidMenuExpanded },
                modifier = Modifier.size(42.dp)
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (fluidMenuExpanded) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.MoreHoriz,
                        contentDescription = "Lyrics Menu",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FluidMenuPill(
    label: String,
    icon: ImageVector,
    hazeState: HazeState?,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        VerdyGlassContainer(
            hazeState = hazeState,
            shape = CircleShape,
            tintColor = Color.White.copy(alpha = 0.18f),
            onClick = onClick,
            modifier = Modifier.size(40.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun OffsetChip(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        color = Color.White.copy(alpha = 0.9f),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LyricLineRow(
    line: LyricLine,
    isActive: Boolean,
    distanceFromActive: Int,
    manualOverride: Boolean,
    effectivePosMs: Long,
    fontSizeSp: Float,
    alignment: LyricsAlignment,
    blurIntensity: Float,
    onSeekLine: (Long) -> Unit
) {
    val targetScale = when {
        manualOverride -> 1.0f
        isActive -> 1.03f
        else -> 0.93f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "lineScale"
    )

    val targetAlpha = when {
        manualOverride -> 0.92f
        isActive -> 1.0f
        distanceFromActive == 1 -> 0.48f
        else -> 0.30f
    }
    val alpha by animateFloatAsState(targetValue = targetAlpha, label = "lineAlpha")

    val targetBlur = if (manualOverride || isActive) {
        0f
    } else {
        (distanceFromActive.coerceIn(1, 4) * 1.4f) * blurIntensity
    }
    val blurDp by animateFloatAsState(targetValue = targetBlur, label = "lineBlur")

    val horizontalArrangement = if (alignment == LyricsAlignment.CENTER) {
        Arrangement.Center
    } else {
        Arrangement.Start
    }
    val textAlign = if (alignment == LyricsAlignment.CENTER) TextAlign.Center else TextAlign.Start

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .then(if (blurDp > 0.3f) Modifier.blur(blurDp.dp) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onSeekLine(line.startMs) }
            )
    ) {
        if (line.words.isNotEmpty() && isActive) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = horizontalArrangement
            ) {
                line.words.forEach { word ->
                    val dur = (word.endMs - word.startMs).coerceAtLeast(1L).toFloat()
                    val progress = ((effectivePosMs - word.startMs).toFloat() / dur).coerceIn(0f, 1f)
                    val isWordActive = effectivePosMs in word.startMs..word.endMs
                    val isPassed = effectivePosMs > word.endMs

                    val liftCurve = if (isWordActive) sin(progress * Math.PI).toFloat() else 0f
                    val wordColor = when {
                        isPassed -> Color.White
                        isWordActive -> Color.White.copy(alpha = 0.42f + 0.58f * progress)
                        else -> Color.White.copy(alpha = 0.36f)
                    }

                    Text(
                        text = word.text,
                        style = TextStyle(
                            fontSize = fontSizeSp.sp,
                            lineHeight = (fontSizeSp * 1.24f).sp,
                            fontWeight = FontWeight.Bold,
                            color = wordColor,
                            shadow = if (isWordActive || isPassed) {
                                Shadow(
                                    color = Color.White.copy(alpha = 0.28f * liftCurve),
                                    blurRadius = 14f * liftCurve
                                )
                            } else null
                        ),
                        modifier = Modifier
                            .graphicsLayer {
                                translationY = -4.5f * liftCurve
                                val s = 1f + (0.045f * liftCurve)
                                scaleX = s
                                scaleY = s
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSeekLine(word.startMs) }
                            )
                    )
                }
            }
        } else {
            Text(
                text = line.text,
                textAlign = textAlign,
                style = TextStyle(
                    fontSize = (if (line.isBackground) fontSizeSp * 0.80f else fontSizeSp).sp,
                    lineHeight = (fontSizeSp * 1.24f).sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    color = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
