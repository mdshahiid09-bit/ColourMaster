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
import androidx.compose.ui.graphics.drawscope.rotate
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
    val spinSpeed: Float,
    val isCircle: Boolean,
    val color: Color
)

@Composable
fun VictoryConfettiOverlay(
    trigger: Boolean,
    onConfettiBurst: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    if (!trigger || !settings.particleEffectsEnabled || settings.reducedMotion || settings.lowEffectsMode) return

    val progress = remember { Animatable(0f) }
    val particles = remember(tokens.winEffectColors) {
        val rng = Random(42)
        val palette = tokens.winEffectColors.map { Color(it) }
        List(75) { idx ->
            val angle = rng.nextDouble(0.0, Math.PI * 2.0)
            val speed = rng.nextFloat() * 0.65f + 0.25f
            ConfettiParticle(
                startX = 0.5f + (rng.nextFloat() - 0.5f) * 0.35f,
                startY = 0.30f + (rng.nextFloat() - 0.5f) * 0.14f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed - 0.45f).toFloat(),
                size = rng.nextFloat() * 11f + 7f,
                spinSpeed = (rng.nextFloat() - 0.5f) * 540f,
                isCircle = idx % 3 == 0,
                color = palette[idx % palette.size]
            )
        }
    }

    LaunchedEffect(trigger) {
        onConfettiBurst()
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2200, easing = LinearEasing))
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val alpha = (1f - p * 0.85f).coerceIn(0f, 1f)
        for (item in particles) {
            val x = (item.startX + item.vx * p) * w
            val y = (item.startY + item.vy * p + 0.85f * p * p) * h
            if (item.isCircle) {
                drawCircle(
                    color = item.color.copy(alpha = alpha),
                    radius = item.size * 0.45f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = item.spinSpeed * p, pivot = Offset(x, y)) {
                    drawRect(
                        color = item.color.copy(alpha = alpha),
                        topLeft = Offset(x - item.size / 2f, y - item.size * 0.32f),
                        size = Size(item.size, item.size * 0.65f)
                    )
                }
            }
        }
    }
}
