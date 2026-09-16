package com.example.launcher.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.engine.CircularGeometryEngine
import com.example.launcher.engine.NodeLayoutState
import com.example.launcher.model.AppCategory
import com.example.launcher.model.AppLauncherItem
import com.example.launcher.model.CircularLauncherConfig
import com.example.launcher.model.LauncherDockSide
import com.example.launcher.model.LauncherLayoutMode
import com.example.launcher.service.CircularOverlayLauncherService
import com.example.launcher.util.AppIconHelper
import com.example.launcher.util.InstalledAppsLoader
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.roundToInt

@Composable
fun CircularLauncherScreen(
    config: CircularLauncherConfig,
    onUpdateConfig: (CircularLauncherConfig) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }
    val scope = rememberCoroutineScope()

    // Apps repository
    var allApps by remember { mutableStateOf<List<AppLauncherItem>>(emptyList()) }
    LaunchedEffect(config.favoritePackageNames) {
        allApps = InstalledAppsLoader.loadInstalledApps(context, config.favoritePackageNames)
    }

    // Filter apps based on category and search text
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }

    val filteredApps by remember(allApps, searchQuery, selectedCategory) {
        derivedStateOf {
            allApps.filter { app ->
                val matchesCategory = when (selectedCategory) {
                    AppCategory.ALL -> true
                    AppCategory.FAVORITES -> app.isFavorite
                    else -> app.category == selectedCategory
                }
                val matchesQuery = searchQuery.isBlank() ||
                        app.label.contains(searchQuery, ignoreCase = true) ||
                        app.packageName.contains(searchQuery, ignoreCase = true)
                matchesCategory && matchesQuery
            }
        }
    }

    // Rotation angle state with inertia
    var rotationAngle by remember { mutableFloatStateOf(0f) }
    var angularVelocity by remember { mutableFloatStateOf(0f) }
    var touchX by remember { mutableFloatStateOf(-1f) }
    var touchY by remember { mutableFloatStateOf(-1f) }

    // Selected app node for details hub
    var selectedApp by remember { mutableStateOf<AppLauncherItem?>(null) }
    LaunchedEffect(filteredApps) {
        if (selectedApp == null && filteredApps.isNotEmpty()) {
            selectedApp = filteredApps.first()
        }
    }

    // Continuous smooth 60fps auto-glide & physics inertia loop
    LaunchedEffect(config.autoSpin, config.autoSpinSpeed) {
        while (true) {
            kotlinx.coroutines.delay(16)
            val baseDrift = if (config.autoSpin) config.autoSpinSpeed * 1.35f else 0.35f
            rotationAngle = (rotationAngle + baseDrift + angularVelocity) % 360f
            if (kotlin.math.abs(angularVelocity) > 0.02f) {
                angularVelocity *= 0.95f // smooth friction decay
            } else {
                angularVelocity = 0f
            }
        }
    }

    // Time ticker for wave / organic fluid animations
    val infiniteTransition = rememberInfiniteTransition(label = "launcher_ticker")
    val animTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "anim_time"
    )

    // Fullscreen interactive mode state
    var isFullscreenMode by remember { mutableStateOf(false) }

    val glowColor = remember(config.glowTintHex) { Color(config.glowTintHex) }
    val backgroundColor = if (config.isAmoledBlackMode) Color(0xFF000000) else Color(0xFF090D14)

    // Haptic pulse helper
    val triggerHaptic = {
        if (config.isHapticFeedbackEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(12)
                }
            } catch (_: Exception) {
                // Safeguard against missing permission or hardware vibrator restrictions
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        if (!isFullscreenMode) {
            // Normal Editor & Launcher View
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp)
            ) {
                // Header
                LauncherHeader(
                    layoutMode = config.layoutMode,
                    onBack = onBack,
                    onToggleFullscreen = { isFullscreenMode = true },
                    onRefreshApps = {
                        allApps = InstalledAppsLoader.loadInstalledApps(context, config.favoritePackageNames)
                    }
                )

                // Phone Home Screen Integration Card
                PhoneHomeScreenSetupCard(
                    glowColor = glowColor,
                    onLaunchHome = {
                        val homeIntent = Intent(context, HomeLauncherActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        context.startActivity(homeIntent)
                    },
                    onSetDefaultHome = {
                        try {
                            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            try {
                                val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                val intent = Intent(context, HomeLauncherActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                                context.startActivity(intent)
                            }
                        }
                    },
                    onToggleFloatingOverlay = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            ).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(intent)
                        } else {
                            CircularOverlayLauncherService.start(context)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 25 Geometry & 3D Modes Selector Carousel
                LauncherModesCarousel(
                    selectedMode = config.layoutMode,
                    glowColor = glowColor,
                    onSelectMode = { mode ->
                        triggerHaptic()
                        onUpdateConfig(config.copy(layoutMode = mode))
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Interactive Radial Canvas Viewport
                InteractiveRadialViewport(
                    items = filteredApps,
                    layoutMode = config.layoutMode,
                    orbitRadius = config.orbitRadius,
                    iconSize = config.iconSize,
                    glowColor = glowColor,
                    rotationAngle = rotationAngle,
                    timeSec = animTime,
                    selectedApp = selectedApp,
                    touchX = touchX,
                    touchY = touchY,
                    showLabels = config.showLabels,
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
                        triggerHaptic()
                    },
                    onLaunchApp = { app ->
                        triggerHaptic()
                        InstalledAppsLoader.launchApp(context, app)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp)
                        .padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Active App Launch & Quick Hub Card
                selectedApp?.let { app ->
                    AppLaunchHubCard(
                        app = app,
                        glowColor = glowColor,
                        onLaunch = {
                            triggerHaptic()
                            InstalledAppsLoader.launchApp(context, app)
                        },
                        onToggleFavorite = {
                            triggerHaptic()
                            onToggleFavorite(app.packageName)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // App Search & Category Filters
                SearchAndFilterSection(
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    selectedCategory = selectedCategory,
                    onSelectCategory = {
                        triggerHaptic()
                        selectedCategory = it
                    },
                    totalAppsCount = filteredApps.size,
                    glowColor = glowColor
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Customization Deck
                LauncherCustomizationDeck(
                    config = config,
                    glowColor = glowColor,
                    onUpdateConfig = onUpdateConfig
                )
            }
        } else {
            // Fullscreen Immersive Launcher Overlay
            FullscreenLauncherOverlay(
                items = filteredApps,
                layoutMode = config.layoutMode,
                orbitRadius = config.orbitRadius * 1.25f,
                iconSize = config.iconSize * 1.1f,
                glowColor = glowColor,
                rotationAngle = rotationAngle,
                timeSec = animTime,
                selectedApp = selectedApp,
                touchX = touchX,
                touchY = touchY,
                showLabels = config.showLabels,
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
                    triggerHaptic()
                },
                onLaunchApp = { app ->
                    triggerHaptic()
                    InstalledAppsLoader.launchApp(context, app)
                },
                onExitFullscreen = { isFullscreenMode = false }
            )
        }
    }
}

@Composable
private fun LauncherHeader(
    layoutMode: LauncherLayoutMode,
    onBack: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onRefreshApps: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF161F2E), CircleShape)
                    .testTag("launcher_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Circular Launcher",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = layoutMode.emoji, fontSize = 18.sp)
                }
                Text(
                    text = "${layoutMode.displayName} • 25 3D & Radial Styles",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(
                onClick = onRefreshApps,
                modifier = Modifier
                    .size(38.dp)
                    .background(Color(0xFF131A26), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload Apps",
                    tint = Color(0xFF00E5FF),
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF7C4DFF))),
                        CircleShape
                    )
                    .testTag("launcher_fullscreen_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Fullscreen,
                    contentDescription = "Fullscreen",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
internal fun LauncherModesCarousel(
    selectedMode: LauncherLayoutMode,
    glowColor: Color,
    onSelectMode: (LauncherLayoutMode) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LAYOUT GEOMETRY (${LauncherLayoutMode.entries.size})",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            if (selectedMode.is3D) {
                Surface(
                    color = glowColor.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, glowColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "3D DEPTH ENGINE",
                        color = glowColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LauncherLayoutMode.entries.forEach { mode ->
                val isSelected = mode == selectedMode
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) glowColor.copy(alpha = 0.22f) else Color(0xFF111824),
                    border = androidx.compose.foundation.BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) glowColor else Color.White.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier
                        .clickable { onSelectMode(mode) }
                        .testTag("mode_chip_${mode.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = mode.emoji, fontSize = 15.sp)
                        Text(
                            text = mode.displayName,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.75f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun InteractiveRadialViewport(
    items: List<AppLauncherItem>,
    layoutMode: LauncherLayoutMode,
    orbitRadius: Float,
    iconSize: Float,
    glowColor: Color,
    rotationAngle: Float,
    timeSec: Float,
    selectedApp: AppLauncherItem?,
    touchX: Float,
    touchY: Float,
    showLabels: Boolean,
    onRotateDelta: (Float) -> Unit,
    onTouchUpdate: (Float, Float) -> Unit,
    onSelectApp: (AppLauncherItem) -> Unit,
    onLaunchApp: (AppLauncherItem) -> Unit,
    cardContainer: Boolean = true,
    launchOnSingleTap: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current

    val content: @Composable () -> Unit = {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            onTouchUpdate(offset.x, offset.y)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onTouchUpdate(change.position.x, change.position.y)

                            // Compute angular delta around center
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val prevX = change.position.x - dragAmount.x - cx
                            val prevY = change.position.y - dragAmount.y - cy
                            val curX = change.position.x - cx
                            val curY = change.position.y - cy

                            val prevAngle = atan2(prevY, prevX)
                            val curAngle = atan2(curY, curX)
                            var delta = Math.toDegrees((curAngle - prevAngle).toDouble()).toFloat()
                            if (delta > 180f) delta -= 360f
                            if (delta < -180f) delta += 360f

                            onRotateDelta(delta * 1.1f)
                        },
                        onDragEnd = {
                            onTouchUpdate(-1f, -1f)
                        },
                        onDragCancel = {
                            onTouchUpdate(-1f, -1f)
                        }
                    )
                }
        ) {
            val cx = constraints.maxWidth / 2f
            val cy = constraints.maxHeight / 2f
            val radiusPx = with(density) { orbitRadius.dp.toPx() }
            val iconSizePx = with(density) { iconSize.dp.toPx() }

            // 1. Draw decorative futuristic background orbits and crosshairs
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background radial glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = radiusPx * 1.3f
                    ),
                    center = Offset(cx, cy),
                    radius = radiusPx * 1.3f
                )

                // Primary orbital track
                drawCircle(
                    color = glowColor.copy(alpha = 0.18f),
                    center = Offset(cx, cy),
                    radius = radiusPx,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )
                )

                // Secondary inner ring
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    center = Offset(cx, cy),
                    radius = radiusPx * 0.55f,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Subtle reticle crosshairs
                drawLine(
                    color = glowColor.copy(alpha = 0.15f),
                    start = Offset(cx - radiusPx * 1.15f, cy),
                    end = Offset(cx + radiusPx * 1.15f, cy),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = glowColor.copy(alpha = 0.15f),
                    start = Offset(cx, cy - radiusPx * 1.15f),
                    end = Offset(cx, cy + radiusPx * 1.15f),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // 2. Central Hub
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(76.dp)
                    .shadow(16.dp, CircleShape, spotColor = glowColor)
                    .background(Color(0xFF111A29), CircleShape)
                    .border(2.dp, Brush.sweepGradient(listOf(glowColor, Color(0xFF7C4DFF), glowColor)), CircleShape)
                    .clickable {
                        selectedApp?.let { onLaunchApp(it) }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val centerBitmap = remember(selectedApp?.packageName) {
                        selectedApp?.let { AppIconHelper.getIconImageBitmap(it.packageName, it.iconDrawable) }
                    }
                    if (centerBitmap != null) {
                        Image(
                            bitmap = centerBitmap,
                            contentDescription = selectedApp?.label,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = selectedApp?.iconEmoji ?: "🚀",
                            fontSize = 26.sp
                        )
                    }
                    Text(
                        text = "OPEN",
                        color = glowColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // 3. Compute 2D/3D Node Layouts
            val nodes = remember(items, layoutMode, rotationAngle, radiusPx, cx, cy, timeSec, touchX, touchY) {
                CircularGeometryEngine.calculateLayout(
                    items = items,
                    mode = layoutMode,
                    rotationDeg = rotationAngle,
                    orbitRadius = radiusPx,
                    centerX = cx,
                    centerY = cy,
                    timeSec = timeSec,
                    touchX = touchX,
                    touchY = touchY
                )
            }

            // 4. Render App Nodes
            nodes.forEach { node ->
                val isCurrentSelected = node.item.packageName == selectedApp?.packageName
                val nodeColor = Color(node.item.iconColorHex)

                val nodeSizeDp = with(density) { (iconSizePx * node.scale).toDp() }
                val halfSizePx = (iconSizePx * node.scale) / 2f

                val appBitmap = remember(node.item.packageName) {
                    AppIconHelper.getIconImageBitmap(node.item.packageName, node.item.iconDrawable)
                }

                val nodeBgBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x40FFFFFF),
                        if (isCurrentSelected) nodeColor.copy(alpha = 0.42f) else Color(0xDD111A29),
                        Color(0xF2080D16)
                    )
                )
                val nodeBorderBrush = if (isCurrentSelected) {
                    Brush.sweepGradient(listOf(glowColor, Color.White, glowColor))
                } else {
                    Brush.linearGradient(listOf(nodeColor.copy(alpha = 0.85f), nodeColor.copy(alpha = 0.35f)))
                }

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (node.x - halfSizePx).roundToInt(),
                                (node.y - halfSizePx).roundToInt()
                            )
                        }
                        .size(nodeSizeDp)
                        .alpha(node.alpha.coerceIn(0.2f, 1f))
                        .shadow(
                            elevation = if (isCurrentSelected) 16.dp else (6.dp * (node.z + 1f)).coerceAtLeast(3.dp),
                            shape = CircleShape,
                            spotColor = if (isCurrentSelected) glowColor else nodeColor,
                            ambientColor = nodeColor.copy(alpha = 0.45f)
                        )
                        .background(brush = nodeBgBrush, shape = CircleShape)
                        .border(
                            width = if (isCurrentSelected) 2.4.dp else 1.3.dp,
                            brush = nodeBorderBrush,
                            shape = CircleShape
                        )
                        .clickable {
                            onSelectApp(node.item)
                            if (launchOnSingleTap) {
                                onLaunchApp(node.item)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (appBitmap != null) {
                            Image(
                                bitmap = appBitmap,
                                contentDescription = node.item.label,
                                modifier = Modifier
                                    .size(nodeSizeDp * 0.70f)
                                    .clip(CircleShape)
                            )
                        } else {
                            Text(
                                text = node.item.iconEmoji,
                                fontSize = (20f * node.scale).coerceIn(12f, 28f).sp
                            )
                        }
                        if (showLabels && node.scale > 0.82f) {
                            Text(
                                text = node.item.label,
                                color = Color.White,
                                fontSize = (8.5f * node.scale).coerceIn(7f, 11f).sp,
                                fontWeight = if (isCurrentSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }

                    // Favorite badge indicator
                    if (node.item.isFavorite) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(12.dp)
                                .background(Color(0xFFFFD700), CircleShape)
                        )
                    }
                }
            }
        }
    }

    if (cardContainer) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1019)),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.35f), Color.Transparent)
                )
            ),
            modifier = modifier
        ) {
            content()
        }
    } else {
        Box(modifier = modifier) {
            content()
        }
    }
}

