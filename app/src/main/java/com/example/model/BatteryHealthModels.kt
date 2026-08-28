package com.example.model

import java.util.UUID

enum class BatteryHealthStatus(val label: String, val description: String) {
    GOOD("Good", "Battery health is in good condition"),
    OVERHEAT("Overheat", "Battery temperature is unusually elevated"),
    DEAD("Dead", "Battery charge is depleted"),
    OVER_VOLTAGE("Over Voltage", "Battery voltage is above safe operating range"),
    UNSPECIFIED_FAILURE("Failure", "Unspecified battery failure reported by device"),
    COLD("Cold", "Battery temperature is unusually low"),
    UNKNOWN("Unknown", "Device did not report health status");

    companion object {
        fun fromAndroidConstant(constant: Int): BatteryHealthStatus {
            return when (constant) {
                android.os.BatteryManager.BATTERY_HEALTH_GOOD -> GOOD
                android.os.BatteryManager.BATTERY_HEALTH_OVERHEAT -> OVERHEAT
                android.os.BatteryManager.BATTERY_HEALTH_DEAD -> DEAD
                android.os.BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> OVER_VOLTAGE
                android.os.BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> UNSPECIFIED_FAILURE
                android.os.BatteryManager.BATTERY_HEALTH_COLD -> COLD
                else -> UNKNOWN
            }
        }
    }
}

enum class BatteryStatus(val label: String) {
    CHARGING("Charging"),
    DISCHARGING("Discharging"),
    NOT_CHARGING("Not Charging"),
    FULL("Fully Charged"),
    UNKNOWN("Unknown");

    companion object {
        fun fromAndroidConstant(constant: Int): BatteryStatus {
            return when (constant) {
                android.os.BatteryManager.BATTERY_STATUS_CHARGING -> CHARGING
                android.os.BatteryManager.BATTERY_STATUS_DISCHARGING -> DISCHARGING
                android.os.BatteryManager.BATTERY_STATUS_NOT_CHARGING -> NOT_CHARGING
                android.os.BatteryManager.BATTERY_STATUS_FULL -> FULL
                else -> UNKNOWN
            }
        }
    }
}

enum class BatteryTemperatureState(val label: String, val colorHex: Long) {
    NORMAL("Normal", 0xFF00E676),
    WARM("Warm", 0xFFFF9100),
    HIGH("High", 0xFFFF1744),
    UNKNOWN("Unknown", 0xFF9E9E9E);

    companion object {
        fun fromCelsius(celsius: Float?): BatteryTemperatureState {
            if (celsius == null || celsius <= 0f) return UNKNOWN
            return when {
                celsius < 37.0f -> NORMAL
                celsius <= 42.0f -> WARM
                else -> HIGH
            }
        }
    }
}

enum class ThermalApiStatus(val label: String, val severity: Int, val colorHex: Long) {
    NORMAL("Normal (None)", 0, 0xFF00E676),
    LIGHT("Light Throttling", 1, 0xFFFFD600),
    MODERATE("Moderate Throttling", 2, 0xFFFF9100),
    SEVERE("Severe Throttling", 3, 0xFFFF5722),
    CRITICAL("Critical Thermals", 4, 0xFFFF1744),
    EMERGENCY("Emergency Thermals", 5, 0xFFD50000),
    SHUTDOWN("Thermal Shutdown", 6, 0xFF9C27B0),
    UNAVAILABLE("Unavailable", -1, 0xFF78909C);

    companion object {
        fun fromAndroidThermalStatus(status: Int): ThermalApiStatus {
            return when (status) {
                0 -> NORMAL     // THERMAL_STATUS_NONE
                1 -> LIGHT      // THERMAL_STATUS_LIGHT
                2 -> MODERATE   // THERMAL_STATUS_MODERATE
                3 -> SEVERE     // THERMAL_STATUS_SEVERE
                4 -> CRITICAL   // THERMAL_STATUS_CRITICAL
                5 -> EMERGENCY  // THERMAL_STATUS_EMERGENCY
                6 -> SHUTDOWN   // THERMAL_STATUS_SHUTDOWN
                else -> UNAVAILABLE
            }
        }
    }
}

