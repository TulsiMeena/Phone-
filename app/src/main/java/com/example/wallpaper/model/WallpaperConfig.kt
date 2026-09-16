package com.example.wallpaper.model

import java.util.UUID

enum class WallpaperStyle(
    val id: String,
    val displayName: String,
    val description: String,
    val emoji: String,
    val defaultPrimaryHex: Long,
    val defaultSecondaryHex: Long,
    val defaultTertiaryHex: Long
) {
    NEON_AURORA_DEPTH(
        id = "neon_aurora_depth",
        displayName = "Neon Aurora Depth",
        description = "Multi-layer luminous aurora waves, floating glowing embers, and 3D volumetric light rays",
        emoji = "🌌",
        defaultPrimaryHex = 0xFF00E5FF,
        defaultSecondaryHex = 0xFF7C4DFF,
        defaultTertiaryHex = 0xFF00E676
    ),
    CYBER_CITY_ENERGY(
        id = "cyber_city_energy",
        displayName = "Cyber City Energy",
        description = "Futuristic neon light trails, distant grid structures, and digital atmospheric depth",
        emoji = "🏙️",
        defaultPrimaryHex = 0xFFFF007F,
        defaultSecondaryHex = 0xFF00E5FF,
        defaultTertiaryHex = 0xFFFFD700
    ),
    GALAXY_MOTION(
        id = "galaxy_motion",
        displayName = "Galaxy Motion",
        description = "Deep celestial nebula clouds, slow swirling starfield clusters, and cosmic parallax",
        emoji = "✨",
        defaultPrimaryHex = 0xFF9C27B0,
        defaultSecondaryHex = 0xFF3F51B5,
        defaultTertiaryHex = 0xFF00BCD4
    ),
    LIQUID_NEBULA(
        id = "liquid_nebula",
        displayName = "Liquid Nebula",
        description = "Fluid morphing chromatic clouds, glowing boundary contours, and organic wave deformation",
        emoji = "🌊",
        defaultPrimaryHex = 0xFF00B0FF,
        defaultSecondaryHex = 0xFFFF4081,
        defaultTertiaryHex = 0xFF651FFF
    ),
    COSMIC_PARTICLES(
        id = "cosmic_particles",
        displayName = "Cosmic Particles",
        description = "Dense multi-speed glowing particle field with orbital gravity centers and light pulses",
        emoji = "🌠",
        defaultPrimaryHex = 0xFFFFD700,
        defaultSecondaryHex = 0xFFFF5722,
        defaultTertiaryHex = 0xFF00E5FF
    ),
    ELECTRIC_OCEAN(
        id = "electric_ocean",
        displayName = "Electric Ocean",
        description = "Bioluminescent undulating fluid waves, electrical crest ripples, and watery light caustics",
        emoji = "⚡",
        defaultPrimaryHex = 0xFF00E5FF,
        defaultSecondaryHex = 0xFF00E676,
        defaultTertiaryHex = 0xFF2979FF
    ),
    PLASMA_FLOW(
        id = "plasma_flow",
        displayName = "Plasma Flow",
        description = "High-energy ion plasma streams, chromatic magnetic field lines, and radiant core glow",
        emoji = "🔮",
        defaultPrimaryHex = 0xFFFF1744,
        defaultSecondaryHex = 0xFFFF9100,
        defaultTertiaryHex = 0xFFE040FB
    ),
    CRYSTAL_ENERGY(
        id = "crystal_energy",
        displayName = "Crystal Energy",
        description = "Prismatic geometric refraction facets, spectral light beams, and crystalline shimmer",
        emoji = "💎",
        defaultPrimaryHex = 0xFF00E5FF,
        defaultSecondaryHex = 0xFFE040FB,
        defaultTertiaryHex = 0xFFFFFFFF
    ),
    FUTURISTIC_SPACE(
        id = "futuristic_space",
        displayName = "Futuristic Space",
        description = "Deep dark hyper-space travel, warp speed velocity streaks, and distant planetary haze",
        emoji = "🚀",
        defaultPrimaryHex = 0xFF00E5FF,
        defaultSecondaryHex = 0xFF18FFFF,
        defaultTertiaryHex = 0xFF304FFE
    ),
    FIRE_AND_ICE(
        id = "fire_and_ice",
        displayName = "Fire & Ice",
        description = "Two contrasting primal energy zones with dynamic thermal clash and fluid vortex blending",
        emoji = "🔥",
        defaultPrimaryHex = 0xFFFF3D00,
        defaultSecondaryHex = 0xFF00E5FF,
        defaultTertiaryHex = 0xFFFFAB00
    ),
    DREAM_AURORA(
        id = "dream_aurora",
        displayName = "Dream Aurora",
        description = "Soft ethereal pastel curtains, celestial twilight glow, and soothing floating stardust",
        emoji = "🦄",
        defaultPrimaryHex = 0xFFFF80AB,
        defaultSecondaryHex = 0xFFB388FF,
        defaultTertiaryHex = 0xFF80D8FF
    ),
    DIGITAL_MATRIX(
        id = "digital_matrix",
        displayName = "Digital Matrix",
        description = "Cascading cybernetic code streams, glowing quantum glyphs, and responsive grid depth",
        emoji = "📟",
        defaultPrimaryHex = 0xFF00E676,
        defaultSecondaryHex = 0xFF00B0FF,
        defaultTertiaryHex = 0xFF76FF03
    )
}

