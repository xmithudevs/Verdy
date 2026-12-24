package com.xmithu16.verdy.`data`.local

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class VerdyDao_Impl(
  __db: RoomDatabase,
) : VerdyDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfTrackEntity: EntityInsertAdapter<TrackEntity>

  private val __insertAdapterOfPlaylistEntity: EntityInsertAdapter<PlaylistEntity>

  private val __insertAdapterOfPlaylistTrackCrossRef: EntityInsertAdapter<PlaylistTrackCrossRef>

  private val __insertAdapterOfSafFolderEntity: EntityInsertAdapter<SafFolderEntity>

  private val __insertAdapterOfLyricsEntryEntity: EntityInsertAdapter<LyricsEntryEntity>

  private val __insertAdapterOfPlaybackQueueEntity: EntityInsertAdapter<PlaybackQueueEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfTrackEntity = object : EntityInsertAdapter<TrackEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `tracks` (`id`,`title`,`artist`,`album`,`albumId`,`durationMs`,`contentUri`,`filePath`,`albumArtUri`,`mimeType`,`bitrate`,`sampleRate`,`dateAdded`,`folderName`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: TrackEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.title)
        statement.bindText(3, entity.artist)
        statement.bindText(4, entity.album)
        statement.bindLong(5, entity.albumId)
        statement.bindLong(6, entity.durationMs)
        statement.bindText(7, entity.contentUri)
        statement.bindText(8, entity.filePath)
        val _tmpAlbumArtUri: String? = entity.albumArtUri
        if (_tmpAlbumArtUri == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpAlbumArtUri)
        }
        statement.bindText(10, entity.mimeType)
        statement.bindLong(11, entity.bitrate.toLong())
        statement.bindLong(12, entity.sampleRate.toLong())
        statement.bindLong(13, entity.dateAdded)
        statement.bindText(14, entity.folderName)
      }
    }
    this.__insertAdapterOfPlaylistEntity = object : EntityInsertAdapter<PlaylistEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `playlists` (`id`,`name`,`createdAt`) VALUES (nullif(?, 0),?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PlaylistEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindLong(3, entity.createdAt)
      }
    }
    this.__insertAdapterOfPlaylistTrackCrossRef = object :
        EntityInsertAdapter<PlaylistTrackCrossRef>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `playlist_tracks` (`playlistId`,`trackId`,`position`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PlaylistTrackCrossRef) {
        statement.bindLong(1, entity.playlistId)
        statement.bindLong(2, entity.trackId)
        statement.bindLong(3, entity.position.toLong())
      }
    }
    this.__insertAdapterOfSafFolderEntity = object : EntityInsertAdapter<SafFolderEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `saf_folders` (`treeUri`,`displayName`,`addedAt`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SafFolderEntity) {
        statement.bindText(1, entity.treeUri)
        statement.bindText(2, entity.displayName)
        statement.bindLong(3, entity.addedAt)
      }
    }
    this.__insertAdapterOfLyricsEntryEntity = object : EntityInsertAdapter<LyricsEntryEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `lyrics_entries` (`trackKey`,`providerId`,`format`,`rawContent`,`offsetMs`,`updatedAt`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LyricsEntryEntity) {
        statement.bindText(1, entity.trackKey)
        statement.bindText(2, entity.providerId)
        statement.bindText(3, entity.format)
        statement.bindText(4, entity.rawContent)
        statement.bindLong(5, entity.offsetMs)
        statement.bindLong(6, entity.updatedAt)
      }
    }
    this.__insertAdapterOfPlaybackQueueEntity = object : EntityInsertAdapter<PlaybackQueueEntity>()
        {
      protected override fun createQuery(): String =
          "INSERT OR REPLACE INTO `playback_queue` (`position`,`trackId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PlaybackQueueEntity) {
        statement.bindLong(1, entity.position.toLong())
        statement.bindLong(2, entity.trackId)
      }
    }
  }

  public override suspend fun upsertTracks(tracks: List<TrackEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfTrackEntity.insert(_connection, tracks)
  }

  public override suspend fun insertPlaylist(playlist: PlaylistEntity): Long =
      performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfPlaylistEntity.insertAndReturnId(_connection, playlist)
    _result
  }

  public override suspend fun insertPlaylistTrack(crossRef: PlaylistTrackCrossRef): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPlaylistTrackCrossRef.insert(_connection, crossRef)
  }

  public override suspend fun insertSafFolder(folder: SafFolderEntity): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfSafFolderEntity.insert(_connection, folder)
  }

  public override suspend fun upsertLyrics(entry: LyricsEntryEntity): Unit = performSuspending(__db,
      false, true) { _connection ->
    __insertAdapterOfLyricsEntryEntity.insert(_connection, entry)
  }

  public override suspend fun insertQueueItems(items: List<PlaybackQueueEntity>): Unit =
      performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPlaybackQueueEntity.insert(_connection, items)
  }

  public override suspend fun replaceQueue(trackIds: List<Long>): Unit =
      performInTransactionSuspending(__db) {
    super@VerdyDao_Impl.replaceQueue(trackIds)
  }

  public override fun observeAllTracks(): Flow<List<TrackEntity>> {
    val _sql: String = "SELECT * FROM tracks ORDER BY title COLLATE NOCASE ASC"
    return createFlow(__db, false, arrayOf("tracks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "albumId")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfContentUri: Int = getColumnIndexOrThrow(_stmt, "contentUri")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfAlbumArtUri: Int = getColumnIndexOrThrow(_stmt, "albumArtUri")
        val _columnIndexOfMimeType: Int = getColumnIndexOrThrow(_stmt, "mimeType")
        val _columnIndexOfBitrate: Int = getColumnIndexOrThrow(_stmt, "bitrate")
        val _columnIndexOfSampleRate: Int = getColumnIndexOrThrow(_stmt, "sampleRate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folderName")
        val _result: MutableList<TrackEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TrackEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpContentUri: String
          _tmpContentUri = _stmt.getText(_columnIndexOfContentUri)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpAlbumArtUri: String?
          if (_stmt.isNull(_columnIndexOfAlbumArtUri)) {
            _tmpAlbumArtUri = null
          } else {
            _tmpAlbumArtUri = _stmt.getText(_columnIndexOfAlbumArtUri)
          }
          val _tmpMimeType: String
          _tmpMimeType = _stmt.getText(_columnIndexOfMimeType)
          val _tmpBitrate: Int
          _tmpBitrate = _stmt.getLong(_columnIndexOfBitrate).toInt()
          val _tmpSampleRate: Int
          _tmpSampleRate = _stmt.getLong(_columnIndexOfSampleRate).toInt()
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          _item =
              TrackEntity(_tmpId,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumId,_tmpDurationMs,_tmpContentUri,_tmpFilePath,_tmpAlbumArtUri,_tmpMimeType,_tmpBitrate,_tmpSampleRate,_tmpDateAdded,_tmpFolderName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getTrackById(id: Long): TrackEntity? {
    val _sql: String = "SELECT * FROM tracks WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "albumId")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfContentUri: Int = getColumnIndexOrThrow(_stmt, "contentUri")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfAlbumArtUri: Int = getColumnIndexOrThrow(_stmt, "albumArtUri")
        val _columnIndexOfMimeType: Int = getColumnIndexOrThrow(_stmt, "mimeType")
        val _columnIndexOfBitrate: Int = getColumnIndexOrThrow(_stmt, "bitrate")
        val _columnIndexOfSampleRate: Int = getColumnIndexOrThrow(_stmt, "sampleRate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folderName")
        val _result: TrackEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpContentUri: String
          _tmpContentUri = _stmt.getText(_columnIndexOfContentUri)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpAlbumArtUri: String?
          if (_stmt.isNull(_columnIndexOfAlbumArtUri)) {
            _tmpAlbumArtUri = null
          } else {
            _tmpAlbumArtUri = _stmt.getText(_columnIndexOfAlbumArtUri)
          }
          val _tmpMimeType: String
          _tmpMimeType = _stmt.getText(_columnIndexOfMimeType)
          val _tmpBitrate: Int
          _tmpBitrate = _stmt.getLong(_columnIndexOfBitrate).toInt()
          val _tmpSampleRate: Int
          _tmpSampleRate = _stmt.getLong(_columnIndexOfSampleRate).toInt()
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          _result =
              TrackEntity(_tmpId,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumId,_tmpDurationMs,_tmpContentUri,_tmpFilePath,_tmpAlbumArtUri,_tmpMimeType,_tmpBitrate,_tmpSampleRate,_tmpDateAdded,_tmpFolderName)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAllTracksOnce(): List<TrackEntity> {
    val _sql: String = "SELECT * FROM tracks"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "albumId")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfContentUri: Int = getColumnIndexOrThrow(_stmt, "contentUri")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfAlbumArtUri: Int = getColumnIndexOrThrow(_stmt, "albumArtUri")
        val _columnIndexOfMimeType: Int = getColumnIndexOrThrow(_stmt, "mimeType")
        val _columnIndexOfBitrate: Int = getColumnIndexOrThrow(_stmt, "bitrate")
        val _columnIndexOfSampleRate: Int = getColumnIndexOrThrow(_stmt, "sampleRate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folderName")
        val _result: MutableList<TrackEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TrackEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpContentUri: String
          _tmpContentUri = _stmt.getText(_columnIndexOfContentUri)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpAlbumArtUri: String?
          if (_stmt.isNull(_columnIndexOfAlbumArtUri)) {
            _tmpAlbumArtUri = null
          } else {
            _tmpAlbumArtUri = _stmt.getText(_columnIndexOfAlbumArtUri)
          }
          val _tmpMimeType: String
          _tmpMimeType = _stmt.getText(_columnIndexOfMimeType)
          val _tmpBitrate: Int
          _tmpBitrate = _stmt.getLong(_columnIndexOfBitrate).toInt()
          val _tmpSampleRate: Int
          _tmpSampleRate = _stmt.getLong(_columnIndexOfSampleRate).toInt()
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          _item =
              TrackEntity(_tmpId,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumId,_tmpDurationMs,_tmpContentUri,_tmpFilePath,_tmpAlbumArtUri,_tmpMimeType,_tmpBitrate,_tmpSampleRate,_tmpDateAdded,_tmpFolderName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePlaylists(): Flow<List<PlaylistEntity>> {
    val _sql: String = "SELECT * FROM playlists ORDER BY createdAt DESC"
    return createFlow(__db, false, arrayOf("playlists")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfCreatedAt: Int = getColumnIndexOrThrow(_stmt, "createdAt")
        val _result: MutableList<PlaylistEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PlaylistEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpCreatedAt: Long
          _tmpCreatedAt = _stmt.getLong(_columnIndexOfCreatedAt)
          _item = PlaylistEntity(_tmpId,_tmpName,_tmpCreatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePlaylistTracks(playlistId: Long): Flow<List<TrackEntity>> {
    val _sql: String = """
        |
        |        SELECT t.* FROM tracks t
        |        INNER JOIN playlist_tracks pt ON t.id = pt.trackId
        |        WHERE pt.playlistId = ?
        |        ORDER BY pt.position ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("tracks", "playlist_tracks")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "albumId")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfContentUri: Int = getColumnIndexOrThrow(_stmt, "contentUri")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfAlbumArtUri: Int = getColumnIndexOrThrow(_stmt, "albumArtUri")
        val _columnIndexOfMimeType: Int = getColumnIndexOrThrow(_stmt, "mimeType")
        val _columnIndexOfBitrate: Int = getColumnIndexOrThrow(_stmt, "bitrate")
        val _columnIndexOfSampleRate: Int = getColumnIndexOrThrow(_stmt, "sampleRate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folderName")
        val _result: MutableList<TrackEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TrackEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpContentUri: String
          _tmpContentUri = _stmt.getText(_columnIndexOfContentUri)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpAlbumArtUri: String?
          if (_stmt.isNull(_columnIndexOfAlbumArtUri)) {
            _tmpAlbumArtUri = null
          } else {
            _tmpAlbumArtUri = _stmt.getText(_columnIndexOfAlbumArtUri)
          }
          val _tmpMimeType: String
          _tmpMimeType = _stmt.getText(_columnIndexOfMimeType)
          val _tmpBitrate: Int
          _tmpBitrate = _stmt.getLong(_columnIndexOfBitrate).toInt()
          val _tmpSampleRate: Int
          _tmpSampleRate = _stmt.getLong(_columnIndexOfSampleRate).toInt()
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          _item =
              TrackEntity(_tmpId,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumId,_tmpDurationMs,_tmpContentUri,_tmpFilePath,_tmpAlbumArtUri,_tmpMimeType,_tmpBitrate,_tmpSampleRate,_tmpDateAdded,_tmpFolderName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getPlaylistTrackCount(playlistId: Long): Int {
    val _sql: String = "SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeSafFolders(): Flow<List<SafFolderEntity>> {
    val _sql: String = "SELECT * FROM saf_folders ORDER BY addedAt DESC"
    return createFlow(__db, false, arrayOf("saf_folders")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfTreeUri: Int = getColumnIndexOrThrow(_stmt, "treeUri")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfAddedAt: Int = getColumnIndexOrThrow(_stmt, "addedAt")
        val _result: MutableList<SafFolderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SafFolderEntity
          val _tmpTreeUri: String
          _tmpTreeUri = _stmt.getText(_columnIndexOfTreeUri)
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpAddedAt: Long
          _tmpAddedAt = _stmt.getLong(_columnIndexOfAddedAt)
          _item = SafFolderEntity(_tmpTreeUri,_tmpDisplayName,_tmpAddedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSafFoldersOnce(): List<SafFolderEntity> {
    val _sql: String = "SELECT * FROM saf_folders"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfTreeUri: Int = getColumnIndexOrThrow(_stmt, "treeUri")
        val _columnIndexOfDisplayName: Int = getColumnIndexOrThrow(_stmt, "displayName")
        val _columnIndexOfAddedAt: Int = getColumnIndexOrThrow(_stmt, "addedAt")
        val _result: MutableList<SafFolderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SafFolderEntity
          val _tmpTreeUri: String
          _tmpTreeUri = _stmt.getText(_columnIndexOfTreeUri)
          val _tmpDisplayName: String
          _tmpDisplayName = _stmt.getText(_columnIndexOfDisplayName)
          val _tmpAddedAt: Long
          _tmpAddedAt = _stmt.getLong(_columnIndexOfAddedAt)
          _item = SafFolderEntity(_tmpTreeUri,_tmpDisplayName,_tmpAddedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLyricsByKey(trackKey: String): LyricsEntryEntity? {
    val _sql: String = "SELECT * FROM lyrics_entries WHERE trackKey = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, trackKey)
        val _columnIndexOfTrackKey: Int = getColumnIndexOrThrow(_stmt, "trackKey")
        val _columnIndexOfProviderId: Int = getColumnIndexOrThrow(_stmt, "providerId")
        val _columnIndexOfFormat: Int = getColumnIndexOrThrow(_stmt, "format")
        val _columnIndexOfRawContent: Int = getColumnIndexOrThrow(_stmt, "rawContent")
        val _columnIndexOfOffsetMs: Int = getColumnIndexOrThrow(_stmt, "offsetMs")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: LyricsEntryEntity?
        if (_stmt.step()) {
          val _tmpTrackKey: String
          _tmpTrackKey = _stmt.getText(_columnIndexOfTrackKey)
          val _tmpProviderId: String
          _tmpProviderId = _stmt.getText(_columnIndexOfProviderId)
          val _tmpFormat: String
          _tmpFormat = _stmt.getText(_columnIndexOfFormat)
          val _tmpRawContent: String
          _tmpRawContent = _stmt.getText(_columnIndexOfRawContent)
          val _tmpOffsetMs: Long
          _tmpOffsetMs = _stmt.getLong(_columnIndexOfOffsetMs)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _result =
              LyricsEntryEntity(_tmpTrackKey,_tmpProviderId,_tmpFormat,_tmpRawContent,_tmpOffsetMs,_tmpUpdatedAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getLyricsVariants(prefix: String): List<LyricsEntryEntity> {
    val _sql: String =
        "SELECT * FROM lyrics_entries WHERE trackKey LIKE ? || '%' ORDER BY updatedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, prefix)
        val _columnIndexOfTrackKey: Int = getColumnIndexOrThrow(_stmt, "trackKey")
        val _columnIndexOfProviderId: Int = getColumnIndexOrThrow(_stmt, "providerId")
        val _columnIndexOfFormat: Int = getColumnIndexOrThrow(_stmt, "format")
        val _columnIndexOfRawContent: Int = getColumnIndexOrThrow(_stmt, "rawContent")
        val _columnIndexOfOffsetMs: Int = getColumnIndexOrThrow(_stmt, "offsetMs")
        val _columnIndexOfUpdatedAt: Int = getColumnIndexOrThrow(_stmt, "updatedAt")
        val _result: MutableList<LyricsEntryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LyricsEntryEntity
          val _tmpTrackKey: String
          _tmpTrackKey = _stmt.getText(_columnIndexOfTrackKey)
          val _tmpProviderId: String
          _tmpProviderId = _stmt.getText(_columnIndexOfProviderId)
          val _tmpFormat: String
          _tmpFormat = _stmt.getText(_columnIndexOfFormat)
          val _tmpRawContent: String
          _tmpRawContent = _stmt.getText(_columnIndexOfRawContent)
          val _tmpOffsetMs: Long
          _tmpOffsetMs = _stmt.getLong(_columnIndexOfOffsetMs)
          val _tmpUpdatedAt: Long
          _tmpUpdatedAt = _stmt.getLong(_columnIndexOfUpdatedAt)
          _item =
              LyricsEntryEntity(_tmpTrackKey,_tmpProviderId,_tmpFormat,_tmpRawContent,_tmpOffsetMs,_tmpUpdatedAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getSavedQueueTracks(): List<TrackEntity> {
    val _sql: String =
        "SELECT t.* FROM tracks t INNER JOIN playback_queue pq ON t.id = pq.trackId ORDER BY pq.position ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfTitle: Int = getColumnIndexOrThrow(_stmt, "title")
        val _columnIndexOfArtist: Int = getColumnIndexOrThrow(_stmt, "artist")
        val _columnIndexOfAlbum: Int = getColumnIndexOrThrow(_stmt, "album")
        val _columnIndexOfAlbumId: Int = getColumnIndexOrThrow(_stmt, "albumId")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfContentUri: Int = getColumnIndexOrThrow(_stmt, "contentUri")
        val _columnIndexOfFilePath: Int = getColumnIndexOrThrow(_stmt, "filePath")
        val _columnIndexOfAlbumArtUri: Int = getColumnIndexOrThrow(_stmt, "albumArtUri")
        val _columnIndexOfMimeType: Int = getColumnIndexOrThrow(_stmt, "mimeType")
        val _columnIndexOfBitrate: Int = getColumnIndexOrThrow(_stmt, "bitrate")
        val _columnIndexOfSampleRate: Int = getColumnIndexOrThrow(_stmt, "sampleRate")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfFolderName: Int = getColumnIndexOrThrow(_stmt, "folderName")
        val _result: MutableList<TrackEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: TrackEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpTitle: String
          _tmpTitle = _stmt.getText(_columnIndexOfTitle)
          val _tmpArtist: String
          _tmpArtist = _stmt.getText(_columnIndexOfArtist)
          val _tmpAlbum: String
          _tmpAlbum = _stmt.getText(_columnIndexOfAlbum)
          val _tmpAlbumId: Long
          _tmpAlbumId = _stmt.getLong(_columnIndexOfAlbumId)
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpContentUri: String
          _tmpContentUri = _stmt.getText(_columnIndexOfContentUri)
          val _tmpFilePath: String
          _tmpFilePath = _stmt.getText(_columnIndexOfFilePath)
          val _tmpAlbumArtUri: String?
          if (_stmt.isNull(_columnIndexOfAlbumArtUri)) {
            _tmpAlbumArtUri = null
          } else {
            _tmpAlbumArtUri = _stmt.getText(_columnIndexOfAlbumArtUri)
          }
          val _tmpMimeType: String
          _tmpMimeType = _stmt.getText(_columnIndexOfMimeType)
          val _tmpBitrate: Int
          _tmpBitrate = _stmt.getLong(_columnIndexOfBitrate).toInt()
          val _tmpSampleRate: Int
          _tmpSampleRate = _stmt.getLong(_columnIndexOfSampleRate).toInt()
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpFolderName: String
          _tmpFolderName = _stmt.getText(_columnIndexOfFolderName)
          _item =
              TrackEntity(_tmpId,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumId,_tmpDurationMs,_tmpContentUri,_tmpFilePath,_tmpAlbumArtUri,_tmpMimeType,_tmpBitrate,_tmpSampleRate,_tmpDateAdded,_tmpFolderName)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteTracksNotIn(validIds: List<Long>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM tracks WHERE id NOT IN (")
    val _inputSize: Int = validIds.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: Long in validIds) {
          _stmt.bindLong(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearAllTracks() {
    val _sql: String = "DELETE FROM tracks"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deletePlaylist(playlistId: Long) {
    val _sql: String = "DELETE FROM playlists WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearPlaylistTracks(playlistId: Long) {
    val _sql: String = "DELETE FROM playlist_tracks WHERE playlistId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
    val _sql: String = "DELETE FROM playlist_tracks WHERE playlistId = ? AND trackId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playlistId)
        _argIndex = 2
        _stmt.bindLong(_argIndex, trackId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteSafFolder(treeUri: String) {
    val _sql: String = "DELETE FROM saf_folders WHERE treeUri = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, treeUri)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateLyricsOffset(
    trackKey: String,
    offsetMs: Long,
    updatedAt: Long,
  ) {
    val _sql: String = "UPDATE lyrics_entries SET offsetMs = ?, updatedAt = ? WHERE trackKey = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, offsetMs)
        _argIndex = 2
        _stmt.bindLong(_argIndex, updatedAt)
        _argIndex = 3
        _stmt.bindText(_argIndex, trackKey)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearQueue() {
    val _sql: String = "DELETE FROM playback_queue"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
