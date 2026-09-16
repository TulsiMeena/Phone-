package com.example.model

import java.util.UUID

enum class EffectType(
    val id: String,
    val displayName: String,
    val emoji: String,
    val description: String,
    val defaultColorHex: Long = 0xFF00E5FF,
    val supportsDirection: Boolean = true
) {
    NEON("neon", "Neon", "💡", "Vibrant glowing beam with pulse and head controls", 0xFF00E5FF, true),
    RAINBOW("rainbow", "Rainbow", "🌈", "Continuous moving multi-color spectrum around edges", 0xFFFF0055, true),
    AURORA("aurora", "Aurora", "🌌", "Soft celestial northern lights gradient flow", 0xFF00E676, true),
    PLASMA("plasma", "Plasma", "⚡", "Flowing procedural multi-phase electrical energy", 0xFFE040FB, true),
    FIRE("fire", "Fire", "🔥", "Blazing warm ember flare with procedural heat licking", 0xFFFF3D00, true),
    OCEAN("ocean", "Ocean", "🌊", "Cool aquatic waves of cyan, azure, and deep blue", 0xFF00B0FF, true),
    PULSE("pulse", "Pulse", "💓", "Rhythmic luminous surge across display boundaries", 0xFFFF1744, false),
    BREATHING("breathing", "Breathing", "🫁", "Gentle organic brightness fade with smooth easing", 0xFF7C4DFF, false),
    WAVE("wave", "Wave", "〰️", "Traveling sinusoidal light surge along borders", 0xFF00E5FF, true),
    RUNNING_LIGHT("running_light", "Running Light", "🏃", "Sharp light segment chasing around the perimeter", 0xFFFFEA00, true),
    GRADIENT_FLOW("gradient_flow", "Gradient Flow", "🌀", "Multi-color gradient smoothly streaming along path", 0xFF651FFF, true),
    COMET("comet", "Comet", "☄️", "Blazing celestial head trailing a smooth gradient tail", 0xFF00E5FF, true),
    SPARK("spark", "Spark", "✨", "Animated luminous bursts popping along display edge", 0xFFFFD700, true),
    SPECTRUM("spectrum", "Spectrum", "🎨", "Full color-wheel spectrum rotation with high fidelity", 0xFF00E5FF, true);

    companion object {
        fun fromId(id: String): EffectType {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NEON
        }
    }
}

enum class ColorMode(val label: String) {
    SINGLE_COLOR("Single Color"),
    GRADIENT("Gradient"),
    DYNAMIC("Dynamic"),
    PER_EDGE("Per Edge")
}

enum class GradientType(val label: String) {
    FLOWING("Flowing"),
    LINEAR("Linear"),
    SWEEP("Sweep"),
    CIRCULAR("Circular")
}

enum class Direction(val label: String) {
    CLOCKWISE("Clockwise"),
    COUNTER_CLOCKWISE("Counter-CW"),
    ALTERNATE("Alternate"),
    STATIC("Static")
}

enum class AnimationEasing(val label: String) {
    SMOOTH("Smooth"),
    LINEAR("Linear"),
    EASE_IN("Ease In"),
    EASE_OUT("Ease Out"),
    EASE_IN_OUT("Ease In/Out"),
    ELASTIC("Elastic")
}

enum class AnimationLoopMode(val label: String) {
    CONTINUOUS("Continuous"),
    PING_PONG("Ping-Pong"),
    ONE_DIRECTION("One Direction"),
    REVERSE("Reverse"),
    RANDOMIZED("Randomized")
}

enum class CornerStyle(val label: String) {
    FOLLOW_DEVICE("Follow Device"),
    ROUNDED("Rounded"),
    SHARP("Sharp"),
    CUSTOM("Custom")
}

enum class EdgePosition(val label: String) {
    INSIDE("Inside"),
    CENTER("Center"),
    OUTSIDE("Outside")
}

enum class GlowFalloff(val label: String) {
    SOFT("Soft"),
    SMOOTH("Smooth"),
    SHARP("Sharp")
}

