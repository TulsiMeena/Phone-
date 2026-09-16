package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.EdgeLightingConfig
import com.example.ui.MainViewModel
import com.example.ui.ScreenState
import com.example.ui.screens.AodScreen
import com.example.ui.screens.BatteryHealthScreen
import com.example.ui.screens.ChargingAnimationScreen
import com.example.ui.screens.EffectSelectorScreen
import com.example.ui.screens.GradientEditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveWallpaperScreen
import com.example.ui.screens.PhotoParallaxScreen
import com.example.ui.screens.PreviewScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartTriggersScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.PermissionUtils

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val lifecycleOwner = LocalLifecycleOwner.current

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            viewModel.checkPermission()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                    }
                }

                val currentScreen by viewModel.currentScreen.collectAsState()
                val config by viewModel.config.collectAsState()
                val customGradients by viewModel.customGradients.collectAsState()
                val userPresets by viewModel.userPresets.collectAsState()
                val hasOverlayPermission by viewModel.hasOverlayPermission.collectAsState()
                val showPermissionDialog by viewModel.showPermissionDialog.collectAsState()
                val hasNotificationPermission by viewModel.hasNotificationPermission.collectAsState()
                val performanceMetrics by viewModel.livePerformanceMetrics.collectAsState()
                val triggersConfig by viewModel.triggersConfig.collectAsState()
                val activeTriggerSession by viewModel.activeTriggerSession.collectAsState()
                val triggerLogs by viewModel.triggerLogs.collectAsState()
                val chargingConfig by viewModel.chargingConfig.collectAsState()
                val chargingSessionState by viewModel.chargingSessionState.collectAsState()
                val customChargingPresets by viewModel.customChargingPresets.collectAsState()
                val batteryHealthInfo by viewModel.batteryHealthInfo.collectAsState()
                val protectionConfig by viewModel.protectionConfig.collectAsState()
                val nightChargingConfig by viewModel.nightChargingConfig.collectAsState()
                val adaptiveBrightnessConfig by viewModel.adaptiveBrightnessConfig.collectAsState()
                val smartNotificationConfig by viewModel.smartNotificationConfig.collectAsState()
                val chargingSchedules by viewModel.chargingSchedules.collectAsState()
                val smartRules by viewModel.smartRules.collectAsState()
                val activeRuleDiagnostic by viewModel.activeRuleDiagnostic.collectAsState()
                val stateMachinePhase by viewModel.stateMachinePhase.collectAsState()
                val chargingHistory by viewModel.chargingHistory.collectAsState()
                val wallpaperConfig by viewModel.wallpaperConfig.collectAsState()
                val customWallpaperProfiles by viewModel.customWallpaperProfiles.collectAsState()
                val recentlyUsedWallpaperIds by viewModel.recentlyUsedWallpaperIds.collectAsState()
                val wallpaperDiagnostics by viewModel.wallpaperDiagnostics.collectAsState()
                val aodConfig by viewModel.aodConfig.collectAsState()
                val launcherConfig by viewModel.launcherConfig.collectAsState()

                // Intercept hardware back button when in sub-screens
                BackHandler(enabled = currentScreen != ScreenState.HOME) {
                    when (currentScreen) {
                        ScreenState.GRADIENT_EDITOR -> viewModel.navigateTo(ScreenState.SETTINGS)
                        else -> viewModel.navigateTo(ScreenState.HOME)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF070A0F)
                ) {
                    when (currentScreen) {
                        ScreenState.HOME -> {
                            HomeScreen(
                                config = config,
                                hasOverlayPermission = hasOverlayPermission,
                                showPermissionDialog = showPermissionDialog,
                                onDismissPermissionDialog = {
                                    viewModel.dismissPermissionDialog()
                                },
                                performanceMetrics = performanceMetrics,
                                customGradients = customGradients,
                                onToggleEdgeLighting = { enabled ->
                                    viewModel.toggleEdgeLighting(enabled)
                                },
                                onRequestPermission = {
                                    PermissionUtils.requestOverlayPermission(this@MainActivity)
                                },
                                onApplyAndStartService = {
                                    viewModel.applyAndStartService()
                                },
                                onTestScreenFlare = {
                                    viewModel.testScreenFlare()
                                },
                                onOpenEffectSelector = {
                                    viewModel.navigateTo(ScreenState.EFFECT_SELECTOR)
                                },
                                onOpenSettings = {
                                    viewModel.navigateTo(ScreenState.SETTINGS)
                                },
                                onOpenGradientEditor = {
                                    viewModel.navigateTo(ScreenState.GRADIENT_EDITOR)
                                },
                                onOpenPreview = {
                                    viewModel.navigateTo(ScreenState.PREVIEW)
                                },
                                onOpenSmartTriggers = {
                                    viewModel.navigateTo(ScreenState.SMART_TRIGGERS)
                                },
                                onOpenChargingAnimation = {
                                    viewModel.navigateTo(ScreenState.CHARGING_ANIMATION)
                                },
                                onOpenBatteryHealth = {
                                    viewModel.navigateTo(ScreenState.BATTERY_HEALTH)
                                },
                                onOpenLiveWallpaper = {
                                    viewModel.navigateTo(ScreenState.LIVE_WALLPAPER)
                                },
                                onOpenAod = {
                                    viewModel.navigateTo(ScreenState.AMOLED_AOD)
                                },
                                onOpenPhotoParallax = {
                                    viewModel.navigateTo(ScreenState.PHOTO_PARALLAX_CREATOR)
                                },
                                onOpenCircularLauncher = {
                                    viewModel.navigateTo(ScreenState.CIRCULAR_LAUNCHER)
                                },
                                onSelectEffect = { effect ->
                                    viewModel.setEffectType(effect)
                                },
                                onApplyPreset = { preset ->
                                    viewModel.applyPreset(preset)
                                }
                            )
                        }

                        ScreenState.CHARGING_ANIMATION -> {
                            ChargingAnimationScreen(
                                config = chargingConfig,
                                sessionState = chargingSessionState,
                                hasOverlayPermission = hasOverlayPermission,
                                customPresets = customChargingPresets,
                                protectionConfig = protectionConfig,
                                nightChargingConfig = nightChargingConfig,
                                adaptiveBrightnessConfig = adaptiveBrightnessConfig,
                                smartNotificationConfig = smartNotificationConfig,
                                chargingSchedules = chargingSchedules,
                                smartRules = smartRules,
                                activeRuleDiagnostic = activeRuleDiagnostic,
                                stateMachinePhase = stateMachinePhase,
                                batteryHealthInfo = batteryHealthInfo,
                                onUpdateConfig = { newConfig ->
                                    viewModel.updateChargingConfig(newConfig)
                                },
                                onUpdateProtectionConfig = { newConfig ->
                                    viewModel.updateProtectionConfig(newConfig)
                                },
                                onUpdateNightChargingConfig = { newConfig ->
                                    viewModel.updateNightChargingConfig(newConfig)
                                },
                                onUpdateAdaptiveBrightnessConfig = { newConfig ->
                                    viewModel.updateAdaptiveBrightnessConfig(newConfig)
                                },
                                onUpdateSmartNotificationConfig = { newConfig ->
                                    viewModel.updateSmartNotificationConfig(newConfig)
                                },
                                onUpdateChargingSchedules = { schedules ->
                                    viewModel.updateChargingSchedules(schedules)
                                },
                                onUpdateSmartRules = { rules ->
                                    viewModel.updateSmartRules(rules)
                                },
                                onSaveCustomPreset = { preset ->
                                    viewModel.saveCustomChargingPreset(preset)
                                },
                                onDeleteCustomPreset = { presetId ->
                                    viewModel.deleteCustomChargingPreset(presetId)
                                },
                                onDuplicateCustomPreset = { preset ->
                                    viewModel.duplicateCustomChargingPreset(preset)
                                },
                                onToggleFavoritePreset = { presetId ->
                                    viewModel.toggleFavoriteChargingPreset(presetId)
                                },
                                onSimulatePlug = { isPlugged ->
                                    viewModel.simulateChargingPlug(isPlugged)
                                },
                                onSimulateBattery = { level ->
                                    viewModel.simulateChargingBatteryLevel(level)
                                },
                                onSimulateTemperature = { temp ->
                                    viewModel.simulateBatteryTemperature(temp)
                                },
                                onSimulateThermalStatus = { status ->
                                    viewModel.simulateThermalApiStatus(status)
                                },
                                onTestFullBattery = {
                                    viewModel.triggerChargingCelebration()
                                },
                                onTestTargetCelebration = {
                                    viewModel.triggerTargetReachedCelebration()
                                },
                                onTestTargetNotification = {
                                    viewModel.testTargetNotification()
                                },
                                onTestInterruptedNotification = {
                                    viewModel.testInterruptedNotification()
                                },
                                onTestHighTempNotification = {
                                    viewModel.testHighTempNotification()
                                },
                                onRequestOverlayPermission = {
                                    PermissionUtils.requestOverlayPermission(this@MainActivity)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.SMART_TRIGGERS -> {
                            SmartTriggersScreen(
                                triggersConfig = triggersConfig,
                                activeSession = activeTriggerSession,
                                triggerLogs = triggerLogs,
                                hasNotificationPermission = hasNotificationPermission,
                                hasOverlayPermission = hasOverlayPermission,
                                onUpdateConfig = { updatedConfig ->
                                    viewModel.updateTriggersConfig(updatedConfig)
                                },
                                onRequestNotificationPermission = {
                                    PermissionUtils.openNotificationListenerSettings(this@MainActivity)
                                },
                                onRequestOverlayPermission = {
                                    PermissionUtils.requestOverlayPermission(this@MainActivity)
                                },
                                onTestNotification = {
                                    viewModel.testNotificationTrigger()
                                },
                                onTestCall = {
                                    viewModel.testCallTrigger()
                                },
                                onStopActiveTest = {
                                    viewModel.stopActiveTest()
                                },
                                onTestCharging = {
                                    viewModel.testChargingTrigger()
                                },
                                onTestLowBattery = {
                                    viewModel.testLowBatteryTrigger()
                                },
                                onTestScreenOn = {
                                    viewModel.testScreenOnTrigger()
                                },
                                onExecuteRule = { rule ->
                                    viewModel.executeTriggerRule(rule)
                                },
                                onClearLogs = {
                                    viewModel.clearTriggerLogs()
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.EFFECT_SELECTOR -> {
                            EffectSelectorScreen(
                                config = config,
                                onSelectEffect = { effect ->
                                    viewModel.setEffectType(effect)
                                    viewModel.navigateTo(ScreenState.HOME)
                                },
                                onToggleFavorite = { id ->
                                    viewModel.toggleFavorite(id)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.SETTINGS -> {
                            SettingsScreen(
                                config = config,
                                customGradients = customGradients,
                                userPresets = userPresets,
                                onConfigChange = { updatedConfig ->
                                    viewModel.updateFullConfig(updatedConfig)
                                },
                                onOpenGradientEditor = {
                                    viewModel.navigateTo(ScreenState.GRADIENT_EDITOR)
                                },
                                onSaveUserPreset = { preset ->
                                    viewModel.saveUserPreset(preset)
                                },
                                onDeleteUserPreset = { id ->
                                    viewModel.deleteUserPreset(id)
                                },
                                onDuplicatePreset = { preset ->
                                    viewModel.duplicatePreset(preset)
                                },
                                onExportPresets = {
                                    viewModel.exportPresetsJson()
                                },
                                onImportPresets = { json ->
                                    viewModel.importPresetsJson(json)
                                },
                                onOpenSmartTriggers = {
                                    viewModel.navigateTo(ScreenState.SMART_TRIGGERS)
                                },
                                onOpenChargingAnimation = {
                                    viewModel.navigateTo(ScreenState.CHARGING_ANIMATION)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.GRADIENT_EDITOR -> {
                            GradientEditorScreen(
                                currentGradientId = config.activeGradientId,
                                customGradients = customGradients,
                                onApplyGradient = { gradient ->
                                    viewModel.setActiveGradient(gradient.id)
                                    viewModel.saveCustomGradient(gradient)
                                },
                                onSaveGradient = { gradient ->
                                    viewModel.saveCustomGradient(gradient)
                                },
                                onDeleteGradient = { id ->
                                    viewModel.deleteCustomGradient(id)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.SETTINGS)
                                }
                            )
                        }

                        ScreenState.PREVIEW -> {
                            PreviewScreen(
                                config = config,
                                customGradients = customGradients,
                                onConfigChange = { newConfig ->
                                    viewModel.setEffectType(newConfig.effectType)
                                    viewModel.setColor(newConfig.colorHex)
                                    viewModel.setBrightness(newConfig.brightness)
                                    viewModel.setSpeed(newConfig.speed)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.BATTERY_HEALTH -> {
                            BatteryHealthScreen(
                                healthInfo = batteryHealthInfo,
                                protectionConfig = protectionConfig,
                                chargingHistory = chargingHistory,
                                onUpdateProtectionConfig = { newConfig ->
                                    viewModel.updateProtectionConfig(newConfig)
                                },
                                onClearHistory = {
                                    viewModel.clearChargingHistory()
                                },
                                onResetInsights = {
                                    viewModel.resetBatteryInsights()
                                },
                                onExportJson = {
                                    viewModel.exportHistoryAsJson()
                                },
                                onExportCsv = {
                                    viewModel.exportHistoryAsCsv()
                                },
                                onTestTargetCelebration = {
                                    viewModel.triggerTargetReachedCelebration()
                                },
                                onSimulateBatteryLevel = { level ->
                                    viewModel.simulateChargingBatteryLevel(level)
                                },
                                onSimulateTemperature = { temp ->
                                    viewModel.simulateBatteryTemperature(temp)
                                },
                                onSimulatePlug = { plugged ->
                                    viewModel.simulateChargingPlug(plugged)
                                },
                                onNavigateBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.LIVE_WALLPAPER -> {
                            LiveWallpaperScreen(
                                config = wallpaperConfig,
                                customProfiles = customWallpaperProfiles,
                                recentlyUsedIds = recentlyUsedWallpaperIds,
                                diagnostics = wallpaperDiagnostics,
                                onUpdateConfig = { newConfig ->
                                    viewModel.updateWallpaperConfig(newConfig)
                                },
                                onSaveCustomProfile = { profile ->
                                    viewModel.saveCustomWallpaperProfile(profile)
                                },
                                onDeleteCustomProfile = { profileId ->
                                    viewModel.deleteCustomWallpaperProfile(profileId)
                                },
                                onDuplicateCustomProfile = { profile ->
                                    viewModel.duplicateCustomWallpaperProfile(profile)
                                },
                                onToggleFavoriteProfile = { profileId ->
                                    viewModel.toggleFavoriteWallpaperProfile(profileId)
                                },
                                onResetWallpaperSettings = {
                                    viewModel.resetWallpaperSettings()
                                },
                                onNavigateBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.AMOLED_AOD -> {
                            AodScreen(
                                config = aodConfig,
                                onConfigChange = { updated ->
                                    viewModel.updateAodConfig(updated)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.PHOTO_PARALLAX_CREATOR -> {
                            PhotoParallaxScreen(
                                config = wallpaperConfig,
                                onConfigChange = { updated ->
                                    viewModel.updateWallpaperConfig(updated)
                                },
                                onApplyToWallpaper = {
                                    viewModel.updateWallpaperConfig(wallpaperConfig)
                                    viewModel.navigateTo(ScreenState.LIVE_WALLPAPER)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }

                        ScreenState.CIRCULAR_LAUNCHER -> {
                            com.example.launcher.ui.CircularLauncherScreen(
                                config = launcherConfig,
                                onUpdateConfig = { updated ->
                                    viewModel.updateLauncherConfig(updated)
                                },
                                onToggleFavorite = { pkg ->
                                    viewModel.toggleLauncherFavorite(pkg)
                                },
                                onBack = {
                                    viewModel.navigateTo(ScreenState.HOME)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
