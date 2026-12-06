package com.colourmaster.shahid.free.game.engine

import com.colourmaster.shahid.free.game.models.GameMode

/**
 * Single source of truth for sequential level locking & unlocking rules.
 */
object ProgressionManager {

    const val MAX_LEVEL_ID = 1200

    /**
     * Level 1 is always unlocked. Level N+1 unlocks only when Level N is genuinely completed.
     * Any gap in completedIds stops sequential unlocking at the first missing level.
     */
    fun computeHighestUnlocked(completedLevelIds: Set<Int>, maxLevel: Int = MAX_LEVEL_ID): Int {
        var highest = 1
        while (highest < maxLevel && completedLevelIds.contains(highest)) {
            highest++
        }
        return highest.coerceIn(1, maxLevel)
    }

    fun isLevelUnlocked(
        mode: GameMode,
        levelId: Int,
        completedLevelIds: Set<Int>
    ): Boolean {
        if (levelId < 1) return false
        if (mode == GameMode.DAILY_CHALLENGE) return true
        if (levelId > MAX_LEVEL_ID) return false
        val highestUnlocked = computeHighestUnlocked(completedLevelIds)
        return levelId <= highestUnlocked
    }

    fun unlockRequirementMessage(levelId: Int): String {
        return if (levelId <= 1) "Available now"
        else "Complete Level ${levelId - 1} to unlock"
    }

    fun nextLevelIdIfAvailable(
        mode: GameMode,
        currentLevelId: Int,
        completedLevelIds: Set<Int>
    ): Int? {
        if (mode == GameMode.DAILY_CHALLENGE) return null
        val nextId = currentLevelId + 1
        if (nextId > MAX_LEVEL_ID) return null
        return if (isLevelUnlocked(mode, nextId, completedLevelIds)) nextId else null
    }
}
