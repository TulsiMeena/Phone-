package com.example.wallpaper.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * High-performance, cinematic interactive ocean fish engine.
 * Spawns realistic flying fish that leap out of the ocean when the user taps
 * either the Android Home Screen or the in-app interactive preview.
 *
 * Implements:
 * - Parabolic Bezier trajectory physics with gravity and natural tilt
 * - Outstretched translucent gliding wings with sinusoidal fluttering
 * - Dynamic emergence: adapts trajectory if tapped near top (sky) or ocean
 * - Multi-stage realistic water splashes: exit splash, airborne droplets, dive splash, and expanding concentric ripples
 * - Randomized fish species (Tropical Flying Fish, Golden Dorado, Azure Glider, Cobalt Ray)
 * - Object pooling & zero memory allocations during rendering for smooth 60 FPS
 */
class InteractiveFishEngine {

    enum class FishSpecies(
        val displayName: String,
        val dorsalColor: Int,
        val bellyColor: Int,
        val wingColor: Int,
        val wingBorderColor: Int,
        val eyeColor: Int
    ) {
        EXOCOETUS_VOLITANS(
            displayName = "Tropical Flying Fish",
            dorsalColor = Color.rgb(20, 90, 180),      // Shimmering sapphire blue
            bellyColor = Color.rgb(230, 242, 255),     // Pearlescent silver-white
            wingColor = Color.argb(190, 110, 210, 255),// Translucent cyan wing
            wingBorderColor = Color.rgb(240, 250, 255),
            eyeColor = Color.rgb(255, 230, 80)
        ),
        GOLDEN_DORADO(
            displayName = "Golden Glider",
            dorsalColor = Color.rgb(210, 140, 20),
            bellyColor = Color.rgb(255, 245, 210),
            wingColor = Color.argb(190, 255, 200, 60),
            wingBorderColor = Color.rgb(255, 255, 220),
            eyeColor = Color.rgb(255, 100, 50)
        ),
        AZURE_COBALT(
            displayName = "Azure Wing",
            dorsalColor = Color.rgb(10, 50, 140),
            bellyColor = Color.rgb(215, 235, 255),
            wingColor = Color.argb(195, 70, 170, 245),
            wingBorderColor = Color.rgb(220, 245, 255),
            eyeColor = Color.rgb(120, 240, 255)
        ),
        EMERALD_REEF(
            displayName = "Emerald Fin",
            dorsalColor = Color.rgb(15, 130, 110),
            bellyColor = Color.rgb(225, 255, 245),
            wingColor = Color.argb(185, 80, 235, 190),
            wingBorderColor = Color.rgb(240, 255, 250),
            eyeColor = Color.rgb(255, 210, 70)
        )
    }

    data class WaterDroplet(
        var x: Float = 0f,
        var y: Float = 0f,
        var vx: Float = 0f,
        var vy: Float = 0f,
        var radius: Float = 2f,
        var alpha: Float = 1f,
        var color: Int = Color.WHITE
    )

    data class WaterRipple(
        var x: Float = 0f,
        var y: Float = 0f,
        var currentRadius: Float = 0f,
        var maxRadius: Float = 40f,
        var alpha: Float = 1f,
        var strokeWidth: Float = 3f
    )

    class FishInstance {
        var id: Long = 0L
        var species: FishSpecies = FishSpecies.EXOCOETUS_VOLITANS
        var startX: Float = 0f
        var startY: Float = 0f
        var peakX: Float = 0f
        var peakY: Float = 0f
        var endX: Float = 0f
        var endY: Float = 0f
        var scale: Float = 1.0f
        var durationSec: Float = 1.8f
        var elapsedSec: Float = 0f
        var isAlive: Boolean = false
        var wingFlapSpeed: Float = 18f
        var splashExitSpawned: Boolean = false
        var splashEnterSpawned: Boolean = false
        var lastX: Float = 0f
        var lastY: Float = 0f
        var headingDeg: Float = 0f
    }