enum class ChargingThermalProfile(val id: String, val label: String, val description: String, val targetFps: Int) {
    FULL("full", "Full Quality", "Maximum visual fidelity, shaders and particles at 60 FPS", 60),
    BALANCED("balanced", "Balanced", "Recommended balance between rich visuals and efficiency", 60),
    THERMAL_SAFE("thermal_safe", "Thermal Safe", "Reduced particles, simplified glow and 30 FPS cap", 30),
    MINIMAL("minimal", "Minimal", "Lightweight single perimeter line at 24 FPS", 24)
}

enum class SmartChargingMode(val label: String, val description: String) {
    NORMAL("Normal", "Full charging animation with rich effects and particles"),
    TARGET_MODE("Target Mode", "Emphasizes the configured smart battery target with visual notification"),
    BATTERY_CARE("Battery Care", "Reduces visual GPU workload and monitors battery thermals"),
    MINIMAL("Minimal", "Subtle low-power edge glow with minimal resource footprint")
}

enum class SmartChargingTarget(val percentage: Int, val label: String, val description: String) {
    PCT_80(80, "80% Target", "Optimal for long-term cycle longevity"),
    PCT_85(85, "85% Target", "Balanced battery health limit"),
    PCT_90(90, "90% Target", "Extended daily usage balance"),
    PCT_95(95, "95% Target", "Near-full protection threshold"),
    PCT_100(100, "100% Target", "Full standard charge");

    companion object {
        fun fromPercentage(pct: Int): SmartChargingTarget {
            return entries.minByOrNull { kotlin.math.abs(it.percentage - pct) } ?: PCT_85
        }
    }
}

enum class TargetReachedMode(val id: String, val label: String, val description: String) {
    CONTINUE("continue", "Continue", "Keep normal charging animation active"),
    TARGET_GLOW("target_glow", "Target Glow", "Show a subtle target-reached glow effect"),
    MINIMAL("minimal", "Minimal", "Reduce visual workload after reaching target"),
    REMINDER("reminder", "Local Reminder", "Show a gentle one-time local reminder")
}

enum class TargetReachedEffect(val id: String, val label: String, val emoji: String) {
    PULSE("pulse", "Rhythmic Pulse", "⚡"),
    AURORA("aurora", "Aurora Flow", "🌌"),
    ENERGY_WAVE("energy_wave", "Energy Wave", "🌊"),
    CRYSTAL("crystal", "Crystal Flare", "💎"),
    COMET("comet", "Comet Orbit", "☄️"),
    MINIMAL_GLOW("minimal_glow", "Minimal Glow", "✨")
}

enum class TargetColorMode(val label: String) {
    AUTOMATIC("Automatic (Green/Cyan)"),
    GOLD("Golden Celebration"),
    CUSTOM("Custom Color")
}

enum class ChargingStartBehavior(val id: String, val label: String, val description: String) {
    INSTANT("instant", "Instant", "Start charging animation immediately on connection"),
    SOFT_START("soft_start", "Soft Start", "Gradually increase brightness over 1.2s"),
    ENERGY_BURST("energy_burst", "Energy Burst", "Play an energetic connection burst wave"),
    MINIMAL("minimal", "Minimal", "Use a subtle connection fade")
}

enum class ChargingStopBehaviorMode(val id: String, val label: String, val description: String) {
    FADE_OUT_RESTORE("fade_out_restore", "Fade Out + Restore", "Smoothly fade out and restore normal Edge Lighting preset"),
    STOP_IMMEDIATELY("stop_immediately", "Stop Immediately", "Turn off overlay instantly when unplugged"),
    RESTORE_NORMAL("restore_normal", "Restore Normal", "Directly switch back to ambient Edge Lighting"),
    COMPLETE_CYCLE("complete_cycle", "Complete Current Cycle", "Finish current light loop before stopping")
}

enum class ChargingStateMachinePhase(val label: String, val emoji: String) {
    IDLE("Idle", "⚪"),
    CONNECTED("Connected", "🔌"),
    STARTING("Starting", "✨"),
    CHARGING("Charging", "⚡"),
    TARGET_REACHED("Target Reached", "🎯"),
    FULL("Full Charged", "🔋"),
    DISCONNECTED("Disconnected", "❌")
}

enum class ScheduleDaysMode(val label: String) {
    EVERY_DAY("Every Day"),
    WEEKDAYS("Weekdays (Mon–Fri)"),
    WEEKENDS("Weekends (Sat–Sun)"),
    CUSTOM("Custom Days")
}

