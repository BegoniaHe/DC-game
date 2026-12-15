package com.example.media

import android.content.Context
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

object BitmapLoader {
    fun loadDrawable(context: Context, @DrawableRes resId: Int): ImageBitmap {
        val opts = BitmapFactory.Options().apply {
            inScaled = false
        }
        val bmp = BitmapFactory.decodeResource(context.resources, resId, opts)
        return bmp.asImageBitmap()
    }

    fun loadPngFile(path: String?): ImageBitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val opts = BitmapFactory.Options().apply { inScaled = false }
            BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
        }.getOrNull()
    }

    fun loadGifFile(path: String?): DecodedGif? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            GifDecoder.decode(file.readBytes())
        }.getOrNull()
    }
}
