package com.xmithu16.verdy.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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

/**
 * Verdy Hub screen opened from the top-right profile/avatar button (inspired by Screenshot 5, zero 3P branding).
 */
@Composable
fun VerdyHubScreen(
    trackCount: Int,
    playlistCount: Int,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEqSheet: () -> Unit,
    onPlayDemoTrack: () -> Unit
) {
    val palette = LocalVerdyPalette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text("Verdy Hub", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        // Futuristic Verdy Pass Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF1A1D26), Color(0xFF101218))
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(palette.accent, Color(0xFF5E8BFF)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("V", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("xMithu16 • Verdy", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        text = "$trackCount tracks • $playlistCount playlists",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.70f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "100% OFFLINE • ZERO TELEMETRY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent
                    )
                }
            }
        }

        Text("What you want to do?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF16171E))
                    .clickable(onClick = onOpenSettings)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                Text("Open settings", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF16171E))
                    .clickable(onClick = onOpenEqSheet)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = palette.accent, modifier = Modifier.size(24.dp))
                Text("Audio Lab & EQ", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        }

        // Demo Track Tester Card (great for testing Now Playing, Fluid Mesh & Lyrics without local files)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF16171E))
                .clickable(onClick = onPlayDemoTrack)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.accent)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Play Built-in Demo Track", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "Tests offline audio, live mesh gradient & word-synced TTML lyrics",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }

        // Lyrics Ecosystem Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF3E2228), Color(0xFF202A3A))
                    )
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Synced Lyrics Engine", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "Supports LRCLIB, Better Lyrics, YouLyPlus & lrc.red formats",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }

        Spacer(Modifier.height(120.dp))
    }
}

/**
 * Full-screen Rounded Android Settings page (inspired by Screenshot 6).
 */
