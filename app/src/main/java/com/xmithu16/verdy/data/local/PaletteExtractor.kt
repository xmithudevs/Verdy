package com.xmithu16.verdy.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.palette.graphics.Palette
import com.xmithu16.verdy.data.model.PaletteSwatches
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PaletteExtractor {

    suspend fun extract(context: Context, artUri: Uri?, contentUri: Uri?): PaletteSwatches =
        withContext(Dispatchers.IO) {
            val bitmap = loadSmallBitmap(context, artUri) ?: loadEmbeddedBitmap(context, contentUri)
            if (bitmap == null) return@withContext PaletteSwatches.Default

            val palette = Palette.from(bitmap)
                .maximumColorCount(16)
                .generate()

            val primary = palette.vibrantSwatch?.rgb
                ?: palette.dominantSwatch?.rgb
                ?: PaletteSwatches.Default.primary
            val secondary = palette.darkVibrantSwatch?.rgb
                ?: palette.mutedSwatch?.rgb
                ?: PaletteSwatches.Default.secondary
            val tertiary = palette.lightVibrantSwatch?.rgb
                ?: palette.darkMutedSwatch?.rgb
                ?: PaletteSwatches.Default.tertiary
            val quaternary = palette.darkMutedSwatch?.rgb
                ?: PaletteSwatches.Default.quaternary
            val accent = palette.vibrantSwatch?.rgb
                ?: palette.lightVibrantSwatch?.rgb
                ?: PaletteSwatches.Default.accent

            bitmap.recycle()
            PaletteSwatches(
                primary = primary,
                secondary = secondary,
                tertiary = tertiary,
                quaternary = quaternary,
                accent = accent
            )
        }

    private fun loadSmallBitmap(context: Context, uri: Uri?): Bitmap? {
        if (uri == null) return null
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val options = BitmapFactory.Options().apply { inSampleSize = 4 }
                BitmapFactory.decodeStream(stream, null, options)
            }
        }.getOrNull()
    }

    private fun loadEmbeddedBitmap(context: Context, contentUri: Uri?): Bitmap? {
        if (contentUri == null) return null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, contentUri)
            val bytes = retriever.embeddedPicture ?: return null
            val options = BitmapFactory.Options().apply { inSampleSize = 4 }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}
