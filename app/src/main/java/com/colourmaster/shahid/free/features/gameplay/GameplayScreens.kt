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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.Home
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.components.CmMotionSpecs
import com.colourmaster.shahid.free.core.designsystem.components.GoldenRadialBurst
import com.colourmaster.shahid.free.core.designsystem.components.StarSparkleBurst
import com.colourmaster.shahid.free.core.designsystem.components.VictoryEmblemMedallion
import com.colourmaster.shahid.free.core.designsystem.components.rememberPressScale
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
import com.colourmaster.shahid.free.game.engine.ProgressionManager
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
                                            IconButton(onClick = { container.soundManager.playButton(); vm.pauseGame() }) {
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
                                        CmCoinBadge(coins = animatedCoins, onClick = { container.soundManager.playButton(); onOpenShop() })
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(tokens.surfaceColor),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            IconButton(onClick = {
                                                container.soundManager.playButton()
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
                                onBallLanded = { isTubeComplete ->
                                    if (isTubeComplete) {
                                        container.soundManager.playTubeComplete()
                                    } else {
                                        container.soundManager.playDrop()
                                    }
                                },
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
                        VictoryConfettiOverlay(trigger = gs.status == GameStatus.WON, onConfettiBurst = { container.soundManager.playConfetti() })

                        // Pause Overlay
                        AnimatedVisibility(
                            visible = gs.status == GameStatus.PAUSED,
                            enter = fadeIn() + scaleIn(initialScale = 0.92f)
                        ) {
                            PauseOverlay(
                                onResume = { container.soundManager.playButton(); vm.resumeGame() },
                                onRestart = {
                                    container.soundManager.playButton()
                                    if (settings.confirmRestart) showRestartDialog = true else vm.restartLevel()
                                },
                                onSettings = { container.soundManager.playButton(); onOpenSettings() },
                                onExit = {
                                    container.soundManager.playButton()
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
                                onHapticTap = { container.hapticManager.vibrateLight() },
                                onStarRevealed = { starNum -> container.soundManager.playStar(starNum) },
                                onButtonSound = { container.soundManager.playButton() },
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
                                onRetry = { container.soundManager.playButton(); vm.restartLevel() },
                                onHome = { container.soundManager.playButton(); onExitToHome() }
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
    onHapticTap: () -> Unit,
    onStarRevealed: (Int) -> Unit = {},
    onButtonSound: () -> Unit = {},
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onHome: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    val lowEffects = settings.lowEffectsMode || settings.reducedMotion

    val panelAlpha = remember { Animatable(if (settings.reducedMotion) 1f else 0f) }
    val panelScale = remember { Animatable(if (settings.reducedMotion) 1f else 0.90f) }
    val emblemScale = remember { Animatable(if (settings.reducedMotion) 1f else 0.65f) }
    val titleAlpha = remember { Animatable(if (settings.reducedMotion) 1f else 0f) }
    val starScales = remember { List(3) { Animatable(if (settings.reducedMotion) 1f else 0f) } }
    val starSparkles = remember { List(3) { mutableStateOf(false) } }
    val movesAnim = remember { Animatable(if (settings.reducedMotion) state.movesCount.toFloat() else 0f) }
    val scoreAnim = remember { Animatable(if (settings.reducedMotion) state.score.toFloat() else 0f) }
    val coinsAnim = remember { Animatable(if (settings.reducedMotion) coinsEarned.toFloat() else 0f) }
    val buttonsAlpha = remember { Animatable(if (settings.reducedMotion) 1f else 0f) }
    var actionTaken by remember(state.levelConfig.levelId, state.movesCount) { mutableStateOf(false) }

    LaunchedEffect(state.levelConfig.levelId, state.score, coinsEarned, settings.reducedMotion) {
        if (settings.reducedMotion) {
            panelAlpha.snapTo(1f)
            panelScale.snapTo(1f)
            emblemScale.snapTo(1f)
            titleAlpha.snapTo(1f)
            starScales.forEach { it.snapTo(1f) }
            movesAnim.snapTo(state.movesCount.toFloat())
            scoreAnim.snapTo(state.score.toFloat())
            coinsAnim.snapTo(coinsEarned.toFloat())
            buttonsAlpha.snapTo(1f)
        } else {
            // Stage 2: Panel & Emblem entrance
            panelAlpha.animateTo(1f, tween(220, easing = CmMotionSpecs.SmoothEase))
            panelScale.animateTo(1f, CmMotionSpecs.GentleSpring)
            emblemScale.animateTo(1f, CmMotionSpecs.SnappySpring)

            // Stage 3: Title reveal
            titleAlpha.animateTo(1f, tween(200, easing = CmMotionSpecs.SmoothEase))

            // Stage 4: Sequential 3-Star reveal + golden sparkle + star chime
            starScales.forEachIndexed { idx, anim ->
                delay(95L)
                if (idx < state.starsEarned) {
                    starSparkles[idx].value = true
                    onStarRevealed(idx + 1)
                }
                anim.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 380f))
            }

            // Stage 5: Coordinated stats count-up
            movesAnim.animateTo(state.movesCount.toFloat(), tween(320, easing = CmMotionSpecs.SmoothEase))
            scoreAnim.animateTo(state.score.toFloat(), tween(480, easing = CmMotionSpecs.SmoothEase))
            coinsAnim.animateTo(coinsEarned.toFloat(), tween(380, easing = CmMotionSpecs.SmoothEase))

            // Stage 6: Action buttons entrance
            buttonsAlpha.animateTo(1f, tween(220, easing = CmMotionSpecs.SmoothEase))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0822).copy(alpha = 0.54f))
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        GoldenRadialBurst(
            active = true,
            reducedMotion = settings.reducedMotion,
            lowEffects = lowEffects
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = panelAlpha.value
                        scaleX = panelScale.value
                        scaleY = panelScale.value
                    }
                    .shadow(
                        elevation = if (lowEffects) 8.dp else 22.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color(0xFF9D4EDD),
                        spotColor = Color(0xFFFFBE0B)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF2B1954).copy(alpha = 0.92f),
                                Color(0xFF190E36).copy(alpha = 0.95f)
                            )
                        )
                    )
            ) {
                // Gradient border
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(28.dp),
                    border = BorderStroke(
                        1.6.dp,
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFFFD166).copy(alpha = 0.85f),
                                Color(0xFF9D4EDD).copy(alpha = 0.70f),
                                Color(0xFF00BBF9).copy(alpha = 0.65f)
                            )
                        )
                    ),
                    modifier = Modifier.matchParentSize()
                ) {}

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stage 2: Victory Medallion
                    Box(
                        modifier = Modifier.scale(emblemScale.value),
                        contentAlignment = Alignment.Center
                    ) {
                        VictoryEmblemMedallion(
                            starsEarned = state.starsEarned,
                            reducedMotion = settings.reducedMotion,
                            lowEffects = lowEffects,
                            size = 74.dp
                        )
                    }

                    // Stage 3: Title & Subtitle
                    Column(
                        modifier = Modifier.alpha(titleAlpha.value),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Level ${state.levelConfig.levelId} Completed!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${state.levelConfig.mode.title} • ${state.levelConfig.difficulty.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(tokens.secondaryColor)
                        )
                    }

                    // Stage 4: Sequential 3-Star Rating with Sparkles
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { idx ->
                            val earned = idx < state.starsEarned
                            Box(
                                modifier = Modifier.size(52.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                StarSparkleBurst(
                                    trigger = starSparkles[idx].value,
                                    reducedMotion = settings.reducedMotion,
                                    lowEffects = lowEffects
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (earned) Color(0xFFFFBE0B) else Color.White.copy(alpha = 0.20f),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .scale(starScales[idx].value)
                                )
                            }
                        }
                    }

                    // Stage 5: Glass Stat Cards (Moves / Time / Score)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VictoryStatTile(
                            label = "Moves",
                            value = "${movesAnim.value.toInt()}",
                            modifier = Modifier.weight(1f)
                        )
                        VictoryStatTile(
                            label = "Time",
                            value = DateUtils.formatDuration(state.elapsedSeconds),
                            modifier = Modifier.weight(1f)
                        )
                        VictoryStatTile(
                            label = "Score",
                            value = "${scoreAnim.value.toInt()}",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Coins Earned Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFFFBE0B).copy(alpha = if (coinsEarned > 0) 0.18f else 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (coinsEarned > 0) Color(0xFFFFD166).copy(alpha = 0.75f)
                            else Color.White.copy(alpha = 0.18f)
                        )
                    ) {
                        Text(
                            text = if (coinsEarned > 0) "+${coinsAnim.value.toInt()} Coins Earned" else "Replay Cleared • 0 New Coins",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (coinsEarned > 0) Color(0xFFFFE066) else Color.White.copy(alpha = 0.72f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                        )
                    }

                    // Stage 6: Staggered Action Buttons with double-tap guard
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = buttonsAlpha.value
                                translationY = (1f - buttonsAlpha.value) * 14f
                            },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val hasNextLevel = state.levelConfig.levelId < ProgressionManager.MAX_LEVEL_ID &&
                            state.levelConfig.mode != GameMode.DAILY_CHALLENGE
                        if (hasNextLevel) {
                            val nextInteraction = remember { MutableInteractionSource() }
                            val nextScale by rememberPressScale(nextInteraction, settings.reducedMotion, 0.96f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .scale(nextScale)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF7B2CBF), Color(0xFFE03E8C), Color(0xFFFF6B9E))
                                        )
                                    )
                                    .clickable(
                                        interactionSource = nextInteraction,
                                        indication = null,
                                        enabled = !actionTaken
                                    ) {
                                        actionTaken = true
                                        onHapticTap()
                                        onButtonSound()
                                        onNextLevel()
                                    }
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.5.dp, Color(0xFFFFD166).copy(alpha = 0.8f)),
                                    modifier = Modifier.matchParentSize()
                                ) {}
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Text(
                                        text = "Next Level",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF06D6A0).copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color(0xFF06D6A0).copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (state.levelConfig.mode == GameMode.DAILY_CHALLENGE)
                                        "Today's Challenge Completed!"
                                    else "Final Level Mastered!",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF6EE7B7),
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            VictorySecondaryButton(
                                text = "Replay",
                                icon = Icons.Rounded.Refresh,
                                enabled = !actionTaken,
                                reducedMotion = settings.reducedMotion,
                                onClick = {
                                    actionTaken = true
                                    onHapticTap()
                                    onButtonSound()
                                    onReplay()
                                },
                                modifier = Modifier.weight(1f)
                            )
                            VictorySecondaryButton(
                                text = "Home",
                                icon = Icons.Rounded.Home,
                                enabled = !actionTaken,
                                reducedMotion = settings.reducedMotion,
                                onClick = {
                                    actionTaken = true
                                    onHapticTap()
                                    onButtonSound()
                                    onHome()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VictoryStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.68f))
            Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun VictorySecondaryButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale by rememberPressScale(interactionSource, reducedMotion, 0.95f)
    Surface(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, Color(0xFF9D4EDD).copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.SemiBold)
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
