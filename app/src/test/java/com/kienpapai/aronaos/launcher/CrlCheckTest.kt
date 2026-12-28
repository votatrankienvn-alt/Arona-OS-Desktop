package com.kienpapai.aronaos.launcher

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.kienpapai.aronaos.launcher.data.CrlCheckManager
import com.kienpapai.aronaos.launcher.data.CrlCheckStatus
import com.kienpapai.aronaos.launcher.data.TlsClientCertManager
import com.kienpapai.aronaos.launcher.data.UserCertCategory
import com.kienpapai.aronaos.launcher.data.UserCertificateRepository
import com.kienpapai.aronaos.launcher.ui.components.UserCertificatesCard
import com.kienpapai.aronaos.launcher.ui.theme.AronaOsTheme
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
import java.net.InetAddress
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
class CrlCheckTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun crl_check_detects_not_revoked_stale_revoked_and_issuer_mismatch() {
        val kp = generateEcKeyPair()
        val cert = buildCertWithCrlDp(
            keyPair = kp,
            commonName = "SCHALE_CLIENT",
            serial = BigInteger.valueOf(123456L),
            crlUrls = listOf("http://crl.example.com/schale.crl")
        )
        val otherKp = generateEcKeyPair()
        val otherCert = buildCertWithCrlDp(
            keyPair = otherKp,
            commonName = "OTHER_CA",
            serial = BigInteger.valueOf(999L),
            crlUrls = emptyList()
        )

        val now = Date()
        val past = Date(now.time - 86_400_000L * 2)
        val future = Date(now.time + 86_400_000L * 7)
        val staleNext = Date(now.time - 3_600_000L)

        // 1. Not revoked (fresh CRL)
        val freshCrl = buildSignedCrl(
            keyPair = kp,
            issuerName = "SCHALE_CLIENT",
            thisUpdate = past,
            nextUpdate = future,
            revokedSerials = listOf(BigInteger.valueOf(777L))
        )
        val okRes = CrlCheckManager.checkCertificateAgainstCrlBytes(cert, freshCrl, "test.crl", now)
        assertTrue("Expected NotRevoked but got $okRes", okRes is CrlCheckStatus.NotRevoked)
        val ok = okRes as CrlCheckStatus.NotRevoked
        assertFalse(ok.isStale)
        assertEquals(1, ok.revokedEntriesCount)

        // 2. Stale CRL
        val staleCrl = buildSignedCrl(
            keyPair = kp,
            issuerName = "SCHALE_CLIENT",
            thisUpdate = past,
            nextUpdate = staleNext,
            revokedSerials = emptyList()
        )
        val staleRes = CrlCheckManager.checkCertificateAgainstCrlBytes(cert, staleCrl, "stale.crl", now)
        assertTrue(staleRes is CrlCheckStatus.NotRevoked)
        assertTrue((staleRes as CrlCheckStatus.NotRevoked).isStale)

        // 3. Revoked certificate
        val revokedCrl = buildSignedCrl(
            keyPair = kp,
            issuerName = "SCHALE_CLIENT",
            thisUpdate = past,
            nextUpdate = future,
            revokedSerials = listOf(cert.serialNumber)
        )
        val revRes = CrlCheckManager.checkCertificateAgainstCrlBytes(cert, revokedCrl, "revoked.crl", now)
        assertTrue("Expected Revoked but got $revRes", revRes is CrlCheckStatus.Revoked)
        val rev = revRes as CrlCheckStatus.Revoked
        assertEquals(cert.serialNumber.toString(16).uppercase(Locale.US), rev.serialHex)

