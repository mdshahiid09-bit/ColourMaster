package com.colourmaster.shahid.free.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color
)

@Composable
fun VictoryConfettiOverlay(
    trigger: Boolean,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    if (!trigger || !settings.particleEffectsEnabled || settings.reducedMotion) return

    val progress = remember { Animatable(0f) }
    val particles = remember(tokens.winEffectColors) {
        val rng = Random(42)
        val palette = tokens.winEffectColors.map { Color(it) }
        List(55) { idx ->
            val angle = rng.nextDouble(0.0, Math.PI * 2.0)
            val speed = rng.nextFloat() * 0.55f + 0.25f
            ConfettiParticle(
                startX = 0.5f + (rng.nextFloat() - 0.5f) * 0.25f,
                startY = 0.35f + (rng.nextFloat() - 0.5f) * 0.1f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed - 0.35f).toFloat(),
                size = rng.nextFloat() * 10f + 7f,
                color = palette[idx % palette.size]
            )
        }
    }

    LaunchedEffect(trigger) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1800, easing = LinearEasing))
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val alpha = (1f - p).coerceIn(0f, 1f)
        for (item in particles) {
            val x = (item.startX + item.vx * p) * w
            val y = (item.startY + item.vy * p + 0.75f * p * p) * h
            drawRect(
                color = item.color.copy(alpha = alpha),
                topLeft = Offset(x, y),
                size = Size(item.size, item.size * 0.65f)
            )
        }
    }
}
