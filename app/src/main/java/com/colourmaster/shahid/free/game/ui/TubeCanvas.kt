package com.colourmaster.shahid.free.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
    invalidShakeTrigger: Int,
    tubeWidth: Dp,
    tubeHeight: Dp,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(invalidShakeTrigger) {
        if (invalidShakeTrigger > 0 && !settings.reducedMotion) {
            val offsets = listOf(-12f, 12f, -8f, 8f, -4f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, tween(38))
            }
        }
    }

    val liftDp by animateDpAsState(
        targetValue = if (isSelected) (-14).dp else 0.dp,
        animationSpec = if (settings.reducedMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "ball_lift"
    )

    val ballSize = (tubeWidth - 14.dp).coerceAtLeast(24.dp)

    Box(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .size(width = tubeWidth, height = tubeHeight + 22.dp)
            .pointerInput(tube.id) {
                detectTapGestures(onTap = { onTap() })
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        // Tube Canvas Background & Rim
        Canvas(
            modifier = Modifier
                .size(width = tubeWidth, height = tubeHeight)
        ) {
            val strokeWidth = when (tokens.let { settings.selectedTubeSkin }) {
                TubeSkin.NEON_GLASS -> 4.5f
                TubeSkin.CRYSTAL_GLASS -> 3.5f
                else -> 3f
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
                TubeSkin.CRYSTAL_GLASS -> Color.White.copy(alpha = 0.16f)
                TubeSkin.NEON_GLASS -> borderColor.copy(alpha = 0.12f)
                TubeSkin.FROSTED_GLASS -> Color.White.copy(alpha = 0.28f)
                TubeSkin.COLOURED_GLASS -> Color(tokens.primaryColor).copy(alpha = 0.18f)
                TubeSkin.PREMIUM_TRANSPARENT -> Color.White.copy(alpha = 0.10f)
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

            if (isValidDestination || isSelected || isHintDest || isHintSource) {
                drawRoundRect(
                    color = borderColor.copy(alpha = 0.18f),
                    topLeft = Offset(0f, bodyTop - 4f),
                    size = Size(w, h - bodyTop + 4f),
                    cornerRadius = CornerRadius(cornerR, cornerR)
                )
            }

            drawPath(
                path = tubePath,
                brush = Brush.horizontalGradient(
                    listOf(
                        glassFill.copy(alpha = (glassFill.alpha * 1.4f).coerceAtMost(0.55f)),
                        glassFill,
                        glassFill.copy(alpha = (glassFill.alpha * 0.7f))
                    )
                )
            )

            // Vertical glass reflection stripe
            drawRoundRect(
                color = Color.White.copy(
                    alpha = when (settings.selectedTubeSkin) {
                        TubeSkin.PREMIUM_TRANSPARENT -> 0.32f
                        TubeSkin.CRYSTAL_GLASS -> 0.28f
                        else -> 0.18f
                    }
                ),
                topLeft = Offset(w * 0.16f, bodyTop + 12f),
                size = Size(w * 0.11f, h - cornerR - 20f),
                cornerRadius = CornerRadius(6f, 6f)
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
                .size(width = tubeWidth, height = tubeHeight)
                .padding(bottom = 8.dp, top = 12.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val ballsReversed = tube.balls.asReversed()
            ballsReversed.forEachIndexed { revIdx, ball ->
                val isTopBall = revIdx == 0
                val extraOffset = if (isTopBall && isSelected) liftDp else 0.dp
                BallGraphic(
                    ball = ball,
                    ballColors = tokens.ballColors,
                    skin = settings.selectedBallSkin,
                    showPattern = settings.ballPatternsEnabled,
                    modifier = Modifier
                        .offset(y = extraOffset)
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
                    .size(20.dp)
            )
        }
    }
}
