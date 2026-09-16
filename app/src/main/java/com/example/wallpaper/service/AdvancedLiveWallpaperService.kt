package com.example.wallpaper.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Canvas
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.util.Log
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.wallpaper.data.WallpaperPreferences
import com.example.wallpaper.engine.LiveWallpaperRenderer
import com.example.wallpaper.engine.SensorMotionTracker
import com.example.wallpaper.engine.TouchInteractionTracker
import com.example.wallpaper.engine.VideoOverlayWallpaperRenderer
import com.example.wallpaper.engine.WallpaperPerformanceManager
import com.example.wallpaper.engine.WallpaperPresetManager
import com.example.wallpaper.engine.WallpaperRenderer
import com.example.wallpaper.model.VideoScaleMode
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WallpaperDoubleTapAction
import com.example.wallpaper.model.WallpaperShakeAction
import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WallpaperTouchIntensity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File

class AdvancedLiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return LiveMovementWallpaperEngine()
    }

    inner class LiveMovementWallpaperEngine : Engine() {

        private val preferences = WallpaperPreferences.getInstance(applicationContext)
        private val renderer = WallpaperRenderer()
        private val liveWallpaperRenderer = LiveWallpaperRenderer(applicationContext)
        private val motionTracker = SensorMotionTracker(applicationContext)
        private val touchTracker = TouchInteractionTracker(maxTouchPoints = 8, maxTrailSegments = 40)
        private val performanceManager = WallpaperPerformanceManager.getInstance(applicationContext)
        private var gestureDetector: com.example.util.GestureDetectorHelper? = null
        private var lastTapTimeMs = 0L
        private var lastTapX = 0f
        private var lastTapY = 0f

        private val handler = Handler(Looper.getMainLooper())
        private var isVisible = false
        private var isSurfaceCreated = false

        private var currentConfig = preferences.getConfig()
        private var serviceScope: CoroutineScope? = null
        private var configCollectJob: Job? = null

        // Video Live Wallpaper
        private var videoMediaPlayer: MediaPlayer? = null
        private var isVideoPrepared = false
        private val videoOverlayRenderer = VideoOverlayWallpaperRenderer()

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
                    if (currentConfig.isVideoWallpaperEnabled && !currentConfig.videoFilePath.isNullOrBlank() && videoOverlayRenderer.isReady()) {
                        val now = System.nanoTime()
                        val dtSec = ((now - lastFrameTimeNano) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                        lastFrameTimeNano = now
                        videoOverlayRenderer.renderFrame(dtSec, currentConfig.isInteractiveFishEnabled)
                        handler.postDelayed(this, frameIntervalMs)
                    } else if (!currentConfig.isVideoWallpaperEnabled || currentConfig.videoFilePath.isNullOrBlank()) {
                        drawFrame()
                        handler.postDelayed(this, frameIntervalMs)
                    }
                }
            }
        }

        private fun releaseVideoMediaPlayer() {
            try {
                videoMediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        mp.stop()
                    }
                    mp.reset()
                    mp.release()
                }
            } catch (_: Exception) {}
            videoMediaPlayer = null
            isVideoPrepared = false
        }

        private fun setupVideoMediaPlayer() {
            val holder = surfaceHolder ?: return
            if (!holder.surface.isValid) return

            val path = currentConfig.videoFilePath
            releaseVideoMediaPlayer()
            videoOverlayRenderer.release()

            var eglInitSuccess = false
            val frame = holder.surfaceFrame
            val width = if (frame.width() > 0) frame.width() else 1080
            val height = if (frame.height() > 0) frame.height() else 1920

            if (currentConfig.isInteractiveFishEnabled) {
                try {
                    eglInitSuccess = videoOverlayRenderer.initEgl(holder.surface, width, height)
                } catch (e: Exception) {
                    Log.e("LiveWallpaper", "Failed to initialize EGL video overlay renderer", e)
                }
            }

            val targetSurface = if (eglInitSuccess && videoOverlayRenderer.getVideoSurface() != null) {
                videoOverlayRenderer.getVideoSurface()
            } else {
                holder.surface
            }

            try {
                videoMediaPlayer = MediaPlayer().apply {
                    setSurface(targetSurface)
                    val dataSetSuccess = com.example.wallpaper.util.VideoWallpaperHelper.setupMediaPlayerDataSource(
                        applicationContext,
                        this,
                        path
                    )
                    if (!dataSetSuccess) {
                        Log.e("LiveWallpaper", "Failed to set data source for video wallpaper: $path")
                    }
                    isLooping = currentConfig.isVideoLooping
                    val vol = if (currentConfig.isVideoAudioMuted) 0f else 1f
                    setVolume(vol, vol)
                    setVideoScalingMode(
                        if (currentConfig.videoScalingMode == VideoScaleMode.FIT_CENTER)
                            MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT
                        else
                            MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING
                    )
                    setOnPreparedListener { mp ->
                        isVideoPrepared = true
                        try {
                            if (currentConfig.videoSpeedMultiplier != 1.0f) {
                                mp.playbackParams = PlaybackParams().apply {
                                    speed = currentConfig.videoSpeedMultiplier.coerceIn(0.25f, 3.0f)
                                }
                            }
                        } catch (_: Exception) {}
                        if (isVisible) {
                            mp.start()
                            if (eglInitSuccess) {
                                lastFrameTimeNano = System.nanoTime()
                                handler.removeCallbacks(drawRunnable)
                                handler.post(drawRunnable)
                            }
                        }
                    }
                    setOnCompletionListener { mp ->
                        if (currentConfig.isVideoLooping) {
                            mp.seekTo(0)
                            mp.start()
                        }
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e("LiveWallpaper", "MediaPlayer error: what=$what, extra=$extra")
                        releaseVideoMediaPlayer()
                        videoOverlayRenderer.release()
                        if (isVisible && isSurfaceCreated) {
                            handler.removeCallbacks(drawRunnable)
                            handler.post(drawRunnable)
                        }
                        true
                    }
                    prepareAsync()
                }
            } catch (e: Exception) {
                Log.e("LiveWallpaper", "Failed to setup MediaPlayer for video wallpaper", e)
                releaseVideoMediaPlayer()
                videoOverlayRenderer.release()
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            setOffsetNotificationsEnabled(true)

            // Register battery broadcast listener
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            registerReceiver(batteryReceiver, filter)

            gestureDetector = com.example.util.GestureDetectorHelper(applicationContext) {
                if (currentConfig.isShakeGestureEnabled) {
                    when (currentConfig.shakeAction) {
                        WallpaperShakeAction.SHOCKWAVE_BLAST, WallpaperShakeAction.LIGHTNING_STORM -> {
                            renderer.triggerGestureShockwave()
                        }
                        WallpaperShakeAction.CYCLE_WEATHER -> {
                            val allModes = com.example.wallpaper.model.WeatherFxMode.entries
                            val nextMode = allModes[(allModes.indexOf(currentConfig.weatherMode) + 1) % allModes.size]
                            preferences.updateConfig(currentConfig.copy(weatherMode = nextMode, isWeatherEnabled = true))
                        }
                    }
                }
            }

            serviceScope = CoroutineScope(Dispatchers.Main)
            configCollectJob = serviceScope?.launch {
                preferences.configFlow.collectLatest { newConfig ->
                    val oldVideoPath = currentConfig.videoFilePath
                    val oldIsVideo = currentConfig.isVideoWallpaperEnabled
                    val oldMuted = currentConfig.isVideoAudioMuted
                    val oldSpeed = currentConfig.videoSpeedMultiplier
                    val oldScaling = currentConfig.videoScalingMode

                    currentConfig = newConfig
                    motionTracker.setCalibration(newConfig.calibrationOffsetX, newConfig.calibrationOffsetY)
                    updateFpsInterval(newConfig.fpsLimit.targetFps)

                    if (newConfig.isVideoWallpaperEnabled != oldIsVideo ||
                        newConfig.videoFilePath != oldVideoPath ||
                        newConfig.videoScalingMode != oldScaling) {
                        if (newConfig.isVideoWallpaperEnabled && !newConfig.videoFilePath.isNullOrBlank()) {
                            handler.removeCallbacks(drawRunnable)
                            if (isSurfaceCreated) {
                                setupVideoMediaPlayer()
                            }
                        } else {
                            releaseVideoMediaPlayer()
                            if (isVisible && isSurfaceCreated) {
                                handler.removeCallbacks(drawRunnable)
                                handler.post(drawRunnable)
                            }
                        }
                    } else if (newConfig.isVideoWallpaperEnabled) {
                        videoMediaPlayer?.let { mp ->
                            if (newConfig.isVideoAudioMuted != oldMuted) {
                                val vol = if (newConfig.isVideoAudioMuted) 0f else 1f
                                mp.setVolume(vol, vol)
                            }
                            if (newConfig.videoSpeedMultiplier != oldSpeed) {
                                try {
                                    mp.playbackParams = PlaybackParams().apply {
                                        speed = newConfig.videoSpeedMultiplier.coerceIn(0.25f, 3.0f)
                                    }
                                } catch (_: Exception) {}
                            }
                        }
                    }
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.isVisible = visible
            if (visible) {
                liveWallpaperRenderer.startSensors()
                motionTracker.startListening()
                gestureDetector?.start()
                if (currentConfig.isVideoWallpaperEnabled && !currentConfig.videoFilePath.isNullOrBlank()) {
                    try {
                        if (videoMediaPlayer == null && isSurfaceCreated) {
                            setupVideoMediaPlayer()
                        } else if (isVideoPrepared && videoMediaPlayer?.isPlaying == false) {
                            videoMediaPlayer?.start()
                        }
                        if (videoOverlayRenderer.isReady()) {
                            lastFrameTimeNano = System.nanoTime()
                            handler.removeCallbacks(drawRunnable)
                            handler.post(drawRunnable)
                        }
                    } catch (_: Exception) {}
                } else {
                    lastFrameTimeNano = System.nanoTime()
                    handler.removeCallbacks(drawRunnable)
                    handler.post(drawRunnable)
                }
            } else {
                liveWallpaperRenderer.stopSensors()
                motionTracker.stopListening()
                gestureDetector?.stop()
                if (currentConfig.isVideoWallpaperEnabled) {
                    try {
                        if (videoMediaPlayer?.isPlaying == true) {
                            videoMediaPlayer?.pause()
                        }
                    } catch (_: Exception) {}
                }
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceCreated(holder: SurfaceHolder?) {
            super.onSurfaceCreated(holder)
            isSurfaceCreated = true
            if (currentConfig.isVideoWallpaperEnabled && !currentConfig.videoFilePath.isNullOrBlank()) {
                setupVideoMediaPlayer()
            } else {
                if (isVisible) {
                    handler.removeCallbacks(drawRunnable)
                    handler.post(drawRunnable)
                }
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            renderer.setDimensions(width, height)
            liveWallpaperRenderer.setDimensions(width, height)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            isSurfaceCreated = false
            releaseVideoMediaPlayer()
            videoOverlayRenderer.release()
            handler.removeCallbacks(drawRunnable)
        }

        override fun onTouchEvent(event: MotionEvent?) {
            super.onTouchEvent(event)
            if (event == null) return

            // Forward to physical live wallpaper touch engine
            val activePreset = WallpaperPresetManager.getPresetForStyle(currentConfig.style)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                    val idx = event.actionIndex
                    val pId = event.getPointerId(idx)
                    liveWallpaperRenderer.touchEngine.onTouchDown(
                        pId, event.getX(idx), event.getY(idx), event.pressure, activePreset.particleType
                    )
                }
                MotionEvent.ACTION_MOVE -> {
                    for (i in 0 until event.pointerCount) {
                        val pId = event.getPointerId(i)
                        liveWallpaperRenderer.touchEngine.onTouchMove(
                            pId, event.getX(i), event.getY(i), event.pressure, activePreset.particleType
                        )
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    val idx = event.actionIndex
                    val pId = event.getPointerId(idx)
                    liveWallpaperRenderer.touchEngine.onTouchUp(pId)
                }
            }

            // 🐟 Detect tap directly on Android Home Screen for Interactive Ocean Live Wallpaper
            if (currentConfig.isVideoWallpaperEnabled && currentConfig.isInteractiveFishEnabled) {
                if (event.actionMasked == MotionEvent.ACTION_DOWN || event.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
                    val idx = event.actionIndex
                    val tapX = event.getX(idx)
                    val tapY = event.getY(idx)
                    videoOverlayRenderer.onTouch(tapX, tapY, currentConfig.fishIntensity)
                    if (isVisible && isSurfaceCreated && videoOverlayRenderer.isReady()) {
                        handler.removeCallbacks(drawRunnable)
                        handler.post(drawRunnable)
                    }
                }
            }

            if (currentConfig.isDoubleTapGestureEnabled && event.actionMasked == MotionEvent.ACTION_DOWN) {
                val now = System.currentTimeMillis()
                val dx = kotlin.math.abs(event.x - lastTapX)
                val dy = kotlin.math.abs(event.y - lastTapY)
                if (now - lastTapTimeMs < 350 && dx < 80f && dy < 80f) {
                    when (currentConfig.doubleTapAction) {
                        WallpaperDoubleTapAction.SHOCKWAVE_BURST -> renderer.triggerGestureShockwave()
                        WallpaperDoubleTapAction.CYCLE_PALETTE -> {
                            val nextColors = listOf(0xFFFF007FL, 0xFF00E5FFL, 0xFF7C4DFFL, 0xFF00E676L, 0xFFFFD700L)
                            val currentIdx = nextColors.indexOf(currentConfig.primaryColorHex)
                            val nextPrimary = nextColors[(currentIdx + 1).coerceAtLeast(0) % nextColors.size]
                            preferences.updateConfig(currentConfig.copy(primaryColorHex = nextPrimary))
                        }
                        WallpaperDoubleTapAction.TOGGLE_GLOW_BOOST -> {
                            val newIntensity = if (currentConfig.glowIntensity > 1.2f) 0.85f else 1.8f
                            preferences.updateConfig(currentConfig.copy(glowIntensity = newIntensity))
                        }
                        WallpaperDoubleTapAction.RANDOMIZE_SEED -> {
                            preferences.updateConfig(currentConfig.copy(sceneSeed = System.currentTimeMillis()))
                        }
                    }
                    lastTapTimeMs = 0L
                } else {
                    lastTapTimeMs = now
                    lastTapX = event.x
                    lastTapY = event.y
                }
            }

            if (currentConfig.touchEffect == WallpaperTouchEffect.OFF || currentConfig.touchIntensity == WallpaperTouchIntensity.ZERO) return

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
                    liveWallpaperRenderer.render(
                        canvas = canvas,
                        config = currentConfig,
                        dtSec = dtSec,
                        batterySaverMode = currentConfig.batterySaverMode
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
            releaseVideoMediaPlayer()
            liveWallpaperRenderer.stopSensors()
            motionTracker.stopListening()
            gestureDetector?.stop()
            try {
                unregisterReceiver(batteryReceiver)
            } catch (_: Exception) {}
            configCollectJob?.cancel()
            serviceScope?.cancel()
        }
    }
}
