package com.kienpapai.aronaos.launcher

import android.app.Application
import android.content.pm.ApplicationInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.kienpapai.aronaos.launcher.data.TlsCertificateRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class TlsSecurityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun certificate_dn_and_sha256_fingerprint_helpers_work() {
        assertEquals(
            "WR2",
            TlsCertificateRepository.extractCn("CN=WR2,O=Google Trust Services,C=US")
        )
        assertEquals(
            "upload.video.google.com",
            TlsCertificateRepository.extractCn("O=Google LLC, CN=upload.video.google.com, C=US")
        )
        assertEquals(
            "O=Fallback Org",
            TlsCertificateRepository.extractCn("O=Fallback Org")
        )

        val fp = TlsCertificateRepository.computeSha256Fingerprint("arona-os-tls".toByteArray())
        val bytes = fp.split(":")
        assertEquals(32, bytes.size)
        assertTrue(bytes.all { it.length == 2 && it.all { ch -> ch in '0'..'9' || ch in 'A'..'F' } })

        val shortened = TlsCertificateRepository.shortenFingerprint(fp)
        assertTrue(shortened.contains("…"))
    }

    @Test
    fun manifest_disables_cleartext_and_bundles_network_security_config() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val usesCleartext = (app.applicationInfo.flags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC) != 0
        assertEquals(false, usesCleartext)

        val parser = app.resources.getXml(R.xml.network_security_config)
        val tags = mutableSetOf<String>()
        var event = parser.eventType
        while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
            if (event == org.xmlpull.v1.XmlPullParser.START_TAG) {
                tags.add(parser.name)
            }
            event = parser.next()
        }
        assertTrue("base-config" in tags)
        assertTrue("domain-config" in tags)
        assertTrue("trust-anchors" in tags)
        assertTrue("certificates" in tags)
    }

    @Test
    fun os_settings_displays_tls_security_card_and_verify_button() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tls_security_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("tls_check_result_box").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("verify_tls_button").performScrollTo().assertIsDisplayed()
    }
}
