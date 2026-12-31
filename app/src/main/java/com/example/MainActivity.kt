package com.example

import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.configureAppCheck
import com.example.ui.home.MLSLauncherRoot
import com.example.ui.theme.MLSLauncherTheme
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI/ViewModel/Firebase usage
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            LaunchedEffect(settings.maxRefreshRateEnabled) {
                applyDisplayRefreshRate(settings.maxRefreshRateEnabled)
            }
            MLSLauncherTheme(darkTheme = settings.darkGlassMode) {
                MLSLauncherRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.systemController.startObserving()
        viewModel.startSensors()
        applyDisplayRefreshRate(viewModel.settings.value.maxRefreshRateEnabled)
    }

    override fun onPause() {
        super.onPause()
        viewModel.systemController.stopObserving()
        viewModel.stopSensors()
    }

    /**
     * Requests the display's maximum supported refresh rate (60/90/120/144 Hz) safely
     * across Android 7.0 (API 24) through Android 17 (API 37).
     */
    private fun applyDisplayRefreshRate(preferMax: Boolean) {
        runCatching {
            val dm = getSystemService(DisplayManager::class.java)
            val disp = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return@runCatching
            val attrs = window.attributes
            if (!preferMax) {
                attrs.preferredDisplayModeId = 0
                attrs.preferredRefreshRate = 0f
                window.attributes = attrs
                return@runCatching
            }
            val currentMode = disp.mode
            val bestMode = disp.supportedModes
                .filter { it.physicalWidth == currentMode.physicalWidth && it.physicalHeight == currentMode.physicalHeight }
                .maxByOrNull { it.refreshRate }
                ?: disp.supportedModes.maxByOrNull { it.refreshRate }

            if (bestMode != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    attrs.preferredDisplayModeId = bestMode.modeId
                }
                attrs.preferredRefreshRate = bestMode.refreshRate
                window.attributes = attrs
            }
        }
    }
}