@Composable
fun VerdySettingsScreen(
    settings: AppSettings,
    safFolders: List<SafFolderEntity>,
    onBack: () -> Unit,
    onOpenEqSheet: () -> Unit,
    onPlayDemoTrack: () -> Unit,
    onSetGlassMode: (GlassMode) -> Unit,
    onSetThemePreset: (AppThemePreset) -> Unit,
    onUpdateLayout: ((PlayerLayoutConfig) -> PlayerLayoutConfig) -> Unit,
    onAddSafFolder: () -> Unit,
    onRemoveSafFolder: (String) -> Unit,
    onRescanLibrary: () -> Unit
) {
    val palette = LocalVerdyPalette.current
    val layout = settings.layoutConfig

    var searchQuery by remember { mutableStateOf("") }
    var expandCustomisation by remember { mutableStateOf(true) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Search Settings bar + Back & Avatar (matching Screenshot 6)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search settings", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(50),
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text("V", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // Audio Stuff Section (2-column rounded cards with geometric Canvas accents)
        Text("Audio Stuff", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.72f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(104.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF16171E))
                    .clickable(onClick = onOpenEqSheet)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Color(0xFF4CAF50).copy(alpha = 0.35f),
                        topLeft = Offset(size.width * 0.62f, -12f),
                        size = Size(14.dp.toPx(), 64.dp.toPx()),
                        cornerRadius = CornerRadius(20f, 20f)
                    )
                    drawRoundRect(
                        color = Color(0xFF4CAF50).copy(alpha = 0.28f),
                        topLeft = Offset(size.width * 0.76f, -4f),
                        size = Size(14.dp.toPx(), 82.dp.toPx()),
                        cornerRadius = CornerRadius(20f, 20f)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Rounded.Equalizer, contentDescription = null, tint = Color.White)
                    Text("Audio Lab", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(104.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF16171E))
                    .clickable(onClick = onPlayDemoTrack)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFF7C6CF0).copy(alpha = 0.26f),
                        radius = 48.dp.toPx(),
                        center = Offset(size.width * 0.92f, size.height * 0.55f)
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                    Text("Play Demo", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Full-width Audio Quality card with waveform bars
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF16171E))
                .clickable(onClick = onOpenEqSheet)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val heights = listOf(18f, 34f, 48f, 28f, 56f, 40f, 24f)
                heights.forEachIndexed { idx, h ->
                    val x = size.width - 140.dp.toPx() + idx * 16.dp.toPx()
                    drawRoundRect(
                        color = Color(0xFF457B9D).copy(alpha = 0.35f),
                        topLeft = Offset(x, (size.height - h.dp.toPx()) / 2f),
                        size = Size(8.dp.toPx(), h.dp.toPx()),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White)
                Text("Audio Quality & 10-Band EQ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        // App Behaviour and Looks
        Text("App Behaviour and Looks", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.72f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF16171E))
                .clickable { expandCustomisation = !expandCustomisation }
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = Color(0xFF2B4C3B).copy(alpha = 0.45f),
                    radius = 52.dp.toPx(),
                    center = Offset(size.width * 0.88f, 20.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFE06C75).copy(alpha = 0.45f),
                    radius = 12.dp.toPx(),
                    center = Offset(size.width * 0.74f, 44.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFF61AFEF).copy(alpha = 0.45f),
                    radius = 10.dp.toPx(),
                    center = Offset(size.width * 0.86f, 64.dp.toPx())
                )
            }
            Column(modifier = Modifier.padding(18.dp)) {
                Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color.White)
                Spacer(Modifier.height(10.dp))
                Text("Customisation & Liquid Glass", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    text = "${settings.glassMode.label} • ${settings.themePreset.label}",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }

        AnimatedVisibility(visible = expandCustomisation) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF14151B))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Surface Material (Liquid Glass / Material U3)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                                .background(if (selected) palette.accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                .clickable { onSetGlassMode(mode) }
                                .padding(12.dp)
                        ) {
                            Text(mode.label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(mode.subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = 0.68f))
                        }
                    }
                }

                Text("Theme Preset", fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
                                .background(if (selected) palette.accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                .clickable { onSetThemePreset(preset) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.accentHex))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(preset.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Text("Scrubber Style", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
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

                Text("Transport Controls", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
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

                Text("Mini-Player & Lyrics Alignment", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniPlayerStyle.entries.forEach { style ->
                        FilterChip(
                            selected = layout.miniPlayerStyle == style,
                            onClick = { onUpdateLayout { it.copy(miniPlayerStyle = style) } },
                            label = { Text(style.label) }
                        )
                    }
                    LyricsAlignment.entries.forEach { align ->
                        FilterChip(
                            selected = layout.lyricsAlignment == align,
                            onClick = { onUpdateLayout { it.copy(lyricsAlignment = align) } },
                            label = { Text(align.label) }
                        )
                    }
                }

                SettingSlider("Album Art Radius (${layout.albumArtCornerRadiusDp.toInt()}dp)", layout.albumArtCornerRadiusDp, 6f..34f, palette.accent) { v ->
                    onUpdateLayout { it.copy(albumArtCornerRadiusDp = v) }
                }
                SettingSlider("Album Art Size (${(layout.albumArtSizeFraction * 100).toInt()}%)", layout.albumArtSizeFraction, 0.65f..0.96f, palette.accent) { v ->
                    onUpdateLayout { it.copy(albumArtSizeFraction = v) }
                }
                SettingSlider("Lyrics Font Size (${layout.lyricsFontSizeSp.toInt()}sp)", layout.lyricsFontSizeSp, 20f..36f, palette.accent) { v ->
                    onUpdateLayout { it.copy(lyricsFontSizeSp = v) }
                }
                SettingSlider("Lyrics Depth Blur (${(layout.lyricsBlurIntensity * 100).toInt()}%)", layout.lyricsBlurIntensity, 0f..1.5f, palette.accent) { v ->
                    onUpdateLayout { it.copy(lyricsBlurIntensity = v) }
                }
                SettingSlider("Fluid Mesh Speed (${String.format("%.1fx", layout.meshAnimationSpeed)})", layout.meshAnimationSpeed, 0.3f..2.0f, palette.accent) { v ->
                    onUpdateLayout { it.copy(meshAnimationSpeed = v) }
                }

                SettingToggle("Show Format Badge (FLAC/AAC)", layout.showFormatBadge) { v ->
                    onUpdateLayout { it.copy(showFormatBadge = v) }
                }
                SettingToggle("Show Remaining Time (-m:ss)", layout.showRemainingTime) { v ->
                    onUpdateLayout { it.copy(showRemainingTime = v) }
                }
                SettingToggle("Show Mini-Player Next Button", layout.showMiniPlayerNextButton) { v ->
                    onUpdateLayout { it.copy(showMiniPlayerNextButton = v) }
                }
                SettingToggle("Show Bottom Bar Labels", layout.showBottomBarLabels) { v ->
                    onUpdateLayout { it.copy(showBottomBarLabels = v) }
                }
            }
        }

        // Local Music Folders (SAF)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF16171E))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = palette.accent)
                Spacer(Modifier.width(8.dp))
                Text("Local Music Folders (SAF)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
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
        }

        // Privacy Policy & Credits
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(onClick = { showPrivacyDialog = true }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Privacy Policy")
            }
            OutlinedButton(onClick = { showCreditsDialog = true }, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Credits")
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF16171E))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Verdy Music Player", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Created by xMithu16", fontSize = 13.sp, color = palette.accent, fontWeight = FontWeight.SemiBold)
            Text("100% Free • Offline-Only • Zero Data Stolen", fontSize = 11.sp, color = Color.White.copy(alpha = 0.65f))
        }

        Spacer(Modifier.height(140.dp))
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent) },
            title = { Text("Verdy Privacy Policy") },
            text = {
                Text(
                    "Verdy is created by xMithu16 as a 100% free, offline-first music player.\n\n" +
                        "• Zero Internet Permission: Verdy does NOT declare android.permission.INTERNET in its manifest.\n" +
                        "• Zero Data Collection: No analytics, no trackers, no ads, no accounts, and zero personal data stolen.\n" +
                        "• Local Only: Your audio files, playlists, equalizer settings, and lyrics stay strictly on your device."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") } }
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
            confirmButton = { TextButton(onClick = { showCreditsDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun SettingSlider(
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
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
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
