package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ColorStop
import com.example.model.CustomGradient
import com.example.model.Direction
import com.example.model.GradientType
import com.example.ui.components.ColorPickerControls
import java.util.UUID
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GradientEditorScreen(
    currentGradientId: String?,
    customGradients: List<CustomGradient>,
    onApplyGradient: (CustomGradient) -> Unit,
    onSaveGradient: (CustomGradient) -> Unit,
    onDeleteGradient: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initialGradient = remember(currentGradientId, customGradients) {
        customGradients.firstOrNull { it.id == currentGradientId }
            ?: customGradients.firstOrNull()
            ?: CustomGradient(
                id = UUID.randomUUID().toString(),
                name = "My Custom Gradient",
                stops = listOf(
                    ColorStop(0xFF00E5FF, 0.0f),
                    ColorStop(0xFF7C4DFF, 0.5f),
                    ColorStop(0xFFFF4081, 1.0f)
                ),
                isPreset = false
            )
    }

    var stops by remember { mutableStateOf(initialGradient.stops.sortedBy { it.position }) }
    var selectedStopIndex by remember { mutableIntStateOf(0) }
    var gradientName by remember { mutableStateOf(if (initialGradient.isPreset) "${initialGradient.name} (Custom)" else initialGradient.name) }
    var direction by remember { mutableStateOf(initialGradient.direction) }
    var gradientType by remember { mutableStateOf(initialGradient.gradientType) }
    var speedMultiplier by remember { mutableFloatStateOf(initialGradient.speedMultiplier) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameTargetId by remember { mutableStateOf<String?>(null) }
    var renameInput by remember { mutableStateOf("") }

    var gradientBarWidthPx by remember { mutableFloatStateOf(0f) }

    val brushColors = remember(stops) {
        if (stops.isEmpty()) listOf(Color.Cyan, Color.Magenta)
        else if (stops.size == 1) listOf(Color(stops[0].colorHex), Color(stops[0].colorHex))
        else stops.map { Color(it.colorHex) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Gradient Engine",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "2–8 stop timelines, flow types & color models",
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Preview Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Simulated Display Edge with Gradient Glow
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF060910))
                            .border(
                                width = 4.dp,
                                brush = Brush.horizontalGradient(brushColors),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = gradientName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Gradient Interactive Slider Timeline
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .onGloballyPositioned { coordinates ->
                                gradientBarWidthPx = coordinates.size.width.toFloat()
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        // Background gradient track
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.horizontalGradient(brushColors))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        )

                        // Color Stop Pins
                        stops.forEachIndexed { index, stop ->
                            val isSelected = index == selectedStopIndex
                            val offsetXPx = stop.position * (gradientBarWidthPx - 28.dp.value * 2f).coerceAtLeast(0f)

                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(offsetXPx.roundToInt(), 0) }
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color(stop.colorHex))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.5.dp,
                                        color = if (isSelected) Color.White else Color.Black.copy(alpha = 0.6f),
                                        shape = CircleShape
                                    )
                                    .clickable { selectedStopIndex = index }
                                    .pointerInput(index) {
                                        detectDragGestures { change, dragAmount ->
                                            change.consume()
                                            if (gradientBarWidthPx > 0) {
                                                val deltaNorm = dragAmount.x / gradientBarWidthPx
                                                val newPos = (stop.position + deltaNorm).coerceIn(0.0f, 1.0f)
                                                val updated = stops.toMutableList()
                                                updated[index] = stop.copy(position = newPos)
                                                stops = updated
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Active Pin",
                                        tint = if (stop.colorHex == 0xFFFFFFFFL || stop.colorHex == 0xFFFFEA00L) Color.Black else Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Stop Manipulation Action Toolbar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Stops: ${stops.size}/8",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Add Stop (clamped to max 8)
                            Button(
                                onClick = {
                                    if (stops.size < 8) {
                                        val newPos = if (stops.isNotEmpty()) (stops.last().position + 0.1f).coerceIn(0f, 1f) else 0.5f
                                        val newStops = stops.toMutableList()
                                        newStops.add(ColorStop(0xFF00E5FF, newPos))
                                        stops = newStops.sortedBy { it.position }
                                        selectedStopIndex = stops.lastIndex
                                    }
                                },
                                enabled = stops.size < 8,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2838)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Stop", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add", fontSize = 11.sp, color = Color.White)
                            }

                            // Delete Stop (clamped to min 2)
                            Button(
                                onClick = {
                                    if (stops.size > 2) {
                                        val newStops = stops.toMutableList()
                                        newStops.removeAt(selectedStopIndex.coerceIn(0, stops.lastIndex))
                                        stops = newStops
                                        selectedStopIndex = selectedStopIndex.coerceAtMost(stops.lastIndex)
                                    }
                                },
                                enabled = stops.size > 2,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E1A22)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Stop", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Delete", fontSize = 11.sp, color = Color(0xFFFF5252))
                            }

                            // Reverse Gradient
                            Button(
                                onClick = {
                                    val reversed = stops.map { it.copy(position = 1.0f - it.position) }.sortedBy { it.position }
                                    stops = reversed
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2838)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = "Reverse", tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reverse", fontSize = 11.sp, color = Color(0xFF00E5FF))
                            }
                        }
                    }
                }
            }

            // Stop Position Fine-Tuning Slider
            if (selectedStopIndex in stops.indices) {
                val currentStop = stops[selectedStopIndex]
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Stop #${selectedStopIndex + 1} Position",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${(currentStop.position * 100).toInt()}%",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E5FF),
                                fontSize = 13.sp
                            )
                        }

                        Slider(
                            value = currentStop.position,
                            onValueChange = { newPos ->
                                val updated = stops.toMutableList()
                                updated[selectedStopIndex] = currentStop.copy(position = newPos)
                                stops = updated
                            },
                            valueRange = 0.0f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF00E5FF),
                                activeTrackColor = Color(0xFF00E5FF)
                            )
                        )
                    }
                }

                // Dedicated Color Editor for Selected Stop
                ColorPickerControls(
                    currentColorHex = currentStop.colorHex,
                    onColorChanged = { newHex ->
                        val updated = stops.toMutableList()
                        updated[selectedStopIndex] = currentStop.copy(colorHex = newHex)
                        stops = updated
                    },
                    title = "Stop #${selectedStopIndex + 1} Color Model"
                )
            }

            // Flow & Animation Settings
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101622)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Gradient Flow & Physics",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )

                    // Gradient Type Selection (Flowing, Linear, Sweep, Circular)
                    Column {
                        Text("Gradient Type", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            GradientType.entries.forEach { type ->
                                val isSelected = gradientType == type
                                Surface(
                                    color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.2f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { gradientType = type }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = type.label,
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

                    // Flow Direction
                    Column {
                        Text("Direction", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Direction.entries.forEach { dir ->
                                val isSelected = direction == dir
                                Surface(
                                    color = if (isSelected) Color(0xFF7C4DFF).copy(alpha = 0.25f) else Color(0xFF1E2838),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF7C4DFF) else Color.White.copy(alpha = 0.06f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { direction = dir }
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

                    // Speed Multiplier
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Flow Speed", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                            Text("${String.format("%.2f", speedMultiplier)}×", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
                        }
                        Slider(
                            value = speedMultiplier,
                            onValueChange = { speedMultiplier = it },
                            valueRange = 0.1f..3.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF7C4DFF),
                                activeTrackColor = Color(0xFF7C4DFF)
                            )
                        )
                    }
                }
            }

            // Saved Gradients Library Section
            Column {
                Text(
                    text = "GRADIENT LIBRARY",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                    color = Color.White.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    customGradients.forEach { grad ->
                        val isSelected = grad.name == gradientName
                        val gradColors = grad.stops.map { Color(it.colorHex) }

                        Surface(
                            color = if (isSelected) Color(0xFF00E5FF).copy(alpha = 0.15f) else Color(0xFF131A26),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier.clickable {
                                gradientName = grad.name
                                stops = grad.stops.sortedBy { it.position }
                                direction = grad.direction
                                gradientType = grad.gradientType
                                speedMultiplier = grad.speedMultiplier
                                selectedStopIndex = 0
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Brush.horizontalGradient(gradColors))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = grad.name,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF00E5FF) else Color.White
                                )

                                if (!grad.isPreset) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = {
                                            renameTargetId = grad.id
                                            renameInput = grad.name
                                            showRenameDialog = true
                                        },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Rename", tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(12.dp))
                                    }
                                    IconButton(
                                        onClick = { onDeleteGradient(grad.id) },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons (Save & Apply)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showSaveDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Save as New", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save As...")
                }

                Button(
                    onClick = {
                        val updatedGradient = CustomGradient(
                            id = initialGradient.id.ifEmpty { UUID.randomUUID().toString() },
                            name = gradientName,
                            stops = stops.sortedBy { it.position },
                            direction = direction,
                            gradientType = gradientType,
                            speedMultiplier = speedMultiplier,
                            isPreset = false
                        )
                        onSaveGradient(updatedGradient)
                        onApplyGradient(updatedGradient)
                        onBack()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("btn_apply_gradient")
                ) {
                    Text("Apply & Use", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Save As Dialog
    if (showSaveDialog) {
        var newNameInput by remember { mutableStateOf(gradientName) }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Custom Gradient") },
            text = {
                OutlinedTextField(
                    value = newNameInput,
                    onValueChange = { newNameInput = it },
                    label = { Text("Gradient Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nameToSave = newNameInput.trim().ifEmpty { "Custom Gradient" }
                        val custom = CustomGradient(
                            id = UUID.randomUUID().toString(),
                            name = nameToSave,
                            stops = stops.sortedBy { it.position },
                            direction = direction,
                            gradientType = gradientType,
                            speedMultiplier = speedMultiplier,
                            isPreset = false
                        )
                        onSaveGradient(custom)
                        onApplyGradient(custom)
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                ) {
                    Text("Save", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Rename Dialog
    if (showRenameDialog && renameTargetId != null) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Gradient") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("New Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val existing = customGradients.firstOrNull { it.id == renameTargetId }
                        if (existing != null) {
                            onSaveGradient(existing.copy(name = renameInput.trim().ifEmpty { "Gradient" }))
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
}
