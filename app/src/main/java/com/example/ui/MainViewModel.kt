package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EdgeLightingPreferences
import com.example.engine.PerformanceMetrics
import com.example.model.AnimationEasing
import com.example.model.AnimationLoopMode
import com.example.model.ColorMode
import com.example.model.CornerStyle
import com.example.model.CustomGradient
import com.example.model.Direction
import com.example.model.EdgeLightingConfig
import com.example.model.EdgeLightingPreset
import com.example.model.EdgeMargins
import com.example.model.EdgePosition
import com.example.model.EdgeSelection
import com.example.model.EffectType
import com.example.model.GlowFalloff
import com.example.model.GlowPreset
import com.example.model.GradientType
import com.example.model.IndividualEdgesConfig
import com.example.model.PerEdgeColors
import com.example.model.PerformanceMode
import com.example.model.SpeedPreset
import com.example.model.ThicknessPreset
import com.example.util.PermissionUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ScreenState {
    HOME,
    EFFECT_SELECTOR,
    SETTINGS,
    GRADIENT_EDITOR,
    PREVIEW,
    SMART_TRIGGERS,
    CHARGING_ANIMATION,
    BATTERY_HEALTH,
    LIVE_WALLPAPER,
    AMOLED_AOD,
    PHOTO_PARALLAX_CREATOR,
    CIRCULAR_LAUNCHER
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = EdgeLightingPreferences.getInstance(application)
    private val wallpaperPreferences = com.example.wallpaper.data.WallpaperPreferences.getInstance(application)
    private val launcherPreferences = com.example.launcher.data.CircularLauncherPreferences.getInstance(application)
    private val triggerManager = com.example.trigger.TriggerManager.getInstance(application)
    private val chargingManager = com.example.charging.ChargingManager.getInstance(application)
    private val healthRepository = com.example.charging.BatteryHealthRepository.getInstance(application)

    val launcherConfig: StateFlow<com.example.launcher.model.CircularLauncherConfig> = launcherPreferences.configFlow

    val wallpaperConfig: StateFlow<com.example.wallpaper.model.WallpaperConfig> = wallpaperPreferences.configFlow
    val customWallpaperProfiles: StateFlow<List<com.example.wallpaper.model.CustomWallpaperProfile>> = wallpaperPreferences.customProfilesFlow
    val recentlyUsedWallpaperIds: StateFlow<List<String>> = wallpaperPreferences.recentlyUsedFlow
    val wallpaperColorPalettes: StateFlow<List<com.example.wallpaper.model.ColorPalette>> = wallpaperPreferences.palettesFlow
    val wallpaperDiagnostics = MutableStateFlow(com.example.wallpaper.model.WallpaperDiagnosticInfo(isServiceActive = true))

    val chargingConfig: StateFlow<com.example.model.ChargingAnimationConfig> = chargingManager.chargingConfig
    val chargingSessionState: StateFlow<com.example.model.ChargingSessionState> = chargingManager.sessionState
    val isChargingActive: StateFlow<Boolean> = chargingManager.isChargingActive
    val batteryHealthInfo: StateFlow<com.example.model.BatteryHealthInfo> = chargingManager.batteryHealthInfo
    val protectionConfig: StateFlow<com.example.model.BatteryProtectionConfig> = chargingManager.protectionConfig
    val nightChargingConfig: StateFlow<com.example.model.NightChargingConfig> = chargingManager.nightChargingConfig
    val adaptiveBrightnessConfig: StateFlow<com.example.model.AdaptiveBrightnessConfig> = chargingManager.adaptiveBrightnessConfig
    val smartNotificationConfig: StateFlow<com.example.model.SmartNotificationConfig> = chargingManager.smartNotificationConfig
    val chargingSchedules: StateFlow<List<com.example.model.ChargingVisualSchedule>> = healthRepository.chargingSchedules
    val smartRules: StateFlow<List<com.example.model.SmartRuleItem>> = healthRepository.smartRules
    val activeRuleDiagnostic: StateFlow<com.example.model.ActiveRuleDiagnostic> = chargingManager.activeRuleDiagnostic
    val stateMachinePhase: StateFlow<com.example.model.ChargingStateMachinePhase> = chargingManager.stateMachinePhase
    val connectionBurstTrigger: StateFlow<Boolean> = chargingManager.connectionBurstTrigger
    val targetReachedTrigger: StateFlow<Boolean> = chargingManager.targetReachedTrigger
    val fullBatteryCelebrationTrigger: StateFlow<Boolean> = chargingManager.fullBatteryCelebrationTrigger
    val adaptiveBrightnessFactor: StateFlow<Float> = chargingManager.adaptiveBrightnessFactor
    val activeThermalProfile: StateFlow<com.example.model.ChargingThermalProfile> = chargingManager.activeThermalProfile
    val chargingHistory: StateFlow<List<com.example.model.ChargingSessionSummary>> = healthRepository.chargingHistory

    val triggersConfig: StateFlow<com.example.model.SmartTriggersConfig> = triggerManager.triggersConfig
    val activeTriggerSession: StateFlow<com.example.trigger.ActiveTriggerSession?> = triggerManager.activeSession
    val triggerLogs: StateFlow<List<com.example.model.TriggerLogItem>> = triggerManager.triggerLogs

    private val _aodConfig = MutableStateFlow(com.example.model.AodConfig())
    val aodConfig: StateFlow<com.example.model.AodConfig> = _aodConfig.asStateFlow()

    val config: StateFlow<EdgeLightingConfig> = preferences.configFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = preferences.getConfig()
        )

    val customGradients: StateFlow<List<CustomGradient>> = preferences.customGradientsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = preferences.customGradientsFlow.value
        )

    val userPresets: StateFlow<List<EdgeLightingPreset>> = preferences.userPresetsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = preferences.userPresetsFlow.value
        )

    val customChargingPresets: StateFlow<List<com.example.model.CustomChargingPreset>> = preferences.customChargingPresetsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = preferences.customChargingPresetsFlow.value
        )

    private val _hasOverlayPermission = MutableStateFlow(PermissionUtils.hasOverlayPermission(application))
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

    private val _hasNotificationPermission = MutableStateFlow(PermissionUtils.hasNotificationListenerPermission(application))
    val hasNotificationPermission: StateFlow<Boolean> = _hasNotificationPermission.asStateFlow()

    private val _showPermissionDialog = MutableStateFlow(false)
    val showPermissionDialog: StateFlow<Boolean> = _showPermissionDialog.asStateFlow()

    private val _currentScreen = MutableStateFlow(ScreenState.HOME)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    private val _livePerformanceMetrics = MutableStateFlow(PerformanceMetrics())
    val livePerformanceMetrics: StateFlow<PerformanceMetrics> = _livePerformanceMetrics.asStateFlow()

    init {
        checkPermission()
        startMetricsCollector()
    }

    fun checkPermission() {
        val app = getApplication<Application>()
        val overlay = PermissionUtils.hasOverlayPermission(app)
        val notif = PermissionUtils.hasNotificationListenerPermission(app)
        _hasOverlayPermission.value = overlay
        _hasNotificationPermission.value = notif

        // If overlay permission is granted and edge lighting is enabled in preferences, ensure service is running
        if (overlay && preferences.getConfig().isEnabled) {
            PermissionUtils.startService(app)
        }
    }

    fun dismissPermissionDialog() {
        _showPermissionDialog.value = false
    }

    fun showPermissionPrompt() {
        _showPermissionDialog.value = true
    }

    fun navigateTo(screen: ScreenState) {
        _currentScreen.value = screen
    }

    fun toggleEdgeLighting(enabled: Boolean) {
        val app = getApplication<Application>()
        if (enabled) {
            if (PermissionUtils.hasOverlayPermission(app)) {
                preferences.setEnabled(true)
                PermissionUtils.startService(app)
            } else {
                _hasOverlayPermission.value = false
                preferences.setEnabled(true) // Mark as intended
                _showPermissionDialog.value = true
            }
        } else {
            preferences.setEnabled(false)
            PermissionUtils.stopService(app)
        }
    }

    fun applyAndStartService() {
        val app = getApplication<Application>()
        if (PermissionUtils.hasOverlayPermission(app)) {
            preferences.setEnabled(true)
            PermissionUtils.startService(app)
        } else {
            _showPermissionDialog.value = true
        }
    }

    fun testScreenFlare() {
        val app = getApplication<Application>()
        if (!PermissionUtils.hasOverlayPermission(app)) {
            _showPermissionDialog.value = true
            return
        }
        triggerManager.triggerTestGlow(durationSec = 5)
    }

    fun updateFullConfig(updatedConfig: EdgeLightingConfig) {
        preferences.updateConfig(updatedConfig)
    }

    fun setEffectType(effectType: EffectType) {
        val current = preferences.getConfig()
        preferences.updateConfig(
            current.copy(
                effectType = effectType,
                colorHex = if (current.colorMode == ColorMode.SINGLE_COLOR && current.colorHex == 0xFF00E5FF) effectType.defaultColorHex else current.colorHex
            )
        )
    }

    fun setColorMode(colorMode: ColorMode) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(colorMode = colorMode))
    }

    fun setColor(colorHex: Long) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(colorHex = colorHex))
    }

    fun setSecondaryColor(colorHex: Long) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(secondaryColorHex = colorHex))
    }

    fun setActiveGradient(gradientId: String?) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(activeGradientId = gradientId, colorMode = ColorMode.GRADIENT))
    }

    fun setGradientType(type: GradientType) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(gradientType = type))
    }

    fun setBrightness(brightness: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(brightness = brightness.coerceIn(0f, 1f)))
    }

    fun setLightingOpacity(opacity: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(lightingOpacity = opacity.coerceIn(0f, 1f)))
    }

    fun setEffectIntensity(intensity: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(effectIntensity = intensity.coerceIn(0f, 1f)))
    }

    fun setThickness(thickness: ThicknessPreset) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(thickness = thickness, customThicknessDp = thickness.dpValue))
    }

    fun setCustomThickness(dp: Float) {
        val current = preferences.getConfig()
        val preset = ThicknessPreset.fromDp(dp)
        preferences.updateConfig(current.copy(customThicknessDp = dp.coerceIn(2f, 36f), thickness = preset))
    }

    fun setGlow(glow: GlowPreset) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(glow = glow, glowIntensity = glow.percentage / 100f))
    }

    fun setGlowIntensity(intensity: Float) {
        val current = preferences.getConfig()
        val preset = GlowPreset.fromPercentage((intensity * 100).toInt())
        preferences.updateConfig(current.copy(glowIntensity = intensity.coerceIn(0f, 1f), glow = preset))
    }

    fun setGlowSpread(spread: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(glowSpread = spread.coerceIn(0.5f, 2.5f)))
    }

    fun setGlowFalloff(falloff: GlowFalloff) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(glowFalloff = falloff))
    }

    fun setSpeed(speed: SpeedPreset) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(speed = speed, customSpeed = speed.multiplier))
    }

    fun setCustomSpeed(speed: Float) {
        val current = preferences.getConfig()
        val preset = SpeedPreset.fromMultiplier(speed)
        preferences.updateConfig(current.copy(customSpeed = speed.coerceIn(0.1f, 5.0f), speed = preset))
    }

    fun setDirection(direction: Direction) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(direction = direction))
    }

    fun setAnimationEasing(easing: AnimationEasing) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(animationEasing = easing))
    }

    fun setAnimationLoopMode(loopMode: AnimationLoopMode) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(animationLoopMode = loopMode))
    }

    fun setCornerStyle(cornerStyle: CornerStyle) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(cornerStyle = cornerStyle))
    }

    fun setCornerRadius(radiusDp: Float, isAuto: Boolean = false) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(cornerRadiusDp = radiusDp, isAutoCornerRadius = isAuto))
    }

    fun setCornerOnly(cornerOnly: Boolean, sizeDp: Float = 48f, lengthPercent: Float = 0.18f) {
        val current = preferences.getConfig()
        preferences.updateConfig(
            current.copy(
                isCornerOnly = cornerOnly,
                cornerSizeDp = sizeDp,
                cornerLengthPercent = lengthPercent
            )
        )
    }

    fun setEdgePosition(position: EdgePosition) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(edgePosition = position))
    }

    fun setMargins(margins: EdgeMargins) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(margins = margins))
    }

    fun setEdgeSelection(selection: EdgeSelection) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(edgeSelection = selection))
    }

    fun setPerEdgeColors(colors: PerEdgeColors) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(perEdgeColors = colors, colorMode = ColorMode.PER_EDGE))
    }

    fun setIndividualEdges(individualEdges: IndividualEdgesConfig) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(individualEdges = individualEdges))
    }

    fun setPerformanceMode(mode: PerformanceMode) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(performanceMode = mode))
    }

    fun setTargetFps(fps: Int) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(targetFps = fps.coerceIn(30, 120)))
    }

    fun setAmoledOptimized(optimized: Boolean) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(isAmoledOptimized = optimized))
    }

    fun toggleFavorite(id: String) {
        preferences.toggleFavorite(id)
    }

    fun applyPreset(preset: EdgeLightingPreset) {
        preferences.applyPreset(preset)
    }

    fun saveCustomGradient(gradient: CustomGradient) {
        preferences.saveCustomGradient(gradient)
    }

    fun deleteCustomGradient(id: String) {
        preferences.deleteCustomGradient(id)
    }

    fun saveUserPreset(preset: EdgeLightingPreset) {
        preferences.saveUserPreset(preset)
    }

    fun duplicatePreset(preset: EdgeLightingPreset): EdgeLightingPreset {
        return preferences.duplicatePreset(preset)
    }

    fun deleteUserPreset(id: String) {
        preferences.deleteUserPreset(id)
    }

    fun exportPresetsJson(): String = preferences.exportPresetsJson()

    fun importPresetsJson(jsonStr: String): Boolean = preferences.importPresetsJson(jsonStr)

    fun updateNeonParameters(pulseIntensity: Float, headLengthPercent: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(
            current.copy(
                neonPulseIntensity = pulseIntensity.coerceIn(0f, 1f),
                neonHeadLengthPercent = headLengthPercent.coerceIn(0.15f, 0.75f)
            )
        )
    }

    fun updateAuroraWaveIntensity(intensity: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(auroraWaveIntensity = intensity.coerceIn(0.1f, 1.0f)))
    }

    fun updateOceanWaveIntensity(intensity: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(oceanWaveIntensity = intensity.coerceIn(0.1f, 1.0f)))
    }

    fun updateCometTailLength(tailPercent: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(cometTailLengthPercent = tailPercent.coerceIn(0.2f, 0.7f)))
    }

    fun updateSparkDensity(density: Float) {
        val current = preferences.getConfig()
        preferences.updateConfig(current.copy(sparkDensity = density.coerceIn(0.1f, 1.0f)))
    }

    fun updateMetrics(metrics: PerformanceMetrics) {
        _livePerformanceMetrics.value = metrics
    }

    fun updateTriggersConfig(updatedConfig: com.example.model.SmartTriggersConfig) {
        triggerManager.updateTriggersConfig(updatedConfig)
    }

    fun testNotificationTrigger() {
        triggerManager.handleNotification("com.whatsapp", isImportant = true)
    }

    fun testCallTrigger() {
        triggerManager.handleIncomingCall("VIP Contact", 0xFF00E676)
    }

    fun stopActiveTest() {
        triggerManager.stopActiveSession(status = "Stopped by User")
    }

    fun testChargingTrigger() {
        triggerManager.handleChargingState(isCharging = true, chargeType = "Fast Wireless")
    }

    fun testLowBatteryTrigger() {
        triggerManager.handleBatteryLevel(12, isCharging = false)
    }

    fun testScreenOnTrigger() {
        triggerManager.handleScreenEvent(com.example.model.TriggerType.SCREEN_ON)
    }

    fun executeTriggerRule(rule: com.example.model.TriggerRule) {
        triggerManager.executeRule(rule)
    }

    fun updateChargingConfig(config: com.example.model.ChargingAnimationConfig) {
        chargingManager.updateConfig(config)
    }

    fun saveCustomChargingPreset(preset: com.example.model.CustomChargingPreset) {
        preferences.saveCustomChargingPreset(preset)
    }

    fun deleteCustomChargingPreset(id: String) {
        preferences.deleteCustomChargingPreset(id)
    }

    fun duplicateCustomChargingPreset(preset: com.example.model.CustomChargingPreset): com.example.model.CustomChargingPreset {
        return preferences.duplicateCustomChargingPreset(preset)
    }

    fun toggleFavoriteChargingPreset(id: String) {
        preferences.toggleFavoriteChargingPreset(id)
    }

    fun simulatePlugEvent(plugged: Boolean, level: Int = 67, type: com.example.model.ChargingPlugType = com.example.model.ChargingPlugType.AC) {
        chargingManager.simulatePlugEvent(plugged, level, type)
    }

    fun simulateChargingPlug(isPlugged: Boolean) {
        chargingManager.simulatePlugEvent(isPlugged)
    }

    fun simulateChargingBatteryLevel(level: Int) {
        chargingManager.simulateBatteryLevel(level)
    }

    fun triggerChargingCelebration() {
        chargingManager.triggerFullBatteryCelebration()
    }

    fun updateProtectionConfig(config: com.example.model.BatteryProtectionConfig) {
        chargingManager.updateProtectionConfig(config)
    }

    fun updateNightChargingConfig(config: com.example.model.NightChargingConfig) {
        chargingManager.updateNightChargingConfig(config)
    }

    fun updateAdaptiveBrightnessConfig(config: com.example.model.AdaptiveBrightnessConfig) {
        chargingManager.updateAdaptiveBrightnessConfig(config)
    }

    fun updateSmartNotificationConfig(config: com.example.model.SmartNotificationConfig) {
        chargingManager.updateSmartNotificationConfig(config)
    }

    fun updateChargingSchedules(schedules: List<com.example.model.ChargingVisualSchedule>) {
        healthRepository.updateChargingSchedules(schedules)
        chargingManager.evaluatePriorityAndRules()
    }

    fun updateSmartRules(rules: List<com.example.model.SmartRuleItem>) {
        healthRepository.updateSmartRules(rules)
        chargingManager.evaluatePriorityAndRules()
    }

    fun simulateThermalApiStatus(status: com.example.model.ThermalApiStatus) {
        chargingManager.simulateThermalApiStatus(status)
    }

    fun testTargetNotification() {
        chargingManager.testTargetNotification()
    }

    fun testInterruptedNotification() {
        chargingManager.testInterruptedNotification()
    }

    fun testHighTempNotification() {
        chargingManager.testHighTempNotification()
    }

    fun clearChargingHistory() {
        healthRepository.clearChargingHistory()
    }

    fun resetBatteryInsights() {
        healthRepository.resetBatteryInsights()
    }

    fun exportHistoryAsJson(): String {
        return healthRepository.exportHistoryAsJson()
    }

    fun exportHistoryAsCsv(): String {
        return healthRepository.exportHistoryAsCsv()
    }

    fun triggerTargetReachedCelebration() {
        chargingManager.triggerTargetReachedCelebration()
    }

    fun simulateBatteryTemperature(celsius: Float) {
        chargingManager.simulateTemperature(celsius)
    }

    fun clearTriggerLogs() {
        triggerManager.clearLogs()
    }

    fun updateWallpaperConfig(config: com.example.wallpaper.model.WallpaperConfig) {
        wallpaperPreferences.updateConfig(config)
    }

    fun saveCustomWallpaperProfile(profile: com.example.wallpaper.model.CustomWallpaperProfile) {
        wallpaperPreferences.saveCustomProfile(profile)
    }

    fun deleteCustomWallpaperProfile(profileId: String) {
        wallpaperPreferences.deleteCustomProfile(profileId)
    }

    fun duplicateCustomWallpaperProfile(profile: com.example.wallpaper.model.CustomWallpaperProfile) {
        wallpaperPreferences.duplicateCustomProfile(profile)
    }

    fun toggleFavoriteWallpaperProfile(profileId: String) {
        wallpaperPreferences.toggleFavoriteProfile(profileId)
    }

    fun saveWallpaperColorPalette(palette: com.example.wallpaper.model.ColorPalette) {
        wallpaperPreferences.saveColorPalette(palette)
    }

    fun deleteWallpaperColorPalette(paletteId: String) {
        wallpaperPreferences.deleteColorPalette(paletteId)
    }

    fun resetWallpaperSettings() {
        wallpaperPreferences.resetWallpaperSettings()
    }

    fun updateAodConfig(config: com.example.model.AodConfig) {
        _aodConfig.value = config
    }

    fun updateCameraNotchConfig(notchConfig: com.example.model.CameraNotchConfig) {
        val current = preferences.getConfig()
        updateFullConfig(current.copy(cameraNotch = notchConfig))
    }

    fun testChargingAudioPlug() {
        chargingManager.playTestChargingSound(com.example.model.ChargingSoundTheme.CYBER_WARP)
    }

    fun testChargingAudioAlarm() {
        chargingManager.playTestFullBatteryAlarm()
    }

    fun updateLauncherConfig(config: com.example.launcher.model.CircularLauncherConfig) {
        launcherPreferences.updateConfig(config)
    }

    fun toggleLauncherFavorite(packageName: String) {
        launcherPreferences.toggleFavorite(packageName)
    }

    private fun startMetricsCollector() {
        viewModelScope.launch {
            while (isActive) {
                delay(1000)
                val runtime = Runtime.getRuntime()
                val usedMemoryMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024f * 1024f)
                val current = _livePerformanceMetrics.value
                _livePerformanceMetrics.value = current.copy(memoryUsageMb = usedMemoryMb)
            }
        }
    }
}
