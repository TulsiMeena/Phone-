package com.example.wallpaper.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.example.wallpaper.model.AudioColorSyncMode
import com.example.wallpaper.model.AudioVisualizerMode
import com.example.wallpaper.model.AudioVisualizerSensitivity
import com.example.wallpaper.model.CinematicEventFrequency
import com.example.wallpaper.model.CinematicEventType
import com.example.wallpaper.model.CinematicMotionPreset
import com.example.wallpaper.model.FullChargeCelebration
import com.example.wallpaper.model.GradientType
import com.example.wallpaper.model.LayerType
import com.example.wallpaper.model.ParallaxProfile
import com.example.wallpaper.model.PhotoParallaxPreset
import com.example.wallpaper.model.Procedural3DObjectType
import com.example.wallpaper.model.TimeMoodProfile
import com.example.wallpaper.model.WallpaperAnimationSpeed
import com.example.wallpaper.model.WallpaperChargingReaction
import com.example.wallpaper.model.WallpaperColorMode
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WallpaperDepthOfField
import com.example.wallpaper.model.WallpaperStyle
import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WeatherFxMode
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class ParticleClass(
    val baseRadiusRange: ClosedFloatingPointRange<Float>,
    val depthRange: ClosedFloatingPointRange<Float>,
    val alphaRange: ClosedFloatingPointRange<Float>
) {
    TINY(1.2f..2.5f, 0.15f..0.35f, 0.25f..0.60f),
    SMALL(2.5f..4.5f, 0.35f..0.65f, 0.40f..0.75f),
    MEDIUM(4.5f..7.0f, 0.65f..0.95f, 0.55f..0.90f),
    LARGE(7.0f..12.0f, 0.95f..1.35f, 0.70f..0.95f),
    GLOW(8.0f..16.0f, 0.50f..1.10f, 0.60f..1.00f)
}

class AdvancedWallpaperParticle {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var baseRadius: Float = 3f
    var depth: Float = 0.5f // 0.1 (deep background) to 1.3 (foreground)
    var alpha: Float = 0.8f
    var pulsePhase: Float = 0f
    var pulseSpeed: Float = 1f
    var colorHex: Long = 0xFF00E5FF
    var particleClass: ParticleClass = ParticleClass.SMALL
    var layerIndex: Int = 2
}

class DynamicLightSource {
    var x: Float = 0f
    var y: Float = 0f
    var z: Float = 200f
    var radius: Float = 280f
    var phase: Float = 0f
    var speed: Float = 0.6f
    var intensity: Float = 0.8f
    var colorHex: Long = 0xFF00E5FF
}

class CurvedEnergyStream {
    val path = Path()
    var seed: Float = 0f
    var speed: Float = 1f
    var width: Float = 3.5f
    var colorHex: Long = 0xFF00E5FF
    var phase: Float = 0f
    var pulsePosition: Float = 0f
}

// 3D Procedural Floating Object with real perspective projection
class Procedural3DObject {
    var x: Float = 0f
    var y: Float = 0f
    var z: Float = 400f // 150 (near) to 900 (deep)
    var vx: Float = 0f
    var vy: Float = 0f
    var rotX: Float = 0f
    var rotY: Float = 0f
    var rotZ: Float = 0f
    var rotSpeedX: Float = 0.5f
    var rotSpeedY: Float = 0.7f
    var rotSpeedZ: Float = 0.3f
    var size: Float = 45f
    var baseAlpha: Float = 0.85f
    var colorHex: Long = 0xFF00E5FF
    var objectType: Procedural3DObjectType = Procedural3DObjectType.CRYSTALS
    var seed: Float = 0f
}

// Meteor Streak Event
class MeteorStreak {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var length: Float = 140f
    var brightness: Float = 1.0f
    var life: Float = 0f
    var maxLife: Float = 1.5f
    var isActive: Boolean = false
    var colorHex: Long = 0xFF00E5FF
}

class WallpaperRenderer {

    private var width: Int = 1080
    private var height: Int = 2400

    private var isInitialized = false
    private var totalTimeSec = 0f
    private var currentSeed: Long = 133742L

    // Bounded Particle Pool (Up to 200 particles)
    private val maxParticles = 200
    private val particles = Array(maxParticles) { AdvancedWallpaperParticle() }

    // Dynamic Moving Light Sources
    private val maxLightSources = 4
    private val lightSources = Array(maxLightSources) { DynamicLightSource() }

    // Curved Energy Streams
    private val maxEnergyStreams = 6
    private val energyStreams = Array(maxEnergyStreams) { CurvedEnergyStream() }

    // 3D Procedural Floating Objects Pool (Up to 16 objects)
    private val max3DObjects = 16
    private val procedural3DObjects = Array(max3DObjects) { Procedural3DObject() }

    // Meteor Streaks Pool
    private val maxMeteors = 6
    private val meteors = Array(maxMeteors) { MeteorStreak() }

    // Cinematic Event Controller State
    private var timeUntilNextCinematicEvent = 15f
    private var activeCinematicEventType = CinematicEventType.NONE
    private var cinematicEventProgress = 0f // 0.0 to 1.0
    private var cinematicEventDuration = 4f

