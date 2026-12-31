package com.example.system

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LiveNotificationItem(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postedAtMs: Long,
    val isPromoFiltered: Boolean
)

/**
 * Real NotificationListenerService feeding Dynamic Island waveforms, unread badges,
 * and basic offline promo/spam noise filtering when the user grants Notification Access.
 */
class MlsNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        refreshSnapshot()
    }

    override fun onListenerDisconnected() {
        _isConnected.value = false
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshSnapshot()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshSnapshot()
    }

    private fun refreshSnapshot() {
        val current = runCatching { activeNotifications }.getOrNull().orEmpty()
        val parsed = current
            .filter { !it.isOngoing && it.packageName != packageName }
            .map { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
                val promo = isLikelyPromo("$title $text")
                LiveNotificationItem(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title.ifBlank { sbn.packageName.substringAfterLast('.') },
                    text = text,
                    postedAtMs = sbn.postTime,
                    isPromoFiltered = promo
                )
            }
            .sortedByDescending { it.postedAtMs }

        _notifications.value = parsed.take(25)
        _unreadCount.value = parsed.count { !it.isPromoFiltered }
        _promoFilteredCount.value = parsed.count { it.isPromoFiltered }
        _perPackageCounts.value = parsed
            .filter { !it.isPromoFiltered }
            .groupingBy { it.packageName }
            .eachCount()
    }

    private fun isLikelyPromo(content: String): Boolean {
        val lower = content.lowercase()
        val tokens = listOf("% off", "flash sale", "limited time", "unsubscribe", "promo code", "sponsored")
        return tokens.any { lower.contains(it) }
    }

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _notifications = MutableStateFlow<List<LiveNotificationItem>>(emptyList())
        val notifications: StateFlow<List<LiveNotificationItem>> = _notifications.asStateFlow()

        private val _unreadCount = MutableStateFlow(0)
        val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

        private val _promoFilteredCount = MutableStateFlow(0)
        val promoFilteredCount: StateFlow<Int> = _promoFilteredCount.asStateFlow()

        private val _perPackageCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
        val perPackageCounts: StateFlow<Map<String, Int>> = _perPackageCounts.asStateFlow()
    }
}
