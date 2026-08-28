package com.example.ui.components

import android.graphics.Canvas
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.charging.ChargingAnimationRenderer
import com.example.model.ChargingAnimationConfig
import com.example.model.ChargingSessionState
import kotlinx.coroutines.isActive

@Composable
fun ChargingAnimationPreview(
    config: ChargingAnimationConfig,
    sessionState: ChargingSessionState,
    simulatedBatteryLevel: Int? = null,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val renderer = remember { ChargingAnimationRenderer(density = density, refreshRateHz = 60f) }

    var frameTimeNanos by remember { mutableLongStateOf(0L) }

    val effectiveBatteryLevel = simulatedBatteryLevel ?: sessionState.batteryLevel

    LaunchedEffect(config) {
        renderer.setConfig(config)
    }

    LaunchedEffect(sessionState, effectiveBatteryLevel) {
        renderer.setSessionState(sessionState.copy(batteryLevel = effectiveBatteryLevel))
    }

    // Animation frame loop
    LaunchedEffect(Unit) {
        while (isActive) {
            withFrameNanos { nanos ->
                frameTimeNanos = nanos
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFF04060A))
            .border(2.dp, Color(0xFF1E283C), RoundedCornerShape(32.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Mockup Screen Frame
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .padding(vertical = 24.dp)
                .aspectRatio(0.55f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF070B12))
                .border(1.5.dp, Color(0xFF26334D), RoundedCornerShape(26.dp))
        ) {
            // Live Hardware Canvas rendering Edge Lighting
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val width = size.width
                val height = size.height
                renderer.updateBounds(
                    width = width,
                    height = height,
                    insetTop = 8f * density,
                    insetBottom = 8f * density,
                    insetLeft = 4f * density,
                    insetRight = 4f * density,
                    customCornerRadiusPx = 24f * density
                )

                drawIntoCanvas { composeCanvas ->
                    val nativeCanvas: Canvas = composeCanvas.nativeCanvas
                    renderer.draw(nativeCanvas, frameTimeNanos)
                }
            }

            // Mock Phone Cutout / Speaker Pill at top
            Surface(
                color = Color.Black,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .size(width = 60.dp, height = 12.dp)
            ) {}

            // Center Charging Status HUD Widget
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Charging Icon Circle
                Surface(
                    color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color(0xFF00E5FF).copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = "Charging",
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Real-time Battery Percentage
                if (config.showBatteryPercentage) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$effectiveBatteryLevel",
                            fontWeight = FontWeight.Black,
                            fontSize = 38.sp,
                            color = Color.White,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = "%",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF00E5FF),
                            modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
                        )
                    }
                }

                // Charging Speed / Plug Info
                if (config.showChargingSpeed || config.showChargingType) {
                    Surface(
                        color = Color(0xFF131C2B),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${sessionState.plugType.iconEmoji} ${sessionState.chargingSpeed.label}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Bottom Style Indicator Pill
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                Text(
                    text = "${config.style.emoji} ${config.style.displayName}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
