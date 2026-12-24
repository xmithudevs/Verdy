package com.xmithu16.verdy.lyrics

import android.content.Context
import android.net.Uri
import com.xmithu16.verdy.data.local.LyricsEntryEntity
import com.xmithu16.verdy.data.local.VerdyDao
import com.xmithu16.verdy.data.model.LyricsProviderSource
import com.xmithu16.verdy.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class LyricsRepository(
    private val context: Context,
    private val dao: VerdyDao
) {
    fun buildBaseTrackKey(track: Track): String {
        val normTitle = track.title.lowercase().replace(Regex("[^a-z0-9]"), "")
        val normArtist = track.artist.lowercase().replace(Regex("[^a-z0-9]"), "")
        return "${normTitle}_${normArtist}_${track.id}"
    }

    private fun buildProviderKey(track: Track, provider: LyricsProviderSource): String {
        return "${buildBaseTrackKey(track)}::${provider.id}"
    }

    suspend fun loadLyricsForTrack(
        track: Track,
        preferredProvider: LyricsProviderSource
    ): LyricsDocument? = withContext(Dispatchers.IO) {
        // 1. Check Room for explicit provider entry first
        val providerKey = buildProviderKey(track, preferredProvider)
        dao.getLyricsByKey(providerKey)?.let { entity ->
            return@withContext LyricsParser.parse(
                raw = entity.rawContent,
                trackKey = entity.trackKey,
                provider = preferredProvider,
                offsetMs = entity.offsetMs
            )
        }

        // 2. Check any cached/edited variant in Room for this track
        val variants = dao.getLyricsVariants(buildBaseTrackKey(track))
        if (variants.isNotEmpty()) {
            val best = variants.first()
            val resolvedProvider = LyricsProviderSource.entries.find { it.id == best.providerId }
                ?: LyricsProviderSource.AUTO_LOCAL
            return@withContext LyricsParser.parse(
                raw = best.rawContent,
                trackKey = best.trackKey,
                provider = resolvedProvider,
                offsetMs = best.offsetMs
            )
        }

        // 3. Auto-discover sidecar .ttml or .lrc next to the audio file
        val sidecar = findSidecarLyrics(track.filePath)
        if (sidecar != null) {
            val (raw, formatProvider) = sidecar
            val doc = LyricsParser.parse(
                raw = raw,
                trackKey = providerKey,
                provider = formatProvider,
                offsetMs = 0L
            )
            // Cache in Room so user can edit / adjust ms offset
            dao.upsertLyrics(
                LyricsEntryEntity(
                    trackKey = providerKey,
                    providerId = formatProvider.id,
                    format = doc.format.name,
                    rawContent = raw,
                    offsetMs = 0L
                )
            )
            return@withContext doc
        }

        null
    }

    suspend fun getAvailableCachedProviders(track: Track): List<LyricsProviderSource> =
        withContext(Dispatchers.IO) {
            val variants = dao.getLyricsVariants(buildBaseTrackKey(track))
            variants.mapNotNull { entity ->
                LyricsProviderSource.entries.find { it.id == entity.providerId }
            }.distinct()
        }

    suspend fun saveCustomLyrics(
        track: Track,
        provider: LyricsProviderSource,
        rawContent: String,
        offsetMs: Long
    ): LyricsDocument = withContext(Dispatchers.IO) {
        val key = buildProviderKey(track, provider)
        val doc = LyricsParser.parse(rawContent, key, provider, offsetMs)
        dao.upsertLyrics(
            LyricsEntryEntity(
                trackKey = key,
                providerId = provider.id,
                format = doc.format.name,
                rawContent = rawContent,
                offsetMs = offsetMs
            )
        )
        doc
    }

    suspend fun updateOffsetMs(track: Track, provider: LyricsProviderSource, offsetMs: Long) =
        withContext(Dispatchers.IO) {
            val key = buildProviderKey(track, provider)
            val existing = dao.getLyricsByKey(key)
            if (existing != null) {
                dao.updateLyricsOffset(key, offsetMs)
            } else {
                val variants = dao.getLyricsVariants(buildBaseTrackKey(track))
                variants.firstOrNull()?.let {
                    dao.updateLyricsOffset(it.trackKey, offsetMs)
                }
            }
        }

    suspend fun importFromUri(
        track: Track,
        uri: Uri,
        provider: LyricsProviderSource
    ): LyricsDocument? = withContext(Dispatchers.IO) {
        val raw = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull() ?: return@withContext null

        saveCustomLyrics(track, provider, raw, 0L)
    }

    private fun findSidecarLyrics(filePath: String): Pair<String, LyricsProviderSource>? {
        if (filePath.isBlank() || filePath.startsWith("content://")) return null
        val audioFile = File(filePath)
        val parent = audioFile.parentFile ?: return null
        if (!parent.exists() || !parent.canRead()) return null
        val baseName = audioFile.nameWithoutExtension

        val candidates = listOf(
            File(parent, "$baseName.ttml") to LyricsProviderSource.BETTER_LYRICS,
            File(parent, "$baseName.lrc") to LyricsProviderSource.LRCLIB,
            File(parent, "$baseName.elrc") to LyricsProviderSource.LRC_RED
        )
        for ((file, prov) in candidates) {
            if (file.exists() && file.canRead()) {
                val text = runCatching { file.readText() }.getOrNull()
                if (!text.isNullOrBlank()) return text to prov
            }
        }
        return null
    }
}
