package com.kienpapai.aronaos.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.security.cert.CRLException
import java.security.cert.CertificateFactory
import java.security.cert.X509CRL
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext

sealed interface CrlCheckStatus {
    data object Idle : CrlCheckStatus
    data object Checking : CrlCheckStatus
    data class NotRevoked(
        val source: String,
        val crlIssuerCn: String,
        val thisUpdate: String,
        val nextUpdate: String,
        val isStale: Boolean,
        val revokedEntriesCount: Int,
        val checkedAt: String
    ) : CrlCheckStatus

    data class Revoked(
        val source: String,
        val crlIssuerCn: String,
        val revocationDate: String,
        val reason: String,
        val serialHex: String,
        val checkedAt: String
    ) : CrlCheckStatus

    data class NoDistributionPoints(
        val message: String
    ) : CrlCheckStatus

    data class CleartextBlocked(
        val httpUrls: List<String>,
        val message: String
    ) : CrlCheckStatus

    data class Failed(
        val source: String,
        val reason: String
    ) : CrlCheckStatus
}

/**
 * Pure-Kotlin X.509 CRL (Certificate Revocation List) parser and checker.
 *
 * Security guarantees:
 * - Enforces HTTPS-only remote CRL fetches (respecting network_security_config.xml cleartext block).
 * - Blocks loopback, private, link-local, multicast, and unspecified IPs to prevent SSRF.
 * - Disables redirects and enforces strict timeouts and a 4 MB response size cap.
 * - Matches CRL issuer against certificate issuer before trusting a "NOT REVOKED" result.
 * - Supports offline checking against user-selected .crl files via SAF (zero permissions).
 */
object CrlCheckManager {

    const val CRL_DP_OID = "2.5.29.31"
    const val MAX_CRL_BYTES = 4 * 1024 * 1024 // 4 MB cap
    private const val TIMEOUT_MS = 6_000
    private const val MAX_URLS_TO_EXTRACT = 10
    private const val MAX_URLS_TO_FETCH = 3
    private const val MAX_URL_LENGTH = 512

    fun parseX509CertificateFromPem(pem: String): X509Certificate? {
        if (pem.isBlank()) return null
        return runCatching {
            val cf = CertificateFactory.getInstance("X.509")
            cf.generateCertificate(ByteArrayInputStream(pem.toByteArray(Charsets.UTF_8))) as X509Certificate
        }.getOrNull()
    }

    /**
     * Extracts HTTP/HTTPS CRL Distribution Point URIs from the X.509 extension 2.5.29.31.
     */
    fun extractCrlDistributionPoints(cert: X509Certificate): List<String> {
        val extBytes = cert.getExtensionValue(CRL_DP_OID) ?: return emptyList()
        val uris = linkedSetOf<String>()
        runCatching {
            val outer = readDerTlv(extBytes, 0) ?: return emptyList()
            if (outer.tag != 0x04) return emptyList() // OCTET STRING wrapper
            val content = extBytes.copyOfRange(outer.valueStart, outer.valueEnd)
            collectCrlUris(content, 0, content.size, depth = 0, out = uris)
        }
        return uris.toList().take(MAX_URLS_TO_EXTRACT)
    }

    private data class DerTlv(
        val tag: Int,
        val valueStart: Int,
        val valueEnd: Int
    )

    private fun readDerTlv(bytes: ByteArray, offset: Int, limit: Int = bytes.size): DerTlv? {
        if (offset >= limit || offset + 2 > limit) return null
        val tag = bytes[offset].toInt() and 0xFF
        var idx = offset + 1
        val firstLen = bytes[idx].toInt() and 0xFF
        idx++
        val length = if ((firstLen and 0x80) == 0) {
            firstLen
        } else {
            val lenBytesCount = firstLen and 0x7F
            if (lenBytesCount == 0 || lenBytesCount > 4 || idx + lenBytesCount > limit) return null
            var v = 0
            repeat(lenBytesCount) {
                v = (v shl 8) or (bytes[idx].toInt() and 0xFF)
                idx++
            }
            v
        }
        if (length < 0 || idx + length > limit) return null
        return DerTlv(tag = tag, valueStart = idx, valueEnd = idx + length)
    }

