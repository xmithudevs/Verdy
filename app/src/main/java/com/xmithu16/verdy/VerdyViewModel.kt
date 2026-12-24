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

    override fun onCleared() {
        playbackController.release()
        super.onCleared()
    }
}
