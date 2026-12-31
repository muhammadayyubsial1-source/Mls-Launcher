package com.example.core

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SystemTelemetry(
    val batteryPercent: Int = 72,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = true,
    val isCellularConnected: Boolean = true,
    val networkLabel: String = "WiFi Call",
    val isTorchOn: Boolean = false,
    val torchAvailable: Boolean = true,
    val brightness: Float = 0.62f,
    val volume: Float = 0.58f,
    val isMuted: Boolean = false,
    val isRotationLocked: Boolean = true
)

class SystemController(private val context: Context) {
    private val tag = "SystemController"
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val _telemetry = MutableStateFlow(SystemTelemetry())
    val telemetry: StateFlow<SystemTelemetry> = _telemetry.asStateFlow()

    private var backFlashCameraId: String? = null
    private var receiverRegistered = false
    private var networkCallbackRegistered = false
    private var torchCallbackRegistered = false

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == backFlashCameraId) {
                _telemetry.value = _telemetry.value.copy(isTorchOn = enabled)
            }
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            intent ?: return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 72
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            _telemetry.value = _telemetry.value.copy(
                batteryPercent = pct.coerceIn(0, 100),
                isCharging = charging
            )
        }
    }

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = refreshNetwork()
        override fun onLost(network: Network) = refreshNetwork()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) =
            refreshNetwork()
    }

    init {
        findTorchCamera()
        refreshAudio()
        refreshBrightness()
        refreshNetwork()
    }

    private fun findTorchCamera() {
        try {
            val ids = cameraManager?.cameraIdList.orEmpty()
            backFlashCameraId = ids.firstOrNull { id ->
                val chars = cameraManager?.getCameraCharacteristics(id)
                val hasFlash = chars?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars?.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            }
            _telemetry.value = _telemetry.value.copy(torchAvailable = backFlashCameraId != null)
        } catch (e: Exception) {
            Log.w(tag, "Unable to inspect camera flash hardware", e)
            _telemetry.value = _telemetry.value.copy(torchAvailable = false)
        }
    }

    fun startObserving() {
        if (!receiverRegistered) {
            try {
                val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                val sticky = context.registerReceiver(batteryReceiver, filter)
                if (sticky != null) {
                    batteryReceiver.onReceive(context, sticky)
                }
                receiverRegistered = true
            } catch (e: Exception) {
                Log.w(tag, "Battery observer registration failed", e)
            }
        }
        if (!networkCallbackRegistered && connectivityManager != null) {
            try {
                val req = NetworkRequest.Builder().build()
                connectivityManager.registerNetworkCallback(req, networkCallback)
                networkCallbackRegistered = true
            } catch (e: Exception) {
                Log.w(tag, "Network callback registration failed", e)
            }
        }
        if (!torchCallbackRegistered && cameraManager != null) {
            try {
                cameraManager.registerTorchCallback(torchCallback, null)
                torchCallbackRegistered = true
            } catch (e: Exception) {
                Log.w(tag, "Torch callback registration failed", e)
            }
        }
        refreshAudio()
        refreshNetwork()
    }

    fun stopObserving() {
        if (receiverRegistered) {
            try {
                context.unregisterReceiver(batteryReceiver)
            } catch (_: Exception) {
            }
            receiverRegistered = false
        }
        if (networkCallbackRegistered && connectivityManager != null) {
            try {
                connectivityManager.unregisterNetworkCallback(networkCallback)
            } catch (_: Exception) {
            }
            networkCallbackRegistered = false
        }
        if (torchCallbackRegistered && cameraManager != null) {
            try {
                cameraManager.unregisterTorchCallback(torchCallback)
            } catch (_: Exception) {
            }
            torchCallbackRegistered = false
        }
    }

    fun refreshNetwork() {
        val cm = connectivityManager ?: return
        try {
            val active = cm.activeNetwork
            val caps = if (active != null) cm.getNetworkCapabilities(active) else null
            val wifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val cell = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            val label = when {
                wifi -> "WiFi Call"
                cell -> "5G"
                else -> "No Service"
            }
            _telemetry.value = _telemetry.value.copy(
                isWifiConnected = wifi,
                isCellularConnected = cell,
                networkLabel = label
            )
        } catch (e: Exception) {
            Log.w(tag, "Failed reading network state", e)
        }
    }

    fun refreshBrightness() {
        try {
            val sys = Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                158
            )
            _telemetry.value = _telemetry.value.copy(
                brightness = (sys / 255f).coerceIn(0.05f, 1f)
            )
        } catch (_: Exception) {
        }
    }

    fun setWindowBrightness(activity: Activity?, fraction: Float) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        _telemetry.value = _telemetry.value.copy(brightness = clamped)
        activity?.let { act ->
            val params = act.window.attributes
            params.screenBrightness = clamped
            act.window.attributes = params
        }
    }

    fun refreshAudio() {
        val am = audioManager ?: return
        try {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val vol = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
            _telemetry.value = _telemetry.value.copy(volume = vol, isMuted = current == 0)
        } catch (_: Exception) {
        }
    }

    fun setVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        _telemetry.value = _telemetry.value.copy(volume = clamped, isMuted = clamped <= 0.01f)
        val am = audioManager ?: return
        try {
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (clamped * max).toInt().coerceIn(0, max)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (e: Exception) {
            Log.w(tag, "Unable to set media volume", e)
        }
    }

    fun toggleTorch(): Boolean {
        val target = !_telemetry.value.isTorchOn
        val camId = backFlashCameraId
        if (camId != null && cameraManager != null) {
            try {
                cameraManager.setTorchMode(camId, target)
                _telemetry.value = _telemetry.value.copy(isTorchOn = target)
                return target
            } catch (e: Exception) {
                Log.w(tag, "Torch toggle failed on hardware, updating visual state", e)
            }
        }
        _telemetry.value = _telemetry.value.copy(isTorchOn = target)
        return target
    }

    fun toggleRotationLock(activity: Activity?): Boolean {
        val locked = !_telemetry.value.isRotationLocked
        _telemetry.value = _telemetry.value.copy(isRotationLocked = locked)
        activity?.requestedOrientation = if (locked) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        return locked
    }

    fun openSystemSettings(action: String = Settings.ACTION_SETTINGS) {
        try {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w(tag, "Cannot launch settings action $action", e)
        }
    }

    fun openDialer() {
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
        }
    }

    fun openBrowser() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openWifiPanel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val panel = Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(panel)
                return
            } catch (_: Exception) {
            }
        }
        openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings() {
        openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openAirplaneSettings() {
        openSystemSettings(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    }

    fun openCellularSettings() {
        openSystemSettings(Settings.ACTION_DATA_ROAMING_SETTINGS)
    }

    fun openCastSettings() {
        openSystemSettings(Settings.ACTION_CAST_SETTINGS)
    }

    fun openSystemVersion() = Build.VERSION.RELEASE ?: "16"
}