    private fun collectCrlUris(
        bytes: ByteArray,
        start: Int,
        end: Int,
        depth: Int,
        out: MutableSet<String>
    ) {
        if (depth > 8 || out.size >= MAX_URLS_TO_EXTRACT) return
        var pos = start
        while (pos < end && out.size < MAX_URLS_TO_EXTRACT) {
            val tlv = readDerTlv(bytes, pos, end) ?: break
            when (tlv.tag) {
                // uniformResourceIdentifier [6] IMPLICIT IA5String inside GeneralName
                0x86 -> {
                    val uri = String(bytes, tlv.valueStart, tlv.valueEnd - tlv.valueStart, Charsets.US_ASCII)
                        .trim()
                    val lower = uri.lowercase(Locale.US)
                    if (uri.length <= MAX_URL_LENGTH &&
                        (lower.startsWith("https://") || lower.startsWith("http://"))
                    ) {
                        out.add(uri)
                    }
                }
                // SEQUENCE (0x30) or constructed context-specific tags ([0]=0xA0)
                0x30, 0xA0, 0xA1, 0xA2 -> {
                    collectCrlUris(bytes, tlv.valueStart, tlv.valueEnd, depth + 1, out)
                }
            }
            pos = tlv.valueEnd
        }
    }

    /**
     * Checks revocation status by fetching HTTPS CRL Distribution Points listed in [cert].
     * Never weakens cleartext policy; returns [CrlCheckStatus.CleartextBlocked] if only HTTP URLs exist.
     */
    suspend fun checkCertificateCrl(
        cert: X509Certificate,
        explicitUrls: List<String> = emptyList(),
        now: Date = Date()
    ): CrlCheckStatus = withContext(Dispatchers.IO) {
        val urls = explicitUrls.ifEmpty { extractCrlDistributionPoints(cert) }
        if (urls.isEmpty()) {
            return@withContext CrlCheckStatus.NoDistributionPoints(
                "Certificate does not declare any CRL Distribution Points (OID 2.5.29.31). You can still load a local .crl file."
            )
        }

        val httpsUrls = urls.filter { it.startsWith("https://", ignoreCase = true) }
        val httpUrls = urls.filter { it.startsWith("http://", ignoreCase = true) }

        if (httpsUrls.isEmpty()) {
            return@withContext CrlCheckStatus.CleartextBlocked(
                httpUrls = httpUrls,
                message = "CRL endpoint uses cleartext HTTP, which is blocked by Shittim Chest TLS policy. Load a downloaded .crl file to verify offline."
            )
        }

        var lastFailure: CrlCheckStatus.Failed? = null
        for (urlString in httpsUrls.take(MAX_URLS_TO_FETCH)) {
            when (val result = fetchAndCheckHttpsCrl(cert, urlString, now)) {
                is CrlCheckStatus.NotRevoked,
                is CrlCheckStatus.Revoked -> return@withContext result
                is CrlCheckStatus.Failed -> lastFailure = result
                else -> Unit
            }
        }
        lastFailure ?: CrlCheckStatus.Failed(
            source = httpsUrls.first(),
            reason = "Unable to complete CRL check."
        )
    }

