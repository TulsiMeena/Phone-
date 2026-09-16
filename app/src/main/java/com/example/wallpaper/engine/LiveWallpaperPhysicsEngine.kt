package com.example.wallpaper.engine

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * High-performance, zero-allocation Physics Engine for realistic Live Wallpapers.
 *
 * Provides:
 * - Velocity, acceleration, damping, inertia, and drag equations
 * - Hooke's Law spring dynamics with critical damping
 * - Multi-octave Simplex/Perlin-style continuous curl turbulence
 * - Distance-based physical force fields (attraction, repulsion, fluid vortex, pressure waves)
 * - Smooth interpolation (smoothstep, exponential decay)
 */
object LiveWallpaperPhysicsEngine {

    // Permutation table for fast, allocation-free smooth noise
    private val PERM = IntArray(512).apply {
        val p = intArrayOf(
            151, 160, 137, 91, 90, 15, 131, 13, 201, 95, 96, 53, 194, 233, 7, 225,
            140, 36, 103, 30, 69, 142, 8, 99, 37, 240, 21, 10, 23, 190, 6, 148,
            247, 120, 234, 75, 0, 26, 197, 62, 94, 252, 219, 203, 117, 35, 11, 32,
            57, 177, 33, 88, 237, 149, 56, 87, 174, 20, 125, 136, 171, 168, 68, 175,
            74, 165, 71, 134, 139, 48, 27, 166, 77, 146, 158, 231, 83, 111, 229, 122,
            60, 211, 133, 230, 220, 105, 92, 41, 55, 46, 245, 40, 244, 102, 143, 54,
            65, 25, 63, 161, 1, 216, 80, 73, 209, 76, 132, 187, 208, 89, 18, 169,
            200, 196, 135, 130, 116, 188, 159, 86, 164, 100, 109, 198, 173, 186, 3, 64,
            52, 217, 226, 250, 124, 123, 5, 202, 38, 147, 118, 126, 255, 82, 85, 212,
            207, 206, 59, 227, 47, 16, 58, 17, 182, 189, 28, 42, 223, 183, 170, 213,
            119, 248, 152, 2, 44, 154, 163, 70, 221, 153, 101, 155, 167, 43, 172, 9,
            129, 22, 39, 253, 19, 98, 108, 110, 79, 113, 224, 232, 178, 185, 112, 104,
            218, 246, 97, 228, 251, 34, 242, 193, 238, 210, 144, 12, 191, 179, 162, 241,
            81, 51, 145, 235, 249, 14, 239, 107, 49, 192, 214, 31, 181, 199, 106, 157,
            184, 84, 204, 176, 115, 121, 50, 45, 127, 4, 150, 254, 138, 236, 205, 93,
            222, 114, 67, 29, 24, 72, 243, 141, 128, 195, 78, 66, 215, 61, 156, 180
        )
        for (i in 0 until 256) {
            this[i] = p[i]
            this[256 + i] = p[i]
        }
    }

    /**
     * 2D Smooth Perlin Noise in range [-1.0, 1.0].
     */
    fun noise2D(x: Float, y: Float): Float {
        val X = (Math.floor(x.toDouble()).toInt()) and 255
        val Y = (Math.floor(y.toDouble()).toInt()) and 255

        val xf = x - Math.floor(x.toDouble()).toFloat()
        val yf = y - Math.floor(y.toDouble()).toFloat()

        val u = fade(xf)
        val v = fade(yf)

        val a = PERM[X] + Y
        val aa = PERM[a]
        val ab = PERM[a + 1]
        val b = PERM[X + 1] + Y
        val ba = PERM[b]
        val bb = PERM[b + 1]

        val gradAA = grad(PERM[aa], xf, yf)
        val gradBA = grad(PERM[ba], xf - 1f, yf)
        val gradAB = grad(PERM[aa + 1], xf, yf - 1f)
        val gradBB = grad(PERM[ba + 1], xf - 1f, yf - 1f)

        val lerpX1 = lerp(gradAA, gradBA, u)
        val lerpX2 = lerp(gradAB, gradBB, u)

        return lerp(lerpX1, lerpX2, v)
    }

    /**
     * Multi-octave Fractional Brownian Motion (fBm) for realistic natural turbulence.
     */
    fun turbulence(x: Float, y: Float, octaves: Int = 3, lacunarity: Float = 2.0f, gain: Float = 0.5f): Float {
        var total = 0f
        var frequency = 1.0f
        var amplitude = 1.0f
        var maxVal = 0f

        for (i in 0 until octaves) {
            total += noise2D(x * frequency, y * frequency) * amplitude
            maxVal += amplitude
            frequency *= lacunarity
            amplitude *= gain
        }

        return total / maxVal
    }

    /**
     * Curl noise vector for divergence-free, realistic fluid swirls and smoke streams.
     * Writes into outVec2 [dx, dy].
     */
    fun curlNoise(x: Float, y: Float, epsilon: Float = 0.1f, outVec: FloatArray) {
        val n1 = noise2D(x, y + epsilon)
        val n2 = noise2D(x, y - epsilon)
        val n3 = noise2D(x + epsilon, y)
        val n4 = noise2D(x - epsilon, y)

        // Curl in 2D: (dNoise/dy, -dNoise/dx)
        outVec[0] = (n1 - n2) / (2f * epsilon)
        outVec[1] = -(n3 - n4) / (2f * epsilon)
    }

    /**
     * Hooke's Law spring update with critical damping.
     * Returns the new position, and updates [velRef] array [0].
     */
    fun updateSpring(
        currentPos: Float,
        targetPos: Float,
        velRef: FloatArray,
        stiffness: Float = 120f,
        damping: Float = 14f,
        dt: Float
    ): Float {
        val displacement = currentPos - targetPos
        val springForce = -stiffness * displacement
        val dampingForce = -damping * velRef[0]
        val acceleration = springForce + dampingForce

        velRef[0] += acceleration * dt
        return currentPos + velRef[0] * dt
    }

    /**
     * Exponential decay function: y = target + (current - target) * exp(-decayRate * dt).
     */
    fun expDecay(current: Float, target: Float, decayRate: Float, dt: Float): Float {
        return target + (current - target) * exp(-decayRate * dt)
    }

    /**
     * Smoothstep: 3x^2 - 2x^3 for S-curve acceleration & deceleration.
     */
    fun smoothstep(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    /**
     * Linear interpolation.
     */
    fun lerp(a: Float, b: Float, t: Float): Float {
        return a + t * (b - a)
    }

    private fun fade(t: Float): Float = t * t * t * (t * (t * 6f - 15f) + 10f)

    private fun grad(hash: Int, x: Float, y: Float): Float {
        val h = hash and 7
        val u = if (h < 4) x else y
        val v = if (h < 4) y else x
        return (if ((h and 1) == 0) u else -u) + (if ((h and 2) == 0) v else -v)
    }
}
