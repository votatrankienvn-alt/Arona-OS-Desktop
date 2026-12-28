package com.kienpapai.aronaos.launcher.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.kienpapai.aronaos.launcher.model.EnrolledTlsCertInfo
import com.kienpapai.aronaos.launcher.model.TlsCertOrigin
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.security.Signature
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Generates real self-signed X.509 v3 TLS client certificates (EC P-256 + SHA256withECDSA)
 * with private keys held inside AndroidKeyStore, and parses/verifies external X.509 certificates
 * (.pem, .crt, .cer, .der, and passphrase-protected .p12/.pfx).
 */
object TlsClientCertManager {

    const val KEYSTORE_ALIAS = "arona_os_login_tls_cert"
    const val MAX_CERT_FILE_BYTES = 64 * 1024 // 64 KB cap against oversized untrusted files
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val ORG_NAME = "SCHALE Shittim Chest"

    sealed interface CertParseResult {
        data class Success(val cert: X509Certificate, val info: EnrolledTlsCertInfo) : CertParseResult
        data object PasswordRequired : CertParseResult
        data class Failure(val reason: String) : CertParseResult
    }

    sealed interface CertVerifyResult {
        data object Verified : CertVerifyResult
        data object PasswordRequired : CertVerifyResult
        data class Failure(val reason: String) : CertVerifyResult
    }

    /**
     * Generates a fresh EC P-256 keypair inside AndroidKeyStore (when available) and builds a
     * standards-compliant self-signed X.509 v3 certificate verified via CertificateFactory.
     */
    fun generateInternalCertificate(
        commonName: String,
        validityDays: Int = 365,
        preferAndroidKeyStore: Boolean = true
    ): EnrolledTlsCertInfo {
        val cleanCn = commonName.trim()
            .replace(Regex("[,=+<>#;\"\\\\\\r\\n]"), " ")
            .take(40)
            .ifBlank { "SENSEI" }

        val keyPair = if (preferAndroidKeyStore) {
            runCatching { generateKeyPairInAndroidKeyStore() }.getOrElse { generateSoftwareEcKeyPair() }
        } else {
            generateSoftwareEcKeyPair()
        }

        val cert = buildSelfSignedX509Certificate(
            keyPair = keyPair,
            commonName = cleanCn,
            orgName = ORG_NAME,
            validityDays = validityDays.coerceIn(1, 3650)
        )
        cert.checkValidity()
        return certToEnrolledInfo(cert, TlsCertOrigin.INTERNAL)
    }

