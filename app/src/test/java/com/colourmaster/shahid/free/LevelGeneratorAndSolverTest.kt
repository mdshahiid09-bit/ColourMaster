package com.colourmaster.shahid.free

import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.generator.LevelGenerator
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.solver.BallSortSolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelGeneratorAndSolverTest {

    @Test
    fun generatedLevelsAreValidAndSolvableAcrossTiers() {
        val sampleIds = listOf(1, 5, 15, 25, 80, 150, 350, 600, 850, 1050)
        for (id in sampleIds) {
            val cfg = LevelGenerator.generateLevel(id, GameMode.CLASSIC)
            assertEquals(id, cfg.levelId)
            assertEquals(Difficulty.forLevel(id), cfg.difficulty)
            assertEquals(cfg.numColors + cfg.emptyTubes, cfg.initialTubes.size)

            // Verify exact ball count per colour
            val counts = cfg.initialTubes.flatMap { it.balls }.groupingBy { it.colorId }.eachCount()
            assertEquals(cfg.numColors, counts.size)
            counts.values.forEach { assertEquals(cfg.tubeCapacity, it) }

            assertFalse(BallSortEngine.isSolved(cfg.initialTubes))
            assertTrue(BallSortSolver.isSolvable(cfg.initialTubes, maxVisitedStates = 10000))
        }
    }

    @Test
    fun dailyChallengeIsDeterministicForSameDate() {
        val d1 = LevelGenerator.generateLevel(1, GameMode.DAILY_CHALLENGE, dateKey = "2026-12-06")
        val d2 = LevelGenerator.generateLevel(1, GameMode.DAILY_CHALLENGE, dateKey = "2026-12-06")
        assertEquals(d1.initialTubes, d2.initialTubes)
    }

    @Test
    fun hintAndSafeShuffleReturnValidResults() {
        val cfg = LevelGenerator.generateLevel(3, GameMode.CLASSIC)
        val state = BallSortEngine.createInitialState(cfg)
        val hint = BallSortSolver.findHint(state)
        assertNotNull(hint)

        val shuffled = LevelGenerator.safeShuffle(state, seed = 12345L)
        assertNotNull(shuffled)
        assertTrue(BallSortSolver.isSolvable(shuffled!!.tubes, maxVisitedStates = 8000))
    }
}
