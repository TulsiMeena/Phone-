package com.example.wallpaper.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Touch point state with velocity tracking.
 */
class TouchPointState {
    var id: Int = -1
    var x: Float = 0f
    var y: Float = 0f
    var prevX: Float = 0f
    var prevY: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var isDown: Boolean = false
    var downTimeMs: Long = 0L
    var pressure: Float = 1.0f
}

/**
 * Physical Water Wave Ripple.
 */
class WaterWaveRipple {
    var x: Float = 0f
    var y: Float = 0f
    var radius: Float = 0f
    var maxRadius: Float = 400f
    var amplitude: Float = 1f
    var expansionSpeed: Float = 280f // px/sec
    var damping: Float = 2.2f // decay/sec
    var wavelength: Float = 45f
    var isAlive: Boolean = false
}

/**
 * Fluid Vortex / Smoke Disturbance node.
 */
class FluidDisturbanceNode {
    var x: Float = 0f
    var y: Float = 0f
    var vx: Float = 0f
    var vy: Float = 0f
    var radius: Float = 120f
    var intensity: Float = 1f
    var dissipationRate: Float = 1.8f
    var isAlive: Boolean = false
}

/**
 * Soft Illumination Flare (Light / Glow effect).
 */
class SoftIlluminationFlare {
    var x: Float = 0f
    var y: Float = 0f
    var radius: Float = 220f
    var intensity: Float = 0f
    var targetIntensity: Float = 1f
    var attackRate: Float = 8f
    var decayRate: Float = 2.5f
    var colorHex: Long = 0xFF00E5FF
    var isAlive: Boolean = false
}

/**
 * Gravitational Space Well.
 */
class GravitationalWell {
    var x: Float = 0f
    var y: Float = 0f
    var strength: Float = 1f
    var radius: Float = 320f
    var decayRate: Float = 2.0f
    var isAlive: Boolean = false
}

/**
 * Modular Touch Interaction Engine providing realistic, physically believable
 * interaction tailored specifically to each live wallpaper category.
 */
