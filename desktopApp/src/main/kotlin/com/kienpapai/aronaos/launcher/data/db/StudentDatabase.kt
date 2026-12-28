package com.kienpapai.aronaos.launcher.data.db

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class StudentDatabase private constructor() {

    private val store = MutableStateFlow<Map<String, StudentEntity>>(emptyMap())

    fun studentDao(): StudentDao = object : StudentDao {
        override fun observeAllStudents(): Flow<List<StudentEntity>> =
            store.map { map ->
                map.values.sortedWith(
                    compareByDescending<StudentEntity> { it.isAlwaysUnlocked }
                        .thenByDescending { it.baseStars }
                        .thenBy { it.academy }
                        .thenBy { it.name }
                )
            }

        override suspend fun getCount(): Int = store.value.size

        override suspend fun getById(id: String): StudentEntity? = store.value[id]

        override suspend fun insertAll(students: List<StudentEntity>) {
            val updated = store.value.toMutableMap()
            for (s in students) {
                updated[s.id] = s
            }
            store.value = updated
        }
    }

    companion object {
        @Volatile
        private var instance: StudentDatabase? = null

        fun getInstance(context: Context): StudentDatabase {
            return instance ?: synchronized(this) {
                instance ?: StudentDatabase().also { instance = it }
            }
        }
    }
}
