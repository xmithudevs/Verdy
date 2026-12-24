package com.xmithu16.verdy.lyrics

import com.xmithu16.verdy.data.model.LyricsProviderSource

enum class LyricFormat {
    TTML,
    ELRC,
    LRC,
    JSON,
    PLAIN
}

data class LyricWord(
    val text: String,
    val startMs: Long,
    val endMs: Long
)

data class LyricLine(
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val words: List<LyricWord> = emptyList(),
    val isBackground: Boolean = false
) {
    val isWordSynced: Boolean get() = words.isNotEmpty()
}

data class LyricsDocument(
    val trackKey: String,
    val provider: LyricsProviderSource,
    val format: LyricFormat,
    val lines: List<LyricLine>,
    val offsetMs: Long = 0L,
    val rawContent: String = ""
) {
    val isWordSynced: Boolean get() = lines.any { it.isWordSynced }
    val isSynced: Boolean get() = format != LyricFormat.PLAIN && lines.any { it.startMs >= 0L }
}
