package com.example.wallpaper.engine

import android.graphics.Color
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WallpaperStyle

data class RealisticWallpaperPreset(
    val id: String,
    val style: WallpaperStyle,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val particleType: PhysicalParticleType,
    val particleCount: Int,
    val topGradientColor: Int,
    val midGradientColor: Int,
    val bottomGradientColor: Int,
    val primaryAccentColor: Int,
    val secondaryAccentColor: Int,
    val defaultMotionSensitivity: Float = 1.0f,
    val description: String
)

/**
 * Manager for the 12 Premium Realistic Live Wallpaper Presets.
 */
object WallpaperPresetManager {

    val PRESETS = listOf(
        RealisticWallpaperPreset(
            id = "realistic_ocean",
            style = WallpaperStyle.ELECTRIC_OCEAN,
            title = "Realistic Ocean",
            subtitle = "Rolling turquoise waves, sea foam & sunlight caustics",
            emoji = "🌊",
            particleType = PhysicalParticleType.WATER_DROPLET,
            particleCount = 90,
            topGradientColor = Color.rgb(10, 45, 75),
            midGradientColor = Color.rgb(0, 105, 140),
            bottomGradientColor = Color.rgb(0, 40, 70),
            primaryAccentColor = Color.rgb(0, 229, 255),
            secondaryAccentColor = Color.rgb(128, 222, 234),
            description = "Natural ocean swell with organic wave crests, foam trails, and physical water ripple reactions."
        ),
        RealisticWallpaperPreset(
            id = "deep_water",
            style = WallpaperStyle.LIQUID_NEBULA,
            title = "Deep Water",
            subtitle = "Abyssal depth, underwater god-rays & plankton",
            emoji = "🫧",
            particleType = PhysicalParticleType.WATER_DROPLET,
            particleCount = 80,
            topGradientColor = Color.rgb(2, 14, 30),
            midGradientColor = Color.rgb(4, 32, 60),
            bottomGradientColor = Color.rgb(1, 8, 18),
            primaryAccentColor = Color.rgb(0, 180, 216),
            secondaryAccentColor = Color.rgb(72, 202, 228),
            description = "Submerged marine abyss with shimmering volumetric light shafts and gently buoyant drifting particles."
        ),
        RealisticWallpaperPreset(
            id = "aurora",
            style = WallpaperStyle.NEON_AURORA_DEPTH,
            title = "Aurora Borealis",
            subtitle = "Atmospheric polar light curtains & starlight",
            emoji = "🌌",
            particleType = PhysicalParticleType.COSMIC_STAR,
            particleCount = 110,
            topGradientColor = Color.rgb(3, 8, 20),
            midGradientColor = Color.rgb(10, 30, 45),
            bottomGradientColor = Color.rgb(2, 5, 15),
            primaryAccentColor = Color.rgb(0, 230, 118),
            secondaryAccentColor = Color.rgb(124, 77, 255),
            description = "Atmospheric geomagnetic curtains gently shifting with natural turbulence across a crystalline night sky."
        ),
        RealisticWallpaperPreset(
            id = "space",
            style = WallpaperStyle.FUTURISTIC_SPACE,
            title = "Space Cosmos",
            subtitle = "Infinite celestial depth & gravitational lensing",
            emoji = "🪐",
            particleType = PhysicalParticleType.COSMIC_STAR,
            particleCount = 140,
            topGradientColor = Color.rgb(4, 6, 14),
            midGradientColor = Color.rgb(12, 16, 32),
            bottomGradientColor = Color.rgb(2, 3, 8),
            primaryAccentColor = Color.rgb(160, 190, 255),
            secondaryAccentColor = Color.rgb(220, 180, 255),
            description = "Deep dark space with multi-layered starfields and subtle spacetime warping under your fingertips."
        ),
        RealisticWallpaperPreset(
            id = "galaxy_dust",
            style = WallpaperStyle.GALAXY_MOTION,
            title = "Galaxy Dust",
            subtitle = "Swirling cosmic dust lanes & galactic core",
            emoji = "✨",
            particleType = PhysicalParticleType.COSMIC_STAR,
            particleCount = 130,
            topGradientColor = Color.rgb(12, 6, 24),
            midGradientColor = Color.rgb(32, 16, 54),
            bottomGradientColor = Color.rgb(6, 3, 15),
            primaryAccentColor = Color.rgb(224, 64, 251),
            secondaryAccentColor = Color.rgb(0, 229, 255),
            description = "Orbital spiral dust filaments revolving around a radiant galactic center with natural angular momentum."
        ),
        RealisticWallpaperPreset(
            id = "mist_and_fog",
            style = WallpaperStyle.DREAM_AURORA,
            title = "Mist & Fog",
            subtitle = "Atmospheric twilight fog banks drifting smoothly",
            emoji = "🌫️",
            particleType = PhysicalParticleType.MIST_PUFF,
            particleCount = 50,
            topGradientColor = Color.rgb(18, 24, 38),
            midGradientColor = Color.rgb(35, 45, 65),
            bottomGradientColor = Color.rgb(12, 16, 26),
            primaryAccentColor = Color.rgb(176, 196, 222),
            secondaryAccentColor = Color.rgb(220, 230, 242),
            description = "Layered soft atmospheric mist banks that curl and part realistically around your touch strokes."
        ),
        RealisticWallpaperPreset(
            id = "fire_ember",
            style = WallpaperStyle.FIRE_AND_ICE,
            title = "Fire & Ember",
            subtitle = "Glowing hearth firebed with rising buoyant embers",
            emoji = "🔥",
            particleType = PhysicalParticleType.FIRE_EMBER,
            particleCount = 100,
            topGradientColor = Color.rgb(12, 4, 3),
            midGradientColor = Color.rgb(40, 12, 5),
            bottomGradientColor = Color.rgb(80, 20, 5),
            primaryAccentColor = Color.rgb(255, 171, 0),
            secondaryAccentColor = Color.rgb(255, 61, 0),
            description = "Warm incandescent embers rising on turbulent thermal updrafts with realistic cooling and spark deflection."
        ),
        RealisticWallpaperPreset(
            id = "rain",
            style = WallpaperStyle.CYBER_CITY_ENERGY,
            title = "Rain Atmosphere",
            subtitle = "Cinematic rain streaks & surface splash beads",
            emoji = "🌧️",
            particleType = PhysicalParticleType.RAIN_STREAK,
            particleCount = 120,
            topGradientColor = Color.rgb(10, 16, 25),
            midGradientColor = Color.rgb(18, 28, 42),
            bottomGradientColor = Color.rgb(8, 12, 20),
            primaryAccentColor = Color.rgb(180, 220, 255),
            secondaryAccentColor = Color.rgb(100, 180, 240),
            description = "Vertical rainfall streaks with natural aerodynamic drag, glass bead impacts, and expanding ripples."
        ),
        RealisticWallpaperPreset(
            id = "falling_leaves",
            style = WallpaperStyle.COSMIC_PARTICLES,
            title = "Falling Leaves",
            subtitle = "Autumn foliage fluttering with 3D air resistance",
            emoji = "🍂",
            particleType = PhysicalParticleType.FALLING_LEAF,
            particleCount = 65,
            topGradientColor = Color.rgb(28, 20, 16),
            midGradientColor = Color.rgb(55, 38, 28),
            bottomGradientColor = Color.rgb(22, 14, 10),
            primaryAccentColor = Color.rgb(255, 140, 0),
            secondaryAccentColor = Color.rgb(218, 165, 32),
            description = "Graceful autumn leaves tumbling with realistic aerodynamic wobble, responding dynamically to wind and touch."
        ),
        RealisticWallpaperPreset(
            id = "abstract_liquid",
            style = WallpaperStyle.PLASMA_FLOW,
            title = "Abstract Liquid",
            subtitle = "Viscous marble fluid with organic surface tension",
            emoji = "🎨",
            particleType = PhysicalParticleType.LIQUID_BLOB,
            particleCount = 70,
            topGradientColor = Color.rgb(20, 8, 30),
            midGradientColor = Color.rgb(50, 15, 65),
            bottomGradientColor = Color.rgb(15, 5, 25),
            primaryAccentColor = Color.rgb(255, 64, 129),
            secondaryAccentColor = Color.rgb(101, 31, 255),
            description = "Organic fluid medium with smooth viscous currents, laminar flow displacement, and harmonious blending."
        ),
        RealisticWallpaperPreset(
            id = "neon_fluid",
            style = WallpaperStyle.DIGITAL_MATRIX,
            title = "Neon Fluid",
            subtitle = "Bioluminescent dark fluid with glowing streamlines",
            emoji = "⚡",
            particleType = PhysicalParticleType.CINEMATIC_ORB,
            particleCount = 85,
            topGradientColor = Color.rgb(3, 18, 15),
            midGradientColor = Color.rgb(6, 42, 35),
            bottomGradientColor = Color.rgb(2, 12, 10),
            primaryAccentColor = Color.rgb(0, 230, 118),
            secondaryAccentColor = Color.rgb(0, 229, 255),
            description = "Deep dark luminous fluid matrix with pulsing electromagnetic energy streams and soft volumetric illumination."
        ),
        RealisticWallpaperPreset(
            id = "cinematic_particles",
            style = WallpaperStyle.CRYSTAL_ENERGY,
            title = "Cinematic Particles",
            subtitle = "Floating bokeh orbs & dust motes with soft depth",
            emoji = "🔮",
            particleType = PhysicalParticleType.CINEMATIC_ORB,
            particleCount = 95,
            topGradientColor = Color.rgb(12, 14, 25),
            midGradientColor = Color.rgb(28, 32, 55),
            bottomGradientColor = Color.rgb(8, 10, 18),
            primaryAccentColor = Color.rgb(255, 215, 0),
            secondaryAccentColor = Color.rgb(0, 229, 255),
            description = "Floating bokeh orbs with depth-of-field blur, gentle natural Brownian motion, and magnetic touch reaction."
        )
    )

    fun getPresetById(id: String): RealisticWallpaperPreset {
        return PRESETS.firstOrNull { it.id == id } ?: PRESETS[0]
    }

    fun getPresetForStyle(style: WallpaperStyle): RealisticWallpaperPreset {
        return PRESETS.firstOrNull { it.style == style } ?: PRESETS[0]
    }

    fun applyPresetToConfig(preset: RealisticWallpaperPreset, currentConfig: WallpaperConfig): WallpaperConfig {
        return currentConfig.copy(
            style = preset.style,
            primaryColorHex = (0xFF000000L or (preset.primaryAccentColor.toLong() and 0xFFFFFFL)),
            secondaryColorHex = (0xFF000000L or (preset.secondaryAccentColor.toLong() and 0xFFFFFFL)),
            isVideoWallpaperEnabled = false
        )
    }
}
