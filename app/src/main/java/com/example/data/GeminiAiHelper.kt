package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "MasjidGemini"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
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

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

class MasjidGeminiService {
    private val systemPrompt = content {
        text(
            "You are a respectful, concise Islamic Knowledge & Community Assistant for Masjidul Umar " +
                "(community leader: Ameer Alhadji Joro Tume Mobtaru Fonyuy). " +
                "You help members understand Qur'anic lessons, Tajweed, Hadith ethics, Zakat al-Mal and Zakat al-Fitr " +
                "basics, mosque etiquette, Eid and naming ceremony preparations, and draft uplifting Islamic posts " +
                "for the community feed. Always be humble, cite general mainstream scholarly consensus when relevant, " +
                "and remind questioners to consult the Ameer or local Imam for specific legal rulings (fatwa). " +
                "Keep responses clear, warm, and well-structured."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun streamGuidance(prompt: String): Flow<AiResponseState> = flow {
        emit(AiResponseState.Loading)
        try {
            val fullText = runWithFallback { model ->
                val accumulated = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(AiResponseState.Streaming(accumulated.toString()))
                    }
                }
                accumulated.toString()
            }
            if (fullText.isNotBlank()) {
                emit(AiResponseState.Success(fullText))
            } else {
                emit(AiResponseState.Error("Gemini returned an empty response. Please rephrase your question."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini request timed out after fallback", e)
            emit(AiResponseState.Error("Request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini generation failed", e)
            emit(AiResponseState.Error(e.localizedMessage ?: "Unable to reach Gemini right now."))
        }
    }

    suspend fun draftCommunityPost(topic: String): Result<String> {
        return try {
            val text = runWithFallback { model ->
                val buffer = StringBuilder()
                val prompt = "Draft an inspiring, concise Islamic community feed post (2 short paragraphs, " +
                    "no hashtags spam, authentic reminder) about: $topic"
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                    }
                }
                buffer.toString().trim()
            }
            if (text.isNotBlank()) {
                Result.success(text)
            } else {
                Result.failure(IllegalStateException("Gemini returned an empty draft."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Post draft generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateAcademyQuestion(topic: AcademyTopic): Result<AcademyQuestion> {
        return try {
            val isScenario = topic == AcademyTopic.SCENARIO
            val prompt = buildString {
                append("Create ONE authentic Islamic education ")
                append(if (isScenario) "real-life scenario question" else "multiple-choice question")
                append(" for the topic '${topic.label}'. ")
                append("Respond with ONLY valid raw JSON (no markdown fences) matching this exact shape:\n")
                append("""{"prompt":"...","options":["A","B","C","D"],"correctIndex":0,"explanation":"...","reference":"..."}""")
            }
            val raw = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) buffer.append(delta)
                }
                buffer.toString().trim()
            }
            val cleaned = raw
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val startIdx = cleaned.indexOf('{')
            val endIdx = cleaned.lastIndexOf('}')
            if (startIdx == -1 || endIdx <= startIdx) {
                return Result.failure(IllegalStateException("Could not parse Gemini quiz question."))
            }
            val json = org.json.JSONObject(cleaned.substring(startIdx, endIdx + 1))
            val optsArr = json.getJSONArray("options")
            val options = List(optsArr.length()) { idx -> optsArr.optString(idx) }.filter { it.isNotBlank() }
            if (options.size < 2) {
                return Result.failure(IllegalStateException("Generated question did not include enough options."))
            }
            val correctIdx = json.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)
            Result.success(
                AcademyQuestion(
                    id = "ai_${System.currentTimeMillis()}",
                    topic = topic.name,
                    questionType = if (isScenario) "SCENARIO" else "MCQ",
                    prompt = json.optString("prompt").trim(),
                    options = options,
                    correctIndex = correctIdx.toLong(),
                    explanation = json.optString("explanation").trim(),
                    reference = json.optString("reference", "Islamic Studies").trim(),
                    difficulty = "INTERMEDIATE"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Academy question generation failed", e)
            Result.failure(e)
        }
    }
}