    // Maximum simultaneous fish to ensure pristine 60fps performance on any Android phone
    private val maxConcurrentFish = 6
    private val activeFish = CopyOnWriteArrayList<FishInstance>()
    private val fishPool = Array(maxConcurrentFish) { FishInstance() }

    // Particles & ripples
    private val droplets = ArrayList<WaterDroplet>(120)
    private val ripples = ArrayList<WaterRipple>(30)

    // Reusable paint and path objects to prevent GC churn
    private val fishBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val fishBellyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val wingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val wingBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val eyePupilPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.BLACK
    }
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(180, 255, 255, 255)
    }
    private val dropletPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.argb(200, 220, 245, 255)
    }
    private val splashFoamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(220, 255, 255, 255)
    }

    // Reusable paths for fish silhouette & fins
    private val bodyPath = Path()
    private val bellyPath = Path()
    private val wingLeftPath = Path()
    private val wingRightPath = Path()
    private val tailPath = Path()
    private val dorsalFinPath = Path()

    private var nextFishId = 1L
    private val random = Random(System.currentTimeMillis())

    /**
     * Spawns an animated fish when tapped at (tapX, tapY).
     * Automatically adjusts trajectory whether tapped in the sky or deep ocean.
     */
    fun spawnFish(tapX: Float, tapY: Float, screenWidth: Float, screenHeight: Float, intensityMultiplier: Float = 1.0f): Boolean {
        // Find an unused or oldest fish slot
        val fish = fishPool.firstOrNull { !it.isAlive } ?: fishPool.minByOrNull { it.elapsedSec } ?: return false

        val w = if (screenWidth <= 0f) 1080f else screenWidth
        val h = if (screenHeight <= 0f) 1920f else screenHeight

        val oceanHorizonY = h * 0.46f // Ocean horizon line from 9:16 video composition

        fish.id = nextFishId++
        fish.species = FishSpecies.entries[random.nextInt(FishSpecies.entries.size)]
        fish.scale = (0.85f + random.nextFloat() * 0.45f) * (0.8f + intensityMultiplier * 0.2f)
        fish.durationSec = (1.5f + random.nextFloat() * 0.6f) / intensityMultiplier.coerceIn(0.7f, 1.4f)
        fish.elapsedSec = 0f
        fish.isAlive = true
        fish.splashExitSpawned = false
        fish.splashEnterSpawned = false
        fish.wingFlapSpeed = 16f + random.nextFloat() * 10f

        val goRight = if (tapX < w * 0.4f) true else if (tapX > w * 0.6f) false else random.nextBoolean()
        val horizontalSpan = (w * (0.35f + random.nextFloat() * 0.30f)) * (if (goRight) 1f else -1f)

        if (tapY < oceanHorizonY) {
            // User tapped in the sky / upper area:
            // Fish emerges from the ocean surface horizon below, leaps up into the tapped sky zone,
            // glides horizontally with wings extended, and gracefully falls back into the ocean.
            fish.startX = (tapX - horizontalSpan * 0.5f).coerceIn(40f, w - 40f)
            fish.startY = oceanHorizonY + (h * 0.05f) + random.nextFloat() * (h * 0.15f)

            fish.peakX = tapX
            fish.peakY = tapY.coerceIn(h * 0.12f, oceanHorizonY - 40f)

            fish.endX = (fish.peakX + horizontalSpan * 0.5f).coerceIn(40f, w - 40f)
            fish.endY = fish.startY + (random.nextFloat() * 60f - 20f)
        } else {
            // User tapped in the ocean area:
            // Fish emerges directly near the tapped location, leaps upward in a graceful arch,
            // displays airborne flight with wings out, and re-enters the ocean water.
            fish.startX = tapX + (random.nextFloat() * 60f - 30f)
            fish.startY = tapY

            val jumpElevation = (h * (0.22f + random.nextFloat() * 0.18f)).coerceAtLeast(220f)
            fish.peakY = (fish.startY - jumpElevation).coerceAtLeast(h * 0.10f)
            fish.peakX = (fish.startX + horizontalSpan * 0.5f).coerceIn(50f, w - 50f)

            fish.endX = (fish.startX + horizontalSpan).coerceIn(40f, w - 40f)
            fish.endY = fish.startY + (random.nextFloat() * 80f - 40f).coerceAtMost(h - 50f)
        }

        fish.lastX = fish.startX
        fish.lastY = fish.startY
        fish.headingDeg = if (goRight) -30f else -150f

        if (!activeFish.contains(fish)) {
            activeFish.add(fish)
        }

        // Spawn initial launch splash immediately
        spawnWaterSplash(fish.startX, fish.startY, isExit = true, scale = fish.scale)
        fish.splashExitSpawned = true

        return true
    }

    /**
     * Creates water splashes and expanding ripples at the surface.
     */
    private fun spawnWaterSplash(x: Float, y: Float, isExit: Boolean, scale: Float) {
        // Spawn 2-3 concentric surface ripple rings
        val rippleCount = 2 + random.nextInt(2)
        for (i in 0 until rippleCount) {
            ripples.add(
                WaterRipple(
                    x = x + (random.nextFloat() * 16f - 8f),
                    y = y + (random.nextFloat() * 10f - 5f),
                    currentRadius = 4f + i * 8f,
                    maxRadius = (45f + random.nextFloat() * 40f) * scale,
                    alpha = 0.95f,
                    strokeWidth = 3f + random.nextFloat() * 2f
                )
            )
        }

        // Spawn airborne sparkling water droplets and white foam spray
        val dropletCount = (14 + random.nextInt(12))
        for (i in 0 until dropletCount) {
            val angleRad = Math.toRadians((if (isExit) -90.0 else -90.0) + (random.nextDouble() * 120.0 - 60.0))
            val speed = (180f + random.nextFloat() * 280f) * scale
            val vx = (cos(angleRad) * speed).toFloat()
            val vy = (sin(angleRad) * speed).toFloat()

            droplets.add(
                WaterDroplet(
                    x = x + (random.nextFloat() * 14f - 7f),
                    y = y + (random.nextFloat() * 8f - 4f),
                    vx = vx,
                    vy = vy,
                    radius = (2.5f + random.nextFloat() * 3.5f) * scale,
                    alpha = 1.0f,
                    color = if (random.nextBoolean()) Color.WHITE else Color.rgb(210, 240, 255)
                )
            )
        }
    }

    /**
     * Updates physics simulations for all active fish, droplets, and ripples.
     */
    fun update(dtSec: Float, screenWidth: Float, screenHeight: Float) {
        val dt = dtSec.coerceIn(0.001f, 0.05f)

        // Update active fish
        val iterator = activeFish.iterator()
        while (iterator.hasNext()) {
            val fish = iterator.next()
            if (!fish.isAlive) {
                activeFish.remove(fish)
                continue
            }

            fish.elapsedSec += dt
            val progress = (fish.elapsedSec / fish.durationSec).coerceIn(0f, 1f)

            // Quadratic Bezier interpolation for physical gravity arc
            // B(t) = (1-t)^2 * P0 + 2(1-t)t * P1 + t^2 * P2
            val oneMinusT = 1f - progress
            val currentX = oneMinusT * oneMinusT * fish.startX + 2f * oneMinusT * progress * fish.peakX + progress * progress * fish.endX
            val currentY = oneMinusT * oneMinusT * fish.startY + 2f * oneMinusT * progress * fish.peakY + progress * progress * fish.endY

            // Instantaneous tangent velocity for natural orientation
            val vx = 2f * oneMinusT * (fish.peakX - fish.startX) + 2f * progress * (fish.endX - fish.peakX)
            val vy = 2f * oneMinusT * (fish.peakY - fish.startY) + 2f * progress * (fish.endY - fish.peakY)

            fish.headingDeg = Math.toDegrees(atan2(vy.toDouble(), vx.toDouble())).toFloat()
            fish.lastX = currentX
            fish.lastY = currentY

            // Spawn subtle airborne water droplets shedding from the fish
            if (progress in 0.15f..0.80f && random.nextFloat() < 0.25f) {
                droplets.add(
                    WaterDroplet(
                        x = currentX + (random.nextFloat() * 8f - 4f),
                        y = currentY + (random.nextFloat() * 8f - 4f),
                        vx = -vx * 0.1f + (random.nextFloat() * 30f - 15f),
                        vy = 40f + random.nextFloat() * 30f,
                        radius = 2.0f * fish.scale,
                        alpha = 0.85f,
                        color = Color.argb(200, 235, 248, 255)
                    )
                )
            }

            // Spawn re-entry splash right as fish hits the water
            if (progress >= 0.90f && !fish.splashEnterSpawned) {
                spawnWaterSplash(fish.endX, fish.endY, isExit = false, scale = fish.scale * 1.15f)
                fish.splashEnterSpawned = true
            }

            if (progress >= 1.0f) {
                fish.isAlive = false
                activeFish.remove(fish)
            }
        }

        // Update droplets physics (gravity + velocity + alpha decay)
        val dropletIterator = droplets.iterator()
        val gravity = 680f // downward gravity acceleration px/s^2
        while (dropletIterator.hasNext()) {
            val d = dropletIterator.next()
            d.x += d.vx * dt
            d.y += d.vy * dt
            d.vy += gravity * dt
            d.alpha -= dt * 1.35f
            if (d.alpha <= 0f || d.y > screenHeight + 50f) {
                dropletIterator.remove()
            }
        }

        // Update ripple rings (expansion + alpha decay)
        val rippleIterator = ripples.iterator()
        while (rippleIterator.hasNext()) {
            val r = rippleIterator.next()
            r.currentRadius += 55f * dt
            r.alpha -= dt * 1.1f
            if (r.alpha <= 0f || r.currentRadius >= r.maxRadius) {
                rippleIterator.remove()
            }
        }
    }

    /**
     * Renders the interactive fish layer onto any Canvas (WallpaperService Surface or Compose Preview).
     */
    fun draw(canvas: Canvas, screenWidth: Float, screenHeight: Float) {
        if (activeFish.isEmpty() && droplets.isEmpty() && ripples.isEmpty()) {
            return
        }

        // 1. Draw water ripple rings expanding on the ocean surface
        for (r in ripples) {
            ripplePaint.alpha = (r.alpha * 200).toInt().coerceIn(0, 255)
            ripplePaint.strokeWidth = r.strokeWidth * (r.alpha)
            // Draw oval to match 3D ocean perspective
            canvas.save()
            canvas.translate(r.x, r.y)
            canvas.scale(1.0f, 0.42f) // Perspective foreshortening
            canvas.drawCircle(0f, 0f, r.currentRadius, ripplePaint)
            canvas.restore()
        }

        // 2. Draw water splashes and airborne droplets
        for (d in droplets) {
            dropletPaint.color = d.color
            dropletPaint.alpha = (d.alpha * 240).toInt().coerceIn(0, 255)
            canvas.drawCircle(d.x, d.y, d.radius, dropletPaint)
        }

        // 3. Draw active jumping fish
        for (fish in activeFish) {
            if (!fish.isAlive) continue
            drawSingleFish(canvas, fish)
        }
    }

    private fun drawSingleFish(canvas: Canvas, fish: FishInstance) {
        val progress = (fish.elapsedSec / fish.durationSec).coerceIn(0f, 1f)
        val oneMinusT = 1f - progress
        val x = oneMinusT * oneMinusT * fish.startX + 2f * oneMinusT * progress * fish.peakX + progress * progress * fish.endX
        val y = oneMinusT * oneMinusT * fish.startY + 2f * oneMinusT * progress * fish.peakY + progress * progress * fish.endY

        val species = fish.species
        val s = fish.scale

        canvas.save()
        canvas.translate(x, y)
        canvas.rotate(fish.headingDeg)
        canvas.scale(s, s)

        // Flying fish flap their outstretched pectoral fins (wings) rapidly in mid-air
        val flapCycle = sin(fish.elapsedSec * fish.wingFlapSpeed)
        val wingTilt = flapCycle * 14f

        // 1. Caudal fin (Tail)
        tailPath.reset()
        val tailWaggle = sin(fish.elapsedSec * 24f) * 6f
        tailPath.moveTo(-52f, 0f)
        tailPath.lineTo(-76f, -18f + tailWaggle)
        tailPath.quadTo(-65f, 0f, -76f, 18f + tailWaggle)
        tailPath.close()
        fishBodyPaint.color = species.dorsalColor
        canvas.drawPath(tailPath, fishBodyPaint)

        // 2. Lower Belly (Silvery pearlescent underside)
        bellyPath.reset()
        bellyPath.moveTo(48f, 0f)
        bellyPath.cubicTo(20f, 14f, -25f, 12f, -50f, 0f)
        bellyPath.lineTo(48f, 0f)
        bellyPath.close()
        fishBellyPaint.color = species.bellyColor
        canvas.drawPath(bellyPath, fishBellyPaint)

        // 3. Upper Dorsal Body (Streamlined torpedo body)
        bodyPath.reset()
        bodyPath.moveTo(52f, 0f) // snout
        bodyPath.cubicTo(25f, -16f, -22f, -15f, -50f, 0f)
        bodyPath.lineTo(48f, 0f)
        bodyPath.close()
        fishBodyPaint.color = species.dorsalColor
        canvas.drawPath(bodyPath, fishBodyPaint)

        // 4. Dorsal fin
        dorsalFinPath.reset()
        dorsalFinPath.moveTo(-15f, -14f)
        dorsalFinPath.lineTo(-28f, -26f)
        dorsalFinPath.lineTo(-32f, -12f)
        dorsalFinPath.close()
        canvas.drawPath(dorsalFinPath, fishBodyPaint)

        // 5. Outstretched Pectoral Gliding Wings (Iconic flying fish wings)
        // Upper wing
        canvas.save()
        canvas.translate(8f, -8f)
        canvas.rotate(-35f + wingTilt)
        wingLeftPath.reset()
        wingLeftPath.moveTo(0f, 0f)
        wingLeftPath.cubicTo(15f, -38f, 35f, -65f, 50f, -80f)
        wingLeftPath.cubicTo(32f, -62f, 12f, -42f, -8f, -18f)
        wingLeftPath.close()

        wingPaint.color = species.wingColor
        canvas.drawPath(wingLeftPath, wingPaint)
        wingBorderPaint.color = species.wingBorderColor
        canvas.drawPath(wingLeftPath, wingBorderPaint)
        canvas.restore()

        // Lower wing (in perspective)
        canvas.save()
        canvas.translate(10f, 6f)
        canvas.rotate(22f - wingTilt * 0.8f)
        wingRightPath.reset()
        wingRightPath.moveTo(0f, 0f)
        wingRightPath.cubicTo(14f, 28f, 32f, 52f, 44f, 65f)
        wingRightPath.cubicTo(28f, 50f, 10f, 32f, -6f, 14f)
        wingRightPath.close()

        wingPaint.color = species.wingColor
        canvas.drawPath(wingRightPath, wingPaint)
        wingBorderPaint.color = species.wingBorderColor
        canvas.drawPath(wingRightPath, wingBorderPaint)
        canvas.restore()

        // 6. Pearlescent scale shine highlight
        canvas.drawOval(5f, -6f, 30f, -1f, highlightPaint)

        // 7. Eye
        eyePaint.color = species.eyeColor
        canvas.drawCircle(36f, -3f, 4.2f, eyePaint)
        canvas.drawCircle(37f, -3f, 2.2f, eyePupilPaint)
        canvas.drawCircle(38f, -4f, 1.0f, highlightPaint) // Glint in the eye

        canvas.restore()
    }

    /**
     * Checks whether there are active animations that require rendering a frame.
     */
    fun hasActiveEffects(): Boolean {
        return activeFish.isNotEmpty() || droplets.isNotEmpty() || ripples.isNotEmpty()
    }

    fun clear() {
        for (f in fishPool) {
            f.isAlive = false
        }
        activeFish.clear()
        droplets.clear()
        ripples.clear()
    }
}
