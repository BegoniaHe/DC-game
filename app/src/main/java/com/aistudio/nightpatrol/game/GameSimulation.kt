package com.aistudio.nightpatrol.game

import com.aistudio.nightpatrol.model.Difficulty
import kotlin.random.Random

enum class GamePhase {
    READY,
    PLAYING,
    GAME_OVER,
}

/**
 * One obstacle pair in the stage.
 *
 * Immutable on purpose: [FlappyGameSimulation] swaps entries out instead of mutating them, so a
 * snapshot can be handed to the renderer without the frame-wide state being mutated underneath it.
 */
data class PipePair(
    val id: Long,
    val x: Float,
    val gapTopY: Float,
    val gapBottomY: Float,
    val scored: Boolean = false,
)

/**
 * Fixed parameters of the virtual playfield.
 *
 * The simulation works in a coordinate space of [VIRTUAL_WIDTH] x [VIRTUAL_HEIGHT]; the renderer
 * scales that space to the real surface so the game plays identically on every screen size.
 */
object GameConstants {
    const val VIRTUAL_WIDTH = 360f
    const val VIRTUAL_HEIGHT = 640f

    /** Duration of one frame at 60 Hz, used to normalise per-frame physics. */
    const val FRAME_MS = 16.666666f

    /** Clamp for the per-frame delta so a stalled frame cannot teleport the bird. */
    const val MIN_DT_FRAMES = 0.05f
    const val MAX_DT_FRAMES = 2.5f

    const val PIPE_WIDTH = 64f
    const val PIPE_SPAWN_SPACING = 210f

    /** Distance between the right screen edge and a newly spawned pipe. */
    const val PIPE_SPAWN_AHEAD_DISTANCE = 80f

    /** Extra distance the very first pipe starts beyond the right edge. */
    const val PIPE_FIRST_OFFSET = 60f

    /** How far past the left edge a pipe travels before it is recycled. */
    const val PIPE_OFFSCREEN_MARGIN = 16f

    /** Height the character bitmap is drawn at, in virtual units. */
    const val BIRD_DRAW_SIZE = 54f
    const val BIRD_HITBOX_HALF = 14f

    const val GAP_MARGIN_TOP = 84f
    const val GAP_MARGIN_BOTTOM = 84f
    const val SCREEN_SHAKE_DURATION_MS = 260f

    /** The background scrolls at this fraction of the obstacle speed. */
    const val BACKGROUND_SCROLL_FACTOR = 0.45f
}

/**
 * Frame-rate independent rules of a single run. The simulation owns no Android types, so it can be
 * driven from a unit test or from the Compose frame loop alike.
 *
 * @param random source of gap positions; injectable so tests can pin the obstacle layout.
 */
