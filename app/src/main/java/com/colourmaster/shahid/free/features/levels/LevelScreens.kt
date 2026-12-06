package com.colourmaster.shahid.free.features.levels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.game.generator.LevelGenerator
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode

@Composable
fun LevelMapScreen(
    container: AppContainer,
    mode: GameMode,
    onBack: () -> Unit,
    onSelectLevel: (GameMode, Int) -> Unit
) {
    val tokens = LocalThemeTokens.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val progressMap by container.gameRepository.observeLevelProgress(mode).collectAsState(initial = emptyMap())

    val highestUnlocked = if (mode == GameMode.CLASSIC) (stats?.highestUnlockedLevel ?: 1) else 1200
    val tiers = Difficulty.entries
    var selectedTierIndex by remember { mutableIntStateOf(0) }
    val selectedTier = tiers[selectedTierIndex]
    val startId = selectedTier.minLevel
    val endId = if (selectedTier == Difficulty.MASTER) 1200 else selectedTier.maxLevel
    val levelIds = remember(startId, endId) { (startId..endId).toList() }

    Scaffold(
        topBar = {
            CmTopBar(
                title = "${mode.title} Levels",
                subtitle = "${selectedTier.displayName} ($startId–$endId)",
                onBack = onBack,
                coins = stats?.coins
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tiers.forEachIndexed { idx, tier ->
                        FilterChip(
                            selected = idx == selectedTierIndex,
                            onClick = { selectedTierIndex = idx },
                            label = { Text(tier.displayName) }
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 74.dp),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(levelIds, key = { it }) { id ->
                        val unlocked = id <= highestUnlocked
                        val progress = progressMap[id]
                        val stars = progress?.stars ?: 0
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (unlocked) Color(tokens.cardColor) else Color(tokens.surfaceColor).copy(alpha = 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (progress != null) Color(tokens.accentColor).copy(alpha = 0.65f)
                                else Color(tokens.primaryColor).copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = unlocked) { onSelectLevel(mode, id) }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (unlocked) {
                                    Text(
                                        text = "$id",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(tokens.textColor),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(3) { s ->
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = if (s < stars) Color(0xFFFFBE0B) else Color(tokens.textColor).copy(alpha = 0.2f),
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Locked",
                                        tint = Color(tokens.textColor).copy(alpha = 0.35f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "$id",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(tokens.textColor).copy(alpha = 0.4f)
                                    )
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
fun LevelDetailsScreen(
    container: AppContainer,
    mode: GameMode,
    levelId: Int,
    onBack: () -> Unit,
    onPlay: (GameMode, Int) -> Unit
) {
    val tokens = LocalThemeTokens.current
    val config = remember(mode, levelId) { LevelGenerator.generateLevel(levelId, mode) }
    val progressMap by container.gameRepository.observeLevelProgress(mode).collectAsState(initial = emptyMap())
    val best = progressMap[levelId]

    Scaffold(
        topBar = { CmTopBar(title = "${mode.title} #$levelId", onBack = onBack) },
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
                    Text(config.difficulty.displayName, style = MaterialTheme.typography.labelLarge, color = Color(tokens.secondaryColor))
                    Spacer(Modifier.height(4.dp))
                    Text("Objective", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                    Text(config.targetObjective, style = MaterialTheme.typography.bodyLarge, color = Color(tokens.textColor).copy(alpha = 0.85f))
                }

                CmGlassCard {
                    Text("Configuration", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                    Spacer(Modifier.height(8.dp))
                    DetailRow("Colours", "${config.numColors}")
                    DetailRow("Total Tubes", "${config.numTubes} (${config.emptyTubes} empty)")
                    DetailRow("Tube Capacity", "${config.tubeCapacity} balls")
                    DetailRow("Coin Reward", "+${config.coinReward} coins")
                    config.moveLimit?.let { DetailRow("Move Limit", "$it moves") }
                    config.timeLimitSeconds?.let { DetailRow("Time Limit", "${it}s") }
                    DetailRow("3-Star Target", "≤ ${config.starThresholds.threeStarMaxMoves} moves")
                }

                if (best != null) {
                    CmGlassCard {
                        Text("Your Best Record", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                        Spacer(Modifier.height(6.dp))
                        DetailRow("Best Stars", "${best.stars} / 3")
                        DetailRow("Best Moves", "${best.bestMoves}")
                        DetailRow("Best Score", "${best.bestScore}")
                    }
                }

                CmPrimaryButton(
                    text = "Start Level",
                    icon = Icons.Rounded.PlayArrow,
                    onClick = { onPlay(mode, levelId) },
                    modifier = Modifier.fillMaxWidth()
                )
                CmSecondaryButton(
                    text = "Back to Map",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    val tokens = LocalThemeTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor).copy(alpha = 0.7f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = Color(tokens.textColor), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun LevelProgressionScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenLevelMap: (GameMode) -> Unit
) {
    val tokens = LocalThemeTokens.current
    val progressMap by container.gameRepository.observeLevelProgress(GameMode.CLASSIC).collectAsState(initial = emptyMap())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)

    Scaffold(
        topBar = { CmTopBar(title = "Level Progression", onBack = onBack, coins = stats?.coins) },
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
                Difficulty.entries.forEach { tier ->
                    val cap = if (tier == Difficulty.MASTER) 1200 else tier.maxLevel
                    val totalInTier = (cap - tier.minLevel + 1).coerceAtLeast(1)
                    val completedInTier = progressMap.keys.count { it in tier.minLevel..cap }
                    val ratio = (completedInTier.toFloat() / totalInTier.toFloat()).coerceIn(0f, 1f)
                    CmGlassCard(onClick = { onOpenLevelMap(GameMode.CLASSIC) }) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tier.displayName, style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                            Text("$completedInTier / $totalInTier", style = MaterialTheme.typography.labelLarge, color = Color(tokens.secondaryColor))
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color(tokens.progressIndicatorColor)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Levels ${tier.minLevel}–${if (tier == Difficulty.MASTER) "1001+" else tier.maxLevel.toString()}", style = MaterialTheme.typography.labelSmall, color = Color(tokens.textColor).copy(alpha = 0.65f))
                    }
                }
            }
        }
    }
}
