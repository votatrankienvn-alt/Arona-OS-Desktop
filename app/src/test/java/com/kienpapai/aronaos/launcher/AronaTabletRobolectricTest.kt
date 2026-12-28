package com.kienpapai.aronaos.launcher

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w922dp-h576dp-land-xhdpi")
class AronaTabletRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun tab_s10_fe_landscape_renders_three_zone_deck_gacha_and_two_pane_momotalk() {
        composeRule.waitForIdle()

        // Verify all 3 Shittim Chest Tablet Deck zones
        composeRule.onNodeWithTag("telemetry_storage").assertIsDisplayed()
        composeRule.onNodeWithTag("clock_duty_card").assertIsDisplayed()
        composeRule.onNodeWithTag("tablet_quick_squad_card").assertIsDisplayed()
        composeRule.onNodeWithTag("tablet_momotalk_feed_card").assertIsDisplayed()
        composeRule.onNodeWithTag("arona_mascot_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_apps_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_all_apps_button").assertIsDisplayed()

        // Open MomoTalk and verify two-pane contact list + chat thread + Duty Log inline composer
        composeRule.onNodeWithTag("tablet_momotalk_feed_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tablet_navigation_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("momotalk_contact_list").assertIsDisplayed()
        composeRule.onNodeWithTag("momotalk_chat_messages").assertIsDisplayed()

        composeRule.onNodeWithTag("momotalk_tab_duties").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("inline_memo_title_input").assertIsDisplayed()
        composeRule.onNodeWithTag("inline_memo_title_input").performTextInput("Test Tab S10 FE")
        composeRule.onNodeWithTag("inline_save_memo_button").performClick()
        composeRule.waitForIdle()

        // Switch via Navigation Rail directly to Student Recruit Gacha and back to Lobby
        composeRule.onNodeWithTag("rail_item_recruit_spotlight").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gacha_pull_1_button").assertIsDisplayed()

        composeRule.onNodeWithTag("rail_item_lobby").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arona_mascot_stage").assertIsDisplayed()
    }

    @Test
    fun tablet_can_switch_between_tablet_and_mobile_editions() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tablet_quick_squad_card").assertIsDisplayed()

        // Open OS Settings and switch explicitly to Mobile Edition
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("layout_mode_mobile").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Back to Lobby -> Tablet Quick Squad should be hidden (Mobile Deck active)
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tablet_quick_squad_card").assertDoesNotExist()
        composeRule.onNodeWithTag("menu_apps_button").assertIsDisplayed()

        // Switch back to Auto/Tablet Deck
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("layout_mode_auto").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tablet_quick_squad_card").assertIsDisplayed()
    }
}
