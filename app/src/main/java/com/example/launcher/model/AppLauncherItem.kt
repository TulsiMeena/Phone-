package com.example.launcher.model

import android.graphics.drawable.Drawable

/**
 * Represents an installed or simulated application node in the Circular Launcher.
 */
data class AppLauncherItem(
    val packageName: String,
    val label: String,
    val category: AppCategory = AppCategory.SYSTEM,
    val iconColorHex: Long = 0xFF00E5FF,
    val iconEmoji: String = "📱",
    val isFavorite: Boolean = false,
    val launchCount: Int = 0,
    @Transient val iconDrawable: Drawable? = null
)

enum class AppCategory(val displayName: String, val emoji: String) {
    ALL("All Apps", "📱"),
    FAVORITES("Favorites", "⭐"),
    SOCIAL("Social & Chat", "💬"),
    MEDIA("Media & Music", "🎵"),
    TOOLS("Tools & Utility", "🛠️"),
    SYSTEM("System & Core", "⚙️")
}

enum class LauncherDockSide(val label: String, val emoji: String) {
    RIGHT("Right Edge", "👉"),
    LEFT("Left Edge", "👈"),
    CENTER("Full Screen Center", "🎯"),
    BOTTOM("Bottom Edge", "👇")
}
