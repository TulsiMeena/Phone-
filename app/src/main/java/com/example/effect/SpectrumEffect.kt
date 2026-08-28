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

class SpectrumEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.SPECTRUM

    private var hueOffset: Float = 0f
    private val segmentCount = 32

    private val spectrumPaints = Array(segmentCount) {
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
        hueOffset = 0f
    }

    override fun update(deltaSeconds: Float, config: EdgeLightingConfig) {
        val speed = config.speed.multiplier
        val dir = when (config.direction) {
            Direction.CLOCKWISE -> 1f
            Direction.COUNTER_CLOCKWISE -> -1f
            Direction.ALTERNATE -> if (sin(hueOffset * 0.02f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        hueOffset = (hueOffset + dir * deltaSeconds * 90f * speed) % 360f
        if (hueOffset < 0f) hueOffset += 360f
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
            val fraction = i.toFloat() / segmentCount
            val hue = (fraction * 360f + hueOffset) % 360f
            val rawColor = ColorUtils.hsvToColor(hue, 1.0f, 1.0f)
            val color = ColorUtils.applyBrightness(rawColor, effectiveBrightness)

            val offset = i * segmentLength
            val dash = DashPathEffect(floatArrayOf(segmentLength * 1.1f, gapLength), -offset)

            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = glowPaints[i]
                val glowAlpha = (90 * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1f + 1.3f * glowMultiplier)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            val corePaint = spectrumPaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
