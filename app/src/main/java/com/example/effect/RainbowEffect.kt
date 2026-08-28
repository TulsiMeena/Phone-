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

class RainbowEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.RAINBOW

    private var phase: Float = 0f
    private val segmentCount = 28 // High count for butter-smooth color transitions without banding

    private val paintArray = Array(segmentCount) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    private val glowPaintArray = Array(segmentCount) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    override fun reset() {
        phase = 0f
    }

    override fun update(deltaSeconds: Float, config: EdgeLightingConfig) {
        val speed = config.speed.multiplier
        val dir = when (config.direction) {
            Direction.CLOCKWISE -> 1f
            Direction.COUNTER_CLOCKWISE -> -1f
            Direction.ALTERNATE -> if (sin(phase * 2f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        phase = (phase + dir * deltaSeconds * 0.28f * speed) % 1.0f
        if (phase < 0f) phase += 1.0f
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

        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        val segmentLength = pathLength / segmentCount
        val gapLength = pathLength - segmentLength * 1.05f // slight overlap for seamless blending

        for (i in 0 until segmentCount) {
            val fraction = (i.toFloat() / segmentCount + phase) % 1.0f
            val hue = fraction * 360f
            val rawColor = ColorUtils.hsvToColor(hue, 1.0f, 1.0f)
            val color = ColorUtils.applyBrightness(rawColor, effectiveBrightness)

            val offset = (i * segmentLength)

            val dash = DashPathEffect(floatArrayOf(segmentLength * 1.08f, gapLength), -offset)

            // Draw Glow
            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = glowPaintArray[i]
                glowPaint.color = ColorUtils.withAlpha(color, (90 * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255))
                glowPaint.strokeWidth = baseThicknessPx * (1f + 1.2f * glowMultiplier)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            // Draw Core
            val corePaint = paintArray[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
