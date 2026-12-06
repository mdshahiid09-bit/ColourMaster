package com.colourmaster.shahid.free.game.solver

import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.engine.MoveValidation
import com.colourmaster.shahid.free.game.models.GameState
import com.colourmaster.shahid.free.game.models.GameStatus
import com.colourmaster.shahid.free.game.models.MoveRecord
import com.colourmaster.shahid.free.game.models.TubeState
import java.util.PriorityQueue

object BallSortSolver {

    private data class SearchNode(
        val tubes: List<TubeState>,
        val moves: List<Pair<Int, Int>>,
        val priority: Int
    ) : Comparable<SearchNode> {
        override fun compareTo(other: SearchNode): Int = priority.compareTo(other.priority)
    }

    fun isSolvable(tubes: List<TubeState>, maxVisitedStates: Int = 8000): Boolean {
        return solve(tubes, maxVisitedStates) != null
    }

    fun solve(tubes: List<TubeState>, maxVisitedStates: Int = 12000): List<Pair<Int, Int>>? {
        if (BallSortEngine.isSolved(tubes)) return emptyList()

        val visited = HashSet<String>(maxVisitedStates.coerceAtMost(16384))
        val queue = PriorityQueue<SearchNode>()
        val startKey = canonicalKey(tubes)
        visited.add(startKey)
        queue.add(SearchNode(tubes, emptyList(), heuristic(tubes)))

        var explored = 0
        while (queue.isNotEmpty() && explored < maxVisitedStates) {
            val current = queue.poll() ?: break
            explored++

            if (BallSortEngine.isSolved(current.tubes)) {
                return current.moves
            }

            val candidates = generateSmartMoves(current.tubes)
            for ((from, to) in candidates) {
                val nextTubes = applyRawMove(current.tubes, from, to)
                val key = canonicalKey(nextTubes)
                if (visited.add(key)) {
                    val nextMoves = current.moves + (from to to)
                    val score = nextMoves.size + heuristic(nextTubes)
                    queue.add(SearchNode(nextTubes, nextMoves, score))
                }
            }
        }
        return null
    }

    fun findHint(state: GameState): MoveRecord? {
        if (state.status != GameStatus.PLAYING) return null
        val solution = solve(state.tubes, maxVisitedStates = 10000)
        val firstMove = solution?.firstOrNull()
            ?: generateSmartMoves(state.tubes).firstOrNull()
            ?: findAnyLegalMove(state.tubes)
            ?: return null

        val movingBall = state.tubes[firstMove.first].topBall ?: return null
        return MoveRecord(
            fromTubeIndex = firstMove.first,
            toTubeIndex = firstMove.second,
            movedColorId = movingBall.colorId
        )
    }

    private fun findAnyLegalMove(tubes: List<TubeState>): Pair<Int, Int>? {
        for (i in tubes.indices) {
            for (j in tubes.indices) {
                if (i != j && BallSortEngine.validateMove(tubes, i, j, GameStatus.PLAYING) is MoveValidation.Valid) {
                    return i to j
                }
            }
        }
        return null
    }

    private fun generateSmartMoves(tubes: List<TubeState>): List<Pair<Int, Int>> {
        val result = mutableListOf<Pair<Pair<Int, Int>, Int>>()
        var usedEmptyDestination = false

        for (from in tubes.indices) {
            val source = tubes[from]
            val top = source.topBall ?: continue
            if (top.isHidden) continue
            if (BallSortEngine.isTubeComplete(tubes, from)) continue

            val sourceMono = source.isMonochromatic
            for (to in tubes.indices) {
                if (from == to) continue
                if (BallSortEngine.validateMove(tubes, from, to, GameStatus.PLAYING) !is MoveValidation.Valid) {
                    continue
                }
                val dest = tubes[to]
                // Avoid uselessly moving a monochromatic tube into an empty tube
                if (dest.isEmpty) {
                    if (sourceMono || usedEmptyDestination) continue
                    usedEmptyDestination = true
                }

                val moveScore = when {
                    !dest.isEmpty && dest.isMonochromatic -> 0 // Best: stack onto monochromatic tube
                    !dest.isEmpty -> 1
                    else -> 2
                }
                result.add((from to to) to moveScore)
            }
        }
        return result.sortedBy { it.second }.map { it.first }
    }

    private fun applyRawMove(tubes: List<TubeState>, from: Int, to: Int): List<TubeState> {
        val source = tubes[from]
        val dest = tubes[to]
        val ball = source.topBall!!
        val nextSource = source.balls.dropLast(1).let { rem ->
            if (rem.isNotEmpty() && rem.last().isHidden) {
                rem.dropLast(1) + rem.last().copy(isHidden = false)
            } else rem
        }
        return tubes.toMutableList().apply {
            this[from] = source.copy(balls = nextSource)
            this[to] = dest.copy(balls = dest.balls + ball.copy(isHidden = false))
        }
    }

    private fun heuristic(tubes: List<TubeState>): Int {
        var penalty = 0
        for (tube in tubes) {
            if (tube.balls.isEmpty()) continue
            var transitions = 0
            for (i in 1 until tube.balls.size) {
                if (tube.balls[i].colorId != tube.balls[i - 1].colorId || tube.balls[i].isHidden) {
                    transitions++
                }
            }
            penalty += transitions * 2
            if (!tube.isMonochromatic) penalty += 1
        }
        return penalty
    }

    private fun canonicalKey(tubes: List<TubeState>): String {
        return tubes.map { tube ->
            tube.balls.joinToString(",") { b ->
                if (b.isHidden) "?${b.colorId}" else "${b.colorId}"
            }
        }.sorted().joinToString("|")
    }
}