data class DeviceBatteryCapabilities(
    val hasTemperature: Boolean = false,
    val hasVoltage: Boolean = false,
    val hasHealthStatus: Boolean = false,
    val hasTechnology: Boolean = false,
    val hasCurrent: Boolean = false,
    val hasChargeCounter: Boolean = false,
    val hasCapacityPercentage: Boolean = false,
    val hasChargeTimeRemaining: Boolean = false,
    val hasThermalStatusListener: Boolean = false,
    val hasChargingControl: Boolean = false // Explicitly false: hardware control is unsupported on standard Android
)

data class BatteryHealthInfo(
    val percentage: Int = 50,
    val status: BatteryStatus = BatteryStatus.UNKNOWN,
    val healthStatus: BatteryHealthStatus = BatteryHealthStatus.UNKNOWN,
    val plugType: ChargingPlugType = ChargingPlugType.UNKNOWN,
    val temperatureCelsius: Float? = null,
    val temperatureState: BatteryTemperatureState = BatteryTemperatureState.UNKNOWN,
    val thermalApiStatus: ThermalApiStatus = ThermalApiStatus.UNAVAILABLE,
    val activeThermalProfile: ChargingThermalProfile = ChargingThermalProfile.BALANCED,
    val voltageMilliVolts: Int? = null,
    val currentMicroAmps: Int? = null,
    val estimatedPowerWatts: Float? = null,
    val technology: String? = null,
    val chargeCounterMicroAmpHours: Long? = null,
    val capacityPercentage: Int? = null,
    val estimatedCapacityMah: Int? = null,
    val referenceCapacityMah: Int? = null,
    val estimatedCapacityPercent: Float? = null,
    val speedTier: ChargingSpeedTier = ChargingSpeedTier.UNKNOWN,
    val estimatedMinutesRemaining: Int? = null,
    val isBatterySaverActive: Boolean = false,
    val isThermallyThrottled: Boolean = false,
    val capabilities: DeviceBatteryCapabilities = DeviceBatteryCapabilities(),
    val lastUpdatedTimestamp: Long = System.currentTimeMillis()
)

data class ChargingSessionSummary(
    val id: String = UUID.randomUUID().toString(),
    val startTimeMs: Long = System.currentTimeMillis(),
    val endTimeMs: Long = System.currentTimeMillis(),
    val startBatteryPct: Int = 0,
    val endBatteryPct: Int = 0,
    val durationMinutes: Long = 0,
    val maxTemperatureCelsius: Float? = null,
    val plugType: ChargingPlugType = ChargingPlugType.UNKNOWN,
    val speedTier: ChargingSpeedTier = ChargingSpeedTier.UNKNOWN,
    val targetReached: Boolean = false,
    val targetPct: Int = 85,
    val averageVoltageMv: Int? = null,
    val maxCurrentUa: Int? = null,
    val isSmartTargetSession: Boolean = true,
    val insights: List<String> = emptyList()
)

data class BatteryProtectionConfig(
    val smartChargingMode: SmartChargingMode = SmartChargingMode.TARGET_MODE,
    val smartTarget: SmartChargingTarget = SmartChargingTarget.PCT_85,
    val targetReachedMode: TargetReachedMode = TargetReachedMode.TARGET_GLOW,
    val targetEffect: TargetReachedEffect = TargetReachedEffect.PULSE,
    val targetColorMode: TargetColorMode = TargetColorMode.AUTOMATIC,
    val customTargetColorHex: Long = 0xFF00E5FF,
    val notifyTargetReached: Boolean = true,
    val enableThermalThrottling: Boolean = true,
    val thermalThresholdCelsius: Float = 38.0f,
    val thermalProfile: ChargingThermalProfile = ChargingThermalProfile.BALANCED,
    val reduceQualityOnLowBattery: Boolean = true,
    val lowBatteryThresholdPct: Int = 15,
    val referenceCapacityMah: Int = 5000
)

data class NightChargingConfig(
    val enabled: Boolean = true,
    val startHour: Int = 22,
    val startMinute: Int = 0,
    val endHour: Int = 7,
    val endMinute: Int = 0,
    val daysOfWeek: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7), // 1 = Sunday ... 7 = Saturday
    val presetEffect: String = "aurora",
    val presetColorHex: Long = 0xFF00E5FF,
    val brightness: Float = 0.35f,
    val glow: Float = 0.25f,
    val thicknessDp: Float = 4.0f,
    val speedMultiplier: Float = 0.6f
)

