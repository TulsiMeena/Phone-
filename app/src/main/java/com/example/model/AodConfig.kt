package com.example.model

import java.util.UUID

enum class CyberClockStyle(
    val title: String,
    val description: String,
    val emoji: String,
    val previewBadge: String
) {
    DIGITAL_GLITCH(
        title = "Digital Glitch Chrono",
        description = "Large cyberpunk numerals with subtle cyan/pink chromatic aberration shifts",
        emoji = "⚡",
        previewBadge = "21:42"
    ),
    NEON_ORBITAL_RING(
        title = "Neon Orbital Ring",
        description = "Concentric glowing hour and minute rings with angular orbital indicators",
        emoji = "💫",
        previewBadge = "⭕ Ring"
    ),
    BINARY_MATRIX(
        title = "Binary Matrix Grid",
        description = "High-tech terminal stream matrix display with decoded time telemetry",
        emoji = "👾",
        previewBadge = "0101"
    ),
    HOLO_CHRONO(
        title = "Holographic Dial",
        description = "Minimalist futuristic analog dial with glowing neon hour ticks and sweeping second laser",
        emoji = "⏱️",
        previewBadge = "Holo 3D"
    ),
    RETRO_TERMINAL(
        title = "Cyber Terminal HUD",
        description = "Command-line HUD timestamp with system diagnostics and battery voltage",
        emoji = "📟",
        previewBadge = "SYS> 21:42"
    )
}

enum class AodScheduleMode(val label: String) {
    ALWAYS_ON("Always Active"),
    SCHEDULED("Scheduled Time Window"),
    BATTERY_THRESHOLD("Only Above 20% Battery")
}

data class AodConfig(
    val isEnabled: Boolean = false,
    val clockStyle: CyberClockStyle = CyberClockStyle.DIGITAL_GLITCH,
    val clockColorHex: Long = 0xFF00E5FF,
    val secondaryColorHex: Long = 0xFFFF4081,
    val showSeconds: Boolean = true,
    val showDate: Boolean = true,
    val showBatteryPercent: Boolean = true,
    val showBatteryHealthRing: Boolean = true,
    val showNotificationBadges: Boolean = true,
    val customStatusMessage: String = "NEO-TOKYO // ONLINE",
    val showCustomMessage: Boolean = true,
    val brightnessPercent: Int = 30, // True AMOLED subdued brightness for 0% burn-in and <0.8% battery/hr
    val enableBurnInProtection: Boolean = true, // Shifts display origin by 3-6px every minute
    val enableEdgeSubtleGlow: Boolean = true,
    val edgeBorderThicknessDp: Float = 2.0f,
    val scheduleMode: AodScheduleMode = AodScheduleMode.ALWAYS_ON,
    val startHour: Int = 22,
    val endHour: Int = 7
)
