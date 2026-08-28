package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.PowerOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveRuleDiagnostic
import com.example.model.AdaptiveBrightnessConfig
import com.example.model.BUILT_IN_CHARGING_PRESETS
import com.example.model.BatteryHealthInfo
import com.example.model.BatteryProtectionConfig
import com.example.model.ChargingAnimationConfig
import com.example.model.ChargingAnimationStyle
import com.example.model.ChargingBatterySaverMode
import com.example.model.ChargingColorMode
import com.example.model.ChargingDuration
import com.example.model.ChargingLoopMode
import com.example.model.ChargingPercentagePosition
import com.example.model.ChargingPercentageSize
import com.example.model.ChargingPlugType
import com.example.model.ChargingSessionState
import com.example.model.ChargingStartBehavior
import com.example.model.ChargingStateMachinePhase
import com.example.model.ChargingStopBehavior
import com.example.model.ChargingThermalProfile
import com.example.model.ChargingVisualSchedule
import com.example.model.CustomChargingPreset
import com.example.model.FullBatteryCompletionEffect
import com.example.model.FullBatteryThreshold
import com.example.model.GlowFalloff
import com.example.model.NearFullModeStyle
import com.example.model.NearFullThreshold
import com.example.model.NightChargingConfig
import com.example.model.ScheduleDaysMode
import com.example.model.SmartChargingMode
import com.example.model.SmartChargingTarget
import com.example.model.SmartNotificationConfig
import com.example.model.SmartRuleItem
import com.example.model.TargetColorMode
import com.example.model.TargetReachedEffect
import com.example.model.ThermalApiStatus
import com.example.ui.components.ChargingAnimationPreview
import java.util.UUID

