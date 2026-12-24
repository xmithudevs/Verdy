package com.xmithu16.verdy.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.xmithu16.verdy.data.model.AppSettings
import com.xmithu16.verdy.data.model.AppThemePreset
import com.xmithu16.verdy.data.model.AudioDspState
import com.xmithu16.verdy.data.model.ControlsLayoutStyle
import com.xmithu16.verdy.data.model.GlassMode
import com.xmithu16.verdy.data.model.LyricsAlignment
import com.xmithu16.verdy.data.model.LyricsProviderSource
import com.xmithu16.verdy.data.model.MiniPlayerStyle
import com.xmithu16.verdy.data.model.PlayerLayoutConfig
import com.xmithu16.verdy.data.model.ScrubberStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "verdy_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val GLASS_MODE = stringPreferencesKey("glass_mode")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val ALBUM_CORNER_RADIUS = floatPreferencesKey("album_corner_radius")
        val ALBUM_SIZE_FRACTION = floatPreferencesKey("album_size_fraction")
        val SHOW_FORMAT_BADGE = booleanPreferencesKey("show_format_badge")
        val SHOW_REMAINING_TIME = booleanPreferencesKey("show_remaining_time")
        val SCRUBBER_STYLE = stringPreferencesKey("scrubber_style")
        val CONTROLS_STYLE = stringPreferencesKey("controls_style")
        val LYRICS_ALIGNMENT = stringPreferencesKey("lyrics_alignment")
        val LYRICS_FONT_SIZE = floatPreferencesKey("lyrics_font_size")
        val LYRICS_BLUR_INTENSITY = floatPreferencesKey("lyrics_blur_intensity")
        val MESH_ANIMATION_SPEED = floatPreferencesKey("mesh_animation_speed")
        val MINI_PLAYER_STYLE = stringPreferencesKey("mini_player_style")
        val SHOW_MINI_NEXT = booleanPreferencesKey("show_mini_next")
        val SHOW_BOTTOM_LABELS = booleanPreferencesKey("show_bottom_labels")
        val LYRICS_PROVIDER = stringPreferencesKey("lyrics_provider")

        // Playback persistence
        val LAST_TRACK_ID = longPreferencesKey("last_track_id")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")

        // Audio DSP
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS = stringPreferencesKey("eq_bands")
        val BASS_BOOST = intPreferencesKey("bass_boost")
        val LOUDNESS_GAIN = intPreferencesKey("loudness_gain")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            glassMode = prefs[Keys.GLASS_MODE]?.let { runCatching { GlassMode.valueOf(it) }.getOrNull() }
                ?: GlassMode.LIQUID_GLASS,
            themePreset = prefs[Keys.THEME_PRESET]?.let { runCatching { AppThemePreset.valueOf(it) }.getOrNull() }
                ?: AppThemePreset.OBSIDIAN_DARK,
            layoutConfig = PlayerLayoutConfig(
                albumArtCornerRadiusDp = prefs[Keys.ALBUM_CORNER_RADIUS] ?: 20f,
                albumArtSizeFraction = prefs[Keys.ALBUM_SIZE_FRACTION] ?: 0.84f,
                showFormatBadge = prefs[Keys.SHOW_FORMAT_BADGE] ?: true,
                showRemainingTime = prefs[Keys.SHOW_REMAINING_TIME] ?: true,
                scrubberStyle = prefs[Keys.SCRUBBER_STYLE]?.let { runCatching { ScrubberStyle.valueOf(it) }.getOrNull() }
                    ?: ScrubberStyle.APPLE_CAPSULE,
                controlsLayoutStyle = prefs[Keys.CONTROLS_STYLE]?.let { runCatching { ControlsLayoutStyle.valueOf(it) }.getOrNull() }
                    ?: ControlsLayoutStyle.APPLE_CLASSIC,
                lyricsAlignment = prefs[Keys.LYRICS_ALIGNMENT]?.let { runCatching { LyricsAlignment.valueOf(it) }.getOrNull() }
                    ?: LyricsAlignment.START,
                lyricsFontSizeSp = prefs[Keys.LYRICS_FONT_SIZE] ?: 28f,
                lyricsBlurIntensity = prefs[Keys.LYRICS_BLUR_INTENSITY] ?: 1.0f,
                meshAnimationSpeed = prefs[Keys.MESH_ANIMATION_SPEED] ?: 1.0f,
                miniPlayerStyle = prefs[Keys.MINI_PLAYER_STYLE]?.let { runCatching { MiniPlayerStyle.valueOf(it) }.getOrNull() }
                    ?: MiniPlayerStyle.FLOATING_PILL,
                showMiniPlayerNextButton = prefs[Keys.SHOW_MINI_NEXT] ?: true,
                showBottomBarLabels = prefs[Keys.SHOW_BOTTOM_LABELS] ?: true
            ),
            preferredLyricsProvider = prefs[Keys.LYRICS_PROVIDER]?.let {
                runCatching { LyricsProviderSource.valueOf(it) }.getOrNull()
            } ?: LyricsProviderSource.AUTO_LOCAL
        )
    }

    val dspFlow: Flow<AudioDspState> = context.dataStore.data.map { prefs ->
        val bands = prefs[Keys.EQ_BANDS]?.split(",")?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 10 } ?: List(10) { 0f }
        AudioDspState(
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: false,
            presetName = prefs[Keys.EQ_PRESET] ?: "Flat",
            bandLevelsDb = bands,
            bassBoostStrength = prefs[Keys.BASS_BOOST] ?: 0,
            loudnessGainMb = prefs[Keys.LOUDNESS_GAIN] ?: 0,
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f
        )
    }

    val lastPlaybackStateFlow: Flow<Pair<Long, Long>> = context.dataStore.data.map { prefs ->
        (prefs[Keys.LAST_TRACK_ID] ?: -1L) to (prefs[Keys.LAST_POSITION_MS] ?: 0L)
    }

    suspend fun setGlassMode(mode: GlassMode) {
        context.dataStore.edit { it[Keys.GLASS_MODE] = mode.name }
    }

    suspend fun setThemePreset(preset: AppThemePreset) {
        context.dataStore.edit { it[Keys.THEME_PRESET] = preset.name }
    }

    suspend fun updateLayoutConfig(transform: (PlayerLayoutConfig) -> PlayerLayoutConfig) {
        context.dataStore.edit { prefs ->
            val current = PlayerLayoutConfig(
                albumArtCornerRadiusDp = prefs[Keys.ALBUM_CORNER_RADIUS] ?: 20f,
                albumArtSizeFraction = prefs[Keys.ALBUM_SIZE_FRACTION] ?: 0.84f,
                showFormatBadge = prefs[Keys.SHOW_FORMAT_BADGE] ?: true,
                showRemainingTime = prefs[Keys.SHOW_REMAINING_TIME] ?: true,
                scrubberStyle = prefs[Keys.SCRUBBER_STYLE]?.let { runCatching { ScrubberStyle.valueOf(it) }.getOrNull() }
                    ?: ScrubberStyle.APPLE_CAPSULE,
                controlsLayoutStyle = prefs[Keys.CONTROLS_STYLE]?.let { runCatching { ControlsLayoutStyle.valueOf(it) }.getOrNull() }
                    ?: ControlsLayoutStyle.APPLE_CLASSIC,
                lyricsAlignment = prefs[Keys.LYRICS_ALIGNMENT]?.let { runCatching { LyricsAlignment.valueOf(it) }.getOrNull() }
                    ?: LyricsAlignment.START,
                lyricsFontSizeSp = prefs[Keys.LYRICS_FONT_SIZE] ?: 28f,
                lyricsBlurIntensity = prefs[Keys.LYRICS_BLUR_INTENSITY] ?: 1.0f,
                meshAnimationSpeed = prefs[Keys.MESH_ANIMATION_SPEED] ?: 1.0f,
                miniPlayerStyle = prefs[Keys.MINI_PLAYER_STYLE]?.let { runCatching { MiniPlayerStyle.valueOf(it) }.getOrNull() }
                    ?: MiniPlayerStyle.FLOATING_PILL,
                showMiniPlayerNextButton = prefs[Keys.SHOW_MINI_NEXT] ?: true,
                showBottomBarLabels = prefs[Keys.SHOW_BOTTOM_LABELS] ?: true
            )
            val updated = transform(current)
            prefs[Keys.ALBUM_CORNER_RADIUS] = updated.albumArtCornerRadiusDp
            prefs[Keys.ALBUM_SIZE_FRACTION] = updated.albumArtSizeFraction
            prefs[Keys.SHOW_FORMAT_BADGE] = updated.showFormatBadge
            prefs[Keys.SHOW_REMAINING_TIME] = updated.showRemainingTime
            prefs[Keys.SCRUBBER_STYLE] = updated.scrubberStyle.name
            prefs[Keys.CONTROLS_STYLE] = updated.controlsLayoutStyle.name
            prefs[Keys.LYRICS_ALIGNMENT] = updated.lyricsAlignment.name
            prefs[Keys.LYRICS_FONT_SIZE] = updated.lyricsFontSizeSp
            prefs[Keys.LYRICS_BLUR_INTENSITY] = updated.lyricsBlurIntensity
            prefs[Keys.MESH_ANIMATION_SPEED] = updated.meshAnimationSpeed
            prefs[Keys.MINI_PLAYER_STYLE] = updated.miniPlayerStyle.name
            prefs[Keys.SHOW_MINI_NEXT] = updated.showMiniPlayerNextButton
            prefs[Keys.SHOW_BOTTOM_LABELS] = updated.showBottomBarLabels
        }
    }

    suspend fun setPreferredLyricsProvider(provider: LyricsProviderSource) {
        context.dataStore.edit { it[Keys.LYRICS_PROVIDER] = provider.name }
    }

    suspend fun saveLastPlayback(trackId: Long, positionMs: Long) {
        context.dataStore.edit {
            it[Keys.LAST_TRACK_ID] = trackId
            it[Keys.LAST_POSITION_MS] = positionMs
        }
    }

    suspend fun saveDspState(state: AudioDspState) {
        context.dataStore.edit {
            it[Keys.EQ_ENABLED] = state.eqEnabled
            it[Keys.EQ_PRESET] = state.presetName
            it[Keys.EQ_BANDS] = state.bandLevelsDb.joinToString(",")
            it[Keys.BASS_BOOST] = state.bassBoostStrength
            it[Keys.LOUDNESS_GAIN] = state.loudnessGainMb
            it[Keys.PLAYBACK_SPEED] = state.playbackSpeed
        }
    }
}
