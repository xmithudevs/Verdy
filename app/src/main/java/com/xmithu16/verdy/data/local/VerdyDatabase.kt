package com.xmithu16.verdy.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TrackEntity::class,
        PlaylistEntity::class,
        PlaylistTrackCrossRef::class,
        SafFolderEntity::class,
        LyricsEntryEntity::class,
        PlaybackQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VerdyDatabase : RoomDatabase() {
    abstract fun dao(): VerdyDao

    companion object {
        @Volatile
        private var INSTANCE: VerdyDatabase? = null

        fun getInstance(context: Context): VerdyDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VerdyDatabase::class.java,
                    "verdy_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
