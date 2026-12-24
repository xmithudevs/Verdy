package com.xmithu16.verdy.data.model

enum class GlassMode(val label: String, val subtitle: String) {
    LIQUID_GLASS("Liquid Glass", "Refractive lens & depth blur (Haze 2)"),
    MATERIAL_U3("Material U3", "Expressive Material 3 opaque & tonal surfaces")
}

enum class AppThemePreset(
    val label: String,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val accentHex: Long,
    val isPureBlack: Boolean = false
) {
    OBSIDIAN_DARK("Obsidian Dark", 0xFF0B0B0F, 0xFF16161D, 0xFFFA2D48),
    PURE_AMOLED("Pure AMOLED", 0xFF000000, 0xFF0A0A0D, 0xFFFA2D48, isPureBlack = true),
    MIDNIGHT_INDIGO("Midnight Indigo", 0xFF090D1A, 0xFF131A2E, 0xFF5E8BFF),
    EMERALD_FOREST("Emerald Forest", 0xFF07120E, 0xFF10201A, 0xFF2AD18B),
    ROSE_QUARTZ("Rose Quartz", 0xFF140B10, 0xFF22131B, 0xFFFF5C8A),
    DYNAMIC_ALBUM("Dynamic Album", 0xFF0B0B0F, 0xFF16161D, 0xFFFA2D48)
}

enum class ScrubberStyle(val label: String) {
    APPLE_CAPSULE("Apple Capsule"),
    VERDY_S_CURVE("Verdy S-Curve"),
    WAVEFORM_BARS("Waveform Bars"),
    MINIMAL_LINE("Minimal Line")
}

enum class LyricsAlignment(val label: String) {
    START("Left Aligned"),
    CENTER("Centered")
}

enum class MiniPlayerStyle(val label: String) {
    FLOATING_PILL("Floating Pill"),
    DOCKED_BAR("Docked Bar")
}

enum class ControlsLayoutStyle(val label: String) {
    APPLE_CLASSIC("Apple Classic"),
    EXPANDED_WITH_SHUFFLE_REPEAT("With Shuffle & Repeat"),
    COMPACT_MINIMAL("Compact Minimal")
}

data class PlayerLayoutConfig(
    val albumArtCornerRadiusDp: Float = 20f,
    val albumArtSizeFraction: Float = 0.84f,
    val showFormatBadge: Boolean = true,
    val showRemainingTime: Boolean = true,
    val scrubberStyle: ScrubberStyle = ScrubberStyle.APPLE_CAPSULE,
    val controlsLayoutStyle: ControlsLayoutStyle = ControlsLayoutStyle.APPLE_CLASSIC,
    val lyricsAlignment: LyricsAlignment = LyricsAlignment.START,
    val lyricsFontSizeSp: Float = 28f,
    val lyricsBlurIntensity: Float = 1.0f,
    val meshAnimationSpeed: Float = 1.0f,
    val miniPlayerStyle: MiniPlayerStyle = MiniPlayerStyle.FLOATING_PILL,
    val showMiniPlayerNextButton: Boolean = true,
    val showBottomBarLabels: Boolean = true
)

enum class LyricsProviderSource(
    val id: String,
    val displayName: String,
    val webSearchBaseUrl: String?,
    val description: String
) {
    AUTO_LOCAL("auto", "Auto (Local + Cache)", null, "Sidecar .ttml/.lrc & offline cache"),
    LRCLIB("lrclib", "LRCLIB", "https://lrclib.net/search/", "Synced & plain LRC format"),
    BETTER_LYRICS("better_lyrics", "Better Lyrics", "https://better-lyrics.boidu.dev/", "Word-level TTML syllable sync"),
    YOULY_PLUS("youly_plus", "YouLyPlus", "https://github.com/ibratabian17/YouLyPlus", "Rich syllable/word JSON & TTML"),
    LRC_RED("lrc_red", "lrc.red", "https://lrc.red/", "Enhanced LRC & TTML timing")
}

data class EqPreset(
    val name: String,
    val bandsDb: List<Float> // 10 bands: 31, 62, 125, 250, 500, 1k, 2k, 4k, 8k, 16k Hz
) {
    companion object {
        val FREQUENCIES = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")
        val PRESETS = listOf(
            EqPreset("Flat", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
            EqPreset("Bass Boost", listOf(6f, 5f, 4f, 2f, 0f, 0f, 0f, 0f, 1f, 1f)),
            EqPreset("Acoustic", listOf(2f, 1f, 0f, 1f, 2f, 2f, 3f, 3f, 2f, 1f)),
            EqPreset("Vocal", listOf(-2f, -1f, 0f, 2f, 4f, 4f, 3f, 1f, 0f, -1f)),
            EqPreset("Electronic", listOf(5f, 4f, 2f, 0f, -1f, 1f, 2f, 4f, 5f, 5f)),
            EqPreset("Late Night", listOf(3f, 2f, 1f, 0f, 0f, 1f, 2f, 1f, 2f, 2f))
        )
    }
}

data class AudioDspState(
    val eqEnabled: Boolean = false,
    val presetName: String = "Flat",
    val bandLevelsDb: List<Float> = List(10) { 0f },
    val bassBoostStrength: Int = 0, // 0..1000
    val loudnessGainMb: Int = 0,    // 0..1000
    val playbackSpeed: Float = 1.0f,
    val sleepTimerRemainingMs: Long = 0L
)

data class AppSettings(
    val glassMode: GlassMode = GlassMode.LIQUID_GLASS,
    val themePreset: AppThemePreset = AppThemePreset.OBSIDIAN_DARK,
    val layoutConfig: PlayerLayoutConfig = PlayerLayoutConfig(),
    val preferredLyricsProvider: LyricsProviderSource = LyricsProviderSource.AUTO_LOCAL
)
