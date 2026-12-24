package com.xmithu16.verdy.ui.nowplaying

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.xmithu16.verdy.data.model.ControlsLayoutStyle
import com.xmithu16.verdy.data.model.PaletteSwatches
import com.xmithu16.verdy.lyrics.LyricsDocument
import com.xmithu16.verdy.playback.PlaybackUiState
import com.xmithu16.verdy.ui.components.AlbumArtwork
import com.xmithu16.verdy.ui.components.FluidMeshBackground
import com.xmithu16.verdy.ui.components.VerdyGlassContainer
import com.xmithu16.verdy.ui.components.VerdyScrubber
import com.xmithu16.verdy.ui.lyrics.AppleMusicLyricsView
import com.xmithu16.verdy.ui.theme.LocalAppSettings
import com.xmithu16.verdy.ui.theme.LocalVerdyPalette
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun NowPlayingScreen(
    playback: PlaybackUiState,
    swatches: PaletteSwatches,
    lyrics: LyricsDocument?,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenEqSheet: () -> Unit,
    onOpenQueueSheet: () -> Unit,
    onOpenMoreOptions: () -> Unit,
    onOpenLyricsEditor: () -> Unit,
    onImportLyricsFile: () -> Unit,
    onOpenLyricsProviderSheet: () -> Unit,
    onSearchLyricsInBrowser: () -> Unit,
    onAdjustLyricsOffset: (Long) -> Unit
) {
    val track = playback.currentTrack ?: return
    val settings = LocalAppSettings.current
    val layout = settings.layoutConfig
    val palette = LocalVerdyPalette.current
    val hazeState = rememberHazeState()

    var showLyrics by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { translationY = dragOffsetY.coerceAtLeast(0f) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffsetY > 180f) onDismiss()
                        dragOffsetY = 0f
                    },
                    onDragCancel = { dragOffsetY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        if (dragOffsetY + dragAmount >= 0f) {
                            dragOffsetY += dragAmount
                        }
                    }
                )
            }
    ) {
        // Live Animated Multi-Point Mesh Background captured as Haze source
        FluidMeshBackground(
            swatches = swatches,
            darkenForLyrics = showLyrics,
            modifier = Modifier.hazeSource(hazeState)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top grabber pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDismiss)
                    .padding(top = 10.dp, bottom = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.36f))
                )
            }

            if (isLandscape) {
                // Ambient Cinema Landscape Mode (inspired by Dhvani-Music)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.44f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AnimatedArtwork(
                            artUri = track.albumArtUri,
                            title = track.title,
                            isPlaying = playback.isPlaying,
                            cornerRadiusDp = layout.albumArtCornerRadiusDp,
                            modifier = Modifier.size(200.dp)
                        )
                        TrackTitleRow(
                            title = track.title,
                            artist = track.artist,
                            formatLabel = if (layout.showFormatBadge) track.formatLabel else null,
                            hazeState = hazeState,
                            onMore = onOpenMoreOptions
                        )
                        VerdyScrubber(
                            positionMs = playback.positionMs,
                            durationMs = playback.durationMs,
                            scrubberStyle = layout.scrubberStyle,
                            showRemainingTime = layout.showRemainingTime,
                            accentColor = palette.accent,
                            onSeek = onSeek
                        )
                        TransportControlsRow(
                            isPlaying = playback.isPlaying,
                            shuffleEnabled = playback.shuffleEnabled,
                            repeatMode = playback.repeatMode,
                            style = layout.controlsLayoutStyle,
                            onPrevious = onSkipPrevious,
                            onPlayPause = onTogglePlayPause,
                            onNext = onSkipNext,
                            onToggleShuffle = onToggleShuffle,
                            onCycleRepeat = onCycleRepeat
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.56f)
                            .fillMaxHeight()
                    ) {
                        AppleMusicLyricsView(
                            lyrics = lyrics,
                            positionMs = playback.positionMs,
                            hazeState = hazeState,
                            onSeek = onSeek,
                            onOpenEditor = onOpenLyricsEditor,
                            onImportFile = onImportLyricsFile,
                            onOpenProviderSheet = onOpenLyricsProviderSheet,
                            onSearchInBrowser = onSearchLyricsInBrowser,
                            onAdjustOffsetMs = onAdjustLyricsOffset
                        )
                    }
                }
            } else {
                // Portrait Apple Music Layout
                AnimatedContent(
                    targetState = showLyrics,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "nowPlayingBody"
                ) { lyricsVisible ->
                    if (lyricsVisible) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Compact header with small artwork & title
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtwork(
                                    artUri = track.albumArtUri,
                                    contentDescription = track.title,
                                    cornerRadius = 10.dp,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.artist,
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                VerdyGlassContainer(
                                    hazeState = hazeState,
                                    shape = CircleShape,
                                    tintColor = Color.White.copy(alpha = 0.14f),
                                    onClick = onOpenMoreOptions,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreHoriz,
                                            contentDescription = "More",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            AppleMusicLyricsView(
                                lyrics = lyrics,
                                positionMs = playback.positionMs,
                                hazeState = hazeState,
                                onSeek = onSeek,
                                onOpenEditor = onOpenLyricsEditor,
                                onImportFile = onImportLyricsFile,
                                onOpenProviderSheet = onOpenLyricsProviderSheet,
                                onSearchInBrowser = onSearchLyricsInBrowser,
                                onAdjustOffsetMs = onAdjustLyricsOffset,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Spacer(Modifier.height(6.dp))

                            // Large centered album art with play/pause spring scale
                            AnimatedArtwork(
                                artUri = track.albumArtUri,
                                title = track.title,
                                isPlaying = playback.isPlaying,
                                cornerRadiusDp = layout.albumArtCornerRadiusDp,
                                modifier = Modifier
                                    .fillMaxWidth(layout.albumArtSizeFraction)
                                    .aspectRatio(1f)
                            )

                            Spacer(Modifier.height(14.dp))

                            TrackTitleRow(
                                title = track.title,
                                artist = track.artist,
                                formatLabel = if (layout.showFormatBadge) track.formatLabel else null,
                                hazeState = hazeState,
                                onMore = onOpenMoreOptions
                            )

                            Spacer(Modifier.height(12.dp))

                            VerdyScrubber(
                                positionMs = playback.positionMs,
                                durationMs = playback.durationMs,
                                scrubberStyle = layout.scrubberStyle,
                                showRemainingTime = layout.showRemainingTime,
                                accentColor = palette.accent,
                                onSeek = onSeek
                            )

                            Spacer(Modifier.height(8.dp))

                            TransportControlsRow(
                                isPlaying = playback.isPlaying,
                                shuffleEnabled = playback.shuffleEnabled,
                                repeatMode = playback.repeatMode,
                                style = layout.controlsLayoutStyle,
                                onPrevious = onSkipPrevious,
                                onPlayPause = onTogglePlayPause,
                                onNext = onSkipNext,
                                onToggleShuffle = onToggleShuffle,
                                onCycleRepeat = onCycleRepeat
                            )

                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Bottom 3-control action bar: Lyrics toggle, Audio Output/EQ, Queue
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerdyGlassContainer(
                    hazeState = hazeState,
                    shape = RoundedCornerShape(14.dp),
                    tintColor = if (showLyrics) Color.White.copy(alpha = 0.24f) else Color.Transparent,
                    onClick = { showLyrics = !showLyrics }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lyrics,
                        contentDescription = "Lyrics",
                        tint = if (showLyrics) Color.White else Color.White.copy(alpha = 0.68f),
                        modifier = Modifier
                            .padding(10.dp)
                            .size(22.dp)
                    )
                }

                IconButton(onClick = onOpenEqSheet) {
                    Icon(
                        imageVector = Icons.Rounded.Equalizer,
                        contentDescription = "Audio Output & EQ",
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = onOpenQueueSheet) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedArtwork(
    artUri: android.net.Uri?,
    title: String,
    isPlaying: Boolean,
    cornerRadiusDp: Float,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.86f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "artworkScale"
    )
    AlbumArtwork(
        artUri = artUri,
        contentDescription = title,
        cornerRadius = cornerRadiusDp.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isPlaying) 28.dp else 10.dp,
                shape = RoundedCornerShape(cornerRadiusDp.dp),
                ambientColor = Color.Black.copy(alpha = 0.6f),
                spotColor = Color.Black.copy(alpha = 0.6f)
            )
    )
}

@Composable
private fun TrackTitleRow(
    title: String,
    artist: String,
    formatLabel: String?,
    hazeState: dev.chrisbanes.haze.HazeState,
    onMore: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = artist,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (formatLabel != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = formatLabel,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        VerdyGlassContainer(
            hazeState = hazeState,
            shape = CircleShape,
            tintColor = Color.White.copy(alpha = 0.14f),
            onClick = onMore,
            modifier = Modifier.size(34.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "Track Options",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun TransportControlsRow(
    isPlaying: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    style: ControlsLayoutStyle,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (style == ControlsLayoutStyle.EXPANDED_WITH_SHUFFLE_REPEAT) {
            IconButton(onClick = onToggleShuffle, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (shuffleEnabled) Color.White else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        IconButton(onClick = onPrevious, modifier = Modifier.size(64.dp)) {
            Icon(
                imageVector = Icons.Rounded.FastRewind,
                contentDescription = "Previous",
                tint = Color.White,
                modifier = Modifier.size(if (style == ControlsLayoutStyle.COMPACT_MINIMAL) 34.dp else 42.dp)
            )
        }

        IconButton(onClick = onPlayPause, modifier = Modifier.size(78.dp)) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(if (style == ControlsLayoutStyle.COMPACT_MINIMAL) 46.dp else 56.dp)
            )
        }

        IconButton(onClick = onNext, modifier = Modifier.size(64.dp)) {
            Icon(
                imageVector = Icons.Rounded.FastForward,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier.size(if (style == ControlsLayoutStyle.COMPACT_MINIMAL) 34.dp else 42.dp)
            )
        }

        if (style == ControlsLayoutStyle.EXPANDED_WITH_SHUFFLE_REPEAT) {
            IconButton(onClick = onCycleRepeat, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Repeat",
                    tint = if (repeatMode != Player.REPEAT_MODE_OFF) Color.White else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
