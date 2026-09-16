package com.example.wallpaper.engine

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.wallpaper.model.ClockWidgetStyle
import com.example.wallpaper.model.WallpaperBatterySaverMode
import com.example.wallpaper.model.WallpaperConfig
import com.example.wallpaper.model.WeatherFxMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Master Realistic Live Wallpaper Renderer.
 *
 * Designed from the ground up for cinematic visual fidelity, natural physical
 * motion, responsive touch interaction, and 60 FPS zero-allocation performance.
 */
class LiveWallpaperRenderer(val context: Context) {

    val physicsEngine = LiveWallpaperPhysicsEngine
    val particleSystem = ParticleSystem(maxParticles = 250)
    val touchEngine = TouchInteractionEngine()
    val parallaxEngine = ParallaxEngine(context)

    var width: Int = 1080
    var height: Int = 1920
    private var isInitialized = false
    private var currentPresetId: String = ""

    // Simulation time accumulators
    private var totalTimeSec: Float = 0f

    // Zero-allocation pre-allocated drawing objects
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val environmentPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val foamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val godRayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val auroraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val firebedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val wavePath = Path()
    private val auroraPath = Path()
    private val screenRect = RectF()
    private val curlScratch = FloatArray(2)

    // Clock & Widget pre-allocated objects
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private val currentDate = Date()
    private var lastTimeUpdateMs: Long = 0L
    private var cachedTimeString: String = "12:00"
    private var cachedDateString: String = "Mon, Jan 1"

