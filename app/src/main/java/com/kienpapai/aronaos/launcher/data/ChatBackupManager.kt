package com.kienpapai.aronaos.launcher.data

import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Pure-Kotlin JSON backup/restore manager for MomoTalk chat history.
 * Uses Android's built-in org.json API and works with Storage Access Framework (SAF)
 * so zero storage permissions are required.
 */
object ChatBackupManager {

    const val BACKUP_FORMAT = "arona_os_momotalk_backup"
    const val BACKUP_VERSION = 1
    const val MAX_BACKUP_BYTES = 2 * 1024 * 1024 // 2 MB cap against oversized untrusted files
    const val MAX_THREADS = 200
    const val MAX_MESSAGES_PER_THREAD = 60 // Matches LauncherPreferencesRepository persistence cap
    const val MAX_MESSAGE_TEXT_CHARS = 2000
    private const val MAX_ID_CHARS = 96
    private const val MAX_TIMESTAMP_CHARS = 48
    private const val MAX_BOND_XP = 99999

    private val SAFE_STUDENT_ID_REGEX = Regex("^[a-zA-Z0-9_-]{1,64}$")
    private val CONTROL_CHARS_REGEX = Regex("[\\p{Cntrl}&&[^\t\n\r]]")

    data class ChatBackupPayload(
        val exportedAt: String,
        val senseiName: String,
        val chats: Map<String, List<MomoChatMessage>>,
        val studentBondXp: Map<String, Int>
    )

    sealed interface BackupParseResult {
        data class Success(
            val payload: ChatBackupPayload,
            val messageCount: Int,
            val threadCount: Int
        ) : BackupParseResult

        data class Failure(val reason: String) : BackupParseResult
    }

    data class BackupSummary(
        val threadCount: Int,
        val messageCount: Int
    )

    fun summarize(chats: Map<String, List<MomoChatMessage>>): BackupSummary {
        val nonEmpty = chats.values.filter { it.isNotEmpty() }
        return BackupSummary(
            threadCount = nonEmpty.size,
            messageCount = nonEmpty.sumOf { it.takeLast(MAX_MESSAGES_PER_THREAD).size }
        )
    }

    fun suggestedFileName(now: Date = Date()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return "arona_os_momotalk_backup_${fmt.format(now)}.json"
    }

    fun exportToJson(
        senseiName: String,
        chats: Map<String, List<MomoChatMessage>>,
        studentBondXp: Map<String, Int> = emptyMap(),
        exportedAtDate: Date = Date()
    ): String {
        val isoFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        val chatsObj = JSONObject()
        var totalMessages = 0
        chats.entries
            .sortedBy { it.key }
            .take(MAX_THREADS)
            .forEach { (studentId, messages) ->
                val cleanId = studentId.trim()
                if (!SAFE_STUDENT_ID_REGEX.matches(cleanId) || messages.isEmpty()) return@forEach
                val arr = JSONArray()
                messages.takeLast(MAX_MESSAGES_PER_THREAD).forEach { msg ->
                    val cleanText = sanitizeField(msg.text, MAX_MESSAGE_TEXT_CHARS)
                    if (cleanText.isBlank()) return@forEach
                    val msgObj = JSONObject().apply {
                        put("id", sanitizeField(msg.id, MAX_ID_CHARS).ifBlank { "msg_${arr.length()}" })
                        put("studentId", cleanId)
                        put("isFromSensei", msg.isFromSensei)
                        put("text", cleanText)
                        put("timestamp", sanitizeField(msg.timestamp, MAX_TIMESTAMP_CHARS).ifBlank { "SCHALE" })
                    }
                    arr.put(msgObj)
                    totalMessages++
                }
                if (arr.length() > 0) {
                    chatsObj.put(cleanId, arr)
                }
            }

        val bondObj = JSONObject()
        studentBondXp.entries
            .sortedBy { it.key }
            .take(MAX_THREADS)
            .forEach { (studentId, xp) ->
                if (SAFE_STUDENT_ID_REGEX.matches(studentId)) {
                    bondObj.put(studentId, xp.coerceIn(0, MAX_BOND_XP))
                }
            }

        val root = JSONObject().apply {
            put("format", BACKUP_FORMAT)
            put("version", BACKUP_VERSION)
            put("exportedAt", isoFmt.format(exportedAtDate))
            put("senseiName", sanitizeField(senseiName, 32).ifBlank { "SENSEI" })
            put("threadCount", chatsObj.length())
            put("messageCount", totalMessages)
            put("chats", chatsObj)
            put("studentBondXp", bondObj)
        }
        return root.toString(2)
    }