class FlappyGameSimulation(
    val difficulty: Difficulty,
    private val random: Random = Random.Default,
) {
    var phase: GamePhase = GamePhase.READY
        private set

    var score: Int = 0
        private set

    var birdX: Float = 100f
        private set

    var birdY: Float = GameConstants.VIRTUAL_HEIGHT * SPAWN_HEIGHT_RATIO
        private set

    var velocityY: Float = 0f
        private set

    var bgScrollVirtualPx: Float = 0f
        private set

    var shakeElapsedMs: Float = GameConstants.SCREEN_SHAKE_DURATION_MS
        private set

    private var nextPipeId: Long = 1L

    private val mutablePipes = mutableListOf<PipePair>()

    /** Active obstacles, ordered from leftmost to rightmost. */
    val pipes: List<PipePair> get() = mutablePipes

    fun reset(virtualWidth: Float) {
        phase = GamePhase.READY
        score = 0
        birdX = (virtualWidth * BIRD_START_WIDTH_RATIO).coerceIn(BIRD_START_MIN_X, BIRD_START_MAX_X)
        birdY = GameConstants.VIRTUAL_HEIGHT * SPAWN_HEIGHT_RATIO
        velocityY = 0f
        mutablePipes.clear()
        shakeElapsedMs = GameConstants.SCREEN_SHAKE_DURATION_MS
    }

    fun onTap(virtualWidth: Float): TapOutcome =
        when (phase) {
            GamePhase.READY -> {
                phase = GamePhase.PLAYING
                velocityY = difficulty.flapForce
                spawnInitialPipes(virtualWidth)
                TapOutcome.FLAPPED
            }

            GamePhase.PLAYING -> {
                velocityY = difficulty.flapForce
                TapOutcome.FLAPPED
            }

            GamePhase.GAME_OVER -> {
                TapOutcome.IGNORED
            }
        }

    private fun spawnInitialPipes(virtualWidth: Float) {
        mutablePipes.clear()
        val firstX = virtualWidth + GameConstants.PIPE_FIRST_OFFSET
        mutablePipes.add(createPipeAt(firstX))
        mutablePipes.add(createPipeAt(firstX + GameConstants.PIPE_SPAWN_SPACING))
    }

    private fun createPipeAt(x: Float): PipePair {
        val gap = difficulty.gapHeightPx
        val minCenter = GameConstants.GAP_MARGIN_TOP + gap / 2f
        val maxCenter = GameConstants.VIRTUAL_HEIGHT - GameConstants.GAP_MARGIN_BOTTOM - gap / 2f
        val center =
            if (maxCenter > minCenter) {
                minCenter + random.nextFloat() * (maxCenter - minCenter)
            } else {
                GameConstants.VIRTUAL_HEIGHT / 2f
            }
        return PipePair(
            id = nextPipeId++,
            x = x,
            gapTopY = center - gap / 2f,
            gapBottomY = center + gap / 2f,
        )
    }

    fun step(
        dtMs: Float,
        virtualWidth: Float,
    ): StepEvents {
        val dtFrames =
            (dtMs / GameConstants.FRAME_MS).coerceIn(
                GameConstants.MIN_DT_FRAMES,
                GameConstants.MAX_DT_FRAMES,
            )
        var scoredNow = false
        var collidedNow = false

        if (shakeElapsedMs < GameConstants.SCREEN_SHAKE_DURATION_MS) {
            shakeElapsedMs =
                (shakeElapsedMs + dtMs)
                    .coerceAtMost(GameConstants.SCREEN_SHAKE_DURATION_MS)
        }

        when (phase) {
            GamePhase.READY -> {
                bgScrollVirtualPx += backgroundScrollStep(dtFrames)
            }

            GamePhase.PLAYING -> {
                bgScrollVirtualPx += backgroundScrollStep(dtFrames)
                velocityY += difficulty.gravity * dtFrames
                birdY += velocityY * dtFrames

                scoredNow = advancePipes(dtFrames)
                trimAndSpawnPipes(virtualWidth)

                if (checkCollision()) {
                    phase = GamePhase.GAME_OVER
                    shakeElapsedMs = 0f
                    collidedNow = true
                }
            }

            GamePhase.GAME_OVER -> {
                Unit
            }
        }

        return StepEvents(scored = scoredNow, collided = collidedNow)
    }

    private fun backgroundScrollStep(dtFrames: Float): Float =
        difficulty.obstacleSpeed * GameConstants.BACKGROUND_SCROLL_FACTOR * dtFrames

    /** Moves every pipe left and returns whether the bird just cleared one of them. */
    private fun advancePipes(dtFrames: Float): Boolean {
        val step = difficulty.obstacleSpeed * dtFrames
        var scoredNow = false
        for (index in mutablePipes.indices) {
            val moved = mutablePipes[index].let { it.copy(x = it.x - step) }
            val justCleared =
                !moved.scored &&
                    moved.x + GameConstants.PIPE_WIDTH / 2f < birdX
            if (justCleared) {
                mutablePipes[index] = moved.copy(scored = true)
                score += 1
                scoredNow = true
            } else {
                mutablePipes[index] = moved
            }
        }
        return scoredNow
    }

    /** Drops pipes that have left the stage and keeps the upcoming pipe topped up. */
    private fun trimAndSpawnPipes(virtualWidth: Float) {
        while (mutablePipes.isNotEmpty() &&
            mutablePipes.first().x + GameConstants.PIPE_WIDTH <
            -GameConstants.PIPE_OFFSCREEN_MARGIN
        ) {
            mutablePipes.removeAt(0)
        }
        val lastX =
            mutablePipes.lastOrNull()?.x
                ?: (virtualWidth + GameConstants.PIPE_FIRST_OFFSET)
        if (lastX < virtualWidth + GameConstants.PIPE_SPAWN_AHEAD_DISTANCE) {
            mutablePipes.add(createPipeAt(lastX + GameConstants.PIPE_SPAWN_SPACING))
        }
    }

    private fun checkCollision(): Boolean {
        val radius = GameConstants.BIRD_HITBOX_HALF
        val left = birdX - radius
        val right = birdX + radius
        val top = birdY - radius
        val bottom = birdY + radius

        if (top <= 0f || bottom >= GameConstants.VIRTUAL_HEIGHT) return true

        return mutablePipes.any { pipe ->
            val overlapsHorizontally =
                right > pipe.x && left < pipe.x + GameConstants.PIPE_WIDTH
            overlapsHorizontally && (top < pipe.gapTopY || bottom > pipe.gapBottomY)
        }
    }

    private companion object {
        const val BIRD_START_WIDTH_RATIO = 0.28f
        const val BIRD_START_MIN_X = 72f
        const val BIRD_START_MAX_X = 140f
        const val SPAWN_HEIGHT_RATIO = 0.45f
    }
}

enum class TapOutcome {
    FLAPPED,
    IGNORED,
}

data class StepEvents(
    val scored: Boolean,
    val collided: Boolean,
)
