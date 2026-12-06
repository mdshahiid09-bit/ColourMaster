package com.colourmaster.shahid.free.features.home

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colourmaster.shahid.free.core.common.DateUtils
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmCoinBadge
import com.colourmaster.shahid.free.core.designsystem.components.CmEmptyState
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import com.colourmaster.shahid.free.features.customization.PlayerAvatarBadge
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode
import kotlinx.coroutines.launch
import kotlin.math.sin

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
    onOpenLeaderboard: () -> Unit,
    onOpenAvatar: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val activeGame by container.gameRepository.observeActiveGame().collectAsState(initial = null)
    val context = LocalContext.current

    val currentLevel = stats?.highestUnlockedLevel ?: 1
    val currentTier = Difficulty.forLevel(currentLevel)
    val tierCap = if (currentTier == Difficulty.MASTER) 1200 else currentTier.maxLevel
    val tierProgress = ((currentLevel - currentTier.minLevel).toFloat() / (tierCap - currentTier.minLevel + 1).coerceAtLeast(1)).coerceIn(0.05f, 1f)

    // Play button entrance scale
    val entranceScale = remember { Animatable(0.86f) }
    LaunchedEffect(Unit) {
        if (settings.reducedMotion) entranceScale.snapTo(1f)
        else entranceScale.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 320f))
    }

    CmScreenBackground(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. TOP SECTION: Avatar + Name + Level Progress + Coins + Trophy + Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlayerAvatarBadge(
                        avatarIndex = settings.playerAvatarIndex,
                        size = 46.dp,
                        onClick = onOpenAvatar
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = settings.playerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(tokens.textColor),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Level $currentLevel • ${currentTier.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(tokens.secondaryColor)
                        )
                        Spacer(Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { tierProgress },
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(tokens.accentColor),
                            trackColor = Color(tokens.textColor).copy(alpha = 0.16f)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CmCoinBadge(coins = stats?.coins ?: 0, onClick = onOpenWallet)
                        Surface(
                            shape = CircleShape,
                            color = Color(tokens.accentColor),
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenRewards)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Earn Coins",
                                tint = Color(0xFF14161F),
                                modifier = Modifier.padding(3.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(tokens.cardColor).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.35f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        IconButton(onClick = onOpenAchievements) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Achievements",
                                tint = Color(tokens.accentColor),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color(tokens.cardColor).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.35f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        IconButton(onClick = onOpenSettings) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings & Hub",
                                tint = Color(tokens.textColor),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 2. CENTRAL SECTION: 3D Branding + Animated 3D Glass Tubes & Glossy Balls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "COLOUR MASTER",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 31.sp,
                        letterSpacing = 1.5.sp
                    ),
                    color = Color(tokens.textColor),
                    fontWeight = FontWeight.ExtraBold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(tokens.primaryColor).copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color(tokens.secondaryColor).copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "3D BALL SORT PUZZLE",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        color = Color(tokens.secondaryColor),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Home3DTubeShowcase(
                    ballColors = tokens.ballColors,
                    primaryColor = Color(tokens.primaryColor),
                    secondaryColor = Color(tokens.secondaryColor),
                    reducedMotion = settings.reducedMotion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(215.dp)
                )
            }

            // 3. MAIN 3D PLAY BUTTON + Optional Resume Pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(entranceScale.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Premium3DPlayButton(
                    label = "PLAY",
                    subtitle = "Level $currentLevel • ${currentTier.displayName}",
                    reducedMotion = settings.reducedMotion,
                    onClick = onOpenModes
                )

                if (activeGame != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(tokens.cardColor).copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, Color(tokens.secondaryColor).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenContinue)
                    ) {
                        Text(
                            text = "Resume ${activeGame!!.levelConfig.mode.title} #${activeGame!!.levelConfig.levelId} (${activeGame!!.movesCount} moves)",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(tokens.textColor),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // 4. BOTTOM SECTION: Minimal Clean Shortcuts (Daily Reward, Daily Puzzle, Share)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HomeBottomPill(
                    label = "Daily Reward",
                    icon = Icons.Rounded.CardGiftcard,
                    tint = Color(tokens.accentColor),
                    onClick = onOpenRewards,
                    modifier = Modifier.weight(1f)
                )
                HomeBottomPill(
                    label = "Daily Puzzle",
                    icon = Icons.Rounded.CalendarToday,
                    tint = Color(tokens.secondaryColor),
                    onClick = onOpenDailyChallenge,
                    modifier = Modifier.weight(1f)
                )
                HomeBottomPill(
                    label = "Share",
                    icon = Icons.Rounded.Share,
                    tint = Color(tokens.primaryColor),
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "I'm on Level $currentLevel in Colour Master — Ball Sort Puzzle! Try sorting 1000+ colour puzzles offline."
                            )
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Colour Master"))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Home3DTubeShowcase(
    ballColors: List<Long>,
    primaryColor: Color,
    secondaryColor: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val floatPhase = if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "home_3d_tubes")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "tube_bob"
        )
        p
    } else 0f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Glowing 3D neon platform at bottom
        val platY = h * 0.85f
        drawOval(
            brush = Brush.radialGradient(
                listOf(primaryColor.copy(alpha = 0.55f), secondaryColor.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(cx, platY),
                radius = w * 0.46f
            ),
            topLeft = Offset(cx - w * 0.42f, platY - 26f),
            size = Size(w * 0.84f, 52f)
        )
        drawOval(
            color = secondaryColor.copy(alpha = 0.5f),
            topLeft = Offset(cx - w * 0.34f, platY - 12f),
            size = Size(w * 0.68f, 24f),
            style = Stroke(width = 2.5f)
        )

        val tubeW = (w * 0.145f).coerceIn(48f, 76f)
        val tubeH = h * 0.68f
        val spacing = tubeW * 1.38f
        val tubeCenters = listOf(cx - spacing, cx, cx + spacing)
        val tubeStacks = listOf(
            listOf(0, 1, 0),
            listOf(2, 2, 2, 3),
            listOf(1, 0, 1)
        )

        tubeCenters.forEachIndexed { tIdx, tx ->
            val bobY = if (tIdx == 1) sin(floatPhase) * 6f else sin(floatPhase + tIdx * 1.4f) * 4f
            val left = tx - tubeW / 2f
            val top = h * 0.12f + bobY
            val bottom = top + tubeH
            val cornerR = tubeW / 2.2f

            // Tube glass path
            val path = Path().apply {
                moveTo(left, top)
                lineTo(left, bottom - cornerR)
                quadraticTo(left, bottom, tx, bottom)
                quadraticTo(left + tubeW, bottom, left + tubeW, bottom - cornerR)
                lineTo(left + tubeW, top)
                close()
            }

            // Glass body fill
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.16f)
                    ),
                    startX = left,
                    endX = left + tubeW
                )
            )

            // Glossy 3D balls inside tube
            val ballR = tubeW * 0.38f
            val stack = tubeStacks[tIdx]
            stack.forEachIndexed { bIdx, colorIdx ->
                val by = bottom - ballR * 1.25f - bIdx * (ballR * 2.05f)
                val baseC = Color(ballColors[colorIdx % ballColors.size])
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.85f), baseC, baseC.copy(alpha = 0.85f)),
                        center = Offset(tx - ballR * 0.3f, by - ballR * 0.3f),
                        radius = ballR * 1.35f
                    ),
                    radius = ballR,
                    center = Offset(tx, by)
                )
            }

            // Floating top ball above center tube
            if (tIdx == 1) {
                val floatBallY = top - ballR * 1.2f + sin(floatPhase * 1.5f) * 5f
                val floatColor = Color(ballColors[3 % ballColors.size])
                drawCircle(
                    color = floatColor.copy(alpha = 0.35f),
                    radius = ballR * 1.35f,
                    center = Offset(tx, floatBallY)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.9f), floatColor, floatColor.copy(alpha = 0.85f)),
                        center = Offset(tx - ballR * 0.3f, floatBallY - ballR * 0.3f),
                        radius = ballR * 1.35f
                    ),
                    radius = ballR,
                    center = Offset(tx, floatBallY)
                )
            }

            // Specular streak
            drawRoundRect(
                color = Color.White.copy(alpha = 0.30f),
                topLeft = Offset(left + tubeW * 0.16f, top + 12f),
                size = Size(tubeW * 0.11f, tubeH - cornerR - 18f),
                cornerRadius = CornerRadius(6f, 6f)
            )

            // Tube border & rim
            drawPath(path = path, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 3f))
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(left - 3f, top - 6f),
                size = Size(tubeW + 6f, 9f),
                cornerRadius = CornerRadius(5f, 5f),
                style = Stroke(width = 2.5f)
            )
        }
    }
}

@Composable
private fun Premium3DPlayButton(
    label: String,
    subtitle: String,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "play_press"
    )

    val sweepProgress = if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "play_sweep")
        val p by inf.animateFloat(
            initialValue = -0.4f,
            targetValue = 1.4f,
            animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "sweep_x"
        )
        p
    } else -1f

    Box(
        modifier = Modifier
            .fillMaxWidth(0.84f)
            .scale(pressScale)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = Color(0xFFFFBE0B),
                spotColor = Color(0xFFFF4D8D)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF7B2CBF), Color(0xFFFF4D8D), Color(0xFFFF85A1))
                )
            )
            .drawWithContent {
                drawContent()
                if (sweepProgress in 0f..1f) {
                    val x = size.width * sweepProgress
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.35f), Color.Transparent),
                            startX = x - 70f,
                            endX = x + 70f
                        )
                    )
                }
            }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Golden outer rim inside border
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.dp, Color(0xFFFFD166).copy(alpha = 0.85f)),
            modifier = Modifier.matchParentSize()
        ) {}

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
private fun HomeBottomPill(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color(tokens.cardColor).copy(alpha = 0.84f),
        border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(tokens.textColor),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