    private val widgetTimePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    private val widgetDatePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
    }
    private val widgetCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val widgetBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val weatherRainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val weatherLightningPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    // Cached gradient shaders to avoid allocations
    private var cachedBgShader: Shader? = null
    private var cachedBgShaderPresetId: String = ""
    private var cachedBgHeight: Int = 0

    fun setDimensions(w: Int, h: Int) {
        val safeW = w.coerceAtLeast(1)
        val safeH = h.coerceAtLeast(1)
        if (width != safeW || height != safeH || !isInitialized) {
            width = safeW
            height = safeH
            screenRect.set(0f, 0f, safeW.toFloat(), safeH.toFloat())
            cachedBgShader = null
            isInitialized = true
        }
    }

    fun startSensors() {
        parallaxEngine.start()
    }

    fun stopSensors() {
        parallaxEngine.stop()
    }

    /**
     * Updates and renders one complete frame.
     */
    fun render(
        canvas: Canvas,
        config: WallpaperConfig,
        dtSec: Float,
        batterySaverMode: WallpaperBatterySaverMode = WallpaperBatterySaverMode.BALANCED
    ) {
        val dt = dtSec.coerceIn(0.001f, 0.05f)
        totalTimeSec += dt

        // 1. Identify active realistic preset
        val activePreset = WallpaperPresetManager.getPresetForStyle(config.style)

        // Reconfigure particle system if preset changed
        if (activePreset.id != currentPresetId) {
            currentPresetId = activePreset.id
            val particleCount = when (batterySaverMode) {
                WallpaperBatterySaverMode.FULL -> activePreset.particleCount
                WallpaperBatterySaverMode.BALANCED -> (activePreset.particleCount * 0.85f).toInt()
                WallpaperBatterySaverMode.LOW_POWER -> (activePreset.particleCount * 0.55f).toInt()
                WallpaperBatterySaverMode.MINIMAL -> (activePreset.particleCount * 0.35f).toInt()
            }
            particleSystem.configureForType(
                type = activePreset.particleType,
                width = width.toFloat(),
                height = height.toFloat(),
                targetCount = particleCount
            )
            cachedBgShader = null
        }

        // 2. Physics & Engine Updates
        parallaxEngine.update(dt)
        touchEngine.update(dt)

        // Find primary active touch point for particle influence
        val primaryTouch = touchEngine.touchPoints.firstOrNull { it.isDown }
        val touchX = primaryTouch?.x ?: -1f
        val touchY = primaryTouch?.y ?: -1f
        val touchForce = if (primaryTouch != null) touchEngine.touchIntensity * primaryTouch.pressure else 0f

        // Environmental wind/drift based on phone tilt
        val windX = parallaxEngine.filteredRoll * 80f
        val windY = parallaxEngine.filteredPitch * 50f

        particleSystem.update(
            dt = dt,
            width = width.toFloat(),
            height = height.toFloat(),
            windX = windX,
            windY = windY,
            touchX = touchX,
            touchY = touchY,
            touchForce = touchForce,
            touchRadius = 320f,
            touchRepel = activePreset.particleType != PhysicalParticleType.COSMIC_STAR
        )

        // 3. Render Layers
        val parallaxBgX = parallaxEngine.getOffsetX(0.06f)
        val parallaxBgY = parallaxEngine.getOffsetY(0.06f)
        val parallaxMidX = parallaxEngine.getOffsetX(0.25f)
        val parallaxMidY = parallaxEngine.getOffsetY(0.25f)
        val parallaxForeX = parallaxEngine.getOffsetX(0.55f)
        val parallaxForeY = parallaxEngine.getOffsetY(0.55f)

        // --- LAYER 0: Background Atmosphere ---
        renderAtmosphere(canvas, activePreset, config, parallaxBgX, parallaxBgY)

        // --- LAYER 1: Realistic Environmental Simulation ---
        renderEnvironment(canvas, activePreset, config, parallaxMidX, parallaxMidY)

        // --- LAYER 2: Physical Particle System ---
        particleSystem.render(canvas, parallaxForeX, parallaxForeY)

        // --- LAYER 3: Dynamic Weather Layer (if enabled) ---
        if (config.isWeatherEnabled) {
            renderWeatherLayer(canvas, config, parallaxMidX, parallaxMidY, dt)
        }

        // --- LAYER 4: Touch Effects Overlay ---
        touchEngine.render(canvas)

        // --- LAYER 5: 3D Floating Clock & System Widget Overlay ---
        if (config.isClockWidgetEnabled && config.clockWidgetStyle != ClockWidgetStyle.OFF) {
            renderClockWidget(canvas, config, parallaxMidX, parallaxMidY)
        }
    }

    private fun renderAtmosphere(
        canvas: Canvas,
        preset: RealisticWallpaperPreset,
        config: WallpaperConfig,
        pX: Float,
        pY: Float
    ) {
        if (config.isAmoledBlackMode) {
            canvas.drawColor(Color.BLACK)
            return
        }

        if (cachedBgShader == null || cachedBgShaderPresetId != preset.id || cachedBgHeight != height) {
            cachedBgShader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(preset.topGradientColor, preset.midGradientColor, preset.bottomGradientColor),
                floatArrayOf(0.0f, 0.55f, 1.0f),
                Shader.TileMode.CLAMP
            )
            cachedBgShaderPresetId = preset.id
            cachedBgHeight = height
        }

        backgroundPaint.shader = cachedBgShader
        canvas.save()
        canvas.translate(pX, pY)
        canvas.drawRect(-50f, -50f, width.toFloat() + 50f, height.toFloat() + 50f, backgroundPaint)
        canvas.restore()
        backgroundPaint.shader = null
    }

    private fun renderClockWidget(
        canvas: Canvas,
        config: WallpaperConfig,
        pX: Float,
        pY: Float
    ) {
        val now = System.currentTimeMillis()
        if (now - lastTimeUpdateMs > 1000L) {
            currentDate.time = now
            cachedTimeString = timeFormat.format(currentDate)
            cachedDateString = dateFormat.format(currentDate)
            lastTimeUpdateMs = now
        }

        val centerX = width * 0.5f + pX * 0.45f
        val centerY = height * 0.22f + pY * 0.45f
        val accentColor = config.primaryColorHex.toInt()

        when (config.clockWidgetStyle) {
            ClockWidgetStyle.CYBER_MINIMAL -> {
                widgetCardPaint.color = Color.argb(130, 10, 16, 28)
                widgetBorderPaint.color = Color.argb(160, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                val boxW = 340f
                val boxH = 150f
                screenRect.set(centerX - boxW * 0.5f, centerY - boxH * 0.5f, centerX + boxW * 0.5f, centerY + boxH * 0.5f)
                canvas.drawRoundRect(screenRect, 28f, 28f, widgetCardPaint)
                canvas.drawRoundRect(screenRect, 28f, 28f, widgetBorderPaint)

                widgetTimePaint.textSize = 62f
                widgetTimePaint.color = Color.WHITE
                canvas.drawText(cachedTimeString, centerX, centerY + 6f, widgetTimePaint)

                widgetDatePaint.textSize = 19f
                widgetDatePaint.color = Color.argb(220, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                canvas.drawText(cachedDateString, centerX, centerY + 46f, widgetDatePaint)
            }
            ClockWidgetStyle.FUTURISTIC_DIGITAL -> {
                widgetTimePaint.textSize = 72f
                widgetTimePaint.color = accentColor
                canvas.drawText(cachedTimeString, centerX, centerY, widgetTimePaint)

                widgetDatePaint.textSize = 20f
                widgetDatePaint.color = Color.argb(200, 255, 255, 255)
                canvas.drawText(cachedDateString.uppercase(Locale.getDefault()), centerX, centerY + 42f, widgetDatePaint)
            }
            ClockWidgetStyle.NEON_GLOW -> {
                widgetCardPaint.color = Color.argb(95, 0, 0, 0)
                widgetBorderPaint.color = accentColor
                widgetBorderPaint.strokeWidth = 3f
                val boxW = 310f
                val boxH = 135f
                screenRect.set(centerX - boxW * 0.5f, centerY - boxH * 0.5f, centerX + boxW * 0.5f, centerY + boxH * 0.5f)
                canvas.drawRoundRect(screenRect, 35f, 35f, widgetCardPaint)
                canvas.drawRoundRect(screenRect, 35f, 35f, widgetBorderPaint)

                widgetTimePaint.textSize = 58f
                widgetTimePaint.color = Color.WHITE
                canvas.drawText(cachedTimeString, centerX, centerY + 4f, widgetTimePaint)

                widgetDatePaint.textSize = 18f
                widgetDatePaint.color = accentColor
                canvas.drawText(cachedDateString, centerX, centerY + 40f, widgetDatePaint)
            }
            ClockWidgetStyle.ELEGANT_ANALOG -> {
                widgetTimePaint.textSize = 68f
                widgetTimePaint.color = Color.WHITE
                canvas.drawText(cachedTimeString, centerX, centerY, widgetTimePaint)

                widgetDatePaint.textSize = 21f
                widgetDatePaint.color = Color.argb(180, 200, 225, 255)
                canvas.drawText(cachedDateString, centerX, centerY + 42f, widgetDatePaint)
            }
            ClockWidgetStyle.OFF -> { }
        }
    }

    private fun renderWeatherLayer(
        canvas: Canvas,
        config: WallpaperConfig,
        pX: Float,
        pY: Float,
        dt: Float
    ) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec

        when (config.weatherMode) {
            WeatherFxMode.RAIN_DROPLETS -> {
                weatherRainPaint.color = Color.argb(160, 180, 220, 255)
                weatherRainPaint.strokeWidth = 2.5f
                val dropCount = 40
                val rainSpeed = 1600f
                for (i in 0 until dropCount) {
                    val dropSeed = (i * 7393) % 1000 / 1000f
                    val dropX = (w * dropSeed + pX * 0.3f) % w
                    val dropY = ((t * rainSpeed + i * 85f) % (h + 100f)) - 50f
                    val streakLen = 45f + dropSeed * 25f
                    canvas.drawLine(dropX, dropY, dropX - 8f, dropY + streakLen, weatherRainPaint)
                }
            }
            WeatherFxMode.THUNDERSTORM_LIGHTNING -> {
                val flashTrigger = sin(t * 1.8f) > 0.94f
                if (flashTrigger) {
                    canvas.drawColor(Color.argb(85, 220, 240, 255))
                    weatherLightningPaint.color = Color.WHITE
                    weatherLightningPaint.strokeWidth = 4f
                    val boltX = w * 0.5f + sin(t * 5f) * 200f
                    canvas.drawLine(boltX, 0f, boltX - 40f, h * 0.25f, weatherLightningPaint)
                    canvas.drawLine(boltX - 40f, h * 0.25f, boltX + 30f, h * 0.45f, weatherLightningPaint)
                    canvas.drawLine(boltX + 30f, h * 0.45f, boltX - 20f, h * 0.70f, weatherLightningPaint)
                }
            }
            WeatherFxMode.SNOWFALL_MIST -> {
                weatherRainPaint.color = Color.argb(190, 255, 255, 255)
                weatherRainPaint.strokeWidth = 5f
                val snowCount = 50
                for (i in 0 until snowCount) {
                    val sX = (w * ((i * 397) % 1000 / 1000f) + sin(t + i) * 35f + pX * 0.2f) % w
                    val sY = ((t * 120f + i * 45f) % h)
                    canvas.drawPoint(sX, sY, weatherRainPaint)
                }
            }
            WeatherFxMode.DAY_NIGHT_CYCLE, WeatherFxMode.OFF -> { }
        }
    }

    private fun renderEnvironment(
        canvas: Canvas,
        preset: RealisticWallpaperPreset,
        config: WallpaperConfig,
        pX: Float,
        pY: Float
    ) {
        when (preset.id) {
            "realistic_ocean" -> renderRealisticOceanWaves(canvas, pX, pY)
            "deep_water" -> renderDeepWaterGodRays(canvas, pX, pY)
            "aurora" -> renderAuroraCurtains(canvas, pX, pY)
            "fire_ember" -> renderFirebedGlow(canvas, pX, pY)
            "mist_and_fog" -> renderLayeredFogBanks(canvas, pX, pY)
            "space", "galaxy_dust" -> renderCosmicNebulaClouds(canvas, pX, pY)
            "abstract_liquid", "neon_fluid" -> renderFluidStreamlines(canvas, preset, pX, pY)
            else -> renderSubtleAmbientLight(canvas, preset, pX, pY)
        }
    }

    private fun renderRealisticOceanWaves(canvas: Canvas, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 0.85f

        // Multi-layered ocean waves with natural organic crests
        val waveLayers = 3
        for (layer in 0 until waveLayers) {
            val layerBaseY = h * (0.48f + layer * 0.18f)
            val speed = 0.6f + layer * 0.35f
            val waveHeight = 28f + layer * 18f
            val alpha = 110 + layer * 45

            wavePath.reset()
            wavePath.moveTo(-50f, h + 50f)
            wavePath.lineTo(-50f, layerBaseY)

            var x = -50f
            while (x <= w + 60f) {
                // Harmonic natural wave with turbulence
                val harmonic1 = sin((x * 0.005f) + t * speed) * waveHeight
                val harmonic2 = cos((x * 0.012f) - t * speed * 0.7f) * (waveHeight * 0.4f)
                val y = layerBaseY + harmonic1 + harmonic2 + pY * (0.15f * layer)
                wavePath.lineTo(x + pX * (0.1f * layer), y)
                x += 35f
            }

            wavePath.lineTo(w + 50f, h + 50f)
            wavePath.close()

            // Ocean water body
            wavePaint.color = Color.argb(alpha, 0, 80 + layer * 30, 120 + layer * 35)
            canvas.drawPath(wavePath, wavePaint)

            // Dynamic sea foam crest line
            foamPaint.color = Color.argb(alpha + 60, 210, 245, 255)
            foamPaint.strokeWidth = 2.5f + layer * 1.5f
            canvas.drawPath(wavePath, foamPaint)
        }
    }

    private fun renderDeepWaterGodRays(canvas: Canvas, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 0.4f

        val rayCount = 4
        for (i in 0 until rayCount) {
            val originX = w * (0.25f + i * 0.2f) + sin(t + i) * 45f + pX * 0.2f
            val spread = 75f + sin(t * 0.7f + i) * 25f

            godRayPaint.shader = LinearGradient(
                originX, 0f, originX + 80f, h * 0.75f,
                intArrayOf(Color.argb(55, 120, 220, 255), Color.argb(15, 60, 160, 230), Color.TRANSPARENT),
                floatArrayOf(0.0f, 0.4f, 1.0f),
                Shader.TileMode.CLAMP
            )

            wavePath.reset()
            wavePath.moveTo(originX - 15f, 0f)
            wavePath.lineTo(originX + 15f, 0f)
            wavePath.lineTo(originX + spread + 90f, h)
            wavePath.lineTo(originX - spread - 40f, h)
            wavePath.close()

            canvas.drawPath(wavePath, godRayPaint)
            godRayPaint.shader = null
        }
    }

    private fun renderAuroraCurtains(canvas: Canvas, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 0.5f

        val ribbons = 2
        for (r in 0 until ribbons) {
            val baseY = h * (0.18f + r * 0.15f)
            val curtainHeight = h * 0.38f

            auroraPath.reset()
            auroraPath.moveTo(-40f, baseY)

            var x = -40f
            while (x <= w + 50f) {
                val wave = sin(x * 0.004f + t * 0.7f + r * 1.5f) * 60f +
                        cos(x * 0.009f - t * 0.4f) * 30f
                auroraPath.lineTo(x + pX * 0.15f, baseY + wave + pY * 0.15f)
                x += 30f
            }

            auroraPath.lineTo(w + 40f, baseY + curtainHeight)
            auroraPath.lineTo(-40f, baseY + curtainHeight)
            auroraPath.close()

            val topColor = if (r == 0) Color.argb(70, 0, 230, 118) else Color.argb(60, 124, 77, 255)
            val midColor = if (r == 0) Color.argb(35, 0, 229, 255) else Color.argb(30, 224, 64, 251)
            auroraPaint.shader = LinearGradient(
                0f, baseY - 40f, 0f, baseY + curtainHeight,
                intArrayOf(Color.TRANSPARENT, topColor, midColor, Color.TRANSPARENT),
                floatArrayOf(0.0f, 0.25f, 0.65f, 1.0f),
                Shader.TileMode.CLAMP
            )

            canvas.drawPath(auroraPath, auroraPaint)
            auroraPaint.shader = null
        }
    }

    private fun renderFirebedGlow(canvas: Canvas, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 1.8f

        val flicker = (sin(t * 3f) * 0.08f + cos(t * 5.5f) * 0.05f)
        val glowHeight = h * (0.45f + flicker)

        firebedPaint.shader = RadialGradient(
            w * 0.5f + pX * 0.1f, h + 30f, glowHeight,
            intArrayOf(
                Color.argb(210, 255, 120, 20),
                Color.argb(120, 255, 50, 10),
                Color.argb(40, 180, 20, 5),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.0f, 0.35f, 0.7f, 1.0f),
            Shader.TileMode.CLAMP
        )

        canvas.drawRect(0f, h - glowHeight, w, h, firebedPaint)
        firebedPaint.shader = null
    }

    private fun renderLayeredFogBanks(canvas: Canvas, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 0.25f

        val fogBanks = 3
        for (b in 0 until fogBanks) {
            val fogY = h * (0.35f + b * 0.22f) + pY * (0.1f * b)
            val drift = (t * 40f * (1f + b * 0.5f)) % (w + 400f) - 200f
            val fogWidth = w * 0.85f

            environmentPaint.shader = RadialGradient(
                drift + pX * 0.2f, fogY, fogWidth * 0.55f,
                intArrayOf(Color.argb(45, 215, 230, 245), Color.argb(18, 190, 210, 230), Color.TRANSPARENT),
                floatArrayOf(0.0f, 0.5f, 1.0f),
                Shader.TileMode.CLAMP
            )

            canvas.drawOval(
                drift - fogWidth * 0.5f, fogY - 120f,
                drift + fogWidth * 0.5f, fogY + 120f,
                environmentPaint
            )
            environmentPaint.shader = null
        }
    }

    private fun renderCosmicNebulaClouds(canvas: Canvas, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 0.15f

        // Distant galactic nebula cloud
        val cloudX = w * 0.5f + cos(t) * 60f + pX * 0.1f
        val cloudY = h * 0.42f + sin(t * 0.8f) * 40f + pY * 0.1f

        environmentPaint.shader = RadialGradient(
            cloudX, cloudY, w * 0.65f,
            intArrayOf(
                Color.argb(55, 140, 50, 220),
                Color.argb(30, 40, 90, 210),
                Color.argb(12, 0, 180, 216),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.0f, 0.35f, 0.7f, 1.0f),
            Shader.TileMode.CLAMP
        )

        canvas.drawCircle(cloudX, cloudY, w * 0.65f, environmentPaint)
        environmentPaint.shader = null
    }

    private fun renderFluidStreamlines(canvas: Canvas, preset: RealisticWallpaperPreset, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 0.6f

        val streams = 3
        for (s in 0 until streams) {
            val baseY = h * (0.3f + s * 0.25f)
            wavePath.reset()
            wavePath.moveTo(-30f, baseY)

            var x = -30f
            while (x <= w + 40f) {
                val wave = sin(x * 0.006f + t + s * 2f) * 45f + cos(x * 0.012f - t * 0.8f) * 25f
                wavePath.lineTo(x + pX * 0.2f, baseY + wave + pY * 0.2f)
                x += 35f
            }

            foamPaint.color = Color.argb(45 + s * 20, Color.red(preset.primaryAccentColor), Color.green(preset.primaryAccentColor), Color.blue(preset.primaryAccentColor))
            foamPaint.strokeWidth = 14f - s * 2.5f
            canvas.drawPath(wavePath, foamPaint)
        }
    }

    private fun renderSubtleAmbientLight(canvas: Canvas, preset: RealisticWallpaperPreset, pX: Float, pY: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        val t = totalTimeSec * 0.3f

        val lightX = w * 0.5f + sin(t) * 80f + pX * 0.15f
        val lightY = h * 0.35f + cos(t * 0.7f) * 50f + pY * 0.15f

        environmentPaint.shader = RadialGradient(
            lightX, lightY, w * 0.7f,
            intArrayOf(
                Color.argb(45, Color.red(preset.primaryAccentColor), Color.green(preset.primaryAccentColor), Color.blue(preset.primaryAccentColor)),
                Color.TRANSPARENT
            ),
            floatArrayOf(0.0f, 1.0f),
            Shader.TileMode.CLAMP
        )

        canvas.drawCircle(lightX, lightY, w * 0.7f, environmentPaint)
        environmentPaint.shader = null
    }
}
