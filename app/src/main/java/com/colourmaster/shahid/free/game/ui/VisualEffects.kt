package com.colourmaster.shahid.free.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.game.models.GameMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientOrb(
    val baseX: Float,
    val baseY: Float,
    val radiusRatio: Float,
    val phaseOffset: Float,
    val colorIndex: Int
)

private data class AmbientDust(
    val x: Float,
    val y: Float,
    val speedY: Float,
    val radius: Float,
    val alpha: Float
)

@Composable
fun AmbientBackgroundLayer(
    mode: GameMode? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current

    val modeTint = when (mode) {
        GameMode.MYSTERY -> Color(0xFF9D4EDD)
        GameMode.CHALLENGE -> Color(0xFFFF4D6D)
        GameMode.TIME_ATTACK -> Color(0xFF00BBF9)
        GameMode.DAILY_CHALLENGE -> Color(0xFF06D6A0)
        else -> Color(tokens.primaryColor)
    }

    val orbs = remember {
        listOf(
            AmbientOrb(0.2f, 0.22f, 0.36f, 0f, 0),
            AmbientOrb(0.82f, 0.34f, 0.30f, 2.1f, 1),
            AmbientOrb(0.45f, 0.78f, 0.42f, 4.2f, 2)
        )
    }
    val dust = remember {
        val rng = Random(101)
        List(18) {
            AmbientDust(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                speedY = 0.04f + rng.nextFloat() * 0.06f,
                radius = 2f + rng.nextFloat() * 3.5f,
                alpha = 0.12f + rng.nextFloat() * 0.22f
            )
        }
    }

    val animate = settings.backgroundEffectsEnabled && !settings.reducedMotion && !settings.lowEffectsMode
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "ambient_bg")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bg_phase"
        )
        p
    } else {
        0f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Base multi-layer gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(
                    Color(tokens.backgroundColor),
                    Color(tokens.surfaceColor),
                    Color(tokens.backgroundColor)
                )
            )
        )

        if (!settings.backgroundEffectsEnabled) return@Canvas

        val intensity = settings.animationIntensity.coerceIn(0.3f, 1.5f)
        val orbColors = listOf(
            modeTint.copy(alpha = 0.16f * intensity.coerceAtMost(1.2f)),
            Color(tokens.secondaryColor).copy(alpha = 0.13f * intensity.coerceAtMost(1.2f)),
            Color(tokens.accentColor).copy(alpha = 0.10f * intensity.coerceAtMost(1.2f))
        )

        orbs.forEach { orb ->
            val dx = sin(phase + orb.phaseOffset) * size.width * 0.05f
            val dy = cos(phase + orb.phaseOffset) * size.height * 0.04f
            val center = Offset(orb.baseX * size.width + dx, orb.baseY * size.height + dy)
            val rad = size.minDimension * orb.radiusRatio
            val c = orbColors[orb.colorIndex % orbColors.size]
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(c, Color.Transparent),
                    center = center,
                    radius = rad
                ),
                radius = rad,
                center = center
            )
        }

        if (animate) {
            val norm = phase / (2f * PI.toFloat())
            dust.forEach { d ->
                val py = ((d.y - norm * d.speedY * 4f) % 1f + 1f) % 1f
                val px = d.x + sin(phase + d.y * 6f) * 0.015f
                drawCircle(
                    color = Color.White.copy(alpha = d.alpha),
                    radius = d.radius,
                    center = Offset(px * size.width, py * size.height)
                )
            }
        }
    }
}

data class BurstRequest(
    val id: Int,
    val origin: Offset,
    val color: Color,
    val isLarge: Boolean = false
)

private data class BurstDot(
    val angle: Float,
    val speed: Float,
    val size: Float
)

@Composable
fun BoardBurstOverlay(
    burst: BurstRequest?,
    modifier: Modifier = Modifier
) {
    val settings = LocalAppSettings.current
    if (burst == null || !settings.particleEffectsEnabled || settings.reducedMotion || settings.lowEffectsMode) return

    val progress = remember(burst.id) { Animatable(0f) }
    val dots = remember(burst.id) {
        val rng = Random(burst.id)
        val count = if (burst.isLarge) 24 else 12
        List(count) {
            BurstDot(
                angle = (rng.nextFloat() * 2f * PI).toFloat(),
                speed = (if (burst.isLarge) 90f else 55f) + rng.nextFloat() * 65f,
                size = (if (burst.isLarge) 6f else 4f) + rng.nextFloat() * 4f
            )
        }
    }

    LaunchedEffect(burst.id) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = if (burst.isLarge) 680 else 440, easing = LinearEasing))
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val alpha = (1f - p).coerceIn(0f, 1f)
        val ringRadius = (if (burst.isLarge) 72f else 40f) * p
        drawCircle(
            color = burst.color.copy(alpha = alpha * 0.45f),
            radius = ringRadius,
            center = burst.origin
        )
        dots.forEach { d ->
            val dist = d.speed * p
            val x = burst.origin.x + cos(d.angle) * dist
            val y = burst.origin.y + sin(d.angle) * dist + 25f * p * p
            drawCircle(
                color = burst.color.copy(alpha = alpha),
                radius = d.size * (1f - p * 0.4f),
                center = Offset(x, y)
            )
        }
    }
}
