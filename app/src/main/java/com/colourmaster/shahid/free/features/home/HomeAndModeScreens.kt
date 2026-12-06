package com.colourmaster.shahid.free.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.common.DateUtils
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmEmptyState
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.game.models.GameMode
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    container: AppContainer,
    onPlayLevel: (GameMode, Int, Boolean) -> Unit,
    onOpenContinue: () -> Unit,
    onOpenModes: () -> Unit,
    onOpenLevelMap: (GameMode) -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenCustomization: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenProgression: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenStreak: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val activeGame by container.gameRepository.observeActiveGame().collectAsState(initial = null)

    val currentStats = stats
    val nextLevel = currentStats?.highestUnlockedLevel ?: 1

    Scaffold(
        topBar = {
            CmTopBar(
                title = "Colour Master",
                subtitle = "Ball Sort Puzzle",
                coins = currentStats?.coins ?: 0,
                onCoinsClick = onOpenWallet,
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Color(tokens.textColor))
                    }
                }
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Play Card
                CmGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Classic Level $nextLevel",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(tokens.textColor)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${currentStats?.totalStars ?: 0} Stars  •  ${currentStats?.dailyStreak ?: 0}d Streak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(tokens.secondaryColor)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = Color(tokens.accentColor),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    CmPrimaryButton(
                        text = "Play Level $nextLevel",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onPlayLevel(GameMode.CLASSIC, nextLevel, false) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (activeGame != null) {
                        Spacer(Modifier.height(8.dp))
                        CmSecondaryButton(
                            text = "Resume ${activeGame!!.levelConfig.mode.title} #${activeGame!!.levelConfig.levelId}",
                            onClick = onOpenContinue,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Quick Grid 1
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeActionTile("Game Modes", "5 Modes", Icons.Rounded.SportsEsports, onOpenModes, Modifier.weight(1f))
                    HomeActionTile("Level Map", "1000+ Levels", Icons.Rounded.GridView, { onOpenLevelMap(GameMode.CLASSIC) }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeActionTile("Daily Puzzle", DateUtils.todayKey(), Icons.Rounded.CalendarToday, onOpenDailyChallenge, Modifier.weight(1f))
                    HomeActionTile("Theme Studio", "Skins & Colours", Icons.Rounded.Palette, onOpenCustomization, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeActionTile("Reward Center", "Daily & Weekly", Icons.Rounded.CardGiftcard, onOpenRewards, Modifier.weight(1f))
                    HomeActionTile("Shop & Boosters", "Coins & Items", Icons.Rounded.ShoppingBag, onOpenShop, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeActionTile("Achievements", "Milestones", Icons.Rounded.EmojiEvents, onOpenAchievements, Modifier.weight(1f))
                    HomeActionTile("Statistics", "Performance", Icons.Rounded.BarChart, onOpenStats, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeActionTile("Progression", "Tier Overview", Icons.Rounded.AutoAwesome, onOpenProgression, Modifier.weight(1f))
                    HomeActionTile("History", "Recent Games", Icons.Rounded.History, onOpenHistory, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    HomeActionTile("Streaks", "${currentStats?.dailyStreak ?: 0} Days", Icons.Rounded.LocalFireDepartment, onOpenStreak, Modifier.weight(1f))
                    HomeActionTile("Local Ranks", "Personal Bests", Icons.Rounded.Leaderboard, onOpenLeaderboard, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HomeActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    CmGlassCard(modifier = modifier, onClick = onClick) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(tokens.primaryColor),
            modifier = Modifier.size(26.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor), fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(tokens.textColor).copy(alpha = 0.7f))
    }
}

@Composable
fun ModeSelectionScreen(
    onBack: () -> Unit,
    onOpenLevelMap: (GameMode) -> Unit,
    onOpenDailyChallenge: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    Scaffold(
        topBar = { CmTopBar(title = "Game Modes", onBack = onBack) },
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
                GameMode.entries.forEach { mode ->
                    CmGlassCard(
                        onClick = {
                            if (mode == GameMode.DAILY_CHALLENGE) onOpenDailyChallenge()
                            else onOpenLevelMap(mode)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(mode.title, style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                                Text(mode.subtitle, style = MaterialTheme.typography.labelMedium, color = Color(tokens.secondaryColor))
                                Spacer(Modifier.height(6.dp))
                                Text(mode.description, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.8f))
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Open ${mode.title}", tint = Color(tokens.primaryColor))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContinueGameScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onResumeGame: (GameMode, Int) -> Unit,
    onExploreModes: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val activeGame by container.gameRepository.observeActiveGame().collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Continue Game", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center
            ) {
                val game = activeGame
                if (game == null) {
                    CmEmptyState(
                        title = "No Saved Game Found",
                        subtitle = "Start any level and your progress will auto-save after every move.",
                        actionLabel = "Choose a Mode",
                        onAction = onExploreModes
                    )
                } else {
                    CmGlassCard {
                        Text(
                            "${game.levelConfig.mode.title} — Level ${game.levelConfig.levelId}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(tokens.textColor)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Difficulty: ${game.levelConfig.difficulty.displayName}\n" +
                                "Moves Made: ${game.movesCount}\n" +
                                "Elapsed Time: ${DateUtils.formatDuration(game.elapsedSeconds)}\n" +
                                "Tubes on Board: ${game.tubes.size}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(tokens.textColor).copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(16.dp))
                        CmPrimaryButton(
                            text = "Resume Now",
                            icon = Icons.Rounded.PlayArrow,
                            onClick = { onResumeGame(game.levelConfig.mode, game.levelConfig.levelId) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        CmSecondaryButton(
                            text = "Discard Saved Game",
                            onClick = {
                                scope.launch { container.gameRepository.clearActiveGame() }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
