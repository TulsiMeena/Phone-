package com.example.model

import java.util.UUID

enum class ChargingAnimationStyle(
    val id: String,
    val displayName: String,
    val emoji: String,
    val description: String
) {
    ENERGY_PULSE("energy_pulse", "Energy Pulse", "⚡", "Smooth expanding pulse with rhythmic breathing surge"),
    ENERGY_FLOW("energy_flow", "Energy Flow", "🌊", "Continuous moving energy stream around the display border"),
    SPECTRUM_CHARGE("spectrum_charge", "Spectrum Charge", "🌈", "Seamless flowing multi-color spectrum with zero banding"),
    PLASMA_CHARGE("plasma_charge", "Plasma Charge", "🔥", "GPU procedural multi-harmonic plasma wave flares"),
    CRYSTAL_CHARGE("crystal_charge", "Crystal Charge", "💎", "Sharp light highlights with soft crystalline luminescence"),
    COMET_CHARGE("comet_charge", "Comet Charge", "☄️", "Luminous traveling energy head with smooth fading tail"),
    SPARK_CHARGE("spark_charge", "Spark Charge", "✨", "Dynamic micro-sparks traversing perimeter with bounded particles"),
    SPIRAL_FLOW("spiral_flow", "Spiral Flow", "🌀", "Geometry-aware flowing stream traveling along rounded corners"),
    AURORA_CHARGE("aurora_charge", "Aurora Charge", "🌌", "Soft ethereal flowing multi-stop aurora gradient"),
    BATTERY_FILL("battery_fill", "Battery Fill", "🔋", "Perimeter fill precisely representing live battery percentage"),
    LIGHTNING_WAVE("lightning_wave", "Lightning Wave", "⚡", "Controlled procedural electric wave with anti-flash safety"),
    ENERGY_BURST("energy_burst", "Energy Burst", "💫", "High-energy connection surge with glowing radial wave");

    companion object {
        fun fromId(id: String): ChargingAnimationStyle {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: BATTERY_FILL
        }
    }
}

enum class ChargingColorMode(val label: String, val description: String) {
    AUTOMATIC("Automatic (Battery %)", "0-20% Red, 21-50% Orange, 51-80% Blue, 81-99% Green, 100% Gold"),
    CUSTOM("Custom Color", "Single user-selected primary hue"),
    GRADIENT("Gradient Palette", "Multi-stop flowing palette (2 to 8 colors)")
}

enum class PercentageDisplaySize(val label: String, val fontSizeSp: Int) {
    HIDDEN("Hidden", 0),
    SMALL("Small", 22),
    MEDIUM("Medium", 36),
    LARGE("Large", 48)
}
typealias ChargingPercentageSize = PercentageDisplaySize

enum class PercentageDisplayPosition(val label: String) {
    CENTER("Center Display"),
    TOP("Top Screen"),
    BOTTOM("Bottom Screen")
}
typealias ChargingPercentagePosition = PercentageDisplayPosition

enum class ChargingStopBehavior(val label: String, val description: String) {
    FADE_OUT("Smooth Fade Out", "Gradually fades out opacity over 600ms"),
    STOP_IMMEDIATELY("Stop Immediately", "Instantly clears the overlay"),
    COMPLETE_CURRENT("Complete Current Cycle", "Finishes current loop before ending"),
    RETURN_TO_NORMAL("Restore Normal Edge Lighting", "Reverts to previous ambient Edge Lighting preset")
}

enum class ChargingDuration(val seconds: Int, val label: String) {
    S3(3, "3 Seconds"),
    S5(5, "5 Seconds"),
    S10(10, "10 Seconds"),
    S30(30, "30 Seconds"),
    CONTINUOUS(0, "Continuous While Charging")
}

enum class ChargingLoopMode(val label: String) {
    CONTINUOUS("Continuous"),
    PING_PONG("Ping-Pong"),
    ONE_SHOT("One-Shot"),
    REPEAT("Repeat Wave")
}