enum class WallpaperParallaxStrength(val label: String, val factor: Float) {
    OFF("OFF (0%)", 0f),
    TEN("10%", 0.10f),
    TWENTY_FIVE("25%", 0.25f),
    FIFTY("50% (Default)", 0.50f),
    SEVENTY_FIVE("75%", 0.75f),
    ONE_HUNDRED("100%", 1.0f)
}

enum class ParallaxProfile(val label: String, val factor: Float, val maxOffsetDp: Float, val zDepthScale: Float) {
    MINIMAL("Minimal", 0.15f, 15f, 0.05f),
    BALANCED("Balanced", 0.35f, 35f, 0.10f),
    CINEMATIC("Cinematic (Default)", 0.60f, 60f, 0.20f),
    DEEP("Deep", 0.85f, 85f, 0.35f),
    EXTREME("Extreme (Safe Bound)", 1.20f, 120f, 0.50f)
}

enum class Procedural3DObjectType(val label: String, val description: String) {
    NONE("None", "No floating 3D objects"),
    CRYSTALS("Geometric Crystals", "Floating prismatic octahedrons & quartz shards with light refraction"),
    CELESTIAL_RINGS("Celestial Rings", "Orbital cosmic halos & particle rings with dynamic tilt"),
    ENERGY_SHARDS("Energy Shards", "Floating illuminated polygon fragments with edge glow"),
    ORBITING_SPHERES("Shaded Spheres", "3D illuminated planetary orbs with specular highlights"),
    QUANTUM_POLYHEDRA("Quantum Polyhedra", "Slowly revolving 3D wireframe & shaded polyhedral nodes"),
    MIXED_3D("Mixed Procedural 3D", "Harmonic combination of crystals, rings, and energy shards")
}

enum class CinematicEventFrequency(val label: String, val minIntervalSec: Float, val maxIntervalSec: Float) {
    OFF("Disabled", Float.MAX_VALUE, Float.MAX_VALUE),
    RARE("Rare (30-60s)", 30f, 60f),
    BALANCED("Balanced (15-30s)", 15f, 30f),
    FREQUENT("Frequent (8-15s)", 8f, 15f)
}

enum class CinematicEventType(val label: String) {
    NONE("None"),
    METEOR_STREAK("Meteor Streak"),
    ENERGY_STORM("Energy Storm"),
    AURORA_WAVE("Aurora Wave"),
    LIGHT_BURST("Volumetric Light Burst")
}

