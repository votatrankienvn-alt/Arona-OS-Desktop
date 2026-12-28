package com.kienpapai.aronaos.launcher.data

import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import com.kienpapai.aronaos.launcher.model.StudentProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class MomoTalkAiRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .build()

    private fun resolveApiKey(): String {
        System.getenv("GEMINI_API_KEY")?.takeIf { it.isNotBlank() }?.let { return it.trim() }
        val keyFile = File("/etc/arona-os/gemini.key").takeIf { it.exists() }
            ?: File(System.getProperty("user.home"), ".arona-os/gemini.key").takeIf { it.exists() }
        return keyFile?.readText()?.trim().orEmpty()
    }

    suspend fun streamStudentReply(
        student: StudentProfile,
        senseiName: String,
        bondLevel: Int,
        priorMessages: List<MomoChatMessage>,
        userMessage: String,
        language: AppLanguage = AppLanguage.ENGLISH,
        onStreamingText: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val apiKey = resolveApiKey().trim()
        if (apiKey.isBlank()) {
            val offline = if (language == AppLanguage.VIETNAMESE) {
                "[MomoTalk Offline // ${student.name}] Đã nhận tín hiệu từ $senseiName! (Thêm API key vào /etc/arona-os/gemini.key để bật hội thoại AI trực tuyến.)"
            } else {
                "[MomoTalk Offline // ${student.name}] Signal received, $senseiName! (Add an API key to /etc/arona-os/gemini.key to enable live AI replies.)"
            }
            onStreamingText(offline)
            delay(150)
            return@withContext offline
        }

        val systemText = buildString {
            appendLine(student.aiPersonaPrompt)
            appendLine("The user's name/callsign is \"$senseiName\".")
            appendLine("Current Bond Rank: $bondLevel.")
            if (language == AppLanguage.VIETNAMESE) {
                appendLine("Reply entirely in natural Vietnamese.")
            }
            appendLine("Respond in authentic MomoTalk instant-messenger style (1 to 3 short sentences).")
            val lowerId = (student.id + " " + student.name).lowercase()
            if (lowerId.contains("arona") || lowerId.contains("noa") || lowerId.contains("yuuka")) {
                appendLine("IMPORTANT: Format your reply strictly as: [JA] <your reply in natural spoken Japanese, no kaomoji or stage directions> [EN] <your reply in English>.")
            }
        }

        val contents = JSONArray()
        priorMessages.filter { it.text.isNotBlank() && !it.id.startsWith("intro_") }.takeLast(16).forEach { msg ->
            contents.put(
                JSONObject().apply {
                    put("role", if (msg.isFromSensei) "user" else "model")
                    put("parts", JSONArray().put(JSONObject().put("text", msg.text.trim())))
                }
            )
        }
        contents.put(
            JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
            }
        )

        val payload = JSONObject().apply {
            put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemText))))
            put("contents", contents)
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=$apiKey"
        val req = Request.Builder()
            .url(url)
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("MomoTalk relay HTTP ${resp.code}")
            }
            val json = JSONObject(body)
            val reply = json.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                .orEmpty()
                .trim()
            if (reply.isBlank()) throw IllegalStateException("Empty MomoTalk signal.")
            onStreamingText(reply)
            reply
        }
    }
}
