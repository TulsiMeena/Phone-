package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryHealthInfo
import com.example.model.BatteryHealthStatus
import com.example.model.BatteryProtectionConfig
import com.example.model.BatteryStatus
import com.example.model.BatteryTemperatureState
import com.example.model.ChargingHudConfig
import com.example.model.ChargingHudPosition
import com.example.model.ChargingHudStyle
import com.example.model.ChargingPlugType
import com.example.model.ChargingSessionSummary
import com.example.model.ChargingSpeedTier
import com.example.model.SmartChargingMode
import com.example.ui.components.BatteryTelemetryHud
import com.example.model.SmartChargingTarget
import com.example.model.TargetColorMode
import com.example.model.TargetReachedEffect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatteryHealthScreen(
    healthInfo: BatteryHealthInfo,
    protectionConfig: BatteryProtectionConfig,
    chargingHistory: List<ChargingSessionSummary>,
    onUpdateProtectionConfig: (BatteryProtectionConfig) -> Unit,
    onClearHistory: () -> Unit,
    onResetInsights: () -> Unit,
    onExportJson: () -> String,
    onExportCsv: () -> String,
    onTestTargetCelebration: () -> Unit,
    onSimulateBatteryLevel: (Int) -> Unit,
    onSimulateTemperature: (Float) -> Unit,
    onSimulatePlug: (Boolean) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showExportSheet by remember { mutableStateOf(false) }
    var showSimulationTools by remember { mutableStateOf(false) }
    var exportFormatJson by remember { mutableStateOf(true) }
    var hudConfig by remember { mutableStateOf(ChargingHudConfig()) }
    var simulatedWatts by remember { mutableFloatStateOf(67.0f) }
    var simulatedTemp by remember { mutableFloatStateOf(33.5f) }
    var isLiveTelemetrySimulated by remember { mutableStateOf(false) }

    val exportSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val batteryPct = healthInfo.percentage
    val isCharging = healthInfo.status == BatteryStatus.CHARGING || healthInfo.status == BatteryStatus.FULL

    // Dynamic battery primary color
    val batteryColor = when {
        batteryPct <= 20 -> Color(0xFFFF1744)
        batteryPct <= 50 -> Color(0xFFFF9100)
        batteryPct <= 80 -> Color(0xFF00E5FF)
        batteryPct < 100 -> Color(0xFF00E676)
        else -> Color(0xFFFFD700)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF070A0F)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("battery_health_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Home",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "🔋 Battery Health",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Hardware Telemetry & Protection",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = { showExportSheet = true },
                        modifier = Modifier.testTag("export_battery_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export History",
                            tint = Color(0xFF00E5FF)
                        )
                    }
                    IconButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.testTag("reset_battery_insights_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Insights",
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Hero Battery Health & Status Card
                item {
                    HeroBatteryStatusCard(
                        healthInfo = healthInfo,
                        batteryColor = batteryColor,
                        isCharging = isCharging
                    )
                }

                // 1.5. Live Charging Wattage & Telemetry HUD (Feature 5)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BatteryTelemetryHud(
                            batteryInfo = healthInfo,
                            hudConfig = hudConfig,
                            simulatedWattage = if (isLiveTelemetrySimulated) simulatedWatts else null,
                            simulatedTempCelsius = if (isLiveTelemetrySimulated) simulatedTemp else null
                        )

                        // Interactive HUD Customizer Bar
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF0E1624),
                            border = BorderStroke(1.dp, Color(0xFF1E2B3E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "⚡ HUD Style: ${hudConfig.style.label.substringBefore(" ")}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        ChargingHudStyle.values().forEach { style ->
                                            val isSelected = hudConfig.style == style
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.25f) else Color(0xFF162234),
                                                border = BorderStroke(1.dp, if (isSelected) Color(0xFF00E5FF) else Color.Transparent),
                                                modifier = Modifier
                                                    .clickable { hudConfig = hudConfig.copy(style = style) }
                                                    .padding(2.dp)
                                            ) {
                                                Text(style.emoji, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Hardware Telemetry Grid (Temperature, Voltage, Current, Power)
                item {
                    HardwareTelemetryGrid(healthInfo = healthInfo)
                }

                // 3. Smart Charging Protection & Target Settings
                item {
                    SmartChargingProtectionCard(
                        protectionConfig = protectionConfig,
                        onUpdateProtectionConfig = onUpdateProtectionConfig,
                        onTestTargetCelebration = onTestTargetCelebration
                    )
                }

                // 4. Smart Insights Section
                item {
                    SmartInsightsCard(
                        healthInfo = healthInfo,
                        history = chargingHistory,
                        protectionConfig = protectionConfig
                    )
                }

                // 5. Recent Charging Sessions Timeline (Last 30 sessions)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Charging History (Recent)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (chargingHistory.isNotEmpty()) {
                            TextButton(
                                onClick = { showClearHistoryDialog = true },
                                modifier = Modifier.testTag("clear_charging_history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Clear History",
                                    tint = Color(0xFFFF5252),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Clear History",
                                    color = Color(0xFFFF5252),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                if (chargingHistory.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No charging sessions recorded yet.\nConnect a charger to begin automatic local logging.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(chargingHistory) { session ->
                        ChargingSessionItemCard(session = session)
                    }
                }

                // 6. Device Hardware Capabilities Card
                item {
                    DeviceHardwareCapabilitiesCard(capabilities = healthInfo.capabilities)
                }

                // 7. Interactive Simulation & Testing Bar
                item {
                    SimulationToggleCard(
                        showTools = showSimulationTools,
                        onToggle = { showSimulationTools = !showSimulationTools },
                        healthInfo = healthInfo,
                        onSimulateBatteryLevel = onSimulateBatteryLevel,
                        onSimulateTemperature = onSimulateTemperature,
                        onSimulatePlug = onSimulatePlug,
                        onTestTargetCelebration = onTestTargetCelebration
                    )
                }

                // Bottom padding
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Reset Insights Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Battery Insights?") },
            text = {
                Text(
                    "This will clear your local charging history, session telemetry, and insights calculations. Your visual Edge Lighting settings will NOT be changed."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetInsights()
                        showResetDialog = false
                        Toast.makeText(context, "Battery insights reset.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) {
                    Text("Reset Insights")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    // Clear History Confirmation Dialog
    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear Charging History?") },
            text = { Text("Are you sure you want to clear all ${chargingHistory.size} recorded local charging sessions?") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                        Toast.makeText(context, "Charging history cleared.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }

    // Export Sheet
    if (showExportSheet) {
        ModalBottomSheet(
            onDismissRequest = { showExportSheet = false },
            sheetState = exportSheetState,
            containerColor = Color(0xFF0F172A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Export Charging History (Local)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "History remains 100% on your device. Export session summaries in JSON or CSV format without cloud services.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FilterChip(
                        selected = exportFormatJson,
                        onClick = { exportFormatJson = true },
                        label = { Text("JSON Format") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.2f),
                            selectedLabelColor = Color(0xFF00E5FF)
                        )
                    )
                    FilterChip(
                        selected = !exportFormatJson,
                        onClick = { exportFormatJson = false },
                        label = { Text("CSV Spreadsheet") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.2f),
                            selectedLabelColor = Color(0xFF00E5FF)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val content = if (exportFormatJson) onExportJson() else onExportCsv()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Charging History", content))
                            Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                            scope.launch { exportSheetState.hide() }.invokeOnCompletion { showExportSheet = false }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                    ) {
                        Text("Copy to Clipboard", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            val content = if (exportFormatJson) onExportJson() else onExportCsv()
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Charging History Export")
                                putExtra(Intent.EXTRA_TEXT, content)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Export Charging History"))
                            scope.launch { exportSheetState.hide() }.invokeOnCompletion { showExportSheet = false }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Share...", color = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 1. HERO BATTERY STATUS CARD
// -------------------------------------------------------------------------------------------------
@Composable
private fun HeroBatteryStatusCard(
    healthInfo: BatteryHealthInfo,
    batteryColor: Color,
    isCharging: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                // Background Track
                CircularProgressIndicator(
                    progress = { 1.0f },
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White.copy(alpha = 0.08f),
                    strokeWidth = 12.dp
                )
                // Active Battery Progress Arc
                CircularProgressIndicator(
                    progress = { (healthInfo.percentage / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxSize(),
                    color = batteryColor,
                    strokeWidth = 12.dp
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${healthInfo.percentage}%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = if (isCharging) healthInfo.speedTier.label else healthInfo.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = batteryColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Badges row: Charging status, Plug type, Estimated Time Remaining
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val plugLabel = when (healthInfo.plugType) {
                    ChargingPlugType.AC -> "AC Power ⚡"
                    ChargingPlugType.WIRELESS -> "Wireless 🔋"
                    ChargingPlugType.USB -> "USB Cable ⚡"
                    else -> "Battery Discharging"
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = plugLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }

                if (isCharging && healthInfo.estimatedMinutesRemaining != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF00E5FF).copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "~${healthInfo.estimatedMinutesRemaining}m to full",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Estimated Capacity Info where supported by hardware
            Spacer(modifier = Modifier.height(12.dp))
            if (healthInfo.estimatedCapacityMah != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Estimated Capacity: ~${healthInfo.estimatedCapacityMah} mAh",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF22C55E).copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Estimated",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF22C55E),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 2. HARDWARE TELEMETRY GRID
// -------------------------------------------------------------------------------------------------
@Composable
private fun HardwareTelemetryGrid(healthInfo: BatteryHealthInfo) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Hardware Telemetry",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Temperature Card
            val tempC = healthInfo.temperatureCelsius
            val tempState = healthInfo.temperatureState
            val tempColor = Color(tempState.colorHex)

            TelemetryCard(
                title = "Battery Temperature",
                value = if (tempC != null) "%.1f°C".format(tempC) else "Not available",
                badgeText = tempState.label,
                badgeColor = tempColor,
                subtext = when (tempState) {
                    BatteryTemperatureState.NORMAL -> "Optimal operating range"
                    BatteryTemperatureState.WARM -> "Device warm during charging"
                    BatteryTemperatureState.HIGH -> "Cooling throttling active"
                    else -> "Informational telemetry"
                },
                modifier = Modifier.weight(1f)
            )

            // Voltage Card
            val voltMv = healthInfo.voltageMilliVolts
            val voltDisplay = if (voltMv != null) "%.2f V".format(voltMv / 1000.0f) else "Not available"

            TelemetryCard(
                title = "Battery Voltage",
                value = voltDisplay,
                badgeText = if (voltMv != null) "Device Reported" else null,
                badgeColor = Color(0xFF00E5FF),
                subtext = "Live terminal potential",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Reported Current Card
            val curUa = healthInfo.currentMicroAmps
            val curDisplay = if (curUa != null) "${curUa / 1000} mA" else "Not available"

            TelemetryCard(
                title = "Charging Current",
                value = curDisplay,
                badgeText = if (curUa != null) "Reported" else null,
                badgeColor = Color(0xFF38BDF8),
                subtext = "Direct battery current flow",
                modifier = Modifier.weight(1f)
            )

            // Estimated Power Card (Calculated only with reliable Voltage + Current)
            val powerW = healthInfo.estimatedPowerWatts
            val powerDisplay = if (powerW != null) "%.1f W".format(powerW) else "Not available"

            TelemetryCard(
                title = "Estimated Power",
                value = powerDisplay,
                badgeText = if (powerW != null) "Estimated" else null,
                badgeColor = Color(0xFFFFD700),
                subtext = if (powerW != null) "Voltage × Current" else "Requires current & voltage",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Health Status Card
            TelemetryCard(
                title = "Health Status",
                value = healthInfo.healthStatus.label,
                badgeText = "Android API",
                badgeColor = if (healthInfo.healthStatus == BatteryHealthStatus.GOOD) Color(0xFF00E676) else Color(0xFFFF9100),
                subtext = healthInfo.healthStatus.description,
                modifier = Modifier.weight(1f)
            )

            // Technology Card
            TelemetryCard(
                title = "Technology",
                value = healthInfo.technology ?: "Not available",
                badgeText = null,
                badgeColor = Color.White,
                subtext = "Chemical cell composition",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TelemetryCard(
    title: String,
    value: String,
    badgeText: String?,
    badgeColor: Color,
    subtext: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
                if (badgeText != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtext,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp
            )
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 3. SMART CHARGING PROTECTION & TARGET SETTINGS
// -------------------------------------------------------------------------------------------------
@Composable
private fun SmartChargingProtectionCard(
    protectionConfig: BatteryProtectionConfig,
    onUpdateProtectionConfig: (BatteryProtectionConfig) -> Unit,
    onTestTargetCelebration: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🎯 Smart Charging Target",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Visual reminder & animation target",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }

                Button(
                    onClick = onTestTargetCelebration,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                    modifier = Modifier.testTag("test_target_celebration_button")
                ) {
                    Text(
                        text = "Test Effect",
                        color = Color.Black,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Mode Selector
            Text(
                text = "Smart Charging Mode",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.8f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartChargingMode.entries.forEach { mode ->
                    val isSelected = protectionConfig.smartChargingMode == mode
                    FilterChip(
                        selected = isSelected,
                        onClick = { onUpdateProtectionConfig(protectionConfig.copy(smartChargingMode = mode)) },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.25f),
                            selectedLabelColor = Color(0xFF00E5FF),
                            labelColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                }
            }

            // Target Percentage Selector Chips
            Text(
                text = "Informational Target Percentage",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.8f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmartChargingTarget.entries.forEach { target ->
                    val isSelected = protectionConfig.smartTarget == target
                    FilterChip(
                        selected = isSelected,
                        onClick = { onUpdateProtectionConfig(protectionConfig.copy(smartTarget = target)) },
                        label = { Text("${target.percentage}%") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E676).copy(alpha = 0.25f),
                            selectedLabelColor = Color(0xFF00E676),
                            labelColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                }
            }

            // Target Reached Effect Selector
            Text(
                text = "Target Celebration Effect",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.8f)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TargetReachedEffect.entries.forEach { effect ->
                    val isSelected = protectionConfig.targetEffect == effect
                    FilterChip(
                        selected = isSelected,
                        onClick = { onUpdateProtectionConfig(protectionConfig.copy(targetEffect = effect)) },
                        label = { Text("${effect.emoji} ${effect.label}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00E5FF).copy(alpha = 0.2f),
                            selectedLabelColor = Color(0xFF00E5FF),
                            labelColor = Color.White.copy(alpha = 0.7f)
                        )
                    )
                }
            }

            // Notice text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Informational Target: This feature triggers custom edge visual celebrations when your battery reaches the configured threshold. It does not physically halt device charging circuitry.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 4. SMART CHARGING INSIGHTS CARD
// -------------------------------------------------------------------------------------------------
@Composable
private fun SmartInsightsCard(
    healthInfo: BatteryHealthInfo,
    history: List<ChargingSessionSummary>,
    protectionConfig: BatteryProtectionConfig
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "💡 Smart Insights",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // Live temperature insight
            val temp = healthInfo.temperatureCelsius
            if (temp != null) {
                val isWarm = temp >= 37.0f
                InsightItem(
                    emoji = if (isWarm) "🌡️" else "❄️",
                    text = if (isWarm) "Device is currently warm (%.1f°C). Charging animation quality is dynamically balanced.".format(temp)
                    else "Battery temperature is currently in optimal range (%.1f°C).".format(temp),
                    isHighlight = isWarm
                )
            }

            // Target adherence insight
            if (history.isNotEmpty()) {
                val reachedCount = history.count { it.targetReached }
                val pct = ((reachedCount.toFloat() / history.size) * 100f).toInt()
                InsightItem(
                    emoji = "🎯",
                    text = "Smart Target (${protectionConfig.smartTarget.percentage}%) reached in $reachedCount of last ${history.size} sessions ($pct%).",
                    isHighlight = false
                )
            } else {
                InsightItem(
                    emoji = "⚡",
                    text = "Connect your device to begin tracking local session statistics and thermal metrics.",
                    isHighlight = false
                )
            }

            // Power saver insight
            if (healthInfo.isBatterySaverActive) {
                InsightItem(
                    emoji = "🔋",
                    text = "Android Battery Saver is active. Visual effects are running in optimized power-saving mode.",
                    isHighlight = true
                )
            }
        }
    }
}

@Composable
private fun InsightItem(emoji: String, text: String, isHighlight: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isHighlight) Color(0xFFFF9100).copy(alpha = 0.1f) else Color.White.copy(alpha = 0.04f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp
        )
    }
}

// -------------------------------------------------------------------------------------------------
// 5. CHARGING SESSION ITEM CARD
// -------------------------------------------------------------------------------------------------
@Composable
private fun ChargingSessionItemCard(session: ChargingSessionSummary) {
    val dateFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(session.startTimeMs))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.5f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${session.plugType.label} • ${session.speedTier.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF00E5FF)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Progression e.g. 42% -> 85%
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${session.startBatteryPct}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        text = " → ",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF00E5FF)
                    )
                    Text(
                        text = "${session.endBatteryPct}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676)
                    )
                    val delta = session.endBatteryPct - session.startBatteryPct
                    if (delta > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(+$delta%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF00E676)
                        )
                    }
                }

                // Duration & Max Temp
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${session.durationMinutes} mins",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    if (session.maxTemperatureCelsius != null) {
                        Text(
                            text = "Max %.1f°C".format(session.maxTemperatureCelsius),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (session.maxTemperatureCelsius > 38f) Color(0xFFFF9100) else Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            if (session.insights.isNotEmpty()) {
                Text(
                    text = "• " + session.insights.joinToString("\n• "),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------------------------------------------
// 6. DEVICE HARDWARE CAPABILITIES CARD
// -------------------------------------------------------------------------------------------------
@Composable
private fun DeviceHardwareCapabilitiesCard(capabilities: com.example.model.DeviceBatteryCapabilities) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101726)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "📱 Device Hardware Capabilities",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Real Android framework interfaces verified on this hardware:",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            CapabilityRow("Battery Temperature Sensor", capabilities.hasTemperature)
            CapabilityRow("Battery Terminal Voltage", capabilities.hasVoltage)
            CapabilityRow("Android Health Status Constant", capabilities.hasHealthStatus)
            CapabilityRow("Battery Chemistry Technology", capabilities.hasTechnology)
            CapabilityRow("Reported Current Flow (uA)", capabilities.hasCurrent)
            CapabilityRow("Hardware Charge Counter (uAh)", capabilities.hasChargeCounter)
            CapabilityRow("Charge Time Remaining API", capabilities.hasChargeTimeRemaining)
            CapabilityRow("PowerManager Thermal Listener", capabilities.hasThermalStatusListener)
        }
    }
}

@Composable
private fun CapabilityRow(label: String, isSupported: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 12.sp
        )
        Text(
            text = if (isSupported) "Supported ✅" else "Not available",
            style = MaterialTheme.typography.labelSmall,
            color = if (isSupported) Color(0xFF00E676) else Color.White.copy(alpha = 0.4f),
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp
        )
    }
}

// -------------------------------------------------------------------------------------------------
// 7. SIMULATION & TESTING BAR
// -------------------------------------------------------------------------------------------------
@Composable
private fun SimulationToggleCard(
    showTools: Boolean,
    onToggle: () -> Unit,
    healthInfo: BatteryHealthInfo,
    onSimulateBatteryLevel: (Int) -> Unit,
    onSimulateTemperature: (Float) -> Unit,
    onSimulatePlug: (Boolean) -> Unit,
    onTestTargetCelebration: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131D31)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧪 Interactive Test & Simulation Bar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00E5FF)
                )
                Text(
                    text = if (showTools) "Hide ▲" else "Expand ▼",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF00E5FF)
                )
            }

            AnimatedVisibility(visible = showTools) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Simulate live charging conditions without waiting for physical charger events:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )

                    // Battery Level Slider
                    var simLevel by remember(healthInfo.percentage) { mutableFloatStateOf(healthInfo.percentage.toFloat()) }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Simulate Battery Level:", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            Text("${simLevel.toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = simLevel,
                            onValueChange = {
                                simLevel = it
                                onSimulateBatteryLevel(it.toInt())
                            },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00E5FF),
                                activeTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }

                    // Temperature Slider
                    var simTemp by remember(healthInfo.temperatureCelsius) { mutableFloatStateOf(healthInfo.temperatureCelsius ?: 32.0f) }
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Simulate Battery Temperature:", style = MaterialTheme.typography.labelSmall, color = Color.White)
                            Text("%.1f°C".format(simTemp), style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF9100), fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = simTemp,
                            onValueChange = {
                                simTemp = it
                                onSimulateTemperature(it)
                            },
                            valueRange = 20f..48f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFF9100),
                                activeTrackColor = Color(0xFFFF9100)
                            )
                        )
                    }

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSimulatePlug(true) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                        ) {
                            Text("Plug In", color = Color.Black, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onSimulatePlug(false) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                        ) {
                            Text("Unplug", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = onTestTargetCelebration,
                            modifier = Modifier.weight(1.2f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                        ) {
                            Text("Target Glow", color = Color.Black, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
