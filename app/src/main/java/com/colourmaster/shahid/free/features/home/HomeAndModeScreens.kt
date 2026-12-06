package com.colourmaster.shahid.free.features.home

import android.content.Intent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colourmaster.shahid.free.core.common.DateUtils
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmCoinBadge
import com.colourmaster.shahid.free.core.designsystem.components.CmEmptyState
import com.colourmaster.shahid.free.core.designsystem.components.CmGlassCard
import com.colourmaster.shahid.free.core.designsystem.components.CmMotionSpecs
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmScreenBackground
import com.colourmaster.shahid.free.core.designsystem.components.CmSecondaryButton
import com.colourmaster.shahid.free.core.designsystem.components.CmTopBar
import com.colourmaster.shahid.free.core.designsystem.components.rememberPressScale
import com.colourmaster.shahid.free.core.di.AppContainer
import com.colourmaster.shahid.free.core.storage.datastore.AppSettings
import com.colourmaster.shahid.free.features.customization.PlayerAvatarBadge
import com.colourmaster.shahid.free.game.models.Difficulty
import com.colourmaster.shahid.free.game.models.GameMode
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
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
    val rewardClaims by container.economyRepository.observeRewardClaims().collectAsState(initial = emptySet())
    val context = LocalContext.current

    val todayKey = remember { "daily_login:${DateUtils.todayKey()}" }
    val dailyRewardAvailable = todayKey !in rewardClaims

    val currentLevel = stats?.highestUnlockedLevel ?: 1
    val currentTier = Difficulty.forLevel(currentLevel)
    val tierCap = if (currentTier == Difficulty.MASTER) 1200 else currentTier.maxLevel
    val rawTierProgress = ((currentLevel - currentTier.minLevel).toFloat() / (tierCap - currentTier.minLevel + 1).coerceAtLeast(1)).coerceIn(0.06f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = rawTierProgress,
        animationSpec = if (settings.reducedMotion) tween(0) else tween(700, easing = CmMotionSpecs.SmoothEase),
        label = "home_tier_progress"
    )
    val animatedCoins by animateIntAsState(
        targetValue = stats?.coins ?: 0,
        animationSpec = if (settings.reducedMotion) tween(0) else tween(550, easing = CmMotionSpecs.SmoothEase),
        label = "home_coins"
    )

    // Coordinated Home entrance
    val headerAlpha = remember { Animatable(if (settings.reducedMotion) 1f else 0f) }
    val showcaseScale = remember { Animatable(if (settings.reducedMotion) 1f else 0.92f) }
    val playScale = remember { Animatable(if (settings.reducedMotion) 1f else 0.88f) }

    LaunchedEffect(settings.reducedMotion) {
        if (settings.reducedMotion) {
            headerAlpha.snapTo(1f)
            showcaseScale.snapTo(1f)
            playScale.snapTo(1f)
        } else {
            launch { headerAlpha.animateTo(1f, tween(360, easing = CmMotionSpecs.SmoothEase)) }
            launch { showcaseScale.animateTo(1f, CmMotionSpecs.GentleSpring) }
            launch { playScale.animateTo(1f, CmMotionSpecs.SnappySpring) }
        }
    }

    val lowEffects = settings.lowEffectsMode || settings.reducedMotion

    CmScreenBackground(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            val isCompactHeight = maxHeight < 640.dp
            val showcaseHeight = (maxHeight * 0.31f).coerceIn(170.dp, 240.dp)
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (isCompactHeight) Modifier.verticalScroll(scrollState) else Modifier)
                    .heightIn(min = maxHeight)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. TOP PLAYER HEADER
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = headerAlpha.value
                            translationY = (1f - headerAlpha.value) * -18f
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .drawBehind {
                                    if (!lowEffects) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                listOf(Color(tokens.secondaryColor).copy(alpha = 0.42f), Color.Transparent)
                                            ),
                                            radius = size.minDimension * 0.65f
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            PlayerAvatarBadge(
                                avatarIndex = settings.playerAvatarIndex,
                                size = 46.dp,
                                onClick = {
                                    container.hapticManager.vibrateLight()
                                    container.soundManager.playButton()
                                    onOpenAvatar()
                                }
                            )
                        }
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
                                color = Color(tokens.secondaryColor),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth(0.86f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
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
                            CmCoinBadge(
                                coins = animatedCoins,
                                onClick = {
                                    container.hapticManager.vibrateLight()
                                    container.soundManager.playButton()
                                    onOpenWallet()
                                }
                            )
                            HomeHeaderIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = "Earn Coins",
                                containerColor = Color(tokens.accentColor),
                                iconTint = Color(0xFF14161F),
                                borderColor = Color.Transparent,
                                sizeDp = 26,
                                iconSizeDp = 17,
                                reducedMotion = settings.reducedMotion,
                                onClick = {
                                    container.hapticManager.vibrateLight()
                                    container.soundManager.playButton()
                                    onOpenRewards()
                                },
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }

                        HomeHeaderIconButton(
                            icon = Icons.Rounded.EmojiEvents,
                            contentDescription = "Achievements",
                            containerColor = Color(tokens.cardColor).copy(alpha = 0.88f),
                            iconTint = Color(tokens.accentColor),
                            borderColor = Color(tokens.primaryColor).copy(alpha = 0.4f),
                            sizeDp = 38,
                            iconSizeDp = 20,
                            reducedMotion = settings.reducedMotion,
                            onClick = {
                                container.hapticManager.vibrateLight()
                                container.soundManager.playButton()
                                onOpenAchievements()
                            }
                        )

                        HomeHeaderIconButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = "Settings & Hub",
                            containerColor = Color(tokens.cardColor).copy(alpha = 0.88f),
                            iconTint = Color(tokens.textColor),
                            borderColor = Color(tokens.primaryColor).copy(alpha = 0.4f),
                            sizeDp = 38,
                            iconSizeDp = 20,
                            reducedMotion = settings.reducedMotion,
                            onClick = {
                                container.hapticManager.vibrateLight()
                                container.soundManager.playButton()
                                onOpenSettings()
                            }
                        )
                    }
                }

                // 2. CENTRAL 3D GAME SHOWCASE
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            scaleX = showcaseScale.value
                            scaleY = showcaseScale.value
                            alpha = headerAlpha.value
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "COLOUR MASTER",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 31.sp,
                            letterSpacing = 1.6.sp
                        ),
                        color = Color(tokens.textColor),
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(tokens.primaryColor).copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, Color(tokens.secondaryColor).copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "3D BALL SORT PUZZLE",
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                            color = Color(tokens.secondaryColor),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(Modifier.height(6.dp))

                    Home3DTubeShowcase(
                        ballColors = tokens.ballColors,
                        primaryColor = Color(tokens.primaryColor),
                        secondaryColor = Color(tokens.secondaryColor),
                        accentColor = Color(tokens.accentColor),
                        reducedMotion = settings.reducedMotion,
                        lowEffects = lowEffects,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(showcaseHeight)
                    )
                }

                // 3. PREMIUM 3D PLAY BUTTON + OPTIONAL RESUME PILL
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(playScale.value),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Premium3DPlayButton(
                        label = "PLAY",
                        subtitle = "Level $currentLevel • ${currentTier.displayName}",
                        reducedMotion = settings.reducedMotion,
                        lowEffects = lowEffects,
                        onClick = {
                            container.hapticManager.vibrateLight()
                            container.soundManager.playButton()
                            onOpenModes()
                        }
                    )

                    if (activeGame != null) {
                        val resumeInteraction = remember { MutableInteractionSource() }
                        val resumeScale by rememberPressScale(resumeInteraction, settings.reducedMotion, 0.96f)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(tokens.cardColor).copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, Color(tokens.secondaryColor).copy(alpha = 0.55f)),
                            modifier = Modifier
                                .scale(resumeScale)
                                .clip(RoundedCornerShape(50))
                                .clickable(
                                    interactionSource = resumeInteraction,
                                    indication = null,
                                    onClick = {
                                        container.hapticManager.vibrateLight()
                                        container.soundManager.playLevelStart()
                                        onOpenContinue()
                                    }
                                )
                        ) {
                            Text(
                                text = "Resume ${activeGame!!.levelConfig.mode.title} #${activeGame!!.levelConfig.levelId} (${activeGame!!.movesCount} moves)",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(tokens.textColor),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                // 4. BOTTOM MINIMAL NAVIGATION
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeBottomPill(
                        label = "Daily Reward",
                        icon = Icons.Rounded.CardGiftcard,
                        tint = Color(tokens.accentColor),
                        showBadge = dailyRewardAvailable,
                        badgeColor = Color(0xFFFFBE0B),
                        reducedMotion = settings.reducedMotion,
                        onClick = {
                            container.hapticManager.vibrateLight()
                            container.soundManager.playButton()
                            onOpenRewards()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HomeBottomPill(
                        label = "Daily Puzzle",
                        icon = Icons.Rounded.CalendarToday,
                        tint = Color(tokens.secondaryColor),
                        showBadge = false,
                        badgeColor = Color(tokens.secondaryColor),
                        reducedMotion = settings.reducedMotion,
                        onClick = {
                            container.hapticManager.vibrateLight()
                            container.soundManager.playButton()
                            onOpenDailyChallenge()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HomeBottomPill(
                        label = "Share",
                        icon = Icons.Rounded.Share,
                        tint = Color(tokens.primaryColor),
                        showBadge = false,
                        badgeColor = Color(tokens.primaryColor),
                        reducedMotion = settings.reducedMotion,
                        onClick = {
                            container.hapticManager.vibrateLight()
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
}

@Composable
private fun HomeHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    iconTint: Color,
    borderColor: Color,
    sizeDp: Int,
    iconSizeDp: Int,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val scale by rememberPressScale(interactionSource, reducedMotion, 0.90f)
    Surface(
        shape = CircleShape,
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
        modifier = modifier
            .size(sizeDp.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSizeDp.dp)
            )
        }
    }
}

@Composable
private fun Home3DTubeShowcase(
    ballColors: List<Long>,
    primaryColor: Color,
    secondaryColor: Color,
    accentColor: Color,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    modifier: Modifier = Modifier
) {
    val floatPhase = if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "home_3d_tubes")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing), RepeatMode.Restart),
            label = "tube_bob"
        )
        p
    } else 0f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Soft background atmospheric glow behind showcase
        if (!lowEffects) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.24f), secondaryColor.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(cx, h * 0.52f),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(cx, h * 0.52f)
            )
        }

        // Illuminated 3D neon platform at bottom
        val platY = h * 0.87f
        drawOval(
            brush = Brush.radialGradient(
                listOf(primaryColor.copy(alpha = 0.55f), secondaryColor.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(cx, platY),
                radius = w * 0.44f
            ),
            topLeft = Offset(cx - w * 0.40f, platY - 24f),
            size = Size(w * 0.80f, 48f)
        )
        drawOval(
            color = secondaryColor.copy(alpha = 0.55f),
            topLeft = Offset(cx - w * 0.32f, platY - 11f),
            size = Size(w * 0.64f, 22f),
            style = Stroke(width = 2.4f)
        )
        drawOval(
            color = Color.White.copy(alpha = 0.24f),
            topLeft = Offset(cx - w * 0.24f, platY - 7f),
            size = Size(w * 0.48f, 14f),
            style = Stroke(width = 1.4f)
        )

        // Tube geometry safely padded below top edge so floating ball never clips
        val tubeW = (w * 0.142f).coerceIn(44f, 70f)
        val tubeH = h * 0.56f
        val spacing = tubeW * 1.42f
        val tubeCenters = listOf(cx - spacing, cx, cx + spacing)
        val tubeStacks = listOf(
            listOf(0, 1, 0),
            listOf(2, 2, 2),
            listOf(1, 0, 1)
        )

        tubeCenters.forEachIndexed { tIdx, tx ->
            val bobY = if (tIdx == 1) sin(floatPhase) * 4.5f else sin(floatPhase + tIdx * 1.6f) * 3f
            val left = tx - tubeW / 2f
            val top = h * 0.25f + bobY
            val bottom = top + tubeH
            val cornerR = tubeW / 2.2f

            // Ambient shadow on platform under each tube
            drawOval(
                color = Color.Black.copy(alpha = 0.36f),
                topLeft = Offset(tx - tubeW * 0.45f, platY - 6f),
                size = Size(tubeW * 0.90f, 12f)
            )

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
                        Color.White.copy(alpha = 0.07f),
                        Color.White.copy(alpha = 0.16f)
                    ),
                    startX = left,
                    endX = left + tubeW
                )
            )

            // Glossy 3D balls inside tube
            val ballR = tubeW * 0.37f
            val stack = tubeStacks[tIdx]
            stack.forEachIndexed { bIdx, colorIdx ->
                val by = bottom - ballR * 1.25f - bIdx * (ballR * 2.04f)
                val baseC = Color(ballColors[colorIdx % ballColors.size])
                // Ball ambient shadow
                drawCircle(
                    color = Color.Black.copy(alpha = 0.22f),
                    radius = ballR * 0.92f,
                    center = Offset(tx, by + ballR * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.85f), baseC, baseC.copy(alpha = 0.82f)),
                        center = Offset(tx - ballR * 0.30f, by - ballR * 0.30f),
                        radius = ballR * 1.35f
                    ),
                    radius = ballR,
                    center = Offset(tx, by)
                )
                // Crisp specular dot
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = ballR * 0.22f,
                    center = Offset(tx - ballR * 0.32f, by - ballR * 0.35f)
                )
            }

            // Floating ball above center tube (safely inside bounds)
            if (tIdx == 1) {
                val floatBallY = top - ballR * 1.35f + sin(floatPhase * 1.4f) * 4.5f
                val floatColor = Color(ballColors[3 % ballColors.size])
                if (!lowEffects) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(floatColor.copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(tx, floatBallY),
                            radius = ballR * 1.75f
                        ),
                        radius = ballR * 1.75f,
                        center = Offset(tx, floatBallY)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.92f), floatColor, floatColor.copy(alpha = 0.84f)),
                        center = Offset(tx - ballR * 0.30f, floatBallY - ballR * 0.30f),
                        radius = ballR * 1.35f
                    ),
                    radius = ballR,
                    center = Offset(tx, floatBallY)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.68f),
                    radius = ballR * 0.24f,
                    center = Offset(tx - ballR * 0.32f, floatBallY - ballR * 0.35f)
                )
            }

            // Primary + secondary glass specular streaks
            drawRoundRect(
                color = Color.White.copy(alpha = 0.32f),
                topLeft = Offset(left + tubeW * 0.16f, top + 12f),
                size = Size(tubeW * 0.10f, tubeH - cornerR - 18f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.12f),
                topLeft = Offset(left + tubeW * 0.80f, top + 18f),
                size = Size(tubeW * 0.05f, tubeH - cornerR - 26f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Tube border & rim
            drawPath(path = path, color = Color.White.copy(alpha = 0.68f), style = Stroke(width = 2.8f))
            drawRoundRect(
                color = Color.White.copy(alpha = 0.88f),
                topLeft = Offset(left - 3f, top - 5f),
                size = Size(tubeW + 6f, 8.5f),
                cornerRadius = CornerRadius(4.5f, 4.5f),
                style = Stroke(width = 2.4f)
            )
        }

        // Subtle drifting light orbs around showcase
        if (!lowEffects) {
            val orbOffsets = listOf(
                Triple(0.18f, 0.32f, accentColor),
                Triple(0.84f, 0.38f, secondaryColor),
                Triple(0.24f, 0.72f, primaryColor),
                Triple(0.78f, 0.70f, accentColor)
            )
            orbOffsets.forEachIndexed { idx, (ox, oy, c) ->
                val dx = cos(floatPhase + idx * 1.7f) * 8f
                val dy = sin(floatPhase + idx * 1.3f) * 6f
                val pos = Offset(w * ox + dx, h * oy + dy)
                drawCircle(
                    color = c.copy(alpha = 0.55f),
                    radius = 3.5f,
                    center = pos
                )
            }
        }
    }
}

