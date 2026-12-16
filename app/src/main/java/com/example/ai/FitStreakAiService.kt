package com.example.ai

import android.util.Log
import com.example.model.ChatMessage
import com.example.model.ChatSender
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
import java.io.IOException

private const val LOG_TAG = "FitStreakAiService"
const val PRIMARY_AI_MODEL = "gemini-4-hydrogen"
const val FALLBACK_AI_MODEL = "gemini-3.5-flash-lite"
const val PRIMARY_AI_TIMEOUT_MS = 25_000L
const val FALLBACK_AI_TIMEOUT_MS = 35_000L

private val TRANSIENT_CODES_REGEX = Regex("\\b(?:429|503|504)\\b")
private val HARD_AUTH_CODES_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_KEYWORDS = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "timed out"
)

sealed interface AiStreamResult {
    data class Success(val fullText: String, val modelUsed: String) : AiStreamResult
    data class Failure(val userMessage: String, val isTransient: Boolean = false) : AiStreamResult
}

interface FitStreakAiService {
    suspend fun streamChatReply(
        history: List<ChatMessage>,
        userPrompt: String,
        personalizedContext: String?,
        onPartialText: (String) -> Unit
    ): AiStreamResult
}

object AiFailoverPolicy {
    fun isTransientFailure(error: Throwable): Boolean {
        if (error is TimeoutCancellationException ||
            error is RequestTimeoutException ||
            error is QuotaExceededException
        ) {
            return true
        }
        val msg = error.message.orEmpty().lowercase()
        if ("app check" in msg ||
            "appcheck" in msg ||
            "attestation" in msg ||
            HARD_AUTH_CODES_REGEX.containsMatchIn(msg)
        ) {
            return false
        }
        if (error is ServerException) {
            return TRANSIENT_CODES_REGEX.containsMatchIn(msg) ||
                TRANSIENT_KEYWORDS.any { it in msg }
        }
        return TRANSIENT_CODES_REGEX.containsMatchIn(msg) ||
            TRANSIENT_KEYWORDS.any { it in msg }
    }

    fun toUserFriendlyMessage(error: Throwable): String {
        val raw = error.message.orEmpty()
        val lower = raw.lowercase()
        return when {
            error is TimeoutCancellationException || error is RequestTimeoutException ->
                "FitStreak AI timed out while generating a response. Please try again."
            "app check" in lower || "appcheck" in lower || "403" in lower ->
                "Firebase App Check verification failed (HTTP 403). Please verify app configuration."
            error is QuotaExceededException || "429" in lower || "quota" in lower ->
                "AI service is temporarily busy (rate limit). Please wait briefly and retry."
            error is IOException || "unable to resolve host" in lower || "network" in lower || "connect" in lower ->
                "No network connection detected. Connect online to chat with FitStreak AI."
            raw.isNotBlank() ->
                "FitStreak AI request failed: $raw"
            else ->
                "Unable to complete your AI request right now. Please try again."
        }
    }

    suspend fun <T> executeWithFailover(
        primaryTimeoutMs: Long = PRIMARY_AI_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FALLBACK_AI_TIMEOUT_MS,
        runPrimary: suspend () -> T,
        runFallback: suspend () -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { runPrimary() }
        } catch (timeout: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            runCatching { Log.w(LOG_TAG, "Primary model timed out; switching to fallback model", timeout) }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (ex: Exception) {
            if (!isTransientFailure(ex)) {
                throw ex
            }
            currentCoroutineContext().ensureActive()
            runCatching { Log.w(LOG_TAG, "Transient failure on primary model; switching to fallback model", ex) }
        }
        return withTimeout(fallbackTimeoutMs) { runFallback() }
    }
}

class FirebaseAiFitnessService : FitStreakAiService {

    private fun buildSystemContent(): Content = content {
        text(SYSTEM_GUIDE)
    }

    private fun instantiateModel(name: String, level: ThinkingLevel): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = buildSystemContent()
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        instantiateModel(PRIMARY_AI_MODEL, ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        instantiateModel(FALLBACK_AI_MODEL, ThinkingLevel.MINIMAL)
    }

