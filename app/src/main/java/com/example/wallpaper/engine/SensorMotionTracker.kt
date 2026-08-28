package com.example.wallpaper.engine

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.wallpaper.model.CinematicMotionPreset
import com.example.wallpaper.model.WallpaperMotionSensitivity
import com.example.wallpaper.model.WallpaperParallaxStrength
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class CinematicCameraState(
    var posX: Float = 0f,
    var posY: Float = 0f,
    var depthShift: Float = 1.0f,
    var tiltRollRad: Float = 0f,
    var tiltPitchRad: Float = 0f,
    var rotationDeg: Float = 0f
)

class SensorMotionTracker(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationVector = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val gyroscope = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isListening = false
    private var isSensorAvailable = false

    // Raw sensor targets
    private var rawTargetTiltX = 0f
    private var rawTargetTiltY = 0f
    private var rawTargetRoll = 0f

    // Neutral Calibration offsets
    private var calibrationOffsetX = 0f
    private var calibrationOffsetY = 0f

    // Spring-damper Camera Physics State
    private var cameraX = 0f
    private var cameraY = 0f
    private var cameraVelX = 0f
    private var cameraVelY = 0f
    private var cameraTiltRoll = 0f
    private var cameraTiltPitch = 0f

    // Cinematic continuous harmonic phase
    private var autoCinematicPhase = 0f

    // Virtual Camera Output
    val cameraState = CinematicCameraState()

    init {
        isSensorAvailable = (rotationVector != null || gyroscope != null || accelerometer != null)
    }

    fun startListening() {
        if (isListening || sensorManager == null) return

        when {
            rotationVector != null -> {
                sensorManager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_GAME)
                isListening = true
            }
            gyroscope != null -> {
                sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_GAME)
                isListening = true
            }
            accelerometer != null -> {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
                isListening = true
            }
        }
    }

    fun stopListening() {
        if (!isListening) return
        sensorManager?.unregisterListener(this)
        isListening = false
    }

    fun setCalibration(offsetX: Float, offsetY: Float) {
        this.calibrationOffsetX = offsetX
        this.calibrationOffsetY = offsetY
    }

    fun calibrateCurrentAsNeutral(): Pair<Float, Float> {
        calibrationOffsetX = rawTargetTiltX
        calibrationOffsetY = rawTargetTiltY
        return Pair(calibrationOffsetX, calibrationOffsetY)
    }

    fun resetCalibration(): Pair<Float, Float> {
        calibrationOffsetX = 0f
        calibrationOffsetY = 0f
        return Pair(0f, 0f)
    }

    fun update(
        deltaTimeSec: Float,
        parallaxStrength: WallpaperParallaxStrength,
        motionSensitivity: WallpaperMotionSensitivity,
        customSensitivityPercent: Int,
        cinematicPreset: CinematicMotionPreset,
        isMotionLocked: Boolean,
        isReducedMotion: Boolean,
        simulatedTiltX: Float? = null,
        simulatedTiltY: Float? = null
    ): CinematicCameraState {
        val dt = deltaTimeSec.coerceIn(0.001f, 0.05f)

        // Calculate sensitivity factor
        val sensitivity = when (motionSensitivity) {
            WallpaperMotionSensitivity.LOW -> 0.5f
            WallpaperMotionSensitivity.NORMAL -> 1.0f
            WallpaperMotionSensitivity.HIGH -> 1.5f
            WallpaperMotionSensitivity.CUSTOM -> (customSensitivityPercent / 50f).coerceIn(0.0f, 2.0f)
        } * (if (isReducedMotion) 0.2f else 1.0f)

        val strength = parallaxStrength.factor * (if (isReducedMotion) 0.3f else 1.0f)

        // Continuous Auto Cinematic Motion Drift (Harmonic Lissajous curves)
        autoCinematicPhase += dt * 0.45f * cinematicPreset.speedMultiplier
        val autoDriftX = sin(autoCinematicPhase) * 0.25f * cinematicPreset.lightDriftFactor
        val autoDriftY = cos(autoCinematicPhase * 0.72f + (PI.toFloat() / 4f)) * 0.20f * cinematicPreset.lightDriftFactor
        val autoDriftDolly = 1.0f + sin(autoCinematicPhase * 0.5f) * 0.04f

        var desiredTargetX = 0f
        var desiredTargetY = 0f
        var desiredRoll = 0f

        if (simulatedTiltX != null && simulatedTiltY != null) {
            desiredTargetX = simulatedTiltX * strength * sensitivity
            desiredTargetY = simulatedTiltY * strength * sensitivity
            desiredRoll = simulatedTiltX * 4.5f * strength
        } else if (parallaxStrength == WallpaperParallaxStrength.OFF || isMotionLocked || !isSensorAvailable) {
            // Pure cinematic gentle drift
            desiredTargetX = autoDriftX * strength
            desiredTargetY = autoDriftY * strength
            desiredRoll = autoDriftX * 2.0f * strength
        } else {
            // Calibrated sensor inputs combined with subtle cinematic drift
            val calibX = (rawTargetTiltX - calibrationOffsetX).coerceIn(-1.5f, 1.5f)
            val calibY = (rawTargetTiltY - calibrationOffsetY).coerceIn(-1.5f, 1.5f)

            desiredTargetX = (calibX * strength * sensitivity) + (autoDriftX * 0.4f)
            desiredTargetY = (calibY * strength * sensitivity) + (autoDriftY * 0.4f)
            desiredRoll = (calibX * 5.0f * strength * sensitivity).coerceIn(-12f, 12f)
        }

        // Spring-Damper Interpolation for Filmic Camera Glide
        // F = -k * (x - target) - c * v
        val springK = 18.0f // Spring stiffness
        val dampingC = cinematicPreset.cameraDamping * 12.0f // Damping factor

        val forceX = -springK * (cameraX - desiredTargetX) - dampingC * cameraVelX
        val forceY = -springK * (cameraY - desiredTargetY) - dampingC * cameraVelY

        cameraVelX += forceX * dt
        cameraVelY += forceY * dt

        cameraX += cameraVelX * dt
        cameraY += cameraVelY * dt

        // Camera tilt roll smoothing
        cameraTiltRoll += (desiredRoll - cameraTiltRoll) * (dt * 6.0f)
        cameraTiltPitch = cameraY * 0.15f

        // Safe bounds clamping to prevent content leaving visible screen
        val maxDisplacement = 0.85f
        cameraX = cameraX.coerceIn(-maxDisplacement, maxDisplacement)
        cameraY = cameraY.coerceIn(-maxDisplacement, maxDisplacement)

        cameraState.posX = cameraX
        cameraState.posY = cameraY
        cameraState.depthShift = autoDriftDolly
        cameraState.tiltRollRad = (cameraTiltRoll * (PI.toFloat() / 180f))
        cameraState.tiltPitchRad = cameraTiltPitch
        cameraState.rotationDeg = cameraTiltRoll

        return cameraState
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                val rotationMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotationMatrix, orientation)
                // pitch (x), roll (y)
                rawTargetTiltX = (orientation[2] / (PI.toFloat() / 3f)).coerceIn(-1.5f, 1.5f)
                rawTargetTiltY = (orientation[1] / (PI.toFloat() / 3f)).coerceIn(-1.5f, 1.5f)
            }
            Sensor.TYPE_GYROSCOPE -> {
                val dt = 0.016f
                rawTargetTiltX = (rawTargetTiltX + event.values[1] * dt * 0.9f).coerceIn(-1.3f, 1.3f)
                rawTargetTiltY = (rawTargetTiltY + event.values[0] * dt * 0.9f).coerceIn(-1.3f, 1.3f)
                // Passive decay toward center
                rawTargetTiltX *= 0.985f
                rawTargetTiltY *= 0.985f
            }
            Sensor.TYPE_ACCELEROMETER -> {
                rawTargetTiltX = (-event.values[0] / 6.0f).coerceIn(-1.3f, 1.3f)
                rawTargetTiltY = (event.values[1] / 6.0f).coerceIn(-1.3f, 1.3f)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun isSensorSupported(): Boolean = isSensorAvailable
    fun getActiveSensorName(): String = when {
        rotationVector != null -> "Rotation Vector (6-axis 3D)"
        gyroscope != null -> "Gyroscope (3-axis Precision)"
        accelerometer != null -> "Accelerometer (3-axis Gravity)"
        else -> "Cinematic Motion Engine (Stationary Fallback)"
    }
}
