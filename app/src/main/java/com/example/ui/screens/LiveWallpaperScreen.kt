package com.example.ui.screens

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wallpaper.model.AudioColorSyncMode
import com.example.wallpaper.model.AudioVisualizerMode
import com.example.wallpaper.model.AudioVisualizerSensitivity
import com.example.wallpaper.model.BUILT_IN_COLOR_PALETTES
import com.example.wallpaper.model.BUILT_IN_WALLPAPER_PRESETS
import com.example.wallpaper.model.CinematicEventFrequency
import com.example.wallpaper.model.CinematicMotionPreset
import com.example.wallpaper.model.ClockWidgetStyle
import com.example.wallpaper.model.ColorPalette
import com.example.wallpaper.model.CustomWallpaperProfile
import com.example.wallpaper.model.FullChargeCelebration
import com.example.wallpaper.model.GradientType
import com.example.wallpaper.model.LayerType
import com.example.wallpaper.model.ParallaxProfile
import com.example.wallpaper.model.Procedural3DObjectType
import com.example.wallpaper.model.TimeMoodProfile
import com.example.wallpaper.model.WallpaperAnimationSpeed
import com.example.wallpaper.model.WallpaperBatterySaverMode
import com.example.wallpaper.model.WallpaperChargingReaction
import com.example.wallpaper.model.WallpaperColorMode
import com.example.wallpaper.model.VideoScaleMode
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.util.VideoWallpaperHelper
import com.example.wallpaper.model.WallpaperDepthOfField
import com.example.wallpaper.model.WallpaperDiagnosticInfo
import com.example.wallpaper.engine.WallpaperPresetManager
import com.example.wallpaper.preview.FullScreenLiveWallpaperPreview
import com.example.wallpaper.model.WallpaperDoubleTapAction
import com.example.wallpaper.model.WallpaperFpsLimit
import com.example.wallpaper.model.WallpaperMotionSensitivity
import com.example.wallpaper.model.WallpaperParallaxStrength
import com.example.wallpaper.model.WallpaperShakeAction
import com.example.wallpaper.model.WallpaperStyle
import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WallpaperTouchIntensity
import com.example.wallpaper.model.WeatherFxMode
import com.example.wallpaper.preview.LiveWallpaperPreview
import com.example.wallpaper.service.AdvancedLiveWallpaperService
import java.util.Random

