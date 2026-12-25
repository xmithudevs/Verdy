package com.xmithu16.verdy

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.xmithu16.verdy.data.model.LyricsProviderSource
import com.xmithu16.verdy.data.model.Track
import com.xmithu16.verdy.ui.components.FloatingMiniPlayer
import com.xmithu16.verdy.ui.components.FrostedBottomNavBar
import com.xmithu16.verdy.ui.components.VerdyTab
import com.xmithu16.verdy.ui.nowplaying.NowPlayingScreen
import com.xmithu16.verdy.ui.screens.LibraryTab
import com.xmithu16.verdy.ui.screens.PlaylistsTab
import com.xmithu16.verdy.ui.screens.SearchTab
import com.xmithu16.verdy.ui.screens.VerdyHubScreen
import com.xmithu16.verdy.ui.screens.VerdySettingsScreen
import com.xmithu16.verdy.ui.sheets.EqAndAudioSheet
import com.xmithu16.verdy.ui.sheets.LyricsProviderAndEditorSheet
import com.xmithu16.verdy.ui.sheets.MoreOptionsSheet
import com.xmithu16.verdy.ui.sheets.QueueSheet
import com.xmithu16.verdy.ui.theme.LocalVerdyPalette
import com.xmithu16.verdy.ui.theme.VerdyTheme
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

private enum class OverlayPage { NONE, HUB, SETTINGS }

class MainActivity : ComponentActivity() {

    private val viewModel: VerdyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VerdyRoot(viewModel = viewModel)
        }
    }
}

