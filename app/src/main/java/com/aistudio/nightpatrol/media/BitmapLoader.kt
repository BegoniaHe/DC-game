package com.aistudio.nightpatrol.media

import android.content.Context
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/** Decodes drawables and user-supplied image files, always without density scaling. */
object BitmapLoader {
    fun loadDrawable(
        context: Context,
        @DrawableRes resId: Int,
    ): ImageBitmap =
        BitmapFactory
            .decodeResource(context.resources, resId, noScaleOptions())
            .asImageBitmap()

    fun loadPngFile(path: String?): ImageBitmap? {
        val file = path?.let(::File)?.takeIf { it.isFile } ?: return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath, noScaleOptions())?.asImageBitmap()
        }.getOrNull()
    }

    fun loadGifFile(path: String?): DecodedGif? {
        val file = path?.let(::File)?.takeIf { it.isFile } ?: return null
        return runCatching { GifDecoder.decode(file.readBytes()) }.getOrNull()
    }

    private fun noScaleOptions() = BitmapFactory.Options().apply { inScaled = false }
}
