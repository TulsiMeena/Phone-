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

class GradientFlowEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.GRADIENT_FLOW

    private var phase: Float = 0f
    private val segmentCount = 28

    private val flowPaints = Array(segmentCount) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    private val glowPaints = Array(segmentCount) {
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
            Direction.ALTERNATE -> if (sin(phase * 4f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        phase = (phase + dir * deltaSeconds * 0.32f * speed) % 1.0f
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

        val stops = gradient?.stops ?: listOf(
            com.example.model.ColorStop(config.colorHex, 0f),
            com.example.model.ColorStop(config.secondaryColorHex, 0.5f),
            com.example.model.ColorStop(config.colorHex, 1.0f)
        )

        val segmentLength = pathLength / segmentCount
        val gapLength = pathLength - segmentLength * 1.05f

        for (i in 0 until segmentCount) {
            val u = (i.toFloat() / segmentCount + phase) % 1.0f
            val rawColor = ColorUtils.sampleGradient(stops, u)
            val color = ColorUtils.applyBrightness(rawColor, effectiveBrightness)

            val offset = i * segmentLength
            val dash = DashPathEffect(floatArrayOf(segmentLength * 1.12f, gapLength), -offset)

            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = glowPaints[i]
                val glowAlpha = (95 * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1f + 1.4f * glowMultiplier)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            val corePaint = flowPaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
