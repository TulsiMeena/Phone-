package com.example.effect

import android.graphics.Canvas
import android.graphics.Color
import com.example.model.AnimationEasing
import com.example.model.AnimationLoopMode
import com.example.model.ColorMode
import com.example.model.ColorStop
import com.example.model.CustomGradient
import com.example.model.Direction
import com.example.model.EdgeLightingConfig
import com.example.model.EffectType
import com.example.renderer.EdgePathData
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

interface EdgeLightingEffect {
    val type: EffectType

    fun reset()

    fun update(deltaSeconds: Float, config: EdgeLightingConfig)

    fun draw(
        canvas: Canvas,
        pathData: EdgePathData,
        config: EdgeLightingConfig,
        density: Float,
        gradient: CustomGradient? = null
    )
}

typealias ColorUtils = EffectColorUtils

object EffectColorUtils {
    fun getEffectiveColor(
        config: EdgeLightingConfig,
        progress: Float,
        gradient: CustomGradient? = null
    ): Int {
        val baseColor = when (config.colorMode) {
            ColorMode.SINGLE_COLOR -> config.colorHex.toInt()
            ColorMode.GRADIENT -> {
                if (gradient != null && gradient.stops.isNotEmpty()) {
                    sampleGradient(gradient.stops, progress)
                } else {
                    interpolateColor(config.colorHex.toInt(), config.secondaryColorHex.toInt(), progress)
                }
            }
            ColorMode.DYNAMIC -> {
                hsvToColor(progress * 360f)
            }
            ColorMode.PER_EDGE -> config.colorHex.toInt()
        }

        return applyColorControls(
            baseColor,
            brightness = config.brightness,
            opacity = config.lightingOpacity,
            intensity = config.effectIntensity
        )
    }

    fun interpolateColor(c1: Int, c2: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val a = (Color.alpha(c1) * (1f - t) + Color.alpha(c2) * t).toInt()
        val r = (Color.red(c1) * (1f - t) + Color.red(c2) * t).toInt()
        val g = (Color.green(c1) * (1f - t) + Color.green(c2) * t).toInt()
        val b = (Color.blue(c1) * (1f - t) + Color.blue(c2) * t).toInt()
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun sampleGradient(gradient: CustomGradient, progress: Float): Int = sampleGradient(gradient.stops, progress)

    fun sampleGradient(stops: List<ColorStop>, progress: Float): Int {
        if (stops.isEmpty()) return Color.CYAN
        if (stops.size == 1) return stops[0].colorHex.toInt()

        val sorted = stops.sortedBy { it.position }
        val p = progress.coerceIn(0f, 1f)

        if (p <= sorted.first().position) return sorted.first().colorHex.toInt()
        if (p >= sorted.last().position) return sorted.last().colorHex.toInt()

        for (i in 0 until sorted.size - 1) {
            val s1 = sorted[i]
            val s2 = sorted[i + 1]
            if (p in s1.position..s2.position) {
                val range = s2.position - s1.position
                val t = if (range > 0.0001f) (p - s1.position) / range else 0f
                return interpolateColor(s1.colorHex.toInt(), s2.colorHex.toInt(), t)
            }
        }
        return sorted.last().colorHex.toInt()
    }

    fun hsvToColor(hue: Float, saturation: Float = 1.0f, value: Float = 1.0f): Int {
        val normalizedHue = ((hue % 360f) + 360f) % 360f
        val hsv = floatArrayOf(normalizedHue, saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
        return Color.HSVToColor(hsv)
    }

    fun applyBrightness(color: Int, brightness: Float, intensity: Float = 1.0f): Int {
        return applyColorControls(color, brightness, 1.0f, intensity)
    }

    fun applyColorControls(
        color: Int,
        brightness: Float,
        opacity: Float = 1.0f,
        intensity: Float = 1.0f
    ): Int {
        val b = (brightness * intensity).coerceIn(0f, 1f)
        val op = opacity.coerceIn(0f, 1f)
        val a = (Color.alpha(color) * op * b).toInt().coerceIn(0, 255)
        val r = (Color.red(color) * b).toInt().coerceIn(0, 255)
        val g = (Color.green(color) * b).toInt().coerceIn(0, 255)
        val blue = (Color.blue(color) * b).toInt().coerceIn(0, 255)
        return (a shl 24) or (r shl 16) or (g shl 8) or blue
    }

    fun withAlpha(color: Int, alpha: Int): Int {
        return (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)
    }

    fun applyEasing(t: Float, easing: AnimationEasing): Float {
        val clamped = t.coerceIn(0f, 1f)
        return when (easing) {
            AnimationEasing.LINEAR -> clamped
            AnimationEasing.SMOOTH -> clamped * clamped * (3f - 2f * clamped)
            AnimationEasing.EASE_IN -> clamped * clamped
            AnimationEasing.EASE_OUT -> 1f - (1f - clamped).pow(2)
            AnimationEasing.EASE_IN_OUT -> {
                if (clamped < 0.5f) 2f * clamped * clamped
                else 1f - (-2f * clamped + 2f).pow(2) / 2f
            }
            AnimationEasing.ELASTIC -> {
                if (clamped == 0f || clamped == 1f) clamped
                else -(2.0.pow(10.0 * (clamped - 1.0)) * sin((clamped - 1.1) * 5.0 * PI)).toFloat().coerceIn(0f, 1f)
            }
        }
    }

    fun applyLoopMode(rawProgress: Float, loopMode: AnimationLoopMode): Float {
        return when (loopMode) {
            AnimationLoopMode.CONTINUOUS -> (rawProgress % 1.0f + 1.0f) % 1.0f
            AnimationLoopMode.PING_PONG -> {
                val cycle = (rawProgress % 2.0f + 2.0f) % 2.0f
                if (cycle > 1.0f) 2.0f - cycle else cycle
            }
            AnimationLoopMode.ONE_DIRECTION -> (rawProgress % 1.0f + 1.0f) % 1.0f
            AnimationLoopMode.REVERSE -> (1.0f - (rawProgress % 1.0f + 1.0f) % 1.0f) % 1.0f
            AnimationLoopMode.RANDOMIZED -> {
                val base = (rawProgress % 1.0f + 1.0f) % 1.0f
                (base + 0.1f * sin(rawProgress * 2.0 * PI).toFloat()).coerceIn(0f, 1f)
            }
        }
    }
}
