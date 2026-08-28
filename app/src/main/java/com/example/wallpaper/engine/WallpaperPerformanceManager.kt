package com.example.wallpaper.engine

import android.content.Context
import android.os.BatteryManager
import android.os.PowerManager
import com.example.wallpaper.model.WallpaperBatterySaverMode
import com.example.wallpaper.model.WallpaperFpsLimit

enum class AdaptiveQualityProfile(
    val label: String,
    val particleScale: Float,
    val layersEnabled: Int,
    val blurEnabled: Boolean,
    val volumetricRaysEnabled: Boolean
) {
    ULTRA("Ultra (120/90Hz Full)", 1.0f, 5, true, true),
    HIGH("High (60Hz Smooth)", 0.85f, 5, true, true),
    BALANCED("Balanced (Standard)", 0.70f, 4, true, false),
    LOW("Low Power (Saver)", 0.50f, 3, false, false),
    MINIMAL("Minimal (Critical)", 0.35f, 2, false, false)
}

class WallpaperPerformanceManager private constructor(private val context: Context) {

    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

    var currentProfile: AdaptiveQualityProfile = AdaptiveQualityProfile.HIGH
        private set

    var measuredFps: Int = 60
        private set

    private var frameCount = 0
    private var lastFpsSampleTime = System.currentTimeMillis()

    fun recordFrame() {
        frameCount++
        val now = System.currentTimeMillis()
        val elapsed = now - lastFpsSampleTime
        if (elapsed >= 1000L) {
            measuredFps = (frameCount * 1000L / elapsed).toInt()
            frameCount = 0
            lastFpsSampleTime = now
        }
    }

    fun evaluateQuality(
        configuredFpsLimit: WallpaperFpsLimit,
        configuredSaverMode: WallpaperBatterySaverMode,
        batteryLevel: Int,
        isCharging: Boolean
    ): AdaptiveQualityProfile {
        val isPowerSaverActive = powerManager?.isPowerSaveMode == true

        currentProfile = when {
            isPowerSaverActive || batteryLevel < 15 && !isCharging -> AdaptiveQualityProfile.MINIMAL
            configuredSaverMode == WallpaperBatterySaverMode.MINIMAL -> AdaptiveQualityProfile.MINIMAL
            configuredSaverMode == WallpaperBatterySaverMode.LOW_POWER || (batteryLevel < 25 && !isCharging) -> AdaptiveQualityProfile.LOW
            configuredSaverMode == WallpaperBatterySaverMode.BALANCED -> AdaptiveQualityProfile.BALANCED
            configuredFpsLimit == WallpaperFpsLimit.FPS_120 || configuredFpsLimit == WallpaperFpsLimit.FPS_90 || isCharging -> AdaptiveQualityProfile.ULTRA
            else -> AdaptiveQualityProfile.HIGH
        }

        return currentProfile
    }

    fun isDeviceInPowerSave(): Boolean = powerManager?.isPowerSaveMode == true

    companion object {
        @Volatile
        private var instance: WallpaperPerformanceManager? = null

        fun getInstance(context: Context): WallpaperPerformanceManager {
            return instance ?: synchronized(this) {
                instance ?: WallpaperPerformanceManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
