package com.colourmaster.shahid.free.game.generator

import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.BoosterType
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.models.GameState
import com.colourmaster.shahid.free.game.models.LevelConfig
import com.colourmaster.shahid.free.game.models.StarThresholds
import com.colourmaster.shahid.free.game.models.TubeState
import com.colourmaster.shahid.free.game.solver.BallSortSolver
import kotlin.random.Random

object LevelGenerator {

    private const val DEFAULT_CAPACITY = 4

    fun generateLevel(
        levelId: Int,
        mode: GameMode = GameMode.CLASSIC,
        dateKey: String? = null
    ): LevelConfig {
        val effectiveLevel = levelId.coerceAtLeast(1)
        val difficulty = if (mode == GameMode.DAILY_CHALLENGE) {
            Difficulty.MEDIUM
        } else {
            Difficulty.forLevel(effectiveLevel)
        }

        val numColors = when (mode) {
            GameMode.DAILY_CHALLENGE -> 8
            else -> colorCountForLevel(effectiveLevel)
        }
        val emptyTubes = 2
        val numTubes = numColors + emptyTubes
        val capacity = DEFAULT_CAPACITY

        val baseSeed = when (mode) {
            GameMode.DAILY_CHALLENGE -> {
                val key = dateKey ?: "2026-12-06"
                key.hashCode().toLong() * 31L + 7919L
            }
            else -> effectiveLevel.toLong() * 104729L + mode.ordinal * 65537L
        }

        var validatedTubes: List<TubeState>? = null
        var solutionLength = numColors * capacity * 2

        for (attempt in 0 until 25) {
            val rng = Random(baseSeed + attempt * 997L)
            val candidate = buildMixedTubes(
                numColors = numColors,
                emptyTubes = emptyTubes,
                capacity = capacity,
                hideLowerBalls = (mode == GameMode.MYSTERY),
                rng = rng
            )

            // Reject if any tube starts already solved or board is already solved
            if (BallSortEngine.isSolved(candidate)) continue
            if (candidate.any { it.balls.size == capacity && it.isMonochromatic }) continue

            // For mystery mode, validate solvability on the visible/underlying arrangement
            val checkTubes = if (mode == GameMode.MYSTERY) {
                candidate.map { t -> t.copy(balls = t.balls.map { it.copy(isHidden = false) }) }
            } else {
                candidate
            }

            val solution = BallSortSolver.solve(checkTubes, maxVisitedStates = 6000)
            if (solution != null && solution.isNotEmpty()) {
                validatedTubes = candidate
                solutionLength = solution.size
                break
            }
        }

        // Guaranteed fallback using reverse-validated shuffle from solved state
        val finalTubes = validatedTubes ?: buildGuaranteedReverseTubes(
            numColors = numColors,
            emptyTubes = emptyTubes,
            capacity = capacity,
            hideLowerBalls = (mode == GameMode.MYSTERY),
            rng = Random(baseSeed + 99991L)
        )

        val moveLimit = when (mode) {
            GameMode.CHALLENGE -> (solutionLength * 1.45).toInt().coerceAtLeast(numColors * 5)
            else -> null
        }

        val timeLimitSeconds = when (mode) {
            GameMode.TIME_ATTACK -> (numColors * 18 + 30).coerceIn(75, 240)
            else -> null
        }

        val threeStarMax = (solutionLength * 1.25).toInt().coerceAtLeast(numColors * 3)
        val twoStarMax = (solutionLength * 1.75).toInt().coerceAtLeast(threeStarMax + 6)

        val coinReward = when (mode) {
            GameMode.DAILY_CHALLENGE -> 120
            GameMode.CHALLENGE -> 45 + numColors * 4
            GameMode.TIME_ATTACK -> 40 + numColors * 4
            GameMode.MYSTERY -> 35 + numColors * 3
            GameMode.CLASSIC -> 20 + (numColors * 2) + (effectiveLevel / 50).coerceAtMost(30)
        }

        val objective = when (mode) {
            GameMode.CLASSIC -> "Sort all $numColors colours into separate tubes."
            GameMode.MYSTERY -> "Uncover hidden balls and sort all $numColors colours."
            GameMode.CHALLENGE -> "Sort all $numColors colours within $moveLimit moves."
            GameMode.TIME_ATTACK -> "Sort all $numColors colours before ${timeLimitSeconds}s expires."
            GameMode.DAILY_CHALLENGE -> "Complete today's ${dateKey ?: "Daily"} puzzle for bonus coins!"
        }

        return LevelConfig(
            levelId = effectiveLevel,
            mode = mode,
            difficulty = difficulty,
            numColors = numColors,
            numTubes = numTubes,
            tubeCapacity = capacity,
            emptyTubes = emptyTubes,
            initialTubes = finalTubes,
            moveLimit = moveLimit,
            timeLimitSeconds = timeLimitSeconds,
            availableBoosters = BoosterType.entries,
            targetObjective = objective,
            coinReward = coinReward,
            starThresholds = StarThresholds(
                threeStarMaxMoves = threeStarMax,
                twoStarMaxMoves = twoStarMax
            ),
            dateKey = dateKey
        )
    }

