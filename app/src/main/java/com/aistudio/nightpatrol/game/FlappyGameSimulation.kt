package com.aistudio.nightpatrol.game

import com.aistudio.nightpatrol.model.Difficulty
import kotlin.random.Random

/**
 * Deterministic, renderer-agnostic implementation of the flight game.
 *
 * Coordinates live in the virtual space described by [GameConstants]. [random] is
 * injectable so tests can rely on a reproducible obstacle layout.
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

    var birdY: Float = GameConstants.VIRTUAL_HEIGHT * 0.45f
        private set

    var velocityY: Float = 0f
        private set

    var bgScrollVirtualPx: Float = 0f
        private set

    var shakeElapsedMs: Float = GameConstants.SCREEN_SHAKE_DURATION_MS
        private set

    private val mutablePipes = mutableListOf<PipePair>()

    /** Read-only view of the live obstacles. Individual pairs are still mutated in place. */
    val pipes: List<PipePair>
        get() = mutablePipes

    fun reset(virtualWidth: Float) {
        phase = GamePhase.READY
        score = 0
        birdX = (virtualWidth * 0.28f).coerceIn(72f, 140f)
        birdY = GameConstants.VIRTUAL_HEIGHT * 0.45f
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

    fun step(
        dtMs: Float,
        virtualWidth: Float,
    ): StepEvents {
        val dtFrames =
            (dtMs / GameConstants.FRAME_MS)
                .coerceIn(GameConstants.MIN_DT_FRAMES, GameConstants.MAX_DT_FRAMES)
        var scoredNow = false
        var collidedNow = false

        if (shakeElapsedMs < GameConstants.SCREEN_SHAKE_DURATION_MS) {
            shakeElapsedMs =
                (shakeElapsedMs + dtMs)
                    .coerceAtMost(GameConstants.SCREEN_SHAKE_DURATION_MS)
        }

        when (phase) {
            GamePhase.READY -> {
                scrollBackground(dtFrames)
            }

            GamePhase.PLAYING -> {
                scrollBackground(dtFrames)
                velocityY += difficulty.gravity * dtFrames
                birdY += velocityY * dtFrames

                scoredNow = advancePipes(dtFrames, virtualWidth)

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

    private fun scrollBackground(dtFrames: Float) {
        bgScrollVirtualPx +=
            difficulty.obstacleSpeed * GameConstants.BACKGROUND_SCROLL_FACTOR * dtFrames
    }

    /** Moves, scores, recycles and spawns obstacles. Returns `true` when a point was scored. */
    private fun advancePipes(
        dtFrames: Float,
        virtualWidth: Float,
    ): Boolean {
        var scoredNow = false

        for (pipe in mutablePipes) {
            pipe.x -= difficulty.obstacleSpeed * dtFrames
            if (!pipe.scored && pipe.x + GameConstants.PIPE_WIDTH / 2f < birdX) {
                pipe.scored = true
                score += 1
                scoredNow = true
            }
        }

        val recycleBoundary = -GameConstants.PIPE_OFFSCREEN_MARGIN
        while (mutablePipes.isNotEmpty() &&
            mutablePipes.first().x + GameConstants.PIPE_WIDTH < recycleBoundary
        ) {
            mutablePipes.removeAt(0)
        }

        val lastX =
            mutablePipes.lastOrNull()?.x
                ?: (virtualWidth + GameConstants.PIPE_FIRST_OFFSET)
        if (lastX < virtualWidth + GameConstants.PIPE_SPAWN_AHEAD_DISTANCE) {
            mutablePipes.add(createPipeAt(lastX + GameConstants.PIPE_SPAWN_SPACING))
        }

        return scoredNow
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
        val maxCenter =
            GameConstants.VIRTUAL_HEIGHT - GameConstants.GAP_MARGIN_BOTTOM - gap / 2f
        val center =
            if (maxCenter > minCenter) {
                minCenter + random.nextFloat() * (maxCenter - minCenter)
            } else {
                GameConstants.VIRTUAL_HEIGHT / 2f
            }
        return PipePair(
            x = x,
            gapTopY = center - gap / 2f,
            gapBottomY = center + gap / 2f,
        )
    }

    private fun checkCollision(): Boolean {
        val radius = GameConstants.BIRD_HITBOX_HALF
        val left = birdX - radius
        val right = birdX + radius
        val top = birdY - radius
        val bottom = birdY + radius

        if (top <= 0f || bottom >= GameConstants.VIRTUAL_HEIGHT) {
            return true
        }

        for (pipe in mutablePipes) {
            val pipeLeft = pipe.x
            val pipeRight = pipe.x + GameConstants.PIPE_WIDTH
            if (right > pipeLeft && left < pipeRight) {
                if (top < pipe.gapTopY || bottom > pipe.gapBottomY) {
                    return true
                }
            }
        }
        return false
    }
}