class TouchInteractionEngine(
    private val maxTouchPointers: Int = 6,
    private val maxRipples: Int = 16,
    private val maxFluidNodes: Int = 24
) {
    val touchPoints = Array(maxTouchPointers) { TouchPointState() }
    val ripples = Array(maxRipples) { WaterWaveRipple() }
    val fluidNodes = Array(maxFluidNodes) { FluidDisturbanceNode() }
    val illuminationFlares = Array(maxTouchPointers) { SoftIlluminationFlare() }
    val gravityWells = Array(maxTouchPointers) { GravitationalWell() }

    var isTouchEffectsEnabled: Boolean = true
    var touchIntensity: Float = 1.0f

    // Reusable rendering objects (Zero-allocation)
    private val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val flarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val smokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    /**
     * Registers a touch down event.
     */
    fun onTouchDown(pointerId: Int, x: Float, y: Float, pressure: Float = 1.0f, wallpaperType: PhysicalParticleType) {
        if (!isTouchEffectsEnabled) return

        val point = touchPoints.firstOrNull { it.id == -1 || it.id == pointerId } ?: touchPoints[0]
        point.id = pointerId
        point.x = x
        point.y = y
        point.prevX = x
        point.prevY = y
        point.vx = 0f
        point.vy = 0f
        point.isDown = true
        point.downTimeMs = System.currentTimeMillis()
        point.pressure = pressure.coerceIn(0.2f, 2.0f)

        // Spawn interaction response based on environment
        when (wallpaperType) {
            PhysicalParticleType.WATER_DROPLET, PhysicalParticleType.RAIN_STREAK -> {
                spawnWaterRipple(x, y, intensity = touchIntensity * point.pressure)
            }
            PhysicalParticleType.MIST_PUFF -> {
                spawnFluidNode(x, y, 0f, 0f, intensity = touchIntensity)
            }
            PhysicalParticleType.FIRE_EMBER, PhysicalParticleType.CINEMATIC_ORB -> {
                spawnIlluminationFlare(x, y, intensity = touchIntensity, colorHex = 0xFFFF9933)
            }
            PhysicalParticleType.COSMIC_STAR -> {
                spawnGravityWell(x, y, strength = touchIntensity)
            }
            else -> {
                spawnWaterRipple(x, y, intensity = touchIntensity * 0.7f)
                spawnIlluminationFlare(x, y, intensity = touchIntensity * 0.6f, colorHex = 0xFF00E5FF)
            }
        }
    }

    /**
     * Registers a touch move event.
     */
    fun onTouchMove(pointerId: Int, x: Float, y: Float, pressure: Float = 1.0f, wallpaperType: PhysicalParticleType) {
        if (!isTouchEffectsEnabled) return

        val point = touchPoints.firstOrNull { it.id == pointerId } ?: return
        val dx = x - point.x
        val dy = y - point.y
        point.prevX = point.x
        point.prevY = point.y
        point.x = x
        point.y = y
        point.vx = dx * 30f // approx px/sec
        point.vy = dy * 30f
        point.pressure = pressure.coerceIn(0.2f, 2.0f)

        // Swiping disturbances
        val distMoved = sqrt(dx * dx + dy * dy)
        if (distMoved > 8f) {
            when (wallpaperType) {
                PhysicalParticleType.MIST_PUFF -> {
                    spawnFluidNode(x, y, point.vx * 0.4f, point.vy * 0.4f, intensity = touchIntensity * 0.8f)
                }
                PhysicalParticleType.WATER_DROPLET -> {
                    if (distMoved > 20f) {
                        spawnWaterRipple(x, y, intensity = touchIntensity * 0.6f)
                    }
                }
                PhysicalParticleType.COSMIC_STAR -> {
                    spawnGravityWell(x, y, strength = touchIntensity * 0.9f)
                }
                else -> {
                    val flare = illuminationFlares.firstOrNull { it.isAlive }
                    if (flare != null) {
                        flare.x = x
                        flare.y = y
                    }
                }
            }
        }
    }

    /**
     * Registers touch release.
     */
    fun onTouchUp(pointerId: Int) {
        val point = touchPoints.firstOrNull { it.id == pointerId } ?: return
        point.isDown = false
        point.id = -1
    }

    fun clearAllTouches() {
        for (tp in touchPoints) {
            tp.isDown = false
            tp.id = -1
        }
    }

    private fun spawnWaterRipple(x: Float, y: Float, intensity: Float) {
        val ripple = ripples.firstOrNull { !it.isAlive } ?: ripples.minByOrNull { it.amplitude } ?: return
        ripple.x = x
        ripple.y = y
        ripple.radius = 8f
        ripple.amplitude = intensity.coerceIn(0.2f, 1.8f)
        ripple.expansionSpeed = 320f
        ripple.damping = 2.4f
        ripple.wavelength = 42f
        ripple.isAlive = true
    }

    private fun spawnFluidNode(x: Float, y: Float, vx: Float, vy: Float, intensity: Float) {
        val node = fluidNodes.firstOrNull { !it.isAlive } ?: fluidNodes.minByOrNull { it.intensity } ?: return
        node.x = x
        node.y = y
        node.vx = vx
        node.vy = vy
        node.radius = 110f
        node.intensity = intensity.coerceIn(0.2f, 1.5f)
        node.dissipationRate = 1.6f
        node.isAlive = true
    }

    private fun spawnIlluminationFlare(x: Float, y: Float, intensity: Float, colorHex: Long) {
        val flare = illuminationFlares.firstOrNull { !it.isAlive } ?: illuminationFlares[0]
        flare.x = x
        flare.y = y
        flare.radius = 260f
        flare.intensity = 0.2f
        flare.targetIntensity = intensity.coerceIn(0.2f, 1.5f)
        flare.colorHex = colorHex
        flare.isAlive = true
    }

    private fun spawnGravityWell(x: Float, y: Float, strength: Float) {
        val well = gravityWells.firstOrNull { !it.isAlive } ?: gravityWells[0]
        well.x = x
        well.y = y
        well.strength = strength.coerceIn(0.2f, 1.5f)
        well.radius = 350f
        well.isAlive = true
    }

    /**
     * Physical simulation tick for all active touch effects.
     */
    fun update(dt: Float) {
        val safeDt = dt.coerceIn(0.001f, 0.05f)

        // Update Ripples
        for (r in ripples) {
            if (!r.isAlive) continue
            r.radius += r.expansionSpeed * safeDt
            r.amplitude -= r.damping * safeDt
            if (r.amplitude <= 0.02f || r.radius > r.maxRadius) {
                r.isAlive = false
            }
        }

        // Update Fluid Nodes
        for (f in fluidNodes) {
            if (!f.isAlive) continue
            f.x += f.vx * safeDt
            f.y += f.vy * safeDt
            f.vx *= 0.94f
            f.vy *= 0.94f
            f.intensity -= f.dissipationRate * safeDt
            if (f.intensity <= 0.02f) {
                f.isAlive = false
            }
        }

        // Update Illumination Flares
        for (l in illuminationFlares) {
            if (!l.isAlive) continue
            val anyTouchActive = touchPoints.any { it.isDown }
            if (anyTouchActive) {
                l.intensity = LiveWallpaperPhysicsEngine.expDecay(l.intensity, l.targetIntensity, l.attackRate, safeDt)
            } else {
                l.intensity -= l.decayRate * safeDt
                if (l.intensity <= 0.01f) {
                    l.isAlive = false
                }
            }
        }

        // Update Gravity Wells
        for (g in gravityWells) {
            if (!g.isAlive) continue
            val anyTouchActive = touchPoints.any { it.isDown }
            if (!anyTouchActive) {
                g.strength -= g.decayRate * safeDt
                if (g.strength <= 0.01f) {
                    g.isAlive = false
                }
            }
        }
    }

    /**
     * Renders touch visual effects onto the Canvas with smooth physical gradients.
     */
    fun render(canvas: Canvas) {
        if (!isTouchEffectsEnabled) return

        // 1. Render Water Wave Ripples
        for (r in ripples) {
            if (!r.isAlive) continue
            val alpha = (r.amplitude * 180f).toInt().coerceIn(0, 255)
            if (alpha <= 0) continue

            // Dual harmonic crest ring (realistic water diffraction)
            ripplePaint.color = Color.argb(alpha, 180, 240, 255)
            ripplePaint.strokeWidth = 2.5f + r.amplitude * 2f
            canvas.drawCircle(r.x, r.y, r.radius, ripplePaint)

            if (r.radius > r.wavelength) {
                val innerAlpha = (alpha * 0.55f).toInt()
                ripplePaint.color = Color.argb(innerAlpha, 140, 210, 255)
                ripplePaint.strokeWidth = 1.8f
                canvas.drawCircle(r.x, r.y, r.radius - r.wavelength * 0.7f, ripplePaint)
            }
        }

        // 2. Render Soft Illumination Flares (No hard circular borders!)
        for (l in illuminationFlares) {
            if (!l.isAlive || l.intensity <= 0.01f) continue
            val alpha = (l.intensity * 120f).toInt().coerceIn(0, 160)
            val baseColor = l.colorHex.toInt()
            val cR = Color.red(baseColor)
            val cG = Color.green(baseColor)
            val cB = Color.blue(baseColor)

            flarePaint.shader = RadialGradient(
                l.x, l.y, l.radius,
                intArrayOf(Color.argb(alpha, cR, cG, cB), Color.argb((alpha * 0.4f).toInt(), cR, cG, cB), Color.TRANSPARENT),
                floatArrayOf(0.0f, 0.45f, 1.0f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(l.x, l.y, l.radius, flarePaint)
            flarePaint.shader = null
        }

        // 3. Render Smoke / Fluid Disturbance Nodes
        for (f in fluidNodes) {
            if (!f.isAlive || f.intensity <= 0.02f) continue
            val alpha = (f.intensity * 60f).toInt().coerceIn(0, 80)
            smokePaint.shader = RadialGradient(
                f.x, f.y, f.radius,
                intArrayOf(Color.argb(alpha, 220, 235, 255), Color.argb((alpha * 0.3f).toInt(), 200, 220, 245), Color.TRANSPARENT),
                floatArrayOf(0.0f, 0.5f, 1.0f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(f.x, f.y, f.radius, smokePaint)
            smokePaint.shader = null
        }
    }
}