enum class TimeMoodProfile(val label: String, val description: String) {
    OFF("Disabled", "Uses preset fixed color palette"),
    AUTO_DEVICE_TIME("Auto Device Time", "Dynamically transitions visual mood based on local hour"),
    MORNING("Morning Mood (Dawn)", "Golden sunrise & soft pastel radiance (06:00 - 11:00)"),
    DAY("Day Mood (Vibrant)", "High-contrast azure & crystal clarity (11:00 - 17:00)"),
    EVENING("Evening Mood (Sunset)", "Twilight violet & warm amber embers (17:00 - 21:00)"),
    NIGHT("Night Mood (Cosmic)", "Deep indigo nebula & neon bioluminescence (21:00 - 06:00)")
}

enum class GradientType(val label: String) {
    LINEAR("Linear"),
    RADIAL("Radial"),
    ANGULAR("Angular / Sweep"),
    MULTI_STOP("Multi-Stop")
}

enum class LayerType(val label: String, val defaultOrder: Int) {
    BACKGROUND_ATMOSPHERE("Atmosphere & Fog", 0),
    NEBULA_FLUID("Nebula & Fluid Waves", 1),
    GRID_STARFIELD("Celestial Grid & Starfield", 2),
    OBJECTS_3D("3D Procedural Objects", 3),
    ENERGY_CONDUITS("Energy Conduits & Streams", 4),
    LIGHT_SOURCES("Traveling Light Sources", 5),
    PARTICLES_FIELD("Particle Engine", 6),
    FOREGROUND_FX("Touch & Event FX", 7)
}

data class LayerItem(
    val type: LayerType,
    val isEnabled: Boolean = true,
    val opacity: Float = 1.0f,
    val speedFactor: Float = 1.0f,
    val depthFactor: Float = 1.0f,
    val brightness: Float = 1.0f,
    val glowFactor: Float = 1.0f
)

data class ColorPalette(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colors: List<Long>,
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false
)

val BUILT_IN_COLOR_PALETTES: List<ColorPalette> = listOf(
    ColorPalette("palette_cyber_cyan", "Cyber Cyan", listOf(0xFF00E5FF, 0xFF7C4DFF, 0xFF00E676, 0xFFFF007F)),
    ColorPalette("palette_aurora", "Aurora Borealis", listOf(0xFF00E676, 0xFF00E5FF, 0xFF7C4DFF, 0xFFE040FB)),
    ColorPalette("palette_deep_space", "Deep Space", listOf(0xFF3F51B5, 0xFF9C27B0, 0xFF00BCD4, 0xFF1A237E)),
    ColorPalette("palette_nebula_purple", "Nebula Purple", listOf(0xFFE040FB, 0xFF7C4DFF, 0xFFFF4081, 0xFF651FFF)),
    ColorPalette("palette_fire_ice", "Fire & Ice", listOf(0xFFFF3D00, 0xFFFFAB00, 0xFF00E5FF, 0xFF2979FF)),
    ColorPalette("palette_electric_ocean", "Electric Ocean", listOf(0xFF00E5FF, 0xFF00B0FF, 0xFF00E676, 0xFF18FFFF)),
    ColorPalette("palette_crystal", "Prismatic Crystal", listOf(0xFF00E5FF, 0xFFE040FB, 0xFFFFFFFF, 0xFF80D8FF)),
    ColorPalette("palette_solar", "Solar Flare", listOf(0xFFFFD700, 0xFFFF5722, 0xFFFF1744, 0xFFFFAB00)),
    ColorPalette("palette_midnight", "Midnight Abyss", listOf(0xFF1E88E5, 0xFF5E35B1, 0xFF00E5FF, 0xFF0D47A1)),
    ColorPalette("palette_dream", "Dream Pastel", listOf(0xFFFF80AB, 0xFFB388FF, 0xFF80D8FF, 0xFFFFD180)),
    ColorPalette("palette_matrix", "Matrix Emerald", listOf(0xFF00E676, 0xFF76FF03, 0xFF00B0FF, 0xFF1DE9B6)),
    ColorPalette("palette_holographic", "Holographic Rainbow", listOf(0xFFFF007F, 0xFFFFD700, 0xFF00E5FF, 0xFF7C4DFF))
)

