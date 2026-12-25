package com.xmithu16.verdy.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xmithu16.verdy.data.model.MiniPlayerStyle
import com.xmithu16.verdy.data.model.Track
import com.xmithu16.verdy.ui.theme.LocalAppSettings
import com.xmithu16.verdy.ui.theme.LocalVerdyPalette
import dev.chrisbanes.haze.HazeState

enum class VerdyTab(val label: String, val icon: ImageVector) {
    LIBRARY("Library", Icons.Rounded.LibraryMusic),
    PLAYLISTS("Playlists", Icons.AutoMirrored.Rounded.QueueMusic),
    SEARCH("Search", Icons.Rounded.Search)
}

@Composable
fun FloatingMiniPlayer(
    track: Track,
    isPlaying: Boolean,
    hazeState: HazeState?,
    onExpand: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = LocalAppSettings.current.layoutConfig
    val isFloatingPill = layout.miniPlayerStyle == MiniPlayerStyle.FLOATING_PILL
    val horizontalPad = if (isFloatingPill) 16.dp else 0.dp
    val shape = if (isFloatingPill) RoundedCornerShape(24.dp) else RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    VerdyGlassContainer(
        hazeState = hazeState,
        shape = shape,
        tintColor = Color(0xFF1A1C26).copy(alpha = 0.56f),
        blurRadius = 30.dp,
        useRefractionGlass = true,
        onClick = onExpand,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPad)
            .shadow(16.dp, shape, ambientColor = Color.Black.copy(alpha = 0.6f))
            .pointerInput(track.id) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, dragAmount -> dragX += dragAmount },
                    onDragEnd = {
                        if (dragX < -75f) onSkipNext()
                        else if (dragX > 75f) onSkipPrevious()
                        dragX = 0f
                    },
                    onDragCancel = { dragX = 0f }
                )
            }
            .pointerInput(track.id) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount -> dragY += dragAmount },
                    onDragEnd = {
                        if (dragY < -55f) onExpand()
                        dragY = 0f
                    },
                    onDragCancel = { dragY = 0f }
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                artUri = track.albumArtUri,
                contentDescription = track.title,
                cornerRadius = 12.dp,
                modifier = Modifier.size(46.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    color = Color.White.copy(alpha = 0.70f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            if (layout.showMiniPlayerNextButton) {
                IconButton(onClick = onSkipNext, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FrostedBottomNavBar(
    currentTab: VerdyTab,
    hazeState: HazeState?,
    onSelectTab: (VerdyTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVerdyPalette.current
    val showLabels = LocalAppSettings.current.layoutConfig.showBottomBarLabels
    val dockShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        VerdyGlassContainer(
            hazeState = hazeState,
            shape = dockShape,
            tintColor = Color(0xFF14161E).copy(alpha = 0.62f),
            blurRadius = 32.dp,
            useRefractionGlass = true,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(20.dp, dockShape, ambientColor = Color.Black.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerdyTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                        label = "tabPill"
                    )
                    val contentColor = if (selected) palette.accent else Color.White.copy(alpha = 0.68f)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(22.dp)
                        )
                        if (showLabels) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = if (selected) Color.White else contentColor,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
