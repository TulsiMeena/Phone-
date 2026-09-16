package com.example.wallpaper.data

import android.content.Context
import android.content.SharedPreferences
import com.example.wallpaper.model.BUILT_IN_COLOR_PALETTES
import com.example.wallpaper.model.BUILT_IN_WALLPAPER_PRESETS
import com.example.wallpaper.model.CinematicEventFrequency
import com.example.wallpaper.model.CinematicMotionPreset
import com.example.wallpaper.model.ColorPalette
import com.example.wallpaper.model.CustomWallpaperProfile
import com.example.wallpaper.model.FullChargeCelebration
import com.example.wallpaper.model.GradientType
import com.example.wallpaper.model.LayerItem
import com.example.wallpaper.model.LayerType
import com.example.wallpaper.model.ParallaxProfile
import com.example.wallpaper.model.Procedural3DObjectType
import com.example.wallpaper.model.TimeMoodProfile
import com.example.wallpaper.model.WallpaperAnimationSpeed
import com.example.wallpaper.model.WallpaperBatterySaverMode
import com.example.wallpaper.model.WallpaperChargingReaction
import com.example.wallpaper.model.WallpaperColorMode
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WallpaperDepthOfField
import com.example.wallpaper.model.WallpaperFpsLimit
import com.example.wallpaper.model.WallpaperMotionSensitivity
import com.example.wallpaper.model.WallpaperParallaxStrength
import com.example.wallpaper.model.WallpaperSafeAreaMode
import com.example.wallpaper.model.WallpaperStyle
import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WallpaperTouchIntensity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class WallpaperPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _configFlow = MutableStateFlow(loadConfig())
    val configFlow: StateFlow<WallpaperConfig> = _configFlow.asStateFlow()

    private val _customProfilesFlow = MutableStateFlow(loadCustomProfiles())
    val customProfilesFlow: StateFlow<List<CustomWallpaperProfile>> = _customProfilesFlow.asStateFlow()

    private val _recentlyUsedFlow = MutableStateFlow(loadRecentlyUsed())
    val recentlyUsedFlow: StateFlow<List<String>> = _recentlyUsedFlow.asStateFlow()

    private val _palettesFlow = MutableStateFlow(loadColorPalettes())
    val palettesFlow: StateFlow<List<ColorPalette>> = _palettesFlow.asStateFlow()

    fun getConfig(): WallpaperConfig = _configFlow.value

    fun updateConfig(newConfig: WallpaperConfig) {
        _configFlow.value = newConfig
        saveConfigToPrefs(newConfig)
        recordRecentlyUsed(newConfig.style.id)
    }

    private fun loadConfig(): WallpaperConfig {
        val styleName = prefs.getString(KEY_STYLE, WallpaperStyle.NEON_AURORA_DEPTH.name)
        val style = try {
            WallpaperStyle.valueOf(styleName ?: WallpaperStyle.NEON_AURORA_DEPTH.name)
        } catch (_: Exception) {
            WallpaperStyle.NEON_AURORA_DEPTH
        }

        val parallaxName = prefs.getString(KEY_PARALLAX_STRENGTH, WallpaperParallaxStrength.FIFTY.name)
        val parallaxStrength = try {
            WallpaperParallaxStrength.valueOf(parallaxName ?: WallpaperParallaxStrength.FIFTY.name)
        } catch (_: Exception) {
            WallpaperParallaxStrength.FIFTY
        }

        val parallaxProfileName = prefs.getString(KEY_PARALLAX_PROFILE, ParallaxProfile.CINEMATIC.name)
        val parallaxProfile = try {
            ParallaxProfile.valueOf(parallaxProfileName ?: ParallaxProfile.CINEMATIC.name)
        } catch (_: Exception) {
            ParallaxProfile.CINEMATIC
        }

        val sensitivityName = prefs.getString(KEY_MOTION_SENSITIVITY, WallpaperMotionSensitivity.NORMAL.name)
        val motionSensitivity = try {
            WallpaperMotionSensitivity.valueOf(sensitivityName ?: WallpaperMotionSensitivity.NORMAL.name)
        } catch (_: Exception) {
            WallpaperMotionSensitivity.NORMAL
        }

        val presetName = prefs.getString(KEY_CINEMATIC_PRESET, CinematicMotionPreset.CINEMATIC.name)
        val cinematicPreset = try {
            CinematicMotionPreset.valueOf(presetName ?: CinematicMotionPreset.CINEMATIC.name)
        } catch (_: Exception) {
            CinematicMotionPreset.CINEMATIC
        }

        val speedName = prefs.getString(KEY_ANIMATION_SPEED, WallpaperAnimationSpeed.NORMAL.name)
        val animationSpeed = try {
            WallpaperAnimationSpeed.valueOf(speedName ?: WallpaperAnimationSpeed.NORMAL.name)
        } catch (_: Exception) {
            WallpaperAnimationSpeed.NORMAL
        }

        val touchName = prefs.getString(KEY_TOUCH_EFFECT, WallpaperTouchEffect.ATTRACT_GRAVITY.name)
        val touchEffect = try {
            WallpaperTouchEffect.valueOf(touchName ?: WallpaperTouchEffect.ATTRACT_GRAVITY.name)
        } catch (_: Exception) {
            WallpaperTouchEffect.ATTRACT_GRAVITY
        }

        val touchIntensityName = prefs.getString(KEY_TOUCH_INTENSITY, WallpaperTouchIntensity.FIFTY.name)
        val touchIntensity = try {
            WallpaperTouchIntensity.valueOf(touchIntensityName ?: WallpaperTouchIntensity.FIFTY.name)
        } catch (_: Exception) {
            WallpaperTouchIntensity.FIFTY
        }

        val dofName = prefs.getString(KEY_DEPTH_OF_FIELD, WallpaperDepthOfField.SUBTLE.name)
        val depthOfField = try {
            WallpaperDepthOfField.valueOf(dofName ?: WallpaperDepthOfField.SUBTLE.name)
        } catch (_: Exception) {
            WallpaperDepthOfField.SUBTLE
        }

        val fpsName = prefs.getString(KEY_FPS_LIMIT, WallpaperFpsLimit.FPS_60.name)
        val fpsLimit = try {
            WallpaperFpsLimit.valueOf(fpsName ?: WallpaperFpsLimit.FPS_60.name)
        } catch (_: Exception) {
            WallpaperFpsLimit.FPS_60
        }

        val saverName = prefs.getString(KEY_BATTERY_SAVER, WallpaperBatterySaverMode.BALANCED.name)
        val batterySaverMode = try {
            WallpaperBatterySaverMode.valueOf(saverName ?: WallpaperBatterySaverMode.BALANCED.name)
        } catch (_: Exception) {
            WallpaperBatterySaverMode.BALANCED
        }

        val colorModeName = prefs.getString(KEY_COLOR_MODE, WallpaperColorMode.MULTI.name)
        val colorMode = try {
            WallpaperColorMode.valueOf(colorModeName ?: WallpaperColorMode.MULTI.name)
        } catch (_: Exception) {
            WallpaperColorMode.MULTI
        }

        val obj3DName = prefs.getString(KEY_OBJECT_3D_TYPE, Procedural3DObjectType.CRYSTALS.name)
        val procedural3DObject = try {
            Procedural3DObjectType.valueOf(obj3DName ?: Procedural3DObjectType.CRYSTALS.name)
        } catch (_: Exception) {
            Procedural3DObjectType.CRYSTALS
        }

        val eventFreqName = prefs.getString(KEY_EVENT_FREQ, CinematicEventFrequency.BALANCED.name)
        val cinematicEventFrequency = try {
            CinematicEventFrequency.valueOf(eventFreqName ?: CinematicEventFrequency.BALANCED.name)
        } catch (_: Exception) {
            CinematicEventFrequency.BALANCED
        }

        val timeMoodName = prefs.getString(KEY_TIME_MOOD, TimeMoodProfile.OFF.name)
        val timeMood = try {
            TimeMoodProfile.valueOf(timeMoodName ?: TimeMoodProfile.OFF.name)
        } catch (_: Exception) {
            TimeMoodProfile.OFF
        }

        val gradName = prefs.getString(KEY_GRADIENT_TYPE, GradientType.MULTI_STOP.name)
        val gradientType = try {
            GradientType.valueOf(gradName ?: GradientType.MULTI_STOP.name)
        } catch (_: Exception) {
            GradientType.MULTI_STOP
        }

        val chargingReactionName = prefs.getString(KEY_CHARGING_REACTION, WallpaperChargingReaction.ENERGY_FLOW.name)
        val chargingReaction = try {
            WallpaperChargingReaction.valueOf(chargingReactionName ?: WallpaperChargingReaction.ENERGY_FLOW.name)
        } catch (_: Exception) {
            WallpaperChargingReaction.ENERGY_FLOW
        }

        val fullChargeCelebrationName = prefs.getString(KEY_FULL_CHARGE_CELEBRATION, FullChargeCelebration.AURORA_CELEBRATION.name)
        val fullChargeCelebration = try {
            FullChargeCelebration.valueOf(fullChargeCelebrationName ?: FullChargeCelebration.AURORA_CELEBRATION.name)
        } catch (_: Exception) {
            FullChargeCelebration.AURORA_CELEBRATION
        }

        val safeAreaName = prefs.getString(KEY_SAFE_AREA, WallpaperSafeAreaMode.AUTO.name)
        val safeAreaMode = try {
            WallpaperSafeAreaMode.valueOf(safeAreaName ?: WallpaperSafeAreaMode.AUTO.name)
        } catch (_: Exception) {
            WallpaperSafeAreaMode.AUTO
        }

        return WallpaperConfig(
            style = style,
            sceneSeed = prefs.getLong(KEY_SCENE_SEED, 133742L),
            isSeedLocked = prefs.getBoolean(KEY_SEED_LOCKED, false),
            parallaxStrength = parallaxStrength,
            parallaxProfile = parallaxProfile,
            motionSensitivity = motionSensitivity,
            customSensitivityPercent = prefs.getInt(KEY_CUSTOM_SENSITIVITY, 50),
            cinematicPreset = cinematicPreset,
            animationSpeed = animationSpeed,
            touchEffect = touchEffect,
            touchIntensity = touchIntensity,
            touchTrailEnabled = prefs.getBoolean(KEY_TOUCH_TRAIL, true),
            depthOfField = depthOfField,
            fpsLimit = fpsLimit,
            batterySaverMode = batterySaverMode,
            colorMode = colorMode,
            primaryColorHex = prefs.getLong(KEY_PRIMARY_COLOR, style.defaultPrimaryHex),
            secondaryColorHex = prefs.getLong(KEY_SECONDARY_COLOR, style.defaultSecondaryHex),
            tertiaryColorHex = prefs.getLong(KEY_TERTIARY_COLOR, style.defaultTertiaryHex),
            gradientType = gradientType,
            activePaletteId = prefs.getString(KEY_ACTIVE_PALETTE, "palette_cyber_cyan") ?: "palette_cyber_cyan",
            procedural3DObject = procedural3DObject,
            object3DCount = prefs.getInt(KEY_OBJECT_3D_COUNT, 8),
            object3DRotationSpeed = prefs.getFloat(KEY_OBJECT_3D_SPEED, 1.0f),
            cinematicEventFrequency = cinematicEventFrequency,
            meteorStreaksEnabled = prefs.getBoolean(KEY_METEOR_ENABLED, true),
            energyStormEnabled = prefs.getBoolean(KEY_ENERGY_STORM_ENABLED, true),
            timeMood = timeMood,
            glowIntensity = prefs.getFloat(KEY_GLOW_INTENSITY, 0.85f),
            glowRadius = prefs.getFloat(KEY_GLOW_RADIUS, 1.0f),
            glowFalloff = prefs.getFloat(KEY_GLOW_FALLOFF, 0.75f),
            particleDensity = prefs.getFloat(KEY_PARTICLE_DENSITY, 1.0f),
            waveIntensity = prefs.getFloat(KEY_WAVE_INTENSITY, 1.0f),
            volumetricLightIntensity = prefs.getFloat(KEY_LIGHT_INTENSITY, 0.75f),
            lightRayCount = prefs.getInt(KEY_RAY_COUNT, 4),
            dynamicLightSourcesCount = prefs.getInt(KEY_LIGHT_SOURCES_COUNT, 2),
            energyStreamCount = prefs.getInt(KEY_STREAM_COUNT, 3),
            energyStreamWidth = prefs.getFloat(KEY_STREAM_WIDTH, 3.5f),
            chargingReaction = chargingReaction,
            fullChargeCelebration = fullChargeCelebration,
            batteryIntensityScaleEnabled = prefs.getBoolean(KEY_BATTERY_SCALE_ENABLED, true),
            batteryStateVisualsEnabled = prefs.getBoolean(KEY_BATTERY_STATE_VISUALS, true),
            autoQualityEnabled = prefs.getBoolean(KEY_AUTO_QUALITY, true),
            safeAreaMode = safeAreaMode,
            isMotionLocked = prefs.getBoolean(KEY_MOTION_LOCKED, false),
            isReducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, false),
            isReducedFlashing = prefs.getBoolean(KEY_REDUCED_FLASHING, false),
            calibrationOffsetX = prefs.getFloat(KEY_CALIB_X, 0f),
            calibrationOffsetY = prefs.getFloat(KEY_CALIB_Y, 0f),
            isVideoWallpaperEnabled = prefs.getBoolean(KEY_IS_VIDEO_WALLPAPER_ENABLED, true),
            videoFilePath = prefs.getString(KEY_VIDEO_FILE_PATH, "ocean_preset"),
            videoTitle = prefs.getString(KEY_VIDEO_TITLE, "Interactive Ocean Waves & Flying Fish") ?: "Interactive Ocean Waves & Flying Fish",
            isVideoAudioMuted = prefs.getBoolean(KEY_VIDEO_AUDIO_MUTED, true),
            isVideoLooping = prefs.getBoolean(KEY_VIDEO_LOOPING, true),
            videoScalingMode = try {
                com.example.wallpaper.model.VideoScaleMode.valueOf(prefs.getString(KEY_VIDEO_SCALE_MODE, com.example.wallpaper.model.VideoScaleMode.CROP_TO_FIT.name) ?: com.example.wallpaper.model.VideoScaleMode.CROP_TO_FIT.name)
            } catch (_: Exception) {
                com.example.wallpaper.model.VideoScaleMode.CROP_TO_FIT
            },
            videoSpeedMultiplier = prefs.getFloat(KEY_VIDEO_SPEED, 1.0f),
            isVideoEdgeOverlayEnabled = prefs.getBoolean(KEY_VIDEO_EDGE_OVERLAY, true),
            isInteractiveFishEnabled = prefs.getBoolean(KEY_INTERACTIVE_FISH_ENABLED, true),
            fishIntensity = prefs.getFloat(KEY_FISH_INTENSITY, 1.0f),
            isAutoFishAmbientEnabled = prefs.getBoolean(KEY_AUTO_FISH_AMBIENT, false)
        )
    }

    private fun saveConfigToPrefs(config: WallpaperConfig) {
        scope.launch {
            prefs.edit()
                .putString(KEY_STYLE, config.style.name)
                .putLong(KEY_SCENE_SEED, config.sceneSeed)
                .putBoolean(KEY_SEED_LOCKED, config.isSeedLocked)
                .putString(KEY_PARALLAX_STRENGTH, config.parallaxStrength.name)
                .putString(KEY_PARALLAX_PROFILE, config.parallaxProfile.name)
                .putString(KEY_MOTION_SENSITIVITY, config.motionSensitivity.name)
                .putInt(KEY_CUSTOM_SENSITIVITY, config.customSensitivityPercent)
                .putString(KEY_CINEMATIC_PRESET, config.cinematicPreset.name)
                .putString(KEY_ANIMATION_SPEED, config.animationSpeed.name)
                .putString(KEY_TOUCH_EFFECT, config.touchEffect.name)
                .putString(KEY_TOUCH_INTENSITY, config.touchIntensity.name)
                .putBoolean(KEY_TOUCH_TRAIL, config.touchTrailEnabled)
                .putString(KEY_DEPTH_OF_FIELD, config.depthOfField.name)
                .putString(KEY_FPS_LIMIT, config.fpsLimit.name)
                .putString(KEY_BATTERY_SAVER, config.batterySaverMode.name)
                .putString(KEY_COLOR_MODE, config.colorMode.name)
                .putLong(KEY_PRIMARY_COLOR, config.primaryColorHex)
                .putLong(KEY_SECONDARY_COLOR, config.secondaryColorHex)
                .putLong(KEY_TERTIARY_COLOR, config.tertiaryColorHex)
                .putString(KEY_GRADIENT_TYPE, config.gradientType.name)
                .putString(KEY_ACTIVE_PALETTE, config.activePaletteId)
                .putString(KEY_OBJECT_3D_TYPE, config.procedural3DObject.name)
                .putInt(KEY_OBJECT_3D_COUNT, config.object3DCount)
                .putFloat(KEY_OBJECT_3D_SPEED, config.object3DRotationSpeed)
                .putString(KEY_EVENT_FREQ, config.cinematicEventFrequency.name)
                .putBoolean(KEY_METEOR_ENABLED, config.meteorStreaksEnabled)
                .putBoolean(KEY_ENERGY_STORM_ENABLED, config.energyStormEnabled)
                .putString(KEY_TIME_MOOD, config.timeMood.name)
                .putFloat(KEY_GLOW_INTENSITY, config.glowIntensity)
                .putFloat(KEY_GLOW_RADIUS, config.glowRadius)
                .putFloat(KEY_GLOW_FALLOFF, config.glowFalloff)
                .putFloat(KEY_PARTICLE_DENSITY, config.particleDensity)
                .putFloat(KEY_WAVE_INTENSITY, config.waveIntensity)
                .putFloat(KEY_LIGHT_INTENSITY, config.volumetricLightIntensity)
                .putInt(KEY_RAY_COUNT, config.lightRayCount)
                .putInt(KEY_LIGHT_SOURCES_COUNT, config.dynamicLightSourcesCount)
                .putInt(KEY_STREAM_COUNT, config.energyStreamCount)
                .putFloat(KEY_STREAM_WIDTH, config.energyStreamWidth)
                .putString(KEY_CHARGING_REACTION, config.chargingReaction.name)
                .putString(KEY_FULL_CHARGE_CELEBRATION, config.fullChargeCelebration.name)
                .putBoolean(KEY_BATTERY_SCALE_ENABLED, config.batteryIntensityScaleEnabled)
                .putBoolean(KEY_BATTERY_STATE_VISUALS, config.batteryStateVisualsEnabled)
                .putBoolean(KEY_AUTO_QUALITY, config.autoQualityEnabled)
                .putString(KEY_SAFE_AREA, config.safeAreaMode.name)
                .putBoolean(KEY_MOTION_LOCKED, config.isMotionLocked)
                .putBoolean(KEY_REDUCED_MOTION, config.isReducedMotion)
                .putBoolean(KEY_REDUCED_FLASHING, config.isReducedFlashing)
                .putFloat(KEY_CALIB_X, config.calibrationOffsetX)
                .putFloat(KEY_CALIB_Y, config.calibrationOffsetY)
                .putBoolean(KEY_IS_VIDEO_WALLPAPER_ENABLED, config.isVideoWallpaperEnabled)
                .putString(KEY_VIDEO_FILE_PATH, config.videoFilePath)
                .putString(KEY_VIDEO_TITLE, config.videoTitle)
                .putBoolean(KEY_VIDEO_AUDIO_MUTED, config.isVideoAudioMuted)
                .putBoolean(KEY_VIDEO_LOOPING, config.isVideoLooping)
                .putString(KEY_VIDEO_SCALE_MODE, config.videoScalingMode.name)
                .putFloat(KEY_VIDEO_SPEED, config.videoSpeedMultiplier)
                .putBoolean(KEY_VIDEO_EDGE_OVERLAY, config.isVideoEdgeOverlayEnabled)
                .putBoolean(KEY_INTERACTIVE_FISH_ENABLED, config.isInteractiveFishEnabled)
                .putFloat(KEY_FISH_INTENSITY, config.fishIntensity)
                .putBoolean(KEY_AUTO_FISH_AMBIENT, config.isAutoFishAmbientEnabled)
                .apply()
        }
    }

    private fun loadCustomProfiles(): List<CustomWallpaperProfile> {
        val jsonStr = prefs.getString(KEY_CUSTOM_PROFILES, null) ?: return BUILT_IN_WALLPAPER_PRESETS
        val list = mutableListOf<CustomWallpaperProfile>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val name = obj.getString("name")
                val isFavorite = obj.optBoolean("isFavorite", false)
                val isBuiltIn = obj.optBoolean("isBuiltIn", false)
                val createdAt = obj.optLong("createdAt", System.currentTimeMillis())

                val configObj = obj.getJSONObject("config")
                val style = try {
                    WallpaperStyle.valueOf(configObj.getString("style"))
                } catch (_: Exception) {
                    WallpaperStyle.NEON_AURORA_DEPTH
                }

                val config = WallpaperConfig(
                    style = style,
                    sceneSeed = configObj.optLong("sceneSeed", 133742L),
                    isSeedLocked = configObj.optBoolean("isSeedLocked", false),
                    parallaxStrength = try { WallpaperParallaxStrength.valueOf(configObj.optString("parallaxStrength", WallpaperParallaxStrength.FIFTY.name)) } catch (_: Exception) { WallpaperParallaxStrength.FIFTY },
                    cinematicPreset = try { CinematicMotionPreset.valueOf(configObj.optString("cinematicPreset", CinematicMotionPreset.CINEMATIC.name)) } catch (_: Exception) { CinematicMotionPreset.CINEMATIC },
                    primaryColorHex = configObj.optLong("primaryColorHex", style.defaultPrimaryHex),
                    secondaryColorHex = configObj.optLong("secondaryColorHex", style.defaultSecondaryHex),
                    tertiaryColorHex = configObj.optLong("tertiaryColorHex", style.defaultTertiaryHex),
                    glowIntensity = configObj.optDouble("glowIntensity", 0.85).toFloat(),
                    particleDensity = configObj.optDouble("particleDensity", 1.0).toFloat(),
                    waveIntensity = configObj.optDouble("waveIntensity", 1.0).toFloat()
                )

                list.add(
                    CustomWallpaperProfile(
                        id = id,
                        name = name,
                        config = config,
                        isFavorite = isFavorite,
                        createdAtTimestamp = createdAt,
                        isBuiltIn = isBuiltIn
                    )
                )
            }
        } catch (_: Exception) {
            return BUILT_IN_WALLPAPER_PRESETS
        }

        // Merge with built-in presets if missing
        val result = list.toMutableList()
        BUILT_IN_WALLPAPER_PRESETS.forEach { builtIn ->
            if (result.none { it.id == builtIn.id }) {
                result.add(builtIn)
            }
        }
        return result
    }

    fun saveCustomProfile(profile: CustomWallpaperProfile) {
        val current = _customProfilesFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == profile.id }
        if (index >= 0) {
            current[index] = profile
        } else {
            current.add(0, profile)
        }
        _customProfilesFlow.value = current
        persistProfiles(current)
    }

    fun deleteCustomProfile(id: String) {
        val current = _customProfilesFlow.value.filter { it.id != id || it.isBuiltIn }
        _customProfilesFlow.value = current
        persistProfiles(current)
    }

    fun duplicateCustomProfile(profile: CustomWallpaperProfile) {
        val duplicated = profile.copy(
            id = UUID.randomUUID().toString(),
            name = "${profile.name} (Copy)",
            isBuiltIn = false,
            createdAtTimestamp = System.currentTimeMillis()
        )
        saveCustomProfile(duplicated)
    }

    fun toggleFavorite(id: String) {
        val current = _customProfilesFlow.value.map {
            if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
        }
        _customProfilesFlow.value = current
        persistProfiles(current)
    }

    fun toggleFavoriteProfile(id: String) {
        toggleFavorite(id)
    }

    fun resetWallpaperSettings() {
        val defaultProfile = BUILT_IN_WALLPAPER_PRESETS.firstOrNull() ?: return
        updateConfig(defaultProfile.config)
    }

    private fun persistProfiles(profiles: List<CustomWallpaperProfile>) {
        scope.launch {
            val arr = JSONArray()
            profiles.forEach { p ->
                val obj = JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("isFavorite", p.isFavorite)
                    put("isBuiltIn", p.isBuiltIn)
                    put("createdAt", p.createdAtTimestamp)

                    val c = p.config
                    val configObj = JSONObject().apply {
                        put("style", c.style.name)
                        put("sceneSeed", c.sceneSeed)
                        put("isSeedLocked", c.isSeedLocked)
                        put("parallaxStrength", c.parallaxStrength.name)
                        put("cinematicPreset", c.cinematicPreset.name)
                        put("primaryColorHex", c.primaryColorHex)
                        put("secondaryColorHex", c.secondaryColorHex)
                        put("tertiaryColorHex", c.tertiaryColorHex)
                        put("glowIntensity", c.glowIntensity)
                        put("particleDensity", c.particleDensity)
                        put("waveIntensity", c.waveIntensity)
                    }
                    put("config", configObj)
                }
                arr.put(obj)
            }
            prefs.edit().putString(KEY_CUSTOM_PROFILES, arr.toString()).apply()
        }
    }

    // ------------------------------------------------
    // COLOR PALETTES
    // ------------------------------------------------
    private fun loadColorPalettes(): List<ColorPalette> {
        val json = prefs.getString(KEY_COLOR_PALETTES, null) ?: return BUILT_IN_COLOR_PALETTES
        return try {
            val arr = JSONArray(json)
            val list = mutableListOf<ColorPalette>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                val name = obj.getString("name")
                val isCustom = obj.optBoolean("isCustom", false)
                val isFavorite = obj.optBoolean("isFavorite", false)
                val colorsArr = obj.getJSONArray("colors")
                val colors = List(colorsArr.length()) { colorsArr.getLong(it) }
                list.add(ColorPalette(id, name, colors, isCustom, isFavorite))
            }
            val result = list.toMutableList()
            BUILT_IN_COLOR_PALETTES.forEach { builtIn ->
                if (result.none { it.id == builtIn.id }) {
                    result.add(builtIn)
                }
            }
            result
        } catch (_: Exception) {
            BUILT_IN_COLOR_PALETTES
        }
    }

    fun saveColorPalette(palette: ColorPalette) {
        val current = _palettesFlow.value.toMutableList()
        val idx = current.indexOfFirst { it.id == palette.id }
        if (idx >= 0) current[idx] = palette else current.add(0, palette)
        _palettesFlow.value = current
        persistPalettes(current)
    }

    fun deleteColorPalette(id: String) {
        val current = _palettesFlow.value.filter { it.id != id || !it.isCustom }
        _palettesFlow.value = current
        persistPalettes(current)
    }

    private fun persistPalettes(palettes: List<ColorPalette>) {
        scope.launch {
            val arr = JSONArray()
            palettes.forEach { p ->
                val obj = JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("isCustom", p.isCustom)
                    put("isFavorite", p.isFavorite)
                    val cArr = JSONArray()
                    p.colors.forEach { cArr.put(it) }
                    put("colors", cArr)
                }
                arr.put(obj)
            }
            prefs.edit().putString(KEY_COLOR_PALETTES, arr.toString()).apply()
        }
    }

    private fun loadRecentlyUsed(): List<String> {
        val json = prefs.getString(KEY_RECENTLY_USED, null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun recordRecentlyUsed(styleId: String) {
        val current = _recentlyUsedFlow.value.toMutableList()
        current.remove(styleId)
        current.add(0, styleId)
        val trimmed = current.take(6)
        _recentlyUsedFlow.value = trimmed

        scope.launch {
            val arr = JSONArray()
            trimmed.forEach { arr.put(it) }
            prefs.edit().putString(KEY_RECENTLY_USED, arr.toString()).apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "advanced_live_wallpaper_prefs"

        private const val KEY_STYLE = "key_wallpaper_style"
        private const val KEY_SCENE_SEED = "key_scene_seed"
        private const val KEY_SEED_LOCKED = "key_seed_locked"
        private const val KEY_PARALLAX_STRENGTH = "key_parallax_strength"
        private const val KEY_PARALLAX_PROFILE = "key_parallax_profile"
        private const val KEY_MOTION_SENSITIVITY = "key_motion_sensitivity"
        private const val KEY_CUSTOM_SENSITIVITY = "key_custom_sensitivity"
        private const val KEY_CINEMATIC_PRESET = "key_cinematic_preset"
        private const val KEY_ANIMATION_SPEED = "key_animation_speed"
        private const val KEY_TOUCH_EFFECT = "key_touch_effect"
        private const val KEY_TOUCH_INTENSITY = "key_touch_intensity"
        private const val KEY_TOUCH_TRAIL = "key_touch_trail"
        private const val KEY_DEPTH_OF_FIELD = "key_depth_of_field"
        private const val KEY_FPS_LIMIT = "key_fps_limit"
        private const val KEY_BATTERY_SAVER = "key_battery_saver"
        private const val KEY_COLOR_MODE = "key_color_mode"
        private const val KEY_PRIMARY_COLOR = "key_primary_color"
        private const val KEY_SECONDARY_COLOR = "key_secondary_color"
        private const val KEY_TERTIARY_COLOR = "key_tertiary_color"
        private const val KEY_GRADIENT_TYPE = "key_gradient_type"
        private const val KEY_ACTIVE_PALETTE = "key_active_palette"
        private const val KEY_OBJECT_3D_TYPE = "key_object_3d_type"
        private const val KEY_OBJECT_3D_COUNT = "key_object_3d_count"
        private const val KEY_OBJECT_3D_SPEED = "key_object_3d_speed"
        private const val KEY_EVENT_FREQ = "key_event_freq"
        private const val KEY_METEOR_ENABLED = "key_meteor_enabled"
        private const val KEY_ENERGY_STORM_ENABLED = "key_energy_storm_enabled"
        private const val KEY_TIME_MOOD = "key_time_mood"
        private const val KEY_GLOW_INTENSITY = "key_glow_intensity"
        private const val KEY_GLOW_RADIUS = "key_glow_radius"
        private const val KEY_GLOW_FALLOFF = "key_glow_falloff"
        private const val KEY_PARTICLE_DENSITY = "key_particle_density"
        private const val KEY_WAVE_INTENSITY = "key_wave_intensity"
        private const val KEY_LIGHT_INTENSITY = "key_light_intensity"
        private const val KEY_RAY_COUNT = "key_ray_count"
        private const val KEY_LIGHT_SOURCES_COUNT = "key_light_sources_count"
        private const val KEY_STREAM_COUNT = "key_stream_count"
        private const val KEY_STREAM_WIDTH = "key_stream_width"
        private const val KEY_CHARGING_REACTION = "key_charging_reaction"
        private const val KEY_FULL_CHARGE_CELEBRATION = "key_full_charge_celebration"
        private const val KEY_BATTERY_SCALE_ENABLED = "key_battery_scale_enabled"
        private const val KEY_BATTERY_STATE_VISUALS = "key_battery_state_visuals"
        private const val KEY_AUTO_QUALITY = "key_auto_quality"
        private const val KEY_SAFE_AREA = "key_safe_area"
        private const val KEY_MOTION_LOCKED = "key_motion_locked"
        private const val KEY_REDUCED_MOTION = "key_reduced_motion"
        private const val KEY_REDUCED_FLASHING = "key_reduced_flashing"
        private const val KEY_CALIB_X = "key_calib_x"
        private const val KEY_CALIB_Y = "key_calib_y"
        private const val KEY_CUSTOM_PROFILES = "key_custom_profiles"
        private const val KEY_COLOR_PALETTES = "key_color_palettes"
        private const val KEY_RECENTLY_USED = "key_recently_used"
        private const val KEY_IS_VIDEO_WALLPAPER_ENABLED = "key_is_video_wallpaper_enabled"
        private const val KEY_VIDEO_FILE_PATH = "key_video_file_path"
        private const val KEY_VIDEO_TITLE = "key_video_title"
        private const val KEY_VIDEO_AUDIO_MUTED = "key_video_audio_muted"
        private const val KEY_VIDEO_LOOPING = "key_video_looping"
        private const val KEY_VIDEO_SCALE_MODE = "key_video_scale_mode"
        private const val KEY_VIDEO_SPEED = "key_video_speed"
        private const val KEY_VIDEO_EDGE_OVERLAY = "key_video_edge_overlay"
        private const val KEY_INTERACTIVE_FISH_ENABLED = "key_interactive_fish_enabled"
        private const val KEY_FISH_INTENSITY = "key_fish_intensity"
        private const val KEY_AUTO_FISH_AMBIENT = "key_auto_fish_ambient"

        @Volatile
        private var instance: WallpaperPreferences? = null

        fun getInstance(context: Context): WallpaperPreferences {
            return instance ?: synchronized(this) {
                instance ?: WallpaperPreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}
