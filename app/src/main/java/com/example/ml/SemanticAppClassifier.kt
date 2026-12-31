package com.example.ml

import com.example.model.AppCategory
import java.util.Locale

data class ClassificationResult(
    val category: AppCategory,
    val confidence: Float,
    val matchedSignal: String
)

/**
 * Offline semantic classifier mapping app labels and package names into App Library categories.
 */
object SemanticAppClassifier {
    private val keywordTable: Map<AppCategory, List<String>> = mapOf(
        AppCategory.SOCIAL to listOf("chat", "msg", "message", "call", "dial", "phone", "social", "mail", "slack", "discord", "telegram", "whatsapp", "facetime", "meet", "zoom", "insta", "snap", "reddit", "twitter", "x."),
        AppCategory.ENTERTAINMENT to listOf("music", "spotify", "audio", "podcast", "radio", "video", "stream", "tv", "movie", "netflix", "youtube", "game", "arcade", "play", "news", "twitch", "remote"),
        AppCategory.CREATIVITY to listOf("camera", "photo", "gallery", "lens", "edit", "draw", "paint", "studio", "voice", "memo", "record", "design", "figma", "canva", "lightroom", "cut"),
        AppCategory.PRODUCTIVITY to listOf("note", "task", "todo", "remind", "calendar", "doc", "sheet", "slide", "pdf", "file", "drive", "wallet", "bank", "pay", "finance", "money", "crypto", "budget", "office", "notion", "outlook"),
        AppCategory.AI_TOOLS to listOf("ai", "gemini", "copilot", "gpt", "claude", "llm", "assistant", "shortcut", "auto", "prompt", "bot", "smart"),
        AppCategory.SUGGESTIONS to listOf("weather", "health", "fit", "step", "sleep", "run", "focus", "timer", "pomodoro", "meditate"),
        AppCategory.UTILITIES to listOf("calc", "compass", "measure", "level", "ruler", "magnif", "clock", "alarm", "setting", "pass", "vault", "key", "map", "nav", "gps", "browser", "safari", "chrome", "qr", "scan", "tool", "clean")
    )

    fun classify(label: String, packageName: String = ""): ClassificationResult {
        val haystack = "${label.lowercase(Locale.ROOT)} ${packageName.lowercase(Locale.ROOT)}"
        var bestCategory = AppCategory.UTILITIES
        var bestHits = 0
        var bestKeyword = "default"

        keywordTable.forEach { (category, keywords) ->
            var hits = 0
            var firstHit = ""
            keywords.forEach { kw ->
                if (haystack.contains(kw)) {
                    hits += 1
                    if (firstHit.isEmpty()) firstHit = kw
                }
            }
            if (hits > bestHits) {
                bestHits = hits
                bestCategory = category
                bestKeyword = firstHit
            }
        }

        val confidence = if (bestHits == 0) 0.35f else (0.58f + bestHits * 0.14f).coerceAtMost(0.98f)
        return ClassificationResult(bestCategory, confidence, bestKeyword)
    }
}
