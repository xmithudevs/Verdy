package com.xmithu16.verdy.playback

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.xmithu16.verdy.data.local.SettingsRepository
import com.xmithu16.verdy.data.local.VerdyDao
import com.xmithu16.verdy.data.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val sleepTimerRemainingMs: Long = 0L
)

class PlaybackController(
    private val context: Context,
    private val dao: VerdyDao,
    private val settingsRepository: SettingsRepository,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var positionTickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var trackLookup: Map<Long, Track> = emptyMap()
    private var pendingQueue: Pair<List<Track>, Int>? = null

    fun connect() {
        runCatching {
            val token = SessionToken(context, ComponentName(context, VerdyMediaService::class.java))
            val future = MediaController.Builder(context, token).buildAsync()
            controllerFuture = future
            future.addListener({
                val mc = runCatching { future.get() }.getOrNull() ?: return@addListener
                controller = mc
                setupPlayerListener(mc)
                pendingQueue?.let { (tracks, startIndex) ->
                    pendingQueue = null
                    playQueue(tracks, startIndex)
                } ?: syncFromPlayer(mc)
                startHighFrequencyPositionLoop()
            }, MoreExecutors.directExecutor())
        }
    }

    fun updateTrackCatalog(tracks: List<Track>) {
        trackLookup = tracks.associateBy { it.id }
        val mc = controller
        if (mc != null && mc.mediaItemCount == 0 && tracks.isNotEmpty()) {
            scope.launch {
                restoreSavedQueueIfEmpty()
            }
        }
    }

    private suspend fun restoreSavedQueueIfEmpty() {
        val mc = controller ?: return
        if (mc.mediaItemCount > 0) return
        val savedTracks = dao.getSavedQueueTracks().map { it.toTrack() }
        if (savedTracks.isEmpty()) return

        runCatching {
            val items = savedTracks.map { it.toMediaItem() }
            mc.setMediaItems(items)
            mc.prepare()
            _state.value = _state.value.copy(
                queue = savedTracks,
                currentTrack = savedTracks.firstOrNull(),
                currentIndex = 0,
                durationMs = savedTracks.firstOrNull()?.durationMs ?: 0L
            )
        }
    }

    private fun setupPlayerListener(mc: MediaController) {
        mc.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                syncFromPlayer(mc)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                syncFromPlayer(mc)
                persistCurrentTrackState()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                syncFromPlayer(mc)
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                _state.value = _state.value.copy(shuffleEnabled = shuffleModeEnabled)
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                _state.value = _state.value.copy(repeatMode = repeatMode)
            }
        })
    }

    private fun startHighFrequencyPositionLoop() {
        positionTickerJob?.cancel()
        positionTickerJob = scope.launch(Dispatchers.Main) {
            var saveCounter = 0
            while (isActive) {
                val mc = controller
                if (mc != null) {
                    runCatching {
                        val pos = mc.currentPosition.coerceAtLeast(0L)
                        val dur = mc.duration.takeIf { it > 0L } ?: _state.value.currentTrack?.durationMs ?: 0L
                        if (pos != _state.value.positionMs || dur != _state.value.durationMs || mc.isPlaying != _state.value.isPlaying) {
                            _state.value = _state.value.copy(
                                positionMs = pos,
                                durationMs = dur,
                                isPlaying = mc.isPlaying
                            )
                        }
                        saveCounter++
                        if (saveCounter >= 120 && mc.isPlaying) {
                            saveCounter = 0
                            persistCurrentTrackState()
                        }
                    }
                }
                delay(16L)
            }
        }
    }

    private fun syncFromPlayer(mc: MediaController) {
        runCatching {
            val index = mc.currentMediaItemIndex
            val queue = _state.value.queue.ifEmpty {
                (0 until mc.mediaItemCount).mapNotNull { i ->
                    val id = mc.getMediaItemAt(i).mediaId.toLongOrNull()
                    id?.let { trackLookup[it] }
                }
            }
            val current = mc.currentMediaItem?.mediaId?.toLongOrNull()?.let { id ->
                trackLookup[id] ?: queue.getOrNull(index)
            } ?: queue.getOrNull(index)

            _state.value = _state.value.copy(
                currentTrack = current,
                queue = queue,
                currentIndex = index,
                isPlaying = mc.isPlaying,
                positionMs = mc.currentPosition.coerceAtLeast(0L),
                durationMs = mc.duration.takeIf { it > 0L } ?: current?.durationMs ?: 0L,
                shuffleEnabled = mc.shuffleModeEnabled,
                repeatMode = mc.repeatMode
            )
        }
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0) {
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(0, tracks.lastIndex)
        val mc = controller
        if (mc == null) {
            pendingQueue = tracks to safeIndex
            _state.value = _state.value.copy(
                queue = tracks,
                currentTrack = tracks[safeIndex],
                currentIndex = safeIndex,
                durationMs = tracks[safeIndex].durationMs
            )
            connect()
            return
        }
        runCatching {
            val items = tracks.map { it.toMediaItem() }
            mc.setMediaItems(items, safeIndex, 0L)
            mc.prepare()
            mc.play()
        }
        _state.value = _state.value.copy(
            queue = tracks,
            currentTrack = tracks[safeIndex],
            currentIndex = safeIndex,
            isPlaying = true,
            positionMs = 0L,
            durationMs = tracks[safeIndex].durationMs
        )
        scope.launch {
            runCatching {
                dao.replaceQueue(tracks.map { it.id })
                settingsRepository.saveLastPlayback(tracks[safeIndex].id, 0L)
            }
        }
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        runCatching {
            if (mc.isPlaying) {
                mc.pause()
            } else {
                if (mc.playbackState == Player.STATE_IDLE && mc.mediaItemCount > 0) {
                    mc.prepare()
                }
                mc.play()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        val mc = controller ?: return
        val clamped = positionMs.coerceAtLeast(0L)
        runCatching { mc.seekTo(clamped) }
        _state.value = _state.value.copy(positionMs = clamped)
    }

    fun skipNext() {
        val mc = controller ?: return
        runCatching {
            if (mc.hasNextMediaItem()) {
                mc.seekToNextMediaItem()
            } else if (mc.mediaItemCount > 0) {
                mc.seekTo(0, 0L)
            }
        }
    }

    fun skipPrevious() {
        val mc = controller ?: return
        runCatching {
            if (mc.currentPosition > 3500L) {
                mc.seekTo(0L)
            } else if (mc.hasPreviousMediaItem()) {
                mc.seekToPreviousMediaItem()
            } else if (mc.mediaItemCount > 0) {
                mc.seekTo(0L)
            }
        }
    }

    fun playQueueIndex(index: Int) {
        val mc = controller ?: return
        runCatching {
            if (index in 0 until mc.mediaItemCount) {
                mc.seekTo(index, 0L)
                mc.play()
            }
        }
    }

    fun toggleShuffle() {
        val mc = controller ?: return
        runCatching { mc.shuffleModeEnabled = !mc.shuffleModeEnabled }
    }

    fun cycleRepeatMode() {
        val mc = controller ?: return
        runCatching {
            mc.repeatMode = when (mc.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        runCatching { controller?.setPlaybackSpeed(speed.coerceIn(0.5f, 2.0f)) }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            runCatching { controller?.volume = 1f }
            _state.value = _state.value.copy(sleepTimerRemainingMs = 0L)
            return
        }
        val totalMs = minutes * 60_000L
        _state.value = _state.value.copy(sleepTimerRemainingMs = totalMs)
        sleepTimerJob = scope.launch(Dispatchers.Main) {
            var remaining = totalMs
            while (remaining > 0L && isActive) {
                delay(500L)
                remaining = (remaining - 500L).coerceAtLeast(0L)
                _state.value = _state.value.copy(sleepTimerRemainingMs = remaining)
                if (remaining in 1L..10_000L) {
                    runCatching { controller?.volume = (remaining / 10_000f).coerceIn(0.02f, 1f) }
                }
            }
            if (remaining <= 0L) {
                runCatching {
                    controller?.pause()
                    controller?.volume = 1f
                }
                _state.value = _state.value.copy(sleepTimerRemainingMs = 0L)
            }
        }
    }

    private fun persistCurrentTrackState() {
        val track = _state.value.currentTrack ?: return
        val pos = _state.value.positionMs
        scope.launch {
            runCatching { settingsRepository.saveLastPlayback(track.id, pos) }
        }
    }

    fun release() {
        positionTickerJob?.cancel()
        sleepTimerJob?.cancel()
        controllerFuture?.let { runCatching { MediaController.releaseFuture(it) } }
        controller = null
    }

    private fun Track.toMediaItem(): MediaItem {
        val extras: Bundle = bundleOf("trackId" to id)
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(albumArtUri)
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(contentUri)
            .setMediaMetadata(metadata)
            .build()
    }
}
