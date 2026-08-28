package com.example.effect

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.model.CustomGradient
import com.example.model.EdgeLightingConfig
import com.example.model.EffectType
import com.example.model.GlowPreset
import com.example.renderer.EdgePathData
import kotlin.math.sin

class PulseEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.PULSE

    private var time: Float = 0f

    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun reset() {
        time = 0f
    }

    override fun update(deltaSeconds: Float, config: EdgeLightingConfig) {
        val speed = config.speed.multiplier
        time += deltaSeconds * 2.8f * speed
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

        // Smooth sinusoidal heartbeat pulse (min brightness ~25%, max 100%)
        val pulseVal = (sin(time) * 0.5f + 0.5f)
        // Sharp pulse curve: pulseVal^2 for a nice punchy surge
        val curvedPulse = pulseVal * pulseVal
        val minBrightness = 0.25f
        val effectiveBrightness = (brightness * intensity * (minBrightness + (1f - minBrightness) * curvedPulse)).coerceIn(0f, 1f)

        val baseColor = config.colorHex.toInt()
        val color = ColorUtils.applyBrightness(baseColor, effectiveBrightness)

        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        // Glow
        if (config.glow != GlowPreset.GLOW_0) {
            val glowAlpha = (130 * curvedPulse * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
            glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
            glowPaint.strokeWidth = baseThicknessPx * (1f + 1.8f * glowMultiplier * curvedPulse)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        // Core
        corePaint.color = color
        corePaint.strokeWidth = baseThicknessPx * (0.85f + 0.35f * curvedPulse)
        canvas.drawPath(pathData.activePath, corePaint)
    }
}
