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

class FireEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.FIRE

    private var time: Float = 0f
    private val segmentCount = 26

    // Fire palette: Deep Crimson, Bright Red, Orange Flame, Golden Yellow, White Core
    private val fireColors = intArrayOf(
        0xFFB71C1C.toInt(),
        0xFFFF1744.toInt(),
        0xFFFF6D00.toInt(),
        0xFFFFD600.toInt(),
        0xFFFFFDE7.toInt()
    )

    private val firePaints = Array(segmentCount) {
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
            Direction.ALTERNATE -> if (sin(time * 0.7f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        time += deltaSeconds * 2.2f * speed * dir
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
        val gapLength = pathLength - segmentLength * 1.05f

        for (i in 0 until segmentCount) {
            val u = i.toFloat() / segmentCount
            // Fire turbulence: low and high frequency sine harmonics
            val flicker1 = sin(u * 14f + time * 1.8f)
            val flicker2 = sin(u * 28f - time * 3.2f) * 0.4f
            val heat = ((flicker1 + flicker2) * 0.5f + 0.5f).coerceIn(0f, 1f)

            val colorIdxFloat = heat * (fireColors.size - 1)
            val idx = colorIdxFloat.toInt().coerceIn(0, fireColors.size - 1)
            val nextIdx = (idx + 1).coerceAtMost(fireColors.size - 1)
            val frac = colorIdxFloat - idx.toFloat()

            val baseColor = ColorUtils.interpolateColor(fireColors[idx], fireColors[nextIdx], frac)
            val color = ColorUtils.applyBrightness(baseColor, effectiveBrightness)

            val offset = i * segmentLength
            val dash = DashPathEffect(floatArrayOf(segmentLength * 1.15f, gapLength), -offset)

            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = glowPaints[i]
                val glowAlpha = (120 * heat * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1f + 1.6f * glowMultiplier * heat)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            val corePaint = firePaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx * (0.8f + 0.5f * heat)
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
