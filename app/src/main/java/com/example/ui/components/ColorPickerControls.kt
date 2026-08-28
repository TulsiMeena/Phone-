package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PRESET_COLORS

enum class ColorInputMode(val label: String) {
    PALETTE("Palette"),
    RGB("RGB"),
    HEX("HEX"),
    HSL("HSL")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPickerControls(
    currentColorHex: Long,
    onColorChanged: (Long) -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null
) {
    var inputMode by remember { mutableStateOf(ColorInputMode.PALETTE) }

    // Color decomposition
    val r = ((currentColorHex shr 16) and 0xFF).toInt()
    val g = ((currentColorHex shr 8) and 0xFF).toInt()
    val b = (currentColorHex and 0xFF).toInt()

    // HSL calculation
    val hsv = remember(currentColorHex) {
        val array = FloatArray(3)
        android.graphics.Color.colorToHSV(currentColorHex.toInt(), array)
        array
    }

    var hexText by remember(currentColorHex) {
        mutableStateOf(String.format("%06X", currentColorHex and 0xFFFFFF))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF131A26))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (title != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.8f)
                )

                Surface(
                    color = Color(currentColorHex),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier.size(width = 36.dp, height = 20.dp)
                ) {}
            }
        }

        // Mode Selector Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ColorInputMode.entries.forEach { mode ->
                val selected = inputMode == mode
                Surface(
                    color = if (selected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { inputMode = mode }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Text(
                            text = mode.label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        when (inputMode) {
            ColorInputMode.PALETTE -> {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PRESET_COLORS.forEach { preset ->
                        val isSelected = (preset.hex and 0xFFFFFF) == (currentColorHex and 0xFFFFFF)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(preset.hex))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.4f),
                                    shape = CircleShape
                                )
                                .clickable { onColorChanged(preset.hex) }
                                .testTag("swatch_${preset.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = if (preset.name == "White" || preset.name == "Yellow") Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            ColorInputMode.RGB -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Red Slider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("R", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(20.dp))
                        Slider(
                            value = r.toFloat(),
                            onValueChange = { newR ->
                                val newColor = (0xFF shl 24) or (newR.toInt() shl 16) or (g shl 8) or b
                                onColorChanged(newColor.toLong())
                            },
                            valueRange = 0f..255f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFF5252),
                                activeTrackColor = Color(0xFFFF5252)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text("$r", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(28.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }

                    // Green Slider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("G", color = Color(0xFF00E676), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(20.dp))
                        Slider(
                            value = g.toFloat(),
                            onValueChange = { newG ->
                                val newColor = (0xFF shl 24) or (r shl 16) or (newG.toInt() shl 8) or b
                                onColorChanged(newColor.toLong())
                            },
                            valueRange = 0f..255f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00E676),
                                activeTrackColor = Color(0xFF00E676)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text("$g", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(28.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }

                    // Blue Slider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("B", color = Color(0xFF448AFF), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(20.dp))
                        Slider(
                            value = b.toFloat(),
                            onValueChange = { newB ->
                                val newColor = (0xFF shl 24) or (r shl 16) or (g shl 8) or newB.toInt()
                                onColorChanged(newColor.toLong())
                            },
                            valueRange = 0f..255f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF448AFF),
                                activeTrackColor = Color(0xFF448AFF)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text("$b", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(28.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
            }

            ColorInputMode.HEX -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = hexText,
                        onValueChange = { input ->
                            val filtered = input.filter { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' }.take(6)
                            hexText = filtered
                            if (filtered.length == 6) {
                                try {
                                    val parsed = filtered.toLong(16) or 0xFF000000
                                    onColorChanged(parsed)
                                } catch (_: Exception) {}
                            }
                        },
                        prefix = { Text("#", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00E5FF),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )

                    Surface(
                        color = Color(currentColorHex),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier.size(width = 52.dp, height = 48.dp)
                    ) {}
                }
            }

            ColorInputMode.HSL -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Hue Slider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hue", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, modifier = Modifier.width(36.dp))
                        Slider(
                            value = hsv[0],
                            onValueChange = { newHue ->
                                val newHsv = floatArrayOf(newHue, hsv[1], hsv[2])
                                val colorInt = android.graphics.Color.HSVToColor(newHsv)
                                onColorChanged(colorInt.toLong() and 0xFFFFFFFFL)
                            },
                            valueRange = 0f..360f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00E5FF),
                                activeTrackColor = Color(0xFF00E5FF)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${hsv[0].toInt()}°", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }

                    // Saturation Slider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sat", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, modifier = Modifier.width(36.dp))
                        Slider(
                            value = hsv[1],
                            onValueChange = { newSat ->
                                val newHsv = floatArrayOf(hsv[0], newSat, hsv[2])
                                val colorInt = android.graphics.Color.HSVToColor(newHsv)
                                onColorChanged(colorInt.toLong() and 0xFFFFFFFFL)
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFF4081),
                                activeTrackColor = Color(0xFFFF4081)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${(hsv[1] * 100).toInt()}%", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }

                    // Value/Brightness Slider
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Val", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, modifier = Modifier.width(36.dp))
                        Slider(
                            value = hsv[2],
                            onValueChange = { newVal ->
                                val newHsv = floatArrayOf(hsv[0], hsv[1], newVal)
                                val colorInt = android.graphics.Color.HSVToColor(newHsv)
                                onColorChanged(colorInt.toLong() and 0xFFFFFFFFL)
                            },
                            valueRange = 0.05f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFFEA00),
                                activeTrackColor = Color(0xFFFFEA00)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${(hsv[2] * 100).toInt()}%", color = Color.White, fontSize = 11.sp, modifier = Modifier.width(32.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                }
            }
        }
    }
}
