package com.example.effect

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import com.example.model.CustomGradient
import com.example.model.Direction
import com.example.model.EdgeLightingConfig
import com.example.model.EffectType
import com.example.model.GlowPreset
import com.example.renderer.EdgePathData
import kotlin.math.sin

class RunningLightEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.RUNNING_LIGHT

    private var progress: Float = 0f

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun reset() {
        progress = 0f
    }

    override fun update(deltaSeconds: Float, config: EdgeLightingConfig) {
        val speed = config.speed.multiplier
        val dir = when (config.direction) {
            Direction.CLOCKWISE -> 1f
            Direction.COUNTER_CLOCKWISE -> -1f
            Direction.ALTERNATE -> if (sin(progress * 6.28f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        progress = (progress + dir * deltaSeconds * 0.48f * speed) % 1.0f
        if (progress < 0f) progress += 1.0f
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
        val effectiveBrightness = (brightness * intensity).coerceIn(0f, 1f)

        val baseColor = config.colorHex.toInt()
        val color = ColorUtils.applyBrightness(baseColor, effectiveBrightness)

        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        // Dim track
        val trackAlpha = (22 * effectiveBrightness).toInt().coerceIn(0, 255)
        trackPaint.color = ColorUtils.withAlpha(color, trackAlpha)
        trackPaint.strokeWidth = baseThicknessPx * 0.65f
        canvas.drawPath(pathData.activePath, trackPaint)

        // Head segment (18% of perimeter)
        val beamLength = pathLength * 0.18f
        val gapLength = pathLength - beamLength
        val phaseOffset = progress * pathLength
        val dash = DashPathEffect(floatArrayOf(beamLength, gapLength), -phaseOffset)

        if (config.glow != GlowPreset.GLOW_0) {
            val glowAlpha = (125 * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
            glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
            glowPaint.strokeWidth = baseThicknessPx * (1f + 1.6f * glowMultiplier)
            glowPaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        headPaint.color = color
        headPaint.strokeWidth = baseThicknessPx
        headPaint.pathEffect = dash
        canvas.drawPath(pathData.activePath, headPaint)
    }
}
