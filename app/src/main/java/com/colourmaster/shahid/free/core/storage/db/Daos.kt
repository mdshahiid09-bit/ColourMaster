package com.colourmaster.shahid.free.core.storage.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerStatsDao {
    @Query("SELECT * FROM player_stats WHERE id = 1")
    fun observeStats(): Flow<PlayerStatsEntity?>

    @Query("SELECT * FROM player_stats WHERE id = 1")
    suspend fun getStats(): PlayerStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(stats: PlayerStatsEntity)
}

@Dao
interface LevelProgressDao {
    @Query("SELECT * FROM level_progress WHERE mode = :mode ORDER BY levelId ASC")
    fun observeByMode(mode: String): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress ORDER BY bestScore DESC")
    fun observeAll(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE mode = :mode AND levelId = :levelId")
    suspend fun getProgress(mode: String, levelId: Int): LevelProgressEntity?

    @Query("SELECT levelId FROM level_progress WHERE mode = :mode")
    suspend fun getCompletedLevelIds(mode: String): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAll()
}

@Dao
interface ActiveGameDao {
    @Query("SELECT * FROM active_game WHERE id = 1")
    fun observeActiveGame(): Flow<ActiveGameEntity?>

    @Query("SELECT * FROM active_game WHERE id = 1")
    suspend fun getActiveGame(): ActiveGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveActiveGame(entity: ActiveGameEntity)

    @Query("DELETE FROM active_game")
    suspend fun clearActiveGame()
}

@Dao
interface BoosterDao {
    @Query("SELECT * FROM booster_inventory")
    fun observeAll(): Flow<List<BoosterInventoryEntity>>

    @Query("SELECT * FROM booster_inventory WHERE boosterType = :type")
    suspend fun getBooster(type: String): BoosterInventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BoosterInventoryEntity)

    @Query("DELETE FROM booster_inventory")
    suspend fun clearAll()
}

@Dao
interface CoinTransactionDao {
    @Query("SELECT * FROM coin_transactions ORDER BY timestampMillis DESC LIMIT 100")
    fun observeRecent(): Flow<List<CoinTransactionEntity>>

    @Insert
    suspend fun insert(tx: CoinTransactionEntity)

    @Query("DELETE FROM coin_transactions")
    suspend fun clearAll()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, achievementId ASC")
    fun observeAll(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAll(): List<AchievementEntity>

    @Query("SELECT * FROM achievements WHERE achievementId = :id")
    suspend fun getById(id: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(list: List<AchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AchievementEntity)

    @Query("DELETE FROM achievements")
    suspend fun clearAll()
}

@Dao
interface GameHistoryDao {
    @Query("SELECT * FROM game_history ORDER BY playedAtMillis DESC LIMIT 100")
    fun observeRecent(): Flow<List<GameHistoryEntity>>

    @Insert
    suspend fun insert(entity: GameHistoryEntity)

    @Query("DELETE FROM game_history")
    suspend fun clearAll()
}

@Dao
interface CustomThemeDao {
    @Query("SELECT * FROM custom_themes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<CustomThemeEntity>>

    @Query("SELECT * FROM custom_themes WHERE id = :id")
    suspend fun getById(id: String): CustomThemeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomThemeEntity)

    @Query("DELETE FROM custom_themes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM custom_themes")
    suspend fun clearAll()
}

@Dao
interface UnlockedItemDao {
    @Query("SELECT * FROM unlocked_items")
    fun observeAll(): Flow<List<UnlockedItemEntity>>

    @Query("SELECT * FROM unlocked_items WHERE itemKey = :key")
    suspend fun getByKey(key: String): UnlockedItemEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: UnlockedItemEntity)

    @Query("DELETE FROM unlocked_items")
    suspend fun clearAll()
}

@Dao
interface DailyChallengeDao {
    @Query("SELECT * FROM daily_challenges ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<DailyChallengeEntity>>

    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey")
    suspend fun getByDate(dateKey: String): DailyChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyChallengeEntity)

    @Query("DELETE FROM daily_challenges")
    suspend fun clearAll()
}

@Dao
interface RewardClaimDao {
    @Query("SELECT * FROM reward_claims ORDER BY claimedAtMillis DESC")
    fun observeAll(): Flow<List<RewardClaimEntity>>

    @Query("SELECT * FROM reward_claims WHERE claimKey = :key")
    suspend fun getByKey(key: String): RewardClaimEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: RewardClaimEntity)

    @Query("DELETE FROM reward_claims")
    suspend fun clearAll()
}