enum class WallpaperMotionSensitivity(val label: String, val multiplier: Float) {
    LOW("Low", 0.5f),
    NORMAL("Normal (Default)", 1.0f),
    HIGH("High", 1.5f),
    CUSTOM("Custom", 1.0f)
}

enum class CinematicMotionPreset(
    val label: String,
    val description: String,
    val speedMultiplier: Float,
    val cameraDamping: Float,
    val particleSpeedFactor: Float,
    val lightDriftFactor: Float
) {
    SLOW("Slow", "Ultra-smooth relaxing drift and gentle harmonic sway", 0.35f, 0.95f, 0.4f, 0.3f),
    CINEMATIC("Cinematic", "Balanced natural filmic camera glide with rich depth", 0.75f, 0.88f, 0.8f, 0.7f),
    DYNAMIC("Dynamic", "Responsive tilt-driven parallax with vibrant currents", 1.25f, 0.80f, 1.2f, 1.2f),
    ENERGETIC("Energetic", "High-velocity particles and lively kinetic light pulses", 1.75f, 0.72f, 1.6f, 1.6f),
    DREAM("Dream", "Soft pastel breathing cycles with floating stardust", 0.50f, 0.92f, 0.5f, 0.4f),
    COSMIC("Cosmic", "Deep celestial gravitational rotation and warp depth", 0.90f, 0.85f, 1.0f, 0.9f)
}

enum class WallpaperAnimationSpeed(val label: String, val multiplier: Float) {
    VERY_SLOW("0.25×", 0.25f),
    SLOW("0.5×", 0.5f),
    NORMAL("1.0×", 1.0f),
    FAST("1.5×", 1.5f),
    ULTRA("2.0×", 2.0f)
}

enum class WallpaperTouchEffect(val label: String, val description: String) {
    OFF("OFF", "No touch response"),
    ATTRACT_GRAVITY("Attract Gravity", "Pulls floating particles toward finger touch point"),
    REPEL_GRAVITY("Repel Gravity", "Pushes particles away in an organic kinetic forcefield"),
    ORBIT_GRAVITY("Orbit Vortex", "Spins nearby particles into an orbital swirling vortex"),
    RIPPLE("Shockwave Ripple", "Expands circular kinetic rings across all layers"),
    LIGHT_WAVE("Light Wave Burst", "Illuminates scene with a radiant soft volumetric flare"),
    TOUCH_TRAIL("Luminous Trail", "Spawns a glowing particle stream that gracefully decays"),
    FLUID_DISTORTION("Fluid Swirl", "Warps and displaces aurora liquid layers dynamically")
}

enum class WallpaperTouchIntensity(val label: String, val factor: Float) {
    ZERO("0%", 0f),
    TWENTY_FIVE("25%", 0.25f),
    FIFTY("50% (Default)", 0.50f),
    SEVENTY_FIVE("75%", 0.75f),
    ONE_HUNDRED("100%", 1.0f)
}

enum class VideoScaleMode(val label: String, val description: String) {
    CROP_TO_FIT("Crop to Fit (Default)", "Fills entire screen seamlessly by cropping borders"),
    FIT_CENTER("Fit Center", "Preserves entire video aspect ratio without cropping")
}

enum class WallpaperDepthOfField(val label: String, val blurSigma: Float) {
    OFF("OFF", 0f),
    SUBTLE("Subtle (Default)", 2.5f),
    STRONG("Strong", 6.0f)
}

enum class WallpaperFpsLimit(val label: String, val targetFps: Int) {
    FPS_24("24 FPS (Ultra Saver)", 24),
    FPS_30("30 FPS (Saver)", 30),
    FPS_45("45 FPS (Smooth)", 45),
    FPS_60("60 FPS (Ultra Smooth)", 60),
    FPS_90("90 FPS (High Refresh)", 90),
    FPS_120("120 FPS (Extreme)", 120)
}