enum class ChargingSpeedTier(val label: String, val emoji: String) {
    SLOW("Slow Charging", "🐢"),
    NORMAL("Charging", "⚡"),
    FAST("Fast Charging", "⚡⚡"),
    VERY_FAST("Super Fast / Ultra", "🚀"),
    UNKNOWN("Charging", "⚡")
}

enum class ChargingPlugType(val label: String, val iconEmoji: String) {
    USB("USB", "⚡"),
    AC("AC Power", "⚡"),
    WIRELESS("Wireless", "🔋"),
    UNKNOWN("Power Connected", "⚡")
}

enum class ChargingBatterySaverMode(val label: String, val description: String) {
    REDUCE_QUALITY("Reduce Quality", "Lowers target framerate and glow spread to save power"),
    KEEP_ANIMATION("Continue Full Quality", "Continues running high-fidelity animation"),
    DISABLE_ANIMATION("Disable While Power Saving", "Suppresses animation when Android Battery Saver is active")
}

enum class FullBatteryThreshold(val percentage: Int, val label: String) {
    PCT_80(80, "80% (Battery Health Limit)"),
    PCT_90(90, "90% (Extended Longevity)"),
    PCT_95(95, "95% (Near Full)"),
    PCT_100(100, "100% (Fully Charged)");

    companion object {
        fun fromPercentage(pct: Int): FullBatteryThreshold {
            return entries.minByOrNull { kotlin.math.abs(it.percentage - pct) } ?: PCT_100
        }
    }
}
typealias NearFullThreshold = FullBatteryThreshold

enum class NearFullModeStyle(val label: String, val description: String) {
    SUBTLE_BREATHING("Subtle Breathing", "Gentle rhythmic pulsing"),
    SOFT_GLOW("Soft Ambient Glow", "Static calm glow"),
    SLOW_WAVE("Slow Harmonic Wave", "Relaxed low-speed perimeter drift")
}

enum class FullBatteryCompletionEffect(val label: String, val description: String) {
    WAVE_TO_GLOW_FADE("Gold Sweep → Ambient Glow → Fade", "Full energetic celebratory perimeter sweep"),
    GOLDEN_SHINE("Radiant Golden Flare", "Celebratory golden luminous pulse"),
    PRISM_BURST("Prism Spectrum Sparkle", "Multi-colored sparkling celebration"),
    PULSE_FADE("Gentle Pulse Fade", "Subtle breathing notification")
}

enum class ChargingSessionPhase {
    IDLE,
    CHARGER_CONNECTED,
    CHARGING,
    NEAR_FULL,
    FULL,
    CHARGER_DISCONNECTED
}

data class ChargingSessionState(
    val isCharging: Boolean = false,
    val phase: ChargingSessionPhase = ChargingSessionPhase.IDLE,
    val batteryLevel: Int = 50,
    val plugType: ChargingPlugType = ChargingPlugType.UNKNOWN,
    val chargingSpeed: ChargingSpeedTier = ChargingSpeedTier.UNKNOWN,
    val estimatedMinutesRemaining: Int? = null,
    val currentMicroAmps: Int = 0,
    val voltageMilliVolts: Int = 0,
    val temperatureCelsius: Float = 25.0f,
    val sessionStartTime: Long = 0L,
    val isFull: Boolean = false,
    val hasTriggeredFullAlert: Boolean = false,
    val isThermallyConstrained: Boolean = false,
    val fps: Float = 60.0f
)

enum class ChargingSoundTheme(val label: String, val emoji: String, val description: String) {
    CYBER_WARP("Cyber Warp", "🚀", "Ascending 4-tone quantum synthesis"),
    SCI_FI_ENGINE("Sci-Fi Engine", "⚡", "Reactor power ramp frequency sweep"),
    CRYSTAL_BELL("Crystal Harmony", "🔔", "Dual harmonic resonant chime"),
    PULSE_CHIME("Digital Beep", "🔉", "Clean tactile dual-frequency confirmation"),
    MUTE("Muted", "🔇", "Silent operation without sound effects")
}

