package com.kienpapai.aronaos.launcher.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.kienpapai.aronaos.launcher.MainActivity
import com.kienpapai.aronaos.launcher.R
import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.AppStrings
import com.kienpapai.aronaos.launcher.model.StudentProfile

private const val TAG = "MomoNotification"

object MomoNotificationHelper {
    const val CHANNEL_ID = "momotalk_student_replies"
    const val EXTRA_OPEN_MOMOTALK_STUDENT_ID = "extra_open_momotalk_student_id"

    fun notificationIdFor(studentId: String): Int =
        1000 + (studentId.hashCode() and 0x00ffffff)

    fun hasNotificationPermission(context: Context): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && runCatching {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }.getOrDefault(false)
    }

    fun ensureChannel(context: Context, language: AppLanguage = AppLanguage.ENGLISH) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        runCatching {
            val strings = AppStrings.forLanguage(language)
            val channel = NotificationChannel(
                CHANNEL_ID,
                strings.notificationChannelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = strings.notificationChannelDesc
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }.onFailure { err ->
            Log.w(TAG, "Failed to create notification channel", err)
        }
    }

    @SuppressLint("MissingPermission")
    fun postStudentReplyNotification(
        context: Context,
        student: StudentProfile,
        replyText: String,
        language: AppLanguage
    ): Boolean = runCatching {
        if (!hasNotificationPermission(context)) return@runCatching false
        ensureChannel(context, language)

        val strings = AppStrings.forLanguage(language)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_MOMOTALK_STUDENT_ID, student.id)
        }
        val notifId = notificationIdFor(student.id)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cleanText = replyText.trim()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_momotalk_notify)
            .setContentTitle(strings.notificationReplyTitle(student.name))
            .setContentText(cleanText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanText))
            .setColor(student.accentHex.toInt())
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
        true
    }.onFailure { err ->
        Log.w(TAG, "Failed to post student reply notification for ${student.id}", err)
    }.getOrDefault(false)

    fun cancelStudentNotification(context: Context, studentId: String) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(notificationIdFor(studentId))
        }.onFailure { err ->
            Log.w(TAG, "Failed to cancel notification for $studentId", err)
        }
    }
}
