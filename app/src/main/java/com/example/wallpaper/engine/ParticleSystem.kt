package com.example.wallpaper.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

enum class PhysicalParticleType {
    WATER_DROPLET,
    RAIN_STREAK,
    FALLING_LEAF,
    FIRE_EMBER,
    COSMIC_STAR,
    MIST_PUFF,
    LIQUID_BLOB,
    CINEMATIC_ORB
}

/**
 * Reusable physical particle with full state preservation.
 */
class PhysicalParticle {
    var x: Float = 0f
    var y: Float = 0f
    var z: Float = 1f // Depth: 0.1 (deep) to 1.5 (foreground)
    var vx: Float = 0f
    var vy: Float = 0f
    var vz: Float = 0f
    var ax: Float = 0f
    var ay: Float = 0f

    var size: Float = 4f
    var baseSize: Float = 4f
    var alpha: Float = 1f
    var baseAlpha: Float = 1f

    var rotation: Float = 0f
    var rotationSpeed: Float = 0f
    var wobblePhase: Float = 0f
    var wobbleSpeed: Float = 1f

    var mass: Float = 1f
    var drag: Float = 0.98f

    var color: Int = Color.WHITE
    var secondaryColor: Int = Color.TRANSPARENT

    var life: Float = 1f
    var maxLife: Float = 1f
    var decayRate: Float = 0.1f

    var isAlive: Boolean = false
    var type: PhysicalParticleType = PhysicalParticleType.CINEMATIC_ORB
}

/**
 * High-performance, zero-allocation Particle System for live wallpapers.
 * Pre-allocates all particle instances and reuse them via object pooling.
 */
class ParticleSystem(val maxParticles: Int = 250) {

    val particles = Array(maxParticles) { PhysicalParticle() }
    private val random = Random(42)
    private val curlScratch = FloatArray(2)

    // Reusable paints & paths to avoid GC allocations
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val leafPath = Path()

    /**
     * Resets and spawns initial particle distribution for a specific wallpaper type.
     */
    fun configureForType(type: PhysicalParticleType, width: Float, height: Float, targetCount: Int) {
        val safeCount = targetCount.coerceIn(20, maxParticles)
        for (i in 0 until maxParticles) {
            val p = particles[i]
            if (i < safeCount) {
                p.isAlive = true
                p.type = type
                initParticle(p, width, height, isInitial = true)
            } else {
                p.isAlive = false
            }
        }
    }

