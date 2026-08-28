package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.CustomGradient
import com.example.model.EdgeLightingConfig
import com.example.model.EffectType
import com.example.model.PRESET_COLORS
import com.example.model.SpeedPreset
import com.example.view.EdgeLightingOverlayView

@Composable
fun PreviewScreen(
    config: EdgeLightingConfig,
    customGradients: List<CustomGradient>,
    onConfigChange: (EdgeLightingConfig) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showControls by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030508))
            .clickable { showControls = !showControls }
    ) {
        // Core GPU Overlay View in Preview Mode
        AndroidView(
            factory = { context ->
                EdgeLightingOverlayView(context).apply {
                    val previewConfig = config.copy(isEnabled = true)
                    setConfig(previewConfig, customGradients)
                    startAnimation()
                }
            },
            update = { overlayView ->
                val previewConfig = config.copy(isEnabled = true)
                overlayView.setConfig(previewConfig, customGradients)
                overlayView.startAnimation()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Close / Exit Preview Button at Top Start
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(top = 40.dp, start = 20.dp)
                .size(44.dp)
                .align(Alignment.TopStart)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.65f))
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                .testTag("preview_close_btn")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Exit Preview",
                tint = Color.White
            )
        }

        // Live Style Pill at Top End
        Surface(
            color = Color.Black.copy(alpha = 0.65f),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
            modifier = Modifier
                .padding(top = 44.dp, end = 20.dp)
                .align(Alignment.TopEnd)
        ) {
            Text(
                text = "${config.effectType.emoji} ${config.effectType.displayName}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF00E5FF),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // Floating Frosted Quick Control Bar at Bottom
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xEE0D131E)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Live Effect Quick Switcher Row
                    Text(
                        text = "EFFECT SELECTION",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = Color(0xFF00E5FF)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EffectType.entries.forEach { effect ->
                            val isSelected = config.effectType == effect
                            FilterChip(
                                selected = isSelected,
                                onClick = { onConfigChange(config.copy(effectType = effect)) },
                                label = { Text("${effect.emoji} ${effect.displayName}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.25f),
                                    selectedLabelColor = Color(0xFF00E5FF),
                                    containerColor = Color(0xFF161E2E),
                                    labelColor = Color.White.copy(alpha = 0.7f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.1f)
                                ),
                                modifier = Modifier.testTag("preview_effect_${effect.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Speed & Brightness Sliders
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Speed: ${config.speed.label}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(SpeedPreset.HALF, SpeedPreset.NORMAL, SpeedPreset.DOUBLE, SpeedPreset.TRIPLE).forEach { spd ->
                                val isSelected = config.speed == spd
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.3f) else Color(0xFF1A2333),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.clickable { onConfigChange(config.copy(speed = spd)) }
                                ) {
                                    Text(
                                        text = spd.label,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Color palette quick row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PRESET_COLORS.forEach { preset ->
                            val isSelected = config.colorHex == preset.hex
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.hex))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable { onConfigChange(config.copy(colorHex = preset.hex)) }
                            )
                        }
                    }
                }
            }
        }
    }
}
