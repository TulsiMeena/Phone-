package com.example.view

import android.content.Context
import android.graphics.Canvas
import android.os.Build
import android.util.AttributeSet
import android.view.Choreographer
import android.view.Display
import android.view.RoundedCorner
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import com.example.charging.ChargingAnimationRenderer
import com.example.engine.PerformanceMetrics
import com.example.model.ChargingAnimationConfig
import com.example.model.ChargingSessionState
import com.example.model.CustomGradient
import com.example.model.EdgeLightingConfig
import com.example.renderer.EdgeLightingRenderer

class EdgeLightingOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr), Choreographer.FrameCallback {

    private val density = context.resources.displayMetrics.density
    private var displayRefreshRate: Float = 60f

    private val renderer: EdgeLightingRenderer
    private val chargingRenderer: ChargingAnimationRenderer
    private var isAnimating: Boolean = false
    private var isChargingMode: Boolean = false
    private var config: EdgeLightingConfig = EdgeLightingConfig()
    private var customGradients: List<CustomGradient> = emptyList()

    private var detectedCornerRadiusPx: Float? = null
    private var insetTop: Float = 0f
    private var insetBottom: Float = 0f
    private var insetLeft: Float = 0f
    private var insetRight: Float = 0f

    init {
        setLayerType(LAYER_TYPE_HARDWARE, null)
        isFocusable = false
        isClickable = false

        displayRefreshRate = try {
            val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? android.hardware.display.DisplayManager
            val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
            if (display != null) {
                display.refreshRate
            } else {
                val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                @Suppress("DEPRECATION")
                windowManager?.defaultDisplay?.refreshRate ?: 60f
            }
        } catch (_: Throwable) {
            60f
        }

        renderer = EdgeLightingRenderer(density = density, refreshRateHz = displayRefreshRate)
        chargingRenderer = ChargingAnimationRenderer(density = density, refreshRateHz = displayRefreshRate)
    }

    fun setConfig(newConfig: EdgeLightingConfig, gradients: List<CustomGradient> = emptyList()) {
        this.config = newConfig
        this.customGradients = gradients
        renderer.setConfig(newConfig, gradients)
        updateRendererBounds()
        postInvalidateOnAnimation()
    }

    fun setChargingMode(
        active: Boolean,
        chargingConfig: ChargingAnimationConfig = ChargingAnimationConfig(),
        sessionState: ChargingSessionState = ChargingSessionState(),
        adaptiveBrightness: Float = 1.0f,
        thermalProfile: com.example.model.ChargingThermalProfile = com.example.model.ChargingThermalProfile.BALANCED
    ) {
        this.isChargingMode = active
        chargingRenderer.setConfig(chargingConfig)
        chargingRenderer.setSessionState(sessionState)
        chargingRenderer.setAdaptiveBrightnessFactor(adaptiveBrightness)
        chargingRenderer.setThermalProfile(thermalProfile)
        updateRendererBounds()
        if (active) {
            startAnimation()
        }
        postInvalidateOnAnimation()
    }

    fun triggerChargingCelebration() {
        chargingRenderer.triggerFullBatteryCelebration()
        postInvalidateOnAnimation()
    }

    fun triggerTargetCelebration(
        effect: com.example.model.TargetReachedEffect = com.example.model.TargetReachedEffect.PULSE,
        colorMode: com.example.model.TargetColorMode = com.example.model.TargetColorMode.AUTOMATIC,
        customColor: Long = 0xFF00E5FF
    ) {
        chargingRenderer.triggerTargetCelebration(effect, colorMode, customColor)
        postInvalidateOnAnimation()
    }

    fun startAnimation() {
        if (!isAnimating) {
            isAnimating = true
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun stopAnimation() {
        isAnimating = false
        Choreographer.getInstance().removeFrameCallback(this)
        postInvalidateOnAnimation()
    }

    fun getPerformanceMetrics(): PerformanceMetrics {
        return renderer.getPerformanceMetrics()
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (isAnimating && isAttachedToWindow && visibility == VISIBLE) {
            invalidate()
            Choreographer.getInstance().postFrameCallback(this)
        } else {
            isAnimating = false
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (config.isEnabled || isAnimating) {
            startAnimation()
        }
    }

    override fun onDetachedFromWindow() {
        stopAnimation()
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        if (visibility == VISIBLE) {
            if (config.isEnabled) startAnimation()
        } else {
            stopAnimation()
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        updateRendererBounds()
    }

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val topLeftCorner = insets.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)
            val topRightCorner = insets.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT)
            val radius = topLeftCorner?.radius ?: topRightCorner?.radius
            if (radius != null && radius > 0) {
                detectedCornerRadiusPx = radius.toFloat()
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val systemInsets = insets.getInsets(WindowInsets.Type.systemBars())
            insetTop = systemInsets.top.toFloat() * 0.08f
            insetBottom = systemInsets.bottom.toFloat() * 0.08f
            insetLeft = systemInsets.left.toFloat() * 0.08f
            insetRight = systemInsets.right.toFloat() * 0.08f
        }

        updateRendererBounds()
        return super.onApplyWindowInsets(insets)
    }

    private fun updateRendererBounds() {
        val width = width.toFloat()
        val height = height.toFloat()
        if (width <= 0 || height <= 0) return

        renderer.updateBounds(
            width = width,
            height = height,
            insetTop = insetTop,
            insetBottom = insetBottom,
            insetLeft = insetLeft,
            insetRight = insetRight,
            customCornerRadiusPx = detectedCornerRadiusPx
        )

        chargingRenderer.updateBounds(
            width = width,
            height = height,
            insetTop = insetTop,
            insetBottom = insetBottom,
            insetLeft = insetLeft,
            insetRight = insetRight,
            customCornerRadiusPx = detectedCornerRadiusPx
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val currentNanos = System.nanoTime()
        if (isChargingMode) {
            chargingRenderer.draw(canvas, currentNanos)
        } else {
            renderer.draw(canvas, currentNanos)
        }
    }
}
