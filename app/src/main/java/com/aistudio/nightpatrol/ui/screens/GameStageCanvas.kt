package com.aistudio.nightpatrol.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.aistudio.nightpatrol.game.FlappyGameSimulation
import com.aistudio.nightpatrol.game.GameConstants
import com.aistudio.nightpatrol.media.DecodedGif
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** The pipe cap (upright and mirrored) plus the body tile, all decoded at source resolution. */
internal data class LoadedPipeBitmaps(
    val capUpright: ImageBitmap,
    val capInverted: ImageBitmap,
    val body: ImageBitmap,
)

/** Every bitmap the game stage needs for the current skin selection. */
internal data class GameStageArtwork(
    val background: ImageBitmap,
    val pipes: LoadedPipeBitmaps,
    val staticCharacter: ImageBitmap?,
    val animatedCharacter: DecodedGif?,
)

/**
 * Draws one frame of a run: scrolling backdrop, obstacle pairs, and the character.
 *
 * Everything is placed in virtual stage units (a 360 x 640 playfield) and scaled by
 * `size.height / VIRTUAL_HEIGHT`, then rounded to whole pixels so the pixel art stays crisp.
 *
 * @param characterElapsedMs wall-clock time used to pick the current GIF frame. The Canvas must
 *   read it unconditionally so this draw pass is invalidated on every animation frame.
 */
internal fun DrawScope.drawGameScene(
    simulation: FlappyGameSimulation,
    artwork: GameStageArtwork,
    characterElapsedMs: Int,
) {
    val scale = size.height / GameConstants.VIRTUAL_HEIGHT
    val shake = canvasShake(simulation.shakeElapsedMs)

    translate(left = shake.x, top = shake.y) {
        drawScrollingBackground(artwork.background, simulation.bgScrollVirtualPx, scale)
        drawPipes(simulation, artwork.pipes, scale)
        drawCharacter(simulation, artwork, characterElapsedMs, scale)
    }
}

/** Decaying sine wobble applied to the whole scene right after a crash. */
private fun DrawScope.canvasShake(elapsedMs: Float): Offset {
    if (elapsedMs >= GameConstants.SCREEN_SHAKE_DURATION_MS) return Offset.Zero
    val progress = elapsedMs / GameConstants.SCREEN_SHAKE_DURATION_MS
    val decay = (1f - progress) * (1f - progress)
    val amplitude = 8.dp.toPx()
    val frequency = progress * 10f * PI.toFloat()
    return Offset(
        x = sin(frequency) * amplitude * decay,
        y = sin(frequency * 1.37f) * amplitude * 0.6f * decay,
    )
}

private fun DrawScope.drawScrollingBackground(
    background: ImageBitmap,
    scrollVirtualPx: Float,
    scale: Float,
) {
    val aspect = background.width.toFloat() / background.height.toFloat()
    val tileH = size.height.roundToInt().coerceAtLeast(1)
    val tileW = (tileH * aspect).roundToInt().coerceAtLeast(1)
    val scrollScreen = scrollVirtualPx * scale
    val offset = (((scrollScreen % tileW) + tileW) % tileW).roundToInt() % tileW
    val screenW = size.width.roundToInt()

    var tileLeft = -offset
    while (tileLeft < screenW) {
        drawArtwork(
            image = background,
            left = tileLeft,
            top = 0,
            width = tileW,
            height = tileH,
        )
        tileLeft += tileW
    }
}