enum class WallpaperBatterySaverMode(val label: String, val description: String, val fpsScale: Float, val particleScale: Float) {
    FULL("Full Quality (Ultra)", "Maximum visuals, full particles and 5-plane depth", 1.0f, 1.0f),
    BALANCED("Balanced (High)", "Optimized 60 FPS for everyday performance", 0.85f, 0.80f),
    LOW_POWER("Low Power (Saver)", "Throttles FPS and minimizes GPU shaders", 0.6f, 0.5f),
    MINIMAL("Minimal", "Ultra low-overhead rendering for critical battery", 0.4f, 0.3f)
}

enum class WallpaperColorMode(val label: String) {
    SINGLE("Single Color"),
    DUAL("Dual Tone"),
    MULTI("Multi-Color (3+)"),
    RAINBOW("Rainbow Spectrum"),
    CUSTOM("Custom Gradient")
}

enum class WallpaperChargingReaction(val label: String, val description: String) {
    NONE("None", "Wallpaper maintains normal visual state"),
    ENERGY_FLOW("Energy Flow", "High-velocity electric particles stream upwards"),
    AURORA_BURST("Aurora Burst", "Luminous auroras expand with radiant pulses"),
    PLASMA("Plasma Core", "Intense central plasma vortex illuminates screen"),
    LIGHTNING("Lightning Shock", "Intermittent electrical arcs flicker dynamically"),
    COSMIC_ENERGY("Cosmic Energy", "Supercharged starfield accelerates during charging")
}

enum class FullChargeCelebration(val label: String, val description: String) {
    AURORA_CELEBRATION("Aurora Celebration", "Expands shimmering multi-chromatic aurora curtains"),
    ENERGY_BURST("Energy Burst", "Radiates a golden shockwave of energy motes"),
    GOLDEN_PARTICLES("Golden Particles", "Spawns celebratory swirling golden embers"),
    COSMIC_WAVE("Cosmic Wave", "Sends pulsating celestial rings across the starfield"),
    CRYSTAL_GLOW("Crystal Glow", "Prismatic diamond light beams refract across screen")
}

enum class WallpaperSafeAreaMode(val label: String) {
    AUTO("Auto (Notch Safe)"),
    FULL_SCREEN("Full Screen (Immersive)"),
    CUSTOM("Custom Insets")
}

enum class AudioVisualizerMode(val label: String, val description: String, val emoji: String) {
    OFF("Off", "No audio reactive elements", "🔇"),
    NEON_SPECTRUM_BARS("Neon Spectrum Bars", "Multi-band floating equalizer bars with chromatic peak glow", "📊"),
    RADIAL_PULSE_RINGS("Radial Pulse Rings", "Expanding circular acoustic waves synchronized with musical rhythm", "💫"),
    BASS_SHOCKWAVE("Bass Shockwave", "Impact wave distortion that ripples when heavy bass drops", "💥"),
    FLOATING_BEAT_PARTICLES("Beat Velocity Particles", "Particles burst, accelerate and glow on every drumbeat", "✨"),
    CYBER_WAVEFORM("Laser Waveform", "Continuous glowing oscilloscope laser wave spanning the horizon", "〰️")
}

enum class AudioVisualizerSensitivity(val label: String, val multiplier: Float) {
    LOW("Low (0.5×)", 0.5f),
    BALANCED("Balanced (1.0×)", 1.0f),
    HIGH("High (1.5×)", 1.5f),
    ULTRA("Ultra Reactive (2.0×)", 2.0f)
}

enum class AudioColorSyncMode(val label: String) {
    PALETTE_MATCH("Match Wallpaper Theme"),
    CHROMATIC_BEAT("Chromatic Frequency (Bass=Cyan, Mids=Violet, Highs=Gold)"),
    ELECTRIC_NEON("Hyper Electric Neon Glow")
}