    private fun initParticle(p: PhysicalParticle, width: Float, height: Float, isInitial: Boolean) {
        p.z = random.nextFloat() * 1.2f + 0.2f
        p.life = random.nextFloat()
        p.maxLife = 1f
        p.wobblePhase = random.nextFloat() * (PI.toFloat() * 2f)

        when (p.type) {
            PhysicalParticleType.WATER_DROPLET -> {
                p.x = random.nextFloat() * width
                p.y = if (isInitial) random.nextFloat() * height else height + 20f
                p.vx = (random.nextFloat() - 0.5f) * 20f
                p.vy = -(random.nextFloat() * 40f + 20f)
                p.baseSize = random.nextFloat() * 6f + 3f
                p.size = p.baseSize
                p.mass = 0.8f
                p.drag = 0.985f
                p.baseAlpha = random.nextFloat() * 0.4f + 0.35f
                p.color = Color.argb(160, 160, 230, 255)
            }
            PhysicalParticleType.RAIN_STREAK -> {
                p.x = random.nextFloat() * (width + 200f) - 100f
                p.y = if (isInitial) random.nextFloat() * height else -50f
                p.vx = -40f + (random.nextFloat() - 0.5f) * 15f
                p.vy = random.nextFloat() * 450f + 650f
                p.baseSize = random.nextFloat() * 2.5f + 1.2f
                p.size = p.baseSize
                p.mass = 1.5f
                p.drag = 0.999f
                p.baseAlpha = random.nextFloat() * 0.35f + 0.25f
                p.color = Color.argb(140, 190, 225, 255)
            }
            PhysicalParticleType.FALLING_LEAF -> {
                p.x = random.nextFloat() * (width + 100f) - 50f
                p.y = if (isInitial) random.nextFloat() * height else -40f
                p.vx = (random.nextFloat() - 0.5f) * 30f
                p.vy = random.nextFloat() * 50f + 40f
                p.baseSize = random.nextFloat() * 12f + 8f
                p.size = p.baseSize
                p.rotation = random.nextFloat() * 360f
                p.rotationSpeed = (random.nextFloat() - 0.5f) * 90f
                p.wobbleSpeed = random.nextFloat() * 2f + 1.2f
                p.mass = 0.5f
                p.drag = 0.96f
                p.baseAlpha = random.nextFloat() * 0.3f + 0.65f
                // Autumn tones
                val leafColors = intArrayOf(
                    Color.argb(220, 220, 110, 30),
                    Color.argb(220, 200, 70, 25),
                    Color.argb(220, 230, 160, 40),
                    Color.argb(220, 175, 45, 30)
                )
                p.color = leafColors[random.nextInt(leafColors.size)]
            }
            PhysicalParticleType.FIRE_EMBER -> {
                p.x = random.nextFloat() * width
                p.y = if (isInitial) random.nextFloat() * height else height + 30f
                p.vx = (random.nextFloat() - 0.5f) * 45f
                p.vy = -(random.nextFloat() * 90f + 60f)
                p.baseSize = random.nextFloat() * 5f + 2f
                p.size = p.baseSize
                p.mass = 0.3f
                p.drag = 0.975f
                p.baseAlpha = random.nextFloat() * 0.4f + 0.6f
                p.color = Color.argb(240, 255, 170, 30)
                p.secondaryColor = Color.argb(200, 255, 60, 20)
            }
            PhysicalParticleType.COSMIC_STAR -> {
                p.x = random.nextFloat() * width
                p.y = random.nextFloat() * height
                p.vx = (random.nextFloat() - 0.5f) * 2f
                p.vy = (random.nextFloat() - 0.5f) * 2f
                p.baseSize = random.nextFloat() * 2.5f + 0.8f
                p.size = p.baseSize
                p.wobbleSpeed = random.nextFloat() * 3f + 0.8f
                p.baseAlpha = random.nextFloat() * 0.5f + 0.4f
                val starColors = intArrayOf(
                    Color.argb(230, 255, 255, 255),
                    Color.argb(220, 190, 220, 255),
                    Color.argb(210, 255, 235, 190),
                    Color.argb(200, 180, 200, 255)
                )
                p.color = starColors[random.nextInt(starColors.size)]
            }
            PhysicalParticleType.MIST_PUFF -> {
                p.x = random.nextFloat() * width
                p.y = if (isInitial) random.nextFloat() * height else height * 0.5f + (random.nextFloat() - 0.5f) * height * 0.4f
                p.vx = (random.nextFloat() - 0.5f) * 15f + 10f
                p.vy = (random.nextFloat() - 0.5f) * 8f
                p.baseSize = random.nextFloat() * 90f + 60f
                p.size = p.baseSize
                p.mass = 1.0f
                p.drag = 0.99f
                p.baseAlpha = random.nextFloat() * 0.12f + 0.05f
                p.color = Color.argb(40, 210, 225, 240)
            }
            PhysicalParticleType.LIQUID_BLOB -> {
                p.x = random.nextFloat() * width
                p.y = random.nextFloat() * height
                p.vx = (random.nextFloat() - 0.5f) * 25f
                p.vy = (random.nextFloat() - 0.5f) * 25f
                p.baseSize = random.nextFloat() * 24f + 14f
                p.size = p.baseSize
                p.wobbleSpeed = random.nextFloat() * 1.5f + 0.5f
                p.mass = 1.2f
                p.drag = 0.965f
                p.baseAlpha = random.nextFloat() * 0.35f + 0.45f
                p.color = Color.argb(180, 0, 230, 255)
            }
            PhysicalParticleType.CINEMATIC_ORB -> {
                p.x = random.nextFloat() * width
                p.y = random.nextFloat() * height
                p.vx = (random.nextFloat() - 0.5f) * 18f
                p.vy = (random.nextFloat() - 0.5f) * 18f
                p.baseSize = random.nextFloat() * 14f + 5f
                p.size = p.baseSize
                p.wobbleSpeed = random.nextFloat() * 1.8f + 0.6f
                p.mass = 0.8f
                p.drag = 0.98f
                p.baseAlpha = random.nextFloat() * 0.4f + 0.25f
                p.color = Color.argb(160, 255, 255, 255)
            }
        }
    }

