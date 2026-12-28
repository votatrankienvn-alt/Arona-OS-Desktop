package com.kienpapai.aronaos.launcher.data.db

import com.kienpapai.aronaos.launcher.data.StudentRoster
import com.kienpapai.aronaos.launcher.model.StudentProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudentRepository(private val studentDao: StudentDao) {

    val allStudents: Flow<List<StudentProfile>> =
        studentDao.observeAllStudents().map { entities ->
            entities.map { it.toProfile() }
        }

    /**
     * Seeds or refreshes the local Room database with the complete bundled Blue Archive
     * student catalog (including event-only, limited, fest, welfare, and collab variants).
     */
    suspend fun ensureSeeded() {
        val catalog = StudentRoster.allStudents
        if (studentDao.getCount() != catalog.size) {
            studentDao.insertAll(catalog.map { StudentEntity.fromProfile(it) })
        }
    }

    suspend fun getById(id: String): StudentProfile? =
        studentDao.getById(id)?.toProfile()
}
