package com.colourmaster.shahid.free.features.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.storage.datastore.SettingsDataStore
import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.engine.MoveOutcome
import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode
import com.colourmaster.shahid.free.game.models.GameStatus
import com.colourmaster.shahid.free.game.models.LevelConfig
import com.colourmaster.shahid.free.game.models.StarThresholds
import com.colourmaster.shahid.free.game.models.TubeState
import com.colourmaster.shahid.free.game.ui.GameBoard
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    settingsDataStore: SettingsDataStore,
    onFinished: (Boolean) -> Unit
) {
    val tokens = LocalThemeTokens.current
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }
    var hasNavigated by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(450))
        alpha.animateTo(1f, tween(350))
        delay(650)
        if (!hasNavigated) {
            hasNavigated = true
            val completed = settingsDataStore.readHasCompletedOnboarding()
            onFinished(completed)
        }
    }

    CmScreenBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .scale(scale.value)
                    .alpha(alpha.value),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                Color(tokens.primaryColor).copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
                    val r = size.minDimension * 0.16f
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawCircle(Color(0xFFFF4D6D), radius = r, center = Offset(cx - r * 1.1f, cy + r * 0.7f))
                    drawCircle(Color(0xFFFFBE0B), radius = r, center = Offset(cx + r * 1.1f, cy + r * 0.7f))
                    drawCircle(Color(0xFF06D6A0), radius = r, center = Offset(cx, cy - r * 1.1f))
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "COLOUR MASTER",
                style = MaterialTheme.typography.displaySmall,
                color = Color(tokens.textColor),
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Ball Sort Puzzle",
                style = MaterialTheme.typography.titleMedium,
                color = Color(tokens.secondaryColor)
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    settingsDataStore: SettingsDataStore,
    onContinueToTutorial: () -> Unit,
    onSkipToHome: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val scope = rememberCoroutineScope()
    var page by rememberSaveable { mutableIntStateOf(0) }
    var isCompleting by remember { mutableStateOf(false) }

    val pages = listOf(
        Triple(
            "Sort With Strategy",
            "Tap or drag coloured balls between glass tubes until every tube holds a single pure colour.",
            Icons.Rounded.TouchApp
        ),
        Triple(
            "1000+ Validated Levels",
            "Play Classic, Mystery, Challenge, Time Attack, and deterministic Daily Challenges completely offline.",
            Icons.Rounded.AutoAwesome
        ),
        Triple(
            "Total Theme Studio",
            "Customize every UI and board colour, choose from 12 themes, 8 ball skins, and 6 glass tube styles.",
            Icons.Rounded.Palette
        )
    )

    CmScreenBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    enabled = !isCompleting,
                    onClick = {
                        if (isCompleting) return@TextButton
                        isCompleting = true
                        scope.launch {
                            settingsDataStore.markOnboardingCompleted()
                            onSkipToHome()
                        }
                    }
                ) {
                    Text("Skip", color = Color(tokens.textColor).copy(alpha = 0.75f))
                }
            }

            CmGlassCard(modifier = Modifier.fillMaxWidth()) {
                val (title, body, icon) = pages[page]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(tokens.primaryColor).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color(tokens.primaryColor),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(tokens.textColor),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pages.indices.forEach { i ->
                        Box(
                            modifier = Modifier
                                .size(if (i == page) 24.dp else 8.dp, 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i == page) Color(tokens.primaryColor)
                                    else Color(tokens.textColor).copy(alpha = 0.25f)
                                )
                        )
                    }
                }

                if (page < pages.lastIndex) {
                    CmPrimaryButton(
                        text = "Next",
                        onClick = { page++ },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    CmPrimaryButton(
                        text = "Get Started",
                        icon = Icons.Rounded.PlayArrow,
                        enabled = !isCompleting,
                        onClick = {
                            if (isCompleting) return@CmPrimaryButton
                            isCompleting = true
                            scope.launch {
                                settingsDataStore.markOnboardingCompleted()
                                onSkipToHome()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    CmSecondaryButton(
                        text = "Try Interactive Tutorial",
                        enabled = !isCompleting,
                        onClick = {
                            if (isCompleting) return@CmSecondaryButton
                            isCompleting = true
                            scope.launch {
                                settingsDataStore.markOnboardingCompleted()
                                onContinueToTutorial()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun GameIntroScreen(
    onBack: () -> Unit,
    onStartTutorial: () -> Unit,
    onPlayNow: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    Scaffold(
        topBar = { CmTopBar(title = "Welcome to Colour Master", onBack = onBack) },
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
                    Text("What Makes Colour Master Special", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "• Pure offline puzzle engine with mathematically verified 1000+ levels.\n" +
                            "• 5 distinct game modes: Classic, Mystery, Challenge, Time Attack, and Daily Challenge.\n" +
                            "• 7 smart boosters powered by a real puzzle solver.\n" +
                            "• Full Theme Studio with HEX, RGB, HSL pickers & JSON sharing.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                }
                CmPrimaryButton(text = "Interactive How-to-Play", onClick = onStartTutorial, modifier = Modifier.fillMaxWidth())
                CmSecondaryButton(text = "Jump Into Classic Mode", onClick = onPlayNow, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
fun TutorialScreen(
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val sampleConfig = remember {
        LevelConfig(
            levelId = 0,
            mode = GameMode.CLASSIC,
            difficulty = Difficulty.BEGINNER,
            numColors = 2,
            numTubes = 3,
            tubeCapacity = 4,
            emptyTubes = 1,
            initialTubes = listOf(
                TubeState(0, 4, listOf(BallItem(0), BallItem(0), BallItem(1), BallItem(0))),
                TubeState(1, 4, listOf(BallItem(1), BallItem(1), BallItem(0), BallItem(1))),
                TubeState(2, 4, emptyList())
            ),
            targetObjective = "Sort both colours into their own tubes.",
            coinReward = 0,
            starThresholds = StarThresholds(6, 10)
        )
    }

    var state by remember { mutableStateOf(BallSortEngine.createInitialState(sampleConfig)) }
    var feedback by remember { mutableStateOf("Tap Tube 1 or Tube 2 to lift the top ball, then tap the empty tube.") }
    var shakeIdx by remember { mutableStateOf<Int?>(null) }
    var shakeCount by remember { mutableIntStateOf(0) }

    fun handleTap(idx: Int) {
        if (state.status != GameStatus.PLAYING) return
        val selected = state.selectedTubeIndex
        if (selected == null) {
            if (state.tubes[idx].balls.isNotEmpty()) {
                state = state.copy(selectedTubeIndex = idx)
                feedback = "Great! Now tap a matching colour or an empty tube."
            }
        } else if (selected == idx) {
            state = state.copy(selectedTubeIndex = null)
        } else {
            when (val res = BallSortEngine.applyMove(state, selected, idx)) {
                is MoveOutcome.Success -> {
                    state = res.newState
                    feedback = if (state.status == GameStatus.WON) {
                        "Sorted! You mastered the basics."
                    } else {
                        "Nice move! Keep sorting until each tube holds one colour."
                    }
                }
                is MoveOutcome.Failure -> {
                    shakeIdx = idx
                    shakeCount++
                    state = state.copy(selectedTubeIndex = null)
                    feedback = res.reason.message
                }
            }
        }
    }

    Scaffold(
        topBar = { CmTopBar(title = "How to Play", onBack = onBack) },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CmGlassCard {
                    Text("Rules", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "1. Only the top ball of a tube can move.\n" +
                            "2. Place a ball into an empty tube or onto the same colour.\n" +
                            "3. A tube cannot hold more than 4 balls.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = feedback,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(tokens.accentColor)
                    )
                }

                GameBoard(
                    gameState = state,
                    invalidShakeTubeIndex = shakeIdx,
                    invalidShakeCounter = shakeCount,
                    onTubeTap = ::handleTap,
                    onDragMove = { from, to ->
                        state = state.copy(selectedTubeIndex = from)
                        handleTap(to)
                    },
                    modifier = Modifier.weight(1f)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CmSecondaryButton(
                        text = "Reset",
                        onClick = {
                            state = BallSortEngine.createInitialState(sampleConfig)
                            feedback = "Tap a tube to pick up its top ball."
                        },
                        modifier = Modifier.weight(1f)
                    )
                    CmPrimaryButton(
                        text = if (state.status == GameStatus.WON) "Start Playing!" else "Done",
                        icon = Icons.Rounded.CheckCircle,
                        onClick = onFinish,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionsScreen(onBack: () -> Unit) {
    val tokens = LocalThemeTokens.current
    Scaffold(
        topBar = { CmTopBar(title = "Permissions & Privacy", onBack = onBack) },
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
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(tokens.primaryColor))
                        Text("Zero Intrusive Permissions", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Colour Master does not request camera, location, contacts, microphone, or storage permissions. All game saves, themes, and statistics remain locally on your device.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(tokens.textColor).copy(alpha = 0.85f)
                    )
                }
                CmGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Vibration, contentDescription = null, tint = Color(tokens.secondaryColor))
                        Text("Vibration (Haptic Feedback)", style = MaterialTheme.typography.titleMedium, color = Color(tokens.textColor))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Used solely for optional tactile feedback on valid moves, invalid moves, and level victories. You can disable or adjust intensity anytime in Haptic Settings.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(tokens.textColor).copy(alpha = 0.82f)
                    )
                }
            }
        }
    }
}
