package com.colourmaster.shahid.free.core.storage.repository

import androidx.room.withTransaction
import com.colourmaster.shahid.free.core.storage.db.BoosterInventoryEntity
import com.colourmaster.shahid.free.core.storage.db.CoinTransactionEntity
import com.colourmaster.shahid.free.core.storage.db.ColourMasterDatabase
import com.colourmaster.shahid.free.core.storage.db.PlayerStatsEntity
import com.colourmaster.shahid.free.core.storage.db.RewardClaimEntity
import com.colourmaster.shahid.free.core.storage.db.UnlockedItemEntity
import com.colourmaster.shahid.free.game.models.BoosterType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EconomyRepository(private val db: ColourMasterDatabase) {

    fun observeBoosters(): Flow<Map<BoosterType, Int>> =
        db.boosterDao().observeAll().map { list ->
            val map = list.mapNotNull { entity ->
                runCatching { BoosterType.valueOf(entity.boosterType) to entity.quantity }.getOrNull()
            }.toMap()
            BoosterType.entries.associateWith { map[it] ?: 0 }
        }

    fun observeTransactions(): Flow<List<CoinTransactionEntity>> =
        db.coinTransactionDao().observeRecent()

    fun observeUnlockedKeys(): Flow<Set<String>> =
        db.unlockedItemDao().observeAll().map { list -> list.map { it.itemKey }.toSet() }

    fun observeRewardClaims(): Flow<Set<String>> =
        db.rewardClaimDao().observeAll().map { list -> list.map { it.claimKey }.toSet() }

    suspend fun consumeBooster(type: BoosterType): Boolean {
        return db.withTransaction {
            val current = db.boosterDao().getBooster(type.name)?.quantity ?: 0
            if (current <= 0) return@withTransaction false
            db.boosterDao().upsert(BoosterInventoryEntity(type.name, current - 1))
            true
        }
    }

    suspend fun purchaseBooster(type: BoosterType, quantity: Int = 1): Result<Int> {
        val totalCost = type.coinCost * quantity
        return db.withTransaction {
            val stats = db.playerStatsDao().getStats() ?: PlayerStatsEntity()
            if (stats.coins < totalCost) {
                return@withTransaction Result.failure(IllegalStateException("Insufficient coins (need $totalCost)"))
            }
            val newBalance = stats.coins - totalCost
            db.playerStatsDao().upsertStats(
                stats.copy(
                    coins = newBalance,
                    totalCoinsSpent = stats.totalCoinsSpent + totalCost
                )
            )
            val prevQty = db.boosterDao().getBooster(type.name)?.quantity ?: 0
            db.boosterDao().upsert(BoosterInventoryEntity(type.name, prevQty + quantity))
            db.coinTransactionDao().insert(
                CoinTransactionEntity(
                    amount = -totalCost,
                    reason = "Purchased ${quantity}x ${type.title}",
                    category = "SHOP_BOOSTER",
                    balanceAfter = newBalance,
                    timestampMillis = System.currentTimeMillis()
                )
            )
            Result.success(newBalance)
        }
    }

    suspend fun unlockShopItem(itemKey: String, displayName: String, cost: Int): Result<Int> {
        return db.withTransaction {
            if (db.unlockedItemDao().getByKey(itemKey) != null) {
                return@withTransaction Result.failure(IllegalStateException("Already unlocked"))
            }
            val stats = db.playerStatsDao().getStats() ?: PlayerStatsEntity()
            if (stats.coins < cost) {
                return@withTransaction Result.failure(IllegalStateException("Insufficient coins (need $cost)"))
            }
            val now = System.currentTimeMillis()
            val newBalance = stats.coins - cost
            db.playerStatsDao().upsertStats(
                stats.copy(
                    coins = newBalance,
                    totalCoinsSpent = stats.totalCoinsSpent + cost
                )
            )
            db.unlockedItemDao().insert(UnlockedItemEntity(itemKey, now))
            db.coinTransactionDao().insert(
                CoinTransactionEntity(
                    amount = -cost,
                    reason = "Unlocked $displayName",
                    category = "SHOP_CUSTOMIZATION",
                    balanceAfter = newBalance,
                    timestampMillis = now
                )
            )
            Result.success(newBalance)
        }
    }

    suspend fun claimRewardOnce(claimKey: String, reason: String, coins: Int): Result<Int> {
        if (coins <= 0) return Result.failure(IllegalArgumentException("Invalid reward amount"))
        return db.withTransaction {
            if (db.rewardClaimDao().getByKey(claimKey) != null) {
                return@withTransaction Result.failure(IllegalStateException("Reward already claimed"))
            }
            val now = System.currentTimeMillis()
            val stats = db.playerStatsDao().getStats() ?: PlayerStatsEntity()
            val newBalance = stats.coins + coins
            db.playerStatsDao().upsertStats(
                stats.copy(
                    coins = newBalance,
                    totalCoinsEarned = stats.totalCoinsEarned + coins
                )
            )
            db.rewardClaimDao().insert(RewardClaimEntity(claimKey, coins, now))
            db.coinTransactionDao().insert(
                CoinTransactionEntity(
                    amount = coins,
                    reason = reason,
                    category = "REWARD",
                    balanceAfter = newBalance,
                    timestampMillis = now
                )
            )
            Result.success(newBalance)
        }
    }

    suspend fun claimAchievementReward(achievementId: String): Result<Int> {
        return db.withTransaction {
            val ach = db.achievementDao().getById(achievementId)
                ?: return@withTransaction Result.failure(IllegalStateException("Achievement not found"))
            if (!ach.isUnlocked) {
                return@withTransaction Result.failure(IllegalStateException("Achievement not unlocked yet"))
            }
            if (ach.rewardClaimed) {
                return@withTransaction Result.failure(IllegalStateException("Reward already claimed"))
            }
            val now = System.currentTimeMillis()
            val stats = db.playerStatsDao().getStats() ?: PlayerStatsEntity()
            val newBalance = stats.coins + ach.rewardCoins
            db.playerStatsDao().upsertStats(
                stats.copy(
                    coins = newBalance,
                    totalCoinsEarned = stats.totalCoinsEarned + ach.rewardCoins
                )
            )
            db.achievementDao().upsert(ach.copy(rewardClaimed = true))
            db.coinTransactionDao().insert(
                CoinTransactionEntity(
                    amount = ach.rewardCoins,
                    reason = "Achievement: ${ach.title}",
                    category = "ACHIEVEMENT",
                    balanceAfter = newBalance,
                    timestampMillis = now
                )
            )
            Result.success(newBalance)
        }
    }
}
