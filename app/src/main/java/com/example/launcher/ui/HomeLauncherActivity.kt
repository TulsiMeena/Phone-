package com.example.launcher.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.MediaStore
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.launcher.data.CircularLauncherPreferences
import com.example.launcher.model.AppCategory
import com.example.launcher.model.AppLauncherItem
import com.example.launcher.model.CircularLauncherConfig
import com.example.launcher.model.LauncherLayoutMode
import com.example.launcher.util.AppIconHelper
import com.example.launcher.util.InstalledAppsLoader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Authentic Android Home Launcher Activity.
 * Runs directly on the phone's Home Screen with true wallpaper transparency,
 * instant single-tap app launch, 25 3D geometric views, and quick bottom dock.
 */
class HomeLauncherActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val preferences = remember { CircularLauncherPreferences.getInstance(applicationContext) }
            val config by preferences.configFlow.collectAsState()

            HomeScreenLauncherContent(
                config = config,
                onUpdateConfig = { preferences.updateConfig(it) },
                onToggleFavorite = { preferences.toggleFavorite(it) },
                onOpenAppSettings = {
                    val intent = Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    startActivity(intent)
                },
                onChangeDefaultHome = {
                    try {
                        val homeIntent = Intent(Settings.ACTION_HOME_SETTINGS)
                        startActivity(homeIntent)
                    } catch (_: Exception) {
                        try {
                            val manageAppsIntent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                            startActivity(manageAppsIntent)
                        } catch (_: Exception) {
                            val generalSettings = Intent(Settings.ACTION_SETTINGS)
                            startActivity(generalSettings)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun HomeScreenLauncherContent(
    config: CircularLauncherConfig,
    onUpdateConfig: (CircularLauncherConfig) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAppSettings: () -> Unit,
    onChangeDefaultHome: () -> Unit
) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }

    var allApps by remember { mutableStateOf<List<AppLauncherItem>>(emptyList()) }
    LaunchedEffect(config.favoritePackageNames) {
        allApps = InstalledAppsLoader.loadInstalledApps(context, config.favoritePackageNames)
    }

    var isAppDrawerOpen by remember { mutableStateOf(false) }
    var isModePickerOpen by remember { mutableStateOf(false) }
    var isSettingsDialogOpen by remember { mutableStateOf(false) }
    var drawerSearchQuery by remember { mutableStateOf("") }
    var drawerCategory by remember { mutableStateOf(AppCategory.ALL) }

    // Intercept back button to close overlays or reset
    BackHandler(enabled = isAppDrawerOpen || isModePickerOpen || isSettingsDialogOpen) {
        if (isAppDrawerOpen) {
            isAppDrawerOpen = false
            drawerSearchQuery = ""
        } else if (isModePickerOpen) {
            isModePickerOpen = false
        } else if (isSettingsDialogOpen) {
            isSettingsDialogOpen = false
        }
    }

    val glowColor = remember(config.glowTintHex) { Color(config.glowTintHex) }

    val triggerHaptic = {
        if (config.isHapticFeedbackEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(12)
                }
            } catch (_: Exception) {}
        }
    }

    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var angularVelocity by remember { mutableFloatStateOf(0f) }
    var touchX by remember { mutableFloatStateOf(-1f) }
    var touchY by remember { mutableFloatStateOf(-1f) }
    var selectedApp by remember { mutableStateOf<AppLauncherItem?>(null) }

    LaunchedEffect(allApps) {
        if (selectedApp == null && allApps.isNotEmpty()) {
            selectedApp = allApps.first()
        }
    }

    // Silky smooth continuous 60fps auto-movement + swipe momentum physics loop
    LaunchedEffect(config.autoSpin, config.autoSpinSpeed) {
        while (true) {
            kotlinx.coroutines.delay(16)
            // Apps are ALWAYS gracefully gliding and moving in 3D space
            val baseDrift = if (config.autoSpin) config.autoSpinSpeed * 1.35f else 0.35f
            rotationAngle = (rotationAngle + baseDrift + angularVelocity) % 360f
            if (kotlin.math.abs(angularVelocity) > 0.02f) {
                angularVelocity *= 0.95f
            } else {
                angularVelocity = 0f
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "home_ticker")
    val animTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "home_anim_time"
    )

    // Date & Time strings
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val dateFormat = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()) }
    var currentTimeString by remember { mutableStateOf(timeFormat.format(Date())) }
    var currentDateString by remember { mutableStateOf(dateFormat.format(Date())) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(1000)
            val now = Date()
            currentTimeString = timeFormat.format(now)
            currentDateString = dateFormat.format(now)
        }
    }

    // Ultra-light gradient scrim so wallpaper is 100% visible while text is crisp
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0x2A000000),
                        Color(0x00000000),
                        Color(0x3A000000)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Main Home Screen Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Section: Clean Clock, Date & Minimalist Search Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Minimal Quick Search & Action Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search Apps Pill (Tapping opens Drawer Search)
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0x55111827),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                triggerHaptic()
                                isAppDrawerOpen = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = glowColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Search apps...",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Quick Settings Gear
                    IconButton(
                        onClick = {
                            triggerHaptic()
                            isSettingsDialogOpen = true
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0x55111827), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Launcher Settings",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Digital Clock Widget
                Text(
                    text = currentTimeString,
                    color = Color.White,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.shadow(12.dp, spotColor = Color.Black)
                )
                Text(
                    text = currentDateString,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.shadow(8.dp, spotColor = Color.Black)
                )
            }

            // 2. Middle Section: Floating 3D / Circular App Wheel (Directly on Wallpaper)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                InteractiveRadialViewport(
                    items = allApps,
                    layoutMode = config.layoutMode,
                    orbitRadius = config.orbitRadius * 1.18f,
                    iconSize = config.iconSize * 1.05f,
                    glowColor = glowColor,
                    rotationAngle = rotationAngle,
                    timeSec = animTime,
                    selectedApp = selectedApp,
                    touchX = touchX,
                    touchY = touchY,
                    showLabels = config.showLabels,
                    cardContainer = false, // Transparent, no dark box over wallpaper!
                    launchOnSingleTap = true, // Single-tap immediately opens the app!
                    onRotateDelta = { delta ->
                        rotationAngle = (rotationAngle + delta) % 360f
                        angularVelocity = delta
                    },
                    onTouchUpdate = { x, y ->
                        touchX = x
                        touchY = y
                    },
                    onSelectApp = { app ->
                        selectedApp = app
                    },
                    onLaunchApp = { app ->
                        triggerHaptic()
                        InstalledAppsLoader.launchApp(context, app)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 3. Bottom Section: Floating Mode Pill & Quick Launch Dock
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Compact Floating Mode Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0x66101726),
                    border = androidx.compose.foundation.BorderStroke(1.dp, glowColor.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable {
                            triggerHaptic()
                            isModePickerOpen = !isModePickerOpen
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = config.layoutMode.emoji, fontSize = 14.sp)
                        Text(
                            text = "${config.layoutMode.displayName} ▾",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom Quick Dock (Phone, Messages, Drawer, Browser, Camera)
                HomeQuickDock(
                    allApps = allApps,
                    glowColor = glowColor,
                    onOpenDrawer = {
                        triggerHaptic()
                        isAppDrawerOpen = true
                    },
                    onLaunchApp = { app ->
                        triggerHaptic()
                        InstalledAppsLoader.launchApp(context, app)
                    }
                )
            }
        }

        // Mode Picker Bottom Sheet / Modal
        AnimatedVisibility(
            visible = isModePickerOpen,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 80.dp, start = 12.dp, end = 12.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xF0111827),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, glowColor.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Choose 3D Geometry (${LauncherLayoutMode.entries.size})",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { isModePickerOpen = false }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LauncherModesCarousel(
                        selectedMode = config.layoutMode,
                        glowColor = glowColor,
                        onSelectMode = { mode ->
                            triggerHaptic()
                            onUpdateConfig(config.copy(layoutMode = mode))
                            isModePickerOpen = false
                        }
                    )
                }
            }
        }

        // Full Screen App Drawer
        AnimatedVisibility(
            visible = isAppDrawerOpen,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            AppDrawerScreen(
                allApps = allApps,
                glowColor = glowColor,
                searchQuery = drawerSearchQuery,
                onSearchChange = { drawerSearchQuery = it },
                category = drawerCategory,
                onCategoryChange = { drawerCategory = it },
                onClose = { isAppDrawerOpen = false },
                onLaunchApp = { app ->
                    triggerHaptic()
                    InstalledAppsLoader.launchApp(context, app)
                    isAppDrawerOpen = false
                }
            )
        }

        // Settings Dialog
        if (isSettingsDialogOpen) {
            AlertDialog(
                onDismissRequest = { isSettingsDialogOpen = false },
                containerColor = Color(0xFF141D2B),
                title = {
                    Text("⚙️ Launcher Options", color = Color.White, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Customize your 3D Circular Home Screen experience:",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )

                        Button(
                            onClick = {
                                isSettingsDialogOpen = false
                                onChangeDefaultHome()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = glowColor, contentColor = Color.Black),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("📱 Set as Default Home Screen", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                isSettingsDialogOpen = false
                                onOpenAppSettings()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF223048), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("🎨 Colors & 25 Modes Setup", fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { isSettingsDialogOpen = false }) {
                        Text("Close", color = glowColor)
                    }
                }
            )
        }
    }
}

