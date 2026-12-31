package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.ml.SemanticAppClassifier
import com.example.model.AppCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PackageChangeEvent(
    val packageName: String,
    val appLabel: String,
    val actionType: String,
    val suggestedCategory: AppCategory,
    val timestampMs: Long
)

/**
 * Watches Android package install/update/remove broadcasts and auto-classifies apps offline.
 */
class PackageWatcherReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pkgName = intent.data?.schemeSpecificPart ?: return
        val actionLabel = when (action) {
            Intent.ACTION_PACKAGE_ADDED -> "Installed"
            Intent.ACTION_PACKAGE_REMOVED -> "Removed"
            Intent.ACTION_PACKAGE_REPLACED -> "Updated"
            else -> return
        }

        val appLabel = runCatching {
            val pm = context.packageManager
            val info = pm.getApplicationInfo(pkgName, 0)
            pm.getApplicationLabel(info).toString()
        }.getOrElse { pkgName.substringAfterLast('.') }

        val classified = SemanticAppClassifier.classify(appLabel, pkgName)
        val event = PackageChangeEvent(
            packageName = pkgName,
            appLabel = appLabel,
            actionType = actionLabel,
            suggestedCategory = classified.category,
            timestampMs = System.currentTimeMillis()
        )
        _events.value = (listOf(event) + _events.value).take(12)
    }

    companion object {
        private val _events = MutableStateFlow<List<PackageChangeEvent>>(emptyList())
        val events: StateFlow<List<PackageChangeEvent>> = _events.asStateFlow()
    }
}
