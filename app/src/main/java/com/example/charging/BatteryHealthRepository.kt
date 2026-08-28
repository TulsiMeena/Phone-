package com.example.charging

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AdaptiveBrightnessConfig
import com.example.model.BatteryProtectionConfig
import com.example.model.ChargingPlugType
import com.example.model.ChargingSessionSummary
import com.example.model.ChargingSpeedTier
import com.example.model.ChargingThermalProfile
import com.example.model.ChargingVisualSchedule
import com.example.model.NightChargingConfig
import com.example.model.ScheduleDaysMode
import com.example.model.SmartChargingMode
import com.example.model.SmartChargingTarget
import com.example.model.SmartNotificationConfig
import com.example.model.SmartRuleConditionType
import com.example.model.SmartRuleItem
import com.example.model.TargetColorMode
import com.example.model.TargetReachedEffect
import com.example.model.TargetReachedMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BatteryHealthRepository private constructor(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _chargingHistory = MutableStateFlow<List<ChargingSessionSummary>>(emptyList())
    val chargingHistory: StateFlow<List<ChargingSessionSummary>> = _chargingHistory.asStateFlow()

    private val _protectionConfig = MutableStateFlow(loadProtectionConfig())
    val protectionConfig: StateFlow<BatteryProtectionConfig> = _protectionConfig.asStateFlow()

    private val _nightChargingConfig = MutableStateFlow(loadNightChargingConfig())
    val nightChargingConfig: StateFlow<NightChargingConfig> = _nightChargingConfig.asStateFlow()

    private val _adaptiveBrightnessConfig = MutableStateFlow(loadAdaptiveBrightnessConfig())
    val adaptiveBrightnessConfig: StateFlow<AdaptiveBrightnessConfig> = _adaptiveBrightnessConfig.asStateFlow()

    private val _smartNotificationConfig = MutableStateFlow(loadSmartNotificationConfig())
    val smartNotificationConfig: StateFlow<SmartNotificationConfig> = _smartNotificationConfig.asStateFlow()

    private val _chargingSchedules = MutableStateFlow<List<ChargingVisualSchedule>>(loadChargingSchedules())
    val chargingSchedules: StateFlow<List<ChargingVisualSchedule>> = _chargingSchedules.asStateFlow()

    private val _smartRules = MutableStateFlow<List<SmartRuleItem>>(loadSmartRules())
    val smartRules: StateFlow<List<SmartRuleItem>> = _smartRules.asStateFlow()

    init {
        _chargingHistory.value = loadChargingHistory()
    }

    companion object {
        private const val PREFS_NAME = "edge_lighting_battery_health_prefs"
        private const val KEY_CHARGING_HISTORY = "key_charging_history"
        private const val KEY_PROTECTION_MODE = "key_protection_mode"
        private const val KEY_SMART_TARGET = "key_smart_target"
        private const val KEY_TARGET_REACHED_MODE = "key_target_reached_mode"
        private const val KEY_TARGET_EFFECT = "key_target_effect"
        private const val KEY_TARGET_COLOR_MODE = "key_target_color_mode"
        private const val KEY_CUSTOM_TARGET_COLOR = "key_custom_target_color"
        private const val KEY_NOTIFY_TARGET = "key_notify_target"
        private const val KEY_ENABLE_THERMAL_THROTTLE = "key_enable_thermal_throttle"
        private const val KEY_THERMAL_THRESHOLD = "key_thermal_threshold"
        private const val KEY_THERMAL_PROFILE = "key_thermal_profile"
        private const val KEY_REDUCE_LOW_BATTERY = "key_reduce_low_battery"
        private const val KEY_REF_CAPACITY = "key_ref_capacity"

        // Night mode keys
        private const val KEY_NIGHT_ENABLED = "key_night_enabled"
        private const val KEY_NIGHT_START_H = "key_night_start_h"
        private const val KEY_NIGHT_START_M = "key_night_start_m"
        private const val KEY_NIGHT_END_H = "key_night_end_h"
        private const val KEY_NIGHT_END_M = "key_night_end_m"
        private const val KEY_NIGHT_DAYS = "key_night_days"
        private const val KEY_NIGHT_PRESET = "key_night_preset"
        private const val KEY_NIGHT_COLOR = "key_night_color"
        private const val KEY_NIGHT_BRIGHTNESS = "key_night_brightness"
        private const val KEY_NIGHT_GLOW = "key_night_glow"
        private const val KEY_NIGHT_THICKNESS = "key_night_thickness"
        private const val KEY_NIGHT_SPEED = "key_night_speed"

        // Adaptive Brightness keys
        private const val KEY_ADAPTIVE_BRIGHTNESS_ENABLED = "key_adaptive_brightness_enabled"
        private const val KEY_ADAPTIVE_SCALE_BATTERY = "key_adaptive_scale_battery"
        private const val KEY_ADAPTIVE_SCALE_THERMALS = "key_adaptive_scale_thermals"
        private const val KEY_ADAPTIVE_MIN_FACTOR = "key_adaptive_min_factor"

        // Smart Notification keys
        private const val KEY_NOTIF_ENABLED = "key_notif_enabled"
        private const val KEY_NOTIF_TARGET = "key_notif_target"
        private const val KEY_NOTIF_INTERRUPTED = "key_notif_interrupted"
        private const val KEY_NOTIF_TEMP = "key_notif_temp"
        private const val KEY_NOTIF_COMPLETED = "key_notif_completed"
        private const val KEY_NOTIF_COOLDOWN = "key_notif_cooldown"

        // Visual Schedules & Rules keys
        private const val KEY_CHARGING_SCHEDULES = "key_charging_schedules"
        private const val KEY_SMART_RULES = "key_smart_rules"

        private const val MAX_HISTORY_ITEMS = 30

        @Volatile
        private var INSTANCE: BatteryHealthRepository? = null

        fun getInstance(context: Context): BatteryHealthRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BatteryHealthRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    fun updateProtectionConfig(config: BatteryProtectionConfig) {
        _protectionConfig.value = config
        prefs.edit()
            .putString(KEY_PROTECTION_MODE, config.smartChargingMode.name)
            .putString(KEY_SMART_TARGET, config.smartTarget.name)
            .putString(KEY_TARGET_REACHED_MODE, config.targetReachedMode.name)
            .putString(KEY_TARGET_EFFECT, config.targetEffect.name)
            .putString(KEY_TARGET_COLOR_MODE, config.targetColorMode.name)
            .putLong(KEY_CUSTOM_TARGET_COLOR, config.customTargetColorHex)
            .putBoolean(KEY_NOTIFY_TARGET, config.notifyTargetReached)
            .putBoolean(KEY_ENABLE_THERMAL_THROTTLE, config.enableThermalThrottling)
            .putFloat(KEY_THERMAL_THRESHOLD, config.thermalThresholdCelsius)
            .putString(KEY_THERMAL_PROFILE, config.thermalProfile.name)
            .putBoolean(KEY_REDUCE_LOW_BATTERY, config.reduceQualityOnLowBattery)
            .putInt(KEY_REF_CAPACITY, config.referenceCapacityMah)
            .apply()
    }

    private fun loadProtectionConfig(): BatteryProtectionConfig {
        val mode = try {
            SmartChargingMode.valueOf(prefs.getString(KEY_PROTECTION_MODE, SmartChargingMode.TARGET_MODE.name) ?: SmartChargingMode.TARGET_MODE.name)
        } catch (_: Exception) { SmartChargingMode.TARGET_MODE }

        val target = try {
            SmartChargingTarget.valueOf(prefs.getString(KEY_SMART_TARGET, SmartChargingTarget.PCT_85.name) ?: SmartChargingTarget.PCT_85.name)
        } catch (_: Exception) { SmartChargingTarget.PCT_85 }

        val targetMode = try {
            TargetReachedMode.valueOf(prefs.getString(KEY_TARGET_REACHED_MODE, TargetReachedMode.TARGET_GLOW.name) ?: TargetReachedMode.TARGET_GLOW.name)
        } catch (_: Exception) { TargetReachedMode.TARGET_GLOW }

        val effect = try {
            TargetReachedEffect.valueOf(prefs.getString(KEY_TARGET_EFFECT, TargetReachedEffect.PULSE.name) ?: TargetReachedEffect.PULSE.name)
        } catch (_: Exception) { TargetReachedEffect.PULSE }

        val colorMode = try {
            TargetColorMode.valueOf(prefs.getString(KEY_TARGET_COLOR_MODE, TargetColorMode.AUTOMATIC.name) ?: TargetColorMode.AUTOMATIC.name)
        } catch (_: Exception) { TargetColorMode.AUTOMATIC }

        val thermalProfile = try {
            ChargingThermalProfile.valueOf(prefs.getString(KEY_THERMAL_PROFILE, ChargingThermalProfile.BALANCED.name) ?: ChargingThermalProfile.BALANCED.name)
        } catch (_: Exception) { ChargingThermalProfile.BALANCED }

        return BatteryProtectionConfig(
            smartChargingMode = mode,
            smartTarget = target,
            targetReachedMode = targetMode,
            targetEffect = effect,
            targetColorMode = colorMode,
            customTargetColorHex = prefs.getLong(KEY_CUSTOM_TARGET_COLOR, 0xFF00E5FF),
            notifyTargetReached = prefs.getBoolean(KEY_NOTIFY_TARGET, true),
            enableThermalThrottling = prefs.getBoolean(KEY_ENABLE_THERMAL_THROTTLE, true),
            thermalThresholdCelsius = prefs.getFloat(KEY_THERMAL_THRESHOLD, 38.0f),
            thermalProfile = thermalProfile,
            reduceQualityOnLowBattery = prefs.getBoolean(KEY_REDUCE_LOW_BATTERY, true),
            referenceCapacityMah = prefs.getInt(KEY_REF_CAPACITY, 5000)
        )
    }

    fun updateNightChargingConfig(config: NightChargingConfig) {
        _nightChargingConfig.value = config
        val daysString = config.daysOfWeek.joinToString(",")
        prefs.edit()
            .putBoolean(KEY_NIGHT_ENABLED, config.enabled)
            .putInt(KEY_NIGHT_START_H, config.startHour)
            .putInt(KEY_NIGHT_START_M, config.startMinute)
            .putInt(KEY_NIGHT_END_H, config.endHour)
            .putInt(KEY_NIGHT_END_M, config.endMinute)
            .putString(KEY_NIGHT_DAYS, daysString)
            .putString(KEY_NIGHT_PRESET, config.presetEffect)
            .putLong(KEY_NIGHT_COLOR, config.presetColorHex)
            .putFloat(KEY_NIGHT_BRIGHTNESS, config.brightness)
            .putFloat(KEY_NIGHT_GLOW, config.glow)
            .putFloat(KEY_NIGHT_THICKNESS, config.thicknessDp)
            .putFloat(KEY_NIGHT_SPEED, config.speedMultiplier)
            .apply()
    }

    private fun loadNightChargingConfig(): NightChargingConfig {
        val daysString = prefs.getString(KEY_NIGHT_DAYS, "1,2,3,4,5,6,7") ?: "1,2,3,4,5,6,7"
        val daysSet = try {
            daysString.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        } catch (_: Exception) {
            setOf(1, 2, 3, 4, 5, 6, 7)
        }

        return NightChargingConfig(
            enabled = prefs.getBoolean(KEY_NIGHT_ENABLED, true),
            startHour = prefs.getInt(KEY_NIGHT_START_H, 22),
            startMinute = prefs.getInt(KEY_NIGHT_START_M, 0),
            endHour = prefs.getInt(KEY_NIGHT_END_H, 7),
            endMinute = prefs.getInt(KEY_NIGHT_END_M, 0),
            daysOfWeek = if (daysSet.isNotEmpty()) daysSet else setOf(1, 2, 3, 4, 5, 6, 7),
            presetEffect = prefs.getString(KEY_NIGHT_PRESET, "aurora") ?: "aurora",
            presetColorHex = prefs.getLong(KEY_NIGHT_COLOR, 0xFF00E5FF),
            brightness = prefs.getFloat(KEY_NIGHT_BRIGHTNESS, 0.35f),
            glow = prefs.getFloat(KEY_NIGHT_GLOW, 0.25f),
            thicknessDp = prefs.getFloat(KEY_NIGHT_THICKNESS, 4.0f),
            speedMultiplier = prefs.getFloat(KEY_NIGHT_SPEED, 0.6f)
        )
    }

    fun updateAdaptiveBrightnessConfig(config: AdaptiveBrightnessConfig) {
        _adaptiveBrightnessConfig.value = config
        prefs.edit()
            .putBoolean(KEY_ADAPTIVE_BRIGHTNESS_ENABLED, config.enabled)
            .putBoolean(KEY_ADAPTIVE_SCALE_BATTERY, config.scaleWithBattery)
            .putBoolean(KEY_ADAPTIVE_SCALE_THERMALS, config.scaleWithThermals)
            .putFloat(KEY_ADAPTIVE_MIN_FACTOR, config.minBrightnessFactor)
            .apply()
    }

    private fun loadAdaptiveBrightnessConfig(): AdaptiveBrightnessConfig {
        return AdaptiveBrightnessConfig(
            enabled = prefs.getBoolean(KEY_ADAPTIVE_BRIGHTNESS_ENABLED, true),
            scaleWithBattery = prefs.getBoolean(KEY_ADAPTIVE_SCALE_BATTERY, true),
            scaleWithThermals = prefs.getBoolean(KEY_ADAPTIVE_SCALE_THERMALS, true),
            minBrightnessFactor = prefs.getFloat(KEY_ADAPTIVE_MIN_FACTOR, 0.35f)
        )
    }

    fun updateSmartNotificationConfig(config: SmartNotificationConfig) {
        _smartNotificationConfig.value = config
        prefs.edit()
            .putBoolean(KEY_NOTIF_ENABLED, config.enabled)
            .putBoolean(KEY_NOTIF_TARGET, config.notifyTargetReached)
            .putBoolean(KEY_NOTIF_INTERRUPTED, config.notifyChargingInterrupted)
            .putBoolean(KEY_NOTIF_TEMP, config.notifyHighTemperature)
            .putBoolean(KEY_NOTIF_COMPLETED, config.notifyChargingCompleted)
            .putInt(KEY_NOTIF_COOLDOWN, config.cooldownMinutes)
            .apply()
    }

    private fun loadSmartNotificationConfig(): SmartNotificationConfig {
        return SmartNotificationConfig(
            enabled = prefs.getBoolean(KEY_NOTIF_ENABLED, true),
            notifyTargetReached = prefs.getBoolean(KEY_NOTIF_TARGET, true),
            notifyChargingInterrupted = prefs.getBoolean(KEY_NOTIF_INTERRUPTED, true),
            notifyHighTemperature = prefs.getBoolean(KEY_NOTIF_TEMP, true),
            notifyChargingCompleted = prefs.getBoolean(KEY_NOTIF_COMPLETED, true),
            cooldownMinutes = prefs.getInt(KEY_NOTIF_COOLDOWN, 30)
        )
    }

    fun updateChargingSchedules(schedules: List<ChargingVisualSchedule>) {
        _chargingSchedules.value = schedules
        try {
            val array = JSONArray()
            for (s in schedules) {
                val obj = JSONObject().apply {
                    put("id", s.id)
                    put("title", s.title)
                    put("startHour", s.startHour)
                    put("startMinute", s.startMinute)
                    put("endHour", s.endHour)
                    put("endMinute", s.endMinute)
                    put("daysMode", s.daysMode.name)
                    val daysArr = JSONArray()
                    s.customDays.forEach { daysArr.put(it) }
                    put("customDays", daysArr)
                    put("effectId", s.effectId)
                    put("colorHex", s.colorHex)
                    put("enabled", s.enabled)
                }
                array.put(obj)
            }
            prefs.edit().putString(KEY_CHARGING_SCHEDULES, array.toString()).apply()
        } catch (_: Exception) {}
    }

    private fun loadChargingSchedules(): List<ChargingVisualSchedule> {
        val jsonStr = prefs.getString(KEY_CHARGING_SCHEDULES, null) ?: return generateDefaultSchedules()
        val list = mutableListOf<ChargingVisualSchedule>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val daysSet = mutableSetOf<Int>()
                val daysArr = obj.optJSONArray("customDays")
                if (daysArr != null) {
                    for (j in 0 until daysArr.length()) {
                        daysSet.add(daysArr.getInt(j))
                    }
                }
                list.add(
                    ChargingVisualSchedule(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", "Visual Schedule"),
                        startHour = obj.optInt("startHour", 8),
                        startMinute = obj.optInt("startMinute", 0),
                        endHour = obj.optInt("endHour", 18),
                        endMinute = obj.optInt("endMinute", 0),
                        daysMode = try { ScheduleDaysMode.valueOf(obj.optString("daysMode", ScheduleDaysMode.EVERY_DAY.name)) } catch (_: Exception) { ScheduleDaysMode.EVERY_DAY },
                        customDays = if (daysSet.isNotEmpty()) daysSet else setOf(2, 3, 4, 5, 6),
                        effectId = obj.optString("effectId", "cyber_charge"),
                        colorHex = obj.optLong("colorHex", 0xFF00E5FF),
                        enabled = obj.optBoolean("enabled", true)
                    )
                )
            }
        } catch (_: Exception) {
            return generateDefaultSchedules()
        }
        return if (list.isNotEmpty()) list else generateDefaultSchedules()
    }

    private fun generateDefaultSchedules(): List<ChargingVisualSchedule> {
        return listOf(
            ChargingVisualSchedule(
                id = "sched_daytime",
                title = "Daytime Charging",
                startHour = 6,
                startMinute = 0,
                endHour = 18,
                endMinute = 0,
                daysMode = ScheduleDaysMode.EVERY_DAY,
                effectId = "cyber_charge",
                colorHex = 0xFF00E5FF,
                enabled = true
            ),
            ChargingVisualSchedule(
                id = "sched_evening",
                title = "Evening Ambient",
                startHour = 18,
                startMinute = 0,
                endHour = 22,
                endMinute = 0,
                daysMode = ScheduleDaysMode.EVERY_DAY,
                effectId = "aurora",
                colorHex = 0xFF8A2BE2,
                enabled = true
            )
        )
    }

    fun updateSmartRules(rules: List<SmartRuleItem>) {
        _smartRules.value = rules
        try {
            val array = JSONArray()
            for (r in rules) {
                val obj = JSONObject().apply {
                    put("id", r.id)
                    put("title", r.title)
                    put("conditionType", r.conditionType.name)
                    put("priority", r.priority)
                    put("effectId", r.effectId)
                    put("colorHex", r.colorHex)
                    put("enabled", r.enabled)
                    put("description", r.description)
                }
                array.put(obj)
            }
            prefs.edit().putString(KEY_SMART_RULES, array.toString()).apply()
        } catch (_: Exception) {}
    }

    private fun loadSmartRules(): List<SmartRuleItem> {
        val jsonStr = prefs.getString(KEY_SMART_RULES, null) ?: return generateDefaultSmartRules()
        val list = mutableListOf<SmartRuleItem>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SmartRuleItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", "Smart Rule"),
                        conditionType = try { SmartRuleConditionType.valueOf(obj.optString("conditionType", SmartRuleConditionType.DEFAULT_PRESET.name)) } catch (_: Exception) { SmartRuleConditionType.DEFAULT_PRESET },
                        priority = obj.optInt("priority", 30),
                        effectId = obj.optString("effectId", "cyber_charge"),
                        colorHex = obj.optLong("colorHex", 0xFF00E5FF),
                        enabled = obj.optBoolean("enabled", true),
                        description = obj.optString("description", "")
                    )
                )
            }
        } catch (_: Exception) {
            return generateDefaultSmartRules()
        }
        return if (list.isNotEmpty()) list else generateDefaultSmartRules()
    }

    private fun generateDefaultSmartRules(): List<SmartRuleItem> {
        return listOf(
            SmartRuleItem(
                id = "rule_thermal",
                title = "Thermal Safety Override",
                conditionType = SmartRuleConditionType.THERMAL_SAFETY,
                priority = 100,
                effectId = "matrix_flow",
                colorHex = 0xFFFF9100,
                enabled = true,
                description = "Enforces Thermal Safe 30 FPS profile when battery temperature is elevated"
            ),
            SmartRuleItem(
                id = "rule_target",
                title = "Target Reached Celebration",
                conditionType = SmartRuleConditionType.TARGET_REACHED,
                priority = 80,
                effectId = "pulse",
                colorHex = 0xFF00E676,
                enabled = true,
                description = "Triggers celebratory visual loop when smart charging target % is reached"
            ),
            SmartRuleItem(
                id = "rule_battery_saver",
                title = "Battery Saver Reduced Mode",
                conditionType = SmartRuleConditionType.BATTERY_SAVER,
                priority = 70,
                effectId = "matrix_flow",
                colorHex = 0xFFFFD600,
                enabled = true,
                description = "Reduces animation complexity when Android Power Saver is active"
            ),
            SmartRuleItem(
                id = "rule_night",
                title = "Night Charging Subtle Glow",
                conditionType = SmartRuleConditionType.NIGHT_MODE,
                priority = 60,
                effectId = "aurora",
                colorHex = 0xFF00E5FF,
                enabled = true,
                description = "Soft low-brightness Aurora flow during configured sleep hours"
            ),
            SmartRuleItem(
                id = "rule_fast",
                title = "Fast / Turbo Charging",
                conditionType = SmartRuleConditionType.FAST_CHARGING,
                priority = 50,
                effectId = "nova_core",
                colorHex = 0xFFFF007F,
                enabled = true,
                description = "Dynamic energetic Nova Core effect on high-current fast charging"
            ),
            SmartRuleItem(
                id = "rule_wireless",
                title = "Wireless Charging",
                conditionType = SmartRuleConditionType.WIRELESS_CHARGING,
                priority = 45,
                effectId = "aurora",
                colorHex = 0xFF7C4DFF,
                enabled = true,
                description = "Soothing purple-blue ambient Aurora when placed on wireless charging pad"
            ),
            SmartRuleItem(
                id = "rule_usb",
                title = "Standard USB Charging",
                conditionType = SmartRuleConditionType.USB_CHARGING,
                priority = 40,
                effectId = "cyber_charge",
                colorHex = 0xFF00E5FF,
                enabled = true,
                description = "Cyberpunk high-tech neon pulse on USB cable connection"
            )
        )
    }

    fun addChargingSession(session: ChargingSessionSummary) {
        val current = _chargingHistory.value.toMutableList()
        current.add(0, session)
        val bounded = if (current.size > MAX_HISTORY_ITEMS) current.take(MAX_HISTORY_ITEMS) else current
        _chargingHistory.value = bounded
        saveChargingHistory(bounded)
    }

    fun clearChargingHistory() {
        _chargingHistory.value = emptyList()
        prefs.edit().remove(KEY_CHARGING_HISTORY).apply()
    }

    fun resetBatteryInsights() {
        clearChargingHistory()
    }

    private fun saveChargingHistory(list: List<ChargingSessionSummary>) {
        try {
            val array = JSONArray()
            for (s in list) {
                val obj = JSONObject().apply {
                    put("id", s.id)
                    put("startTimeMs", s.startTimeMs)
                    put("endTimeMs", s.endTimeMs)
                    put("startBatteryPct", s.startBatteryPct)
                    put("endBatteryPct", s.endBatteryPct)
                    put("durationMinutes", s.durationMinutes)
                    s.maxTemperatureCelsius?.let { put("maxTemperatureCelsius", it.toDouble()) }
                    put("plugType", s.plugType.name)
                    put("speedTier", s.speedTier.name)
                    put("targetReached", s.targetReached)
                    put("targetPct", s.targetPct)
                    s.averageVoltageMv?.let { put("averageVoltageMv", it) }
                    s.maxCurrentUa?.let { put("maxCurrentUa", it) }
                    val insightsArray = JSONArray()
                    s.insights.forEach { insightsArray.put(it) }
                    put("insights", insightsArray)
                }
                array.put(obj)
            }
            prefs.edit().putString(KEY_CHARGING_HISTORY, array.toString()).apply()
        } catch (_: Exception) {}
    }

    private fun loadChargingHistory(): List<ChargingSessionSummary> {
        val list = mutableListOf<ChargingSessionSummary>()
        val jsonStr = prefs.getString(KEY_CHARGING_HISTORY, null) ?: return generateInitialDemoSessionsIfEmpty()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val insightsList = mutableListOf<String>()
                val insightsArray = obj.optJSONArray("insights")
                if (insightsArray != null) {
                    for (j in 0 until insightsArray.length()) {
                        insightsList.add(insightsArray.getString(j))
                    }
                }

                list.add(
                    ChargingSessionSummary(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        startTimeMs = obj.optLong("startTimeMs", System.currentTimeMillis()),
                        endTimeMs = obj.optLong("endTimeMs", System.currentTimeMillis()),
                        startBatteryPct = obj.optInt("startBatteryPct", 30),
                        endBatteryPct = obj.optInt("endBatteryPct", 85),
                        durationMinutes = obj.optLong("durationMinutes", 45),
                        maxTemperatureCelsius = if (obj.has("maxTemperatureCelsius")) obj.getDouble("maxTemperatureCelsius").toFloat() else null,
                        plugType = try { ChargingPlugType.valueOf(obj.optString("plugType", ChargingPlugType.AC.name)) } catch (_: Exception) { ChargingPlugType.AC },
                        speedTier = try { ChargingSpeedTier.valueOf(obj.optString("speedTier", ChargingSpeedTier.FAST.name)) } catch (_: Exception) { ChargingSpeedTier.FAST },
                        targetReached = obj.optBoolean("targetReached", true),
                        targetPct = obj.optInt("targetPct", 85),
                        averageVoltageMv = if (obj.has("averageVoltageMv")) obj.getInt("averageVoltageMv") else null,
                        maxCurrentUa = if (obj.has("maxCurrentUa")) obj.getInt("maxCurrentUa") else null,
                        insights = insightsList
                    )
                )
            }
        } catch (_: Exception) {
            return generateInitialDemoSessionsIfEmpty()
        }
        return list
    }

    private fun generateInitialDemoSessionsIfEmpty(): List<ChargingSessionSummary> {
        val now = System.currentTimeMillis()
        val oneHour = 3600 * 1000L
        return listOf(
            ChargingSessionSummary(
                id = "session_recent_1",
                startTimeMs = now - (oneHour * 2 + 18 * 60 * 1000L),
                endTimeMs = now - oneHour * 2,
                startBatteryPct = 42,
                endBatteryPct = 85,
                durationMinutes = 48,
                maxTemperatureCelsius = 33.5f,
                plugType = ChargingPlugType.AC,
                speedTier = ChargingSpeedTier.FAST,
                targetReached = true,
                targetPct = 85,
                averageVoltageMv = 4150,
                maxCurrentUa = 2100000,
                insights = listOf(
                    "Charging temperature remained in optimal range (33.5°C).",
                    "Target 85% reached successfully."
                )
            ),
            ChargingSessionSummary(
                id = "session_recent_2",
                startTimeMs = now - (oneHour * 26),
                endTimeMs = now - (oneHour * 25 + 8 * 60 * 1000L),
                startBatteryPct = 25,
                endBatteryPct = 80,
                durationMinutes = 52,
                maxTemperatureCelsius = 34.2f,
                plugType = ChargingPlugType.AC,
                speedTier = ChargingSpeedTier.FAST,
                targetReached = true,
                targetPct = 80,
                averageVoltageMv = 4120,
                maxCurrentUa = 2250000,
                insights = listOf(
                    "Charging temperature remained normal.",
                    "Configured target reached."
                )
            )
        )
    }

    fun exportHistoryAsJson(): String {
        val history = _chargingHistory.value
        val array = JSONArray()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        for (s in history) {
            val obj = JSONObject().apply {
                put("session_id", s.id)
                put("start_time", dateFormat.format(Date(s.startTimeMs)))
                put("end_time", dateFormat.format(Date(s.endTimeMs)))
                put("start_battery_pct", s.startBatteryPct)
                put("end_battery_pct", s.endBatteryPct)
                put("duration_minutes", s.durationMinutes)
                put("max_temp_celsius", s.maxTemperatureCelsius ?: "N/A")
                put("plug_type", s.plugType.label)
                put("speed_tier", s.speedTier.label)
                put("target_reached", s.targetReached)
                put("target_pct", s.targetPct)
                val insArray = JSONArray()
                s.insights.forEach { insArray.put(it) }
                put("insights", insArray)
            }
            array.put(obj)
        }
        return array.toString(2)
    }

    fun exportHistoryAsCsv(): String {
        val history = _chargingHistory.value
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        val sb = StringBuilder()
        sb.append("Start Time,End Time,Start %,End %,Duration (mins),Max Temp (°C),Plug Type,Speed,Target Reached,Insights\n")
        for (s in history) {
            val startTimeStr = dateFormat.format(Date(s.startTimeMs))
            val endTimeStr = dateFormat.format(Date(s.endTimeMs))
            val tempStr = s.maxTemperatureCelsius?.let { "%.1f".format(it) } ?: "N/A"
            val insightsStr = s.insights.joinToString("; ").replace(",", " ")
            sb.append("\"$startTimeStr\",\"$endTimeStr\",${s.startBatteryPct},${s.endBatteryPct},${s.durationMinutes},$tempStr,\"${s.plugType.label}\",\"${s.speedTier.label}\",${s.targetReached},\"$insightsStr\"\n")
        }
        return sb.toString()
    }
}