@Composable
fun LiveWallpaperScreen(
    config: WallpaperConfig,
    customProfiles: List<CustomWallpaperProfile>,
    recentlyUsedIds: List<String>,
    diagnostics: WallpaperDiagnosticInfo,
    onUpdateConfig: (WallpaperConfig) -> Unit,
    onSaveCustomProfile: (CustomWallpaperProfile) -> Unit,
    onDeleteCustomProfile: (String) -> Unit,
    onDuplicateCustomProfile: (CustomWallpaperProfile) -> Unit,
    onToggleFavoriteProfile: (String) -> Unit,
    onResetWallpaperSettings: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(1) }

    // Interactive simulation states
    var simulatedTiltX by remember { mutableStateOf<Float?>(null) }
    var simulatedTiltY by remember { mutableStateOf<Float?>(null) }
    var isChargingSimulated by remember { mutableStateOf(false) }
    var isFullChargeSimulated by remember { mutableStateOf(false) }
    var liveFpsSample by remember { mutableIntStateOf(60) }

    var showSaveProfileDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var isFullScreenPreviewActive by remember { mutableStateOf(false) }

    if (isFullScreenPreviewActive) {
        FullScreenLiveWallpaperPreview(
            config = config,
            onConfigChanged = onUpdateConfig,
            onDismiss = { isFullScreenPreviewActive = false }
        )
        return
    }

    val tabTitles = listOf(
        "World & Seed",
        "🌊 Ocean & Video",
        "3D Objects & Depth",
        "Parallax 2.0",
        "Weather FX",
        "Shake & Gestures",
        "Cinematic Events",
        "Color & Palettes",
        "Touch Gravity",
        "Music & FX",
        "Charging Sync",
        "Performance",
        "⏱️ 3D Clock & AMOLED"
    )

    Scaffold(
        containerColor = Color(0xFF06090F),
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF131A28), CircleShape)
                            .testTag("wallpaper_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF00E5FF)
                        )
                    }
                    Column {
                        Text(
                            text = "3D Procedural Live Wallpaper",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Ultra Premium Evolving World Engine",
                            fontSize = 12.sp,
                            color = Color(0xFF8B9CB5)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = { showResetConfirmDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF131A28), CircleShape)
                            .testTag("wallpaper_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Defaults",
                            tint = Color(0xFF8B9CB5)
                        )
                    }
                }
            }

            // Live Interactive Preview Box
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0B101A)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1C2638)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(290.dp)
                    ) {
                        LiveWallpaperPreview(
                            config = config,
                            simulatedTiltX = simulatedTiltX,
                            simulatedTiltY = simulatedTiltY,
                            isChargingSimulated = isChargingSimulated,
                            isFullChargeSimulated = isFullChargeSimulated,
                            onFpsSampled = { liveFpsSample = it },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Real-time telemetry overlay badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.Black.copy(alpha = 0.70f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(Color(0xFF00E676), CircleShape)
                                )
                                Text(
                                    text = if (config.isVideoWallpaperEnabled && config.isInteractiveFishEnabled)
                                        "$liveFpsSample FPS • Ocean Waves & Flying Fish • Tap Preview!"
                                    else if (config.isVideoWallpaperEnabled)
                                        "$liveFpsSample FPS • Video Live Wallpaper Active"
                                    else
                                        "$liveFpsSample FPS • 5-Plane 3D • Seed #${config.sceneSeed % 10000}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFE0F7FA)
                                )
                            }
                        }

                        // Fullscreen Interactive Preview Launcher Button
                        Button(
                            onClick = { isFullScreenPreviewActive = true },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .testTag("open_fullscreen_preview_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xDD0D1525)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.6f)),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = "Full Screen",
                                    tint = Color(0xFF00E5FF),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Full Screen",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00E5FF)
                                )
                            }
                        }
                    }

                    // Controls under preview (Context-aware: Fish controls in Ocean/Video mode, Sensors in 3D mode)
                    if (config.isVideoWallpaperEnabled) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF00E5FF).copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("🐟", fontSize = 18.sp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Interactive Fish Effect",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (config.isInteractiveFishEnabled)
                                            "Tap preview or home screen to leap fish!"
                                        else
                                            "Paused. Switch ON to enable touch jumps.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF80DEEA)
                                    )
                                }
                                Switch(
                                    checked = config.isInteractiveFishEnabled,
                                    onCheckedChange = { onUpdateConfig(config.copy(isInteractiveFishEnabled = it)) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF)),
                                    modifier = Modifier.testTag("preview_quick_fish_toggle")
                                )
                            }
                        }

                        if (config.isInteractiveFishEnabled) {
                            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Fish Leap Force & Frequency", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                                    Text(
                                        when (config.fishIntensity) {
                                            0.5f -> "Gentle (0.5x)"
                                            1.5f -> "Dynamic (1.5x)"
                                            2.0f -> "Hyper (2.0x)"
                                            else -> "Normal (1.0x)"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00E5FF)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(0.5f to "Gentle", 1.0f to "Normal", 1.5f to "Dynamic", 2.0f to "Hyper").forEach { (mult, label) ->
                                        val isSelected = config.fishIntensity == mult
                                        Surface(
                                            color = if (isSelected) Color(0xFF00E5FF) else Color(0xFF131C2A),
                                            shape = RoundedCornerShape(8.dp),
                                            border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E2C44)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onUpdateConfig(config.copy(fishIntensity = mult)) }
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                color = if (isSelected) Color.Black else Color.White,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Live Interactive Simulation Toolbar
                        Text(
                            text = "Real-Time Sensor & State Simulation",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF8B9CB5)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    simulatedTiltX = if (simulatedTiltX == -0.85f) null else -0.85f
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (simulatedTiltX == -0.85f) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sim_tilt_left_btn")
                            ) {
                                Text("Tilt Left", fontSize = 11.sp, color = Color.White)
                            }

                            OutlinedButton(
                                onClick = {
                                    simulatedTiltX = if (simulatedTiltX == 0.85f) null else 0.85f
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (simulatedTiltX == 0.85f) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sim_tilt_right_btn")
                            ) {
                                Text("Tilt Right", fontSize = 11.sp, color = Color.White)
                            }

                            OutlinedButton(
                                onClick = {
                                    isChargingSimulated = !isChargingSimulated
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isChargingSimulated) Color(0xFFFFD700).copy(alpha = 0.25f) else Color.Transparent
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1.1f)
                                    .testTag("sim_charging_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = null,
                                    tint = if (isChargingSimulated) Color(0xFFFFD700) else Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (isChargingSimulated) "Charging" else "Plug In",
                                    fontSize = 11.sp,
                                    color = if (isChargingSimulated) Color(0xFFFFD700) else Color.White
                                )
                            }
                        }
                    }

                    // System Apply Button
                    Button(
                        onClick = {
                            applySystemLiveWallpaper(context)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E5FF),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("apply_live_wallpaper_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Set as Live Wallpaper",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 🌟 12 Realistic Physics Live Wallpapers Engine Gallery
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1424)),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFF00E5FF).copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("realistic_wallpapers_carousel_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("✨", fontSize = 16.sp)
                            Text(
                                text = "REALISTIC LIVE WALLPAPERS",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E5FF),
                                letterSpacing = 0.8.sp
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF00E676).copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "60 FPS ENGINE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E676),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Text(
                        text = "Physics-simulated continuous motion with inertia, turbulence, and touch ripples.",
                        fontSize = 11.sp,
                        color = Color(0xFF8B9CB5)
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(WallpaperPresetManager.PRESETS) { preset ->
                            val isSelected = config.style == preset.style
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.22f) else Color(0xFF141D30),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.2.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color(0x33FFFFFF)
                                ),
                                modifier = Modifier
                                    .clickable {
                                        val updated = WallpaperPresetManager.applyPresetToConfig(preset, config)
                                        onUpdateConfig(updated)
                                    }
                                    .testTag("preset_button_${preset.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(preset.emoji, fontSize = 18.sp)
                                    Column {
                                        Text(
                                            text = preset.title,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White
                                        )
                                        Text(
                                            text = preset.description.take(28) + "...",
                                            fontSize = 9.sp,
                                            color = Color(0xFF8B9CB5)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Feature Deck (Clock, AMOLED, Weather, Music)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick Clock toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (config.isClockWidgetEnabled) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF101726),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (config.isClockWidgetEnabled) Color(0xFF00E5FF) else Color(0x33FFFFFF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onUpdateConfig(config.copy(isClockWidgetEnabled = !config.isClockWidgetEnabled)) }
                        .testTag("quick_clock_toggle_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("⏱️", fontSize = 16.sp)
                        Text(
                            text = if (config.isClockWidgetEnabled) "Clock ON" else "Clock",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (config.isClockWidgetEnabled) Color(0xFF00E5FF) else Color(0xFF8B9CB5)
                        )
                    }
                }

                // Quick AMOLED toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (config.isAmoledBlackMode) Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFF101726),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (config.isAmoledBlackMode) Color(0xFF00E676) else Color(0x33FFFFFF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onUpdateConfig(config.copy(isAmoledBlackMode = !config.isAmoledBlackMode)) }
                        .testTag("quick_amoled_toggle_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("🖤", fontSize = 16.sp)
                        Text(
                            text = if (config.isAmoledBlackMode) "AMOLED ON" else "AMOLED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (config.isAmoledBlackMode) Color(0xFF00E676) else Color(0xFF8B9CB5)
                        )
                    }
                }

                // Quick Weather Cycle toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (config.isWeatherEnabled) Color(0xFFFFD700).copy(alpha = 0.2f) else Color(0xFF101726),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (config.isWeatherEnabled) Color(0xFFFFD700) else Color(0x33FFFFFF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val nextMode = when (config.weatherMode) {
                                WeatherFxMode.OFF -> WeatherFxMode.RAIN_DROPLETS
                                WeatherFxMode.RAIN_DROPLETS -> WeatherFxMode.THUNDERSTORM_LIGHTNING
                                WeatherFxMode.THUNDERSTORM_LIGHTNING -> WeatherFxMode.SNOWFALL_MIST
                                WeatherFxMode.SNOWFALL_MIST -> WeatherFxMode.OFF
                                else -> WeatherFxMode.RAIN_DROPLETS
                            }
                            onUpdateConfig(config.copy(isWeatherEnabled = nextMode != WeatherFxMode.OFF, weatherMode = nextMode))
                        }
                        .testTag("quick_weather_toggle_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(config.weatherMode.emoji, fontSize = 16.sp)
                        Text(
                            text = if (config.isWeatherEnabled) config.weatherMode.label.take(8) else "Weather",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (config.isWeatherEnabled) Color(0xFFFFD700) else Color(0xFF8B9CB5)
                        )
                    }
                }

                // Quick Music Beat Pulse toggle
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (config.isMusicBeatSyncEnabled) Color(0xFFFF4081).copy(alpha = 0.2f) else Color(0xFF101726),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (config.isMusicBeatSyncEnabled) Color(0xFFFF4081) else Color(0x33FFFFFF)),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onUpdateConfig(config.copy(isMusicBeatSyncEnabled = !config.isMusicBeatSyncEnabled)) }
                        .testTag("quick_music_toggle_btn")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text("🎵", fontSize = 16.sp)
                        Text(
                            text = if (config.isMusicBeatSyncEnabled) "Beat ON" else "Beat Sync",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (config.isMusicBeatSyncEnabled) Color(0xFFFF4081) else Color(0xFF8B9CB5)
                        )
                    }
                }
            }

            // Scrollable Tab Row for Editor
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color(0xFF0B101A),
                contentColor = Color(0xFF00E5FF),
                edgePadding = 0.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color(0xFF00E5FF),
                        height = 3.dp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTab == index) Color(0xFF00E5FF) else Color(0xFF8B9CB5)
                            )
                        },
                        modifier = Modifier.testTag("wallpaper_tab_$index")
                    )
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> WorldAndSeedTab(
                    config = config,
                    customProfiles = customProfiles,
                    onUpdateConfig = onUpdateConfig,
                    onSaveProfileClick = { showSaveProfileDialog = true },
                    onDeleteProfile = onDeleteCustomProfile,
                    onDuplicateProfile = onDuplicateCustomProfile,
                    onToggleFavorite = onToggleFavoriteProfile
                )
                1 -> VideoLiveWallpaperTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                2 -> Objects3DAndDepthTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                3 -> Parallax2Tab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                4 -> WeatherFxTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                5 -> GesturesAndShakeTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                6 -> CinematicEventsTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                7 -> ColorAndPalettesTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                8 -> TouchGravityTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                9 -> MusicAudioVisualizerTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                10 -> SmartChargingSyncTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig,
                    onTriggerCelebration = {
                        isFullChargeSimulated = true
                    }
                )
                11 -> PerformanceAndDiagnosticsTab(
                    config = config,
                    diagnostics = diagnostics,
                    liveFps = liveFpsSample,
                    onUpdateConfig = onUpdateConfig
                )
                12 -> ClockAndAmoledTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
            }
        }
    }

    // Save Profile Dialog
    if (showSaveProfileDialog) {
        AlertDialog(
            onDismissRequest = { showSaveProfileDialog = false },
            title = { Text("Save Wallpaper Preset", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = newProfileName,
                    onValueChange = { newProfileName = it },
                    label = { Text("Preset Name") },
                    placeholder = { Text("e.g. My Cosmic 3D World") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newProfileName.isNotBlank()) {
                            onSaveCustomProfile(
                                CustomWallpaperProfile(
                                    name = newProfileName.trim(),
                                    config = config
                                )
                            )
                            newProfileName = ""
                            showSaveProfileDialog = false
                            Toast.makeText(context, "Preset saved with seed #${config.sceneSeed}!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveProfileDialog = false }) {
                    Text("Cancel", color = Color(0xFF8B9CB5))
                }
            },
            containerColor = Color(0xFF141C2A)
        )
    }

    // Reset Confirm Dialog
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Reset Wallpaper Settings", color = Color.White) },
            text = { Text("Restore all live wallpaper 3D engine parameters to default?", color = Color(0xFF8B9CB5)) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetWallpaperSettings()
                        showResetConfirmDialog = false
                        Toast.makeText(context, "Reset to defaults", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancel", color = Color(0xFF8B9CB5))
                }
            },
            containerColor = Color(0xFF141C2A)
        )
    }
}