enum class ChargingScreenTab(val title: String, val icon: String) {
    STYLES("Styles & HUD", "🎨"),
    SMART_CENTER("Smart Center", "⚡"),
    AUTOMATION("Automations & Rules", "🤖")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChargingAnimationScreen(
    config: ChargingAnimationConfig,
    sessionState: ChargingSessionState,
    hasOverlayPermission: Boolean,
    onUpdateConfig: (ChargingAnimationConfig) -> Unit,
    onSimulatePlug: (Boolean) -> Unit,
    onSimulateBattery: (Int) -> Unit,
    onTestFullBattery: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onBack: () -> Unit,
    customPresets: List<CustomChargingPreset> = emptyList(),
    protectionConfig: BatteryProtectionConfig = BatteryProtectionConfig(),
    nightChargingConfig: NightChargingConfig = NightChargingConfig(),
    adaptiveBrightnessConfig: AdaptiveBrightnessConfig = AdaptiveBrightnessConfig(),
    smartNotificationConfig: SmartNotificationConfig = SmartNotificationConfig(),
    chargingSchedules: List<ChargingVisualSchedule> = emptyList(),
    smartRules: List<SmartRuleItem> = emptyList(),
    activeRuleDiagnostic: ActiveRuleDiagnostic = ActiveRuleDiagnostic(),
    stateMachinePhase: ChargingStateMachinePhase = ChargingStateMachinePhase.IDLE,
    batteryHealthInfo: BatteryHealthInfo = BatteryHealthInfo(),
    onUpdateProtectionConfig: (BatteryProtectionConfig) -> Unit = {},
    onUpdateNightChargingConfig: (NightChargingConfig) -> Unit = {},
    onUpdateAdaptiveBrightnessConfig: (AdaptiveBrightnessConfig) -> Unit = {},
    onUpdateSmartNotificationConfig: (SmartNotificationConfig) -> Unit = {},
    onUpdateChargingSchedules: (List<ChargingVisualSchedule>) -> Unit = {},
    onUpdateSmartRules: (List<SmartRuleItem>) -> Unit = {},
    onSaveCustomPreset: (CustomChargingPreset) -> Unit = {},
    onDeleteCustomPreset: (String) -> Unit = {},
    onDuplicateCustomPreset: (CustomChargingPreset) -> Unit = {},
    onToggleFavoritePreset: (String) -> Unit = {},
    onSimulatePlugType: (ChargingPlugType) -> Unit = {},
    onSimulateTemperature: (Float) -> Unit = {},
    onSimulateThermalStatus: (ThermalApiStatus) -> Unit = {},
    onTestTargetCelebration: () -> Unit = {},
    onTestTargetNotification: () -> Unit = {},
    onTestInterruptedNotification: () -> Unit = {},
    onTestHighTempNotification: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var selectedTab by remember { mutableStateOf(ChargingScreenTab.STYLES) }
    var simulatedBatteryLevel by remember { mutableIntStateOf(sessionState.batteryLevel) }
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var newPresetName by remember { mutableStateOf("") }

    val presetColors = listOf(
        0xFF00E5FF, // Cyan
        0xFF00E676, // Emerald Green
        0xFFFFD700, // Golden Yellow
        0xFFFF9100, // Solar Orange
        0xFFFF1744, // Laser Red
        0xFF7C4DFF, // Neon Purple
        0xFFFF4081, // Hot Pink
        0xFF00B0FF  // Electric Blue
    )

    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Save Charging Preset", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Save current style, colors, and tuning as a reusable preset:",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newPresetName,
                        onValueChange = { newPresetName = it },
                        label = { Text("Preset Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preset_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPresetName.isNotBlank()) {
                            val newPreset = CustomChargingPreset(
                                id = UUID.randomUUID().toString(),
                                name = newPresetName.trim(),
                                style = config.style,
                                colorMode = config.colorMode,
                                customColorHex = config.customColorHex,
                                secondaryColorHex = config.secondaryColorHex,
                                speedMultiplier = config.speedMultiplier,
                                glowIntensity = config.glowIntensity,
                                thicknessDp = config.thicknessDp,
                                isBuiltIn = false
                            )
                            onSaveCustomPreset(newPreset)
                            newPresetName = ""
                            showSavePresetDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                    modifier = Modifier.testTag("save_preset_confirm_btn")
                ) {
                    Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.7f))
                }
            },
            containerColor = Color(0xFF151D2A)
        )
    }

    Scaffold(
        containerColor = Color(0xFF070A0F),
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("charging_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "⚡ Charging Center",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Smart edge visuals & automated protection",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }

                Surface(
                    color = if (sessionState.isCharging) Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFF1E283C),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (sessionState.isCharging) Color(0xFF00E676) else Color.White.copy(alpha = 0.1f)
                    )
                ) {
                    Text(
                        text = if (sessionState.isCharging) "⚡ ${sessionState.chargingSpeed.label.uppercase()}" else "STANDBY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sessionState.isCharging) Color(0xFF00E676) else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // 2. Interactive Live Animation Preview Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1826)),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(
                        listOf(Color(0xFF00E5FF).copy(alpha = 0.5f), Color(0xFF00E676).copy(alpha = 0.5f))
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ChargingAnimationPreview(
                        config = config,
                        sessionState = sessionState,
                        simulatedBatteryLevel = simulatedBatteryLevel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Live Interactive Simulation Slider & Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Simulate Battery: $simulatedBatteryLevel%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = when {
                                simulatedBatteryLevel >= 100 -> "Full (Gold)"
                                simulatedBatteryLevel >= protectionConfig.smartTarget.percentage -> "Target Reached 🎯"
                                simulatedBatteryLevel >= 80 -> "High (Green)"
                                simulatedBatteryLevel >= 50 -> "Normal (Blue)"
                                simulatedBatteryLevel >= 20 -> "Medium (Orange)"
                                else -> "Low (Red)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF00E5FF)
                        )
                    }

                    Slider(
                        value = simulatedBatteryLevel.toFloat(),
                        onValueChange = {
                            simulatedBatteryLevel = it.toInt()
                            onSimulateBattery(it.toInt())
                        },
                        valueRange = 0f..100f,
                        steps = 99,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF00E5FF),
                            activeTrackColor = Color(0xFF00E5FF),
                            inactiveTrackColor = Color(0xFF1E283C)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("charging_battery_sim_slider")
                    )

                    // Simulation Plug Toolbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                onSimulatePlug(!sessionState.isCharging)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (sessionState.isCharging) Color(0xFFFF5252) else Color(0xFF00E5FF)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("simulate_plug_btn")
                        ) {
                            Icon(
                                imageVector = if (sessionState.isCharging) Icons.Default.PowerOff else Icons.Default.Power,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (sessionState.isCharging) "Disconnect" else "Plug Charger",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                simulatedBatteryLevel = protectionConfig.smartTarget.percentage
                                onSimulateBattery(simulatedBatteryLevel)
                                onTestTargetCelebration()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00E676)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_target_btn")
                        ) {
                            Text("Target ${protectionConfig.smartTarget.percentage}%", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                simulatedBatteryLevel = 100
                                onSimulateBattery(100)
                                onTestFullBattery()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFD700)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("test_full_battery_btn")
                        ) {
                            Text("100% Full 🏆", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }

            // 3. Master Feature Switch: Charging Animation
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Charging Edge Lighting",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Trigger responsive visual flow whenever power connects",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Switch(
                        checked = config.isEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(isEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00E5FF),
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color(0xFF1E2638)
                        ),
                        modifier = Modifier.testTag("charging_master_switch")
                    )
                }
            }

            // 4. Segmented Tab Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0F1726))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ChargingScreenTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF00E5FF) else Color.Transparent)
                            .clickable { selectedTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${tab.icon} ${tab.title}",
                            color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.7f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            // 5. Tab Contents
            when (selectedTab) {
                ChargingScreenTab.STYLES -> {
                    ChargingStylesSection(
                        config = config,
                        customPresets = customPresets,
                        presetColors = presetColors,
                        onUpdateConfig = onUpdateConfig,
                        onSavePresetPrompt = { showSavePresetDialog = true },
                        onDeleteCustomPreset = onDeleteCustomPreset,
                        onToggleFavoritePreset = onToggleFavoritePreset
                    )
                }

                ChargingScreenTab.SMART_CENTER -> {
                    SmartCenterSection(
                        sessionState = sessionState,
                        batteryHealthInfo = batteryHealthInfo,
                        protectionConfig = protectionConfig,
                        nightChargingConfig = nightChargingConfig,
                        adaptiveBrightnessConfig = adaptiveBrightnessConfig,
                        onUpdateProtectionConfig = onUpdateProtectionConfig,
                        onUpdateNightChargingConfig = onUpdateNightChargingConfig,
                        onUpdateAdaptiveBrightnessConfig = onUpdateAdaptiveBrightnessConfig,
                        onTestTargetCelebration = onTestTargetCelebration,
                        onSimulateTemperature = onSimulateTemperature,
                        onSimulateThermalStatus = onSimulateThermalStatus
                    )
                }

                ChargingScreenTab.AUTOMATION -> {
                    AutomationRulesSection(
                        config = config,
                        chargingSchedules = chargingSchedules,
                        smartRules = smartRules,
                        smartNotificationConfig = smartNotificationConfig,
                        activeRuleDiagnostic = activeRuleDiagnostic,
                        stateMachinePhase = stateMachinePhase,
                        sessionState = sessionState,
                        hasOverlayPermission = hasOverlayPermission,
                        onUpdateConfig = onUpdateConfig,
                        onUpdateChargingSchedules = onUpdateChargingSchedules,
                        onUpdateSmartRules = onUpdateSmartRules,
                        onUpdateSmartNotificationConfig = onUpdateSmartNotificationConfig,
                        onTestTargetNotification = onTestTargetNotification,
                        onTestInterruptedNotification = onTestInterruptedNotification,
                        onTestHighTempNotification = onTestHighTempNotification
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// -------------------------------------------------------------------------------------------------
// TAB 1: CHARGING STYLES & HUD
// -------------------------------------------------------------------------------------------------
@Composable
private fun ChargingStylesSection(
    config: ChargingAnimationConfig,
    customPresets: List<CustomChargingPreset>,
    presetColors: List<Long>,
    onUpdateConfig: (ChargingAnimationConfig) -> Unit,
    onSavePresetPrompt: () -> Unit,
    onDeleteCustomPreset: (String) -> Unit,
    onToggleFavoritePreset: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Presets Carousel
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CHARGING PRESETS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF00E5FF)
                        )
                        Text(
                            text = "Signature animated charging themes",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Button(
                        onClick = onSavePresetPrompt,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E283C)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("save_current_preset_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Current", color = Color(0xFF00E5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val allPresets = BUILT_IN_CHARGING_PRESETS + customPresets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    allPresets.forEach { preset ->
                        val isCurrent = config.style == preset.style &&
                                config.colorMode == preset.colorMode &&
                                (preset.colorMode != ChargingColorMode.CUSTOM || config.customColorHex == preset.customColorHex)

                        Surface(
                            color = if (isCurrent) Color(0xFF00E5FF).copy(alpha = 0.16f) else Color(0xFF141C2B),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isCurrent) 1.5.dp else 1.dp,
                                color = if (isCurrent) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier
                                .width(130.dp)
                                .clickable {
                                    onUpdateConfig(
                                        config.copy(
                                            style = preset.style,
                                            colorMode = preset.colorMode,
                                            customColorHex = preset.customColorHex,
                                            secondaryColorHex = preset.secondaryColorHex,
                                            speedMultiplier = preset.speedMultiplier,
                                            glowIntensity = preset.glowIntensity,
                                            thicknessDp = preset.thicknessDp
                                        )
                                    )
                                }
                                .testTag("charging_preset_${preset.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = preset.style.emoji, fontSize = 20.sp)
                                    if (preset.isFavorite) {
                                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFFF4081), modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = preset.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isCurrent) Color(0xFF00E5FF) else Color.White,
                                    maxLines = 1
                                )
                                Text(
                                    text = preset.style.displayName,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.5f),
                                    maxLines = 1
                                )

                                if (!preset.isBuiltIn) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(
                                            onClick = { onToggleFavoritePreset(preset.id) },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                if (preset.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                contentDescription = "Favorite",
                                                tint = Color(0xFFFF4081),
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteCustomPreset(preset.id) },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // All 12 Animation Styles Selection
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "12 DISTINCT CHARGING EFFECTS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF00E5FF)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select one active effect at a time for optimal GPU performance",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChargingAnimationStyle.entries.forEach { style ->
                        val isSelected = config.style == style
                        Surface(
                            color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.14f) else Color(0xFF151D2A),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateConfig(config.copy(style = style)) }
                                .testTag("charging_style_${style.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = style.emoji, fontSize = 20.sp)
                                    Column {
                                        Text(
                                            text = style.displayName,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = style.description,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.55f),
                                            lineHeight = 15.sp
                                        )
                                    }
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = Color(0xFF00E5FF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // HUD Overlay Controls
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "DYNAMIC CHARGING HUD",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF00E5FF)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Battery Percentage HUD", fontSize = 13.sp, color = Color.White)
                    Switch(
                        checked = config.showBatteryPercentage,
                        onCheckedChange = { onUpdateConfig(config.copy(showBatteryPercentage = it)) }
                    )
                }

                if (config.showBatteryPercentage) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Percentage Position", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ChargingPercentagePosition.entries.forEach { pos ->
                                val isSelected = config.percentagePosition == pos
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF161E2C),
                                    shape = RoundedCornerShape(10.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onUpdateConfig(config.copy(percentagePosition = pos)) }
                                ) {
                                    Text(
                                        text = pos.label,
                                        fontSize = 11.sp,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(vertical = 6.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Show Charging Speed Tier", fontSize = 13.sp, color = Color.White)
                    Switch(
                        checked = config.showChargingSpeed,
                        onCheckedChange = { onUpdateConfig(config.copy(showChargingSpeed = it)) }
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// TAB 2: SMART CHARGING CENTER & PROTECTION
// -------------------------------------------------------------------------------------------------
@Composable
private fun SmartCenterSection(
    sessionState: ChargingSessionState,
    batteryHealthInfo: BatteryHealthInfo,
    protectionConfig: BatteryProtectionConfig,
    nightChargingConfig: NightChargingConfig,
    adaptiveBrightnessConfig: AdaptiveBrightnessConfig,
    onUpdateProtectionConfig: (BatteryProtectionConfig) -> Unit,
    onUpdateNightChargingConfig: (NightChargingConfig) -> Unit,
    onUpdateAdaptiveBrightnessConfig: (AdaptiveBrightnessConfig) -> Unit,
    onTestTargetCelebration: () -> Unit,
    onSimulateTemperature: (Float) -> Unit,
    onSimulateThermalStatus: (ThermalApiStatus) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Live Telemetry Summary
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1624)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "LIVE HARDWARE TELEMETRY",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF00E5FF)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryItem(title = "Battery Level", value = "${sessionState.batteryLevel}%", color = Color(0xFF00E676))
                    TelemetryItem(title = "Speed Tier", value = sessionState.chargingSpeed.label, color = Color(0xFF00E5FF))
                    TelemetryItem(
                        title = "Temperature",
                        value = "%.1f°C".format(sessionState.temperatureCelsius),
                        color = if (sessionState.temperatureCelsius > 40f) Color(0xFFFF5252) else Color.White
                    )
                    TelemetryItem(title = "Voltage", value = "${sessionState.voltageMilliVolts} mV", color = Color.White.copy(alpha = 0.8f))
                }
            }
        }

        // 2. Charging Target Automation (80%, 85%, 90%, 95%, 100%)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SMART CHARGING TARGET",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF00E5FF)
                        )
                        Text(
                            text = "Visual celebration & guidance when target reached",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Switch(
                        checked = protectionConfig.notifyTargetReached,
                        onCheckedChange = { onUpdateProtectionConfig(protectionConfig.copy(notifyTargetReached = it)) }
                    )
                }

                Text("Target Level:", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SmartChargingTarget.entries.forEach { target ->
                        val isSelected = protectionConfig.smartTarget == target
                        Surface(
                            color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.25f) else Color(0xFF161E2C),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUpdateProtectionConfig(protectionConfig.copy(smartTarget = target)) }
                        ) {
                            Text(
                                text = target.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Target Reached Effect
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Target Reached Effect:", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TargetReachedEffect.entries.forEach { effect ->
                            val isSelected = protectionConfig.targetEffect == effect
                            Surface(
                                color = if (isSelected) Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFF161E2C),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFF00E676) else Color.White.copy(alpha = 0.06f)
                                ),
                                modifier = Modifier.clickable { onUpdateProtectionConfig(protectionConfig.copy(targetEffect = effect)) }
                            ) {
                                Text(
                                    text = effect.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFF00E676) else Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Guidance Note
                Surface(
                    color = Color(0xFF161F2E),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ℹ️ Note: Android apps cannot cut off physical electrical current. Disconnect the charger manually when notified to maximize battery lifespan.",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(10.dp),
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // 3. Thermal Protection & System Integration
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "THERMAL SAFETY & PROFILES",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF00E5FF)
                )
                Text(
                    text = "Automatically throttles animation rendering FPS & glow when device heats up",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )

                // Thermal Profile Selector
                Text("Thermal Profile:", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChargingThermalProfile.entries.forEach { prof ->
                        val isSelected = protectionConfig.thermalProfile == prof
                        Surface(
                            color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.15f) else Color(0xFF151D2A),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUpdateProtectionConfig(protectionConfig.copy(thermalProfile = prof)) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = prof.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White
                                    )
                                    Text(
                                        text = prof.description,
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                }
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Smart Adaptive Brightness
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SMART ADAPTIVE BRIGHTNESS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF00E5FF)
                        )
                        Text(
                            text = "Scales effect intensity based on battery % & temperature",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Switch(
                        checked = adaptiveBrightnessConfig.enabled,
                        onCheckedChange = { onUpdateAdaptiveBrightnessConfig(adaptiveBrightnessConfig.copy(enabled = it)) }
                    )
                }

                if (adaptiveBrightnessConfig.enabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dim as Battery Level Increases", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                        Switch(
                            checked = adaptiveBrightnessConfig.scaleWithBattery,
                            onCheckedChange = { onUpdateAdaptiveBrightnessConfig(adaptiveBrightnessConfig.copy(scaleWithBattery = it)) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dim When Device Temperature Rises", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                        Switch(
                            checked = adaptiveBrightnessConfig.scaleWithThermals,
                            onCheckedChange = { onUpdateAdaptiveBrightnessConfig(adaptiveBrightnessConfig.copy(scaleWithThermals = it)) }
                        )
                    }
                }
            }
        }

        // 5. Night Charging Mode
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "NIGHT CHARGING MODE 🌙",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color(0xFF00E5FF)
                        )
                        Text(
                            text = "Auto-subtle lighting during sleep hours",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }

                    Switch(
                        checked = nightChargingConfig.enabled,
                        onCheckedChange = { onUpdateNightChargingConfig(nightChargingConfig.copy(enabled = it)) }
                    )
                }

                if (nightChargingConfig.enabled) {
                    Text(
                        text = "Active Schedule: ${"%02d:00".format(nightChargingConfig.startHour)} to ${"%02d:00".format(nightChargingConfig.endHour)} (Brightness: ${"%.0f%%".format(nightChargingConfig.brightness * 100)})",
                        fontSize = 12.sp,
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// TAB 3: AUTOMATION RULES & DIAGNOSTICS
// -------------------------------------------------------------------------------------------------
@Composable
private fun AutomationRulesSection(
    config: ChargingAnimationConfig,
    chargingSchedules: List<ChargingVisualSchedule>,
    smartRules: List<SmartRuleItem>,
    smartNotificationConfig: SmartNotificationConfig,
    activeRuleDiagnostic: ActiveRuleDiagnostic,
    stateMachinePhase: ChargingStateMachinePhase,
    sessionState: ChargingSessionState,
    hasOverlayPermission: Boolean,
    onUpdateConfig: (ChargingAnimationConfig) -> Unit,
    onUpdateChargingSchedules: (List<ChargingVisualSchedule>) -> Unit,
    onUpdateSmartRules: (List<SmartRuleItem>) -> Unit,
    onUpdateSmartNotificationConfig: (SmartNotificationConfig) -> Unit,
    onTestTargetNotification: () -> Unit,
    onTestInterruptedNotification: () -> Unit,
    onTestHighTempNotification: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Smart Rule Priority Hierarchy List
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "AUTOMATION PRIORITY ENGINE",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF00E5FF)
                )
                Text(
                    text = "Deterministic priority evaluation resolves conflicting rules safely",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f)
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    smartRules.forEach { rule ->
                        Surface(
                            color = if (rule.enabled) Color(0xFF141D2B) else Color(0xFF0D121B),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (rule.enabled) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.03f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "P${rule.priority}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF00E5FF),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = rule.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (rule.enabled) Color.White else Color.White.copy(alpha = 0.4f)
                                        )
                                        Text(
                                            text = rule.description,
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                Switch(
                                    checked = rule.enabled,
                                    onCheckedChange = { checked ->
                                        val updated = smartRules.map { if (it.id == rule.id) it.copy(enabled = checked) else it }
                                        onUpdateSmartRules(updated)
                                    },
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Start & Stop Behaviors
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "START & STOP BEHAVIORS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF00E5FF)
                )

                // Start Behavior
                Text("Charging Start Effect:", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChargingStartBehavior.entries.forEach { startB ->
                        val isSelected = config.startBehavior == startB
                        Surface(
                            color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF161E2C),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)),
                            modifier = Modifier.clickable { onUpdateConfig(config.copy(startBehavior = startB)) }
                        ) {
                            Text(
                                text = startB.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Stop Behavior
                Text("Charger Disconnect Behavior:", fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChargingStopBehavior.entries.forEach { stopB ->
                        val isSelected = config.stopBehavior == stopB
                        Surface(
                            color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF161E2C),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)),
                            modifier = Modifier.clickable { onUpdateConfig(config.copy(stopBehavior = stopB)) }
                        ) {
                            Text(
                                text = stopB.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Smart Notifications
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "SMART CHARGING ALERTS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF00E5FF)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target Reached Notification", fontSize = 12.sp, color = Color.White)
                    Switch(
                        checked = smartNotificationConfig.notifyTargetReached,
                        onCheckedChange = { onUpdateSmartNotificationConfig(smartNotificationConfig.copy(notifyTargetReached = it)) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Charging Interrupted Alert", fontSize = 12.sp, color = Color.White)
                    Switch(
                        checked = smartNotificationConfig.notifyChargingInterrupted,
                        onCheckedChange = { onUpdateSmartNotificationConfig(smartNotificationConfig.copy(notifyChargingInterrupted = it)) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Elevated Temperature Alert", fontSize = 12.sp, color = Color.White)
                    Switch(
                        checked = smartNotificationConfig.notifyHighTemperature,
                        onCheckedChange = { onUpdateSmartNotificationConfig(smartNotificationConfig.copy(notifyHighTemperature = it)) }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onTestTargetNotification,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Test Target Alert", fontSize = 10.sp, color = Color(0xFF00E5FF))
                    }
                    OutlinedButton(
                        onClick = onTestInterruptedNotification,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Test Disconnect Alert", fontSize = 10.sp, color = Color(0xFFFF9100))
                    }
                }
            }
        }

        // 4. Live Diagnostics Sandbox & State Machine
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0C111A)),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE DIAGNOSTICS & STATE MACHINE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF00E5FF)
                    )

                    Surface(
                        color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = stateMachinePhase.name,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF05080E), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text("• Active Evaluated Rule: ${activeRuleDiagnostic.activeRuleTitle}", color = Color.White, fontSize = 11.sp)
                    Text("• Priority Level: P${activeRuleDiagnostic.priority}", color = Color.White, fontSize = 11.sp)
                    Text("• Active Preset: ${activeRuleDiagnostic.activePresetTitle}", color = Color.White, fontSize = 11.sp)
                    Text("• Thermal Status: ${activeRuleDiagnostic.thermalStatus}", color = Color.White, fontSize = 11.sp)
                    Text("• Real Rendering FPS: ${"%.1f".format(activeRuleDiagnostic.realFps)} FPS", color = Color.White, fontSize = 11.sp)
                    Text("• State Phase: ${stateMachinePhase.label} ${stateMachinePhase.emoji}", color = Color.White, fontSize = 11.sp)
                    Text("• Debouncing: ${if (activeRuleDiagnostic.isDebouncing) "ACTIVE (Filtering Noise)" else "STABLE"}", color = Color.White, fontSize = 11.sp)
                    Text("• Overlay Permission: ${if (hasOverlayPermission) "GRANTED ✅" else "REQUIRED ⚠️"}", color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun TelemetryItem(title: String, value: String, color: Color) {
    Column {
        Text(title, fontSize = 10.sp, color = Color.White.copy(alpha = 0.5f))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
