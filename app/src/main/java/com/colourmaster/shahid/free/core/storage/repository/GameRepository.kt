package com.colourmaster.shahid.free.core.storage.repository

import androidx.room.withTransaction
import com.colourmaster.shahid.free.core.common.DateUtils
import com.colourmaster.shahid.free.core.storage.db.AchievementEntity
import com.colourmaster.shahid.free.core.storage.db.ActiveGameEntity
import com.colourmaster.shahid.free.core.storage.db.BoosterInventoryEntity
import com.colourmaster.shahid.free.core.storage.db.CoinTransactionEntity
import com.colourmaster.shahid.free.core.storage.db.ColourMasterDatabase
import com.colourmaster.shahid.free.core.storage.db.DailyChallengeEntity
import com.colourmaster.shahid.free.core.storage.db.GameHistoryEntity
import com.colourmaster.shahid.free.core.storage.db.LevelProgressEntity
import com.colourmaster.shahid.free.core.storage.db.PlayerStatsEntity
import com.colourmaster.shahid.free.core.storage.db.UnlockedItemEntity
import com.colourmaster.shahid.free.game.models.BoosterType
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.engine.ProgressionManager
import com.colourmaster.shahid.free.game.models.GameState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class GameRepository(private val db: ColourMasterDatabase) {

    private val json = Json { ignoreUnknownKeys = true }

    fun observeStats(): Flow<PlayerStatsEntity> =
        db.playerStatsDao().observeStats().map { it ?: PlayerStatsEntity() }

    fun observeLevelProgress(mode: GameMode): Flow<Map<Int, LevelProgressEntity>> =
        db.levelProgressDao().observeByMode(mode.name).map { list ->
            list.associateBy { it.levelId }
        }

    fun observeHighestUnlocked(mode: GameMode): Flow<Int> =
        observeLevelProgress(mode).map { map ->
            ProgressionManager.computeHighestUnlocked(map.keys)
        }

    suspend fun isLevelUnlocked(mode: GameMode, levelId: Int): Boolean {
        val completedIds = db.levelProgressDao().getCompletedLevelIds(mode.name).toSet()
        return ProgressionManager.isLevelUnlocked(mode, levelId, completedIds)
    }

    fun observeAllProgress(): Flow<List<LevelProgressEntity>> =
        db.levelProgressDao().observeAll()

    fun observeActiveGame(): Flow<GameState?> =
        db.activeGameDao().observeActiveGame().map { entity ->
            entity?.let { runCatching { json.decodeFromString<GameState>(it.gameStateJson) }.getOrNull() }
        }

    fun observeAchievements(): Flow<List<AchievementEntity>> =
        db.achievementDao().observeAll()

    fun observeHistory(): Flow<List<GameHistoryEntity>> =
        db.gameHistoryDao().observeRecent()

    fun observeDailyChallenges(): Flow<List<DailyChallengeEntity>> =
        db.dailyChallengeDao().observeAll()

    suspend fun ensureSeeded() {
        db.withTransaction {
            if (db.playerStatsDao().getStats() == null) {
                db.playerStatsDao().upsertStats(PlayerStatsEntity(coins = 250, totalCoinsEarned = 250, highestUnlockedLevel = 1))
                db.coinTransactionDao().insert(
                    CoinTransactionEntity(
                        amount = 250,
                        reason = "Welcome Bonus",
                        category = "BONUS",
                        balanceAfter = 250,
                        timestampMillis = System.currentTimeMillis()
                    )
                )
            } else {
                val existing = db.playerStatsDao().getStats()!!
                val classicCompleted = db.levelProgressDao().getCompletedLevelIds(GameMode.CLASSIC.name).toSet()
                val legitimateHighest = ProgressionManager.computeHighestUnlocked(classicCompleted)
                if (existing.highestUnlockedLevel != legitimateHighest) {
                    db.playerStatsDao().upsertStats(existing.copy(highestUnlockedLevel = legitimateHighest))
                }
            }

            val starterBoosters = mapOf(
                BoosterType.HINT to 3,
                BoosterType.UNDO to 5,
                BoosterType.EXTRA_TUBE to 2,
                BoosterType.SHUFFLE to 2,
                BoosterType.REMOVE_BALL to 1,
                BoosterType.REVEAL_BALL to 2,
                BoosterType.AUTO_SORT to 1
            )
            for ((type, qty) in starterBoosters) {
                if (db.boosterDao().getBooster(type.name) == null) {
                    db.boosterDao().upsert(BoosterInventoryEntity(type.name, qty))
                }
            }

            val starterUnlocked = listOf(
                "theme:classic",
                "theme:candy",
                "ball:GLOSSY",
                "ball:MATTE",
                "tube:CLASSIC_GLASS"
            )
            val now = System.currentTimeMillis()
            for (key in starterUnlocked) {
                db.unlockedItemDao().insert(UnlockedItemEntity(key, now))
            }

            if (db.achievementDao().getAll().isEmpty()) {
                db.achievementDao().upsertAll(defaultAchievements())
            }
        }
    }

    suspend fun saveActiveGame(state: GameState) {
        val serialized = json.encodeToString(state)
        db.activeGameDao().saveActiveGame(
            ActiveGameEntity(
                id = 1,
                gameStateJson = serialized,
                levelId = state.levelConfig.levelId,
                mode = state.levelConfig.mode.name,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun getActiveGame(): GameState? {
        val entity = db.activeGameDao().getActiveGame() ?: return null
        return runCatching { json.decodeFromString<GameState>(entity.gameStateJson) }.getOrNull()
    }

    suspend fun clearActiveGame() {
        db.activeGameDao().clearActiveGame()
    }

    suspend fun recordBoosterUsage(type: BoosterType) {
        db.withTransaction {
            val stats = db.playerStatsDao().getStats() ?: PlayerStatsEntity()
            val updated = stats.copy(
                boostersUsedTotal = stats.boostersUsedTotal + 1,
                hintsUsedTotal = stats.hintsUsedTotal + if (type == BoosterType.HINT) 1 else 0,
                undoUsedTotal = stats.undoUsedTotal + if (type == BoosterType.UNDO) 1 else 0
            )
            db.playerStatsDao().upsertStats(updated)
        }
    }

    suspend fun recordLevelWin(state: GameState): Int {
        if (!BallSortEngine.isSolved(state.tubes)) return 0
        val now = System.currentTimeMillis()
        val today = DateUtils.todayKey(now)
        val yesterday = DateUtils.yesterdayKey(now)
        val cfg = state.levelConfig
        var coinsEarned = 0

        db.withTransaction {
            db.activeGameDao().clearActiveGame()

            val stats = db.playerStatsDao().getStats() ?: PlayerStatsEntity()
            val prevProgress = db.levelProgressDao().getProgress(cfg.mode.name, cfg.levelId)
            val isFirstCompletion = prevProgress == null
            coinsEarned = if (isFirstCompletion) cfg.coinReward else 0

            val newBestStars = maxOf(prevProgress?.stars ?: 0, state.starsEarned)
            val starDelta = (newBestStars - (prevProgress?.stars ?: 0)).coerceAtLeast(0)

            db.levelProgressDao().upsertProgress(
                LevelProgressEntity(
                    mode = cfg.mode.name,
                    levelId = cfg.levelId,
                    stars = newBestStars,
                    bestMoves = prevProgress?.bestMoves?.let { minOf(it, state.movesCount) } ?: state.movesCount,
                    bestTimeSeconds = prevProgress?.bestTimeSeconds?.let { minOf(it, state.elapsedSeconds) } ?: state.elapsedSeconds,
                    bestScore = maxOf(prevProgress?.bestScore ?: 0, state.score),
                    completedAtMillis = now
                )
            )

            if (cfg.mode == GameMode.DAILY_CHALLENGE && cfg.dateKey != null) {
                db.dailyChallengeDao().upsert(
                    DailyChallengeEntity(
                        dateKey = cfg.dateKey,
                        completed = true,
                        moves = state.movesCount,
                        durationSeconds = state.elapsedSeconds,
                        stars = state.starsEarned,
                        score = state.score,
                        completedAtMillis = now
                    )
                )
            }

            val updatedStreak = when (stats.lastPlayedDateKey) {
                today -> stats.dailyStreak.coerceAtLeast(1)
                yesterday -> stats.dailyStreak + 1
                else -> 1
            }

            val newCoins = stats.coins + coinsEarned
            val newBestTime = if (stats.bestCompletionSeconds == 0) {
                state.elapsedSeconds.coerceAtLeast(1)
            } else {
                minOf(stats.bestCompletionSeconds, state.elapsedSeconds.coerceAtLeast(1))
            }

            val classicCompleted = db.levelProgressDao().getCompletedLevelIds(GameMode.CLASSIC.name).toSet()
            val nextHighest = ProgressionManager.computeHighestUnlocked(classicCompleted)

            val isPerfect = state.starsEarned == 3 && state.usedHintsCount == 0 && state.usedBoostersCount == 0
            val updatedStats = stats.copy(
                coins = newCoins,
                totalCoinsEarned = stats.totalCoinsEarned + coinsEarned,
                totalGamesPlayed = stats.totalGamesPlayed + 1,
                totalLevelsCompleted = stats.totalLevelsCompleted + 1,
                totalMoves = stats.totalMoves + state.movesCount,
                totalPlaytimeSeconds = stats.totalPlaytimeSeconds + state.elapsedSeconds,
                bestCompletionSeconds = newBestTime,
                totalStars = stats.totalStars + starDelta,
                dailyStreak = updatedStreak,
                longestStreak = maxOf(stats.longestStreak, updatedStreak),
                lastPlayedDateKey = today,
                highestUnlockedLevel = nextHighest,
                perfectCompletions = stats.perfectCompletions + (if (isPerfect) 1 else 0),
                consecutiveWins = stats.consecutiveWins + 1
            )
            db.playerStatsDao().upsertStats(updatedStats)

            if (coinsEarned > 0) {
                db.coinTransactionDao().insert(
                    CoinTransactionEntity(
                        amount = coinsEarned,
                        reason = "${cfg.mode.title} Level ${cfg.levelId} Cleared",
                        category = "LEVEL_WIN",
                        balanceAfter = newCoins,
                        timestampMillis = now
                    )
                )
            }

            db.gameHistoryDao().insert(
                GameHistoryEntity(
                    levelId = cfg.levelId,
                    mode = cfg.mode.name,
                    won = true,
                    moves = state.movesCount,
                    durationSeconds = state.elapsedSeconds,
                    stars = state.starsEarned,
                    score = state.score,
                    playedAtMillis = now
                )
            )

            evaluateAchievements(updatedStats, state, now)
        }
        return coinsEarned
    }

    suspend fun recordLevelFailure(state: GameState) {
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.activeGameDao().clearActiveGame()
            val stats = db.playerStatsDao().getStats() ?: PlayerStatsEntity()
            db.playerStatsDao().upsertStats(
                stats.copy(
                    totalGamesPlayed = stats.totalGamesPlayed + 1,
                    totalMoves = stats.totalMoves + state.movesCount,
                    totalPlaytimeSeconds = stats.totalPlaytimeSeconds + state.elapsedSeconds,
                    consecutiveWins = 0
                )
            )
            db.gameHistoryDao().insert(
                GameHistoryEntity(
                    levelId = state.levelConfig.levelId,
                    mode = state.levelConfig.mode.name,
                    won = false,
                    moves = state.movesCount,
                    durationSeconds = state.elapsedSeconds,
                    stars = 0,
                    score = state.score,
                    playedAtMillis = now
                )
            )
        }
    }

    suspend fun resetGameProgress() {
        db.withTransaction {
            db.activeGameDao().clearActiveGame()
            db.levelProgressDao().clearAll()
            db.gameHistoryDao().clearAll()
            db.dailyChallengeDao().clearAll()
            db.coinTransactionDao().clearAll()
            db.rewardClaimDao().clearAll()
            db.achievementDao().clearAll()
            db.boosterDao().clearAll()
            db.unlockedItemDao().clearAll()
            db.playerStatsDao().upsertStats(PlayerStatsEntity(coins = 250, totalCoinsEarned = 250, highestUnlockedLevel = 1))
        }
        ensureSeeded()
    }

    private suspend fun evaluateAchievements(
        stats: PlayerStatsEntity,
        lastWin: GameState,
        now: Long
    ) {
        val list = db.achievementDao().getAll()
        val updated = list.map { ach ->
            val progress = when (ach.achievementId) {
                "first_victory" -> stats.totalLevelsCompleted
                "ten_levels" -> stats.totalLevelsCompleted
                "fifty_levels" -> stats.totalLevelsCompleted
                "hundred_levels" -> stats.totalLevelsCompleted
                "perfect_sort" -> stats.perfectCompletions
                "daily_streak_7" -> stats.dailyStreak
                "master_solver" -> stats.totalStars
                "consecutive_5" -> stats.consecutiveWins
                "no_hint_challenge" -> if (lastWin.usedHintsCount == 0 && lastWin.levelConfig.levelId >= 10) {
                    ach.currentProgress + 1
                } else ach.currentProgress
                "speed_solver" -> if (lastWin.elapsedSeconds in 1..25) {
                    ach.currentProgress + 1
                } else ach.currentProgress
                else -> ach.currentProgress
            }.coerceAtMost(ach.targetProgress)

            val unlocked = ach.isUnlocked || progress >= ach.targetProgress
            ach.copy(
                currentProgress = progress,
                isUnlocked = unlocked,
                unlockedAtMillis = if (unlocked && ach.unlockedAtMillis == null) now else ach.unlockedAtMillis
            )
        }
        db.achievementDao().upsertAll(updated)
    }

    private fun defaultAchievements(): List<AchievementEntity> = listOf(
        AchievementEntity("first_victory", "First Victory", "Complete your very first Ball Sort level.", 1, 0, false, null, 50, false),
        AchievementEntity("ten_levels", "Rising Sorter", "Complete 10 levels across any game mode.", 10, 0, false, null, 100, false),
        AchievementEntity("fifty_levels", "Half-Century Pro", "Complete 50 levels across any game mode.", 50, 0, false, null, 220, false),
        AchievementEntity("hundred_levels", "Century Master", "Complete 100 levels across any game mode.", 100, 0, false, null, 500, false),
        AchievementEntity("perfect_sort", "Perfect Sort", "Earn 3 stars with zero hints and zero boosters.", 5, 0, false, null, 150, false),
        AchievementEntity("consecutive_5", "Hot Streak", "Win 5 levels in a row without failing.", 5, 0, false, null, 160, false),
        AchievementEntity("daily_streak_7", "Weekly Dedication", "Maintain a 7-day play streak.", 7, 0, false, null, 250, false),
        AchievementEntity("master_solver", "Star Collector", "Earn 150 total stars across levels.", 150, 0, false, null, 300, false),
        AchievementEntity("no_hint_challenge", "Pure Logic", "Solve 10 levels (Level 10+) without using hints.", 10, 0, false, null, 200, false),
        AchievementEntity("speed_solver", "Lightning Hands", "Complete 3 levels in under 25 seconds each.", 3, 0, false, null, 180, false)
    )
}
