package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.FlappyGameSimulation
import com.example.game.GameConstants
import com.example.game.GamePhase
import com.example.game.TapOutcome
import com.example.media.BitmapLoader
import com.example.media.DecodedGif
import com.example.model.AppSettingsState
import com.example.model.BackgroundSkin
import com.example.model.CharacterSkin
import com.example.model.ObstacleSkin
import com.example.ui.theme.BatGold
import com.example.ui.theme.GothamBorder
import com.example.ui.theme.GothamMidnight
import com.example.ui.theme.GothamSurface
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.VigilanteCrimson
import java.io.File
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private data class LoadedPipeBitmaps(
    val capUpright: ImageBitmap,
    val capInverted: ImageBitmap,
    val body: ImageBitmap
)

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
    onExitToHome: () -> Unit
) {
    BackHandler {
        onPlayButton()
        onExitToHome()
    }

    val context = LocalContext.current
    val activeChar = remember(appState) { appState.resolveActiveCharacter() }
    val activeObstacle = remember(appState) { appState.resolveActiveObstacle() }
    val activeBackground = remember(appState) { appState.resolveActiveBackground() }

    val staticCharBitmap: ImageBitmap? = remember(activeChar) {
        when (activeChar) {
            is CharacterSkin.BuiltIn -> BitmapLoader.loadDrawable(context, activeChar.resId)
            is CharacterSkin.CustomStaticPng -> BitmapLoader.loadPngFile(activeChar.filePath)
                ?: BitmapLoader.loadDrawable(context, R.drawable.bird_01)
            is CharacterSkin.CustomDynamicGif -> null
        }
    }

    val gifChar: DecodedGif? = remember(activeChar) {
        if (activeChar is CharacterSkin.CustomDynamicGif) {
            BitmapLoader.loadGifFile(activeChar.filePath)
        } else null
    }

    val pipeBitmaps: LoadedPipeBitmaps = remember(activeObstacle) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val (capBmp, bodyBmp) = when (activeObstacle) {
            is ObstacleSkin.BuiltIn -> {
                BitmapFactory.decodeResource(context.resources, activeObstacle.capResId, opts) to
                    BitmapFactory.decodeResource(context.resources, activeObstacle.bodyResId, opts)
            }
            is ObstacleSkin.Custom -> {
                val c = activeObstacle.capPath?.takeIf { File(it).exists() }
                    ?.let { BitmapFactory.decodeFile(it, opts) }
                    ?: BitmapFactory.decodeResource(context.resources, R.drawable.pipe_01_cap, opts)
                val b = activeObstacle.bodyPath?.takeIf { File(it).exists() }
                    ?.let { BitmapFactory.decodeFile(it, opts) }
                    ?: BitmapFactory.decodeResource(context.resources, R.drawable.pipe_01_body, opts)
                c to b
            }
        }
        val flipMatrix = Matrix().apply { postScale(1f, -1f) }
        val invertedCapBmp = Bitmap.createBitmap(capBmp, 0, 0, capBmp.width, capBmp.height, flipMatrix, false)
        LoadedPipeBitmaps(
            capUpright = capBmp.asImageBitmap(),
            capInverted = invertedCapBmp.asImageBitmap(),
            body = bodyBmp.asImageBitmap()
        )
    }

    val bgBitmap: ImageBitmap = remember(activeBackground) {
        when (activeBackground) {
            is BackgroundSkin.BuiltIn -> BitmapLoader.loadDrawable(context, activeBackground.resId)
            is BackgroundSkin.Custom -> BitmapLoader.loadPngFile(activeBackground.filePath)
                ?: BitmapLoader.loadDrawable(context, R.drawable.bg_01)
        }
    }

    val simulation = remember(appState.selectedDifficulty) {
        FlappyGameSimulation(appState.selectedDifficulty)
    }

    var uiPhase by remember { mutableStateOf(GamePhase.READY) }
    var uiScore by remember { mutableIntStateOf(0) }
    var frameCounter by remember { mutableIntStateOf(0) }
    var gifElapsedMs by remember { mutableIntStateOf(0) }
    var virtualWidth by remember { mutableStateOf(360f) }

    val previousBest = appState.scoresByDifficulty[appState.selectedDifficulty]?.highScore ?: 0

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(GothamMidnight)
    ) {
        val density = androidx.compose.ui.platform.LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val heightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val scale = heightPx / GameConstants.VIRTUAL_HEIGHT
        virtualWidth = widthPx / scale

        LaunchedEffect(simulation) {
            simulation.reset(virtualWidth)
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

                    val events = simulation.step(dtMs, virtualWidth)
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
                    frameCounter++
                }
            }
        }

        // Game Canvas with instant press-down tap detection
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_canvas")
                .pointerInput(simulation) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        if (simulation.phase != GamePhase.GAME_OVER) {
                            val outcome = simulation.onTap(virtualWidth)
                            if (outcome == TapOutcome.FLAPPED) {
                                uiPhase = simulation.phase
                                onPlayFlap()
                            }
                        }
                    }
                }
        ) {
            // Read frameCounter so Compose redraws every frame
            val tick = frameCounter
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
                val bgAspect = bgBitmap.width.toFloat() / bgBitmap.height.toFloat()
                val tileH = size.height.roundToInt().coerceAtLeast(1)
                val tileW = (tileH * bgAspect).roundToInt().coerceAtLeast(1)
                val rawScrollScreen = (simulation.bgScrollVirtualPx * currentScale)
                val scrollMod = ((rawScrollScreen % tileW) + tileW) % tileW
                val offsetInt = scrollMod.roundToInt() % tileW
                val screenWInt = size.width.roundToInt()

                var bgX = -offsetInt
                while (bgX < screenWInt) {
                    drawImage(
                        image = bgBitmap,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(bgBitmap.width, bgBitmap.height),
                        dstOffset = IntOffset(bgX, 0),
                        dstSize = IntSize(tileW, tileH),
                        filterQuality = FilterQuality.None
                    )
                    bgX += tileW
                }

                // 2. Pipes with integer alignment and exact cap/body pairing
                val pipeW = (GameConstants.PIPE_WIDTH * currentScale).roundToInt().coerceAtLeast(1)
                val capH = (pipeW * (pipeBitmaps.capUpright.height.toFloat() / pipeBitmaps.capUpright.width.toFloat()))
                    .roundToInt().coerceAtLeast(1)
                val bodyTileH = (pipeW * (pipeBitmaps.body.height.toFloat() / pipeBitmaps.body.width.toFloat()))
                    .roundToInt().coerceAtLeast(1)
                val screenHInt = size.height.roundToInt()

                for (pipe in simulation.pipes) {
                    val pLeft = (pipe.x * currentScale).roundToInt()
                    val gapTop = (pipe.gapTopY * currentScale).roundToInt()
                    val gapBottom = (pipe.gapBottomY * currentScale).roundToInt()

                    // Top obstacle: inverted cap at bottom of top pipe, body repeating upward
                    clipRect(left = pLeft.toFloat(), top = 0f, right = (pLeft + pipeW).toFloat(), bottom = gapTop.toFloat()) {
                        val capTopY = gapTop - capH
                        drawImage(
                            image = pipeBitmaps.capInverted,
                            srcOffset = IntOffset.Zero,
                            srcSize = IntSize(pipeBitmaps.capInverted.width, pipeBitmaps.capInverted.height),
                            dstOffset = IntOffset(pLeft, capTopY),
                            dstSize = IntSize(pipeW, capH),
                            filterQuality = FilterQuality.None
                        )
                        var bodyBottom = capTopY + 1 // 1px overlap prevents subpixel seam
                        while (bodyBottom > 0) {
                            val bodyTop = bodyBottom - bodyTileH
                            drawImage(
                                image = pipeBitmaps.body,
                                srcOffset = IntOffset.Zero,
                                srcSize = IntSize(pipeBitmaps.body.width, pipeBitmaps.body.height),
                                dstOffset = IntOffset(pLeft, bodyTop),
                                dstSize = IntSize(pipeW, bodyTileH),
                                filterQuality = FilterQuality.None
                            )
                            bodyBottom = bodyTop + 1
                        }
                    }

                    // Bottom obstacle: upright cap at top of bottom pipe, body repeating downward
                    clipRect(left = pLeft.toFloat(), top = gapBottom.toFloat(), right = (pLeft + pipeW).toFloat(), bottom = size.height) {
                        drawImage(
                            image = pipeBitmaps.capUpright,
                            srcOffset = IntOffset.Zero,
                            srcSize = IntSize(pipeBitmaps.capUpright.width, pipeBitmaps.capUpright.height),
                            dstOffset = IntOffset(pLeft, gapBottom),
                            dstSize = IntSize(pipeW, capH),
                            filterQuality = FilterQuality.None
                        )
                        var bodyTop = gapBottom + capH - 1 // 1px overlap prevents subpixel seam
                        while (bodyTop < screenHInt) {
                            drawImage(
                                image = pipeBitmaps.body,
                                srcOffset = IntOffset.Zero,
                                srcSize = IntSize(pipeBitmaps.body.width, pipeBitmaps.body.height),
                                dstOffset = IntOffset(pLeft, bodyTop),
                                dstSize = IntSize(pipeW, bodyTileH),
                                filterQuality = FilterQuality.None
                            )
                            bodyTop += bodyTileH - 1
                        }
                    }
                }

                // 3. Vigilante Character (static PNG or animated GIF preserving aspect ratio 1:1)
                val charBmp: ImageBitmap? = when {
                    gifChar != null -> gifChar.frameAtElapsedMs(gifElapsedMs.toLong() + tick * 0L).bitmap
                    else -> staticCharBitmap
                }
                if (charBmp != null) {
                    val drawSizePx = (GameConstants.BIRD_DRAW_SIZE * currentScale).roundToInt().coerceAtLeast(1)
                    val cx = (simulation.birdX * currentScale).roundToInt()
                    val cy = (simulation.birdY * currentScale).roundToInt()
                    drawImage(
                        image = charBmp,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(charBmp.width, charBmp.height),
                        dstOffset = IntOffset(cx - drawSizePx / 2, cy - drawSizePx / 2),
                        dstSize = IntSize(drawSizePx, drawSizePx),
                        filterQuality = FilterQuality.None
                    )
                }
            }
        }

        // Top HUD (Safe insets respected)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = GothamSurface.copy(alpha = 0.86f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GothamBorder)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    IconButton(
                        onClick = {
                            onPlayButton()
                            onExitToHome()
                        },
                        modifier = Modifier.testTag("game_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回首页",
                            tint = InkPrimary
                        )
                    }
                    Text(
                        text = appState.selectedDifficulty.displayName,
                        color = BatGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Surface(
                color = GothamSurface.copy(alpha = 0.88f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, BatGold)
            ) {
                Text(
                    text = "$uiScore",
                    color = BatGold,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .testTag("game_score_text")
                )
            }
        }

        // Ready prompt overlay
        if (uiPhase == GamePhase.READY) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 72.dp)
            ) {
                Surface(
                    color = GothamSurface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BatGold)
                ) {
                    Text(
                        text = "点击屏幕任意位置起飞",
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // Game Over overlay card
        if (uiPhase == GamePhase.GAME_OVER) {
            val bestAfterRun = maxOf(previousBest, uiScore)
            val isNewBest = uiScore > previousBest && uiScore > 0
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    colors = CardDefaults.cardColors(containerColor = GothamSurface),
                    border = BorderStroke(2.dp, BatGold),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "夜巡结束",
                            color = VigilanteCrimson,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "当前难度：${appState.selectedDifficulty.displayName}  ·  角色：${activeChar.name}",
                            color = InkSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("本局得分", color = InkSecondary, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$uiScore",
                                    color = BatGold,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 36.sp,
                                    modifier = Modifier.testTag("gameover_score_text")
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isNewBest) "新纪录！" else "历史最高",
                                    color = if (isNewBest) BatGold else InkSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isNewBest) FontWeight.Bold else FontWeight.Normal
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$bestAfterRun",
                                    color = InkPrimary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 36.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onPlayButton()
                                    onExitToHome()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gameover_home_button"),
                                border = BorderStroke(1.dp, GothamBorder)
                            ) {
                                Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("返回首页", color = InkPrimary)
                            }
                            Button(
                                onClick = {
                                    onPlayButton()
                                    simulation.reset(virtualWidth)
                                    uiPhase = simulation.phase
                                    uiScore = 0
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gameover_restart_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BatGold,
                                    contentColor = GothamMidnight
                                )
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("再来一局", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
