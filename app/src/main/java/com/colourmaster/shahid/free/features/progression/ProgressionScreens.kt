package com.colourmaster.shahid.free.features.progression

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import java.util.Calendar

@Composable
fun DailyChallengeScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onPlayDaily: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val today = remember { DateUtils.todayKey() }
    val challenges by container.gameRepository.observeDailyChallenges().collectAsState(initial = emptyList())
    val todayRecord = challenges.firstOrNull { it.dateKey == today }
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)

    Scaffold(
        topBar = { CmTopBar(title = "Daily Challenge", subtitle = today, onBack = onBack, coins = stats?.coins) },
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
                CmGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = Color(tokens.primaryColor))
                        Text("Today's Deterministic Puzzle", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (todayRecord?.completed == true) {
                            "Completed in ${todayRecord.moves} moves (${DateUtils.formatDuration(todayRecord.durationSeconds)}) • ${todayRecord.stars} Stars"
                        } else {
                            "8-colour puzzle seeded for $today. Complete it to earn +120 coins and extend your streak."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(14.dp))
                    CmPrimaryButton(
                        text = if (todayRecord?.completed == true) "Replay Today's Puzzle" else "Play Today's Challenge",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onPlayDaily,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Completed Daily Challenges (${challenges.size})", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                if (challenges.isEmpty()) {
                    CmEmptyState(
                        title = "No Daily Challenges Completed Yet",
                        subtitle = "Solve today's puzzle to start your daily challenge archive.",
                        icon = Icons.Rounded.CalendarToday
                    )
                } else {
                    challenges.forEach { item ->
                        CmGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.dateKey, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text("${item.stars}★ • ${item.moves} moves", style = MaterialTheme.typography.labelLarge, color = Color(tokens.accentColor))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRewardsScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val claims by container.economyRepository.observeRewardClaims().collectAsState(initial = emptySet())
    val today = remember { DateUtils.todayKey() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val rewards = listOf(30, 45, 60, 80, 100, 125, 200)
    val streakDay = ((stats?.dailyStreak ?: 0).coerceAtLeast(1) - 1) % 7

    Scaffold(
        topBar = { CmTopBar(title = "Daily & 7-Day Rewards", onBack = onBack, coins = stats?.coins) },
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
                val todayKey = "daily_login:$today"
                val todayClaimed = todayKey in claims
                CmGlassCard {
                    Text("Daily Login Bonus", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                    Spacer(Modifier.height(4.dp))
                    Text("Day ${streakDay + 1} Reward: +${rewards[streakDay]} Coins", style = MaterialTheme.typography.bodyLarge, color = Color(tokens.secondaryColor))
                    Spacer(Modifier.height(12.dp))
                    CmPrimaryButton(
                        text = if (todayClaimed) "Claimed Today" else "Claim +${rewards[streakDay]} Coins",
                        enabled = !todayClaimed,
                        onClick = {
                            scope.launch {
                                val res = container.economyRepository.claimRewardOnce(
                                    claimKey = todayKey,
                                    reason = "Daily Login Day ${streakDay + 1}",
                                    coins = rewards[streakDay]
                                )
                                snackbar.showSnackbar(
                                    res.fold(
                                        onSuccess = {
                                            container.soundManager.playReward()
                                            "Claimed +${rewards[streakDay]} coins!"
                                        },
                                        onFailure = {
                                            container.soundManager.playInvalid()
                                            it.message ?: "Already claimed"
                                        }
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                rewards.forEachIndexed { idx, amount ->
                    val isCurrent = idx == streakDay
                    CmGlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Day ${idx + 1}", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(if (isCurrent) "Today's Tier" else "Streak Milestone", style = MaterialTheme.typography.labelSmall, color = Color(tokens.textColor).copy(alpha = 0.65f))
                            }
                            Text("+$amount Coins", style = MaterialTheme.typography.titleMedium, color = Color(tokens.accentColor), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyRewardsScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val claims by container.economyRepository.observeRewardClaims().collectAsState(initial = emptySet())
    val weekKey = remember {
        val cal = Calendar.getInstance()
        "${cal.get(Calendar.YEAR)}-W${cal.get(Calendar.WEEK_OF_YEAR)}"
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val milestones = listOf(
        Triple("weekly_5_$weekKey", "Complete 5 Levels", 5 to 75),
        Triple("weekly_15_$weekKey", "Complete 15 Levels", 15 to 180),
        Triple("weekly_30_$weekKey", "Complete 30 Levels", 30 to 350)
    )
    val completed = stats?.totalLevelsCompleted ?: 0

    Scaffold(
        topBar = { CmTopBar(title = "Weekly Rewards", subtitle = weekKey, onBack = onBack, coins = stats?.coins) },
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
                milestones.forEach { (key, title, targetAndCoins) ->
                    val (target, coins) = targetAndCoins
                    val reached = completed >= target
                    val claimed = key in claims
                    CmGlassCard {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (completed.toFloat() / target).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color(tokens.progressIndicatorColor)
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${completed.coerceAtMost(target)} / $target • +$coins Coins", style = MaterialTheme.typography.bodyMedium, color = Color(tokens.secondaryColor))
                            CmSecondaryButton(
                                text = if (claimed) "Claimed" else if (reached) "Claim" else "Locked",
                                enabled = reached && !claimed,
                                onClick = {
                                    scope.launch {
                                        val res = container.economyRepository.claimRewardOnce(key, "Weekly Reward: $title", coins)
                                        snackbar.showSnackbar(
                                            res.fold(
                                                onSuccess = {
                                                    container.soundManager.playReward()
                                                    "Claimed +$coins coins!"
                                                },
                                                onFailure = {
                                                    container.soundManager.playInvalid()
                                                    it.message ?: "Error"
                                                }
                                            )
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementCenterScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val achievements by container.gameRepository.observeAchievements().collectAsState(initial = emptyList())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { CmTopBar(title = "Achievement Center", onBack = onBack, coins = stats?.coins) },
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
                if (achievements.isEmpty()) {
                    CmEmptyState("No Achievements Loaded", "Play a level to initialize achievements.", Icons.Rounded.EmojiEvents)
                } else {
                    achievements.forEach { ach ->
                        CmGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ach.title, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                    Text(ach.description, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.78f))
                                }
                                if (ach.isUnlocked) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Unlocked", tint = Color(0xFF06D6A0))
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (ach.currentProgress.toFloat() / ach.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                color = Color(tokens.progressIndicatorColor)
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${ach.currentProgress} / ${ach.targetProgress} • +${ach.rewardCoins} Coins", style = MaterialTheme.typography.labelMedium, color = Color(tokens.accentColor))
                                if (ach.isUnlocked && !ach.rewardClaimed) {
                                    CmPrimaryButton(
                                        text = "Claim",
                                        onClick = {
                                            scope.launch {
                                                val res = container.economyRepository.claimAchievementReward(ach.achievementId)
                                                snackbar.showSnackbar(
                                                    res.fold(
                                                        onSuccess = {
                                                            container.soundManager.playReward()
                                                            "Claimed +${ach.rewardCoins} coins!"
                                                        },
                                                        onFailure = {
                                                            container.soundManager.playInvalid()
                                                            it.message ?: "Error"
                                                        }
                                                    )
                                                )
                                            }
                                        }
                                    )
                                } else if (ach.rewardClaimed) {
                                    Text("Claimed", style = MaterialTheme.typography.labelMedium, color = Color(0xFF06D6A0))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerStatisticsScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val s = stats

    Scaffold(
        topBar = { CmTopBar(title = "Player Statistics", onBack = onBack, coins = s?.coins) },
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
                if (s == null) {
                    CmEmptyState("No Statistics Yet", "Complete your first level to start tracking statistics.")
                } else {
                    val rows = listOf(
                        "Total Games Played" to "${s.totalGamesPlayed}",
                        "Total Levels Completed" to "${s.totalLevelsCompleted}",
                        "Highest Unlocked Level" to "${s.highestUnlockedLevel}",
                        "Total Stars Earned" to "${s.totalStars}",
                        "Total Moves Made" to "${s.totalMoves}",
                        "Total Playtime" to DateUtils.formatPlaytime(s.totalPlaytimeSeconds),
                        "Best Completion Time" to if (s.bestCompletionSeconds > 0) DateUtils.formatDuration(s.bestCompletionSeconds) else "—",
                        "Current Daily Streak" to "${s.dailyStreak} days",
                        "Longest Streak" to "${s.longestStreak} days",
                        "Perfect Completions" to "${s.perfectCompletions}",
                        "Boosters Used" to "${s.boostersUsedTotal}",
                        "Hints Used" to "${s.hintsUsedTotal}",
                        "Undos Used" to "${s.undoUsedTotal}",
                        "Consecutive Wins" to "${s.consecutiveWins}",
                        "Total Coins Earned" to "${s.totalCoinsEarned}",
                        "Total Coins Spent" to "${s.totalCoinsSpent}"
                    )
                    CmGlassCard {
                        rows.forEach { (label, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyLarge, color = Color(tokens.textColor).copy(alpha = 0.78f))
                                Text(value, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameHistoryScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val history by container.gameRepository.observeHistory().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { CmTopBar(title = "Game History", onBack = onBack) },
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
                if (history.isEmpty()) {
                    CmEmptyState("No Games Recorded Yet", "Finished and failed runs will appear here.", Icons.Rounded.History)
                } else {
                    history.forEach { item ->
                        CmGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${item.mode} #${item.levelId}", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text(
                                    if (item.won) "WON • ${item.stars}★" else "FAILED",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (item.won) Color(0xFF06D6A0) else Color(0xFFFF5A79)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Moves: ${item.moves}  •  Time: ${DateUtils.formatDuration(item.durationSeconds)}  •  Score: ${item.score}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(tokens.textColor).copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StreakTrackingScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val dailyChallenges by container.gameRepository.observeDailyChallenges().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { CmTopBar(title = "Streak Tracking", onBack = onBack) },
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
                CmGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFFF9F1C))
                        Text("Current Streak: ${stats?.dailyStreak ?: 0} Days", style = MaterialTheme.typography.headlineSmall, color = Color(tokens.textColor))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Longest Streak: ${stats?.longestStreak ?: 0} Days\n" +
                            "Last Active Date: ${stats?.lastPlayedDateKey ?: "Not played yet"}\n" +
                            "Daily Puzzles Solved: ${dailyChallenges.size}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val allProgress by container.gameRepository.observeAllProgress().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { CmTopBar(title = "Local Personal Bests", subtitle = "Offline Device Rankings", onBack = onBack) },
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
                CmGlassCard {
                    Text(
                        "Colour Master operates 100% offline. Below are your top personal level scores recorded on this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(tokens.textColor).copy(alpha = 0.78f)
                    )
                }
                if (allProgress.isEmpty()) {
                    CmEmptyState("No High Scores Yet", "Complete levels to populate your personal best leaderboard.", Icons.Rounded.Leaderboard)
                } else {
                    allProgress.take(25).forEachIndexed { idx, entry ->
                        CmGlassCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("#${idx + 1}  ${entry.mode} Level ${entry.levelId}", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                                Text("${entry.bestScore} pts • ${entry.stars}★", style = MaterialTheme.typography.labelLarge, color = Color(tokens.accentColor))
                            }
                        }
                    }
                }
            }
        }
    }
}