enum class PerformanceMode(val label: String, val frameSkip: Int, val description: String) {
    PERFORMANCE("Ultra", 0, "Maximum visual quality and high refresh rate"),
    BALANCED("Balanced", 0, "Recommended default smooth 60–120Hz balance"),
    BATTERY_SAVER("Battery Saver", 1, "Lower rendering frequency to save battery"),
    CUSTOM("Custom", 0, "Custom target FPS, effect and glow fidelity")
}

enum class EdgePresetType(val label: String, val iconEmoji: String) {
    FULL_SCREEN("Full Screen", "📱"),
    TOP_BOTTOM("Top + Bottom", "↕️"),
    LEFT_RIGHT("Left + Right", "↔️"),
    CORNERS_ONLY("Corners Only", "📐"),
    MINIMAL("Minimal Edge", "✨"),
    STATUS_STYLE("Status Style", "🔝"),
    BOTTOM_STYLE("Bottom Style", "🔽")
}

enum class ThicknessPreset(val label: String, val dpValue: Float) {
    THIN("Thin", 4f),
    MEDIUM("Medium", 8f),
    THICK("Thick", 14f),
    EXTRA_THICK("Extra Thick", 20f);

    companion object {
        fun fromDp(dp: Float): ThicknessPreset {
            return entries.minByOrNull { kotlin.math.abs(it.dpValue - dp) } ?: MEDIUM
        }
    }
}

enum class GlowPreset(val label: String, val percentage: Int, val blurMultiplier: Float) {
    GLOW_0("0%", 0, 0.0f),
    GLOW_25("25%", 25, 0.5f),
    GLOW_50("50%", 50, 1.0f),
    GLOW_75("75%", 75, 1.6f),
    GLOW_100("100%", 100, 2.2f);

    companion object {
        fun fromPercentage(p: Int): GlowPreset {
            return entries.minByOrNull { kotlin.math.abs(it.percentage - p) } ?: GLOW_50
        }
    }
}

enum class SpeedPreset(val label: String, val multiplier: Float) {
    POINT_ONE("0.1×", 0.1f),
    QUARTER("0.25×", 0.25f),
    HALF("0.5×", 0.5f),
    NORMAL("1×", 1.0f),
    ONE_AND_HALF("1.5×", 1.5f),
    DOUBLE("2×", 2.0f),
    TRIPLE("3×", 3.0f),
    FIVE_X("5×", 5.0f);

    companion object {
        fun fromMultiplier(m: Float): SpeedPreset {
            return entries.minByOrNull { kotlin.math.abs(it.multiplier - m) } ?: NORMAL
        }
    }
}

data class ColorStop(
    val colorHex: Long,
    val position: Float // 0.0f to 1.0f
)

data class CustomGradient(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val stops: List<ColorStop>,
    val direction: Direction = Direction.CLOCKWISE,
    val speedMultiplier: Float = 1.0f,
    val gradientType: GradientType = GradientType.FLOWING,
    val isPreset: Boolean = false
)

data class PresetColor(
    val name: String,
    val hex: Long
)

val PRESET_COLORS = listOf(
    PresetColor("Cyan", 0xFF00E5FF),
    PresetColor("Blue", 0xFF2979FF),
    PresetColor("Purple", 0xFF9C27B0),
    PresetColor("Pink", 0xFFFF4081),
    PresetColor("Red", 0xFFFF1744),
    PresetColor("Orange", 0xFFFF9100),
    PresetColor("Yellow", 0xFFFFEA00),
    PresetColor("Green", 0xFF00E676),
    PresetColor("White", 0xFFFFFFFF),
    PresetColor("Amber", 0xFFFFC107),
    PresetColor("Teal", 0xFF00BFA5),
    PresetColor("Deep Violet", 0xFF6200EA)
)

