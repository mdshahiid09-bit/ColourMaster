package com.colourmaster.shahid.free.features.levels

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmMotionSpecs
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.designsystem.components.rememberPressScale
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.engine.ProgressionManager
import com.colourmaster.shahid.free.game.generator.LevelGenerator
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.models.TubeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LevelMapScreen(
    container: AppContainer,
    mode: GameMode,
    onBack: () -> Unit,
    onSelectLevel: (GameMode, Int) -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val progressMap by container.gameRepository.observeLevelProgress(mode).collectAsState(initial = emptyMap())
    val highestUnlocked by container.gameRepository.observeHighestUnlocked(mode).collectAsState(initial = 1)

    val tiers = Difficulty.entries
    var selectedTierIndex by remember { mutableIntStateOf(0) }
    val selectedTier = tiers[selectedTierIndex]
    val startId = selectedTier.minLevel
    val endId = if (selectedTier == Difficulty.MASTER) ProgressionManager.MAX_LEVEL_ID else selectedTier.maxLevel
    val levelIds = remember(startId, endId) { (startId..endId).toList() }

    Scaffold(
        topBar = {
            CmTopBar(
                title = "${mode.title} Levels",
                subtitle = "${selectedTier.displayName} ($startId–$endId) • Unlocked: $highestUnlocked",
                onBack = {
                    container.hapticManager.vibrateLight()
                    container.soundManager.playButton()
                    onBack()
                },
                coins = stats?.coins
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(mode = mode, modifier = Modifier.fillMaxSize().padding(padding)) {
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
                            onClick = {
                                container.hapticManager.vibrateLight()
                                container.soundManager.playTab()
                                selectedTierIndex = idx
                            },
                            label = { Text(tier.displayName) }
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 80.dp),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(levelIds, key = { it }) { id ->
                        val isUnlocked = id <= highestUnlocked
                        val progress = progressMap[id]
                        val isCompleted = progress != null
                        val isCurrent = isUnlocked && !isCompleted && id == highestUnlocked
                        val stars = progress?.stars ?: 0

                        val interaction = remember { MutableInteractionSource() }
                        val pressScale by rememberPressScale(interaction, settings.reducedMotion, 0.94f)

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                isCompleted -> Color(tokens.cardColor).copy(alpha = 0.95f)
                                isCurrent -> Color(tokens.primaryColor).copy(alpha = 0.28f)
                                isUnlocked -> Color(tokens.cardColor).copy(alpha = 0.90f)
                                else -> Color(tokens.surfaceColor).copy(alpha = 0.48f)
                            },
                            border = BorderStroke(
                                width = if (isCurrent || isCompleted) 1.6.dp else 1.dp,
                                color = when {
                                    isCompleted -> Color(0xFFFFD166).copy(alpha = 0.85f)
                                    isCurrent -> Color(tokens.secondaryColor)
                                    isUnlocked -> Color(tokens.primaryColor).copy(alpha = 0.45f)
                                    else -> Color(tokens.textColor).copy(alpha = 0.12f)
                                }
                            ),
                            modifier = Modifier
                                .scale(if (isUnlocked) pressScale else 1f)
                                .alpha(if (isUnlocked) 1f else 0.72f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    enabled = isUnlocked
                                ) {
                                    if (isUnlocked) {
                                        container.hapticManager.vibrateLight()
                                        container.soundManager.playButton()
                                        onSelectLevel(mode, id)
                                    }
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isUnlocked) {
                                        Text(
                                            text = "$id",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(tokens.textColor),
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        if (isCurrent) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(tokens.secondaryColor).copy(alpha = 0.22f)
                                            ) {
                                                Text(
                                                    text = "PLAY",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    color = Color(tokens.secondaryColor),
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                                )
                                            }
                                        } else {
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                repeat(3) { s ->
                                                    Icon(
                                                        imageVector = Icons.Rounded.Star,
                                                        contentDescription = null,
                                                        tint = if (s < stars) Color(0xFFFFBE0B) else Color(tokens.textColor).copy(alpha = 0.20f),
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Locked",
                                            tint = Color(tokens.textColor).copy(alpha = 0.42f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "$id",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(tokens.textColor).copy(alpha = 0.45f),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Lv ${id - 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = Color(tokens.textColor).copy(alpha = 0.35f)
                                        )
                                    }
                                }

                                if (isCompleted) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Completed",
                                        tint = Color(0xFF06D6A0),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(13.dp)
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
    val settings = LocalAppSettings.current
    val lowEffects = settings.lowEffectsMode || settings.reducedMotion
    val progressMap by container.gameRepository.observeLevelProgress(mode).collectAsState(initial = emptyMap())
    val highestUnlocked by container.gameRepository.observeHighestUnlocked(mode).collectAsState(initial = 1)

    val isUnlocked = levelId in 1..ProgressionManager.MAX_LEVEL_ID && levelId <= highestUnlocked
    val config = remember(mode, levelId) { LevelGenerator.generateLevel(levelId.coerceIn(1, ProgressionManager.MAX_LEVEL_ID), mode) }
    val previewState = remember(mode, levelId) { BallSortEngine.createInitialState(config) }
    val best = progressMap[levelId]

    var isStarting by remember(mode, levelId) { mutableStateOf(false) }

    // Staggered entrance animations
    val heroAlpha = remember { Animatable(if (settings.reducedMotion) 1f else 0f) }
    val configAlpha = remember { Animatable(if (settings.reducedMotion) 1f else 0f) }
    val previewAlpha = remember { Animatable(if (settings.reducedMotion) 1f else 0f) }

    LaunchedEffect(mode, levelId, settings.reducedMotion) {
        if (settings.reducedMotion) {
            heroAlpha.snapTo(1f)
            configAlpha.snapTo(1f)
            previewAlpha.snapTo(1f)
        } else {
            launch { heroAlpha.animateTo(1f, tween(260, easing = CmMotionSpecs.SmoothEase)) }
            delay(70L)
            launch { configAlpha.animateTo(1f, tween(260, easing = CmMotionSpecs.SmoothEase)) }
            delay(70L)
            launch { previewAlpha.animateTo(1f, tween(260, easing = CmMotionSpecs.SmoothEase)) }
        }
    }

    val isMystery = mode == GameMode.MYSTERY

    CmScreenBackground(mode = mode, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            // 1. PREMIUM COMPACT HEADER
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val backInteraction = remember { MutableInteractionSource() }
                    val backScale by rememberPressScale(backInteraction, settings.reducedMotion, 0.90f)
                    Surface(
                        shape = CircleShape,
                        color = Color(tokens.cardColor).copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .size(40.dp)
                            .scale(backScale)
                            .clip(CircleShape)
                            .clickable(interactionSource = backInteraction, indication = null) {
                                container.hapticManager.vibrateLight()
                                onBack()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(tokens.textColor),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isMystery) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF22D3EE),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "${mode.title} #$levelId",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(tokens.textColor),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = (if (isMystery) Color(0xFF9D4EDD) else Color(tokens.secondaryColor)).copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, (if (isMystery) Color(0xFF22D3EE) else Color(tokens.secondaryColor)).copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = config.difficulty.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMystery) Color(0xFF67E8F9) else Color(tokens.secondaryColor),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Locked level guard banner
                if (!isUnlocked) {
                    CmGlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = Color(0xFFFF5A79),
                                modifier = Modifier.size(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Level $levelId is Locked",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFFF5A79),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = ProgressionManager.unlockRequirementMessage(levelId),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(tokens.textColor).copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // 2. HERO CARD (3D Mystery Showcase or Mode Objective)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = heroAlpha.value
                            translationY = (1f - heroAlpha.value) * 18f
                        }
                        .shadow(
                            elevation = if (lowEffects) 4.dp else 14.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = Color(0xFF9D4EDD),
                            spotColor = Color(0xFF22D3EE)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.verticalGradient(
                                if (isMystery) listOf(Color(0xFF2A145A).copy(alpha = 0.92f), Color(0xFF150C34).copy(alpha = 0.95f))
                                else listOf(Color(tokens.cardColor).copy(alpha = 0.92f), Color(tokens.surfaceColor).copy(alpha = 0.95f))
                            )
                        )
                ) {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(
                            1.4.dp,
                            Brush.linearGradient(
                                if (isMystery) listOf(Color(0xFFC084FC).copy(alpha = 0.8f), Color(0xFF22D3EE).copy(alpha = 0.7f))
                                else listOf(Color(tokens.primaryColor).copy(alpha = 0.7f), Color(tokens.secondaryColor).copy(alpha = 0.6f))
                            )
                        ),
                        modifier = Modifier.matchParentSize()
                    ) {}

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isMystery) {
                            MysteryHeroTubeCanvas(
                                ballColors = tokens.ballColors,
                                reducedMotion = settings.reducedMotion,
                                lowEffects = lowEffects,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            )
                        }
                        Text(
                            text = if (isMystery) "Mystery Mode • Hidden Layers" else "${mode.title} • ${config.difficulty.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isMystery) Color(0xFF67E8F9) else Color(tokens.secondaryColor),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = config.targetObjective,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.90f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 3. LEVEL CONFIGURATION MINI-STAT GRID (Actual Data)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = configAlpha.value
                            translationY = (1f - configAlpha.value) * 16f
                        },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Level Configuration",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(tokens.textColor),
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConfigMiniTile("Colours", "${config.numColors}", Icons.Rounded.Palette, Color(0xFF38BDF8), Modifier.weight(1f))
                        ConfigMiniTile("Total Tubes", "${config.numTubes}", Icons.Rounded.ViewColumn, Color(0xFFC084FC), Modifier.weight(1f))
                        ConfigMiniTile("Empty Tubes", "${config.emptyTubes}", Icons.Rounded.GridView, Color(0xFF6EE7B7), Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ConfigMiniTile("Capacity", "${config.tubeCapacity} balls", Icons.Rounded.Layers, Color(0xFF93C5FD), Modifier.weight(1f))
                        ConfigMiniTile("Coin Reward", "+${config.coinReward}", Icons.Rounded.MonetizationOn, Color(0xFFFFBE0B), Modifier.weight(1f))
                        ConfigMiniTile("3-Star Target", "≤ ${config.starThresholds.threeStarMaxMoves}", Icons.Rounded.Star, Color(0xFFFFD166), Modifier.weight(1f))
                    }
                    if (config.moveLimit != null || config.timeLimitSeconds != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            config.moveLimit?.let {
                                ConfigMiniTile("Move Limit", "$it moves", Icons.Rounded.Layers, Color(0xFF34D399), Modifier.weight(1f))
                            }
                            config.timeLimitSeconds?.let {
                                ConfigMiniTile("Time Limit", "${it}s", Icons.Rounded.AutoAwesome, Color(0xFFFBBF24), Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 4. ACTUAL LEVEL PUZZLE PREVIEW
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = previewAlpha.value
                            translationY = (1f - previewAlpha.value) * 16f
                        },
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isMystery) "Mystery Board Preview" else "Board Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(tokens.textColor),
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(tokens.cardColor).copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        PuzzlePreviewCanvas(
                            tubes = previewState.tubes,
                            ballColors = tokens.ballColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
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

                // 5. PREMIUM START LEVEL + BACK TO MAP BUTTONS
                val startInteraction = remember { MutableInteractionSource() }
                val startScale by rememberPressScale(startInteraction, settings.reducedMotion, 0.96f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(if (isUnlocked) startScale else 1f)
                        .alpha(if (isUnlocked) 1f else 0.45f)
                        .shadow(
                            elevation = if (isUnlocked && !lowEffects) 14.dp else 0.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = Color(0xFFFFBE0B),
                            spotColor = Color(0xFFFF4D8D)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF7B2CBF), Color(0xFFE03E8C), Color(0xFFFF6B9E))
                            )
                        )
                        .clickable(
                            interactionSource = startInteraction,
                            indication = null,
                            enabled = isUnlocked && !isStarting
                        ) {
                            if (isUnlocked && !isStarting) {
                                isStarting = true
                                container.hapticManager.vibrateLight()
                                container.soundManager.playLevelStart()
                                onPlay(mode, levelId)
                            }
                        }
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.6.dp, Color(0xFFFFD166).copy(alpha = 0.85f)),
                        modifier = Modifier.matchParentSize()
                    ) {}
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = if (isUnlocked) "Start Level" else "Locked",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                CmSecondaryButton(
                    text = "Back to Map",
                    onClick = {
                        container.hapticManager.vibrateLight()
                        container.soundManager.playButton()
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ConfigMiniTile(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(tokens.cardColor).copy(alpha = 0.86f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = Color(tokens.textColor),
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color(tokens.textColor).copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MysteryHeroTubeCanvas(
    ballColors: List<Long>,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    modifier: Modifier = Modifier
) {
    val phase = if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "mystery_hero")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "mystery_bob"
        )
        p
    } else 0f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        if (!lowEffects) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF9D4EDD).copy(alpha = 0.42f), Color(0xFF22D3EE).copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(cx, h * 0.52f),
                    radius = w * 0.38f
                ),
                radius = w * 0.38f,
                center = Offset(cx, h * 0.52f)
            )
        }

        val tw = (w * 0.13f).coerceIn(36f, 54f)
        val th = h * 0.60f
        val gap = tw * 1.45f
        val centers = listOf(cx - gap, cx, cx + gap)

        centers.forEachIndexed { idx, tx ->
            val bob = sin(phase + idx * 1.5f) * 3.5f
            val left = tx - tw / 2f
            val top = h * 0.24f + bob
            val bottom = top + th
            val cornerR = tw / 2.2f

            val path = Path().apply {
                moveTo(left, top)
                lineTo(left, bottom - cornerR)
                quadraticTo(left, bottom, tx, bottom)
                quadraticTo(left + tw, bottom, left + tw, bottom - cornerR)
                lineTo(left + tw, top)
                close()
            }

            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.16f)),
                    startX = left,
                    endX = left + tw
                )
            )

            val ballR = tw * 0.36f
            // Hidden bottom balls + visible top ball
            for (b in 0..2) {
                val by = bottom - ballR * 1.22f - b * (ballR * 2.02f)
                val isHidden = b < 2
                if (isHidden) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))),
                        radius = ballR,
                        center = Offset(tx, by)
                    )
                    drawCircle(
                        color = Color(0xFF22D3EE).copy(alpha = 0.4f),
                        radius = ballR - 1f,
                        center = Offset(tx, by),
                        style = Stroke(width = 1.4f)
                    )
                } else {
                    val c = Color(ballColors[(idx + 1) % ballColors.size])
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.85f), c, c.copy(alpha = 0.82f)),
                            center = Offset(tx - ballR * 0.3f, by - ballR * 0.3f),
                            radius = ballR * 1.3f
                        ),
                        radius = ballR,
                        center = Offset(tx, by)
                    )
                }
            }

            if (idx == 1) {
                // Floating '?' badge above center tube
                val qy = top - ballR * 1.1f + sin(phase * 1.3f) * 3f
                drawCircle(color = Color(0xFF7E22CE), radius = ballR * 0.95f, center = Offset(tx, qy))
                drawCircle(color = Color(0xFF22D3EE), radius = ballR * 0.95f, center = Offset(tx, qy), style = Stroke(width = 2f))
                drawQuestionMark(Offset(tx, qy), ballR * 0.52f)
            }

            drawPath(path = path, color = Color(0xFF67E8F9).copy(alpha = 0.72f), style = Stroke(width = 2.4f))
        }
    }
}