@Composable
private fun VerdyRoot(viewModel: VerdyViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val swatches by viewModel.swatches.collectAsState()
    val playback by viewModel.playbackState.collectAsState()
    val tracks by viewModel.tracks.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val selectedPlaylist by viewModel.selectedPlaylist.collectAsState()
    val selectedPlaylistTracks by viewModel.selectedPlaylistTracks.collectAsState()
    val safFolders by viewModel.safFolders.collectAsState()
    val currentLyrics by viewModel.currentLyrics.collectAsState()
    val cachedProviders by viewModel.cachedProviders.collectAsState()
    val dspState by viewModel.dspState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) viewModel.scanLibrary()
    }

    val safFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) viewModel.addSafFolder(uri)
    }

    val importLyricsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importLyricsFromUri(uri)
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            viewModel.scanLibrary()
        } else {
            permissionLauncher.launch(audioPermission)
        }
    }

    var currentTab by remember { mutableStateOf(VerdyTab.LIBRARY) }
    var overlayPage by remember { mutableStateOf(OverlayPage.NONE) }
    var nowPlayingExpanded by remember { mutableStateOf(false) }

    var showEqSheet by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showMoreOptionsSheet by remember { mutableStateOf(false) }
    var showLyricsSheet by remember { mutableStateOf(false) }
    var openLyricsEditorDirectly by remember { mutableStateOf(false) }
    var trackForPlaylistPicker by remember { mutableStateOf<Track?>(null) }

    BackHandler(enabled = nowPlayingExpanded || overlayPage != OverlayPage.NONE) {
        when {
            nowPlayingExpanded -> nowPlayingExpanded = false
            overlayPage == OverlayPage.SETTINGS -> overlayPage = OverlayPage.NONE
            overlayPage == OverlayPage.HUB -> overlayPage = OverlayPage.NONE
        }
    }

    val openBrowserForLyrics: (LyricsProviderSource) -> Unit = { provider ->
        val t = playback.currentTrack
        val base = provider.webSearchBaseUrl ?: "https://lrclib.net/search/"
        val query = if (t != null) Uri.encode("${t.title} ${t.artist}") else ""
        val url = if (provider == LyricsProviderSource.LRCLIB) "$base$query" else base
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    VerdyTheme(settings = settings, swatches = swatches) {
        val palette = LocalVerdyPalette.current
        val hazeState = rememberHazeState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
        ) {
            // Main Content Layer (captured by Haze 2 for live frosted glass mini-player & floating dock)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState)
            ) {
                when (overlayPage) {
                    OverlayPage.HUB -> VerdyHubScreen(
                        trackCount = tracks.size,
                        playlistCount = playlists.size,
                        onBack = { overlayPage = OverlayPage.NONE },
                        onOpenSettings = { overlayPage = OverlayPage.SETTINGS },
                        onOpenEqSheet = { showEqSheet = true },
                        onPlayDemoTrack = {
                            viewModel.playDemoTrack()
                            nowPlayingExpanded = true
                        }
                    )

                    OverlayPage.SETTINGS -> VerdySettingsScreen(
                        settings = settings,
                        safFolders = safFolders,
                        onBack = { overlayPage = OverlayPage.NONE },
                        onOpenEqSheet = { showEqSheet = true },
                        onPlayDemoTrack = {
                            viewModel.playDemoTrack()
                            nowPlayingExpanded = true
                        },
                        onSetGlassMode = { viewModel.setGlassMode(it) },
                        onSetThemePreset = { viewModel.setThemePreset(it) },
                        onUpdateLayout = { viewModel.updateLayoutConfig(it) },
                        onAddSafFolder = { safFolderLauncher.launch(null) },
                        onRemoveSafFolder = { viewModel.removeSafFolder(it) },
                        onRescanLibrary = { viewModel.scanLibrary() }
                    )

                    OverlayPage.NONE -> {
                        when (currentTab) {
                            VerdyTab.LIBRARY -> LibraryTab(
                                tracks = tracks,
                                currentTrackId = playback.currentTrack?.id,
                                hasPermission = hasPermission,
                                onRequestPermission = { permissionLauncher.launch(audioPermission) },
                                onAddSafFolder = { safFolderLauncher.launch(null) },
                                onPlayTrack = { list, idx -> viewModel.playbackController.playQueue(list, idx) },
                                onPlayDemoTrack = {
                                    viewModel.playDemoTrack()
                                    nowPlayingExpanded = true
                                },
                                onShuffleAll = {
                                    if (tracks.isNotEmpty()) {
                                        viewModel.playbackController.playQueue(tracks.shuffled(), 0)
                                    }
                                },
                                onOpenSettings = { overlayPage = OverlayPage.SETTINGS },
                                onOpenHub = { overlayPage = OverlayPage.HUB },
                                onAddToPlaylist = { trackForPlaylistPicker = it }
                            )

                            VerdyTab.PLAYLISTS -> PlaylistsTab(
                                playlists = playlists,
                                selectedPlaylistTracks = selectedPlaylistTracks,
                                selectedPlaylist = selectedPlaylist,
                                currentTrackId = playback.currentTrack?.id,
                                onSelectPlaylist = { viewModel.selectPlaylist(it) },
                                onCreatePlaylist = { viewModel.createPlaylist(it) },
                                onDeletePlaylist = { viewModel.deletePlaylist(it) },
                                onPlayTrack = { list, idx -> viewModel.playbackController.playQueue(list, idx) },
                                onOpenSettings = { overlayPage = OverlayPage.SETTINGS }
                            )

                            VerdyTab.SEARCH -> SearchTab(
                                tracks = tracks,
                                currentTrackId = playback.currentTrack?.id,
                                onPlayTrack = { list, idx -> viewModel.playbackController.playQueue(list, idx) },
                                onAddToPlaylist = { trackForPlaylistPicker = it },
                                onOpenSettings = { overlayPage = OverlayPage.SETTINGS }
                            )
                        }
                    }
                }
            }

            // Floating Mini-Player + Floating Frosted-Glass Pill Dock
            Column(
                modifier = Modifier.align(Alignment.BottomCenter),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                playback.currentTrack?.let { current ->
                    FloatingMiniPlayer(
                        track = current,
                        isPlaying = playback.isPlaying,
                        hazeState = hazeState,
                        onExpand = { nowPlayingExpanded = true },
                        onTogglePlayPause = { viewModel.playbackController.togglePlayPause() },
                        onSkipNext = { viewModel.playbackController.skipNext() },
                        onSkipPrevious = { viewModel.playbackController.skipPrevious() }
                    )
                }

                FrostedBottomNavBar(
                    currentTab = currentTab,
                    hazeState = hazeState,
                    onSelectTab = {
                        overlayPage = OverlayPage.NONE
                        currentTab = it
                    }
                )
            }

            // Full-Screen Now Playing Sheet
            AnimatedVisibility(
                visible = nowPlayingExpanded && playback.currentTrack != null,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                val trackId = playback.currentTrack?.id ?: -1L
                NowPlayingScreen(
                    playback = playback,
                    swatches = swatches,
                    lyrics = currentLyrics,
                    isFavorite = trackId in favoriteIds,
                    onToggleFavorite = { viewModel.toggleFavorite(trackId) },
                    onDismiss = { nowPlayingExpanded = false },
                    onTogglePlayPause = { viewModel.playbackController.togglePlayPause() },
                    onSkipNext = { viewModel.playbackController.skipNext() },
                    onSkipPrevious = { viewModel.playbackController.skipPrevious() },
                    onSeek = { viewModel.playbackController.seekTo(it) },
                    onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                    onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                    onOpenEqSheet = { showEqSheet = true },
                    onOpenQueueSheet = { showQueueSheet = true },
                    onOpenMoreOptions = { showMoreOptionsSheet = true },
                    onOpenLyricsEditor = {
                        openLyricsEditorDirectly = true
                        showLyricsSheet = true
                    },
                    onImportLyricsFile = {
                        importLyricsLauncher.launch(arrayOf("text/*", "application/ttml+xml", "application/xml", "*/*"))
                    },
                    onOpenLyricsProviderSheet = {
                        openLyricsEditorDirectly = false
                        showLyricsSheet = true
                    },
                    onSearchLyricsInBrowser = {
                        openBrowserForLyrics(settings.preferredLyricsProvider)
                    },
                    onAdjustLyricsOffset = { delta -> viewModel.adjustLyricsOffsetMs(delta) }
                )
            }
        }

        // Bottom Sheets
        if (showMoreOptionsSheet && playback.currentTrack != null) {
            MoreOptionsSheet(
                track = playback.currentTrack!!,
                lyrics = currentLyrics,
                preferredProvider = settings.preferredLyricsProvider,
                onDismiss = { showMoreOptionsSheet = false },
                onEditLyrics = {
                    openLyricsEditorDirectly = true
                    showLyricsSheet = true
                },
                onImportLyrics = {
                    importLyricsLauncher.launch(arrayOf("text/*", "application/ttml+xml", "application/xml", "*/*"))
                },
                onOpenLyricsProvider = {
                    openLyricsEditorDirectly = false
                    showLyricsSheet = true
                },
                onSearchInBrowser = { openBrowserForLyrics(settings.preferredLyricsProvider) },
                onAddToPlaylist = { trackForPlaylistPicker = playback.currentTrack },
                onOpenEqSheet = { showEqSheet = true }
            )
        }

        if (showEqSheet) {
            EqAndAudioSheet(
                dspState = dspState,
                sleepTimerRemainingMs = playback.sleepTimerRemainingMs,
                onDismiss = { showEqSheet = false },
                onToggleEq = { viewModel.toggleEq(it) },
                onSelectPreset = { viewModel.selectEqPreset(it) },
                onBandChange = { idx, db -> viewModel.setEqBand(idx, db) },
                onBassBoostChange = { viewModel.setBassBoost(it) },
                onLoudnessChange = { viewModel.setLoudness(it) },
                onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                onSetSleepTimer = { mins -> viewModel.playbackController.startSleepTimer(mins) }
            )
        }

        if (showQueueSheet) {
            QueueSheet(
                queue = playback.queue,
                currentIndex = playback.currentIndex,
                shuffleEnabled = playback.shuffleEnabled,
                repeatMode = playback.repeatMode,
                onDismiss = { showQueueSheet = false },
                onSelectIndex = { idx -> viewModel.playbackController.playQueueIndex(idx) },
                onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() }
            )
        }

        if (showLyricsSheet && playback.currentTrack != null) {
            LyricsProviderAndEditorSheet(
                track = playback.currentTrack!!,
                currentLyrics = currentLyrics,
                preferredProvider = settings.preferredLyricsProvider,
                cachedProviders = cachedProviders,
                openEditorDirectly = openLyricsEditorDirectly,
                onDismiss = { showLyricsSheet = false },
                onSelectProvider = { viewModel.selectLyricsProvider(it) },
                onSaveLyrics = { prov, raw, offset -> viewModel.saveCustomLyrics(prov, raw, offset) },
                onImportFile = {
                    importLyricsLauncher.launch(arrayOf("text/*", "application/ttml+xml", "application/xml", "*/*"))
                },
                onSearchInBrowser = openBrowserForLyrics
            )
        }

        trackForPlaylistPicker?.let { track ->
            AlertDialog(
                onDismissRequest = { trackForPlaylistPicker = null },
                title = { Text("Add to Playlist") },
                text = {
                    if (playlists.isEmpty()) {
                        Text("Create a playlist in the Playlists tab first.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            playlists.forEach { pl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                        .clickable {
                                            viewModel.addTrackToPlaylist(pl.id, track)
                                            trackForPlaylistPicker = null
                                        }
                                        .padding(12.dp)
                                ) {
                                    Text(pl.name, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { trackForPlaylistPicker = null }) { Text("Close") }
                }
            )
        }
    }
}
