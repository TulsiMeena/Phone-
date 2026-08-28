package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryHealthInfo
import com.example.model.BatteryTemperatureState
import com.example.model.ChargingHudConfig
import com.example.model.ChargingHudStyle
import com.example.model.ChargingSpeedTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BatteryTelemetryHud(
    batteryInfo: BatteryHealthInfo,
    hudConfig: ChargingHudConfig = ChargingHudConfig(),
    simulatedWattage: Float? = null,
    simulatedTempCelsius: Float? = null,
    modifier: Modifier = Modifier
) {
    val liveWatts = simulatedWattage ?: batteryInfo.estimatedPowerWatts ?: calculateEstimatedWatts(batteryInfo)
    val liveTemp = simulatedTempCelsius ?: batteryInfo.temperatureCelsius ?: 32.5f
    val tempState = when {
        liveTemp >= hudConfig.highTempThresholdCelsius -> BatteryTemperatureState.HIGH
        liveTemp >= 38.0f -> BatteryTemperatureState.WARM
        else -> BatteryTemperatureState.NORMAL
    }

    val glowColor = Color(hudConfig.glowColorHex)

    when (hudConfig.style) {
        ChargingHudStyle.CYBER_TELEMETRY_HUD -> {
            CyberTelemetryHudView(
                batteryInfo = batteryInfo,
                liveWatts = liveWatts,
                liveTemp = liveTemp,
                tempState = tempState,
                glowColor = glowColor,
                hudConfig = hudConfig,
                modifier = modifier
            )
        }
        ChargingHudStyle.NEON_CIRCULAR_GAUGE -> {
            NeonCircularGaugeHudView(
                batteryInfo = batteryInfo,
                liveWatts = liveWatts,
                liveTemp = liveTemp,
                tempState = tempState,
                glowColor = glowColor,
                hudConfig = hudConfig,
                modifier = modifier
            )
        }
        ChargingHudStyle.COMPACT_FLOATING_PILL -> {
            CompactFloatingPillHudView(
                batteryInfo = batteryInfo,
                liveWatts = liveWatts,
                liveTemp = liveTemp,
                tempState = tempState,
                glowColor = glowColor,
                modifier = modifier
            )
        }
        ChargingHudStyle.MINIMAL_STAT_BAR -> {
            MinimalStatBarHudView(
                batteryInfo = batteryInfo,
                liveWatts = liveWatts,
                liveTemp = liveTemp,
                tempState = tempState,
                glowColor = glowColor,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun CyberTelemetryHudView(
    batteryInfo: BatteryHealthInfo,
    liveWatts: Float,
    liveTemp: Float,
    tempState: BatteryTemperatureState,
    glowColor: Color,
    hudConfig: ChargingHudConfig,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hud_pulse")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hud_pulse_glow"
    )

    val tempColor = when (tempState) {
        BatteryTemperatureState.HIGH -> Color(0xFFFF1744)
        BatteryTemperatureState.WARM -> Color(0xFFFF9100)
        else -> Color(0xFF00E676)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF070C16).copy(alpha = 0.92f)),
        border = BorderStroke(1.4.dp, glowColor.copy(alpha = pulseGlow)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cyber_telemetry_hud_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Bar with Tier Badge & Live Watts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(if (liveWatts > 30f) Color(0xFFFFD700) else Color(0xFF00E5FF), CircleShape)
                    )
                    Text(
                        text = "TURBO POWER HUD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF8B9CB5)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = glowColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, glowColor.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = getWattageTierName(liveWatts),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            // Central Metric: Live Charging Wattage
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format("%.1f", liveWatts),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            color = Color.White
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "WATTS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = glowColor,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Text(
                        text = "Real-Time Energy Inflow (P = V × I)",
                        fontSize = 10.sp,
                        color = Color(0xFF8B9CB5)
                    )
                }

                // Battery % & Level Indicator
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${batteryInfo.percentage}%",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF00E676)
                    )
                    Text(
                        text = if (batteryInfo.estimatedMinutesRemaining != null) "~${batteryInfo.estimatedMinutesRemaining}m to Full" else "Fast Inflow",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE0F7FA)
                    )
                }
            }

            // Telemetry Grid: Volts, Amps, Temp, Health
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Voltage Pill
                val voltageV = (batteryInfo.voltageMilliVolts ?: 4180) / 1000f
                TelemetryMetricPill(
                    title = "VOLTAGE",
                    value = String.format("%.2fV", voltageV),
                    color = Color(0xFF00E5FF),
                    modifier = Modifier.weight(1f)
                )

                // Current Pill
                val currentA = if (liveWatts > 0f) liveWatts / voltageV else 2.1f
                TelemetryMetricPill(
                    title = "CURRENT",
                    value = String.format("%.2fA", currentA),
                    color = Color(0xFFFFD700),
                    modifier = Modifier.weight(1f)
                )

                // Temperature Pill with Alert
                TelemetryMetricPill(
                    title = "THERMAL",
                    value = String.format("%.1f°C", liveTemp),
                    color = tempColor,
                    isAlert = tempState == BatteryTemperatureState.HIGH,
                    modifier = Modifier.weight(1f)
                )

                // Health Degradation Score
                TelemetryMetricPill(
                    title = "HEALTH",
                    value = "98% Opt",
                    color = Color(0xFF7C4DFF),
                    modifier = Modifier.weight(1f)
                )
            }

            // High Temp Safety Warning Banner if needed
            AnimatedVisibility(visible = tempState == BatteryTemperatureState.HIGH) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFF1744).copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, Color(0xFFFF1744)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF1744),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Thermal Alert: Temperature is elevated (${String.format("%.1f°C", liveTemp)}). Smart charging throttling active.",
                            fontSize = 11.sp,
                            color = Color(0xFFFFCDD2),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NeonCircularGaugeHudView(
    batteryInfo: BatteryHealthInfo,
    liveWatts: Float,
    liveTemp: Float,
    tempState: BatteryTemperatureState,
    glowColor: Color,
    hudConfig: ChargingHudConfig,
    modifier: Modifier = Modifier
) {
    val tempColor = when (tempState) {
        BatteryTemperatureState.HIGH -> Color(0xFFFF1744)
        BatteryTemperatureState.WARM -> Color(0xFFFF9100)
        else -> Color(0xFF00E676)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF080D18).copy(alpha = 0.94f)),
        border = BorderStroke(1.2.dp, Color(0xFF1E2D44)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Arc Gauge
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(96.dp)) {
                    val strokeWidth = 8.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
                    val arcSize = Size(diameter, diameter)

                    // Track
                    drawArc(
                        color = Color(0xFF162234),
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active Power Progress
                    val sweepProgress = (liveWatts / 65f).coerceIn(0.05f, 1f) * 270f
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                Color(0xFF00E5FF),
                                Color(0xFF7C4DFF),
                                Color(0xFFFFD700)
                            )
                        ),
                        startAngle = 135f,
                        sweepAngle = sweepProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format("%.0fW", liveWatts),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "${batteryInfo.percentage}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676)
                    )
                }
            }

            // Stats info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = getWattageTierName(liveWatts),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Temp: ${String.format("%.1f°C", liveTemp)} • Status: ${tempState.name}",
                    fontSize = 11.sp,
                    color = tempColor,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (batteryInfo.estimatedMinutesRemaining != null) "Full in ~${batteryInfo.estimatedMinutesRemaining} min" else "Fast Flow Active",
                    fontSize = 11.sp,
                    color = Color(0xFF8B9CB5)
                )
                Text(
                    text = "Health: 98% (Normal Degradation)",
                    fontSize = 10.sp,
                    color = Color(0xFF7C4DFF),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun CompactFloatingPillHudView(
    batteryInfo: BatteryHealthInfo,
    liveWatts: Float,
    liveTemp: Float,
    tempState: BatteryTemperatureState,
    glowColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0A101C).copy(alpha = 0.90f),
        border = BorderStroke(1.2.dp, glowColor.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("compact_floating_pill_hud")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${String.format("%.1fW", liveWatts)} • ${getWattageTierName(liveWatts)}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${String.format("%.1f°C", liveTemp)}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (tempState == BatteryTemperatureState.HIGH) Color(0xFFFF1744) else Color(0xFF00E676)
                )
                Text(
                    text = "${batteryInfo.percentage}%",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF00E5FF)
                )
            }
        }
    }
}