@Composable
private fun Premium3DPlayButton(
    label: String,
    subtitle: String,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale by rememberPressScale(interactionSource, reducedMotion, 0.95f)

    // Gentle idle breathing + occasional diagonal sheen sweep
    val breatheScale: Float
    val sweepProgress: Float
    if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "play_3d_anim")
        val b by inf.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.016f,
            animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "play_breathe"
        )
        val s by inf.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.65f,
            animationSpec = infiniteRepeatable(tween(3600, easing = FastOutSlowInEasing), RepeatMode.Restart),
            label = "play_sheen"
        )
        breatheScale = b
        sweepProgress = s
    } else {
        breatheScale = 1f
        sweepProgress = -1f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth(0.84f)
            .scale(pressScale * breatheScale)
            .shadow(
                elevation = if (lowEffects) 8.dp else 18.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = Color(0xFFFFBE0B),
                spotColor = Color(0xFFFF4D8D)
            )
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF7B2CBF), Color(0xFFE03E8C), Color(0xFFFF6B9E))
                )
            )
            .drawWithContent {
                drawContent()
                // Top glossy 3D highlight band
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.48f
                    ),
                    cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx()),
                    size = Size(size.width, size.height * 0.48f)
                )
                // Controlled angled glass sheen sweep
                if (!lowEffects && sweepProgress in 0f..1.15f) {
                    val x = size.width * sweepProgress
                    val slant = size.height * 0.45f
                    val sheenPath = Path().apply {
                        moveTo(x - 28f, 0f)
                        lineTo(x + 28f, 0f)
                        lineTo(x + 28f - slant, size.height)
                        lineTo(x - 28f - slant, size.height)
                        close()
                    }
                    drawPath(
                        path = sheenPath,
                        brush = Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.24f), Color.Transparent),
                            startX = x - slant - 28f,
                            endX = x + 28f
                        )
                    )
                }
            }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 15.dp, horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Golden gradient inner rim
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(30.dp),
            border = BorderStroke(
                2.dp,
                Brush.linearGradient(listOf(Color(0xFFFFE066), Color(0xFFFF9E00), Color(0xFFFFE066)))
            ),
            modifier = Modifier.matchParentSize()
        ) {}

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
            Spacer(Modifier.size(8.dp))
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.headlineSmall.copy(letterSpacing = 1.2.sp),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.90f)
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
    showBadge: Boolean,
    badgeColor: Color,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale by rememberPressScale(interactionSource, reducedMotion, 0.94f)

    Surface(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(18.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color(tokens.cardColor).copy(alpha = 0.86f),
        border = BorderStroke(1.dp, Color(tokens.primaryColor).copy(alpha = 0.28f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 6.dp),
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
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 7.dp, end = 9.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(badgeColor)
                )
            }
        }
    }
}

