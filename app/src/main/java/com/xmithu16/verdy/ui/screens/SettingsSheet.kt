package com.xmithu16.verdy.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xmithu16.verdy.data.local.SafFolderEntity
import com.xmithu16.verdy.data.model.AppSettings
import com.xmithu16.verdy.data.model.AppThemePreset
import com.xmithu16.verdy.data.model.ControlsLayoutStyle
import com.xmithu16.verdy.data.model.GlassMode
import com.xmithu16.verdy.data.model.LyricsAlignment
import com.xmithu16.verdy.data.model.MiniPlayerStyle
import com.xmithu16.verdy.data.model.PlayerLayoutConfig
import com.xmithu16.verdy.data.model.ScrubberStyle
import com.xmithu16.verdy.ui.theme.LocalVerdyPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndCustomizationSheet(
    settings: AppSettings,
    safFolders: List<SafFolderEntity>,
    onDismiss: () -> Unit,
    onSetGlassMode: (GlassMode) -> Unit,
    onSetThemePreset: (AppThemePreset) -> Unit,
    onUpdateLayout: ((PlayerLayoutConfig) -> PlayerLayoutConfig) -> Unit,
    onAddSafFolder: () -> Unit,
    onRemoveSafFolder: (String) -> Unit,
    onRescanLibrary: () -> Unit
) {
    val palette = LocalVerdyPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val layout = settings.layoutConfig

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Creator Attribution
            Column {
                Text("Verdy Settings & Studio", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Created by xMithu16 • 100% Free & Offline",
                    fontSize = 13.sp,
                    color = palette.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Glass Mode Toggle: Liquid Glass vs Material U3
            SectionTitle(Icons.Rounded.Tune, "Surface Material")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassMode.entries.forEach { mode ->
                    val selected = settings.glassMode == mode
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) palette.accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                            .clickable { onSetGlassMode(mode) }
                            .padding(12.dp)
                    ) {
                        Text(mode.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(mode.subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = 0.68f))
                    }
                }
            }

            // Theme Presets
            SectionTitle(Icons.Rounded.Palette, "Theme Preset")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppThemePreset.entries.forEach { preset ->
                    val selected = settings.themePreset == preset
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                            .clickable { onSetThemePreset(preset) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(preset.accentHex))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(preset.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // Player Layout Customization
            SectionTitle(Icons.Rounded.Tune, "Customize Player Layout")

            Text("Scrubber Style", fontSize = 13.sp, color = Color.White.copy(alpha = 0.78f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScrubberStyle.entries.forEach { style ->
                    FilterChip(
                        selected = layout.scrubberStyle == style,
                        onClick = { onUpdateLayout { it.copy(scrubberStyle = style) } },
                        label = { Text(style.label) }
                    )
                }
            }

            Text("Transport Controls", fontSize = 13.sp, color = Color.White.copy(alpha = 0.78f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ControlsLayoutStyle.entries.forEach { style ->
                    FilterChip(
                        selected = layout.controlsLayoutStyle == style,
                        onClick = { onUpdateLayout { it.copy(controlsLayoutStyle = style) } },
                        label = { Text(style.label) }
                    )
                }
            }

            Text("Mini-Player Style", fontSize = 13.sp, color = Color.White.copy(alpha = 0.78f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniPlayerStyle.entries.forEach { style ->
                    FilterChip(
                        selected = layout.miniPlayerStyle == style,
                        onClick = { onUpdateLayout { it.copy(miniPlayerStyle = style) } },
                        label = { Text(style.label) }
                    )
                }
            }

            Text("Lyrics Alignment", fontSize = 13.sp, color = Color.White.copy(alpha = 0.78f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LyricsAlignment.entries.forEach { align ->
                    FilterChip(
                        selected = layout.lyricsAlignment == align,
                        onClick = { onUpdateLayout { it.copy(lyricsAlignment = align) } },
                        label = { Text(align.label) }
                    )
                }
            }

            LabeledSlider(
                label = "Album Art Corner Radius (${layout.albumArtCornerRadiusDp.toInt()}dp)",
                value = layout.albumArtCornerRadiusDp,
                range = 6f..34f,
                accent = palette.accent,
                onValueChange = { v -> onUpdateLayout { it.copy(albumArtCornerRadiusDp = v) } }
            )
            LabeledSlider(
                label = "Album Art Size (${(layout.albumArtSizeFraction * 100).toInt()}%)",
                value = layout.albumArtSizeFraction,
                range = 0.65f..0.96f,
                accent = palette.accent,
                onValueChange = { v -> onUpdateLayout { it.copy(albumArtSizeFraction = v) } }
            )
            LabeledSlider(
                label = "Lyrics Font Size (${layout.lyricsFontSizeSp.toInt()}sp)",
                value = layout.lyricsFontSizeSp,
                range = 20f..36f,
                accent = palette.accent,
                onValueChange = { v -> onUpdateLayout { it.copy(lyricsFontSizeSp = v) } }
            )
            LabeledSlider(
                label = "Lyrics Depth Blur (${(layout.lyricsBlurIntensity * 100).toInt()}%)",
                value = layout.lyricsBlurIntensity,
                range = 0f..1.5f,
                accent = palette.accent,
                onValueChange = { v -> onUpdateLayout { it.copy(lyricsBlurIntensity = v) } }
            )
            LabeledSlider(
                label = "Fluid Mesh Speed (${String.format("%.1fx", layout.meshAnimationSpeed)})",
                value = layout.meshAnimationSpeed,
                range = 0.3f..2.0f,
                accent = palette.accent,
                onValueChange = { v -> onUpdateLayout { it.copy(meshAnimationSpeed = v) } }
            )

            ToggleRow("Show Audio Format Badge (FLAC/MP3)", layout.showFormatBadge) { v ->
                onUpdateLayout { it.copy(showFormatBadge = v) }
            }
            ToggleRow("Show Remaining Time (-m:ss)", layout.showRemainingTime) { v ->
                onUpdateLayout { it.copy(showRemainingTime = v) }
            }
            ToggleRow("Show Mini-Player Next Button", layout.showMiniPlayerNextButton) { v ->
                onUpdateLayout { it.copy(showMiniPlayerNextButton = v) }
            }
            ToggleRow("Show Bottom Bar Labels", layout.showBottomBarLabels) { v ->
                onUpdateLayout { it.copy(showBottomBarLabels = v) }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // Local Library Folders (SAF)
            SectionTitle(Icons.Rounded.FolderOpen, "Local Music Folders")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onAddSafFolder, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Folder")
                }
                OutlinedButton(onClick = onRescanLibrary, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rescan")
                }
            }
            safFolders.forEach { folder ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(folder.displayName, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { onRemoveSafFolder(folder.treeUri) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = Color.White.copy(alpha = 0.7f))
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // Privacy Policy & Open-Source Credits
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showPrivacyDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Privacy Policy")
                }
                OutlinedButton(
                    onClick = { showCreditsDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Credits")
                }
            }

            // Creator footer
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Verdy Music Player", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Created by xMithu16", fontSize = 13.sp, color = palette.accent, fontWeight = FontWeight.SemiBold)
                Text(
                    "100% Free • Offline-Only • Zero Data Stolen",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent) },
            title = { Text("Verdy Privacy Policy") },
            text = {
                Text(
                    "Verdy is created by xMithu16 as a 100% free, offline-first music player.\n\n" +
                        "• Zero Internet Permission: Verdy does NOT declare android.permission.INTERNET in its manifest. It is physically incapable of sending any network requests.\n" +
                        "• Zero Data Collection: No analytics, no crash trackers, no ads, no accounts, and zero personal data stolen or shared.\n" +
                        "• Local Only: Your audio files, playlists, equalizer settings, and lyrics live strictly on your device in local Room & DataStore storage.\n" +
                        "• Optional Browser Search: Tapping 'Search Online in Browser' opens your device's external web browser for LRCLIB, Better Lyrics, YouLyPlus, or lrc.red."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }

    if (showCreditsDialog) {
        AlertDialog(
            onDismissRequest = { showCreditsDialog = false },
            icon = { Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.accent) },
            title = { Text("Credits & Open Source") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Created by xMithu16", fontWeight = FontWeight.Bold, color = palette.accent)
                    Text("• Kanaiya-rgb/Dhvani-Music — Multi-point mesh gradient, Ambient Cinema mode & kinetic lyrics inspiration.")
                    Text("• MrDemonc/Lune — Zero-INTERNET offline privacy architecture, Material 3 Expressive & 10-band EQ/DSP.")
                    Text("• chrisbanes/haze — Haze 2 (haze, haze-blur, haze-blur-material3, haze-glass).")
                    Text("• bilalgursen/liquid-glass — Liquid Glass refracting lens & spring physics design inspiration.")
                    Text("• Lyrics Ecosystem — LRCLIB, Better Lyrics, YouLyPlus, lrc.red.")
                    Text("• Jetpack Compose, AndroidX Media3, Room, Palette & Coil.")
                }
            },
            confirmButton = {
                TextButton(onClick = { showCreditsDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SectionTitle(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = LocalVerdyPalette.current.accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