/**
 * Bottom Quick Launch Dock with 5 core applications
 */
@Composable
private fun HomeQuickDock(
    allApps: List<AppLauncherItem>,
    glowColor: Color,
    onOpenDrawer: () -> Unit,
    onLaunchApp: (AppLauncherItem) -> Unit
) {
    val context = LocalContext.current

    val dialerApp = remember(allApps) {
        allApps.find { it.packageName.contains("dialer") || it.packageName.contains("phone") }
    }
    val messageApp = remember(allApps) {
        allApps.find { it.packageName.contains("messaging") || it.packageName.contains("sms") || it.packageName.contains("whatsapp") }
    }
    val browserApp = remember(allApps) {
        allApps.find { it.packageName.contains("chrome") || it.packageName.contains("browser") }
    }
    val cameraApp = remember(allApps) {
        allApps.find { it.packageName.contains("camera") }
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color(0x660F172A),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Phone
            DockItem(
                app = dialerApp,
                fallbackEmoji = "📞",
                defaultLabel = "Phone",
                onClick = {
                    if (dialerApp != null) {
                        onLaunchApp(dialerApp)
                    } else {
                        try {
                            context.startActivity(Intent(Intent.ACTION_DIAL).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK })
                        } catch (_: Exception) {}
                    }
                }
            )

            // 2. Messages
            DockItem(
                app = messageApp,
                fallbackEmoji = "💬",
                defaultLabel = "Messages",
                onClick = {
                    if (messageApp != null) {
                        onLaunchApp(messageApp)
                    } else {
                        try {
                            context.startActivity(Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_APP_MESSAGING)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                        } catch (_: Exception) {}
                    }
                }
            )

            // 3. Central App Drawer Button
            Surface(
                modifier = Modifier
                    .size(52.dp)
                    .clickable { onOpenDrawer() },
                shape = CircleShape,
                color = glowColor.copy(alpha = 0.22f),
                border = androidx.compose.foundation.BorderStroke(2.dp, glowColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = "All Apps Drawer",
                        tint = glowColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // 4. Browser (Chrome)
            DockItem(
                app = browserApp,
                fallbackEmoji = "🌐",
                defaultLabel = "Chrome",
                onClick = {
                    if (browserApp != null) {
                        onLaunchApp(browserApp)
                    } else {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                        } catch (_: Exception) {}
                    }
                }
            )

            // 5. Camera
            DockItem(
                app = cameraApp,
                fallbackEmoji = "📷",
                defaultLabel = "Camera",
                onClick = {
                    if (cameraApp != null) {
                        onLaunchApp(cameraApp)
                    } else {
                        try {
                            context.startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            })
                        } catch (_: Exception) {}
                    }
                }
            )
        }
    }
}

