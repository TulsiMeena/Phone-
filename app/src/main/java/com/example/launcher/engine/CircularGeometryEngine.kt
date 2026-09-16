package com.example.launcher.engine

import com.example.launcher.model.AppLauncherItem
import com.example.launcher.model.LauncherLayoutMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt

data class NodeLayoutState(
    val item: AppLauncherItem,
    val x: Float,
    val y: Float,
    val z: Float = 0f, // -1f (deep background) to +1f (foreground)
    val scale: Float = 1f,
    val alpha: Float = 1f,
    val rotation: Float = 0f,
    val isFocused: Boolean = false,
    val ringIndex: Int = 0
)

object CircularGeometryEngine {

    private const val TWO_PI = (2 * PI).toFloat()

    fun calculateLayout(
        items: List<AppLauncherItem>,
        mode: LauncherLayoutMode,
        rotationDeg: Float,
        orbitRadius: Float,
        centerX: Float,
        centerY: Float,
        timeSec: Float = 0f,
        touchX: Float = -1f,
        touchY: Float = -1f
    ): List<NodeLayoutState> {
        if (items.isEmpty()) return emptyList()

        val count = items.size
        val rotationRad = Math.toRadians(rotationDeg.toDouble()).toFloat()

        val rawNodes = when (mode) {
            LauncherLayoutMode.CIRCULAR_RING -> calculateCircularRing(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.SPHERE_3D -> calculateSphere3D(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.SPIRAL -> calculateSpiral(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.ARC -> calculateArc(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.WHEEL -> calculateWheel(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.ORBIT -> calculateOrbit(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.WAVE -> calculateWave(items, rotationRad, orbitRadius, centerX, centerY, timeSec)
            LauncherLayoutMode.HEXAGON -> calculateHexagon(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.FLOATING -> calculateFloating(items, rotationRad, orbitRadius, centerX, centerY, timeSec)
            LauncherLayoutMode.CAROUSEL_3D -> calculateCarousel3D(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.CENTER_FOCUS -> calculateCenterFocus(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.GALAXY -> calculateGalaxy(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.DIAMOND_GRID -> calculateDiamondGrid(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.PERSPECTIVE_3D -> calculatePerspective3D(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.PLANET_ORBIT -> calculatePlanetOrbit(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.FLUID_FLOW -> calculateFluidFlow(items, rotationRad, orbitRadius, centerX, centerY, timeSec)
            LauncherLayoutMode.DNA_CURVE -> calculateDnaCurve(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.SUNBURST -> calculateSunburst(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.DOUBLE_RING -> calculateDoubleRing(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.INFINITY_FLOW -> calculateInfinityFlow(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.ATOMIC_ORBIT -> calculateAtomicOrbit(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.RANDOM_DYNAMIC -> calculateRandomDynamic(items, rotationRad, orbitRadius, centerX, centerY, timeSec)
            LauncherLayoutMode.CUBE_3D -> calculateCube3D(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.GALAXY_SPIRAL -> calculateGalaxySpiral(items, rotationRad, orbitRadius, centerX, centerY)
            LauncherLayoutMode.MAGNETIC_CIRCLE -> calculateMagneticCircle(items, rotationRad, orbitRadius, centerX, centerY, touchX, touchY)
        }

        // Apply dynamic harmonic breathing, floating wave, and alive 3D motion to all app nodes
        return rawNodes.mapIndexed { i, node ->
            val phase = timeSec * 2.2f + (i * 0.65f)
            val floatX = cos(phase) * 3.5f
            val floatY = sin(phase * 1.18f) * 4.8f
            val breatheScale = 1f + 0.035f * sin(phase * 1.35f)
            node.copy(
                x = node.x + floatX,
                y = node.y + floatY,
                scale = (node.scale * breatheScale).coerceIn(0.45f, 1.6f)
            )
        }.sortedBy { it.z } // Ensure proper 3D depth-sorting so closest items render on top
    }

    // 1. CIRCULAR RING
    private fun calculateCircularRing(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        return items.mapIndexed { i, item ->
            val angle = rotationRad + (i * step)
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            // Focused if near the 12 o'clock or right position
            val normalizedAngle = ((angle % TWO_PI) + TWO_PI) % TWO_PI
            val isFocused = abs(normalizedAngle - (3 * PI / 2).toFloat()) < 0.25f || abs(normalizedAngle) < 0.25f
            NodeLayoutState(item, x, y, z = 0f, scale = if (isFocused) 1.18f else 1f, isFocused = isFocused)
        }
    }

    // 2. 3D SPHERE (Fibonacci Spherical Projection)
    private fun calculateSphere3D(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val n = items.size
        val goldenRatio = (1 + sqrt(5.0)).toFloat() / 2f
        return items.mapIndexed { i, item ->
            val theta = (2 * PI * i / goldenRatio).toFloat() + rotationRad
            val phi = Math.acos(1.0 - 2.0 * (i + 0.5) / n).toFloat()
            val sx = sin(phi) * cos(theta)
            val sy = cos(phi)
            val sz = sin(phi) * sin(theta) // depth

            val x = cx + sx * r
            val y = cy + sy * r
            val depthScale = 0.65f + 0.45f * ((sz + 1f) / 2f)
            val alpha = 0.35f + 0.65f * ((sz + 1f) / 2f)
            NodeLayoutState(item, x, y, z = sz, scale = depthScale, alpha = alpha, isFocused = sz > 0.85f)
        }
    }

    // 3. SPIRAL
    private fun calculateSpiral(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val n = items.size
        return items.mapIndexed { i, item ->
            val progress = (i + 1f) / n
            val curR = r * (0.28f + 0.76f * progress)
            val angle = rotationRad + (i * 0.72f)
            val x = cx + curR * cos(angle)
            val y = cy + curR * sin(angle)
            val scale = 0.75f + 0.35f * progress
            NodeLayoutState(item, x, y, z = progress, scale = scale)
        }
    }

    // 4. ARC (Thumb Reachability)
    private fun calculateArc(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val arcSpan = PI.toFloat() * 1.15f
        val startAngle = -arcSpan / 2f
        val step = arcSpan / (items.size.coerceAtLeast(2) - 1)
        val arcR = r * 1.35f
        return items.mapIndexed { i, item ->
            val angle = startAngle + (i * step) + (rotationRad * 0.4f)
            val x = (cx + arcR * 0.75f) + arcR * cos(angle)
            val y = cy + arcR * sin(angle)
            val isFocused = abs(angle) < 0.2f
            NodeLayoutState(item, x, y, z = 0f, scale = if (isFocused) 1.2f else 0.95f, isFocused = isFocused)
        }
    }

    // 5. WHEEL (Ferris Wheel Vertical)
    private fun calculateWheel(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        return items.mapIndexed { i, item ->
            val angle = rotationRad + (i * step)
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            NodeLayoutState(item, x, y, z = 0f, scale = 1.0f, rotation = 0f)
        }
    }

    // 6. ORBIT (Tilted Planetary Ellipse)
    private fun calculateOrbit(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        return items.mapIndexed { i, item ->
            val angle = rotationRad + (i * step)
            val ex = r * cos(angle)
            val ey = (r * 0.42f) * sin(angle)
            val sz = sin(angle) // depth
            val x = cx + ex
            val y = cy + ey
            val scale = 0.7f + 0.4f * ((sz + 1f) / 2f)
            val alpha = 0.4f + 0.6f * ((sz + 1f) / 2f)
            NodeLayoutState(item, x, y, z = sz, scale = scale, alpha = alpha, isFocused = sz > 0.85f)
        }
    }

    // 7. WAVE (Undulating Sine Stream)
    private fun calculateWave(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float,
        timeSec: Float
    ): List<NodeLayoutState> {
        val n = items.size
        val spacing = (r * 2.2f) / n.coerceAtLeast(1)
        val startX = cx - (r * 1.1f)
        return items.mapIndexed { i, item ->
            val x = startX + (i * spacing)
            val wavePhase = (x / (r * 0.5f)) + rotationRad + (timeSec * 1.2f)
            val y = cy + (r * 0.45f) * sin(wavePhase)
            NodeLayoutState(item, x, y, z = 0f, scale = 1.0f)
        }
    }

    // 8. HEXAGON (Isometric Honeycomb Lattice)
    private fun calculateHexagon(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val ringR = r * 0.55f
        return items.mapIndexed { i, item ->
            val (x, y, ring) = when {
                i == 0 -> Triple(cx, cy, 0)
                i in 1..6 -> {
                    val angle = rotationRad + ((i - 1) * (TWO_PI / 6))
                    Triple(cx + ringR * cos(angle), cy + ringR * sin(angle), 1)
                }
                i in 7..18 -> {
                    val angle = -rotationRad + ((i - 7) * (TWO_PI / 12))
                    Triple(cx + (ringR * 1.8f) * cos(angle), cy + (ringR * 1.8f) * sin(angle), 2)
                }
                else -> {
                    val angle = rotationRad + ((i - 19) * (TWO_PI / (items.size - 18)))
                    Triple(cx + (ringR * 2.6f) * cos(angle), cy + (ringR * 2.6f) * sin(angle), 3)
                }
            }
            NodeLayoutState(item, x, y, z = 0f, scale = if (ring == 0) 1.25f else 1.0f, ringIndex = ring, isFocused = ring == 0)
        }
    }

    // 9. FLOATING (Anti-Drift Bubbles)
    private fun calculateFloating(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float,
        timeSec: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        return items.mapIndexed { i, item ->
            val baseAngle = rotationRad + (i * step)
            val organicRadius = r * (0.55f + 0.42f * sin(timeSec * 0.8f + i * 1.7f).let { (it + 1f) / 2f })
            val driftX = sin(timeSec * 1.5f + i) * 12f
            val driftY = cos(timeSec * 1.2f + i) * 12f
            val x = cx + organicRadius * cos(baseAngle) + driftX
            val y = cy + organicRadius * sin(baseAngle) + driftY
            NodeLayoutState(item, x, y, z = 0f, scale = 0.95f + 0.15f * sin(timeSec + i))
        }
    }

    // 10. 3D CAROUSEL (Cylindrical Depth)
    private fun calculateCarousel3D(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        return items.mapIndexed { i, item ->
            val angle = rotationRad + (i * step)
            val sx = sin(angle)
            val sz = cos(angle) // depth
            val x = cx + r * sx
            val y = cy + (sz * 18f)
            val scale = 0.65f + 0.45f * ((sz + 1f) / 2f)
            val alpha = 0.35f + 0.65f * ((sz + 1f) / 2f)
            NodeLayoutState(item, x, y, z = sz, scale = scale, alpha = alpha, isFocused = sz > 0.88f)
        }
    }

    // 11. CENTER FOCUS
    private fun calculateCenterFocus(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        // Find item whose angle is closest to 0
        var closestIdx = 0
        var minDiff = Float.MAX_VALUE
        items.forEachIndexed { i, _ ->
            val angle = ((rotationRad + (i * step)) % TWO_PI + TWO_PI) % TWO_PI
            val diff = abs(angle - (3 * PI / 2).toFloat())
            if (diff < minDiff) {
                minDiff = diff
                closestIdx = i
            }
        }

        return items.mapIndexed { i, item ->
            if (i == closestIdx) {
                NodeLayoutState(item, cx, cy, z = 1f, scale = 1.35f, isFocused = true)
            } else {
                val angle = rotationRad + (i * step)
                val x = cx + r * cos(angle)
                val y = cy + r * sin(angle)
                NodeLayoutState(item, x, y, z = 0f, scale = 0.9f)
            }
        }
    }

    // 12. GALAXY (3-Armed Cosmic Nebula)
    private fun calculateGalaxy(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        return items.mapIndexed { i, item ->
            val arm = i % 3
            val progress = (i + 1f) / items.size
            val dist = r * (0.22f + 0.78f * progress)
            val angle = rotationRad + (arm * (TWO_PI / 3f)) + (ln(1f + progress * 2.5f) * 3.2f)
            val x = cx + dist * cos(angle)
            val y = cy + dist * sin(angle)
            NodeLayoutState(item, x, y, z = progress, scale = 0.85f + 0.3f * progress)
        }
    }

    // 13. DIAMOND GRID (Isometric Diamond)
    private fun calculateDiamondGrid(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val cols = 4
        val spacing = (r * 1.6f) / cols
        return items.mapIndexed { i, item ->
            val row = i / cols - 1.5f
            val col = (i % cols) - 1.5f
            // 45 degree rotation
            val isoX = (col - row) * spacing * 0.7f
            val isoY = (col + row) * spacing * 0.45f
            val rotX = isoX * cos(rotationRad * 0.2f) - isoY * sin(rotationRad * 0.2f)
            val rotY = isoX * sin(rotationRad * 0.2f) + isoY * cos(rotationRad * 0.2f)
            NodeLayoutState(item, cx + rotX, cy + rotY, z = 0f, scale = 0.95f)
        }
    }

    // 14. 3D PERSPECTIVE (Warp Tunnel Corridor)
    private fun calculatePerspective3D(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val n = items.size
        return items.mapIndexed { i, item ->
            val zNorm = ((i + rotationRad * 1.5f) % n + n) % n / n.toFloat() // 0 to 1
            val tunnelR = r * (0.2f + 0.85f * zNorm)
            val angle = i * 0.85f
            val x = cx + tunnelR * cos(angle)
            val y = cy + tunnelR * sin(angle)
            val scale = 0.5f + 0.7f * zNorm
            val alpha = 0.25f + 0.75f * zNorm
            NodeLayoutState(item, x, y, z = zNorm, scale = scale, alpha = alpha, isFocused = zNorm > 0.9f)
        }
    }

    // 15. PLANET ORBIT (Concentric Solar Tiers)
    private fun calculatePlanetOrbit(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        return items.mapIndexed { i, item ->
            val tier = when {
                i < 3 -> 0
                i < 9 -> 1
                else -> 2
            }
            val (radius, speed, countInTier) = when (tier) {
                0 -> Triple(r * 0.42f, 1.2f, 3)
                1 -> Triple(r * 0.72f, 0.7f, 6)
                else -> Triple(r * 1.05f, 0.4f, items.size - 9)
            }
            val offsetInTier = when (tier) {
                0 -> i
                1 -> i - 3
                else -> i - 9
            }
            val angle = (rotationRad * speed) + (offsetInTier * (TWO_PI / countInTier.coerceAtLeast(1)))
            val x = cx + radius * cos(angle)
            val y = cy + radius * sin(angle)
            NodeLayoutState(item, x, y, z = 0f, scale = when (tier) { 0 -> 1.15f; 1 -> 1.0f; else -> 0.88f }, ringIndex = tier)
        }
    }

    // 16. FLUID FLOW (Lissajous Stream)
    private fun calculateFluidFlow(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float,
        timeSec: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        return items.mapIndexed { i, item ->
            val t = rotationRad + (i * step) + (timeSec * 0.3f)
            val x = cx + r * sin(2f * t)
            val y = cy + (r * 0.75f) * cos(3f * t)
            NodeLayoutState(item, x, y, z = 0f, scale = 1.0f)
        }
    }

    // 17. DNA CURVE (Double Helix)
    private fun calculateDnaCurve(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val n = items.size
        val heightSpan = r * 2.2f
        val startY = cy - (heightSpan / 2f)
        val stepY = heightSpan / n.coerceAtLeast(1)
        return items.mapIndexed { i, item ->
            val isStrandA = i % 2 == 0
            val phase = (i * 0.42f) + rotationRad + (if (isStrandA) 0f else PI.toFloat())
            val x = cx + (r * 0.75f) * cos(phase)
            val sz = sin(phase) // depth
            val y = startY + (i * stepY)
            val scale = 0.75f + 0.35f * ((sz + 1f) / 2f)
            val alpha = 0.4f + 0.6f * ((sz + 1f) / 2f)
            NodeLayoutState(item, x, y, z = sz, scale = scale, alpha = alpha)
        }
    }

    // 18. SUNBURST (Radial Solar Rays)
    private fun calculateSunburst(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val rays = 8
        return items.mapIndexed { i, item ->
            val rayIdx = i % rays
            val rayAngle = rotationRad + (rayIdx * (TWO_PI / rays))
            val dist = r * (0.35f + 0.65f * ((i / rays + 1f) / (items.size / rays + 1f)))
            val x = cx + dist * cos(rayAngle)
            val y = cy + dist * sin(rayAngle)
            NodeLayoutState(item, x, y, z = 0f, scale = 0.95f)
        }
    }

    // 19. DOUBLE RING (Counter-Rotating Concentric)
    private fun calculateDoubleRing(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val half = items.size / 2
        return items.mapIndexed { i, item ->
            val isInner = i < half
            val ringR = if (isInner) r * 0.58f else r * 1.0f
            val countInRing = if (isInner) half.coerceAtLeast(1) else (items.size - half).coerceAtLeast(1)
            val indexInRing = if (isInner) i else (i - half)
            val speed = if (isInner) 1.2f else -0.8f
            val angle = (rotationRad * speed) + (indexInRing * (TWO_PI / countInRing))
            val x = cx + ringR * cos(angle)
            val y = cy + ringR * sin(angle)
            NodeLayoutState(item, x, y, z = 0f, scale = if (isInner) 1.08f else 0.92f, ringIndex = if (isInner) 0 else 1)
        }
    }

    // 20. INFINITY FLOW (Lemniscate Figure-8)
    private fun calculateInfinityFlow(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        return items.mapIndexed { i, item ->
            val t = rotationRad + (i * step)
            val denom = 1f + sin(t) * sin(t)
            val x = cx + (r * 1.25f * cos(t)) / denom
            val y = cy + (r * 0.85f * sin(t) * cos(t)) / denom
            NodeLayoutState(item, x, y, z = 0f, scale = 1.0f)
        }
    }

    // 21. ATOMIC ORBIT (3 Inclined Bohr Electron Rings)
    private fun calculateAtomicOrbit(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        return items.mapIndexed { i, item ->
            val ring = i % 3
            val ringAngle = (ring * PI / 3f).toFloat() // 0, 60, 120 degrees
            val posAngle = rotationRad + (i * (TWO_PI / (items.size / 3f).coerceAtLeast(1f)))
            // Rotated ellipse equation
            val ex = r * cos(posAngle)
            val ey = (r * 0.35f) * sin(posAngle)
            val rx = ex * cos(ringAngle) - ey * sin(ringAngle)
            val ry = ex * sin(ringAngle) + ey * cos(ringAngle)
            val sz = sin(posAngle) // depth
            val scale = 0.72f + 0.38f * ((sz + 1f) / 2f)
            NodeLayoutState(item, cx + rx, cy + ry, z = sz, scale = scale, ringIndex = ring)
        }
    }

    // 22. RANDOM DYNAMIC (Constellation Drift)
    private fun calculateRandomDynamic(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float,
        timeSec: Float
    ): List<NodeLayoutState> {
        return items.mapIndexed { i, item ->
            val hash = abs((item.packageName.hashCode() + i * 31))
            val baseDist = r * (0.35f + 0.65f * ((hash % 100) / 100f))
            val baseAngle = ((hash % 360) * PI / 180f).toFloat() + rotationRad
            val drift = sin(timeSec * 0.8f + i) * 10f
            val x = cx + (baseDist + drift) * cos(baseAngle)
            val y = cy + (baseDist + drift) * sin(baseAngle)
            NodeLayoutState(item, x, y, z = 0f, scale = 0.95f)
        }
    }

    // 23. 3D CUBE (Isometric Rotating Cube Vertices)
    private fun calculateCube3D(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        // Map items onto 8 cube corners + face centers
        val cubeR = r * 0.72f
        val cosA = cos(rotationRad)
        val sinA = sin(rotationRad)
        val cosB = cos(rotationRad * 0.6f)
        val sinB = sin(rotationRad * 0.6f)

        return items.mapIndexed { i, item ->
            val corner = i % 8
            val cx0 = if (corner and 1 == 0) -cubeR else cubeR
            val cy0 = if (corner and 2 == 0) -cubeR else cubeR
            val cz0 = if (corner and 4 == 0) -cubeR else cubeR

            // 3D rotation matrix (Y then X)
            val x1 = cx0 * cosA + cz0 * sinA
            val z1 = -cx0 * sinA + cz0 * cosA
            val y1 = cy0 * cosB - z1 * sinB
            val z2 = cy0 * sinB + z1 * cosB

            val sz = z2 / cubeR
            val scale = 0.7f + 0.4f * ((sz + 1f) / 2f)
            val alpha = 0.4f + 0.6f * ((sz + 1f) / 2f)
            NodeLayoutState(item, cx + x1, cy + y1, z = sz, scale = scale, alpha = alpha, isFocused = sz > 0.85f)
        }
    }

    // 24. GALAXY SPIRAL (Accretion Vortex)
    private fun calculateGalaxySpiral(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float
    ): List<NodeLayoutState> {
        val n = items.size
        return items.mapIndexed { i, item ->
            val progress = (i + 1f) / n
            val dist = r * (0.15f + 0.85f * progress)
            // Vortex velocity accelerates closer to center
            val vortexBoost = (1f - progress) * 2.5f
            val angle = (rotationRad * (1f + vortexBoost)) + (i * 0.55f)
            val x = cx + dist * cos(angle)
            val y = cy + dist * sin(angle)
            val scale = 0.65f + 0.45f * progress
            NodeLayoutState(item, x, y, z = progress, scale = scale)
        }
    }

    // 25. MAGNETIC CIRCLE (Interactive Touch Elastic Attraction)
    private fun calculateMagneticCircle(
        items: List<AppLauncherItem>,
        rotationRad: Float,
        r: Float,
        cx: Float,
        cy: Float,
        touchX: Float,
        touchY: Float
    ): List<NodeLayoutState> {
        val step = TWO_PI / items.size
        val hasTouch = touchX >= 0 && touchY >= 0

        return items.mapIndexed { i, item ->
            val angle = rotationRad + (i * step)
            var x = cx + r * cos(angle)
            var y = cy + r * sin(angle)
            var scale = 1.0f
            var isFocused = false

            if (hasTouch) {
                val dx = touchX - x
                val dy = touchY - y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < r * 0.85f) {
                    val pull = (1f - (dist / (r * 0.85f))) * 45f
                    x += (dx / dist) * pull
                    y += (dy / dist) * pull
                    scale = 1f + (1f - (dist / (r * 0.85f))) * 0.35f
                    isFocused = dist < 60f
                }
            }

            NodeLayoutState(item, x, y, z = 0f, scale = scale, isFocused = isFocused)
        }
    }
}