// ----------------------------------------------------
// TAB 1: 🎥 VIDEO LIVE WALLPAPER
// ----------------------------------------------------
@Composable
private fun VideoLiveWallpaperTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedVideoInfo by remember(config.videoFilePath) {
        mutableStateOf(
            config.videoFilePath?.let { VideoWallpaperHelper.getVideoInfo(context, it, config.videoTitle) }
                ?: VideoWallpaperHelper.getExistingVideoInfo(context)
        )
    }

    // Photo/Video Picker launcher
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val info = VideoWallpaperHelper.saveVideoToInternalStorage(context, uri)
            if (info != null) {
                selectedVideoInfo = info
                onUpdateConfig(
                    config.copy(
                        isVideoWallpaperEnabled = true,
                        videoFilePath = info.filePath,
                        videoTitle = info.title
                    )
                )
                Toast.makeText(context, "Video loaded as Live Wallpaper!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Could not load video. Please try another.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fallback file picker launcher
    val fallbackPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val info = VideoWallpaperHelper.saveVideoToInternalStorage(context, uri)
            if (info != null) {
                selectedVideoInfo = info
                onUpdateConfig(
                    config.copy(
                        isVideoWallpaperEnabled = true,
                        videoFilePath = info.filePath,
                        videoTitle = info.title
                    )
                )
                Toast.makeText(context, "Video loaded as Live Wallpaper!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status Card: Video Wallpaper Enable / Toggle
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (config.isVideoWallpaperEnabled) Color(0xFF0F2634) else Color(0xFF131A28)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Video Live Wallpaper Mode",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (config.isVideoWallpaperEnabled)
                                "Active: Video plays on Home & Lock screen"
                            else
                                "Disabled: 3D Procedural Engine is active",
                            fontSize = 12.sp,
                            color = if (config.isVideoWallpaperEnabled) Color(0xFF00E5FF) else Color(0xFF8B9CB5)
                        )
                    }

                    Switch(
                        checked = config.isVideoWallpaperEnabled,
                        onCheckedChange = { isEnabled ->
                            if (isEnabled && config.videoFilePath.isNullOrBlank() && selectedVideoInfo == null) {
                                try {
                                    videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                } catch (_: Exception) {
                                    fallbackPickerLauncher.launch("video/*")
                                }
                            } else {
                                onUpdateConfig(
                                    config.copy(
                                        isVideoWallpaperEnabled = isEnabled,
                                        videoFilePath = if (isEnabled) (config.videoFilePath ?: selectedVideoInfo?.filePath) else config.videoFilePath
                                    )
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00E5FF),
                            checkedTrackColor = Color(0xFF005A69)
                        ),
                        modifier = Modifier.testTag("toggle_video_live_wallpaper")
                    )
                }

                if (config.isVideoWallpaperEnabled && config.videoFilePath.isNullOrBlank()) {
                    Text(
                        text = "⚠️ No video selected yet. Tap 'Select Wallpaper Video' below to choose one!",
                        fontSize = 12.sp,
                        color = Color(0xFFFFB300)
                    )
                }
            }
        }

        // Selected Video Details Card or Selector
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131A28)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Selected Video / चुनी गई वीडियो",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )

                val currentInfo = selectedVideoInfo ?: config.videoFilePath?.let { VideoWallpaperHelper.getVideoInfo(context, it, config.videoTitle) }

                if (currentInfo != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A101C), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF1E2C44), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentInfo.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E5FF),
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = Color(0xFF00E676).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Ready",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF00E676),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (currentInfo.durationMs > 0) {
                                Text(
                                    text = "⏱ ${VideoWallpaperHelper.formatDuration(currentInfo.durationMs)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF8B9CB5)
                                )
                            }
                            Text(
                                text = "📐 ${currentInfo.width}x${currentInfo.height}",
                                fontSize = 12.sp,
                                color = Color(0xFF8B9CB5)
                            )
                            if (currentInfo.sizeBytes > 0) {
                                Text(
                                    text = "💾 ${VideoWallpaperHelper.formatFileSize(currentInfo.sizeBytes)}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF8B9CB5)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                try {
                                    videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                } catch (_: Exception) {
                                    fallbackPickerLauncher.launch("video/*")
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Change Video", fontSize = 12.sp, color = Color(0xFF00E5FF))
                        }

                        OutlinedButton(
                            onClick = {
                                selectedVideoInfo = null
                                onUpdateConfig(
                                    config.copy(
                                        isVideoWallpaperEnabled = false,
                                        videoFilePath = null
                                    )
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252))
                        ) {
                            Text("Remove", fontSize = 12.sp, color = Color(0xFFFF5252))
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A101C), RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0xFF1E2C44), RoundedCornerShape(14.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "No Video Selected / कोई वीडियो नहीं चुनी गई",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF8B9CB5)
                        )
                        Text(
                            text = "Select any MP4, MKV or WebM video to use as your live background.",
                            fontSize = 12.sp,
                            color = Color(0xFF637381),
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = {
                                try {
                                    videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                } catch (_: Exception) {
                                    fallbackPickerLauncher.launch("video/*")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00E5FF),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("choose_video_button")
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Select Wallpaper Video", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Video Settings Card
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131A28)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = "Playback & Display Settings",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )

                // Mute Sound
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Mute Video Audio (साइलेंट रखें)", fontSize = 14.sp, color = Color.White)
                        Text("Recommended for battery & quiet home screen", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.isVideoAudioMuted,
                        onCheckedChange = { isMuted ->
                            onUpdateConfig(config.copy(isVideoAudioMuted = isMuted))
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF))
                    )
                }

                // Seamless Looping
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Seamless Looping (लगातार लूप)", fontSize = 14.sp, color = Color.White)
                        Text("Auto-restarts video when finished", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.isVideoLooping,
                        onCheckedChange = { isLoop ->
                            onUpdateConfig(config.copy(isVideoLooping = isLoop))
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF))
                    )
                }

                // Scaling Mode
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Screen Scaling Mode (स्क्रीन फिट मोड)", fontSize = 13.sp, color = Color(0xFF8B9CB5))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VideoScaleMode.entries.forEach { mode ->
                            val isSelected = config.videoScalingMode == mode
                            OutlinedButton(
                                onClick = { onUpdateConfig(config.copy(videoScalingMode = mode)) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                border = if (isSelected) ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF)))) else null,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Playback Speed Multiplier
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Playback Speed", fontSize = 13.sp, color = Color(0xFF8B9CB5))
                        Text("${config.videoSpeedMultiplier}x", fontSize = 13.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                            val isSelected = config.videoSpeedMultiplier == speed
                            Surface(
                                color = if (isSelected) Color(0xFF00E5FF) else Color(0xFF1B2435),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onUpdateConfig(config.copy(videoSpeedMultiplier = speed)) }
                            ) {
                                Text(
                                    text = "${speed}x",
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Instructions Card for User Video
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101826)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(18.dp))
                    Text("How to add your video / वीडियो कैसे लगाएं", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text(
                    text = "• आप चैट में अपनी वीडियो भेज सकते हैं या फाइल अपलोड कर सकते हैं, हम उसे ऐप में एम्बेड कर देंगे।\n• या आप सीधे ऊपर 'Select Wallpaper Video' पर क्लिक करके अपने फोन से कोई भी वीडियो लाइव वॉलपेपर बना सकते हैं।\n• 'Set as Live Wallpaper' दबाने पर फोन के होम और लॉक स्क्रीन पर यही वीडियो लूप होगी।",
                    fontSize = 12.sp,
                    color = Color(0xFFB0BEC5),
                    lineHeight = 18.sp
                )
            }
        }

        // Apply System Live Wallpaper button
        Button(
            onClick = { applySystemLiveWallpaper(context) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("video_apply_wallpaper_button")
        ) {
            Icon(imageVector = Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Apply as Phone Live Wallpaper", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        // Card: 🌊 Ocean Waves Preset
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1B2A)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🌊", fontSize = 20.sp)
                        Column {
                            Text(
                                text = "Uploaded Ocean Live Background",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Original 9:16 vertical ocean waves video",
                                fontSize = 11.sp,
                                color = Color(0xFF80DEEA)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            onUpdateConfig(
                                config.copy(
                                    isVideoWallpaperEnabled = true,
                                    videoFilePath = com.example.wallpaper.util.VideoWallpaperHelper.getOceanVideoPath(context),
                                    videoTitle = "Interactive Ocean Waves & Flying Fish",
                                    isVideoLooping = true,
                                    isVideoAudioMuted = true,
                                    isInteractiveFishEnabled = true
                                )
                            )
                            Toast.makeText(context, "Ocean Live Wallpaper selected!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E5FF),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("use_ocean_bg_btn")
                    ) {
                        Text("Active Preset", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Card: 🐟 Interactive Flying Fish Engine Settings
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131A28)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.3f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🐟", fontSize = 18.sp)
                            Text(
                                text = "Interactive Fish Leaps on Tap",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Detects Home Screen & Preview taps to spawn leaping fish, splash droplets & water ripple waves",
                            fontSize = 11.sp,
                            color = Color(0xFF8B9CB5)
                        )
                    }
                    Switch(
                        checked = config.isInteractiveFishEnabled,
                        onCheckedChange = { isEnabled ->
                            onUpdateConfig(config.copy(isInteractiveFishEnabled = isEnabled))
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF)),
                        modifier = Modifier.testTag("toggle_interactive_fish")
                    )
                }

                if (config.isInteractiveFishEnabled) {
                    // Fish Leap Intensity / Force
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Fish Leap Force & Height", fontSize = 13.sp, color = Color(0xFF8B9CB5))
                            Text(
                                when (config.fishIntensity) {
                                    0.5f -> "Gentle (0.5x)"
                                    1.5f -> "Dynamic (1.5x)"
                                    2.0f -> "Hyper Leaps (2.0x)"
                                    else -> "Balanced (1.0x)"
                                },
                                fontSize = 13.sp,
                                color = Color(0xFF00E5FF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0.5f to "Gentle", 1.0f to "Standard", 1.5f to "Dynamic", 2.0f to "Hyper").forEach { (speed, label) ->
                                val isSelected = config.fishIntensity == speed
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF) else Color(0xFF1B2435),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onUpdateConfig(config.copy(fishIntensity = speed)) }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Ambient Auto-jump Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ambient Fish Leaps (स्वतः कूदने वाली मछली)", fontSize = 13.sp, color = Color.White)
                            Text("Periodically leaps out even without home screen taps", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                        }
                        Switch(
                            checked = config.isAutoFishAmbientEnabled,
                            onCheckedChange = { isAmbient ->
                                onUpdateConfig(config.copy(isAutoFishAmbientEnabled = isAmbient))
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF))
                        )
                    }

                    // Visual Feature Info
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A1220), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "✨ Realistic Ocean Physics Features:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF80DEEA)
                        )
                        Text(
                            text = "• Translucent fin flutter reacting to velocity & angle\n• Multi-colored species (Ocean Cyan, Electric Gold, Coral Orange)\n• Real-time splash droplets with gravity & drag\n• Expanding ripple rings fading into ocean waves",
                            fontSize = 11.sp,
                            color = Color(0xFFB0BEC5),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 0: WORLD & PROCEDURAL SEED
// ----------------------------------------------------
@Composable
private fun WorldAndSeedTab(
    config: WallpaperConfig,
    customProfiles: List<CustomWallpaperProfile>,
    onUpdateConfig: (WallpaperConfig) -> Unit,
    onSaveProfileClick: () -> Unit,
    onDeleteProfile: (String) -> Unit,
    onDuplicateProfile: (CustomWallpaperProfile) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Procedural World Seed Controls
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Deterministic Scene Seed", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Seed #${config.sceneSeed}", fontSize = 11.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Lock Seed", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                        Switch(
                            checked = config.isSeedLocked,
                            onCheckedChange = { onUpdateConfig(config.copy(isSeedLocked = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val newSeed = Random().nextLong() and Long.MAX_VALUE
                            onUpdateConfig(config.copy(sceneSeed = newSeed))
                        },
                        enabled = !config.isSeedLocked,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New Random Seed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Procedural Style Selector
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Procedural World Environment", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Select visual engine mode (Aurora, Nebula, Galaxy, Plasma, Liquid, Energy, Digital...):", fontSize = 11.sp, color = Color(0xFF8B9CB5))

                WallpaperStyle.values().toList().chunked(3).forEach { rowStyles ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowStyles.forEach { style ->
                            val isSelected = config.style == style
                            OutlinedButton(
                                onClick = {
                                    onUpdateConfig(
                                        config.copy(
                                            style = style,
                                            primaryColorHex = style.defaultPrimaryHex,
                                            secondaryColorHex = style.defaultSecondaryHex,
                                            tertiaryColorHex = style.defaultTertiaryHex
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(style.emoji, fontSize = 16.sp)
                                    Text(
                                        style.displayName.substringBefore(" "),
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Presets with Search & Favorites
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Saved Presets & Profiles", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    OutlinedButton(
                        onClick = onSaveProfileClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00E5FF))
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save Current", fontSize = 11.sp)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search presets...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { favoritesOnly = !favoritesOnly },
                        modifier = Modifier.background(if (favoritesOnly) Color(0xFFFF4081).copy(alpha = 0.25f) else Color(0xFF1C2B42), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Filter Favorites",
                            tint = if (favoritesOnly) Color(0xFFFF4081) else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                val filteredProfiles = customProfiles.filter {
                    (searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.config.style.displayName.contains(searchQuery, ignoreCase = true)) &&
                            (!favoritesOnly || it.isFavorite)
                }

                if (filteredProfiles.isEmpty()) {
                    Text("No matching presets found", fontSize = 12.sp, color = Color(0xFF8B9CB5), modifier = Modifier.padding(vertical = 8.dp))
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filteredProfiles) { profile ->
                            val isSelected = config.style == profile.config.style && config.sceneSeed == profile.config.sceneSeed
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF122238) else Color(0xFF090E17)
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    if (isSelected) 1.6.dp else 1.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color(0xFF1F2B3E)
                                ),
                                modifier = Modifier
                                    .width(170.dp)
                                    .clickable { onUpdateConfig(profile.config) }
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(profile.config.style.emoji, fontSize = 20.sp)
                                        Row {
                                            IconButton(
                                                onClick = { onToggleFavorite(profile.id) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (profile.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                    contentDescription = null,
                                                    tint = if (profile.isFavorite) Color(0xFFFF4081) else Color(0xFF8B9CB5),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            if (!profile.isBuiltIn) {
                                                IconButton(
                                                    onClick = { onDeleteProfile(profile.id) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                    }
                                    Text(profile.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                    Text("Seed #${profile.config.sceneSeed % 10000} • ${profile.config.style.displayName.substringBefore(" ")}", fontSize = 10.sp, color = Color(0xFF8B9CB5))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 1: 3D OBJECTS & 5-PLANE DEPTH
// ----------------------------------------------------
@Composable
private fun Objects3DAndDepthTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Procedural 3D Objects
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Procedural 3D Objects in Depth Field", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Select floating geometric forms (Crystals, Rings, Polyhedra, Shards, Energy Spheres...):", fontSize = 11.sp, color = Color(0xFF8B9CB5))

                Procedural3DObjectType.values().toList().chunked(3).forEach { rowObjects ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowObjects.forEach { objType ->
                            val isSelected = config.procedural3DObject == objType
                            OutlinedButton(
                                onClick = { onUpdateConfig(config.copy(procedural3DObject = objType)) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    objType.label.substringBefore(" "),
                                    fontSize = 10.sp,
                                    color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (config.procedural3DObject != Procedural3DObjectType.NONE) {
                    // Object Count
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("3D Object Density", fontSize = 12.sp, color = Color.White)
                        Text("${config.object3DCount} Objects", fontSize = 12.sp, color = Color(0xFF00E5FF))
                    }
                    Slider(
                        value = config.object3DCount.toFloat(),
                        onValueChange = { onUpdateConfig(config.copy(object3DCount = it.toInt())) },
                        valueRange = 2f..16f,
                        steps = 13,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                    )

                    // Rotation Speed
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("3D Rotation Speed", fontSize = 12.sp, color = Color.White)
                        Text("${(config.object3DRotationSpeed * 100).toInt()}%", fontSize = 12.sp, color = Color(0xFF00E5FF))
                    }
                    Slider(
                        value = config.object3DRotationSpeed,
                        onValueChange = { onUpdateConfig(config.copy(object3DRotationSpeed = it)) },
                        valueRange = 0.2f..2.5f,
                        colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                    )
                }
            }
        }

        // 5-Plane Depth Layer Stack
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("5-Plane Depth Architecture", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Each layer has independent depth, parallax rate, and lighting:", fontSize = 11.sp, color = Color(0xFF8B9CB5))

                val layerNames = listOf(
                    "Background (Stars & Deep Nebula)",
                    "Far Objects (Distant Geometry & Light)",
                    "Middle Objects (Fluid Streams & Cores)",
                    "Near Objects (Foreground Crystals & Sparks)",
                    "Foreground (Touch Ripples & Flares)"
                )

                layerNames.forEachIndexed { idx, name ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF121B2B))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF00E5FF), CircleShape)
                            )
                            Text(name, fontSize = 11.sp, color = Color.White)
                        }
                        Text("Plane ${idx + 1}", fontSize = 10.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Depth of Field Blur
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Depth of Field Optics", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WallpaperDepthOfField.values().forEach { dof ->
                        val isSelected = config.depthOfField == dof
                        OutlinedButton(
                            onClick = { onUpdateConfig(config.copy(depthOfField = dof)) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(dof.label.substringBefore(" "), fontSize = 11.sp, color = if (isSelected) Color(0xFF00E5FF) else Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 2: PARALLAX 2.0 & CAMERA
// ----------------------------------------------------
@Composable
private fun Parallax2Tab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    val context = LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Parallax 2.0 Profile Selector
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Parallax 2.0 Multi-Axis Dynamics", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Spring-damped virtual camera with smooth tilt response:", fontSize = 11.sp, color = Color(0xFF8B9CB5))

                ParallaxProfile.values().forEach { profile ->
                    val isSelected = config.parallaxProfile == profile
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF122238) else Color(0xFF090E17))
                            .clickable { onUpdateConfig(config.copy(parallaxProfile = profile)) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(profile.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text("${(profile.factor * 100).toInt()}% parallax • ±${profile.maxOffsetDp.toInt()}dp max shift", fontSize = 10.sp, color = Color(0xFF8B9CB5))
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Parallax Strength
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Parallax Intensity", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(config.parallaxStrength.label, fontSize = 12.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    WallpaperParallaxStrength.values().forEach { str ->
                        val isSelected = config.parallaxStrength == str
                        OutlinedButton(
                            onClick = { onUpdateConfig(config.copy(parallaxStrength = str)) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                str.name.replace("TEN", "10%").replace("TWENTY_FIVE", "25%").replace("FIFTY", "50%").replace("SEVENTY_FIVE", "75%").replace("ONE_HUNDRED", "100%"),
                                fontSize = 9.sp,
                                color = if (isSelected) Color(0xFF00E5FF) else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Motion Lock & Calibration
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Sensor Calibration & Control", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Lock Motion (Freeze Sensor)", fontSize = 13.sp, color = Color.White)
                    Switch(
                        checked = config.isMotionLocked,
                        onCheckedChange = { onUpdateConfig(config.copy(isMotionLocked = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onUpdateConfig(config.copy(calibrationOffsetX = 0f, calibrationOffsetY = 0f))
                            Toast.makeText(context, "Motion Center Calibrated", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2B42)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Calibrate Center", fontSize = 12.sp, color = Color(0xFF00E5FF))
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB: DYNAMIC WEATHER FX
// ----------------------------------------------------
@Composable
private fun WeatherFxTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Master Weather Toggle
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dynamic Weather FX", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Rain splashes, thunder flash, snow drift, day/night cycle", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                }
                Switch(
                    checked = config.isWeatherEnabled,
                    onCheckedChange = { onUpdateConfig(config.copy(isWeatherEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                )
            }
        }

        // Weather Condition Selector
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Atmospheric Weather Condition", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                WeatherFxMode.entries.chunked(2).forEach { rowModes ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowModes.forEach { mode ->
                            val isSelected = config.weatherMode == mode
                            OutlinedButton(
                                onClick = { onUpdateConfig(config.copy(weatherMode = mode)) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color(0xFF1F2B3E)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(mode.emoji, fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        mode.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Atmospheric Day/Night Lighting Cycle
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Day / Night Cycle Tinting", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Adjusts sky lighting hue based on local time of day", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                }
                Switch(
                    checked = config.isDayNightShiftEnabled,
                    onCheckedChange = { onUpdateConfig(config.copy(isDayNightShiftEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                )
            }
        }

        // Particle Density Slider
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Weather Precipitation Intensity", fontSize = 13.sp, color = Color.White)
                    Text("${(config.weatherIntensity * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                }
                Slider(
                    value = config.weatherIntensity,
                    onValueChange = { onUpdateConfig(config.copy(weatherIntensity = it)) },
                    valueRange = 0.1f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                )

                // Particle Speed Slider
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Atmospheric Wind Force", fontSize = 13.sp, color = Color.White)
                    Text("${String.format("%.1f", config.weatherWindForce * 10f)} m/s", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                }
                Slider(
                    value = config.weatherWindForce,
                    onValueChange = { onUpdateConfig(config.copy(weatherWindForce = it)) },
                    valueRange = 0.0f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                )
            }
        }
    }
}

// ----------------------------------------------------
// TAB: GESTURES & SHAKE DETECTOR
// ----------------------------------------------------
@Composable
private fun GesturesAndShakeTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Master Gestures Toggle
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Enable Double Tap & Shake", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Interact with live wallpaper via physical screen & device gestures", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                }
                Switch(
                    checked = config.isDoubleTapGestureEnabled && config.isShakeGestureEnabled,
                    onCheckedChange = { onUpdateConfig(config.copy(isDoubleTapGestureEnabled = it, isShakeGestureEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                )
            }
        }

        // Double-Tap Action
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Double-Tap Screen Action", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                WallpaperDoubleTapAction.entries.forEach { action ->
                    val isSelected = config.doubleTapAction == action
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color(0xFF16253B) else Color.Transparent)
                            .clickable { onUpdateConfig(config.copy(doubleTapAction = action)) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(action.emoji, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(action.label, fontSize = 12.sp, color = if (isSelected) Color(0xFF00E5FF) else Color.White)
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Shake Action
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Device Shake Action (Accelerometer)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                WallpaperShakeAction.entries.forEach { action ->
                    val isSelected = config.shakeAction == action
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color(0xFF16253B) else Color.Transparent)
                            .clickable { onUpdateConfig(config.copy(shakeAction = action)) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(action.emoji, fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(action.label, fontSize = 12.sp, color = if (isSelected) Color(0xFF00E5FF) else Color.White)
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Motion & Gesture Tilt Sensitivity
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Gesture & Tilt Sensitivity", fontSize = 13.sp, color = Color.White)
                    Text("${(config.photoTiltSensitivity * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                }
                Slider(
                    value = config.photoTiltSensitivity,
                    onValueChange = { onUpdateConfig(config.copy(photoTiltSensitivity = it)) },
                    valueRange = 0.3f..2.0f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                )
            }
        }
    }
}

// ----------------------------------------------------
// TAB 3: CINEMATIC EVENTS & TIME MOOD
// ----------------------------------------------------
@Composable
private fun CinematicEventsTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Cinematic Events Frequency
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Spontaneous Cinematic Events", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Meteors, solar flares, energy surges that trigger dynamically:", fontSize = 11.sp, color = Color(0xFF8B9CB5))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CinematicEventFrequency.values().forEach { freq ->
                        val isSelected = config.cinematicEventFrequency == freq
                        OutlinedButton(
                            onClick = { onUpdateConfig(config.copy(cinematicEventFrequency = freq)) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(freq.label, fontSize = 10.sp, color = if (isSelected) Color(0xFF00E5FF) else Color.White)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Shooting Stars / Meteor Streaks", fontSize = 13.sp, color = Color.White)
                    Switch(
                        checked = config.meteorStreaksEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(meteorStreaksEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Energy Storm Surges", fontSize = 13.sp, color = Color.White)
                    Switch(
                        checked = config.energyStormEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(energyStormEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                    )
                }
            }
        }

        // Time Mood Profiles
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Time-of-Day Ambient Mood", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Automatically shifts visual lighting and tint based on atmospheric hour:", fontSize = 11.sp, color = Color(0xFF8B9CB5))

                TimeMoodProfile.values().forEach { mood ->
                    val isSelected = config.timeMood == mood
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF122238) else Color(0xFF090E17))
                            .clickable { onUpdateConfig(config.copy(timeMood = mood)) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(mood.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text(mood.description, fontSize = 10.sp, color = Color(0xFF8B9CB5))
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 4: COLOR STUDIO & PALETTES
// ----------------------------------------------------
@Composable
private fun ColorAndPalettesTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Palettes Selector
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Color Studio & Multi-Stop Palettes", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                BUILT_IN_COLOR_PALETTES.forEach { palette ->
                    val isSelected = config.activePaletteId == palette.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF122238) else Color(0xFF090E17))
                            .clickable {
                                onUpdateConfig(
                                    config.copy(
                                        activePaletteId = palette.id,
                                        primaryColorHex = palette.colors.getOrNull(0) ?: config.primaryColorHex,
                                        secondaryColorHex = palette.colors.getOrNull(1) ?: config.secondaryColorHex,
                                        tertiaryColorHex = palette.colors.getOrNull(2) ?: config.tertiaryColorHex
                                    )
                                )
                            }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                palette.colors.forEach { cHex ->
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(Color(cHex), CircleShape)
                                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                                    )
                                }
                            }
                            Text(palette.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Glow Intensity & Radius
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Glow Engine & Bloom", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Glow Intensity", fontSize = 12.sp, color = Color.White)
                    Text("${(config.glowIntensity * 100).toInt()}%", fontSize = 12.sp, color = Color(0xFF00E5FF))
                }
                Slider(
                    value = config.glowIntensity,
                    onValueChange = { onUpdateConfig(config.copy(glowIntensity = it)) },
                    valueRange = 0.3f..1.5f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Glow Radius Multiplier", fontSize = 12.sp, color = Color.White)
                    Text("${(config.glowRadius * 100).toInt()}%", fontSize = 12.sp, color = Color(0xFF00E5FF))
                }
                Slider(
                    value = config.glowRadius,
                    onValueChange = { onUpdateConfig(config.copy(glowRadius = it)) },
                    valueRange = 0.5f..2.0f,
                    colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                )
            }
        }
    }
}

// ----------------------------------------------------
// TAB 5: TOUCH GRAVITY & TRAILS
// ----------------------------------------------------
@Composable
private fun TouchGravityTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Touch Forcefield Mode
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Touch Interactive Physics", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                WallpaperTouchEffect.values().toList().chunked(2).forEach { rowEffects ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowEffects.forEach { effect ->
                            val isSelected = config.touchEffect == effect
                            OutlinedButton(
                                onClick = { onUpdateConfig(config.copy(touchEffect = effect)) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    effect.label,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Luminous Trails
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(14.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Luminous Sparks & Trails", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Draws trailing glowing sparks following touch gestures", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                }
                Switch(
                    checked = config.touchTrailEnabled,
                    onCheckedChange = { onUpdateConfig(config.copy(touchTrailEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                )
            }
        }
    }
}

// ----------------------------------------------------
// TAB 6: CHARGING & SYNC
// ----------------------------------------------------
@Composable
private fun SmartChargingSyncTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit,
    onTriggerCelebration: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Charging Reactions
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Charging Transformation", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Transform wallpaper visual atmosphere when plugged into charger:", fontSize = 11.sp, color = Color(0xFF8B9CB5))

                WallpaperChargingReaction.values().toList().chunked(2).forEach { rowReactions ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowReactions.forEach { reaction ->
                            val isSelected = config.chargingReaction == reaction
                            OutlinedButton(
                                onClick = { onUpdateConfig(config.copy(chargingReaction = reaction)) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) Color(0xFFFFD700).copy(alpha = 0.2f) else Color.Transparent
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(reaction.label, fontSize = 11.sp, color = if (isSelected) Color(0xFFFFD700) else Color.White)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Battery Reactive Intensity", fontSize = 13.sp, color = Color.White)
                        Text("Scales glow & motion based on current battery %", fontSize = 10.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.batteryIntensityScaleEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(batteryIntensityScaleEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFFFD700), checkedTrackColor = Color(0xFF5B4A00))
                    )
                }
            }
        }

        // Full Charge Celebration Mode
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Full Charge Celebration Effect", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                FullChargeCelebration.values().forEach { celeb ->
                    val isSelected = config.fullChargeCelebration == celeb
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF17293D) else Color.Transparent)
                            .clickable { onUpdateConfig(config.copy(fullChargeCelebration = celeb)) }
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(celeb.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            Text(celeb.description, fontSize = 10.sp, color = Color(0xFF8B9CB5))
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Button(
                    onClick = onTriggerCelebration,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C2B42)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Trigger Celebration Burst Now", fontSize = 12.sp, color = Color(0xFFFFD700))
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 7: MUSIC & AUDIO FX (BEAT-REACTIVE ENGINE)
// ----------------------------------------------------
@Composable
private fun MusicAudioVisualizerTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Visualizer Mode Selector Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
                        Text("Audio Reactive Visualizer", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Text(
                        text = if (config.audioVisualizerMode != AudioVisualizerMode.OFF) "ACTIVE" else "OFF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (config.audioVisualizerMode != AudioVisualizerMode.OFF) Color(0xFF00E676) else Color(0xFF8B9CB5)
                    )
                }

                Text(
                    text = "Live wallpaper particles and spectrum waves pulse in real-time with musical beats and acoustic frequencies.",
                    fontSize = 11.5.sp,
                    color = Color(0xFF8B9CB5)
                )

                Spacer(Modifier.height(4.dp))

                AudioVisualizerMode.values().forEach { mode ->
                    val isSelected = config.audioVisualizerMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF14243A) else Color(0xFF0A101C))
                            .border(1.dp, if (isSelected) Color(0xFF00E5FF) else Color(0xFF1A2638), RoundedCornerShape(12.dp))
                            .clickable { onUpdateConfig(config.copy(audioVisualizerMode = mode)) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(mode.emoji, fontSize = 20.sp)
                            Column {
                                Text(mode.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(mode.description, fontSize = 10.sp, color = Color(0xFF8B9CB5))
                            }
                        }
                        if (isSelected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Audio Sensitivity & Dynamics
        if (config.audioVisualizerMode != AudioVisualizerMode.OFF) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sensitivity & Frequency Tuning", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                    // Sensitivity Chips
                    Text("Response Multiplier", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AudioVisualizerSensitivity.values().forEach { sens ->
                            val isSelected = config.audioSensitivity == sens
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF0B101C),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color(0xFF1E2D44)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onUpdateConfig(config.copy(audioSensitivity = sens)) }
                            ) {
                                Text(
                                    text = sens.label.substringBefore(" "),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Simulation Intensity Slider
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Beat Intensity Preview", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                            Text("${(config.simulatedAudioIntensity * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                        }
                        Slider(
                            value = config.simulatedAudioIntensity,
                            onValueChange = { onUpdateConfig(config.copy(simulatedAudioIntensity = it)) },
                            valueRange = 0.2f..1.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00E5FF),
                                activeTrackColor = Color(0xFF00E5FF),
                                inactiveTrackColor = Color(0xFF1E2D44)
                            )
                        )
                    }

                    // Color Sync Mode
                    Text("Spectrum Color Palette Sync", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                    AudioColorSyncMode.values().forEach { colorMode ->
                        val isSelected = config.audioColorSyncMode == colorMode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF16253B) else Color.Transparent)
                                .clickable { onUpdateConfig(config.copy(audioColorSyncMode = colorMode)) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(colorMode.label, fontSize = 12.sp, color = if (isSelected) Color(0xFF00E5FF) else Color.White)
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 8: PERFORMANCE & TELEMETRY
// ----------------------------------------------------
@Composable
private fun PerformanceAndDiagnosticsTab(
    config: WallpaperConfig,
    diagnostics: WallpaperDiagnosticInfo,
    liveFps: Int,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Target FPS Limit
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Target Frame Rate Limit", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WallpaperFpsLimit.values().forEach { limit ->
                        val isSelected = config.fpsLimit == limit
                        OutlinedButton(
                            onClick = { onUpdateConfig(config.copy(fpsLimit = limit)) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "${limit.targetFps}",
                                fontSize = 10.sp,
                                color = if (isSelected) Color(0xFF00E5FF) else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Battery Saver Profile
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Adaptive Quality & Power Profiling", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Auto-Adaptive Quality", fontSize = 13.sp, color = Color.White)
                        Text("Scales particles & layers on low battery/high temp", fontSize = 10.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.autoQualityEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(autoQualityEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                    )
                }
            }
        }

        // Accessibility & Health
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Accessibility & Visual Safety", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Reduced Motion Mode", fontSize = 13.sp, color = Color.White)
                        Text("Softens camera tilt and rapid camera damping", fontSize = 10.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.isReducedMotion,
                        onCheckedChange = { onUpdateConfig(config.copy(isReducedMotion = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00E5FF), checkedTrackColor = Color(0xFF005B66))
                    )
                }
            }
        }

        // Real Telemetry Diagnostics Panel
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF080D15)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3D Engine Telemetry", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                    Text("ACTIVE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E676))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Live Measured FPS:", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                    Text("$liveFps FPS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Hardware Rendering:", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                    Text("GPU Hardware Canvas (3D)", fontSize = 12.sp, color = Color.White)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Deterministic Seed:", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                    Text("#${config.sceneSeed}", fontSize = 12.sp, color = Color(0xFF00E5FF))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Privacy & Security:", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                    Text("100% Local On-Device (0 Data Sent)", fontSize = 12.sp, color = Color(0xFF00E676))
                }
            }
        }
    }
}

