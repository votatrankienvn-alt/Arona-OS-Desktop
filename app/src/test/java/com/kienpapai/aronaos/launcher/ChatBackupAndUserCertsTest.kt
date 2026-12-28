package com.kienpapai.aronaos.launcher

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.kienpapai.aronaos.launcher.data.ChatBackupManager
import com.kienpapai.aronaos.launcher.data.LauncherPreferencesRepository
import com.kienpapai.aronaos.launcher.data.TlsClientCertManager
import com.kienpapai.aronaos.launcher.data.UserCertCategory
import com.kienpapai.aronaos.launcher.data.UserCertificateRepository
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import com.kienpapai.aronaos.launcher.ui.LauncherViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class ChatBackupAndUserCertsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @After
    fun cleanup() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)
        repo.saveMomoChats(emptyMap())
        repo.setSavedKeyChainCertAliases(emptySet())
    }

    @Test
    fun chat_backup_export_and_parse_round_trip_preserves_utf8_and_sanitizes() {
        val chats = mapOf(
            "arona" to listOf(
                MomoChatMessage("m1", "arona", true, "Xin chào\tArona!\nHôm nay thế nào?", "09:00"),
                MomoChatMessage("m2", "arona", false, "Chào Thầy! Shittim Chest hoạt động ổn định!", "09:01")
            ),
            "miku" to listOf(
                MomoChatMessage("m3", "miku", false, "San-kyuu~ 39!", "03:09")
            )
        )
        val bonds = mapOf("arona" to 150, "miku" to 390)

        val json = ChatBackupManager.exportToJson(
            senseiName = "SENSEI",
            chats = chats,
            studentBondXp = bonds
        )
        val parsed = ChatBackupManager.parseBackupJson(json.toByteArray(Charsets.UTF_8))
        assertTrue(parsed is ChatBackupManager.BackupParseResult.Success)
        val ok = parsed as ChatBackupManager.BackupParseResult.Success

        assertEquals(2, ok.threadCount)
        assertEquals(3, ok.messageCount)
        assertEquals("SENSEI", ok.payload.senseiName)
        assertEquals(150, ok.payload.studentBondXp["arona"])
        assertEquals(390, ok.payload.studentBondXp["miku"])
        val firstMsg = ok.payload.chats["arona"]?.first()
        assertNotNull(firstMsg)
        assertFalse("Tabs must be sanitized for DataStore format", firstMsg!!.text.contains('\t'))
        assertFalse("Newlines must be sanitized for DataStore format", firstMsg.text.contains('\n'))
        assertTrue(firstMsg.text.contains("Xin chào Arona!"))
    }

    @Test
    fun chat_backup_rejects_oversized_invalid_and_wrong_format_payloads() {
        val empty = ChatBackupManager.parseBackupJson(ByteArray(0))
        assertTrue(empty is ChatBackupManager.BackupParseResult.Failure)

        val oversized = ByteArray(ChatBackupManager.MAX_BACKUP_BYTES + 16) { 'a'.code.toByte() }
        val bigRes = ChatBackupManager.parseBackupJson(oversized)
        assertTrue(bigRes is ChatBackupManager.BackupParseResult.Failure)

        val badJson = ChatBackupManager.parseBackupJson("{not-json".toByteArray(Charsets.UTF_8))
        assertTrue(badJson is ChatBackupManager.BackupParseResult.Failure)

        val wrongFormat = """{"format":"other_app","version":1,"chats":{}}"""
        val wrongFmtRes = ChatBackupManager.parseBackupJson(wrongFormat.toByteArray(Charsets.UTF_8))
        assertTrue(wrongFmtRes is ChatBackupManager.BackupParseResult.Failure)

        val wrongVersion = """{"format":"arona_os_momotalk_backup","version":99,"chats":{}}"""
        val wrongVerRes = ChatBackupManager.parseBackupJson(wrongVersion.toByteArray(Charsets.UTF_8))
        assertTrue(wrongVerRes is ChatBackupManager.BackupParseResult.Failure)
    }

    @Test
    fun chat_backup_merge_deduplicates_by_id_and_persists_in_datastore() = runBlocking {
        val existing = mapOf(
            "arona" to listOf(
                MomoChatMessage("m1", "arona", true, "Hello", "08:00")
            )
        )
        val incoming = mapOf(
            "arona" to listOf(
                MomoChatMessage("m1", "arona", true, "Hello duplicate", "08:00"),
                MomoChatMessage("m2", "arona", false, "Welcome back!", "08:01")
            ),
            "shiroko" to listOf(
                MomoChatMessage("m3", "shiroko", false, "Nn, ready for patrol.", "08:05")
            )
        )

        val (merged, added) = ChatBackupManager.mergeChats(existing, incoming)
        assertEquals(2, added)
        assertEquals(2, merged["arona"]?.size)
        assertEquals("Hello", merged["arona"]?.first()?.text)
        assertEquals(1, merged["shiroko"]?.size)

        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)
        repo.restoreMomoChatsAndBonds(merged, mapOf("shiroko" to 60), replaceExisting = false)
        val loaded = repo.settingsFlow.first()
        assertEquals(2, loaded.momoChats["arona"]?.size)
        assertEquals(1, loaded.momoChats["shiroko"]?.size)
        assertEquals(60, loaded.studentBondXp["shiroko"])
    }

    @Test
    fun user_certificate_repository_parses_public_x509_metadata_and_eku_labels() {
        val generated = TlsClientCertManager.generateInternalCertificate(
            commonName = "SENSEI_VPN",
            validityDays = 30,
            preferAndroidKeyStore = false
        )
        val cf = CertificateFactory.getInstance("X.509")
        val x509 = cf.generateCertificate(
            ByteArrayInputStream(generated.publicPem.toByteArray(Charsets.UTF_8))
        ) as X509Certificate

        val entry = UserCertificateRepository.parseX509CertificateToEntry(
            cert = x509,
            alias = "vpn-schale-01",
            category = UserCertCategory.APP_VPN_KEYCHAIN,
            chainLength = 2
        )

        assertEquals("vpn-schale-01", entry.alias)
        assertEquals("SENSEI_VPN", entry.subjectCn)
        assertEquals("SCHALE Shittim Chest", entry.organization)
        assertEquals(generated.sha256Fingerprint, entry.sha256Fingerprint)
        assertTrue(entry.isValidNow)
        assertFalse(entry.isCa)
        assertEquals(2, entry.chainLength)
        assertEquals("EC", entry.keyAlgorithm)
        assertTrue(entry.publicPem.contains("BEGIN CERTIFICATE"))
        assertFalse("Must never contain private key", entry.publicPem.contains("PRIVATE KEY"))

        val ekuLabels = UserCertificateRepository.mapExtendedKeyUsageOids(
            listOf("1.3.6.1.5.5.7.3.2", "1.3.6.1.5.5.8.2.2", "1.3.6.1.5.5.7.3.1")
        )
        assertTrue("TLS Client Auth" in ekuLabels)
        assertTrue("IKE / VPN" in ekuLabels)
        assertTrue("TLS Server Auth" in ekuLabels)

        // AndroidCAStore should return cleanly without crashing in Robolectric
        val caScan = UserCertificateRepository.readUserCaCertificates()
        assertNotNull(caScan.certificates)
    }

    @Test
    fun saved_keychain_aliases_persist_in_preferences_repository() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)
        repo.setSavedKeyChainCertAliases(setOf("vpn-home", "work-app-cert", "invalid|pipe"))
        val loaded = repo.settingsFlow.first()
        assertEquals(setOf("vpn-home", "work-app-cert"), loaded.savedKeyChainCertAliases)
    }

    @Test
    fun momotalk_backup_dialog_and_settings_cards_render_and_respond() {
        val vm = ViewModelProvider(composeRule.activity)[LauncherViewModel::class.java]

        // 1. Verify MomoTalk backup header button opens backup dialog
        composeRule.runOnUiThread { vm.navigateTo(LauncherScreen.MOMOTALK) }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("momotalk_backup_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("momotalk_backup_button").performClick()
        composeRule.onNodeWithTag("chat_backup_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("export_chat_backup_button").assertIsDisplayed()
        composeRule.onNodeWithTag("import_chat_backup_button").assertIsDisplayed()
        composeRule.onNodeWithTag("chat_backup_mode_replace").performClick()
        composeRule.onNodeWithTag("chat_backup_close_button").performClick()

        // 2. Verify Settings contains UserCertificatesCard and ChatBackupSettingsCard
        composeRule.runOnUiThread { vm.navigateTo(LauncherScreen.OS_SETTINGS) }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("user_certificates_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("user_certificates_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("scan_user_certs_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("pick_keychain_cert_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("chat_backup_card").performScrollTo().assertIsDisplayed()
    }
}
