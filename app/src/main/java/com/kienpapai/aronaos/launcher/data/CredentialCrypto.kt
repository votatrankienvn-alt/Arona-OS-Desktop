package com.kienpapai.aronaos.launcher.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic helpers for Pattern, PIN, and Password lock credentials.
 * Secrets are never stored in plaintext — only PBKDF2-HMAC-SHA256 hashes with per-credential random salts.
 */
object CredentialCrypto {

    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 65_536
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16
    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 30_000L

    private val secureRandom = SecureRandom()

    data class HashedSecret(
        val hashBase64: String,
        val saltBase64: String
    )

    fun hashSecret(secret: String, existingSaltBase64: String? = null): HashedSecret {
        val saltBytes = if (existingSaltBase64.isNullOrBlank()) {
            ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        } else {
            Base64.decode(existingSaltBase64, Base64.NO_WRAP)
        }
        val derived = deriveKey(secret.toCharArray(), saltBytes)
        return HashedSecret(
            hashBase64 = Base64.encodeToString(derived, Base64.NO_WRAP),
            saltBase64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        )
    }

    fun verifySecret(
        candidate: String,
        expectedHashBase64: String,
        saltBase64: String
    ): Boolean {
        if (candidate.isEmpty() || expectedHashBase64.isBlank() || saltBase64.isBlank()) {
            return false
        }
        return runCatching {
            val expectedBytes = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
            val saltBytes = Base64.decode(saltBase64, Base64.NO_WRAP)
            val actualBytes = deriveKey(candidate.toCharArray(), saltBytes)
            MessageDigest.isEqual(actualBytes, expectedBytes)
        }.getOrDefault(false)
    }

    private fun deriveKey(chars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(chars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    fun isValidPin(pin: String): Boolean =
        pin.length in 4..12 && pin.all { it in '0'..'9' }

    fun isValidPassword(password: String): Boolean =
        password.length in 4..64

    fun isValidPattern(nodes: List<Int>): Boolean =
        nodes.size in 4..9 && nodes.distinct().size == nodes.size && nodes.all { it in 0..8 }

    fun serializePattern(nodes: List<Int>): String =
        nodes.joinToString("-")

    fun verifyFingerprintConstantTime(expectedHex: String, actualHex: String): Boolean {
        val a = expectedHex.uppercase().trim().toByteArray(Charsets.UTF_8)
        val b = actualHex.uppercase().trim().toByteArray(Charsets.UTF_8)
        return a.isNotEmpty() && MessageDigest.isEqual(a, b)
    }
}
