package com.aistudio.nightpatrol

import com.aistudio.nightpatrol.game.FlappyGameSimulation
import com.aistudio.nightpatrol.game.GameConstants
import com.aistudio.nightpatrol.game.GamePhase
import com.aistudio.nightpatrol.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Covers the rules the difficulty table and the run loop promise: the four difficulties keep
 * their tuned numbers, a tap starts the run and lifts the bird, gravity pulls it back down, the
 * frame delta is clamped, the obstacle spacing is shared by every difficulty, a seed replays the
 * same layout, and the game over phase freezes the run.
 */
class FlappyGameSimulationTest {
    @Test
    fun difficultyParametersMatchSpecExactly() {
        assertEquals(0.13f, Difficulty.EASY.gravity, 0.0001f)
        assertEquals(1.45f, Difficulty.EASY.obstacleSpeed, 0.0001f)
        assertEquals(225f, Difficulty.EASY.gapHeightPx, 0.0001f)
        assertEquals(-4.2f, Difficulty.EASY.flapForce, 0.0001f)

        assertEquals(0.15f, Difficulty.NORMAL.gravity, 0.0001f)
        assertEquals(1.70f, Difficulty.NORMAL.obstacleSpeed, 0.0001f)
        assertEquals(210f, Difficulty.NORMAL.gapHeightPx, 0.0001f)
        assertEquals(-4.4f, Difficulty.NORMAL.flapForce, 0.0001f)

        assertEquals(0.17f, Difficulty.MEDIUM.gravity, 0.0001f)
        assertEquals(1.90f, Difficulty.MEDIUM.obstacleSpeed, 0.0001f)
        assertEquals(195f, Difficulty.MEDIUM.gapHeightPx, 0.0001f)
        assertEquals(-4.6f, Difficulty.MEDIUM.flapForce, 0.0001f)

        assertEquals(0.19f, Difficulty.HARD.gravity, 0.0001f)
        assertEquals(2.15f, Difficulty.HARD.obstacleSpeed, 0.0001f)
        assertEquals(160f, Difficulty.HARD.gapHeightPx, 0.0001f)
        assertEquals(-4.8f, Difficulty.HARD.flapForce, 0.0001f)
    }

