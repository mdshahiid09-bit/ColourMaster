package com.colourmaster.shahid.free.features.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.colourmaster.shahid.free.game.models.GameMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ModeIllustrationCanvas(
    mode: GameMode,
    reducedMotion: Boolean,
    lowEffects: Boolean,
    modifier: Modifier = Modifier
) {
    val phase = if (!reducedMotion) {
        val inf = rememberInfiniteTransition(label = "mode_illus_${mode.name}")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
            label = "float_phase"
        )
        p
    } else 0f

    Canvas(modifier = modifier) {
        val bob = sin(phase) * (size.height * 0.025f)
        when (mode) {
            GameMode.CLASSIC -> drawClassicIllustration(bob, lowEffects)
            GameMode.MYSTERY -> drawMysteryIllustration(bob, phase, lowEffects)
            GameMode.CHALLENGE -> drawChallengeIllustration(bob, lowEffects)
            GameMode.TIME_ATTACK -> drawTimeAttackIllustration(bob, phase, lowEffects)
            GameMode.DAILY_CHALLENGE -> drawDailyChallengeIllustration(bob, lowEffects)
        }
    }
}

private fun DrawScope.drawGlossyBall(center: Offset, radius: Float, color: Color) {
    drawCircle(
        color = Color.Black.copy(alpha = 0.25f),
        radius = radius * 0.92f,
        center = Offset(center.x, center.y + radius * 0.14f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color.White.copy(alpha = 0.85f), color, color.copy(alpha = 0.85f)),
            center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
            radius = radius * 1.35f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.6f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f)
    )
}

private fun DrawScope.drawMiniTube(
    cx: Float,
    top: Float,
    tubeW: Float,
    tubeH: Float,
    ballColors: List<Color>,
    borderColor: Color = Color.White.copy(alpha = 0.75f)
) {
    val left = cx - tubeW / 2f
    val bottom = top + tubeH
    val cornerR = tubeW / 2.2f

    val path = Path().apply {
        moveTo(left, top)
        lineTo(left, bottom - cornerR)
        quadraticTo(left, bottom, cx, bottom)
        quadraticTo(left + tubeW, bottom, left + tubeW, bottom - cornerR)
        lineTo(left + tubeW, top)
        close()
    }

    drawPath(
        path = path,
        brush = Brush.horizontalGradient(
            listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.16f)),
            startX = left,
            endX = left + tubeW
        )
    )

    val ballR = tubeW * 0.36f
    ballColors.forEachIndexed { idx, c ->
        val by = bottom - ballR * 1.25f - idx * (ballR * 2.02f)
        drawGlossyBall(Offset(cx, by), ballR, c)
    }

    drawRoundRect(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(left + tubeW * 0.16f, top + 6f),
        size = Size(tubeW * 0.10f, (tubeH - cornerR - 10f).coerceAtLeast(4f)),
        cornerRadius = CornerRadius(4f, 4f)
    )

    drawPath(path = path, color = borderColor, style = Stroke(width = 2.2f))
    drawRoundRect(
        color = borderColor,
        topLeft = Offset(left - 2f, top - 4f),
        size = Size(tubeW + 4f, 6f),
        cornerRadius = CornerRadius(3f, 3f),
        style = Stroke(width = 1.8f)
    )
}

private fun DrawScope.drawClassicIllustration(bob: Float, lowEffects: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    if (!lowEffects) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.35f), Color.Transparent)),
            radius = w * 0.48f,
            center = Offset(cx, h * 0.56f)
        )
    }

    // Platform
    drawOval(
        color = Color(0xFF38BDF8).copy(alpha = 0.32f),
        topLeft = Offset(cx - w * 0.42f, h * 0.80f),
        size = Size(w * 0.84f, h * 0.16f)
    )

    val tw = (w * 0.22f).coerceIn(18f, 44f)
    val th = h * 0.52f
    val gap = tw * 1.25f

    drawMiniTube(cx - gap, h * 0.30f, tw, th, listOf(Color(0xFF3B82F6), Color(0xFFEF4444)))
    drawMiniTube(cx, h * 0.26f + bob * 0.5f, tw, th * 1.06f, listOf(Color(0xFFFACC15), Color(0xFF3B82F6), Color(0xFFEF4444)))
    drawMiniTube(cx + gap, h * 0.30f, tw, th, listOf(Color(0xFF22C55E), Color(0xFFFACC15)))

    // Golden Crown above center tube
    val cw = tw * 1.15f
    val ch = h * 0.16f
    val crownBaseY = h * 0.21f + bob
    val crownPath = Path().apply {
        moveTo(cx - cw * 0.45f, crownBaseY)
        lineTo(cx - cw * 0.55f, crownBaseY - ch * 0.75f)
        lineTo(cx - cw * 0.22f, crownBaseY - ch * 0.32f)
        lineTo(cx, crownBaseY - ch)
        lineTo(cx + cw * 0.22f, crownBaseY - ch * 0.32f)
        lineTo(cx + cw * 0.55f, crownBaseY - ch * 0.75f)
        lineTo(cx + cw * 0.45f, crownBaseY)
        close()
    }
    drawPath(
        path = crownPath,
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF3B0), Color(0xFFFFBE0B), Color(0xFFD97706)))
    )
}

