package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AnimationEasing
import com.example.model.AnimationLoopMode
import com.example.model.BUILT_IN_PRESETS
import com.example.model.CameraNotchConfig
import com.example.model.ColorMode
import com.example.model.CornerStyle
import com.example.model.CustomGradient
import com.example.model.Direction
import com.example.model.EdgeLightingConfig
import com.example.model.EdgeLightingPreset
import com.example.model.EdgeMargins
import com.example.model.EdgePosition
import com.example.model.EdgePresetType
import com.example.model.EdgeSelection
import com.example.model.EffectType
import com.example.model.GlowFalloff
import com.example.model.GlowPreset
import com.example.model.IndividualEdgesConfig
import com.example.model.NotchCutoutType
import com.example.model.PRESET_COLORS
import com.example.model.PerformanceMode
import com.example.model.SingleEdgeConfig
import com.example.model.SpeedPreset
import com.example.model.ThicknessPreset
import com.example.ui.components.ColorPickerControls
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    config: EdgeLightingConfig,
    customGradients: List<CustomGradient>,
    userPresets: List<EdgeLightingPreset>,
    onConfigChange: (EdgeLightingConfig) -> Unit,
    onOpenGradientEditor: () -> Unit,
    onSaveUserPreset: (EdgeLightingPreset) -> Unit,
    onDeleteUserPreset: (String) -> Unit,
    onDuplicatePreset: ((EdgeLightingPreset) -> Unit)? = null,
    onExportPresets: (() -> String)? = null,
    onImportPresets: ((String) -> Boolean)? = null,
    onOpenSmartTriggers: (() -> Unit)? = null,
    onOpenChargingAnimation: (() -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Expandable section states
    var isAppearanceExpanded by remember { mutableStateOf(true) }
    var isColorsExpanded by remember { mutableStateOf(true) }
    var isAnimationExpanded by remember { mutableStateOf(false) }
    var isEdgesExpanded by remember { mutableStateOf(false) }
    var isCornersExpanded by remember { mutableStateOf(false) }
    var isNotchRingExpanded by remember { mutableStateOf(false) }
    var isPerformanceExpanded by remember { mutableStateOf(false) }
    var isPresetsExpanded by remember { mutableStateOf(false) }

    // Dialog states
    var showSavePresetDialog by remember { mutableStateOf(false) }
    var presetNameInput by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renamePresetTarget by remember { mutableStateOf<EdgeLightingPreset?>(null) }
    var renamePresetInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Edge Customization",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Glow, geometry, colors & precision physics",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            presetNameInput = "${config.effectType.displayName} Preset"
                            showSavePresetDialog = true
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Save Preset", tint = Color(0xFF00E5FF))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF070A0F))
            )
        },
        containerColor = Color(0xFF070A0F),
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Charging Animation Quick Access Card
            if (onOpenChargingAnimation != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1C2B)),
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(Color(0xFF00E5FF), Color(0xFF00E676)))
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenChargingAnimation() }
                        .testTag("settings_open_charging_animation_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("⚡", fontSize = 18.sp)
                                }
                            }
                            Column {
                                Text(
                                    text = "Charging Animation",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "8 styles, battery level fill, glow, & duration tuning",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open",
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Smart Triggers Quick Access Card
            if (onOpenSmartTriggers != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101926)),
                    shape = RoundedCornerShape(18.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Brush.horizontalGradient(listOf(Color(0xFF00E5FF).copy(alpha = 0.5f), Color(0xFF7C4DFF).copy(alpha = 0.5f)))
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSmartTriggers() }
                        .testTag("settings_open_smart_triggers_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("⚡", fontSize = 18.sp)
                                }
                            }
                            Column {
                                Text(
                                    text = "Smart Event Triggers",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Configure app alerts, calls, charging & battery events",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open",
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // SECTION 1: APPEARANCE & GLOW
            CustomizationSectionCard(
                title = "Appearance & Glow",
                iconEmoji = "✨",
                isExpanded = isAppearanceExpanded,
                onToggleExpand = { isAppearanceExpanded = !isAppearanceExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Brightness (0-100%)
                    SettingSliderItem(
                        title = "Brightness",
                        value = config.brightness,
                        displayValue = "${(config.brightness * 100).toInt()}%",
                        onValueChange = { onConfigChange(config.copy(brightness = it)) }
                    )

                    // Opacity (0-100% independent)
                    SettingSliderItem(
                        title = "Border Opacity",
                        value = config.lightingOpacity,
                        displayValue = "${(config.lightingOpacity * 100).toInt()}%",
                        onValueChange = { onConfigChange(config.copy(lightingOpacity = it)) }
                    )

                    // Effect Intensity (0-100%)
                    SettingSliderItem(
                        title = "Effect Intensity",
                        value = config.effectIntensity,
                        displayValue = "${(config.effectIntensity * 100).toInt()}%",
                        onValueChange = { onConfigChange(config.copy(effectIntensity = it)) }
                    )

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    // Glow Intensity (0-100%)
                    SettingSliderItem(
                        title = "Glow Intensity",
                        value = config.glowIntensity,
                        displayValue = "${(config.glowIntensity * 100).toInt()}%",
                        onValueChange = {
                            val preset = GlowPreset.fromPercentage((it * 100).toInt())
                            onConfigChange(config.copy(glowIntensity = it, glow = preset))
                        }
                    )

                    // Glow Spread (0.5x - 2.5x)
                    SettingSliderItem(
                        title = "Glow Spread",
                        value = (config.glowSpread - 0.5f) / 2.0f,
                        displayValue = "${String.format("%.1f", config.glowSpread)}×",
                        onValueChange = { onConfigChange(config.copy(glowSpread = 0.5f + it * 2.0f)) }
                    )

                    // Glow Falloff (Soft, Smooth, Sharp)
                    Column {
                        Text("Glow Falloff", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GlowFalloff.entries.forEach { falloff ->
                                val isSelected = config.glowFalloff == falloff
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onConfigChange(config.copy(glowFalloff = falloff)) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = falloff.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 2: COLORS & GRADIENT
            CustomizationSectionCard(
                title = "Colors & Gradient Engine",
                iconEmoji = "🎨",
                isExpanded = isColorsExpanded,
                onToggleExpand = { isColorsExpanded = !isColorsExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Color Mode Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ColorMode.entries.forEach { mode ->
                            val isSelected = config.colorMode == mode
                            Surface(
                                color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onConfigChange(config.copy(colorMode = mode)) }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = mode.label,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    when (config.colorMode) {
                        ColorMode.SINGLE_COLOR -> {
                            ColorPickerControls(
                                currentColorHex = config.colorHex,
                                onColorChanged = { onConfigChange(config.copy(colorHex = it)) },
                                title = "Primary Beam Color"
                            )
                        }

                        ColorMode.GRADIENT -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Active Gradient Preset",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                    TextButton(onClick = onOpenGradientEditor) {
                                        Text("Open Full Editor →", color = Color(0xFF7C4DFF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    customGradients.forEach { grad ->
                                        val isCurrent = config.activeGradientId == grad.id
                                        val gradColors = grad.stops.map { Color(it.colorHex) }
                                        Surface(
                                            color = if (isCurrent) Color(0xFF00E5FF).copy(alpha = 0.18f) else Color(0xFF161F2E),
                                            shape = RoundedCornerShape(12.dp),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isCurrent) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.08f)
                                            ),
                                            modifier = Modifier.clickable {
                                                onConfigChange(config.copy(activeGradientId = grad.id))
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(Brush.horizontalGradient(gradColors))
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = grad.name,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isCurrent) Color(0xFF00E5FF) else Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        ColorMode.DYNAMIC -> {
                            Surface(
                                color = Color(0xFF161F2E),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Dynamic mode smoothly cycles through the entire color spectrum in real-time according to effect physics.",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        ColorMode.PER_EDGE -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Independent Edge Colors",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )

                                val edgeColors = listOf(
                                    "Top Edge" to config.perEdgeColors.topColorHex,
                                    "Right Edge" to config.perEdgeColors.rightColorHex,
                                    "Bottom Edge" to config.perEdgeColors.bottomColorHex,
                                    "Left Edge" to config.perEdgeColors.leftColorHex
                                )

                                edgeColors.forEachIndexed { index, (label, colorHex) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF161F2E))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(label, color = Color.White, fontSize = 12.sp)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            PRESET_COLORS.take(5).forEach { preset ->
                                                Surface(
                                                    color = Color(preset.hex),
                                                    shape = CircleShape,
                                                    border = if ((preset.hex and 0xFFFFFF) == (colorHex and 0xFFFFFF)) {
                                                        androidx.compose.foundation.BorderStroke(2.dp, Color.White)
                                                    } else null,
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clickable {
                                                            val updated = when (index) {
                                                                0 -> config.perEdgeColors.copy(topColorHex = preset.hex)
                                                                1 -> config.perEdgeColors.copy(rightColorHex = preset.hex)
                                                                2 -> config.perEdgeColors.copy(bottomColorHex = preset.hex)
                                                                else -> config.perEdgeColors.copy(leftColorHex = preset.hex)
                                                            }
                                                            onConfigChange(config.copy(perEdgeColors = updated))
                                                        }
                                                ) {}
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 3: ANIMATION & PHYSICS
            CustomizationSectionCard(
                title = "Animation & Physics",
                iconEmoji = "🎬",
                isExpanded = isAnimationExpanded,
                onToggleExpand = { isAnimationExpanded = !isAnimationExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Speed Slider (0.1x to 5.0x)
                    SettingSliderItem(
                        title = "Animation Speed",
                        value = (config.customSpeed - 0.1f) / 4.9f,
                        displayValue = "${String.format("%.2f", config.customSpeed)}×",
                        onValueChange = {
                            val newSpeed = 0.1f + it * 4.9f
                            val preset = SpeedPreset.fromMultiplier(newSpeed)
                            onConfigChange(config.copy(customSpeed = newSpeed, speed = preset))
                        }
                    )

                    // Direction
                    Column {
                        Text("Flow Direction", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Direction.entries.forEach { dir ->
                                val isSelected = config.direction == dir
                                Surface(
                                    color = if (isSelected) Color(0xFF7C4DFF).copy(alpha = 0.25f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF7C4DFF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onConfigChange(config.copy(direction = dir)) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = dir.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color(0xFFB388FF) else Color.White.copy(alpha = 0.7f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Animation Easing Curves
                    Column {
                        Text("Animation Easing Curve", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimationEasing.entries.forEach { easing ->
                                val isSelected = config.animationEasing == easing
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier.clickable { onConfigChange(config.copy(animationEasing = easing)) }
                                ) {
                                    Text(
                                        text = easing.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Animation Loop Mode
                    Column {
                        Text("Loop Mode", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimationLoopMode.entries.forEach { loop ->
                                val isSelected = config.animationLoopMode == loop
                                Surface(
                                    color = if (isSelected) Color(0xFFFF4081).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFFFF4081) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier.clickable { onConfigChange(config.copy(animationLoopMode = loop)) }
                                ) {
                                    Text(
                                        text = loop.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color(0xFFFF4081) else Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 4: EDGES & MARGINS
            CustomizationSectionCard(
                title = "Edges, Thickness & Margins",
                iconEmoji = "📐",
                isExpanded = isEdgesExpanded,
                onToggleExpand = { isEdgesExpanded = !isEdgesExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Quick Edge Preset Templates
                    Column {
                        Text("Edge Layout Presets", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EdgePresetType.entries.forEach { presetType ->
                                Surface(
                                    color = Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                                    modifier = Modifier.clickable {
                                        when (presetType) {
                                            EdgePresetType.FULL_SCREEN -> onConfigChange(config.copy(edgeSelection = EdgeSelection(true, true, true, true), isCornerOnly = false))
                                            EdgePresetType.TOP_BOTTOM -> onConfigChange(config.copy(edgeSelection = EdgeSelection(true, false, true, false), isCornerOnly = false))
                                            EdgePresetType.LEFT_RIGHT -> onConfigChange(config.copy(edgeSelection = EdgeSelection(false, true, false, true), isCornerOnly = false))
                                            EdgePresetType.CORNERS_ONLY -> onConfigChange(config.copy(isCornerOnly = true))
                                            EdgePresetType.MINIMAL -> onConfigChange(config.copy(customThicknessDp = 4f, thickness = ThicknessPreset.THIN, isCornerOnly = false))
                                            EdgePresetType.STATUS_STYLE -> onConfigChange(config.copy(edgeSelection = EdgeSelection(true, false, false, false), isCornerOnly = false))
                                            EdgePresetType.BOTTOM_STYLE -> onConfigChange(config.copy(edgeSelection = EdgeSelection(false, false, true, false), isCornerOnly = false))
                                        }
                                    }
                                ) {
                                    Text(
                                        text = "${presetType.iconEmoji} ${presetType.label}",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Thickness Slider (2dp - 36dp)
                    SettingSliderItem(
                        title = "Border Thickness",
                        value = (config.customThicknessDp - 2f) / 34f,
                        displayValue = "${config.customThicknessDp.toInt()} dp",
                        onValueChange = {
                            val newThickness = 2f + it * 34f
                            val preset = ThicknessPreset.fromDp(newThickness)
                            onConfigChange(config.copy(customThicknessDp = newThickness, thickness = preset))
                        }
                    )

                    // Edge Position (Inside, Center, Outside)
                    Column {
                        Text("Edge Alignment Position", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EdgePosition.entries.forEach { pos ->
                                val isSelected = config.edgePosition == pos
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onConfigChange(config.copy(edgePosition = pos)) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = pos.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Individual Edge Toggles (Top, Right, Bottom, Left)
                    Column {
                        Text("Active Display Edges", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val edgeList = listOf(
                                "Top" to config.edgeSelection.top,
                                "Right" to config.edgeSelection.right,
                                "Bottom" to config.edgeSelection.bottom,
                                "Left" to config.edgeSelection.left
                            )
                            edgeList.forEachIndexed { index, (label, active) ->
                                Surface(
                                    color = if (active) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (active) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            val updated = when (index) {
                                                0 -> config.edgeSelection.copy(top = !active)
                                                1 -> config.edgeSelection.copy(right = !active)
                                                2 -> config.edgeSelection.copy(bottom = !active)
                                                else -> config.edgeSelection.copy(left = !active)
                                            }
                                            onConfigChange(config.copy(edgeSelection = updated))
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                            color = if (active) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.6f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Custom Edge Margins
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Custom Inward Margins (dp)", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))

                        SettingSliderItem(
                            title = "Top Margin",
                            value = config.margins.topDp / 48f,
                            displayValue = "${config.margins.topDp.toInt()} dp",
                            onValueChange = { onConfigChange(config.copy(margins = config.margins.copy(topDp = it * 48f))) }
                        )

                        SettingSliderItem(
                            title = "Bottom Margin",
                            value = config.margins.bottomDp / 48f,
                            displayValue = "${config.margins.bottomDp.toInt()} dp",
                            onValueChange = { onConfigChange(config.copy(margins = config.margins.copy(bottomDp = it * 48f))) }
                        )
                    }
                }
            }

            // SECTION 5: CORNERS & CUTOUTS
            CustomizationSectionCard(
                title = "Corners & Display Cutouts",
                iconEmoji = "⭕",
                isExpanded = isCornersExpanded,
                onToggleExpand = { isCornersExpanded = !isCornersExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Corner Style
                    Column {
                        Text("Corner Mode", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CornerStyle.entries.forEach { style ->
                                val isSelected = config.cornerStyle == style
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onConfigChange(config.copy(cornerStyle = style)) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = style.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Corner Radius Slider (0 - 64dp)
                    SettingSliderItem(
                        title = "Corner Radius",
                        value = config.cornerRadiusDp / 64f,
                        displayValue = "${config.cornerRadiusDp.toInt()} dp",
                        onValueChange = { onConfigChange(config.copy(cornerRadiusDp = it * 64f, cornerStyle = CornerStyle.CUSTOM)) }
                    )

                    // Corner-Only Accent Mode Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF161F2E))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Corner-Only Mode", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("Glow only at the 4 display corners", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                        Switch(
                            checked = config.isCornerOnly,
                            onCheckedChange = { onConfigChange(config.copy(isCornerOnly = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }

                    if (config.isCornerOnly) {
                        SettingSliderItem(
                            title = "Corner Arm Length",
                            value = (config.cornerLengthPercent - 0.05f) / 0.35f,
                            displayValue = "${(config.cornerLengthPercent * 100).toInt()}%",
                            onValueChange = { onConfigChange(config.copy(cornerLengthPercent = 0.05f + it * 0.35f)) }
                        )
                    }
                }
            }

            // SECTION: CAMERA NOTCH & PUNCH-HOLE RING
            CustomizationSectionCard(
                title = "Camera Notch & Punch-Hole Ring",
                iconEmoji = "📷",
                isExpanded = isNotchRingExpanded,
                onToggleExpand = { isNotchRingExpanded = !isNotchRingExpanded }
            ) {
                val notch = config.cameraNotch
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Master Notch Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF161F2E))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enable Camera Notch Ring", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("Draw dynamic neon pulse around front camera cutout", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                        Switch(
                            checked = notch.isEnabled,
                            onCheckedChange = { onConfigChange(config.copy(cameraNotch = notch.copy(isEnabled = it))) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }

                    // Cutout Placement Type
                    Column {
                        Text("Cutout Position & Shape", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NotchCutoutType.entries.forEach { type ->
                                val isSelected = notch.cutoutType == type
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onConfigChange(config.copy(cameraNotch = notch.copy(cutoutType = type))) }
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    ) {
                                        Text(text = type.emoji, fontSize = 14.sp)
                                        Text(
                                            text = type.label.substringBefore(" "),
                                            fontSize = 9.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Radius Slider (12dp to 48dp)
                    SettingSliderItem(
                        title = "Notch Ring Radius",
                        value = (notch.ringRadiusDp - 12f) / 36f,
                        displayValue = "${notch.ringRadiusDp.toInt()} dp",
                        onValueChange = { onConfigChange(config.copy(cameraNotch = notch.copy(ringRadiusDp = 12f + it * 36f))) }
                    )

                    // Stroke Width Slider (1.5dp to 8dp)
                    SettingSliderItem(
                        title = "Ring Glow Thickness",
                        value = (notch.ringThicknessDp - 1.5f) / 6.5f,
                        displayValue = "${String.format("%.1f", notch.ringThicknessDp)} dp",
                        onValueChange = { onConfigChange(config.copy(cameraNotch = notch.copy(ringThicknessDp = 1.5f + it * 6.5f))) }
                    )

                    // Glow Intensity Slider
                    SettingSliderItem(
                        title = "Ring Glow Intensity",
                        value = notch.ringGlowIntensity,
                        displayValue = "${(notch.ringGlowIntensity * 100).toInt()}%",
                        onValueChange = { onConfigChange(config.copy(cameraNotch = notch.copy(ringGlowIntensity = it))) }
                    )

                    // Pulse Breathing Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF161F2E))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Breathing Pulse Effect", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("Continuous subtle glow animation around camera", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                        Switch(
                            checked = notch.isPulseAnimationEnabled,
                            onCheckedChange = { onConfigChange(config.copy(cameraNotch = notch.copy(isPulseAnimationEnabled = it))) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }
                }
            }

            // SECTION 6: PERFORMANCE & BATTERY
            CustomizationSectionCard(
                title = "Performance & AMOLED",
                iconEmoji = "⚡",
                isExpanded = isPerformanceExpanded,
                onToggleExpand = { isPerformanceExpanded = !isPerformanceExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Profile Selectors
                    Column {
                        Text("Performance Profile", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PerformanceMode.entries.forEach { mode ->
                                val isSelected = config.performanceMode == mode
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onConfigChange(config.copy(performanceMode = mode)) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = mode.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // AMOLED True Black Optimization
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF161F2E))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("AMOLED Screen Optimization", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("Ensures 100% transparent pixel pass-through in center", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                        Switch(
                            checked = config.isAmoledOptimized,
                            onCheckedChange = { onConfigChange(config.copy(isAmoledOptimized = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }

                    // Adaptive FPS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF161F2E))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Adaptive Frame Pacing", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text("Automatically match device display refresh rate", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                        Switch(
                            checked = config.isAdaptiveFpsEnabled,
                            onCheckedChange = { onConfigChange(config.copy(isAdaptiveFpsEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }
                }
            }

            // SECTION 7: PRESETS MANAGER
            CustomizationSectionCard(
                title = "Preset Management & Cloud/Export",
                iconEmoji = "💾",
                isExpanded = isPresetsExpanded,
                onToggleExpand = { isPresetsExpanded = !isPresetsExpanded }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Import / Export toolbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val json = onExportPresets?.invoke() ?: ""
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Edge Lighting Presets", json)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Presets JSON copied to clipboard!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2838)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Export", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { showImportDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2838)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FileUpload, contentDescription = "Import", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Import", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                presetNameInput = "${config.effectType.displayName} Preset"
                                showSavePresetDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Preset List
                    userPresets.forEach { preset ->
                        val isCurrent = config.effectType == preset.effectType && config.colorHex == preset.colorHex
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) Color(0xFF132033) else Color(0xFF101622)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isCurrent) 1.5.dp else 1.dp,
                                    color = if (isCurrent) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.08f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f).clickable {
                                        onConfigChange(
                                            config.copy(
                                                effectType = preset.effectType,
                                                colorMode = preset.colorMode,
                                                colorHex = preset.colorHex,
                                                secondaryColorHex = preset.secondaryColorHex,
                                                activeGradientId = preset.activeGradientId,
                                                brightness = preset.brightness,
                                                lightingOpacity = preset.lightingOpacity,
                                                effectIntensity = preset.effectIntensity,
                                                customThicknessDp = preset.customThicknessDp,
                                                thickness = preset.thickness,
                                                glow = preset.glow,
                                                glowIntensity = preset.glowIntensity,
                                                speed = preset.speed,
                                                customSpeed = preset.customSpeed,
                                                direction = preset.direction,
                                                isCornerOnly = preset.isCornerOnly,
                                                cornerRadiusDp = preset.cornerRadiusDp,
                                                cornerStyle = preset.cornerStyle,
                                                edgePosition = preset.edgePosition
                                            )
                                        )
                                    }
                                ) {
                                    Surface(
                                        color = Color(preset.colorHex),
                                        shape = CircleShape,
                                        modifier = Modifier.size(16.dp)
                                    ) {}
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = preset.name,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrent) Color(0xFF00E5FF) else Color.White,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "${preset.effectType.displayName} • ${preset.thickness.label} • ${preset.speed.label}",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    // Duplicate
                                    IconButton(
                                        onClick = { onDuplicatePreset?.invoke(preset) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                    }

                                    if (!preset.isBuiltIn) {
                                        // Rename
                                        IconButton(
                                            onClick = {
                                                renamePresetTarget = preset
                                                renamePresetInput = preset.name
                                                showRenameDialog = true
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Rename", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                        }

                                        // Delete
                                        IconButton(
                                            onClick = { onDeleteUserPreset(preset.id) },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Save Preset Dialog
    if (showSavePresetDialog) {
        AlertDialog(
            onDismissRequest = { showSavePresetDialog = false },
            title = { Text("Save Current Preset") },
            text = {
                OutlinedTextField(
                    value = presetNameInput,
                    onValueChange = { presetNameInput = it },
                    label = { Text("Preset Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nameToSave = presetNameInput.trim().ifEmpty { "My Preset" }
                        val preset = EdgeLightingPreset(
                            id = UUID.randomUUID().toString(),
                            name = nameToSave,
                            effectType = config.effectType,
                            colorMode = config.colorMode,
                            colorHex = config.colorHex,
                            secondaryColorHex = config.secondaryColorHex,
                            activeGradientId = config.activeGradientId,
                            brightness = config.brightness,
                            lightingOpacity = config.lightingOpacity,
                            effectIntensity = config.effectIntensity,
                            customThicknessDp = config.customThicknessDp,
                            thickness = config.thickness,
                            glow = config.glow,
                            glowIntensity = config.glowIntensity,
                            speed = config.speed,
                            customSpeed = config.customSpeed,
                            direction = config.direction,
                            animationEasing = config.animationEasing,
                            animationLoopMode = config.animationLoopMode,
                            isCornerOnly = config.isCornerOnly,
                            cornerRadiusDp = config.cornerRadiusDp,
                            cornerStyle = config.cornerStyle,
                            edgePosition = config.edgePosition,
                            isFavorite = true,
                            isBuiltIn = false
                        )
                        onSaveUserPreset(preset)
                        showSavePresetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                ) {
                    Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSavePresetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Rename Preset Dialog
    if (showRenameDialog && renamePresetTarget != null) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Preset") },
            text = {
                OutlinedTextField(
                    value = renamePresetInput,
                    onValueChange = { renamePresetInput = it },
                    label = { Text("New Preset Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = renamePresetTarget
                        if (target != null) {
                            onSaveUserPreset(target.copy(name = renamePresetInput.trim().ifEmpty { "Preset" }))
                        }
                        showRenameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                ) {
                    Text("Rename", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Import Presets Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Presets from JSON") },
            text = {
                OutlinedTextField(
                    value = importJsonText,
                    onValueChange = { importJsonText = it },
                    placeholder = { Text("Paste JSON array here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val success = onImportPresets?.invoke(importJsonText) ?: false
                        if (success) {
                            Toast.makeText(context, "Presets imported successfully!", Toast.LENGTH_SHORT).show()
                            showImportDialog = false
                        } else {
                            Toast.makeText(context, "Invalid presets JSON format", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                ) {
                    Text("Import", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CustomizationSectionCard(
    title: String,
    iconEmoji: String,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpand() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(iconEmoji, fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = Color.White.copy(alpha = 0.6f)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    content()
                }
            }
        }
    }
}

@Composable
fun SettingSliderItem(
    title: String,
    value: Float,
    displayValue: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = displayValue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E5FF)
            )
        }

        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF00E5FF),
                activeTrackColor = Color(0xFF00E5FF)
            )
        )
    }
}
