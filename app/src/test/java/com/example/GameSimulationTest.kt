package com.example

import com.example.game.FlappyGameSimulation
import com.example.game.GameConstants
import com.example.game.GamePhase
import com.example.game.TapOutcome
import com.example.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSimulationTest {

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
        val spacings = Difficulty.entries.map { diff ->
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
}
