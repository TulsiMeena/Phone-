package com.example.effect

import android.graphics.Canvas
import android.graphics.Paint
import com.example.model.CustomGradient
import com.example.model.EdgeLightingConfig
import com.example.model.EffectType
import com.example.model.GlowPreset
import com.example.renderer.EdgePathData
import kotlin.math.sin

class BreathingEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.BREATHING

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
        time += deltaSeconds * 1.2f * speed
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

        // Smooth organic easing curve (sine based, 0.15 to 1.0)
        val breath = (sin(time) * 0.5f + 0.5f)
        // Smoothstep cubic easing: breath^2 * (3 - 2*breath)
        val smoothBreath = breath * breath * (3f - 2f * breath)

        val minBrightness = 0.12f
        val effectiveBrightness = (brightness * intensity * (minBrightness + (1f - minBrightness) * smoothBreath)).coerceIn(0f, 1f)

        val baseColor = config.colorHex.toInt()
        val color = ColorUtils.applyBrightness(baseColor, effectiveBrightness)

        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        if (config.glow != GlowPreset.GLOW_0) {
            val glowAlpha = (110 * smoothBreath * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
            glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
            glowPaint.strokeWidth = baseThicknessPx * (1f + 1.5f * glowMultiplier * smoothBreath)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        corePaint.color = color
        corePaint.strokeWidth = baseThicknessPx * (0.8f + 0.3f * smoothBreath)
        canvas.drawPath(pathData.activePath, corePaint)
    }
}
