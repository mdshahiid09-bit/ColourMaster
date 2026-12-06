package com.colourmaster.shahid.free.game.engine

import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.GameSnapshot
import com.colourmaster.shahid.free.game.models.GameState
import com.colourmaster.shahid.free.game.models.GameStatus
import com.colourmaster.shahid.free.game.models.LevelConfig
import com.colourmaster.shahid.free.game.models.MoveRecord
import com.colourmaster.shahid.free.game.models.TubeState

sealed class MoveValidation {
    data object Valid : MoveValidation()
    data class Invalid(val reason: InvalidMoveReason) : MoveValidation()
}

enum class InvalidMoveReason(val message: String) {
    GAME_NOT_ACTIVE("Game is not currently active"),
    INVALID_TUBE_INDEX("Invalid tube selected"),
    SAME_TUBE("Cannot move a ball to the same tube"),
    SOURCE_EMPTY("Selected tube is empty"),
    DESTINATION_FULL("Destination tube is already full"),
    COLOR_MISMATCH("Ball colour does not match destination top ball"),
    HIDDEN_BALL("Top ball is hidden")
}

sealed class MoveOutcome {
    data class Success(val newState: GameState, val move: MoveRecord) : MoveOutcome()
    data class Failure(val reason: InvalidMoveReason) : MoveOutcome()
}

object BallSortEngine {

    fun createInitialState(config: LevelConfig): GameState {
        return GameState(
            levelConfig = config,
            tubes = config.initialTubes.map { it.copy(balls = it.balls.toList()) },
            selectedTubeIndex = null,
            movesCount = 0,
            elapsedSeconds = 0,
            status = GameStatus.PLAYING,
            history = emptyList(),
            extraTubeAdded = false,
            usedHintsCount = 0,
            usedBoostersCount = 0,
            score = 0,
            starsEarned = 0,
            lastMove = null,
            hintedMove = null
        )
    }

    fun validateMove(
        tubes: List<TubeState>,
        fromIndex: Int,
        toIndex: Int,
        status: GameStatus = GameStatus.PLAYING
    ): MoveValidation {
        if (status != GameStatus.PLAYING) return MoveValidation.Invalid(InvalidMoveReason.GAME_NOT_ACTIVE)
        if (fromIndex !in tubes.indices || toIndex !in tubes.indices) {
            return MoveValidation.Invalid(InvalidMoveReason.INVALID_TUBE_INDEX)
        }
        if (fromIndex == toIndex) return MoveValidation.Invalid(InvalidMoveReason.SAME_TUBE)

        val source = tubes[fromIndex]
        val dest = tubes[toIndex]

        val topBall = source.topBall ?: return MoveValidation.Invalid(InvalidMoveReason.SOURCE_EMPTY)
        if (topBall.isHidden) return MoveValidation.Invalid(InvalidMoveReason.HIDDEN_BALL)
        if (dest.isFull) return MoveValidation.Invalid(InvalidMoveReason.DESTINATION_FULL)

        val destTop = dest.topBall
        if (destTop != null && (destTop.isHidden || destTop.colorId != topBall.colorId)) {
            return MoveValidation.Invalid(InvalidMoveReason.COLOR_MISMATCH)
        }

        return MoveValidation.Valid
    }

    fun validDestinationsFor(state: GameState, fromIndex: Int): Set<Int> {
        if (state.status != GameStatus.PLAYING) return emptySet()
        return state.tubes.indices
            .filter { toIndex -> validateMove(state.tubes, fromIndex, toIndex, state.status) is MoveValidation.Valid }
            .toSet()
    }