val BUILT_IN_GRADIENTS = listOf(
    CustomGradient(
        id = "preset_neon_night",
        name = "Neon Night",
        stops = listOf(
            ColorStop(0xFF00E5FF, 0.0f),
            ColorStop(0xFF7C4DFF, 0.5f),
            ColorStop(0xFF00E5FF, 1.0f)
        ),
        isPreset = true
    ),
    CustomGradient(
        id = "preset_cyber",
        name = "Cyber",
        stops = listOf(
            ColorStop(0xFF00E5FF, 0.0f),
            ColorStop(0xFFFF4081, 0.5f),
            ColorStop(0xFF00E5FF, 1.0f)
        ),
        isPreset = true
    ),
    CustomGradient(
        id = "preset_fire",
        name = "Fire Flare",
        stops = listOf(
            ColorStop(0xFFFF1744, 0.0f),
            ColorStop(0xFFFF9100, 0.5f),
            ColorStop(0xFFFFEA00, 1.0f)
        ),
        isPreset = true
    ),
    CustomGradient(
        id = "preset_ocean",
        name = "Ocean Wave",
        stops = listOf(
            ColorStop(0xFF001064, 0.0f),
            ColorStop(0xFF00B0FF, 0.5f),
            ColorStop(0xFF00E5FF, 1.0f)
        ),
        isPreset = true
    ),
    CustomGradient(
        id = "preset_aurora",
        name = "Northern Lights",
        stops = listOf(
            ColorStop(0xFF00E676, 0.0f),
            ColorStop(0xFF00E5FF, 0.35f),
            ColorStop(0xFF7C4DFF, 0.7f),
            ColorStop(0xFFE040FB, 1.0f)
        ),
        isPreset = true
    ),
    CustomGradient(
        id = "preset_rainbow",
        name = "Full Spectrum",
        stops = listOf(
            ColorStop(0xFFFF0000, 0.0f),
            ColorStop(0xFFFF7F00, 0.17f),
            ColorStop(0xFFFFFF00, 0.33f),
            ColorStop(0xFF00FF00, 0.50f),
            ColorStop(0xFF0000FF, 0.67f),
            ColorStop(0xFF4B0082, 0.83f),
            ColorStop(0xFFFF0000, 1.0f)
        ),
        isPreset = true
    ),
    CustomGradient(
        id = "preset_sunset",
        name = "Sunset Glow",
        stops = listOf(
            ColorStop(0xFFFF3366, 0.0f),
            ColorStop(0xFFFF9933, 0.45f),
            ColorStop(0xFFFFCC00, 0.8f),
            ColorStop(0xFF9933FF, 1.0f)
        ),
        isPreset = true
    ),
    CustomGradient(
        id = "preset_minimal",
        name = "Minimal Silver",
        stops = listOf(
            ColorStop(0xFFFFFFFF, 0.0f),
            ColorStop(0xFF90A4AE, 0.5f),
            ColorStop(0xFFFFFFFF, 1.0f)
        ),
        isPreset = true
    )
)

data class EdgeSelection(
    val top: Boolean = true,
    val right: Boolean = true,
    val bottom: Boolean = true,
    val left: Boolean = true
) {
    val isAllEdges: Boolean get() = top && right && bottom && left
    val hasAnyEdge: Boolean get() = top || right || bottom || left
}

data class SingleEdgeConfig(
    val isEnabled: Boolean = true,
    val colorHex: Long = 0xFF00E5FF,
    val brightnessMultiplier: Float = 1.0f,
    val opacityMultiplier: Float = 1.0f,
    val thicknessMultiplier: Float = 1.0f
)

data class IndividualEdgesConfig(
    val top: SingleEdgeConfig = SingleEdgeConfig(isEnabled = true, colorHex = 0xFF00E5FF),
    val right: SingleEdgeConfig = SingleEdgeConfig(isEnabled = true, colorHex = 0xFF7C4DFF),
    val bottom: SingleEdgeConfig = SingleEdgeConfig(isEnabled = true, colorHex = 0xFFFF4081),
    val left: SingleEdgeConfig = SingleEdgeConfig(isEnabled = true, colorHex = 0xFF00E676),
    val syncAllEdges: Boolean = true
)

