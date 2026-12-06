package com.colourmaster.shahid.free.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.colourmaster.shahid.free.core.common.ColorUtils
import com.colourmaster.shahid.free.features.customization.BallSkin
import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.BallPattern

@Composable
fun BallGraphic(
    ball: BallItem,
    ballColors: List<Long>,
    skin: BallSkin,
    showPattern: Boolean,
    modifier: Modifier = Modifier
) {
    val rawColorArgb = if (ball.isHidden) 0xFF334155 else ballColors[ball.colorId.mod(ballColors.size)]
    val baseColor = Color(rawColorArgb)
    val lighter = Color.White.copy(alpha = 0.55f)
    val darker = Color.Black.copy(alpha = 0.35f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            if (ball.isHidden) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF475569), Color(0xFF1E293B)),
                        center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                        radius = radius * 1.3f
                    ),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = radius - 1f,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
                return@Canvas
            }

            when (skin) {
                BallSkin.GLOSSY -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(baseColor.blendWith(Color.White, 0.28f), baseColor, baseColor.blendWith(Color.Black, 0.32f)),
                            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
                            radius = radius * 1.35f
                        ),
                        radius = radius,
                        center = center
                    )
                    // Specular highlight
                    drawOval(
                        color = Color.White.copy(alpha = 0.65f),
                        topLeft = Offset(center.x - radius * 0.45f, center.y - radius * 0.65f),
                        size = androidx.compose.ui.geometry.Size(radius * 0.55f, radius * 0.32f)
                    )
                }

                BallSkin.MATTE -> {
                    drawCircle(
                        brush = Brush.verticalGradient(
                            colors = listOf(baseColor.blendWith(Color.White, 0.08f), baseColor, baseColor.blendWith(Color.Black, 0.18f))
                        ),
                        radius = radius,
                        center = center
                    )
                }

                BallSkin.METALLIC -> {
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                baseColor.blendWith(Color.White, 0.45f),
                                baseColor,
                                baseColor.blendWith(Color.Black, 0.45f),
                                baseColor.blendWith(Color.White, 0.3f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        ),
                        radius = radius,
                        center = center
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.35f),
                        radius = radius - 1.5f,
                        center = center,
                        style = Stroke(width = 2f)
                    )
                }

                BallSkin.NEON -> {
                    drawCircle(
                        color = baseColor.copy(alpha = 0.35f),
                        radius = radius * 1.05f,
                        center = center
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White, baseColor, baseColor.blendWith(Color.Black, 0.2f)),
                            center = center,
                            radius = radius
                        ),
                        radius = radius * 0.92f,
                        center = center
                    )
                    drawCircle(
                        color = baseColor.blendWith(Color.White, 0.5f),
                        radius = radius * 0.92f,
                        center = center,
                        style = Stroke(width = 2.5f)
                    )
                }

                BallSkin.GRADIENT -> {
                    val altColor = Color(ballColors[(ball.colorId + 2).mod(ballColors.size)])
                    drawCircle(
                        brush = Brush.linearGradient(
                            colors = listOf(baseColor, baseColor.blendWith(altColor, 0.35f), baseColor.blendWith(Color.Black, 0.25f)),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        ),
                        radius = radius,
                        center = center
                    )
                }

                BallSkin.CRYSTAL -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(lighter, baseColor.copy(alpha = 0.88f), baseColor.blendWith(Color.Black, 0.25f)),
                            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
                            radius = radius * 1.2f
                        ),
                        radius = radius,
                        center = center
                    )
                    val facet = Path().apply {
                        moveTo(center.x, center.y - radius * 0.72f)
                        lineTo(center.x + radius * 0.55f, center.y)
                        lineTo(center.x, center.y + radius * 0.55f)
                        lineTo(center.x - radius * 0.55f, center.y)
                        close()
                    }
                    drawPath(facet, color = Color.White.copy(alpha = 0.22f))
                    drawCircle(
                        color = Color.White.copy(alpha = 0.5f),
                        radius = radius - 1f,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )
                }

                BallSkin.PEARL -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.9f),
                                baseColor.blendWith(Color.White, 0.35f),
                                baseColor,
                                baseColor.blendWith(darker, 0.25f)
                            ),
                            center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                            radius = radius * 1.3f
                        ),
                        radius = radius,
                        center = center
                    )
                }

                BallSkin.RAINBOW -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(baseColor.blendWith(Color.White, 0.25f), baseColor),
                            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                            radius = radius * 1.2f
                        ),
                        radius = radius * 0.94f,
                        center = center
                    )
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFF4D6D),
                                Color(0xFFFFBE0B),
                                Color(0xFF06D6A0),
                                Color(0xFF3A86FF),
                                Color(0xFF9B5DE5),
                                Color(0xFFFF4D6D)
                            ),
                            center = center
                        ),
                        radius = radius - 1.5f,
                        center = center,
                        style = Stroke(width = 3f)
                    )
                }
            }
        }

        if (ball.isHidden) {
            Text(
                text = "?",
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        } else if (showPattern) {
            val contrast = ColorUtils.contrastTextOn(rawColorArgb)
            Text(
                text = BallPattern.forColorId(ball.colorId).symbol,
                color = contrast.copy(alpha = 0.92f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun Color.blendWith(other: Color, ratio: Float): Color {
    val r = ratio.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - r) + other.red * r,
        green = green * (1f - r) + other.green * r,
        blue = blue * (1f - r) + other.blue * r,
        alpha = alpha * (1f - r) + other.alpha * r
    )
}
