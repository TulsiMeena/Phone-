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
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppColorRule
import com.example.model.EffectType
import com.example.model.EventCooldown
import com.example.model.NotificationDuration
import com.example.model.SmartTriggersConfig
import com.example.model.SpeedPreset
import com.example.model.TriggerLogItem
import com.example.model.TriggerRule
import com.example.model.TriggerType
import com.example.trigger.ActiveTriggerSession
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SmartTriggersScreen(
    triggersConfig: SmartTriggersConfig,
    activeSession: ActiveTriggerSession?,
    triggerLogs: List<TriggerLogItem>,
    hasNotificationPermission: Boolean,
    hasOverlayPermission: Boolean,
    onUpdateConfig: (SmartTriggersConfig) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onTestNotification: () -> Unit,
    onTestCall: () -> Unit,
    onStopActiveTest: () -> Unit,
    onTestCharging: () -> Unit,
    onTestLowBattery: () -> Unit,
    onTestScreenOn: () -> Unit,
    onExecuteRule: (TriggerRule) -> Unit,
    onClearLogs: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    var showAddAppRuleDialog by remember { mutableStateOf(false) }
    var showRuleBuilderDialog by remember { mutableStateOf(false) }
    var editingRule by remember { mutableStateOf<TriggerRule?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "⚡ Smart Triggers",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (activeSession != null) {
                        Surface(
                            color = Color(0xFFFF1744).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF1744)),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { onStopActiveTest() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, tint = Color(0xFFFF1744), modifier = Modifier.size(16.dp))
                                Text("STOP EFFECT", color = Color(0xFFFF1744), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0C1017))
            )
        },
        containerColor = Color(0xFF070A0F),
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Master Global Switch Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (triggersConfig.globalEnabled) Color(0xFF00E5FF).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (triggersConfig.globalEnabled) Color(0xFF00E5FF).copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (triggersConfig.globalEnabled) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = if (triggersConfig.globalEnabled) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.4f),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Smart Event Engine",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (triggersConfig.globalEnabled) "Active: Listening for system & app events" else "Paused: All event triggers disabled",
                                fontSize = 12.sp,
                                color = if (triggersConfig.globalEnabled) Color(0xFF00E5FF).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }

                    Switch(
                        checked = triggersConfig.globalEnabled,
                        onCheckedChange = { onUpdateConfig(triggersConfig.copy(globalEnabled = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00E5FF),
                            uncheckedTrackColor = Color(0xFF202938)
                        ),
                        modifier = Modifier.testTag("global_trigger_switch")
                    )
                }
            }

            // Permission Warning if Notification Access missing
            AnimatedVisibility(visible = !hasNotificationPermission) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1C10)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF9100).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFFFF9100))
                            Text("Notification Access Required", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                        }
                        Text(
                            "To light up screen edges when notifications arrive from apps like WhatsApp or Instagram, enable notification listener access in system settings.",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Button(
                            onClick = onRequestNotificationPermission,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9100)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().testTag("enable_notification_access_button")
                        ) {
                            Text("Grant Notification Permission", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            }

            // 1. NOTIFICATIONS SECTION
            NotificationTriggerSection(
                config = triggersConfig,
                onUpdate = onUpdateConfig,
                onAddAppRule = { showAddAppRuleDialog = true },
                onTestTrigger = onTestNotification
            )

            // 2. INCOMING CALLS SECTION
            IncomingCallTriggerSection(
                config = triggersConfig,
                onUpdate = onUpdateConfig,
                onTestTrigger = onTestCall,
                onStopTest = onStopActiveTest,
                isCallActive = activeSession?.triggerType == TriggerType.INCOMING_CALL
            )

            // 3. CHARGING & BATTERY EVENTS SECTION
            ChargingBatteryTriggerSection(
                config = triggersConfig,
                onUpdate = onUpdateConfig,
                onTestCharging = onTestCharging,
                onTestLowBattery = onTestLowBattery
            )

            // 4. SCREEN EVENTS SECTION
            ScreenEventsSection(
                config = triggersConfig,
                onUpdate = onUpdateConfig,
                onTestScreenOn = onTestScreenOn
            )

            // 5. BEHAVIOR, COOLDOWN & QUIET HOURS SECTION
            BehaviorAndQuietHoursSection(
                config = triggersConfig,
                onUpdate = onUpdateConfig
            )

            // 6. CUSTOM TRIGGER RULES BUILDER SECTION
            CustomRulesSection(
                rules = triggersConfig.triggerRules,
                onAddRule = {
                    editingRule = null
                    showRuleBuilderDialog = true
                },
                onEditRule = { rule ->
                    editingRule = rule
                    showRuleBuilderDialog = true
                },
                onDeleteRule = { id ->
                    onUpdateConfig(triggersConfig.copy(triggerRules = triggersConfig.triggerRules.filter { it.id != id }))
                },
                onToggleRule = { id, enabled ->
                    onUpdateConfig(triggersConfig.copy(
                        triggerRules = triggersConfig.triggerRules.map { if (it.id == id) it.copy(isEnabled = enabled) else it }
                    ))
                },
                onExecuteRule = onExecuteRule
            )

            // 7. EVENT HISTORY LOG SECTION
            TriggerLogHistorySection(
                logs = triggerLogs,
                onClearLogs = onClearLogs
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Add App Rule Dialog
    if (showAddAppRuleDialog) {
        AddAppRuleDialog(
            onDismiss = { showAddAppRuleDialog = false },
            onSave = { newRule ->
                val updatedRules = triggersConfig.appColorRules.filter { it.packageName != newRule.packageName } + newRule
                onUpdateConfig(triggersConfig.copy(appColorRules = updatedRules))
                showAddAppRuleDialog = false
            }
        )
    }

    // Rule Builder Dialog
    if (showRuleBuilderDialog) {
        RuleBuilderDialog(
            initialRule = editingRule,
            onDismiss = { showRuleBuilderDialog = false },
            onSave = { savedRule ->
                val existing = triggersConfig.triggerRules.any { it.id == savedRule.id }
                val updatedRules = if (existing) {
                    triggersConfig.triggerRules.map { if (it.id == savedRule.id) savedRule else it }
                } else {
                    triggersConfig.triggerRules + savedRule
                }
                onUpdateConfig(triggersConfig.copy(triggerRules = updatedRules))
                showRuleBuilderDialog = false
            }
        )
    }
}

// ----------------------------------------------------
// SUB-SECTIONS
// ----------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationTriggerSection(
    config: SmartTriggersConfig,
    onUpdate: (SmartTriggersConfig) -> Unit,
    onAddAppRule: () -> Unit,
    onTestTrigger: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = Color(0xFF00E5FF).copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
                        }
                    }
                    Column {
                        Text("Notification Lighting", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                        Text("Flash edges when apps post alerts", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                }

                Switch(
                    checked = config.notificationEnabled,
                    onCheckedChange = { onUpdate(config.copy(notificationEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E5FF), uncheckedTrackColor = Color(0xFF202938))
                )
            }

            AnimatedVisibility(visible = config.notificationEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Effect Selector Row
                    Text("Lighting Effect", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(EffectType.AURORA, EffectType.NEON, EffectType.RAINBOW, EffectType.PULSE, EffectType.WAVE, EffectType.GRADIENT_FLOW).forEach { effect ->
                            val selected = config.notificationEffect == effect
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2636),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.clickable { onUpdate(config.copy(notificationEffect = effect)) }
                            ) {
                                Text(
                                    text = effect.displayName,
                                    color = if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Duration Selector
                    Text("Display Duration", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NotificationDuration.entries.forEach { dur ->
                            val selected = config.notificationDurationSec == dur.seconds
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2636),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.clickable { onUpdate(config.copy(notificationDurationSec = dur.seconds)) }
                            ) {
                                Text(
                                    text = dur.label,
                                    color = if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Dynamic App-based Colors Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Use Dynamic App Colors", fontWeight = FontWeight.Medium, color = Color.White, fontSize = 13.sp)
                            Text("Green for WhatsApp, Red for YouTube, etc.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                        }
                        Switch(
                            checked = config.notificationUseAppColor,
                            onCheckedChange = { onUpdate(config.copy(notificationUseAppColor = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E5FF))
                        )
                    }

                    // App Color Rules List
                    Text("App Color Presets (${config.appColorRules.size})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        config.appColorRules.forEach { rule ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF182030),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(Color(rule.colorHex))
                                        )
                                        Column {
                                            Text(rule.appName, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 13.sp)
                                            Text(rule.packageName, fontSize = 10.sp, color = Color.White.copy(alpha = 0.4f))
                                        }
                                    }

                                    Switch(
                                        checked = rule.isEnabled,
                                        onCheckedChange = { isChecked ->
                                            val updated = config.appColorRules.map { if (it.id == rule.id) it.copy(isEnabled = isChecked) else it }
                                            onUpdate(config.copy(appColorRules = updated))
                                        },
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onAddAppRule,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Custom App Color Rule", color = Color(0xFF00E5FF), fontSize = 12.sp)
                        }
                    }

                    // Test Button
                    Button(
                        onClick = onTestTrigger,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("test_notification_trigger_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Preview Notification Trigger", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomingCallTriggerSection(
    config: SmartTriggersConfig,
    onUpdate: (SmartTriggersConfig) -> Unit,
    onTestTrigger: () -> Unit,
    onStopTest: () -> Unit,
    isCallActive: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = Color(0xFF00E676).copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = Color(0xFF00E676), modifier = Modifier.size(20.dp))
                        }
                    }
                    Column {
                        Text("Incoming Call Lighting", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                        Text("Continuous pulse while phone is ringing", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                }

                Switch(
                    checked = config.incomingCallEnabled,
                    onCheckedChange = { onUpdate(config.copy(incomingCallEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E676), uncheckedTrackColor = Color(0xFF202938))
                )
            }

            AnimatedVisibility(visible = config.incomingCallEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Effect Selector
                    Text("Call Lighting Style", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(EffectType.PULSE, EffectType.NEON, EffectType.RAINBOW, EffectType.AURORA, EffectType.SPARK).forEach { effect ->
                            val selected = config.callEffect == effect
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) Color(0xFF00E676).copy(alpha = 0.2f) else Color(0xFF1E2636),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Color(0xFF00E676) else Color.White.copy(alpha = 0.1f)),
                                modifier = Modifier.clickable { onUpdate(config.copy(callEffect = effect)) }
                            ) {
                                Text(
                                    text = effect.displayName,
                                    color = if (selected) Color(0xFF00E676) else Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Color selector row
                    Text("Call Glow Color", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.8f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(0xFF00E676, 0xFF00E5FF, 0xFFFF1744, 0xFFFF9100, 0xFFD500F9, 0xFFFFFFFF).forEach { colorHex ->
                            val selected = config.callColorHex == colorHex
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorHex))
                                    .border(
                                        2.dp,
                                        if (selected) Color.White else Color.Transparent,
                                        CircleShape
                                    )
                                    .clickable { onUpdate(config.copy(callColorHex = colorHex)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = if (colorHex == 0xFFFFFFFF) Color.Black else Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    // Test Action Buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onTestTrigger,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("test_call_trigger_button")
                        ) {
                            Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simulate Call Ringing", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 12.sp)
                        }

                        if (isCallActive) {
                            Button(
                                onClick = onStopTest,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("End Call", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChargingBatteryTriggerSection(
    config: SmartTriggersConfig,
    onUpdate: (SmartTriggersConfig) -> Unit,
    onTestCharging: () -> Unit,
    onTestLowBattery: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = Color(0xFFFF9100).copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFFFF9100), modifier = Modifier.size(20.dp))
                        }
                    }
                    Column {
                        Text("Charging & Battery Alerts", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                        Text("Plugged in, full charge, & low battery alerts", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                }

                Switch(
                    checked = config.chargingEnabled,
                    onCheckedChange = { onUpdate(config.copy(chargingEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFFF9100), uncheckedTrackColor = Color(0xFF202938))
                )
            }

            AnimatedVisibility(visible = config.chargingEnabled) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Charger Connected Trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Charger Plugged-In Animation", fontWeight = FontWeight.Medium, color = Color.White, fontSize = 13.sp)
                            Text("Triggers ambient edge sweep on connection", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                        }
                        Button(
                            onClick = onTestCharging,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E283A)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Test", color = Color(0xFF00E5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Full Battery Trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Battery Full (${config.fullBatteryThreshold}%) Alert", fontWeight = FontWeight.Medium, color = Color.White, fontSize = 13.sp)
                            Text("Rainbow aura when battery reaches target", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                        }
                        Switch(
                            checked = config.fullBatteryEnabled,
                            onCheckedChange = { onUpdate(config.copy(fullBatteryEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E676))
                        )
                    }

                    // Low Battery Trigger
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Critical Low Battery (${config.lowBatteryThreshold}%)", fontWeight = FontWeight.Medium, color = Color.White, fontSize = 13.sp)
                            Text("Pulsing red boundary to alert low power", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                        }
                        Switch(
                            checked = config.lowBatteryEnabled,
                            onCheckedChange = { onUpdate(config.copy(lowBatteryEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFFF1744))
                        )
                    }

                    // Test Low Battery
                    Button(
                        onClick = onTestLowBattery,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("test_low_battery_trigger_button")
                    ) {
                        Icon(Icons.Default.BatteryAlert, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Preview Low Battery Warning", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenEventsSection(
    config: SmartTriggersConfig,
    onUpdate: (SmartTriggersConfig) -> Unit,
    onTestScreenOn: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = Color(0xFF7C4DFF).copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.ScreenLockPortrait, contentDescription = null, tint = Color(0xFF7C4DFF), modifier = Modifier.size(20.dp))
                        }
                    }
                    Column {
                        Text("Screen State Events", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                        Text("Screen wake-up & device unlock aura", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
                    }
                }
            }

            // Screen On Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Wake-Up Screen Edge Flare", fontWeight = FontWeight.Medium, color = Color.White, fontSize = 13.sp)
                    Text("Subtle glow when screen powers on", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                }
                Switch(
                    checked = config.screenOnEnabled,
                    onCheckedChange = { onUpdate(config.copy(screenOnEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF7C4DFF))
                )
            }

            // Screen Unlock Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Unlock Device Flare", fontWeight = FontWeight.Medium, color = Color.White, fontSize = 13.sp)
                    Text("Gradient flare when lock screen unlocked", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                }
                Switch(
                    checked = config.screenUnlockEnabled,
                    onCheckedChange = { onUpdate(config.copy(screenUnlockEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF7C4DFF))
                )
            }

            // Test Button
            Button(
                onClick = onTestScreenOn,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C4DFF)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("test_screen_on_button")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Preview Screen Wake Flare", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun BehaviorAndQuietHoursSection(
    config: SmartTriggersConfig,
    onUpdate: (SmartTriggersConfig) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CircleShape, color = Color(0xFF00E5FF).copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
                    }
                }
                Text("Cooldown & System Integration", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
            }

            // Cooldown Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Event Cooldown", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White)
                Text("Minimum wait before triggering another lighting event", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EventCooldown.entries.forEach { cooldown ->
                        val selected = config.cooldown == cooldown
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2636),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.clickable { onUpdate(config.copy(cooldown = cooldown)) }
                        ) {
                            Text(
                                text = cooldown.label,
                                color = if (selected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Respect DND & Silent Mode
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Respect Do Not Disturb (DND)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("Suppress edge lighting during DND", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                }
                Switch(checked = config.respectDnd, onCheckedChange = { onUpdate(config.copy(respectDnd = it)) }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E5FF)))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Respect Silent / Vibrate Mode", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("Mute trigger flares when device is silent", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                }
                Switch(checked = config.respectSilentMode, onCheckedChange = { onUpdate(config.copy(respectSilentMode = it)) }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E5FF)))
            }

            // Quiet Hours Scheduler
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF192233)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(18.dp))
                            Text("Scheduled Quiet Hours", fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 13.sp)
                        }
                        Switch(
                            checked = config.quietHoursEnabled,
                            onCheckedChange = { onUpdate(config.copy(quietHoursEnabled = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E5FF))
                        )
                    }

                    if (config.quietHoursEnabled) {
                        Text(
                            text = "Quiet window: ${String.format("%02d:%02d", config.quietHoursStartHour, config.quietHoursStartMinute)} to ${String.format("%02d:%02d", config.quietHoursEndHour, config.quietHoursEndMinute)}",
                            fontSize = 12.sp,
                            color = Color(0xFF00E5FF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomRulesSection(
    rules: List<TriggerRule>,
    onAddRule: () -> Unit,
    onEditRule: (TriggerRule) -> Unit,
    onDeleteRule: (String) -> Unit,
    onToggleRule: (String, Boolean) -> Unit,
    onExecuteRule: (TriggerRule) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = Color(0xFF00E5FF).copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
                        }
                    }
                    Text("Trigger Rules (WHEN → DO)", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                }

                Button(
                    onClick = onAddRule,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("add_trigger_rule_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Rule", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            if (rules.isEmpty()) {
                Text(
                    "No custom rules created yet. Click 'New Rule' to build custom event triggers.",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rules.forEach { rule ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF182030),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(rule.triggerType.emoji, fontSize = 16.sp)
                                        Column {
                                            Text(rule.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                            Text("WHEN ${rule.triggerType.displayName} → DO ${rule.effectType.displayName} (${rule.durationSeconds}s)", fontSize = 11.sp, color = Color(0xFF00E5FF))
                                        }
                                    }

                                    Switch(
                                        checked = rule.isEnabled,
                                        onCheckedChange = { onToggleRule(rule.id, it) },
                                        modifier = Modifier.size(36.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { onExecuteRule(rule) }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Test", color = Color(0xFF00E5FF), fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { onEditRule(rule) }) {
                                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                    }
                                    IconButton(onClick = { onDeleteRule(rule.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Rule", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TriggerLogHistorySection(
    logs: List<TriggerLogItem>,
    onClearLogs: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131A26)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = CircleShape, color = Color(0xFF00E5FF).copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.History, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
                        }
                    }
                    Text("Trigger Activity Log", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                }

                if (logs.isNotEmpty()) {
                    TextButton(onClick = onClearLogs) {
                        Text("Clear", color = Color(0xFFFF5252), fontSize = 12.sp)
                    }
                }
            }

            if (logs.isEmpty()) {
                Text("No recent trigger events. Triggers will log their status here in real time.", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    logs.take(15).forEach { log ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF182030),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(log.colorHex))
                                    )
                                    Column {
                                        Text(log.triggerName, fontWeight = FontWeight.SemiBold, color = Color.White, fontSize = 13.sp)
                                        Text("${log.formattedTime} • Effect: ${log.effectName}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.5f))
                                    }
                                }

                                Surface(
                                    color = if (log.status.contains("Active") || log.status.contains("Completed")) Color(0xFF00E5FF).copy(alpha = 0.15f) else Color(0xFFFF9100).copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = log.status,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (log.status.contains("Active") || log.status.contains("Completed")) Color(0xFF00E5FF) else Color(0xFFFF9100),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// DIALOGS
// ----------------------------------------------------

@Composable
private fun AddAppRuleDialog(
    onDismiss: () -> Unit,
    onSave: (AppColorRule) -> Unit
) {
    var appName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(0xFF00E5FF) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add App Color Rule", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = appName,
                    onValueChange = { appName = it },
                    label = { Text("App Name (e.g. Signal)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    label = { Text("Package (e.g. org.thoughtcrime.securesms)") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Pick Lighting Color", fontSize = 13.sp, color = Color.White)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0xFF00E5FF, 0xFF00E676, 0xFFFF1744, 0xFFFF9100, 0xFF7C4DFF, 0xFFE040FB, 0xFFFFEB3B).forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(color))
                                .border(2.dp, if (selectedColor == color) Color.White else Color.Transparent, CircleShape)
                                .clickable { selectedColor = color }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (appName.isNotBlank() && packageName.isNotBlank()) {
                        onSave(
                            AppColorRule(
                                id = UUID.randomUUID().toString(),
                                packageName = packageName.trim(),
                                appName = appName.trim(),
                                colorHex = selectedColor,
                                isEnabled = true
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
            ) {
                Text("Save Rule", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
            }
        },
        containerColor = Color(0xFF131A26)
    )
}

@Composable
private fun RuleBuilderDialog(
    initialRule: TriggerRule?,
    onDismiss: () -> Unit,
    onSave: (TriggerRule) -> Unit
) {
    var name by remember { mutableStateOf(initialRule?.name ?: "") }
    var selectedType by remember { mutableStateOf(initialRule?.triggerType ?: TriggerType.NOTIFICATION) }
    var selectedEffect by remember { mutableStateOf(initialRule?.effectType ?: EffectType.AURORA) }
    var selectedColor by remember { mutableStateOf(initialRule?.colorHex ?: 0xFF00E5FF) }
    var durationSec by remember { mutableIntStateOf(initialRule?.durationSeconds ?: 3) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialRule != null) "Edit Trigger Rule" else "New Trigger Rule Builder", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Rule Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("WHEN Event Occurs:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        TriggerType.NOTIFICATION,
                        TriggerType.INCOMING_CALL,
                        TriggerType.CHARGING,
                        TriggerType.BATTERY_FULL,
                        TriggerType.BATTERY_LOW,
                        TriggerType.SCREEN_ON
                    ).forEach { type ->
                        val sel = selectedType == type
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2636),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (sel) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.clickable { selectedType = type }
                        ) {
                            Text(
                                text = "${type.emoji} ${type.displayName}",
                                color = if (sel) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("DO Lighting Effect:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(EffectType.AURORA, EffectType.NEON, EffectType.RAINBOW, EffectType.PULSE, EffectType.WAVE).forEach { effect ->
                        val sel = selectedEffect == effect
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (sel) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2636),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (sel) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.1f)),
                            modifier = Modifier.clickable { selectedEffect = effect }
                        ) {
                            Text(
                                text = effect.displayName,
                                color = if (sel) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Text("Pick Effect Color:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0xFF00E5FF, 0xFF00E676, 0xFFFF1744, 0xFFFF9100, 0xFF7C4DFF, 0xFFE040FB).forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(color))
                                .border(2.dp, if (selectedColor == color) Color.White else Color.Transparent, CircleShape)
                                .clickable { selectedColor = color }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalName = if (name.isNotBlank()) name else "${selectedType.displayName} Effect"
                    val createdRule = (initialRule ?: TriggerRule(
                        id = UUID.randomUUID().toString(),
                        name = finalName,
                        triggerType = selectedType,
                        isEnabled = true,
                        effectType = selectedEffect,
                        colorHex = selectedColor,
                        durationSeconds = durationSec,
                        speed = SpeedPreset.NORMAL,
                        priority = selectedType.defaultPriority
                    )).copy(
                        name = finalName,
                        triggerType = selectedType,
                        effectType = selectedEffect,
                        colorHex = selectedColor,
                        durationSeconds = durationSec
                    )
                    onSave(createdRule)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
            ) {
                Text("Save Rule", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.White.copy(alpha = 0.7f))
            }
        },
        containerColor = Color(0xFF131A26)
    )
}