    // Reusable Paints (Pre-allocated for Zero-GC 60/90/120 FPS performance)
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wavePaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val wavePaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val wavePaint3 = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val waveStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val lightRayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val energyStreamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val energyPulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val touchShockwavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
    }
    private val touchLightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val touchTrailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val celebrationPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    // 3D Object Paints
    private val object3DFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val object3DStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.0f
        strokeJoin = Paint.Join.ROUND
    }
    private val object3DGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val meteorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        strokeCap = Paint.Cap.ROUND
    }
    private val gridLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.2f
    }

    // Audio Visualizer Paints & State
    private val audioBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val audioGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val audioWavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.0f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val audioWavePath = Path()
    private var audioPulsePhase = 0f

    // Reusable Geometry Buffers
    private val wavePath1 = Path()
    private val wavePath2 = Path()
    private val wavePath3 = Path()
    private val object3DPath = Path()
    private val reusableRect = RectF()
    private val matrix = Matrix()

    // Real FPS Tracking
    private var frameCount = 0
    private var lastFpsTimestamp = System.currentTimeMillis()
    var currentFps: Int = 60
        private set

    // Charging & Celebration animation phases
    private var chargingTransitionPhase = 0f
    private var celebrationPhase = 0f

    // 🌦️ Weather FX System State
    class RainDrop {
        var x: Float = 0f
        var y: Float = 0f
        var vy: Float = 800f
        var length: Float = 22f
        var alpha: Float = 0.7f
        var splashRadius: Float = 0f
        var splashAlpha: Float = 0f
    }

    class SnowflakeParticle {
        var x: Float = 0f
        var y: Float = 0f
        var vy: Float = 80f
        var size: Float = 5f
        var driftPhase: Float = 0f
        var spinAngle: Float = 0f
        var spinSpeed: Float = 1f
    }

    private val maxRainDrops = 60
    private val rainDrops = Array(maxRainDrops) { RainDrop() }

    private val maxSnowflakes = 70
    private val snowflakes = Array(maxSnowflakes) { SnowflakeParticle() }

    private var lightningActive = false
    private var lightningFlashAlpha = 0f
    private var lightningTimerSec = 3.0f
    private val lightningPath = Path()

    // 🖼️ 3D Photo Parallax Silhouette Path & Paints
    private val photoSubjectPath = Path()
    private val photoSilhouettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val photoContourPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val photoGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
        strokeCap = Paint.Cap.ROUND
    }

    // 👆 Gesture Shockwave State
    private var gestureShockwaveActive = false
    private var gestureShockwaveRadius = 0f
    private var gestureShockwaveMaxRadius = 600f
    private var gestureShockwaveAlpha = 0f
    private var gestureShockwaveX = 0f
    private var gestureShockwaveY = 0f
    private val gestureShockwavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    // Weather Paints
    private val rainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 2.0f
        color = Color.argb(160, 180, 230, 255)
    }
    private val splashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        color = Color.argb(140, 180, 235, 255)
    }
    private val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(220, 240, 248, 255)
    }
    private val lightningPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = Color.argb(240, 220, 245, 255)
    }
    private val lightningGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 12f
        strokeCap = Paint.Cap.ROUND
        color = Color.argb(100, 0, 229, 255)
    }
    private val weatherAmbientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    fun setDimensions(w: Int, h: Int, seed: Long = currentSeed) {
        if (w <= 0 || h <= 0) return
        this.width = w
        this.height = h
        this.currentSeed = seed
        initProceduralWorld(seed)
        isInitialized = true
    }

    fun reseed(seed: Long) {
        this.currentSeed = seed
        initProceduralWorld(seed)
    }

    private fun initProceduralWorld(seed: Long) {
        val rand = Random(seed)
        val w = max(100, width).toFloat()
        val h = max(100, height).toFloat()

        // 1. Initialize Particles across 5 depth planes
        for (i in 0 until maxParticles) {
            val p = particles[i]
            p.x = rand.nextFloat() * w
            p.y = rand.nextFloat() * h

            val pClass = when (i % 10) {
                0, 1, 2, 3 -> ParticleClass.TINY
                4, 5, 6 -> ParticleClass.SMALL
                7, 8 -> ParticleClass.MEDIUM
                else -> if (i % 2 == 0) ParticleClass.LARGE else ParticleClass.GLOW
            }

            p.particleClass = pClass
            p.depth = pClass.depthRange.start + rand.nextFloat() * (pClass.depthRange.endInclusive - pClass.depthRange.start)
            p.baseRadius = pClass.baseRadiusRange.start + rand.nextFloat() * (pClass.baseRadiusRange.endInclusive - pClass.baseRadiusRange.start)
            p.vx = (rand.nextFloat() - 0.5f) * 18f * p.depth
            p.vy = -(12f + rand.nextFloat() * 38f) * p.depth
            p.alpha = pClass.alphaRange.start + rand.nextFloat() * (pClass.alphaRange.endInclusive - pClass.alphaRange.start)
            p.pulsePhase = rand.nextFloat() * (PI.toFloat() * 2f)
            p.pulseSpeed = 0.8f + rand.nextFloat() * 2.2f

            p.layerIndex = when {
                p.depth < 0.35f -> 1 // Far
                p.depth < 0.75f -> 2 // Mid
                p.depth < 1.05f -> 3 // Near
                else -> 4            // Foreground
            }
        }

        // 2. Initialize Traveling Light Sources
        for (i in lightSources.indices) {
            val ls = lightSources[i]
            ls.x = w * (0.2f + 0.6f * rand.nextFloat())
            ls.y = h * (0.2f + 0.6f * rand.nextFloat())
            ls.z = 150f + rand.nextFloat() * 250f
            ls.radius = 240f + rand.nextFloat() * 200f
            ls.phase = rand.nextFloat() * (PI.toFloat() * 2f)
            ls.speed = 0.35f + rand.nextFloat() * 0.45f
            ls.intensity = 0.7f + rand.nextFloat() * 0.35f
        }

        // 3. Initialize Curved Energy Streams
        for (i in energyStreams.indices) {
            val stream = energyStreams[i]
            stream.seed = rand.nextFloat() * 100f
            stream.speed = 0.7f + rand.nextFloat() * 0.8f
            stream.width = 2.5f + rand.nextFloat() * 3.5f
            stream.phase = rand.nextFloat() * (PI.toFloat() * 2f)
            stream.pulsePosition = rand.nextFloat()
        }

        // 4. Initialize 3D Procedural Objects
        for (i in procedural3DObjects.indices) {
            val obj = procedural3DObjects[i]
            obj.x = (rand.nextFloat() - 0.5f) * w * 1.1f
            obj.y = (rand.nextFloat() - 0.5f) * h * 1.1f
            obj.z = 200f + rand.nextFloat() * 600f
            obj.vx = (rand.nextFloat() - 0.5f) * 12f
            obj.vy = (rand.nextFloat() - 0.5f) * 10f
            obj.rotX = rand.nextFloat() * (PI.toFloat() * 2f)
            obj.rotY = rand.nextFloat() * (PI.toFloat() * 2f)
            obj.rotZ = rand.nextFloat() * (PI.toFloat() * 2f)
            obj.rotSpeedX = (rand.nextFloat() - 0.5f) * 1.2f
            obj.rotSpeedY = (rand.nextFloat() - 0.5f) * 1.5f
            obj.rotSpeedZ = (rand.nextFloat() - 0.5f) * 0.8f
            obj.size = 28f + rand.nextFloat() * 34f
            obj.baseAlpha = 0.65f + rand.nextFloat() * 0.30f
            obj.seed = rand.nextFloat() * 50f
        }

        // 5. Initialize Meteors
        for (m in meteors) {
            m.isActive = false
        }

        // 6. Initialize Weather Droplets & Snowflakes
        for (i in rainDrops.indices) {
            val drop = rainDrops[i]
            drop.x = rand.nextFloat() * width
            drop.y = rand.nextFloat() * height
            drop.vy = 850f + rand.nextFloat() * 550f
            drop.length = 20f + rand.nextFloat() * 24f
            drop.alpha = 0.45f + rand.nextFloat() * 0.45f
            drop.splashRadius = 0f
            drop.splashAlpha = 0f
        }
        for (i in snowflakes.indices) {
            val flake = snowflakes[i]
            flake.x = rand.nextFloat() * width
            flake.y = rand.nextFloat() * height
            flake.vy = 55f + rand.nextFloat() * 75f
            flake.size = 3.5f + rand.nextFloat() * 4.5f
            flake.driftPhase = rand.nextFloat() * (PI.toFloat() * 2f)
            flake.spinAngle = rand.nextFloat() * 360f
            flake.spinSpeed = (rand.nextFloat() - 0.5f) * 60f
        }
    }

    fun triggerCinematicEvent(eventType: CinematicEventType = CinematicEventType.METEOR_STREAK) {
        activeCinematicEventType = eventType
        cinematicEventProgress = 0f
        cinematicEventDuration = when (eventType) {
            CinematicEventType.METEOR_STREAK -> 2.5f
            CinematicEventType.ENERGY_STORM -> 6.0f
            CinematicEventType.AURORA_WAVE -> 4.5f
            CinematicEventType.LIGHT_BURST -> 3.0f
            else -> 3.0f
        }

        if (eventType == CinematicEventType.METEOR_STREAK) {
            spawnMeteor()
        }
    }

    private fun spawnMeteor() {
        val freeMeteor = meteors.firstOrNull { !it.isActive } ?: meteors[0]
        val rand = Random(System.nanoTime())
        val w = width.toFloat()
        val h = height.toFloat()

        freeMeteor.x = rand.nextFloat() * w * 0.8f + w * 0.1f
        freeMeteor.y = -50f
        val angle = (rand.nextFloat() * 0.4f + 0.3f) * PI.toFloat()
        val speed = 800f + rand.nextFloat() * 600f
        freeMeteor.vx = cos(angle) * speed
        freeMeteor.vy = sin(angle) * speed
        freeMeteor.length = 180f + rand.nextFloat() * 120f
        freeMeteor.brightness = 0.9f + rand.nextFloat() * 0.1f
        freeMeteor.life = 0f
        freeMeteor.maxLife = 1.6f
        freeMeteor.isActive = true
    }

    fun render(
        canvas: Canvas,
        config: WallpaperConfig,
        cameraState: CinematicCameraState,
        activeTouches: List<ActiveTouchPoint>,
        activeTrails: List<TouchTrailSegment>,
        deltaTimeSec: Float,
        isCharging: Boolean,
        batteryLevel: Int,
        adaptiveProfile: AdaptiveQualityProfile = AdaptiveQualityProfile.HIGH,
        isFullChargeTargetReached: Boolean = false
    ) {
        if (!isInitialized || (!config.isSeedLocked && config.sceneSeed != currentSeed)) {
            setDimensions(canvas.width, canvas.height, config.sceneSeed)
        }

        val dt = deltaTimeSec.coerceIn(0.001f, 0.05f)
        val speedMultiplier = if (config.isReducedMotion) 0.35f else (config.animationSpeed.multiplier * config.cinematicPreset.speedMultiplier)
        totalTimeSec += dt * speedMultiplier

        // Measure FPS
        frameCount++
        val now = System.currentTimeMillis()
        if (now - lastFpsTimestamp >= 1000L) {
            currentFps = (frameCount * 1000L / (now - lastFpsTimestamp)).toInt()
            frameCount = 0
            lastFpsTimestamp = now
        }

        // Handle Charging Atmosphere Transition
        val targetChargingPhase = if (isCharging) 1.0f else 0.0f
        chargingTransitionPhase += (targetChargingPhase - chargingTransitionPhase) * (dt * 2.5f)

        // Handle Celebration Transition
        val targetCelebrationPhase = if (isFullChargeTargetReached) 1.0f else 0.0f
        celebrationPhase += (targetCelebrationPhase - celebrationPhase) * (dt * 1.5f)

        // Update Automatic Cinematic Events
        updateCinematicEvents(dt, config)

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 10f || h <= 10f) return

        // Resolve active palette colors (with Time Mood & Battery State blending)
        val colors = resolveColors(config, chargingTransitionPhase, batteryLevel)

        // Calculate Camera Parallax Offsets
        val parallaxScale = when {
            config.isReducedMotion -> 0.15f
            config.isMotionLocked -> 0f
            else -> config.parallaxProfile.factor * config.parallaxStrength.factor
        }
        val camX = cameraState.posX * w * 0.15f * parallaxScale
        val camY = cameraState.posY * h * 0.15f * parallaxScale
        val camZ = cameraState.depthShift

        // Render Layers according to config.layers order
        val sortedLayers = config.layers.sortedBy { it.type.defaultOrder }

        for (layer in sortedLayers) {
            if (!layer.isEnabled) continue
            val layerOpacity = layer.opacity.coerceIn(0f, 1f)
            val layerSpeed = layer.speedFactor
            val layerDepth = layer.depthFactor
            val layerGlow = layer.glowFactor * config.glowIntensity

            when (layer.type) {
                LayerType.BACKGROUND_ATMOSPHERE -> {
                    drawBackgroundAtmosphere(canvas, config, colors, w, h, layerOpacity)
                }
                LayerType.NEBULA_FLUID -> {
                    drawFluidNebulaWaves(canvas, config, colors, camX * 0.3f * layerDepth, camY * 0.3f * layerDepth, w, h, layerOpacity, layerGlow, dt * layerSpeed)
                }
                LayerType.GRID_STARFIELD -> {
                    drawCelestialGridAndStarfield(canvas, config, colors, camX * 0.2f * layerDepth, camY * 0.2f * layerDepth, w, h, layerOpacity, dt * layerSpeed)
                }
                LayerType.OBJECTS_3D -> {
                    if (config.procedural3DObject != Procedural3DObjectType.NONE && adaptiveProfile.layersEnabled >= 3) {
                        draw3DProceduralObjects(canvas, config, colors, camX * layerDepth, camY * layerDepth, camZ, w, h, layerOpacity, layerGlow, dt * layerSpeed)
                    }
                }
                LayerType.ENERGY_CONDUITS -> {
                    if (adaptiveProfile.layersEnabled >= 4) {
                        drawCurvedEnergyConduits(canvas, config, colors, camX * 0.6f * layerDepth, camY * 0.6f * layerDepth, w, h, layerOpacity, layerGlow, dt * layerSpeed)
                    }
                }
                LayerType.LIGHT_SOURCES -> {
                    if (adaptiveProfile.volumetricRaysEnabled) {
                        drawTravelingLightSources(canvas, config, colors, camX * 0.5f * layerDepth, camY * 0.5f * layerDepth, w, h, layerOpacity, layerGlow, dt * layerSpeed)
                    }
                }
                LayerType.PARTICLES_FIELD -> {
                    drawParticleEngine(canvas, config, colors, activeTouches, camX * layerDepth, camY * layerDepth, w, h, layerOpacity, layerGlow, dt * layerSpeed, adaptiveProfile)
                }
                LayerType.FOREGROUND_FX -> {
                    drawForegroundFX(canvas, config, colors, activeTouches, activeTrails, camX, camY, w, h, layerOpacity, dt)
                }
            }
        }

        // 🖼️ 3D Parallax Photo Creator Layer
        if (config.isPhotoParallaxEnabled) {
            drawPhotoParallaxLayer(canvas, config, camX, camY, w, h, dt)
        }

        // 🌦️ Dynamic Weather FX Layer
        if (config.isWeatherEnabled && config.weatherMode != WeatherFxMode.OFF) {
            drawWeatherLayer(canvas, config, colors, camX, camY, w, h, dt)
        }

        // Audio Visualizer Layer
        if (config.audioVisualizerMode != AudioVisualizerMode.OFF) {
            drawAudioVisualizer(canvas, config, colors, w, h, dt)
        }

        // 👆 Gesture Shockwave Effect
        if (gestureShockwaveActive) {
            drawGestureShockwave(canvas, dt)
        }

        // Full-Charge Celebration Overlay
        if (celebrationPhase > 0.01f) {
            drawCelebrationBurst(canvas, config, w, h, celebrationPhase)
        }

        // Soft Cinematic Vignette
        drawVignette(canvas, w, h)
    }

    private fun drawAudioVisualizer(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        w: Float,
        h: Float,
        dt: Float
    ) {
        audioPulsePhase += dt * 3.5f * config.audioSensitivity.multiplier
        val intensity = config.simulatedAudioIntensity * config.audioSensitivity.multiplier

        when (config.audioVisualizerMode) {
            AudioVisualizerMode.NEON_SPECTRUM_BARS -> {
                drawNeonSpectrumBars(canvas, config, colors, w, h, intensity)
            }
            AudioVisualizerMode.RADIAL_PULSE_RINGS -> {
                drawRadialPulseRings(canvas, config, colors, w, h, intensity)
            }
            AudioVisualizerMode.BASS_SHOCKWAVE -> {
                drawBassShockwaves(canvas, config, colors, w, h, intensity)
            }
            AudioVisualizerMode.FLOATING_BEAT_PARTICLES -> {
                drawBeatParticles(canvas, config, colors, w, h, intensity)
            }
            AudioVisualizerMode.CYBER_WAVEFORM -> {
                drawCyberWaveform(canvas, config, colors, w, h, intensity)
            }
            AudioVisualizerMode.OFF -> {}
        }
    }

    private fun drawNeonSpectrumBars(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        w: Float,
        h: Float,
        intensity: Float
    ) {
        val barCount = config.audioBarCount.coerceIn(12, 48)
        val barSpacing = 4f
        val totalSpacing = barSpacing * (barCount + 1)
        val barWidth = (w - totalSpacing) / barCount
        val baseY = h * 0.88f
        val maxBarHeight = h * 0.22f * intensity

        for (i in 0 until barCount) {
            val norm = i.toFloat() / barCount
            // Frequency simulation curve (bass on left/center, treble on right)
            val freqWeight = if (norm < 0.3f) 1.2f else if (norm < 0.7f) 0.9f else 0.6f
            val wavePhase = audioPulsePhase + i * 0.35f
            val rawHeight = (kotlin.math.sin(wavePhase) * 0.5f + 0.5f) * (kotlin.math.cos(wavePhase * 0.7f) * 0.4f + 0.6f)
            val barHeight = (rawHeight * maxBarHeight * freqWeight).coerceIn(8f, maxBarHeight)

            val left = barSpacing + i * (barWidth + barSpacing)
            val top = baseY - barHeight
            val right = left + barWidth
            val bottom = baseY

            val barColor = when (config.audioColorSyncMode) {
                AudioColorSyncMode.PALETTE_MATCH -> if (i % 2 == 0) colors.first else colors.second
                AudioColorSyncMode.CHROMATIC_BEAT -> {
                    when {
                        norm < 0.33f -> 0xFF00E5FF.toInt() // Deep Bass Cyan
                        norm < 0.66f -> 0xFF7C4DFF.toInt() // Mids Violet
                        else -> 0xFFFFD700.toInt()        // Highs Amber Gold
                    }
                }
                AudioColorSyncMode.ELECTRIC_NEON -> 0xFF00FFCC.toInt()
            }

            // Draw Glow
            audioGlowPaint.color = barColor
            audioGlowPaint.alpha = (80 * intensity).toInt().coerceIn(20, 140)
            canvas.drawRoundRect(left - 2f, top - 2f, right + 2f, bottom + 2f, 4f, 4f, audioGlowPaint)

            // Draw Core Bar
            audioBarPaint.color = barColor
            audioBarPaint.alpha = (230 * intensity).toInt().coerceIn(100, 255)
            canvas.drawRoundRect(left, top, right, bottom, 3f, 3f, audioBarPaint)

            // Peak Dot
            val peakY = top - 6f
            audioBarPaint.alpha = 255
            canvas.drawCircle(left + barWidth / 2f, peakY, 2f, audioBarPaint)
        }
    }

    private fun drawRadialPulseRings(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        w: Float,
        h: Float,
        intensity: Float
    ) {
        val cx = w / 2f
        val cy = h / 2f
        val maxRadius = w * 0.45f

        audioWavePaint.style = Paint.Style.STROKE
        for (ring in 0..3) {
            val ringPhase = (audioPulsePhase * 0.8f + ring * 0.7f) % 2.5f
            val ringProgress = (ringPhase / 2.5f).coerceIn(0f, 1f)
            val radius = 40f + ringProgress * maxRadius
            val ringAlpha = ((1f - ringProgress) * 200 * intensity).toInt().coerceIn(0, 255)

            audioWavePaint.strokeWidth = (5f * (1f - ringProgress) + 1.5f)
            audioWavePaint.color = if (ring % 2 == 0) colors.first else colors.second
            audioWavePaint.alpha = ringAlpha

            canvas.drawCircle(cx, cy, radius, audioWavePaint)
        }
    }

    private fun drawBassShockwaves(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        w: Float,
        h: Float,
        intensity: Float
    ) {
        val cx = w / 2f
        val cy = h * 0.7f
        val bassHit = kotlin.math.sin(audioPulsePhase * 1.5f).coerceAtLeast(0f) * intensity

        if (bassHit > 0.3f) {
            val shockRadius = w * 0.35f * bassHit
            audioGlowPaint.color = colors.first
            audioGlowPaint.alpha = (120 * (1f - bassHit)).toInt().coerceIn(0, 160)
            canvas.drawCircle(cx, cy, shockRadius, audioGlowPaint)

            audioWavePaint.color = 0xFFFFD700.toInt()
            audioWavePaint.strokeWidth = 4f
            audioWavePaint.alpha = (220 * (1f - bassHit)).toInt().coerceIn(0, 255)
            canvas.drawCircle(cx, cy, shockRadius * 0.95f, audioWavePaint)
        }
    }

    private fun drawBeatParticles(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        w: Float,
        h: Float,
        intensity: Float
    ) {
        val cx = w / 2f
        val cy = h * 0.85f
        val particleCount = 20

        for (i in 0 until particleCount) {
            val angle = (i.toFloat() / particleCount) * 2f * Math.PI.toFloat() + audioPulsePhase * 0.2f
            val speed = 30f + (i % 5) * 15f
            val radius = 20f + ((audioPulsePhase * speed) % (w * 0.35f))
            val px = cx + kotlin.math.cos(angle) * radius
            val py = cy + kotlin.math.sin(angle) * radius * 0.6f

            val life = (1f - (radius / (w * 0.35f))).coerceIn(0f, 1f)
            audioBarPaint.color = if (i % 2 == 0) colors.second else colors.third
            audioBarPaint.alpha = (life * 255 * intensity).toInt().coerceIn(0, 255)
            canvas.drawCircle(px, py, 3.5f * life + 1f, audioBarPaint)
        }
    }

    private fun drawCyberWaveform(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        w: Float,
        h: Float,
        intensity: Float
    ) {
        audioWavePath.reset()
        val centerY = h * 0.82f
        val step = 10f
        var x = 0f

        audioWavePath.moveTo(0f, centerY)
        while (x <= w) {
            val wave1 = kotlin.math.sin(x * 0.02f + audioPulsePhase * 2f) * 35f * intensity
            val wave2 = kotlin.math.sin(x * 0.05f - audioPulsePhase * 1.5f) * 15f * intensity
            val y = centerY + wave1 + wave2
            audioWavePath.lineTo(x, y)
            x += step
        }

        // Glow Layer
        audioWavePaint.color = colors.first
        audioWavePaint.strokeWidth = 8f
        audioWavePaint.alpha = (90 * intensity).toInt().coerceIn(0, 180)
        canvas.drawPath(audioWavePath, audioWavePaint)

        // Core Sharp Wave
        audioWavePaint.color = 0xFFFFFFFF.toInt()
        audioWavePaint.strokeWidth = 2.5f
        audioWavePaint.alpha = (240 * intensity).toInt().coerceIn(100, 255)
        canvas.drawPath(audioWavePath, audioWavePaint)
    }

    private fun updateCinematicEvents(dt: Float, config: WallpaperConfig) {
        if (config.cinematicEventFrequency == CinematicEventFrequency.OFF) return

        if (activeCinematicEventType != CinematicEventType.NONE) {
            cinematicEventProgress += dt / cinematicEventDuration
            if (cinematicEventProgress >= 1.0f) {
                activeCinematicEventType = CinematicEventType.NONE
                cinematicEventProgress = 0f
                val rand = Random(System.currentTimeMillis())
                timeUntilNextCinematicEvent = config.cinematicEventFrequency.minIntervalSec + rand.nextFloat() * (config.cinematicEventFrequency.maxIntervalSec - config.cinematicEventFrequency.minIntervalSec)
            }
        } else {
            timeUntilNextCinematicEvent -= dt
            if (timeUntilNextCinematicEvent <= 0f) {
                val rand = Random(System.currentTimeMillis())
                val event = if (config.energyStormEnabled && rand.nextFloat() < 0.35f) {
                    CinematicEventType.ENERGY_STORM
                } else if (config.meteorStreaksEnabled && rand.nextFloat() < 0.7f) {
                    CinematicEventType.METEOR_STREAK
                } else {
                    CinematicEventType.AURORA_WAVE
                }
                triggerCinematicEvent(event)
            }
        }

        // Update active meteors
        for (m in meteors) {
            if (m.isActive) {
                m.life += dt
                m.x += m.vx * dt
                m.y += m.vy * dt
                if (m.life >= m.maxLife || m.y > height + 200 || m.x > width + 200 || m.x < -200) {
                    m.isActive = false
                }
            }
        }
    }

    // ----------------------------------------------------
    // LAYER 1: BACKGROUND ATMOSPHERE
    // ----------------------------------------------------
    private fun drawBackgroundAtmosphere(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        w: Float,
        h: Float,
        opacity: Float
    ) {
        val topColor = blendColors(0xFF030712.toInt(), colors.second, 0.25f)
        val midColor = blendColors(0xFF060B18.toInt(), colors.first, 0.35f)
        val botColor = blendColors(0xFF02040A.toInt(), colors.third, 0.20f)

        when (config.gradientType) {
            GradientType.LINEAR -> {
                bgPaint.shader = LinearGradient(0f, 0f, 0f, h, intArrayOf(topColor, midColor, botColor), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
            }
            GradientType.RADIAL -> {
                bgPaint.shader = RadialGradient(w * 0.5f, h * 0.45f, max(w, h) * 0.7f, intArrayOf(midColor, topColor, botColor), floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP)
            }
            else -> {
                bgPaint.shader = LinearGradient(0f, 0f, w * 0.3f, h, intArrayOf(topColor, midColor, botColor), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
            }
        }

        bgPaint.alpha = (opacity * 255).toInt().coerceIn(0, 255)
        canvas.drawRect(0f, 0f, w, h, bgPaint)
    }

    // ----------------------------------------------------
    // LAYER 2: FLUID NEBULA & AURORA WAVES
    // ----------------------------------------------------
    private fun drawFluidNebulaWaves(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        opacity: Float,
        glowIntensity: Float,
        dt: Float
    ) {
        val time = totalTimeSec
        val waveAmplitude = (h * 0.08f * config.waveIntensity).coerceAtLeast(30f)
        val stormBoost = if (activeCinematicEventType == CinematicEventType.ENERGY_STORM) {
            sin(cinematicEventProgress * PI.toFloat()) * 0.6f
        } else 0f

        // Wave 1: Primary Chromatic Aurora Curtain
        wavePath1.reset()
        wavePath1.moveTo(-50f, h + 50f)
        val yBase1 = h * 0.60f + camY
        wavePath1.lineTo(-50f, yBase1)

        val steps = 14
        val stepX = (w + 100f) / steps
        for (i in 0..steps) {
            val curX = -50f + i * stepX
            val nx = curX / w
            val harmonic1 = sin(nx * 3.2f + time * 0.8f) * waveAmplitude * (1f + stormBoost)
            val harmonic2 = cos(nx * 5.4f - time * 0.5f) * (waveAmplitude * 0.5f)
            val curY = yBase1 + harmonic1 + harmonic2
            wavePath1.lineTo(curX, curY)
        }
        wavePath1.lineTo(w + 50f, h + 50f)
        wavePath1.close()

        val c1Alpha = ((0.32f + stormBoost * 0.2f) * opacity * 255).toInt().coerceIn(0, 255)
        val c1 = Color.argb(c1Alpha, Color.red(colors.first), Color.green(colors.first), Color.blue(colors.first))
        val c1Trans = Color.argb(0, Color.red(colors.first), Color.green(colors.first), Color.blue(colors.first))
        wavePaint1.shader = LinearGradient(0f, yBase1 - waveAmplitude * 1.5f, 0f, h, c1, c1Trans, Shader.TileMode.CLAMP)
        canvas.drawPath(wavePath1, wavePaint1)

        // Wave 2: Secondary Harmonic Liquid Crest
        wavePath2.reset()
        wavePath2.moveTo(-50f, h + 50f)
        val yBase2 = h * 0.42f + camY * 0.8f
        wavePath2.lineTo(-50f, yBase2)

        for (i in 0..steps) {
            val curX = -50f + i * stepX
            val nx = curX / w
            val harmonic1 = cos(nx * 4.1f + time * 1.1f) * (waveAmplitude * 0.8f)
            val harmonic2 = sin(nx * 2.7f - time * 0.7f) * (waveAmplitude * 0.6f)
            val curY = yBase2 + harmonic1 + harmonic2
            wavePath2.lineTo(curX, curY)
        }
        wavePath2.lineTo(w + 50f, h + 50f)
        wavePath2.close()

        val c2Alpha = ((0.28f + stormBoost * 0.2f) * opacity * 255).toInt().coerceIn(0, 255)
        val c2 = Color.argb(c2Alpha, Color.red(colors.second), Color.green(colors.second), Color.blue(colors.second))
        val c2Trans = Color.argb(0, Color.red(colors.second), Color.green(colors.second), Color.blue(colors.second))
        wavePaint2.shader = LinearGradient(0f, yBase2 - waveAmplitude, 0f, h, c2, c2Trans, Shader.TileMode.CLAMP)
        canvas.drawPath(wavePath2, wavePaint2)

        // Glowing Crest Border Line
        waveStrokePaint.color = Color.argb((180 * glowIntensity * opacity).toInt().coerceIn(0, 255), Color.red(colors.first), Color.green(colors.first), Color.blue(colors.first))
        canvas.drawPath(wavePath1, waveStrokePaint)
    }

    // ----------------------------------------------------
    // LAYER 3: CELESTIAL GRID & STARFIELD
    // ----------------------------------------------------
    private fun drawCelestialGridAndStarfield(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        opacity: Float,
        dt: Float
    ) {
        val gridAlpha = (38 * opacity).toInt().coerceIn(0, 255)
        gridLinePaint.color = Color.argb(gridAlpha, Color.red(colors.first), Color.green(colors.first), Color.blue(colors.first))

        // Subtle perspective grid lines at bottom
        val horizonY = h * 0.65f + camY
        val gridLines = 8
        for (i in 0..gridLines) {
            val frac = i / gridLines.toFloat()
            val y = horizonY + (h - horizonY) * (frac * frac)
            canvas.drawLine(0f, y, w, y, gridLinePaint)
        }

        val vertLines = 7
        for (i in 0..vertLines) {
            val startX = w * (i / vertLines.toFloat())
            val endX = (startX - w * 0.5f) * 2.2f + w * 0.5f + camX
            canvas.drawLine(startX, horizonY, endX, h, gridLinePaint)
        }
    }

    // ----------------------------------------------------
    // LAYER 4: 3D PROCEDURAL FLOATING OBJECTS
    // ----------------------------------------------------
    private fun draw3DProceduralObjects(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        camX: Float,
        camY: Float,
        camZ: Float,
        w: Float,
        h: Float,
        opacity: Float,
        glowIntensity: Float,
        dt: Float
    ) {
        val fov = 600f
        val centerX = w * 0.5f + camX
        val centerY = h * 0.45f + camY
        val objType = config.procedural3DObject
        val objCount = config.object3DCount.coerceIn(1, max3DObjects)
        val rotSpeed = config.object3DRotationSpeed

        // Sort by Z for Painter's Algorithm (deepest rendered first)
        val sortedIndices = (0 until objCount).sortedByDescending { procedural3DObjects[it].z }

        for (idx in sortedIndices) {
            val obj = procedural3DObjects[idx]

            // Update rotation and slow drifting
            obj.rotX += obj.rotSpeedX * rotSpeed * dt
            obj.rotY += obj.rotSpeedY * rotSpeed * dt
            obj.rotZ += obj.rotSpeedZ * rotSpeed * dt

            obj.x += obj.vx * dt
            obj.y += obj.vy * dt

            // Wrap around screen bounds in 3D
            val boundX = w * 0.6f
            val boundY = h * 0.6f
            if (obj.x > boundX) obj.x = -boundX
            if (obj.x < -boundX) obj.x = boundX
            if (obj.y > boundY) obj.y = -boundY
            if (obj.y < -boundY) obj.y = boundY

            // 3D Perspective Projection
            val effZ = max(50f, obj.z * camZ)
            val scale = fov / (effZ + fov)
            val projX = centerX + obj.x * scale
            val projY = centerY + obj.y * scale
            val projSize = obj.size * scale

            if (projX < -100 || projX > w + 100 || projY < -100 || projY > h + 100) continue

            val alpha = (obj.baseAlpha * opacity * 220 * scale).toInt().coerceIn(0, 255)
            val objColor = if (idx % 2 == 0) colors.first else colors.second

            when (objType) {
                Procedural3DObjectType.CRYSTALS -> {
                    draw3DCrystal(canvas, projX, projY, projSize, obj.rotX, obj.rotY, objColor, alpha, glowIntensity)
                }
                Procedural3DObjectType.CELESTIAL_RINGS -> {
                    draw3DCelestialRing(canvas, projX, projY, projSize, obj.rotX, obj.rotZ, objColor, alpha, glowIntensity)
                }
                Procedural3DObjectType.ENERGY_SHARDS -> {
                    draw3DEnergyShard(canvas, projX, projY, projSize, obj.rotY, obj.rotZ, objColor, alpha, glowIntensity)
                }
                Procedural3DObjectType.ORBITING_SPHERES -> {
                    draw3DShadedSphere(canvas, projX, projY, projSize, objColor, alpha, glowIntensity)
                }
                Procedural3DObjectType.QUANTUM_POLYHEDRA -> {
                    draw3DPolyhedron(canvas, projX, projY, projSize, obj.rotX, obj.rotY, objColor, alpha, glowIntensity)
                }
                Procedural3DObjectType.MIXED_3D -> {
                    when (idx % 4) {
                        0 -> draw3DCrystal(canvas, projX, projY, projSize, obj.rotX, obj.rotY, objColor, alpha, glowIntensity)
                        1 -> draw3DCelestialRing(canvas, projX, projY, projSize, obj.rotX, obj.rotZ, objColor, alpha, glowIntensity)
                        2 -> draw3DEnergyShard(canvas, projX, projY, projSize, obj.rotY, obj.rotZ, objColor, alpha, glowIntensity)
                        else -> draw3DShadedSphere(canvas, projX, projY, projSize, objColor, alpha, glowIntensity)
                    }
                }
                else -> {}
            }
        }
    }

    private fun draw3DCrystal(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        rx: Float,
        ry: Float,
        colorHex: Int,
        alpha: Int,
        glow: Float
    ) {
        val cosX = cos(rx)
        val sinY = sin(ry)
        val w = size * (0.6f + 0.4f * abs(cosX))
        val h = size * 1.5f

        // Top pyramid facet
        object3DPath.reset()
        object3DPath.moveTo(cx, cy - h)
        object3DPath.lineTo(cx + w, cy)
        object3DPath.lineTo(cx - w, cy)
        object3DPath.close()

        object3DFillPaint.color = Color.argb((alpha * 0.4f).toInt().coerceIn(0, 255), Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))
        canvas.drawPath(object3DPath, object3DFillPaint)

        // Bottom pyramid facet
        object3DPath.reset()
        object3DPath.moveTo(cx, cy + h)
        object3DPath.lineTo(cx + w, cy)
        object3DPath.lineTo(cx - w, cy)
        object3DPath.close()

        object3DFillPaint.color = Color.argb((alpha * 0.6f).toInt().coerceIn(0, 255), Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))
        canvas.drawPath(object3DPath, object3DFillPaint)

        // Prismatic Wireframe Facet
        object3DStrokePaint.color = Color.argb(alpha, Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))
        canvas.drawLine(cx, cy - h, cx, cy + h, object3DStrokePaint)
        canvas.drawLine(cx - w, cy, cx + w, cy, object3DStrokePaint)
        canvas.drawLine(cx, cy - h, cx + w * sinY, cy, object3DStrokePaint)
        canvas.drawLine(cx, cy + h, cx + w * sinY, cy, object3DStrokePaint)
    }

    private fun draw3DCelestialRing(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        tiltX: Float,
        tiltZ: Float,
        colorHex: Int,
        alpha: Int,
        glow: Float
    ) {
        val rx = size * 1.6f
        val ry = size * (0.35f + 0.25f * abs(sin(tiltX)))

        canvas.save()
        canvas.rotate(tiltZ * 57.2958f, cx, cy)
        reusableRect.set(cx - rx, cy - ry, cx + rx, cy + ry)

        object3DStrokePaint.color = Color.argb(alpha, Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))
        canvas.drawOval(reusableRect, object3DStrokePaint)

        // Inner glowing core orb
        object3DFillPaint.color = Color.argb((alpha * 0.7f).toInt().coerceIn(0, 255), Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))
        canvas.drawCircle(cx, cy, size * 0.45f, object3DFillPaint)
        canvas.restore()
    }

    private fun draw3DEnergyShard(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        ry: Float,
        rz: Float,
        colorHex: Int,
        alpha: Int,
        glow: Float
    ) {
        canvas.save()
        canvas.rotate(rz * 57.2958f, cx, cy)
        object3DPath.reset()
        object3DPath.moveTo(cx, cy - size * 1.4f)
        object3DPath.lineTo(cx + size * 0.8f, cy - size * 0.2f)
        object3DPath.lineTo(cx + size * 0.3f, cy + size * 1.2f)
        object3DPath.lineTo(cx - size * 0.7f, cy + size * 0.4f)
        object3DPath.close()

        object3DFillPaint.color = Color.argb((alpha * 0.5f).toInt().coerceIn(0, 255), Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))
        canvas.drawPath(object3DPath, object3DFillPaint)

        object3DStrokePaint.color = Color.argb(alpha, Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))
        canvas.drawPath(object3DPath, object3DStrokePaint)
        canvas.restore()
    }

    private fun draw3DShadedSphere(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        colorHex: Int,
        alpha: Int,
        glow: Float
    ) {
        val specularX = cx - radius * 0.3f
        val specularY = cy - radius * 0.3f
        val radGrad = RadialGradient(
            specularX, specularY, radius * 1.2f,
            intArrayOf(0xFFFFFFFF.toInt(), colorHex, 0xFF02040A.toInt()),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        object3DFillPaint.shader = radGrad
        object3DFillPaint.alpha = alpha
        canvas.drawCircle(cx, cy, radius, object3DFillPaint)
        object3DFillPaint.shader = null
    }

    private fun draw3DPolyhedron(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        size: Float,
        rx: Float,
        ry: Float,
        colorHex: Int,
        alpha: Int,
        glow: Float
    ) {
        val numNodes = 6
        val nodeRadius = size
        object3DStrokePaint.color = Color.argb(alpha, Color.red(colorHex), Color.green(colorHex), Color.blue(colorHex))

        for (i in 0 until numNodes) {
            val theta = rx + (i * 2f * PI.toFloat() / numNodes)
            val px1 = cx + cos(theta) * nodeRadius
            val py1 = cy + sin(theta) * (nodeRadius * 0.7f)

            val thetaNext = rx + ((i + 1) * 2f * PI.toFloat() / numNodes)
            val px2 = cx + cos(thetaNext) * nodeRadius
            val py2 = cy + sin(thetaNext) * (nodeRadius * 0.7f)

            canvas.drawLine(px1, py1, px2, py2, object3DStrokePaint)
            canvas.drawLine(cx, cy, px1, py1, object3DStrokePaint)
            canvas.drawCircle(px1, py1, 3.5f, object3DStrokePaint)
        }
    }

    // ----------------------------------------------------
    // LAYER 5: CURVED ENERGY CONDUITS
    // ----------------------------------------------------
    private fun drawCurvedEnergyConduits(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        opacity: Float,
        glowIntensity: Float,
        dt: Float
    ) {
        val count = config.energyStreamCount.coerceIn(1, maxEnergyStreams)
        val baseWidth = config.energyStreamWidth

        for (i in 0 until count) {
            val stream = energyStreams[i]
            stream.phase += dt * stream.speed * 0.8f
            stream.pulsePosition = (stream.pulsePosition + dt * 0.4f * stream.speed) % 1.0f

            val color = if (i % 2 == 0) colors.first else colors.second
            energyStreamPaint.strokeWidth = baseWidth * stream.width
            val alpha = (160 * opacity * glowIntensity).toInt().coerceIn(0, 255)
            energyStreamPaint.color = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

            val startX = w * (0.15f + 0.14f * i) + camX
            val startY = h + 20f
            val endX = w * (0.85f - 0.12f * i) + camX
            val endY = -20f

            val ctrl1X = startX + sin(stream.phase + i) * 160f
            val ctrl1Y = h * 0.65f
            val ctrl2X = endX + cos(stream.phase * 0.8f + i) * 160f
            val ctrl2Y = h * 0.35f

            stream.path.reset()
            stream.path.moveTo(startX, startY)
            stream.path.cubicTo(ctrl1X, ctrl1Y, ctrl2X, ctrl2Y, endX, endY)
            canvas.drawPath(stream.path, energyStreamPaint)

            // Pulse Head traveling along conduit
            val t = stream.pulsePosition
            val omt = 1f - t
            val px = omt * omt * omt * startX + 3f * omt * omt * t * ctrl1X + 3f * omt * t * t * ctrl2X + t * t * t * endX
            val py = omt * omt * omt * startY + 3f * omt * omt * t * ctrl1Y + 3f * omt * t * t * ctrl2Y + t * t * t * endY

            energyPulsePaint.color = Color.argb((240 * opacity).toInt().coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
            canvas.drawCircle(px, py, baseWidth * 2.8f, energyPulsePaint)
        }
    }

    // ----------------------------------------------------
    // LAYER 6: TRAVELING LIGHT SOURCES
    // ----------------------------------------------------
    private fun drawTravelingLightSources(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        opacity: Float,
        glowIntensity: Float,
        dt: Float
    ) {
        val count = config.dynamicLightSourcesCount.coerceIn(1, maxLightSources)

        for (i in 0 until count) {
            val ls = lightSources[i]
            ls.phase += dt * ls.speed

            // Smooth Lissajous orbital path
            ls.x = w * 0.5f + cos(ls.phase * 1.1f + i * 1.5f) * (w * 0.35f)
            ls.y = h * 0.45f + sin(ls.phase * 0.9f + i * 2.0f) * (h * 0.28f)

            val px = ls.x + camX
            val py = ls.y + camY
            val rad = ls.radius * glowIntensity

            val color = if (i % 2 == 0) colors.first else colors.third
            val alpha = (130 * ls.intensity * config.glowIntensity * opacity).toInt().coerceIn(0, 220)
            val glowColor = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
            val transparentColor = Color.argb(0, Color.red(color), Color.green(color), Color.blue(color))

            glowPaint.shader = RadialGradient(px, py, rad, glowColor, transparentColor, Shader.TileMode.CLAMP)
            canvas.drawCircle(px, py, rad, glowPaint)
        }
    }

    // ----------------------------------------------------
    // LAYER 7: PARTICLE ENGINE (5 Depth Planes + Physical Forcefields)
    // ----------------------------------------------------
    private fun drawParticleEngine(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        activeTouches: List<ActiveTouchPoint>,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        opacity: Float,
        glowIntensity: Float,
        dt: Float,
        adaptiveProfile: AdaptiveQualityProfile
    ) {
        val totalParticles = (maxParticles * config.particleDensity * adaptiveProfile.particleScale).toInt().coerceIn(20, maxParticles)
        val touchEffect = config.touchEffect
        val touchIntensity = config.touchIntensity.factor

        for (i in 0 until totalParticles) {
            val p = particles[i]
            p.pulsePhase += dt * p.pulseSpeed

            // Base upward drift
            p.x += p.vx * dt
            p.y += p.vy * dt

            // Wrap particle coordinates safely
            if (p.y < -30f) {
                p.y = h + 30f
                p.x = Random(i + (totalTimeSec * 10).toInt()).nextFloat() * w
            } else if (p.y > h + 30f) {
                p.y = -30f
            }
            if (p.x < -30f) p.x = w + 30f
            if (p.x > w + 30f) p.x = -30f

            // Multi-Touch Forcefield Interactions
            if (touchEffect != WallpaperTouchEffect.OFF && touchIntensity > 0.01f) {
                for (touch in activeTouches) {
                    if (!touch.isActive) continue
                    val dx = touch.x - p.x
                    val dy = touch.y - p.y
                    val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)

                    if (dist < touch.radius) {
                        val forceFactor = (1f - dist / touch.radius) * touchIntensity * touch.intensity

                        when (touchEffect) {
                            WallpaperTouchEffect.ATTRACT_GRAVITY -> {
                                p.x += (dx / dist) * forceFactor * 140f * dt
                                p.y += (dy / dist) * forceFactor * 140f * dt
                            }
                            WallpaperTouchEffect.REPEL_GRAVITY -> {
                                p.x -= (dx / dist) * forceFactor * 160f * dt
                                p.y -= (dy / dist) * forceFactor * 160f * dt
                            }
                            WallpaperTouchEffect.ORBIT_GRAVITY -> {
                                val tangentX = -dy / dist
                                val tangentY = dx / dist
                                p.x += tangentX * forceFactor * 220f * dt
                                p.y += tangentY * forceFactor * 220f * dt
                            }
                            WallpaperTouchEffect.FLUID_DISTORTION -> {
                                p.x += sin(dy * 0.05f + totalTimeSec * 2f) * forceFactor * 80f * dt
                                p.y += cos(dx * 0.05f + totalTimeSec * 2f) * forceFactor * 80f * dt
                            }
                            else -> {}
                        }
                    }
                }
            }

            // Depth-based parallax offset
            val px = p.x + camX * p.depth
            val py = p.y + camY * p.depth

            val pulse = 0.8f + 0.2f * sin(p.pulsePhase)
            val rad = p.baseRadius * pulse
            val color = when (p.layerIndex) {
                1 -> colors.second
                2 -> colors.first
                3 -> colors.third
                else -> colors.first
            }

            val alpha = (p.alpha * opacity * pulse * 230).toInt().coerceIn(0, 255)
            particlePaint.color = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
            canvas.drawCircle(px, py, rad, particlePaint)

            // Large Glow Motes
            if (p.particleClass == ParticleClass.GLOW && glowIntensity > 0.5f) {
                glowPaint.color = Color.argb((alpha * 0.35f * glowIntensity).toInt().coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
                canvas.drawCircle(px, py, rad * 2.8f, glowPaint)
            }
        }
    }

    // ----------------------------------------------------
    // LAYER 8: FOREGROUND FX (Touch, Meteors, Trails)
    // ----------------------------------------------------
    private fun drawForegroundFX(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        activeTouches: List<ActiveTouchPoint>,
        activeTrails: List<TouchTrailSegment>,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        opacity: Float,
        dt: Float
    ) {
        // 1. Draw Active Touch Shockwaves & Light Bursts
        for (touch in activeTouches) {
            if (touch.isActive) {
                val waveAlpha = (touch.lifespan * 220 * opacity).toInt().coerceIn(0, 255)
                touchShockwavePaint.color = Color.argb(waveAlpha, Color.red(colors.first), Color.green(colors.first), Color.blue(colors.first))
                canvas.drawCircle(touch.x, touch.y, touch.radius, touchShockwavePaint)

                // Secondary soft radiant glow
                touchLightPaint.color = Color.argb((waveAlpha * 0.3f).toInt().coerceIn(0, 255), Color.red(colors.second), Color.green(colors.second), Color.blue(colors.second))
                canvas.drawCircle(touch.x, touch.y, touch.radius * 0.6f, touchLightPaint)
            }
        }

        // 2. Draw Touch Particle Trails
        if (config.touchTrailEnabled) {
            for (trail in activeTrails) {
                if (trail.isActive) {
                    val color = trail.colorHex.toInt()
                    val a = (trail.alpha * 220 * opacity).toInt().coerceIn(0, 255)
                    touchTrailPaint.color = Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
                    canvas.drawCircle(trail.x, trail.y, trail.size, touchTrailPaint)
                }
            }
        }

        // 3. Draw Active Meteors
        for (m in meteors) {
            if (m.isActive) {
                val meteorColor = colors.first
                val progress = m.life / m.maxLife
                val alpha = ((1f - progress) * m.brightness * opacity * 240).toInt().coerceIn(0, 255)

                val headX = m.x
                val headY = m.y
                val tailX = m.x - (m.vx / 1000f) * m.length
                val tailY = m.y - (m.vy / 1000f) * m.length

                val tailGrad = LinearGradient(
                    tailX, tailY, headX, headY,
                    intArrayOf(Color.argb(0, Color.red(meteorColor), Color.green(meteorColor), Color.blue(meteorColor)), Color.argb(alpha, Color.red(meteorColor), Color.green(meteorColor), Color.blue(meteorColor))),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
                meteorPaint.shader = tailGrad
                meteorPaint.strokeWidth = 4.5f
                canvas.drawLine(tailX, tailY, headX, headY, meteorPaint)
                meteorPaint.shader = null

                // Radiant Meteor Head
                meteorPaint.color = Color.argb(alpha, 255, 255, 255)
                canvas.drawCircle(headX, headY, 5.0f, meteorPaint)
            }
        }
    }

    private fun drawCelebrationBurst(canvas: Canvas, config: WallpaperConfig, w: Float, h: Float, phase: Float) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val maxRad = max(w, h) * 0.9f
        val rad = maxRad * phase
        val alpha = ((1f - phase) * 220).toInt().coerceIn(0, 255)

        celebrationPaint.shader = RadialGradient(
            cx, cy, rad.coerceAtLeast(10f),
            intArrayOf(Color.argb(alpha, 255, 215, 0), Color.argb((alpha * 0.4f).toInt(), 0, 229, 255), Color.argb(0, 0, 0, 0)),
            floatArrayOf(0f, 0.5f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, rad, celebrationPaint)
        celebrationPaint.shader = null
    }

    private fun drawVignette(canvas: Canvas, w: Float, h: Float) {
        reusableRect.set(0f, 0f, w, h)
        vignettePaint.shader = RadialGradient(
            w * 0.5f, h * 0.5f, max(w, h) * 0.72f,
            intArrayOf(0x00000000, 0x00000000, 0x75000000),
            floatArrayOf(0f, 0.65f, 1.0f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(reusableRect, vignettePaint)
    }

    // ----------------------------------------------------
    // COLOR PALETTE & TIME MOOD INTERPOLATION
    // ----------------------------------------------------
    private fun resolveColors(config: WallpaperConfig, chargingPhase: Float, batteryLevel: Int): Triple<Int, Int, Int> {
        // Base Palette
        var basePrimary = config.primaryColorHex.toInt()
        var baseSecondary = config.secondaryColorHex.toInt()
        var baseTertiary = config.tertiaryColorHex.toInt()

        // Time Mood Profile Blend
        if (config.timeMood != TimeMoodProfile.OFF) {
            val hour = if (config.timeMood == TimeMoodProfile.AUTO_DEVICE_TIME) {
                Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            } else {
                when (config.timeMood) {
                    TimeMoodProfile.MORNING -> 8
                    TimeMoodProfile.DAY -> 14
                    TimeMoodProfile.EVENING -> 19
                    TimeMoodProfile.NIGHT -> 23
                    else -> 12
                }
            }

            val (timeP, timeS, timeT) = when (hour) {
                in 6..10 -> Triple(0xFFFFAB00.toInt(), 0xFFFF80AB.toInt(), 0xFF00E5FF.toInt()) // Morning Dawn
                in 11..16 -> Triple(0xFF00B0FF.toInt(), 0xFF00E5FF.toInt(), 0xFFFFD700.toInt()) // Day Azure
                in 17..20 -> Triple(0xFF7C4DFF.toInt(), 0xFFFF5722.toInt(), 0xFFE040FB.toInt()) // Evening Twilight
                else -> Triple(0xFF1A237E.toInt(), 0xFF00E676.toInt(), 0xFF00E5FF.toInt())      // Night Cosmic
            }

            basePrimary = blendColors(basePrimary, timeP, 0.65f)
            baseSecondary = blendColors(baseSecondary, timeS, 0.65f)
            baseTertiary = blendColors(baseTertiary, timeT, 0.65f)
        }

        // Battery State Subtle Shifts
        if (config.batteryStateVisualsEnabled) {
            when {
                batteryLevel < 15 -> {
                    basePrimary = blendColors(basePrimary, 0xFFFF1744.toInt(), 0.45f) // Warning Red Tone
                }
                batteryLevel < 30 -> {
                    basePrimary = blendColors(basePrimary, 0xFFFF9100.toInt(), 0.35f) // Amber Warning
                }
                batteryLevel > 90 -> {
                    basePrimary = blendColors(basePrimary, 0xFF00E676.toInt(), 0.25f) // Healthy Emerald
                }
            }
        }

        // Charging Transformation Transition
        if (chargingPhase > 0.01f) {
            val chargePrimary = 0xFFFFD700.toInt()
            val chargeSecondary = 0xFF00E5FF.toInt()
            val chargeTertiary = 0xFF00E676.toInt()

            basePrimary = blendColors(basePrimary, chargePrimary, chargingPhase)
            baseSecondary = blendColors(baseSecondary, chargeSecondary, chargingPhase)
            baseTertiary = blendColors(baseTertiary, chargeTertiary, chargingPhase)
        }

        return Triple(basePrimary, baseSecondary, baseTertiary)
    }

    private fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val r = ratio.coerceIn(0f, 1f)
        val ir = 1f - r
        val a = (Color.alpha(c1) * ir + Color.alpha(c2) * r).toInt()
        val red = (Color.red(c1) * ir + Color.red(c2) * r).toInt()
        val green = (Color.green(c1) * ir + Color.green(c2) * r).toInt()
        val blue = (Color.blue(c1) * ir + Color.blue(c2) * r).toInt()
        return Color.argb(a, red, green, blue)
    }

    // ----------------------------------------------------
    // 🌦️ DYNAMIC WEATHER FX RENDERING
    // ----------------------------------------------------
    private fun drawWeatherLayer(
        canvas: Canvas,
        config: WallpaperConfig,
        colors: Triple<Int, Int, Int>,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        dt: Float
    ) {
        val intensity = config.weatherIntensity.coerceIn(0.2f, 2.0f)
        val wind = config.weatherWindForce.coerceIn(-1.5f, 1.5f)

        when (config.weatherMode) {
            WeatherFxMode.RAIN_DROPLETS -> {
                drawRainDroplets(canvas, w, h, dt, intensity, wind, camX)
            }
            WeatherFxMode.THUNDERSTORM_LIGHTNING -> {
                drawRainDroplets(canvas, w, h, dt, intensity * 1.2f, wind * 1.5f, camX)
                drawThunderstormLightning(canvas, config, w, h, dt)
            }
            WeatherFxMode.SNOWFALL_MIST -> {
                drawSnowfallMist(canvas, w, h, dt, intensity, wind, camX)
            }
            WeatherFxMode.DAY_NIGHT_CYCLE -> {
                drawDayNightAtmosphere(canvas, config, w, h)
            }
            WeatherFxMode.OFF -> {}
        }

        if (config.isDayNightShiftEnabled && config.weatherMode != WeatherFxMode.DAY_NIGHT_CYCLE) {
            drawDayNightAtmosphere(canvas, config, w, h)
        }
    }

    private fun drawRainDroplets(
        canvas: Canvas,
        w: Float,
        h: Float,
        dt: Float,
        intensity: Float,
        wind: Float,
        camX: Float
    ) {
        val windOffset = wind * 250f
        val dropCount = (maxRainDrops * intensity).toInt().coerceIn(15, maxRainDrops)

        for (i in 0 until dropCount) {
            val drop = rainDrops[i]
            drop.y += drop.vy * dt
            drop.x += (windOffset + camX * 0.2f) * dt

            // Check if drop hit bottom of screen -> trigger splash
            if (drop.y > h - 15f) {
                drop.splashRadius = 2f
                drop.splashAlpha = drop.alpha
                drop.y = -drop.length - (Random.nextFloat() * 100f)
                drop.x = Random.nextFloat() * w
            }

            // Wrap around horizontal boundaries
            if (drop.x < -40f) drop.x = w + 20f
            if (drop.x > w + 40f) drop.x = -20f

            // Draw rain streak
            val tailX = drop.x - (wind * 14f)
            val tailY = drop.y - drop.length
            rainPaint.alpha = (drop.alpha * 190).toInt().coerceIn(40, 220)
            canvas.drawLine(tailX, tailY, drop.x, drop.y, rainPaint)

            // Draw droplet splash ring
            if (drop.splashAlpha > 0.05f) {
                drop.splashRadius += 35f * dt
                drop.splashAlpha -= 3.2f * dt
                splashPaint.alpha = (drop.splashAlpha * 150).toInt().coerceIn(0, 180)
                reusableRect.set(
                    drop.x - drop.splashRadius * 1.8f,
                    h - 15f - drop.splashRadius * 0.4f,
                    drop.x + drop.splashRadius * 1.8f,
                    h - 15f + drop.splashRadius * 0.4f
                )
                canvas.drawOval(reusableRect, splashPaint)
            }
        }
    }

    private fun drawThunderstormLightning(
        canvas: Canvas,
        config: WallpaperConfig,
        w: Float,
        h: Float,
        dt: Float
    ) {
        lightningTimerSec -= dt
        if (lightningTimerSec <= 0f) {
            triggerWeatherLightning()
            val freq = config.weatherLightningFrequency.coerceIn(0.1f, 1.0f)
            lightningTimerSec = (4.0f / freq) + (Random.nextFloat() * 3.0f)
        }

        if (lightningFlashAlpha > 0.01f) {
            lightningFlashAlpha -= dt * 2.8f
            val alphaInt = (lightningFlashAlpha.coerceIn(0f, 1f) * 180).toInt()

            // Sky flash bloom
            weatherAmbientPaint.color = Color.argb(alphaInt, 200, 235, 255)
            canvas.drawRect(0f, 0f, w, h, weatherAmbientPaint)

            // Render jagged lightning bolt
            lightningGlowPaint.alpha = (alphaInt * 0.7f).toInt().coerceIn(0, 255)
            lightningPaint.alpha = (alphaInt * 1.2f).toInt().coerceIn(0, 255)
            canvas.drawPath(lightningPath, lightningGlowPaint)
            canvas.drawPath(lightningPath, lightningPaint)
        }
    }

    fun triggerWeatherLightning() {
        lightningActive = true
        lightningFlashAlpha = 1.0f
        lightningPath.reset()

        val startX = width * (0.2f + Random.nextFloat() * 0.6f)
        var currentX = startX
        var currentY = 0f
        lightningPath.moveTo(currentX, currentY)

        val segments = 8 + Random.nextInt(6)
        val segHeight = height * 0.75f / segments

        for (s in 0 until segments) {
            val deltaX = (Random.nextFloat() - 0.5f) * 90f
            currentX += deltaX
            currentY += segHeight + (Random.nextFloat() * 20f)
            lightningPath.lineTo(currentX, currentY)

            // Occasional secondary fork
            if (Random.nextFloat() < 0.35f && s < segments - 2) {
                val forkX = currentX + (Random.nextFloat() - 0.5f) * 110f
                val forkY = currentY + segHeight * 0.7f
                lightningPath.moveTo(currentX, currentY)
                lightningPath.lineTo(forkX, forkY)
                lightningPath.moveTo(currentX, currentY)
            }
        }
    }

    private fun drawSnowfallMist(
        canvas: Canvas,
        w: Float,
        h: Float,
        dt: Float,
        intensity: Float,
        wind: Float,
        camX: Float
    ) {
        val flakeCount = (maxSnowflakes * intensity).toInt().coerceIn(20, maxSnowflakes)
        for (i in 0 until flakeCount) {
            val flake = snowflakes[i]
            flake.y += flake.vy * dt
            flake.driftPhase += dt * 1.5f
            val drift = sin(flake.driftPhase) * 25f + wind * 40f + camX * 0.15f
            flake.x += drift * dt
            flake.spinAngle += flake.spinSpeed * dt

            if (flake.y > h + 10f) {
                flake.y = -15f
                flake.x = Random.nextFloat() * w
            }
            if (flake.x < -20f) flake.x = w + 10f
            if (flake.x > w + 20f) flake.x = -10f

            snowPaint.alpha = (180 + sin(flake.driftPhase) * 40).toInt().coerceIn(80, 240)
            canvas.drawCircle(flake.x, flake.y, flake.size, snowPaint)
        }
    }

    private fun drawDayNightAtmosphere(canvas: Canvas, config: WallpaperConfig, w: Float, h: Float) {
        val hour = if (config.simulatedHourOfDay in 0f..24f) config.simulatedHourOfDay else Calendar.getInstance().get(Calendar.HOUR_OF_DAY).toFloat()
        val (tintColor, tintAlpha) = when {
            hour in 5f..8f -> Pair(0xFFFFB300.toInt(), 0.15f) // Golden Sunrise
            hour in 17f..19.5f -> Pair(0xFFFF4081.toInt(), 0.18f) // Purple Sunset
            hour > 21f || hour < 4.5f -> Pair(0xFF0D47A1.toInt(), 0.28f) // Deep Midnight Blue
            else -> Pair(0x00000000, 0f) // Clear Day
        }

        if (tintAlpha > 0.01f) {
            weatherAmbientPaint.color = tintColor
            weatherAmbientPaint.alpha = (tintAlpha * 255).toInt()
            canvas.drawRect(0f, 0f, w, h, weatherAmbientPaint)
        }
    }

    // ----------------------------------------------------
    // 🖼️ 3D PHOTO PARALLAX CREATOR RENDERING
    // ----------------------------------------------------
    private fun drawPhotoParallaxLayer(
        canvas: Canvas,
        config: WallpaperConfig,
        camX: Float,
        camY: Float,
        w: Float,
        h: Float,
        dt: Float
    ) {
        val depth = config.photoSubjectDepth.coerceIn(0.2f, 1.2f)
        val tiltSens = config.photoTiltSensitivity.coerceIn(0.2f, 2.5f)
        val offsetX = camX * depth * tiltSens
        val offsetY = camY * depth * tiltSens

        val cx = w * 0.5f + offsetX
        val cy = h * 0.52f + offsetY
        val baseColor = config.photoNeonEdgeColorHex.toInt()

        photoSubjectPath.reset()
        when (config.photoPreset) {
            PhotoParallaxPreset.CYBERPUNK_SKYLINE -> {
                // High-tech skyscraper silhouette skyline
                val left = cx - w * 0.42f
                val right = cx + w * 0.42f
                val groundY = cy + h * 0.22f

                photoSubjectPath.moveTo(left, groundY)
                photoSubjectPath.lineTo(left + 30f, groundY - 180f)
                photoSubjectPath.lineTo(left + 70f, groundY - 180f)
                photoSubjectPath.lineTo(left + 90f, groundY - 260f)
                photoSubjectPath.lineTo(cx - 30f, groundY - 320f)
                photoSubjectPath.lineTo(cx - 10f, groundY - 420f) // Central spire
                photoSubjectPath.lineTo(cx + 10f, groundY - 420f)
                photoSubjectPath.lineTo(cx + 30f, groundY - 320f)
                photoSubjectPath.lineTo(right - 80f, groundY - 240f)
                photoSubjectPath.lineTo(right - 40f, groundY - 160f)
                photoSubjectPath.lineTo(right, groundY)
                photoSubjectPath.close()
            }
            PhotoParallaxPreset.CYBER_SAMURAI -> {
                // Geometric Ronin / Warrior silhouette
                val headRadius = 28f
                photoSubjectPath.addCircle(cx, cy - 140f, headRadius, Path.Direction.CW)
                // Katana blade angle
                photoSubjectPath.moveTo(cx - 120f, cy + 90f)
                photoSubjectPath.lineTo(cx + 110f, cy - 230f)
                photoSubjectPath.lineTo(cx + 114f, cy - 228f)
                photoSubjectPath.lineTo(cx - 116f, cy + 92f)
                photoSubjectPath.close()
                // Shoulders & Armor
                photoSubjectPath.moveTo(cx - 85f, cy + 120f)
                photoSubjectPath.lineTo(cx - 65f, cy - 70f)
                photoSubjectPath.lineTo(cx + 65f, cy - 70f)
                photoSubjectPath.lineTo(cx + 85f, cy + 120f)
                photoSubjectPath.close()
            }
            PhotoParallaxPreset.SPACE_EXPLORER -> {
                // Futuristic astronaut helmet & suit
                photoSubjectPath.addOval(RectF(cx - 65f, cy - 170f, cx + 65f, cy - 50f), Path.Direction.CW)
                photoSubjectPath.moveTo(cx - 95f, cy + 140f)
                photoSubjectPath.lineTo(cx - 75f, cy - 40f)
                photoSubjectPath.lineTo(cx + 75f, cy - 40f)
                photoSubjectPath.lineTo(cx + 95f, cy + 140f)
                photoSubjectPath.close()
            }
            PhotoParallaxPreset.HYPERCAR_NEON -> {
                // Sleek supercar aerodynamic profile
                val carLeft = cx - w * 0.38f
                val carRight = cx + w * 0.38f
                photoSubjectPath.moveTo(carLeft, cy + 50f)
                photoSubjectPath.lineTo(carLeft + 80f, cy)
                photoSubjectPath.lineTo(cx - 50f, cy - 60f)
                photoSubjectPath.lineTo(cx + 70f, cy - 60f)
                photoSubjectPath.lineTo(carRight - 40f, cy + 10f)
                photoSubjectPath.lineTo(carRight, cy + 50f)
                photoSubjectPath.close()
            }
            PhotoParallaxPreset.PRISMATIC_CRYSTAL -> {
                // Floating geometric 3D crystal monolith
                photoSubjectPath.moveTo(cx, cy - 200f)
                photoSubjectPath.lineTo(cx + 90f, cy - 40f)
                photoSubjectPath.lineTo(cx + 60f, cy + 160f)
                photoSubjectPath.lineTo(cx, cy + 220f)
                photoSubjectPath.lineTo(cx - 60f, cy + 160f)
                photoSubjectPath.lineTo(cx - 90f, cy - 40f)
                photoSubjectPath.close()
            }
        }

        // Dark holographic body
        photoSilhouettePaint.color = Color.argb(190, 10, 15, 28)
        canvas.drawPath(photoSubjectPath, photoSilhouettePaint)

        // Neon Glow Contour
        if (config.isPhotoNeonEdgeGlowEnabled) {
            photoGlowPaint.color = Color.argb(100, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
            canvas.drawPath(photoSubjectPath, photoGlowPaint)

            photoContourPaint.color = baseColor
            canvas.drawPath(photoSubjectPath, photoContourPaint)
        }
    }

    // ----------------------------------------------------
    // 👆 DOUBLE TAP & SHAKE GESTURE SHOCKWAVE
    // ----------------------------------------------------
    fun triggerGestureShockwave(cx: Float = width * 0.5f, cy: Float = height * 0.5f) {
        gestureShockwaveActive = true
        gestureShockwaveRadius = 10f
        gestureShockwaveMaxRadius = max(width.toFloat(), height.toFloat()) * 0.85f
        gestureShockwaveAlpha = 1.0f
        gestureShockwaveX = cx
        gestureShockwaveY = cy
    }

    private fun drawGestureShockwave(canvas: Canvas, dt: Float) {
        gestureShockwaveRadius += (gestureShockwaveMaxRadius * 1.8f) * dt
        gestureShockwaveAlpha -= 1.6f * dt

        if (gestureShockwaveAlpha <= 0.02f || gestureShockwaveRadius >= gestureShockwaveMaxRadius) {
            gestureShockwaveActive = false
            return
        }

        val a = (gestureShockwaveAlpha.coerceIn(0f, 1f) * 230).toInt()
        gestureShockwavePaint.color = Color.argb(a, 0, 229, 255)
        gestureShockwavePaint.strokeWidth = 6f * gestureShockwaveAlpha
        canvas.drawCircle(gestureShockwaveX, gestureShockwaveY, gestureShockwaveRadius, gestureShockwavePaint)

        // Secondary inner neon echo
        if (gestureShockwaveRadius > 40f) {
            gestureShockwavePaint.color = Color.argb((a * 0.5f).toInt(), 255, 64, 129)
            canvas.drawCircle(gestureShockwaveX, gestureShockwaveY, gestureShockwaveRadius * 0.82f, gestureShockwavePaint)
        }
    }
}
