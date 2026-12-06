package com.colourmaster.shahid.free.core.common

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

object ColorUtils {

    fun parseHexColor(hex: String): Long? {
        val cleaned = hex.trim().removePrefix("#")
        return when (cleaned.length) {
            6 -> cleaned.toLongOrNull(16)?.let { 0xFF000000L or it }
            8 -> cleaned.toLongOrNull(16)
            else -> null
        }
    }

    fun formatHex(argb: Long, includeAlpha: Boolean = false): String {
        return if (includeAlpha) {
            String.format("#%08X", argb and 0xFFFFFFFFL)
        } else {
            String.format("#%06X", argb and 0xFFFFFFL)
        }
    }

    fun fromRgb(r: Int, g: Int, b: Int, a: Int = 255): Long {
        val cr = r.coerceIn(0, 255).toLong()
        val cg = g.coerceIn(0, 255).toLong()
        val cb = b.coerceIn(0, 255).toLong()
        val ca = a.coerceIn(0, 255).toLong()
        return (ca shl 24) or (cr shl 16) or (cg shl 8) or cb
    }

    fun toRgbTriple(argb: Long): Triple<Int, Int, Int> {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return Triple(r, g, b)
    }

    fun fromHsl(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f): Long {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val l = lightness.coerceIn(0f, 1f)
        val c = (1f - kotlin.math.abs(2f * l - 1f)) * s
        val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return fromRgb(
            r = ((r1 + m) * 255f).toInt(),
            g = ((g1 + m) * 255f).toInt(),
            b = ((b1 + m) * 255f).toInt(),
            a = (alpha.coerceIn(0f, 1f) * 255f).toInt()
        )
    }

    fun toHsl(argb: Long): FloatArray {
        val (ri, gi, bi) = toRgbTriple(argb)
        val r = ri / 255f
        val g = gi / 255f
        val b = bi / 255f
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val l = (max + min) / 2f
        val d = max - min
        if (d == 0f) return floatArrayOf(0f, 0f, l)
        val s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)
        val h = when (max) {
            r -> ((g - b) / d + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        return floatArrayOf(h, s, l)
    }

    fun Color.toArgbLong(): Long = this.toArgb().toLong() and 0xFFFFFFFFL

    fun contrastTextOn(backgroundArgb: Long): Color {
        val (r, g, b) = toRgbTriple(backgroundArgb)
        val luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
        return if (luminance > 0.55) Color(0xFF14161F) else Color(0xFFF8FAFF)
    }
}
