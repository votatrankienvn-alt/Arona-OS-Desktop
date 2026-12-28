package com.kienpapai.aronaos.launcher

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.ai.type.TextPart
import com.kienpapai.aronaos.launcher.data.LauncherPreferencesRepository
import com.kienpapai.aronaos.launcher.data.MomoNotificationHelper
import com.kienpapai.aronaos.launcher.data.MomoTalkAiRepository
import com.kienpapai.aronaos.launcher.data.StudentRoster
import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class AronaLauncherRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun lobby_gacha_formation_and_momotalk_flows_work() {
        composeRule.waitForIdle()

        // Verify primary Shittim Chest Mobile HUD elements (all visible without scrolling)
        composeRule.onNodeWithTag("sensei_profile_button").assertIsDisplayed()
        composeRule.onNodeWithTag("telemetry_battery").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_theme_button").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_clean_mode_button").assertIsDisplayed()
        composeRule.onNodeWithTag("arona_mascot_stage").assertIsDisplayed()
        composeRule.onNodeWithTag("arona_dialogue_bubble").assertIsDisplayed()
        composeRule.onNodeWithTag("clock_duty_card").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_apps_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_squad_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_momotalk_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_recruit_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_system_button").assertIsDisplayed()
        composeRule.onNodeWithTag("dock_all_apps_button").assertIsDisplayed()

        // Open Student Recruit Gacha and do a 10x pull
        composeRule.onNodeWithTag("menu_recruit_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gacha_pull_10_button").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sign_envelope_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gacha_results_grid").assertIsDisplayed()

        // Return to Lobby and open Student Formation
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_squad_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("formation_slot_striker_0").assertIsDisplayed()
        composeRule.onNodeWithTag("auto_form_squad_button").performClick()
        composeRule.waitForIdle()

        // Return to Lobby and open MomoTalk (Student Chats + Duty Log)
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_momotalk_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("momotalk_chat_messages").assertIsDisplayed()
        composeRule.onNodeWithTag("momotalk_message_input").assertIsDisplayed()
        composeRule.onNodeWithTag("momotalk_tab_duties").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("momotalk_memo_list").assertIsDisplayed()
    }

    @Test
    fun tap_os_info_39_times_unlocks_miku_mode_and_switches_lobby() {
        composeRule.waitForIdle()

        // Open OS Settings
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()

        // Miku Mode toggle should remain hidden before 39 taps
        composeRule.onNodeWithTag("switch_miku_mode").assertDoesNotExist()

        // Scroll to OS Info and tap it 39 times
        composeRule.onNodeWithTag("os_info_card").performScrollTo().assertIsDisplayed()
        repeat(39) {
            composeRule.onNodeWithTag("os_info_card").performClick()
        }
        composeRule.waitForIdle()

        // Switch should now be unlocked and visible
        composeRule.onNodeWithTag("switch_miku_mode").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Return to Lobby and verify Miku Mode UI + Arona & Miku stage art
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arona_stage_badge", useUnmergedTree = true)
            .assertTextContains("ARONA × MIKU", substring = true)
        composeRule.onNodeWithContentDescription(
            "Arona and Hatsune Miku standing together on Shittim Chest stage",
            useUnmergedTree = true
        ).assertIsDisplayed()
    }

    @Test
    fun midnight_mode_replaces_arona_with_plana() {
        composeRule.waitForIdle()

        // Daylight starts with Arona
        composeRule.onNodeWithTag("arona_stage_badge", useUnmergedTree = true)
            .assertTextContains("ARONA //", substring = true)
        composeRule.onNodeWithContentDescription(
            "Arona OS holographic mascot illustration",
            useUnmergedTree = true
        ).assertIsDisplayed()

        // Toggle Midnight Mode on
        composeRule.onNodeWithTag("toggle_theme_button").performClick()
        composeRule.waitForIdle()

        // Plana replaces Arona on stage and in dialogue
        composeRule.onNodeWithTag("arona_stage_badge", useUnmergedTree = true)
            .assertTextContains("PLANA //", substring = true)
        composeRule.onNodeWithTag("arona_dialogue_speaker", useUnmergedTree = true)
            .assertTextContains("PLANA OS", substring = true)
        composeRule.onNodeWithContentDescription(
            "Plana OS midnight mascot illustration",
            useUnmergedTree = true
        ).assertIsDisplayed()

        // Tapping Plana yields Plana dialogue
        composeRule.onNodeWithTag("arona_mascot_stage").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arona_dialogue_speaker", useUnmergedTree = true)
            .assertTextContains("PLANA OS", substring = true)

        // Switching back to Daylight restores Arona
        composeRule.onNodeWithTag("toggle_theme_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arona_stage_badge", useUnmergedTree = true)
            .assertTextContains("ARONA //", substring = true)
        composeRule.onNodeWithContentDescription(
            "Arona OS holographic mascot illustration",
            useUnmergedTree = true
        ).assertIsDisplayed()
    }

    @Test
    fun language_section_switches_between_english_and_vietnamese() {
        composeRule.waitForIdle()

        // Open OS Settings and switch to Vietnamese
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("language_vietnamese").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Return to Lobby and verify Vietnamese UI labels
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_apps_button")
            .assert(hasAnyDescendant(hasText("ỨNG DỤNG", substring = true)))
        composeRule.onNodeWithTag("menu_recruit_button")
            .assert(hasAnyDescendant(hasText("TUYỂN MỘ", substring = true)))

        // Switch back to English
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("language_english").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_apps_button")
            .assert(hasAnyDescendant(hasText("APPS", substring = true)))
    }

    @Test
    fun student_reply_notifications_post_cancel_and_controls_work() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowManager = Shadows.shadowOf(notifManager)
        val student = StudentRoster.findById("yuuka")!!

        // Verify posting a student reply notification builds the right title, text, and deep link
        val posted = MomoNotificationHelper.postStudentReplyNotification(
            context = app,
            student = student,
            replyText = "Sensei, don't forget to review the budget report!",
            language = AppLanguage.ENGLISH
        )
        assertTrue(posted)

        val notif = shadowManager.getNotification(MomoNotificationHelper.notificationIdFor(student.id))
        assertNotNull(notif)
        assertEquals("MomoTalk • ${student.name}", notif.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(
            "Sensei, don't forget to review the budget report!",
            notif.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        )
        val savedIntent = Shadows.shadowOf(notif.contentIntent).savedIntent
        assertEquals(
            student.id,
            savedIntent.getStringExtra(MomoNotificationHelper.EXTRA_OPEN_MOMOTALK_STUDENT_ID)
        )

        // Verify cancelling clears the notification
        MomoNotificationHelper.cancelStudentNotification(app, student.id)
        assertTrue(shadowManager.allNotifications.isEmpty())

        // Verify Settings notification switch and MomoTalk header bell button are rendered and clickable
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_student_notifications").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("overlay_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_momotalk_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("momotalk_notifications_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        // Re-enable to leave default state clean
        composeRule.onNodeWithTag("momotalk_notifications_button").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun momotalk_history_sanitizer_and_atomic_append_work() {
        val rawHistory = listOf(
            MomoChatMessage("intro_yuuka", "yuuka", false, "Opening line", "SCHALE"),
            MomoChatMessage("1", "yuuka", true, "Hello", "10:00"),
            MomoChatMessage("2", "yuuka", true, "Are you free?", "10:01"),
            MomoChatMessage("3", "yuuka", false, "Yes Sensei!", "10:02"),
            MomoChatMessage("4", "yuuka", true, "Unanswered failed send", "10:03")
        )
        val sanitized = MomoTalkAiRepository.buildSanitizedHistory(rawHistory)
        assertEquals(2, sanitized.size)
        assertEquals("user", sanitized[0].role)
        assertEquals("Hello\nAre you free?", (sanitized[0].parts.first() as TextPart).text)
        assertEquals("model", sanitized[1].role)
        assertEquals("Yes Sensei!", (sanitized[1].parts.first() as TextPart).text)

        val onlyIntro = listOf(MomoChatMessage("intro_arona", "arona", false, "Hi!", "SCHALE"))
        assertTrue(MomoTalkAiRepository.buildSanitizedHistory(onlyIntro).isEmpty())

        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val repo = LauncherPreferencesRepository(app)
        runBlocking {
            val aronaMsg = MomoChatMessage("u_arona_test", "arona", true, "Test Arona", "11:00")
            val yuukaReply = MomoChatMessage("r_yuuka_test", "yuuka", false, "Reply Yuuka", "11:01")
            repo.appendMomoMessage("arona", aronaMsg)
            repo.appendMomoMessage("yuuka", yuukaReply)
            val saved = repo.settingsFlow.first().momoChats
            assertTrue(saved["arona"].orEmpty().any { it.id == "u_arona_test" })
            assertTrue(saved["yuuka"].orEmpty().any { it.id == "r_yuuka_test" })
        }
    }

    @Test
    fun back_button_on_home_screen_does_not_exit_or_leave_lobby() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("arona_mascot_stage").assertIsDisplayed()

        // Pressing Back on the home screen must be consumed with no exit/finish transition
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        assertFalse(composeRule.activity.isFinishing)
        composeRule.onNodeWithTag("arona_mascot_stage").assertIsDisplayed()

        // Pressing Back inside a secondary screen still returns cleanly to the Lobby
        composeRule.onNodeWithTag("menu_system_button").performClick()
        composeRule.waitForIdle()
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        assertFalse(composeRule.activity.isFinishing)
        composeRule.onNodeWithTag("arona_mascot_stage").assertIsDisplayed()
    }
}
