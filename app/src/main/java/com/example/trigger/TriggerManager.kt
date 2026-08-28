package com.example.trigger

import android.app.NotificationManager
import android.content.Context
import android.os.PowerManager
import android.provider.Settings
import com.example.data.EdgeLightingPreferences
import com.example.model.BatterySaverBehavior
import com.example.model.ColorMode
import com.example.model.EdgeLightingConfig
import com.example.model.EffectType
import com.example.model.GlowPreset
import com.example.model.SmartTriggersConfig
import com.example.model.SpeedPreset
import com.example.model.ThicknessPreset
import com.example.model.TriggerLogItem
import com.example.model.TriggerRule
import com.example.model.TriggerType
import com.example.service.EdgeLightingService
import com.example.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID

data class ActiveTriggerSession(
    val id: String = UUID.randomUUID().toString(),
    val triggerType: TriggerType,
    val sourceName: String,
    val effectType: EffectType,
    val colorHex: Long,
    val durationSeconds: Int,
    val startedAt: Long = System.currentTimeMillis()
)

class TriggerManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val preferences = EdgeLightingPreferences.getInstance(context)

    private val _triggersConfig = MutableStateFlow(SmartTriggersConfig())
    val triggersConfig: StateFlow<SmartTriggersConfig> = _triggersConfig.asStateFlow()

    private val _activeSession = MutableStateFlow<ActiveTriggerSession?>(null)
    val activeSession: StateFlow<ActiveTriggerSession?> = _activeSession.asStateFlow()

    private val _triggerLogs = MutableStateFlow<List<TriggerLogItem>>(emptyList())
    val triggerLogs: StateFlow<List<TriggerLogItem>> = _triggerLogs.asStateFlow()

    private var activeSessionJob: Job? = null
    private var lastTriggerTime: Long = 0L

    companion object {
        @Volatile
        private var instance: TriggerManager? = null

        fun getInstance(context: Context): TriggerManager {
            return instance ?: synchronized(this) {
                instance ?: TriggerManager(context.applicationContext).also { instance = it }
            }
        }
    }

    fun updateTriggersConfig(newConfig: SmartTriggersConfig) {
        _triggersConfig.value = newConfig
    }

    fun handleNotification(packageName: String, isImportant: Boolean) {
        val config = _triggersConfig.value
        if (!config.globalEnabled || !config.notificationEnabled) return

        val appRule = config.appColorRules.firstOrNull { it.packageName == packageName && it.isEnabled }
        val appName = appRule?.appName ?: packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        val colorHex = if (config.notificationUseAppColor && appRule != null) {
            appRule.colorHex
        } else {
            0xFF00E5FF
        }

        val rule = config.triggerRules.firstOrNull { it.triggerType == TriggerType.NOTIFICATION && it.isEnabled }
        val effect = rule?.effectType ?: config.notificationEffect
        val duration = rule?.durationSeconds ?: config.notificationDurationSec

        fireTrigger(
            type = TriggerType.NOTIFICATION,
            sourceName = appName,
            effect = effect,
            colorHex = colorHex,
            durationSec = duration,
            priority = rule?.priority ?: TriggerType.NOTIFICATION.defaultPriority
        )
    }

    fun handleIncomingCall(callerName: String, contactHue: Long = 0xFF00E676) {
        val config = _triggersConfig.value
        if (!config.globalEnabled || !config.incomingCallEnabled) return

        val rule = config.triggerRules.firstOrNull { it.triggerType == TriggerType.INCOMING_CALL && it.isEnabled }
        val effect = rule?.effectType ?: config.callEffect
        val duration = rule?.durationSeconds ?: 15

        fireTrigger(
            type = TriggerType.INCOMING_CALL,
            sourceName = "Call from $callerName",
            effect = effect,
            colorHex = config.callColorHex,
            durationSec = duration,
            priority = 1
        )
    }

    fun handleChargingState(isCharging: Boolean, chargeType: String = "AC Charger") {
        val config = _triggersConfig.value
        if (!config.globalEnabled) return

        if (isCharging && config.chargingEnabled) {
            val rule = config.triggerRules.firstOrNull { it.triggerType == TriggerType.CHARGING && it.isEnabled }
            val effect = rule?.effectType ?: config.chargingEffect
            val duration = rule?.durationSeconds ?: 4

            fireTrigger(
                type = TriggerType.CHARGING,
                sourceName = "Power Connected ($chargeType)",
                effect = effect,
                colorHex = config.chargingColorHex,
                durationSec = duration,
                priority = 4
            )
        }
    }

    fun handleBatteryLevel(level: Int, isCharging: Boolean) {
        val config = _triggersConfig.value
        if (!config.globalEnabled) return

        if (!isCharging && level <= config.lowBatteryThreshold && config.lowBatteryEnabled) {
            val rule = config.triggerRules.firstOrNull { it.triggerType == TriggerType.BATTERY_LOW && it.isEnabled }
            fireTrigger(
                type = TriggerType.BATTERY_LOW,
                sourceName = "Low Battery ($level%)",
                effect = rule?.effectType ?: config.lowBatteryEffect,
                colorHex = config.lowBatteryColorHex,
                durationSec = rule?.durationSeconds ?: 6,
                priority = 2
            )
        } else if (level >= config.fullBatteryThreshold && config.fullBatteryEnabled) {
            val rule = config.triggerRules.firstOrNull { it.triggerType == TriggerType.BATTERY_FULL && it.isEnabled }
            fireTrigger(
                type = TriggerType.BATTERY_FULL,
                sourceName = "Battery Full ($level%)",
                effect = rule?.effectType ?: config.fullBatteryEffect,
                colorHex = config.fullBatteryColorHex,
                durationSec = rule?.durationSeconds ?: 5,
                priority = 5
            )
        }
    }

    fun handleScreenEvent(type: TriggerType) {
        val config = _triggersConfig.value
        if (!config.globalEnabled) return

        when (type) {
            TriggerType.SCREEN_ON -> {
                if (config.screenOnEnabled) {
                    val rule = config.triggerRules.firstOrNull { it.triggerType == TriggerType.SCREEN_ON && it.isEnabled }
                    fireTrigger(
                        type = TriggerType.SCREEN_ON,
                        sourceName = "Display Wake",
                        effect = rule?.effectType ?: config.screenOnEffect,
                        colorHex = 0xFF7C4DFF,
                        durationSec = config.screenOnDurationSec,
                        priority = 6
                    )
                }
            }
            TriggerType.SCREEN_UNLOCK -> {
                if (config.screenUnlockEnabled) {
                    val rule = config.triggerRules.firstOrNull { it.triggerType == TriggerType.SCREEN_UNLOCK && it.isEnabled }
                    fireTrigger(
                        type = TriggerType.SCREEN_UNLOCK,
                        sourceName = "Keyguard Unlocked",
                        effect = rule?.effectType ?: config.screenUnlockEffect,
                        colorHex = 0xFF00E5FF,
                        durationSec = config.screenUnlockDurationSec,
                        priority = 7
                    )
                }
            }
            else -> {}
        }
    }

    fun executeRule(rule: TriggerRule) {
        fireTrigger(
            type = rule.triggerType,
            sourceName = "Rule: ${rule.name}",
            effect = rule.effectType,
            colorHex = rule.colorHex,
            durationSec = rule.durationSeconds,
            priority = rule.priority
        )
    }

    fun triggerTestGlow(effect: EffectType? = null, colorHex: Long? = null, durationSec: Int = 4) {
        val baseConfig = preferences.getConfig()
        fireTrigger(
            type = TriggerType.SCREEN_ON,
            sourceName = "Manual Test Glow",
            effect = effect ?: baseConfig.effectType,
            colorHex = colorHex ?: baseConfig.colorHex,
            durationSec = durationSec,
            priority = 0
        )
    }

    private fun fireTrigger(
        type: TriggerType,
        sourceName: String,
        effect: EffectType,
        colorHex: Long,
        durationSec: Int,
        priority: Int
    ) {
        val config = _triggersConfig.value

        // Check Quiet Hours
        if (config.quietHoursEnabled && isQuietHours(config)) {
            addLog(type, sourceName, effect.displayName, colorHex, "Suppressed (Quiet Hours)")
            return
        }

        // Check DND
        if (config.respectDnd && isDndActive()) {
            addLog(type, sourceName, effect.displayName, colorHex, "Suppressed (DND Mode)")
            return
        }

        // Check Cooldown (except high priority incoming calls)
        val now = System.currentTimeMillis()
        if (type != TriggerType.INCOMING_CALL && config.cooldown.seconds > 0) {
            val cooldownMs = config.cooldown.seconds * 1000L
            if (now - lastTriggerTime < cooldownMs) {
                addLog(type, sourceName, effect.displayName, colorHex, "Suppressed (Cooldown)")
                return
            }
        }

        // Battery saver check
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (powerManager?.isPowerSaveMode == true && config.batterySaverBehavior == BatterySaverBehavior.DISABLE_EFFECTS) {
            addLog(type, sourceName, effect.displayName, colorHex, "Suppressed (Battery Saver)")
            return
        }

        if (!Settings.canDrawOverlays(context)) {
            addLog(type, sourceName, effect.displayName, colorHex, "Failed (No Overlay Perm)")
            return
        }

        lastTriggerTime = now

        // Check if currently running a higher priority event
        val current = _activeSession.value
        if (current != null && current.triggerType.defaultPriority < priority) {
            addLog(type, sourceName, effect.displayName, colorHex, "Queued / Ignored (Lower Priority)")
            return
        }

        activeSessionJob?.cancel()

        val session = ActiveTriggerSession(
            triggerType = type,
            sourceName = sourceName,
            effectType = effect,
            colorHex = colorHex,
            durationSeconds = durationSec
        )
        _activeSession.value = session
        addLog(type, sourceName, effect.displayName, colorHex, "Active ($durationSec sec)")

        // Build temporary trigger EdgeLightingConfig
        val baseConfig = preferences.getConfig()
        val triggerLightingConfig = baseConfig.copy(
            isEnabled = true,
            effectType = effect,
            colorHex = colorHex,
            colorMode = ColorMode.SINGLE_COLOR,
            speed = SpeedPreset.NORMAL,
            glow = GlowPreset.GLOW_75,
            thickness = ThicknessPreset.MEDIUM
        )

        // Apply to EdgeLightingService
        EdgeLightingService.applyTriggerConfig(triggerLightingConfig)
        PermissionUtils.startService(context)

        activeSessionJob = scope.launch {
            delay(durationSec * 1000L)
            stopActiveSession(status = "Completed")
        }
    }

    fun stopActiveSession(status: String = "Stopped") {
        activeSessionJob?.cancel()
        val session = _activeSession.value
        if (session != null) {
            addLog(session.triggerType, session.sourceName, session.effectType.displayName, session.colorHex, status)
        }
        _activeSession.value = null
        EdgeLightingService.applyTriggerConfig(null)
    }

    private fun addLog(
        type: TriggerType,
        name: String,
        effect: String,
        colorHex: Long,
        status: String
    ) {
        val item = TriggerLogItem(
            id = UUID.randomUUID().toString(),
            triggerType = type,
            triggerName = name,
            effectName = effect,
            colorHex = colorHex,
            status = status
        )
        val list = _triggerLogs.value.toMutableList()
        list.add(0, item)
        if (list.size > 50) list.removeAt(list.lastIndex)
        _triggerLogs.value = list
    }

    fun clearLogs() {
        _triggerLogs.value = emptyList()
    }

    private fun isQuietHours(config: SmartTriggersConfig): Boolean {
        val cal = Calendar.getInstance()
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val startMinutes = config.quietHoursStartHour * 60 + config.quietHoursStartMinute
        val endMinutes = config.quietHoursEndHour * 60 + config.quietHoursEndMinute

        return if (startMinutes < endMinutes) {
            currentMinutes in startMinutes until endMinutes
        } else {
            // Spans overnight
            currentMinutes >= startMinutes || currentMinutes < endMinutes
        }
    }

    private fun isDndActive(): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            val filter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
            filter != NotificationManager.INTERRUPTION_FILTER_ALL
        } else {
            false
        }
    }
}
