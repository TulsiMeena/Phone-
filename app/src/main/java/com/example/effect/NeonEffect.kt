package com.example.effect

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import com.example.model.ColorMode
import com.example.model.CustomGradient
import com.example.model.Direction
import com.example.model.EdgeLightingConfig
import com.example.model.EffectType
import com.example.model.GlowPreset
import com.example.renderer.EdgePathData
import kotlin.math.sin

class NeonEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.NEON

    private var progress: Float = 0f
    private var pulseTimer: Float = 0f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val outerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val innerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val hotCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun reset() {
        progress = 0f
        pulseTimer = 0f
    }

    override fun update(deltaSeconds: Float, config: EdgeLightingConfig) {
        val speed = config.speed.multiplier
        val dirSign = when (config.direction) {
            Direction.CLOCKWISE -> 1f
            Direction.COUNTER_CLOCKWISE -> -1f
            Direction.ALTERNATE -> if (sin(pulseTimer * 1.5f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }

        progress = (progress + dirSign * deltaSeconds * 0.35f * speed)
        if (progress > 1f) progress -= 1f
        if (progress < 0f) progress += 1f

        pulseTimer += deltaSeconds * speed
    }

    override fun draw(
        canvas: Canvas,
        pathData: EdgePathData,
        config: EdgeLightingConfig,
        density: Float,
        gradient: CustomGradient?
    ) {
        val pathLength = pathData.activePathLength
        if (pathLength <= 0f) return

        val brightness = config.brightness.coerceIn(0f, 1f)
        val intensity = config.effectIntensity.coerceIn(0f, 1f)
        val pulseFactor = if (config.neonPulseIntensity > 0f) {
            0.85f + 0.15f * sin(pulseTimer * 4f) * config.neonPulseIntensity
        } else 1.0f

        val effectiveBrightness = (brightness * intensity * pulseFactor).coerceIn(0f, 1f)

        // Color computation: Single color vs Two-color gradient
        val primaryColor = config.colorHex.toInt()
        val secondaryColor = if (config.colorMode == ColorMode.GRADIENT) {
            config.secondaryColorHex.toInt()
        } else {
            primaryColor
        }

        val effectiveColor = if (config.colorMode == ColorMode.GRADIENT) {
            val blendFactor = (sin(pulseTimer * 2f) * 0.5f + 0.5f)
            ColorUtils.interpolateColor(primaryColor, secondaryColor, blendFactor)
        } else {
            primaryColor
        }

        val r = (Color.red(effectiveColor) * effectiveBrightness).toInt().coerceIn(0, 255)
        val g = (Color.green(effectiveColor) * effectiveBrightness).toInt().coerceIn(0, 255)
        val b = (Color.blue(effectiveColor) * effectiveBrightness).toInt().coerceIn(0, 255)

        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        // Ambient track
        val trackAlpha = (28 * effectiveBrightness).toInt().coerceIn(0, 255)
        trackPaint.color = Color.argb(trackAlpha, r, g, b)
        trackPaint.strokeWidth = baseThicknessPx * 0.8f
        canvas.drawPath(pathData.activePath, trackPaint)

        // Flowing beam dash calculation
        val headLengthPercent = config.neonHeadLengthPercent.coerceIn(0.15f, 0.75f)
        val beamLength = pathLength * headLengthPercent
        val gapLength = pathLength - beamLength
        val phaseOffset = progress * pathLength

        val dashEffect = DashPathEffect(floatArrayOf(beamLength, gapLength), -phaseOffset)

        // Outer Glow
        if (config.glow != GlowPreset.GLOW_0) {
            val outerGlowAlpha = (55 * effectiveBrightness * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
            outerGlowPaint.color = Color.argb(outerGlowAlpha, r, g, b)
            outerGlowPaint.strokeWidth = baseThicknessPx * (1f + 1.8f * glowMultiplier)
            outerGlowPaint.pathEffect = dashEffect
            canvas.drawPath(pathData.activePath, outerGlowPaint)

            val innerGlowAlpha = (110 * effectiveBrightness * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
            innerGlowPaint.color = Color.argb(innerGlowAlpha, r, g, b)
            innerGlowPaint.strokeWidth = baseThicknessPx * (1f + 0.9f * glowMultiplier)
            innerGlowPaint.pathEffect = dashEffect
            canvas.drawPath(pathData.activePath, innerGlowPaint)
        }

        // Core Beam
        val coreAlpha = (255 * effectiveBrightness).toInt().coerceIn(0, 255)
        corePaint.color = Color.argb(coreAlpha, r, g, b)
        corePaint.strokeWidth = baseThicknessPx
        corePaint.pathEffect = dashEffect
        canvas.drawPath(pathData.activePath, corePaint)

        // White-hot center
        val hotAlpha = (180 * effectiveBrightness).toInt().coerceIn(0, 255)
        hotCorePaint.color = Color.argb(
            hotAlpha,
            (255 * 0.7f + r * 0.3f).toInt(),
            (255 * 0.7f + g * 0.3f).toInt(),
            (255 * 0.7f + b * 0.3f).toInt()
        )
        hotCorePaint.strokeWidth = (baseThicknessPx * 0.38f).coerceAtLeast(1.5f * density)
        hotCorePaint.pathEffect = dashEffect
        canvas.drawPath(pathData.activePath, hotCorePaint)
    }
}
