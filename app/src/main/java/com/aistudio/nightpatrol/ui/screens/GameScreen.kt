package com.aistudio.nightpatrol.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.aistudio.nightpatrol.R
import com.aistudio.nightpatrol.game.FlappyGameSimulation
import com.aistudio.nightpatrol.game.GameConstants
import com.aistudio.nightpatrol.game.GamePhase
import com.aistudio.nightpatrol.game.TapOutcome
import com.aistudio.nightpatrol.media.BitmapLoader
import com.aistudio.nightpatrol.media.DecodedGif
import com.aistudio.nightpatrol.model.AppSettingsState
import com.aistudio.nightpatrol.model.BackgroundSkin
import com.aistudio.nightpatrol.model.CharacterSkin
import com.aistudio.nightpatrol.model.ObstacleSkin
import com.aistudio.nightpatrol.ui.components.FlootAppShell
import com.aistudio.nightpatrol.ui.components.FlootBox
import com.aistudio.nightpatrol.ui.components.FlootPrimaryButton
import com.aistudio.nightpatrol.ui.components.FlootSecondaryButton
import com.aistudio.nightpatrol.ui.components.label
import com.aistudio.nightpatrol.ui.theme.NightBg
import com.aistudio.nightpatrol.ui.theme.NightBorderInput
import com.aistudio.nightpatrol.ui.theme.NightControl
import com.aistudio.nightpatrol.ui.theme.NightGold
import com.aistudio.nightpatrol.ui.theme.NightGoldFrame
import com.aistudio.nightpatrol.ui.theme.NightGoldLight
import com.aistudio.nightpatrol.ui.theme.NightInk
import com.aistudio.nightpatrol.ui.theme.NightInkMuted
import com.aistudio.nightpatrol.ui.theme.NightInkSecondary
import com.aistudio.nightpatrol.ui.theme.NightScrim
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

