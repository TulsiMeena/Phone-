package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AodConfig
import com.example.model.CyberClockStyle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AodScreen(
    config: AodConfig,
    onConfigChange: (AodConfig) -> Unit,
    onBack: () -> Unit
) {
    var isFullScreenAod by remember { mutableStateOf(false) }

    if (isFullScreenAod) {
        // Full screen AMOLED simulator with tap-to-wake
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .clickable { isFullScreenAod = false },
            contentAlignment = Alignment.Center
        ) {
            CyberAodClockDisplay(config = config, isFullScreen = true)

            // Tap hint at bottom
            Text(
                text = "TAP SCREEN TO WAKE",
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            )
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AMOLED Always-On Display", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Cyber Clocks & Ultra Low Power Engine", fontSize = 12.sp, color = Color(0xFF00E5FF))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D1117),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF07090E)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // AMOLED PREVIEW CARD (True Black container)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .border(1.dp, Color(config.clockColorHex).copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Subtle Edge Glow if enabled
                    if (config.enableEdgeSubtleGlow) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(
                                    config.edgeBorderThicknessDp.dp,
                                    Color(config.clockColorHex).copy(alpha = 0.35f),
                                    RoundedCornerShape(20.dp)
                                )
                        )
                    }

                    CyberAodClockDisplay(config = config, isFullScreen = false)

                    // Fullscreen simulator trigger button
                    IconButton(
                        onClick = { isFullScreenAod = true },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Fullscreen,
                            contentDescription = "Test Fullscreen AOD",
                            tint = Color(0xFF00E5FF)
                        )
                    }
                }
            }

            // MASTER TOGGLE
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131A24)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable Always-On Display", fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            "Black screen OLED energy-saving mode with cyber clock",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = config.isEnabled,
                        onCheckedChange = { onConfigChange(config.copy(isEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00E5FF),
                            checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.4f)
                        )
                    )
                }
            }

            // CLOCK STYLES SELECTION
            Text(
                "CYBER CLOCK STYLE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E5FF),
                letterSpacing = 1.sp
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(CyberClockStyle.entries) { style ->
                    val isSelected = config.clockStyle == style
                    Card(
                        modifier = Modifier
                            .width(135.dp)
                            .clickable { onConfigChange(config.copy(clockStyle = style)) }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(config.clockColorHex) else Color.White.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF1B2433) else Color(0xFF0F141E)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(style.emoji, fontSize = 26.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                style.previewBadge,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSelected) Color(config.clockColorHex) else Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                style.title,
                                fontSize = 10.sp,
                                color = Color.Gray,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // COLOR THEMES
            Text(
                "ACCENT COLOR PALETTE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E5FF),
                letterSpacing = 1.sp
            )

            val aodColors = listOf(
                Pair("Cyan Neon", 0xFF00E5FF),
                Pair("Electric Pink", 0xFFFF007F),
                Pair("Cyber Violet", 0xFF7C4DFF),
                Pair("Matrix Emerald", 0xFF00E676),
                Pair("Amber Solar", 0xFFFFD700),
                Pair("Pure White", 0xFFFFFFFF)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(aodColors) { (name, hex) ->
                    val isSelected = config.clockColorHex == hex
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .clickable { onConfigChange(config.copy(clockColorHex = hex)) }
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = Color.White,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = "Selected", tint = Color.Black, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // AMOLED POWER & OLED BURN-IN SAFEGUARDS
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131A24)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF00E676))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AMOLED Screen Protection", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Pixel Shift (Anti-Burn-In)", color = Color.White, fontSize = 14.sp)
                            Text("Shifts clock elements by 3-5px dynamically to prevent OLED wear", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = config.enableBurnInProtection,
                            onCheckedChange = { onConfigChange(config.copy(enableBurnInProtection = it)) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Subtle Ambient Edge Glow", color = Color.White, fontSize = 14.sp)
                            Text("Ultra-thin 1-2px border tracing phone perimeter", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = config.enableEdgeSubtleGlow,
                            onCheckedChange = { onConfigChange(config.copy(enableEdgeSubtleGlow = it)) }
                        )
                    }

                    // Brightness slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("AOD Brightness Cap", color = Color.White, fontSize = 14.sp)
                            Text("${config.brightnessPercent}%", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = config.brightnessPercent.toFloat(),
                            onValueChange = { onConfigChange(config.copy(brightnessPercent = it.toInt())) },
                            valueRange = 10f..80f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00E5FF),
                                activeTrackColor = Color(0xFF00E5FF)
                            )
                        )
                        Text(
                            "Lower brightness preserves battery life (<1% per hour on OLED)",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // DISPLAYED ELEMENTS
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131A24)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("TELEMETRY & BADGES", fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF), fontSize = 12.sp)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show Date", color = Color.White, fontSize = 14.sp)
                        Switch(checked = config.showDate, onCheckedChange = { onConfigChange(config.copy(showDate = it)) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show Battery Status", color = Color.White, fontSize = 14.sp)
                        Switch(checked = config.showBatteryPercent, onCheckedChange = { onConfigChange(config.copy(showBatteryPercent = it)) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show Notification Badges", color = Color.White, fontSize = 14.sp)
                        Switch(checked = config.showNotificationBadges, onCheckedChange = { onConfigChange(config.copy(showNotificationBadges = it)) })
                    }
                }
            }
        }
    }
}

