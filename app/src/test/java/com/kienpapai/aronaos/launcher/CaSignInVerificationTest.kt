package com.kienpapai.aronaos.launcher

import android.content.Context
import android.util.Base64
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.kienpapai.aronaos.launcher.data.CaSignInVerifier
import com.kienpapai.aronaos.launcher.data.LauncherPreferencesRepository
import com.kienpapai.aronaos.launcher.data.TlsCertificateRepository
import com.kienpapai.aronaos.launcher.model.CaStepState
import com.kienpapai.aronaos.launcher.model.CaVerificationProgress
import com.kienpapai.aronaos.launcher.model.EnrolledCaBundleInfo
import com.kienpapai.aronaos.launcher.ui.components.CaSignInBundleCard
import com.kienpapai.aronaos.launcher.ui.theme.AronaOsTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.SecureRandom
import java.security.Signature
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.security.spec.ECGenParameterSpec
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class CaSignInVerificationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private data class ThreeTierChain(
        val rootKp: KeyPair,
        val rootCert: X509Certificate,
        val interKp: KeyPair,
        val interCert: X509Certificate,
        val primaryKp: KeyPair,
        val primaryCert: X509Certificate
    )

    @Test
    fun verify_three_steps_passes_in_either_chain_order() = runBlocking {
        val chain = buildThreeTierCaChain()
        val now = Date()
        val freshCrl = buildSignedCrl(
            issuerKp = chain.interKp,
            issuerCn = "SCHALE_INTERMEDIATE_CA",
            thisUpdate = Date(now.time - 86_400_000L),
            nextUpdate = Date(now.time + 86_400_000L * 7),
            revokedSerials = listOf(BigInteger.valueOf(999L))
        )

        val bundleForward = buildBundle(
            primary = chain.primaryCert,
            chain1 = chain.interCert,
            chain2 = chain.rootCert,
            crlBytes = freshCrl,
            crlName = "fresh.crl"
        )
        val emitted = mutableListOf<CaVerificationProgress>()
        val resForward = CaSignInVerifier.verifyThreeSteps(
            inputtedCert = chain.primaryCert,
            bundle = bundleForward,
            now = now,
            onProgress = { emitted.add(it) }
        )

        assertTrue("Expected Passed but got $resForward", resForward is CaSignInVerifier.CaVerifyOutcome.Passed)
        val finalProgress = (resForward as CaSignInVerifier.CaVerifyOutcome.Passed).progress
        assertEquals(CaStepState.PASSED, finalProgress.step1CaMatch)
        assertEquals(CaStepState.PASSED, finalProgress.step2ChainVerify)
        assertEquals(CaStepState.PASSED, finalProgress.step3CrlCheck)
        assertEquals(1f, finalProgress.progressFraction, 0.001f)
        assertTrue(finalProgress.allPassed)
        assertFalse(finalProgress.hasFailed)
        // Confirm progress callbacks walked throughCHECKING states in order
        assertTrue(emitted.any { it.step1CaMatch == CaStepState.CHECKING })
        assertTrue(emitted.any { it.step1CaMatch == CaStepState.PASSED && it.step2ChainVerify == CaStepState.CHECKING })
        assertTrue(emitted.any { it.step2ChainVerify == CaStepState.PASSED && it.step3CrlCheck == CaStepState.CHECKING })

        // Reversed enrollment order (root in slot 1, intermediate in slot 2) must also pass
        val bundleReversed = buildBundle(
            primary = chain.primaryCert,
            chain1 = chain.rootCert,
            chain2 = chain.interCert,
            crlBytes = freshCrl,
            crlName = "fresh.crl"
        )
        val resReversed = CaSignInVerifier.verifyThreeSteps(
            inputtedCert = chain.primaryCert,
            bundle = bundleReversed,
            now = now
        )
        assertTrue("Expected Passed for reversed chain order", resReversed is CaSignInVerifier.CaVerifyOutcome.Passed)
    }

    @Test
    fun verify_three_steps_stops_at_step1_when_input_ca_mismatches() = runBlocking {
        val chain = buildThreeTierCaChain()
        val impostor = buildCaCert(
            subjectCn = "IMPOSTOR_CA",
            issuerCn = "IMPOSTOR_CA",
            subjectKp = generateEcKeyPair(),
            issuerKp = null,
            serial = BigInteger.valueOf(555L),
            isCa = true
        )
        val bundle = buildBundle(chain.primaryCert, chain.interCert, chain.rootCert)

        val outcome = CaSignInVerifier.verifyThreeSteps(
            inputtedCert = impostor,
            bundle = bundle
        )
        assertTrue(outcome is CaSignInVerifier.CaVerifyOutcome.Failed)
        val failed = (outcome as CaSignInVerifier.CaVerifyOutcome.Failed).progress
        assertEquals(1, failed.failedStep)
        assertEquals(CaStepState.FAILED, failed.step1CaMatch)
        assertEquals(CaStepState.SKIPPED, failed.step2ChainVerify)
        assertEquals(CaStepState.SKIPPED, failed.step3CrlCheck)
    }

    @Test
    fun verify_three_steps_stops_at_step2_on_broken_or_duplicate_chain() = runBlocking {
        val chain = buildThreeTierCaChain()
        val rogueRootKp = generateEcKeyPair()
        val rogueRoot = buildCaCert(
            subjectCn = "ROGUE_ROOT_CA",
            issuerCn = "ROGUE_ROOT_CA",
            subjectKp = rogueRootKp,
            issuerKp = null,
            serial = BigInteger.valueOf(888L),
            isCa = true
        )

        // Broken chain: wrong root CA
        val brokenBundle = buildBundle(chain.primaryCert, chain.interCert, rogueRoot)
        val brokenOutcome = CaSignInVerifier.verifyThreeSteps(chain.primaryCert, brokenBundle)
        assertTrue(brokenOutcome is CaSignInVerifier.CaVerifyOutcome.Failed)
        val brokenProgress = (brokenOutcome as CaSignInVerifier.CaVerifyOutcome.Failed).progress
        assertEquals(2, brokenProgress.failedStep)
        assertEquals(CaStepState.PASSED, brokenProgress.step1CaMatch)
        assertEquals(CaStepState.FAILED, brokenProgress.step2ChainVerify)
        assertEquals(CaStepState.SKIPPED, brokenProgress.step3CrlCheck)

        // Duplicate cert reused across slots
        val dupBundle = buildBundle(chain.primaryCert, chain.interCert, chain.interCert)
        val dupOutcome = CaSignInVerifier.verifyThreeSteps(chain.primaryCert, dupBundle)
        assertTrue(dupOutcome is CaSignInVerifier.CaVerifyOutcome.Failed)
        assertEquals(2, (dupOutcome as CaSignInVerifier.CaVerifyOutcome.Failed).progress.failedStep)
    }

    @Test
    fun verify_three_steps_stops_at_step3_on_revoked_or_missing_crl() = runBlocking {
        val chain = buildThreeTierCaChain()
        val now = Date()
        val revokedCrl = buildSignedCrl(
            issuerKp = chain.interKp,
            issuerCn = "SCHALE_INTERMEDIATE_CA",
            thisUpdate = Date(now.time - 86_400_000L),
            nextUpdate = Date(now.time + 86_400_000L * 7),
            revokedSerials = listOf(chain.primaryCert.serialNumber)
        )

        val revokedBundle = buildBundle(
            primary = chain.primaryCert,
            chain1 = chain.interCert,
            chain2 = chain.rootCert,
            crlBytes = revokedCrl,
            crlName = "revoked.crl"
        )
        val revOutcome = CaSignInVerifier.verifyThreeSteps(chain.primaryCert, revokedBundle, now = now)
        assertTrue(revOutcome is CaSignInVerifier.CaVerifyOutcome.Failed)
        val revProgress = (revOutcome as CaSignInVerifier.CaVerifyOutcome.Failed).progress
        assertEquals(3, revProgress.failedStep)
        assertEquals(CaStepState.PASSED, revProgress.step1CaMatch)
        assertEquals(CaStepState.PASSED, revProgress.step2ChainVerify)
        assertEquals(CaStepState.FAILED, revProgress.step3CrlCheck)

        // Missing CRL DP + no offline CRL must fail closed at step 3
        val noCrlBundle = buildBundle(chain.primaryCert, chain.interCert, chain.rootCert)
        val noCrlOutcome = CaSignInVerifier.verifyThreeSteps(chain.primaryCert, noCrlBundle, now = now)
        assertTrue(noCrlOutcome is CaSignInVerifier.CaVerifyOutcome.Failed)
        val noCrlProgress = (noCrlOutcome as CaSignInVerifier.CaVerifyOutcome.Failed).progress
        assertEquals(3, noCrlProgress.failedStep)
        assertEquals(CaStepState.PASSED, noCrlProgress.step1CaMatch)
        assertEquals(CaStepState.PASSED, noCrlProgress.step2ChainVerify)
        assertEquals(CaStepState.FAILED, noCrlProgress.step3CrlCheck)
    }

    @Test
    fun preferences_persists_and_clears_enrolled_ca_bundle() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)
        val chain = buildThreeTierCaChain()
        val bundle = buildBundle(
            primary = chain.primaryCert,
            chain1 = chain.interCert,
            chain2 = chain.rootCert,
            crlBytes = byteArrayOf(1, 2, 3, 4),
            crlName = "schale.crl"
        )

        repo.saveEnrolledCaBundle(bundle)
        val saved = repo.settingsFlow.first().enrolledCaBundle
        assertTrue(saved.isCompleteThreeCaBundle)
        assertEquals("SCHALE_PRIMARY_CA", saved.primaryCaCn)
        assertEquals("SCHALE_INTERMEDIATE_CA", saved.chainCa1Cn)
        assertEquals("SCHALE_ROOT_CA", saved.chainCa2Cn)
        assertEquals("schale.crl", saved.offlineCrlName)
        assertTrue(saved.hasOfflineCrl)

        repo.clearAuthCredential()
        val cleared = repo.settingsFlow.first().enrolledCaBundle
        assertFalse(cleared.isAnyConfigured)
        assertEquals(0, cleared.enrolledCount)
    }

    @Test
    fun ca_signin_bundle_card_renders_status_bar_and_controls() {
        val chain = buildThreeTierCaChain()
        val bundle = buildBundle(chain.primaryCert, chain.interCert, chain.rootCert)
        val progress = CaVerificationProgress(
            step1CaMatch = CaStepState.PASSED,
            step2ChainVerify = CaStepState.PASSED,
            step3CrlCheck = CaStepState.FAILED,
            detailMessage = "Revoked in CRL",
            failedStep = 3
        )

        composeRule.setContent {
            AronaOsTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CaSignInBundleCard(
                        caBundle = bundle,
                        progress = progress,
                        onEnrollCaSlot = { _, _, _, _, _ -> },
                        onEnrollOfflineCrl = { _, _ -> },
                        onClearCaBundle = {},
                        onTestPipeline = {},
                        onSuppressAutoLock = {},
                        onShowToast = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("ca_signin_bundle_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_ca_status_bar").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_ca_status_step_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_ca_status_step_2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_ca_status_step_3").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_ca_status_progress").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("ca_test_pipeline_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("ca_clear_bundle_button").performScrollTo().assertIsDisplayed()
    }

    // --- Helpers ---

    private fun buildThreeTierCaChain(): ThreeTierChain {
        val rootKp = generateEcKeyPair()
        val rootCert = buildCaCert(
            subjectCn = "SCHALE_ROOT_CA",
            issuerCn = "SCHALE_ROOT_CA",
            subjectKp = rootKp,
            issuerKp = null,
            serial = BigInteger.valueOf(100L),
            isCa = true
        )
        val interKp = generateEcKeyPair()
        val interCert = buildCaCert(
            subjectCn = "SCHALE_INTERMEDIATE_CA",
            issuerCn = "SCHALE_ROOT_CA",
            subjectKp = interKp,
            issuerKp = rootKp,
            serial = BigInteger.valueOf(200L),
            isCa = true
        )
        val primaryKp = generateEcKeyPair()
        val primaryCert = buildCaCert(
            subjectCn = "SCHALE_PRIMARY_CA",
            issuerCn = "SCHALE_INTERMEDIATE_CA",
            subjectKp = primaryKp,
            issuerKp = interKp,
            serial = BigInteger.valueOf(300L),
            isCa = true
        )
        return ThreeTierChain(rootKp, rootCert, interKp, interCert, primaryKp, primaryCert)
    }

    private fun buildBundle(
        primary: X509Certificate,
        chain1: X509Certificate,
        chain2: X509Certificate,
        crlBytes: ByteArray? = null,
        crlName: String = ""
    ): EnrolledCaBundleInfo = EnrolledCaBundleInfo(
        primaryCaCn = TlsCertificateRepository.extractCn(primary.subjectX500Principal.name),
        primaryCaFingerprint = TlsCertificateRepository.computeSha256Fingerprint(primary.encoded),
        primaryCaPem = toPem(primary.encoded),
        chainCa1Cn = TlsCertificateRepository.extractCn(chain1.subjectX500Principal.name),
        chainCa1Fingerprint = TlsCertificateRepository.computeSha256Fingerprint(chain1.encoded),
        chainCa1Pem = toPem(chain1.encoded),
        chainCa2Cn = TlsCertificateRepository.extractCn(chain2.subjectX500Principal.name),
        chainCa2Fingerprint = TlsCertificateRepository.computeSha256Fingerprint(chain2.encoded),
        chainCa2Pem = toPem(chain2.encoded),
        offlineCrlBase64 = crlBytes?.let { Base64.encodeToString(it, Base64.NO_WRAP) }.orEmpty(),
        offlineCrlName = crlName
    )

    private fun toPem(der: ByteArray): String {
        val b64 = Base64.encodeToString(der, Base64.NO_WRAP)
        val lines = b64.chunked(64).joinToString("\n")
        return "-----BEGIN CERTIFICATE-----\n$lines\n-----END CERTIFICATE-----"
    }

    private fun generateEcKeyPair(): KeyPair {
        val gen = KeyPairGenerator.getInstance("EC")
        gen.initialize(ECGenParameterSpec("secp256r1"), SecureRandom())
        return gen.generateKeyPair()
    }

    private fun buildCaCert(
        subjectCn: String,
        issuerCn: String,
        subjectKp: KeyPair,
        issuerKp: KeyPair?,
        serial: BigInteger,
        isCa: Boolean
    ): X509Certificate {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.MINUTE, -10)
        }.time
        val expiry = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            time = now
            add(Calendar.DAY_OF_YEAR, 365)
        }.time
        val sigAlgId = derSequence(derOid(intArrayOf(1, 2, 840, 10045, 4, 3, 2)))
        val issuer = derName(issuerCn)
        val subject = derName(subjectCn)
        val validity = derSequence(derTime(now), derTime(expiry))

        val extList = mutableListOf<ByteArray>()
        if (isCa) {
            // BasicConstraints (OID 2.5.29.19), critical=true, cA=TRUE
            extList.add(
                derSequence(
                    derOid(intArrayOf(2, 5, 29, 19)),
                    derBoolean(true),
                    derOctetString(derSequence(derBoolean(true)))
                )
            )
        }
        val extensions = if (extList.isNotEmpty()) {
            derExplicit(3, derSequence(*extList.toTypedArray()))
        } else null

        val tbsParts = mutableListOf(
            derExplicit(0, derInteger(BigInteger.valueOf(2))),
            derInteger(serial),
            sigAlgId,
            issuer,
            validity,
            subject,
            subjectKp.public.encoded
        )
        if (extensions != null) tbsParts.add(extensions)
        val tbs = derSequence(*tbsParts.toTypedArray())

        val signingKey = (issuerKp ?: subjectKp).private
        val signer = Signature.getInstance("SHA256withECDSA")
        signer.initSign(signingKey)
        signer.update(tbs)
        val der = derSequence(tbs, sigAlgId, derBitString(signer.sign()))
        return CertificateFactory.getInstance("X.509")
            .generateCertificate(ByteArrayInputStream(der)) as X509Certificate
    }

    private fun buildSignedCrl(
        issuerKp: KeyPair,
        issuerCn: String,
        thisUpdate: Date,
        nextUpdate: Date,
        revokedSerials: List<BigInteger>
    ): ByteArray {
        val sigAlgId = derSequence(derOid(intArrayOf(1, 2, 840, 10045, 4, 3, 2)))
        val issuer = derName(issuerCn)
        val tbsParts = mutableListOf(
            derInteger(BigInteger.ONE), // v2 CRL
            sigAlgId,
            issuer,
            derTime(thisUpdate),
            derTime(nextUpdate)
        )
        if (revokedSerials.isNotEmpty()) {
            val entries = revokedSerials.map { serial ->
                val reasonExt = derSequence(
                    derOid(intArrayOf(2, 5, 29, 21)),
                    derOctetString(derTlv(0x0A, byteArrayOf(0x01)))
                )
                derSequence(
                    derInteger(serial),
                    derTime(thisUpdate),
                    derSequence(reasonExt)
                )
            }.toTypedArray()
            tbsParts.add(derSequence(*entries))
        }
        val tbs = derSequence(*tbsParts.toTypedArray())
        val signer = Signature.getInstance("SHA256withECDSA")
        signer.initSign(issuerKp.private)
        signer.update(tbs)
        return derSequence(tbs, sigAlgId, derBitString(signer.sign()))
    }

    private fun derName(commonName: String): ByteArray = derSequence(
        derSet(derSequence(derOid(intArrayOf(2, 5, 4, 3)), derUtf8String(commonName)))
    )

    private fun derTlv(tag: Int, content: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(tag)
        if (content.size < 0x80) {
            out.write(content.size)
        } else {
            val lenBytes = BigInteger.valueOf(content.size.toLong()).toByteArray()
            val start = if (lenBytes[0] == 0.toByte() && lenBytes.size > 1) 1 else 0
            val count = lenBytes.size - start
            out.write(0x80 or count)
            out.write(lenBytes, start, count)
        }
        out.write(content)
        return out.toByteArray()
    }

    private fun derSequence(vararg items: ByteArray): ByteArray =
        derTlv(0x30, ByteArrayOutputStream().apply { items.forEach(::write) }.toByteArray())

    private fun derSet(vararg items: ByteArray): ByteArray =
        derTlv(0x31, ByteArrayOutputStream().apply { items.forEach(::write) }.toByteArray())

    private fun derExplicit(tagNumber: Int, content: ByteArray): ByteArray =
        derTlv(0xA0 or tagNumber, content)

    private fun derBoolean(value: Boolean): ByteArray = derTlv(0x01, byteArrayOf(if (value) 0xFF.toByte() else 0x00))
    private fun derInteger(value: BigInteger): ByteArray = derTlv(0x02, value.toByteArray())
    private fun derOctetString(content: ByteArray): ByteArray = derTlv(0x04, content)
    private fun derUtf8String(value: String): ByteArray = derTlv(0x0C, value.toByteArray(Charsets.UTF_8))

    private fun derBitString(content: ByteArray): ByteArray {
        val payload = ByteArray(content.size + 1)
        System.arraycopy(content, 0, payload, 1, content.size)
        return derTlv(0x03, payload)
    }

    private fun derOid(arc: IntArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(arc[0] * 40 + arc[1])
        for (i in 2 until arc.size) {
            var v = arc[i]
            val parts = mutableListOf<Int>()
            parts.add(v and 0x7F)
            v = v ushr 7
            while (v > 0) {
                parts.add((v and 0x7F) or 0x80)
                v = v ushr 7
            }
            for (j in parts.indices.reversed()) out.write(parts[j])
        }
        return derTlv(0x06, out.toByteArray())
    }

    private fun derTime(date: Date): ByteArray {
        val fmt = SimpleDateFormat("yyMMddHHmmss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return derTlv(0x17, fmt.format(date).toByteArray(Charsets.US_ASCII))
    }
}