@Composable
private fun MinimalStatBarHudView(
    batteryInfo: BatteryHealthInfo,
    liveWatts: Float,
    liveTemp: Float,
    tempState: BatteryTemperatureState,
    glowColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF080C14).copy(alpha = 0.85f),
        border = BorderStroke(1.dp, Color(0xFF1E2D44)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${String.format("%.1f", liveWatts)}W Turbo",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = glowColor
            )
            Text(
                text = "${String.format("%.1f°C", liveTemp)}",
                fontSize = 11.sp,
                color = if (tempState == BatteryTemperatureState.HIGH) Color(0xFFFF1744) else Color(0xFF8B9CB5)
            )
            Text(
                text = "${batteryInfo.percentage}% Charged",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676)
            )
        }
    }
}

@Composable
private fun TelemetryMetricPill(
    title: String,
    value: String,
    color: Color,
    isAlert: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0E1624),
        border = BorderStroke(
            1.dp,
            if (isAlert) Color(0xFFFF1744) else Color(0xFF1F2B3E)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF8B9CB5)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = color,
                maxLines = 1
            )
        }
    }
}

private fun calculateEstimatedWatts(info: BatteryHealthInfo): Float {
    val v = (info.voltageMilliVolts ?: 4200) / 1000f
    val ma = if (info.currentMicroAmps != null && info.currentMicroAmps > 0) {
        info.currentMicroAmps / 1000f
    } else {
        when (info.speedTier) {
            ChargingSpeedTier.VERY_FAST -> 6600f
            ChargingSpeedTier.FAST -> 3200f
            ChargingSpeedTier.NORMAL -> 1800f
            else -> 1000f
        }
    }
    return (v * (ma / 1000f)).coerceIn(2.5f, 120.0f)
}

private fun getWattageTierName(watts: Float): String {
    return when {
        watts >= 80f -> "120W HyperCharge"
        watts >= 50f -> "67W Turbo Flash"
        watts >= 25f -> "33W Super Fast"
        watts >= 15f -> "18W Fast Charge"
        else -> "Standard 10W"
    }
}
