package com.aistudio.nightpatrol.media

import androidx.compose.ui.graphics.ImageBitmap

/** A single decoded GIF frame and how long it stays on screen. */
data class GifFrame(
    val bitmap: ImageBitmap,
    val delayMs: Int,
)

/**
 * A fully decoded animated GIF.
 *
 * [frames] is guaranteed to be non-empty, so callers can index it without null checks.
 */
data class DecodedGif(
    val width: Int,
    val height: Int,
    val frames: List<GifFrame>,
    val totalDurationMs: Int,
) {
    init {
        require(frames.isNotEmpty()) { "A decoded GIF must contain at least one frame." }
    }

    /** Returns the frame visible at [elapsedMs] into the animation loop. */
    fun frameAtElapsedMs(elapsedMs: Long): GifFrame {
        if (frames.size == 1 || totalDurationMs <= 0) return frames.first()

        var remainingMs = (elapsedMs % totalDurationMs).toInt()
        for (frame in frames) {
            if (remainingMs < frame.delayMs) return frame
            remainingMs -= frame.delayMs
        }
        return frames.last()
    }
}
