package com.colourmaster.shahid.free.features.gameplay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.colourmaster.shahid.free.core.common.DateUtils
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmCoinBadge
import com.colourmaster.shahid.free.core.designsystem.components.CmConfirmDialog
import com.colourmaster.shahid.free.core.designsystem.components.CmErrorState
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmLoadingState
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.game.models.BoosterType
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.models.GameState
import com.colourmaster.shahid.free.game.models.GameStatus
import com.colourmaster.shahid.free.game.ui.GameBoard
import com.colourmaster.shahid.free.game.ui.VictoryConfettiOverlay
import kotlinx.coroutines.delay

@Composable
fun GameplayScreen(
    container: AppContainer,
    mode: GameMode,
    levelId: Int,
    resumeSaved: Boolean,
    onExitToHome: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val vm: GameplayViewModel = viewModel(
        factory = GameplayViewModel.Factory(container, mode, levelId, resumeSaved)
    )
    val uiState by vm.uiState.collectAsState()
    val boosters by vm.boosters.collectAsState()
    val stats by vm.stats.collectAsState()
    val settings by vm.settings.collectAsState()
    val tokens = LocalThemeTokens.current

    val snackbarHostState = remember { SnackbarHostState() }
    var showRestartDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showUndoDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                vm.pauseGame()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        vm.events.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val animatedCoins by animateIntAsState(
        targetValue = stats?.coins ?: 0,
        animationSpec = tween(400),
        label = "hud_coins"
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(mode = mode, modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> CmLoadingState("Preparing level...")
                uiState.errorMessage != null -> CmErrorState(uiState.errorMessage!!, onRetry = vm::restartLevel)
                uiState.gameState != null -> {
                    val gs = uiState.gameState!!
                    val animatedScore by animateIntAsState(
                        targetValue = gs.score,
                        animationSpec = tween(350),
                        label = "hud_score"
                    )

                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Redesigned Glassmorphic Top HUD
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color(tokens.cardColor).copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.3f)),
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(tokens.surfaceColor),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            IconButton(onClick = { vm.pauseGame() }) {
                                                Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = Color(tokens.textColor), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = "${gs.levelConfig.mode.title} #${gs.levelConfig.levelId}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color(tokens.textColor),
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(tokens.secondaryColor).copy(alpha = 0.18f)
                                            ) {
                                                Text(
                                                    text = gs.levelConfig.difficulty.displayName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(tokens.secondaryColor),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        CmCoinBadge(coins = animatedCoins, onClick = onOpenShop)
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(tokens.surfaceColor),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            IconButton(onClick = {
                                                if (settings.confirmRestart) showRestartDialog = true else vm.restartLevel()
                                            }) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = "Restart", tint = Color(tokens.textColor), modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Stats Strip (Moves / Timer / Animated Score)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (settings.showMoveCounter) {
                                    val moveText = gs.levelConfig.moveLimit?.let { "${gs.movesCount} / $it" } ?: "${gs.movesCount}"
                                    HudChip("Moves", moveText, Icons.Rounded.TrendingUp, Modifier.weight(1f))
                                }
                                if (settings.showTimer) {
                                    val timeText = gs.remainingSeconds?.let { DateUtils.formatDuration(it) }
                                        ?: DateUtils.formatDuration(gs.elapsedSeconds)
                                    val label = if (gs.levelConfig.timeLimitSeconds != null) "Left" else "Time"
                                    HudChip(label, timeText, Icons.Rounded.Timer, Modifier.weight(1f))
                                }
                                HudChip("Score", "$animatedScore", Icons.Rounded.Star, Modifier.weight(1f))
                            }

                            // Main Puzzle Board
                            GameBoard(
                                gameState = gs,
                                invalidShakeTubeIndex = uiState.invalidShakeTubeIndex,
                                invalidShakeCounter = uiState.invalidShakeCounter,
                                onTubeTap = vm::onTubeTap,
                                onDragMove = vm::onDragMove,
                                modifier = Modifier.weight(1f)
                            )

                            // Upgraded Booster Bar
                            val boosterList = if (settings.leftHandedMode) BoosterType.entries.reversed() else BoosterType.entries
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                boosterList.forEach { booster ->
                                    val count = boosters[booster] ?: 0
                                    BoosterButton(
                                        booster = booster,
                                        count = count,
                                        onClick = {
                                            if (booster == BoosterType.UNDO && settings.undoConfirmation && gs.canUndo) {
                                                showUndoDialog = true
                                            } else {
                                                vm.useBooster(booster)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // Confetti Overlay
                        VictoryConfettiOverlay(trigger = gs.status == GameStatus.WON)

                        // Pause Overlay
                        AnimatedVisibility(
                            visible = gs.status == GameStatus.PAUSED,
                            enter = fadeIn() + scaleIn(initialScale = 0.92f)
                        ) {
                            PauseOverlay(
                                onResume = vm::resumeGame,
                                onRestart = {
                                    if (settings.confirmRestart) showRestartDialog = true else vm.restartLevel()
                                },
                                onSettings = onOpenSettings,
                                onExit = {
                                    if (settings.confirmExit) showExitDialog = true else onExitToHome()
                                }
                            )
                        }

                        // Level Completed Overlay
                        AnimatedVisibility(
                            visible = gs.status == GameStatus.WON,
                            enter = fadeIn() + scaleIn(initialScale = 0.88f)
                        ) {
                            LevelCompletedOverlay(
                                state = gs,
                                coinsEarned = uiState.coinsEarnedOnWin,
                                onNextLevel = vm::loadNextLevel,
                                onReplay = vm::restartLevel,
                                onHome = onExitToHome
                            )
                        }

                        // Level Failed Overlay
                        AnimatedVisibility(
                            visible = gs.status == GameStatus.FAILED_MOVES || gs.status == GameStatus.FAILED_TIME,
                            enter = fadeIn() + scaleIn(initialScale = 0.9f)
                        ) {
                            LevelFailedOverlay(
                                state = gs,
                                onRetry = vm::restartLevel,
                                onHome = onExitToHome
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRestartDialog) {
        CmConfirmDialog(
            title = "Restart Level?",
            message = "Your current moves on this level will be reset to the starting layout.",
            confirmText = "Restart",
            onConfirm = {
                showRestartDialog = false
                vm.restartLevel()
            },
            onDismiss = { showRestartDialog = false }
        )
    }

    if (showExitDialog) {
        CmConfirmDialog(
            title = "Exit to Home?",
            message = "Your current progress is auto-saved so you can continue anytime.",
            confirmText = "Exit",
            onConfirm = {
                showExitDialog = false
                onExitToHome()
            },
            onDismiss = { showExitDialog = false }
        )
    }

    if (showUndoDialog) {
        CmConfirmDialog(
            title = "Undo Last Move?",
            message = "This will use 1 Undo booster to revert your last move.",
            confirmText = "Undo",
            onConfirm = {
                showUndoDialog = false
                vm.useBooster(BoosterType.UNDO)
            },
            onDismiss = { showUndoDialog = false }
        )
    }
}

@Composable
private fun HudChip(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    val tokens = LocalThemeTokens.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(tokens.cardColor).copy(alpha = 0.85f),
        border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(tokens.secondaryColor), modifier = Modifier.size(16.dp))
            Spacer(Modifier.size(5.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = Color(tokens.textColor).copy(alpha = 0.65f))
                Text(value, style = MaterialTheme.typography.titleSmall, color = Color(tokens.textColor), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BoosterButton(
    booster: BoosterType,
    count: Int,
    onClick: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed && !settings.reducedMotion) 0.92f else 1f,
        animationSpec = spring(),
        label = "booster_scale"
    )
    val icon: ImageVector = when (booster) {
        BoosterType.HINT -> Icons.Rounded.Lightbulb
        BoosterType.UNDO -> Icons.AutoMirrored.Rounded.Undo
        BoosterType.EXTRA_TUBE -> Icons.Rounded.AddCircleOutline
        BoosterType.SHUFFLE -> Icons.Rounded.Shuffle
        BoosterType.REMOVE_BALL -> Icons.Rounded.DeleteOutline
        BoosterType.REVEAL_BALL -> Icons.Rounded.Visibility
        BoosterType.AUTO_SORT -> Icons.Rounded.AutoFixHigh
    }
    val available = count > 0

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(tokens.cardColor).copy(alpha = if (available) 0.95f else 0.62f),
        border = BorderStroke(
            1.dp,
            if (available) Color(tokens.primaryColor).copy(alpha = 0.45f)
            else Color(tokens.textColor).copy(alpha = 0.15f)
        ),
        shadowElevation = if (available) 4.dp else 0.dp,
        modifier = Modifier
            .scale(scale)
            .alpha(if (available) 1f else 0.72f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (available) 0.08f else 0.02f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 13.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = if (available) Color(tokens.primaryColor) else Color(0xFFE63946),
                        contentColor = Color.White
                    ) {
                        Text(if (available) "$count" else "${booster.coinCost}c")
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = booster.title,
                    tint = if (available) Color(tokens.textColor) else Color(tokens.textColor).copy(alpha = 0.6f),
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(booster.shortLabel, style = MaterialTheme.typography.labelSmall, color = Color(tokens.textColor))
        }
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onExit: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.70f))
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CmGlassCard {
            Text("Game Paused", style = MaterialTheme.typography.headlineMedium, color = Color(tokens.textColor))
            Spacer(Modifier.height(16.dp))
            CmPrimaryButton("Resume", icon = Icons.Rounded.PlayArrow, onClick = onResume, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            CmSecondaryButton("Restart Level", icon = Icons.Rounded.Refresh, onClick = onRestart, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            CmSecondaryButton("Settings", onClick = onSettings, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            CmSecondaryButton("Exit to Home", onClick = onExit, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun LevelCompletedOverlay(
    state: GameState,
    coinsEarned: Int,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onHome: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    val starScales = remember { List(3) { Animatable(0f) } }
    val scoreAnim = remember { Animatable(0f) }
    val coinsAnim = remember { Animatable(0f) }

    LaunchedEffect(state.levelConfig.levelId, state.score, coinsEarned) {
        if (settings.reducedMotion) {
            starScales.forEach { it.snapTo(1f) }
            scoreAnim.snapTo(state.score.toFloat())
            coinsAnim.snapTo(coinsEarned.toFloat())
        } else {
            starScales.forEachIndexed { idx, anim ->
                delay(140L * idx)
                anim.animateTo(1f, spring(dampingRatio = 0.52f, stiffness = 360f))
            }
            scoreAnim.animateTo(state.score.toFloat(), tween(650))
            coinsAnim.animateTo(coinsEarned.toFloat(), tween(500))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CmGlassCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Level ${state.levelConfig.levelId} Cleared!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(tokens.textColor),
                    fontWeight = FontWeight.ExtraBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(3) { idx ->
                        val earned = idx < state.starsEarned
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (earned) Color(0xFFFFBE0B) else Color(tokens.textColor).copy(alpha = 0.2f),
                            modifier = Modifier
                                .size(44.dp)
                                .scale(starScales[idx].value)
                        )
                    }
                }
                Text(
                    "Moves: ${state.movesCount}  •  Time: ${DateUtils.formatDuration(state.elapsedSeconds)}  •  Score: ${scoreAnim.value.toInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(tokens.textColor).copy(alpha = 0.88f),
                    fontWeight = FontWeight.Medium
                )
                if (coinsEarned > 0) {
                    CmCoinBadge(coins = coinsAnim.value.toInt())
                }
                Spacer(Modifier.height(4.dp))
                CmPrimaryButton("Next Level", icon = Icons.Rounded.PlayArrow, onClick = onNextLevel, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    CmSecondaryButton("Replay", onClick = onReplay, modifier = Modifier.weight(1f))
                    CmSecondaryButton("Home", onClick = onHome, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun LevelFailedOverlay(
    state: GameState,
    onRetry: () -> Unit,
    onHome: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val reason = if (state.status == GameStatus.FAILED_TIME) "Time Expired!" else "Out of Moves!"
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .systemBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CmGlassCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(reason, style = MaterialTheme.typography.headlineMedium, color = Color(0xFFFF5A79))
                Text(
                    "Don't give up! Try again or use a booster on your next run.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(tokens.textColor).copy(alpha = 0.85f)
                )
                CmPrimaryButton("Try Again", icon = Icons.Rounded.Refresh, onClick = onRetry, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton("Back to Home", onClick = onHome, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
