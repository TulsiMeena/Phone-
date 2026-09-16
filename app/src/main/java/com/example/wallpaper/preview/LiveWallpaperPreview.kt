package com.example.wallpaper.preview

import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.wallpaper.engine.AdaptiveQualityProfile
import com.example.wallpaper.engine.InteractiveFishEngine
import com.example.wallpaper.engine.LiveWallpaperRenderer
import com.example.wallpaper.engine.SensorMotionTracker
import com.example.wallpaper.engine.TouchInteractionTracker
import com.example.wallpaper.engine.WallpaperPerformanceManager
import com.example.wallpaper.engine.WallpaperPresetManager
import com.example.wallpaper.engine.WallpaperRenderer
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WallpaperTouchIntensity
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LiveWallpaperPreview(
    config: WallpaperConfig,
    simulatedTiltX: Float? = null,
    simulatedTiltY: Float? = null,
    isChargingSimulated: Boolean = false,
    isFullChargeSimulated: Boolean = false,
    onFpsSampled: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val renderer = remember { WallpaperRenderer() }
    val realisticRenderer = remember(context) { LiveWallpaperRenderer(context) }
    val motionTracker = remember(context) { SensorMotionTracker(context) }
    val touchTracker = remember { TouchInteractionTracker(maxTouchPoints = 8, maxTrailSegments = 40) }
    val fishEngine = remember { InteractiveFishEngine() }
    val performanceManager = remember(context) { WallpaperPerformanceManager.getInstance(context) }

    DisposableEffect(motionTracker) {
        motionTracker.startListening()
        realisticRenderer.startSensors()
        onDispose {
            motionTracker.stopListening()
            realisticRenderer.stopSensors()
        }
    }

    LaunchedEffect(config.calibrationOffsetX, config.calibrationOffsetY) {
        motionTracker.setCalibration(config.calibrationOffsetX, config.calibrationOffsetY)
    }

    var timeNanos by remember { mutableLongStateOf(System.nanoTime()) }
    var lastRenderNano by remember { mutableLongStateOf(System.nanoTime()) }

    LaunchedEffect(config.fpsLimit) {
        val targetFps = config.fpsLimit.targetFps.coerceIn(24, 120)
        val frameDurationNs = 1_000_000_000L / targetFps
        var lastFrame = System.nanoTime()

        while (isActive) {
            withFrameNanos { now ->
                val elapsed = now - lastFrame
                if (elapsed >= frameDurationNs) {
                    lastFrame = now
                    timeNanos = now
                }
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .border(
                1.6.dp,
                Brush.linearGradient(
                    listOf(
                        Color(0xFF00E5FF).copy(alpha = 0.7f),
                        Color(0xFF7C4DFF).copy(alpha = 0.7f),
                        Color(0xFFFF007F).copy(alpha = 0.5f)
                    )
                ),
                RoundedCornerShape(22.dp)
            )
            .background(Color(0xFF05080E))
            .testTag("live_wallpaper_preview_container")
            .pointerInput(config.isVideoWallpaperEnabled, config.isInteractiveFishEnabled, config.fishIntensity, config.touchEffect, config.touchIntensity, config.touchTrailEnabled) {
                if (config.isVideoWallpaperEnabled && config.isInteractiveFishEnabled) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        fishEngine.spawnFish(
                            tapX = down.position.x,
                            tapY = down.position.y,
                            screenWidth = size.width.toFloat(),
                            screenHeight = size.height.toFloat(),
                            intensityMultiplier = config.fishIntensity
                        )
                    }
                } else {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val pType = WallpaperPresetManager.getPresetForStyle(config.style).particleType
                        realisticRenderer.touchEngine.onTouchDown(
                            down.id.value.toInt(), down.position.x, down.position.y, down.pressure, pType
                        )
                        touchTracker.addTouch(
                            pointerId = down.id.value.toInt(),
                            x = down.position.x,
                            y = down.position.y,
                            effect = config.touchEffect,
                            intensity = config.touchIntensity,
                            maxRadius = 380f,
                            colorHex = config.primaryColorHex,
                            trailEnabled = config.touchTrailEnabled
                        )

                        while (true) {
                            val event = awaitPointerEvent()
                            val changes = event.changes
                            if (changes.isEmpty() || changes.none { it.pressed }) {
                                changes.forEach {
                                    realisticRenderer.touchEngine.onTouchUp(it.id.value.toInt())
                                    touchTracker.releaseTouch(it.id.value.toInt())
                                }
                                break
                            }

                            changes.forEach { change ->
                                if (change.pressed) {
                                    realisticRenderer.touchEngine.onTouchMove(
                                        change.id.value.toInt(), change.position.x, change.position.y, change.pressure, pType
                                    )
                                    touchTracker.addTouch(
                                        pointerId = change.id.value.toInt(),
                                        x = change.position.x,
                                        y = change.position.y,
                                        effect = config.touchEffect,
                                        intensity = config.touchIntensity,
                                        maxRadius = 380f,
                                        colorHex = config.primaryColorHex,
                                        trailEnabled = config.touchTrailEnabled
                                    )
                                } else {
                                    realisticRenderer.touchEngine.onTouchUp(change.id.value.toInt())
                                    touchTracker.releaseTouch(change.id.value.toInt())
                                }
                            }
                        }
                    }
                }
            }
    ) {
        if (config.isVideoWallpaperEnabled) {
            androidx.compose.runtime.key(config.videoFilePath) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                private var previewPlayer: MediaPlayer? = null

                                override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                                    try {
                                        val mp = MediaPlayer()
                                        previewPlayer = mp
                                        mp.setSurface(Surface(st))
                                        com.example.wallpaper.util.VideoWallpaperHelper.setupMediaPlayerDataSource(
                                            ctx,
                                            mp,
                                            config.videoFilePath
                                        )
                                        mp.isLooping = config.isVideoLooping
                                        val vol = if (config.isVideoAudioMuted) 0f else 1f
                                        mp.setVolume(vol, vol)
                                        try {
                                            if (config.videoSpeedMultiplier != 1.0f) {
                                                mp.playbackParams = PlaybackParams().apply {
                                                    speed = config.videoSpeedMultiplier.coerceIn(0.25f, 3.0f)
                                                }
                                            }
                                        } catch (_: Exception) {}

                                        mp.setOnPreparedListener { player ->
                                            player.start()
                                        }
                                        mp.setOnErrorListener { _, what, extra ->
                                            Log.w("LiveWallpaperPreview", "Preview MediaPlayer error: what=$what, extra=$extra")
                                            true // Suppress error dialog
                                        }
                                        mp.prepareAsync()
                                    } catch (e: Exception) {
                                        Log.e("LiveWallpaperPreview", "Error starting preview player", e)
                                    }
                                }

                                override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {}

                                override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                    try {
                                        previewPlayer?.stop()
                                        previewPlayer?.release()
                                    } catch (_: Exception) {}
                                    previewPlayer = null
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                            }
                        }
                    },
                    update = { textureView ->
                        // Dynamic updates if needed
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 🐟 Interactive Fish & Splash Overlay on Preview
            if (config.isInteractiveFishEnabled) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val nowNano = timeNanos
                    val dtSec = ((nowNano - lastRenderNano) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                    lastRenderNano = nowNano

                    fishEngine.update(dtSec, size.width, size.height)
                    drawIntoCanvas { composeCanvas ->
                        fishEngine.draw(composeCanvas.nativeCanvas, size.width, size.height)
                    }
                }
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val nowNano = timeNanos
                val dtSec = ((nowNano - lastRenderNano) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastRenderNano = nowNano

                val width = size.width.toInt().coerceAtLeast(1)
                val height = size.height.toInt().coerceAtLeast(1)
                realisticRenderer.setDimensions(width, height)
                performanceManager.recordFrame()
                onFpsSampled(60)

                drawIntoCanvas { composeCanvas ->
                    realisticRenderer.render(
                        canvas = composeCanvas.nativeCanvas,
                        config = config,
                        dtSec = dtSec,
                        batterySaverMode = config.batterySaverMode
                    )
                }
            }
        }
    }
}