    @Test
    fun aFreshRunWaitsInTheReadyPhase() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)

        assertEquals(GamePhase.READY, sim.phase)
        assertEquals(0, sim.score)
    }

    @Test
    fun theFirstTapStartsTheRunAndLiftsTheBird() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)

        sim.onTap(VIRTUAL_WIDTH)

        assertEquals(GamePhase.PLAYING, sim.phase)
        assertEquals(Difficulty.NORMAL.flapForce, sim.velocityY, 0.0001f)
    }

    @Test
    fun gravityAddsTheDifficultyGravityEveryFrame() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)
        val velocityBefore = sim.velocityY

        sim.step(GameConstants.FRAME_MS, VIRTUAL_WIDTH)

        assertEquals(velocityBefore + Difficulty.NORMAL.gravity, sim.velocityY, 0.001f)
    }

    @Test
    fun aHugeFrameDeltaIsClampedToTheMaximumFrameCount() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)

        sim.step(10_000f, VIRTUAL_WIDTH)

        val expected =
            Difficulty.NORMAL.flapForce + Difficulty.NORMAL.gravity *
                GameConstants.MAX_DT_FRAMES
        assertEquals(expected, sim.velocityY, 0.0001f)
    }

    @Test
    fun aTinyFrameDeltaIsClampedToTheMinimumFrameCount() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)

        sim.step(0.0001f, VIRTUAL_WIDTH)

        val expected =
            Difficulty.NORMAL.flapForce + Difficulty.NORMAL.gravity *
                GameConstants.MIN_DT_FRAMES
        assertEquals(expected, sim.velocityY, 0.0001f)
    }

    @Test
    fun theBackdropScrollsWhileWaitingToStart() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)

        val events = sim.step(GameConstants.FRAME_MS, VIRTUAL_WIDTH)

        assertFalse(events.scored)
        assertFalse(events.collided)
        assertEquals(GamePhase.READY, sim.phase)
        assertTrue(sim.pipes.isEmpty())
        assertEquals(
            Difficulty.NORMAL.obstacleSpeed * GameConstants.BACKGROUND_SCROLL_FACTOR,
            sim.bgScrollVirtualPx,
            0.001f,
        )
    }

    @Test
    fun pipeSpacingIsIdenticalAcrossAllDifficulties() {
        Difficulty.entries.forEach { difficulty ->
            val sim = FlappyGameSimulation(difficulty)
            sim.reset(VIRTUAL_WIDTH)
            sim.onTap(VIRTUAL_WIDTH)

            val spacing = sim.pipes[1].x - sim.pipes[0].x
            assertEquals(GameConstants.PIPE_SPAWN_SPACING, spacing, 0.01f)
        }
    }

    @Test
    fun `same seed and same inputs replay the same pipe layout`() {
        val first = FlappyGameSimulation(Difficulty.NORMAL, Random(2024))
        val second = FlappyGameSimulation(Difficulty.NORMAL, Random(2024))

        runScriptedFlight(first)
        runScriptedFlight(second)

        assertTrue(first.pipes.isNotEmpty())
        assertEquals(first.pipes.size, second.pipes.size)
        first.pipes.forEachIndexed { index, pipe ->
            val other = second.pipes[index]
            assertEquals(pipe.gapTopY, other.gapTopY, 0.0001f)
            assertEquals(pipe.gapBottomY, other.gapBottomY, 0.0001f)
        }
    }

    @Test
    fun pipesKeepAdvancingWhilePlaying() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)
        val firstPipeX = sim.pipes.first().x

        sim.step(GameConstants.FRAME_MS, VIRTUAL_WIDTH)

        assertEquals(
            firstPipeX - Difficulty.NORMAL.obstacleSpeed,
            sim.pipes.first().x,
            0.001f,
        )
    }

    @Test
    fun fallingToTheFloorEndsTheRun() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)

        var collided = false
        repeat(600) {
            if (sim.step(GameConstants.FRAME_MS, VIRTUAL_WIDTH).collided) collided = true
        }

        assertTrue(collided)
        assertEquals(GamePhase.GAME_OVER, sim.phase)
        assertTrue(sim.birdY + GameConstants.BIRD_HITBOX_HALF >= GameConstants.VIRTUAL_HEIGHT)
    }

    @Test
    fun `the game over phase freezes the bird pipes and score`() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)
        var guard = 0
        while (sim.phase == GamePhase.PLAYING && guard++ < 2_000) {
            sim.step(GameConstants.FRAME_MS, VIRTUAL_WIDTH)
        }
        assertEquals(GamePhase.GAME_OVER, sim.phase)

        val frozenBirdY = sim.birdY
        val frozenVelocityY = sim.velocityY
        val frozenPipeX = sim.pipes.map { it.x }
        val frozenScroll = sim.bgScrollVirtualPx
        val frozenScore = sim.score

        val events = sim.step(GameConstants.FRAME_MS * 10f, VIRTUAL_WIDTH)

        assertFalse(events.scored)
        assertFalse(events.collided)
        assertEquals(frozenBirdY, sim.birdY, 0.0001f)
        assertEquals(frozenVelocityY, sim.velocityY, 0.0001f)
        assertEquals(frozenPipeX, sim.pipes.map { it.x })
        assertEquals(frozenScroll, sim.bgScrollVirtualPx, 0.0001f)
        assertEquals(frozenScore, sim.score)
    }

    @Test
    fun resetPutsTheRunBackToReady() {
        val sim = FlappyGameSimulation(Difficulty.HARD)
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)
        repeat(600) { sim.step(GameConstants.FRAME_MS, VIRTUAL_WIDTH) }

        sim.reset(VIRTUAL_WIDTH)

        assertEquals(GamePhase.READY, sim.phase)
        assertEquals(0, sim.score)
        assertTrue(sim.pipes.isEmpty())
        assertEquals(0f, sim.velocityY, 0.0001f)
        assertEquals(
            GameConstants.SCREEN_SHAKE_DURATION_MS,
            sim.shakeElapsedMs,
            0.0001f,
        )
    }

    private fun runScriptedFlight(sim: FlappyGameSimulation) {
        sim.reset(VIRTUAL_WIDTH)
        sim.onTap(VIRTUAL_WIDTH)
        repeat(240) { frame ->
            if (frame % 12 == 0 && sim.phase == GamePhase.PLAYING) {
                sim.onTap(VIRTUAL_WIDTH)
            }
            sim.step(GameConstants.FRAME_MS, VIRTUAL_WIDTH)
        }
    }

    private companion object {
        const val VIRTUAL_WIDTH = GameConstants.VIRTUAL_WIDTH
    }
}