data class EdgeMargins(
    val topDp: Float = 0f,
    val rightDp: Float = 0f,
    val bottomDp: Float = 0f,
    val leftDp: Float = 0f
)

data class PerEdgeColors(
    val topColorHex: Long = 0xFF00E5FF,
    val rightColorHex: Long = 0xFF7C4DFF,
    val bottomColorHex: Long = 0xFFFF4081,
    val leftColorHex: Long = 0xFF00E676
)

data class EdgeLightingPreset(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val effectType: EffectType,
    val colorMode: ColorMode,
    val colorHex: Long,
    val secondaryColorHex: Long = 0xFF7C4DFF,
    val activeGradientId: String? = null,
    val brightness: Float = 0.85f,
    val lightingOpacity: Float = 1.0f,
    val effectIntensity: Float = 0.85f,
    val customThicknessDp: Float = 8f,
    val thickness: ThicknessPreset = ThicknessPreset.MEDIUM,
    val glow: GlowPreset = GlowPreset.GLOW_50,
    val glowIntensity: Float = 0.5f,
    val speed: SpeedPreset = SpeedPreset.NORMAL,
    val customSpeed: Float = 1.0f,
    val direction: Direction = Direction.CLOCKWISE,
    val animationEasing: AnimationEasing = AnimationEasing.SMOOTH,
    val animationLoopMode: AnimationLoopMode = AnimationLoopMode.CONTINUOUS,
    val isCornerOnly: Boolean = false,
    val cornerRadiusDp: Float = 32f,
    val cornerStyle: CornerStyle = CornerStyle.FOLLOW_DEVICE,
    val edgePosition: EdgePosition = EdgePosition.CENTER,
    val isFavorite: Boolean = false,
    val isBuiltIn: Boolean = false
)