    fun applyMove(state: GameState, fromIndex: Int, toIndex: Int): MoveOutcome {
        val validation = validateMove(state.tubes, fromIndex, toIndex, state.status)
        if (validation is MoveValidation.Invalid) {
            return MoveOutcome.Failure(validation.reason)
        }

        val source = state.tubes[fromIndex]
        val dest = state.tubes[toIndex]
        val movingBall = source.topBall!!

        val snapshot = GameSnapshot(
            tubes = state.tubes.map { it.copy(balls = it.balls.toList()) },
            movesCount = state.movesCount,
            score = state.score
        )

        val newSourceBalls = source.balls.dropLast(1).let { remaining ->
            if (remaining.isNotEmpty() && remaining.last().isHidden) {
                remaining.dropLast(1) + remaining.last().copy(isHidden = false)
            } else {
                remaining
            }
        }
        val wasReveal = source.balls.size >= 2 && source.balls[source.balls.size - 2].isHidden

        val newDestBalls = dest.balls + movingBall.copy(isHidden = false)
        val newTubes = state.tubes.toMutableList().apply {
            this[fromIndex] = source.copy(balls = newSourceBalls)
            this[toIndex] = dest.copy(balls = newDestBalls)
        }

        val newMovesCount = state.movesCount + 1
        val moveRecord = MoveRecord(
            fromTubeIndex = fromIndex,
            toTubeIndex = toIndex,
            movedColorId = movingBall.colorId,
            wasReveal = wasReveal
        )

        val solved = isSolved(newTubes)
        val moveLimit = state.levelConfig.moveLimit
        val outOfMoves = !solved && moveLimit != null && newMovesCount >= moveLimit

        val newStatus = when {
            solved -> GameStatus.WON
            outOfMoves -> GameStatus.FAILED_MOVES
            else -> GameStatus.PLAYING
        }

        val earnedStars = if (solved) {
            calculateStars(newMovesCount, state.levelConfig)
        } else {
            0
        }

        val updatedScore = if (solved) {
            calculateScore(
                levelId = state.levelConfig.levelId,
                moves = newMovesCount,
                elapsedSeconds = state.elapsedSeconds,
                stars = earnedStars,
                hintsUsed = state.usedHintsCount
            )
        } else {
            state.score + 10
        }

        val newState = state.copy(
            tubes = newTubes,
            selectedTubeIndex = null,
            movesCount = newMovesCount,
            status = newStatus,
            history = state.history + snapshot,
            score = updatedScore,
            starsEarned = earnedStars,
            lastMove = moveRecord,
            hintedMove = null
        )
        return MoveOutcome.Success(newState, moveRecord)
    }

    fun isTubeComplete(tubes: List<TubeState>, tubeIndex: Int): Boolean {
        if (tubeIndex !in tubes.indices) return false
        val tube = tubes[tubeIndex]
        if (!tube.isMonochromatic) return false
        val colorId = tube.balls.first().colorId
        val totalOfColor = tubes.sumOf { t -> t.balls.count { it.colorId == colorId } }
        return tube.balls.size == totalOfColor
    }

    fun isSolved(tubes: List<TubeState>): Boolean {
        val nonEmptyIndices = tubes.indices.filter { tubes[it].balls.isNotEmpty() }
        if (nonEmptyIndices.isEmpty()) return false
        return nonEmptyIndices.all { isTubeComplete(tubes, it) }
    }

    fun hasAnyValidMove(tubes: List<TubeState>): Boolean {
        for (i in tubes.indices) {
            for (j in tubes.indices) {
                if (i != j && validateMove(tubes, i, j, GameStatus.PLAYING) is MoveValidation.Valid) {
                    return true
                }
            }
        }
        return false
    }

    fun undo(state: GameState): GameState? {
        if (state.status != GameStatus.PLAYING || state.history.isEmpty()) return null
        val previous = state.history.last()
        return state.copy(
            tubes = previous.tubes.map { it.copy(balls = it.balls.toList()) },
            movesCount = previous.movesCount,
            score = previous.score,
            selectedTubeIndex = null,
            history = state.history.dropLast(1),
            hintedMove = null
        )
    }

    fun restart(state: GameState): GameState {
        return createInitialState(state.levelConfig)
    }

