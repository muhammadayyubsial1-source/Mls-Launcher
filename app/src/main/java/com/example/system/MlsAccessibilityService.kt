package com.example.system

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * Minimal, privacy-safe AccessibilityService dedicated solely to optional
 * double-tap-to-lock-screen (GLOBAL_ACTION_LOCK_SCREEN on Android 9+ / API 28+).
 * Does NOT request window content retrieval and ignores all accessibility events.
 * On Android 7.0–8.1 (API 24–27) or when disabled, callers fall back to the
 * in-app OLED Sleep / Wake Curtain.
 */
class MlsAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
        _isEnabled.value = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally ignored — zero content inspection.
    }

    override fun onInterrupt() {
        // No-op.
    }

    override fun onDestroy() {
        if (instanceRef?.get() === this) {
            instanceRef = null
        }
        _isEnabled.value = false
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var instanceRef: WeakReference<MlsAccessibilityService>? = null

        private val _isEnabled = MutableStateFlow(false)
        val isEnabled: StateFlow<Boolean> = _isEnabled.asStateFlow()

        /**
         * Locks the device screen without disabling fingerprint/biometric unlock (API 28+).
         * Returns true if the system accepted the lock request, false otherwise.
         */
        fun lockScreen(): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
            val service = instanceRef?.get() ?: return false
            return runCatching {
                service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            }.getOrDefault(false)
        }
    }
}
