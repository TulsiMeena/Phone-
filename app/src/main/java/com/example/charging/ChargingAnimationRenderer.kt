package com.example.charging

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.Typeface
import com.example.effect.EffectColorUtils
import com.example.model.ChargingAnimationConfig
import com.example.model.ChargingAnimationStyle
import com.example.model.ChargingColorMode
import com.example.model.ChargingLoopMode
import com.example.model.ChargingPlugType
import com.example.model.ChargingSessionPhase
import com.example.model.ChargingSessionState
import com.example.model.ChargingSpeedTier
import com.example.model.GlowFalloff
import com.example.model.PercentageDisplayPosition
import com.example.model.PercentageDisplaySize
import com.example.renderer.EdgePathHelper
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class ChargingAnimationRenderer(
    private val density: Float,
    private val refreshRateHz: Float = 60f
) {
    private var config: ChargingAnimationConfig = ChargingAnimationConfig()
    private var sessionState: ChargingSessionState = ChargingSessionState()
    private val pathHelper = EdgePathHelper()

    // Smooth color transition tracking
    private var currentColor: Int = ChargingAnimationConfig.getAutomaticColorForBattery(50).toInt()
    private var targetColor: Int = currentColor
    private var colorTransitionProgress: Float = 1.0f

    // Smooth battery progress interpolation (prevents jumps e.g. 65% -> 66% -> 67%)
    private var animatedBatteryPct: Float = 50f
    private var targetBatteryPct: Float = 50f

    // Phase & Timing
    private var animationTimeSeconds: Float = 0f
    private var lastNanos: Long = 0L
    private var fadeOutAlpha: Float = 1.0f
    private var isFadingOut: Boolean = false

    // Connection Energy Burst Intro sequence (Charger Connected -> Energy Burst -> Main Charging Animation)
    private var burstElapsedSeconds: Float = 0f
    private var isConnectionBurstActive: Boolean = false

    // Completion / Full Battery celebration animation
    private var isFullBatteryCelebration: Boolean = false
    private var celebrationPhase: Float = 0f

    // Smart Battery Target celebration
    private var isTargetReachedCelebration: Boolean = false
    private var targetReachedPhase: Float = 0f
    private var targetReachedEffect: com.example.model.TargetReachedEffect = com.example.model.TargetReachedEffect.PULSE
    private var targetReachedColorMode: com.example.model.TargetColorMode = com.example.model.TargetColorMode.AUTOMATIC
    private var targetReachedCustomColor: Long = 0xFF00E5FF

    // Frame-rate & Performance telemetry
    private var frameCount: Int = 0
    private var fpsTimerNanos: Long = 0L
    private var currentFps: Float = refreshRateHz
    private var currentFrameTimeMs: Float = 16.6f

    // Pre-allocated Paints to prevent GC allocations in draw loop
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val outerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val sparkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val hudTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val hudSubTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    private val hudBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val hudBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    private val segmentPath = Path()
    private val tempPos = FloatArray(2)
    private val tempTan = FloatArray(2)
    private val tempRectF = RectF()

    // Pre-allocated bounded micro-particles for Spark effect
    private val particles = Array(20) { SparkParticle() }

    private class SparkParticle {
        var progress: Float = 0f
        var speed: Float = 1f
        var size: Float = 3f
        var alpha: Float = 1f
    }

    init {
        particles.forEachIndexed { index, p ->
            p.progress = index / 20f
            p.speed = 0.7f + (index % 5) * 0.25f
            p.size = 2f + (index % 3) * 1.5f
        }
    }

    fun setConfig(newConfig: ChargingAnimationConfig) {
        this.config = newConfig
        updateTargetColor()
    }

    fun setSessionState(newState: ChargingSessionState) {
        val oldLevel = this.sessionState.batteryLevel
        this.sessionState = newState
        targetBatteryPct = newState.batteryLevel.toFloat().coerceIn(0f, 100f)

        if (oldLevel != newState.batteryLevel) {
            updateTargetColor()
        }
    }

    fun setSimulatedBatteryLevel(level: Int) {
        targetBatteryPct = level.toFloat().coerceIn(0f, 100f)
        updateTargetColor()
    }

    fun triggerConnectionBurst() {
        if (config.enableConnectionBurst) {
            isConnectionBurstActive = true
            burstElapsedSeconds = 0f
        }
    }

    fun startFadeOut(onComplete: (() -> Unit)? = null) {
        isFadingOut = true
        fadeOutAlpha = 1.0f
    }

    fun resetFadeOut() {
        isFadingOut = false
        fadeOutAlpha = 1.0f
    }

    fun triggerFullBatteryCelebration() {
        isFullBatteryCelebration = true
        celebrationPhase = 0f
    }

    fun updateBounds(
        width: Float,
        height: Float,
        insetTop: Float = 0f,
        insetBottom: Float = 0f,
        insetLeft: Float = 0f,
        insetRight: Float = 0f,
        customCornerRadiusPx: Float? = null
    ) {
        val edgeConfig = com.example.model.EdgeLightingConfig(
            customThicknessDp = config.thicknessDp,
            edgeSelection = config.edgeSelection,
            isCornerOnly = config.isCornerOnly,
            cornerStyle = config.cornerStyle,
            cornerRadiusDp = config.cornerRadiusDp
        )
        pathHelper.updateBounds(
            width = width,
            height = height,
            density = density,
            config = edgeConfig,
            detectedCornerRadiusPx = customCornerRadiusPx,
            insetTop = insetTop,
            insetBottom = insetBottom,
            insetLeft = insetLeft,
            insetRight = insetRight
        )
    }

    private fun updateTargetColor() {
        targetColor = when (config.colorMode) {
            ChargingColorMode.AUTOMATIC -> {
                val lvl = targetBatteryPct.toInt()
                ChargingAnimationConfig.getAutomaticColorForBattery(lvl).toInt()
            }
            ChargingColorMode.CUSTOM -> config.customColorHex.toInt()
            ChargingColorMode.GRADIENT -> {
                if (config.gradientColors.isNotEmpty()) config.gradientColors[0].toInt()
                else config.customColorHex.toInt()
            }
        }
        colorTransitionProgress = 0f
    }

    fun draw(canvas: Canvas, currentNanos: Long) {
        if (pathHelper.pathData.activePathLength <= 0f) return

        // 1. Time delta calculation
        val deltaNanos = if (lastNanos > 0L) currentNanos - lastNanos else 0L
        val deltaSeconds = if (deltaNanos > 0L) (deltaNanos / 1_000_000_000f).coerceAtMost(0.1f) else (1f / refreshRateHz)

        if (lastNanos > 0L) {
            currentFrameTimeMs = deltaNanos / 1_000_000f
            frameCount++
            if (currentNanos - fpsTimerNanos >= 1_000_000_000L) {
                currentFps = (frameCount * 1_000_000_000f) / (currentNanos - fpsTimerNanos)
                frameCount = 0
                fpsTimerNanos = currentNanos
            }
        } else {
            fpsTimerNanos = currentNanos
        }
        lastNanos = currentNanos

        // 2. Smoothly interpolate Battery % to avoid visual jumps (65% -> 66% -> 67%)
        val pctStep = deltaSeconds * 35f // Smooth continuous progression
        if (abs(animatedBatteryPct - targetBatteryPct) < pctStep) {
            animatedBatteryPct = targetBatteryPct
        } else if (animatedBatteryPct < targetBatteryPct) {
            animatedBatteryPct += pctStep
        } else {
            animatedBatteryPct -= pctStep
        }

        // 3. Smooth color transition
        if (colorTransitionProgress < 1.0f) {
            colorTransitionProgress = (colorTransitionProgress + deltaSeconds * 2.5f).coerceAtMost(1.0f)
            currentColor = EffectColorUtils.interpolateColor(currentColor, targetColor, colorTransitionProgress)
        }

        // 4. Fade out handling on disconnect
        if (isFadingOut) {
            fadeOutAlpha = (fadeOutAlpha - deltaSeconds * 1.67f).coerceAtLeast(0f)
            if (fadeOutAlpha <= 0f) return
        } else {
            fadeOutAlpha = 1.0f
        }

        // 5. Calculate active speed multiplier including Fast Charge Boost
        var effectiveSpeed = config.speedMultiplier.coerceIn(0.1f, 4.0f)
        if (config.enableFastChargeBoost &&
            (sessionState.chargingSpeed == ChargingSpeedTier.FAST || sessionState.chargingSpeed == ChargingSpeedTier.VERY_FAST)) {
            effectiveSpeed *= 1.25f
        }
        // Thermal constraint adaptation: throttle speed & particle updates
        if (sessionState.isThermallyConstrained) {
            effectiveSpeed *= 0.75f
        }

        animationTimeSeconds += deltaSeconds * effectiveSpeed

        // 6. Check Active Charging Style:
        // Wireless override
        val activeStyle = if (config.enableWirelessSpecialEffect && sessionState.plugType == ChargingPlugType.WIRELESS) {
            config.wirelessStyle
        } else if (config.enableNearFullMode && targetBatteryPct >= config.nearFullThreshold.percentage && !sessionState.isFull) {
            config.nearFullStyle
        } else {
            config.style
        }

        // 7. Energy Burst Intro Sequence or Main Animation
        if (isFullBatteryCelebration) {
            drawFullBatteryCelebration(canvas, deltaSeconds)
        } else if (isTargetReachedCelebration) {
            drawTargetReachedCelebration(canvas, deltaSeconds)
        } else if (isConnectionBurstActive) {
            burstElapsedSeconds += deltaSeconds
            val burstDuration = config.connectionBurstDurationSec.coerceAtLeast(0.5f)
            if (burstElapsedSeconds < burstDuration) {
                drawEnergyBurstIntro(canvas, burstElapsedSeconds / burstDuration)
            } else {
                isConnectionBurstActive = false
                drawActiveStyle(canvas, activeStyle, deltaSeconds)
            }
        } else {
            drawActiveStyle(canvas, activeStyle, deltaSeconds)
        }

        // 8. Render Battery Percentage and Info HUD if enabled
        drawBatteryHud(canvas)
    }

    private fun drawActiveStyle(canvas: Canvas, style: ChargingAnimationStyle, deltaSeconds: Float) {
        when (style) {
            ChargingAnimationStyle.ENERGY_PULSE -> drawEnergyPulse(canvas, deltaSeconds)
            ChargingAnimationStyle.ENERGY_FLOW -> drawEnergyFlow(canvas, deltaSeconds)
            ChargingAnimationStyle.SPECTRUM_CHARGE -> drawSpectrumCharge(canvas, deltaSeconds)
            ChargingAnimationStyle.PLASMA_CHARGE -> drawPlasmaCharge(canvas, deltaSeconds)
            ChargingAnimationStyle.CRYSTAL_CHARGE -> drawCrystalCharge(canvas, deltaSeconds)
            ChargingAnimationStyle.COMET_CHARGE -> drawCometCharge(canvas, deltaSeconds)
            ChargingAnimationStyle.SPARK_CHARGE -> drawSparkCharge(canvas, deltaSeconds)
            ChargingAnimationStyle.SPIRAL_FLOW -> drawSpiralFlow(canvas, deltaSeconds)
            ChargingAnimationStyle.AURORA_CHARGE -> drawAuroraCharge(canvas, deltaSeconds)
            ChargingAnimationStyle.BATTERY_FILL -> drawBatteryFill(canvas, deltaSeconds)
            ChargingAnimationStyle.LIGHTNING_WAVE -> drawLightningWave(canvas, deltaSeconds)
            ChargingAnimationStyle.ENERGY_BURST -> drawEnergyBurstContinuous(canvas, deltaSeconds)
        }
    }

    // ---------------------------------------------------------------------------------------------
    // ⚡ 1. ENERGY PULSE: Smooth expanding pulse around the edge with rhythmic breathing surge
    // ---------------------------------------------------------------------------------------------
    private fun drawEnergyPulse(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val pulseFreq = if (config.reduceFlashing) 1.5 else 2.5
        val rawPulse = (sin(animationTimeSeconds * pulseFreq) * 0.5f + 0.5f).toFloat()
        val pulseAlpha = 0.35f + 0.65f * (rawPulse * rawPulse * (3f - 2f * rawPulse))
        val effectiveColor = getFinalColor(currentColor, alphaMultiplier = pulseAlpha)

        applyGlowPaints(effectiveColor, baseThicknessPx * (0.85f + 0.35f * pulseAlpha))
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(pathData.activePath, outerGlowPaint)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        corePaint.color = effectiveColor
        corePaint.strokeWidth = baseThicknessPx
        canvas.drawPath(pathData.activePath, corePaint)
    }

    // ---------------------------------------------------------------------------------------------
    // 🌊 2. ENERGY FLOW: Continuously moving energy stream around the display border
    // ---------------------------------------------------------------------------------------------
    private fun drawEnergyFlow(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val totalLength = pathData.activePathLength
        if (totalLength <= 0f) return

        val baseThicknessPx = config.thicknessDp * density
        val effectiveColor = getFinalColor(currentColor)

        // Soft ambient background track
        trackPaint.color = EffectColorUtils.withAlpha(effectiveColor, 40)
        trackPaint.strokeWidth = baseThicknessPx * 0.6f
        canvas.drawPath(pathData.activePath, trackPaint)

        val flowLen = totalLength * 0.45f
        val flowPos = (animationTimeSeconds * 0.38f % 1.0f) * totalLength

        segmentPath.reset()
        val startD = (flowPos - flowLen * 0.5f).coerceAtLeast(0f)
        val stopD = (flowPos + flowLen * 0.5f).coerceAtMost(totalLength)
        pathData.activeMeasure.getSegment(startD, stopD, segmentPath, true)

        applyGlowPaints(effectiveColor, baseThicknessPx * 1.25f)
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(segmentPath, outerGlowPaint)
            canvas.drawPath(segmentPath, glowPaint)
        }

        corePaint.color = effectiveColor
        corePaint.strokeWidth = baseThicknessPx * 1.05f
        canvas.drawPath(segmentPath, corePaint)
    }

    // ---------------------------------------------------------------------------------------------
    // 🌈 3. SPECTRUM CHARGE: Seamless flowing multi-color spectrum with zero banding
    // ---------------------------------------------------------------------------------------------
    private fun drawSpectrumCharge(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val bounds = pathData.bounds
        val phase = (animationTimeSeconds * 0.3f) % 1.0f

        val rainbowColors = intArrayOf(
            Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED
        )
        val sweep = SweepGradient(
            bounds.centerX(),
            bounds.centerY(),
            rainbowColors,
            floatArrayOf(0f, 0.17f, 0.33f, 0.50f, 0.67f, 0.83f, 1.0f)
        )
        val matrix = android.graphics.Matrix()
        matrix.setRotate(phase * 360f, bounds.centerX(), bounds.centerY())
        sweep.setLocalMatrix(matrix)

        applyGlowPaints(Color.WHITE, baseThicknessPx)
        glowPaint.shader = sweep
        outerGlowPaint.shader = sweep
        corePaint.shader = sweep

        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(pathData.activePath, outerGlowPaint)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        corePaint.strokeWidth = baseThicknessPx
        canvas.drawPath(pathData.activePath, corePaint)

        glowPaint.shader = null
        outerGlowPaint.shader = null
        corePaint.shader = null
    }

    // ---------------------------------------------------------------------------------------------
    // 🔥 4. PLASMA CHARGE: GPU-friendly procedural multi-harmonic plasma wave
    // ---------------------------------------------------------------------------------------------
    private fun drawPlasmaCharge(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val warmColor = getFinalColor(0xFFFF3D00.toInt())
        val yellowColor = getFinalColor(0xFFFFEA00.toInt())

        // Procedural multi-frequency sine wave modulation
        val plasma = (sin(animationTimeSeconds * 3.5) * cos(animationTimeSeconds * 2.2) * 0.3f + 0.7f).toFloat()

        applyGlowPaints(warmColor, baseThicknessPx * (1.2f + 0.4f * plasma))
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(pathData.activePath, outerGlowPaint)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        corePaint.color = yellowColor
        corePaint.strokeWidth = baseThicknessPx * (0.85f + 0.2f * plasma)
        canvas.drawPath(pathData.activePath, corePaint)
    }

    // ---------------------------------------------------------------------------------------------
    // 💎 5. CRYSTAL CHARGE: Sharp highlights + soft crystalline luminescence (Blue + Cyan + White)
    // ---------------------------------------------------------------------------------------------
    private fun drawCrystalCharge(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val crystalColor = getFinalColor(0xFF00E5FF.toInt())

        val prismPhase = (sin(animationTimeSeconds * 1.1) * 0.4f + 0.6f).toFloat()
        applyGlowPaints(crystalColor, baseThicknessPx * (1.1f + 0.3f * prismPhase))

        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(pathData.activePath, outerGlowPaint)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        corePaint.color = Color.WHITE
        corePaint.strokeWidth = baseThicknessPx * 0.75f
        canvas.drawPath(pathData.activePath, corePaint)
    }

    // ---------------------------------------------------------------------------------------------
    // ☄️ 6. COMET CHARGE: Bright energy head traveling around edge with fading tail
    // ---------------------------------------------------------------------------------------------
    private fun drawCometCharge(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val totalLength = pathData.activePathLength
        if (totalLength <= 0f) return

        val baseThicknessPx = config.thicknessDp * density
        val effectiveColor = getFinalColor(currentColor)

        trackPaint.color = EffectColorUtils.withAlpha(effectiveColor, 30)
        trackPaint.strokeWidth = baseThicknessPx * 0.5f
        canvas.drawPath(pathData.activePath, trackPaint)

        val cometPos = (animationTimeSeconds * 0.42f % 1.0f) * totalLength
        val tailLen = totalLength * 0.35f

        segmentPath.reset()
        val startD = (cometPos - tailLen).coerceAtLeast(0f)
        val stopD = cometPos
        pathData.activeMeasure.getSegment(startD, stopD, segmentPath, true)

        applyGlowPaints(effectiveColor, baseThicknessPx * 1.3f)
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(segmentPath, outerGlowPaint)
            canvas.drawPath(segmentPath, glowPaint)
        }

        corePaint.color = effectiveColor
        corePaint.strokeWidth = baseThicknessPx
        canvas.drawPath(segmentPath, corePaint)

        // Luminous Comet Head
        pathData.activeMeasure.getPosTan(cometPos, tempPos, tempTan)
        sparkPaint.color = Color.WHITE
        canvas.drawCircle(tempPos[0], tempPos[1], baseThicknessPx * 0.85f, sparkPaint)
        sparkPaint.color = EffectColorUtils.withAlpha(effectiveColor, 180)
        canvas.drawCircle(tempPos[0], tempPos[1], baseThicknessPx * 1.6f, sparkPaint)
    }

    // ---------------------------------------------------------------------------------------------
    // ✨ 7. SPARK CHARGE: Bounded energetic micro-sparks traversing the perimeter
    // ---------------------------------------------------------------------------------------------
    private fun drawSparkCharge(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val totalLength = pathData.activePathLength
        if (totalLength <= 0f) return

        val baseThicknessPx = config.thicknessDp * density
        val effectiveColor = getFinalColor(currentColor)

        // Dim base track
        trackPaint.color = EffectColorUtils.withAlpha(effectiveColor, 65)
        trackPaint.strokeWidth = baseThicknessPx * 0.7f
        canvas.drawPath(pathData.activePath, trackPaint)

        particles.forEach { p ->
            p.progress = (p.progress + deltaSeconds * 0.5f * p.speed) % 1.0f
            val dist = p.progress * totalLength
            pathData.activeMeasure.getPosTan(dist, tempPos, tempTan)

            val jitter = sin(animationTimeSeconds * 12f + p.progress * 20f).toFloat() * 3f * density
            val nx = -tempTan[1]
            val ny = tempTan[0]
            val px = tempPos[0] + nx * jitter
            val py = tempPos[1] + ny * jitter

            sparkPaint.color = Color.WHITE
            canvas.drawCircle(px, py, p.size * density, sparkPaint)
            sparkPaint.color = EffectColorUtils.withAlpha(effectiveColor, 160)
            canvas.drawCircle(px, py, p.size * 2f * density, sparkPaint)
        }
    }

    // ---------------------------------------------------------------------------------------------
    // 🌀 8. SPIRAL FLOW: Geometry-aware continuous border flow around corners
    // ---------------------------------------------------------------------------------------------
    private fun drawSpiralFlow(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val totalLength = pathData.activePathLength
        if (totalLength <= 0f) return

        val baseThicknessPx = config.thicknessDp * density
        val effectiveColor = getFinalColor(currentColor)

        val wave1 = (animationTimeSeconds * 0.3f % 1.0f) * totalLength
        val wave2 = ((animationTimeSeconds * 0.3f + 0.5f) % 1.0f) * totalLength
        val segLen = totalLength * 0.38f

        applyGlowPaints(effectiveColor, baseThicknessPx * 1.15f)

        // Wave 1
        segmentPath.reset()
        pathData.activeMeasure.getSegment(wave1.coerceAtLeast(0f), (wave1 + segLen).coerceAtMost(totalLength), segmentPath, true)
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(segmentPath, outerGlowPaint)
            canvas.drawPath(segmentPath, glowPaint)
        }
        corePaint.color = effectiveColor
        corePaint.strokeWidth = baseThicknessPx
        canvas.drawPath(segmentPath, corePaint)

        // Wave 2
        segmentPath.reset()
        pathData.activeMeasure.getSegment(wave2.coerceAtLeast(0f), (wave2 + segLen).coerceAtMost(totalLength), segmentPath, true)
        canvas.drawPath(segmentPath, corePaint)
    }

    // ---------------------------------------------------------------------------------------------
    // 🌌 9. AURORA CHARGE: Soft flowing multi-stop aurora gradient
    // ---------------------------------------------------------------------------------------------
    private fun drawAuroraCharge(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val bounds = pathData.bounds

        val colors = if (config.gradientColors.size >= 2) {
            config.gradientColors.map { getFinalColor(it.toInt()) }.toIntArray()
        } else {
            intArrayOf(
                getFinalColor(0xFF00E676.toInt()),
                getFinalColor(0xFF00E5FF.toInt()),
                getFinalColor(0xFF7C4DFF.toInt()),
                getFinalColor(0xFFFF4081.toInt())
            )
        }

        val phase = (animationTimeSeconds * 0.25f) % 1.0f
        val sweep = SweepGradient(bounds.centerX(), bounds.centerY(), colors, null)
        val matrix = android.graphics.Matrix()
        matrix.setRotate(phase * 360f, bounds.centerX(), bounds.centerY())
        sweep.setLocalMatrix(matrix)

        applyGlowPaints(Color.WHITE, baseThicknessPx * 1.3f)
        glowPaint.shader = sweep
        outerGlowPaint.shader = sweep
        corePaint.shader = sweep

        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(pathData.activePath, outerGlowPaint)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        corePaint.strokeWidth = baseThicknessPx
        canvas.drawPath(pathData.activePath, corePaint)

        glowPaint.shader = null
        outerGlowPaint.shader = null
        corePaint.shader = null
    }

    // ---------------------------------------------------------------------------------------------
    // 🔋 10. BATTERY FILL: Perimeter represents actual battery percentage (smoothly interpolated)
    // ---------------------------------------------------------------------------------------------
    private fun drawBatteryFill(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val totalLength = pathData.activePathLength
        if (totalLength <= 0f) return

        val fraction = (animatedBatteryPct / 100f).coerceIn(0.01f, 1.0f)
        val fillLength = totalLength * fraction
        val baseThicknessPx = config.thicknessDp * density
        val effectiveColor = getFinalColor(currentColor)

        // Dim track background
        trackPaint.color = EffectColorUtils.withAlpha(effectiveColor, (25 * config.brightness).toInt())
        trackPaint.strokeWidth = baseThicknessPx * 0.7f
        canvas.drawPath(pathData.activePath, trackPaint)

        // Filled segment
        segmentPath.reset()
        pathData.activeMeasure.getSegment(0f, fillLength, segmentPath, true)

        applyGlowPaints(effectiveColor, baseThicknessPx)
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(segmentPath, outerGlowPaint)
            canvas.drawPath(segmentPath, glowPaint)
        }

        corePaint.color = effectiveColor
        corePaint.strokeWidth = baseThicknessPx
        canvas.drawPath(segmentPath, corePaint)

        // Glowing head node
        pathData.activeMeasure.getPosTan(fillLength, tempPos, tempTan)
        val pulsePhase = (sin(animationTimeSeconds * 3.5 * PI) * 0.5f + 0.5f).toFloat()
        val headRadius = baseThicknessPx * (0.9f + pulsePhase * 0.35f)
        sparkPaint.color = Color.WHITE
        canvas.drawCircle(tempPos[0], tempPos[1], headRadius * 0.7f, sparkPaint)
        sparkPaint.color = EffectColorUtils.withAlpha(effectiveColor, (180 * config.brightness).toInt())
        canvas.drawCircle(tempPos[0], tempPos[1], headRadius * 1.4f, sparkPaint)
    }

    // ---------------------------------------------------------------------------------------------
    // ⚡ 11. LIGHTNING WAVE: Controlled procedural electric wave with anti-flash safety
    // ---------------------------------------------------------------------------------------------
    private fun drawLightningWave(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val totalLength = pathData.activePathLength
        if (totalLength <= 0f) return

        val baseThicknessPx = config.thicknessDp * density
        val effectiveColor = getFinalColor(currentColor)
        val speedFactor = if (config.reduceFlashing) 0.3f else 0.55f

        val wavePos = (animationTimeSeconds * speedFactor % 1.0f) * totalLength
        val waveLen = totalLength * 0.4f

        trackPaint.color = EffectColorUtils.withAlpha(effectiveColor, 45)
        trackPaint.strokeWidth = baseThicknessPx * 0.6f
        canvas.drawPath(pathData.activePath, trackPaint)

        segmentPath.reset()
        pathData.activeMeasure.getSegment((wavePos - waveLen * 0.5f).coerceAtLeast(0f), (wavePos + waveLen * 0.5f).coerceAtMost(totalLength), segmentPath, true)

        applyGlowPaints(effectiveColor, baseThicknessPx * 1.35f)
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(segmentPath, outerGlowPaint)
            canvas.drawPath(segmentPath, glowPaint)
        }

        corePaint.color = effectiveColor
        corePaint.strokeWidth = baseThicknessPx * 1.1f
        canvas.drawPath(segmentPath, corePaint)

        pathData.activeMeasure.getPosTan(wavePos, tempPos, tempTan)
        sparkPaint.color = Color.WHITE
        canvas.drawCircle(tempPos[0], tempPos[1], baseThicknessPx * 0.85f, sparkPaint)
    }

    // ---------------------------------------------------------------------------------------------
    // 💫 12. ENERGY BURST (Continuous / Loop)
    // ---------------------------------------------------------------------------------------------
    private fun drawEnergyBurstContinuous(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val burstColor = getFinalColor(config.connectionBurstColorHex.toInt())

        val burstProgress = (animationTimeSeconds * 0.65f) % 1.0f
        val pulse = (1.0f - burstProgress)

        applyGlowPaints(burstColor, baseThicknessPx * (1.5f + pulse * 1.5f))
        if (config.glowIntensity > 0.05f) {
            canvas.drawPath(pathData.activePath, outerGlowPaint)
            canvas.drawPath(pathData.activePath, glowPaint)
        }

        corePaint.color = Color.WHITE
        corePaint.strokeWidth = baseThicknessPx * (0.8f + pulse * 0.6f)
        canvas.drawPath(pathData.activePath, corePaint)
    }

    // ---------------------------------------------------------------------------------------------
    // 💫 ENERGY BURST INTRO (Charger Connected -> Burst -> Main animation)
    // ---------------------------------------------------------------------------------------------
    private fun drawEnergyBurstIntro(canvas: Canvas, progress: Float) {
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val burstColor = getFinalColor(config.connectionBurstColorHex.toInt())

        val waveSweep = pathData.activePathLength * progress
        segmentPath.reset()
        pathData.activeMeasure.getSegment(0f, waveSweep, segmentPath, true)

        val intensity = (1f - progress * 0.4f) * config.connectionBurstIntensity
        applyGlowPaints(burstColor, baseThicknessPx * (1.8f * intensity))
        canvas.drawPath(segmentPath, outerGlowPaint)
        canvas.drawPath(segmentPath, glowPaint)

        corePaint.color = Color.WHITE
        corePaint.strokeWidth = baseThicknessPx * 1.3f
        canvas.drawPath(segmentPath, corePaint)
    }

    // ---------------------------------------------------------------------------------------------
    // 🏆 FULL BATTERY CELEBRATION EFFECT (Gold Sweep → Ambient Glow → Fade)
    // ---------------------------------------------------------------------------------------------
    private fun drawFullBatteryCelebration(canvas: Canvas, deltaSeconds: Float) {
        val pathData = pathHelper.pathData
        celebrationPhase += deltaSeconds * 0.65f

        val goldColor = getFinalColor(0xFFFFD700.toInt())
        val emeraldColor = getFinalColor(0xFF00E676.toInt())
        val baseThicknessPx = config.thicknessDp * density

        if (celebrationPhase < 1.0f) {
            val sweepLen = pathData.activePathLength * celebrationPhase
            segmentPath.reset()
            pathData.activeMeasure.getSegment(0f, sweepLen, segmentPath, true)
            applyGlowPaints(goldColor, baseThicknessPx * 1.8f)
            canvas.drawPath(segmentPath, outerGlowPaint)
            canvas.drawPath(segmentPath, glowPaint)
            corePaint.color = emeraldColor
            corePaint.strokeWidth = baseThicknessPx * 1.2f
            canvas.drawPath(segmentPath, corePaint)
        } else if (celebrationPhase < 2.5f) {
            val pulse = (sin((celebrationPhase - 1.0f) * 2.0 * PI) * 0.5f + 0.5f).toFloat()
            applyGlowPaints(goldColor, baseThicknessPx * (1.6f + pulse * 1.0f))
            canvas.drawPath(pathData.activePath, outerGlowPaint)
            canvas.drawPath(pathData.activePath, glowPaint)
            corePaint.color = Color.WHITE
            corePaint.strokeWidth = baseThicknessPx
            canvas.drawPath(pathData.activePath, corePaint)
        } else {
            isFullBatteryCelebration = false
        }
    }

    // ---------------------------------------------------------------------------------------------
    // 📊 BATTERY HUD & PERCENTAGE DISPLAY OVERLAY (Center / Top / Bottom)
    // ---------------------------------------------------------------------------------------------
    private fun drawBatteryHud(canvas: Canvas) {
        if (!config.showBatteryPercentage || config.percentageSize == PercentageDisplaySize.HIDDEN) return

        val bounds = pathHelper.pathData.bounds
        if (bounds.width() <= 0f || bounds.height() <= 0f) return

        val pct = animatedBatteryPct.toInt()
        val centerX = bounds.centerX()
        val centerY = when (config.percentagePosition) {
            PercentageDisplayPosition.TOP -> bounds.top + 80f * density
            PercentageDisplayPosition.CENTER -> bounds.centerY()
            PercentageDisplayPosition.BOTTOM -> bounds.bottom - 110f * density
        }

        val fontSizePx = config.percentageSize.fontSizeSp * density
        val effectiveColor = getFinalColor(currentColor)

        // Draw clean rounded pill card background
        val pillWidth = fontSizePx * 3.6f
        val pillHeight = fontSizePx * 1.8f
        tempRectF.set(
            centerX - pillWidth / 2f,
            centerY - pillHeight / 2f,
            centerX + pillWidth / 2f,
            centerY + pillHeight / 2f
        )

        hudBgPaint.color = Color.argb(180, 10, 16, 26)
        canvas.drawRoundRect(tempRectF, 24f * density, 24f * density, hudBgPaint)

        hudBorderPaint.color = EffectColorUtils.withAlpha(effectiveColor, 120)
        hudBorderPaint.strokeWidth = 1.5f * density
        canvas.drawRoundRect(tempRectF, 24f * density, 24f * density, hudBorderPaint)

        // Percentage text
        hudTextPaint.textSize = fontSizePx
        hudTextPaint.color = Color.WHITE
        hudTextPaint.setShadowLayer(8f * density, 0f, 0f, effectiveColor)
        val textY = centerY - ((hudTextPaint.descent() + hudTextPaint.ascent()) / 2f)
        canvas.drawText("⚡ $pct%", centerX, textY, hudTextPaint)
        hudTextPaint.clearShadowLayer()

        // Optional Charging Speed subtext
        if (config.showChargingSpeed && sessionState.chargingSpeed != ChargingSpeedTier.UNKNOWN) {
            hudSubTextPaint.textSize = (fontSizePx * 0.35f).coerceAtLeast(11f * density)
            hudSubTextPaint.color = EffectColorUtils.withAlpha(effectiveColor, 220)
            val subTextY = centerY + pillHeight / 2f + 16f * density
            val speedLabel = sessionState.chargingSpeed.label
            canvas.drawText(speedLabel, centerX, subTextY, hudSubTextPaint)
        }
    }

    private var adaptiveBrightnessFactor: Float = 1.0f
    private var activeThermalProfile: com.example.model.ChargingThermalProfile = com.example.model.ChargingThermalProfile.BALANCED

    fun setAdaptiveBrightnessFactor(factor: Float) {
        this.adaptiveBrightnessFactor = factor.coerceIn(0.1f, 1.0f)
    }

    fun setThermalProfile(profile: com.example.model.ChargingThermalProfile) {
        this.activeThermalProfile = profile
    }

    private fun getFinalColor(baseColor: Int, alphaMultiplier: Float = 1.0f): Int {
        var brightness = config.brightness.coerceIn(0f, 1f) * adaptiveBrightnessFactor
        if (config.enableFastChargeBoost &&
            (sessionState.chargingSpeed == ChargingSpeedTier.FAST || sessionState.chargingSpeed == ChargingSpeedTier.VERY_FAST)) {
            brightness = (brightness * 1.15f).coerceAtMost(1.0f)
        }
        val opacity = config.lightingOpacity.coerceIn(0f, 1f) * fadeOutAlpha * alphaMultiplier
        return EffectColorUtils.applyColorControls(
            baseColor,
            brightness = brightness,
            opacity = opacity,
            intensity = config.effectIntensity
        )
    }

    private fun applyGlowPaints(color: Int, thicknessPx: Float) {
        var glowIntensity = config.glowIntensity.coerceIn(0f, 1f) * fadeOutAlpha
        if (config.enableFastChargeBoost &&
            (sessionState.chargingSpeed == ChargingSpeedTier.FAST || sessionState.chargingSpeed == ChargingSpeedTier.VERY_FAST)) {
            glowIntensity = (glowIntensity * 1.2f).coerceAtMost(1.0f)
        }
        if (sessionState.isThermallyConstrained) {
            glowIntensity *= 0.65f
        }

        val glowSpread = config.glowSpread.coerceIn(0.5f, 2.5f)

        val alpha = when (config.glowFalloff) {
            GlowFalloff.SOFT -> (80 * glowIntensity).toInt().coerceIn(0, 255)
            GlowFalloff.SMOOTH -> (130 * glowIntensity).toInt().coerceIn(0, 255)
            GlowFalloff.SHARP -> (180 * glowIntensity).toInt().coerceIn(0, 255)
        }

        outerGlowPaint.color = EffectColorUtils.withAlpha(color, (alpha * 0.4f).toInt())
        outerGlowPaint.strokeWidth = thicknessPx * (1.8f + 1.5f * glowSpread)

        glowPaint.color = EffectColorUtils.withAlpha(color, alpha)
        glowPaint.strokeWidth = thicknessPx * (1.2f + 0.8f * glowSpread)
    }

    private fun drawTargetReachedCelebration(canvas: Canvas, deltaSeconds: Float) {
        targetReachedPhase += deltaSeconds * 1.5f
        val pathData = pathHelper.pathData
        val baseThicknessPx = config.thicknessDp * density
        val targetColorInt = when (targetReachedColorMode) {
            com.example.model.TargetColorMode.AUTOMATIC -> Color.rgb(0, 229, 255)
            com.example.model.TargetColorMode.GOLD -> Color.rgb(255, 215, 0)
            com.example.model.TargetColorMode.CUSTOM -> targetReachedCustomColor.toInt()
        }

        val sweepPulse = (sin(targetReachedPhase * 3.5f) * 0.5f + 0.5f)
        val celebrationColor = EffectColorUtils.withAlpha(targetColorInt, (200 + 55 * sweepPulse).toInt())
        applyGlowPaints(celebrationColor, baseThicknessPx * 1.4f)

        // Draw double pulsing perimeter
        canvas.drawPath(pathData.fullPath, outerGlowPaint)
        canvas.drawPath(pathData.fullPath, glowPaint)
        corePaint.color = celebrationColor
        corePaint.strokeWidth = baseThicknessPx * 1.2f
        canvas.drawPath(pathData.fullPath, corePaint)

        // Draw sparkling target notification pill in center
        val centerX = pathData.bounds.centerX()
        val centerY = pathData.bounds.centerY() - 60f * density
        val pillWidth = 220f * density
        val pillHeight = 44f * density
        val rect = RectF(centerX - pillWidth / 2f, centerY - pillHeight / 2f, centerX + pillWidth / 2f, centerY + pillHeight / 2f)

        hudBgPaint.color = Color.argb(220, 10, 22, 35)
        canvas.drawRoundRect(rect, 22f * density, 22f * density, hudBgPaint)

        hudBorderPaint.color = celebrationColor
        hudBorderPaint.strokeWidth = 2f * density
        canvas.drawRoundRect(rect, 22f * density, 22f * density, hudBorderPaint)

        hudTextPaint.textSize = 14f * density
        hudTextPaint.color = Color.WHITE
        val textY = centerY - ((hudTextPaint.descent() + hudTextPaint.ascent()) / 2f)
        canvas.drawText("🎯 Smart Target Reached", centerX, textY, hudTextPaint)
    }

    fun triggerTargetCelebration(
        effect: com.example.model.TargetReachedEffect = com.example.model.TargetReachedEffect.PULSE,
        colorMode: com.example.model.TargetColorMode = com.example.model.TargetColorMode.AUTOMATIC,
        customColor: Long = 0xFF00E5FF
    ) {
        isTargetReachedCelebration = true
        targetReachedPhase = 0f
        targetReachedEffect = effect
        targetReachedColorMode = colorMode
        targetReachedCustomColor = customColor
    }

    fun stopTargetCelebration() {
        isTargetReachedCelebration = false
    }

    fun getCurrentFps(): Float = currentFps
    fun getFrameTimeMs(): Float = currentFrameTimeMs
}