    /**
     * Physics simulation tick for all active particles.
     */
    fun update(
        dt: Float,
        width: Float,
        height: Float,
        windX: Float = 0f,
        windY: Float = 0f,
        touchX: Float = -1f,
        touchY: Float = -1f,
        touchForce: Float = 0f,
        touchRadius: Float = 300f,
        touchRepel: Boolean = true
    ) {
        val safeDt = dt.coerceIn(0.001f, 0.05f)

        for (i in 0 until maxParticles) {
            val p = particles[i]
            if (!p.isAlive) continue

            // Wobble phase update
            p.wobblePhase += p.wobbleSpeed * safeDt
            if (p.wobblePhase > PI * 2) p.wobblePhase -= (PI * 2).toFloat()

            // Natural curl turbulence calculation
            LiveWallpaperPhysicsEngine.curlNoise(
                p.x * 0.003f,
                p.y * 0.003f + p.wobblePhase * 0.1f,
                outVec = curlScratch
            )
            val curlX = curlScratch[0] * 18f
            val curlY = curlScratch[1] * 18f

            // Aerodynamic / Environmental forces
            when (p.type) {
                PhysicalParticleType.FALLING_LEAF -> {
                    // Aerodynamic side-to-side sway based on wobble
                    val sway = sin(p.wobblePhase) * 35f
                    p.vx += (sway + windX) * safeDt
                    p.rotation += p.rotationSpeed * safeDt
                }
                PhysicalParticleType.FIRE_EMBER -> {
                    // Thermal buoyancy & turbulent upward draft
                    p.vy -= 40f * safeDt
                    p.vx += (curlX * 1.5f + windX) * safeDt
                    // Ember cooling over time: yellow -> orange -> red
                    val coolProgress = (p.y / height).coerceIn(0f, 1f)
                    val r = 255
                    val g = (200 * coolProgress).toInt().coerceIn(30, 200)
                    val b = (40 * coolProgress).toInt().coerceIn(10, 40)
                    p.color = Color.argb((p.baseAlpha * 255).toInt(), r, g, b)
                }
                PhysicalParticleType.RAIN_STREAK -> {
                    p.vx = -30f + windX
                }
                PhysicalParticleType.MIST_PUFF -> {
                    p.vx += curlX * 0.4f * safeDt
                    p.vy += curlY * 0.4f * safeDt
                }
                else -> {
                    p.vx += (curlX * 0.8f + windX * 0.5f) * safeDt
                    p.vy += (curlY * 0.8f + windY * 0.5f) * safeDt
                }
            }

            // Interactive Touch Force Influence
            if (touchX >= 0f && touchY >= 0f && touchForce > 0f) {
                val dx = p.x - touchX
                val dy = p.y - touchY
                val distSq = dx * dx + dy * dy
                val maxDistSq = touchRadius * touchRadius

                if (distSq < maxDistSq && distSq > 4f) {
                    val dist = sqrt(distSq)
                    val normX = dx / dist
                    val normY = dy / dist
                    // Smooth quadratic falloff
                    val factor = (1f - dist / touchRadius)
                    val falloff = factor * factor
                    val strength = touchForce * falloff * 550f

                    if (touchRepel) {
                        // Push away with momentum
                        p.vx += normX * strength * safeDt / p.mass
                        p.vy += normY * strength * safeDt / p.mass
                    } else {
                        // Gravitational / vortex pull
                        val tangentX = -normY
                        val tangentY = normX
                        p.vx += (-normX * 0.7f + tangentX * 0.8f) * strength * safeDt / p.mass
                        p.vy += (-normY * 0.7f + tangentY * 0.8f) * strength * safeDt / p.mass
                    }
                }
            }

            // Apply friction & drag
            p.vx *= p.drag
            p.vy *= p.drag

            // Integrate velocity into position
            p.x += p.vx * safeDt
            p.y += p.vy * safeDt

            // Boundaries & Respawn handling
            when (p.type) {
                PhysicalParticleType.RAIN_STREAK -> {
                    if (p.y > height + 20f || p.x < -120f || p.x > width + 120f) {
                        initParticle(p, width, height, isInitial = false)
                    }
                }
                PhysicalParticleType.FALLING_LEAF -> {
                    if (p.y > height + 30f) {
                        initParticle(p, width, height, isInitial = false)
                    }
                    if (p.x < -50f) p.x = width + 40f
                    else if (p.x > width + 50f) p.x = -40f
                }
                PhysicalParticleType.FIRE_EMBER -> {
                    if (p.y < -30f || p.x < -40f || p.x > width + 40f) {
                        initParticle(p, width, height, isInitial = false)
                    }
                }
                PhysicalParticleType.WATER_DROPLET -> {
                    if (p.y < -20f || p.x < -30f || p.x > width + 30f) {
                        initParticle(p, width, height, isInitial = false)
                    }
                }
                else -> {
                    // Soft wrapping for celestial/cinematic orbs
                    if (p.x < -80f) p.x = width + 70f
                    else if (p.x > width + 80f) p.x = -70f
                    if (p.y < -80f) p.y = height + 70f
                    else if (p.y > height + 80f) p.y = -70f
                }
            }
        }
    }

