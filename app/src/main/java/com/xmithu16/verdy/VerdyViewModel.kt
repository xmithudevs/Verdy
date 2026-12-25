package com.xmithu16.verdy

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xmithu16.verdy.data.local.PaletteExtractor
import com.xmithu16.verdy.data.local.PlaylistEntity
import com.xmithu16.verdy.data.local.PlaylistTrackCrossRef
import com.xmithu16.verdy.data.local.SafFolderEntity
import com.xmithu16.verdy.data.model.AppSettings
import com.xmithu16.verdy.data.model.AppThemePreset
import com.xmithu16.verdy.data.model.AudioDspState
import com.xmithu16.verdy.data.model.EqPreset
import com.xmithu16.verdy.data.model.GlassMode
import com.xmithu16.verdy.data.model.LyricsProviderSource
import com.xmithu16.verdy.data.model.PaletteSwatches
import com.xmithu16.verdy.data.model.PlayerLayoutConfig
import com.xmithu16.verdy.data.model.Playlist
import com.xmithu16.verdy.data.model.Track
import com.xmithu16.verdy.lyrics.LyricsDocument
import com.xmithu16.verdy.playback.PlaybackController
import com.xmithu16.verdy.playback.PlaybackUiState
import com.xmithu16.verdy.playback.VerdyMediaService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VerdyViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as VerdyApplication
    private val dao = app.database.dao()
    private val settingsRepo = app.settingsRepository
    private val scanner = app.scanner
    private val lyricsRepo = app.lyricsRepository

    val playbackController = PlaybackController(app, dao, settingsRepo, viewModelScope)

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val dspState: StateFlow<AudioDspState> = settingsRepo.dspFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AudioDspState())

    val tracks: StateFlow<List<Track>> = dao.observeAllTracks()
        .map { list -> list.map { it.toTrack() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val safFolders: StateFlow<List<SafFolderEntity>> = dao.observeSafFolders()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val playlists: StateFlow<List<Playlist>> = dao.observePlaylists()
        .map { entities ->
            entities.map { entity ->
                Playlist(
                    id = entity.id,
                    name = entity.name,
                    createdAt = entity.createdAt,
                    trackCount = dao.getPlaylistTrackCount(entity.id)
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _selectedPlaylist = MutableStateFlow<Playlist?>(null)
    val selectedPlaylist: StateFlow<Playlist?> = _selectedPlaylist.asStateFlow()

    private val _selectedPlaylistTracks = MutableStateFlow<List<Track>>(emptyList())
    val selectedPlaylistTracks: StateFlow<List<Track>> = _selectedPlaylistTracks.asStateFlow()

    private val _swatches = MutableStateFlow(PaletteSwatches.Default)
    val swatches: StateFlow<PaletteSwatches> = _swatches.asStateFlow()

    private val _currentLyrics = MutableStateFlow<LyricsDocument?>(null)
    val currentLyrics: StateFlow<LyricsDocument?> = _currentLyrics.asStateFlow()

    private val _cachedProviders = MutableStateFlow<List<LyricsProviderSource>>(emptyList())
    val cachedProviders: StateFlow<List<LyricsProviderSource>> = _cachedProviders.asStateFlow()

    init {
        playbackController.connect()

        viewModelScope.launch {
            tracks.collectLatest { catalog ->
                playbackController.updateTrackCatalog(catalog)
            }
        }

        // Apply DSP state whenever it changes
        viewModelScope.launch {
            dspState.collectLatest { state ->
                VerdyMediaService.dspController.applyState(state)
                playbackController.setPlaybackSpeed(state.playbackSpeed)
            }
        }

        // Extract Palette & load Lyrics whenever currentTrack or preferredLyricsProvider changes
        viewModelScope.launch {
            combine(
                playbackState.map { it.currentTrack }.distinctUntilChanged { a, b -> a?.id == b?.id },
                settings.map { it.preferredLyricsProvider }.distinctUntilChanged()
            ) { track, provider -> track to provider }
                .collectLatest { (track, provider) ->
                    if (track == null) {
                        _swatches.value = PaletteSwatches.Default
                        _currentLyrics.value = null
                        _cachedProviders.value = emptyList()
                    } else {
                        launch {
                            _swatches.value = PaletteExtractor.extract(app, track.albumArtUri, track.contentUri)
                        }
                        launch {
                            _currentLyrics.value = lyricsRepo.loadLyricsForTrack(track, provider)
                            _cachedProviders.value = lyricsRepo.getAvailableCachedProviders(track)
                        }
                    }
                }
        }
    }

    fun scanLibrary() {
        viewModelScope.launch {
            val folders = dao.getSafFoldersOnce().map { it.treeUri }
            val scanned = scanner.scanAll(folders)
            if (scanned.isNotEmpty()) {
                dao.upsertTracks(scanned.map { com.xmithu16.verdy.data.local.TrackEntity.fromTrack(it) })
                dao.deleteTracksNotIn(scanned.map { it.id })
            }
        }
    }

    fun addSafFolder(treeUri: Uri) {
        viewModelScope.launch {
            runCatching {
                app.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val name = DocumentFile.fromTreeUri(app, treeUri)?.name ?: "Music Folder"
            dao.insertSafFolder(SafFolderEntity(treeUri.toString(), name))
            scanLibrary()
        }
    }

    fun removeSafFolder(treeUri: String) {
        viewModelScope.launch {
            dao.deleteSafFolder(treeUri)
            scanLibrary()
        }
    }

    // Playlists
    fun selectPlaylist(playlist: Playlist?) {
        _selectedPlaylist.value = playlist
        if (playlist == null) {
            _selectedPlaylistTracks.value = emptyList()
        } else {
            viewModelScope.launch {
                dao.observePlaylistTracks(playlist.id).collectLatest { list ->
                    _selectedPlaylistTracks.value = list.map { it.toTrack() }
                }
            }
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            dao.insertPlaylist(PlaylistEntity(name = name))
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            dao.clearPlaylistTracks(playlistId)
            dao.deletePlaylist(playlistId)
        }
    }

    fun addTrackToPlaylist(playlistId: Long, track: Track) {
        viewModelScope.launch {
            val count = dao.getPlaylistTrackCount(playlistId)
            dao.insertPlaylistTrack(PlaylistTrackCrossRef(playlistId, track.id, count))
        }
    }

    // Settings & Customization
    fun setGlassMode(mode: GlassMode) = viewModelScope.launch { settingsRepo.setGlassMode(mode) }
    fun setThemePreset(preset: AppThemePreset) = viewModelScope.launch { settingsRepo.setThemePreset(preset) }
    fun updateLayoutConfig(transform: (PlayerLayoutConfig) -> PlayerLayoutConfig) =
        viewModelScope.launch { settingsRepo.updateLayoutConfig(transform) }

    // Lyrics
    fun selectLyricsProvider(provider: LyricsProviderSource) {
        viewModelScope.launch {
            settingsRepo.setPreferredLyricsProvider(provider)
            val track = playbackState.value.currentTrack ?: return@launch
            _currentLyrics.value = lyricsRepo.loadLyricsForTrack(track, provider)
        }
    }

    fun saveCustomLyrics(provider: LyricsProviderSource, raw: String, offsetMs: Long) {
        viewModelScope.launch {
            val track = playbackState.value.currentTrack ?: return@launch
            _currentLyrics.value = lyricsRepo.saveCustomLyrics(track, provider, raw, offsetMs)
            _cachedProviders.value = lyricsRepo.getAvailableCachedProviders(track)
        }
    }

    fun adjustLyricsOffsetMs(deltaMs: Long) {
        viewModelScope.launch {
            val track = playbackState.value.currentTrack ?: return@launch
            val doc = _currentLyrics.value ?: return@launch
            val newOffset = doc.offsetMs + deltaMs
            lyricsRepo.updateOffsetMs(track, doc.provider, newOffset)
            _currentLyrics.value = doc.copy(offsetMs = newOffset)
        }
    }

    fun importLyricsFromUri(uri: Uri) {
        viewModelScope.launch {
            val track = playbackState.value.currentTrack ?: return@launch
            val provider = settings.value.preferredLyricsProvider
            val doc = lyricsRepo.importFromUri(track, uri, provider)
            if (doc != null) {
                _currentLyrics.value = doc
                _cachedProviders.value = lyricsRepo.getAvailableCachedProviders(track)
            }
        }
    }

    // DSP / EQ
    fun toggleEq(enabled: Boolean) {
        updateDsp { it.copy(eqEnabled = enabled) }
    }

    fun selectEqPreset(preset: EqPreset) {
        updateDsp { it.copy(eqEnabled = true, presetName = preset.name, bandLevelsDb = preset.bandsDb) }
    }

    fun setEqBand(index: Int, db: Float) {
        updateDsp { state ->
            val updated = state.bandLevelsDb.toMutableList()
            if (index in updated.indices) updated[index] = db
            state.copy(presetName = "Custom", bandLevelsDb = updated)
        }
    }

    fun setBassBoost(strength: Int) = updateDsp { it.copy(bassBoostStrength = strength) }
    fun setLoudness(gainMb: Int) = updateDsp { it.copy(loudnessGainMb = gainMb) }
    fun setPlaybackSpeed(speed: Float) = updateDsp { it.copy(playbackSpeed = speed) }

    private fun updateDsp(transform: (AudioDspState) -> AudioDspState) {
        viewModelScope.launch {
            settingsRepo.saveDspState(transform(dspState.value))
        }
    }

    private val _favoriteIds = MutableStateFlow<Set<Long>>(emptySet())
    val favoriteIds: StateFlow<Set<Long>> = _favoriteIds.asStateFlow()

    fun toggleFavorite(trackId: Long) {
        val current = _favoriteIds.value.toMutableSet()
        if (!current.add(trackId)) current.remove(trackId)
        _favoriteIds.value = current
    }

    fun playDemoTrack() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val demoFile = java.io.File(app.cacheDir, "verdy_demo.wav")
            if (!demoFile.exists()) {
                writeAmbientDemoWav(demoFile, durationSec = 12)
            }
            val demoUri = android.net.Uri.fromFile(demoFile)
            val demoTrack = Track(
                id = 9_999_001L,
                title = "Liquid Horizon (Demo)",
                artist = "Verdy Acoustic Engine",
                album = "xMithu16 Studio",
                albumId = 0L,
                durationMs = 12_000L,
                contentUri = demoUri,
                filePath = demoFile.absolutePath,
                albumArtUri = null,
                mimeType = "audio/wav",
                bitrate = 1411000,
                sampleRate = 44100,
                folderName = "Demo"
            )
            val demoTtml = """
                <tt><body><div>
                <p begin="0.2s" end="3.8s"><span begin="0.2s" end="1.1s">Welcome </span><span begin="1.1s" end="1.9s">to </span><span begin="1.9s" end="3.8s">Verdy</span></p>
                <p begin="4.0s" end="7.8s"><span begin="4.0s" end="5.2s">Offline </span><span begin="5.2s" end="6.4s">Liquid </span><span begin="6.4s" end="7.8s">Glass</span></p>
                <p begin="8.0s" end="11.8s"><span begin="8.0s" end="9.3s">Fluid </span><span begin="9.3s" end="10.5s">Mesh </span><span begin="10.5s" end="11.8s">Audio</span></p>
                </div></body></tt>
            """.trimIndent()
            lyricsRepo.saveCustomLyrics(demoTrack, LyricsProviderSource.BETTER_LYRICS, demoTtml, 0L)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                playbackController.playQueue(listOf(demoTrack), 0)
            }
        }
    }

    private fun writeAmbientDemoWav(file: java.io.File, durationSec: Int) {
        val sampleRate = 44100
        val numSamples = sampleRate * durationSec
        val dataSize = numSamples * 2
        java.io.DataOutputStream(java.io.BufferedOutputStream(java.io.FileOutputStream(file))).use { out ->
            out.writeBytes("RIFF")
            out.writeInt(Integer.reverseBytes(36 + dataSize))
            out.writeBytes("WAVEfmt ")
            out.writeInt(Integer.reverseBytes(16))
            out.writeShort(java.lang.Short.reverseBytes(1.toShort()).toInt())
            out.writeShort(java.lang.Short.reverseBytes(1.toShort()).toInt())
            out.writeInt(Integer.reverseBytes(sampleRate))
            out.writeInt(Integer.reverseBytes(sampleRate * 2))
            out.writeShort(java.lang.Short.reverseBytes(2.toShort()).toInt())
            out.writeShort(java.lang.Short.reverseBytes(16.toShort()).toInt())
            out.writeBytes("data")
            out.writeInt(Integer.reverseBytes(dataSize))
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = kotlin.math.sin(Math.PI * (t / durationSec)).coerceIn(0.0, 1.0)
                val wave = 0.25 * kotlin.math.sin(2 * Math.PI * 220.0 * t) +
                    0.18 * kotlin.math.sin(2 * Math.PI * 277.18 * t) +
                    0.15 * kotlin.math.sin(2 * Math.PI * 329.63 * t)
                val sample = (wave * env * 12000.0).toInt().coerceIn(-32767, 32767).toShort()
                out.writeShort(java.lang.Short.reverseBytes(sample).toInt())
            }
        }
    }

    override fun onCleared() {
        playbackController.release()
        super.onCleared()
    }
}