enum class WeatherFxMode(val label: String, val description: String, val emoji: String) {
    OFF("Clear Sky", "No atmospheric weather simulation", "☀️"),
    RAIN_DROPLETS("Glass Rain Droplets", "Water droplets slide down with gravity physics and splash rings", "🌧️"),
    THUNDERSTORM_LIGHTNING("Thunderstorm & Lightning", "Dynamic electrical storm with high-voltage sky branching", "⛈️"),
    SNOWFALL_MIST("Snowfall & Drift Mist", "Soft drifting 6-point snowflakes reacting to device tilt", "❄️"),
    DAY_NIGHT_CYCLE("Dynamic Day & Night", "Auto-transitions from Dawn gold to Twilight purple and Midnight indigo", "🌗")
}

enum class PhotoParallaxPreset(val title: String, val category: String, val emoji: String, val baseColorHex: Long) {
    CYBERPUNK_SKYLINE("Cyberpunk Skyline", "Cityscape", "🏙️", 0xFF00E5FF),
    CYBER_SAMURAI("Neon Ronin", "Character", "⚔️", 0xFFFF007F),
    SPACE_EXPLORER("Galactic Astronaut", "Sci-Fi", "👨‍🚀", 0xFF7C4DFF),
    HYPERCAR_NEON("Apex Hypercar", "Automotive", "🏎️", 0xFFFFD700),
    PRISMATIC_CRYSTAL("Prism Monolith", "Abstract", "💎", 0xFF00E676)
}

enum class WallpaperDoubleTapAction(val label: String, val description: String, val emoji: String) {
    CYCLE_PALETTE("Cycle Color Palette", "Instantly transitions to the next neon theme", "🎨"),
    SHOCKWAVE_BURST("Trigger Shockwave", "Blasts an energy ripple across the screen", "💥"),
    TOGGLE_GLOW_BOOST("Toggle Hyper Glow", "Switches between standard and ultra bloom", "✨"),
    RANDOMIZE_SEED("Re-roll Procedural Seed", "Generates an entirely fresh universe layout", "🎲")
}

enum class WallpaperShakeAction(val label: String, val description: String, val emoji: String) {
    SHOCKWAVE_BLAST("Energy Shockwave Blast", "Fires a massive chromatic shockwave", "🌊"),
    LIGHTNING_STORM("Trigger Lightning Flash", "Forces a high-voltage sky thunderstorm flash", "⚡"),
    CYCLE_WEATHER("Toggle Weather State", "Cycles through rain, storm, snow, and clear skies", "🌦️")
}

enum class ClockWidgetStyle(val label: String, val emoji: String) {
    CYBER_MINIMAL("Cyber Minimal", "⏱️"),
    FUTURISTIC_DIGITAL("Futuristic Digital", "📟"),
    ELEGANT_ANALOG("Elegant Analog 3D", "🕒"),
    NEON_GLOW("Neon Bloom", "✨"),
    OFF("Hidden", "🚫")
}

