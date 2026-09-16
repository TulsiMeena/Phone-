package com.example.wallpaper.preview

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MotionPhotosOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wallpaper.engine.LiveWallpaperRenderer
import com.example.wallpaper.engine.RealisticWallpaperPreset
import com.example.wallpaper.engine.WallpaperPresetManager
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.service.AdvancedLiveWallpaperService

@Composable
fun FullScreenLiveWallpaperPreview(
    config: WallpaperConfig,
    onConfigChanged: (WallpaperConfig) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember { LiveWallpaperRenderer(context) }

    var isHudVisible by remember { mutableStateOf(true) }
    var isMotionEnabled by remember { mutableStateOf(true) }
    var isTouchEnabled by remember { mutableStateOf(true) }
    var touchIntensity by remember { mutableFloatStateOf(1.0f) }
    var currentPreset by remember {
        mutableStateOf(WallpaperPresetManager.getPresetForStyle(config.style))
    }

    var timeNanos by remember { mutableLongStateOf(0L) }
    var lastRenderNano by remember { mutableLongStateOf(System.nanoTime()) }
    var liveFps by remember { mutableIntStateOf(60) }
    var frameCount by remember { mutableIntStateOf(0) }
    var fpsAccumulatorTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Synchronize engine state
    LaunchedEffect(isMotionEnabled) {
        renderer.parallaxEngine.isMotionEnabled = isMotionEnabled
    }
    LaunchedEffect(isTouchEnabled, touchIntensity) {
        renderer.touchEngine.isTouchEffectsEnabled = isTouchEnabled
        renderer.touchEngine.touchIntensity = touchIntensity
    }

    // Start/Stop sensors with lifecycle
    DisposableEffect(Unit) {
        renderer.startSensors()
        onDispose {
            renderer.stopSensors()
        }
    }

    // High performance 60 FPS animation loop
    LaunchedEffect(Unit) {
        while (true) {
            withFrameNanos { now ->
                timeNanos = now
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("fullscreen_wallpaper_preview_container")
    ) {
        // --- REAL-TIME LIVE WALLPAPER CANVAS ---
        androidx.compose.foundation.Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isTouchEnabled, currentPreset) {
                    if (!isTouchEnabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val pType = currentPreset.particleType
                        renderer.touchEngine.onTouchDown(
                            pointerId = down.id.value.toInt(),
                            x = down.position.x,
                            y = down.position.y,
                            pressure = down.pressure,
                            wallpaperType = pType
                        )

                        while (true) {
                            val event = awaitPointerEvent()
                            val currentPointer = event.changes.firstOrNull { it.id == down.id }
                            if (currentPointer == null || !currentPointer.pressed) {
                                renderer.touchEngine.onTouchUp(down.id.value.toInt())
                                break
                            } else {
                                renderer.touchEngine.onTouchMove(
                                    pointerId = currentPointer.id.value.toInt(),
                                    x = currentPointer.position.x,
                                    y = currentPointer.position.y,
                                    pressure = currentPointer.pressure,
                                    wallpaperType = pType
                                )
                            }
                        }
                    }
                }
        ) {
            val nowNano = timeNanos
            val dtSec = ((nowNano - lastRenderNano) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastRenderNano = nowNano

            // Calculate live FPS
            frameCount++
            val nowMs = System.currentTimeMillis()
            if (nowMs - fpsAccumulatorTime >= 500) {
                liveFps = ((frameCount * 1000f) / (nowMs - fpsAccumulatorTime)).toInt().coerceIn(30, 120)
                frameCount = 0
                fpsAccumulatorTime = nowMs
            }

            val w = size.width.toInt().coerceAtLeast(1)
            val h = size.height.toInt().coerceAtLeast(1)
            renderer.setDimensions(w, h)

            drawIntoCanvas { composeCanvas ->
                renderer.render(
                    canvas = composeCanvas.nativeCanvas,
                    config = config.copy(style = currentPreset.style),
                    dtSec = dtSec,
                    batterySaverMode = config.batterySaverMode
                )
            }
        }

        // --- TOP OVERLAY BAR ---
        AnimatedVisibility(
            visible = isHudVisible,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xCC0D1525), CircleShape)
                            .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f), CircleShape)
                            .testTag("preview_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = currentPreset.emoji,
                                fontSize = 18.sp
                            )
                            Text(
                                text = currentPreset.title,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Physics Live Wallpaper Engine",
                            fontSize = 11.sp,
                            color = Color(0xFF8B9CB5)
                        )
                    }
                }

                // Live FPS Badge
                Surface(
                    color = Color(0xDD0D1525),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF00E676), CircleShape)
                        )
                        Text(
                            text = "$liveFps FPS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676)
                        )
                    }
                }
            }
        }

        // --- HUD TOGGLE BUTTON (FLOATING) ---
        IconButton(
            onClick = { isHudVisible = !isHudVisible },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 80.dp, end = 16.dp)
                .size(40.dp)
                .background(Color(0xBB0D1525), CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                .testTag("toggle_hud_visibility_button")
        ) {
            Icon(
                imageVector = if (isHudVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                contentDescription = "Toggle Controls",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        }

        // --- BOTTOM CONTROLS PANEL ---
        AnimatedVisibility(
            visible = isHudVisible,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
                    .testTag("preview_controls_panel"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xED0D1525)),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF00E5FF).copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Wallpaper Presets Carousel
                    Text(
                        text = "SELECT LIVE WALLPAPER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                        letterSpacing = 1.sp
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(WallpaperPresetManager.PRESETS) { preset ->
                            val isSelected = preset.id == currentPreset.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.22f) else Color(0xFF131C2D),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.2.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color(0x33FFFFFF)
                                ),
                                modifier = Modifier
                                    .clickable {
                                        currentPreset = preset
                                        val updated = WallpaperPresetManager.applyPresetToConfig(preset, config)
                                        onConfigChanged(updated)
                                    }
                                    .testTag("preset_chip_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(preset.emoji, fontSize = 16.sp)
                                    Text(
                                        text = preset.title,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Interactive Toggles Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Motion Parallax Toggle
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.MotionPhotosOn,
                                contentDescription = "Motion Effect",
                                tint = if (isMotionEnabled) Color(0xFF00E5FF) else Color(0xFF8B9CB5),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Motion Parallax",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Switch(
                                checked = isMotionEnabled,
                                onCheckedChange = { isMotionEnabled = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF00E5FF),
                                    checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.testTag("toggle_motion_effect_switch")
                            )
                        }

                        // Touch Effect Toggle
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = "Touch Interaction",
                                tint = if (isTouchEnabled) Color(0xFF7C4DFF) else Color(0xFF8B9CB5),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Touch Effect",
                                fontSize = 13.sp,
                                color = Color.White
                            )
                            Switch(
                                checked = isTouchEnabled,
                                onCheckedChange = { isTouchEnabled = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF7C4DFF),
                                    checkedTrackColor = Color(0xFF7C4DFF).copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.testTag("toggle_touch_effect_switch")
                            )
                        }
                    }

                    // Touch Intensity Slider
                    if (isTouchEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Touch Reaction Force", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                                Text("${(touchIntensity * 100).toInt()}%", fontSize = 12.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = touchIntensity,
                                onValueChange = { touchIntensity = it },
                                valueRange = 0.2f..2.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF00E5FF),
                                    activeTrackColor = Color(0xFF00E5FF),
                                    inactiveTrackColor = Color(0x33FFFFFF)
                                ),
                                modifier = Modifier.testTag("touch_intensity_slider")
                            )
                        }
                    }

                    // Apply Wallpaper Button
                    Button(
                        onClick = {
                            applySystemLiveWallpaper(context)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("apply_wallpaper_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E5FF)
                        )
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wallpaper,
                                contentDescription = "Apply",
                                tint = Color(0xFF06090F)
                            )
                            Text(
                                text = "Apply as Phone Live Wallpaper",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF06090F)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun applySystemLiveWallpaper(context: Context) {
    try {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(context, AdvancedLiveWallpaperService::class.java)
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val fallbackIntent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open Live Wallpaper chooser: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
