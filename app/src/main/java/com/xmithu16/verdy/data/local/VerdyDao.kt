package com.xmithu16.verdy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface VerdyDao {
    @Query("SELECT * FROM tracks ORDER BY title COLLATE NOCASE ASC")
    fun observeAllTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE id = :id LIMIT 1")
    suspend fun getTrackById(id: Long): TrackEntity?

    @Query("SELECT * FROM tracks")
    suspend fun getAllTracksOnce(): List<TrackEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTracks(tracks: List<TrackEntity>)

    @Query("DELETE FROM tracks WHERE id NOT IN (:validIds)")
    suspend fun deleteTracksNotIn(validIds: List<Long>)

    @Query("DELETE FROM tracks")
    suspend fun clearAllTracks()

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun clearPlaylistTracks(playlistId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistTrack(crossRef: PlaylistTrackCrossRef)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long)

    @Query(
        """
        SELECT t.* FROM tracks t
        INNER JOIN playlist_tracks pt ON t.id = pt.trackId
        WHERE pt.playlistId = :playlistId
        ORDER BY pt.position ASC
        """
    )
    fun observePlaylistTracks(playlistId: Long): Flow<List<TrackEntity>>

    @Query("SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun getPlaylistTrackCount(playlistId: Long): Int

    // SAF folders
    @Query("SELECT * FROM saf_folders ORDER BY addedAt DESC")
    fun observeSafFolders(): Flow<List<SafFolderEntity>>

    @Query("SELECT * FROM saf_folders")
    suspend fun getSafFoldersOnce(): List<SafFolderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSafFolder(folder: SafFolderEntity)

    @Query("DELETE FROM saf_folders WHERE treeUri = :treeUri")
    suspend fun deleteSafFolder(treeUri: String)

    // Lyrics
    @Query("SELECT * FROM lyrics_entries WHERE trackKey = :trackKey LIMIT 1")
    suspend fun getLyricsByKey(trackKey: String): LyricsEntryEntity?

    @Query("SELECT * FROM lyrics_entries WHERE trackKey LIKE :prefix || '%' ORDER BY updatedAt DESC")
    suspend fun getLyricsVariants(prefix: String): List<LyricsEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLyrics(entry: LyricsEntryEntity)

    @Query("UPDATE lyrics_entries SET offsetMs = :offsetMs, updatedAt = :updatedAt WHERE trackKey = :trackKey")
    suspend fun updateLyricsOffset(trackKey: String, offsetMs: Long, updatedAt: Long = System.currentTimeMillis())

    // Queue persistence
    @Query("SELECT t.* FROM tracks t INNER JOIN playback_queue pq ON t.id = pq.trackId ORDER BY pq.position ASC")
    suspend fun getSavedQueueTracks(): List<TrackEntity>

    @Query("DELETE FROM playback_queue")
    suspend fun clearQueue()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQueueItems(items: List<PlaybackQueueEntity>)

    @Transaction
    suspend fun replaceQueue(trackIds: List<Long>) {
        clearQueue()
        val items = trackIds.mapIndexed { index, id -> PlaybackQueueEntity(position = index, trackId = id) }
        if (items.isNotEmpty()) {
            insertQueueItems(items)
        }
    }
}
