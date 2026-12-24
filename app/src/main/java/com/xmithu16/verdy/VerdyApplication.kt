package com.xmithu16.verdy

import android.app.Application
import com.xmithu16.verdy.data.local.MediaStoreScanner
import com.xmithu16.verdy.data.local.SettingsRepository
import com.xmithu16.verdy.data.local.VerdyDatabase
import com.xmithu16.verdy.lyrics.LyricsRepository

class VerdyApplication : Application() {
    val database by lazy { VerdyDatabase.getInstance(this) }
    val settingsRepository by lazy { SettingsRepository(this) }
    val scanner by lazy { MediaStoreScanner(this) }
    val lyricsRepository by lazy { LyricsRepository(this, database.dao()) }
}
