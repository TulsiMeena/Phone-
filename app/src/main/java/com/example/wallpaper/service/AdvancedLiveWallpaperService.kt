package com.example.wallpaper.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.wallpaper.data.WallpaperPreferences
import com.example.wallpaper.engine.SensorMotionTracker
import com.example.wallpaper.engine.TouchInteractionTracker
import com.example.wallpaper.engine.WallpaperPerformanceManager
import com.example.wallpaper.engine.WallpaperRenderer
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WallpaperTouchIntensity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AdvancedLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return LiveMovementWallpaperEngine()
    }

    inner class LiveMovementWallpaperEngine : Engine() {

        private val preferences = WallpaperPreferences.getInstance(applicationContext)
        private val renderer = WallpaperRenderer()
        private val motionTracker = SensorMotionTracker(applicationContext)
        private val touchTracker = TouchInteractionTracker(maxTouchPoints = 8, maxTrailSegments = 40)
        private val performanceManager = WallpaperPerformanceManager.getInstance(applicationContext)

        private val handler = Handler(Looper.getMainLooper())
        private var isVisible = false
        private var isSurfaceCreated = false

        private var currentConfig = preferences.getConfig()
        private var serviceScope: CoroutineScope? = null
        private var configCollectJob: Job? = null

        private var isCharging = false
        private var batteryLevel = 100

        // Timing
        private var lastFrameTimeNano = System.nanoTime()
        private var frameIntervalMs: Long = 16L

        private val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent == null) return
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
                batteryLevel = if (scale > 0) (level * 100) / scale else level
            }
        }

        private val drawRunnable = object : Runnable {
            override fun run() {
                if (isVisible && isSurfaceCreated) {
                    drawFrame()
                    handler.postDelayed(this, frameIntervalMs)
                }
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            setOffsetNotificationsEnabled(true)

            // Register battery broadcast listener
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            registerReceiver(batteryReceiver, filter)

            serviceScope = CoroutineScope(Dispatchers.Main)
            configCollectJob = serviceScope?.launch {
                preferences.configFlow.collectLatest { newConfig ->
                    currentConfig = newConfig
                    motionTracker.setCalibration(newConfig.calibrationOffsetX, newConfig.calibrationOffsetY)
                    updateFpsInterval(newConfig.fpsLimit.targetFps)
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.isVisible = visible
            if (visible) {
                motionTracker.startListening()
                lastFrameTimeNano = System.nanoTime()
                handler.removeCallbacks(drawRunnable)
                handler.post(drawRunnable)
            } else {
                motionTracker.stopListening()
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder?) {
            super.onSurfaceCreated(holder)
            isSurfaceCreated = true
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            renderer.setDimensions(width, height)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            isSurfaceCreated = false
            handler.removeCallbacks(drawRunnable)
        }

        override fun onTouchEvent(event: MotionEvent?) {
            super.onTouchEvent(event)
            if (event == null || currentConfig.touchEffect == WallpaperTouchEffect.OFF || currentConfig.touchIntensity == WallpaperTouchIntensity.ZERO) return

            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                    val index = event.actionIndex
                    val pointerId = event.getPointerId(index)
                    touchTracker.addTouch(
                        pointerId = pointerId,
                        x = event.getX(index),
                        y = event.getY(index),
                        effect = currentConfig.touchEffect,
                        intensity = currentConfig.touchIntensity,
                        maxRadius = 400f,
                        colorHex = currentConfig.primaryColorHex,
                        trailEnabled = currentConfig.touchTrailEnabled
                    )
                }
                MotionEvent.ACTION_MOVE -> {
                    for (i in 0 until event.pointerCount) {
                        val pointerId = event.getPointerId(i)
                        touchTracker.addTouch(
                            pointerId = pointerId,
                            x = event.getX(i),
                            y = event.getY(i),
                            effect = currentConfig.touchEffect,
                            intensity = currentConfig.touchIntensity,
                            maxRadius = 400f,
                            colorHex = currentConfig.primaryColorHex,
                            trailEnabled = currentConfig.touchTrailEnabled
                        )
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    val index = event.actionIndex
                    val pointerId = event.getPointerId(index)
                    touchTracker.releaseTouch(pointerId)
                }
            }
        }

        private fun updateFpsInterval(targetFps: Int) {
            val safeFps = targetFps.coerceIn(24, 120)
            frameIntervalMs = (1000L / safeFps)
        }

        private fun drawFrame() {
            if (!isVisible || !isSurfaceCreated) return
            val holder = surfaceHolder ?: return
            if (!holder.surface.isValid) return
            var canvas: Canvas? = null

            val nowNano = System.nanoTime()
            val dtSec = ((nowNano - lastFrameTimeNano) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastFrameTimeNano = nowNano

            try {
                canvas = holder.lockHardwareCanvas()
            } catch (_: Exception) {
                try {
                    canvas = holder.lockCanvas()
                } catch (_: Exception) {}
            }

            if (canvas != null) {
                try {
                    val cameraState = motionTracker.update(
                        deltaTimeSec = dtSec,
                        parallaxStrength = currentConfig.parallaxStrength,
                        motionSensitivity = currentConfig.motionSensitivity,
                        customSensitivityPercent = currentConfig.customSensitivityPercent,
                        cinematicPreset = currentConfig.cinematicPreset,
                        isMotionLocked = currentConfig.isMotionLocked,
                        isReducedMotion = currentConfig.isReducedMotion
                    )

                    touchTracker.update(dtSec)
                    performanceManager.recordFrame()

                    val adaptiveProfile = performanceManager.evaluateQuality(
                        configuredFpsLimit = currentConfig.fpsLimit,
                        configuredSaverMode = currentConfig.batterySaverMode,
                        batteryLevel = batteryLevel,
                        isCharging = isCharging
                    )

                    renderer.render(
                        canvas = canvas,
                        config = currentConfig,
                        cameraState = cameraState,
                        activeTouches = touchTracker.getActivePoints(),
                        activeTrails = touchTracker.getActiveTrailSegments(),
                        deltaTimeSec = dtSec,
                        isCharging = isCharging,
                        batteryLevel = batteryLevel,
                        adaptiveProfile = adaptiveProfile,
                        isFullChargeTargetReached = (batteryLevel >= 100 && isCharging)
                    )
                } finally {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: Exception) {}
                }
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            handler.removeCallbacks(drawRunnable)
            motionTracker.stopListening()
            try {
                unregisterReceiver(batteryReceiver)
            } catch (_: Exception) {}
            configCollectJob?.cancel()
            serviceScope?.cancel()
        }
    }
}
