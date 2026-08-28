package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.EffectType
import kotlin.math.sin

@Composable
fun MiniEffectPreview(
    effectType: EffectType,
    modifier: Modifier = Modifier,
    baseColor: Color = Color(0xFF00E5FF)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mini_preview")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val strokeWidth = 3.5f * density
        val cornerRadius = 12f * density
        val w = size.width
        val h = size.height

        val inset = strokeWidth / 2f
        val drawSize = Size(w - strokeWidth, h - strokeWidth)
        val topLeft = Offset(inset, inset)

        when (effectType) {
            EffectType.RAINBOW, EffectType.SPECTRUM -> {
                val rainbowColors = listOf(
                    Color.Red,
                    Color(0xFFFF7F00),
                    Color.Yellow,
                    Color.Green,
                    Color.Cyan,
                    Color.Blue,
                    Color(0xFF7C4DFF),
                    Color.Red
                )
                val sweepBrush = Brush.sweepGradient(
                    colors = rainbowColors,
                    center = Offset(w / 2f, h / 2f)
                )
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = topLeft,
                    size = drawSize,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            EffectType.AURORA -> {
                val auroraColors = listOf(
                    Color(0xFF00E676),
                    Color(0xFF00E5FF),
                    Color(0xFF7C4DFF),
                    Color(0xFFE040FB),
                    Color(0xFF00E676)
                )
                val sweepBrush = Brush.sweepGradient(
                    colors = auroraColors,
                    center = Offset(w / 2f, h / 2f)
                )
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = topLeft,
                    size = drawSize,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = strokeWidth)
                )
            }
            EffectType.FIRE -> {
                val fireColors = listOf(
                    Color(0xFFB71C1C),
                    Color(0xFFFF1744),
                    Color(0xFFFF9100),
                    Color(0xFFFFEA00),
                    Color(0xFFFF1744)
                )
                val sweepBrush = Brush.sweepGradient(
                    colors = fireColors,
                    center = Offset(w / 2f, h / 2f)
                )
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = topLeft,
                    size = drawSize,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = strokeWidth)
                )
            }
            EffectType.OCEAN -> {
                val oceanColors = listOf(
                    Color(0xFF01579B),
                    Color(0xFF00B0FF),
                    Color(0xFF00E5FF),
                    Color(0xFF80D8FF),
                    Color(0xFF01579B)
                )
                val sweepBrush = Brush.sweepGradient(
                    colors = oceanColors,
                    center = Offset(w / 2f, h / 2f)
                )
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = topLeft,
                    size = drawSize,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = strokeWidth)
                )
            }
            EffectType.PLASMA -> {
                val plasmaColors = listOf(
                    Color(0xFFE040FB),
                    Color(0xFF00E5FF),
                    Color(0xFF7C4DFF),
                    Color(0xFFE040FB)
                )
                val sweepBrush = Brush.sweepGradient(
                    colors = plasmaColors,
                    center = Offset(w / 2f, h / 2f)
                )
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = topLeft,
                    size = drawSize,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = strokeWidth)
                )
            }
            EffectType.PULSE, EffectType.BREATHING -> {
                val pulseFactor = sin(progress * 6.28318f) * 0.5f + 0.5f
                val dynamicAlpha = 0.25f + 0.75f * pulseFactor
                drawRoundRect(
                    color = baseColor.copy(alpha = dynamicAlpha),
                    topLeft = topLeft,
                    size = drawSize,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = strokeWidth * (0.8f + 0.4f * pulseFactor))
                )
            }
            else -> {
                // Neon, Wave, Running Light, Comet, Spark, Gradient Flow
                val sweepBrush = Brush.sweepGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 0.15f),
                        baseColor.copy(alpha = 0.35f),
                        baseColor,
                        Color.White,
                        baseColor.copy(alpha = 0.15f)
                    ),
                    center = Offset(w / 2f, h / 2f)
                )
                drawRoundRect(
                    brush = sweepBrush,
                    topLeft = topLeft,
                    size = drawSize,
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
    }
}