data class AdaptiveBrightnessConfig(
    val enabled: Boolean = true,
    val scaleWithBattery: Boolean = true,
    val scaleWithThermals: Boolean = true,
    val minBrightnessFactor: Float = 0.35f
)

data class ChargingVisualSchedule(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Visual Schedule",
    val startHour: Int = 8,
    val startMinute: Int = 0,
    val endHour: Int = 18,
    val endMinute: Int = 0,
    val daysMode: ScheduleDaysMode = ScheduleDaysMode.EVERY_DAY,
    val customDays: Set<Int> = setOf(2, 3, 4, 5, 6), // Mon-Fri
    val effectId: String = "cyber_charge",
    val colorHex: Long = 0xFF00E5FF,
    val enabled: Boolean = true
)

data class SmartNotificationConfig(
    val enabled: Boolean = true,
    val notifyTargetReached: Boolean = true,
    val notifyChargingInterrupted: Boolean = true,
    val notifyHighTemperature: Boolean = true,
    val notifyChargingCompleted: Boolean = true,
    val cooldownMinutes: Int = 30
)

enum class SmartRuleConditionType(val label: String, val defaultPriority: Int) {
    THERMAL_SAFETY("Thermal Safety Override", 100),
    TARGET_REACHED("Smart Target Reached", 80),
    BATTERY_SAVER("Android Battery Saver", 70),
    NIGHT_MODE("Night Charging Schedule", 60),
    CHARGING_SCHEDULE("Visual Schedule", 55),
    FAST_CHARGING("Fast Charging Detected", 50),
    WIRELESS_CHARGING("Wireless Charger Connected", 45),
    USB_CHARGING("USB Charger Connected", 40),
    DEFAULT_PRESET("Default Charging Preset", 30),
    NORMAL_EDGE_LIGHTING("Normal Edge Lighting", 10)
}

data class SmartRuleItem(
    val id: String,
    val title: String,
    val conditionType: SmartRuleConditionType,
    val priority: Int,
    val effectId: String,
    val colorHex: Long,
    val enabled: Boolean = true,
    val description: String = ""
)

data class ActiveRuleDiagnostic(
    val activeRuleTitle: String = "Default Charging Preset",
    val priority: Int = 30,
    val isCharging: Boolean = false,
    val batteryLevel: Int = 50,
    val temperatureCelsius: Float? = null,
    val thermalStatus: String = "NORMAL",
    val activePresetTitle: String = "Cyber Charge",
    val isRendererRunning: Boolean = false,
    val realFps: Float = 60.0f,
    val stateMachinePhase: ChargingStateMachinePhase = ChargingStateMachinePhase.IDLE,
    val isDebouncing: Boolean = false
)

enum class ChargingHudStyle(val label: String, val description: String, val emoji: String) {
    CYBER_TELEMETRY_HUD("Cyberpunk Telemetry HUD", "Live Watts, Amps, Volts & Thermal gauges in glowing neon style", "📟"),
    NEON_CIRCULAR_GAUGE("Neon Arc Power Gauge", "Curved circular charge wattage meter with speed multiplier", "⚡"),
    COMPACT_FLOATING_PILL("Compact Speed Pill", "Floating dynamic capsule showing wattage and time remaining", "💊"),
    MINIMAL_STAT_BAR("Minimalist Line Telemetry", "Clean unobtrusive typography with battery health badge", "📊")
}

enum class ChargingHudPosition(val label: String) {
    CENTER("Center Screen"),
    TOP("Top Header (Below Camera)"),
    BOTTOM("Bottom Floating Bar")
}

data class ChargingHudConfig(
    val isEnabled: Boolean = true,
    val style: ChargingHudStyle = ChargingHudStyle.CYBER_TELEMETRY_HUD,
    val position: ChargingHudPosition = ChargingHudPosition.CENTER,
    val showLiveWattage: Boolean = true,
    val showAmpsAndVolts: Boolean = true,
    val showTemperatureGauge: Boolean = true,
    val showTimeToFull: Boolean = true,
    val showHealthDegradationEstimate: Boolean = true,
    val showTurboChargeBadge: Boolean = true,
    val alertOnHighTemp: Boolean = true,
    val highTempThresholdCelsius: Float = 40.0f,
    val glowColorHex: Long = 0xFF00E5FF
)

