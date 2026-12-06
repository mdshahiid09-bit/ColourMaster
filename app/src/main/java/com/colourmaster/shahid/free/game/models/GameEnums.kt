package com.colourmaster.shahid.free.game.models

import kotlinx.serialization.Serializable

@Serializable
enum class GameMode(
    val title: String,
    val subtitle: String,
    val description: String
) {
    CLASSIC(
        title = "Classic",
        subtitle = "Pure Ball Sort",
        description = "Sort all colours at your own pace with 1000+ handcrafted & validated levels."
    ),
    MYSTERY(
        title = "Mystery",
        subtitle = "Hidden Layers",
        description = "Lower balls start hidden and reveal only when the ball above them is moved."
    ),
    CHALLENGE(
        title = "Challenge",
        subtitle = "Move Limit",
        description = "Solve tricky arrangements within a strict maximum move budget."
    ),
    TIME_ATTACK(
        title = "Time Attack",
        subtitle = "Beat the Clock",
        description = "Race against the countdown timer to sort every tube before time runs out."
    ),
    DAILY_CHALLENGE(
        title = "Daily Challenge",
        subtitle = "Today's Puzzle",
        description = "A deterministic date-seeded puzzle with bonus coin rewards and streak progress."
    )
}

@Serializable
enum class Difficulty(
    val displayName: String,
    val minLevel: Int,
    val maxLevel: Int
) {
    BEGINNER("Beginner", 1, 20),
    EASY("Easy", 21, 100),
    NORMAL("Normal", 101, 300),
    MEDIUM("Medium", 301, 500),
    HARD("Hard", 501, 750),
    EXPERT("Expert", 751, 1000),
    MASTER("Master", 1001, Int.MAX_VALUE);

    companion object {
        fun forLevel(levelId: Int): Difficulty = when {
            levelId <= 20 -> BEGINNER
            levelId <= 100 -> EASY
            levelId <= 300 -> NORMAL
            levelId <= 500 -> MEDIUM
            levelId <= 750 -> HARD
            levelId <= 1000 -> EXPERT
            else -> MASTER
        }
    }
}

@Serializable
enum class BoosterType(
    val title: String,
    val shortLabel: String,
    val description: String,
    val coinCost: Int
) {
    HINT(
        title = "Smart Hint",
        shortLabel = "Hint",
        description = "Calculates a verified helpful next move using the puzzle solver.",
        coinCost = 30
    ),
    UNDO(
        title = "Undo Move",
        shortLabel = "Undo",
        description = "Reverts your last move and restores the exact previous board state.",
        coinCost = 15
    ),
    EXTRA_TUBE(
        title = "Extra Tube",
        shortLabel = "Tube+",
        description = "Adds an extra empty tube to the board (max 1 per level).",
        coinCost = 60
    ),
    SHUFFLE(
        title = "Safe Shuffle",
        shortLabel = "Shuffle",
        description = "Rearranges unsolved balls into a verified solvable configuration.",
        coinCost = 50
    ),
    REMOVE_BALL(
        title = "Remove Ball",
        shortLabel = "Remove",
        description = "Removes the top ball from the selected tube (or highest non-empty tube).",
        coinCost = 75
    ),
    REVEAL_BALL(
        title = "Reveal Mystery",
        shortLabel = "Reveal",
        description = "Reveals hidden mystery balls on the board.",
        coinCost = 40
    ),
    AUTO_SORT(
        title = "Auto Sort Step",
        shortLabel = "Auto",
        description = "Executes a verified solver-guided move sequence step safely.",
        coinCost = 90
    )
}