data class WallpaperConfig(
    val style: WallpaperStyle = WallpaperStyle.NEON_AURORA_DEPTH,
    val sceneSeed: Long = 133742L,
    val isSeedLocked: Boolean = false,
    val parallaxStrength: WallpaperParallaxStrength = WallpaperParallaxStrength.FIFTY,
    val parallaxProfile: ParallaxProfile = ParallaxProfile.CINEMATIC,
    val motionSensitivity: WallpaperMotionSensitivity = WallpaperMotionSensitivity.NORMAL,
    val customSensitivityPercent: Int = 50,
    val cinematicPreset: CinematicMotionPreset = CinematicMotionPreset.CINEMATIC,
    val animationSpeed: WallpaperAnimationSpeed = WallpaperAnimationSpeed.NORMAL,
    val touchEffect: WallpaperTouchEffect = WallpaperTouchEffect.ATTRACT_GRAVITY,
    val touchIntensity: WallpaperTouchIntensity = WallpaperTouchIntensity.FIFTY,
    val touchTrailEnabled: Boolean = true,
    val depthOfField: WallpaperDepthOfField = WallpaperDepthOfField.SUBTLE,
    val fpsLimit: WallpaperFpsLimit = WallpaperFpsLimit.FPS_60,
    val batterySaverMode: WallpaperBatterySaverMode = WallpaperBatterySaverMode.BALANCED,
    val colorMode: WallpaperColorMode = WallpaperColorMode.MULTI,
    val primaryColorHex: Long = 0xFF00E5FF,
    val secondaryColorHex: Long = 0xFF7C4DFF,
    val tertiaryColorHex: Long = 0xFF00E676,
    val customGradientColors: List<Long> = listOf(0xFF00E5FF, 0xFF7C4DFF, 0xFFFF4081, 0xFF00E676),
    val gradientType: GradientType = GradientType.MULTI_STOP,
    val colorAnimationSpeed: Float = 0.5f,
    val activePaletteId: String = "palette_cyber_cyan",
    val procedural3DObject: Procedural3DObjectType = Procedural3DObjectType.CRYSTALS,
    val object3DCount: Int = 8,
    val object3DRotationSpeed: Float = 1.0f,
    val cinematicEventFrequency: CinematicEventFrequency = CinematicEventFrequency.BALANCED,
    val meteorStreaksEnabled: Boolean = true,
    val energyStormEnabled: Boolean = true,
    val timeMood: TimeMoodProfile = TimeMoodProfile.OFF,
    val glowIntensity: Float = 0.85f,
    val glowRadius: Float = 1.0f,
    val glowFalloff: Float = 0.75f,
    val particleDensity: Float = 1.0f,
    val waveIntensity: Float = 1.0f,
    val volumetricLightIntensity: Float = 0.75f,
    val lightRayCount: Int = 4,
    val dynamicLightSourcesCount: Int = 2,
    val energyStreamCount: Int = 3,
    val energyStreamWidth: Float = 3.5f,
    val chargingReaction: WallpaperChargingReaction = WallpaperChargingReaction.ENERGY_FLOW,
    val fullChargeCelebration: FullChargeCelebration = FullChargeCelebration.AURORA_CELEBRATION,
    val batteryIntensityScaleEnabled: Boolean = true,
    val batteryStateVisualsEnabled: Boolean = true,
    val autoQualityEnabled: Boolean = true,
    val safeAreaMode: WallpaperSafeAreaMode = WallpaperSafeAreaMode.AUTO,
    val isMotionLocked: Boolean = false,
    val isReducedMotion: Boolean = false,
    val isReducedFlashing: Boolean = false,
    val calibrationOffsetX: Float = 0f,
    val calibrationOffsetY: Float = 0f,
    val isAutoCinematicFallbackEnabled: Boolean = true,
    val isSimulationPreviewActive: Boolean = false,
    // Audio Visualizer parameters
    val audioVisualizerMode: AudioVisualizerMode = AudioVisualizerMode.NEON_SPECTRUM_BARS,
    val audioSensitivity: AudioVisualizerSensitivity = AudioVisualizerSensitivity.BALANCED,
    val audioColorSyncMode: AudioColorSyncMode = AudioColorSyncMode.CHROMATIC_BEAT,
    val audioBarCount: Int = 24,
    val isAudioBassPulseEnabled: Boolean = true,
    val simulatedAudioIntensity: Float = 0.75f,
    // 🌦️ Dynamic Weather FX
    val isWeatherEnabled: Boolean = true,
    val weatherMode: WeatherFxMode = WeatherFxMode.RAIN_DROPLETS,
    val weatherIntensity: Float = 0.85f,
    val weatherWindForce: Float = 0.35f,
    val weatherLightningFrequency: Float = 0.5f,
    val isDayNightShiftEnabled: Boolean = true,
    val simulatedHourOfDay: Float = 14.0f,
    // 🖼️ 3D Parallax Photo Creator
    val isPhotoParallaxEnabled: Boolean = false,
    val photoPreset: PhotoParallaxPreset = PhotoParallaxPreset.CYBERPUNK_SKYLINE,
    val photoSubjectDepth: Float = 0.70f,
    val isPhotoNeonEdgeGlowEnabled: Boolean = true,
    val photoNeonEdgeColorHex: Long = 0xFF00E5FF,
    val photoTiltSensitivity: Float = 1.0f,
    // 👆 Double Tap & Shake Gestures
    val isDoubleTapGestureEnabled: Boolean = true,
    val doubleTapAction: WallpaperDoubleTapAction = WallpaperDoubleTapAction.CYCLE_PALETTE,
    val isShakeGestureEnabled: Boolean = true,
    val shakeAction: WallpaperShakeAction = WallpaperShakeAction.SHOCKWAVE_BLAST,
    // 🎥 Custom Video Live Wallpaper
    val isVideoWallpaperEnabled: Boolean = true,
    val videoFilePath: String? = "ocean_preset",
    val videoTitle: String = "Interactive Ocean Waves & Flying Fish",
    val isVideoAudioMuted: Boolean = true,
    val isVideoLooping: Boolean = true,
    val videoScalingMode: VideoScaleMode = VideoScaleMode.CROP_TO_FIT,
    val videoSpeedMultiplier: Float = 1.0f,
    val isVideoEdgeOverlayEnabled: Boolean = true,
    // 🐟 Interactive Ocean Live Wallpaper (Flying Fish & Water Splash Engine)
    val isInteractiveFishEnabled: Boolean = true,
    val fishIntensity: Float = 1.0f,
    val isAutoFishAmbientEnabled: Boolean = false,
    // 📱 Floating 3D Clock & System Widget Overlay
    val isClockWidgetEnabled: Boolean = false,
    val clockWidgetStyle: ClockWidgetStyle = ClockWidgetStyle.CYBER_MINIMAL,
    // 🔋 AMOLED Pure Black Battery Saver Mode
    val isAmoledBlackMode: Boolean = false,
    // 🎵 Dynamic Music Beat Response
    val isMusicBeatSyncEnabled: Boolean = true,
    // 👆 Swipe Particle Trail Color
    val swipeTrailColorHex: Long = 0xFF00E5FF,
    val layers: List<LayerItem> = listOf(
        LayerItem(LayerType.BACKGROUND_ATMOSPHERE, isEnabled = true, opacity = 1.0f),
        LayerItem(LayerType.NEBULA_FLUID, isEnabled = true, opacity = 1.0f),
        LayerItem(LayerType.GRID_STARFIELD, isEnabled = true, opacity = 1.0f),
        LayerItem(LayerType.OBJECTS_3D, isEnabled = true, opacity = 1.0f),
        LayerItem(LayerType.ENERGY_CONDUITS, isEnabled = true, opacity = 1.0f),
        LayerItem(LayerType.LIGHT_SOURCES, isEnabled = true, opacity = 1.0f),
        LayerItem(LayerType.PARTICLES_FIELD, isEnabled = true, opacity = 1.0f),
        LayerItem(LayerType.FOREGROUND_FX, isEnabled = true, opacity = 1.0f)
    )
)

data class CustomWallpaperProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val config: WallpaperConfig,
    val isFavorite: Boolean = false,
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val isBuiltIn: Boolean = false
)

data class WallpaperDiagnosticInfo(
    val isServiceActive: Boolean = false,
    val rendererState: String = "READY (GPU Procedural 3D World Engine)",
    val measuredFps: Int = 60,
    val isGpuAvailable: Boolean = true,
    val isSensorAvailable: Boolean = true,
    val sensorTypeInUse: String = "Gyroscope + Accelerometer 6-Axis",
    val activeParticleCount: Int = 180,
    val activeObject3DCount: Int = 8,
    val activeLightSourcesCount: Int = 2,
    val cameraX: Float = 0.0f,
    val cameraY: Float = 0.0f,
    val cameraTiltAngle: Float = 0.0f,
    val thermalPressure: String = "Nominal",
    val isBatterySaverActive: Boolean = false,
    val isChargingReactionActive: Boolean = false,
    val currentOrientation: String = "Portrait",
    val qualityLevel: String = "High (Adaptive)",
    val sceneSeed: Long = 133742L,
    val currentEvent: String = "Normal Orbit"
)

