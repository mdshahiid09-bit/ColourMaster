package com.colourmaster.shahid.free.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.features.customization.TubeSkin
import com.colourmaster.shahid.free.game.models.TubeState
import kotlin.math.roundToInt

@Composable
fun TubeItem(
    tube: TubeState,
    isSelected: Boolean,
    isValidDestination: Boolean,
    isHintSource: Boolean,
    isHintDest: Boolean,
    isComplete: Boolean,
    hideTopBall: Boolean = false,
    landedPulseTrigger: Int = 0,
    invalidShakeTrigger: Int,
    tubeWidth: Dp,
    tubeHeight: Dp,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    val speed = settings.animationSpeedMultiplier.coerceIn(0.5f, 2.0f)

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(invalidShakeTrigger) {
        if (invalidShakeTrigger > 0 && !settings.reducedMotion) {
            val offsets = listOf(-13f, 13f, -9f, 9f, -4f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, tween((34 / speed).toInt().coerceAtLeast(16)))
            }
        }
    }

    // Subtle squash-and-stretch on newly landed ball
    val landSquash = remember { Animatable(0f) }
    LaunchedEffect(landedPulseTrigger) {
        if (landedPulseTrigger > 0 && !settings.reducedMotion) {
            landSquash.snapTo(1f)
            landSquash.animateTo(0f, spring(dampingRatio = 0.48f, stiffness = 420f))
        }
    }

    val liftDp by animateDpAsState(
        targetValue = if (isSelected) (-18).dp else 0.dp,
        animationSpec = if (settings.reducedMotion) tween(0) else spring(dampingRatio = 0.62f, stiffness = 460f),
        label = "ball_lift"
    )

    // Gentle floating bob while selected
    val floatBobDp = if (isSelected && !settings.reducedMotion) {
        val inf = rememberInfiniteTransition(label = "float_bob")
        val bob by inf.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bob_y"
        )
        bob.dp
    } else {
        0.dp
    }

    val tubeScale by animateFloatAsState(
        targetValue = if (isSelected && !settings.reducedMotion) 1.04f else 1.0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 400f),
        label = "tube_scale"
    )

    val ballSize = (tubeWidth - 14.dp).coerceAtLeast(24.dp)

    Box(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .scale(tubeScale)
            .size(width = tubeWidth, height = tubeHeight + 26.dp)
            .pointerInput(tube.id) {
                detectTapGestures(onTap = { onTap() })
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Soft drop shadow beneath tube
        Canvas(
            modifier = Modifier
                .size(width = tubeWidth * 0.86f, height = 10.dp)
                .align(Alignment.BottomCenter)
        ) {
            drawOval(
                color = Color.Black.copy(alpha = if (tokens.isDark) 0.42f else 0.18f),
                topLeft = Offset.Zero,
                size = size
            )
        }

        // Tube Canvas Background & Rim
        Canvas(
            modifier = Modifier
                .padding(bottom = 3.dp)
                .size(width = tubeWidth, height = tubeHeight)
        ) {
            val strokeWidth = when (settings.selectedTubeSkin) {
                TubeSkin.NEON_GLASS -> 4.5f
                TubeSkin.CRYSTAL_GLASS -> 3.8f
                else -> 3.2f
            }

            val borderColor = when {
                isSelected -> Color(tokens.selectionIndicatorColor)
                isHintSource || isHintDest -> Color(tokens.accentColor)
                isValidDestination -> Color(tokens.tubeHighlightColor)
                isComplete -> Color(0xFF06D6A0)
                else -> Color(tokens.tubeBorderColor)
            }

            val glassFill = when (settings.selectedTubeSkin) {
                TubeSkin.CLASSIC_GLASS -> Color(tokens.tubeGlassColor)
                TubeSkin.CRYSTAL_GLASS -> Color.White.copy(alpha = 0.18f)
                TubeSkin.NEON_GLASS -> borderColor.copy(alpha = 0.14f)
                TubeSkin.FROSTED_GLASS -> Color.White.copy(alpha = 0.30f)
                TubeSkin.COLOURED_GLASS -> Color(tokens.primaryColor).copy(alpha = 0.20f)
                TubeSkin.PREMIUM_TRANSPARENT -> Color.White.copy(alpha = 0.11f)
            }

            val w = size.width
            val h = size.height
            val rimHeight = 10f
            val bodyTop = rimHeight
            val cornerR = w / 2.2f

            val tubePath = Path().apply {
                moveTo(4f, bodyTop)
                lineTo(4f, h - cornerR)
                quadraticTo(4f, h, w / 2f, h)
                quadraticTo(w - 4f, h, w - 4f, h - cornerR)
                lineTo(w - 4f, bodyTop)
                close()
            }

            if (isValidDestination || isSelected || isHintDest || isHintSource || isComplete) {
                drawRoundRect(
                    color = borderColor.copy(alpha = if (isComplete) 0.24f else 0.18f),
                    topLeft = Offset(0f, bodyTop - 4f),
                    size = Size(w, h - bodyTop + 4f),
                    cornerRadius = CornerRadius(cornerR, cornerR)
                )
            }

            drawPath(
                path = tubePath,
                brush = Brush.horizontalGradient(
                    listOf(
                        glassFill.copy(alpha = (glassFill.alpha * 1.45f).coerceAtMost(0.58f)),
                        glassFill,
                        glassFill.copy(alpha = (glassFill.alpha * 0.65f))
                    )
                )
            )

            // Primary vertical glass reflection streak
            drawRoundRect(
                color = Color.White.copy(
                    alpha = when (settings.selectedTubeSkin) {
                        TubeSkin.PREMIUM_TRANSPARENT -> 0.36f
                        TubeSkin.CRYSTAL_GLASS -> 0.30f
                        else -> 0.20f
                    }
                ),
                topLeft = Offset(w * 0.15f, bodyTop + 12f),
                size = Size(w * 0.11f, h - cornerR - 20f),
                cornerRadius = CornerRadius(6f, 6f)
            )

            // Secondary subtle right-side edge highlight
            drawRoundRect(
                color = Color.White.copy(alpha = 0.10f),
                topLeft = Offset(w * 0.80f, bodyTop + 18f),
                size = Size(w * 0.05f, h - cornerR - 30f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            drawPath(
                path = tubePath,
                color = borderColor,
                style = Stroke(width = strokeWidth)
            )

            // Top glass rim
            drawRoundRect(
                color = borderColor,
                topLeft = Offset(1f, 2f),
                size = Size(w - 2f, rimHeight),
                cornerRadius = CornerRadius(rimHeight / 2f, rimHeight / 2f),
                style = Stroke(width = strokeWidth)
            )
        }

        // Balls stacked inside tube from bottom to top
        Column(
            modifier = Modifier
                .padding(bottom = 11.dp, top = 12.dp)
                .size(width = tubeWidth, height = tubeHeight),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val ballsReversed = tube.balls.asReversed()
            ballsReversed.forEachIndexed { revIdx, ball ->
                val isTopBall = revIdx == 0
                val extraOffset = if (isTopBall && isSelected) liftDp + floatBobDp else 0.dp
                val squashAmount = if (isTopBall) landSquash.value else 0f
                val sx = 1f + squashAmount * 0.16f
                val sy = 1f - squashAmount * 0.14f
                val hiddenDuringFlight = isTopBall && hideTopBall

                BallGraphic(
                    ball = ball,
                    ballColors = tokens.ballColors,
                    skin = settings.selectedBallSkin,
                    showPattern = settings.ballPatternsEnabled,
                    modifier = Modifier
                        .offset(y = extraOffset)
                        .graphicsLayer {
                            scaleX = sx
                            scaleY = sy
                        }
                        .alpha(if (hiddenDuringFlight) 0f else 1f)
                        .size(ballSize)
                )
                if (revIdx < ballsReversed.lastIndex) {
                    Spacer(Modifier.height(2.dp))
                }
            }
        }

        if (isComplete) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Tube Complete",
                tint = Color(0xFF06D6A0),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(21.dp)
            )
        }
    }
}
