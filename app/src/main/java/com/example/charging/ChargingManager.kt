package com.example.charging

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.util.Log
import com.example.data.EdgeLightingPreferences
import com.example.model.ActiveRuleDiagnostic
import com.example.model.AdaptiveBrightnessConfig
import com.example.model.BatteryHealthInfo
import com.example.model.BatteryHealthStatus
import com.example.model.BatteryProtectionConfig
import com.example.model.BatteryStatus
import com.example.model.BatteryTemperatureState
import com.example.model.ChargingAnimationConfig
import com.example.model.ChargingBatterySaverMode
import com.example.model.ChargingDuration
import com.example.model.ChargingPlugType
import com.example.model.ChargingSessionPhase
import com.example.model.ChargingSessionState
import com.example.model.ChargingSessionSummary
import com.example.model.ChargingSoundTheme
import com.example.model.ChargingSpeedTier
import com.example.model.ChargingStartBehavior
import com.example.model.ChargingStateMachinePhase
import com.example.model.ChargingStopBehaviorMode
import com.example.model.ChargingThermalProfile
import com.example.model.DeviceBatteryCapabilities
import com.example.model.NightChargingConfig
import com.example.model.ScheduleDaysMode
import com.example.model.SmartChargingMode
import com.example.model.SmartNotificationConfig
import com.example.model.SmartRuleConditionType
import com.example.model.TargetReachedMode
import com.example.model.ThermalApiStatus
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

class ChargingManager private constructor(private val context: Context) {

    private val TAG = "ChargingManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val preferences = EdgeLightingPreferences.getInstance(context)
    private val healthRepository = BatteryHealthRepository.getInstance(context)
    private val notificationManager = SmartChargingNotificationManager.getInstance(context)

    private val _chargingConfig = MutableStateFlow(preferences.getChargingConfig())
    val chargingConfig: StateFlow<ChargingAnimationConfig> = _chargingConfig.asStateFlow()

    private val _protectionConfig = MutableStateFlow(healthRepository.protectionConfig.value)
    val protectionConfig: StateFlow<BatteryProtectionConfig> = _protectionConfig.asStateFlow()

    private val _nightChargingConfig = MutableStateFlow(healthRepository.nightChargingConfig.value)
    val nightChargingConfig: StateFlow<NightChargingConfig> = _nightChargingConfig.asStateFlow()

    private val _adaptiveBrightnessConfig = MutableStateFlow(healthRepository.adaptiveBrightnessConfig.value)
    val adaptiveBrightnessConfig: StateFlow<AdaptiveBrightnessConfig> = _adaptiveBrightnessConfig.asStateFlow()

    private val _smartNotificationConfig = MutableStateFlow(healthRepository.smartNotificationConfig.value)
    val smartNotificationConfig: StateFlow<SmartNotificationConfig> = _smartNotificationConfig.asStateFlow()

    private val _sessionState = MutableStateFlow(ChargingSessionState())
    val sessionState: StateFlow<ChargingSessionState> = _sessionState.asStateFlow()

    private val _stateMachinePhase = MutableStateFlow(ChargingStateMachinePhase.IDLE)
    val stateMachinePhase: StateFlow<ChargingStateMachinePhase> = _stateMachinePhase.asStateFlow()

    private val _batteryHealthInfo = MutableStateFlow(BatteryHealthInfo())
    val batteryHealthInfo: StateFlow<BatteryHealthInfo> = _batteryHealthInfo.asStateFlow()

    private val _activeRuleDiagnostic = MutableStateFlow(ActiveRuleDiagnostic())
    val activeRuleDiagnostic: StateFlow<ActiveRuleDiagnostic> = _activeRuleDiagnostic.asStateFlow()

    private val _isChargingActive = MutableStateFlow(false)
    val isChargingActive: StateFlow<Boolean> = _isChargingActive.asStateFlow()

    private val _fullBatteryCelebrationTrigger = MutableStateFlow(false)
    val fullBatteryCelebrationTrigger: StateFlow<Boolean> = _fullBatteryCelebrationTrigger.asStateFlow()

    private val _targetReachedTrigger = MutableStateFlow(false)
    val targetReachedTrigger: StateFlow<Boolean> = _targetReachedTrigger.asStateFlow()

    private val _connectionBurstTrigger = MutableStateFlow(false)
    val connectionBurstTrigger: StateFlow<Boolean> = _connectionBurstTrigger.asStateFlow()

    private val _adaptiveBrightnessFactor = MutableStateFlow(1.0f)
    val adaptiveBrightnessFactor: StateFlow<Float> = _adaptiveBrightnessFactor.asStateFlow()

    private val _activeThermalProfile = MutableStateFlow(ChargingThermalProfile.BALANCED)
    val activeThermalProfile: StateFlow<ChargingThermalProfile> = _activeThermalProfile.asStateFlow()

