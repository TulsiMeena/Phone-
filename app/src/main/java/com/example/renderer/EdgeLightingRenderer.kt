package com.example.renderer

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.effect.ColorUtils
import com.example.effect.EffectRegistry
import com.example.engine.PerformanceMetrics
import com.example.model.BUILT_IN_GRADIENTS
import com.example.model.ColorMode
import com.example.model.CustomGradient
import com.example.model.EdgeLightingConfig
import com.example.model.GlowFalloff
import com.example.model.GlowPreset
import com.example.model.NotchCutoutType
import com.example.model.PerformanceMode

class EdgeLightingRenderer(
    private val density: Float,
    private val refreshRateHz: Float = 60f
) {
    private var config: EdgeLightingConfig = EdgeLightingConfig()
    private val effectRegistry = EffectRegistry()
    private val pathHelper = EdgePathHelper()

    private var activeCustomGradient: CustomGradient? = null

    // Per-edge paints
    private val perEdgeCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val perEdgeGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val perEdgeGlowOuterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    // Camera Notch Ring Paints
    private val notchRingCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val notchRingGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private var notchPulsePhase = 0f

    // Performance tracking
    private var lastFrameTimeNanos: Long = 0L
    private var frameCount = 0
    private var fpsTimerNanos = 0L
    private var currentFps = 0f
    private var currentFrameTimeMs = 0f
    private var totalDroppedFrames = 0
    private var frameSkipCounter = 0
    private val targetFrameDurationNanos = (1_000_000_000.0 / refreshRateHz.coerceAtLeast(30f)).toLong()

    fun setConfig(newConfig: EdgeLightingConfig, customGradients: List<CustomGradient> = emptyList()) {
        val effectChanged = this.config.effectType != newConfig.effectType
        this.config = newConfig

        // Lookup gradient if configured
        activeCustomGradient = if (newConfig.activeGradientId != null) {
            customGradients.firstOrNull { it.id == newConfig.activeGradientId }
                ?: BUILT_IN_GRADIENTS.firstOrNull { it.id == newConfig.activeGradientId }
        } else null

        if (effectChanged) {
            effectRegistry.getEffect(newConfig.effectType).reset()
        }
    }

    fun updateBounds(
        width: Float,
        height: Float,
        insetTop: Float = 0f,
        insetBottom: Float = 0f,
        insetLeft: Float = 0f,
        insetRight: Float = 0f,
        customCornerRadiusPx: Float? = null
    ) {
        pathHelper.updateBounds(
            width = width,
            height = height,
            density = density,
            config = config,
            detectedCornerRadiusPx = customCornerRadiusPx,
            insetTop = insetTop,
            insetBottom = insetBottom,
            insetLeft = insetLeft,
            insetRight = insetRight
        )
    }

    fun draw(canvas: Canvas, currentNanos: Long) {
        if (pathHelper.pathData.activePathLength <= 0f) return

        // 1. Calculate time delta & performance
        val deltaNanos = if (lastFrameTimeNanos > 0L) currentNanos - lastFrameTimeNanos else 0L
        val deltaSeconds = if (deltaNanos > 0L) (deltaNanos / 1_000_000_000f).coerceAtMost(0.1f) else (1f / refreshRateHz)

        if (lastFrameTimeNanos > 0L) {
            currentFrameTimeMs = deltaNanos / 1_000_000f
            if (deltaNanos > targetFrameDurationNanos * 1.5) {
                totalDroppedFrames++
            }
            frameCount++
            if (currentNanos - fpsTimerNanos >= 1_000_000_000L) {
                currentFps = (frameCount * 1_000_000_000f) / (currentNanos - fpsTimerNanos)
                frameCount = 0
                fpsTimerNanos = currentNanos
            }
        } else {
            fpsTimerNanos = currentNanos
        }
        lastFrameTimeNanos = currentNanos

        // Battery saver mode: skip rendering every N frames if enabled
        if (config.performanceMode == PerformanceMode.BATTERY_SAVER) {
            frameSkipCounter = (frameSkipCounter + 1) % 2
            if (frameSkipCounter != 0) {
                // Return early on skipped frame while updating time
                val effect = effectRegistry.getEffect(config.effectType)
                effect.update(deltaSeconds, config)
                return
            }
        }

        // 2. Corner-Only Mode vs Per-Edge Mode vs Modular Effect Engine
        if (config.isCornerOnly) {
            drawCornerOnlyMode(canvas, deltaSeconds)
        } else if (config.colorMode == ColorMode.PER_EDGE) {
            drawPerEdgeColors(canvas, deltaSeconds)
        } else {
            val effect = effectRegistry.getEffect(config.effectType)
            effect.update(deltaSeconds, config)
            effect.draw(
                canvas = canvas,
                pathData = pathHelper.pathData,
                config = config,
                density = density,
                gradient = activeCustomGradient
            )
        }

        // 📸 Camera Notch Lighting Ring
        if (config.cameraNotch.isEnabled) {
            drawCameraNotchRing(canvas, deltaSeconds)
        }
    }

    private fun drawCameraNotchRing(canvas: Canvas, deltaSeconds: Float) {
        val notch = config.cameraNotch
        if (!notch.isEnabled || notch.cutoutType == NotchCutoutType.NONE) return

        notchPulsePhase = (notchPulsePhase + deltaSeconds * 2.5f) % (kotlin.math.PI.toFloat() * 2f)
        val pulse = if (notch.isPulseAnimationEnabled) (kotlin.math.sin(notchPulsePhase) * 0.22f + 0.78f) else 1.0f

        val ringRadiusPx = notch.ringRadiusDp * density
        val ringThicknessPx = notch.ringThicknessDp * density
        val topMarginPx = notch.ringTopMarginDp * density

        val canvasW = canvas.width.toFloat()
        val cx = when (notch.cutoutType) {
            NotchCutoutType.CENTER_PUNCH_HOLE, NotchCutoutType.WATERDROP_TEARDROP -> canvasW * 0.5f
            NotchCutoutType.LEFT_PUNCH_HOLE -> ringRadiusPx * 2f + 18f * density
            NotchCutoutType.RIGHT_PUNCH_HOLE -> canvasW - (ringRadiusPx * 2f + 18f * density)
            NotchCutoutType.PILL_DYNAMIC_ISLAND -> canvasW * 0.5f
            NotchCutoutType.NONE -> return
        }
        val cy = topMarginPx + ringRadiusPx

        val color = notch.ringColorHex.toInt()
        val glowAlpha = ((notch.ringGlowIntensity * 160 * pulse).toInt()).coerceIn(0, 255)

        notchRingGlowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
        notchRingGlowPaint.strokeWidth = ringThicknessPx * 2.8f
        canvas.drawCircle(cx, cy, ringRadiusPx, notchRingGlowPaint)

        notchRingCorePaint.color = color
        notchRingCorePaint.strokeWidth = ringThicknessPx
        notchRingCorePaint.alpha = (255 * pulse).toInt().coerceIn(100, 255)
        canvas.drawCircle(cx, cy, ringRadiusPx, notchRingCorePaint)
    }

    private var perEdgeAnimPhase: Float = 0f

    private fun drawPerEdgeColors(canvas: Canvas, deltaSeconds: Float) {
        val speedMultiplier = if (config.customSpeed > 0f) config.customSpeed else config.speed.multiplier
        perEdgeAnimPhase = (perEdgeAnimPhase + deltaSeconds * 0.4f * speedMultiplier) % 1.0f

        val brightness = config.brightness.coerceIn(0f, 1f)
        val opacity = config.lightingOpacity.coerceIn(0f, 1f)
        val intensity = config.effectIntensity.coerceIn(0f, 1f)
        val baseThicknessPx = config.customThicknessDp * density

        val glowSpread = config.glowSpread.coerceIn(0.5f, 2.5f)
        val glowIntensity = config.glowIntensity.coerceIn(0f, 1f)

        val edges = listOf(
            Triple(pathHelper.pathData.topPath, config.individualEdges.top, config.edgeSelection.top),
            Triple(pathHelper.pathData.rightPath, config.individualEdges.right, config.edgeSelection.right),
            Triple(pathHelper.pathData.bottomPath, config.individualEdges.bottom, config.edgeSelection.bottom),
            Triple(pathHelper.pathData.leftPath, config.individualEdges.left, config.edgeSelection.left)
        )

        for ((path, edgeConfig, isSelected) in edges) {
            if (!isSelected || !edgeConfig.isEnabled) continue

            val edgeColor = ColorUtils.applyColorControls(
                edgeConfig.colorHex.toInt(),
                brightness = brightness * edgeConfig.brightnessMultiplier,
                opacity = opacity * edgeConfig.opacityMultiplier,
                intensity = intensity
            )

            val edgeThickness = baseThicknessPx * edgeConfig.thicknessMultiplier

            // Glow layers
            if (glowIntensity > 0.05f) {
                val glowAlpha = when (config.glowFalloff) {
                    GlowFalloff.SOFT -> (90 * glowIntensity).toInt().coerceIn(0, 255)
                    GlowFalloff.SMOOTH -> (120 * glowIntensity).toInt().coerceIn(0, 255)
                    GlowFalloff.SHARP -> (160 * glowIntensity).toInt().coerceIn(0, 255)
                }

                // Outer ambient glow
                perEdgeGlowOuterPaint.color = ColorUtils.withAlpha(edgeColor, (glowAlpha * 0.45f).toInt())
                perEdgeGlowOuterPaint.strokeWidth = edgeThickness * (1.8f + 1.6f * glowSpread)
                canvas.drawPath(path, perEdgeGlowOuterPaint)

                // Inner concentrated glow
                perEdgeGlowPaint.color = ColorUtils.withAlpha(edgeColor, glowAlpha)
                perEdgeGlowPaint.strokeWidth = edgeThickness * (1.2f + 0.8f * glowSpread)
                canvas.drawPath(path, perEdgeGlowPaint)
            }

            perEdgeCorePaint.color = edgeColor
            perEdgeCorePaint.strokeWidth = edgeThickness
            canvas.drawPath(path, perEdgeCorePaint)
        }
    }

    private fun drawCornerOnlyMode(canvas: Canvas, deltaSeconds: Float) {
        val speedMultiplier = if (config.customSpeed > 0f) config.customSpeed else config.speed.multiplier
        perEdgeAnimPhase = (perEdgeAnimPhase + deltaSeconds * 0.5f * speedMultiplier) % 1.0f

        val brightness = config.brightness.coerceIn(0f, 1f)
        val opacity = config.lightingOpacity.coerceIn(0f, 1f)
        val intensity = config.effectIntensity.coerceIn(0f, 1f)
        val baseThicknessPx = config.customThicknessDp * density
        val glowIntensity = config.glowIntensity.coerceIn(0f, 1f)
        val glowSpread = config.glowSpread.coerceIn(0.5f, 2.5f)

        for (i in 0 until 4) {
            val path = pathHelper.pathData.cornerPaths[i]
            val color = ColorUtils.getEffectiveColor(config, (perEdgeAnimPhase + i * 0.25f) % 1.0f, activeCustomGradient)

            if (glowIntensity > 0.05f) {
                val glowAlpha = (120 * glowIntensity).toInt().coerceIn(0, 255)
                perEdgeGlowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                perEdgeGlowPaint.strokeWidth = baseThicknessPx * (1.4f + 1.2f * glowSpread)
                canvas.drawPath(path, perEdgeGlowPaint)
            }

            perEdgeCorePaint.color = color
            perEdgeCorePaint.strokeWidth = baseThicknessPx
            canvas.drawPath(path, perEdgeCorePaint)
        }
    }

    fun getPerformanceMetrics(): PerformanceMetrics {
        val runtime = Runtime.getRuntime()
        val usedMemoryMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024f * 1024f)
        return PerformanceMetrics(
            fps = if (currentFps > 0f) currentFps else refreshRateHz,
            frameTimeMs = currentFrameTimeMs,
            droppedFrames = totalDroppedFrames,
            memoryUsageMb = usedMemoryMb,
            refreshRateHz = refreshRateHz
        )
    }

    fun resetPerformanceCounters() {
        totalDroppedFrames = 0
        frameCount = 0
        fpsTimerNanos = 0L
    }
}
