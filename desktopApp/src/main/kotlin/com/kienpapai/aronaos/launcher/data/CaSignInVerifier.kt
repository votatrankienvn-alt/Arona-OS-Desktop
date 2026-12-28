package com.kienpapai.aronaos.launcher.data

import android.util.Base64
import com.kienpapai.aronaos.launcher.model.CaStepState
import com.kienpapai.aronaos.launcher.model.CaVerificationProgress
import com.kienpapai.aronaos.launcher.model.EnrolledCaBundleInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.Date

/**
 * Executes the strict 3-step CA sign-in verification pipeline:
 *  1. Check inputted CA matches the enrolled Primary CA (constant-time SHA-256 fingerprint).
 *  2. Verify the cryptographic certificate chain across the inputted CA and the other 2 CAs.
 *  3. Check CRL revocation status (attached offline .crl or HTTPS CRL Distribution Points).
 */
object CaSignInVerifier {

    sealed interface CaVerifyOutcome {
        data class Passed(val progress: CaVerificationProgress) : CaVerifyOutcome
        data class Failed(val progress: CaVerificationProgress, val reason: String) : CaVerifyOutcome
    }

    suspend fun verifyThreeSteps(
        inputtedCert: X509Certificate,
        bundle: EnrolledCaBundleInfo,
        overrideCrlBytes: ByteArray? = null,
        overrideCrlSource: String? = null,
        now: Date = Date(),
        onProgress: (CaVerificationProgress) -> Unit = {}
    ): CaVerifyOutcome = withContext(Dispatchers.Default) {
        // --- STEP 1: Check CA inputted ---
        val step1Checking = CaVerificationProgress(
            step1CaMatch = CaStepState.CHECKING,
            step2ChainVerify = CaStepState.IDLE,
            step3CrlCheck = CaStepState.IDLE,
            detailMessage = "Step 1/3: Checking inputted CA fingerprint and validity..."
        )
        onProgress(step1Checking)

        if (!bundle.hasPrimaryCa) {
            val reason = "Primary CA is not enrolled. Configure all 3 CAs in Settings first."
            val failed = CaVerificationProgress(
                step1CaMatch = CaStepState.FAILED,
                step2ChainVerify = CaStepState.SKIPPED,
                step3CrlCheck = CaStepState.SKIPPED,
                detailMessage = reason,
                failedStep = 1
            )
            onProgress(failed)
            return@withContext CaVerifyOutcome.Failed(failed, reason)
        }

        try {
            inputtedCert.checkValidity(now)
        } catch (e: CertificateException) {
            val reason = "Inputted CA is expired or not yet valid: ${e.message ?: "validity check failed"}"
            val failed = CaVerificationProgress(
                step1CaMatch = CaStepState.FAILED,
                step2ChainVerify = CaStepState.SKIPPED,
                step3CrlCheck = CaStepState.SKIPPED,
                detailMessage = reason,
                failedStep = 1
            )
            onProgress(failed)
            return@withContext CaVerifyOutcome.Failed(failed, reason)
        }

        val inputFingerprint = TlsCertificateRepository.computeSha256Fingerprint(inputtedCert.encoded)
        val matched = CredentialCrypto.verifyFingerprintConstantTime(
            expectedHex = bundle.primaryCaFingerprint,
            actualHex = inputFingerprint
        )
        if (!matched) {
            val inputCn = TlsCertificateRepository.extractCn(inputtedCert.subjectX500Principal.name)
            val reason = "Inputted CA ($inputCn) does not match enrolled Primary CA (${bundle.primaryCaCn})."
            val failed = CaVerificationProgress(
                step1CaMatch = CaStepState.FAILED,
                step2ChainVerify = CaStepState.SKIPPED,
                step3CrlCheck = CaStepState.SKIPPED,
                detailMessage = reason,
                failedStep = 1
            )
            onProgress(failed)
            return@withContext CaVerifyOutcome.Failed(failed, reason)
        }

        // --- STEP 2: Check chain with the other 2 CAs ---
        val step2Checking = CaVerificationProgress(
            step1CaMatch = CaStepState.PASSED,
            step2ChainVerify = CaStepState.CHECKING,
            step3CrlCheck = CaStepState.IDLE,
            detailMessage = "Step 2/3: Verifying certificate chain with the other 2 CAs..."
        )
        onProgress(step2Checking)

        val chainCa1 = CrlCheckManager.parseX509CertificateFromPem(bundle.chainCa1Pem)
        val chainCa2 = CrlCheckManager.parseX509CertificateFromPem(bundle.chainCa2Pem)
        if (chainCa1 == null || chainCa2 == null) {
            val reason = "Both additional chain CAs (CA #2 and CA #3) must be enrolled to verify the chain."
            val failed = CaVerificationProgress(
                step1CaMatch = CaStepState.PASSED,
                step2ChainVerify = CaStepState.FAILED,
                step3CrlCheck = CaStepState.SKIPPED,
                detailMessage = reason,
                failedStep = 2
            )
            onProgress(failed)
            return@withContext CaVerifyOutcome.Failed(failed, reason)
        }

        val chainError = verifyThreeCaChain(inputtedCert, chainCa1, chainCa2, now)
        if (chainError != null) {
            val failed = CaVerificationProgress(
                step1CaMatch = CaStepState.PASSED,
                step2ChainVerify = CaStepState.FAILED,
                step3CrlCheck = CaStepState.SKIPPED,
                detailMessage = chainError,
                failedStep = 2
            )
            onProgress(failed)
            return@withContext CaVerifyOutcome.Failed(failed, chainError)
        }

        // --- STEP 3: Check CRL ---
        val step3Checking = CaVerificationProgress(
            step1CaMatch = CaStepState.PASSED,
            step2ChainVerify = CaStepState.PASSED,
            step3CrlCheck = CaStepState.CHECKING,
            detailMessage = "Step 3/3: Checking CRL revocation status..."
        )
        onProgress(step3Checking)

        val crlBytes = overrideCrlBytes ?: decodeOfflineCrl(bundle.offlineCrlBase64)
        val crlSource = overrideCrlSource ?: bundle.offlineCrlName.ifBlank { "enrolled.crl" }

        val crlStatus = if (crlBytes != null) {
            checkChainAgainstCrlBytes(
                certs = listOf(inputtedCert, chainCa1, chainCa2),
                rawBytes = crlBytes,
                source = crlSource,
                now = now
            )
        } else {
            CrlCheckManager.checkCertificateCrl(cert = inputtedCert, now = now)
        }

        return@withContext when (crlStatus) {
            is CrlCheckStatus.NotRevoked -> {
                val msg = if (crlStatus.isStale) {
                    "All 3 steps passed — not revoked (note: CRL is past nextUpdate ${crlStatus.nextUpdate})."
                } else {
                    "All 3 steps passed — CA matched, 3-CA chain valid, and CRL reports not revoked."
                }
                val passed = CaVerificationProgress(
                    step1CaMatch = CaStepState.PASSED,
                    step2ChainVerify = CaStepState.PASSED,
                    step3CrlCheck = CaStepState.PASSED,
                    detailMessage = msg
                )
                onProgress(passed)
                CaVerifyOutcome.Passed(passed)
            }
            is CrlCheckStatus.Revoked -> {
                val reason = "REVOKED on ${crlStatus.revocationDate} (${crlStatus.reason}) by ${crlStatus.crlIssuerCn}."
                val failed = CaVerificationProgress(
                    step1CaMatch = CaStepState.PASSED,
                    step2ChainVerify = CaStepState.PASSED,
                    step3CrlCheck = CaStepState.FAILED,
                    detailMessage = reason,
                    failedStep = 3
                )
                onProgress(failed)
                CaVerifyOutcome.Failed(failed, reason)
            }
            is CrlCheckStatus.CleartextBlocked -> {
                val reason = "CRL uses cleartext HTTP (blocked by TLS policy). Attach an offline .crl file in Settings."
                val failed = CaVerificationProgress(
                    step1CaMatch = CaStepState.PASSED,
                    step2ChainVerify = CaStepState.PASSED,
                    step3CrlCheck = CaStepState.FAILED,
                    detailMessage = reason,
                    failedStep = 3
                )
                onProgress(failed)
                CaVerifyOutcome.Failed(failed, reason)
            }
            is CrlCheckStatus.NoDistributionPoints -> {
                val reason = "No CRL Distribution Point found and no offline .crl attached."
                val failed = CaVerificationProgress(
                    step1CaMatch = CaStepState.PASSED,
                    step2ChainVerify = CaStepState.PASSED,
                    step3CrlCheck = CaStepState.FAILED,
                    detailMessage = reason,
                    failedStep = 3
                )
                onProgress(failed)
                CaVerifyOutcome.Failed(failed, reason)
            }
            is CrlCheckStatus.Failed -> {
                val failed = CaVerificationProgress(
                    step1CaMatch = CaStepState.PASSED,
                    step2ChainVerify = CaStepState.PASSED,
                    step3CrlCheck = CaStepState.FAILED,
                    detailMessage = crlStatus.reason,
                    failedStep = 3
                )
                onProgress(failed)
                CaVerifyOutcome.Failed(failed, crlStatus.reason)
            }
            else -> {
                val reason = "CRL check did not complete."
                val failed = CaVerificationProgress(
                    step1CaMatch = CaStepState.PASSED,
                    step2ChainVerify = CaStepState.PASSED,
                    step3CrlCheck = CaStepState.FAILED,
                    detailMessage = reason,
                    failedStep = 3
                )
                onProgress(failed)
                CaVerifyOutcome.Failed(failed, reason)
            }
        }
    }

