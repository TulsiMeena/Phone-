package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomColorPickerDialog(
    initialColorHex: Long,
    onDismiss: () -> Unit,
    onColorSelected: (Long) -> Unit
) {
    var red by remember { mutableFloatStateOf(((initialColorHex shr 16) and 0xFF) / 255f) }
    var green by remember { mutableFloatStateOf(((initialColorHex shr 8) and 0xFF) / 255f) }
    var blue by remember { mutableFloatStateOf((initialColorHex and 0xFF) / 255f) }

    val currentColor = Color(red = red, green = green, blue = blue, alpha = 1f)
    val currentColorHex = remember(red, green, blue) {
        val r = (red * 255).toInt().coerceIn(0, 255)
        val g = (green * 255).toInt().coerceIn(0, 255)
        val b = (blue * 255).toInt().coerceIn(0, 255)
        (0xFF000000 or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Custom Color Picker",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Color Preview Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(currentColor)
                        .border(2.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val hexString = String.format("#%06X", (currentColorHex and 0xFFFFFF))
                    Text(
                        text = hexString,
                        color = if (red * 0.299 + green * 0.587 + blue * 0.114 > 0.6) Color.Black else Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                // Red Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Red", color = Color(0xFFFF5252), fontSize = 14.sp)
                        Text("${(red * 255).toInt()}", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    Slider(
                        value = red,
                        onValueChange = { red = it },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFFF5252),
                            activeTrackColor = Color(0xFFFF5252)
                        ),
                        modifier = Modifier.testTag("slider_red")
                    )
                }

                // Green Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Green", color = Color(0xFF69F0AE), fontSize = 14.sp)
                        Text("${(green * 255).toInt()}", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    Slider(
                        value = green,
                        onValueChange = { green = it },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF69F0AE),
                            activeTrackColor = Color(0xFF69F0AE)
                        ),
                        modifier = Modifier.testTag("slider_green")
                    )
                }

                // Blue Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Blue", color = Color(0xFF448AFF), fontSize = 14.sp)
                        Text("${(blue * 255).toInt()}", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                    Slider(
                        value = blue,
                        onValueChange = { blue = it },
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF448AFF),
                            activeTrackColor = Color(0xFF448AFF)
                        ),
                        modifier = Modifier.testTag("slider_blue")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onColorSelected(currentColorHex)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                modifier = Modifier.testTag("btn_select_color")
            ) {
                Text("Select Color")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_cancel_color")
            ) {
                Text("Cancel", color = Color.White.copy(alpha = 0.8f))
            }
        },
        containerColor = Color(0xFF141926),
        shape = RoundedCornerShape(16.dp)
    )
}
