package com.kienpapai.aronaos.launcher.data

import android.util.Log
import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import com.kienpapai.aronaos.launcher.model.StudentProfile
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

private const val TAG = "MomoTalkAiRepo"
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

class MomoTalkAiRepository {

    private fun buildModel(
        modelName: String,
        level: ThinkingLevel,
        student: StudentProfile,
        senseiName: String,
        bondLevel: Int,
        language: AppLanguage
    ): GenerativeModel {
        val systemText = buildString {
            appendLine(student.aiPersonaPrompt)
            appendLine("The user's name/callsign is \"$senseiName\" (always address them respectfully or affectionately as Sensei or $senseiName according to your character).")
            appendLine("Your current Bond Rank with Sensei is Rank $bondLevel.")
            if (language == AppLanguage.VIETNAMESE) {
                appendLine("IMPORTANT: Reply entirely in natural, friendly Vietnamese (you may address the user as \"Thầy\" or \"$senseiName\" matching your character personality).")
            }
            appendLine("Your opening MomoTalk message to Sensei was: \"${student.openingLine}\"")
            appendLine("Respond in authentic MomoTalk instant-messenger style: natural, expressive, 1 to 3 short sentences, no markdown code blocks or narration stages unless brief emotive cues.")
        }
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemText) }
        )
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

    private suspend fun <T> runWithFallback(
        primaryFactory: () -> GenerativeModel,
        fallbackFactory: () -> GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryFactory()) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackFactory()) }
    }

    suspend fun streamStudentReply(
        student: StudentProfile,
        senseiName: String,
        bondLevel: Int,
        priorMessages: List<MomoChatMessage>,
        userMessage: String,
        language: AppLanguage = AppLanguage.ENGLISH,
        onStreamingText: (String) -> Unit
    ): String {
        val history: List<Content> = buildSanitizedHistory(priorMessages)

        val replyText = runWithFallback(
            primaryFactory = {
                buildModel(
                    modelName = "gemini-4-hydrogen",
                    level = ThinkingLevel.LOW,
                    student = student,
                    senseiName = senseiName,
                    bondLevel = bondLevel,
                    language = language
                )
            },
            fallbackFactory = {
                buildModel(
                    modelName = "gemini-3.5-flash-lite",
                    level = ThinkingLevel.MINIMAL,
                    student = student,
                    senseiName = senseiName,
                    bondLevel = bondLevel,
                    language = language
                )
            }
        ) { model ->
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onStreamingText(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }

        if (replyText.isBlank()) {
            throw IllegalStateException("${student.name} sent an empty MomoTalk signal. Please try again.")
        }
        return replyText
    }

    companion object {
        /**
         * Ensures chat history sent to Gemini strictly starts with a "user" turn,
         * strictly alternates "user" and "model", and ends with a "model" turn
         * (because the next outgoing turn sent via sendMessageStream is "user").
         */
        internal fun buildSanitizedHistory(priorMessages: List<MomoChatMessage>): List<Content> {
            val cleaned = priorMessages
                .filter { it.text.isNotBlank() && !it.id.startsWith("intro_") }
                .takeLast(24)

            // Merge consecutive messages from the same sender
            val alternating = mutableListOf<Pair<String, String>>()
            for (msg in cleaned) {
                val role = if (msg.isFromSensei) "user" else "model"
                val text = msg.text.trim()
                val last = alternating.lastOrNull()
                if (last != null && last.first == role) {
                    alternating[alternating.lastIndex] = role to "${last.second}\n$text"
                } else {
                    alternating.add(role to text)
                }
            }

            // Gemini startChat history must begin with a "user" turn
            while (alternating.isNotEmpty() && alternating.first().first != "user") {
                alternating.removeAt(0)
            }

            // History before sendMessageStream(userMessage) must end with a "model" turn
            while (alternating.isNotEmpty() && alternating.last().first == "user") {
                alternating.removeAt(alternating.lastIndex)
            }

            return alternating.takeLast(16).map { (role, text) ->
                content(role = role) { text(text) }
            }
        }
    }
}
