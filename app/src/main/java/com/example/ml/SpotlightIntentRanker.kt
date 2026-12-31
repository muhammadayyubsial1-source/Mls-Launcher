package com.example.ml

import com.example.model.AppCatalog
import com.example.model.AppId
import java.util.Locale
import kotlin.math.min

/**
 * Typo-tolerant Spotlight search ranker combining exact prefix matching,
 * phonetic/command aliases, Levenshtein distance, and launch frequency weights.
 */
object SpotlightIntentRanker {
    private val aliases: Map<AppId, List<String>> = mapOf(
        AppId.COPILOT to listOf("ai", "gemini", "ask", "chat", "assistant", "llm", "smart"),
        AppId.CALCULATOR to listOf("calc", "math", "sum", "divide", "percent"),
        AppId.COMPASS to listOf("north", "bearing", "heading", "direction"),
        AppId.MEASURE to listOf("level", "ruler", "tilt", "bubble", "angle"),
        AppId.FOCUS_TIMER to listOf("pomodoro", "timer", "countdown", "work", "study"),
        AppId.NOTES to listOf("memo", "write", "scratch", "journal"),
        AppId.REMINDERS to listOf("todo", "task", "list", "checklist"),
        AppId.SETTINGS to listOf("prefs", "wallpaper", "physics", "spring", "cloud", "sync", "engine", "daemon", "shizuku", "ram"),
        AppId.WEATHER to listOf("temp", "rain", "forecast", "sun"),
        AppId.REMOTE to listOf("tv", "volume", "control", "cast")
    )

    fun rank(
        rawQuery: String,
        usageFrequency: Map<AppId, Int> = emptyMap(),
        predictedTop: List<AppId> = emptyList(),
        limit: Int = 12
    ): List<AppId> {
        val query = rawQuery.trim().lowercase(Locale.ROOT)
        if (query.isEmpty()) {
            val base = (predictedTop + listOf(
                AppId.COPILOT,
                AppId.CALCULATOR,
                AppId.SETTINGS,
                AppId.COMPASS,
                AppId.WEATHER,
                AppId.NOTES,
                AppId.FOCUS_TIMER,
                AppId.MUSIC
            )).distinct()
            return base.take(limit)
        }

        return AppCatalog.allApps.values.mapNotNull { app ->
            val label = app.label.lowercase(Locale.ROOT)
            val subtitle = app.subtitle.lowercase(Locale.ROOT)
            val aliasList = aliases[app.id].orEmpty()

            var score = when {
                label == query -> 100f
                label.startsWith(query) -> 80f
                label.contains(query) -> 60f
                aliasList.any { it == query } -> 72f
                aliasList.any { it.startsWith(query) } -> 56f
                aliasList.any { it.contains(query) } -> 42f
                subtitle.contains(query) -> 34f
                else -> {
                    val dist = levenshtein(query, label.take(maxOf(query.length + 2, 4)))
                    val fullDist = levenshtein(query, label)
                    val bestDist = min(dist, fullDist)
                    val maxAllowed = if (query.length <= 4) 1 else 2
                    if (bestDist <= maxAllowed) (48f - bestDist * 14f) else 0f
                }
            }

            if (score <= 0f) return@mapNotNull null

            val freqBoost = min((usageFrequency[app.id] ?: 0) * 1.5f, 18f)
            val predBoost = if (app.id in predictedTop) 6f else 0f
            score += freqBoost + predBoost
            app.id to score
        }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }
}
