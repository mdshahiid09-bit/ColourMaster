package com.colourmaster.shahid.free.features.economy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmEmptyState
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.features.customization.PredefinedThemes
import com.colourmaster.shahid.free.game.models.BoosterType
import kotlinx.coroutines.launch

@Composable
fun CoinWalletScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenBoosterShop: () -> Unit,
    onOpenThemeShop: () -> Unit,
    onOpenPurchaseInfo: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val transactions by container.economyRepository.observeTransactions().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { CmTopBar(title = "Coin Wallet", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CmGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(tokens.accentColor))
                        Column {
                            Text("Available Balance", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
                            Text("${stats?.coins ?: 0} Coins", style = MaterialTheme.typography.headlineMedium, color = Color(tokens.textColor))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CmPrimaryButton("Booster Shop", onClick = onOpenBoosterShop, modifier = Modifier.weight(1f))
                        CmSecondaryButton("Theme Shop", onClick = onOpenThemeShop, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    CmSecondaryButton("Store / Billing Status", onClick = onOpenPurchaseInfo, modifier = Modifier.fillMaxWidth())
                }

                Text("Recent Transactions", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                if (transactions.isEmpty()) {
                    CmEmptyState("No Transactions Yet", "Earn coins by completing levels or claiming rewards.")
                } else {
                    transactions.forEach { tx ->
                        CmGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(tx.reason, style = MaterialTheme.typography.titleSmall, color = Color(tokens.textColor))
                                    Text("Balance: ${tx.balanceAfter}", style = MaterialTheme.typography.labelSmall, color = Color(tokens.textColor).copy(alpha = 0.65f))
                                }
                                Text(
                                    text = if (tx.amount >= 0) "+${tx.amount}" else "${tx.amount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (tx.amount >= 0) Color(0xFF06D6A0) else Color(0xFFFF5A79),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BoosterInventoryScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenBoosterShop: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val inventory by container.economyRepository.observeBoosters().collectAsState(initial = emptyMap())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)

    Scaffold(
        topBar = { CmTopBar(title = "Booster Inventory", onBack = onBack, coins = stats?.coins) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BoosterType.entries.forEach { booster ->
                    val qty = inventory[booster] ?: 0
                    CmGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(booster.title, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(booster.description, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.72f))
                            }
                            Text("x$qty", style = MaterialTheme.typography.titleLarge, color = Color(tokens.primaryColor), fontWeight = FontWeight.Bold)
                        }
                    }
                }
                CmPrimaryButton("Buy More Boosters", icon = Icons.Rounded.ShoppingBag, onClick = onOpenBoosterShop, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun BoosterShopScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenThemeShop: () -> Unit,
    onOpenInventory: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val inventory by container.economyRepository.observeBoosters().collectAsState(initial = emptyMap())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Booster Shop", onBack = onBack, coins = stats?.coins) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CmSecondaryButton("My Inventory", onClick = onOpenInventory, modifier = Modifier.weight(1f))
                    CmSecondaryButton("Theme Shop", onClick = onOpenThemeShop, modifier = Modifier.weight(1f))
                }
                BoosterType.entries.forEach { booster ->
                    val owned = inventory[booster] ?: 0
                    CmGlassCard {
                        Text("${booster.title} (Owned: $owned)", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                        Text(booster.description, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.75f))
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CmPrimaryButton("Buy 1 (${booster.coinCost})", onClick = {
                                scope.launch {
                                    val res = container.economyRepository.purchaseBooster(booster, 1)
                                    snackbar.showSnackbar(
                                        res.fold(
                                            onSuccess = {
                                                container.soundManager.playPurchase()
                                                "Purchased 1x ${booster.shortLabel}!"
                                            },
                                            onFailure = {
                                                container.soundManager.playInvalid()
                                                it.message ?: "Insufficient coins"
                                            }
                                        )
                                    )
                                }
                            }, modifier = Modifier.weight(1f))
                            CmSecondaryButton("Buy 3 (${booster.coinCost * 3})", onClick = {
                                scope.launch {
                                    val res = container.economyRepository.purchaseBooster(booster, 3)
                                    snackbar.showSnackbar(
                                        res.fold(
                                            onSuccess = {
                                                container.soundManager.playPurchase()
                                                "Purchased 3x ${booster.shortLabel}!"
                                            },
                                            onFailure = {
                                                container.soundManager.playInvalid()
                                                it.message ?: "Insufficient coins"
                                            }
                                        )
                                    )
                                }
                            }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeShopScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenBallSkins: () -> Unit,
    onOpenTubeSkins: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val unlocked by container.economyRepository.observeUnlockedKeys().collectAsState(initial = emptySet())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Theme & Skin Shop", onBack = onBack, coins = stats?.coins) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CmSecondaryButton("Ball Skins", onClick = onOpenBallSkins, modifier = Modifier.weight(1f))
                    CmSecondaryButton("Tube Skins", onClick = onOpenTubeSkins, modifier = Modifier.weight(1f))
                }
                PredefinedThemes.all.filter { it.unlockCoins > 0 }.forEach { theme ->
                    val key = "theme:${theme.id}"
                    val owned = key in unlocked
                    CmGlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(theme.name, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(if (owned) "Owned" else "${theme.unlockCoins} Coins", style = MaterialTheme.typography.labelMedium, color = Color(tokens.secondaryColor))
                            }
                            if (owned) {
                                CmSecondaryButton("Apply", onClick = {
                                    scope.launch {
                                        container.soundManager.playButton()
                                        container.settingsDataStore.updateSettings { it.copy(selectedThemeId = theme.id) }
                                        snackbar.showSnackbar("Applied ${theme.name}!")
                                    }
                                })
                            } else {
                                CmPrimaryButton("Unlock", onClick = {
                                    scope.launch {
                                        val res = container.economyRepository.unlockShopItem(key, theme.name, theme.unlockCoins)
                                        snackbar.showSnackbar(
                                            res.fold(
                                                onSuccess = {
                                                    container.soundManager.playUnlock()
                                                    "Unlocked ${theme.name}!"
                                                },
                                                onFailure = {
                                                    container.soundManager.playInvalid()
                                                    it.message ?: "Not enough coins"
                                                }
                                            )
                                        )
                                    }
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RewardCenterScreen(
    onBack: () -> Unit,
    onOpenDailyRewards: () -> Unit,
    onOpenWeeklyRewards: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenDailyChallenge: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val items = listOf(
        Triple("Daily Login & 7-Day Streak", "Claim your daily coin bonus", Icons.Rounded.CardGiftcard to onOpenDailyRewards),
        Triple("Weekly Milestones", "Earn bonus coins for weekly completions", Icons.Rounded.ShoppingBag to onOpenWeeklyRewards),
        Triple("Achievement Rewards", "Collect coins from unlocked achievements", Icons.Rounded.EmojiEvents to onOpenAchievements),
        Triple("Daily Challenge", "Solve today's seeded puzzle for +120 coins", Icons.Rounded.Palette to onOpenDailyChallenge)
    )

    Scaffold(
        topBar = { CmTopBar(title = "Reward Center", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items.forEach { (title, sub, pair) ->
                    CmGlassCard(onClick = pair.second) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(pair.first, contentDescription = null, tint = Color(tokens.accentColor))
                            Column {
                                Text(title, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(sub, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.72f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PurchaseInterfaceScreen(onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    Scaffold(
        topBar = { CmTopBar(title = "In-App Store Status", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CmGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(tokens.secondaryColor))
                        Text("Offline Free Edition", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Google Play Billing and AdMob rewarded ads are intentionally disabled in this offline build. " +
                            "All coins, boosters, themes, and skins can be earned through genuine gameplay, Daily Challenges, Weekly Milestones, and Achievements.\n\n" +
                            "To enable real-money purchases in a future release, integrate the Google Play Billing Library (com.android.billingclient:billing-ktx) and configure products in Google Play Console.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}