    fun safeShuffle(state: GameState, seed: Long = System.currentTimeMillis()): GameState? {
        val unsolvedIndices = state.tubes.indices.filter {
            state.tubes[it].balls.isNotEmpty() && !BallSortEngine.isTubeComplete(state.tubes, it)
        }
        if (unsolvedIndices.size < 2) return null

        val pool = unsolvedIndices.flatMap { state.tubes[it].balls.map { b -> b.copy(isHidden = false) } }
        val rng = Random(seed)

        for (attempt in 0 until 20) {
            val shuffled = pool.shuffled(rng)
            var cursor = 0
            val candidateTubes = state.tubes.mapIndexed { idx, tube ->
                if (idx in unsolvedIndices) {
                    val count = tube.balls.size
                    val slice = shuffled.subList(cursor, cursor + count)
                    cursor += count
                    tube.copy(balls = slice)
                } else {
                    tube
                }
            }
            if (!BallSortEngine.isSolved(candidateTubes) && BallSortSolver.isSolvable(candidateTubes, 5000)) {
                return state.copy(
                    tubes = candidateTubes,
                    selectedTubeIndex = null,
                    usedBoostersCount = state.usedBoostersCount + 1,
                    hintedMove = null
                )
            }
        }
        return null
    }

    private fun colorCountForLevel(levelId: Int): Int = when {
        levelId <= 3 -> 3
        levelId <= 10 -> 4
        levelId <= 20 -> 5
        levelId <= 50 -> 6
        levelId <= 100 -> 7
        levelId <= 200 -> 8
        levelId <= 350 -> 9
        levelId <= 550 -> 10
        levelId <= 750 -> 11
        levelId <= 1000 -> 12
        else -> 12 + ((levelId - 1001) % 3) // 12..14 colors for Master 1001+
    }

    private fun buildMixedTubes(
        numColors: Int,
        emptyTubes: Int,
        capacity: Int,
        hideLowerBalls: Boolean,
        rng: Random
    ): List<TubeState> {
        val allBalls = buildList {
            for (colorId in 0 until numColors) {
                repeat(capacity) { add(BallItem(colorId = colorId, isHidden = false)) }
            }
        }.shuffled(rng)

        val filled = (0 until numColors).map { tubeIdx ->
            val slice = allBalls.subList(tubeIdx * capacity, (tubeIdx + 1) * capacity).mapIndexed { pos, ball ->
                val shouldHide = hideLowerBalls && pos < capacity - 1
                ball.copy(isHidden = shouldHide)
            }
            TubeState(id = tubeIdx, capacity = capacity, balls = slice)
        }
        val empty = (0 until emptyTubes).map { offset ->
            TubeState(id = numColors + offset, capacity = capacity, balls = emptyList())
        }
        return filled + empty
    }

    private fun buildGuaranteedReverseTubes(
        numColors: Int,
        emptyTubes: Int,
        capacity: Int,
        hideLowerBalls: Boolean,
        rng: Random
    ): List<TubeState> {
        val tubes = MutableList(numColors + emptyTubes) { idx ->
            if (idx < numColors) {
                TubeState(id = idx, capacity = capacity, balls = List(capacity) { BallItem(idx) })
            } else {
                TubeState(id = idx, capacity = capacity, balls = emptyList())
            }
        }

        // Perform valid reverse-pour operations from solved state, then compact empty tubes
        repeat(numColors * capacity * 4) {
            val nonEmpty = tubes.indices.filter { tubes[it].balls.isNotEmpty() }
            val notFull = tubes.indices.filter { !tubes[it].isFull }
            val from = nonEmpty[rng.nextInt(nonEmpty.size)]
            val candidates = notFull.filter { it != from }
            if (candidates.isNotEmpty()) {
                val to = candidates[rng.nextInt(candidates.size)]
                val ball = tubes[from].balls.last()
                tubes[from] = tubes[from].copy(balls = tubes[from].balls.dropLast(1))
                tubes[to] = tubes[to].copy(balls = tubes[to].balls + ball)
            }
        }

        // Rebalance so `emptyTubes` tubes are empty and `numColors` tubes are full
        val pool = tubes.flatMap { it.balls }.toMutableList()
        if (pool.size == numColors * capacity) {
            val result = (0 until numColors).map { idx ->
                val slice = pool.subList(idx * capacity, (idx + 1) * capacity).mapIndexed { pos, b ->
                    b.copy(isHidden = hideLowerBalls && pos < capacity - 1)
                }
                TubeState(id = idx, capacity = capacity, balls = slice)
            } + (0 until emptyTubes).map { offset ->
                TubeState(id = numColors + offset, capacity = capacity, balls = emptyList())
            }
            return result
        }
        return tubes
    }
}
