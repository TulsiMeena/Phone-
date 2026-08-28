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

class WaveEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.WAVE

    private var phase: Float = 0f
    private val waveSegments = 20

    private val wavePaints = Array(waveSegments) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    private val glowPaints = Array(waveSegments) {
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
            Direction.ALTERNATE -> if (sin(phase * 3f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        phase = (phase + dir * deltaSeconds * 0.45f * speed) % 1.0f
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
        val baseColor = config.colorHex.toInt()

        val segmentLength = pathLength / waveSegments
        val gapLength = pathLength - segmentLength * 1.05f

        for (i in 0 until waveSegments) {
            val u = (i.toFloat() / waveSegments - phase + 1.0f) % 1.0f
            // Wave envelope (traveling crest)
            val waveVal = (sin(u * 6.28318f) * 0.5f + 0.5f)
            val crest = waveVal * waveVal

            val minTrack = 0.15f
            val localAlpha = (minTrack + (1f - minTrack) * crest) * effectiveBrightness
            val color = ColorUtils.applyBrightness(baseColor, localAlpha)

            val offset = i * segmentLength
            val dash = DashPathEffect(floatArrayOf(segmentLength * 1.1f, gapLength), -offset)

            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = glowPaints[i]
                val glowAlpha = (110 * crest * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1f + 1.6f * glowMultiplier * crest)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            val corePaint = wavePaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx * (0.75f + 0.45f * crest)
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
