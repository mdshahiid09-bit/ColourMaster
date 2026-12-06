package com.colourmaster.shahid.free.features.customization

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.common.ColorUtils
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.core.designsystem.components.CmPrimaryButton

@Composable
fun ColorPickerDialog(
    propertyName: String,
    initialColor: Long,
    defaultColor: Long,
    onApply: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalThemeTokens.current
    var currentColor by remember(initialColor) { mutableStateOf(initialColor) }
    var hexText by remember(initialColor) { mutableStateOf(ColorUtils.formatHex(initialColor)) }
    var hexError by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableIntStateOf(0) } // 0=Visual/HSL, 1=RGB, 2=HEX & Presets

    val initialHsl = remember(initialColor) { ColorUtils.toHsl(initialColor) }
    var hue by remember(initialColor) { mutableFloatStateOf(initialHsl[0]) }
    var sat by remember(initialColor) { mutableFloatStateOf(initialHsl[1]) }
    var light by remember(initialColor) { mutableFloatStateOf(initialHsl[2]) }

    val presets = listOf(
        0xFF6C63FF, 0xFF00D2FF, 0xFFFF4D6D, 0xFFFFBE0B, 0xFF06D6A0, 0xFF9B5DE5,
        0xFFFF7B00, 0xFF00F5D4, 0xFFF72585, 0xFF3A86FF, 0xFF111322, 0xFFF8FAFF
    )

    fun syncFromArgb(argb: Long) {
        currentColor = argb
        hexText = ColorUtils.formatHex(argb)
        hexError = null
        val hsl = ColorUtils.toHsl(argb)
        hue = hsl[0]
        sat = hsl[1]
        light = hsl[2]
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(tokens.dialogColor),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Pick $propertyName", style = MaterialTheme.typography.titleLarge, color = Color(tokens.textColor))
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = Color(currentColor),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.7f))
                ) {}
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Visual / HSL") })
                    FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("RGB") })
                    FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text("HEX") })
                }

                when (tab) {
                    0 -> {
                        // Visual Hue Bar
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        val h = ((offset.x / size.width).coerceIn(0f, 1f)) * 360f
                                        hue = h
                                        val next = ColorUtils.fromHsl(hue, sat.coerceAtLeast(0.5f), light.coerceIn(0.25f, 0.75f))
                                        currentColor = next
                                        hexText = ColorUtils.formatHex(next)
                                    }
                                }
                        ) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Red, Color.Yellow, Color.Green,
                                        Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                                    )
                                )
                            )
                            val markerX = (hue / 360f) * size.width
                            drawCircle(Color.White, radius = 8f, center = Offset(markerX, size.height / 2f))
                        }
                        Text("Hue: ${hue.toInt()}°", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                        Slider(value = hue, onValueChange = {
                            hue = it
                            val next = ColorUtils.fromHsl(hue, sat, light)
                            currentColor = next
                            hexText = ColorUtils.formatHex(next)
                        }, valueRange = 0f..360f)

                        Text("Saturation: ${(sat * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                        Slider(value = sat, onValueChange = {
                            sat = it
                            val next = ColorUtils.fromHsl(hue, sat, light)
                            currentColor = next
                            hexText = ColorUtils.formatHex(next)
                        }, valueRange = 0f..1f)

                        Text("Lightness: ${(light * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                        Slider(value = light, onValueChange = {
                            light = it
                            val next = ColorUtils.fromHsl(hue, sat, light)
                            currentColor = next
                            hexText = ColorUtils.formatHex(next)
                        }, valueRange = 0f..1f)
                    }

                    1 -> {
                        val (r, g, b) = ColorUtils.toRgbTriple(currentColor)
                        Text("Red: $r", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                        Slider(value = r.toFloat(), onValueChange = { syncFromArgb(ColorUtils.fromRgb(it.toInt(), g, b)) }, valueRange = 0f..255f)
                        Text("Green: $g", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                        Slider(value = g.toFloat(), onValueChange = { syncFromArgb(ColorUtils.fromRgb(r, it.toInt(), b)) }, valueRange = 0f..255f)
                        Text("Blue: $b", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                        Slider(value = b.toFloat(), onValueChange = { syncFromArgb(ColorUtils.fromRgb(r, g, it.toInt())) }, valueRange = 0f..255f)
                    }

                    2 -> {
                        OutlinedTextField(
                            value = hexText,
                            onValueChange = { input ->
                                hexText = input
                                val parsed = ColorUtils.parseHexColor(input)
                                if (parsed != null) {
                                    syncFromArgb(parsed)
                                } else {
                                    hexError = "Enter valid #RRGGBB or #AARRGGBB"
                                }
                            },
                            label = { Text("HEX Colour") },
                            isError = hexError != null,
                            supportingText = hexError?.let { err -> { Text(err) } },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Quick Presets", style = MaterialTheme.typography.labelMedium, color = Color(tokens.textColor))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.take(6).forEach { p ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(p))
                                        .clickable { syncFromArgb(p) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presets.drop(6).forEach { p ->
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color(p))
                                        .clickable { syncFromArgb(p) }
                                )
                            }
                        }
                    }
                }

                TextButton(onClick = { syncFromArgb(defaultColor) }) {
                    Text("Reset Property to Default")
                }
            }
        },
        confirmButton = {
            CmPrimaryButton(text = "Apply", onClick = { onApply(currentColor) })
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(tokens.textColor).copy(alpha = 0.8f))
            }
        }
    )
}
