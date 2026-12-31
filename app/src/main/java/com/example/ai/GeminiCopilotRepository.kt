package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiCopilotRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class CopilotModelChoice(val label: String, val modelName: String, val badge: String) {
    HYDROGEN("Hydrogen", "gemini-4-hydrogen", "Smart"),
    FLASH_LITE("Flash-Lite", "gemini-3.5-flash-lite", "Instant")
}

enum class CopilotRolePreset(val label: String, val instruction: String) {
    ASSISTANT(
        "Assistant",
        "You are a concise, helpful mobile OS Copilot built into MLS Launcher. Answer clearly in short paragraphs suitable for a phone screen."
    ),
    CONCISE(
        "Quick",
        "Reply in 1 to 2 crisp sentences maximum. No filler, direct factual answer."
    ),
    PLANNER(
        "Planner",
        "Organize schedules, checklists, and ideas into clean scannable action steps."
    ),
    CODER(
        "Builder",
        "Give practical, concise technical answers and clean examples."
    )
}

class GeminiCopilotRepository {
    private val primaryHydrogen by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, CopilotRolePreset.ASSISTANT.instruction)
    }

    private val fastFlashLite by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, CopilotRolePreset.CONCISE.instruction)
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemInstructionText) }
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to Flash-Lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back to Flash-Lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /** Ultra-low-latency streaming quick answer for Spotlight search. */
    suspend fun streamQuickAnswer(
        query: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = "Give a brief, direct answer (max 3 short sentences) for a mobile Spotlight search: $query"
        return withTimeout(FALLBACK_TIMEOUT_MS) {
            val accumulated = StringBuilder()
            fastFlashLite.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    /** Multi-turn streaming Copilot chat with automatic Hydrogen -> Flash-Lite failover. */
    suspend fun streamChatTurn(
        history: List<Content>,
        userMessage: String,
        modelChoice: CopilotModelChoice,
        rolePreset: CopilotRolePreset,
        onChunk: (String) -> Unit
    ): String {
        val primary = when (modelChoice) {
            CopilotModelChoice.HYDROGEN -> createModel(
                "gemini-4-hydrogen",
                ThinkingLevel.LOW,
                rolePreset.instruction
            )
            CopilotModelChoice.FLASH_LITE -> createModel(
                "gemini-3.5-flash-lite",
                ThinkingLevel.MINIMAL,
                rolePreset.instruction
            )
        }
        val fallback = createModel(
            "gemini-3.5-flash-lite",
            ThinkingLevel.MINIMAL,
            rolePreset.instruction
        )

        return if (modelChoice == CopilotModelChoice.FLASH_LITE) {
            withTimeout(FALLBACK_TIMEOUT_MS) {
                streamWithModel(fallback, history, userMessage, onChunk)
            }
        } else {
            runWithFallback(primary, fallback) { model ->
                streamWithModel(model, history, userMessage, onChunk)
            }
        }
    }

    private suspend fun streamWithModel(
        model: GenerativeModel,
        history: List<Content>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String {
        val chat = model.startChat(history = history)
        val accumulated = StringBuilder()
        chat.sendMessageStream(userMessage).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                onChunk(accumulated.toString())
            }
        }
        return accumulated.toString()
    }
}
