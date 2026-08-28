package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AnimationEasing
import com.example.model.AnimationLoopMode
import com.example.model.BUILT_IN_GRADIENTS
import com.example.model.BUILT_IN_PRESETS
import com.example.model.ChargingAnimationConfig
import com.example.model.ChargingAnimationStyle
import com.example.model.ChargingBatterySaverMode
import com.example.model.ChargingColorMode
import com.example.model.ChargingDuration
import com.example.model.ChargingLoopMode
import com.example.model.ChargingStopBehavior
import com.example.model.ColorMode
import com.example.model.ColorStop
import com.example.model.CornerStyle
import com.example.model.CustomGradient
import com.example.model.Direction
import com.example.model.EdgeLightingConfig
import com.example.model.EdgeLightingPreset
import com.example.model.EdgeMargins
import com.example.model.EdgePosition
import com.example.model.EdgeSelection
import com.example.model.EffectType
import com.example.model.FullBatteryCompletionEffect
import com.example.model.FullBatteryThreshold
import com.example.model.GlowFalloff
import com.example.model.GlowPreset
import com.example.model.GradientType
import com.example.model.IndividualEdgesConfig
import com.example.model.PerEdgeColors
import com.example.model.PerformanceMode
import com.example.model.SingleEdgeConfig
import com.example.model.SpeedPreset
import com.example.model.ThicknessPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class EdgeLightingPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _configFlow = MutableStateFlow(loadConfig())
    val configFlow: StateFlow<EdgeLightingConfig> = _configFlow.asStateFlow()

    private val _customGradientsFlow = MutableStateFlow(loadCustomGradients())
    val customGradientsFlow: StateFlow<List<CustomGradient>> = _customGradientsFlow.asStateFlow()

    private val _userPresetsFlow = MutableStateFlow(loadUserPresets())
    val userPresetsFlow: StateFlow<List<EdgeLightingPreset>> = _userPresetsFlow.asStateFlow()

    private val _customChargingPresetsFlow = MutableStateFlow(loadCustomChargingPresets())
    val customChargingPresetsFlow: StateFlow<List<com.example.model.CustomChargingPreset>> = _customChargingPresetsFlow.asStateFlow()

    private val preferenceChangeListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _configFlow.value = loadConfig()
        _customGradientsFlow.value = loadCustomGradients()
        _userPresetsFlow.value = loadUserPresets()
        _customChargingPresetsFlow.value = loadCustomChargingPresets()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    fun getConfig(): EdgeLightingConfig = _configFlow.value

    fun updateConfig(config: EdgeLightingConfig) {
        prefs.edit()
            .putBoolean(KEY_IS_ENABLED, config.isEnabled)
            .putString(KEY_EFFECT_TYPE, config.effectType.name)
            .putString(KEY_COLOR_MODE, config.colorMode.name)
            .putLong(KEY_COLOR_HEX, config.colorHex)
            .putLong(KEY_SECONDARY_COLOR_HEX, config.secondaryColorHex)
            .putString(KEY_ACTIVE_GRADIENT_ID, config.activeGradientId)
            .putString(KEY_GRADIENT_TYPE, config.gradientType.name)
            .putFloat(KEY_BRIGHTNESS, config.brightness)
            .putFloat(KEY_LIGHTING_OPACITY, config.lightingOpacity)
            .putFloat(KEY_EFFECT_INTENSITY, config.effectIntensity)
            .putFloat(KEY_CUSTOM_THICKNESS, config.customThicknessDp)
            .putString(KEY_THICKNESS, config.thickness.name)
            .putString(KEY_GLOW, config.glow.name)
            .putFloat(KEY_GLOW_INTENSITY, config.glowIntensity)
            .putFloat(KEY_GLOW_SPREAD, config.glowSpread)
            .putString(KEY_GLOW_FALLOFF, config.glowFalloff.name)
            .putString(KEY_SPEED, config.speed.name)
            .putFloat(KEY_CUSTOM_SPEED, config.customSpeed)
            .putString(KEY_DIRECTION, config.direction.name)
            .putString(KEY_ANIMATION_EASING, config.animationEasing.name)
            .putString(KEY_ANIMATION_LOOP_MODE, config.animationLoopMode.name)
            .putFloat(KEY_CORNER_RADIUS, config.cornerRadiusDp)
            .putBoolean(KEY_AUTO_CORNER, config.isAutoCornerRadius)
            .putString(KEY_CORNER_STYLE, config.cornerStyle.name)
            .putFloat(KEY_CORNER_INTENSITY, config.cornerIntensity)
            .putBoolean(KEY_CORNER_ONLY, config.isCornerOnly)
            .putFloat(KEY_CORNER_SIZE, config.cornerSizeDp)
            .putFloat(KEY_CORNER_LENGTH_PERCENT, config.cornerLengthPercent)
            .putString(KEY_EDGE_POSITION, config.edgePosition.name)
            // Margins
            .putFloat(KEY_MARGIN_TOP, config.margins.topDp)
            .putFloat(KEY_MARGIN_RIGHT, config.margins.rightDp)
            .putFloat(KEY_MARGIN_BOTTOM, config.margins.bottomDp)
            .putFloat(KEY_MARGIN_LEFT, config.margins.leftDp)
            // Edge selection
            .putBoolean(KEY_EDGE_TOP, config.edgeSelection.top)
            .putBoolean(KEY_EDGE_RIGHT, config.edgeSelection.right)
            .putBoolean(KEY_EDGE_BOTTOM, config.edgeSelection.bottom)
            .putBoolean(KEY_EDGE_LEFT, config.edgeSelection.left)
            // Per edge colors
            .putLong(KEY_COLOR_EDGE_TOP, config.perEdgeColors.topColorHex)
            .putLong(KEY_COLOR_EDGE_RIGHT, config.perEdgeColors.rightColorHex)
            .putLong(KEY_COLOR_EDGE_BOTTOM, config.perEdgeColors.bottomColorHex)
            .putLong(KEY_COLOR_EDGE_LEFT, config.perEdgeColors.leftColorHex)
            // Individual edges config
            .putBoolean(KEY_SYNC_EDGES, config.individualEdges.syncAllEdges)
            .putLong(KEY_IND_TOP_COLOR, config.individualEdges.top.colorHex)
            .putLong(KEY_IND_RIGHT_COLOR, config.individualEdges.right.colorHex)
            .putLong(KEY_IND_BOTTOM_COLOR, config.individualEdges.bottom.colorHex)
            .putLong(KEY_IND_LEFT_COLOR, config.individualEdges.left.colorHex)
            // Performance & Favorites
            .putString(KEY_PERFORMANCE_MODE, config.performanceMode.name)
            .putInt(KEY_TARGET_FPS, config.targetFps)
            .putBoolean(KEY_AMOLED_OPTIMIZED, config.isAmoledOptimized)
            .putString(KEY_FAVORITES, JSONArray(config.favorites).toString())
            // Effect parameters
            .putFloat(KEY_NEON_PULSE, config.neonPulseIntensity)
            .putFloat(KEY_NEON_HEAD, config.neonHeadLengthPercent)
            .putFloat(KEY_AURORA_WAVE, config.auroraWaveIntensity)
            .putFloat(KEY_OCEAN_WAVE, config.oceanWaveIntensity)
            .putFloat(KEY_COMET_TAIL, config.cometTailLengthPercent)
            .putFloat(KEY_SPARK_DENSITY, config.sparkDensity)
            .putFloat(KEY_WAVE_WIDTH, config.waveWidthPercent)
            .apply()
        _configFlow.value = config
    }

    fun setEnabled(enabled: Boolean) {
        updateConfig(_configFlow.value.copy(isEnabled = enabled))
    }

    fun setEffectType(effectType: EffectType) {
        val current = _configFlow.value
        updateConfig(current.copy(effectType = effectType))
    }

    fun toggleFavorite(id: String) {
        val currentFavs = _configFlow.value.favorites.toMutableList()
        if (currentFavs.contains(id)) {
            currentFavs.remove(id)
        } else {
            currentFavs.add(id)
        }
        updateConfig(_configFlow.value.copy(favorites = currentFavs))
    }

    fun applyPreset(preset: EdgeLightingPreset) {
        val current = _configFlow.value
        updateConfig(
            current.copy(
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
                animationEasing = preset.animationEasing,
                animationLoopMode = preset.animationLoopMode,
                isCornerOnly = preset.isCornerOnly,
                cornerRadiusDp = preset.cornerRadiusDp,
                cornerStyle = preset.cornerStyle,
                edgePosition = preset.edgePosition
            )
        )
    }

    // Custom Gradients management
    fun saveCustomGradient(gradient: CustomGradient) {
        val list = _customGradientsFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == gradient.id }
        if (index >= 0) {
            list[index] = gradient
        } else {
            list.add(gradient)
        }
        saveGradientsToPrefs(list)
        _customGradientsFlow.value = list
    }

    fun deleteCustomGradient(id: String) {
        val list = _customGradientsFlow.value.filter { it.id != id }
        saveGradientsToPrefs(list)
        _customGradientsFlow.value = list
    }

    // Custom Presets management
    fun saveUserPreset(preset: EdgeLightingPreset) {
        val list = _userPresetsFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == preset.id }
        if (index >= 0) {
            list[index] = preset
        } else {
            list.add(preset)
        }
        savePresetsToPrefs(list)
        _userPresetsFlow.value = list
    }

    fun duplicatePreset(preset: EdgeLightingPreset): EdgeLightingPreset {
        val newPreset = preset.copy(
            id = UUID.randomUUID().toString(),
            name = "${preset.name} (Copy)",
            isBuiltIn = false
        )
        saveUserPreset(newPreset)
        return newPreset
    }

    fun deleteUserPreset(id: String) {
        val list = _userPresetsFlow.value.filter { it.id != id }
        savePresetsToPrefs(list)
        _userPresetsFlow.value = list
    }

    // Import/Export Presets
    fun exportPresetsJson(): String {
        val array = JSONArray()
        for (p in _userPresetsFlow.value) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("effectType", p.effectType.name)
                put("colorMode", p.colorMode.name)
                put("colorHex", p.colorHex)
                put("secondaryColorHex", p.secondaryColorHex)
                put("activeGradientId", p.activeGradientId ?: "")
                put("brightness", p.brightness)
                put("lightingOpacity", p.lightingOpacity)
                put("effectIntensity", p.effectIntensity)
                put("customThicknessDp", p.customThicknessDp)
                put("thickness", p.thickness.name)
                put("glow", p.glow.name)
                put("glowIntensity", p.glowIntensity)
                put("speed", p.speed.name)
                put("customSpeed", p.customSpeed)
                put("direction", p.direction.name)
                put("isCornerOnly", p.isCornerOnly)
                put("cornerRadiusDp", p.cornerRadiusDp)
                put("cornerStyle", p.cornerStyle.name)
                put("edgePosition", p.edgePosition.name)
                put("isFavorite", p.isFavorite)
                put("isBuiltIn", p.isBuiltIn)
            }
            array.put(obj)
        }
        return array.toString(2)
    }

    fun importPresetsJson(jsonStr: String): Boolean {
        return try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val preset = EdgeLightingPreset(
                    id = UUID.randomUUID().toString(), // Generate new ID on import
                    name = obj.optString("name", "Imported Preset"),
                    effectType = try { EffectType.valueOf(obj.getString("effectType")) } catch (_: Exception) { EffectType.NEON },
                    colorMode = try { ColorMode.valueOf(obj.getString("colorMode")) } catch (_: Exception) { ColorMode.SINGLE_COLOR },
                    colorHex = obj.optLong("colorHex", 0xFF00E5FF),
                    secondaryColorHex = obj.optLong("secondaryColorHex", 0xFF7C4DFF),
                    activeGradientId = obj.optString("activeGradientId").ifEmpty { null },
                    brightness = obj.optDouble("brightness", 0.85).toFloat(),
                    lightingOpacity = obj.optDouble("lightingOpacity", 1.0).toFloat(),
                    effectIntensity = obj.optDouble("effectIntensity", 0.85).toFloat(),
                    customThicknessDp = obj.optDouble("customThicknessDp", 8.0).toFloat(),
                    thickness = try { ThicknessPreset.valueOf(obj.optString("thickness", ThicknessPreset.MEDIUM.name)) } catch (_: Exception) { ThicknessPreset.MEDIUM },
                    glow = try { GlowPreset.valueOf(obj.optString("glow", GlowPreset.GLOW_50.name)) } catch (_: Exception) { GlowPreset.GLOW_50 },
                    glowIntensity = obj.optDouble("glowIntensity", 0.5).toFloat(),
                    speed = try { SpeedPreset.valueOf(obj.optString("speed", SpeedPreset.NORMAL.name)) } catch (_: Exception) { SpeedPreset.NORMAL },
                    customSpeed = obj.optDouble("customSpeed", 1.0).toFloat(),
                    direction = try { Direction.valueOf(obj.optString("direction", Direction.CLOCKWISE.name)) } catch (_: Exception) { Direction.CLOCKWISE },
                    isCornerOnly = obj.optBoolean("isCornerOnly", false),
                    cornerRadiusDp = obj.optDouble("cornerRadiusDp", 32.0).toFloat(),
                    cornerStyle = try { CornerStyle.valueOf(obj.optString("cornerStyle", CornerStyle.FOLLOW_DEVICE.name)) } catch (_: Exception) { CornerStyle.FOLLOW_DEVICE },
                    edgePosition = try { EdgePosition.valueOf(obj.optString("edgePosition", EdgePosition.CENTER.name)) } catch (_: Exception) { EdgePosition.CENTER },
                    isFavorite = obj.optBoolean("isFavorite", false),
                    isBuiltIn = false
                )
                saveUserPreset(preset)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun saveGradientsToPrefs(list: List<CustomGradient>) {
        val array = JSONArray()
        for (g in list) {
            if (g.isPreset) continue
            val obj = JSONObject().apply {
                put("id", g.id)
                put("name", g.name)
                put("direction", g.direction.name)
                put("speed", g.speedMultiplier)
                put("gradientType", g.gradientType.name)
                val stopsArray = JSONArray()
                for (s in g.stops) {
                    val stopObj = JSONObject().apply {
                        put("colorHex", s.colorHex)
                        put("position", s.position)
                    }
                    stopsArray.put(stopObj)
                }
                put("stops", stopsArray)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_GRADIENTS, array.toString()).apply()
    }

    private fun loadCustomGradients(): List<CustomGradient> {
        val result = mutableListOf<CustomGradient>()
        result.addAll(BUILT_IN_GRADIENTS)

        val jsonStr = prefs.getString(KEY_CUSTOM_GRADIENTS, null) ?: return result
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optString("id", "")
                val name = obj.optString("name", "Custom Gradient")
                val dir = try { Direction.valueOf(obj.optString("direction", Direction.CLOCKWISE.name)) } catch (_: Exception) { Direction.CLOCKWISE }
                val gradType = try { GradientType.valueOf(obj.optString("gradientType", GradientType.FLOWING.name)) } catch (_: Exception) { GradientType.FLOWING }
                val speed = obj.optDouble("speed", 1.0).toFloat()
                val stopsArray = obj.getJSONArray("stops")
                val stops = mutableListOf<ColorStop>()
                for (j in 0 until stopsArray.length()) {
                    val stopObj = stopsArray.getJSONObject(j)
                    stops.add(
                        ColorStop(
                            colorHex = stopObj.getLong("colorHex"),
                            position = stopObj.getDouble("position").toFloat()
                        )
                    )
                }
                result.add(
                    CustomGradient(
                        id = id,
                        name = name,
                        stops = stops,
                        direction = dir,
                        speedMultiplier = speed,
                        gradientType = gradType,
                        isPreset = false
                    )
                )
            }
        } catch (_: Exception) {}
        return result
    }

    private fun savePresetsToPrefs(list: List<EdgeLightingPreset>) {
        val array = JSONArray()
        for (p in list) {
            if (p.isBuiltIn) continue
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("effectType", p.effectType.name)
                put("colorMode", p.colorMode.name)
                put("colorHex", p.colorHex)
                put("secondaryColorHex", p.secondaryColorHex)
                put("activeGradientId", p.activeGradientId ?: "")
                put("brightness", p.brightness)
                put("lightingOpacity", p.lightingOpacity)
                put("effectIntensity", p.effectIntensity)
                put("customThicknessDp", p.customThicknessDp)
                put("thickness", p.thickness.name)
                put("glow", p.glow.name)
                put("glowIntensity", p.glowIntensity)
                put("speed", p.speed.name)
                put("customSpeed", p.customSpeed)
                put("direction", p.direction.name)
                put("isCornerOnly", p.isCornerOnly)
                put("cornerRadiusDp", p.cornerRadiusDp)
                put("cornerStyle", p.cornerStyle.name)
                put("edgePosition", p.edgePosition.name)
                put("isFavorite", p.isFavorite)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_USER_PRESETS, array.toString()).apply()
    }

    private fun loadUserPresets(): List<EdgeLightingPreset> {
        val result = mutableListOf<EdgeLightingPreset>()
        result.addAll(BUILT_IN_PRESETS)

        val jsonStr = prefs.getString(KEY_USER_PRESETS, null) ?: return result
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    EdgeLightingPreset(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        effectType = try { EffectType.valueOf(obj.getString("effectType")) } catch (_: Exception) { EffectType.NEON },
                        colorMode = try { ColorMode.valueOf(obj.getString("colorMode")) } catch (_: Exception) { ColorMode.SINGLE_COLOR },
                        colorHex = obj.getLong("colorHex"),
                        secondaryColorHex = obj.optLong("secondaryColorHex", 0xFF7C4DFF),
                        activeGradientId = obj.optString("activeGradientId").ifEmpty { null },
                        brightness = obj.optDouble("brightness", 0.85).toFloat(),
                        lightingOpacity = obj.optDouble("lightingOpacity", 1.0).toFloat(),
                        effectIntensity = obj.optDouble("effectIntensity", 0.85).toFloat(),
                        customThicknessDp = obj.optDouble("customThicknessDp", 8.0).toFloat(),
                        thickness = try { ThicknessPreset.valueOf(obj.optString("thickness", ThicknessPreset.MEDIUM.name)) } catch (_: Exception) { ThicknessPreset.MEDIUM },
                        glow = try { GlowPreset.valueOf(obj.optString("glow", GlowPreset.GLOW_50.name)) } catch (_: Exception) { GlowPreset.GLOW_50 },
                        glowIntensity = obj.optDouble("glowIntensity", 0.5).toFloat(),
                        speed = try { SpeedPreset.valueOf(obj.optString("speed", SpeedPreset.NORMAL.name)) } catch (_: Exception) { SpeedPreset.NORMAL },
                        customSpeed = obj.optDouble("customSpeed", 1.0).toFloat(),
                        direction = try { Direction.valueOf(obj.optString("direction", Direction.CLOCKWISE.name)) } catch (_: Exception) { Direction.CLOCKWISE },
                        isCornerOnly = obj.optBoolean("isCornerOnly", false),
                        cornerRadiusDp = obj.optDouble("cornerRadiusDp", 32.0).toFloat(),
                        cornerStyle = try { CornerStyle.valueOf(obj.optString("cornerStyle", CornerStyle.FOLLOW_DEVICE.name)) } catch (_: Exception) { CornerStyle.FOLLOW_DEVICE },
                        edgePosition = try { EdgePosition.valueOf(obj.optString("edgePosition", EdgePosition.CENTER.name)) } catch (_: Exception) { EdgePosition.CENTER },
                        isFavorite = obj.optBoolean("isFavorite", false),
                        isBuiltIn = false
                    )
                )
            }
        } catch (_: Exception) {}
        return result
    }

    private fun loadConfig(): EdgeLightingConfig {
        val enabled = prefs.getBoolean(KEY_IS_ENABLED, false)
        val effectType = try {
            EffectType.valueOf(prefs.getString(KEY_EFFECT_TYPE, EffectType.NEON.name) ?: EffectType.NEON.name)
        } catch (_: Exception) { EffectType.NEON }

        val colorMode = try {
            ColorMode.valueOf(prefs.getString(KEY_COLOR_MODE, ColorMode.SINGLE_COLOR.name) ?: ColorMode.SINGLE_COLOR.name)
        } catch (_: Exception) { ColorMode.SINGLE_COLOR }

        val colorHex = prefs.getLong(KEY_COLOR_HEX, 0xFF00E5FF)
        val secondaryColorHex = prefs.getLong(KEY_SECONDARY_COLOR_HEX, 0xFF7C4DFF)
        val activeGradientId = prefs.getString(KEY_ACTIVE_GRADIENT_ID, null)
        val gradType = try {
            GradientType.valueOf(prefs.getString(KEY_GRADIENT_TYPE, GradientType.FLOWING.name) ?: GradientType.FLOWING.name)
        } catch (_: Exception) { GradientType.FLOWING }

        val brightness = prefs.getFloat(KEY_BRIGHTNESS, 0.85f)
        val lightingOpacity = prefs.getFloat(KEY_LIGHTING_OPACITY, 1.0f)
        val effectIntensity = prefs.getFloat(KEY_EFFECT_INTENSITY, 0.85f)
        val customThickness = prefs.getFloat(KEY_CUSTOM_THICKNESS, 8f)

        val thickness = try {
            ThicknessPreset.valueOf(prefs.getString(KEY_THICKNESS, ThicknessPreset.MEDIUM.name) ?: ThicknessPreset.MEDIUM.name)
        } catch (_: Exception) { ThicknessPreset.MEDIUM }

        val glow = try {
            GlowPreset.valueOf(prefs.getString(KEY_GLOW, GlowPreset.GLOW_50.name) ?: GlowPreset.GLOW_50.name)
        } catch (_: Exception) { GlowPreset.GLOW_50 }

        val glowIntensity = prefs.getFloat(KEY_GLOW_INTENSITY, 0.5f)
        val glowSpread = prefs.getFloat(KEY_GLOW_SPREAD, 1.0f)
        val glowFalloff = try {
            GlowFalloff.valueOf(prefs.getString(KEY_GLOW_FALLOFF, GlowFalloff.SMOOTH.name) ?: GlowFalloff.SMOOTH.name)
        } catch (_: Exception) { GlowFalloff.SMOOTH }

        val speed = try {
            SpeedPreset.valueOf(prefs.getString(KEY_SPEED, SpeedPreset.NORMAL.name) ?: SpeedPreset.NORMAL.name)
        } catch (_: Exception) { SpeedPreset.NORMAL }

        val customSpeed = prefs.getFloat(KEY_CUSTOM_SPEED, 1.0f)

        val direction = try {
            Direction.valueOf(prefs.getString(KEY_DIRECTION, Direction.CLOCKWISE.name) ?: Direction.CLOCKWISE.name)
        } catch (_: Exception) { Direction.CLOCKWISE }

        val easing = try {
            AnimationEasing.valueOf(prefs.getString(KEY_ANIMATION_EASING, AnimationEasing.SMOOTH.name) ?: AnimationEasing.SMOOTH.name)
        } catch (_: Exception) { AnimationEasing.SMOOTH }

        val loopMode = try {
            AnimationLoopMode.valueOf(prefs.getString(KEY_ANIMATION_LOOP_MODE, AnimationLoopMode.CONTINUOUS.name) ?: AnimationLoopMode.CONTINUOUS.name)
        } catch (_: Exception) { AnimationLoopMode.CONTINUOUS }

        val cornerRadius = prefs.getFloat(KEY_CORNER_RADIUS, 32f)
        val isAutoCorner = prefs.getBoolean(KEY_AUTO_CORNER, true)
        val cornerStyle = try {
            CornerStyle.valueOf(prefs.getString(KEY_CORNER_STYLE, CornerStyle.FOLLOW_DEVICE.name) ?: CornerStyle.FOLLOW_DEVICE.name)
        } catch (_: Exception) { CornerStyle.FOLLOW_DEVICE }
        val cornerIntensity = prefs.getFloat(KEY_CORNER_INTENSITY, 1.0f)
        val isCornerOnly = prefs.getBoolean(KEY_CORNER_ONLY, false)
        val cornerSize = prefs.getFloat(KEY_CORNER_SIZE, 48f)
        val cornerLengthPercent = prefs.getFloat(KEY_CORNER_LENGTH_PERCENT, 0.18f)

        val edgePos = try {
            EdgePosition.valueOf(prefs.getString(KEY_EDGE_POSITION, EdgePosition.CENTER.name) ?: EdgePosition.CENTER.name)
        } catch (_: Exception) { EdgePosition.CENTER }

        val margins = EdgeMargins(
            topDp = prefs.getFloat(KEY_MARGIN_TOP, 0f),
            rightDp = prefs.getFloat(KEY_MARGIN_RIGHT, 0f),
            bottomDp = prefs.getFloat(KEY_MARGIN_BOTTOM, 0f),
            leftDp = prefs.getFloat(KEY_MARGIN_LEFT, 0f)
        )

        val edgeTop = prefs.getBoolean(KEY_EDGE_TOP, true)
        val edgeRight = prefs.getBoolean(KEY_EDGE_RIGHT, true)
        val edgeBottom = prefs.getBoolean(KEY_EDGE_BOTTOM, true)
        val edgeLeft = prefs.getBoolean(KEY_EDGE_LEFT, true)

        val colorTop = prefs.getLong(KEY_COLOR_EDGE_TOP, 0xFF00E5FF)
        val colorRight = prefs.getLong(KEY_COLOR_EDGE_RIGHT, 0xFF7C4DFF)
        val colorBottom = prefs.getLong(KEY_COLOR_EDGE_BOTTOM, 0xFFFF4081)
        val colorLeft = prefs.getLong(KEY_COLOR_EDGE_LEFT, 0xFF00E676)

        val syncEdges = prefs.getBoolean(KEY_SYNC_EDGES, true)
        val indTopColor = prefs.getLong(KEY_IND_TOP_COLOR, 0xFF00E5FF)
        val indRightColor = prefs.getLong(KEY_IND_RIGHT_COLOR, 0xFF7C4DFF)
        val indBottomColor = prefs.getLong(KEY_IND_BOTTOM_COLOR, 0xFFFF4081)
        val indLeftColor = prefs.getLong(KEY_IND_LEFT_COLOR, 0xFF00E676)

        val individualEdges = IndividualEdgesConfig(
            top = SingleEdgeConfig(isEnabled = edgeTop, colorHex = indTopColor),
            right = SingleEdgeConfig(isEnabled = edgeRight, colorHex = indRightColor),
            bottom = SingleEdgeConfig(isEnabled = edgeBottom, colorHex = indBottomColor),
            left = SingleEdgeConfig(isEnabled = edgeLeft, colorHex = indLeftColor),
            syncAllEdges = syncEdges
        )

        val perfMode = try {
            PerformanceMode.valueOf(prefs.getString(KEY_PERFORMANCE_MODE, PerformanceMode.BALANCED.name) ?: PerformanceMode.BALANCED.name)
        } catch (_: Exception) { PerformanceMode.BALANCED }

        val targetFps = prefs.getInt(KEY_TARGET_FPS, 60)
        val amoledOpt = prefs.getBoolean(KEY_AMOLED_OPTIMIZED, true)

        val favs = mutableListOf<String>()
        val favsStr = prefs.getString(KEY_FAVORITES, null)
        if (favsStr != null) {
            try {
                val array = JSONArray(favsStr)
                for (i in 0 until array.length()) {
                    favs.add(array.getString(i))
                }
            } catch (_: Exception) {}
        }
        if (favs.isEmpty()) {
            favs.addAll(listOf("rainbow", "aurora", "neon", "fire", "preset_cyber", "preset_neon_night"))
        }

        return EdgeLightingConfig(
            isEnabled = enabled,
            effectType = effectType,
            colorMode = colorMode,
            colorHex = colorHex,
            secondaryColorHex = secondaryColorHex,
            activeGradientId = activeGradientId,
            gradientType = gradType,
            brightness = brightness,
            lightingOpacity = lightingOpacity,
            effectIntensity = effectIntensity,
            customThicknessDp = customThickness,
            thickness = thickness,
            glow = glow,
            glowIntensity = glowIntensity,
            glowSpread = glowSpread,
            glowFalloff = glowFalloff,
            speed = speed,
            customSpeed = customSpeed,
            direction = direction,
            animationEasing = easing,
            animationLoopMode = loopMode,
            cornerRadiusDp = cornerRadius,
            isAutoCornerRadius = isAutoCorner,
            cornerStyle = cornerStyle,
            cornerIntensity = cornerIntensity,
            isCornerOnly = isCornerOnly,
            cornerSizeDp = cornerSize,
            cornerLengthPercent = cornerLengthPercent,
            edgePosition = edgePos,
            margins = margins,
            edgeSelection = EdgeSelection(edgeTop, edgeRight, edgeBottom, edgeLeft),
            perEdgeColors = PerEdgeColors(colorTop, colorRight, colorBottom, colorLeft),
            individualEdges = individualEdges,
            performanceMode = perfMode,
            targetFps = targetFps,
            isAmoledOptimized = amoledOpt,
            favorites = favs,
            neonPulseIntensity = prefs.getFloat(KEY_NEON_PULSE, 0.5f),
            neonHeadLengthPercent = prefs.getFloat(KEY_NEON_HEAD, 0.38f),
            auroraWaveIntensity = prefs.getFloat(KEY_AURORA_WAVE, 0.7f),
            oceanWaveIntensity = prefs.getFloat(KEY_OCEAN_WAVE, 0.6f),
            cometTailLengthPercent = prefs.getFloat(KEY_COMET_TAIL, 0.45f),
            sparkDensity = prefs.getFloat(KEY_SPARK_DENSITY, 0.6f),
            waveWidthPercent = prefs.getFloat(KEY_WAVE_WIDTH, 0.30f)
        )
    }

    fun isEdgeLightingEnabled(): Boolean = _configFlow.value.isEnabled

    fun getChargingConfig(): ChargingAnimationConfig {
        val enabled = prefs.getBoolean(KEY_CHARGING_ENABLED, true)
        val style = try {
            ChargingAnimationStyle.valueOf(prefs.getString(KEY_CHARGING_STYLE, ChargingAnimationStyle.BATTERY_FILL.name) ?: ChargingAnimationStyle.BATTERY_FILL.name)
        } catch (_: Exception) { ChargingAnimationStyle.BATTERY_FILL }

        val colorMode = try {
            ChargingColorMode.valueOf(prefs.getString(KEY_CHARGING_COLOR_MODE, ChargingColorMode.AUTOMATIC.name) ?: ChargingColorMode.AUTOMATIC.name)
        } catch (_: Exception) { ChargingColorMode.AUTOMATIC }

        val customColor = prefs.getLong(KEY_CHARGING_CUSTOM_COLOR, 0xFF00E5FF)
        val secondaryColor = prefs.getLong(KEY_CHARGING_SEC_COLOR, 0xFF00E676)
        val speedMultiplier = prefs.getFloat(KEY_CHARGING_SPEED, 1.0f)
        val brightness = prefs.getFloat(KEY_CHARGING_BRIGHTNESS, 0.95f)
        val opacity = prefs.getFloat(KEY_CHARGING_OPACITY, 1.0f)
        val effectIntensity = prefs.getFloat(KEY_CHARGING_INTENSITY, 0.9f)
        val glowIntensity = prefs.getFloat(KEY_CHARGING_GLOW_INTENSITY, 0.7f)
        val glowSpread = prefs.getFloat(KEY_CHARGING_GLOW_SPREAD, 1.2f)

        val glowFalloff = try {
            GlowFalloff.valueOf(prefs.getString(KEY_CHARGING_GLOW_FALLOFF, GlowFalloff.SMOOTH.name) ?: GlowFalloff.SMOOTH.name)
        } catch (_: Exception) { GlowFalloff.SMOOTH }

        val thickness = prefs.getFloat(KEY_CHARGING_THICKNESS, 10f)

        val duration = try {
            ChargingDuration.valueOf(prefs.getString(KEY_CHARGING_DURATION, ChargingDuration.CONTINUOUS.name) ?: ChargingDuration.CONTINUOUS.name)
        } catch (_: Exception) { ChargingDuration.CONTINUOUS }

        val loopMode = try {
            ChargingLoopMode.valueOf(prefs.getString(KEY_CHARGING_LOOP_MODE, ChargingLoopMode.CONTINUOUS.name) ?: ChargingLoopMode.CONTINUOUS.name)
        } catch (_: Exception) { ChargingLoopMode.CONTINUOUS }

        val stopBehavior = try {
            ChargingStopBehavior.valueOf(prefs.getString(KEY_CHARGING_STOP_BEHAVIOR, ChargingStopBehavior.FADE_OUT.name) ?: ChargingStopBehavior.FADE_OUT.name)
        } catch (_: Exception) { ChargingStopBehavior.FADE_OUT }

        val batterySaverMode = try {
            ChargingBatterySaverMode.valueOf(prefs.getString(KEY_CHARGING_SAVER_MODE, ChargingBatterySaverMode.REDUCE_QUALITY.name) ?: ChargingBatterySaverMode.REDUCE_QUALITY.name)
        } catch (_: Exception) { ChargingBatterySaverMode.REDUCE_QUALITY }

        val fullThreshold = try {
            FullBatteryThreshold.valueOf(prefs.getString(KEY_CHARGING_FULL_THRESHOLD, FullBatteryThreshold.PCT_100.name) ?: FullBatteryThreshold.PCT_100.name)
        } catch (_: Exception) { FullBatteryThreshold.PCT_100 }

        val fullEffect = try {
            FullBatteryCompletionEffect.valueOf(prefs.getString(KEY_CHARGING_FULL_EFFECT, FullBatteryCompletionEffect.WAVE_TO_GLOW_FADE.name) ?: FullBatteryCompletionEffect.WAVE_TO_GLOW_FADE.name)
        } catch (_: Exception) { FullBatteryCompletionEffect.WAVE_TO_GLOW_FADE }

        val showPercentage = prefs.getBoolean(KEY_CHARGING_SHOW_PCT, true)
        val showSpeed = prefs.getBoolean(KEY_CHARGING_SHOW_SPEED, true)
        val showType = prefs.getBoolean(KEY_CHARGING_SHOW_TYPE, true)
        val showEstimatedTime = prefs.getBoolean(KEY_CHARGING_SHOW_TIME, true)

        val pctSize = try {
            com.example.model.ChargingPercentageSize.valueOf(prefs.getString(KEY_CHARGING_PCT_SIZE, com.example.model.ChargingPercentageSize.MEDIUM.name) ?: com.example.model.ChargingPercentageSize.MEDIUM.name)
        } catch (_: Exception) { com.example.model.ChargingPercentageSize.MEDIUM }

        val pctPos = try {
            com.example.model.ChargingPercentagePosition.valueOf(prefs.getString(KEY_CHARGING_PCT_POS, com.example.model.ChargingPercentagePosition.CENTER.name) ?: com.example.model.ChargingPercentagePosition.CENTER.name)
        } catch (_: Exception) { com.example.model.ChargingPercentagePosition.CENTER }

        val enableBurst = prefs.getBoolean(KEY_CHARGING_BURST, true)
        val burstDuration = prefs.getFloat(KEY_CHARGING_BURST_DUR, 2.0f)
        val burstIntensity = prefs.getFloat(KEY_CHARGING_BURST_INT, 1.0f)
        val burstColor = prefs.getLong(KEY_CHARGING_BURST_COLOR, 0xFF00E5FF)

        val enableWireless = prefs.getBoolean(KEY_CHARGING_WIRELESS_SPEC, true)
        val wirelessStyle = try {
            ChargingAnimationStyle.valueOf(prefs.getString(KEY_CHARGING_WIRELESS_STYLE, ChargingAnimationStyle.SPIRAL_FLOW.name) ?: ChargingAnimationStyle.SPIRAL_FLOW.name)
        } catch (_: Exception) { ChargingAnimationStyle.SPIRAL_FLOW }

        val enableFastBoost = prefs.getBoolean(KEY_CHARGING_FAST_BOOST, true)
        val enableNearFull = prefs.getBoolean(KEY_CHARGING_NEAR_FULL, true)
        val nearFullThreshold = try {
            com.example.model.NearFullThreshold.valueOf(prefs.getString(KEY_CHARGING_NEAR_FULL_THOLD, com.example.model.NearFullThreshold.PCT_90.name) ?: com.example.model.NearFullThreshold.PCT_90.name)
        } catch (_: Exception) { com.example.model.NearFullThreshold.PCT_90 }

        val nearFullStyle = try {
            ChargingAnimationStyle.valueOf(prefs.getString(KEY_CHARGING_NEAR_FULL_STYLE, ChargingAnimationStyle.AURORA_CHARGE.name) ?: ChargingAnimationStyle.AURORA_CHARGE.name)
        } catch (_: Exception) { ChargingAnimationStyle.AURORA_CHARGE }

        val nearFullModeStyle = try {
            com.example.model.NearFullModeStyle.valueOf(prefs.getString(KEY_CHARGING_NEAR_FULL_MODE, com.example.model.NearFullModeStyle.SUBTLE_BREATHING.name) ?: com.example.model.NearFullModeStyle.SUBTLE_BREATHING.name)
        } catch (_: Exception) { com.example.model.NearFullModeStyle.SUBTLE_BREATHING }

        val reduceFlashing = prefs.getBoolean(KEY_CHARGING_REDUCE_FLASH, false)

        return ChargingAnimationConfig(
            isEnabled = enabled,
            style = style,
            colorMode = colorMode,
            customColorHex = customColor,
            secondaryColorHex = secondaryColor,
            speedMultiplier = speedMultiplier,
            brightness = brightness,
            lightingOpacity = opacity,
            effectIntensity = effectIntensity,
            glowIntensity = glowIntensity,
            glowSpread = glowSpread,
            glowFalloff = glowFalloff,
            thicknessDp = thickness,
            duration = duration,
            loopMode = loopMode,
            stopBehavior = stopBehavior,
            batterySaverBehavior = batterySaverMode,
            fullBatteryThreshold = fullThreshold,
            fullBatteryEffect = fullEffect,
            showBatteryPercentage = showPercentage,
            showChargingSpeed = showSpeed,
            showChargingType = showType,
            showEstimatedTime = showEstimatedTime,
            percentageSize = pctSize,
            percentagePosition = pctPos,
            enableConnectionBurst = enableBurst,
            connectionBurstDurationSec = burstDuration,
            connectionBurstIntensity = burstIntensity,
            connectionBurstColorHex = burstColor,
            enableWirelessSpecialEffect = enableWireless,
            wirelessStyle = wirelessStyle,
            enableFastChargeBoost = enableFastBoost,
            enableNearFullMode = enableNearFull,
            nearFullThreshold = nearFullThreshold,
            nearFullStyle = nearFullStyle,
            nearFullModeStyle = nearFullModeStyle,
            reduceFlashing = reduceFlashing
        )
    }

    fun updateChargingConfig(config: ChargingAnimationConfig) {
        prefs.edit()
            .putBoolean(KEY_CHARGING_ENABLED, config.isEnabled)
            .putString(KEY_CHARGING_STYLE, config.style.name)
            .putString(KEY_CHARGING_COLOR_MODE, config.colorMode.name)
            .putLong(KEY_CHARGING_CUSTOM_COLOR, config.customColorHex)
            .putLong(KEY_CHARGING_SEC_COLOR, config.secondaryColorHex)
            .putFloat(KEY_CHARGING_SPEED, config.speedMultiplier)
            .putFloat(KEY_CHARGING_BRIGHTNESS, config.brightness)
            .putFloat(KEY_CHARGING_OPACITY, config.lightingOpacity)
            .putFloat(KEY_CHARGING_INTENSITY, config.effectIntensity)
            .putFloat(KEY_CHARGING_GLOW_INTENSITY, config.glowIntensity)
            .putFloat(KEY_CHARGING_GLOW_SPREAD, config.glowSpread)
            .putString(KEY_CHARGING_GLOW_FALLOFF, config.glowFalloff.name)
            .putFloat(KEY_CHARGING_THICKNESS, config.thicknessDp)
            .putString(KEY_CHARGING_DURATION, config.duration.name)
            .putString(KEY_CHARGING_LOOP_MODE, config.loopMode.name)
            .putString(KEY_CHARGING_STOP_BEHAVIOR, config.stopBehavior.name)
            .putString(KEY_CHARGING_SAVER_MODE, config.batterySaverBehavior.name)
            .putString(KEY_CHARGING_FULL_THRESHOLD, config.fullBatteryThreshold.name)
            .putString(KEY_CHARGING_FULL_EFFECT, config.fullBatteryEffect.name)
            .putBoolean(KEY_CHARGING_SHOW_PCT, config.showBatteryPercentage)
            .putBoolean(KEY_CHARGING_SHOW_SPEED, config.showChargingSpeed)
            .putBoolean(KEY_CHARGING_SHOW_TYPE, config.showChargingType)
            .putBoolean(KEY_CHARGING_SHOW_TIME, config.showEstimatedTime)
            .putString(KEY_CHARGING_PCT_SIZE, config.percentageSize.name)
            .putString(KEY_CHARGING_PCT_POS, config.percentagePosition.name)
            .putBoolean(KEY_CHARGING_BURST, config.enableConnectionBurst)
            .putFloat(KEY_CHARGING_BURST_DUR, config.connectionBurstDurationSec)
            .putFloat(KEY_CHARGING_BURST_INT, config.connectionBurstIntensity)
            .putLong(KEY_CHARGING_BURST_COLOR, config.connectionBurstColorHex)
            .putBoolean(KEY_CHARGING_WIRELESS_SPEC, config.enableWirelessSpecialEffect)
            .putString(KEY_CHARGING_WIRELESS_STYLE, config.wirelessStyle.name)
            .putBoolean(KEY_CHARGING_FAST_BOOST, config.enableFastChargeBoost)
            .putBoolean(KEY_CHARGING_NEAR_FULL, config.enableNearFullMode)
            .putString(KEY_CHARGING_NEAR_FULL_THOLD, config.nearFullThreshold.name)
            .putString(KEY_CHARGING_NEAR_FULL_STYLE, config.nearFullStyle.name)
            .putString(KEY_CHARGING_NEAR_FULL_MODE, config.nearFullModeStyle.name)
            .putBoolean(KEY_CHARGING_REDUCE_FLASH, config.reduceFlashing)
            .apply()
    }

    // Custom Charging Presets
    fun saveCustomChargingPreset(preset: com.example.model.CustomChargingPreset) {
        val list = _customChargingPresetsFlow.value.toMutableList()
        val index = list.indexOfFirst { it.id == preset.id }
        if (index >= 0) {
            list[index] = preset
        } else {
            list.add(preset)
        }
        saveChargingPresetsToPrefs(list)
        _customChargingPresetsFlow.value = list
    }

    fun deleteCustomChargingPreset(id: String) {
        val list = _customChargingPresetsFlow.value.filter { it.id != id }
        saveChargingPresetsToPrefs(list)
        _customChargingPresetsFlow.value = list
    }

    fun duplicateCustomChargingPreset(preset: com.example.model.CustomChargingPreset): com.example.model.CustomChargingPreset {
        val copy = preset.copy(
            id = UUID.randomUUID().toString(),
            name = "${preset.name} (Copy)",
            isBuiltIn = false
        )
        saveCustomChargingPreset(copy)
        return copy
    }

    fun toggleFavoriteChargingPreset(id: String) {
        val list = _customChargingPresetsFlow.value.map {
            if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
        }
        saveChargingPresetsToPrefs(list)
        _customChargingPresetsFlow.value = list
    }

    private fun saveChargingPresetsToPrefs(list: List<com.example.model.CustomChargingPreset>) {
        val array = JSONArray()
        for (p in list) {
            if (p.isBuiltIn) continue
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("style", p.style.name)
                put("colorMode", p.colorMode.name)
                put("customColorHex", p.customColorHex)
                put("secondaryColorHex", p.secondaryColorHex)
                put("speedMultiplier", p.speedMultiplier)
                put("glowIntensity", p.glowIntensity)
                put("thicknessDp", p.thicknessDp)
                put("isFavorite", p.isFavorite)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_CHARGING_USER_PRESETS, array.toString()).apply()
    }

    private fun loadCustomChargingPresets(): List<com.example.model.CustomChargingPreset> {
        val result = mutableListOf<com.example.model.CustomChargingPreset>()
        result.addAll(com.example.model.BUILT_IN_CHARGING_PRESETS)

        val jsonStr = prefs.getString(KEY_CHARGING_USER_PRESETS, null) ?: return result
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    com.example.model.CustomChargingPreset(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        style = try { ChargingAnimationStyle.valueOf(obj.getString("style")) } catch (_: Exception) { ChargingAnimationStyle.BATTERY_FILL },
                        colorMode = try { ChargingColorMode.valueOf(obj.getString("colorMode")) } catch (_: Exception) { ChargingColorMode.AUTOMATIC },
                        customColorHex = obj.optLong("customColorHex", 0xFF00E5FF),
                        secondaryColorHex = obj.optLong("secondaryColorHex", 0xFF00E676),
                        speedMultiplier = obj.optDouble("speedMultiplier", 1.0).toFloat(),
                        glowIntensity = obj.optDouble("glowIntensity", 0.7).toFloat(),
                        thicknessDp = obj.optDouble("thicknessDp", 10.0).toFloat(),
                        isFavorite = obj.optBoolean("isFavorite", false),
                        isBuiltIn = false
                    )
                )
            }
        } catch (_: Exception) {}
        return result
    }

    companion object {
        private const val PREFS_NAME = "edge_lighting_prefs"
        private const val KEY_IS_ENABLED = "key_is_enabled"
        private const val KEY_EFFECT_TYPE = "key_effect_type"
        private const val KEY_COLOR_MODE = "key_color_mode"
        private const val KEY_COLOR_HEX = "key_color_hex"
        private const val KEY_SECONDARY_COLOR_HEX = "key_sec_color_hex"
        private const val KEY_ACTIVE_GRADIENT_ID = "key_active_gradient_id"
        private const val KEY_GRADIENT_TYPE = "key_gradient_type"
        private const val KEY_BRIGHTNESS = "key_brightness"
        private const val KEY_LIGHTING_OPACITY = "key_lighting_opacity"
        private const val KEY_EFFECT_INTENSITY = "key_effect_intensity"
        private const val KEY_CUSTOM_THICKNESS = "key_custom_thickness"
        private const val KEY_THICKNESS = "key_thickness"
        private const val KEY_GLOW = "key_glow"
        private const val KEY_GLOW_INTENSITY = "key_glow_intensity"
        private const val KEY_GLOW_SPREAD = "key_glow_spread"
        private const val KEY_GLOW_FALLOFF = "key_glow_falloff"
        private const val KEY_SPEED = "key_speed"
        private const val KEY_CUSTOM_SPEED = "key_custom_speed"
        private const val KEY_DIRECTION = "key_direction"
        private const val KEY_ANIMATION_EASING = "key_anim_easing"
        private const val KEY_ANIMATION_LOOP_MODE = "key_anim_loop_mode"
        private const val KEY_CORNER_RADIUS = "key_corner_radius"
        private const val KEY_AUTO_CORNER = "key_auto_corner"
        private const val KEY_CORNER_STYLE = "key_corner_style"
        private const val KEY_CORNER_INTENSITY = "key_corner_intensity"
        private const val KEY_CORNER_ONLY = "key_corner_only"
        private const val KEY_CORNER_SIZE = "key_corner_size"
        private const val KEY_CORNER_LENGTH_PERCENT = "key_corner_length_pct"
        private const val KEY_EDGE_POSITION = "key_edge_pos"
        private const val KEY_MARGIN_TOP = "key_margin_top"
        private const val KEY_MARGIN_RIGHT = "key_margin_right"
        private const val KEY_MARGIN_BOTTOM = "key_margin_bottom"
        private const val KEY_MARGIN_LEFT = "key_margin_left"
        private const val KEY_EDGE_TOP = "key_edge_top"
        private const val KEY_EDGE_RIGHT = "key_edge_right"
        private const val KEY_EDGE_BOTTOM = "key_edge_bottom"
        private const val KEY_EDGE_LEFT = "key_edge_left"
        private const val KEY_COLOR_EDGE_TOP = "key_color_edge_top"
        private const val KEY_COLOR_EDGE_RIGHT = "key_color_edge_right"
        private const val KEY_COLOR_EDGE_BOTTOM = "key_color_edge_bottom"
        private const val KEY_COLOR_EDGE_LEFT = "key_color_edge_left"
        private const val KEY_SYNC_EDGES = "key_sync_edges"
        private const val KEY_IND_TOP_COLOR = "key_ind_top_color"
        private const val KEY_IND_RIGHT_COLOR = "key_ind_right_color"
        private const val KEY_IND_BOTTOM_COLOR = "key_ind_bottom_color"
        private const val KEY_IND_LEFT_COLOR = "key_ind_left_color"
        private const val KEY_PERFORMANCE_MODE = "key_perf_mode"
        private const val KEY_TARGET_FPS = "key_target_fps"
        private const val KEY_AMOLED_OPTIMIZED = "key_amoled_opt"
        private const val KEY_FAVORITES = "key_favorites"
        private const val KEY_CUSTOM_GRADIENTS = "key_custom_gradients"
        private const val KEY_USER_PRESETS = "key_user_presets"
        private const val KEY_NEON_PULSE = "key_neon_pulse"
        private const val KEY_NEON_HEAD = "key_neon_head"
        private const val KEY_AURORA_WAVE = "key_aurora_wave"
        private const val KEY_OCEAN_WAVE = "key_ocean_wave"
        private const val KEY_COMET_TAIL = "key_comet_tail"
        private const val KEY_SPARK_DENSITY = "key_spark_density"
        private const val KEY_WAVE_WIDTH = "key_wave_width"

        // Charging Animation Preferences Keys
        private const val KEY_CHARGING_ENABLED = "key_chg_enabled"
        private const val KEY_CHARGING_STYLE = "key_chg_style"
        private const val KEY_CHARGING_COLOR_MODE = "key_chg_color_mode"
        private const val KEY_CHARGING_CUSTOM_COLOR = "key_chg_custom_color"
        private const val KEY_CHARGING_SEC_COLOR = "key_chg_sec_color"
        private const val KEY_CHARGING_SPEED = "key_chg_speed"
        private const val KEY_CHARGING_BRIGHTNESS = "key_chg_brightness"
        private const val KEY_CHARGING_OPACITY = "key_chg_opacity"
        private const val KEY_CHARGING_INTENSITY = "key_chg_intensity"
        private const val KEY_CHARGING_GLOW_INTENSITY = "key_chg_glow_intensity"
        private const val KEY_CHARGING_GLOW_SPREAD = "key_chg_glow_spread"
        private const val KEY_CHARGING_GLOW_FALLOFF = "key_chg_glow_falloff"
        private const val KEY_CHARGING_THICKNESS = "key_chg_thickness"
        private const val KEY_CHARGING_DURATION = "key_chg_duration"
        private const val KEY_CHARGING_LOOP_MODE = "key_chg_loop_mode"
        private const val KEY_CHARGING_STOP_BEHAVIOR = "key_chg_stop_behavior"
        private const val KEY_CHARGING_SAVER_MODE = "key_chg_saver_mode"
        private const val KEY_CHARGING_FULL_THRESHOLD = "key_chg_full_threshold"
        private const val KEY_CHARGING_FULL_EFFECT = "key_chg_full_effect"
        private const val KEY_CHARGING_SHOW_PCT = "key_chg_show_pct"
        private const val KEY_CHARGING_SHOW_SPEED = "key_chg_show_speed"
        private const val KEY_CHARGING_SHOW_TYPE = "key_chg_show_type"
        private const val KEY_CHARGING_SHOW_TIME = "key_chg_show_time"
        private const val KEY_CHARGING_PCT_SIZE = "key_chg_pct_size"
        private const val KEY_CHARGING_PCT_POS = "key_chg_pct_pos"
        private const val KEY_CHARGING_BURST = "key_chg_burst"
        private const val KEY_CHARGING_BURST_DUR = "key_chg_burst_dur"
        private const val KEY_CHARGING_BURST_INT = "key_chg_burst_int"
        private const val KEY_CHARGING_BURST_COLOR = "key_chg_burst_color"
        private const val KEY_CHARGING_WIRELESS_SPEC = "key_chg_wireless_spec"
        private const val KEY_CHARGING_WIRELESS_STYLE = "key_chg_wireless_style"
        private const val KEY_CHARGING_FAST_BOOST = "key_chg_fast_boost"
        private const val KEY_CHARGING_NEAR_FULL = "key_chg_near_full"
        private const val KEY_CHARGING_NEAR_FULL_THOLD = "key_chg_near_full_thold"
        private const val KEY_CHARGING_NEAR_FULL_STYLE = "key_chg_near_full_style"
        private const val KEY_CHARGING_NEAR_FULL_MODE = "key_chg_near_full_mode"
        private const val KEY_CHARGING_REDUCE_FLASH = "key_chg_reduce_flash"
        private const val KEY_CHARGING_USER_PRESETS = "key_chg_user_presets"

        @Volatile
        private var INSTANCE: EdgeLightingPreferences? = null

        fun getInstance(context: Context): EdgeLightingPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: EdgeLightingPreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