@Composable
private fun AppLaunchHubCard(
    app: AppLauncherItem,
    glowColor: Color,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF121927)),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, glowColor.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("app_launch_hub_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(app.iconColorHex).copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(app.iconColorHex)),
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = app.iconEmoji, fontSize = 24.sp)
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = app.label,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (app.isFavorite) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Favorite",
                                tint = Color(0xFFFFD700),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = "${app.category.displayName} • ${app.packageName}",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (app.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Pin Favorite",
                        tint = if (app.isFavorite) Color(0xFFFFD700) else Color.Gray
                    )
                }

                Button(
                    onClick = onLaunch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = glowColor,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("launch_app_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Launch,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Open", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchAndFilterSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: AppCategory,
    onSelectCategory: (AppCategory) -> Unit,
    totalAppsCount: Int,
    glowColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search installed apps...", color = Color.Gray, fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = glowColor
                )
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
                focusedContainerColor = Color(0xFF101723),
                unfocusedContainerColor = Color(0xFF0F1521),
                focusedBorderColor = glowColor,
                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("launcher_search_field")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AppCategory.entries.forEach { cat ->
                val isSelected = cat == selectedCategory
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) glowColor.copy(alpha = 0.2f) else Color(0xFF101723),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) glowColor else Color.White.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier.clickable { onSelectCategory(cat) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(text = cat.emoji, fontSize = 12.sp)
                        Text(
                            text = cat.displayName,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Showing $totalAppsCount apps in wheel",
            color = Color.White.copy(alpha = 0.45f),
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun LauncherCustomizationDeck(
    config: CircularLauncherConfig,
    glowColor: Color,
    onUpdateConfig: (CircularLauncherConfig) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101724)),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = glowColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Engine Settings & Physics",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Auto-Spin Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Auto Cosmic Rotation", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Continuously rotate orbital rings automatically", color = Color.Gray, fontSize = 11.sp)
                }
                Switch(
                    checked = config.autoSpin,
                    onCheckedChange = { onUpdateConfig(config.copy(autoSpin = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = glowColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Orbit Radius Slider
            Text(
                text = "Orbit Ring Radius: ${config.orbitRadius.toInt()} dp",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = config.orbitRadius,
                onValueChange = { onUpdateConfig(config.copy(orbitRadius = it)) },
                valueRange = 100f..220f,
                colors = SliderDefaults.colors(thumbColor = glowColor, activeTrackColor = glowColor)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Icon Bubble Size Slider
            Text(
                text = "Icon Bubble Size: ${config.iconSize.toInt()} dp",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = config.iconSize,
                onValueChange = { onUpdateConfig(config.copy(iconSize = it)) },
                valueRange = 36f..64f,
                colors = SliderDefaults.colors(thumbColor = glowColor, activeTrackColor = glowColor)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 4. AMOLED True-Black Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "AMOLED Deep Black", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Zero battery consumption background", color = Color.Gray, fontSize = 11.sp)
                }
                Switch(
                    checked = config.isAmoledBlackMode,
                    onCheckedChange = { onUpdateConfig(config.copy(isAmoledBlackMode = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = glowColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Haptic Feedback Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Rotational Haptic Ticks", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(text = "Vibrational feedback when rotating dial", color = Color.Gray, fontSize = 11.sp)
                }
                Switch(
                    checked = config.isHapticFeedbackEnabled,
                    onCheckedChange = { onUpdateConfig(config.copy(isHapticFeedbackEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = glowColor)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. Glow Accent Tint Palette
            Text(
                text = "Radial Glow Accent Tint",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            val colorPalette = listOf(
                0xFF00E5FF, // Cyan
                0xFF7C4DFF, // Purple
                0xFF00E676, // Neon Green
                0xFFFF4081, // Electric Pink
                0xFFFFD700, // Solar Gold
                0xFFFF9100  // Orange
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                colorPalette.forEach { hex ->
                    val isColorSelected = config.glowTintHex == hex
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(if (isColorSelected) 8.dp else 0.dp, CircleShape, spotColor = Color(hex))
                            .background(Color(hex), CircleShape)
                            .border(
                                width = if (isColorSelected) 2.5.dp else 0.dp,
                                color = if (isColorSelected) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onUpdateConfig(config.copy(glowTintHex = hex)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FullscreenLauncherOverlay(
    items: List<AppLauncherItem>,
    layoutMode: LauncherLayoutMode,
    orbitRadius: Float,
    iconSize: Float,
    glowColor: Color,
    rotationAngle: Float,
    timeSec: Float,
    selectedApp: AppLauncherItem?,
    touchX: Float,
    touchY: Float,
    showLabels: Boolean,
    onRotateDelta: (Float) -> Unit,
    onTouchUpdate: (Float, Float) -> Unit,
    onSelectApp: (AppLauncherItem) -> Unit,
    onLaunchApp: (AppLauncherItem) -> Unit,
    onExitFullscreen: () -> Unit
) {
    val density = LocalDensity.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE000000))
    ) {
        // Fullscreen Radial Canvas
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            onTouchUpdate(offset.x, offset.y)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onTouchUpdate(change.position.x, change.position.y)

                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val prevX = change.position.x - dragAmount.x - cx
                            val prevY = change.position.y - dragAmount.y - cy
                            val curX = change.position.x - cx
                            val curY = change.position.y - cy

                            val prevAngle = atan2(prevY, prevX)
                            val curAngle = atan2(curY, curX)
                            var delta = Math.toDegrees((curAngle - prevAngle).toDouble()).toFloat()
                            if (delta > 180f) delta -= 360f
                            if (delta < -180f) delta += 360f

                            onRotateDelta(delta * 1.15f)
                        },
                        onDragEnd = { onTouchUpdate(-1f, -1f) },
                        onDragCancel = { onTouchUpdate(-1f, -1f) }
                    )
                }
        ) {
            val cx = constraints.maxWidth / 2f
            val cy = constraints.maxHeight / 2f
            val radiusPx = with(density) { orbitRadius.dp.toPx() }
            val iconSizePx = with(density) { iconSize.dp.toPx() }

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = glowColor.copy(alpha = 0.15f),
                    center = Offset(cx, cy),
                    radius = radiusPx,
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                    )
                )
            }

            // Central Hub
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(86.dp)
                    .shadow(20.dp, CircleShape, spotColor = glowColor)
                    .background(Color(0xFF101724), CircleShape)
                    .border(2.5.dp, glowColor, CircleShape)
                    .clickable { selectedApp?.let { onLaunchApp(it) } },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = selectedApp?.iconEmoji ?: "🚀", fontSize = 32.sp)
                    Text(
                        text = "LAUNCH",
                        color = glowColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
            }

            val nodes = remember(items, layoutMode, rotationAngle, radiusPx, cx, cy, timeSec, touchX, touchY) {
                CircularGeometryEngine.calculateLayout(
                    items = items,
                    mode = layoutMode,
                    rotationDeg = rotationAngle,
                    orbitRadius = radiusPx,
                    centerX = cx,
                    centerY = cy,
                    timeSec = timeSec,
                    touchX = touchX,
                    touchY = touchY
                )
            }

            nodes.forEach { node ->
                val isCurrentSelected = node.item.packageName == selectedApp?.packageName
                val nodeColor = Color(node.item.iconColorHex)
                val nodeSizeDp = with(density) { (iconSizePx * node.scale).toDp() }
                val halfSizePx = (iconSizePx * node.scale) / 2f

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (node.x - halfSizePx).roundToInt(),
                                (node.y - halfSizePx).roundToInt()
                            )
                        }
                        .size(nodeSizeDp)
                        .alpha(node.alpha.coerceIn(0.2f, 1f))
                        .shadow(if (isCurrentSelected) 16.dp else 6.dp, CircleShape, spotColor = nodeColor)
                        .background(
                            color = if (isCurrentSelected) nodeColor.copy(alpha = 0.35f) else Color(0xFF101826),
                            shape = CircleShape
                        )
                        .border(
                            width = if (isCurrentSelected) 2.5.dp else 1.2.dp,
                            color = if (isCurrentSelected) glowColor else nodeColor.copy(alpha = 0.6f),
                            shape = CircleShape
                        )
                        .clickable {
                            onSelectApp(node.item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = node.item.iconEmoji,
                            fontSize = (22f * node.scale).coerceIn(14f, 32f).sp
                        )
                        if (showLabels && node.scale > 0.8f) {
                            Text(
                                text = node.item.label,
                                color = Color.White,
                                fontSize = (9f * node.scale).coerceIn(8f, 12f).sp,
                                fontWeight = if (isCurrentSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Exit Fullscreen Button
        IconButton(
            onClick = onExitFullscreen,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
                .size(44.dp)
                .background(Color(0xFF1E2838), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.FullscreenExit,
                contentDescription = "Exit Fullscreen",
                tint = Color.White
            )
        }

        // Active App Banner at Bottom
        selectedApp?.let { app ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
                    .fillMaxWidth(0.9f),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xDD121927),
                border = androidx.compose.foundation.BorderStroke(1.dp, glowColor.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = app.iconEmoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = app.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(text = app.category.displayName, color = Color.Gray, fontSize = 11.sp)
                        }
                    }

                    Button(
                        onClick = { onLaunchApp(app) },
                        colors = ButtonDefaults.buttonColors(containerColor = glowColor, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Open App", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneHomeScreenSetupCard(
    glowColor: Color,
    onLaunchHome: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onToggleFloatingOverlay: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF141C2B),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, glowColor.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(glowColor.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, glowColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = glowColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "📱 Phone Home Screen Launcher",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "फ़ोन की असली होम स्क्रीन या किसी भी ऐप के ऊपर चलाएं",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Two primary actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onLaunchHome,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = glowColor, contentColor = Color.Black)
                ) {
                    Text("🏠 Open Home", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = onSetDefaultHome,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF223048), contentColor = Color.White)
                ) {
                    Text("⚙️ Set Default", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onToggleFloatingOverlay,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x3300E5FF),
                    contentColor = Color.White
                )
            ) {
                Text("⭕ Start Floating Bubble on Phone Screen", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}
