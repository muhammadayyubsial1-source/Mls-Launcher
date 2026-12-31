package com.example.ml

import android.content.Context
import com.example.data.CloudAppUsageRecord
import com.example.model.AppId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.util.Calendar
import kotlin.math.exp

data class AppUsageStatLocal(
    val appId: AppId,
    val launchCount: Int = 0,
    val morningCount: Int = 0,
    val afternoonCount: Int = 0,
    val eveningCount: Int = 0,
    val nightCount: Int = 0,
    val lastLaunchMs: Long = 0L
)

data class SmartStackRecommendation(
    val headline: String,
    val subtitle: String,
    val suggestedApps: List<AppId>
)

/**
 * Lightweight on-device frequency-recency + time-of-day + audio-state scoring matrix
 * predicting top apps and recommending smart widget/dock rotations offline.
 */
class AppPredictionEngine(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("mls_app_prediction", Context.MODE_PRIVATE)
    private val statsMap = mutableMapOf<AppId, AppUsageStatLocal>()

    private val _usageSnapshot = MutableStateFlow<Map<AppId, AppUsageStatLocal>>(emptyMap())
    val usageSnapshot: StateFlow<Map<AppId, AppUsageStatLocal>> = _usageSnapshot.asStateFlow()

    init {
        loadFromPrefs()
    }

    fun recordLaunch(appId: AppId, nowMs: Long = System.currentTimeMillis()): CloudAppUsageRecord {
        val bucket = currentHourBucket(nowMs)
        val existing = statsMap[appId] ?: AppUsageStatLocal(appId)
        val updated = existing.copy(
            launchCount = existing.launchCount + 1,
            morningCount = existing.morningCount + if (bucket == 0) 1 else 0,
            afternoonCount = existing.afternoonCount + if (bucket == 1) 1 else 0,
            eveningCount = existing.eveningCount + if (bucket == 2) 1 else 0,
            nightCount = existing.nightCount + if (bucket == 3) 1 else 0,
            lastLaunchMs = nowMs
        )
        statsMap[appId] = updated
        _usageSnapshot.value = statsMap.toMap()
        saveToPrefs()

        return CloudAppUsageRecord(
            appId = updated.appId.name,
            launchCount = updated.launchCount,
            morningCount = updated.morningCount,
            afternoonCount = updated.afternoonCount,
            eveningCount = updated.eveningCount,
            nightCount = updated.nightCount,
            lastLaunchMs = updated.lastLaunchMs
        )
    }

    fun mergeCloudStats(records: List<CloudAppUsageRecord>) {
        records.forEach { rec ->
            val id = runCatching { AppId.valueOf(rec.appId) }.getOrNull() ?: return@forEach
            val local = statsMap[id] ?: AppUsageStatLocal(id)
            statsMap[id] = AppUsageStatLocal(
                appId = id,
                launchCount = maxOf(local.launchCount, rec.launchCount),
                morningCount = maxOf(local.morningCount, rec.morningCount),
                afternoonCount = maxOf(local.afternoonCount, rec.afternoonCount),
                eveningCount = maxOf(local.eveningCount, rec.eveningCount),
                nightCount = maxOf(local.nightCount, rec.nightCount),
                lastLaunchMs = maxOf(local.lastLaunchMs, rec.lastLaunchMs)
            )
        }
        _usageSnapshot.value = statsMap.toMap()
        saveToPrefs()
    }

    fun allCloudRecords(): List<CloudAppUsageRecord> = statsMap.values.map {
        CloudAppUsageRecord(
            appId = it.appId.name,
            launchCount = it.launchCount,
            morningCount = it.morningCount,
            afternoonCount = it.afternoonCount,
            eveningCount = it.eveningCount,
            nightCount = it.nightCount,
            lastLaunchMs = it.lastLaunchMs
        )
    }

    fun predictTopApps(
        limit: Int = 4,
        headphonesConnected: Boolean = false,
        nowMs: Long = System.currentTimeMillis()
    ): List<AppId> {
        val bucket = currentHourBucket(nowMs)
        val defaults = listOf(
            AppId.COPILOT,
            AppId.CALCULATOR,
            AppId.WEATHER,
            AppId.NOTES,
            AppId.MUSIC,
            AppId.FOCUS_TIMER,
            AppId.COMPASS,
            AppId.SETTINGS
        )

        val scored = AppId.entries.map { id ->
            val stat = statsMap[id]
            val baseFreq = stat?.launchCount?.toFloat() ?: 0f
            val bucketScore = when (bucket) {
                0 -> stat?.morningCount?.toFloat() ?: 0f
                1 -> stat?.afternoonCount?.toFloat() ?: 0f
                2 -> stat?.eveningCount?.toFloat() ?: 0f
                else -> stat?.nightCount?.toFloat() ?: 0f
            }
            val recencyBonus = if (stat != null && stat.lastLaunchMs > 0L) {
                val hoursAgo = ((nowMs - stat.lastLaunchMs).coerceAtLeast(0L)) / 3_600_000.0
                (exp(-hoursAgo / 18.0) * 3.0).toFloat()
            } else 0f

            val audioBonus = if (headphonesConnected && (id == AppId.MUSIC || id == AppId.TV || id == AppId.VOICE_MEMOS)) 3.5f else 0f
            val defaultBonus = if (id in defaults) 0.4f - defaults.indexOf(id) * 0.03f else 0f

            id to (baseFreq * 0.65f + bucketScore * 1.45f + recencyBonus + audioBonus + defaultBonus)
        }

        return scored.sortedByDescending { it.second }.take(limit).map { it.first }
    }

    fun adaptiveDockRecommendation(
        headphonesConnected: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): SmartStackRecommendation {
        val bucket = currentHourBucket(nowMs)
        return when {
            headphonesConnected -> SmartStackRecommendation(
                headline = "Audio Routed Stack",
                subtitle = "Headphones detected — surfacing Music, Voice Memos & Focus",
                suggestedApps = listOf(AppId.MUSIC, AppId.VOICE_MEMOS, AppId.FOCUS_TIMER, AppId.REMOTE)
            )
            bucket == 0 -> SmartStackRecommendation(
                headline = "Morning Briefing Stack",
                subtitle = "Calendar, Weather, Notes & Reminders prioritized",
                suggestedApps = listOf(AppId.WEATHER, AppId.CALENDAR, AppId.NOTES, AppId.REMINDERS)
            )
            bucket == 1 -> SmartStackRecommendation(
                headline = "Deep Work Stack",
                subtitle = "Copilot, Focus Timer, Calculator & Files ready",
                suggestedApps = listOf(AppId.COPILOT, AppId.FOCUS_TIMER, AppId.CALCULATOR, AppId.FILES)
            )
            bucket == 2 -> SmartStackRecommendation(
                headline = "Evening Unwind Stack",
                subtitle = "Music, TV, News & Health Activity promoted",
                suggestedApps = listOf(AppId.MUSIC, AppId.TV, AppId.NEWS, AppId.HEALTH)
            )
            else -> SmartStackRecommendation(
                headline = "Night Wind-Down Stack",
                subtitle = "Clock, Focus Timer, Compass & Notes kept handy",
                suggestedApps = listOf(AppId.CLOCK, AppId.FOCUS_TIMER, AppId.NOTES, AppId.SETTINGS)
            )
        }
    }

    fun frequencyMap(): Map<AppId, Int> = statsMap.mapValues { it.value.launchCount }

    fun clearAll() {
        statsMap.clear()
        _usageSnapshot.value = emptyMap()
        prefs.edit().remove("matrix_v1").apply()
    }

    private fun currentHourBucket(nowMs: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return when (cal.get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> 0
            in 12..17 -> 1
            in 18..22 -> 2
            else -> 3
        }
    }

    private fun saveToPrefs() {
        val root = JSONObject()
        statsMap.forEach { (id, st) ->
            val obj = JSONObject().apply {
                put("l", st.launchCount)
                put("m", st.morningCount)
                put("a", st.afternoonCount)
                put("e", st.eveningCount)
                put("n", st.nightCount)
                put("t", st.lastLaunchMs)
            }
            root.put(id.name, obj)
        }
        prefs.edit().putString("matrix_v1", root.toString()).apply()
    }

    private fun loadFromPrefs() {
        val raw = prefs.getString("matrix_v1", null) ?: return
        runCatching {
            val root = JSONObject(raw)
            root.keys().forEach { key ->
                val id = runCatching { AppId.valueOf(key) }.getOrNull() ?: return@forEach
                val obj = root.getJSONObject(key)
                statsMap[id] = AppUsageStatLocal(
                    appId = id,
                    launchCount = obj.optInt("l", 0),
                    morningCount = obj.optInt("m", 0),
                    afternoonCount = obj.optInt("a", 0),
                    eveningCount = obj.optInt("e", 0),
                    nightCount = obj.optInt("n", 0),
                    lastLaunchMs = obj.optLong("t", 0L)
                )
            }
            _usageSnapshot.value = statsMap.toMap()
        }
    }
}
