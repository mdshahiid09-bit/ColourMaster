package com.colourmaster.shahid.free.core.storage.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 2,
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_stats ADD COLUMN totalCoinsEarned INTEGER NOT NULL DEFAULT 250")
                db.execSQL("ALTER TABLE player_stats ADD COLUMN totalCoinsSpent INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_stats ADD COLUMN hintsUsedTotal INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_stats ADD COLUMN undoUsedTotal INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_stats ADD COLUMN consecutiveWins INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): ColourMasterDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ColourMasterDatabase::class.java,
                    "colour_master.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
