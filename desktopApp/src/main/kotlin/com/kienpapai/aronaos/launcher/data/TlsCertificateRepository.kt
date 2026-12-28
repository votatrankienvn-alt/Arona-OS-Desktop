package com.kienpapai.aronaos.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLHandshakeException

data class TlsCertificateInfo(
    val host: String,
    val protocol: String,
    val cipherSuite: String,
    val subjectCn: String,
    val issuerCn: String,
    val sha256Fingerprint: String,
    val validFrom: String,
    val validUntil: String,
    val chainLength: Int,
    val verifiedAt: String,
    val publicPem: String = "",
    val crlDistributionPoints: List<String> = emptyList()
)

sealed interface TlsCheckState {
    data object Idle : TlsCheckState
    data object Checking : TlsCheckState
    data class Verified(val info: TlsCertificateInfo) : TlsCheckState
    data class Failed(val host: String, val reason: String) : TlsCheckState
}

class TlsCertificateRepository(
    private val targetUrl: String = DEFAULT_FIREBASE_TLS_ENDPOINT
) {
    suspend fun verifyTlsCertificate(): TlsCheckState = withContext(Dispatchers.IO) {
        val url = URL(targetUrl)
        val host = url.host
        var connection: HttpsURLConnection? = null
        try {
            val sslContext = SSLContext.getDefault()
            connection = (url.openConnection() as HttpsURLConnection).apply {
                sslSocketFactory = sslContext.socketFactory
                hostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier()
                requestMethod = "HEAD"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = false
                useCaches = false
            }
            connection.connect()

            val leaf = connection.serverCertificates.firstOrNull() as? X509Certificate
                ?: return@withContext TlsCheckState.Failed(
                    host = host,
                    reason = "Server did not present an X.509 TLS certificate."
                )

            // Explicitly validate the certificate validity window as well.
            leaf.checkValidity()

            val protocol = connection.cipherSuite?.let {
                // Capture negotiated TLS protocol via socket session when exposed by HttpsURLConnection
                readNegotiatedProtocol(connection)
            } ?: "TLS"

            val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)
            val info = TlsCertificateInfo(
                host = host,
                protocol = protocol,
                cipherSuite = connection.cipherSuite.orEmpty().ifBlank { "UNKNOWN" },
                subjectCn = extractCn(leaf.subjectX500Principal.name),
                issuerCn = extractCn(leaf.issuerX500Principal.name),
                sha256Fingerprint = computeSha256Fingerprint(leaf.encoded),
                validFrom = dateFmt.format(leaf.notBefore),
                validUntil = dateFmt.format(leaf.notAfter),
                chainLength = connection.serverCertificates.size,
                verifiedAt = timeFmt.format(Date()),
                publicPem = TlsClientCertManager.toPem(leaf),
                crlDistributionPoints = CrlCheckManager.extractCrlDistributionPoints(leaf)
            )
            TlsCheckState.Verified(info)
        } catch (e: SSLHandshakeException) {
            TlsCheckState.Failed(host, "TLS handshake failed: ${e.message ?: "untrusted certificate"}")
        } catch (e: CertificateException) {
            TlsCheckState.Failed(host, "Certificate invalid or expired: ${e.message ?: "check device clock"}")
        } catch (e: SSLException) {
            TlsCheckState.Failed(host, "TLS error: ${e.message ?: "secure channel rejected"}")
        } catch (_: UnknownHostException) {
            TlsCheckState.Failed(host, "No network or DNS unavailable for $host.")
        } catch (_: SocketTimeoutException) {
            TlsCheckState.Failed(host, "TLS connection timed out while verifying $host.")
        } catch (e: IOException) {
            TlsCheckState.Failed(host, "Connection error: ${e.message ?: "unable to reach host"}")
        } finally {
            connection?.disconnect()
        }
    }

    private fun readNegotiatedProtocol(connection: HttpsURLConnection): String {
        val suite = connection.cipherSuite.orEmpty()
        return if (suite.startsWith("TLS_AES_") || suite.startsWith("TLS_CHACHA20_")) {
            "TLSv1.3"
        } else {
            runCatching {
                val field = connection.javaClass.getDeclaredField("delegate").apply { isAccessible = true }
                val delegate = field.get(connection)
                val sessionMethod = delegate.javaClass.getMethod("getSession")
                val session = sessionMethod.invoke(delegate) as? javax.net.ssl.SSLSession
                session?.protocol
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: "TLSv1.2+"
        }
    }

    companion object {
        const val DEFAULT_FIREBASE_TLS_ENDPOINT = "https://firebasevertexai.googleapis.com/"
        private const val TIMEOUT_MS = 6_000
        private val CN_REGEX = Regex("""(?:^|,)\s*CN=([^,]+)""")

        fun extractCn(distinguishedName: String): String {
            val match = CN_REGEX.find(distinguishedName)
            return match?.groupValues?.get(1)?.trim().orEmpty()
                .ifBlank { distinguishedName.take(40).ifBlank { "Unknown" } }
        }

        fun computeSha256Fingerprint(encodedCertificate: ByteArray): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(encodedCertificate)
            return digest.joinToString(":") { byte -> "%02X".format(byte) }
        }

        fun shortenFingerprint(fingerprint: String): String {
            val parts = fingerprint.split(":")
            return if (parts.size > 10) {
                "${parts.take(6).joinToString(":")}…${parts.takeLast(4).joinToString(":")}"
            } else {
                fingerprint
            }
        }
    }
}