    /**
     * Renders all active particles onto the Canvas.
     */
    fun render(canvas: Canvas, parallaxOffsetX: Float = 0f, parallaxOffsetY: Float = 0f) {
        for (i in 0 until maxParticles) {
            val p = particles[i]
            if (!p.isAlive) continue

            // Calculate depth-adjusted position
            val drawX = p.x + parallaxOffsetX * p.z
            val drawY = p.y + parallaxOffsetY * p.z
            val currentSize = p.baseSize * p.z

            when (p.type) {
                PhysicalParticleType.RAIN_STREAK -> {
                    // Draw velocity-aligned sleek rain streak
                    particlePaint.color = p.color
                    particlePaint.strokeWidth = currentSize
                    val streakLen = (p.vy * 0.045f).coerceIn(16f, 50f)
                    canvas.drawLine(drawX, drawY, drawX - 6f, drawY + streakLen, particlePaint)
                }
                PhysicalParticleType.FALLING_LEAF -> {
                    // Draw 3D-angled fluttering leaf
                    canvas.save()
                    canvas.translate(drawX, drawY)
                    canvas.rotate(p.rotation)
                    val wobbleStretch = cos(p.wobblePhase) * 0.4f + 0.8f
                    canvas.scale(wobbleStretch, 1f)

                    particlePaint.color = p.color
                    leafPath.reset()
                    val s = currentSize
                    leafPath.moveTo(0f, -s)
                    leafPath.quadTo(s * 0.8f, 0f, 0f, s)
                    leafPath.quadTo(-s * 0.8f, 0f, 0f, -s)
                    canvas.drawPath(leafPath, particlePaint)
                    canvas.restore()
                }
                PhysicalParticleType.FIRE_EMBER -> {
                    // Soft glowing core with halo
                    particlePaint.color = p.color
                    canvas.drawCircle(drawX, drawY, currentSize, particlePaint)
                }
                PhysicalParticleType.CINEMATIC_ORB, PhysicalParticleType.LIQUID_BLOB -> {
                    // Soft bokeh orb
                    particlePaint.color = p.color
                    canvas.drawCircle(drawX, drawY, currentSize, particlePaint)
                }
                PhysicalParticleType.COSMIC_STAR -> {
                    // Twinkling starlight
                    val twinkle = sin(p.wobblePhase) * 0.3f + 0.7f
                    val a = (Color.alpha(p.color) * twinkle).toInt().coerceIn(20, 255)
                    particlePaint.color = Color.argb(a, Color.red(p.color), Color.green(p.color), Color.blue(p.color))
                    canvas.drawCircle(drawX, drawY, currentSize * twinkle, particlePaint)
                }
                else -> {
                    particlePaint.color = p.color
                    canvas.drawCircle(drawX, drawY, currentSize, particlePaint)
                }
            }
        }
    }
}
