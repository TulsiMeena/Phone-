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

class OceanEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.OCEAN

    private var time: Float = 0f
    private val segmentCount = 24

    private val oceanColors = intArrayOf(
        0xFF01579B.toInt(), // Deep Navy
        0xFF0288D1.toInt(), // Ocean Blue
        0xFF00B0FF.toInt(), // Azure
        0xFF00E5FF.toInt(), // Cyan
        0xFF80D8FF.toInt()  // Foam Light
    )

    private val oceanPaints = Array(segmentCount) {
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
        time = 0f
    }

    override fun update(deltaSeconds: Float, config: EdgeLightingConfig) {
        val speed = config.speed.multiplier
        val dir = when (config.direction) {
            Direction.CLOCKWISE -> 1f
            Direction.COUNTER_CLOCKWISE -> -1f
            Direction.ALTERNATE -> if (sin(time * 0.6f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        time += deltaSeconds * 1.0f * speed * dir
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
        val waveIntensity = config.oceanWaveIntensity.coerceIn(0.1f, 1.0f)
        val effectiveBrightness = (brightness * intensity).coerceIn(0f, 1f)

        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        val segmentLength = pathLength / segmentCount
        val gapLength = pathLength - segmentLength * 1.06f

        for (i in 0 until segmentCount) {
            val u = i.toFloat() / segmentCount
            val wave = sin(u * 8f - time * 2.0f) * 0.5f + 0.5f
            val waveSecondary = sin(u * 16f + time * 1.2f) * 0.25f

            val depth = (wave + waveSecondary * waveIntensity).coerceIn(0f, 1f)
            val colorFloat = depth * (oceanColors.size - 1)
            val idx = colorFloat.toInt().coerceIn(0, oceanColors.size - 1)
            val nextIdx = (idx + 1).coerceAtMost(oceanColors.size - 1)
            val frac = colorFloat - idx.toFloat()

            val baseColor = ColorUtils.interpolateColor(oceanColors[idx], oceanColors[nextIdx], frac)
            val color = ColorUtils.applyBrightness(baseColor, effectiveBrightness)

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

            val corePaint = oceanPaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx * (0.85f + 0.3f * depth)
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
