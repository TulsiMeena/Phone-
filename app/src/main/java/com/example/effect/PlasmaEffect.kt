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

class PlasmaEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.PLASMA

    private var time: Float = 0f
    private val segmentCount = 28

    private val plasmaPaints = Array(segmentCount) {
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
            Direction.ALTERNATE -> if (sin(time * 0.5f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        time += deltaSeconds * 1.2f * speed * dir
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
        val gapLength = pathLength - segmentLength * 1.06f

        for (i in 0 until segmentCount) {
            val u = i.toFloat() / segmentCount
            // Multi-frequency procedural plasma function
            val p1 = sin(u * 10f + time)
            val p2 = sin(u * 20f - time * 1.6f)
            val p3 = sin(u * 5f + time * 0.7f)
            val plasmaValue = ((p1 + p2 + p3) / 3f) * 0.5f + 0.5f

            // Map plasma value between Cyber Magenta (0xFFE040FB) and Cyan (0xFF00E5FF) with electric white peaks
            val color1 = 0xFFE040FB.toInt()
            val color2 = 0xFF00E5FF.toInt()
            val baseColor = ColorUtils.interpolateColor(color1, color2, plasmaValue)

            val color = ColorUtils.applyBrightness(baseColor, effectiveBrightness)
            val offset = i * segmentLength
            val dash = DashPathEffect(floatArrayOf(segmentLength * 1.12f, gapLength), -offset)

            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = glowPaints[i]
                val glowAlpha = (100 * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1f + 1.5f * glowMultiplier)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            val corePaint = plasmaPaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx * (0.85f + 0.35f * plasmaValue)
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
