package com.kienpapai.aronaos.launcher

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.kienpapai.aronaos.launcher.data.LauncherPreferencesRepository
import com.kienpapai.aronaos.launcher.data.StudentRoster
import com.kienpapai.aronaos.launcher.data.db.StudentDatabase
import com.kienpapai.aronaos.launcher.data.db.StudentRepository
import com.kienpapai.aronaos.launcher.model.Academy
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.RecruitBanner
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
class StudentDatabaseElephRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun catalog_has_no_duplicate_ids_covers_all_academies_and_event_variants() {
        val all = StudentRoster.allStudents
        assertTrue("Catalog should hold 150+ Blue Archive students", all.size >= 150)

        val duplicates = all.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue("Duplicate student IDs found: $duplicates", duplicates.isEmpty())

        val academies = all.map { it.academy }.toSet()
        assertEquals(Academy.entries.toSet(), academies)

        val availabilities = all.map { it.availability }.toSet()
        assertTrue(AvailabilityType.STANDARD in availabilities)
        assertTrue(AvailabilityType.LIMITED in availabilities)
        assertTrue(AvailabilityType.FEST in availabilities)
        assertTrue(AvailabilityType.WELFARE in availabilities)
        assertTrue(AvailabilityType.COLLAB in availabilities)

        // Strict unlock rule: only Arona starts unlocked
        assertEquals(setOf("arona"), StudentRoster.starterUnlockedIds)
        assertEquals(listOf("arona"), all.filter { it.isAlwaysUnlocked }.map { it.id })
        assertTrue(StudentRoster.defaultStrikers.all { it.isEmpty() })
        assertTrue(StudentRoster.defaultSpecials.all { it.isEmpty() })
    }

    @Test
    fun room_database_seeds_entire_catalog_and_banner_filters_work() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = Room.inMemoryDatabaseBuilder(app, StudentDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = StudentRepository(db.studentDao())
            repo.ensureSeeded()
            val stored = repo.allStudents.first()
            assertEquals(StudentRoster.allStudents.size, stored.size)

            val standardPool = StudentRoster.studentsForBanner(stored, RecruitBanner.STANDARD)
            val eventPool = StudentRoster.studentsForBanner(stored, RecruitBanner.EVENT_LIMITED)
            val archivePool = StudentRoster.studentsForBanner(stored, RecruitBanner.ALL_ARCHIVE)

            assertTrue(standardPool.isNotEmpty())
            assertTrue(eventPool.isNotEmpty())
            assertTrue(standardPool.all { it.availability == AvailabilityType.STANDARD })
            assertTrue(eventPool.all { it.isEventOnly })
            assertEquals(standardPool.size + eventPool.size, archivePool.size)
        } finally {
            db.close()
        }
    }

    @Test
    fun eleph_unlock_and_eligma_exchange_enforce_strict_cost_rules() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = LauncherPreferencesRepository(app)
        val target = StudentRoster.findById("shiroko")!! // 3-star -> 120 Eleph cost

        // Seed 50 Eleph and 100 Eligma -> still cannot unlock 120-cost student
        repo.updateGachaState(
            pyroxenes = 3600,
            eligma = 100,
            recruitmentPoints = 0,
            unlockedIds = setOf("arona"),
            elephDeltas = mapOf(target.id to 50)
        )
        assertFalse(repo.unlockStudentWithEleph(target.id, target.elephUnlockCost))
        assertFalse(target.id in repo.settingsFlow.first().unlockedStudentIds)

        // Exchange too much Eligma fails
        assertFalse(repo.exchangeEligmaForEleph(target.id, 150, 150))

        // Exchange 70 Eligma -> total 120 Eleph -> unlock succeeds & consumes Eleph
        assertTrue(repo.exchangeEligmaForEleph(target.id, 70, 70))
        assertEquals(120, repo.settingsFlow.first().studentEleph[target.id])
        assertTrue(repo.unlockStudentWithEleph(target.id, target.elephUnlockCost))

        val afterUnlock = repo.settingsFlow.first()
        assertTrue(target.id in afterUnlock.unlockedStudentIds)
        assertEquals(0, afterUnlock.studentEleph[target.id])
        assertEquals(30, afterUnlock.eligma)
    }

    @Test
    fun recruit_screen_opens_database_tab_and_filters_event_students() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_recruit_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("banner_chip_event_limited").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("recruit_tab_database").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("student_db_search").assertIsDisplayed()
        composeRule.onNodeWithTag("db_type_collab").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("student_db_search").performTextInput("Miku")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("db_card_hatsune_miku").assertIsDisplayed()
    }
}