val BUILT_IN_PRESETS = listOf(
    EdgeLightingPreset(
        id = "preset_neon_night",
        name = "Neon Night",
        effectType = EffectType.NEON,
        colorMode = ColorMode.GRADIENT,
        colorHex = 0xFF00E5FF,
        secondaryColorHex = 0xFF7C4DFF,
        activeGradientId = "preset_neon_night",
        brightness = 0.85f,
        lightingOpacity = 1.0f,
        effectIntensity = 0.9f,
        customThicknessDp = 8f,
        thickness = ThicknessPreset.MEDIUM,
        glow = GlowPreset.GLOW_50,
        glowIntensity = 0.5f,
        speed = SpeedPreset.NORMAL,
        customSpeed = 1.0f,
        isFavorite = true,
        isBuiltIn = true
    ),
    EdgeLightingPreset(
        id = "preset_cyber",
        name = "Cyber Purple",
        effectType = EffectType.NEON,
        colorMode = ColorMode.GRADIENT,
        colorHex = 0xFF00E5FF,
        secondaryColorHex = 0xFFFF4081,
        activeGradientId = "preset_cyber",
        brightness = 0.90f,
        lightingOpacity = 1.0f,
        effectIntensity = 0.95f,
        customThicknessDp = 12f,
        thickness = ThicknessPreset.THICK,
        glow = GlowPreset.GLOW_75,
        glowIntensity = 0.75f,
        speed = SpeedPreset.ONE_AND_HALF,
        customSpeed = 1.5f,
        isFavorite = true,
        isBuiltIn = true
    ),
    EdgeLightingPreset(
        id = "preset_fire",
        name = "Blazing Fire",
        effectType = EffectType.FIRE,
        colorMode = ColorMode.DYNAMIC,
        colorHex = 0xFFFF3D00,
        brightness = 0.90f,
        lightingOpacity = 1.0f,
        effectIntensity = 0.9f,
        customThicknessDp = 9f,
        thickness = ThicknessPreset.MEDIUM,
        glow = GlowPreset.GLOW_75,
        glowIntensity = 0.75f,
        speed = SpeedPreset.NORMAL,
        customSpeed = 1.0f,
        isFavorite = true,
        isBuiltIn = true
    ),
    EdgeLightingPreset(
        id = "preset_ocean",
        name = "Ocean Wave",
        effectType = EffectType.OCEAN,
        colorMode = ColorMode.DYNAMIC,
        colorHex = 0xFF00B0FF,
        brightness = 0.85f,
        lightingOpacity = 1.0f,
        effectIntensity = 0.85f,
        customThicknessDp = 8f,
        thickness = ThicknessPreset.MEDIUM,
        glow = GlowPreset.GLOW_50,
        glowIntensity = 0.5f,
        speed = SpeedPreset.NORMAL,
        customSpeed = 1.0f,
        isFavorite = false,
        isBuiltIn = true
    ),
    EdgeLightingPreset(
        id = "preset_aurora",
        name = "Aurora Lights",
        effectType = EffectType.AURORA,
        colorMode = ColorMode.DYNAMIC,
        colorHex = 0xFF00E676,
        brightness = 0.80f,
        lightingOpacity = 1.0f,
        effectIntensity = 0.85f,
        customThicknessDp = 8f,
        thickness = ThicknessPreset.MEDIUM,
        glow = GlowPreset.GLOW_75,
        glowIntensity = 0.75f,
        speed = SpeedPreset.HALF,
        customSpeed = 0.6f,
        isFavorite = true,
        isBuiltIn = true
    ),
    EdgeLightingPreset(
        id = "preset_rainbow",
        name = "Rainbow Prism",
        effectType = EffectType.RAINBOW,
        colorMode = ColorMode.DYNAMIC,
        colorHex = 0xFFFF0055,
        brightness = 0.85f,
        lightingOpacity = 1.0f,
        effectIntensity = 0.9f,
        customThicknessDp = 8f,
        thickness = ThicknessPreset.MEDIUM,
        glow = GlowPreset.GLOW_50,
        glowIntensity = 0.5f,
        speed = SpeedPreset.NORMAL,
        customSpeed = 1.0f,
        isFavorite = true,
        isBuiltIn = true
    ),
    EdgeLightingPreset(
        id = "preset_corners_only",
        name = "Corner Accents",
        effectType = EffectType.BREATHING,
        colorMode = ColorMode.SINGLE_COLOR,
        colorHex = 0xFF00E5FF,
        brightness = 0.90f,
        lightingOpacity = 1.0f,
        effectIntensity = 0.8f,
        customThicknessDp = 10f,
        thickness = ThicknessPreset.MEDIUM,
        glow = GlowPreset.GLOW_75,
        glowIntensity = 0.7f,
        speed = SpeedPreset.HALF,
        customSpeed = 0.8f,
        isCornerOnly = true,
        isFavorite = false,
        isBuiltIn = true
    ),
    EdgeLightingPreset(
        id = "preset_minimal",
        name = "Minimal Silver",
        effectType = EffectType.BREATHING,
        colorMode = ColorMode.SINGLE_COLOR,
        colorHex = 0xFFFFFFFF,
        brightness = 0.65f,
        lightingOpacity = 0.85f,
        effectIntensity = 0.6f,
        customThicknessDp = 4f,
        thickness = ThicknessPreset.THIN,
        glow = GlowPreset.GLOW_25,
        glowIntensity = 0.25f,
        speed = SpeedPreset.HALF,
        customSpeed = 0.5f,
        isFavorite = false,
        isBuiltIn = true
    )
)

