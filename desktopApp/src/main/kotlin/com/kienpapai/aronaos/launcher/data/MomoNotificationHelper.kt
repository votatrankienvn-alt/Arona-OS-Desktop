package com.kienpapai.aronaos.launcher.data

import android.content.Context
import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.StudentProfile

object MomoNotificationHelper {
    const val CHANNEL_ID = "momotalk_student_replies"
    const val EXTRA_OPEN_MOMOTALK_STUDENT_ID = "extra_open_momotalk_student_id"

    fun notificationIdFor(studentId: String): Int = studentId.hashCode()
    fun hasNotificationPermission(context: Context): Boolean = true
    fun ensureChannel(context: Context, language: AppLanguage = AppLanguage.ENGLISH) {}
    fun postStudentReplyNotification(
        context: Context,
        student: StudentProfile,
        replyText: String,
        language: AppLanguage = AppLanguage.ENGLISH
    ) {
        println("[MomoTalk // ${student.name}] $replyText")
    }
    fun cancelStudentNotification(context: Context, studentId: String) {}
}