    private fun generateKeyPairInAndroidKeyStore(): KeyPair {
        val generator = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
        )
            .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .build()
        generator.initialize(spec)
        return generator.generateKeyPair()
    }

    private fun generateSoftwareEcKeyPair(): KeyPair {
        val generator = KeyPairGenerator.getInstance("EC")
        generator.initialize(ECGenParameterSpec("secp256r1"), SecureRandom())
        return generator.generateKeyPair()
    }

    fun hasInternalKeystoreKey(): Boolean = runCatching {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        ks.containsAlias(KEYSTORE_ALIAS)
    }.getOrDefault(false)

    fun deleteInternalKeystoreKey() {
        runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (ks.containsAlias(KEYSTORE_ALIAS)) {
                ks.deleteEntry(KEYSTORE_ALIAS)
            }
        }
    }

    /**
     * Proves possession of the enrolled internal AndroidKeyStore private key by signing a fresh
     * 32-byte random nonce and verifying the ECDSA signature against the enrolled public key.
     */
    fun proveInternalCertPossession(expectedPublicKeyBase64: String): Boolean {
        if (expectedPublicKeyBase64.isBlank()) return false
        return runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val privateKey = ks.getKey(KEYSTORE_ALIAS, null) as? java.security.PrivateKey ?: return false
            val nonce = ByteArray(32).also { SecureRandom().nextBytes(it) }

            val signer = Signature.getInstance("SHA256withECDSA")
            signer.initSign(privateKey)
            signer.update(nonce)
            val sigBytes = signer.sign()

            val expectedPubBytes = Base64.decode(expectedPublicKeyBase64, Base64.NO_WRAP)
            val publicKey = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(expectedPubBytes))

            val verifier = Signature.getInstance("SHA256withECDSA")
            verifier.initVerify(publicKey)
            verifier.update(nonce)
            verifier.verify(sigBytes)
        }.getOrDefault(false)
    }

    /**
     * Parses an external X.509 certificate (.pem, .crt, .cer, .der) or PKCS#12 (.p12/.pfx).
     * Rejects oversized files and expired/not-yet-valid certificates.
     */
    fun parseExternalCertificate(
        rawBytes: ByteArray,
        fileName: String? = null,
        password: String? = null
    ): CertParseResult {
        if (rawBytes.isEmpty()) {
            return CertParseResult.Failure("Certificate file is empty.")
        }
        if (rawBytes.size > MAX_CERT_FILE_BYTES) {
            return CertParseResult.Failure("Certificate file exceeds 64 KB safety limit.")
        }

        val lowerName = fileName.orEmpty().lowercase(Locale.US)
        val looksPkcs12 = lowerName.endsWith(".p12") || lowerName.endsWith(".pfx")

        val cert: X509Certificate = if (looksPkcs12) {
            if (password == null) return CertParseResult.PasswordRequired
            val parsed = parsePkcs12(rawBytes, password)
                ?: return CertParseResult.Failure("Invalid PKCS#12 keystore or wrong passphrase.")
            parsed
        } else {
            runCatching {
                val cf = CertificateFactory.getInstance("X.509")
                cf.generateCertificate(ByteArrayInputStream(rawBytes)) as X509Certificate
            }.getOrElse {
                if (password == null && mightBePkcs12(rawBytes)) {
                    return CertParseResult.PasswordRequired
                }
                return CertParseResult.Failure("File is not a valid X.509 PEM/DER certificate.")
            }
        }

        return try {
            cert.checkValidity()
            CertParseResult.Success(cert, certToEnrolledInfo(cert, TlsCertOrigin.EXTERNAL))
        } catch (e: CertificateException) {
            CertParseResult.Failure("Certificate is expired or not yet valid: ${e.message ?: "check validity dates"}")
        }
    }

    /**
     * Verifies a presented external certificate file against the enrolled SHA-256 fingerprint
     * using constant-time comparison and checking the validity window.
     */
    fun verifyPresentedCertificateFile(
        rawBytes: ByteArray,
        enrolledFingerprint: String,
        fileName: String? = null,
        password: String? = null
    ): CertVerifyResult {
        if (enrolledFingerprint.isBlank()) {
            return CertVerifyResult.Failure("No TLS certificate is enrolled.")
        }
        return when (val parsed = parseExternalCertificate(rawBytes, fileName, password)) {
            is CertParseResult.PasswordRequired -> CertVerifyResult.PasswordRequired
            is CertParseResult.Failure -> CertVerifyResult.Failure(parsed.reason)
            is CertParseResult.Success -> {
                val matched = CredentialCrypto.verifyFingerprintConstantTime(
                    expectedHex = enrolledFingerprint,
                    actualHex = parsed.info.sha256Fingerprint
                )
                if (matched) {
                    CertVerifyResult.Verified
                } else {
                    CertVerifyResult.Failure("Certificate fingerprint does not match the enrolled Sensei certificate.")
                }
            }
        }
    }

    private fun parsePkcs12(rawBytes: ByteArray, password: String): X509Certificate? = runCatching {
        val ks = KeyStore.getInstance("PKCS12")
        ks.load(ByteArrayInputStream(rawBytes), password.toCharArray())
        val aliases = ks.aliases()
        while (aliases.hasMoreElements()) {
            val alias = aliases.nextElement()
            val cert = ks.getCertificate(alias) as? X509Certificate
            if (cert != null) return@runCatching cert
        }
        null
    }.getOrNull()

    private fun mightBePkcs12(rawBytes: ByteArray): Boolean =
        rawBytes.size > 4 && rawBytes[0] == 0x30.toByte()

    fun certToEnrolledInfo(cert: X509Certificate, origin: TlsCertOrigin): EnrolledTlsCertInfo {
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return EnrolledTlsCertInfo(
            subjectCn = TlsCertificateRepository.extractCn(cert.subjectX500Principal.name),
            issuerCn = TlsCertificateRepository.extractCn(cert.issuerX500Principal.name),
            sha256Fingerprint = TlsCertificateRepository.computeSha256Fingerprint(cert.encoded),
            validFrom = dateFmt.format(cert.notBefore),
            validUntil = dateFmt.format(cert.notAfter),
            serialHex = cert.serialNumber.toString(16).uppercase(Locale.US),
            origin = origin,
            publicKeyBase64 = Base64.encodeToString(cert.publicKey.encoded, Base64.NO_WRAP),
            publicPem = toPem(cert)
        )
    }

    fun toPem(cert: X509Certificate): String {
        val b64 = Base64.encodeToString(cert.encoded, Base64.NO_WRAP)
        val wrapped = b64.chunked(64).joinToString("\n")
        return "-----BEGIN CERTIFICATE-----\n$wrapped\n-----END CERTIFICATE-----\n"
    }

    // --- Minimal Pure-Kotlin DER / ASN.1 X.509 v3 Certificate Encoder (EC P-256 + SHA256withECDSA) ---

    internal fun buildSelfSignedX509Certificate(
        keyPair: KeyPair,
        commonName: String,
        orgName: String,
        validityDays: Int
    ): X509Certificate {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.MINUTE, -5) // allow minor clock skew
        }.time
        val expiry = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            time = now
            add(Calendar.DAY_OF_YEAR, validityDays)
        }.time

        val serialBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
        serialBytes[0] = (serialBytes[0].toInt() and 0x7F).toByte()
        val serial = BigInteger(1, serialBytes).let { if (it == BigInteger.ZERO) BigInteger.ONE else it }

        val sigAlgId = derSequence(
            // OID 1.2.840.10045.4.3.2 (ecdsa-with-SHA256)
            derOid(intArrayOf(1, 2, 840, 10045, 4, 3, 2))
        )

        val name = derSequence(
            derSet(
                derSequence(
                    derOid(intArrayOf(2, 5, 4, 3)), // CN
                    derUtf8String(commonName)
                )
            ),
            derSet(
                derSequence(
                    derOid(intArrayOf(2, 5, 4, 10)), // O
                    derUtf8String(orgName)
                )
            )
        )

        val validity = derSequence(
            derTime(now),
            derTime(expiry)
        )

        val extensions = derExplicit(
            3,
            derSequence(
                // BasicConstraints: CA:FALSE (critical)
                derSequence(
                    derOid(intArrayOf(2, 5, 29, 19)),
                    derBoolean(true),
                    derOctetString(derSequence())
                ),
                // KeyUsage: digitalSignature (critical)
                derSequence(
                    derOid(intArrayOf(2, 5, 29, 15)),
                    derBoolean(true),
                    derOctetString(byteArrayOf(0x03, 0x02, 0x07, 0x80.toByte()))
                )
            )
        )

        val tbsCert = derSequence(
            derExplicit(0, derInteger(BigInteger.valueOf(2))), // v3
            derInteger(serial),
            sigAlgId,
            name, // issuer
            validity,
            name, // subject
            keyPair.public.encoded, // SubjectPublicKeyInfo
            extensions
        )

        val signer = Signature.getInstance("SHA256withECDSA")
        signer.initSign(keyPair.private)
        signer.update(tbsCert)
        val signatureBytes = signer.sign()

        val certDer = derSequence(
            tbsCert,
            sigAlgId,
            derBitString(signatureBytes)
        )

        val cf = CertificateFactory.getInstance("X.509")
        return cf.generateCertificate(ByteArrayInputStream(certDer)) as X509Certificate
    }

    private fun derTlv(tag: Int, content: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(tag)
        writeLength(out, content.size)
        out.write(content)
        return out.toByteArray()
    }

    private fun writeLength(out: ByteArrayOutputStream, len: Int) {
        if (len < 0x80) {
            out.write(len)
        } else {
            val bytes = BigInteger.valueOf(len.toLong()).toByteArray()
            val start = if (bytes[0] == 0.toByte() && bytes.size > 1) 1 else 0
            val count = bytes.size - start
            out.write(0x80 or count)
            out.write(bytes, start, count)
        }
    }

    private fun derSequence(vararg items: ByteArray): ByteArray {
        val body = ByteArrayOutputStream()
        items.forEach { body.write(it) }
        return derTlv(0x30, body.toByteArray())
    }

    private fun derSet(vararg items: ByteArray): ByteArray {
        val body = ByteArrayOutputStream()
        items.forEach { body.write(it) }
        return derTlv(0x31, body.toByteArray())
    }

    private fun derExplicit(tagNumber: Int, content: ByteArray): ByteArray =
        derTlv(0xA0 or tagNumber, content)

    private fun derInteger(value: BigInteger): ByteArray =
        derTlv(0x02, value.toByteArray())

    private fun derBoolean(value: Boolean): ByteArray =
        derTlv(0x01, byteArrayOf(if (value) 0xFF.toByte() else 0x00))

    private fun derOctetString(content: ByteArray): ByteArray =
        derTlv(0x04, content)

    private fun derBitString(content: ByteArray): ByteArray {
        val payload = ByteArray(content.size + 1)
        payload[0] = 0x00
        System.arraycopy(content, 0, payload, 1, content.size)
        return derTlv(0x03, payload)
    }

    private fun derUtf8String(value: String): ByteArray =
        derTlv(0x0C, value.toByteArray(Charsets.UTF_8))

    private fun derOid(arc: IntArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(arc[0] * 40 + arc[1])
        for (i in 2 until arc.size) {
            var v = arc[i]
            val temp = mutableListOf<Int>()
            temp.add(v and 0x7F)
            v = v ushr 7
            while (v > 0) {
                temp.add((v and 0x7F) or 0x80)
                v = v ushr 7
            }
            for (j in temp.indices.reversed()) {
                out.write(temp[j])
            }
        }
        return derTlv(0x06, out.toByteArray())
    }

    private fun derTime(date: Date): ByteArray {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = date }
        val year = cal.get(Calendar.YEAR)
        return if (year in 1950..2049) {
            val fmt = SimpleDateFormat("yyMMddHHmmss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            derTlv(0x17, fmt.format(date).toByteArray(Charsets.US_ASCII))
        } else {
            val fmt = SimpleDateFormat("yyyyMMddHHmmss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            derTlv(0x18, fmt.format(date).toByteArray(Charsets.US_ASCII))
        }
    }
}
