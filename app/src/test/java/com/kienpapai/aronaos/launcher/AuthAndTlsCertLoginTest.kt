package com.kienpapai.aronaos.launcher

import android.app.Application
import android.view.KeyEvent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.kienpapai.aronaos.launcher.data.CredentialCrypto
import com.kienpapai.aronaos.launcher.data.LauncherPreferencesRepository
import com.kienpapai.aronaos.launcher.data.TlsClientCertManager
import com.kienpapai.aronaos.launcher.model.AppCategory
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.model.TlsCertOrigin
import com.kienpapai.aronaos.launcher.ui.LauncherViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class AuthAndTlsCertLoginTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @After
    fun resetAuthAndAppLockState() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)
        repo.clearAuthCredential()
        repo.setLockedAppPackages(emptySet())
        repo.setAppLockEnabled(true)
    }

    @Test
    fun credential_crypto_hashes_with_unique_salt_and_verifies_secrets() {
        val h1 = CredentialCrypto.hashSecret("2580")
        val h2 = CredentialCrypto.hashSecret("2580")
        assertNotEquals("Salts should be randomly generated per credential", h1.saltBase64, h2.saltBase64)
        assertNotEquals("Hashes should differ with different salts", h1.hashBase64, h2.hashBase64)
        assertFalse("Hash must never contain plaintext PIN", h1.hashBase64.contains("2580"))

        assertTrue(CredentialCrypto.verifySecret("2580", h1.hashBase64, h1.saltBase64))
        assertFalse(CredentialCrypto.verifySecret("1111", h1.hashBase64, h1.saltBase64))
        assertFalse(CredentialCrypto.verifySecret("", h1.hashBase64, h1.saltBase64))

        assertTrue(CredentialCrypto.isValidPin("2580"))
        assertFalse(CredentialCrypto.isValidPin("12"))
        assertFalse(CredentialCrypto.isValidPin("12ab"))

        assertTrue(CredentialCrypto.isValidPassword("schale-39"))
        assertFalse(CredentialCrypto.isValidPassword("abc"))

        assertTrue(CredentialCrypto.isValidPattern(listOf(0, 1, 2, 5)))
        assertFalse(CredentialCrypto.isValidPattern(listOf(0, 1, 2)))
        assertFalse(CredentialCrypto.isValidPattern(listOf(0, 0, 1, 2)))

        assertTrue(
            CredentialCrypto.verifyFingerprintConstantTime(
                "aa:bb:cc",
                "AA:BB:CC"
            )
        )
        assertFalse(
            CredentialCrypto.verifyFingerprintConstantTime(
                "AA:BB:CC",
                "AA:BB:CD"
            )
        )
    }

    @Test
    fun tls_client_cert_manager_generates_valid_x509_and_round_trips_pem() {
        val certA = TlsClientCertManager.generateInternalCertificate(
            commonName = "SENSEI_ALPHA",
            validityDays = 365,
            preferAndroidKeyStore = false
        )
        val certB = TlsClientCertManager.generateInternalCertificate(
            commonName = "SENSEI_BETA",
            validityDays = 365,
            preferAndroidKeyStore = false
        )

        assertEquals("SENSEI_ALPHA", certA.subjectCn)
        assertEquals(TlsCertOrigin.INTERNAL, certA.origin)
        assertTrue(certA.isEnrolled)
        assertTrue(certA.publicPem.startsWith("-----BEGIN CERTIFICATE-----"))
        assertFalse("Public PEM must never contain a private key", certA.publicPem.contains("PRIVATE KEY"))

        val pemBytes = certA.publicPem.toByteArray(Charsets.UTF_8)
        val parsed = TlsClientCertManager.parseExternalCertificate(pemBytes, "sensei_alpha.pem", null)
        assertTrue(parsed is TlsClientCertManager.CertParseResult.Success)
        val parsedInfo = (parsed as TlsClientCertManager.CertParseResult.Success).info
        assertEquals(TlsCertOrigin.EXTERNAL, parsedInfo.origin)
        assertEquals(certA.sha256Fingerprint, parsedInfo.sha256Fingerprint)

        val verifyMatch = TlsClientCertManager.verifyPresentedCertificateFile(
            rawBytes = pemBytes,
            enrolledFingerprint = certA.sha256Fingerprint,
            fileName = "sensei_alpha.pem"
        )
        assertTrue(verifyMatch is TlsClientCertManager.CertVerifyResult.Verified)

        val verifyMismatch = TlsClientCertManager.verifyPresentedCertificateFile(
            rawBytes = certB.publicPem.toByteArray(Charsets.UTF_8),
            enrolledFingerprint = certA.sha256Fingerprint,
            fileName = "sensei_beta.pem"
        )
        assertTrue(verifyMismatch is TlsClientCertManager.CertVerifyResult.Failure)

        val oversized = ByteArray(TlsClientCertManager.MAX_CERT_FILE_BYTES + 1) { 0x41 }
        val verifyOversized = TlsClientCertManager.parseExternalCertificate(oversized, "huge.pem")
        assertTrue(verifyOversized is TlsClientCertManager.CertParseResult.Failure)
    }

    @Test
    fun preferences_persist_hashed_auth_cert_app_lock_and_lockout_without_plaintext() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)

        val hashed = CredentialCrypto.hashSecret("7391")
        repo.saveHashedCredential(AuthMethod.PIN, hashed.hashBase64, hashed.saltBase64)
        val afterPin = repo.settingsFlow.first()
        assertEquals(AuthMethod.PIN, afterPin.authMethod)
        assertEquals(hashed.hashBase64, afterPin.authSecretHash)
        assertFalse("Stored hash must not equal plaintext PIN", afterPin.authSecretHash == "7391")

        repo.setLockedAppPackages(setOf("com.example.bank", "com.example.notes"))
        repo.setAppLockEnabled(false)
        val afterAppLock = repo.settingsFlow.first()
        assertFalse(afterAppLock.appLockEnabled)
        assertEquals(setOf("com.example.bank", "com.example.notes"), afterAppLock.lockedAppPackages)

        repo.setAppLockEnabled(true)
        repo.setLockedAppPackages(emptySet())

        repo.recordAuthFailure(3, 123456L)
        val afterFail = repo.settingsFlow.first()
        assertEquals(3, afterFail.authFailedAttempts)
        assertEquals(123456L, afterFail.authLockoutUntilMs)

        val cert = TlsClientCertManager.generateInternalCertificate("TEST_CN", preferAndroidKeyStore = false)
        repo.saveEnrolledTlsCert(cert)
        val afterCert = repo.settingsFlow.first()
        assertEquals(AuthMethod.TLS_CERT, afterCert.authMethod)
        assertEquals("TEST_CN", afterCert.enrolledTlsCert.subjectCn)
        assertEquals(cert.sha256Fingerprint, afterCert.enrolledTlsCert.sha256Fingerprint)
        assertEquals(0, afterCert.authFailedAttempts)

        repo.clearAuthCredential()
        val cleared = repo.settingsFlow.first()
        assertEquals(AuthMethod.NONE, cleared.authMethod)
        assertEquals("", cleared.authSecretHash)
        assertFalse(cleared.enrolledTlsCert.isEnrolled)
    }

    @Test
    fun settings_lists_all_8_login_methods_and_pin_lock_blocks_back_and_wrong_pin() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("security_auth_card").performScrollTo().assertIsDisplayed()
        AuthMethod.entries.forEach { method ->
            composeRule.onNodeWithTag("auth_method_${method.name.lowercase()}")
                .performScrollTo()
                .assertIsDisplayed()
        }

        // Enroll PIN 2580
        composeRule.onNodeWithTag("auth_method_pin").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("pin_setup_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("pin_setup_input").performTextInput("2580")
        composeRule.onNodeWithTag("pin_setup_confirm_input").performTextInput("2580")
        composeRule.onNodeWithTag("pin_setup_save_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("lock_now_button").fetchSemanticsNodes().isNotEmpty()
        }

        // Trigger Lock Screen
        composeRule.onNodeWithTag("lock_now_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("shittim_lock_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("shittim_lock_screen").assertIsDisplayed()

        // Press Back -> must stay locked
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shittim_lock_screen").assertIsDisplayed()

        // Wrong PIN -> shows error and stays locked
        "1111".forEach { d -> composeRule.onNodeWithTag("pin_key_$d").performClick() }
        composeRule.onNodeWithTag("pin_submit_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("lock_error_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("shittim_lock_screen").assertIsDisplayed()

        // Right PIN -> unlocks cleanly
        "2580".forEach { d -> composeRule.onNodeWithTag("pin_key_$d").performClick() }
        composeRule.onNodeWithTag("pin_submit_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("shittim_lock_screen").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("security_auth_card").assertIsDisplayed()
    }

    @Test
    fun app_lock_gates_locked_app_launch_and_supports_cancel_or_pin_unlock() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()

        // App Lock card displays missing-method warning before a credential is set
        composeRule.onNodeWithTag("app_lock_settings_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("app_lock_needs_method_banner").performScrollTo().assertIsDisplayed()

        // Enroll PIN 2580
        composeRule.onNodeWithTag("auth_method_pin").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("pin_setup_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("pin_setup_input").performTextInput("2580")
        composeRule.onNodeWithTag("pin_setup_confirm_input").performTextInput("2580")
        composeRule.onNodeWithTag("pin_setup_save_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("app_lock_needs_method_banner").fetchSemanticsNodes().isEmpty()
        }

        // Open Manage Locked Apps picker dialog and close it
        composeRule.onNodeWithTag("manage_locked_apps_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("app_lock_search_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("app_lock_picker_done_button").performClick()
        composeRule.waitForIdle()

        val vaultApp = InstalledApp(
            packageName = "com.example.secretvault",
            activityName = "com.example.secretvault.MainActivity",
            label = "Secret Vault",
            icon = null,
            isSystemApp = false,
            categoryHint = AppCategory.TOOLS
        )

        lateinit var vm: LauncherViewModel
        composeRule.activityRule.scenario.onActivity { activity ->
            vm = ViewModelProvider(activity)[LauncherViewModel::class.java]
            vm.navigateTo(LauncherScreen.APP_DRAWER)
            vm.toggleAppLocked(vaultApp)
            assertTrue(vm.uiState.value.isAppLockEnforced(vaultApp.packageName))
            vm.launchApp(vaultApp)
        }

        // App Lock gate overlay appears with Cancel button
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("app_lock_cancel_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("shittim_lock_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("app_lock_cancel_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("shittim_lock_screen").fetchSemanticsNodes().isEmpty()
        }
        assertNull(vm.uiState.value.pendingLockedAppLaunch)

        // Trigger launch again -> wrong PIN blocks, right PIN clears gate
        composeRule.activityRule.scenario.onActivity {
            vm.launchApp(vaultApp)
        }
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("pin_key_1").fetchSemanticsNodes().isNotEmpty()
        }
        "1111".forEach { d -> composeRule.onNodeWithTag("pin_key_$d").performClick() }
        composeRule.onNodeWithTag("pin_submit_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("lock_error_banner").fetchSemanticsNodes().isNotEmpty()
        }

        "2580".forEach { d -> composeRule.onNodeWithTag("pin_key_$d").performClick() }
        composeRule.onNodeWithTag("pin_submit_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("shittim_lock_screen").fetchSemanticsNodes().isEmpty()
        }
        assertNull(vm.uiState.value.pendingLockedAppLaunch)
    }

    @Test
    fun lock_screen_blocks_navigation_buttons_and_hardware_nav_keys() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()

        // Enroll PIN 2580 and trigger lock screen
        composeRule.onNodeWithTag("auth_method_pin").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("pin_setup_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("pin_setup_input").performTextInput("2580")
        composeRule.onNodeWithTag("pin_setup_confirm_input").performTextInput("2580")
        composeRule.onNodeWithTag("pin_setup_save_button").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("lock_now_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("lock_now_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("shittim_lock_screen").fetchSemanticsNodes().isNotEmpty()
        }

        // Underlying launcher navigation controls must not be reachable or clickable while locked
        composeRule.onNodeWithTag("overlay_back_button").assertDoesNotExist()
        composeRule.onNodeWithTag("menu_system_button").assertDoesNotExist()
        composeRule.onNodeWithTag("dock_all_apps_button").assertDoesNotExist()

        // Hardware navigation key events (Back, Home, Recents, Menu, Tab) are blocked
        composeRule.activityRule.scenario.onActivity { activity ->
            listOf(
                KeyEvent.KEYCODE_BACK,
                KeyEvent.KEYCODE_HOME,
                KeyEvent.KEYCODE_APP_SWITCH,
                KeyEvent.KEYCODE_MENU,
                KeyEvent.KEYCODE_TAB,
                KeyEvent.KEYCODE_ESCAPE
            ).forEach { code ->
                assertTrue(
                    "Expected navigation keyCode=$code to be intercepted on lock screen",
                    activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shittim_lock_screen").assertIsDisplayed()

        // Unlock with PIN -> navigation controls are accessible again
        "2580".forEach { d -> composeRule.onNodeWithTag("pin_key_$d").performClick() }
        composeRule.onNodeWithTag("pin_submit_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("shittim_lock_screen").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("overlay_back_button").assertIsDisplayed()
    }
}
