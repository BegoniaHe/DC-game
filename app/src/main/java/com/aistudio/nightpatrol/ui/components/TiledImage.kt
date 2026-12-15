package com.aistudio.nightpatrol.ui.components

import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * Draws [image] tiled horizontally across the full height of this [DrawScope].
 *
 * Every tile keeps the aspect ratio of the source bitmap, so the artwork is never stretched.
 * [scrollOffsetPx] shifts the whole pattern to the left, which is how the scrolling game
 * background is produced. When [centerHorizontally] is set the pattern starts from a centred
 * tile, so a single tile stays centred in the viewport; otherwise tiling starts at the left edge.
 */
fun DrawScope.drawTiledImage(
    image: ImageBitmap,
    tileHeight: Int,
    scrollOffsetPx: Float,
    centerHorizontally: Boolean = true,
) {
    val tileH = tileHeight.coerceAtLeast(1)
    val aspect = image.width.toFloat() / image.height.toFloat()
    val tileW = (tileH * aspect).roundToInt().coerceAtLeast(1)
    val screenWidth = size.width.roundToInt()
    val scroll = ((scrollOffsetPx.roundToInt() % tileW) + tileW) % tileW

    var x = if (centerHorizontally) ((screenWidth - tileW) / 2f).roundToInt() else 0
    x -= scroll
    while (x > 0) {
        x -= tileW
    }
    while (x < screenWidth) {
        drawImage(
            image = image,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(image.width, image.height),
            dstOffset = IntOffset(x, 0),
            dstSize = IntSize(tileW, tileH),
            filterQuality = FilterQuality.None,
        )
        x += tileW
    }
}
