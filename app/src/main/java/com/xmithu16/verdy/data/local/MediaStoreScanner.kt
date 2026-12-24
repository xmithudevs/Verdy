package com.xmithu16.verdy.data.local

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.documentfile.provider.DocumentFile
import com.xmithu16.verdy.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MediaStoreScanner(private val context: Context) {

    private val audioExtensions = setOf("mp3", "flac", "wav", "ogg", "m4a", "aac", "opus", "alac")

    suspend fun scanAll(safFolderUris: List<String>): List<Track> = withContext(Dispatchers.IO) {
        val result = linkedMapOf<String, Track>()

        // 1. Scan MediaStore Audio
        scanMediaStore().forEach { track ->
            result[track.filePath.ifBlank { track.contentUri.toString() }] = track
        }

        // 2. Scan SAF user-picked folders
        safFolderUris.forEach { uriStr ->
            runCatching {
                val treeUri = Uri.parse(uriStr)
                val root = DocumentFile.fromTreeUri(context, treeUri)
                if (root != null && root.exists()) {
                    scanDocumentTree(root, root.name ?: "Folder", result)
                }
            }
        }

        result.values.toList()
    }

    private fun scanMediaStore(): List<Track> {
        val tracks = mutableListOf<Track>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATE_ADDED
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} > 2000"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

        context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Unknown Title"
                val artist = cursor.getString(artistCol)?.takeIf { it.isNotBlank() && it != "<unknown>" } ?: "Unknown Artist"
                val album = cursor.getString(albumCol)?.takeIf { it.isNotBlank() } ?: "Unknown Album"
                val albumId = cursor.getLong(albumIdCol)
                val durationMs = cursor.getLong(durationCol)
                val filePath = cursor.getString(dataCol) ?: ""
                val mimeType = cursor.getString(mimeCol) ?: "audio/mpeg"
                val dateAdded = cursor.getLong(dateCol)

                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                val albumArtUri = ContentUris.withAppendedId(
                    Uri.parse("content://media/external/audio/albumart"),
                    albumId
                )
                val folderName = File(filePath).parentFile?.name ?: "Music"

                tracks.add(
                    Track(
                        id = id,
                        title = title,
                        artist = artist,
                        album = album,
                        albumId = albumId,
                        durationMs = durationMs,
                        contentUri = contentUri,
                        filePath = filePath,
                        albumArtUri = albumArtUri,
                        mimeType = mimeType,
                        dateAdded = dateAdded,
                        folderName = folderName
                    )
                )
            }
        }
        return tracks
    }

    private fun scanDocumentTree(
        dir: DocumentFile,
        folderName: String,
        out: MutableMap<String, Track>
    ) {
        dir.listFiles().forEach { file ->
            if (file.isDirectory) {
                scanDocumentTree(file, file.name ?: folderName, out)
            } else if (file.isFile) {
                val name = file.name ?: return@forEach
                val ext = name.substringAfterLast('.', "").lowercase()
                if (ext in audioExtensions) {
                    val uriStr = file.uri.toString()
                    if (!out.containsKey(uriStr)) {
                        val track = extractSafTrack(file, folderName)
                        if (track != null) {
                            out[uriStr] = track
                        }
                    }
                }
            }
        }
    }

    private fun extractSafTrack(file: DocumentFile, folderName: String): Track? {
        val uri = file.uri
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() }
                ?: (file.name?.substringBeforeLast('.') ?: "Unknown Title")
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() } ?: "Unknown Artist"
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.takeIf { it.isNotBlank() } ?: folderName
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                ?.toIntOrNull() ?: 0
            val sampleRate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)?.toIntOrNull() ?: 0
            } else 0

            val syntheticId = uri.toString().hashCode().toLong() and 0x7FFFFFFFL or (1L shl 40)
            Track(
                id = syntheticId,
                title = title,
                artist = artist,
                album = album,
                albumId = syntheticId,
                durationMs = duration,
                contentUri = uri,
                filePath = uri.toString(),
                albumArtUri = uri,
                mimeType = file.type ?: "audio/*",
                bitrate = bitrate,
                sampleRate = sampleRate,
                dateAdded = file.lastModified(),
                folderName = folderName
            )
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}
