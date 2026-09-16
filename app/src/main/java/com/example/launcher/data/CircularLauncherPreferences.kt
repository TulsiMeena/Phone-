package com.example.launcher.data

import android.content.Context
import android.content.SharedPreferences
import com.example.launcher.model.AppCategory
import com.example.launcher.model.CircularLauncherConfig
import com.example.launcher.model.LauncherDockSide
import com.example.launcher.model.LauncherLayoutMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray

class CircularLauncherPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _configFlow = MutableStateFlow(loadConfig())
    val configFlow: StateFlow<CircularLauncherConfig> = _configFlow.asStateFlow()

    fun updateConfig(newConfig: CircularLauncherConfig) {
        _configFlow.value = newConfig
        scope.launch {
            saveConfig(newConfig)
        }
    }

    fun toggleFavorite(packageName: String) {
        val currentFavs = _configFlow.value.favoritePackageNames.toMutableSet()
        if (currentFavs.contains(packageName)) {
            currentFavs.remove(packageName)
        } else {
            currentFavs.add(packageName)
        }
        updateConfig(_configFlow.value.copy(favoritePackageNames = currentFavs))
    }

    fun setLayoutMode(mode: LauncherLayoutMode) {
        updateConfig(_configFlow.value.copy(layoutMode = mode))
    }

    private fun loadConfig(): CircularLauncherConfig {
        val modeStr = prefs.getString(KEY_LAYOUT_MODE, LauncherLayoutMode.CIRCULAR_RING.name)
        val mode = try {
            LauncherLayoutMode.valueOf(modeStr ?: LauncherLayoutMode.CIRCULAR_RING.name)
        } catch (_: Exception) {
            LauncherLayoutMode.CIRCULAR_RING
        }

        val dockStr = prefs.getString(KEY_DOCK_SIDE, LauncherDockSide.CENTER.name)
        val dock = try {
            LauncherDockSide.valueOf(dockStr ?: LauncherDockSide.CENTER.name)
        } catch (_: Exception) {
            LauncherDockSide.CENTER
        }

        val favsJson = prefs.getString(KEY_FAVORITES, "[]") ?: "[]"
        val favs = mutableSetOf<String>()
        try {
            val arr = JSONArray(favsJson)
            for (i in 0 until arr.length()) {
                favs.add(arr.getString(i))
            }
        } catch (_: Exception) {}

        return CircularLauncherConfig(
            isEnabled = prefs.getBoolean(KEY_IS_ENABLED, true),
            layoutMode = mode,
            orbitRadius = prefs.getFloat(KEY_ORBIT_RADIUS, 150f),
            iconSize = prefs.getFloat(KEY_ICON_SIZE, 52f),
            rotationSensitivity = prefs.getFloat(KEY_ROTATION_SENSITIVITY, 1.0f),
            showLabels = prefs.getBoolean(KEY_SHOW_LABELS, true),
            isHapticFeedbackEnabled = prefs.getBoolean(KEY_HAPTIC, true),
            isAmoledBlackMode = prefs.getBoolean(KEY_AMOLED, true),
            glowTintHex = prefs.getLong(KEY_GLOW_TINT, 0xFF00E5FF),
            autoSpin = prefs.getBoolean(KEY_AUTO_SPIN, true),
            autoSpinSpeed = prefs.getFloat(KEY_AUTO_SPIN_SPEED, 0.45f),
            dockSide = dock,
            isEdgeTriggerEnabled = prefs.getBoolean(KEY_EDGE_TRIGGER, true),
            favoritePackageNames = favs
        )
    }

    private fun saveConfig(config: CircularLauncherConfig) {
        val favsArray = JSONArray()
        config.favoritePackageNames.forEach { favsArray.put(it) }

        prefs.edit()
            .putBoolean(KEY_IS_ENABLED, config.isEnabled)
            .putString(KEY_LAYOUT_MODE, config.layoutMode.name)
            .putFloat(KEY_ORBIT_RADIUS, config.orbitRadius)
            .putFloat(KEY_ICON_SIZE, config.iconSize)
            .putFloat(KEY_ROTATION_SENSITIVITY, config.rotationSensitivity)
            .putBoolean(KEY_SHOW_LABELS, config.showLabels)
            .putBoolean(KEY_HAPTIC, config.isHapticFeedbackEnabled)
            .putBoolean(KEY_AMOLED, config.isAmoledBlackMode)
            .putLong(KEY_GLOW_TINT, config.glowTintHex)
            .putBoolean(KEY_AUTO_SPIN, config.autoSpin)
            .putFloat(KEY_AUTO_SPIN_SPEED, config.autoSpinSpeed)
            .putString(KEY_DOCK_SIDE, config.dockSide.name)
            .putBoolean(KEY_EDGE_TRIGGER, config.isEdgeTriggerEnabled)
            .putString(KEY_FAVORITES, favsArray.toString())
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "circular_launcher_prefs"
        private const val KEY_IS_ENABLED = "is_enabled"
        private const val KEY_LAYOUT_MODE = "layout_mode"
        private const val KEY_ORBIT_RADIUS = "orbit_radius"
        private const val KEY_ICON_SIZE = "icon_size"
        private const val KEY_ROTATION_SENSITIVITY = "rotation_sensitivity"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_HAPTIC = "haptic"
        private const val KEY_AMOLED = "amoled"
        private const val KEY_GLOW_TINT = "glow_tint"
        private const val KEY_AUTO_SPIN = "auto_spin"
        private const val KEY_AUTO_SPIN_SPEED = "auto_spin_speed"
        private const val KEY_DOCK_SIDE = "dock_side"
        private const val KEY_EDGE_TRIGGER = "edge_trigger"
        private const val KEY_FAVORITES = "favorites"

        @Volatile
        private var instance: CircularLauncherPreferences? = null

        fun getInstance(context: Context): CircularLauncherPreferences {
            return instance ?: synchronized(this) {
                instance ?: CircularLauncherPreferences(context).also { instance = it }
            }
        }
    }
}
