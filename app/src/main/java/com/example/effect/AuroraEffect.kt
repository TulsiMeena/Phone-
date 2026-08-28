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

class AuroraEffect : EdgeLightingEffect {

    override val type: EffectType = EffectType.AURORA

    private var time: Float = 0f
    private val segmentCount = 24

    // Aurora colors: Vibrant Green, Emerald, Cyan, Deep Azure, Magenta/Purple
    private val auroraColors = intArrayOf(
        0xFF00E676.toInt(),
        0xFF00E5FF.toInt(),
        0xFF2979FF.toInt(),
        0xFF7C4DFF.toInt(),
        0xFFE040FB.toInt()
    )

    private val corePaints = Array(segmentCount) {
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
            Direction.ALTERNATE -> if (sin(time * 0.8f) >= 0f) 1f else -1f
            Direction.STATIC -> 0f
        }
        time += deltaSeconds * 0.6f * speed * dir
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
        val waveIntensity = config.auroraWaveIntensity.coerceIn(0.1f, 1.0f)
        val effectiveBrightness = (brightness * intensity).coerceIn(0f, 1f)

        val baseThicknessPx = config.thickness.dpValue * density
        val glowMultiplier = config.glow.blurMultiplier

        val segmentLength = pathLength / segmentCount
        val gapLength = pathLength - segmentLength * 1.08f

        for (i in 0 until segmentCount) {
            val normPos = i.toFloat() / segmentCount
            val wave1 = sin((normPos * 6.28f + time)) * 0.5f + 0.5f
            val wave2 = sin((normPos * 12.56f - time * 1.5f)) * 0.3f

            val colorIndexFloat = ((normPos * (auroraColors.size - 1) + time * 0.5f) % (auroraColors.size))
            val cIdx = colorIndexFloat.toInt().coerceIn(0, auroraColors.size - 1)
            val nextCIdx = (cIdx + 1) % auroraColors.size
            val fraction = colorIndexFloat - cIdx.toFloat()

            val baseColor = ColorUtils.interpolateColor(auroraColors[cIdx], auroraColors[nextCIdx], fraction)

            // Wave opacity modulation
            val localAlphaMod = (0.55f + 0.45f * wave1 + wave2 * waveIntensity).coerceIn(0.2f, 1.0f)
            val color = ColorUtils.applyBrightness(baseColor, effectiveBrightness * localAlphaMod)

            val offset = i * segmentLength
            val dash = DashPathEffect(floatArrayOf(segmentLength * 1.15f, gapLength), -offset)

            // Outer soft atmospheric glow
            if (config.glow != GlowPreset.GLOW_0) {
                val glowPaint = glowPaints[i]
                val glowAlpha = (110 * localAlphaMod * (glowMultiplier / 2.2f)).toInt().coerceIn(0, 255)
                glowPaint.color = ColorUtils.withAlpha(color, glowAlpha)
                glowPaint.strokeWidth = baseThicknessPx * (1.2f + 1.8f * glowMultiplier)
                glowPaint.pathEffect = dash
                canvas.drawPath(pathData.activePath, glowPaint)
            }

            // Core beam
            val corePaint = corePaints[i]
            corePaint.color = color
            corePaint.strokeWidth = baseThicknessPx * (0.8f + 0.3f * wave1)
            corePaint.pathEffect = dash
            canvas.drawPath(pathData.activePath, corePaint)
        }
    }
}
