package com.kienpapai.aronaos.launcher.model

enum class AuthMethod(val shortLabel: String) {
    NONE("OFF"),
    SWIPE("SWIPE"),
    PATTERN("PATTERN"),
    PIN("PIN"),
    PASSWORD("PASSWORD"),
    FINGERPRINT("FINGERPRINT"),
    FACE("FACE"),
    TLS_CERT("TLS CERT")
}

enum class TlsCertOrigin {
    INTERNAL,
    EXTERNAL
}

data class EnrolledTlsCertInfo(
    val subjectCn: String = "",
    val issuerCn: String = "",
    val sha256Fingerprint: String = "",
    val validFrom: String = "",
    val validUntil: String = "",
    val serialHex: String = "",
    val origin: TlsCertOrigin = TlsCertOrigin.INTERNAL,
    val publicKeyBase64: String = "",
    /** Public X.509 PEM certificate only (never contains a private key). */
    val publicPem: String = ""
) {
    val isEnrolled: Boolean
        get() = sha256Fingerprint.isNotBlank() && subjectCn.isNotBlank()
}

/**
 * Public-only CA trust bundle for 3-step CA sign-in verification:
 * 1. Check inputted CA matches Primary CA.
 * 2. Verify cryptographic certificate chain with the other 2 CAs (Chain CA 1 & Chain CA 2).
 * 3. Check CRL revocation status (remote HTTPS DP or attached offline .crl file).
 * Never stores private keys.
 */
data class EnrolledCaBundleInfo(
    val primaryCaCn: String = "",
    val primaryCaFingerprint: String = "",
    val primaryCaPem: String = "",
    val chainCa1Cn: String = "",
    val chainCa1Fingerprint: String = "",
    val chainCa1Pem: String = "",
    val chainCa2Cn: String = "",
    val chainCa2Fingerprint: String = "",
    val chainCa2Pem: String = "",
    val offlineCrlBase64: String = "",
    val offlineCrlName: String = ""
) {
    val hasPrimaryCa: Boolean
        get() = primaryCaPem.isNotBlank() && primaryCaFingerprint.isNotBlank()

    val hasChainCa1: Boolean
        get() = chainCa1Pem.isNotBlank() && chainCa1Fingerprint.isNotBlank()

    val hasChainCa2: Boolean
        get() = chainCa2Pem.isNotBlank() && chainCa2Fingerprint.isNotBlank()

    val hasOfflineCrl: Boolean
        get() = offlineCrlBase64.isNotBlank()

    val enrolledCount: Int
        get() = listOf(hasPrimaryCa, hasChainCa1, hasChainCa2).count { it }

    val isCompleteThreeCaBundle: Boolean
        get() = hasPrimaryCa && hasChainCa1 && hasChainCa2

    val isAnyConfigured: Boolean
        get() = hasPrimaryCa || hasChainCa1 || hasChainCa2 || hasOfflineCrl
}

enum class CaStepState {
    IDLE,
    CHECKING,
    PASSED,
    FAILED,
    SKIPPED
}

data class CaVerificationProgress(
    val step1CaMatch: CaStepState = CaStepState.IDLE,
    val step2ChainVerify: CaStepState = CaStepState.IDLE,
    val step3CrlCheck: CaStepState = CaStepState.IDLE,
    val detailMessage: String = "",
    val failedStep: Int? = null
) {
    val isRunning: Boolean
        get() = step1CaMatch == CaStepState.CHECKING ||
            step2ChainVerify == CaStepState.CHECKING ||
            step3CrlCheck == CaStepState.CHECKING

    val allPassed: Boolean
        get() = step1CaMatch == CaStepState.PASSED &&
            step2ChainVerify == CaStepState.PASSED &&
            step3CrlCheck == CaStepState.PASSED

    val hasFailed: Boolean
        get() = failedStep != null ||
            step1CaMatch == CaStepState.FAILED ||
            step2ChainVerify == CaStepState.FAILED ||
            step3CrlCheck == CaStepState.FAILED

    val progressFraction: Float
        get() {
            var done = 0f
            if (step1CaMatch == CaStepState.PASSED) done += 1f
            else if (step1CaMatch == CaStepState.CHECKING) done += 0.5f
            if (step2ChainVerify == CaStepState.PASSED) done += 1f
            else if (step2ChainVerify == CaStepState.CHECKING) done += 0.5f
            if (step3CrlCheck == CaStepState.PASSED) done += 1f
            else if (step3CrlCheck == CaStepState.CHECKING) done += 0.5f
            return (done / 3f).coerceIn(0f, 1f)
        }
}

sealed interface BiometricAvailability {
    data object Available : BiometricAvailability
    data object NoneEnrolled : BiometricAvailability
    data class Unavailable(val reason: String) : BiometricAvailability
}
