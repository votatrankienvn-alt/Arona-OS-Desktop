package com.kienpapai.aronaos.launcher.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.interfaces.DSAPublicKey
import java.security.interfaces.ECPublicKey
import java.security.interfaces.RSAPublicKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class UserCertCategory {
    USER_CA,
    APP_VPN_KEYCHAIN
}

data class UserCertificateEntry(
    val alias: String,
    val category: UserCertCategory,
    val subjectCn: String,
    val issuerCn: String,
    val organization: String,
    val sha256Fingerprint: String,
    val serialHex: String,
    val validFrom: String,
    val validUntil: String,
    val isValidNow: Boolean,
    val keyAlgorithm: String,
    val keySizeBits: Int,
    val extendedKeyUsage: List<String>,
    val isCa: Boolean,
    val chainLength: Int,
    val publicPem: String,
    val crlDistributionPoints: List<String> = emptyList()
)

data class UserCaScanResult(
    val certificates: List<UserCertificateEntry>,
    val errorMessage: String? = null
)

object UserCertificateRepository {

    private val ORG_REGEX = Regex("""(?:^|,)\s*O=([^,]+)""")
    private val USER_CA_DIRS = listOf(
        File("/usr/local/share/ca-certificates/kienpapai"),
        File("/usr/local/share/ca-certificates"),
        File("/var/lib/arona-os/user-cas")
    )

    fun readUserCaCertificates(now: Date = Date()): UserCaScanResult {
        return runCatching {
            val cf = CertificateFactory.getInstance("X.509")
            val results = mutableListOf<UserCertificateEntry>()
            val seenFingerprints = mutableSetOf<String>()

            for (dir in USER_CA_DIRS) {
                if (!dir.exists() || !dir.isDirectory) continue
                dir.walkTopDown()
                    .filter { it.isFile && (it.extension.equals("crt", true) || it.extension.equals("pem", true)) }
                    .forEach { file ->
                        runCatching {
                            file.inputStream().use { input ->
                                val certs = cf.generateCertificates(input).filterIsInstance<X509Certificate>()
                                certs.forEachIndexed { idx, cert ->
                                    val entry = parseX509CertificateToEntry(
                                        cert = cert,
                                        alias = "linux-ca:${file.name}#$idx",
                                        category = UserCertCategory.USER_CA,
                                        chainLength = 1,
                                        now = now
                                    )
                                    if (seenFingerprints.add(entry.sha256Fingerprint)) {
                                        results.add(entry)
                                    }
                                }
                            }
                        }
                    }
            }
            UserCaScanResult(
                certificates = results.sortedBy { it.subjectCn.lowercase(Locale.US) }
            )
        }.getOrElse { err ->
            UserCaScanResult(
                certificates = emptyList(),
                errorMessage = err.message ?: "Unable to read Linux CA directories."
            )
        }
    }

    suspend fun readKeyChainCertificateChain(
        context: Context,
        alias: String,
        now: Date = Date()
    ): UserCertificateEntry? = withContext(Dispatchers.IO) {
        if (alias.isBlank()) return@withContext null
        val file = File(alias).takeIf { it.exists() }
            ?: File("/var/lib/arona-os/client-certs", alias).takeIf { it.exists() }
            ?: return@withContext null
        runCatching {
            val cf = CertificateFactory.getInstance("X.509")
            file.inputStream().use { input ->
                val chain = cf.generateCertificates(input).filterIsInstance<X509Certificate>()
                val leaf = chain.firstOrNull() ?: return@withContext null
                parseX509CertificateToEntry(
                    cert = leaf,
                    alias = alias,
                    category = UserCertCategory.APP_VPN_KEYCHAIN,
                    chainLength = chain.size,
                    now = now
                )
            }
        }.getOrNull()
    }

    fun parseX509CertificateToEntry(
        cert: X509Certificate,
        alias: String,
        category: UserCertCategory,
        chainLength: Int = 1,
        now: Date = Date()
    ): UserCertificateEntry {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val isValidNow = !now.before(cert.notBefore) && !now.after(cert.notAfter)
        val subjectDn = cert.subjectX500Principal.name.orEmpty()
        val issuerDn = cert.issuerX500Principal.name.orEmpty()
        val eku = runCatching { mapExtendedKeyUsageOids(cert.extendedKeyUsage) }.getOrDefault(emptyList())
        val isCa = cert.basicConstraints >= 0
        val algorithm = cert.publicKey?.algorithm.orEmpty().ifBlank { "UNKNOWN" }

        return UserCertificateEntry(
            alias = alias,
            category = category,
            subjectCn = TlsCertificateRepository.extractCn(subjectDn),
            issuerCn = TlsCertificateRepository.extractCn(issuerDn),
            organization = extractOrganization(subjectDn),
            sha256Fingerprint = TlsCertificateRepository.computeSha256Fingerprint(cert.encoded),
            serialHex = cert.serialNumber.toString(16).uppercase(Locale.US),
            validFrom = dateFmt.format(cert.notBefore),
            validUntil = dateFmt.format(cert.notAfter),
            isValidNow = isValidNow,
            keyAlgorithm = algorithm,
            keySizeBits = extractKeySizeBits(cert),
            extendedKeyUsage = eku,
            isCa = isCa,
            chainLength = chainLength.coerceAtLeast(1),
            publicPem = TlsClientCertManager.toPem(cert),
            crlDistributionPoints = CrlCheckManager.extractCrlDistributionPoints(cert)
        )
    }

    private fun extractOrganization(dn: String): String {
        val match = ORG_REGEX.find(dn)
        return match?.groupValues?.get(1)?.trim().orEmpty()
    }

    private fun extractKeySizeBits(cert: X509Certificate): Int {
        return when (val pub = cert.publicKey) {
            is RSAPublicKey -> pub.modulus.bitLength()
            is ECPublicKey -> pub.params?.curve?.field?.fieldSize ?: 0
            is DSAPublicKey -> pub.params?.p?.bitLength() ?: 0
            else -> 0
        }
    }

    internal fun mapExtendedKeyUsageOids(oids: List<String>?): List<String> {
        if (oids.isNullOrEmpty()) return emptyList()
        return oids.map { oid ->
            when (oid) {
                "1.3.6.1.5.5.7.3.1" -> "TLS Server Auth"
                "1.3.6.1.5.5.7.3.2" -> "TLS Client Auth"
                "1.3.6.1.5.5.7.3.3" -> "Code Signing"
                "1.3.6.1.5.5.7.3.4" -> "Email Protection"
                "1.3.6.1.5.5.7.3.5" -> "IPsec End System"
                "1.3.6.1.5.5.7.3.6" -> "IPsec Tunnel"
                "1.3.6.1.5.5.7.3.7" -> "IPsec User"
                "1.3.6.1.5.5.7.3.8" -> "Time Stamping"
                "1.3.6.1.5.5.7.3.9" -> "OCSP Signing"
                "1.3.6.1.5.5.8.2.2" -> "IKE / VPN"
                "2.5.29.37.0" -> "Any Usage"
                else -> oid
            }
        }.distinct()
    }

    fun suggestedPemFileName(entry: UserCertificateEntry): String {
        val safeName = entry.subjectCn
            .replace(Regex("[^a-zA-Z0-9_-]"), "_")
            .trim('_')
            .take(36)
            .ifBlank { "certificate" }
        return "${safeName}_public.pem"
    }
}
