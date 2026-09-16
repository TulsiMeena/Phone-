package com.example.launcher.model

/**
 * Master configuration for the Circular & 3D Geometry App Launcher.
 */
data class CircularLauncherConfig(
    val isEnabled: Boolean = true,
    val layoutMode: LauncherLayoutMode = LauncherLayoutMode.CIRCULAR_RING,
    val orbitRadius: Float = 150f,
    val iconSize: Float = 52f,
    val rotationSensitivity: Float = 1.0f,
    val showLabels: Boolean = true,
    val isHapticFeedbackEnabled: Boolean = true,
    val isAmoledBlackMode: Boolean = true,
    val glowTintHex: Long = 0xFF00E5FF,
    val autoSpin: Boolean = true,
    val autoSpinSpeed: Float = 0.45f,
    val dockSide: LauncherDockSide = LauncherDockSide.CENTER,
    val isEdgeTriggerEnabled: Boolean = true,
    val dimBackgroundAlpha: Float = 0.88f,
    val favoritePackageNames: Set<String> = emptySet(),
    val searchFilter: String = "",
    val selectedCategory: AppCategory = AppCategory.ALL
)
