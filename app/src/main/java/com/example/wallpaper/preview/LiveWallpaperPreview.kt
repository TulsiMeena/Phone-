package com.example.wallpaper.preview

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
import com.example.wallpaper.engine.AdaptiveQualityProfile
import com.example.wallpaper.engine.SensorMotionTracker
import com.example.wallpaper.engine.TouchInteractionTracker
import com.example.wallpaper.engine.WallpaperPerformanceManager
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
    val motionTracker = remember(context) { SensorMotionTracker(context) }
    val touchTracker = remember { TouchInteractionTracker(maxTouchPoints = 8, maxTrailSegments = 40) }
    val performanceManager = remember(context) { WallpaperPerformanceManager.getInstance(context) }

    DisposableEffect(motionTracker) {
        motionTracker.startListening()
        onDispose {
            motionTracker.stopListening()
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
            .pointerInput(config.touchEffect, config.touchIntensity, config.touchTrailEnabled) {
                if (config.touchEffect != WallpaperTouchEffect.OFF && config.touchIntensity != WallpaperTouchIntensity.ZERO) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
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
                                    touchTracker.releaseTouch(it.id.value.toInt())
                                }
                                break
                            }

                            changes.forEach { change ->
                                if (change.pressed) {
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
                                    touchTracker.releaseTouch(change.id.value.toInt())
                                }
                            }
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val nowNano = timeNanos
            val dtSec = ((nowNano - lastRenderNano) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastRenderNano = nowNano

            val width = size.width.toInt().coerceAtLeast(1)
            val height = size.height.toInt().coerceAtLeast(1)
            renderer.setDimensions(width, height)

            // Update Spring-damped Virtual Camera
            val cameraState = motionTracker.update(
                deltaTimeSec = dtSec,
                parallaxStrength = config.parallaxStrength,
                motionSensitivity = config.motionSensitivity,
                customSensitivityPercent = config.customSensitivityPercent,
                cinematicPreset = config.cinematicPreset,
                isMotionLocked = config.isMotionLocked,
                isReducedMotion = config.isReducedMotion,
                simulatedTiltX = simulatedTiltX,
                simulatedTiltY = simulatedTiltY
            )

            touchTracker.update(dtSec)
            performanceManager.recordFrame()
            onFpsSampled(renderer.currentFps)

            val adaptiveProfile = performanceManager.evaluateQuality(
                configuredFpsLimit = config.fpsLimit,
                configuredSaverMode = config.batterySaverMode,
                batteryLevel = 100,
                isCharging = isChargingSimulated
            )

            drawIntoCanvas { composeCanvas ->
                renderer.render(
                    canvas = composeCanvas.nativeCanvas,
                    config = config,
                    cameraState = cameraState,
                    activeTouches = touchTracker.getActivePoints(),
                    activeTrails = touchTracker.getActiveTrailSegments(),
                    deltaTimeSec = dtSec,
                    isCharging = isChargingSimulated,
                    batteryLevel = 100,
                    adaptiveProfile = adaptiveProfile,
                    isFullChargeTargetReached = isFullChargeSimulated
                )
            }
        }
    }
}