private fun DrawScope.drawQuestionMark(center: Offset, r: Float) {
    val qTop = center.y - r * 0.75f
    val path = Path().apply {
        moveTo(center.x - r * 0.42f, qTop + r * 0.35f)
        cubicTo(
            center.x - r * 0.42f, qTop - r * 0.12f,
            center.x + r * 0.48f, qTop - r * 0.12f,
            center.x + r * 0.42f, qTop + r * 0.40f
        )
        cubicTo(
            center.x + r * 0.38f, qTop + r * 0.70f,
            center.x, qTop + r * 0.72f,
            center.x, qTop + r * 1.02f
        )
    }
    drawPath(path, color = Color.White, style = Stroke(width = (r * 0.32f).coerceAtLeast(2.2f), cap = StrokeCap.Round))
    drawCircle(color = Color.White, radius = (r * 0.18f).coerceAtLeast(1.8f), center = Offset(center.x, center.y + r * 0.65f))
}

@Composable
private fun PuzzlePreviewCanvas(
    tubes: List<TubeState>,
    ballColors: List<Long>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = tubes.size.coerceAtLeast(1)
        val slotW = size.width / count
        val tw = (slotW * 0.62f).coerceIn(18f, 36f)
        val th = size.height * 0.86f
        val top = (size.height - th) / 2f

        tubes.forEachIndexed { idx, tube ->
            val cx = slotW * idx + slotW / 2f
            val left = cx - tw / 2f
            val bottom = top + th
            val cornerR = tw / 2.2f

            val path = Path().apply {
                moveTo(left, top)
                lineTo(left, bottom - cornerR)
                quadraticTo(left, bottom, cx, bottom)
                quadraticTo(left + tw, bottom, left + tw, bottom - cornerR)
                lineTo(left + tw, top)
                close()
            }
            drawPath(path = path, color = Color.White.copy(alpha = 0.08f))

            val cap = tube.capacity.coerceAtLeast(1)
            val ballR = (tw * 0.35f).coerceAtMost((th * 0.78f) / (cap * 2.15f))
            tube.balls.forEachIndexed { bIdx, ball ->
                val by = bottom - ballR * 1.25f - bIdx * (ballR * 2.08f)
                if (ball.isHidden) {
                    drawCircle(color = Color(0xFF334155), radius = ballR, center = Offset(cx, by))
                    drawCircle(color = Color(0xFF67E8F9).copy(alpha = 0.45f), radius = ballR, center = Offset(cx, by), style = Stroke(width = 1.2f))
                } else {
                    val c = Color(ballColors[ball.colorId.mod(ballColors.size)])
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color.White.copy(alpha = 0.75f), c, c.copy(alpha = 0.85f)),
                            center = Offset(cx - ballR * 0.25f, by - ballR * 0.25f),
                            radius = ballR * 1.3f
                        ),
                        radius = ballR,
                        center = Offset(cx, by)
                    )
                }
            }
            drawPath(path = path, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.8f))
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
                    val cap = if (tier == Difficulty.MASTER) ProgressionManager.MAX_LEVEL_ID else tier.maxLevel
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
