package com.example.physics

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.sqrt

data class GyroParallaxState(
    val tiltX: Float = 0f,
    val tiltY: Float = 0f,
    val specularAngleDeg: Float = 38f
)

/**
 * Hardware rotation-vector / gravity tilt engine driving subtle 3D liquid-glass parallax
 * and tilt-reactive specular sheen. Uses DisplayManager exclusively for rotation remapping.
 */
class GyroParallaxEngine(context: Context) : SensorEventListener {
    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val displayManager = appContext.getSystemService(DisplayManager::class.java)
    private val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
        ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        ?: sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    private val _state = MutableStateFlow(GyroParallaxState())
    val state: StateFlow<GyroParallaxState> = _state.asStateFlow()

    private var smoothX = 0f
    private var smoothY = 0f
    private var listening = false

    fun start() {
        if (listening || rotationSensor == null) return
        listening = true
        sensorManager?.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        if (!listening) return
        listening = false
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val rawX: Float
        val rawY: Float

        when (event.sensor.type) {
            Sensor.TYPE_GAME_ROTATION_VECTOR,
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
                val (axisX, axisY) = when (rotation) {
                    Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientationAngles)
                rawX = (orientationAngles[2] / 0.55f).coerceIn(-1f, 1f)
                rawY = ((orientationAngles[1] + 0.55f) / 0.55f).coerceIn(-1f, 1f)
            }
            else -> {
                val ax = event.values.getOrElse(0) { 0f }
                val ay = event.values.getOrElse(1) { 0f }
                val az = event.values.getOrElse(2) { 9.8f }
                val norm = sqrt(ax * ax + ay * ay + az * az).coerceAtLeast(1f)
                rawX = (ax / norm).coerceIn(-1f, 1f)
                rawY = (ay / norm).coerceIn(-1f, 1f)
            }
        }

        val alpha = 0.14f
        smoothX += (rawX - smoothX) * alpha
        smoothY += (rawY - smoothY) * alpha
        val angleDeg = Math.toDegrees(atan2(smoothY.toDouble(), smoothX.toDouble())).toFloat()

        _state.value = GyroParallaxState(
            tiltX = smoothX,
            tiltY = smoothY,
            specularAngleDeg = angleDeg
        )
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
