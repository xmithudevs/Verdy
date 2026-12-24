package com.xmithu16.verdy.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.xmithu16.verdy.data.model.AudioDspState
import com.xmithu16.verdy.data.model.EqPreset
import com.xmithu16.verdy.data.model.LyricsProviderSource
import com.xmithu16.verdy.data.model.Track
import com.xmithu16.verdy.lyrics.LyricsDocument
import com.xmithu16.verdy.ui.components.AlbumArtwork
import com.xmithu16.verdy.ui.components.formatDuration
import com.xmithu16.verdy.ui.theme.LocalVerdyPalette
import com.xmithu16.verdy.ui.theme.TabularTimestampStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EqAndAudioSheet(
    dspState: AudioDspState,
    sleepTimerRemainingMs: Long,
    onDismiss: () -> Unit,
    onToggleEq: (Boolean) -> Unit,
    onSelectPreset: (EqPreset) -> Unit,
    onBandChange: (Int, Float) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onLoudnessChange: (Int) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSetSleepTimer: (Int) -> Unit
) {
    val palette = LocalVerdyPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceElevated,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = palette.accent)
                    Spacer(Modifier.width(8.dp))
                    Text("Audio & 10-Band EQ", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Switch(checked = dspState.eqEnabled, onCheckedChange = onToggleEq)
            }

            Spacer(Modifier.height(12.dp))

            // Presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EqPreset.PRESETS.forEach { preset ->
                    FilterChip(
                        selected = dspState.presetName == preset.name,
                        onClick = { onSelectPreset(preset) },
                        label = { Text(preset.name) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // 10-band EQ sliders
            EqPreset.FREQUENCIES.forEachIndexed { idx, freq ->
                val db = dspState.bandLevelsDb.getOrElse(idx) { 0f }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${freq}Hz",
                        style = TabularTimestampStyle,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.width(50.dp)
                    )
                    Slider(
                        value = db,
                        onValueChange = { onBandChange(idx, it) },
                        valueRange = -12f..12f,
                        enabled = dspState.eqEnabled,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = palette.accent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${if (db >= 0) "+" else ""}${db.toInt()}dB",
                        style = TabularTimestampStyle,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.width(46.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("Bass Boost (${dspState.bassBoostStrength / 10}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Slider(
                value = dspState.bassBoostStrength.toFloat(),
                onValueChange = { onBassBoostChange(it.toInt()) },
                valueRange = 0f..1000f,
                enabled = dspState.eqEnabled,
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
            )

            Text("Loudness Enhancer (${dspState.loudnessGainMb / 10}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Slider(
                value = dspState.loudnessGainMb.toFloat(),
                onValueChange = { onLoudnessChange(it.toInt()) },
                valueRange = 0f..1000f,
                enabled = dspState.eqEnabled,
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
            )

            Spacer(Modifier.height(10.dp))
            Text("Playback Speed (${String.format("%.2fx", dspState.playbackSpeed)})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                    FilterChip(
                        selected = kotlin.math.abs(dspState.playbackSpeed - spd) < 0.01f,
                        onClick = { onSpeedChange(spd) },
                        label = { Text("${spd}x") }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                val timerText = if (sleepTimerRemainingMs > 0L) {
                    "Sleep Timer (${formatDuration(sleepTimerRemainingMs)} remaining)"
                } else {
                    "Sleep Timer (Gradual Fade-out)"
                }
                Text(timerText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0 to "Off", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "60m").forEach { (mins, label) ->
                    FilterChip(
                        selected = if (mins == 0) sleepTimerRemainingMs <= 0L else false,
                        onClick = { onSetSleepTimer(mins) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueSheet(
    queue: List<Track>,
    currentIndex: Int,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    onDismiss: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit
) {
    val palette = LocalVerdyPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceElevated,
        contentColor = Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Playing Next (${queue.size})", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (shuffleEnabled) palette.accent else Color.White.copy(alpha = 0.5f)
                        )
                    }
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            tint = if (repeatMode != Player.REPEAT_MODE_OFF) palette.accent else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(queue) { index, track ->
                    val isCurrent = index == currentIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isCurrent) palette.accent.copy(alpha = 0.16f) else Color.Transparent)
                            .clickable { onSelectIndex(index) }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArtwork(
                            artUri = track.albumArtUri,
                            contentDescription = track.title,
                            cornerRadius = 8.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCurrent) palette.accent else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isCurrent) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = palette.accent)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsProviderAndEditorSheet(
    track: Track,
    currentLyrics: LyricsDocument?,
    preferredProvider: LyricsProviderSource,
    cachedProviders: List<LyricsProviderSource>,
    openEditorDirectly: Boolean,
    onDismiss: () -> Unit,
    onSelectProvider: (LyricsProviderSource) -> Unit,
    onSaveLyrics: (LyricsProviderSource, String, Long) -> Unit,
    onImportFile: () -> Unit,
    onSearchInBrowser: (LyricsProviderSource) -> Unit
) {
    val palette = LocalVerdyPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedProvider by remember(preferredProvider) { mutableStateOf(preferredProvider) }
    var rawText by remember(currentLyrics) { mutableStateOf(currentLyrics?.rawContent ?: "") }
    var offsetMs by remember(currentLyrics) { mutableStateOf(currentLyrics?.offsetMs ?: 0L) }
    var showEditor by remember { mutableStateOf(openEditorDirectly) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceElevated,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Lyrics Sources & Sync Editor",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${track.title} — ${track.artist}",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.70f)
            )

            // Provider selection (LRCLIB, Better Lyrics, YouLyPlus, lrc.red, Auto Local)
            Text("Select Lyrics Provider", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            LyricsProviderSource.entries.forEach { provider ->
                val isSelected = selectedProvider == provider
                val hasCached = provider in cachedProviders
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) palette.accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f))
                        .clickable {
                            selectedProvider = provider
                            onSelectProvider(provider)
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(provider.displayName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(
                            text = if (hasCached) "${provider.description} • Cached offline" else provider.description,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    if (provider.webSearchBaseUrl != null) {
                        IconButton(onClick = { onSearchInBrowser(provider) }) {
                            Icon(Icons.Rounded.Public, contentDescription = "Open in Browser", tint = Color.White.copy(alpha = 0.8f))
                        }
                    }
                    if (isSelected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = palette.accent)
                    }
                }
            }

            // Timing offset in ms
            Text("Timing Offset (ms)", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = { offsetMs -= 100L }) { Text("-100") }
                OutlinedButton(onClick = { offsetMs -= 10L }) { Text("-10") }
                Text(
                    text = "${if (offsetMs >= 0) "+" else ""}${offsetMs} ms",
                    style = TabularTimestampStyle,
                    fontSize = 14.sp
                )
                OutlinedButton(onClick = { offsetMs += 10L }) { Text("+10") }
                OutlinedButton(onClick = { offsetMs += 100L }) { Text("+100") }
            }

            // Import & Edit controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onImportFile,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.FileOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Import .ttml/.lrc")
                }
                OutlinedButton(
                    onClick = { showEditor = !showEditor },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (showEditor) "Hide Editor" else "Edit Raw Lyrics")
                }
            }

            if (showEditor) {
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("TTML / ELRC / LRC / Plain Lyrics") },
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    onSaveLyrics(selectedProvider, rawText, offsetMs)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Lyrics & Timing", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