private data class ModeCardPalette(
    val bgTop: Color,
    val bgBottom: Color,
    val borderStart: Color,
    val borderEnd: Color,
    val bannerColor: Color,
    val buttonColor: Color
)

private fun paletteForMode(mode: GameMode): ModeCardPalette = when (mode) {
    GameMode.CLASSIC -> ModeCardPalette(
        bgTop = Color(0xFF1E3A8A),
        bgBottom = Color(0xFF0F172A),
        borderStart = Color(0xFF60A5FA),
        borderEnd = Color(0xFF38BDF8),
        bannerColor = Color(0xFF2563EB),
        buttonColor = Color(0xFF3B82F6)
    )
    GameMode.MYSTERY -> ModeCardPalette(
        bgTop = Color(0xFF581C87),
        bgBottom = Color(0xFF1E1B4B),
        borderStart = Color(0xFFC084FC),
        borderEnd = Color(0xFF22D3EE),
        bannerColor = Color(0xFF7E22CE),
        buttonColor = Color(0xFF9333EA)
    )
    GameMode.CHALLENGE -> ModeCardPalette(
        bgTop = Color(0xFF065F46),
        bgBottom = Color(0xFF064E3B),
        borderStart = Color(0xFF6EE7B7),
        borderEnd = Color(0xFF10B981),
        bannerColor = Color(0xFF059669),
        buttonColor = Color(0xFF10B981)
    )
    GameMode.TIME_ATTACK -> ModeCardPalette(
        bgTop = Color(0xFF9A3412),
        bgBottom = Color(0xFF451A03),
        borderStart = Color(0xFFFDE047),
        borderEnd = Color(0xFFF97316),
        bannerColor = Color(0xFFEA580C),
        buttonColor = Color(0xFFF59E0B)
    )
    GameMode.DAILY_CHALLENGE -> ModeCardPalette(
        bgTop = Color(0xFF0F766E),
        bgBottom = Color(0xFF1E1B4B),
        borderStart = Color(0xFFF472B6),
        borderEnd = Color(0xFF22D3EE),
        bannerColor = Color(0xFF0D9488),
        buttonColor = Color(0xFFEC4899)
    )
}