@Composable
private fun DockItem(
    app: AppLauncherItem?,
    fallbackEmoji: String,
    defaultLabel: String,
    onClick: () -> Unit
) {
    val bitmap = remember(app?.packageName) {
        app?.let { AppIconHelper.getIconImageBitmap(it.packageName, it.iconDrawable) }
    }

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = app?.label ?: defaultLabel,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
            )
        } else {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = Color(0x44FFFFFF),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = app?.iconEmoji ?: fallbackEmoji, fontSize = 22.sp)
                }
            }
        }
    }
}

/**
 * Full App Drawer showing all apps in a responsive grid with search
 */
@Composable
private fun AppDrawerScreen(
    allApps: List<AppLauncherItem>,
    glowColor: Color,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    category: AppCategory,
    onCategoryChange: (AppCategory) -> Unit,
    onClose: () -> Unit,
    onLaunchApp: (AppLauncherItem) -> Unit
) {
    val filteredApps = remember(allApps, searchQuery, category) {
        allApps.filter { app ->
            val matchesCat = category == AppCategory.ALL || app.category == category
            val matchesQuery = searchQuery.isBlank() ||
                    app.label.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xF20B101B)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            // Header Search & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search ${allApps.size} apps...", color = Color.Gray, fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = glowColor)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF141D2B),
                        unfocusedContainerColor = Color(0xFF101723),
                        focusedBorderColor = glowColor,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF141D2B), CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Categories horizontal scroll
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppCategory.entries.forEach { cat ->
                    val isSelected = cat == category
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) glowColor.copy(alpha = 0.25f) else Color(0xFF141D2B),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) glowColor else Color.White.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.clickable { onCategoryChange(cat) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(cat.emoji, fontSize = 12.sp)
                            Text(
                                text = cat.displayName,
                                color = if (isSelected) Color.White else Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // App Grid (4 Columns)
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val appBitmap = remember(app.packageName) {
                        AppIconHelper.getIconImageBitmap(app.packageName, app.iconDrawable)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLaunchApp(app) }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (appBitmap != null) {
                            Image(
                                bitmap = appBitmap,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Surface(
                                modifier = Modifier.size(52.dp),
                                shape = CircleShape,
                                color = Color(app.iconColorHex).copy(alpha = 0.25f),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(app.iconColorHex))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = app.iconEmoji, fontSize = 24.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = app.label,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
