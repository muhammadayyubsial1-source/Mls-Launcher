package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HardwareEnvironmentState(
    val ambientLux: Float? = null,
    val isPocketNear: Boolean = false,
    val batteryTempCelsius: Float = 0f,
    val isCharging: Boolean = false,
    val audioRouteLabel: String = "Speaker",
    val headphonesConnected: Boolean = false,
    val screenInteractive: Boolean = true
)

/**
 * Monitors real ambient light lux, proximity pocket-mode, battery temperature/charging,
 * audio output routing (Bluetooth/wired), and screen interactive state.
 */
class HardwareSensorMonitor(context: Context) : SensorEventListener {
    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager

    private val lightSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    private val _state = MutableStateFlow(HardwareEnvironmentState())
    val state: StateFlow<HardwareEnvironmentState> = _state.asStateFlow()

    private var observing = false

    private val envReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_BATTERY_CHANGED -> {
                    val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                    _state.value = _state.value.copy(
                        batteryTempCelsius = tempTenths / 10f,
                        isCharging = charging
                    )
                }
                Intent.ACTION_SCREEN_OFF -> {
                    _state.value = _state.value.copy(screenInteractive = false)
                }
                Intent.ACTION_SCREEN_ON -> {
                    _state.value = _state.value.copy(screenInteractive = true)
                    refreshAudioRouting()
                }
                Intent.ACTION_HEADSET_PLUG,
                AudioManager.ACTION_AUDIO_BECOMING_NOISY -> refreshAudioRouting()
            }
        }
    }

    fun start() {
        if (observing) return
        observing = true

        lightSensor?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        proximitySensor?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_HEADSET_PLUG)
            addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(appContext, envReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            appContext.registerReceiver(envReceiver, filter)
        }

        _state.value = _state.value.copy(
            screenInteractive = powerManager?.isInteractive ?: true
        )
        refreshAudioRouting()
    }

    fun stop() {
        if (!observing) return
        observing = false
        sensorManager?.unregisterListener(this)
        runCatching { appContext.unregisterReceiver(envReceiver) }
    }

    fun refreshAudioRouting() {
        val devices = audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
        val hasBt = devices.any {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && it.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
        }
        val hasWired = devices.any {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET
        }
        val label = when {
            hasBt -> "Bluetooth Audio"
            hasWired -> "Wired Headset"
            else -> "Speaker"
        }
        _state.value = _state.value.copy(
            audioRouteLabel = label,
            headphonesConnected = hasBt || hasWired
        )
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_LIGHT -> {
                _state.value = _state.value.copy(ambientLux = event.values.firstOrNull())
            }
            Sensor.TYPE_PROXIMITY -> {
                val dist = event.values.firstOrNull() ?: return
                val maxRange = event.sensor.maximumRange.coerceAtLeast(1f)
                _state.value = _state.value.copy(isPocketNear = dist < minOf(4f, maxRange))
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
