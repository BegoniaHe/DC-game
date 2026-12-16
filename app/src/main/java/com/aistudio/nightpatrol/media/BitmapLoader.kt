package com.aistudio.nightpatrol.media

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * Decodes the pixel-art bitmaps used by the game.
 *
 * Every decode keeps the source pixel grid intact (`inScaled = false`) because each draw call
 * renders into an explicit destination size and relies on `FilterQuality.None`.
 */
object BitmapLoader {
    private fun decodeOptions() = BitmapFactory.Options().apply { inScaled = false }

    fun decodeResource(
        resources: Resources,
        @DrawableRes resId: Int,
    ): Bitmap? = BitmapFactory.decodeResource(resources, resId, decodeOptions())

    fun decodeFile(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        if (!File(path).isFile) return null
        return runCatching { BitmapFactory.decodeFile(path, decodeOptions()) }.getOrNull()
    }

    /** Decodes a bundled drawable. Fails loudly: every caller passes a resource it ships itself. */
    fun loadDrawable(
        resources: Resources,
        @DrawableRes resId: Int,
    ): ImageBitmap =
        checkNotNull(decodeResource(resources, resId)) {
            "Drawable resource 0x${resId.toString(HEX_RADIX)} could not be decoded"
        }.asImageBitmap()

    fun loadPngFile(path: String?): ImageBitmap? = decodeFile(path)?.asImageBitmap()

    fun loadGifFile(path: String?): DecodedGif? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.isFile) return null
        return runCatching { GifDecoder.decode(file.readBytes()) }.getOrNull()
    }

    /**
     * Returns a copy of [source] mirrored on its horizontal axis. Used for the pipe cap that hangs
     * down from the top of the stage.
     */
    fun flipVertical(source: Bitmap): Bitmap {
        val matrix = Matrix().apply { postScale(1f, -1f) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, false)
    }

    private const val HEX_RADIX = 16
}