    /**
     * Verifies a 3-CA trust chain cryptographically:
     *  - All 3 certificates must be valid at [now].
     *  - Starting from [primaryCa], links through [chainCa1] and [chainCa2] (in either order)
     *    using X500Principal issuer/subject matching AND `child.verify(parent.publicKey)`.
     *  - The final root CA must be self-signed (`root.verify(root.publicKey)`) with CA basicConstraints.
     *
     * Returns null on success, or a human-readable error message on failure.
     */
    internal fun verifyThreeCaChain(
        primaryCa: X509Certificate,
        chainCa1: X509Certificate,
        chainCa2: X509Certificate,
        now: Date = Date()
    ): String? {
        val allCerts = listOf(
            "Primary CA" to primaryCa,
            "Chain CA 1" to chainCa1,
            "Chain CA 2" to chainCa2
        )

        // Ensure all 3 certificates are within their validity window
        for ((label, cert) in allCerts) {
            try {
                cert.checkValidity(now)
            } catch (_: CertificateException) {
                val cn = TlsCertificateRepository.extractCn(cert.subjectX500Principal.name)
                return "$label ($cn) is expired or not yet valid."
            }
        }

        // Prevent duplicate certificate reuse masquerading as 3 distinct CAs
        val fps = allCerts.map { (_, cert) -> TlsCertificateRepository.computeSha256Fingerprint(cert.encoded) }
        if (fps.toSet().size < 3) {
            return "Chain verification requires 3 distinct CA certificates."
        }

        // Try both possible link orders: primary -> ca1 -> ca2 or primary -> ca2 -> ca1
        val orderAError = verifyOrderedChain(primaryCa, chainCa1, chainCa2)
        if (orderAError == null) return null
        val orderBError = verifyOrderedChain(primaryCa, chainCa2, chainCa1)
        if (orderBError == null) return null

        return "3-CA chain verification failed: $orderAError"
    }