data class ChargingAnimationConfig(
    val isEnabled: Boolean = true,
    val style: ChargingAnimationStyle = ChargingAnimationStyle.BATTERY_FILL,
    val colorMode: ChargingColorMode = ChargingColorMode.AUTOMATIC,
    val customColorHex: Long = 0xFF00E5FF,
    val secondaryColorHex: Long = 0xFF00E676,
    val gradientColors: List<Long> = listOf(0xFF00E5FF, 0xFF00E676, 0xFFFFD700, 0xFFFF1744),
    val speedMultiplier: Float = 1.0f, // 0.25x to 3.0x
    val brightness: Float = 0.95f,
    val lightingOpacity: Float = 1.0f,
    val effectIntensity: Float = 0.9f,
    val glowIntensity: Float = 0.7f,
    val glowSpread: Float = 1.2f,
    val glowFalloff: GlowFalloff = GlowFalloff.SMOOTH,
    val thicknessDp: Float = 10f,
    val edgeSelection: EdgeSelection = EdgeSelection(),
    val isCornerOnly: Boolean = false,
    val cornerStyle: CornerStyle = CornerStyle.FOLLOW_DEVICE,
    val cornerRadiusDp: Float = 32f,
    val duration: ChargingDuration = ChargingDuration.CONTINUOUS,
    val loopMode: ChargingLoopMode = ChargingLoopMode.CONTINUOUS,
    val stopBehavior: ChargingStopBehavior = ChargingStopBehavior.FADE_OUT,
    val batterySaverBehavior: ChargingBatterySaverMode = ChargingBatterySaverMode.REDUCE_QUALITY,
    val fullBatteryThreshold: FullBatteryThreshold = FullBatteryThreshold.PCT_100,
    val fullBatteryEffect: FullBatteryCompletionEffect = FullBatteryCompletionEffect.WAVE_TO_GLOW_FADE,
    val showBatteryPercentage: Boolean = true,
    val percentageSize: PercentageDisplaySize = PercentageDisplaySize.MEDIUM,
    val percentagePosition: PercentageDisplayPosition = PercentageDisplayPosition.CENTER,
    val showChargingSpeed: Boolean = true,
    val showChargingType: Boolean = true,
    val showEstimatedTime: Boolean = true,
    val startBehavior: ChargingStartBehavior = ChargingStartBehavior.ENERGY_BURST,
    val stopBehaviorMode: ChargingStopBehaviorMode = ChargingStopBehaviorMode.FADE_OUT_RESTORE,
    // Connection Energy Burst Intro
    val enableConnectionBurst: Boolean = true,
    val connectionBurstDurationSec: Float = 3.0f,
    val connectionBurstIntensity: Float = 1.0f,
    val connectionBurstColorHex: Long = 0xFF00E5FF,
    // Wireless & Fast Charge Modes
    val enableWirelessSpecialEffect: Boolean = true,
    val wirelessStyle: ChargingAnimationStyle = ChargingAnimationStyle.AURORA_CHARGE,
    val enableFastChargeBoost: Boolean = true,
    // Near-Full subtle mode
    val enableNearFullMode: Boolean = true,
    val nearFullThreshold: FullBatteryThreshold = FullBatteryThreshold.PCT_90,
    val nearFullStyle: ChargingAnimationStyle = ChargingAnimationStyle.AURORA_CHARGE,
    val nearFullModeStyle: NearFullModeStyle = NearFullModeStyle.SUBTLE_BREATHING,
    // Sound & Audio Alerts
    val soundTheme: ChargingSoundTheme = ChargingSoundTheme.CYBER_WARP,
    val isSoundAlertsEnabled: Boolean = true,
    val isBatteryFullAlarmEnabled: Boolean = true,
    val isHighTempVoiceWarningEnabled: Boolean = true,
    val soundVolumePercent: Int = 80,
    // Safety & Comfort
    val reduceFlashing: Boolean = false
) {
    companion object {
        fun getAutomaticColorForBattery(level: Int): Long {
            return when {
                level <= 20 -> 0xFFFF1744 // Red (<20%)
                level <= 50 -> 0xFFFF9100 // Orange (21-50%)
                level <= 80 -> 0xFF00E5FF // Blue / Cyan (51-80%)
                level < 100 -> 0xFF00E676 // Green (81-99%)
                else -> 0xFFFFD700 // Gold / White (100%)
            }
        }
    }
}

