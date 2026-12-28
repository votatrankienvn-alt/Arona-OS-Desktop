package android.util

object Base64 {
    const val DEFAULT = 0
    const val NO_WRAP = 2
    const val URL_SAFE = 8

    fun encodeToString(input: ByteArray, flags: Int): String {
        val encoder = if ((flags and URL_SAFE) != 0) java.util.Base64.getUrlEncoder() else java.util.Base64.getEncoder()
        val raw = encoder.encodeToString(input)
        return if ((flags and NO_WRAP) != 0) raw.replace("\n", "").replace("\r", "") else raw
    }

    fun decode(str: String, flags: Int): ByteArray {
        val cleaned = str.trim()
        return if ((flags and URL_SAFE) != 0) {
            java.util.Base64.getUrlDecoder().decode(cleaned)
        } else {
            java.util.Base64.getMimeDecoder().decode(cleaned)
        }
    }
}

object Log {
    fun d(tag: String, msg: String): Int { println("[D/$tag] $msg"); return 0 }
    fun i(tag: String, msg: String): Int { println("[I/$tag] $msg"); return 0 }
    fun w(tag: String, msg: String, tr: Throwable? = null): Int { println("[W/$tag] $msg ${tr?.message ?: ""}"); return 0 }
    fun e(tag: String, msg: String, tr: Throwable? = null): Int { System.err.println("[E/$tag] $msg ${tr?.message ?: ""}"); return 0 }
}
