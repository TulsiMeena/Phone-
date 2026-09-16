package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wallpaper.model.PhotoParallaxPreset
import com.example.wallpaper.model.WallpaperConfig

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoParallaxScreen(
    config: WallpaperConfig,
    onConfigChange: (WallpaperConfig) -> Unit,
    onApplyToWallpaper: () -> Unit,
    onBack: () -> Unit
) {
    var simulatedTiltX by remember { mutableFloatStateOf(0f) }
    var simulatedTiltY by remember { mutableFloatStateOf(0f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("3D Parallax Photo Creator", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Multi-Layer Gyro Depth & Neon Contours", fontSize = 12.sp, color = Color(0xFF00E5FF))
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
            // INTERACTIVE 3D TILT PREVIEW CANVAS
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .border(1.dp, Color(config.photoNeonEdgeColorHex).copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0E18)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                simulatedTiltX = (simulatedTiltX + dragAmount.x * 0.8f).coerceIn(-120f, 120f)
                                simulatedTiltY = (simulatedTiltY + dragAmount.y * 0.8f).coerceIn(-120f, 120f)
                            }
                        }
                ) {
                    InteractivePhotoCanvas(
                        config = config,
                        tiltX = simulatedTiltX,
                        tiltY = simulatedTiltY
                    )

                    // Touch guide hint
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.TouchApp, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("DRAG TO TILT 3D LAYERS", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // MASTER 3D PHOTO TOGGLE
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
                        Text("Enable 3D Photo Parallax", fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            "Renders layered foreground subject with gyro tilt tracking",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    Switch(
                        checked = config.isPhotoParallaxEnabled,
                        onCheckedChange = { onConfigChange(config.copy(isPhotoParallaxEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF00E5FF),
                            checkedTrackColor = Color(0xFF00E5FF).copy(alpha = 0.4f)
                        )
                    )
                }
            }

            // SUBJECT PRESETS
            Text(
                "3D SUBJECT MODEL",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E5FF),
                letterSpacing = 1.sp
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(PhotoParallaxPreset.entries) { preset ->
                    val isSelected = config.photoPreset == preset
                    Card(
                        modifier = Modifier
                            .width(140.dp)
                            .clickable {
                                onConfigChange(
                                    config.copy(
                                        photoPreset = preset,
                                        photoNeonEdgeColorHex = preset.baseColorHex
                                    )
                                )
                            }
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(preset.baseColorHex) else Color.White.copy(alpha = 0.15f),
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
                            Text(preset.emoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                preset.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isSelected) Color(preset.baseColorHex) else Color.White,
                                maxLines = 1
                            )
                            Text(preset.category, fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // NEON EDGE CONTOUR COLOR
            Text(
                "NEON CONTOUR GLOW",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E5FF),
                letterSpacing = 1.sp
            )

            val neonColors = listOf(
                Pair("Cyan", 0xFF00E5FF),
                Pair("Hot Pink", 0xFFFF007F),
                Pair("Violet", 0xFF7C4DFF),
                Pair("Emerald", 0xFF00E676),
                Pair("Gold", 0xFFFFD700),
                Pair("Electric Blue", 0xFF2979FF)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(neonColors) { (name, hex) ->
                    val isSelected = config.photoNeonEdgeColorHex == hex
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .clickable { onConfigChange(config.copy(photoNeonEdgeColorHex = hex)) }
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

            // DEPTH & SENSITIVITY SLIDERS
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131A24)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Subject Depth
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subject Depth Layer", color = Color.White, fontSize = 14.sp)
                            Text("${(config.photoSubjectDepth * 100).toInt()}%", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = config.photoSubjectDepth,
                            onValueChange = { onConfigChange(config.copy(photoSubjectDepth = it)) },
                            valueRange = 0.2f..1.2f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                        )
                    }

                    // Tilt Sensitivity
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gyro Tilt Multiplier", color = Color.White, fontSize = 14.sp)
                            Text("${String.format("%.1f", config.photoTiltSensitivity)}×", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = config.photoTiltSensitivity,
                            onValueChange = { onConfigChange(config.copy(photoTiltSensitivity = it)) },
                            valueRange = 0.5f..2.5f,
                            colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = Color(0xFF00E5FF))
                        )
                    }

                    // Neon Contour toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Neon Silhouette Edge Glow", color = Color.White, fontSize = 14.sp)
                        Switch(
                            checked = config.isPhotoNeonEdgeGlowEnabled,
                            onCheckedChange = { onConfigChange(config.copy(isPhotoNeonEdgeGlowEnabled = it)) }
                        )
                    }
                }
            }

            // APPLY TO WALLPAPER BUTTON
            Button(
                onClick = onApplyToWallpaper,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Wallpaper, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("APPLY TO LIVE WALLPAPER", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@Composable
fun InteractivePhotoCanvas(
    config: WallpaperConfig,
    tiltX: Float,
    tiltY: Float
) {
    val contourColor = Color(config.photoNeonEdgeColorHex)
    val depth = config.photoSubjectDepth

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Background Starfield Grid
        val gridStep = 36f
        val bgOffset = Offset(tiltX * 0.2f, tiltY * 0.2f)
        for (x in 0..(w / gridStep).toInt()) {
            val px = (x * gridStep + bgOffset.x) % w
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(px, 0f),
                end = Offset(px, h),
                strokeWidth = 1f
            )
        }

        // Subject Offset
        val cx = w * 0.5f + tiltX * depth
        val cy = h * 0.52f + tiltY * depth

        val path = Path()
        when (config.photoPreset) {
            PhotoParallaxPreset.CYBERPUNK_SKYLINE -> {
                val left = cx - w * 0.38f
                val right = cx + w * 0.38f
                val groundY = cy + h * 0.2f

                path.moveTo(left, groundY)
                path.lineTo(left + 25f, groundY - 120f)
                path.lineTo(left + 60f, groundY - 120f)
                path.lineTo(left + 80f, groundY - 180f)
                path.lineTo(cx - 20f, groundY - 220f)
                path.lineTo(cx, groundY - 280f)
                path.lineTo(cx + 20f, groundY - 220f)
                path.lineTo(right - 60f, groundY - 160f)
                path.lineTo(right - 30f, groundY - 110f)
                path.lineTo(right, groundY)
                path.close()
            }
            PhotoParallaxPreset.CYBER_SAMURAI -> {
                path.addOval(Rect(cx - 22f, cy - 110f, cx + 22f, cy - 66f))
                path.moveTo(cx - 90f, cy + 70f)
                path.lineTo(cx + 80f, cy - 170f)
                path.lineTo(cx + 83f, cy - 168f)
                path.lineTo(cx - 87f, cy + 72f)
                path.close()
                path.moveTo(cx - 60f, cy + 90f)
                path.lineTo(cx - 45f, cy - 50f)
                path.lineTo(cx + 45f, cy - 50f)
                path.lineTo(cx + 60f, cy + 90f)
                path.close()
            }
            PhotoParallaxPreset.SPACE_EXPLORER -> {
                path.addOval(Rect(cx - 45f, cy - 120f, cx + 45f, cy - 30f))
                path.moveTo(cx - 70f, cy + 100f)
                path.lineTo(cx - 55f, cy - 25f)
                path.lineTo(cx + 55f, cy - 25f)
                path.lineTo(cx + 70f, cy + 100f)
                path.close()
            }
            PhotoParallaxPreset.HYPERCAR_NEON -> {
                val carLeft = cx - w * 0.35f
                val carRight = cx + w * 0.35f
                path.moveTo(carLeft, cy + 40f)
                path.lineTo(carLeft + 60f, cy)
                path.lineTo(cx - 40f, cy - 50f)
                path.lineTo(cx + 60f, cy - 50f)
                path.lineTo(carRight - 30f, cy + 10f)
                path.lineTo(carRight, cy + 40f)
                path.close()
            }
            PhotoParallaxPreset.PRISMATIC_CRYSTAL -> {
                path.moveTo(cx, cy - 150f)
                path.lineTo(cx + 70f, cy - 30f)
                path.lineTo(cx + 45f, cy + 120f)
                path.lineTo(cx, cy + 170f)
                path.lineTo(cx - 45f, cy + 120f)
                path.lineTo(cx - 70f, cy - 30f)
                path.close()
            }
        }

        // Fill Silhouette
        drawPath(path, Color(0xFF0F1524))

        // Neon Contour
        if (config.isPhotoNeonEdgeGlowEnabled) {
            drawPath(path, contourColor.copy(alpha = 0.35f), style = Stroke(10.dp.toPx()))
            drawPath(path, contourColor, style = Stroke(3.dp.toPx()))
        }
    }
}
