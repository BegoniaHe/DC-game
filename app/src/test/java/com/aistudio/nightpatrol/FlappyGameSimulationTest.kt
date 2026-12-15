package com.aistudio.nightpatrol

import com.aistudio.nightpatrol.game.FlappyGameSimulation
import com.aistudio.nightpatrol.game.GameConstants
import com.aistudio.nightpatrol.game.GamePhase
import com.aistudio.nightpatrol.game.TapOutcome
import com.aistudio.nightpatrol.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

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
    fun flapAndGravityPhysicsBehaveAccurately() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(360f)
        assertEquals(GamePhase.READY, sim.phase)

        val outcome = sim.onTap(360f)
        assertEquals(TapOutcome.FLAPPED, outcome)
        assertEquals(GamePhase.PLAYING, sim.phase)
        assertEquals(-4.4f, sim.velocityY, 0.0001f)

        // Step exactly 1 60Hz frame (16.666666ms)
        sim.step(16.666666f, 360f)
        assertEquals(-4.4f + 0.15f, sim.velocityY, 0.01f)
    }

    @Test
    fun pipeSpacingIsIdenticalAcrossAllDifficulties() {
        val spacings =
            Difficulty.entries.map { diff ->
                val sim = FlappyGameSimulation(diff)
                sim.reset(360f)
                sim.onTap(360f)
                sim.pipes[1].x - sim.pipes[0].x
            }
        spacings.forEach { spacing ->
            assertEquals(GameConstants.PIPE_SPAWN_SPACING, spacing, 0.01f)
        }
    }

    @Test
    fun passingPipeIncrementsScoreOnceAndStopsAfterCollision() {
        val sim = FlappyGameSimulation(Difficulty.EASY)
        sim.reset(360f)
        sim.onTap(360f)

        // Move first pipe across birdX manually to verify single-score gating
        val firstPipe = sim.pipes.first()
        firstPipe.x = sim.birdX - GameConstants.PIPE_WIDTH / 2f - 1f
        val ev1 = sim.step(16.666666f, 360f)
        assertTrue(ev1.scored)
        assertEquals(1, sim.score)

        val ev2 = sim.step(16.666666f, 360f)
        assertTrue(!ev2.scored)
        assertEquals(1, sim.score)

        // Let bird fall to floor and verify game over stops scoring
        repeat(400) {
            if (sim.phase == GamePhase.PLAYING) {
                sim.step(16.666666f, 360f)
            }
        }
        assertEquals(GamePhase.GAME_OVER, sim.phase)
        assertEquals(TapOutcome.IGNORED, sim.onTap(360f))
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
    fun `a huge frame delta is clamped to the maximum frame count`() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(360f)
        sim.onTap(360f)
        val expectedVelocity =
            Difficulty.NORMAL.flapForce +
                Difficulty.NORMAL.gravity * GameConstants.MAX_DT_FRAMES

        sim.step(10_000f, 360f)

        assertEquals(expectedVelocity, sim.velocityY, 0.0001f)
    }

    @Test
    fun `a tiny frame delta is clamped to the minimum frame count`() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(360f)
        sim.onTap(360f)
        val expectedVelocity =
            Difficulty.NORMAL.flapForce +
                Difficulty.NORMAL.gravity * GameConstants.MIN_DT_FRAMES

        sim.step(0.0001f, 360f)

        assertEquals(expectedVelocity, sim.velocityY, 0.0001f)
    }

    @Test
    fun `ready phase scrolls the background without moving bird or score`() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(360f)

        val events = sim.step(GameConstants.FRAME_MS, 360f)

        assertFalse(events.scored)
        assertFalse(events.collided)
        assertEquals(GamePhase.READY, sim.phase)
        assertEquals(0, sim.score)
        assertTrue(sim.pipes.isEmpty())
        assertEquals(GameConstants.VIRTUAL_HEIGHT * 0.45f, sim.birdY, 0.0001f)
        assertEquals(0f, sim.velocityY, 0.0001f)
        val expectedScroll =
            Difficulty.NORMAL.obstacleSpeed * GameConstants.BACKGROUND_SCROLL_FACTOR
        assertEquals(expectedScroll, sim.bgScrollVirtualPx, 0.0001f)
    }

    @Test
    fun `game over phase freezes bird pipes and score`() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(360f)
        sim.onTap(360f)
        while (sim.phase == GamePhase.PLAYING) {
            sim.step(GameConstants.FRAME_MS, 360f)
        }
        assertEquals(GamePhase.GAME_OVER, sim.phase)

        val frozenBirdY = sim.birdY
        val frozenVelocityY = sim.velocityY
        val frozenPipeX = sim.pipes.map { it.x }
        val frozenScroll = sim.bgScrollVirtualPx
        val frozenScore = sim.score

        val events = sim.step(GameConstants.FRAME_MS * 10f, 360f)

        assertFalse(events.scored)
        assertFalse(events.collided)
        assertEquals(frozenBirdY, sim.birdY, 0.0001f)
        assertEquals(frozenVelocityY, sim.velocityY, 0.0001f)
        assertEquals(frozenPipeX, sim.pipes.map { it.x })
        assertEquals(frozenScroll, sim.bgScrollVirtualPx, 0.0001f)
        assertEquals(frozenScore, sim.score)
    }

    @Test
    fun `hitting the ceiling ends the run and restarts the shake timer`() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(360f)
        sim.onTap(360f)

        var collided = false
        var frames = 0
        while (!collided && frames < 400) {
            sim.onTap(360f)
            collided = sim.step(GameConstants.FRAME_MS, 360f).collided
            frames++
        }

        assertTrue(collided)
        assertEquals(GamePhase.GAME_OVER, sim.phase)
        assertEquals(0f, sim.shakeElapsedMs, 0.0001f)
        assertTrue(sim.birdY - GameConstants.BIRD_HITBOX_HALF <= 0f)
    }

    @Test
    fun `hitting the floor ends the run and restarts the shake timer`() {
        val sim = FlappyGameSimulation(Difficulty.NORMAL)
        sim.reset(360f)
        sim.onTap(360f)

        var collided = false
        var frames = 0
        while (!collided && frames < 400) {
            collided = sim.step(GameConstants.FRAME_MS, 360f).collided
            frames++
        }

        assertTrue(collided)
        assertEquals(GamePhase.GAME_OVER, sim.phase)
        assertEquals(0f, sim.shakeElapsedMs, 0.0001f)
        assertTrue(sim.birdY + GameConstants.BIRD_HITBOX_HALF >= GameConstants.VIRTUAL_HEIGHT)
    }

    @Test
    fun `reset clears the score returns to ready and drops every pipe`() {
        val sim = FlappyGameSimulation(Difficulty.EASY)
        sim.reset(360f)
        sim.onTap(360f)
        sim.pipes.first().x = sim.birdX - GameConstants.PIPE_WIDTH / 2f - 1f
        sim.step(GameConstants.FRAME_MS, 360f)
        assertEquals(1, sim.score)
        assertTrue(sim.pipes.isNotEmpty())

        sim.reset(360f)

        assertEquals(GamePhase.READY, sim.phase)
        assertEquals(0, sim.score)
        assertTrue(sim.pipes.isEmpty())
        assertEquals(0f, sim.velocityY, 0.0001f)
        assertEquals(GameConstants.SCREEN_SHAKE_DURATION_MS, sim.shakeElapsedMs, 0.0001f)
    }

    private fun runScriptedFlight(sim: FlappyGameSimulation) {
        sim.reset(360f)
        sim.onTap(360f)
        repeat(240) { frame ->
            if (frame % 12 == 0 && sim.phase == GamePhase.PLAYING) {
                sim.onTap(360f)
            }
            sim.step(GameConstants.FRAME_MS, 360f)
        }
    }
}
