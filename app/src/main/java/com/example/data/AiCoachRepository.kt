package com.example.data

import android.util.Log
import com.example.core.FormatUtils
import com.example.model.PersonalManifesto
import com.example.model.SmartGoal
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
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
import org.json.JSONObject

class AiCoachRepository {
    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(
                    "You are 'My Dream Life AI Coach' inside the Vision Board app. " +
                        "Help users convert dreams into realistic SMART goals, action plans, Personal Manifestos, " +
                        "habit consistency strategies, and Indian Rupee (₹) savings plans. " +
                        "Be warm, practical, scientifically grounded, and never claim visualization alone guarantees success. " +
                        "Respond fluently in Hindi (Devanagari) or English matching the user's language."
                )
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val smartGoalSchema = Schema.obj(
        properties = mapOf(
            "goalName" to Schema.string(description = "Specific SMART goal title"),
            "category" to Schema.string(description = "One of Health & Fitness, Family & Relationships, Career & Business, Money & Financial Freedom, Dream House, Dream Car, Travel & Experiences, Personal Growth, Spiritual Growth, Lifestyle"),
            "targetValue" to Schema.double(description = "Numeric target value (e.g. 300000 or 200)"),
            "unit" to Schema.string(description = "Measurement unit such as INR, Sessions, Pages, Kg"),
            "whyMatters" to Schema.string(description = "Why this goal matters"),
            "challenges" to Schema.string(description = "Key possible challenges"),
            "resources" to Schema.string(description = "Required resources"),
            "actionPlan" to Schema.string(description = "Concise step-by-step action plan")
        )
    )

    private fun smartGoalConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = smartGoalSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryGoalModel by lazy {
        Firebase.ai.generativeModel("gemini-4-hydrogen", generationConfig = smartGoalConfig(ThinkingLevel.LOW))
    }

    private val fallbackGoalModel by lazy {
        Firebase.ai.generativeModel("gemini-3.5-flash-lite", generationConfig = smartGoalConfig(ThinkingLevel.MINIMAL))
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryChatModel,
        fallback: GenerativeModel = fallbackChatModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamCoachReply(
        history: List<Content>,
        userMessage: String,
        userContextSummary: String,
        onDelta: (String) -> Unit
    ): String {
        val enrichedPrompt = if (history.isEmpty()) {
            "User Context Snapshot:\n$userContextSummary\n\nUser Question:\n$userMessage"
        } else {
            userMessage
        }
        return runWithFallback { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun streamManifestoDraft(
        manifesto: PersonalManifesto,
        isHindi: Boolean,
        activeYear: Int = FormatUtils.currentYear(),
        onDelta: (String) -> Unit
    ): String {
        val langHint = if (isHindi) "Write in inspiring, clear Hindi (Devanagari script)." else "Write in clear, grounded, inspiring English."
        val prompt = """
            Generate a cohesive, action-oriented $activeYear Personal Manifesto (6 to 9 short paragraphs, first person) based on these reflections:
            - Who am I: ${manifesto.whoAmI}
            - Person to become: ${manifesto.personToBecome}
            - Life purpose: ${manifesto.lifePurpose}
            - Core values: ${manifesto.coreValues}
            - Family vision: ${manifesto.familyVision}
            - Career vision: ${manifesto.careerVision}
            - Financial freedom definition: ${manifesto.financialDefinition}
            - Habits to quit: ${manifesto.habitsToQuit}
            - Habits to build: ${manifesto.habitsToBuild}
            - 31 Dec $activeYear vision: ${manifesto.yearEndVision}
            $langHint
            Emphasize personal responsibility, discipline, and steady daily action.
        """.trimIndent()

        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateStructuredSmartGoal(
        dreamTitle: String,
        goalIdea: String,
        isHindi: Boolean,
        activeYear: Int = FormatUtils.currentYear()
    ): SmartGoal {
        val langNote = if (isHindi) "Use clear Hindi or Hinglish for descriptions." else "Use clear English."
        val prompt = """
            Convert this $activeYear aspiration into a measurable SMART Goal for $activeYear.
            Linked Dream: $dreamTitle
            Goal Idea: $goalIdea
            $langNote
        """.trimIndent()

        val jsonStr = runWithFallback(primary = primaryGoalModel, fallback = fallbackGoalModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val json = JSONObject(jsonStr)
        return SmartGoal(
            goalName = json.optString("goalName", goalIdea.take(100)),
            category = json.optString("category", "Personal Growth"),
            startValue = 0.0,
            targetValue = json.optDouble("targetValue", 100.0),
            currentValue = 0.0,
            unit = json.optString("unit", "%"),
            startDate = FormatUtils.todayDisplayDate(),
            targetDate = FormatUtils.yearEndDisplayDate(activeYear),
            priority = "High",
            whyMatters = json.optString("whyMatters", ""),
            challenges = json.optString("challenges", ""),
            resources = json.optString("resources", ""),
            actionPlan = json.optString("actionPlan", ""),
            status = "In Progress",
            progressPercent = 0L
        )
    }

    private companion object {
        const val TAG = "AiCoachRepo"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_PHRASES = listOf(
            "unavailable", "overloaded", "high demand",
            "resource exhausted", "resource_exhausted",
            "quota", "rate limit", "too many requests", "deadline exceeded"
        )
    }
}
