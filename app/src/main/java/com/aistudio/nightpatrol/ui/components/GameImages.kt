package com.aistudio.nightpatrol.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.media.BitmapLoader
import com.aistudio.nightpatrol.media.DecodedGif
import com.aistudio.nightpatrol.media.loadObstacleBitmaps
import com.aistudio.nightpatrol.model.BackgroundSkin
import com.aistudio.nightpatrol.model.CharacterSkin
import com.aistudio.nightpatrol.model.ObstacleSkin
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import com.aistudio.nightpatrol.ui.theme.InkSecondary
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Renders the active background tiled edge to edge and centred, with a clean dark veil for
 * crisp UI legibility.
 */
@Composable
fun PixelBackgroundBackdrop(
    backgroundSkin: BackgroundSkin,
    modifier: Modifier = Modifier,
    scrimAlpha: Float = 0.52f,
) {
    val context = LocalContext.current
    val bgBitmap =
        remember(backgroundSkin) {
            when (backgroundSkin) {
                is BackgroundSkin.BuiltIn -> {
                    BitmapLoader.loadDrawable(context, backgroundSkin.resId)
                }

                is BackgroundSkin.Custom -> {
                    BitmapLoader.loadPngFile(backgroundSkin.filePath)
                        ?: BitmapLoader.loadDrawable(context, R.drawable.bg_01)
                }
            }
        }

    Box(modifier = modifier.background(GothamMidnight)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawTiledImage(
                image = bgBitmap,
                tileHeight = size.height.roundToInt(),
                scrollOffsetPx = 0f,
            )
        }
        if (scrimAlpha > 0f) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(GothamMidnight.copy(alpha = scrimAlpha)),
            )
        }
    }
}

@Composable
fun AnimatedGifCanvas(
    decodedGif: DecodedGif,
    modifier: Modifier = Modifier,
) {
    var frameIndex by remember(decodedGif) { mutableIntStateOf(0) }

    LaunchedEffect(decodedGif) {
        frameIndex = 0
        if (decodedGif.frames.size <= 1) return@LaunchedEffect
        while (true) {
            val delayMs =
                decodedGif.frames[frameIndex]
                    .delayMs
                    .toLong()
                    .coerceAtLeast(10L)
            delay(delayMs)
            frameIndex = (frameIndex + 1) % decodedGif.frames.size
        }
    }

    val currentBitmap = decodedGif.frames.getOrElse(frameIndex) { decodedGif.frames.first() }.bitmap
    PixelSquareBitmap(bitmap = currentBitmap, modifier = modifier)
}

@Composable
fun PixelSquareBitmap(
    bitmap: ImageBitmap,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val side = minOf(size.width, size.height).roundToInt().coerceAtLeast(1)
        val aspect = bitmap.width.toFloat() / bitmap.height.toFloat()
        val drawW: Int
        val drawH: Int
        if (aspect >= 1f) {
            drawW = side
            drawH = (side / aspect).roundToInt().coerceAtLeast(1)
        } else {
            drawH = side
            drawW = (side * aspect).roundToInt().coerceAtLeast(1)
        }
        val left = ((size.width - drawW) / 2f).roundToInt()
        val top = ((size.height - drawH) / 2f).roundToInt()
        drawImage(
            image = bitmap,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(bitmap.width, bitmap.height),
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(drawW, drawH),
            filterQuality = FilterQuality.None,
        )
    }
}

@Composable
fun CharacterPreviewBox(
    character: CharacterSkin,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val staticBmp =
        remember(character) {
            when (character) {
                is CharacterSkin.BuiltIn -> BitmapLoader.loadDrawable(context, character.resId)
                is CharacterSkin.CustomStaticPng -> BitmapLoader.loadPngFile(character.filePath)
                is CharacterSkin.CustomDynamicGif -> null
            }
        }
    val gif =
        remember(character) {
            if (character is CharacterSkin.CustomDynamicGif) {
                BitmapLoader.loadGifFile(character.filePath)
            } else {
                null
            }
        }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when {
            gif != null -> {
                AnimatedGifCanvas(decodedGif = gif, modifier = Modifier.fillMaxSize())
            }

            staticBmp != null -> {
                PixelSquareBitmap(
                    bitmap = staticBmp,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            else -> {
                Text(
                    text = stringResource(R.string.common_not_uploaded),
                    color = InkSecondary,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
fun PipePairPreviewBox(
    obstacle: ObstacleSkin,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val bitmaps =
        remember(obstacle) {
            loadObstacleBitmaps(context, obstacle, fallbackToBuiltIn = false)
        }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (bitmaps == null) {
            Text(
                text = stringResource(R.string.common_pipe_upload_both),
                color = InkSecondary,
                fontSize = 11.sp,
            )
        } else {
            val capUpright = bitmaps.capUpright
            val capInverted = bitmaps.capInverted
            val body = bitmaps.body
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pipeW = (size.width * 0.44f).roundToInt().coerceAtLeast(8)
                val x = ((size.width - pipeW) / 2f).roundToInt()
                val capH =
                    (pipeW * (capUpright.height.toFloat() / capUpright.width.toFloat()))
                        .roundToInt()
                        .coerceAtLeast(4)
                val bodyH =
                    (pipeW * (body.height.toFloat() / body.width.toFloat()))
                        .roundToInt()
                        .coerceAtLeast(4)
                val gap = (size.height * 0.30f).roundToInt()
                val gapTop = ((size.height - gap) / 2f).roundToInt()
                val gapBottom = gapTop + gap

                // Top inverted cap + body upward
                val topCapY = gapTop - capH
                drawImage(
                    image = capInverted,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(capInverted.width, capInverted.height),
                    dstOffset = IntOffset(x, topCapY),
                    dstSize = IntSize(pipeW, capH),
                    filterQuality = FilterQuality.None,
                )
                if (topCapY > 0) {
                    drawImage(
                        image = body,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(body.width, body.height),
                        dstOffset = IntOffset(x, topCapY - bodyH + 1),
                        dstSize = IntSize(pipeW, bodyH),
                        filterQuality = FilterQuality.None,
                    )
                }

                // Bottom upright cap + body downward
                drawImage(
                    image = capUpright,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(capUpright.width, capUpright.height),
                    dstOffset = IntOffset(x, gapBottom),
                    dstSize = IntSize(pipeW, capH),
                    filterQuality = FilterQuality.None,
                )
                val botBodyY = gapBottom + capH - 1
                if (botBodyY < size.height) {
                    drawImage(
                        image = body,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(body.width, body.height),
                        dstOffset = IntOffset(x, botBodyY),
                        dstSize = IntSize(pipeW, bodyH),
                        filterQuality = FilterQuality.None,
                    )
                }
            }
        }
    }
}