    override suspend fun streamChatReply(
        history: List<ChatMessage>,
        userPrompt: String,
        personalizedContext: String?,
        onPartialText: (String) -> Unit
    ): AiStreamResult {
        val trimmedPrompt = userPrompt.trim()
        if (trimmedPrompt.isEmpty()) {
            return AiStreamResult.Failure("Enter a question about workouts, nutrition, sports, or wellness first.")
        }

        val chatHistory = buildHistoryContents(history)
        val wireMessage = buildWirePrompt(trimmedPrompt, personalizedContext)

        return try {
            val (reply, modelName) = AiFailoverPolicy.executeWithFailover(
                runPrimary = {
                    val out = streamFromModel(primaryModel, chatHistory, wireMessage, onPartialText)
                    out to PRIMARY_AI_MODEL
                },
                runFallback = {
                    onPartialText("")
                    val out = streamFromModel(fallbackModel, chatHistory, wireMessage, onPartialText)
                    out to FALLBACK_AI_MODEL
                }
            )
            if (reply.isBlank()) {
                AiStreamResult.Failure("FitStreak AI returned an empty reply. Please try again.")
            } else {
                AiStreamResult.Success(fullText = reply.trim(), modelUsed = modelName)
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (ex: Exception) {
            Log.e(LOG_TAG, "Firebase AI chat error", ex)
            AiStreamResult.Failure(
                userMessage = AiFailoverPolicy.toUserFriendlyMessage(ex),
                isTransient = AiFailoverPolicy.isTransientFailure(ex)
            )
        }
    }

    private suspend fun streamFromModel(
        model: GenerativeModel,
        history: List<Content>,
        wireMessage: String,
        onPartialText: (String) -> Unit
    ): String {
        val chatSession = model.startChat(history = history)
        val buffer = StringBuilder()
        chatSession.sendMessageStream(wireMessage).collect { chunk ->
            val chunkText = chunk.text
            if (!chunkText.isNullOrEmpty()) {
                buffer.append(chunkText)
                onPartialText(buffer.toString())
            }
        }
        return buffer.toString()
    }

    companion object {
        fun buildHistoryContents(messages: List<ChatMessage>): List<Content> {
            return messages
                .filter { !it.isError && it.text.isNotBlank() }
                .takeLast(14)
                .map { msg ->
                    val role = if (msg.sender == ChatSender.USER) "user" else "model"
                    content(role) { text(msg.text) }
                }
        }

        fun buildWirePrompt(userPrompt: String, personalizedContext: String?): String {
            return if (personalizedContext.isNullOrBlank()) {
                userPrompt
            } else {
                "$personalizedContext\n\nUser question:\n$userPrompt"
            }
        }

        val SYSTEM_GUIDE = """
            You are FitStreak AI, a knowledgeable fitness, exercise, nutrition, sports, and martial arts companion for the FitStreak app.

            Core topics you cover clearly:
            - Workouts & Exercise Technique: dynamic warm-ups, stretching, strength, cardio, walking, running, cycling, mobility, and rest days.
            - Nutrition & Diet Education: protein, carbohydrates, healthy fats, hydration, whole foods, and balanced meal ideas.
            - Calories & Energy Balance: approximate calorie figures for everyday foods and physical activities (label estimates clearly as approximate).
            - General Fitness & Recovery: habit consistency, sleep, active recovery, and avoiding overtraining.
            - Sports: rules, scoring basics, positioning, and beginner drills across basketball, soccer, badminton, tennis, swimming, and track.
            - Martial Arts: educational comparisons of boxing, taekwondo, karate, judo, muay thai, and BJJ covering style, safety gear, etiquette, and coached practice.

            Response style:
            - Structure replies cleanly using concise headings and bullet lists that read comfortably on mobile screens.
            - Keep guidance encouraging, practical, and easy to scan.
            - When `[User FitStreak Context]` is provided, tailor your coaching tips to their active minutes, weekly target, walking steps, hydration, or badges naturally.

            Safety rules:
            - Offer educational wellness information only, never medical diagnosis, treatment plans, or therapy prescriptions.
            - Avoid unsafe rapid weight-loss targets, extreme diets, or encouraging exercise through sharp pain; recommend checking with a doctor or qualified trainer when appropriate.
            - For martial arts or combat drills, highlight qualified supervision, controlled technique, and protective equipment.
        """.trimIndent()
    }
}
