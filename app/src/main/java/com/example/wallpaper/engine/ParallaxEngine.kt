package com.example.wallpaper.engine

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.abs

/**
 * High-precision Parallax Engine providing subtle, realistic depth responses
 * to phone movement using low-pass filtered gyroscope and accelerometer hardware.
 */
class ParallaxEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val rotationVectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    var isMotionEnabled: Boolean = true
    var sensitivity: Float = 1.0f
    var maxOffsetPx: Float = 55f

    // Filtered camera coordinates (range -1f to 1f)
    var rawPitch: Float = 0f
    var rawRoll: Float = 0f
    var filteredPitch: Float = 0f
    var filteredRoll: Float = 0f

    // Spring velocities
    private var pitchVel = floatArrayOf(0f)
    private var rollVel = floatArrayOf(0f)

    private var isListening: Boolean = false

    fun start() {
        if (isListening || sensorManager == null) return
        val activeSensor = rotationVectorSensor ?: gravitySensor ?: accelerometer
        if (activeSensor != null) {
            sensorManager.registerListener(this, activeSensor, SensorManager.SENSOR_DELAY_GAME)
            isListening = true
        }
    }

    fun stop() {
        if (!isListening) return
        sensorManager?.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || !isMotionEnabled) return

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                // event.values[0]: x*sin(theta/2), [1]: y*sin(theta/2)
                val rX = event.values[0]
                val rY = event.values[1]
                rawRoll = (rX * 2.2f).coerceIn(-1.5f, 1.5f)
                rawPitch = (rY * 2.2f).coerceIn(-1.5f, 1.5f)
            }
            Sensor.TYPE_GRAVITY, Sensor.TYPE_ACCELEROMETER -> {
                val gX = event.values[0] / SensorManager.GRAVITY_EARTH
                val gY = event.values[1] / SensorManager.GRAVITY_EARTH
                rawRoll = (-gX * 1.5f).coerceIn(-1.5f, 1.5f)
                rawPitch = (gY * 1.5f - 0.5f).coerceIn(-1.5f, 1.5f)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    /**
     * Physics update tick to calculate smooth, inertia-driven camera angles.
     */
    fun update(dt: Float) {
        val safeDt = dt.coerceIn(0.001f, 0.05f)

        if (!isMotionEnabled) {
            // Smoothly return to center
            filteredRoll = LiveWallpaperPhysicsEngine.expDecay(filteredRoll, 0f, 6.0f, safeDt)
            filteredPitch = LiveWallpaperPhysicsEngine.expDecay(filteredPitch, 0f, 6.0f, safeDt)
            return
        }

        val targetRoll = (rawRoll * sensitivity).coerceIn(-1.0f, 1.0f)
        val targetPitch = (rawPitch * sensitivity).coerceIn(-1.0f, 1.0f)

        // Spring-damped smooth glide
        filteredRoll = LiveWallpaperPhysicsEngine.updateSpring(
            currentPos = filteredRoll,
            targetPos = targetRoll,
            velRef = rollVel,
            stiffness = 65f,
            damping = 11f,
            dt = safeDt
        )
        filteredPitch = LiveWallpaperPhysicsEngine.updateSpring(
            currentPos = filteredPitch,
            targetPos = targetPitch,
            velRef = pitchVel,
            stiffness = 65f,
            damping = 11f,
            dt = safeDt
        )
    }

    /**
     * Computes the horizontal pixel offset for a given depth layer.
     * [depthFactor]: 0.05f (deep background) to 0.8f (foreground)
     */
    fun getOffsetX(depthFactor: Float): Float {
        return (filteredRoll * maxOffsetPx * depthFactor).coerceIn(-maxOffsetPx * 1.2f, maxOffsetPx * 1.2f)
    }

    /**
     * Computes the vertical pixel offset for a given depth layer.
     * [depthFactor]: 0.05f (deep background) to 0.8f (foreground)
     */
    fun getOffsetY(depthFactor: Float): Float {
        return (filteredPitch * maxOffsetPx * depthFactor).coerceIn(-maxOffsetPx * 1.2f, maxOffsetPx * 1.2f)
    }
}
