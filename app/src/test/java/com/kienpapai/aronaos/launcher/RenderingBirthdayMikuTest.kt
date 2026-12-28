package com.kienpapai.aronaos.launcher

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.kienpapai.aronaos.launcher.data.LauncherPreferencesRepository
import com.kienpapai.aronaos.launcher.data.LauncherSettingsData
import com.kienpapai.aronaos.launcher.model.RenderingMode
import com.kienpapai.aronaos.launcher.model.SpecialDates
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class RenderingBirthdayMikuTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun special_dates_helpers_validate_miku_anniversary_and_birthdays() {
        assertTrue(SpecialDates.isMikuAnniversary(8, 31))
        assertFalse(SpecialDates.isMikuAnniversary(8, 30))
        assertFalse(SpecialDates.isMikuAnniversary(9, 1))

        assertTrue(SpecialDates.isMikuDay(3, 9))
        assertFalse(SpecialDates.isMikuDay(3, 8))
        assertFalse(SpecialDates.isMikuDay(9, 3))
        assertTrue(SpecialDates.isMikuSpecialDate(3, 9))
        assertTrue(SpecialDates.isMikuSpecialDate(8, 31))
        assertFalse(SpecialDates.isMikuSpecialDate(12, 19))

        assertEquals(29, SpecialDates.maxDaysInMonth(2))
        assertEquals(30, SpecialDates.maxDaysInMonth(4))
        assertEquals(30, SpecialDates.maxDaysInMonth(6))
        assertEquals(30, SpecialDates.maxDaysInMonth(9))
        assertEquals(30, SpecialDates.maxDaysInMonth(11))
        assertEquals(31, SpecialDates.maxDaysInMonth(8))

        assertTrue(SpecialDates.isBirthday(8, 31, 8, 31))
        assertFalse(SpecialDates.isBirthday(8, 31, 8, 30))
        assertFalse(SpecialDates.isBirthday(0, 0, 8, 31))

        assertEquals("Aug 31", SpecialDates.formatBirthday(8, 31, isVietnamese = false))
        assertEquals("31/08", SpecialDates.formatBirthday(8, 31, isVietnamese = true))
        assertEquals("", SpecialDates.formatBirthday(0, 12, isVietnamese = false))
    }

    @Test
    fun ui_state_computes_miku_stage_and_annual_claim_flags() {
        val mikuDayState = LauncherUiState(
            settings = LauncherSettingsData(
                mikuModeEnabled = false,
                senseiBirthdayMonth = 8,
                senseiBirthdayDay = 31,
                lastBirthdayClaimYear = 2025,
                lastMikuAnnivClaimYear = 2025
            ),
            todayYear = 2026,
            todayMonth1Based = 8,
            todayDay = 31
        )
        assertTrue(mikuDayState.isMikuAnniversaryToday)
        assertTrue(mikuDayState.isMikuStageActive)
        assertTrue(mikuDayState.isSenseiBirthdayToday)
        assertTrue(mikuDayState.canClaimBirthdayGift)
        assertTrue(mikuDayState.canClaimMikuAnnivGift)

        val claimedState = mikuDayState.copy(
            settings = mikuDayState.settings.copy(
                lastBirthdayClaimYear = 2026,
                lastMikuAnnivClaimYear = 2026
            )
        )
        assertFalse(claimedState.canClaimBirthdayGift)
        assertFalse(claimedState.canClaimMikuAnnivGift)

        val regularDayState = mikuDayState.copy(todayMonth1Based = 12, todayDay = 19)
        assertFalse(regularDayState.isMikuAnniversaryToday)
        assertFalse(regularDayState.isMikuStageActive)
        assertFalse(regularDayState.isSenseiBirthdayToday)
        assertFalse(regularDayState.canClaimBirthdayGift)
        assertFalse(regularDayState.canClaimMikuAnnivGift)
    }

    @Test
    fun preferences_persist_rendering_birthday_and_gate_annual_gifts() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)

        repo.setRenderingMode(RenderingMode.PERFORMANCE)
        assertEquals(RenderingMode.PERFORMANCE, repo.settingsFlow.first().renderingMode)

        repo.setRenderingMode(RenderingMode.BALANCED)
        assertEquals(RenderingMode.BALANCED, repo.settingsFlow.first().renderingMode)

        repo.setSenseiBirthday(8, 31)
        val afterBday = repo.settingsFlow.first()
        assertEquals(8, afterBday.senseiBirthdayMonth)
        assertEquals(31, afterBday.senseiBirthdayDay)

        val basePyroxenes = afterBday.pyroxenes
        val baseSync = afterBday.aronaSyncXp

        assertTrue(repo.claimBirthdayGift(year = 2026, pyroxeneBonus = 1200, syncXpBonus = 100))
        assertFalse(repo.claimBirthdayGift(year = 2026, pyroxeneBonus = 1200, syncXpBonus = 100))

        assertTrue(repo.claimMikuAnniversaryGift(year = 2026, pyroxeneBonus = 390, syncXpBonus = 39))
        assertFalse(repo.claimMikuAnniversaryGift(year = 2026, pyroxeneBonus = 390, syncXpBonus = 39))

        val afterClaims = repo.settingsFlow.first()
        assertEquals(2026, afterClaims.lastBirthdayClaimYear)
        assertEquals(2026, afterClaims.lastMikuAnnivClaimYear)
        assertEquals(basePyroxenes + 1590, afterClaims.pyroxenes)
        assertEquals(baseSync + 139, afterClaims.aronaSyncXp)

        // Independent March 9 Miku Day claim still succeeds in the same year
        assertTrue(repo.claimMikuDayGift(year = 2026, pyroxeneBonus = 390, syncXpBonus = 39))
        assertFalse(repo.claimMikuDayGift(year = 2026, pyroxeneBonus = 390, syncXpBonus = 39))
        assertEquals(2026, repo.settingsFlow.first().lastMikuDayClaimYear)
        assertEquals(basePyroxenes + 1980, repo.settingsFlow.first().pyroxenes)

        // Next year birthday on March 9 awards 39,000 Pyroxenes once
        assertTrue(repo.claimBirthdayGift(year = 2027, pyroxeneBonus = SpecialDates.MIKU_BIRTHDAY_PYROXENES, syncXpBonus = 100))
        assertFalse(repo.claimBirthdayGift(year = 2027, pyroxeneBonus = SpecialDates.MIKU_BIRTHDAY_PYROXENES, syncXpBonus = 100))
        assertEquals(basePyroxenes + 1980 + 39000, repo.settingsFlow.first().pyroxenes)
    }

    @Test
    fun ui_state_forces_solo_miku_and_39000_reward_on_march_9_regardless_of_mode() {
        val mikuDayPlanaState = LauncherUiState(
            settings = LauncherSettingsData(
                planaDarkMode = true,
                mikuModeUnlocked = false,
                mikuModeEnabled = false,
                senseiBirthdayMonth = 3,
                senseiBirthdayDay = 9,
                lastBirthdayClaimYear = 2025,
                lastMikuDayClaimYear = 2025
            ),
            todayYear = 2026,
            todayMonth1Based = 3,
            todayDay = 9
        )
        assertTrue(mikuDayPlanaState.isMikuDayToday)
        assertTrue(mikuDayPlanaState.isMikuSpecialDateToday)
        assertTrue(mikuDayPlanaState.isMikuStageActive)
        assertTrue(mikuDayPlanaState.isMikuSoloStageActive)
        assertTrue(mikuDayPlanaState.canClaimMikuDayGift)
        assertTrue(mikuDayPlanaState.canClaimMikuEventGift)
        assertTrue(mikuDayPlanaState.isMikuBirthdayGiftToday)
        assertEquals(39000, mikuDayPlanaState.birthdayPyroxeneReward)

        val nonBirthdayMarch9 = mikuDayPlanaState.copy(
            settings = mikuDayPlanaState.settings.copy(senseiBirthdayMonth = 5, senseiBirthdayDay = 12)
        )
        assertTrue(nonBirthdayMarch9.isMikuSoloStageActive)
        assertFalse(nonBirthdayMarch9.isMikuBirthdayGiftToday)
        assertEquals(1200, nonBirthdayMarch9.birthdayPyroxeneReward)
    }

    @Test
    fun os_settings_supports_rendering_mode_and_miku_shared_birthday_selection() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("rendering_mode_performance")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("birthday_edit_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("birthday_month_8").performScrollTo().performClick()
        composeRule.onNodeWithTag("birthday_day_31").performScrollTo().performClick()
        composeRule.onNodeWithTag("birthday_save_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("birthday_miku_note")
            .performScrollTo()
            .assertIsDisplayed()

        // Switch birthday to March 9 and verify 39,000 Pyroxene Miku Day note appears
        composeRule.onNodeWithTag("birthday_edit_button")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("birthday_month_3").performScrollTo().performClick()
        composeRule.onNodeWithTag("birthday_day_9").performScrollTo().performClick()
        composeRule.onNodeWithTag("birthday_save_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("birthday_miku_day_note")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
