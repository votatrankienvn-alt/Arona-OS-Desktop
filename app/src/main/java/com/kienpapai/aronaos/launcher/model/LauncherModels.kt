package com.kienpapai.aronaos.launcher.model

import androidx.compose.ui.graphics.ImageBitmap

enum class AppCategory(val displayName: String) {
    ALL("ALL"),
    PINNED("SQUAD"),
    COMMUNICATION("COMMS"),
    MEDIA("MEDIA"),
    TOOLS("TOOLS")
}

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean,
    val categoryHint: AppCategory
)

data class SystemTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val usedStorageGb: Float = 0f,
    val totalStorageGb: Float = 64f,
    val ramUsagePercent: Int = 38,
    val networkLabel: String = "WIFI",
    val timeText: String = "00:00",
    val secondsText: String = "00",
    val dateText: String = "FRI // DEC 18",
    val isDefaultLauncher: Boolean = false
)

data class SenseiMemo(
    val id: String,
    val title: String,
    val note: String,
    val tag: String,
    val isDone: Boolean = false
)

data class AronaLine(
    val message: String,
    val tag: String,
    val isSpecial: Boolean = false
)

enum class LauncherScreen {
    LOBBY,
    APP_DRAWER,
    SQUAD_PINNED,
    MOMOTALK,
    RECRUIT_SPOTLIGHT,
    OS_SETTINGS
}

data class DockSlotTarget(
    val slotIndex: Int,
    val defaultLabel: String,
    val resolvedApp: InstalledApp?
)

data class AppPickerRequest(
    val mode: PickerMode,
    val slotIndex: Int = -1
) {
    enum class PickerMode {
        DOCK_SLOT,
        ADD_SQUAD_PIN
    }
}

enum class DisplayLayoutMode(val label: String) {
    AUTO("AUTO"),
    MOBILE("MOBILE"),
    TABLET("TABLET")
}

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    VIETNAMESE("vi", "Tiếng Việt")
}

enum class RenderingMode(val label: String) {
    QUALITY("QUALITY"),
    BALANCED("BALANCED"),
    PERFORMANCE("ECO")
}

object SpecialDates {
    const val MIKU_ANNIV_MONTH = 8
    const val MIKU_ANNIV_DAY = 31
    const val MIKU_DAY_MONTH = 3
    const val MIKU_DAY_DAY = 9
    const val NORMAL_BIRTHDAY_PYROXENES = 1200
    const val MIKU_BIRTHDAY_PYROXENES = 39000

    fun maxDaysInMonth(month: Int): Int = when (month) {
        2 -> 29
        4, 6, 9, 11 -> 30
        else -> 31
    }

    fun isMikuAnniversary(month1Based: Int, day: Int): Boolean =
        month1Based == MIKU_ANNIV_MONTH && day == MIKU_ANNIV_DAY

    fun isMikuDay(month1Based: Int, day: Int): Boolean =
        month1Based == MIKU_DAY_MONTH && day == MIKU_DAY_DAY

    fun isMikuSpecialDate(month1Based: Int, day: Int): Boolean =
        isMikuAnniversary(month1Based, day) || isMikuDay(month1Based, day)

    fun isBirthday(
        savedMonth: Int,
        savedDay: Int,
        todayMonth1Based: Int,
        todayDay: Int
    ): Boolean = savedMonth in 1..12 && savedDay in 1..31 &&
        savedMonth == todayMonth1Based && savedDay == todayDay

    fun formatBirthday(month: Int, day: Int, isVietnamese: Boolean): String {
        if (month !in 1..12 || day !in 1..31) return ""
        return if (isVietnamese) {
            "%02d/%02d".format(day, month)
        } else {
            val names = listOf(
                "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
            )
            "${names[month - 1]} $day"
        }
    }
}