/** How long the crash shake and the hit cue play before the end-of-run screen opens. */
private val GAME_OVER_BEAT = 300.milliseconds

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
    onGameFinished: (score: Int, isNewRecord: Boolean) -> Unit,
    onExitToHome: () -> Unit,
) {
    val resources = LocalResources.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val activeChar = remember(appState) { appState.resolveActiveCharacter() }
    val activeObstacle = remember(appState) { appState.resolveActiveObstacle() }
    val activeBackground = remember(appState) { appState.resolveActiveBackground() }

    val staticCharBitmap: ImageBitmap? =
        remember(activeChar, resources) {
            when (activeChar) {
                is CharacterSkin.BuiltIn -> {
                    BitmapLoader.loadDrawable(resources, activeChar.resId)
                }

                is CharacterSkin.CustomStaticPng -> {
                    BitmapLoader.loadPngFile(activeChar.filePath)
                        ?: BitmapLoader.loadDrawable(resources, R.drawable.bird_01)
                }

                is CharacterSkin.CustomDynamicGif -> {
                    null
                }
            }
        }

    val gifChar: DecodedGif? =
        remember(activeChar, resources) {
            (activeChar as? CharacterSkin.CustomDynamicGif)?.let {
                BitmapLoader.loadGifFile(it.filePath)
            }
        }

    val pipeBitmaps: LoadedPipeBitmaps =
        remember(activeObstacle, resources) {
            val capBitmap =
                checkNotNull(
                    when (activeObstacle) {
                        is ObstacleSkin.BuiltIn -> {
                            BitmapLoader.decodeResource(
                                resources,
                                activeObstacle.capResId,
                            )
                        }

                        is ObstacleSkin.Custom -> {
                            BitmapLoader.decodeFile(activeObstacle.capPath)
                        }
                    } ?: BitmapLoader.decodeResource(resources, R.drawable.pipe_01_cap),
                )
            val bodyBitmap =
                checkNotNull(
                    when (activeObstacle) {
                        is ObstacleSkin.BuiltIn -> {
                            BitmapLoader.decodeResource(
                                resources,
                                activeObstacle.bodyResId,
                            )
                        }

                        is ObstacleSkin.Custom -> {
                            BitmapLoader.decodeFile(activeObstacle.bodyPath)
                        }
                    } ?: BitmapLoader.decodeResource(resources, R.drawable.pipe_01_body),
                )
            LoadedPipeBitmaps(
                capUpright = capBitmap.asImageBitmap(),
                capInverted = BitmapLoader.flipVertical(capBitmap).asImageBitmap(),
                body = bodyBitmap.asImageBitmap(),
            )
        }

    val bgBitmap: ImageBitmap =
        remember(activeBackground, resources) {
            when (activeBackground) {
                is BackgroundSkin.BuiltIn -> {
                    BitmapLoader.loadDrawable(resources, activeBackground.resId)
                }

                is BackgroundSkin.Custom -> {
                    BitmapLoader.loadPngFile(activeBackground.filePath)
                        ?: BitmapLoader.loadDrawable(resources, R.drawable.bg_01)
                }
            }
        }

    val stageArtwork =
        remember(bgBitmap, pipeBitmaps, staticCharBitmap, gifChar) {
            GameStageArtwork(
                background = bgBitmap,
                pipes = pipeBitmaps,
                staticCharacter = staticCharBitmap,
                animatedCharacter = gifChar,
            )
        }

    val simulation =
        remember(appState.selectedDifficulty) {
            FlappyGameSimulation(appState.selectedDifficulty)
        }

    var uiPhase by remember { mutableStateOf(GamePhase.READY) }
    var isPaused by remember { mutableStateOf(false) }
    var uiScore by remember { mutableIntStateOf(0) }
    var gifElapsedMs by remember { mutableIntStateOf(0) }
    var isNewRecord by remember { mutableStateOf(false) }
    val virtualWidth = GameConstants.VIRTUAL_WIDTH

    val previousBest = appState.scoresByDifficulty[appState.selectedDifficulty]?.highScore ?: 0

    // The frame loop outlives a composition, so it reads the best score through this holder. The
    // verdict is taken at the crash, before this run is written to the repository, so the result
    // does not depend on how fast that write lands.
    val bestBeforeRun = rememberUpdatedState(previousBest)

    BackHandler {
        onPlayButton()
        if (uiPhase == GamePhase.PLAYING && !isPaused) {
            isPaused = true
        } else {
            onExitToHome()
        }
    }

    DisposableEffect(lifecycleOwner, simulation) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_PAUSE && simulation.phase == GamePhase.PLAYING) {
                    isPaused = true
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(simulation) {
        simulation.reset(virtualWidth)
        uiPhase = simulation.phase
        uiScore = 0
        isPaused = false
        isNewRecord = false
    }

    LaunchedEffect(simulation, isPaused) {
        if (isPaused) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos == 0L) lastNanos = now
                val dtMs = ((now - lastNanos) / 1_000_000f).coerceIn(1f, 50f)
                lastNanos = now
                gifElapsedMs = (gifElapsedMs + dtMs.roundToInt()) % 600_000

                val (scored, collided) = simulation.step(dtMs, virtualWidth)
                if (scored) {
                    uiScore = simulation.score
                    onPlayScore()
                }
                if (collided) {
                    isNewRecord = simulation.score > bestBeforeRun.value
                    uiPhase = simulation.phase
                    uiScore = simulation.score
                    onPlayHit()
                    onTriggerVibration()
                    onRecordScore(simulation.score)
                }
                if (uiPhase != simulation.phase) {
                    uiPhase = simulation.phase
                }
            }
        }
    }

    // Let the crash shake and the hit cue play out before the game-over cue and the result screen.
    LaunchedEffect(uiPhase) {
        if (uiPhase == GamePhase.GAME_OVER) {
            delay(GAME_OVER_BEAT)
            onPlayGameOver()
            onGameFinished(simulation.score, isNewRecord)
        }
    }

    FlootAppShell(onLogoClick = {
        onPlayButton()
        onExitToHome()
    }) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(top = 10.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Game HUD（得分只在舞台中央展示，这里只保留最高分与暂停）
            val bestScoreLabel =
                stringResource(
                    R.string.game_best_score_label,
                    appState.selectedDifficulty.label(),
                ) + " "
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text =
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = NightInkSecondary, fontSize = 12.sp)) {
                                append(bestScoreLabel)
                            }
                            withStyle(
                                SpanStyle(
                                    color = NightGold,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                ),
                            ) {
                                append("$previousBest")
                            }
                        },
                    fontFamily = FontFamily.Monospace,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier =
                        Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .background(NightControl)
                            .border(1.dp, NightBorderInput)
                            .clickable(role = Role.Button) {
                                onPlayButton()
                                if (uiPhase != GamePhase.GAME_OVER) {
                                    isPaused = true
                                }
                            }.padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("game_pause_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.game_pause_button),
                        tint = NightInk,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.game_pause_button),
                        color = NightInk,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Framed 9:16 Stage
            BoxWithConstraints(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                val maxStageW = maxWidth
                val maxStageH = maxHeight
                val targetW = minOf(maxStageW, maxStageH * (9f / 16f))

                FlootBox(
                    modifier =
                        Modifier
                            .width(targetW)
                            .aspectRatio(9f / 16f),
                    backgroundColor = NightBg,
                    borderColor = NightGoldFrame,
                    borderWidth = 3.dp,
                    shadowOffset = 5.dp,
                ) {
                    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
                        Canvas(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clipToBounds()
                                    .testTag("game_canvas")
                                    .pointerInput(simulation, isPaused) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            val canFlap =
                                                !isPaused &&
                                                    simulation.phase != GamePhase.GAME_OVER
                                            if (canFlap) {
                                                val outcome = simulation.onTap(virtualWidth)
                                                if (outcome == TapOutcome.FLAPPED) {
                                                    uiPhase = simulation.phase
                                                    onPlayFlap()
                                                }
                                            }
                                        }
                                    },
                        ) {
                            drawGameScene(
                                simulation = simulation,
                                artwork = stageArtwork,
                                characterElapsedMs = gifElapsedMs,
                            )
                        }

                        // Centered score inside stage (white with dark outline)
                        Box(
                            modifier =
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 20.dp)
                                    .testTag("game_score_text"),
                            contentAlignment = Alignment.Center,
                        ) {
                            listOf(
                                (-2).dp to 0.dp,
                                2.dp to 0.dp,
                                0.dp to (-2).dp,
                                0.dp to 2.dp,
                                2.dp to 2.dp,
                            ).forEach { (ox, oy) ->
                                Text(
                                    text = "$uiScore",
                                    color = NightBg,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 32.sp,
                                    modifier = Modifier.offset(x = ox, y = oy),
                                )
                            }
                            Text(
                                text = "$uiScore",
                                color = NightInk,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Black,
                                fontSize = 32.sp,
                            )
                        }

                        if (uiPhase == GamePhase.READY && !isPaused) {
                            Box(
                                modifier =
                                    Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 52.dp)
                                        .background(NightBg.copy(alpha = 0.8f))
                                        .border(1.dp, NightGoldFrame)
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.game_tap_to_start_hint),
                                    color = NightGoldLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }

                        // Floot Pause Overlay
                        if (isPaused && uiPhase != GamePhase.GAME_OVER) {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .background(NightScrim)
                                        .clickable(enabled = true, onClick = {}),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.game_paused_title),
                                    color = NightGoldLight,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                )
                                Spacer(modifier = Modifier.height(22.dp))
                                FlootPrimaryButton(
                                    text = stringResource(R.string.game_resume_button),
                                    icon = Icons.Filled.PlayArrow,
                                    height = 48.dp,
                                    fontSize = 15.sp,
                                    onClick = {
                                        onPlayButton()
                                        isPaused = false
                                    },
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(0.75f)
                                            .testTag("pause_resume_button"),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                FlootSecondaryButton(
                                    text = stringResource(R.string.game_restart_button),
                                    height = 48.dp,
                                    onClick = {
                                        onPlayButton()
                                        simulation.reset(virtualWidth)
                                        uiPhase = simulation.phase
                                        uiScore = 0
                                        isPaused = false
                                        isNewRecord = false
                                    },
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(0.75f)
                                            .testTag("pause_restart_button"),
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                FlootSecondaryButton(
                                    text = stringResource(R.string.common_back_to_main_menu),
                                    height = 48.dp,
                                    onClick = {
                                        onPlayButton()
                                        onExitToHome()
                                    },
                                    modifier =
                                        Modifier
                                            .fillMaxWidth(0.75f)
                                            .testTag("pause_home_button"),
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.game_footer_hint),
                color = NightInkMuted,
                fontSize = 12.sp,
            )
        }
    }
}
