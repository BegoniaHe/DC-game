package com.example.game

import com.example.model.Difficulty
import kotlin.random.Random

enum class GamePhase {
    READY,
    PLAYING,
    GAME_OVER
}

data class PipePair(
    val id: Long,
    var x: Float,
    val gapTopY: Float,
    val gapBottomY: Float,
    var scored: Boolean = false
)

object GameConstants {
    const val VIRTUAL_HEIGHT = 640f
    const val PIPE_WIDTH = 64f
    const val PIPE_SPAWN_SPACING = 210f
    const val BIRD_DRAW_SIZE = 46f
    const val BIRD_HITBOX_HALF = 14f
    const val GAP_MARGIN_TOP = 84f
    const val GAP_MARGIN_BOTTOM = 84f
    const val SCREEN_SHAKE_DURATION_MS = 260f
}

class FlappyGameSimulation(
    val difficulty: Difficulty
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
    var nextPipeId: Long = 1L
        private set

    val pipes = mutableListOf<PipePair>()

    fun reset(virtualWidth: Float) {
        phase = GamePhase.READY
        score = 0
        birdX = (virtualWidth * 0.28f).coerceIn(72f, 140f)
        birdY = GameConstants.VIRTUAL_HEIGHT * 0.45f
        velocityY = 0f
        pipes.clear()
        shakeElapsedMs = GameConstants.SCREEN_SHAKE_DURATION_MS
    }

    fun onTap(virtualWidth: Float): TapOutcome {
        return when (phase) {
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
            GamePhase.GAME_OVER -> TapOutcome.IGNORED
        }
    }

    private fun spawnInitialPipes(virtualWidth: Float) {
        pipes.clear()
        val firstX = virtualWidth + 60f
        pipes.add(createPipeAt(firstX))
        pipes.add(createPipeAt(firstX + GameConstants.PIPE_SPAWN_SPACING))
    }

    private fun createPipeAt(x: Float): PipePair {
        val gap = difficulty.gapHeightPx
        val minCenter = GameConstants.GAP_MARGIN_TOP + gap / 2f
        val maxCenter = GameConstants.VIRTUAL_HEIGHT - GameConstants.GAP_MARGIN_BOTTOM - gap / 2f
        val center = if (maxCenter > minCenter) {
            minCenter + Random.nextFloat() * (maxCenter - minCenter)
        } else {
            GameConstants.VIRTUAL_HEIGHT / 2f
        }
        return PipePair(
            id = nextPipeId++,
            x = x,
            gapTopY = center - gap / 2f,
            gapBottomY = center + gap / 2f,
            scored = false
        )
    }

    fun step(dtMs: Float, virtualWidth: Float): StepEvents {
        val dtFrames = (dtMs / 16.666666f).coerceIn(0.05f, 2.5f)
        var scoredNow = false
        var collidedNow = false

        if (shakeElapsedMs < GameConstants.SCREEN_SHAKE_DURATION_MS) {
            shakeElapsedMs = (shakeElapsedMs + dtMs).coerceAtMost(GameConstants.SCREEN_SHAKE_DURATION_MS)
        }

        when (phase) {
            GamePhase.READY -> {
                bgScrollVirtualPx += difficulty.obstacleSpeed * 0.45f * dtFrames
            }
            GamePhase.PLAYING -> {
                bgScrollVirtualPx += difficulty.obstacleSpeed * 0.45f * dtFrames
                velocityY += difficulty.gravity * dtFrames
                birdY += velocityY * dtFrames

                // Move existing pipes
                for (pipe in pipes) {
                    pipe.x -= difficulty.obstacleSpeed * dtFrames
                    if (!pipe.scored && pipe.x + GameConstants.PIPE_WIDTH / 2f < birdX) {
                        pipe.scored = true
                        score += 1
                        scoredNow = true
                    }
                }

                // Remove off-screen left pipes and spawn new pipes at consistent horizontal interval
                while (pipes.isNotEmpty() && pipes.first().x + GameConstants.PIPE_WIDTH < -16f) {
                    pipes.removeAt(0)
                }
                val lastX = pipes.lastOrNull()?.x ?: (virtualWidth + 60f)
                if (lastX < virtualWidth + 80f) {
                    pipes.add(createPipeAt(lastX + GameConstants.PIPE_SPAWN_SPACING))
                }

                // Check collision with ceiling/floor or any pipe
                if (checkCollision()) {
                    phase = GamePhase.GAME_OVER
                    shakeElapsedMs = 0f
                    collidedNow = true
                }
            }
            GamePhase.GAME_OVER -> Unit
        }

        return StepEvents(scored = scoredNow, collided = collidedNow)
    }

    private fun checkCollision(): Boolean {
        val r = GameConstants.BIRD_HITBOX_HALF
        val left = birdX - r
        val right = birdX + r
        val top = birdY - r
        val bottom = birdY + r

        if (top <= 0f || bottom >= GameConstants.VIRTUAL_HEIGHT) {
            return true
        }

        for (pipe in pipes) {
            val pLeft = pipe.x
            val pRight = pipe.x + GameConstants.PIPE_WIDTH
            if (right > pLeft && left < pRight) {
                if (top < pipe.gapTopY || bottom > pipe.gapBottomY) {
                    return true
                }
            }
        }
        return false
    }
}

enum class TapOutcome {
    FLAPPED,
    IGNORED
}

data class StepEvents(
    val scored: Boolean,
    val collided: Boolean
)