    // Store state of ambient Edge Lighting before charging began to support seamless restoration
    private var wasEdgeLightingActiveBeforeCharging = false

    private var durationTimeoutJob: Job? = null
    private var debounceJob: Job? = null
    private var isReceiverRegistered = false

    // Active session tracking variables
    private var sessionStartTimeMs: Long = 0L
    private var sessionStartBatteryPct: Int = 0
    private var sessionMaxTemp: Float = 0f
    private var sessionMaxCurrentUa: Int = 0
    private var sessionSumVoltageMv: Long = 0L
    private var sessionVoltageSampleCount: Int = 0
    private var hasTriggeredSmartTargetThisSession: Boolean = false
    private var hasTriggeredFullAlertThisSession: Boolean = false

    private var currentThermalApiStatus = ThermalApiStatus.UNAVAILABLE

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, intent: Intent?) {
            intent ?: return
            when (intent.action) {
                Intent.ACTION_BATTERY_CHANGED -> handleBatteryChanged(intent)
                Intent.ACTION_POWER_CONNECTED -> handlePowerConnectedDebounced()
                Intent.ACTION_POWER_DISCONNECTED -> handlePowerDisconnectedDebounced()
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> handlePowerSaveModeChanged()
            }
        }
    }

    init {
        registerBatteryReceiver()
        monitorThermalStatus()
        // Initial battery status check
        val initialBatteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (initialBatteryIntent != null) {
            handleBatteryChanged(initialBatteryIntent)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ChargingManager? = null

        fun getInstance(context: Context): ChargingManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ChargingManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    fun updateConfig(newConfig: ChargingAnimationConfig) {
        _chargingConfig.value = newConfig
        preferences.updateChargingConfig(newConfig)
        evaluatePriorityAndRules()
    }

    fun updateProtectionConfig(newConfig: BatteryProtectionConfig) {
        _protectionConfig.value = newConfig
        healthRepository.updateProtectionConfig(newConfig)
        evaluatePriorityAndRules()
    }

    fun updateNightChargingConfig(newConfig: NightChargingConfig) {
        _nightChargingConfig.value = newConfig
        healthRepository.updateNightChargingConfig(newConfig)
        evaluatePriorityAndRules()
    }

    fun updateAdaptiveBrightnessConfig(newConfig: AdaptiveBrightnessConfig) {
        _adaptiveBrightnessConfig.value = newConfig
        healthRepository.updateAdaptiveBrightnessConfig(newConfig)
        evaluatePriorityAndRules()
    }

    fun updateSmartNotificationConfig(newConfig: SmartNotificationConfig) {
        _smartNotificationConfig.value = newConfig
        healthRepository.updateSmartNotificationConfig(newConfig)
    }

    private fun registerBatteryReceiver() {
        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_BATTERY_CHANGED)
                addAction(Intent.ACTION_POWER_CONNECTED)
                addAction(Intent.ACTION_POWER_DISCONNECTED)
                addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
            }
            context.registerReceiver(batteryReceiver, filter)
            isReceiverRegistered = true
        }
    }

    private fun monitorThermalStatus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                powerManager?.addThermalStatusListener { status ->
                    currentThermalApiStatus = ThermalApiStatus.fromAndroidThermalStatus(status)
                    val isConstrained = status >= PowerManager.THERMAL_STATUS_MODERATE
                    _sessionState.value = _sessionState.value.copy(isThermallyConstrained = isConstrained)
                    _batteryHealthInfo.value = _batteryHealthInfo.value.copy(
                        thermalApiStatus = currentThermalApiStatus,
                        isThermallyThrottled = isConstrained
                    )
                    evaluatePriorityAndRules()
                }
            } catch (e: Throwable) {
                Log.w(TAG, "Thermal listener not supported: ${e.message}")
                currentThermalApiStatus = ThermalApiStatus.UNAVAILABLE
            }
        }
    }

    private fun handlePowerConnectedDebounced() {
        debounceJob?.cancel()
        _activeRuleDiagnostic.value = _activeRuleDiagnostic.value.copy(isDebouncing = true)
        debounceJob = scope.launch {
            delay(300) // Debounce rapid connects
            _activeRuleDiagnostic.value = _activeRuleDiagnostic.value.copy(isDebouncing = false)
            handlePowerConnected()
        }
    }

    private fun handlePowerDisconnectedDebounced() {
        debounceJob?.cancel()
        _activeRuleDiagnostic.value = _activeRuleDiagnostic.value.copy(isDebouncing = true)
        debounceJob = scope.launch {
            delay(300) // Debounce rapid disconnects
            _activeRuleDiagnostic.value = _activeRuleDiagnostic.value.copy(isDebouncing = false)
            handlePowerDisconnected()
        }
    }

    private fun handleBatteryChanged(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 50

        val rawStatus = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val batteryStatus = BatteryStatus.fromAndroidConstant(rawStatus)
        val isChargingNow = batteryStatus == BatteryStatus.CHARGING || batteryStatus == BatteryStatus.FULL

        val rawHealth = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        val healthStatus = BatteryHealthStatus.fromAndroidConstant(rawHealth)

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val plugType = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_USB -> ChargingPlugType.USB
            BatteryManager.BATTERY_PLUGGED_AC -> ChargingPlugType.AC
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> ChargingPlugType.WIRELESS
            else -> if (isChargingNow) ChargingPlugType.AC else ChargingPlugType.UNKNOWN
        }

        val rawVoltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        val voltageMv = if (rawVoltage > 0) rawVoltage else null

        val rawTemp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
        val tempCelsius = if (rawTemp > 0) rawTemp / 10.0f else null
        val tempState = BatteryTemperatureState.fromCelsius(tempCelsius)

        val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() }

        // Query BatteryManager properties
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val currentUa = try {
            val cur = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            if (cur != null && cur != Int.MIN_VALUE && cur != 0) cur else null
        } catch (_: Throwable) { null }

        val chargeCounterUah = try {
            val cnt = batteryManager?.getLongProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)
            if (cnt != null && cnt > 0) cnt else null
        } catch (_: Throwable) { null }

        val capacityPct = try {
            val cap = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            if (cap != null && cap in 0..100) cap else null
        } catch (_: Throwable) { null }

        val estimatedPowerWatts = if (voltageMv != null && currentUa != null && currentUa != 0) {
            val currentAmps = kotlin.math.abs(currentUa) / 1_000_000.0f
            val volts = voltageMv / 1000.0f
            volts * currentAmps
        } else null

        val refCapacityMah = _protectionConfig.value.referenceCapacityMah
        val estimatedCapacityMah = if (chargeCounterUah != null) {
            (chargeCounterUah / 1000L).toInt()
        } else null

        val estimatedCapacityPercent = if (estimatedCapacityMah != null && refCapacityMah > 0) {
            ((estimatedCapacityMah.toFloat() / refCapacityMah.toFloat()) * 100f).coerceIn(40f, 110f)
        } else null

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isBatterySaver = powerManager?.isPowerSaveMode == true

        val capabilities = DeviceBatteryCapabilities(
            hasTemperature = tempCelsius != null,
            hasVoltage = voltageMv != null,
            hasHealthStatus = healthStatus != BatteryHealthStatus.UNKNOWN,
            hasTechnology = tech != null,
            hasCurrent = currentUa != null,
            hasChargeCounter = chargeCounterUah != null,
            hasCapacityPercentage = capacityPct != null,
            hasChargeTimeRemaining = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P,
            hasThermalStatusListener = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q,
            hasChargingControl = false // System-level charging control is unsupported by official device APIs
        )

        val speedTier = computeSpeedTier(plugType, voltageMv, currentUa)
        val estimatedMinutes = computeEstimatedChargeTimeMinutes(isChargingNow)

        val previous = _sessionState.value
        val isFullNow = batteryPct >= 100 || batteryStatus == BatteryStatus.FULL

        // State Machine Phase Determination
        val newStateMachinePhase = when {
            !isChargingNow -> ChargingStateMachinePhase.IDLE
            isFullNow -> ChargingStateMachinePhase.FULL
            batteryPct >= _protectionConfig.value.smartTarget.percentage -> ChargingStateMachinePhase.TARGET_REACHED
            previous.phase == ChargingSessionPhase.IDLE -> ChargingStateMachinePhase.STARTING
            else -> ChargingStateMachinePhase.CHARGING
        }
        _stateMachinePhase.value = newStateMachinePhase

        val currentPhase = when {
            !isChargingNow -> ChargingSessionPhase.IDLE
            isFullNow -> ChargingSessionPhase.FULL
            batteryPct >= _chargingConfig.value.nearFullThreshold.percentage -> ChargingSessionPhase.NEAR_FULL
            previous.phase == ChargingSessionPhase.IDLE -> ChargingSessionPhase.CHARGER_CONNECTED
            else -> ChargingSessionPhase.CHARGING
        }

        // Full battery celebration trigger
        val fullThreshold = _chargingConfig.value.fullBatteryThreshold.percentage
        if (isChargingNow && batteryPct >= fullThreshold && !hasTriggeredFullAlertThisSession) {
            hasTriggeredFullAlertThisSession = true
            triggerFullBatteryCelebration()
            notificationManager.notifyChargingCompleted(_smartNotificationConfig.value)
        }

        // Smart Charging Target trigger
        val targetThreshold = _protectionConfig.value.smartTarget.percentage
        if (isChargingNow && batteryPct >= targetThreshold && !hasTriggeredSmartTargetThisSession) {
            hasTriggeredSmartTargetThisSession = true
            triggerTargetReachedCelebration()
            notificationManager.notifyTargetReached(batteryPct, targetThreshold, _smartNotificationConfig.value)
        }

        // Temperature safety notification check
        if (tempCelsius != null && tempCelsius >= _protectionConfig.value.thermalThresholdCelsius && tempState == BatteryTemperatureState.HIGH) {
            notificationManager.notifyHighTemperature(tempCelsius, _smartNotificationConfig.value)
        }

        // Update active session tracking statistics
        if (isChargingNow) {
            if (sessionStartTimeMs == 0L) {
                sessionStartTimeMs = System.currentTimeMillis()
                sessionStartBatteryPct = batteryPct
            }
            if (tempCelsius != null && tempCelsius > sessionMaxTemp) {
                sessionMaxTemp = tempCelsius
            }
            if (currentUa != null && kotlin.math.abs(currentUa) > sessionMaxCurrentUa) {
                sessionMaxCurrentUa = kotlin.math.abs(currentUa)
            }
            if (voltageMv != null) {
                sessionSumVoltageMv += voltageMv
                sessionVoltageSampleCount++
            }
        }

        _sessionState.value = previous.copy(
            isCharging = isChargingNow,
            phase = currentPhase,
            batteryLevel = batteryPct,
            plugType = plugType,
            chargingSpeed = speedTier,
            estimatedMinutesRemaining = estimatedMinutes,
            voltageMilliVolts = voltageMv ?: 0,
            temperatureCelsius = tempCelsius ?: 25.0f,
            isFull = isFullNow,
            hasTriggeredFullAlert = hasTriggeredFullAlertThisSession
        )

        _batteryHealthInfo.value = BatteryHealthInfo(
            percentage = batteryPct,
            status = batteryStatus,
            healthStatus = healthStatus,
            plugType = plugType,
            temperatureCelsius = tempCelsius,
            temperatureState = tempState,
            thermalApiStatus = currentThermalApiStatus,
            activeThermalProfile = _activeThermalProfile.value,
            voltageMilliVolts = voltageMv,
            currentMicroAmps = currentUa,
            estimatedPowerWatts = estimatedPowerWatts,
            technology = tech,
            chargeCounterMicroAmpHours = chargeCounterUah,
            capacityPercentage = capacityPct,
            estimatedCapacityMah = estimatedCapacityMah,
            referenceCapacityMah = refCapacityMah,
            estimatedCapacityPercent = estimatedCapacityPercent,
            speedTier = speedTier,
            estimatedMinutesRemaining = estimatedMinutes,
            isBatterySaverActive = isBatterySaver,
            isThermallyThrottled = tempState == BatteryTemperatureState.HIGH || _sessionState.value.isThermallyConstrained,
            capabilities = capabilities,
            lastUpdatedTimestamp = System.currentTimeMillis()
        )

        evaluatePriorityAndRules()

        if (isChargingNow && !_isChargingActive.value) {
            startChargingAnimation()
        } else if (!isChargingNow && _isChargingActive.value) {
            stopChargingAnimation()
        }
    }

    private fun computeSpeedTier(plugType: ChargingPlugType, voltageMv: Int?, currentUa: Int?): ChargingSpeedTier {
        if (currentUa != null && currentUa != 0) {
            val absCurrent = kotlin.math.abs(currentUa)
            return when {
                absCurrent > 3_000_000 || (voltageMv != null && voltageMv > 9000) -> ChargingSpeedTier.VERY_FAST
                absCurrent > 1_800_000 -> ChargingSpeedTier.FAST
                absCurrent > 500_000 -> ChargingSpeedTier.NORMAL
                else -> ChargingSpeedTier.SLOW
            }
        }
        return when (plugType) {
            ChargingPlugType.AC -> ChargingSpeedTier.FAST
            ChargingPlugType.WIRELESS -> ChargingSpeedTier.NORMAL
            ChargingPlugType.USB -> ChargingSpeedTier.NORMAL
            else -> ChargingSpeedTier.UNKNOWN
        }
    }

    private fun computeEstimatedChargeTimeMinutes(isCharging: Boolean): Int? {
        if (!isCharging) return null
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager ?: return null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val remainingMs = batteryManager.computeChargeTimeRemaining()
                if (remainingMs > 0) {
                    return (remainingMs / (1000 * 60)).toInt()
                }
            } catch (_: Throwable) {}
        }
        return null
    }

    private fun handlePowerConnected() {
        wasEdgeLightingActiveBeforeCharging = preferences.isEdgeLightingEnabled()
        sessionStartTimeMs = System.currentTimeMillis()
        sessionStartBatteryPct = _sessionState.value.batteryLevel
        sessionMaxTemp = _batteryHealthInfo.value.temperatureCelsius ?: 25.0f
        sessionMaxCurrentUa = 0
        sessionSumVoltageMv = 0L
        sessionVoltageSampleCount = 0
        hasTriggeredSmartTargetThisSession = false
        hasTriggeredFullAlertThisSession = false

        notificationManager.resetCooldownForNewSession()

        _stateMachinePhase.value = ChargingStateMachinePhase.CONNECTED
        _connectionBurstTrigger.value = true

        if (_chargingConfig.value.isSoundAlertsEnabled) {
            ChargingAudioEngine.getInstance(context).playChargingPlugSound(
                _chargingConfig.value.soundTheme,
                _chargingConfig.value.soundVolumePercent
            )
        }

        evaluatePriorityAndRules()
        startChargingAnimation()
    }

    private fun handlePowerDisconnected() {
        _connectionBurstTrigger.value = false
        _stateMachinePhase.value = ChargingStateMachinePhase.DISCONNECTED
        _sessionState.value = _sessionState.value.copy(phase = ChargingSessionPhase.CHARGER_DISCONNECTED)

        // If disconnected before reaching target or full, send interrupted notification if configured
        val currentLevel = _sessionState.value.batteryLevel
        val target = _protectionConfig.value.smartTarget.percentage
        if (sessionStartTimeMs > 0L && currentLevel < target && currentLevel < 95) {
            notificationManager.notifyChargingInterrupted(currentLevel, _smartNotificationConfig.value)
        }

        stopChargingAnimation()

        // Finalize session summary
        if (sessionStartTimeMs > 0L) {
            finalizeSessionSummary()
        }

        // Restore normal Edge Lighting if configured
        if (_chargingConfig.value.stopBehaviorMode == ChargingStopBehaviorMode.FADE_OUT_RESTORE ||
            _chargingConfig.value.stopBehaviorMode == ChargingStopBehaviorMode.RESTORE_NORMAL) {
            if (wasEdgeLightingActiveBeforeCharging && PermissionUtils.hasOverlayPermission(context)) {
                PermissionUtils.startService(context)
            }
        }
    }

    private fun finalizeSessionSummary() {
        val now = System.currentTimeMillis()
        val durationMs = (now - sessionStartTimeMs).coerceAtLeast(0L)
        val durationMinutes = (durationMs / (1000 * 60))

        val startPct = sessionStartBatteryPct
        val endPct = _sessionState.value.batteryLevel
        val target = _protectionConfig.value.smartTarget.percentage
        val targetReached = endPct >= target || hasTriggeredSmartTargetThisSession

        val avgVoltage = if (sessionVoltageSampleCount > 0) (sessionSumVoltageMv / sessionVoltageSampleCount).toInt() else null
        val maxTemp = if (sessionMaxTemp > 0f) sessionMaxTemp else null

        val insights = mutableListOf<String>()
        if (maxTemp != null) {
            if (maxTemp > 38.0f) {
                insights.add("Elevated temperature observed (%.1f°C). Thermal throttling safely protected visual overhead.".format(maxTemp))
            } else {
                insights.add("Temperature remained healthy and cool (%.1f°C).".format(maxTemp))
            }
        }
        if (durationMinutes > 120) {
            insights.add("Extended charging session (${durationMinutes / 60}h ${durationMinutes % 60}m).")
        }
        if (targetReached) {
            insights.add("Smart target $target% was reached and celebrated.")
        }
        if (endPct >= 100) {
            insights.add("Battery reached 100% full charge.")
        }
        if (insights.isEmpty()) {
            insights.add("Smooth charge cycle completed from $startPct% to $endPct%.")
        }

        val summary = ChargingSessionSummary(
            id = UUID.randomUUID().toString(),
            startTimeMs = sessionStartTimeMs,
            endTimeMs = now,
            startBatteryPct = startPct,
            endBatteryPct = endPct,
            durationMinutes = durationMinutes,
            maxTemperatureCelsius = maxTemp,
            plugType = _sessionState.value.plugType,
            speedTier = _sessionState.value.chargingSpeed,
            targetReached = targetReached,
            targetPct = target,
            averageVoltageMv = avgVoltage,
            maxCurrentUa = if (sessionMaxCurrentUa > 0) sessionMaxCurrentUa else null,
            insights = insights
        )

        healthRepository.addChargingSession(summary)
        sessionStartTimeMs = 0L
    }

    private fun handlePowerSaveModeChanged() {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = powerManager?.isPowerSaveMode == true
        _batteryHealthInfo.value = _batteryHealthInfo.value.copy(isBatterySaverActive = isPowerSave)
        evaluatePriorityAndRules()
        if (isPowerSave && _chargingConfig.value.batterySaverBehavior == ChargingBatterySaverMode.DISABLE_ANIMATION) {
            stopChargingAnimation()
        }
    }

    /**
     * Local Smart Rule Engine & Priority Resolver
     * Resolves active rule and thermal performance profile using strict priority order:
     * 1. Thermal Safety (100)
     * 2. Target Reached (80)
     * 3. Battery Saver (70)
     * 4. Night Charging Mode (60)
     * 5. Visual Schedules (55)
     * 6. Fast / Wireless / USB Charging Type Rules (50/45/40)
     * 7. Default Charging Preset (30)
     * 8. Normal Edge Lighting (10)
     */
    fun evaluatePriorityAndRules() {
        val batteryInfo = _batteryHealthInfo.value
        val protConfig = _protectionConfig.value
        val nightConfig = _nightChargingConfig.value
        val adaptConfig = _adaptiveBrightnessConfig.value
        val isCharging = _sessionState.value.isCharging

        var resolvedRuleTitle = "Default Charging Preset"
        var resolvedPriority = 30
        var resolvedEffectId = _chargingConfig.value.style.id
        var resolvedThermalProfile = protConfig.thermalProfile

        val isThermalElevated = (batteryInfo.temperatureCelsius ?: 0f) >= protConfig.thermalThresholdCelsius ||
                batteryInfo.temperatureState == BatteryTemperatureState.HIGH ||
                currentThermalApiStatus.severity >= ThermalApiStatus.MODERATE.severity

        val isTargetReached = batteryInfo.percentage >= protConfig.smartTarget.percentage
        val isBatterySaver = batteryInfo.isBatterySaverActive
        val isNightActive = isNightModeActive(nightConfig)
        val activeSchedule = getActiveChargingSchedule()

        // 1. Thermal Safety (Priority 100)
        if (protConfig.enableThermalThrottling && isThermalElevated) {
            resolvedRuleTitle = "Thermal Safety Override"
            resolvedPriority = 100
            resolvedThermalProfile = ChargingThermalProfile.THERMAL_SAFE
        }
        // 2. Target Reached (Priority 80)
        else if (isCharging && isTargetReached) {
            resolvedRuleTitle = "Smart Target Reached (${protConfig.smartTarget.percentage}%)"
            resolvedPriority = 80
            resolvedEffectId = protConfig.targetEffect.id
            if (protConfig.targetReachedMode == TargetReachedMode.MINIMAL) {
                resolvedThermalProfile = ChargingThermalProfile.MINIMAL
            }
        }
        // 3. Android Battery Saver (Priority 70)
        else if (isBatterySaver) {
            resolvedRuleTitle = "Android Battery Saver Profile"
            resolvedPriority = 70
            resolvedThermalProfile = ChargingThermalProfile.MINIMAL
        }
        // 4. Night Charging Mode (Priority 60)
        else if (isCharging && isNightActive) {
            resolvedRuleTitle = "Night Charging Mode (Subdued)"
            resolvedPriority = 60
            resolvedEffectId = nightConfig.presetEffect
            resolvedThermalProfile = ChargingThermalProfile.BALANCED
        }
        // 5. Visual Schedules (Priority 55)
        else if (isCharging && activeSchedule != null) {
            resolvedRuleTitle = "Scheduled: ${activeSchedule.title}"
            resolvedPriority = 55
            resolvedEffectId = activeSchedule.effectId
        }
        // 6. Charging Type Rules (Priority 50 - 40)
        else if (isCharging) {
            when {
                batteryInfo.speedTier == ChargingSpeedTier.FAST || batteryInfo.speedTier == ChargingSpeedTier.VERY_FAST -> {
                    resolvedRuleTitle = "Fast / Turbo Charging Mode"
                    resolvedPriority = 50
                }
                batteryInfo.plugType == ChargingPlugType.WIRELESS -> {
                    resolvedRuleTitle = "Wireless Charging Ambient"
                    resolvedPriority = 45
                }
                batteryInfo.plugType == ChargingPlugType.USB -> {
                    resolvedRuleTitle = "Standard USB Charging"
                    resolvedPriority = 40
                }
            }
        }

        _activeThermalProfile.value = resolvedThermalProfile

        // Calculate Adaptive Brightness Factor
        var brightnessFactor = 1.0f
        if (adaptConfig.enabled) {
            if (adaptConfig.scaleWithBattery) {
                // As battery gets full, soften glow slightly (e.g. from 1.0 down to 0.75)
                brightnessFactor *= (1.0f - (batteryInfo.percentage / 100f) * 0.25f)
            }
            if (adaptConfig.scaleWithThermals && isThermalElevated) {
                // Lower brightness when warm
                brightnessFactor *= 0.65f
            }
            if (isNightActive) {
                brightnessFactor *= 0.50f
            }
            brightnessFactor = brightnessFactor.coerceIn(adaptConfig.minBrightnessFactor, 1.0f)
        }
        _adaptiveBrightnessFactor.value = brightnessFactor

        _activeRuleDiagnostic.value = ActiveRuleDiagnostic(
            activeRuleTitle = resolvedRuleTitle,
            priority = resolvedPriority,
            isCharging = isCharging,
            batteryLevel = batteryInfo.percentage,
            temperatureCelsius = batteryInfo.temperatureCelsius,
            thermalStatus = currentThermalApiStatus.label,
            activePresetTitle = resolvedEffectId,
            isRendererRunning = _isChargingActive.value,
            realFps = resolvedThermalProfile.targetFps.toFloat(),
            stateMachinePhase = _stateMachinePhase.value,
            isDebouncing = false
        )
    }

    private fun isNightModeActive(config: NightChargingConfig): Boolean {
        if (!config.enabled) return false
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_WEEK)
        if (!config.daysOfWeek.contains(currentDay)) return false

        val currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val startMinutes = config.startHour * 60 + config.startMinute
        val endMinutes = config.endHour * 60 + config.endMinute

        return if (startMinutes < endMinutes) {
            currentMinutes in startMinutes until endMinutes
        } else {
            // Over midnight (e.g. 22:00 -> 07:00)
            currentMinutes >= startMinutes || currentMinutes < endMinutes
        }
    }

    private fun getActiveChargingSchedule(): com.example.model.ChargingVisualSchedule? {
        val schedules = healthRepository.chargingSchedules.value
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_WEEK) // 1=Sun, 2=Mon...
        val isWeekend = (currentDay == Calendar.SATURDAY || currentDay == Calendar.SUNDAY)
        val currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

        for (s in schedules) {
            if (!s.enabled) continue
            val matchesDay = when (s.daysMode) {
                ScheduleDaysMode.EVERY_DAY -> true
                ScheduleDaysMode.WEEKDAYS -> !isWeekend
                ScheduleDaysMode.WEEKENDS -> isWeekend
                ScheduleDaysMode.CUSTOM -> s.customDays.contains(currentDay)
            }
            if (!matchesDay) continue

            val startMinutes = s.startHour * 60 + s.startMinute
            val endMinutes = s.endHour * 60 + s.endMinute
            val matchesTime = if (startMinutes < endMinutes) {
                currentMinutes in startMinutes until endMinutes
            } else {
                currentMinutes >= startMinutes || currentMinutes < endMinutes
            }

            if (matchesTime) return s
        }
        return null
    }

    fun startChargingAnimation(forcedForPreview: Boolean = false) {
        val config = _chargingConfig.value
        if (!config.isEnabled && !forcedForPreview) return

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (powerManager?.isPowerSaveMode == true && config.batterySaverBehavior == ChargingBatterySaverMode.DISABLE_ANIMATION && !forcedForPreview) {
            return
        }

        _isChargingActive.value = true
        _sessionState.value = _sessionState.value.copy(
            isCharging = true,
            sessionStartTime = System.currentTimeMillis()
        )

        if (PermissionUtils.hasOverlayPermission(context)) {
            PermissionUtils.startService(context)
        }

        durationTimeoutJob?.cancel()
        if (config.duration != ChargingDuration.CONTINUOUS && !forcedForPreview) {
            durationTimeoutJob = scope.launch {
                delay(config.duration.seconds * 1000L)
                stopChargingAnimation()
            }
        }
    }

    fun stopChargingAnimation() {
        durationTimeoutJob?.cancel()
        _isChargingActive.value = false
        _sessionState.value = _sessionState.value.copy(isCharging = false)
        evaluatePriorityAndRules()
    }

    fun triggerFullBatteryCelebration() {
        _fullBatteryCelebrationTrigger.value = true
        if (_chargingConfig.value.isSoundAlertsEnabled && _chargingConfig.value.isBatteryFullAlarmEnabled) {
            ChargingAudioEngine.getInstance(context).playFullBatteryAlert(_chargingConfig.value.soundVolumePercent)
        }
        scope.launch {
            delay(4000)
            _fullBatteryCelebrationTrigger.value = false
        }
    }

    fun triggerTargetReachedCelebration() {
        _targetReachedTrigger.value = true
        scope.launch {
            delay(4500)
            _targetReachedTrigger.value = false
        }
    }

    // Simulation methods for testing & preview sandbox
    fun simulatePlugEvent(plugged: Boolean, level: Int = 67, type: ChargingPlugType = ChargingPlugType.AC) {
        if (plugged) {
            sessionStartTimeMs = System.currentTimeMillis()
            sessionStartBatteryPct = level
            sessionMaxTemp = 32.5f
            hasTriggeredSmartTargetThisSession = false
            hasTriggeredFullAlertThisSession = false

            _sessionState.value = _sessionState.value.copy(
                isCharging = true,
                phase = ChargingSessionPhase.CHARGER_CONNECTED,
                batteryLevel = level,
                plugType = type,
                chargingSpeed = ChargingSpeedTier.FAST,
                estimatedMinutesRemaining = 42,
                sessionStartTime = System.currentTimeMillis()
            )
            _batteryHealthInfo.value = _batteryHealthInfo.value.copy(
                percentage = level,
                status = BatteryStatus.CHARGING,
                plugType = type,
                speedTier = ChargingSpeedTier.FAST
            )
            _stateMachinePhase.value = ChargingStateMachinePhase.CONNECTED
            _connectionBurstTrigger.value = true
            evaluatePriorityAndRules()
            startChargingAnimation(forcedForPreview = true)
        } else {
            finalizeSessionSummary()
            _sessionState.value = _sessionState.value.copy(
                isCharging = false,
                phase = ChargingSessionPhase.CHARGER_DISCONNECTED,
                estimatedMinutesRemaining = null
            )
            _batteryHealthInfo.value = _batteryHealthInfo.value.copy(
                status = BatteryStatus.DISCHARGING,
                plugType = ChargingPlugType.UNKNOWN
            )
            _stateMachinePhase.value = ChargingStateMachinePhase.IDLE
            stopChargingAnimation()
            evaluatePriorityAndRules()
        }
    }

    fun simulateBatteryLevel(level: Int) {
        val prev = _sessionState.value
        val isFull = level >= 100
        val target = _protectionConfig.value.smartTarget.percentage
        val phase = when {
            !prev.isCharging -> ChargingSessionPhase.IDLE
            isFull -> ChargingSessionPhase.FULL
            level >= _chargingConfig.value.nearFullThreshold.percentage -> ChargingSessionPhase.NEAR_FULL
            else -> ChargingSessionPhase.CHARGING
        }
        _sessionState.value = prev.copy(
            batteryLevel = level.coerceIn(0, 100),
            phase = phase,
            isFull = isFull
        )
        _batteryHealthInfo.value = _batteryHealthInfo.value.copy(
            percentage = level.coerceIn(0, 100),
            status = if (prev.isCharging) (if (isFull) BatteryStatus.FULL else BatteryStatus.CHARGING) else BatteryStatus.DISCHARGING
        )

        if (level >= target && !hasTriggeredSmartTargetThisSession && prev.isCharging) {
            hasTriggeredSmartTargetThisSession = true
            triggerTargetReachedCelebration()
            notificationManager.notifyTargetReached(level, target, _smartNotificationConfig.value)
        }

        if (level >= _chargingConfig.value.fullBatteryThreshold.percentage && !hasTriggeredFullAlertThisSession) {
            hasTriggeredFullAlertThisSession = true
            triggerFullBatteryCelebration()
            notificationManager.notifyChargingCompleted(_smartNotificationConfig.value)
        }

        evaluatePriorityAndRules()
    }

    fun simulateTemperature(celsius: Float) {
        val state = BatteryTemperatureState.fromCelsius(celsius)
        val isThrottled = state == BatteryTemperatureState.HIGH
        _batteryHealthInfo.value = _batteryHealthInfo.value.copy(
            temperatureCelsius = celsius,
            temperatureState = state,
            isThermallyThrottled = isThrottled
        )
        _sessionState.value = _sessionState.value.copy(
            temperatureCelsius = celsius,
            isThermallyConstrained = isThrottled
        )
        if (celsius > sessionMaxTemp) {
            sessionMaxTemp = celsius
        }
        evaluatePriorityAndRules()
    }

    fun simulateThermalApiStatus(status: ThermalApiStatus) {
        currentThermalApiStatus = status
        _batteryHealthInfo.value = _batteryHealthInfo.value.copy(thermalApiStatus = status)
        evaluatePriorityAndRules()
    }

    fun testTargetNotification() {
        notificationManager.notifyTargetReached(85, 85, _smartNotificationConfig.value.copy(cooldownMinutes = 0))
    }

    fun testInterruptedNotification() {
        notificationManager.notifyChargingInterrupted(72, _smartNotificationConfig.value.copy(cooldownMinutes = 0))
    }

    fun testHighTempNotification() {
        notificationManager.notifyHighTemperature(42.5f, _smartNotificationConfig.value.copy(cooldownMinutes = 0))
        if (_chargingConfig.value.isSoundAlertsEnabled && _chargingConfig.value.isHighTempVoiceWarningEnabled) {
            ChargingAudioEngine.getInstance(context).playHighTempWarning(_chargingConfig.value.soundVolumePercent)
        }
    }

    fun playTestChargingSound(theme: ChargingSoundTheme) {
        ChargingAudioEngine.getInstance(context).playChargingPlugSound(theme, _chargingConfig.value.soundVolumePercent)
    }

    fun playTestFullBatteryAlarm() {
        ChargingAudioEngine.getInstance(context).playFullBatteryAlert(_chargingConfig.value.soundVolumePercent)
    }

    fun playTestHighTempWarning() {
        ChargingAudioEngine.getInstance(context).playHighTempWarning(_chargingConfig.value.soundVolumePercent)
    }
}
