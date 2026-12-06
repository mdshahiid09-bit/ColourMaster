package com.colourmaster.shahid.free.core.storage.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStatsEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 250,
    val totalGamesPlayed: Int = 0,
    val totalLevelsCompleted: Int = 0,
    val totalMoves: Int = 0,
    val totalPlaytimeSeconds: Long = 0L,
    val bestCompletionSeconds: Int = 0,
    val totalStars: Int = 0,
    val dailyStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastPlayedDateKey: String? = null,
    val highestUnlockedLevel: Int = 1,
    val perfectCompletions: Int = 0,
    val boostersUsedTotal: Int = 0,
    val totalCoinsEarned: Int = 250,
    val totalCoinsSpent: Int = 0,
    val hintsUsedTotal: Int = 0,
    val undoUsedTotal: Int = 0,
    val consecutiveWins: Int = 0
)

@Entity(tableName = "level_progress", primaryKeys = ["mode", "levelId"])
data class LevelProgressEntity(
    val mode: String,
    val levelId: Int,
    val stars: Int,
    val bestMoves: Int,
    val bestTimeSeconds: Int,
    val bestScore: Int,
    val completedAtMillis: Long
)

@Entity(tableName = "active_game")
data class ActiveGameEntity(
    @PrimaryKey val id: Int = 1,
    val gameStateJson: String,
    val levelId: Int,
    val mode: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "booster_inventory")
data class BoosterInventoryEntity(
    @PrimaryKey val boosterType: String,
    val quantity: Int
)

@Entity(tableName = "coin_transactions")
data class CoinTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Int,
    val reason: String,
    val category: String,
    val balanceAfter: Int,
    val timestampMillis: Long
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val title: String,
    val description: String,
    val targetProgress: Int,
    val currentProgress: Int,
    val isUnlocked: Boolean,
    val unlockedAtMillis: Long?,
    val rewardCoins: Int,
    val rewardClaimed: Boolean
)

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val levelId: Int,
    val mode: String,
    val won: Boolean,
    val moves: Int,
    val durationSeconds: Int,
    val stars: Int,
    val score: Int,
    val playedAtMillis: Long
)

@Entity(tableName = "custom_themes")
data class CustomThemeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tokensJson: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "unlocked_items")
data class UnlockedItemEntity(
    @PrimaryKey val itemKey: String,
    val unlockedAtMillis: Long
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String,
    val completed: Boolean,
    val moves: Int,
    val durationSeconds: Int,
    val stars: Int,
    val score: Int,
    val completedAtMillis: Long
)

@Entity(tableName = "reward_claims")
data class RewardClaimEntity(
    @PrimaryKey val claimKey: String,
    val coinsAwarded: Int,
    val claimedAtMillis: Long
)
