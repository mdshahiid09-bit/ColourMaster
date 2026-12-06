package com.colourmaster.shahid.free

import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.engine.InvalidMoveReason
import com.colourmaster.shahid.free.game.engine.MoveOutcome
import com.colourmaster.shahid.free.game.engine.MoveValidation
import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.models.GameStatus
import com.colourmaster.shahid.free.game.models.LevelConfig
import com.colourmaster.shahid.free.game.models.StarThresholds
import com.colourmaster.shahid.free.game.models.TubeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BallSortEngineTest {

    private fun sampleConfig(moveLimit: Int? = null, timeLimit: Int? = null): LevelConfig {
        return LevelConfig(
            levelId = 1,
            mode = GameMode.CLASSIC,
            difficulty = Difficulty.BEGINNER,
            numColors = 2,
            numTubes = 3,
            tubeCapacity = 4,
            emptyTubes = 1,
            initialTubes = listOf(
                TubeState(0, 4, listOf(BallItem(0), BallItem(0), BallItem(0), BallItem(1))),
                TubeState(1, 4, listOf(BallItem(1), BallItem(1), BallItem(1), BallItem(0))),
                TubeState(2, 4, emptyList())
            ),
            moveLimit = moveLimit,
            timeLimitSeconds = timeLimit,
            targetObjective = "Sort colours",
            coinReward = 25,
            starThresholds = StarThresholds(5, 8)
        )
    }

    @Test
    fun validMoveIntoEmptyTubeAndSameColorStacking() {
        val state0 = BallSortEngine.createInitialState(sampleConfig())
        val res1 = BallSortEngine.applyMove(state0, 0, 2)
        assertTrue(res1 is MoveOutcome.Success)
        val state1 = (res1 as MoveOutcome.Success).newState
        assertEquals(1, state1.movesCount)
        assertEquals(1, state1.tubes[2].balls.size)
        assertEquals(1, state1.tubes[2].topBall?.colorId)

        // Move matching colour 0 from tube 1 onto tube 0
        val res2 = BallSortEngine.applyMove(state1, 1, 0)
        assertTrue(res2 is MoveOutcome.Success)
        val state2 = (res2 as MoveOutcome.Success).newState
        assertTrue(BallSortEngine.isTubeComplete(state2.tubes, 0))
    }

    @Test
    fun invalidMovesRejectedProperly() {
        val state = BallSortEngine.createInitialState(sampleConfig())
        // Same tube
        assertEquals(
            MoveValidation.Invalid(InvalidMoveReason.SAME_TUBE),
            BallSortEngine.validateMove(state.tubes, 0, 0)
        )
        // Source empty
        assertEquals(
            MoveValidation.Invalid(InvalidMoveReason.SOURCE_EMPTY),
            BallSortEngine.validateMove(state.tubes, 2, 0)
        )
        // Destination full
        assertEquals(
            MoveValidation.Invalid(InvalidMoveReason.DESTINATION_FULL),
            BallSortEngine.validateMove(state.tubes, 0, 1)
        )
        // Colour mismatch after moving 1 ball to empty tube
        val s1 = (BallSortEngine.applyMove(state, 0, 2) as MoveOutcome.Success).newState
        val mismatch = BallSortEngine.applyMove(s1, 1, 2)
        assertTrue(mismatch is MoveOutcome.Failure)
        assertEquals(InvalidMoveReason.COLOR_MISMATCH, (mismatch as MoveOutcome.Failure).reason)
    }

    @Test
    fun victoryDetectionWorks() {
        val almostWon = LevelConfig(
            levelId = 1,
            mode = GameMode.CLASSIC,
            difficulty = Difficulty.BEGINNER,
            numColors = 2,
            numTubes = 3,
            tubeCapacity = 4,
            emptyTubes = 1,
            initialTubes = listOf(
                TubeState(0, 4, listOf(BallItem(0), BallItem(0), BallItem(0))),
                TubeState(1, 4, listOf(BallItem(1), BallItem(1), BallItem(1), BallItem(1))),
                TubeState(2, 4, listOf(BallItem(0)))
            ),
            targetObjective = "Sort",
            coinReward = 20,
            starThresholds = StarThresholds(3, 5)
        )
        val s0 = BallSortEngine.createInitialState(almostWon)
        assertFalse(BallSortEngine.isSolved(s0.tubes))
        val res = BallSortEngine.applyMove(s0, 2, 0) as MoveOutcome.Success
        assertEquals(GameStatus.WON, res.newState.status)
        assertEquals(3, res.newState.starsEarned)
    }

    @Test
    fun undoAndRestartRestoreExactState() {
        val s0 = BallSortEngine.createInitialState(sampleConfig())
        val s1 = (BallSortEngine.applyMove(s0, 0, 2) as MoveOutcome.Success).newState
        val undone = BallSortEngine.undo(s1)
        assertNotNull(undone)
        assertEquals(s0.tubes, undone!!.tubes)
        assertEquals(0, undone.movesCount)

        val s2 = (BallSortEngine.applyMove(s1, 1, 0) as MoveOutcome.Success).newState
        val restarted = BallSortEngine.restart(s2)
        assertEquals(s0.tubes, restarted.tubes)
        assertEquals(0, restarted.movesCount)
        assertTrue(restarted.history.isEmpty())
    }

    @Test
    fun extraTubeAndMoveLimitAndTimerWork() {
        val s0 = BallSortEngine.createInitialState(sampleConfig(moveLimit = 1, timeLimit = 2))
        val withExtra = BallSortEngine.addExtraTube(s0)
        assertNotNull(withExtra)
        assertEquals(4, withExtra!!.tubes.size)
        // Cannot add second extra tube
        assertNull(BallSortEngine.addExtraTube(withExtra))

        // Move limit reached
        val afterOneMove = (BallSortEngine.applyMove(s0, 0, 2) as MoveOutcome.Success).newState
        assertEquals(GameStatus.FAILED_MOVES, afterOneMove.status)

        // Timer expiration
        val t1 = BallSortEngine.tickTimer(s0)
        assertEquals(GameStatus.PLAYING, t1.status)
        val t2 = BallSortEngine.tickTimer(t1)
        assertEquals(GameStatus.FAILED_TIME, t2.status)
    }

    @Test
    fun mysteryBallRevealsWhenTopBallRemoved() {
        val cfg = sampleConfig().copy(
            mode = GameMode.MYSTERY,
            initialTubes = listOf(
                TubeState(0, 4, listOf(BallItem(0, true), BallItem(0, true), BallItem(1, true), BallItem(1, false))),
                TubeState(1, 4, listOf(BallItem(1, true), BallItem(0, true), BallItem(0, true), BallItem(1, false))),
                TubeState(2, 4, emptyList())
            )
        )
        val s0 = BallSortEngine.createInitialState(cfg)
        val s1 = (BallSortEngine.applyMove(s0, 0, 2) as MoveOutcome.Success).newState
        assertFalse(s1.tubes[0].topBall!!.isHidden)
    }
}
