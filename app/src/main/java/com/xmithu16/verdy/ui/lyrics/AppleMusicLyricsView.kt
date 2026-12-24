package com.xmithu16.verdy.ui.lyrics

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xmithu16.verdy.data.model.LyricsAlignment
import com.xmithu16.verdy.data.model.LyricsProviderSource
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppleMusicLyricsView(
    lyrics: LyricsDocument?,
    positionMs: Long,
    hazeState: HazeState?,
    onSeek: (Long) -> Unit,
    onOpenEditor: () -> Unit,
    onImportFile: () -> Unit,
    onOpenProviderSheet: () -> Unit,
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

    val effectivePosMs = positionMs + (lyrics?.offsetMs ?: 0L)

    // Detect manual scrolling -> pause auto-scroll and clear blur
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

    // Smooth spring auto-scroll keeping active line in upper-third focal zone
    LaunchedEffect(activeLineIndex, manualOverride) {
        if (!manualOverride && activeLineIndex >= 0) {
            listState.animateScrollToItem(
                index = activeLineIndex,
                scrollOffset = -180
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top subtle provider & sync toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerdyGlassContainer(
                    hazeState = hazeState,
                    shape = RoundedCornerShape(50),
                    tintColor = Color.White.copy(alpha = 0.12f),
                    onClick = onOpenProviderSheet
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = lyrics?.provider?.displayName ?: settings.preferredLyricsProvider.displayName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { showTimingBar = !showTimingBar }) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Timing Offset",
                            tint = if (showTimingBar) Color.White else Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onOpenEditor) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Lyrics",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onImportFile) {
                        Icon(
                            imageVector = Icons.Rounded.FileOpen,
                            contentDescription = "Import TTML/LRC",
                            tint = Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Millisecond offset adjustment bar
            AnimatedVisibility(visible = showTimingBar) {
                val currentOffset = lyrics?.offsetMs ?: 0L
                VerdyGlassContainer(
                    hazeState = hazeState,
                    shape = RoundedCornerShape(18.dp),
                    tintColor = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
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
                // Empty lyrics state with offline import & browser search options
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lyrics,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.45f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No local lyrics found",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Place a .ttml or .lrc file beside your audio track, import one, paste lyrics, or search LRCLIB / Better Lyrics / YouLyPlus / lrc.red in your browser.",
                            color = Color.White.copy(alpha = 0.70f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            VerdyGlassContainer(
                                hazeState = hazeState,
                                shape = RoundedCornerShape(50),
                                tintColor = Color.White.copy(alpha = 0.16f),
                                onClick = onImportFile
                            ) {
                                Text(
                                    text = "Import .ttml/.lrc",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                            VerdyGlassContainer(
                                hazeState = hazeState,
                                shape = RoundedCornerShape(50),
                                tintColor = Color.White.copy(alpha = 0.16f),
                                onClick = onOpenEditor
                            ) {
                                Text(
                                    text = "Paste / Edit",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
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
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Search Online in Browser",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 48.dp, bottom = 140.dp, start = 24.dp, end = 24.dp),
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
                .padding(bottom = 16.dp)
        ) {
            VerdyGlassContainer(
                hazeState = hazeState,
                shape = RoundedCornerShape(50),
                tintColor = Color.White.copy(alpha = 0.18f),
                onClick = {
                    manualOverride = false
                    if (activeLineIndex >= 0) {
                        scope.launch {
                            listState.animateScrollToItem(activeLineIndex, -180)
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

    // Progressive depth blur on inactive lines (removed during manual scroll)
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

                    // Word-by-word fill & lift: lifts gently upward at peak emphasis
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