// ----------------------------------------------------
// TAB 12: ⏱️ 3D CLOCK & AMOLED MODE
// ----------------------------------------------------
@Composable
private fun ClockAndAmoledTab(
    config: WallpaperConfig,
    onUpdateConfig: (WallpaperConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 📱 3D Clock & Date Widget Overlay
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Floating 3D Clock Widget", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("3D depth clock overlay that tilts with phone gyro", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.isClockWidgetEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(isClockWidgetEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00E5FF),
                            checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.35f)
                        )
                    )
                }

                if (config.isClockWidgetEnabled) {
                    Text("Widget Aesthetic Style", fontSize = 12.sp, color = Color(0xFF8B9CB5))
                    ClockWidgetStyle.values().filter { it != ClockWidgetStyle.OFF }.forEach { style ->
                        val isSelected = config.clockWidgetStyle == style
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFF16253B) else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color(0xFF1C2638),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onUpdateConfig(config.copy(clockWidgetStyle = style)) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(style.emoji, fontSize = 18.sp)
                                Text(style.label, fontSize = 13.sp, color = if (isSelected) Color(0xFF00E5FF) else Color.White)
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // 🔋 AMOLED Deep True-Black Mode
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🖤", fontSize = 16.sp)
                            Text("AMOLED Deep Black Mode", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text("Turns background pixels pure black (#000000) to maximize battery savings on OLED displays", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.isAmoledBlackMode,
                        onCheckedChange = { onUpdateConfig(config.copy(isAmoledBlackMode = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00E676),
                            checkedTrackColor = Color(0xFF00E676).copy(alpha = 0.35f)
                        )
                    )
                }
            }
        }

        // 🎵 Dynamic Music Beat Response
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1522)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1F2B3E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🎵", fontSize = 16.sp)
                            Text("Music Beat Pulse", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Text("Live wallpaper particles & waves pulse dynamically to sound rhythm", fontSize = 11.sp, color = Color(0xFF8B9CB5))
                    }
                    Switch(
                        checked = config.isMusicBeatSyncEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(isMusicBeatSyncEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00E5FF),
                            checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.35f)
                        )
                    )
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
