package com.xmithu16.verdy.ui.sheets

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xmithu16.verdy.data.model.LyricsProviderSource
import com.xmithu16.verdy.data.model.Track
import com.xmithu16.verdy.lyrics.LyricsDocument
import com.xmithu16.verdy.ui.components.AlbumArtwork
import com.xmithu16.verdy.ui.theme.LocalVerdyPalette

/**
 * Futuristic rounded Track & Lyrics More Options sheet (inspired by Screenshot 4).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreOptionsSheet(
    track: Track,
    lyrics: LyricsDocument?,
    preferredProvider: LyricsProviderSource,
    onDismiss: () -> Unit,
    onEditLyrics: () -> Unit,
    onImportLyrics: () -> Unit,
    onOpenLyricsProvider: () -> Unit,
    onSearchInBrowser: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onOpenEqSheet: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalVerdyPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var currentVol by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol)
    }

    val cardBg = Color(0xFF1A1B22)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0E0F14),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Track Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtwork(
                    artUri = track.albumArtUri,
                    contentDescription = track.title,
                    cornerRadius = 12.dp,
                    modifier = Modifier.size(50.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "by ${track.artist} on ${track.album}",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.64f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2-Column Grid: Edit Lyrics | Import .ttml/.lrc
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MoreGridCard(
                    icon = Icons.Rounded.Edit,
                    title = "Edit lyrics",
                    bgColor = cardBg,
                    onClick = {
                        onDismiss()
                        onEditLyrics()
                    },
                    modifier = Modifier.weight(1f)
                )
                MoreGridCard(
                    icon = Icons.Rounded.FileOpen,
                    title = "Import .ttml/.lrc",
                    bgColor = cardBg,
                    onClick = {
                        onDismiss()
                        onImportLyrics()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Full-width Pill Rows: Lyrics Provider, Lyrics Offset, Search Browser
            MorePillRow(
                icon = Icons.Rounded.Lyrics,
                title = "Lyrics provider",
                trailing = lyrics?.provider?.displayName ?: preferredProvider.displayName,
                bgColor = cardBg,
                onClick = {
                    onDismiss()
                    onOpenLyricsProvider()
                }
            )

            val offset = lyrics?.offsetMs ?: 0L
            MorePillRow(
                icon = Icons.Rounded.FastForward,
                title = "Lyrics offset",
                trailing = "${if (offset >= 0) "+" else ""}${offset} ms",
                bgColor = cardBg,
                onClick = {
                    onDismiss()
                    onOpenLyricsProvider()
                }
            )

            MorePillRow(
                icon = Icons.Rounded.Public,
                title = "Search LRCLIB / Better Lyrics / YouLyPlus",
                trailing = "",
                bgColor = cardBg,
                onClick = {
                    onDismiss()
                    onSearchInBrowser()
                }
            )

            // 2-Column Grid: Add to playlist | Equalizer & DSP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MoreGridCard(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    title = "Add to playlist",
                    bgColor = cardBg,
                    onClick = {
                        onDismiss()
                        onAddToPlaylist()
                    },
                    modifier = Modifier.weight(1f)
                )
                MoreGridCard(
                    icon = Icons.Rounded.Equalizer,
                    title = "Equalizer & Sleep",
                    bgColor = cardBg,
                    onClick = {
                        onDismiss()
                        onOpenEqSheet()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Volume Control Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardBg)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Device Output Volume", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Slider(
                    value = currentVol,
                    onValueChange = { v ->
                        currentVol = v
                        val target = (v * maxVol).toInt().coerceIn(0, maxVol)
                        runCatching { audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = palette.accent
                    )
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MoreGridCard(
    icon: ImageVector,
    title: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(22.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

@Composable
private fun MorePillRow(
    icon: ImageVector,
    title: String,
    trailing: String,
    bgColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White, modifier = Modifier.weight(1f))
        if (trailing.isNotBlank()) {
            Text(trailing, fontSize = 12.sp, color = Color.White.copy(alpha = 0.62f))
        }
    }
}
