package com.example.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class TriggerType(
    val displayName: String,
    val emoji: String,
    val defaultPriority: Int
) {
    NOTIFICATION("Notification Alert", "🔔", 3),
    INCOMING_CALL("Incoming Call", "📞", 1),
    CHARGING("Charging Connected", "⚡", 4),
    BATTERY_FULL("Battery Full (100%)", "🔋", 5),
    BATTERY_LOW("Battery Low (<15%)", "🪫", 2),
    SCREEN_ON("Screen Turned On", "📱", 6),
    SCREEN_UNLOCK("Device Unlocked", "🔓", 7)
}

enum class CallColorMode(val label: String) {
    DYNAMIC_CONTACT("Dynamic Contact Hue"),
    STATIC_COLOR("Single Static Color"),
    VIP_PALETTE("VIP Gold & Crimson")
}

enum class NotificationPriorityFilter(val label: String) {
    ALL_NOTIFICATIONS("All Notifications"),
    HIGH_PRIORITY_ONLY("High Priority Only"),
    CONVERSATIONS_ONLY("Messaging & Calls Only")
}

enum class NotificationRepeat(val label: String) {
    ONCE("Once (Single Pulse)"),
    REPEAT_3_TIMES("Repeat 3 Times"),
    REPEAT_UNTIL_DISMISSED("Loop Until Dismissed")
}

enum class EventCooldown(val seconds: Int, val label: String) {
    NONE(0, "None"),
    S3(3, "3 sec"),
    S5(5, "5 sec"),
    S10(10, "10 sec"),
    S15(15, "15 sec"),
    S30(30, "30 sec")
}

enum class NotificationDuration(val seconds: Int, val label: String) {
    S2(2, "2 sec"),
    S3(3, "3 sec"),
    S5(5, "5 sec"),
    S8(8, "8 sec"),
    S10(10, "10 sec"),
    S15(15, "15 sec")
}

enum class BatterySaverBehavior(val label: String) {
    DISABLE_EFFECTS("Disable Trigger Effects"),
    LOWER_FRAMERATE("Eco Mode (30 FPS)"),
    ALLOW_NORMAL("Always Active")
}

data class AppColorRule(
    val id: String = UUID.randomUUID().toString(),
    val packageName: String,
    val appName: String,
    val colorHex: Long = 0xFF00E5FF,
    val isEnabled: Boolean = true
)

data class TriggerRule(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val triggerType: TriggerType,
    val isEnabled: Boolean = true,
    val effectType: EffectType = EffectType.PULSE,
    val colorHex: Long = 0xFF00E5FF,
    val durationSeconds: Int = 5,
    val speed: SpeedPreset = SpeedPreset.NORMAL,
    val priority: Int = 3
)

data class TriggerLogItem(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val triggerType: TriggerType,
    val triggerName: String,
    val effectName: String,
    val colorHex: Long = 0xFF00E5FF,
    val status: String,
    val formattedTime: String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
)

data class SmartTriggersConfig(
    val globalEnabled: Boolean = true,
    
    // Notification Trigger Settings
    val notificationEnabled: Boolean = true,
    val notificationEffect: EffectType = EffectType.NEON,
    val notificationDurationSec: Int = 5,
    val notificationUseAppColor: Boolean = true,
    val notificationPriorityFilter: NotificationPriorityFilter = NotificationPriorityFilter.ALL_NOTIFICATIONS,
    val notificationRepeat: NotificationRepeat = NotificationRepeat.ONCE,
    
    // Incoming Call Settings
    val incomingCallEnabled: Boolean = true,
    val callEffect: EffectType = EffectType.AURORA,
    val callColorHex: Long = 0xFF00E676,
    val callColorMode: CallColorMode = CallColorMode.DYNAMIC_CONTACT,
    
    // Power & Battery Triggers
    val chargingEnabled: Boolean = true,
    val chargingEffect: EffectType = EffectType.PLASMA,
    val chargingColorHex: Long = 0xFF00E5FF,
    val lowBatteryEnabled: Boolean = true,
    val lowBatteryThreshold: Int = 15,
    val lowBatteryEffect: EffectType = EffectType.PULSE,
    val lowBatteryColorHex: Long = 0xFFFF1744,
    val fullBatteryEnabled: Boolean = true,
    val fullBatteryThreshold: Int = 100,
    val fullBatteryEffect: EffectType = EffectType.RAINBOW,
    val fullBatteryColorHex: Long = 0xFF00E676,

    // Screen State Triggers
    val screenOnEnabled: Boolean = false,
    val screenOnEffect: EffectType = EffectType.SPECTRUM,
    val screenOnDurationSec: Int = 3,
    val screenUnlockEnabled: Boolean = false,
    val screenUnlockEffect: EffectType = EffectType.SPARK,
    val screenUnlockDurationSec: Int = 3,
    
    // Automation & Safeguards
    val cooldown: EventCooldown = EventCooldown.S5,
    val respectDnd: Boolean = true,
    val respectSilentMode: Boolean = false,
    val quietHoursEnabled: Boolean = false,
    val quietHoursStartHour: Int = 22,
    val quietHoursStartMinute: Int = 0,
    val quietHoursEndHour: Int = 7,
    val quietHoursEndMinute: Int = 0,
    val batterySaverBehavior: BatterySaverBehavior = BatterySaverBehavior.LOWER_FRAMERATE,

    // App Custom Rules & Triggers Rules
    val appColorRules: List<AppColorRule> = defaultAppRules(),
    val triggerRules: List<TriggerRule> = defaultTriggerRules()
) {
    companion object {
        fun defaultAppRules(): List<AppColorRule> = listOf(
            AppColorRule("rule_whatsapp", "com.whatsapp", "WhatsApp", 0xFF25D366, true),
            AppColorRule("rule_telegram", "org.telegram.messenger", "Telegram", 0xFF229ED9, true),
            AppColorRule("rule_messages", "com.google.android.apps.messaging", "Messages", 0xFF1A73E8, true),
            AppColorRule("rule_instagram", "com.instagram.android", "Instagram", 0xFFE1306C, true),
            AppColorRule("rule_gmail", "com.google.android.gm", "Gmail", 0xFFEA4335, true),
            AppColorRule("rule_slack", "com.Slack", "Slack", 0xFF4A154B, true),
            AppColorRule("rule_discord", "com.discord", "Discord", 0xFF5865F2, true),
            AppColorRule("rule_spotify", "com.spotify.music", "Spotify", 0xFF1DB954, true)
        )

        fun defaultTriggerRules(): List<TriggerRule> = listOf(
            TriggerRule("rule_notif_default", "Standard Notification", TriggerType.NOTIFICATION, true, EffectType.NEON, 0xFF00E5FF, 5, SpeedPreset.NORMAL, 3),
            TriggerRule("rule_call_default", "VIP Incoming Call", TriggerType.INCOMING_CALL, true, EffectType.AURORA, 0xFF00E676, 15, SpeedPreset.NORMAL, 1),
            TriggerRule("rule_charge_default", "Rapid Charging Plugged", TriggerType.CHARGING, true, EffectType.PLASMA, 0xFF00E5FF, 4, SpeedPreset.NORMAL, 4),
            TriggerRule("rule_low_bat", "Critical Low Battery", TriggerType.BATTERY_LOW, true, EffectType.PULSE, 0xFFFF1744, 6, SpeedPreset.NORMAL, 2),
            TriggerRule("rule_screen_wake", "Display Wakeup Flash", TriggerType.SCREEN_ON, false, EffectType.SPECTRUM, 0xFF7C4DFF, 3, SpeedPreset.NORMAL, 6)
        )
    }
}
