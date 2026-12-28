package com.kienpapai.aronaos.launcher.data

import com.kienpapai.aronaos.launcher.data.catalog.CatalogAbydosGehenna
import com.kienpapai.aronaos.launcher.data.catalog.CatalogOtherSchools
import com.kienpapai.aronaos.launcher.data.catalog.CatalogTrinityMillennium
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.RecruitBanner
import com.kienpapai.aronaos.launcher.model.StudentProfile

object StudentRoster {

    /** Strict unlock policy: only Arona starts unlocked; all others unlock via Gacha or Eleph. */
    val starterUnlockedIds: Set<String> = setOf("arona")
    val defaultStrikers: List<String> = List(4) { "" }
    val defaultSpecials: List<String> = List(2) { "" }

    val allStudents: List<StudentProfile> = buildList {
        addAll(CatalogAbydosGehenna.students)
        addAll(CatalogTrinityMillennium.students)
        addAll(CatalogOtherSchools.students)
    }

    val recruitableStudents: List<StudentProfile> =
        allStudents.filter { !it.isAlwaysUnlocked }

    fun findById(id: String): StudentProfile? =
        allStudents.firstOrNull { it.id == id }

    fun studentsForBanner(
        pool: List<StudentProfile>,
        banner: RecruitBanner
    ): List<StudentProfile> {
        val recruitable = pool.filter { !it.isAlwaysUnlocked }
        return when (banner) {
            RecruitBanner.ALL_ARCHIVE -> recruitable
            RecruitBanner.STANDARD -> recruitable.filter { it.availability == AvailabilityType.STANDARD }
            RecruitBanner.EVENT_LIMITED -> recruitable.filter { it.isEventOnly }
        }.ifEmpty { recruitable }
    }
}
