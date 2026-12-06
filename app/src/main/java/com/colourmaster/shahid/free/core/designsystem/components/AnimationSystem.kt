package com.colourmaster.shahid.free.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object CmMotionSpecs {
    val SmoothEase = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    val GentleSpring = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
    val SnappySpring = spring<Float>(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium)
}

@Composable
fun rememberPressScale(
    interactionSource: MutableInteractionSource,
    reducedMotion: Boolean,
    pressedScale: Float = 0.95f
): State<Float> {
    val pressed by interactionSource.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) pressedScale else 1f,
        animationSpec = CmMotionSpecs.SnappySpring,
        label = "cm_press_scale"
    )
}

@Composable
fun GoldenRadialBurst(
    active: Boolean,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active) return

    val burstProgress = remember { Animatable(0f) }
    LaunchedEffect(active, reducedMotion) {
        if (reducedMotion || lowEffects) {
            burstProgress.snapTo(1f)
        } else {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, tween(durationMillis = 750, easing = FastOutSlowInEasing))
        }
    }

    val shimmerPhase = if (!reducedMotion && !lowEffects) {
        val inf = rememberInfiniteTransition(label = "victory_aura")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
            label = "aura_rot"
        )
        p
    } else 0f

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.46f
        val p = burstProgress.value
        val baseRadius = size.minDimension * (0.42f + 0.14f * p)

        // Atmospheric purple-blue glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF7B2CBF).copy(alpha = 0.34f * p),
                    Color(0xFF3A0CA3).copy(alpha = 0.16f * p),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseRadius * 1.45f
            ),
            radius = baseRadius * 1.45f,
            center = Offset(cx, cy)
        )

        // Warm golden center halo behind panel
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD166).copy(alpha = (if (lowEffects) 0.18f else 0.28f) * p),
                    Color(0xFFFF9E00).copy(alpha = 0.10f * p),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = baseRadius * 0.95f
            ),
            radius = baseRadius * 0.95f,
            center = Offset(cx, cy)
        )

        if (!lowEffects) {
            rotate(degrees = shimmerPhase, pivot = Offset(cx, cy)) {
                val rayCount = 10
                for (i in 0 until rayCount) {
                    val angle = (i * (360f / rayCount)) * (PI.toFloat() / 180f)
                    val endR = baseRadius * 0.85f
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFFFFD166).copy(alpha = 0.14f * p), Color.Transparent),
                            start = Offset(cx, cy),
                            end = Offset(cx + cos(angle) * endR, cy + sin(angle) * endR)
                        ),
                        start = Offset(cx, cy),
                        end = Offset(cx + cos(angle) * endR, cy + sin(angle) * endR),
                        strokeWidth = 18f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

@Composable
fun VictoryEmblemMedallion(
    starsEarned: Int,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    size: Dp = 74.dp,
    modifier: Modifier = Modifier
) {
    val haloScale = if (!reducedMotion && !lowEffects) {
        val inf = rememberInfiniteTransition(label = "emblem_halo")
        val s by inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.04f,
            animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "halo_scale"
        )
        s
    } else 1f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val c = Offset(this.size.width / 2f, this.size.height / 2f)

            // Outer golden glow
            if (!lowEffects) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFD166).copy(alpha = 0.42f), Color.Transparent),
                        center = c,
                        radius = r * 1.15f * haloScale
                    ),
                    radius = r * 1.15f * haloScale,
                    center = c
                )
            }

            // Medallion base disc
            val discR = r * 0.84f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFE066), Color(0xFFFFBE0B), Color(0xFFD97706)),
                    start = Offset(c.x - discR, c.y - discR),
                    end = Offset(c.x + discR, c.y + discR)
                ),
                radius = discR,
                center = c
            )

            // Inner purple-gold ring
            drawCircle(
                color = Color(0xFF2D1654),
                radius = discR * 0.78f,
                center = c
            )
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFF3B0), Color(0xFFFFBE0B))
                ),
                radius = discR * 0.82f,
                center = c,
                style = Stroke(width = 3f)
            )

            // Stylized Trophy / Crown silhouette inside medallion
            val crownPath = Path().apply {
                val cw = discR * 0.72f
                val ch = discR * 0.56f
                val left = c.x - cw / 2f
                val bottom = c.y + ch * 0.42f
                val top = c.y - ch * 0.48f
                moveTo(left, bottom)
                lineTo(left - cw * 0.08f, top + ch * 0.16f)
                lineTo(c.x - cw * 0.24f, c.y + ch * 0.04f)
                lineTo(c.x, top)
                lineTo(c.x + cw * 0.24f, c.y + ch * 0.04f)
                lineTo(left + cw * 1.08f, top + ch * 0.16f)
                lineTo(left + cw, bottom)
                close()
            }
            drawPath(
                path = crownPath,
                brush = Brush.verticalGradient(
                    colors = if (starsEarned >= 2) listOf(Color(0xFFFFF3B0), Color(0xFFFFBE0B))
                    else listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))
                )
            )

            // Crown base bar
            drawRoundRect(
                color = Color(0xFFFFD166),
                topLeft = Offset(c.x - discR * 0.36f, c.y + discR * 0.28f),
                size = Size(discR * 0.72f, discR * 0.12f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )

            // Top glass highlight
            drawArc(
                color = Color.White.copy(alpha = 0.45f),
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(c.x - discR * 0.88f, c.y - discR * 0.88f),
                size = Size(discR * 1.76f, discR * 1.76f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun StarSparkleBurst(
    trigger: Boolean,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    modifier: Modifier = Modifier
) {
    if (!trigger || reducedMotion || lowEffects) return

    val anim = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
    }

    val p = anim.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension * 0.68f
        val alpha = (1f - p).coerceIn(0f, 1f)
        val rayCount = 8
        for (i in 0 until rayCount) {
            val angle = (i * (360f / rayCount)) * (PI.toFloat() / 180f)
            val startR = maxR * (0.35f + 0.35f * p)
            val endR = maxR * (0.55f + 0.45f * p)
            drawLine(
                color = Color(0xFFFFE066).copy(alpha = alpha * 0.85f),
                start = Offset(c.x + cos(angle) * startR, c.y + sin(angle) * startR),
                end = Offset(c.x + cos(angle) * endR, c.y + sin(angle) * endR),
                strokeWidth = 3f * (1f - p * 0.5f),
                cap = StrokeCap.Round
            )
        }
    }
}