private fun DrawScope.drawMysteryIllustration(bob: Float, phase: Float, lowEffects: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h * 0.48f + bob

    if (!lowEffects) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFA855F7).copy(alpha = 0.50f), Color(0xFF06B6D4).copy(alpha = 0.15f), Color.Transparent)),
            radius = w * 0.46f,
            center = Offset(cx, cy)
        )
    }

    // Orbiting rings
    drawOval(
        color = Color(0xFF38BDF8).copy(alpha = 0.65f),
        topLeft = Offset(cx - w * 0.36f, cy - h * 0.10f),
        size = Size(w * 0.72f, h * 0.22f),
        style = Stroke(width = 2.5f)
    )

    // Glowing mystery orb
    val orbR = size.minDimension * 0.24f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFC084FC), Color(0xFF6D28D9), Color(0xFF1E1B4B)),
            center = Offset(cx - orbR * 0.25f, cy - orbR * 0.25f),
            radius = orbR * 1.3f
        ),
        radius = orbR,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color(0xFFE9D5FF).copy(alpha = 0.75f),
        radius = orbR,
        center = Offset(cx, cy),
        style = Stroke(width = 2.4f)
    )

    // Crisp '?' mark drawn with Path + dot
    val qTop = cy - orbR * 0.48f
    val qPath = Path().apply {
        moveTo(cx - orbR * 0.24f, qTop + orbR * 0.22f)
        cubicTo(
            cx - orbR * 0.24f, qTop - orbR * 0.08f,
            cx + orbR * 0.28f, qTop - orbR * 0.08f,
            cx + orbR * 0.24f, qTop + orbR * 0.26f
        )
        cubicTo(
            cx + orbR * 0.22f, qTop + orbR * 0.44f,
            cx, qTop + orbR * 0.46f,
            cx, qTop + orbR * 0.64f
        )
    }
    drawPath(path = qPath, color = Color.White, style = Stroke(width = orbR * 0.20f, cap = StrokeCap.Round))
    drawCircle(color = Color.White, radius = orbR * 0.11f, center = Offset(cx, cy + orbR * 0.42f))

    // Orbiting mini balls
    val b1x = cx + cos(phase) * (w * 0.34f)
    val b1y = cy - h * 0.22f + sin(phase) * 5f
    drawGlossyBall(Offset(b1x, b1y), orbR * 0.28f, Color(0xFF22C55E))
    drawGlossyBall(Offset(cx - w * 0.30f, cy + h * 0.24f), orbR * 0.28f, Color(0xFFFACC15))
}

