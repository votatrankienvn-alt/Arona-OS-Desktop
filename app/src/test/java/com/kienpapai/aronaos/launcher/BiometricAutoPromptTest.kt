package com.kienpapai.aronaos.launcher

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.kienpapai.aronaos.launcher.data.LauncherSettingsData
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.screens.ShittimLockScreen
import com.kienpapai.aronaos.launcher.ui.theme.AronaOsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class BiometricAutoPromptTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fingerprint_lock_screen_auto_prompts_once_and_allows_manual_retry() {
        val triggered = mutableListOf<AuthMethod>()
        val state = LauncherUiState(
            settings = LauncherSettingsData(authMethod = AuthMethod.FINGERPRINT),
            isSessionLocked = true
        )

        composeRule.setContent {
            AronaOsTheme {
                ShittimLockScreen(
                    state = state,
                    onSwipeUnlock = {},
                    onPatternUnlock = {},
                    onPinUnlock = {},
                    onPasswordUnlock = {},
                    onRequestBiometricUnlock = { triggered.add(it) },
                    onTlsDeviceUnlock = {},
                    onTlsFileUnlock = { _, _, _, _ -> },
                    onSuppressAutoLock = {},
                    onClearError = {}
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(listOf(AuthMethod.FINGERPRINT), triggered)

        // Manual retry still works after prompt dismissal
        composeRule.onNodeWithTag("lock_biometric_button").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(AuthMethod.FINGERPRINT, AuthMethod.FINGERPRINT), triggered)
    }

    @Test
    fun face_lock_screen_auto_prompts_once() {
        val triggered = mutableListOf<AuthMethod>()
        val state = LauncherUiState(
            settings = LauncherSettingsData(authMethod = AuthMethod.FACE),
            isSessionLocked = true
        )

        composeRule.setContent {
            AronaOsTheme {
                ShittimLockScreen(
                    state = state,
                    onSwipeUnlock = {},
                    onPatternUnlock = {},
                    onPinUnlock = {},
                    onPasswordUnlock = {},
                    onRequestBiometricUnlock = { triggered.add(it) },
                    onTlsDeviceUnlock = {},
                    onTlsFileUnlock = { _, _, _, _ -> },
                    onSuppressAutoLock = {},
                    onClearError = {}
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(listOf(AuthMethod.FACE), triggered)
    }

    @Test
    fun biometric_lock_screen_does_not_auto_prompt_during_lockout() {
        val triggered = mutableListOf<AuthMethod>()
        val state = LauncherUiState(
            settings = LauncherSettingsData(authMethod = AuthMethod.FINGERPRINT),
            isSessionLocked = true,
            lockoutRemainingSeconds = 30
        )

        composeRule.setContent {
            AronaOsTheme {
                ShittimLockScreen(
                    state = state,
                    onSwipeUnlock = {},
                    onPatternUnlock = {},
                    onPinUnlock = {},
                    onPasswordUnlock = {},
                    onRequestBiometricUnlock = { triggered.add(it) },
                    onTlsDeviceUnlock = {},
                    onTlsFileUnlock = { _, _, _, _ -> },
                    onSuppressAutoLock = {},
                    onClearError = {}
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(emptyList<AuthMethod>(), triggered)
    }
}
