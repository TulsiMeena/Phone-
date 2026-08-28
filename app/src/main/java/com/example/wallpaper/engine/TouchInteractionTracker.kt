package com.example.wallpaper.engine

import com.example.wallpaper.model.WallpaperTouchEffect
import com.example.wallpaper.model.WallpaperTouchIntensity
import kotlin.math.max

data class ActiveTouchPoint(
    var pointerId: Int = 0,
    var x: Float = 0f,
    var y: Float = 0f,
    var prevX: Float = 0f,
    var prevY: Float = 0f,
    var velocityX: Float = 0f,
    var velocityY: Float = 0f,
    var intensity: Float = 1.0f,
    var radius: Float = 0f,
    var maxRadius: Float = 400f,
    var lifespan: Float = 1.0f, // 1.0 down to 0.0
    var isActive: Boolean = false,
    var effectType: WallpaperTouchEffect = WallpaperTouchEffect.ATTRACT_GRAVITY
)

data class TouchTrailSegment(
    var x: Float = 0f,
    var y: Float = 0f,
    var alpha: Float = 1.0f,
    var size: Float = 8f,
    var colorHex: Long = 0xFF00E5FF,
    var isActive: Boolean = false
)

class TouchInteractionTracker(
    private val maxTouchPoints: Int = 8,
    private val maxTrailSegments: Int = 40
) {
    private val touchPool = Array(maxTouchPoints) { ActiveTouchPoint() }
    private val trailPool = Array(maxTrailSegments) { TouchTrailSegment() }
    private var trailIndex = 0

    // Cooldown tracker to prevent touch spam
    private var lastTouchSpawnTime = 0L
    private val minSpawnIntervalMs = 16L

    fun addTouch(
        pointerId: Int,
        x: Float,
        y: Float,
        effect: WallpaperTouchEffect,
        intensity: WallpaperTouchIntensity,
        maxRadius: Float = 420f,
        colorHex: Long = 0xFF00E5FF,
        trailEnabled: Boolean = true
    ) {
        if (effect == WallpaperTouchEffect.OFF || intensity == WallpaperTouchIntensity.ZERO) return

        val now = System.currentTimeMillis()

        // Find existing pointer or first inactive slot
        var targetPoint = touchPool.firstOrNull { it.isActive && it.pointerId == pointerId }
        if (targetPoint == null) {
            targetPoint = touchPool.firstOrNull { !it.isActive } ?: touchPool[0]
        }

        val prevX = if (targetPoint.isActive) targetPoint.x else x
        val prevY = if (targetPoint.isActive) targetPoint.y else y

        targetPoint.pointerId = pointerId
        targetPoint.prevX = prevX
        targetPoint.prevY = prevY
        targetPoint.x = x
        targetPoint.y = y
        targetPoint.velocityX = (x - prevX) * 30f
        targetPoint.velocityY = (y - prevY) * 30f
        targetPoint.intensity = intensity.factor
        targetPoint.radius = 12f
        targetPoint.maxRadius = maxRadius * (0.6f + intensity.factor * 0.6f)
        targetPoint.lifespan = 1.0f
        targetPoint.isActive = true
        targetPoint.effectType = effect

        // Add to touch trail pool if enabled and interval has elapsed
        if (trailEnabled && (now - lastTouchSpawnTime >= minSpawnIntervalMs)) {
            lastTouchSpawnTime = now
            val trail = trailPool[trailIndex]
            trail.x = x
            trail.y = y
            trail.alpha = 0.9f * intensity.factor
            trail.size = 10f * intensity.factor
            trail.colorHex = colorHex
            trail.isActive = true
            trailIndex = (trailIndex + 1) % maxTrailSegments
        }
    }

    fun releaseTouch(pointerId: Int) {
        touchPool.firstOrNull { it.isActive && it.pointerId == pointerId }?.let {
            it.lifespan = it.lifespan.coerceAtMost(0.4f) // Gracefully fade out on release
        }
    }

    fun update(deltaTimeSec: Float) {
        val dt = deltaTimeSec.coerceIn(0.001f, 0.05f)

        // Update active touches
        for (point in touchPool) {
            if (point.isActive) {
                point.lifespan -= dt * 1.8f
                point.radius += (point.maxRadius - point.radius) * dt * 6.5f

                if (point.lifespan <= 0.01f) {
                    point.isActive = false
                }
            }
        }

        // Update trail segments
        for (trail in trailPool) {
            if (trail.isActive) {
                trail.alpha -= dt * 2.8f
                trail.size += dt * 8f
                if (trail.alpha <= 0.02f) {
                    trail.isActive = false
                }
            }
        }
    }

    fun getActivePoints(): List<ActiveTouchPoint> {
        return touchPool.filter { it.isActive }
    }

    fun getActiveTrailSegments(): List<TouchTrailSegment> {
        return trailPool.filter { it.isActive }
    }

    fun clear() {
        for (point in touchPool) point.isActive = false
        for (trail in trailPool) trail.isActive = false
    }
}
