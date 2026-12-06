package com.colourmaster.shahid.free.core.storage.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerStatsEntity::class,
        LevelProgressEntity::class,
        ActiveGameEntity::class,
        BoosterInventoryEntity::class,
        CoinTransactionEntity::class,
        AchievementEntity::class,
        GameHistoryEntity::class,
        CustomThemeEntity::class,
        UnlockedItemEntity::class,
        DailyChallengeEntity::class,
        RewardClaimEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ColourMasterDatabase : RoomDatabase() {
    abstract fun playerStatsDao(): PlayerStatsDao
    abstract fun levelProgressDao(): LevelProgressDao
    abstract fun activeGameDao(): ActiveGameDao
    abstract fun boosterDao(): BoosterDao
    abstract fun coinTransactionDao(): CoinTransactionDao
    abstract fun achievementDao(): AchievementDao
    abstract fun gameHistoryDao(): GameHistoryDao
    abstract fun customThemeDao(): CustomThemeDao
    abstract fun unlockedItemDao(): UnlockedItemDao
    abstract fun dailyChallengeDao(): DailyChallengeDao
    abstract fun rewardClaimDao(): RewardClaimDao

    companion object {
        @Volatile
        private var INSTANCE: ColourMasterDatabase? = null

        fun getInstance(context: Context): ColourMasterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ColourMasterDatabase::class.java,
                    "colour_master.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
