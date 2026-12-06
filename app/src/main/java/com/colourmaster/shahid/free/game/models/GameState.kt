package com.colourmaster.shahid.free.game.models

import kotlinx.serialization.Serializable

@Serializable
data class StarThresholds(
    val threeStarMaxMoves: Int,
    val twoStarMaxMoves: Int
)

@Serializable
data class LevelConfig(
    val levelId: Int,
    val mode: GameMode,
    val difficulty: Difficulty,
    val numColors: Int,
    val numTubes: Int,
    val tubeCapacity: Int = 4,
    val emptyTubes: Int = 2,
    val initialTubes: List<TubeState>,
    val moveLimit: Int? = null,
    val timeLimitSeconds: Int? = null,
    val availableBoosters: List<BoosterType> = BoosterType.entries,
    val targetObjective: String,
    val coinReward: Int,
    val starThresholds: StarThresholds,
    val dateKey: String? = null
)

@Serializable
data class MoveRecord(
    val fromTubeIndex: Int,
    val toTubeIndex: Int,
    val movedColorId: Int,
    val wasReveal: Boolean = false
)

@Serializable
data class GameSnapshot(
    val tubes: List<TubeState>,
    val movesCount: Int,
    val score: Int
)

@Serializable
enum class GameStatus {
    PLAYING,
    PAUSED,
    WON,
    FAILED_MOVES,
    FAILED_TIME
}

@Serializable
data class GameState(
    val levelConfig: LevelConfig,
    val tubes: List<TubeState>,
    val selectedTubeIndex: Int? = null,
    val movesCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val status: GameStatus = GameStatus.PLAYING,
    val history: List<GameSnapshot> = emptyList(),
    val extraTubeAdded: Boolean = false,
    val usedHintsCount: Int = 0,
    val usedBoostersCount: Int = 0,
    val score: Int = 0,
    val starsEarned: Int = 0,
    val lastMove: MoveRecord? = null,
    val hintedMove: MoveRecord? = null
) {
    val remainingMoves: Int?
        get() = levelConfig.moveLimit?.let { (it - movesCount).coerceAtLeast(0) }

    val remainingSeconds: Int?
        get() = levelConfig.timeLimitSeconds?.let { (it - elapsedSeconds).coerceAtLeast(0) }

    val canUndo: Boolean
        get() = history.isNotEmpty() && status == GameStatus.PLAYING
}