data class CustomChargingPreset(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val style: ChargingAnimationStyle = ChargingAnimationStyle.BATTERY_FILL,
    val colorMode: ChargingColorMode = ChargingColorMode.AUTOMATIC,
    val customColorHex: Long = 0xFF00E5FF,
    val secondaryColorHex: Long = 0xFF00E676,
    val speedMultiplier: Float = 1.0f,
    val glowIntensity: Float = 0.7f,
    val thicknessDp: Float = 10f,
    val isFavorite: Boolean = false,
    val isBuiltIn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

val BUILT_IN_CHARGING_PRESETS = listOf(
    CustomChargingPreset(
        id = "cyber_charge",
        name = "Cyber Charge",
        style = ChargingAnimationStyle.ENERGY_FLOW,
        colorMode = ChargingColorMode.GRADIENT,
        speedMultiplier = 1.2f,
        glowIntensity = 0.85f,
        thicknessDp = 10f,
        isBuiltIn = true
    ),
    CustomChargingPreset(
        id = "fast_energy",
        name = "Fast Energy",
        style = ChargingAnimationStyle.LIGHTNING_WAVE,
        colorMode = ChargingColorMode.GRADIENT,
        speedMultiplier = 1.4f,
        glowIntensity = 0.9f,
        thicknessDp = 11f,
        isBuiltIn = true
    ),
    CustomChargingPreset(
        id = "fire_charge",
        name = "Fire Charge",
        style = ChargingAnimationStyle.PLASMA_CHARGE,
        colorMode = ChargingColorMode.GRADIENT,
        speedMultiplier = 1.1f,
        glowIntensity = 0.8f,
        thicknessDp = 10f,
        isBuiltIn = true
    ),
    CustomChargingPreset(
        id = "aurora_charge",
        name = "Aurora Charge",
        style = ChargingAnimationStyle.AURORA_CHARGE,
        colorMode = ChargingColorMode.GRADIENT,
        speedMultiplier = 0.85f,
        glowIntensity = 0.75f,
        thicknessDp = 9f,
        isBuiltIn = true
    ),
    CustomChargingPreset(
        id = "crystal",
        name = "Crystal",
        style = ChargingAnimationStyle.CRYSTAL_CHARGE,
        colorMode = ChargingColorMode.GRADIENT,
        speedMultiplier = 0.75f,
        glowIntensity = 0.7f,
        thicknessDp = 8f,
        isBuiltIn = true
    ),
    CustomChargingPreset(
        id = "rainbow_charge",
        name = "Rainbow Charge",
        style = ChargingAnimationStyle.SPECTRUM_CHARGE,
        colorMode = ChargingColorMode.AUTOMATIC,
        speedMultiplier = 1.0f,
        glowIntensity = 0.8f,
        thicknessDp = 10f,
        isBuiltIn = true
    ),
    CustomChargingPreset(
        id = "minimal",
        name = "Minimal",
        style = ChargingAnimationStyle.BATTERY_FILL,
        colorMode = ChargingColorMode.CUSTOM,
        customColorHex = 0xFFFFFFFF,
        speedMultiplier = 0.8f,
        glowIntensity = 0.4f,
        thicknessDp = 5f,
        isBuiltIn = true
    )
)