    private fun verifyOrderedChain(
        leafCa: X509Certificate,
        intermediateCa: X509Certificate,
        rootCa: X509Certificate
    ): String? {
        if (intermediateCa.basicConstraints < 0) {
            val cn = TlsCertificateRepository.extractCn(intermediateCa.subjectX500Principal.name)
            return "$cn is missing CA BasicConstraints."
        }
        if (rootCa.basicConstraints < 0) {
            val cn = TlsCertificateRepository.extractCn(rootCa.subjectX500Principal.name)
            return "$cn is missing CA BasicConstraints."
        }
        if (leafCa.issuerX500Principal != intermediateCa.subjectX500Principal) {
            return "Primary CA issuer does not match intermediate CA subject."
        }
        val leafSigOk = runCatching { leafCa.verify(intermediateCa.publicKey) }.isSuccess
        if (!leafSigOk) {
            return "Primary CA signature failed verification against intermediate CA."
        }
        if (intermediateCa.issuerX500Principal != rootCa.subjectX500Principal) {
            return "Intermediate CA issuer does not match root CA subject."
        }
        val intSigOk = runCatching { intermediateCa.verify(rootCa.publicKey) }.isSuccess
        if (!intSigOk) {
            return "Intermediate CA signature failed verification against root CA."
        }
        if (rootCa.issuerX500Principal != rootCa.subjectX500Principal) {
            return "Root CA is not self-issued."
        }
        val rootSigOk = runCatching { rootCa.verify(rootCa.publicKey) }.isSuccess
        if (!rootSigOk) {
            return "Root CA self-signature verification failed."
        }
        return null
    }

    private fun checkChainAgainstCrlBytes(
        certs: List<X509Certificate>,
        rawBytes: ByteArray,
        source: String,
        now: Date
    ): CrlCheckStatus {
        var matchingNotRevoked: CrlCheckStatus.NotRevoked? = null
        var lastError: CrlCheckStatus? = null
        for (cert in certs) {
            when (val res = CrlCheckManager.checkCertificateAgainstCrlBytes(cert, rawBytes, source, now)) {
                is CrlCheckStatus.Revoked -> return res
                is CrlCheckStatus.NotRevoked -> {
                    if (matchingNotRevoked == null) matchingNotRevoked = res
                }
                is CrlCheckStatus.Failed -> {
                    // Only save first error; another cert in the chain may match the CRL's issuer
                    if (lastError == null) lastError = res
                }
                else -> Unit
            }
        }
        return matchingNotRevoked ?: lastError ?: CrlCheckStatus.Failed(
            source = source,
            reason = "CRL did not match any issuer in the 3-CA chain."
        )
    }

    private fun decodeOfflineCrl(base64: String): ByteArray? {
        if (base64.isBlank()) return null
        return runCatching { Base64.decode(base64, Base64.NO_WRAP) }.getOrNull()
    }
}