        // 4. Issuer mismatch must fail safely (never report NotRevoked against wrong issuer CRL)
        val mismatchRes = CrlCheckManager.checkCertificateAgainstCrlBytes(otherCert, freshCrl, "wrong.crl", now)
        assertTrue("Expected Failed on issuer mismatch", mismatchRes is CrlCheckStatus.Failed)
    }

    @Test
    fun crl_check_extracts_cdp_urls_and_enforces_https_and_ssrf_guards() = runBlocking {
        val kp = generateEcKeyPair()
        val httpOnlyCert = buildCertWithCrlDp(
            keyPair = kp,
            commonName = "HTTP_CRL_CERT",
            serial = BigInteger.valueOf(42L),
            crlUrls = listOf("http://crl.example.org/root.crl")
        )
        val extracted = CrlCheckManager.extractCrlDistributionPoints(httpOnlyCert)
        assertEquals(listOf("http://crl.example.org/root.crl"), extracted)

        val blocked = CrlCheckManager.checkCertificateCrl(httpOnlyCert)
        assertTrue("HTTP CRL must be blocked by TLS policy", blocked is CrlCheckStatus.CleartextBlocked)

        val noDpCert = buildCertWithCrlDp(
            keyPair = kp,
            commonName = "NO_DP_CERT",
            serial = BigInteger.valueOf(43L),
            crlUrls = emptyList()
        )
        val noDp = CrlCheckManager.checkCertificateCrl(noDpCert)
        assertTrue(noDp is CrlCheckStatus.NoDistributionPoints)

        // Invalid / empty / oversized CRL bytes
        assertTrue(CrlCheckManager.checkCertificateAgainstCrlBytes(noDpCert, ByteArray(0), "e.crl") is CrlCheckStatus.Failed)
        assertTrue(
            CrlCheckManager.checkCertificateAgainstCrlBytes(
                noDpCert,
                ByteArray(CrlCheckManager.MAX_CRL_BYTES + 16),
                "big.crl"
            ) is CrlCheckStatus.Failed
        )
        assertTrue(
            CrlCheckManager.checkCertificateAgainstCrlBytes(
                noDpCert,
                "not-a-crl".toByteArray(),
                "bad.crl"
            ) is CrlCheckStatus.Failed
        )

        // SSRF protections
        assertTrue(CrlCheckManager.isDisallowedAddress(InetAddress.getByName("127.0.0.1")))
        assertTrue(CrlCheckManager.isDisallowedAddress(InetAddress.getByName("10.0.0.5")))
        assertTrue(CrlCheckManager.isDisallowedAddress(InetAddress.getByName("192.168.1.1")))
        assertTrue(CrlCheckManager.isDisallowedAddress(InetAddress.getByName("169.254.169.254")))
        assertFalse(CrlCheckManager.isDisallowedAddress(InetAddress.getByName("8.8.8.8")))
    }

    @Test
    fun user_certificates_card_renders_crl_controls_and_revoked_banner() {
        val certInfo = TlsClientCertManager.generateInternalCertificate(
            commonName = "VPN_USER",
            validityDays = 30,
            preferAndroidKeyStore = false
        )
        val x509 = CrlCheckManager.parseX509CertificateFromPem(certInfo.publicPem)!!
        val entry = UserCertificateRepository.parseX509CertificateToEntry(
            cert = x509,
            alias = "user:vpn",
            category = UserCertCategory.USER_CA
        )
        val revokedStatus = CrlCheckStatus.Revoked(
            source = "corp.crl",
            crlIssuerCn = "CORP_CA",
            revocationDate = "2026-12-01",
            reason = "KEY_COMPROMISE",
            serialHex = entry.serialHex,
            checkedAt = "12:00:00"
        )

        composeRule.setContent {
            AronaOsTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    UserCertificatesCard(
                        userCaCerts = listOf(entry),
                        appVpnCerts = emptyList(),
                        userCertCrlStatuses = mapOf(entry.sha256Fingerprint to revokedStatus),
                        isScanning = false,
                        scanError = null,
                        onRefreshUserCerts = {},
                        onKeyChainAliasSelected = {},
                        onRemoveKeyChainAlias = {},
                        onSuppressAutoLock = {},
                        onShowToast = {}
                    )
                }
            }
        }

        // Expand row to reveal CRL controls and banner
        composeRule.onNodeWithTag("user_ca_cert_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("user_ca_cert_0_check_crl").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("user_ca_cert_0_load_crl_file").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("user_ca_cert_0_crl_result", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
    }

    // --- Minimal Pure-Kotlin DER Builders for Unit Testing ---

    private fun generateEcKeyPair(): KeyPair {
        val gen = KeyPairGenerator.getInstance("EC")
        gen.initialize(ECGenParameterSpec("secp256r1"), SecureRandom())
        return gen.generateKeyPair()
    }

    private fun buildCertWithCrlDp(
        keyPair: KeyPair,
        commonName: String,
        serial: BigInteger,
        crlUrls: List<String>
    ): X509Certificate {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.MINUTE, -5)
        }.time
        val expiry = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            time = now
            add(Calendar.DAY_OF_YEAR, 30)
        }.time
        val sigAlgId = derSequence(derOid(intArrayOf(1, 2, 840, 10045, 4, 3, 2)))
        val name = derSequence(
            derSet(derSequence(derOid(intArrayOf(2, 5, 4, 3)), derUtf8String(commonName)))
        )
        val validity = derSequence(derTime(now), derTime(expiry))

        val extList = mutableListOf<ByteArray>()
        if (crlUrls.isNotEmpty()) {
            val dpItems = crlUrls.map { url ->
                val uriName = derTlv(0x86, url.toByteArray(Charsets.US_ASCII))
                val fullName = derExplicit(0, uriName)
                val dpName = derExplicit(0, fullName)
                derSequence(dpName)
            }.toTypedArray()
            val cdpExtValue = derSequence(*dpItems)
            extList.add(
                derSequence(
                    derOid(intArrayOf(2, 5, 29, 31)),
                    derOctetString(cdpExtValue)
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
            name,
            validity,
            name,
            keyPair.public.encoded
        )
        if (extensions != null) tbsParts.add(extensions)
        val tbs = derSequence(*tbsParts.toTypedArray())

        val signer = Signature.getInstance("SHA256withECDSA")
        signer.initSign(keyPair.private)
        signer.update(tbs)
        val der = derSequence(tbs, sigAlgId, derBitString(signer.sign()))
        return CertificateFactory.getInstance("X.509")
            .generateCertificate(ByteArrayInputStream(der)) as X509Certificate
    }

    private fun buildSignedCrl(
        keyPair: KeyPair,
        issuerName: String,
        thisUpdate: Date,
        nextUpdate: Date,
        revokedSerials: List<BigInteger>
    ): ByteArray {
        val sigAlgId = derSequence(derOid(intArrayOf(1, 2, 840, 10045, 4, 3, 2)))
        val issuer = derSequence(
            derSet(derSequence(derOid(intArrayOf(2, 5, 4, 3)), derUtf8String(issuerName)))
        )
        val tbsParts = mutableListOf(
            derInteger(BigInteger.ONE), // v2 CRL
            sigAlgId,
            issuer,
            derTime(thisUpdate),
            derTime(nextUpdate)
        )
        if (revokedSerials.isNotEmpty()) {
            val entries = revokedSerials.map { serial ->
                // CRL entry with reasonCode = keyCompromise (1)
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
        signer.initSign(keyPair.private)
        signer.update(tbs)
        return derSequence(tbs, sigAlgId, derBitString(signer.sign()))
    }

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