@Composable
fun CyberAodClockDisplay(
    config: AodConfig,
    isFullScreen: Boolean
) {
    var currentTime by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Date()
            delay(1000)
        }
    }

    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val secFormat = SimpleDateFormat("ss", Locale.getDefault())
    val dateFormat = SimpleDateFormat("EEE, MMM dd", Locale.getDefault())

    val timeString = timeFormat.format(currentTime)
    val secString = secFormat.format(currentTime)
    val dateString = dateFormat.format(currentTime)

    val clockColor = Color(config.clockColorHex)
    val cal = Calendar.getInstance().apply { time = currentTime }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    val second = cal.get(Calendar.SECOND)

    val infiniteTransition = rememberInfiniteTransition(label = "aod_clock")
    val glitchOffset by infiniteTransition.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(120, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glitch"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(if (isFullScreen) 32.dp else 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (config.clockStyle) {
            CyberClockStyle.DIGITAL_GLITCH -> {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeString,
                        fontSize = if (isFullScreen) 68.sp else 46.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = clockColor,
                        modifier = Modifier.padding(horizontal = glitchOffset.dp)
                    )
                    if (config.showSeconds) {
                        Text(
                            text = ":$secString",
                            fontSize = if (isFullScreen) 26.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = clockColor.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }
            }
            CyberClockStyle.NEON_ORBITAL_RING -> {
                Box(
                    modifier = Modifier.size(if (isFullScreen) 180.dp else 130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 4.dp.toPx()
                        val r = size.minDimension / 2f - stroke

                        // Outer Minute Ring
                        drawCircle(
                            color = clockColor.copy(alpha = 0.15f),
                            radius = r,
                            style = Stroke(stroke)
                        )
                        val minuteAngle = (minute / 60f) * 360f - 90f
                        val minuteRad = Math.toRadians(minuteAngle.toDouble())
                        val mx = center.x + r * cos(minuteRad).toFloat()
                        val my = center.y + r * sin(minuteRad).toFloat()
                        drawCircle(color = clockColor, radius = stroke * 1.5f, center = Offset(mx, my))

                        // Inner Hour Ring
                        val rInner = r * 0.7f
                        drawCircle(
                            color = Color(config.secondaryColorHex).copy(alpha = 0.15f),
                            radius = rInner,
                            style = Stroke(stroke)
                        )
                        val hourAngle = ((hour % 12 + minute / 60f) / 12f) * 360f - 90f
                        val hourRad = Math.toRadians(hourAngle.toDouble())
                        val hx = center.x + rInner * cos(hourRad).toFloat()
                        val hy = center.y + rInner * sin(hourRad).toFloat()
                        drawCircle(color = Color(config.secondaryColorHex), radius = stroke * 1.8f, center = Offset(hx, hy))
                    }
                    Text(
                        text = timeString,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isFullScreen) 28.sp else 20.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White
                    )
                }
            }
            CyberClockStyle.BINARY_MATRIX -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "1010 // BINARY TELEMETRY",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = clockColor.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = timeString,
                        fontSize = if (isFullScreen) 56.sp else 40.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = clockColor
                    )
                    Text(
                        text = "EPOCH: ${System.currentTimeMillis() / 1000}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.Green.copy(alpha = 0.7f)
                    )
                }
            }
            CyberClockStyle.HOLO_CHRONO -> {
                Box(
                    modifier = Modifier.size(if (isFullScreen) 180.dp else 130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 3.dp.toPx()
                        val r = size.minDimension / 2f - stroke

                        // 12 hour neon ticks
                        for (i in 0 until 12) {
                            val angle = Math.toRadians((i * 30 - 90).toDouble())
                            val p1 = Offset(center.x + (r - 12f) * cos(angle).toFloat(), center.y + (r - 12f) * sin(angle).toFloat())
                            val p2 = Offset(center.x + r * cos(angle).toFloat(), center.y + r * sin(angle).toFloat())
                            drawLine(color = clockColor.copy(alpha = 0.6f), start = p1, end = p2, strokeWidth = stroke)
                        }

                        // Sweeping second laser line
                        val secAngle = Math.toRadians((second * 6 - 90).toDouble())
                        val secEnd = Offset(center.x + r * 0.9f * cos(secAngle).toFloat(), center.y + r * 0.9f * sin(secAngle).toFloat())
                        drawLine(color = Color(0xFFFF007F), start = center, end = secEnd, strokeWidth = stroke * 0.8f, cap = StrokeCap.Round)
                    }
                    Text(
                        text = timeString,
                        fontSize = if (isFullScreen) 26.sp else 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White
                    )
                }
            }
            CyberClockStyle.RETRO_TERMINAL -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0E14)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.border(1.dp, clockColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("SYS_CORE.ACTIVE", color = Color(0xFF00E676), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text("TIME > $timeString:$secString", color = clockColor, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text("BATTERY > 86% [NORMAL]", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // DATE
        if (config.showDate) {
            Text(
                text = dateString.uppercase(),
                fontSize = if (isFullScreen) 14.sp else 11.sp,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.White.copy(alpha = 0.75f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // BATTERY & BADGES
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (config.showBatteryPercent) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.BatteryChargingFull,
                        contentDescription = null,
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "88%",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            if (config.showNotificationBadges) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Notifications,
                        contentDescription = null,
                        tint = clockColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "3 APPS",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = clockColor
                    )
                }
            }
        }

        if (config.showCustomMessage && config.customStatusMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = config.customStatusMessage,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = clockColor.copy(alpha = 0.5f),
                letterSpacing = 1.sp
            )
        }
    }
}
