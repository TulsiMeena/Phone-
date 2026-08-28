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

class SparkEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.SPARK

    private var time: Float = 0f
    private val sparkCount = 14

    // Fixed pre-allocated particle seeds to avoid GC churn
    private val sparkSpeeds = floatArrayOf(1.1f, 0.7f, 1.4f, 0.9f, 1.6f, 0.8f, 1.2f, 1.5f, 0.6f, 1.3f, 1.0f, 0.75f, 1.35f, 0.95f)
    private val sparkPhases = floatArrayOf(0.05f, 0.18f, 0.32f, 0.47f, 0.61f, 0.76f, 0.89f, 0.12f, 0.28f, 0.44f, 0.59f, 0.73f, 0.85f, 0.96f)
    private val sparkFrequencies = floatArrayOf(3.2f, 4.5f, 2.8f, 5.1f, 3.8f, 4.2f, 2.9f, 4.8f, 3.5f, 5.0f, 2.7f, 4.1f, 3.6f, 4.7f)

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val sparkPaints = Array(sparkCount) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    private val sparkGlowPaints = Array(sparkCount) {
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
            Direction.ALTERNATE -> if (sin(time * 0.8f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        time += deltaSeconds * 0.5f * speed * dir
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
        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        // Dim background track
        val trackAlpha = (18 * effectiveBrightness).toInt().coerceIn(0, 255)
        trackPaint.color = ColorUtils.withAlpha(baseColor, trackAlpha)
        trackPaint.strokeWidth = baseThicknessPx * 0.6f
        canvas.drawPath(pathData.activePath, trackPaint)

        // Draw individual spark bursts
        val sparkLength = (pathLength * 0.045f).coerceAtLeast(12f * density)
        val gapLength = pathLength - sparkLength

        for (i in 0 until sparkCount) {
            val sparkPos = (sparkPhases[i] + time * sparkSpeeds[i] * 0.4f) % 1.0f
            val pop = (sin(time * sparkFrequencies[i] + i * 1.5f) * 0.5f + 0.5f)
            val popSquare = pop * pop // sharp sparkle pop

            if (popSquare < 0.05f) continue // skip faint/extinguished sparks

            val sparkBrightness = effectiveBrightness * popSquare
            val sparkColor = ColorUtils.interpolateColor(baseColor, Color.WHITE, popSquare * 0.6f)
            val color = ColorUtils.applyBrightness(sparkColor, sparkBrightness)

            val offset = sparkPos * pathLength
            val dash = DashPathEffect(floatArrayOf(sparkLength * (0.6f + 0.4f * popSquare), gapLength), -offset)

            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = sparkGlowPaints[i]
                val glowAlpha = (140 * popSquare * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1.2f + 1.8f * glowMultiplier * popSquare)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            val corePaint = sparkPaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx * (0.8f + 0.5f * popSquare)
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
