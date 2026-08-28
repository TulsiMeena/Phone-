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

class CometEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.COMET

    private var headProgress: Float = 0f
    private val tailSegments = 16

    private val tailPaints = Array(tailSegments) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
    }

    private val headCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
        headProgress = 0f
    }

    override fun update(deltaSeconds: Float, config: EdgeLightingConfig) {
        val speed = config.speed.multiplier
        val dir = when (config.direction) {
            Direction.CLOCKWISE -> 1f
            Direction.COUNTER_CLOCKWISE -> -1f
            Direction.ALTERNATE -> if (sin(headProgress * 6.28f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        headProgress = (headProgress + dir * deltaSeconds * 0.40f * speed) % 1.0f
        if (headProgress < 0f) headProgress += 1.0f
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

        val tailPercent = config.cometTailLengthPercent.coerceIn(0.2f, 0.7f)
        val totalTailLength = pathLength * tailPercent
        val stepLength = totalTailLength / tailSegments

        // Draw tail backwards from head
        for (i in 0 until tailSegments) {
            val tailFraction = (tailSegments - i).toFloat() / tailSegments // 1.0 at head down to 0.0 at tail tip
            // Quadratic falloff for natural comet tail fade
            val fade = tailFraction * tailFraction

            val segColor = ColorUtils.applyBrightness(baseColor, effectiveBrightness * fade)
            val segOffset = (headProgress * pathLength - (i * stepLength) + pathLength * 10f) % pathLength

            val dash = DashPathEffect(floatArrayOf(stepLength * 1.1f, pathLength - stepLength), -segOffset)

            if (config.glow != GlowPreset.GLOW_0) {
                val glowAlpha = (90 * fade * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(segColor, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1f + 1.2f * glowMultiplier * fade)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            val tailPaint = tailPaints[i]
            tailPaint.color = segColor
            tailPaint.strokeWidth = baseThicknessPx * (0.4f + 0.6f * fade)
            tailPaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, tailPaint)
        }

        // Draw bright glowing head
        val headLength = pathLength * 0.06f
        val headOffset = headProgress * pathLength
        val headDash = DashPathEffect(floatArrayOf(headLength, pathLength - headLength), -headOffset)

        // Brilliant head glow
        glowPaint.color = ColorUtils.withAlpha(Color.WHITE, (200 * effectiveBrightness).toInt().coerceIn(0, 255))
        glowPaint.strokeWidth = baseThicknessPx * 1.8f
        glowPaint.pathEffect = headDash
        canvas.drawPath(pathData.activePath, glowPaint)

        // White nucleus
        headCorePaint.color = Color.WHITE
        headCorePaint.strokeWidth = baseThicknessPx * 0.8f
        headCorePaint.pathEffect = headDash
        canvas.drawPath(pathData.activePath, headCorePaint)
    }
}
