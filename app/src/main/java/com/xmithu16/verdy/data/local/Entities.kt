package com.xmithu16.verdy.data.local

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.xmithu16.verdy.data.model.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val contentUri: String,
    val filePath: String,
    val albumArtUri: String?,
    val mimeType: String,
    val bitrate: Int,
    val sampleRate: Int,
    val dateAdded: Long,
    val folderName: String
) {
    fun toTrack(): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = albumId,
        durationMs = durationMs,
        contentUri = Uri.parse(contentUri),
        filePath = filePath,
        albumArtUri = albumArtUri?.let { Uri.parse(it) },
        mimeType = mimeType,
        bitrate = bitrate,
        sampleRate = sampleRate,
        dateAdded = dateAdded,
        folderName = folderName
    )

    companion object {
        fun fromTrack(track: Track): TrackEntity = TrackEntity(
            id = track.id,
            title = track.title,
            artist = track.artist,
            album = track.album,
            albumId = track.albumId,
            durationMs = track.durationMs,
            contentUri = track.contentUri.toString(),
            filePath = track.filePath,
            albumArtUri = track.albumArtUri?.toString(),
            mimeType = track.mimeType,
            bitrate = track.bitrate,
            sampleRate = track.sampleRate,
            dateAdded = track.dateAdded,
            folderName = track.folderName
        )
    }
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"]
)
data class PlaylistTrackCrossRef(
    val playlistId: Long,
    val trackId: Long,
    val position: Int
)

@Entity(tableName = "saf_folders")
data class SafFolderEntity(
    @PrimaryKey val treeUri: String,
    val displayName: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lyrics_entries")
data class LyricsEntryEntity(
    @PrimaryKey val trackKey: String, // normalized "title|artist" or trackId string
    val providerId: String,
    val format: String, // "TTML", "ELRC", "LRC", "JSON", "PLAIN"
    val rawContent: String,
    val offsetMs: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playback_queue")
data class PlaybackQueueEntity(
    @PrimaryKey val position: Int,
    val trackId: Long
)
