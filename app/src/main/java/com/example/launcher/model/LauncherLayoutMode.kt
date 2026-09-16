package com.example.launcher.model

/**
 * The 25 Geometric & 3D Layout Modes for the Android Circular App Launcher.
 */
enum class LauncherLayoutMode(
    val emoji: String,
    val displayName: String,
    val description: String,
    val is3D: Boolean = false
) {
    CIRCULAR_RING(
        emoji = "⭕",
        displayName = "Circular Ring",
        description = "Classic 360° radial dial with smooth inertia physics"
    ),
    SPHERE_3D(
        emoji = "🌐",
        displayName = "3D Sphere",
        description = "Full spherical orbital globe rotatable on X and Y axes",
        is3D = true
    ),
    SPIRAL(
        emoji = "🌀",
        displayName = "Spiral",
        description = "Archimedean outward logarithmic spiral stream"
    ),
    ARC(
        emoji = "🌙",
        displayName = "Arc",
        description = "Single-thumb reachable edge curved ergonomic arc"
    ),
    WHEEL(
        emoji = "🎡",
        displayName = "Wheel",
        description = "Vertical Ferris wheel dial with auto-leveling app pods"
    ),
    ORBIT(
        emoji = "💫",
        displayName = "Orbit",
        description = "Tilted elliptical planetary trajectory with depth perspective",
        is3D = true
    ),
    WAVE(
        emoji = "〰️",
        displayName = "Wave",
        description = "Sinusoidal undulating wave crests flowing horizontally"
    ),
    HEXAGON(
        emoji = "⬡",
        displayName = "Hexagon",
        description = "Futuristic honeycomb cluster with hexagonal grid geometry"
    ),
    FLOATING(
        emoji = "✨",
        displayName = "Floating",
        description = "Zero-gravity anti-drift floating bubbles with natural impulse"
    ),
    CAROUSEL_3D(
        emoji = "🔄",
        displayName = "3D Carousel",
        description = "Cylindrical 3D carousel with realistic depth fog & scale",
        is3D = true
    ),
    CENTER_FOCUS(
        emoji = "🎯",
        displayName = "Center Focus",
        description = "Center aperture focus with surrounding orbital petals"
    ),
    GALAXY(
        emoji = "🌌",
        displayName = "Galaxy",
        description = "3-arm logarithmic galactic nebula with cosmic swirl"
    ),
    DIAMOND_GRID(
        emoji = "🔷",
        displayName = "Diamond Grid",
        description = "Rotated isometric diamond matrix with glowing nodes"
    ),
    PERSPECTIVE_3D(
        emoji = "💠",
        displayName = "3D Perspective",
        description = "Deep infinite tunnel corridor vanishing into the center",
        is3D = true
    ),
    PLANET_ORBIT(
        emoji = "🪐",
        displayName = "Planet Orbit",
        description = "Concentric multi-tier solar orbits around a glowing hub"
    ),
    FLUID_FLOW(
        emoji = "🌊",
        displayName = "Fluid Flow",
        description = "Continuous Lissajous organic fluid streamlines"
    ),
    DNA_CURVE(
        emoji = "🧬",
        displayName = "DNA Curve",
        description = "Intertwined double-helix strands with counter-phase motion",
        is3D = true
    ),
    SUNBURST(
        emoji = "☀️",
        displayName = "Sunburst",
        description = "Radial geometric rays projecting outward from central star"
    ),
    DOUBLE_RING(
        emoji = "🌀",
        displayName = "Double Ring",
        description = "Dual counter-rotating concentric circular tracks"
    ),
    INFINITY_FLOW(
        emoji = "♾️",
        displayName = "Infinity Flow",
        description = "Figure-8 lemniscate continuous loop flow"
    ),
    ATOMIC_ORBIT(
        emoji = "⚛️",
        displayName = "Atomic Orbit",
        description = "Bohr atomic model with 3 inclined orbital electron rings",
        is3D = true
    ),
    RANDOM_DYNAMIC(
        emoji = "🎨",
        displayName = "Random Dynamic",
        description = "Constellation network connected by interactive energy lines"
    ),
    CUBE_3D(
        emoji = "🧊",
        displayName = "3D Cube",
        description = "Rotatable isometric 3D cube with apps pinned to 6 faces",
        is3D = true
    ),
    GALAXY_SPIRAL(
        emoji = "🌠",
        displayName = "Galaxy Spiral",
        description = "Deep gravitational accretion vortex with velocity acceleration"
    ),
    MAGNETIC_CIRCLE(
        emoji = "🔮",
        displayName = "Magnetic Circle",
        description = "Magnetic attractor core with elastic touch snap physics"
    )
}