    fun parseBackupJson(rawBytes: ByteArray): BackupParseResult {
        if (rawBytes.isEmpty()) {
            return BackupParseResult.Failure("Backup file is empty.")
        }
        if (rawBytes.size > MAX_BACKUP_BYTES) {
            return BackupParseResult.Failure("Backup file exceeds the 2 MB safety limit.")
        }

        val text = runCatching { rawBytes.toString(Charsets.UTF_8) }
            .getOrElse { return BackupParseResult.Failure("Backup file is not valid UTF-8 text.") }

        val root = runCatching { JSONObject(text) }
            .getOrElse { return BackupParseResult.Failure("Backup file is not valid JSON.") }

        val format = root.optString("format", "")
        if (format != BACKUP_FORMAT) {
            return BackupParseResult.Failure("Unrecognized backup format.")
        }

        val version = root.optInt("version", -1)
        if (version != BACKUP_VERSION) {
            return BackupParseResult.Failure("Unsupported backup version: $version.")
        }

        val chatsObj = root.optJSONObject("chats")
            ?: return BackupParseResult.Failure("Backup is missing chat records.")

        val parsedChats = linkedMapOf<String, List<MomoChatMessage>>()
        var totalMessages = 0
        var threadCountProcessed = 0
        val keys = chatsObj.keys()
        while (keys.hasNext() && threadCountProcessed < MAX_THREADS) {
            val studentId = keys.next().trim()
            if (!SAFE_STUDENT_ID_REGEX.matches(studentId)) continue
            val arr = chatsObj.optJSONArray(studentId) ?: continue
            val seenIds = mutableSetOf<String>()
            val threadMessages = mutableListOf<MomoChatMessage>()
            val limit = arr.length().coerceAtMost(MAX_MESSAGES_PER_THREAD * 2)
            for (i in 0 until limit) {
                val obj = arr.optJSONObject(i) ?: continue
                val msgText = sanitizeField(obj.optString("text", ""), MAX_MESSAGE_TEXT_CHARS)
                if (msgText.isBlank()) continue
                val rawId = sanitizeField(obj.optString("id", ""), MAX_ID_CHARS)
                    .ifBlank { "restored_${studentId}_$i" }
                if (!seenIds.add(rawId)) continue
                val isFromSensei = obj.optBoolean("isFromSensei", false)
                val timestamp = sanitizeField(obj.optString("timestamp", "SCHALE"), MAX_TIMESTAMP_CHARS)
                    .ifBlank { "SCHALE" }
                threadMessages.add(
                    MomoChatMessage(
                        id = rawId,
                        studentId = studentId,
                        isFromSensei = isFromSensei,
                        text = msgText,
                        timestamp = timestamp
                    )
                )
            }
            if (threadMessages.isNotEmpty()) {
                val capped = threadMessages.takeLast(MAX_MESSAGES_PER_THREAD)
                parsedChats[studentId] = capped
                totalMessages += capped.size
                threadCountProcessed++
            }
        }

        val parsedBondXp = linkedMapOf<String, Int>()
        root.optJSONObject("studentBondXp")?.let { bondObj ->
            val bondKeys = bondObj.keys()
            var count = 0
            while (bondKeys.hasNext() && count < MAX_THREADS) {
                val studentId = bondKeys.next().trim()
                if (!SAFE_STUDENT_ID_REGEX.matches(studentId)) continue
                val xp = bondObj.optInt(studentId, -1)
                if (xp >= 0) {
                    parsedBondXp[studentId] = xp.coerceIn(0, MAX_BOND_XP)
                    count++
                }
            }
        }

        val exportedAt = sanitizeField(root.optString("exportedAt", ""), 48)
        val senseiName = sanitizeField(root.optString("senseiName", "SENSEI"), 32).ifBlank { "SENSEI" }

        return BackupParseResult.Success(
            payload = ChatBackupPayload(
                exportedAt = exportedAt,
                senseiName = senseiName,
                chats = parsedChats,
                studentBondXp = parsedBondXp
            ),
            messageCount = totalMessages,
            threadCount = parsedChats.size
        )
    }

    /**
     * Merges incoming backup messages into existing chats, deduplicating by message ID.
     * Returns the merged map and the number of newly added messages.
     */
    fun mergeChats(
        existing: Map<String, List<MomoChatMessage>>,
        incoming: Map<String, List<MomoChatMessage>>,
        maxPerThread: Int = MAX_MESSAGES_PER_THREAD
    ): Pair<Map<String, List<MomoChatMessage>>, Int> {
        val merged = existing.toMutableMap()
        var addedCount = 0
        incoming.forEach { (studentId, incomingMsgs) ->
            val current = merged[studentId].orEmpty()
            val existingIds = current.mapTo(mutableSetOf()) { it.id }
            val newOnly = incomingMsgs.filter { it.id !in existingIds }
            if (newOnly.isNotEmpty()) {
                addedCount += newOnly.size
                merged[studentId] = (current + newOnly).takeLast(maxPerThread)
            }
        }
        return merged to addedCount
    }

    fun sanitizeField(value: String, maxLength: Int): String =
        value
            .replace(CONTROL_CHARS_REGEX, "")
            .replace("\t", " ")
            .replace("\r", " ")
            .replace("\n", " ")
            .trim()
            .take(maxLength)
}
