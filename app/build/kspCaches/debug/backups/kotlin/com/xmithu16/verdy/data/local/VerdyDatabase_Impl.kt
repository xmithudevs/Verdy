package com.xmithu16.verdy.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class VerdyDatabase_Impl : VerdyDatabase() {
  private val _verdyDao: Lazy<VerdyDao> = lazy {
    VerdyDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1,
        "088de3d31728ce7d15e385fd3ff7e60c", "da07eb9e577f3e49f78a0c4a99bf1479") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `tracks` (`id` INTEGER NOT NULL, `title` TEXT NOT NULL, `artist` TEXT NOT NULL, `album` TEXT NOT NULL, `albumId` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `contentUri` TEXT NOT NULL, `filePath` TEXT NOT NULL, `albumArtUri` TEXT, `mimeType` TEXT NOT NULL, `bitrate` INTEGER NOT NULL, `sampleRate` INTEGER NOT NULL, `dateAdded` INTEGER NOT NULL, `folderName` TEXT NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `playlists` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `playlist_tracks` (`playlistId` INTEGER NOT NULL, `trackId` INTEGER NOT NULL, `position` INTEGER NOT NULL, PRIMARY KEY(`playlistId`, `trackId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `saf_folders` (`treeUri` TEXT NOT NULL, `displayName` TEXT NOT NULL, `addedAt` INTEGER NOT NULL, PRIMARY KEY(`treeUri`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `lyrics_entries` (`trackKey` TEXT NOT NULL, `providerId` TEXT NOT NULL, `format` TEXT NOT NULL, `rawContent` TEXT NOT NULL, `offsetMs` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`trackKey`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `playback_queue` (`position` INTEGER NOT NULL, `trackId` INTEGER NOT NULL, PRIMARY KEY(`position`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '088de3d31728ce7d15e385fd3ff7e60c')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `tracks`")
        connection.execSQL("DROP TABLE IF EXISTS `playlists`")
        connection.execSQL("DROP TABLE IF EXISTS `playlist_tracks`")
        connection.execSQL("DROP TABLE IF EXISTS `saf_folders`")
        connection.execSQL("DROP TABLE IF EXISTS `lyrics_entries`")
        connection.execSQL("DROP TABLE IF EXISTS `playback_queue`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsTracks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTracks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("title", TableInfo.Column("title", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("artist", TableInfo.Column("artist", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("album", TableInfo.Column("album", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("albumId", TableInfo.Column("albumId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("durationMs", TableInfo.Column("durationMs", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("contentUri", TableInfo.Column("contentUri", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("filePath", TableInfo.Column("filePath", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("albumArtUri", TableInfo.Column("albumArtUri", "TEXT", false, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("mimeType", TableInfo.Column("mimeType", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("bitrate", TableInfo.Column("bitrate", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("sampleRate", TableInfo.Column("sampleRate", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("dateAdded", TableInfo.Column("dateAdded", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsTracks.put("folderName", TableInfo.Column("folderName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTracks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTracks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoTracks: TableInfo = TableInfo("tracks", _columnsTracks, _foreignKeysTracks,
            _indicesTracks)
        val _existingTracks: TableInfo = read(connection, "tracks")
        if (!_infoTracks.equals(_existingTracks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |tracks(com.xmithu16.verdy.data.local.TrackEntity).
              | Expected:
              |""".trimMargin() + _infoTracks + """
              |
              | Found:
              |""".trimMargin() + _existingTracks)
        }
        val _columnsPlaylists: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlaylists.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlaylists.put("name", TableInfo.Column("name", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlaylists.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlaylists: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPlaylists: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPlaylists: TableInfo = TableInfo("playlists", _columnsPlaylists,
            _foreignKeysPlaylists, _indicesPlaylists)
        val _existingPlaylists: TableInfo = read(connection, "playlists")
        if (!_infoPlaylists.equals(_existingPlaylists)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |playlists(com.xmithu16.verdy.data.local.PlaylistEntity).
              | Expected:
              |""".trimMargin() + _infoPlaylists + """
              |
              | Found:
              |""".trimMargin() + _existingPlaylists)
        }
        val _columnsPlaylistTracks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlaylistTracks.put("playlistId", TableInfo.Column("playlistId", "INTEGER", true, 1,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlaylistTracks.put("trackId", TableInfo.Column("trackId", "INTEGER", true, 2, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlaylistTracks.put("position", TableInfo.Column("position", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlaylistTracks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPlaylistTracks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPlaylistTracks: TableInfo = TableInfo("playlist_tracks", _columnsPlaylistTracks,
            _foreignKeysPlaylistTracks, _indicesPlaylistTracks)
        val _existingPlaylistTracks: TableInfo = read(connection, "playlist_tracks")
        if (!_infoPlaylistTracks.equals(_existingPlaylistTracks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |playlist_tracks(com.xmithu16.verdy.data.local.PlaylistTrackCrossRef).
              | Expected:
              |""".trimMargin() + _infoPlaylistTracks + """
              |
              | Found:
              |""".trimMargin() + _existingPlaylistTracks)
        }
        val _columnsSafFolders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSafFolders.put("treeUri", TableInfo.Column("treeUri", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSafFolders.put("displayName", TableInfo.Column("displayName", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSafFolders.put("addedAt", TableInfo.Column("addedAt", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSafFolders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSafFolders: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSafFolders: TableInfo = TableInfo("saf_folders", _columnsSafFolders,
            _foreignKeysSafFolders, _indicesSafFolders)
        val _existingSafFolders: TableInfo = read(connection, "saf_folders")
        if (!_infoSafFolders.equals(_existingSafFolders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |saf_folders(com.xmithu16.verdy.data.local.SafFolderEntity).
              | Expected:
              |""".trimMargin() + _infoSafFolders + """
              |
              | Found:
              |""".trimMargin() + _existingSafFolders)
        }
        val _columnsLyricsEntries: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLyricsEntries.put("trackKey", TableInfo.Column("trackKey", "TEXT", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLyricsEntries.put("providerId", TableInfo.Column("providerId", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLyricsEntries.put("format", TableInfo.Column("format", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLyricsEntries.put("rawContent", TableInfo.Column("rawContent", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLyricsEntries.put("offsetMs", TableInfo.Column("offsetMs", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsLyricsEntries.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLyricsEntries: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesLyricsEntries: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoLyricsEntries: TableInfo = TableInfo("lyrics_entries", _columnsLyricsEntries,
            _foreignKeysLyricsEntries, _indicesLyricsEntries)
        val _existingLyricsEntries: TableInfo = read(connection, "lyrics_entries")
        if (!_infoLyricsEntries.equals(_existingLyricsEntries)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |lyrics_entries(com.xmithu16.verdy.data.local.LyricsEntryEntity).
              | Expected:
              |""".trimMargin() + _infoLyricsEntries + """
              |
              | Found:
              |""".trimMargin() + _existingLyricsEntries)
        }
        val _columnsPlaybackQueue: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlaybackQueue.put("position", TableInfo.Column("position", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsPlaybackQueue.put("trackId", TableInfo.Column("trackId", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlaybackQueue: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPlaybackQueue: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPlaybackQueue: TableInfo = TableInfo("playback_queue", _columnsPlaybackQueue,
            _foreignKeysPlaybackQueue, _indicesPlaybackQueue)
        val _existingPlaybackQueue: TableInfo = read(connection, "playback_queue")
        if (!_infoPlaybackQueue.equals(_existingPlaybackQueue)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |playback_queue(com.xmithu16.verdy.data.local.PlaybackQueueEntity).
              | Expected:
              |""".trimMargin() + _infoPlaybackQueue + """
              |
              | Found:
              |""".trimMargin() + _existingPlaybackQueue)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "tracks", "playlists",
        "playlist_tracks", "saf_folders", "lyrics_entries", "playback_queue")
  }

  public override fun clearAllTables() {
    super.performClear(false, "tracks", "playlists", "playlist_tracks", "saf_folders",
        "lyrics_entries", "playback_queue")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(VerdyDao::class, VerdyDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun dao(): VerdyDao = _verdyDao.value
}