private fun DrawScope.drawChallengeIllustration(bob: Float, lowEffects: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    if (!lowEffects) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF10B981).copy(alpha = 0.38f), Color.Transparent)),
            radius = w * 0.46f,
            center = Offset(cx, h * 0.56f)
        )
    }

    val tw = (w * 0.21f).coerceIn(18f, 42f)
    val th = h * 0.50f
    val gap = tw * 1.25f

    drawMiniTube(cx - gap, h * 0.36f, tw, th * 0.90f, listOf(Color(0xFF38BDF8), Color(0xFFA855F7)), Color(0xFF6EE7B7))
    drawMiniTube(cx, h * 0.32f, tw, th, listOf(Color(0xFF22C55E), Color(0xFFF472B6), Color(0xFF3B82F6)), Color(0xFF6EE7B7))
    drawMiniTube(cx + gap, h * 0.28f, tw, th * 1.06f, listOf(Color(0xFFFACC15), Color(0xFFEF4444), Color(0xFFEC4899)), Color(0xFF6EE7B7))

    // Golden Move-Limit Gauge Ring at top-left
    val gaugeCenter = Offset(cx - w * 0.14f, h * 0.20f + bob)
    val gaugeR = size.minDimension * 0.15f
    drawCircle(color = Color(0xFF064E3B), radius = gaugeR, center = gaugeCenter)
    drawCircle(
        brush = Brush.linearGradient(listOf(Color(0xFFFFE066), Color(0xFFF59E0B))),
        radius = gaugeR,
        center = gaugeCenter,
        style = Stroke(width = 3.5f)
    )
    drawArc(
        color = Color(0xFF10B981),
        startAngle = -90f,
        sweepAngle = 240f,
        useCenter = false,
        topLeft = Offset(gaugeCenter.x - gaugeR * 0.65f, gaugeCenter.y - gaugeR * 0.65f),
        size = Size(gaugeR * 1.3f, gaugeR * 1.3f),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawTimeAttackIllustration(bob: Float, phase: Float, lowEffects: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    if (!lowEffects) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0.40f), Color.Transparent)),
            radius = w * 0.46f,
            center = Offset(cx, h * 0.54f)
        )
    }

    // Colourful tubes on right side
    val tw = (w * 0.20f).coerceIn(18f, 40f)
    val th = h * 0.54f
    drawMiniTube(cx + w * 0.12f, h * 0.30f, tw, th, listOf(Color(0xFFFACC15), Color(0xFF38BDF8), Color(0xFFA855F7)))
    drawMiniTube(cx + w * 0.30f, h * 0.34f, tw, th * 0.92f, listOf(Color(0xFF22C55E), Color(0xFFFACC15)))

    // Golden Stopwatch on left
    val watchC = Offset(cx - w * 0.16f, h * 0.50f + bob)
    val watchR = size.minDimension * 0.24f
    // Top crown button
    drawRoundRect(
        color = Color(0xFFFFBE0B),
        topLeft = Offset(watchC.x - watchR * 0.20f, watchC.y - watchR * 1.32f),
        size = Size(watchR * 0.40f, watchR * 0.28f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Outer bezel
    drawCircle(
        brush = Brush.linearGradient(listOf(Color(0xFFFFF3B0), Color(0xFFF59E0B), Color(0xFFB45309))),
        radius = watchR,
        center = watchC
    )
    // Dial face
    drawCircle(color = Color(0xFFFFFBEB), radius = watchR * 0.78f, center = watchC)
    // Animated hand
    val handAngle = (-PI / 2.0 + sin(phase) * 0.55).toFloat()
    drawLine(
        color = Color(0xFF1E293B),
        start = watchC,
        end = Offset(watchC.x + cos(handAngle) * watchR * 0.55f, watchC.y + sin(handAngle) * watchR * 0.55f),
        strokeWidth = 3f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFFEF4444),
        start = watchC,
        end = Offset(watchC.x + watchR * 0.45f, watchC.y - watchR * 0.20f),
        strokeWidth = 2f,
        cap = StrokeCap.Round
    )
    drawCircle(color = Color(0xFF1E293B), radius = 3f, center = watchC)
}

private fun DrawScope.drawDailyChallengeIllustration(bob: Float, lowEffects: Boolean) {
    val w = size.width
    val h = size.height
    val cx = w / 2f

    if (!lowEffects) {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFEC4899).copy(alpha = 0.35f), Color(0xFF06B6D4).copy(alpha = 0.18f), Color.Transparent)),
            radius = w * 0.46f,
            center = Offset(cx, h * 0.54f)
        )
    }

    // Tubes on right
    val tw = (w * 0.19f).coerceIn(16f, 38f)
    val th = h * 0.52f
    drawMiniTube(cx + w * 0.12f, h * 0.26f, tw, th, listOf(Color(0xFF22C55E), Color(0xFFA855F7), Color(0xFFFACC15)))
    drawMiniTube(cx + w * 0.29f, h * 0.32f, tw, th * 0.88f, listOf(Color(0xFF38BDF8), Color(0xFF22C55E)))

    // Calendar card on left
    val calW = w * 0.36f
    val calH = h * 0.42f
    val calLeft = cx - w * 0.36f
    val calTop = h * 0.28f + bob * 0.6f
    drawRoundRect(
        color = Color(0xFFF8FAFC),
        topLeft = Offset(calLeft, calTop),
        size = Size(calW, calH),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFFEC4899), Color(0xFF8B5CF6))),
        topLeft = Offset(calLeft, calTop),
        size = Size(calW, calH * 0.28f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Golden star on calendar
    val starC = Offset(calLeft + calW / 2f, calTop + calH * 0.64f)
    val sr = calW * 0.25f
    val starPath = Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) sr else sr * 0.45f
            val a = (-PI / 2.0 + i * PI / 5.0).toFloat()
            val px = starC.x + cos(a) * r
            val py = starC.y + sin(a) * r
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(starPath, color = Color(0xFFFFBE0B))

    // Gift box at bottom right
    val gw = w * 0.22f
    val gh = h * 0.20f
    val gl = cx + w * 0.14f
    val gt = h * 0.68f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFF43F5E), Color(0xFFBE185D))),
        topLeft = Offset(gl, gt),
        size = Size(gw, gh),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRect(color = Color(0xFFFFD166), topLeft = Offset(gl + gw * 0.42f, gt), size = Size(gw * 0.16f, gh))
    drawRect(color = Color(0xFFFFD166), topLeft = Offset(gl, gt + gh * 0.35f), size = Size(gw, gh * 0.16f))
}
