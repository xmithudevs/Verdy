package com.xmithu16.verdy.data.model

import android.net.Uri

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUri: Uri,
    val filePath: String,
    val albumArtUri: Uri?,
    val mimeType: String,
    val bitrate: Int = 0,
    val sampleRate: Int = 0,
    val dateAdded: Long = 0L,
    val folderName: String = "Music"
) {
    val formatLabel: String
        get() {
            val ext = filePath.substringAfterLast('.', "").uppercase()
            return when {
                ext.isNotBlank() && ext.length <= 5 -> ext
                mimeType.contains("flac", ignoreCase = true) -> "FLAC"
                mimeType.contains("wav", ignoreCase = true) -> "WAV"
                mimeType.contains("ogg", ignoreCase = true) -> "OGG"
                mimeType.contains("mp4", ignoreCase = true) || mimeType.contains("m4a", ignoreCase = true) -> "M4A"
                else -> "MP3"
            }
        }
}

data class Playlist(
    val id: Long,
    val name: String,
    val createdAt: Long,
    val trackCount: Int = 0,
    val coverUri: Uri? = null
)

data class PaletteSwatches(
    val primary: Int,
    val secondary: Int,
    val tertiary: Int,
    val quaternary: Int,
    val accent: Int
) {
    companion object {
        val Default = PaletteSwatches(
            primary = 0xFF2D1B4E.toInt(),
            secondary = 0xFF1B3B5A.toInt(),
            tertiary = 0xFF5A1E3D.toInt(),
            quaternary = 0xFF141824.toInt(),
            accent = 0xFFFA2D48.toInt()
        )
    }
}