    private fun fetchAndCheckHttpsCrl(
        cert: X509Certificate,
        urlString: String,
        now: Date
    ): CrlCheckStatus {
        val url = runCatching { URL(urlString) }.getOrElse {
            return CrlCheckStatus.Failed(urlString, "Malformed CRL URL.")
        }
        if (!url.protocol.equals("https", ignoreCase = true)) {
            return CrlCheckStatus.Failed(urlString, "Only HTTPS CRL endpoints are permitted.")
        }
        val host = url.host.orEmpty()
        if (host.isBlank()) {
            return CrlCheckStatus.Failed(urlString, "CRL URL is missing a hostname.")
        }

        // SSRF check: block loopback, private, link-local, multicast, and unspecified addresses.
        val resolved = runCatching { InetAddress.getAllByName(host) }.getOrElse {
            return CrlCheckStatus.Failed(urlString, "DNS lookup failed for CRL host $host.")
        }
        if (resolved.isEmpty() || resolved.any { isDisallowedAddress(it) }) {
            return CrlCheckStatus.Failed(
                urlString,
                "Blocked CRL fetch to non-public IP address for host $host."
            )
        }

        var connection: HttpsURLConnection? = null
        return try {
            val sslContext = SSLContext.getDefault()
            connection = (url.openConnection() as HttpsURLConnection).apply {
                sslSocketFactory = sslContext.socketFactory
                hostnameVerifier = HttpsURLConnection.getDefaultHostnameVerifier()
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = false
                useCaches = false
                setRequestProperty("Accept", "application/pkix-crl, application/octet-stream")
            }
            connection.connect()
            val code = connection.responseCode
            if (code !in 200..299) {
                return CrlCheckStatus.Failed(urlString, "CRL server returned HTTP $code.")
            }
            val declaredLen = connection.contentLength
            if (declaredLen > MAX_CRL_BYTES) {
                return CrlCheckStatus.Failed(urlString, "CRL file exceeds 4 MB safety limit.")
            }
            val bytes = connection.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8 * 1024)
                var total = 0
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_CRL_BYTES) {
                        return CrlCheckStatus.Failed(urlString, "CRL file exceeds 4 MB safety limit.")
                    }
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            }
            checkCertificateAgainstCrlBytes(cert, bytes, source = urlString, now = now)
        } catch (_: UnknownHostException) {
            CrlCheckStatus.Failed(urlString, "Network or DNS unavailable for $host.")
        } catch (_: SocketTimeoutException) {
            CrlCheckStatus.Failed(urlString, "CRL fetch timed out for $host.")
        } catch (e: IOException) {
            CrlCheckStatus.Failed(urlString, "CRL fetch failed: ${e.message ?: "I/O error"}")
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Parses a DER or PEM X.509 CRL byte array and checks whether [cert] is revoked.
     */
    fun checkCertificateAgainstCrlBytes(
        cert: X509Certificate,
        rawBytes: ByteArray,
        source: String,
        now: Date = Date()
    ): CrlCheckStatus {
        if (rawBytes.isEmpty()) {
            return CrlCheckStatus.Failed(source, "CRL file is empty.")
        }
        if (rawBytes.size > MAX_CRL_BYTES) {
            return CrlCheckStatus.Failed(source, "CRL file exceeds 4 MB safety limit.")
        }

        val crl = try {
            val cf = CertificateFactory.getInstance("X.509")
            cf.generateCRL(ByteArrayInputStream(rawBytes)) as X509CRL
        } catch (e: CRLException) {
            return CrlCheckStatus.Failed(source, "Invalid X.509 CRL file: ${e.message ?: "parse error"}")
        } catch (e: Exception) {
            return CrlCheckStatus.Failed(source, "Unable to parse CRL: ${e.message ?: "error"}")
        }

        val certIssuerDn = cert.issuerX500Principal
        val crlIssuerDn = crl.issuerX500Principal
        if (certIssuerDn != crlIssuerDn) {
            return CrlCheckStatus.Failed(
                source = source,
                reason = "CRL issuer (${TlsCertificateRepository.extractCn(crlIssuerDn.name)}) does not match certificate issuer (${TlsCertificateRepository.extractCn(certIssuerDn.name)})."
            )
        }

        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)
        val crlIssuerCn = TlsCertificateRepository.extractCn(crlIssuerDn.name)
        val revokedEntry = crl.getRevokedCertificate(cert.serialNumber)

        return if (revokedEntry != null) {
            val reasonText = revokedEntry.revocationReason?.name ?: "UNSPECIFIED"
            CrlCheckStatus.Revoked(
                source = source,
                crlIssuerCn = crlIssuerCn,
                revocationDate = dateFmt.format(revokedEntry.revocationDate),
                reason = reasonText,
                serialHex = cert.serialNumber.toString(16).uppercase(Locale.US),
                checkedAt = timeFmt.format(now)
            )
        } else {
            val thisUpdate = crl.thisUpdate?.let { dateFmt.format(it) } ?: "N/A"
            val nextUpdate = crl.nextUpdate?.let { dateFmt.format(it) } ?: "N/A"
            val isStale = crl.nextUpdate != null && now.after(crl.nextUpdate)
            val count = crl.revokedCertificates?.size ?: 0
            CrlCheckStatus.NotRevoked(
                source = source,
                crlIssuerCn = crlIssuerCn,
                thisUpdate = thisUpdate,
                nextUpdate = nextUpdate,
                isStale = isStale,
                revokedEntriesCount = count,
                checkedAt = timeFmt.format(now)
            )
        }
    }

    internal fun isDisallowedAddress(address: InetAddress): Boolean =
        address.isLoopbackAddress ||
            address.isAnyLocalAddress ||
            address.isSiteLocalAddress ||
            address.isLinkLocalAddress ||
            address.isMulticastAddress
}