private fun DrawScope.drawPipes(
    simulation: FlappyGameSimulation,
    pipes: LoadedPipeBitmaps,
    scale: Float,
) {
    val pipeW = (GameConstants.PIPE_WIDTH * scale).roundToInt().coerceAtLeast(1)
    val capH = (pipeW * pipes.capUpright.aspect()).roundToInt().coerceAtLeast(1)
    val bodyTileH = (pipeW * pipes.body.aspect()).roundToInt().coerceAtLeast(1)
    val screenH = size.height.roundToInt()

    for (pipe in simulation.pipes) {
        val left = (pipe.x * scale).roundToInt()
        val gapTop = (pipe.gapTopY * scale).roundToInt()
        val gapBottom = (pipe.gapBottomY * scale).roundToInt()

        clipRect(
            left = left.toFloat(),
            top = 0f,
            right = (left + pipeW).toFloat(),
            bottom = gapTop.toFloat(),
        ) {
            val capTop = gapTop - capH
            drawArtwork(pipes.capInverted, left, capTop, pipeW, capH)
            drawBodyUpwards(pipes.body, left, capTop + SEAM_OVERLAP_PX, pipeW, bodyTileH)
        }

        clipRect(
            left = left.toFloat(),
            top = gapBottom.toFloat(),
            right = (left + pipeW).toFloat(),
            bottom = size.height,
        ) {
            drawArtwork(pipes.capUpright, left, gapBottom, pipeW, capH)
            drawBodyDownwards(
                body = pipes.body,
                left = left,
                startY = gapBottom + capH - SEAM_OVERLAP_PX,
                pipeW = pipeW,
                bodyTileH = bodyTileH,
                screenH = screenH,
            )
        }
    }
}

/** Stacks body tiles from [bottomY] up past the top edge, overlapping by one pixel per seam. */
private fun DrawScope.drawBodyUpwards(
    body: ImageBitmap,
    left: Int,
    bottomY: Int,
    pipeW: Int,
    bodyTileH: Int,
) {
    var tileBottom = bottomY
    while (tileBottom > 0) {
        val tileTop = tileBottom - bodyTileH
        drawArtwork(body, left, tileTop, pipeW, bodyTileH)
        tileBottom = tileTop + SEAM_OVERLAP_PX
    }
}

/** Stacks body tiles from [startY] down past the bottom edge, overlapping by one pixel per seam. */
private fun DrawScope.drawBodyDownwards(
    body: ImageBitmap,
    left: Int,
    startY: Int,
    pipeW: Int,
    bodyTileH: Int,
    screenH: Int,
) {
    var tileTop = startY
    while (tileTop < screenH) {
        drawArtwork(body, left, tileTop, pipeW, bodyTileH)
        tileTop += bodyTileH - SEAM_OVERLAP_PX
    }
}

private fun DrawScope.drawCharacter(
    simulation: FlappyGameSimulation,
    artwork: GameStageArtwork,
    characterElapsedMs: Int,
    scale: Float,
) {
    val bitmap =
        artwork.animatedCharacter
            ?.frameAtElapsedMs(characterElapsedMs.toLong())
            ?.bitmap
            ?: artwork.staticCharacter
            ?: return

    val drawH = GameConstants.BIRD_DRAW_SIZE * scale
    val drawW = (drawH * bitmap.aspect()).roundToInt().coerceAtLeast(1)
    val drawHInt = drawH.roundToInt().coerceAtLeast(1)
    val centerX = simulation.birdX * scale
    val centerY = simulation.birdY * scale
    val rotationDegrees =
        (simulation.velocityY * TILT_PER_VELOCITY)
            .coerceIn(MIN_TILT_RADIANS, MAX_TILT_RADIANS) *
            DEGREES_PER_RADIAN

    rotate(degrees = rotationDegrees, pivot = Offset(centerX, centerY)) {
        drawArtwork(
            image = bitmap,
            left = (centerX - drawW / 2f).roundToInt(),
            top = (centerY - drawHInt / 2f).roundToInt(),
            width = drawW,
            height = drawHInt,
        )
    }
}

private fun DrawScope.drawArtwork(
    image: ImageBitmap,
    left: Int,
    top: Int,
    width: Int,
    height: Int,
) {
    drawImage(
        image = image,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(image.width, image.height),
        dstOffset = IntOffset(left, top),
        dstSize = IntSize(width.coerceAtLeast(1), height.coerceAtLeast(1)),
        filterQuality = FilterQuality.None,
    )
}

private fun ImageBitmap.aspect(): Float = width.toFloat() / height.toFloat()

private const val SEAM_OVERLAP_PX = 1
private const val TILT_PER_VELOCITY = 0.045f
private const val MIN_TILT_RADIANS = -0.32f
private const val MAX_TILT_RADIANS = 0.50f
private const val DEGREES_PER_RADIAN = 180f / PI.toFloat()
