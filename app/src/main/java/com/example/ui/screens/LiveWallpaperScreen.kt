package com.example.ui.screens

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WallpaperDepthOfField
import com.example.wallpaper.model.WallpaperDiagnosticInfo
import com.example.wallpaper.model.WallpaperFpsLimit
import com.example.wallpaper.model.WallpaperMotionSensitivity
import com.example.wallpaper.model.WallpaperParallaxStrength
import com.example.wallpaper.model.WallpaperStyle
import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WallpaperTouchIntensity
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
    var selectedTab by remember { mutableIntStateOf(0) }

    // Interactive simulation states
    var simulatedTiltX by remember { mutableStateOf<Float?>(null) }
    var simulatedTiltY by remember { mutableStateOf<Float?>(null) }
    var isChargingSimulated by remember { mutableStateOf(false) }
    var isFullChargeSimulated by remember { mutableStateOf(false) }
    var liveFpsSample by remember { mutableIntStateOf(60) }

    var showSaveProfileDialog by remember { mutableStateOf(false) }
    var newProfileName by remember { mutableStateOf("") }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    val tabTitles = listOf(
        "World & Seed",
        "3D Objects & Depth",
        "Parallax 2.0",
        "Cinematic Events",
        "Color & Palettes",
        "Touch Gravity",
        "Music & FX",
        "Charging Sync",
        "Performance"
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
                                    text = "$liveFpsSample FPS • 5-Plane 3D • Seed #${config.sceneSeed % 10000}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFE0F7FA)
                                )
                            }
                        }
                    }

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
                1 -> Objects3DAndDepthTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                2 -> Parallax2Tab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                3 -> CinematicEventsTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                4 -> ColorAndPalettesTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                5 -> TouchGravityTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                6 -> MusicAudioVisualizerTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig
                )
                7 -> SmartChargingSyncTab(
                    config = config,
                    onUpdateConfig = onUpdateConfig,
                    onTriggerCelebration = {
                        isFullChargeSimulated = true
                    }
                )
                8 -> PerformanceAndDiagnosticsTab(
                    config = config,
                    diagnostics = diagnostics,
                    liveFps = liveFpsSample,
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