    fun addExtraTube(state: GameState): GameState? {
        if (state.status != GameStatus.PLAYING || state.extraTubeAdded) return null
        val newTube = TubeState(
            id = state.tubes.size,
            capacity = state.levelConfig.tubeCapacity,
            balls = emptyList()
        )
        return state.copy(
            tubes = state.tubes + newTube,
            extraTubeAdded = true,
            usedBoostersCount = state.usedBoostersCount + 1,
            selectedTubeIndex = null,
            hintedMove = null
        )
    }

    fun removeTopBall(state: GameState, targetTubeIndex: Int? = null): GameState? {
        if (state.status != GameStatus.PLAYING) return null
        val chosenIndex = targetTubeIndex?.takeIf {
            it in state.tubes.indices && state.tubes[it].balls.isNotEmpty() && !isTubeComplete(state.tubes, it)
        } ?: state.tubes.indices.firstOrNull {
            state.tubes[it].balls.isNotEmpty() && !isTubeComplete(state.tubes, it)
        } ?: return null

        val snapshot = GameSnapshot(
            tubes = state.tubes.map { it.copy(balls = it.balls.toList()) },
            movesCount = state.movesCount,
            score = state.score
        )

        val targetTube = state.tubes[chosenIndex]
        val updatedBalls = targetTube.balls.dropLast(1).let { remaining ->
            if (remaining.isNotEmpty() && remaining.last().isHidden) {
                remaining.dropLast(1) + remaining.last().copy(isHidden = false)
            } else {
                remaining
            }
        }
        val newTubes = state.tubes.toMutableList().apply {
            this[chosenIndex] = targetTube.copy(balls = updatedBalls)
        }
        val solved = isSolved(newTubes)
        val stars = if (solved) calculateStars(state.movesCount, state.levelConfig) else 0
        return state.copy(
            tubes = newTubes,
            selectedTubeIndex = null,
            history = state.history + snapshot,
            usedBoostersCount = state.usedBoostersCount + 1,
            status = if (solved) GameStatus.WON else GameStatus.PLAYING,
            starsEarned = stars,
            hintedMove = null
        )
    }

    fun revealHiddenBalls(state: GameState, maxToReveal: Int = 2): GameState? {
        if (state.status != GameStatus.PLAYING) return null
        var revealed = 0
        val newTubes = state.tubes.map { tube ->
            if (revealed >= maxToReveal) {
                tube
            } else {
                val mutable = tube.balls.toMutableList()
                for (i in mutable.indices.reversed()) {
                    if (mutable[i].isHidden && revealed < maxToReveal) {
                        mutable[i] = mutable[i].copy(isHidden = false)
                        revealed++
                    }
                }
                tube.copy(balls = mutable)
            }
        }
        if (revealed == 0) return null
        return state.copy(
            tubes = newTubes,
            usedBoostersCount = state.usedBoostersCount + 1,
            hintedMove = null
        )
    }

    fun tickTimer(state: GameState): GameState {
        if (state.status != GameStatus.PLAYING) return state
        val nextElapsed = state.elapsedSeconds + 1
        val timeLimit = state.levelConfig.timeLimitSeconds
        val expired = timeLimit != null && nextElapsed >= timeLimit
        return state.copy(
            elapsedSeconds = nextElapsed,
            status = if (expired) GameStatus.FAILED_TIME else GameStatus.PLAYING
        )
    }

    fun calculateStars(moves: Int, config: LevelConfig): Int {
        return when {
            moves <= config.starThresholds.threeStarMaxMoves -> 3
            moves <= config.starThresholds.twoStarMaxMoves -> 2
            else -> 1
        }
    }

    fun calculateScore(
        levelId: Int,
        moves: Int,
        elapsedSeconds: Int,
        stars: Int,
        hintsUsed: Int
    ): Int {
        val base = 500 + levelId * 15
        val starBonus = stars * 250
        val efficiencyBonus = (600 - moves * 8).coerceAtLeast(50)
        val timeBonus = (300 - elapsedSeconds * 2).coerceAtLeast(0)
        val hintPenalty = hintsUsed * 50
        return (base + starBonus + efficiencyBonus + timeBonus - hintPenalty).coerceAtLeast(100)
    }
}
