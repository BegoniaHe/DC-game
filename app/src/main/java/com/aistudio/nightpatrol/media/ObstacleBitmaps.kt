package com.aistudio.nightpatrol.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.aistudio.nightpatrol.model.ObstacleSkin
import java.io.File

/** Cap and body bitmaps for one obstacle, with the cap pre-flipped for the top obstacle. */
data class ObstacleBitmaps(
    val capUpright: ImageBitmap,
    val capInverted: ImageBitmap,
    val body: ImageBitmap,
)

/**
 * Decodes the cap and body bitmaps for [skin].
 *
 * Returns `null` when a custom skin is missing one of its files. When [fallbackToBuiltIn]
 * is set an incomplete custom skin falls back to the first built-in one, so the running
 * game always has something to draw.
 */
fun loadObstacleBitmaps(
    context: Context,
    skin: ObstacleSkin,
    fallbackToBuiltIn: Boolean = false,
): ObstacleBitmaps? {
    val options = BitmapFactory.Options().apply { inScaled = false }
    val resolved =
        if (fallbackToBuiltIn && skin is ObstacleSkin.Custom && !skin.isComplete) {
            ObstacleSkin.builtIns.first()
        } else {
            skin
        }

    val cap = decodePart(context, resolved, options, isCap = true) ?: return null
    val body = decodePart(context, resolved, options, isCap = false) ?: return null
    return ObstacleBitmaps(
        capUpright = cap.asImageBitmap(),
        capInverted = flipVertically(cap).asImageBitmap(),
        body = body.asImageBitmap(),
    )
}

private fun decodePart(
    context: Context,
    skin: ObstacleSkin,
    options: BitmapFactory.Options,
    isCap: Boolean,
): Bitmap? =
    when (skin) {
        is ObstacleSkin.BuiltIn -> {
            BitmapFactory.decodeResource(
                context.resources,
                if (isCap) skin.capResId else skin.bodyResId,
                options,
            )
        }

        is ObstacleSkin.Custom -> {
            val path = if (isCap) skin.capPath else skin.bodyPath
            path?.takeIf { File(it).isFile }?.let { BitmapFactory.decodeFile(it, options) }
        }
    }

private fun flipVertically(source: Bitmap): Bitmap {
    val matrix = Matrix().apply { postScale(1f, -1f) }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, false)
}