data class EdgeLightingConfig(
    val isEnabled: Boolean = false,
    val effectType: EffectType = EffectType.NEON,
    val colorMode: ColorMode = ColorMode.SINGLE_COLOR,
    val colorHex: Long = 0xFF00E5FF,
    val secondaryColorHex: Long = 0xFF7C4DFF,
    val activeGradientId: String? = null,
    val gradientType: GradientType = GradientType.FLOWING,

    // Brightness & Opacity
    val brightness: Float = 0.85f, // 0.0f to 1.0f
    val lightingOpacity: Float = 1.0f, // 0.0f to 1.0f
    val effectIntensity: Float = 0.85f, // 0.0f to 1.0f

    // Glow controls
    val glow: GlowPreset = GlowPreset.GLOW_50,
    val glowIntensity: Float = 0.5f, // 0.0f to 1.0f
    val glowSpread: Float = 1.0f, // 0.5f to 2.5f
    val glowFalloff: GlowFalloff = GlowFalloff.SMOOTH,

    // Thickness & Margins
    val customThicknessDp: Float = 8f, // 2f to 32f
    val thickness: ThicknessPreset = ThicknessPreset.MEDIUM,
    val edgePosition: EdgePosition = EdgePosition.CENTER,
    val margins: EdgeMargins = EdgeMargins(),

    // Corner Geometry & Corner-Only Mode
    val cornerRadiusDp: Float = 32f,
    val isAutoCornerRadius: Boolean = true,
    val cornerStyle: CornerStyle = CornerStyle.FOLLOW_DEVICE,
    val cornerIntensity: Float = 1.0f, // 0.0 to 1.0
    val isCornerOnly: Boolean = false,
    val cornerSizeDp: Float = 48f,
    val cornerLengthPercent: Float = 0.18f,

    // Individual & Edge Selection
    val edgeSelection: EdgeSelection = EdgeSelection(),
    val perEdgeColors: PerEdgeColors = PerEdgeColors(),
    val individualEdges: IndividualEdgesConfig = IndividualEdgesConfig(),

    // Animation & Physics
    val speed: SpeedPreset = SpeedPreset.NORMAL,
    val customSpeed: Float = 1.0f, // 0.1x to 5.0x
    val direction: Direction = Direction.CLOCKWISE,
    val animationEasing: AnimationEasing = AnimationEasing.SMOOTH,
    val animationLoopMode: AnimationLoopMode = AnimationLoopMode.CONTINUOUS,

    // Performance & Optimization
    val performanceMode: PerformanceMode = PerformanceMode.BALANCED,
    val targetFps: Int = 60,
    val effectQuality: Float = 1.0f,
    val glowQuality: Float = 1.0f,
    val isAmoledOptimized: Boolean = true,
    val isAdaptiveFpsEnabled: Boolean = true,
    val isThermalThrottlingEnabled: Boolean = true,
    val isBatterySaverPromptDismissed: Boolean = false,

    // Favorites & Presets
    val favorites: List<String> = listOf("rainbow", "aurora", "neon", "fire", "preset_cyber", "preset_neon_night"),

    // Effect specific parameters
    val neonPulseIntensity: Float = 0.5f,
    val neonHeadLengthPercent: Float = 0.38f,
    val auroraWaveIntensity: Float = 0.7f,
    val oceanWaveIntensity: Float = 0.6f,
    val cometTailLengthPercent: Float = 0.45f,
    val sparkDensity: Float = 0.6f,
    val waveWidthPercent: Float = 0.30f,
    // 📸 Camera Notch Lighting Ring
    val cameraNotch: CameraNotchConfig = CameraNotchConfig()
)

enum class NotchCutoutType(val label: String, val emoji: String) {
    NONE("Disabled", "🚫"),
    CENTER_PUNCH_HOLE("Center Punch Hole", "🎯"),
    LEFT_PUNCH_HOLE("Left Punch Hole", "↖️"),
    RIGHT_PUNCH_HOLE("Right Punch Hole", "↗️"),
    WATERDROP_TEARDROP("Waterdrop / Teardrop", "💧"),
    PILL_DYNAMIC_ISLAND("Pill / Dynamic Capsule", "💊")
}

data class CameraNotchConfig(
    val isEnabled: Boolean = false,
    val cutoutType: NotchCutoutType = NotchCutoutType.CENTER_PUNCH_HOLE,
    val ringRadiusDp: Float = 18f,
    val ringThicknessDp: Float = 3.5f,
    val ringGlowIntensity: Float = 0.8f,
    val ringColorHex: Long = 0xFF00E5FF,
    val isPulseAnimationEnabled: Boolean = true,
    val isBatteryLevelRing: Boolean = false,
    val ringTopMarginDp: Float = 12f
)