@Composable
fun ModeSelectionScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenLevelMap: (GameMode) -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenWallet: () -> Unit
) {
    val stats by container.gameRepository.observeStats().collectAsState(initial = null)
    val settings by container.settingsDataStore.settingsFlow.collectAsState(initial = AppSettings())
    val lowEffects = settings.lowEffectsMode || settings.reducedMotion

    val orderedModes = remember {
        listOf(
            GameMode.CLASSIC,
            GameMode.MYSTERY,
            GameMode.CHALLENGE,
            GameMode.TIME_ATTACK,
            GameMode.DAILY_CHALLENGE
        )
    }

    Scaffold(
        topBar = {
            CmTopBar(
                title = "Game Modes",
                onBack = {
                    container.hapticManager.vibrateLight()
                    container.soundManager.playButton()
                    onBack()
                },
                coins = stats?.coins,
                onCoinsClick = {
                    container.hapticManager.vibrateLight()
                    container.soundManager.playButton()
                    onOpenWallet()
                }
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        CmScreenBackground(modifier = Modifier.fillMaxSize().padding(padding)) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
            ) {
                val columns = if (maxWidth < 340.dp) 2 else 3
                val rows = remember(orderedModes, columns) { orderedModes.chunked(columns) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rows.forEachIndexed { rowIdx, rowModes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowModes.forEachIndexed { colIdx, mode ->
                                val globalIdx = rowIdx * columns + colIdx
                                ModeGridCard(
                                    mode = mode,
                                    index = globalIdx,
                                    reducedMotion = settings.reducedMotion,
                                    lowEffects = lowEffects,
                                    onClick = {
                                        container.hapticManager.vibrateLight()
                                        container.soundManager.playButton()
                                        if (mode == GameMode.DAILY_CHALLENGE) onOpenDailyChallenge()
                                        else onOpenLevelMap(mode)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            // Leave remaining grid slot(s) empty — zero fake modes
                            val emptySlots = columns - rowModes.size
                            repeat(emptySlots) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeGridCard(
    mode: GameMode,
    index: Int,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = remember(mode) { paletteForMode(mode) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale by rememberPressScale(interactionSource, reducedMotion, 0.95f)

    val entranceAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val entranceScale = remember { Animatable(if (reducedMotion) 1f else 0.90f) }

    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            entranceAlpha.snapTo(1f)
            entranceScale.snapTo(1f)
        } else {
            kotlinx.coroutines.delay(index * 55L)
            launch { entranceAlpha.animateTo(1f, tween(240, easing = CmMotionSpecs.SmoothEase)) }
            launch { entranceScale.animateTo(1f, CmMotionSpecs.GentleSpring) }
        }
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = entranceAlpha.value
                scaleX = entranceScale.value * pressScale
                scaleY = entranceScale.value * pressScale
            }
            .shadow(
                elevation = if (lowEffects) 4.dp else 12.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = palette.borderStart,
                spotColor = palette.borderEnd
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(palette.bgTop.copy(alpha = 0.94f), palette.bgBottom.copy(alpha = 0.96f))))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        // Glass border
        Surface(
            color = Color.Transparent,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(
                1.5.dp,
                Brush.linearGradient(listOf(palette.borderStart.copy(alpha = 0.85f), palette.borderEnd.copy(alpha = 0.70f)))
            ),
            modifier = Modifier.matchParentSize()
        ) {}

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ModeIllustrationCanvas(
                mode = mode,
                reducedMotion = reducedMotion,
                lowEffects = lowEffects,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            )

            // Mode Title Banner
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.bannerColor,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp)
                )
            }

            // Subtitle
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Short description
            Text(
                text = mode.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(27.dp)
            )

            // Play Arrow Circle
            Surface(
                shape = CircleShape,
                color = palette.buttonColor,
                border = BorderStroke(1.4.dp, Color.White.copy(alpha = 0.75f)),
                modifier = Modifier.size(30.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Play ${mode.title}",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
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
