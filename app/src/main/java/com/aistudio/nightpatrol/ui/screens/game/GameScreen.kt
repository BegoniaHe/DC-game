package com.aistudio.nightpatrol.ui.screens.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.game.FlappyGameSimulation
import com.aistudio.nightpatrol.game.GameConstants
import com.aistudio.nightpatrol.game.GamePhase
import com.aistudio.nightpatrol.game.TapOutcome
import com.aistudio.nightpatrol.media.BitmapLoader
import com.aistudio.nightpatrol.media.DecodedGif
import com.aistudio.nightpatrol.media.ObstacleBitmaps
import com.aistudio.nightpatrol.media.loadObstacleBitmaps
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.BackgroundSkin
import com.aistudio.nightpatrol.model.CharacterSkin
import com.aistudio.nightpatrol.ui.components.displayName
import com.aistudio.nightpatrol.ui.components.drawTiledImage
import com.aistudio.nightpatrol.ui.components.label
import com.aistudio.nightpatrol.ui.theme.GothamMidnight
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The playfield: asset loading, the frame loop that drives [FlappyGameSimulation], the canvas
 * draw and the HUD / overlays on top of it.
 */
@Composable
fun GameScreen(
    appState: AppSettingsState,
    onPlayFlap: () -> Unit,
    onPlayScore: () -> Unit,
    onPlayHit: () -> Unit,
    onPlayGameOver: () -> Unit,
    onPlayButton: () -> Unit,
    onTriggerVibration: () -> Unit,
    onRecordScore: (Int) -> Unit,
    onExitToHome: () -> Unit,
) {
    BackHandler {
        onPlayButton()
        onExitToHome()
    }

    val context = LocalContext.current
    val activeChar = remember(appState) { appState.resolveActiveCharacter() }
    val activeObstacle = remember(appState) { appState.resolveActiveObstacle() }
    val activeBackground = remember(appState) { appState.resolveActiveBackground() }

    val staticCharBitmap: ImageBitmap? =
        remember(activeChar) {
            when (activeChar) {
                is CharacterSkin.BuiltIn -> {
                    BitmapLoader.loadDrawable(context, activeChar.resId)
                }

                is CharacterSkin.CustomStaticPng -> {
                    BitmapLoader.loadPngFile(activeChar.filePath)
                        ?: BitmapLoader.loadDrawable(context, R.drawable.bird_01)
                }

                is CharacterSkin.CustomDynamicGif -> {
                    null
                }
            }
        }

    val gifChar: DecodedGif? =
        remember(activeChar) {
            if (activeChar is CharacterSkin.CustomDynamicGif) {
                BitmapLoader.loadGifFile(activeChar.filePath)
            } else {
                null
            }
        }

    val pipeBitmaps: ObstacleBitmaps? =
        remember(activeObstacle) {
            loadObstacleBitmaps(context, activeObstacle, fallbackToBuiltIn = true)
        }

    val bgBitmap: ImageBitmap =
        remember(activeBackground) {
            when (activeBackground) {
                is BackgroundSkin.BuiltIn -> {
                    BitmapLoader.loadDrawable(context, activeBackground.resId)
                }

                is BackgroundSkin.Custom -> {
                    BitmapLoader.loadPngFile(activeBackground.filePath)
                        ?: BitmapLoader.loadDrawable(context, R.drawable.bg_01)
                }
            }
        }

    val simulation =
        remember(appState.selectedDifficulty) {
            FlappyGameSimulation(appState.selectedDifficulty)
        }

    var uiPhase by remember { mutableStateOf(GamePhase.READY) }
    var uiScore by remember { mutableIntStateOf(0) }
    var gifElapsedMs by remember { mutableIntStateOf(0) }

    val previousBest = appState.scoresByDifficulty[appState.selectedDifficulty]?.highScore ?: 0

    BoxWithConstraints(
        modifier =
            Modifier
                .fillMaxSize()
                .background(GothamMidnight),
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val virtualWidth =
            remember(widthPx, heightPx) {
                widthPx / (heightPx / GameConstants.VIRTUAL_HEIGHT)
            }
        // The frame loop and the pointer input live longer than one composition, so they read the
        // latest width through this holder instead of capturing a stale value.
        val currentVirtualWidth = rememberUpdatedState(virtualWidth)

        LaunchedEffect(simulation) {
            simulation.reset(currentVirtualWidth.value)
            uiPhase = simulation.phase
            uiScore = 0
            var lastNanos = 0L
            while (true) {
                withFrameNanos { now ->
                    if (lastNanos == 0L) {
                        lastNanos = now
                    }
                    val dtMs = ((now - lastNanos) / 1_000_000f).coerceIn(1f, 50f)
                    lastNanos = now
                    gifElapsedMs = ((gifElapsedMs + dtMs.roundToInt()) % 600_000)

                    val events = simulation.step(dtMs, currentVirtualWidth.value)
                    if (events.scored) {
                        uiScore = simulation.score
                        onPlayScore()
                    }
                    if (events.collided) {
                        uiPhase = simulation.phase
                        uiScore = simulation.score
                        onPlayHit()
                        onPlayGameOver()
                        onTriggerVibration()
                        onRecordScore(simulation.score)
                    }
                    if (uiPhase != simulation.phase) {
                        uiPhase = simulation.phase
                    }
                }
            }
        }

        // Game Canvas with instant press-down tap detection
        Canvas(
            modifier =
                Modifier
                    .fillMaxSize()
                    .testTag("game_canvas")
                    .pointerInput(simulation) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            if (simulation.phase != GamePhase.GAME_OVER) {
                                val outcome = simulation.onTap(currentVirtualWidth.value)
                                if (outcome == TapOutcome.FLAPPED) {
                                    uiPhase = simulation.phase
                                    onPlayFlap()
                                }
                            }
                        }
                    },
        ) {
            val currentScale = size.height / GameConstants.VIRTUAL_HEIGHT

            // Screen shake offset (260ms rapid decaying jitter, snaps cleanly to 0)
            var shakeX = 0f
            var shakeY = 0f
            if (simulation.shakeElapsedMs < GameConstants.SCREEN_SHAKE_DURATION_MS) {
                val progress = simulation.shakeElapsedMs / GameConstants.SCREEN_SHAKE_DURATION_MS
                val decay = (1f - progress) * (1f - progress)
                val maxAmp = 14f * (size.height / 1920f).coerceAtLeast(0.75f)
                val freq = progress * 10f * PI.toFloat()
                shakeX = sin(freq) * maxAmp * decay
                shakeY = sin(freq * 1.37f) * maxAmp * 0.7f * decay
            }

            translate(left = shakeX, top = shakeY) {
                // 1. Seamless scrolling background preserving exact aspect ratio
                drawTiledImage(
                    image = bgBitmap,
                    tileHeight = size.height.roundToInt(),
                    scrollOffsetPx = simulation.bgScrollVirtualPx * currentScale,
                    centerHorizontally = false,
                )

                // 2. Pipes with integer alignment and exact cap/body pairing
                if (pipeBitmaps != null) {
                    val pipeW =
                        (GameConstants.PIPE_WIDTH * currentScale)
                            .roundToInt()
                            .coerceAtLeast(1)
                    val capH =
                        (
                            pipeW * (
                                pipeBitmaps.capUpright.height.toFloat() /
                                    pipeBitmaps.capUpright.width.toFloat()
                            )
                        ).roundToInt().coerceAtLeast(1)
                    val bodyTileH =
                        (
                            pipeW * (
                                pipeBitmaps.body.height.toFloat() /
                                    pipeBitmaps.body.width.toFloat()
                            )
                        ).roundToInt().coerceAtLeast(1)
                    val screenHInt = size.height.roundToInt()

                    for (pipe in simulation.pipes) {
                        val pLeft = (pipe.x * currentScale).roundToInt()
                        val gapTop = (pipe.gapTopY * currentScale).roundToInt()
                        val gapBottom = (pipe.gapBottomY * currentScale).roundToInt()

                        // Top obstacle: inverted cap at bottom of top pipe, body upward
                        clipRect(
                            left = pLeft.toFloat(),
                            top = 0f,
                            right = (pLeft + pipeW).toFloat(),
                            bottom = gapTop.toFloat(),
                        ) {
                            val capTopY = gapTop - capH
                            drawImage(
                                image = pipeBitmaps.capInverted,
                                srcOffset = IntOffset.Zero,
                                srcSize =
                                    IntSize(
                                        pipeBitmaps.capInverted.width,
                                        pipeBitmaps.capInverted.height,
                                    ),
                                dstOffset = IntOffset(pLeft, capTopY),
                                dstSize = IntSize(pipeW, capH),
                                filterQuality = FilterQuality.None,
                            )
                            var bodyBottom = capTopY + 1 // 1px overlap prevents subpixel seam
                            while (bodyBottom > 0) {
                                val bodyTop = bodyBottom - bodyTileH
                                drawImage(
                                    image = pipeBitmaps.body,
                                    srcOffset = IntOffset.Zero,
                                    srcSize =
                                        IntSize(
                                            pipeBitmaps.body.width,
                                            pipeBitmaps.body.height,
                                        ),
                                    dstOffset = IntOffset(pLeft, bodyTop),
                                    dstSize = IntSize(pipeW, bodyTileH),
                                    filterQuality = FilterQuality.None,
                                )
                                bodyBottom = bodyTop + 1
                            }
                        }

                        // Bottom obstacle: upright cap at top of bottom pipe, body downward
                        clipRect(
                            left = pLeft.toFloat(),
                            top = gapBottom.toFloat(),
                            right = (pLeft + pipeW).toFloat(),
                            bottom = size.height,
                        ) {
                            drawImage(
                                image = pipeBitmaps.capUpright,
                                srcOffset = IntOffset.Zero,
                                srcSize =
                                    IntSize(
                                        pipeBitmaps.capUpright.width,
                                        pipeBitmaps.capUpright.height,
                                    ),
                                dstOffset = IntOffset(pLeft, gapBottom),
                                dstSize = IntSize(pipeW, capH),
                                filterQuality = FilterQuality.None,
                            )
                            var bodyTop = gapBottom + capH - 1 // 1px overlap prevents subpixel seam
                            while (bodyTop < screenHInt) {
                                drawImage(
                                    image = pipeBitmaps.body,
                                    srcOffset = IntOffset.Zero,
                                    srcSize =
                                        IntSize(
                                            pipeBitmaps.body.width,
                                            pipeBitmaps.body.height,
                                        ),
                                    dstOffset = IntOffset(pLeft, bodyTop),
                                    dstSize = IntSize(pipeW, bodyTileH),
                                    filterQuality = FilterQuality.None,
                                )
                                bodyTop += bodyTileH - 1
                            }
                        }
                    }
                }

                // 3. Vigilante Character (static PNG or animated GIF preserving aspect ratio 1:1)
                // Reading gifElapsedMs unconditionally also ties this draw pass to the frame loop,
                // so Compose invalidates the canvas once per animation frame.
                val gifMs = gifElapsedMs.toLong()
                val charBmp: ImageBitmap? =
                    when {
                        gifChar != null -> gifChar.frameAtElapsedMs(gifMs).bitmap
                        else -> staticCharBitmap
                    }
                if (charBmp != null) {
                    val drawSizePx =
                        (GameConstants.BIRD_DRAW_SIZE * currentScale)
                            .roundToInt()
                            .coerceAtLeast(1)
                    val cx = (simulation.birdX * currentScale).roundToInt()
                    val cy = (simulation.birdY * currentScale).roundToInt()
                    drawImage(
                        image = charBmp,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(charBmp.width, charBmp.height),
                        dstOffset = IntOffset(cx - drawSizePx / 2, cy - drawSizePx / 2),
                        dstSize = IntSize(drawSizePx, drawSizePx),
                        filterQuality = FilterQuality.None,
                    )
                }
            }
        }

        // Top HUD (safe insets respected)
        GameHud(
            difficultyName = appState.selectedDifficulty.label(),
            score = uiScore,
            onPlayButton = onPlayButton,
            onExitToHome = onExitToHome,
        )

        if (uiPhase == GamePhase.READY) {
            ReadyPrompt(modifier = Modifier.align(Alignment.BottomCenter))
        }

        if (uiPhase == GamePhase.GAME_OVER) {
            GameOverOverlay(
                score = uiScore,
                previousBest = previousBest,
                difficultyName = appState.selectedDifficulty.label(),
                characterName = activeChar.displayName(),
                onPlayButton = onPlayButton,
                onExitToHome = onExitToHome,
                onRestart = {
                    simulation.reset(virtualWidth)
                    uiPhase = simulation.phase
                    uiScore = 0
                },
            )
        }
    }
}
