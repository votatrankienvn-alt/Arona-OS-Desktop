package com.kienpapai.aronaos.launcher.ui

import android.app.Application
import android.util.Base64
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kienpapai.aronaos.launcher.data.CaSignInVerifier
import com.kienpapai.aronaos.launcher.data.ChatBackupManager
import com.kienpapai.aronaos.launcher.data.CredentialCrypto
import com.kienpapai.aronaos.launcher.data.CrlCheckManager
import com.kienpapai.aronaos.launcher.data.CrlCheckStatus
import com.kienpapai.aronaos.launcher.data.LauncherPreferencesRepository
import com.kienpapai.aronaos.launcher.data.LauncherSettingsData
import com.kienpapai.aronaos.launcher.data.MomoNotificationHelper
import com.kienpapai.aronaos.launcher.data.MomoTalkAiRepository
import com.kienpapai.aronaos.launcher.data.StudentRoster
import com.kienpapai.aronaos.launcher.data.SystemLauncherRepository
import com.kienpapai.aronaos.launcher.data.TlsCertificateRepository
import com.kienpapai.aronaos.launcher.data.TlsCheckState
import com.kienpapai.aronaos.launcher.data.TlsClientCertManager
import com.kienpapai.aronaos.launcher.data.UserCertificateEntry
import com.kienpapai.aronaos.launcher.data.UserCertificateRepository
import com.kienpapai.aronaos.launcher.data.db.StudentDatabase
import com.kienpapai.aronaos.launcher.data.db.StudentRepository
import com.kienpapai.aronaos.launcher.model.AppCategory
import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.AppPickerRequest
import com.kienpapai.aronaos.launcher.model.AronaLine
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.CaStepState
import com.kienpapai.aronaos.launcher.model.CaVerificationProgress
import com.kienpapai.aronaos.launcher.model.DisplayLayoutMode
import com.kienpapai.aronaos.launcher.model.DockSlotTarget
import com.kienpapai.aronaos.launcher.model.EnrolledCaBundleInfo
import com.kienpapai.aronaos.launcher.model.GachaPhase
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import com.kienpapai.aronaos.launcher.model.RecruitBanner
import com.kienpapai.aronaos.launcher.model.RecruitPullResult
import com.kienpapai.aronaos.launcher.model.RenderingMode
import com.kienpapai.aronaos.launcher.model.SenseiMemo
import com.kienpapai.aronaos.launcher.model.SpecialDates
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentRole
import com.kienpapai.aronaos.launcher.model.SystemTelemetry
import com.kienpapai.aronaos.launcher.model.TlsCertOrigin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayInputStream
import java.security.cert.CertificateFactory
import java.security.cert.X509CRL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "LauncherViewModel"

sealed interface MomoChatState {
    data object Idle : MomoChatState
    data object Loading : MomoChatState
    data class Streaming(val studentId: String, val partialText: String) : MomoChatState
    data class Error(val message: String) : MomoChatState
}

data class LauncherUiState(
    val settings: LauncherSettingsData = LauncherSettingsData(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val installedApps: List<InstalledApp> = emptyList(),
    val isLoadingApps: Boolean = true,
    val activeScreen: LauncherScreen = LauncherScreen.LOBBY,
    val searchQuery: String = "",
    val selectedCategory: AppCategory = AppCategory.ALL,
    val aronaLine: AronaLine = AronaLine(
        message = "Good to see you, Sensei! Shittim Chest OS is online and ready for your orders.",
        tag = "ONLINE"
    ),
    val aronaTapCount: Int = 0,
    val showAronaBubble: Boolean = true,
    val isRecollectionCleanMode: Boolean = false,
    val appPickerRequest: AppPickerRequest? = null,
    // Student Database & Gacha state
    val allStudents: List<StudentProfile> = StudentRoster.allStudents,
    val activeRecruitBanner: RecruitBanner = RecruitBanner.ALL_ARCHIVE,
    val recruitDatabaseTab: Boolean = false,
    val gachaPhase: GachaPhase = GachaPhase.BANNER,
    val latestPullResults: List<RecruitPullResult> = emptyList(),
    val latestBonusEleph: Map<String, Int> = emptyMap(),
    val gachaHasThreeStar: Boolean = false,
    // Student Formation state
    val formationPickSlot: Pair<StudentRole, Int>? = null,
    // MomoTalk state
    val selectedMomoStudentId: String = "arona",
    val momoChatStates: Map<String, MomoChatState> = emptyMap(),
    val unreadMomoStudentIds: Set<String> = emptySet(),
    val isAppInForeground: Boolean = true,
    val notificationsPermissionGranted: Boolean = true,
    val osInfoTapCount: Int = 0,
    val statusToast: String? = null,
    val tlsCheckState: TlsCheckState = TlsCheckState.Idle,
    val tlsCrlStatus: CrlCheckStatus = CrlCheckStatus.Idle,
    // Lock Screen & Auth state
    val hasLoadedSettings: Boolean = false,
    val isSessionLocked: Boolean = false,
    val pendingLockedAppLaunch: InstalledApp? = null,
    val authError: String? = null,
    val lockoutRemainingSeconds: Int = 0,
    val caVerifyProgress: CaVerificationProgress = CaVerificationProgress(),
    // Chat Backup & User-Added Certificates state
    val chatBackupStatus: String? = null,
    val userCaCerts: List<UserCertificateEntry> = emptyList(),
    val appVpnCerts: List<UserCertificateEntry> = emptyList(),
    val userCertCrlStatuses: Map<String, CrlCheckStatus> = emptyMap(),
    val isScanningUserCerts: Boolean = false,
    val userCertScanError: String? = null,
    // Calendar date state for Sensei Birthday & August 31 Miku Anniversary
    val todayYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val todayMonth1Based: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val todayDay: Int = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
) {
    val isMikuAnniversaryToday: Boolean
        get() = SpecialDates.isMikuAnniversary(todayMonth1Based, todayDay)

    val isMikuDayToday: Boolean
        get() = SpecialDates.isMikuDay(todayMonth1Based, todayDay)

    val isMikuSpecialDateToday: Boolean
        get() = isMikuAnniversaryToday || isMikuDayToday

    val isSenseiBirthdayToday: Boolean
        get() = SpecialDates.isBirthday(
            settings.senseiBirthdayMonth,
            settings.senseiBirthdayDay,
            todayMonth1Based,
            todayDay
        )

    val isMikuStageActive: Boolean
        get() = settings.mikuModeEnabled || isMikuSpecialDateToday

    val isMikuSoloStageActive: Boolean
        get() = isMikuDayToday

    val isMikuBirthdayGiftToday: Boolean
        get() = isSenseiBirthdayToday && isMikuDayToday

    val birthdayPyroxeneReward: Int
        get() = if (isMikuBirthdayGiftToday) {
            SpecialDates.MIKU_BIRTHDAY_PYROXENES
        } else {
            SpecialDates.NORMAL_BIRTHDAY_PYROXENES
        }

    val canClaimBirthdayGift: Boolean
        get() = isSenseiBirthdayToday && settings.lastBirthdayClaimYear < todayYear

    val canClaimMikuAnnivGift: Boolean
        get() = isMikuAnniversaryToday && settings.lastMikuAnnivClaimYear < todayYear

    val canClaimMikuDayGift: Boolean
        get() = isMikuDayToday && settings.lastMikuDayClaimYear < todayYear

    val canClaimMikuEventGift: Boolean
        get() = if (isMikuDayToday) canClaimMikuDayGift else canClaimMikuAnnivGift

    val syncLevel: Int
        get() = (1 + settings.aronaSyncXp / 100).coerceAtMost(99)

    val syncProgress: Float
        get() = (settings.aronaSyncXp % 100) / 100f

    val recruitableStudents: List<StudentProfile>
        get() = allStudents.filter { !it.isAlwaysUnlocked }

    val activeBannerPool: List<StudentProfile>
        get() = StudentRoster.studentsForBanner(allStudents, activeRecruitBanner)

    fun studentById(id: String): StudentProfile? =
        allStudents.firstOrNull { it.id == id }

    fun elephFor(studentId: String): Int =
        settings.studentEleph[studentId] ?: 0

    val unlockedStudents: List<StudentProfile>
        get() = allStudents.filter { it.id in settings.unlockedStudentIds }

    val strikerLineup: List<StudentProfile?>
        get() = List(4) { idx ->
            val id = settings.formationStrikers.getOrElse(idx) { "" }
            if (id.isNotBlank() && id in settings.unlockedStudentIds) studentById(id) else null
        }

    val specialLineup: List<StudentProfile?>
        get() = List(2) { idx ->
            val id = settings.formationSpecials.getOrElse(idx) { "" }
            if (id.isNotBlank() && id in settings.unlockedStudentIds) studentById(id) else null
        }

    val selectedMomoStudent: StudentProfile
        get() = studentById(selectedMomoStudentId)?.takeIf { it.id in settings.unlockedStudentIds }
            ?: unlockedStudents.firstOrNull()
            ?: allStudents.first()

    val momoChatState: MomoChatState
        get() = momoChatStates[selectedMomoStudentId] ?: MomoChatState.Idle

    val unreadMomoCount: Int
        get() = unreadMomoStudentIds.size

    fun bondRankFor(studentId: String): Int {
        val xp = settings.studentBondXp[studentId] ?: 0
        return (1 + xp / 30).coerceAtMost(50)
    }

    fun messagesFor(studentId: String): List<MomoChatMessage> {
        val saved = settings.momoChats[studentId].orEmpty()
        if (saved.isNotEmpty()) return saved
        val student = studentById(studentId) ?: return emptyList()
        return listOf(
            MomoChatMessage(
                id = "intro_${student.id}",
                studentId = student.id,
                isFromSensei = false,
                text = student.openingLine,
                timestamp = "SCHALE"
            )
        )
    }

    val pinnedApps: List<InstalledApp>
        get() {
            val byPkg = installedApps.associateBy { it.packageName }
            val explicit = settings.pinnedPackages.mapNotNull { byPkg[it] }
            if (explicit.isNotEmpty()) return explicit
            return installedApps.filter { !it.isSystemApp }.take(6).ifEmpty {
                installedApps.take(6)
            }
        }

    val filteredApps: List<InstalledApp>
        get() {
            val pinnedSet = settings.pinnedPackages.toSet()
            return installedApps.filter { app ->
                val matchesQuery = searchQuery.isBlank() ||
                    app.label.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true)
                val matchesCat = when (selectedCategory) {
                    AppCategory.ALL -> true
                    AppCategory.PINNED -> app.packageName in pinnedSet
                    else -> app.categoryHint == selectedCategory
                }
                matchesQuery && matchesCat
            }
        }

    val dockSlots: List<DockSlotTarget>
        get() {
            val byPkg = installedApps.associateBy { it.packageName }
            fun resolve(slotPkg: String, keywords: List<String>): InstalledApp? {
                if (slotPkg.isNotBlank() && byPkg[slotPkg] != null) return byPkg[slotPkg]
                return installedApps.firstOrNull { app ->
                    val hay = "${app.packageName} ${app.label}".lowercase()
                    keywords.any { it in hay }
                }
            }
            return listOf(
                DockSlotTarget(0, "PHONE", resolve(settings.dockSlot0, listOf("dialer", "phone", "contacts"))),
                DockSlotTarget(1, "COMMS", resolve(settings.dockSlot1, listOf("messaging", "mms", "sms", "messages", "chat"))),
                DockSlotTarget(3, "NET", resolve(settings.dockSlot3, listOf("chrome", "browser", "webview", "firefox"))),
                DockSlotTarget(4, "CAM", resolve(settings.dockSlot4, listOf("camera", "photos", "gallery")))
            )
        }

    fun isAppLockEnforced(packageName: String): Boolean =
        settings.appLockEnabled &&
            settings.authMethod != AuthMethod.NONE &&
            packageName in settings.lockedAppPackages
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = LauncherPreferencesRepository(application.applicationContext)
    private val systemRepo = SystemLauncherRepository(application.applicationContext)
    private val studentRepo = StudentRepository(
        StudentDatabase.getInstance(application.applicationContext).studentDao()
    )
    private val momoAiRepo = MomoTalkAiRepository()
    private val tlsRepo = TlsCertificateRepository()

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    @Volatile
    private var suppressNextAutoLock = false

    init {
        MomoNotificationHelper.ensureChannel(application.applicationContext)
        refreshNotificationPermission()
        observeStudentDatabase()
        observePreferences()
        refreshInstalledApps()
        startTelemetryLoop()
        setInitialGreeting()
    }

    private fun observeStudentDatabase() {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { studentRepo.ensureSeeded() }
                .onFailure { Log.w(TAG, "Failed to seed student database", it) }
        }
        viewModelScope.launch {
            studentRepo.allStudents.collect { students ->
                if (students.isNotEmpty()) {
                    _uiState.update { it.copy(allStudents = students) }
                }
            }
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { settings ->
                var lockoutUntilToWatch = 0L
                _uiState.update { state ->
                    val isFirstLoad = !state.hasLoadedSettings
                    val shouldLockOnBoot = isFirstLoad && settings.authMethod != AuthMethod.NONE
                    val remainingSec = computeLockoutSeconds(settings.authLockoutUntilMs)
                    if (remainingSec > 0) lockoutUntilToWatch = settings.authLockoutUntilMs
                    val shouldApplyColdBootPlana =
                        settings.planaDarkMode &&
                            !settings.mikuModeEnabled &&
                            !state.isMikuSpecialDateToday &&
                            state.aronaTapCount == 0 &&
                            state.aronaLine.tag in setOf("ONLINE", "MORNING", "DAYSHIFT", "EVENING", "NIGHTWATCH")
                    state.copy(
                        settings = settings,
                        hasLoadedSettings = true,
                        isSessionLocked = if (shouldLockOnBoot) true else state.isSessionLocked,
                        lockoutRemainingSeconds = remainingSec,
                        aronaLine = if (shouldApplyColdBootPlana) {
                            AronaLine(
                                message = if (settings.language == AppLanguage.VIETNAMESE) {
                                    "Giao thức nửa đêm đã kích hoạt, ${settings.senseiName}. Em đang canh giữ Shittim Chest."
                                } else {
                                    "Midnight protocol active, ${settings.senseiName}. I am watching over the Shittim Chest."
                                },
                                tag = "PLANA",
                                isSpecial = true
                            )
                        } else {
                            state.aronaLine
                        }
                    )
                }
                if (lockoutUntilToWatch > 0L) {
                    startLockoutCountdown(lockoutUntilToWatch)
                }
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = systemRepo.loadInstalledApps()
            _uiState.update { state ->
                state.copy(
                    installedApps = apps,
                    isLoadingApps = false
                )
            }
        }
    }

    fun refreshTelemetryNow() {
        val telemetry = systemRepo.readTelemetry()
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        _uiState.update { state ->
            state.copy(
                telemetry = telemetry,
                todayYear = year,
                todayMonth1Based = month,
                todayDay = day
            )
        }
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (isActive) {
                refreshTelemetryNow()
                delay(1000L)
            }
        }
    }

    private fun setInitialGreeting() {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val telemetry = systemRepo.readTelemetry()
        val currentSettings = _uiState.value.settings
        val isVi = currentSettings.language == AppLanguage.VIETNAMESE
        val line = when {
            SpecialDates.isMikuDay(month, day) &&
                SpecialDates.isBirthday(currentSettings.senseiBirthdayMonth, currentSettings.senseiBirthdayDay, month, day) -> AronaLine(
                if (isVi) "09/03! Chúc mừng sinh nhật ${currentSettings.senseiName}! Hôm nay chỉ có Miku thôi — và Miku tặng Thầy 39.000 Pyroxene!"
                else "03.09! Happy Birthday, ${currentSettings.senseiName}! It's all Miku today — and I brought 39,000 Pyroxenes for you!",
                "03.09 ★",
                isSpecial = true
            )
            SpecialDates.isMikuDay(month, day) -> AronaLine(
                if (isVi) "09/03! Chúc mừng Ngày Miku (39)! Hôm nay chỉ có mình Hatsune Miku trên Shittim Chest cả ngày nha!"
                else "03.09! Happy Miku Day (39)! Only Hatsune Miku is running the Shittim Chest all day today!",
                "03.09",
                isSpecial = true
            )
            SpecialDates.isMikuAnniversary(month, day) -> AronaLine(
                if (isVi) "Chúc mừng kỷ niệm 31/08, Hatsune Miku! Sân khấu hòa nhạc Shittim Chest đã sáng đèn!"
                else "Happy 08.31 Anniversary, Hatsune Miku! The Shittim Chest concert stage is glowing for you!",
                "08.31",
                isSpecial = true
            )
            SpecialDates.isBirthday(currentSettings.senseiBirthdayMonth, currentSettings.senseiBirthdayDay, month, day) -> AronaLine(
                if (isVi) "Chúc mừng sinh nhật, ${currentSettings.senseiName}! Em có quà đặc biệt trên sảnh chính nè!"
                else "Happy Birthday, ${currentSettings.senseiName}! I saved a special Shittim Chest present for you!",
                "BIRTHDAY",
                isSpecial = true
            )
            telemetry.batteryPercent <= 20 && !telemetry.isCharging -> AronaLine(
                "Sensei! Shittim Chest power is down to ${telemetry.batteryPercent}%. Let's find a charger soon!",
                "LOW PWR"
            )
            hour in 5..11 -> AronaLine(
                "Good morning, Sensei! All SCHALE subsystems are green. Ready for today's schedule?",
                "MORNING"
            )
            hour in 12..17 -> AronaLine(
                "Afternoon check-in, Sensei! Don't forget to check your MomoTalk messages.",
                "DAYSHIFT"
            )
            hour in 18..22 -> AronaLine(
                "Evening, Sensei. Ready to recruit new students or deploy your squad?",
                "EVENING"
            )
            else -> AronaLine(
                "It's late, Sensei... I'll keep watch on the Shittim Chest while you rest.",
                "NIGHTWATCH"
            )
        }
        _uiState.update {
            it.copy(
                aronaLine = line,
                telemetry = telemetry,
                todayYear = year,
                todayMonth1Based = month,
                todayDay = day
            )
        }
    }

    fun onAronaTapped() {
        val state = _uiState.value
        val nextCount = state.aronaTapCount + 1
        val sensei = state.settings.senseiName
        val t = state.telemetry
        val isVi = state.settings.language == AppLanguage.VIETNAMESE
        val lines = when {
            state.isMikuBirthdayGiftToday && isVi -> listOf(
                AronaLine("09/03! Chúc mừng sinh nhật $sensei! Miku mang riêng 39.000 Pyroxene tới tặng Thầy đó!", "03.09 ★", isSpecial = true),
                AronaLine("Cả ngày hôm nay chỉ có Miku bên cạnh $sensei thôi! San-kyuu~ 39!", "MIKU DAY", isSpecial = true),
                AronaLine("Mau nhấn nhận quà +39.000 Pyroxene sinh nhật từ Miku ở sảnh trên đi nha, $sensei!", "39K GIFT", isSpecial = true)
            )
            state.isMikuBirthdayGiftToday -> listOf(
                AronaLine("03.09! Happy Birthday, $sensei! Miku brought 39,000 Pyroxenes just for your special day!", "03.09 ★", isSpecial = true),
                AronaLine("All day long it's just me, Miku, celebrating with you, $sensei! San-kyuu~ 39!", "MIKU DAY", isSpecial = true),
                AronaLine("Don't forget to claim your +39,000 Pyroxene birthday gift from Miku above!", "39K GIFT", isSpecial = true)
            )
            state.isMikuDayToday && isVi -> listOf(
                AronaLine("09/03 — Chúc mừng Ngày Miku (San-Kyuu)! Hôm nay chỉ có Hatsune Miku trực cả ngày thôi!", "03.09", isSpecial = true),
                AronaLine("Bất kể Thầy bật chế độ sáng hay tối, hôm nay sân khấu đều là của riêng Miku! 39!", "SOLO 39", isSpecial = true),
                AronaLine("Đừng quên nhận +390 Pyroxene Ngày Miku ở bảng thông báo phía trên nha, $sensei!", "GIFT 39", isSpecial = true)
            )
            state.isMikuDayToday -> listOf(
                AronaLine("03.09 — Happy Miku Day (San-Kyuu)! Only Hatsune Miku is on deck all day today!", "03.09", isSpecial = true),
                AronaLine("No matter which mode you pick, the whole Shittim Chest is Miku's solo stage today! 39!", "SOLO 39", isSpecial = true),
                AronaLine("Claim your +390 Pyroxene Miku Day gift on the banner above, $sensei!", "GIFT 39", isSpecial = true)
            )
            state.isMikuAnniversaryToday && isVi -> listOf(
                AronaLine("31/08! Chúc mừng kỷ niệm Hatsune Miku! Hãy cùng hát với Arona & Miku nhé, $sensei!", "08.31", isSpecial = true),
                AronaLine("Sân khấu sinh nhật 08.31 đã mở khóa tự động! San-kyuu~ 39!", "MIKU DAY", isSpecial = true),
                AronaLine("Đừng quên nhận quà +390 Pyroxene kỷ niệm Miku hôm nay nha, $sensei!", "GIFT 39", isSpecial = true)
            )
            state.isMikuAnniversaryToday -> listOf(
                AronaLine("08.31! Happy Anniversary, Hatsune Miku! Let's celebrate on the Shittim Chest stage, $sensei!", "08.31", isSpecial = true),
                AronaLine("The secret 08.31 concert stage is live for everyone today! San-kyuu~ 39!", "MIKU DAY", isSpecial = true),
                AronaLine("Don't forget to claim your +390 Pyroxene Miku Anniversary gift, $sensei!", "GIFT 39", isSpecial = true)
            )
            state.isSenseiBirthdayToday && isVi -> listOf(
                AronaLine("Chúc mừng sinh nhật $sensei! Cả SCHALE chúc Thầy một năm thật rực rỡ!", "BIRTHDAY", isSpecial = true),
                AronaLine("Ước một điều ước đi $sensei! Arona luôn ở bên cạnh Thầy!", "WISH", isSpecial = true),
                AronaLine("Đừng quên nhận quà +1.200 Pyroxene sinh nhật nhé, $sensei!", "GIFT", isSpecial = true)
            )
            state.isSenseiBirthdayToday -> listOf(
                AronaLine("Happy Birthday, $sensei! Everyone at SCHALE wishes you an amazing year!", "BIRTHDAY", isSpecial = true),
                AronaLine("Make a wish, $sensei! Arona will always be right here cheering for you!", "WISH", isSpecial = true),
                AronaLine("Make sure to claim your +1,200 Pyroxene birthday gift on the lobby!", "GIFT", isSpecial = true)
            )
            state.settings.mikuModeEnabled && isVi -> listOf(
                AronaLine("39! Sân khấu hòa nhạc Miku & Arona đã đồng bộ 100%, $sensei!", "MIKU 39", isSpecial = true),
                AronaLine("Miku-san đã chỉnh âm thanh Shittim Chest xong rồi! Chạm để cùng quẩy nào~", "CONCERT", isSpecial = true),
                AronaLine("Giao thức 39 hoạt động! Thầy đang có ${state.settings.pyroxenes} Pyroxene.", "ARCHIVE"),
                AronaLine("Miku gửi lời chào tới ${state.unlockedStudents.size} học sinh của $sensei!", "DUET", isSpecial = true),
                AronaLine("Mạng ${t.networkLabel} | Pin ${t.batteryPercent}% — âm thanh cực trong trẻo!", "STAGE"),
                AronaLine("Thầy ơi, hãy giữ Shittim Chest rực sáng sắc xanh ngọc nhé! San-kyuu~", "BOND 39", isSpecial = true)
            )
            state.settings.mikuModeEnabled -> listOf(
                AronaLine("39! Miku & Arona concert stage is synced at 100%, $sensei!", "MIKU 39", isSpecial = true),
                AronaLine("Miku-san tuned the Shittim Chest equalizer! Tap anywhere to jam together~", "CONCERT", isSpecial = true),
                AronaLine("39 Protocol active! You have ${state.settings.pyroxenes} Pyroxenes in Archive.", "ARCHIVE"),
                AronaLine("Miku says hello to all ${state.unlockedStudents.size} students on your roster, $sensei!", "DUET", isSpecial = true),
                AronaLine("Network ${t.networkLabel} | Battery ${t.batteryPercent}% — crystal clear sound!", "STAGE"),
                AronaLine("Sensei, let's keep the Shittim Chest glowing turquoise today! San-kyuu~", "BOND 39", isSpecial = true)
            )
            state.settings.planaDarkMode && isVi -> listOf(
                AronaLine("$sensei. Xin đừng chạm vào bảng điều khiển... dù tỷ lệ đồng bộ có tăng lên.", "PLANA", isSpecial = true),
                AronaLine("Năng lượng ban đêm đang ở mức ${t.batteryPercent}%. Nhiệt độ hệ thống ổn định.", "POWER"),
                AronaLine("${state.settings.pyroxenes} Pyroxene đã được ghi nhận trong Lưu trữ.", "ARCHIVE"),
                AronaLine("${state.unlockedStudents.size} hồ sơ học sinh đã được kiểm tra ca trực đêm.", "ROSTER"),
                AronaLine("Mạng ${t.networkLabel}. Kết nối MomoTalk Gemini vẫn được mã hóa an toàn.", "MOMO"),
                AronaLine("Khi Arona nghỉ ngơi, em sẽ duy trì toàn bộ Shittim Chest cho $sensei.", "WATCH", isSpecial = true)
            )
            state.settings.planaDarkMode -> listOf(
                AronaLine("$sensei. Please refrain from poking the console... though your sync rate did increase.", "PLANA", isSpecial = true),
                AronaLine("Midnight reserve is at ${t.batteryPercent}%. Background thermal load is suppressed.", "POWER"),
                AronaLine("${state.settings.pyroxenes} Pyroxenes indexed in Archive. Spend them wisely, $sensei.", "ARCHIVE"),
                AronaLine("${state.unlockedStudents.size} student profiles verified on the night watch registry.", "ROSTER"),
                AronaLine("Network link is ${t.networkLabel}. MomoTalk Gemini relay remains encrypted and steady.", "MOMO"),
                AronaLine("While Arona rests, I will maintain every Shittim Chest subsystem for you, $sensei.", "WATCH", isSpecial = true)
            )
            isVi -> listOf(
                AronaLine("Ehehe, nhột quá $sensei ơi! Tỷ lệ đồng bộ đang tăng nè!", "HAPPY", isSpecial = true),
                AronaLine("Thầy đang có ${state.settings.pyroxenes} Pyroxene sẵn sàng trong Tuyển Mộ!", "ARCHIVE"),
                AronaLine("${state.unlockedStudents.size} học sinh đang có mặt trên Shittim Chest của Thầy.", "ROSTER"),
                AronaLine("Trạng thái mạng ${t.networkLabel}. MomoTalk Gemini luôn sẵn sàng!", "MOMO"),
                AronaLine("Mức pin còn ${t.batteryPercent}%. Em đang dọn dẹp tác vụ nền gọn gàng!", "POWER"),
                AronaLine("Mọi thứ trong Shittim Chest đều chạy mượt mà cho $sensei!", "BOND", isSpecial = true)
            )
            else -> listOf(
                AronaLine("Ehehe, that tickles, $sensei! Sync rate is climbing!", "HAPPY", isSpecial = true),
                AronaLine("You have ${state.settings.pyroxenes} Pyroxenes ready in Archive Recruit!", "ARCHIVE"),
                AronaLine("${state.unlockedStudents.size} students are currently registered on your Shittim Chest.", "ROSTER"),
                AronaLine("Network status is ${t.networkLabel}. MomoTalk Gemini relay is standing by!", "MOMO"),
                AronaLine("Power reserve is at ${t.batteryPercent}%. I'm keeping background processes tidy!", "POWER"),
                AronaLine("Everything inside the Shittim Chest is running smoothly for you, $sensei!", "BOND", isSpecial = true)
            )
        }
        val picked = lines[(nextCount - 1) % lines.size]
        _uiState.update {
            it.copy(
                aronaTapCount = nextCount,
                aronaLine = picked,
                showAronaBubble = true
            )
        }
        viewModelScope.launch {
            prefsRepo.addSyncXp(15)
        }
    }

    fun toggleAronaBubble() {
        _uiState.update { it.copy(showAronaBubble = !it.showAronaBubble) }
    }

    fun toggleRecollectionMode() {
        _uiState.update { it.copy(isRecollectionCleanMode = !it.isRecollectionCleanMode) }
    }

    fun navigateTo(screen: LauncherScreen) {
        _uiState.update { state ->
            val updatedUnread = if (screen == LauncherScreen.MOMOTALK) {
                MomoNotificationHelper.cancelStudentNotification(
                    getApplication(),
                    state.selectedMomoStudentId
                )
                state.unreadMomoStudentIds - state.selectedMomoStudentId
            } else {
                state.unreadMomoStudentIds
            }
            state.copy(
                activeScreen = screen,
                unreadMomoStudentIds = updatedUnread,
                searchQuery = if (screen == LauncherScreen.APP_DRAWER) "" else state.searchQuery
            )
        }
    }

    fun navigateBackToLobby() {
        _uiState.update {
            it.copy(
                activeScreen = LauncherScreen.LOBBY,
                appPickerRequest = null,
                formationPickSlot = null
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(category: AppCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun launchApp(app: InstalledApp) {
        if (_uiState.value.isAppLockEnforced(app.packageName)) {
            _uiState.update {
                it.copy(
                    pendingLockedAppLaunch = app,
                    authError = null
                )
            }
            return
        }
        executeLaunchApp(app)
    }

    private fun executeLaunchApp(app: InstalledApp) {
        val ok = systemRepo.launchApp(app)
        if (ok) {
            _uiState.update {
                val msg = if (it.settings.planaDarkMode && !it.settings.mikuModeEnabled) {
                    "Deploying ${app.label}. Telemetry remains under my watch, ${it.settings.senseiName}."
                } else {
                    "Launching ${app.label}! Have a productive deployment, ${it.settings.senseiName}."
                }
                it.copy(
                    aronaLine = AronaLine(msg, "LAUNCH")
                )
            }
            viewModelScope.launch { prefsRepo.addSyncXp(5) }
        } else {
            showToast("Unable to launch ${app.label}")
        }
    }

    fun launchDockSlot(slot: DockSlotTarget) {
        val app = slot.resolvedApp
        if (app != null) {
            launchApp(app)
        } else if (!systemRepo.launchSystemAction(slot.slotIndex)) {
            showToast("No app bound to ${slot.defaultLabel}. Long-press to assign one.")
        }
    }

    fun openAppInfo(app: InstalledApp) {
        systemRepo.openAppInfo(app.packageName)
    }

    fun togglePinApp(app: InstalledApp) {
        val current = _uiState.value.settings.pinnedPackages.toMutableList()
        val added: Boolean
        if (app.packageName in current) {
            current.remove(app.packageName)
            added = false
        } else {
            if (current.size >= 8) current.removeAt(0)
            current.add(app.packageName)
            added = true
        }
        viewModelScope.launch {
            prefsRepo.setPinnedPackages(current)
        }
        showToast(if (added) "${app.label} pinned to App Squad" else "${app.label} unpinned")
    }

    fun toggleAppLockEnabled(enabled: Boolean) {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(appLockEnabled = enabled),
                pendingLockedAppLaunch = if (!enabled) null else it.pendingLockedAppLaunch
            )
        }
        viewModelScope.launch {
            prefsRepo.setAppLockEnabled(enabled)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(
            if (enabled) {
                if (isVi) "Đã bật Khóa Ứng Dụng" else "App Lock enabled"
            } else {
                if (isVi) "Đã tắt Khóa Ứng Dụng" else "App Lock paused"
            }
        )
    }

    fun setLockedAppPackages(packages: Set<String>) {
        val normalized = packages.filter { it.isNotBlank() }.toSet()
        _uiState.update {
            it.copy(settings = it.settings.copy(lockedAppPackages = normalized))
        }
        viewModelScope.launch {
            prefsRepo.setLockedAppPackages(normalized)
        }
    }

    fun toggleAppLocked(app: InstalledApp) {
        val state = _uiState.value
        val current = state.settings.lockedAppPackages
        val willLock = app.packageName !in current
        val updated = if (willLock) current + app.packageName else current - app.packageName
        setLockedAppPackages(updated)
        val isVi = state.settings.language == AppLanguage.VIETNAMESE
        val noMethod = state.settings.authMethod == AuthMethod.NONE
        val msg = when {
            willLock && noMethod && isVi ->
                "Đã thêm ${app.label} vào danh sách khóa. Chọn phương thức đăng nhập trong HỆ THỐNG để kích hoạt."
            willLock && noMethod ->
                "${app.label} added to App Lock. Pick a credential method in SYSTEM settings to enforce it."
            willLock && isVi -> "Đã khóa ${app.label} trước khi mở"
            willLock -> "${app.label} locked before opening"
            isVi -> "Đã gỡ khóa cho ${app.label}"
            else -> "Removed App Lock for ${app.label}"
        }
        showToast(msg)
    }

    fun clearLockedApps() {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(lockedAppPackages = emptySet()),
                pendingLockedAppLaunch = null
            )
        }
        viewModelScope.launch {
            prefsRepo.setLockedAppPackages(emptySet())
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(if (isVi) "Đã xóa danh sách khóa ứng dụng" else "Cleared all locked apps")
    }

    fun cancelPendingAppUnlock() {
        _uiState.update {
            it.copy(
                pendingLockedAppLaunch = null,
                authError = null
            )
        }
    }

    fun openAppPicker(request: AppPickerRequest) {
        _uiState.update { it.copy(appPickerRequest = request) }
    }

    fun closeAppPicker() {
        _uiState.update { it.copy(appPickerRequest = null) }
    }

    fun onAppPicked(app: InstalledApp) {
        val request = _uiState.value.appPickerRequest ?: return
        viewModelScope.launch {
            when (request.mode) {
                AppPickerRequest.PickerMode.DOCK_SLOT -> {
                    prefsRepo.setDockSlot(request.slotIndex, app.packageName)
                    showToast("Dock slot updated to ${app.label}")
                }
                AppPickerRequest.PickerMode.ADD_SQUAD_PIN -> {
                    val current = _uiState.value.settings.pinnedPackages.toMutableList()
                    if (app.packageName !in current) {
                        if (current.size >= 8) current.removeAt(0)
                        current.add(app.packageName)
                        prefsRepo.setPinnedPackages(current)
                    }
                    showToast("${app.label} pinned to App Squad")
                }
            }
            _uiState.update { it.copy(appPickerRequest = null) }
        }
    }

    // --- STUDENT GACHA & ELEPH DATABASE SYSTEM ---

    fun selectRecruitBanner(banner: RecruitBanner) {
        _uiState.update { it.copy(activeRecruitBanner = banner, gachaPhase = GachaPhase.BANNER) }
    }

    fun setRecruitDatabaseTab(showDatabase: Boolean) {
        _uiState.update { it.copy(recruitDatabaseTab = showDatabase) }
    }

    fun openStudentDatabase() {
        _uiState.update {
            it.copy(
                activeScreen = LauncherScreen.RECRUIT_SPOTLIGHT,
                recruitDatabaseTab = true,
                formationPickSlot = null
            )
        }
    }

    fun performStudentRecruit(pullCount: Int) {
        val cost = pullCount * 120
        val currentState = _uiState.value
        val currentSettings = currentState.settings
        val isVi = currentSettings.language == AppLanguage.VIETNAMESE
        if (currentSettings.pyroxenes < cost) {
            showToast(
                if (isVi) "Không đủ Pyroxene! Nhận hỗ trợ SCHALE ở góc trên."
                else "Not enough Pyroxenes! Claim SCHALE supply above."
            )
            return
        }

        val pool = currentState.activeBannerPool
        if (pool.isEmpty()) return
        val threeStars = pool.filter { it.baseStars == 3 }.ifEmpty { pool }
        val twoStars = pool.filter { it.baseStars == 2 }.ifEmpty { threeStars }
        val oneStars = pool.filter { it.baseStars == 1 }.ifEmpty { twoStars }

        val unlocked = currentSettings.unlockedStudentIds.toMutableSet()
        val elephDeltas = mutableMapOf<String, Int>()
        val bonusEleph = mutableMapOf<String, Int>()
        var eligmaEarnedTotal = 0
        val results = mutableListOf<RecruitPullResult>()

        for (index in 0 until pullCount) {
            val roll = (0 until 1000).random()
            val guaranteeTwoStar = pullCount == 10 && index == 9 && results.none { it.student.baseStars >= 2 }
            val chosen = when {
                roll < 45 -> threeStars.random() // 4.5% celebratory 3-star rate
                roll < 240 || guaranteeTwoStar -> twoStars.random()
                else -> oneStars.random()
            }
            val isNew = chosen.id !in unlocked
            unlocked.add(chosen.id)
            val eligmaGain = if (isNew) 0 else chosen.duplicateEligmaGain
            val elephGain = if (isNew) 0 else chosen.duplicateElephGain
            eligmaEarnedTotal += eligmaGain
            if (elephGain > 0) {
                elephDeltas[chosen.id] = (elephDeltas[chosen.id] ?: 0) + elephGain
            }
            // Drop +3 bonus Eleph for a random locked student in the active banner pool on every pull
            val lockedInPool = pool.filter { it.id !in unlocked }
            if (lockedInPool.isNotEmpty()) {
                val target = lockedInPool.random()
                elephDeltas[target.id] = (elephDeltas[target.id] ?: 0) + 3
                bonusEleph[target.id] = (bonusEleph[target.id] ?: 0) + 3
            }
            results.add(
                RecruitPullResult(
                    student = chosen,
                    isNew = isNew,
                    eligmaEarned = eligmaGain,
                    elephEarned = elephGain
                )
            )
        }

        val newPyroxenes = currentSettings.pyroxenes - cost
        val newEligma = currentSettings.eligma + eligmaEarnedTotal
        val newPoints = (currentSettings.recruitmentPoints + pullCount).coerceAtMost(200)
        val hasThreeStar = results.any { it.student.baseStars == 3 }
        val updatedEleph = currentSettings.studentEleph.toMutableMap().apply {
            elephDeltas.forEach { (id, delta) -> put(id, (get(id) ?: 0) + delta) }
        }

        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    pyroxenes = newPyroxenes,
                    eligma = newEligma,
                    recruitmentPoints = newPoints,
                    unlockedStudentIds = unlocked,
                    studentEleph = updatedEleph
                ),
                gachaPhase = GachaPhase.ENVELOPE_SEALED,
                latestPullResults = results,
                latestBonusEleph = bonusEleph,
                gachaHasThreeStar = hasThreeStar
            )
        }

        viewModelScope.launch {
            prefsRepo.updateGachaState(
                pyroxenes = newPyroxenes,
                eligma = newEligma,
                recruitmentPoints = newPoints,
                unlockedIds = unlocked,
                elephDeltas = elephDeltas
            )
            prefsRepo.addSyncXp(if (hasThreeStar) 40 else 15)
        }
    }

    fun exchangeEligmaForEleph(studentId: String, amount: Int) {
        if (amount <= 0) return
        val state = _uiState.value
        val student = state.studentById(studentId) ?: return
        val isVi = state.settings.language == AppLanguage.VIETNAMESE
        val eligmaCost = amount // 1 Eligma = 1 Eleph
        if (state.settings.eligma < eligmaCost) {
            showToast(
                if (isVi) "Cần $eligmaCost Eligma để đổi $amount Eleph cho ${student.name}."
                else "Need $eligmaCost Eligma to exchange $amount Eleph for ${student.name}."
            )
            return
        }

        val updatedEleph = state.settings.studentEleph.toMutableMap().apply {
            put(studentId, (get(studentId) ?: 0) + amount)
        }
        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    eligma = it.settings.eligma - eligmaCost,
                    studentEleph = updatedEleph
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.exchangeEligmaForEleph(studentId, amount, eligmaCost)
        }
        showToast(
            if (isVi) "+$amount Eleph cho ${student.name}!"
            else "+$amount Eleph acquired for ${student.name}!"
        )
    }

    fun unlockStudentWithEleph(studentId: String) {
        val state = _uiState.value
        val student = state.studentById(studentId) ?: return
        val isVi = state.settings.language == AppLanguage.VIETNAMESE
        if (student.id in state.settings.unlockedStudentIds) return

        val required = student.elephUnlockCost
        val owned = state.elephFor(studentId)
        if (required <= 0 || owned < required) {
            showToast(
                if (isVi) "Cần $required Eleph để mở khóa ${student.name} (đang có $owned)."
                else "Need $required Eleph to unlock ${student.name} (you have $owned)."
            )
            return
        }

        val updatedEleph = state.settings.studentEleph.toMutableMap().apply {
            put(studentId, (owned - required).coerceAtLeast(0))
        }
        val updatedUnlocked = state.settings.unlockedStudentIds + studentId
        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    unlockedStudentIds = updatedUnlocked,
                    studentEleph = updatedEleph
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.unlockStudentWithEleph(studentId, required)
            prefsRepo.addSyncXp(25)
        }
        showToast(
            if (isVi) "Đã mở khóa ${student.name} bằng Eleph!"
            else "Unlocked ${student.name} using Eleph!"
        )
    }

    fun exchangeSparkStudent(studentId: String) {
        val currentState = _uiState.value
        val currentSettings = currentState.settings
        val isVi = currentSettings.language == AppLanguage.VIETNAMESE
        if (currentSettings.recruitmentPoints < 200) {
            showToast(
                if (isVi) "Cần 200 Điểm tuyển mộ để đổi học sinh."
                else "Need 200 Recruitment Points to spark a student."
            )
            return
        }
        val student = currentState.studentById(studentId) ?: return
        val unlocked = currentSettings.unlockedStudentIds + student.id
        val isNew = student.id !in currentSettings.unlockedStudentIds
        val eligmaBonus = if (isNew) 0 else student.duplicateEligmaGain
        val elephBonus = if (isNew) 0 else student.duplicateElephGain
        val elephDeltas = if (elephBonus > 0) mapOf(student.id to elephBonus) else emptyMap()
        val updatedEleph = currentSettings.studentEleph.toMutableMap().apply {
            if (elephBonus > 0) put(student.id, (get(student.id) ?: 0) + elephBonus)
        }

        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    eligma = currentSettings.eligma + eligmaBonus,
                    recruitmentPoints = currentSettings.recruitmentPoints - 200,
                    unlockedStudentIds = unlocked,
                    studentEleph = updatedEleph
                ),
                gachaPhase = GachaPhase.RESULTS,
                latestPullResults = listOf(RecruitPullResult(student, isNew, eligmaBonus, elephBonus)),
                latestBonusEleph = emptyMap(),
                gachaHasThreeStar = student.baseStars == 3
            )
        }
        viewModelScope.launch {
            prefsRepo.updateGachaState(
                pyroxenes = currentSettings.pyroxenes,
                eligma = currentSettings.eligma + eligmaBonus,
                recruitmentPoints = currentSettings.recruitmentPoints - 200,
                unlockedIds = unlocked,
                elephDeltas = elephDeltas
            )
        }
        showToast(
            if (isVi) "Đã đổi ${student.name} bằng Điểm tuyển mộ!"
            else "Sparked ${student.name} from Recruitment Points!"
        )
    }

    fun openSealedEnvelope() {
        _uiState.update { it.copy(gachaPhase = GachaPhase.RESULTS) }
    }

    fun resetGachaBanner() {
        _uiState.update { it.copy(gachaPhase = GachaPhase.BANNER, latestBonusEleph = emptyMap()) }
    }

    fun claimDailyPyroxenes() {
        viewModelScope.launch {
            prefsRepo.addPyroxenes(1200)
            prefsRepo.addSyncXp(10)
        }
        showToast("+1,200 Pyroxenes delivered by SCHALE!")
    }

    // --- STUDENT FORMATION SYSTEM ---

    fun openStudentSlotPicker(role: StudentRole, slotIndex: Int) {
        _uiState.update { it.copy(formationPickSlot = role to slotIndex) }
    }

    fun closeStudentSlotPicker() {
        _uiState.update { it.copy(formationPickSlot = null) }
    }

    fun assignStudentToFormation(student: StudentProfile) {
        val (role, slotIndex) = _uiState.value.formationPickSlot ?: return
        if (student.role != role) return
        val current = _uiState.value.settings
        val strikers = current.formationStrikers.toMutableList()
        val specials = current.formationSpecials.toMutableList()

        if (role == StudentRole.STRIKER) {
            val existingIdx = strikers.indexOf(student.id)
            if (existingIdx >= 0) {
                strikers[existingIdx] = strikers[slotIndex]
            }
            strikers[slotIndex] = student.id
        } else {
            val existingIdx = specials.indexOf(student.id)
            if (existingIdx >= 0) {
                specials[existingIdx] = specials[slotIndex]
            }
            specials[slotIndex] = student.id
        }

        _uiState.update { it.copy(formationPickSlot = null) }
        viewModelScope.launch {
            prefsRepo.saveFormation(strikers, specials)
        }
        showToast("${student.name} assigned to ${role.label} 0${slotIndex + 1}")
    }

    fun autoFormSquad() {
        val unlocked = _uiState.value.unlockedStudents
            .filter { !it.isAlwaysUnlocked }
            .sortedByDescending { it.baseStars * 100 + _uiState.value.bondRankFor(it.id) }
        val topStrikers = unlocked.filter { it.role == StudentRole.STRIKER }.take(4).map { it.id }
        val topSpecials = unlocked.filter { it.role == StudentRole.SPECIAL }.take(2).map { it.id }
        val strikers = List(4) { topStrikers.getOrElse(it) { "" } }
        val specials = List(2) { topSpecials.getOrElse(it) { "" } }
        viewModelScope.launch {
            prefsRepo.saveFormation(strikers, specials)
        }
        showToast("Auto-formed optimal Striker & Special lineup!")
    }

    // --- MOMOTALK GEMINI CHAT ---

    fun selectMomoStudent(studentId: String) {
        MomoNotificationHelper.cancelStudentNotification(getApplication(), studentId)
        _uiState.update { state ->
            val current = state.momoChatStates[studentId]
            val updatedStates = if (current is MomoChatState.Error) {
                state.momoChatStates - studentId
            } else {
                state.momoChatStates
            }
            state.copy(
                selectedMomoStudentId = studentId,
                momoChatStates = updatedStates,
                unreadMomoStudentIds = state.unreadMomoStudentIds - studentId
            )
        }
    }

    fun openMomoTalkWith(studentId: String) {
        MomoNotificationHelper.cancelStudentNotification(getApplication(), studentId)
        _uiState.update { state ->
            val current = state.momoChatStates[studentId]
            val updatedStates = if (current is MomoChatState.Error) {
                state.momoChatStates - studentId
            } else {
                state.momoChatStates
            }
            state.copy(
                selectedMomoStudentId = studentId,
                activeScreen = LauncherScreen.MOMOTALK,
                momoChatStates = updatedStates,
                unreadMomoStudentIds = state.unreadMomoStudentIds - studentId
            )
        }
    }

    fun sendMomoChatMessage(rawText: String) {
        val messageText = rawText.trim()
        if (messageText.isEmpty()) return
        val currentState = _uiState.value
        val student = currentState.selectedMomoStudent
        val activeStudentState = currentState.momoChatStates[student.id]
        if (activeStudentState is MomoChatState.Loading ||
            activeStudentState is MomoChatState.Streaming
        ) {
            return
        }

        val senseiName = currentState.settings.senseiName
        val bondRank = currentState.bondRankFor(student.id)
        val priorMessages = currentState.messagesFor(student.id)
        val introIfEmpty = if (currentState.settings.momoChats[student.id].isNullOrEmpty()) {
            priorMessages.firstOrNull { it.id.startsWith("intro_") }
        } else {
            null
        }
        val activeLanguage = currentState.settings.language
        val timeStamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        val userMsg = MomoChatMessage(
            id = UUID.randomUUID().toString(),
            studentId = student.id,
            isFromSensei = true,
            text = messageText,
            timestamp = timeStamp
        )

        val updatedWithUser = priorMessages + userMsg
        val updatedChatsAfterUser = currentState.settings.momoChats.toMutableMap().apply {
            put(student.id, updatedWithUser)
        }

        _uiState.update { state ->
            state.copy(
                settings = state.settings.copy(momoChats = updatedChatsAfterUser),
                momoChatStates = state.momoChatStates + (student.id to MomoChatState.Loading)
            )
        }

        viewModelScope.launch {
            runCatching {
                prefsRepo.appendMomoMessage(student.id, userMsg, introMessageIfEmpty = introIfEmpty)
            }.onFailure { err ->
                Log.w(TAG, "Failed to persist outgoing MomoTalk message for ${student.id}", err)
            }

            val replyText: String = try {
                momoAiRepo.streamStudentReply(
                    student = student,
                    senseiName = senseiName,
                    bondLevel = bondRank,
                    priorMessages = priorMessages,
                    userMessage = messageText,
                    language = activeLanguage,
                    onStreamingText = { partial ->
                        _uiState.update { state ->
                            state.copy(
                                momoChatStates = state.momoChatStates + (
                                    student.id to MomoChatState.Streaming(
                                        studentId = student.id,
                                        partialText = partial
                                    )
                                )
                            )
                        }
                    }
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "MomoTalk Gemini request timed out for ${student.id}", e)
                val msg = if (activeLanguage == AppLanguage.VIETNAMESE) {
                    "Quá thời gian chờ ${student.name} trả lời. Vui lòng thử lại."
                } else {
                    "MomoTalk relay timed out waiting for ${student.name}. Please try again."
                }
                _uiState.update { state ->
                    state.copy(
                        momoChatStates = state.momoChatStates + (student.id to MomoChatState.Error(msg))
                    )
                }
                if (_uiState.value.isAppInForeground &&
                    (_uiState.value.activeScreen != LauncherScreen.MOMOTALK ||
                        _uiState.value.selectedMomoStudentId != student.id)
                ) {
                    showToast(msg)
                }
                return@launch
            } catch (e: CancellationException) {
                _uiState.update { state ->
                    state.copy(momoChatStates = state.momoChatStates - student.id)
                }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "MomoTalk Gemini request failed (${e::class.java.simpleName})", e)
                val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Failed to connect to MomoTalk Gemini relay."
                val msg = if (detail.equals("Something went wrong", ignoreCase = true)) {
                    "MomoTalk relay error (${e::class.java.simpleName}). Please try again."
                } else {
                    detail
                }
                _uiState.update { state ->
                    state.copy(
                        momoChatStates = state.momoChatStates + (student.id to MomoChatState.Error(msg))
                    )
                }
                if (_uiState.value.isAppInForeground &&
                    (_uiState.value.activeScreen != LauncherScreen.MOMOTALK ||
                        _uiState.value.selectedMomoStudentId != student.id)
                ) {
                    showToast(msg)
                }
                return@launch
            }

            // Reply succeeded: update UI state immediately before async DataStore/notifications
            val replyStamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val replyMsg = MomoChatMessage(
                id = UUID.randomUUID().toString(),
                studentId = student.id,
                isFromSensei = false,
                text = replyText.substringAfter("[EN]", replyText).trim().ifEmpty { replyText },
                timestamp = replyStamp
            )

            var isViewingThisStudent = false
            var notifyLanguage = activeLanguage
            var notificationsEnabled = true
            var appInForeground = true

            _uiState.update { state ->
                isViewingThisStudent = state.isAppInForeground &&
                    state.activeScreen == LauncherScreen.MOMOTALK &&
                    state.selectedMomoStudentId == student.id
                notifyLanguage = state.settings.language
                notificationsEnabled = state.settings.studentNotificationsEnabled
                appInForeground = state.isAppInForeground

                val currentThread = state.settings.momoChats[student.id] ?: updatedWithUser
                val nextThread = if (currentThread.none { it.id == replyMsg.id }) {
                    currentThread + replyMsg
                } else {
                    currentThread
                }
                val nextChats = state.settings.momoChats.toMutableMap().apply {
                    put(student.id, nextThread)
                }
                state.copy(
                    settings = state.settings.copy(momoChats = nextChats),
                    momoChatStates = state.momoChatStates - student.id,
                    unreadMomoStudentIds = if (isViewingThisStudent) {
                        state.unreadMomoStudentIds - student.id
                    } else {
                        state.unreadMomoStudentIds + student.id
                    }
                )
            }
            com.kienpapai.aronaos.desktop.AronaSoundPlayer.play("message_ping.wav")
            val sKey = (student.id + " " + student.name).lowercase()
            val voiceArg = when {
                sKey.contains("miku") -> "miku"
                sKey.contains("noa") -> "noa"
                sKey.contains("yuuka") -> "yuuka"
                else -> "arona"
            }
            runCatching { if (java.io.File("/usr/local/bin/arona-tts").exists()) {
                    val pb = ProcessBuilder("/usr/local/bin/arona-tts", "--voice", voiceArg).redirectErrorStream(true)
                    pb.environment()["LANG"] = "C.UTF-8"
                    val proc = pb.start()
                    proc.outputStream.use { it.write(replyText.toByteArray(Charsets.UTF_8)) }
                } }

            // Persist reply and rewards atomically (never drops concurrent student messages)
            runCatching {
                prefsRepo.appendMomoMessage(student.id, replyMsg, introMessageIfEmpty = introIfEmpty)
                prefsRepo.addStudentBondXp(student.id, 15)
                prefsRepo.addSyncXp(10)
            }.onFailure { err ->
                Log.w(TAG, "Failed to persist MomoTalk reply for ${student.id}", err)
            }

            // Post notification outside AI try/catch so notification issues never trigger chat errors
            if (!isViewingThisStudent) {
                if (notificationsEnabled) {
                    MomoNotificationHelper.postStudentReplyNotification(
                        context = getApplication(),
                        student = student,
                        replyText = replyText,
                        language = notifyLanguage
                    )
                }
                if (appInForeground) {
                    val toastMsg = if (notifyLanguage == AppLanguage.VIETNAMESE) {
                        "${student.name} vừa trả lời trên MomoTalk!"
                    } else {
                        "${student.name} replied on MomoTalk!"
                    }
                    showToast(toastMsg)
                }
            }
        }
    }

    fun clearMomoChatError() {
        _uiState.update { state ->
            state.copy(momoChatStates = state.momoChatStates - state.selectedMomoStudentId)
        }
    }

    // --- SETTINGS & MEMOS ---

    fun updateSenseiName(name: String) {
        viewModelScope.launch {
            prefsRepo.setSenseiName(name)
            showToast("Sensei registration updated")
        }
    }

    fun togglePlanaDarkMode(enabled: Boolean) {
        _uiState.update {
            val shouldSwapLine = !it.settings.mikuModeEnabled && !it.isMikuSpecialDateToday
            val isVi = it.settings.language == AppLanguage.VIETNAMESE
            it.copy(
                settings = it.settings.copy(planaDarkMode = enabled),
                aronaLine = if (shouldSwapLine) {
                    if (enabled) {
                        AronaLine(
                            message = if (isVi) {
                                "Giao thức nửa đêm đã kích hoạt, ${it.settings.senseiName}. Em thay Arona trực ca đêm."
                            } else {
                                "Midnight protocol active, ${it.settings.senseiName}. I am replacing Arona on watch."
                            },
                            tag = "PLANA",
                            isSpecial = true
                        )
                    } else {
                        AronaLine(
                            message = if (isVi) {
                                "Ca ban ngày đã trở lại! Arona đã sẵn sàng phục vụ ${it.settings.senseiName}!"
                            } else {
                                "Daylight shift restored! Arona is back on deck, ${it.settings.senseiName}!"
                            },
                            tag = "ARONA",
                            isSpecial = true
                        )
                    }
                } else {
                    it.aronaLine
                },
                showAronaBubble = true
            )
        }
        viewModelScope.launch {
            prefsRepo.setPlanaDarkMode(enabled)
        }
        if (!_uiState.value.isMikuStageActive) {
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            showToast(
                if (enabled) {
                    if (isVi) "Chế độ Đêm // Plana trực tuyến" else "Midnight Mode // Plana online"
                } else {
                    if (isVi) "Chế độ Ngày // Arona trực tuyến" else "Daylight Mode // Arona online"
                }
            )
        }
    }

    fun toggleShowHudGrid(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowHudGrid(enabled)
        }
    }

    fun onOsInfoTapped() {
        val state = _uiState.value
        if (state.settings.mikuModeUnlocked) {
            showToast("39 Protocol active! Toggle Miku Mode in Display & Interface.")
            return
        }
        val nextTap = state.osInfoTapCount + 1
        if (nextTap >= 39) {
            _uiState.update {
                it.copy(
                    osInfoTapCount = 39,
                    settings = it.settings.copy(mikuModeUnlocked = true)
                )
            }
            viewModelScope.launch {
                prefsRepo.unlockMikuMode()
            }
            showToast("39! Miku Mode unlocked in Display & Interface!")
        } else {
            _uiState.update { it.copy(osInfoTapCount = nextTap) }
            if (nextTap in 30..38) {
                val remaining = 39 - nextTap
                showToast("You are $remaining ${if (remaining == 1) "step" else "steps"} away from 39 Protocol...")
            } else if (nextTap == 15) {
                showToast("Shittim Chest OS v3.0... curious, Sensei?")
            }
        }
    }

    fun toggleMikuMode(enabled: Boolean) {
        if (!_uiState.value.settings.mikuModeUnlocked) return
        _uiState.update {
            it.copy(
                settings = it.settings.copy(mikuModeEnabled = enabled),
                aronaLine = if (enabled) {
                    AronaLine(
                        message = "39! Arona & Miku concert deck is live, ${it.settings.senseiName}!",
                        tag = "MIKU 39",
                        isSpecial = true
                    )
                } else {
                    AronaLine(
                        message = "Returning to standard Shittim Chest interface, ${it.settings.senseiName}.",
                        tag = "ONLINE"
                    )
                },
                showAronaBubble = true
            )
        }
        viewModelScope.launch {
            prefsRepo.setMikuModeEnabled(enabled)
        }
        showToast(if (enabled) "39 // Miku Mode activated!" else "Miku Mode disabled")
    }

    fun setLayoutMode(mode: DisplayLayoutMode) {
        _uiState.update {
            it.copy(settings = it.settings.copy(layoutMode = mode))
        }
        viewModelScope.launch {
            prefsRepo.setLayoutMode(mode)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(
            when (mode) {
                DisplayLayoutMode.AUTO -> if (isVi) "Giao diện: Tự động" else "Display Edition: Auto (Adaptive)"
                DisplayLayoutMode.MOBILE -> if (isVi) "Giao diện: Di động" else "Display Edition: Mobile Deck"
                DisplayLayoutMode.TABLET -> if (isVi) "Giao diện: Tab S10 FE" else "Display Edition: Tab S10 FE Deck"
            }
        )
    }

    fun setRenderingMode(mode: RenderingMode) {
        _uiState.update {
            it.copy(settings = it.settings.copy(renderingMode = mode))
        }
        viewModelScope.launch {
            prefsRepo.setRenderingMode(mode)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(
            when (mode) {
                RenderingMode.QUALITY -> if (isVi) "Đồ họa: Chất lượng cao" else "Rendering: Quality (Full FX)"
                RenderingMode.BALANCED -> if (isVi) "Đồ họa: Cân bằng" else "Rendering: Balanced"
                RenderingMode.PERFORMANCE -> if (isVi) "Đồ họa: Tiết kiệm pin" else "Rendering: Eco (Low FX)"
            }
        )
    }

    fun setSenseiBirthday(month: Int, day: Int) {
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, SpecialDates.maxDaysInMonth(safeMonth))
        _uiState.update { state ->
            val isVi = state.settings.language == AppLanguage.VIETNAMESE
            val isTodayBday = SpecialDates.isBirthday(safeMonth, safeDay, state.todayMonth1Based, state.todayDay)
            val sharesMikuAnniv = SpecialDates.isMikuAnniversary(safeMonth, safeDay)
            val sharesMikuDay = SpecialDates.isMikuDay(safeMonth, safeDay)
            val nextLine = when {
                sharesMikuDay -> AronaLine(
                    if (isVi) "09/03! Sinh nhật Thầy trùng đúng Ngày Miku! Vào ngày đó Miku sẽ tặng Thầy 39.000 Pyroxene luôn!"
                    else "03/09! Your birthday is on Miku Day! On that day Miku will gift you 39,000 Pyroxenes!",
                    "03.09 ★",
                    isSpecial = true
                )
                sharesMikuAnniv -> AronaLine(
                    if (isVi) "Ồ! Sinh nhật Thầy trùng đúng ngày kỷ niệm Hatsune Miku (31/08) luôn!"
                    else "Whoa! Your birthday is 08/31 — the exact same anniversary as Hatsune Miku!",
                    "08.31",
                    isSpecial = true
                )
                isTodayBday -> AronaLine(
                    if (isVi) "Hôm nay là sinh nhật ${state.settings.senseiName}! Chúc mừng sinh nhật Thầy!"
                    else "Today is your birthday, ${state.settings.senseiName}! Happy Birthday!",
                    "BIRTHDAY",
                    isSpecial = true
                )
                else -> state.aronaLine
            }
            state.copy(
                settings = state.settings.copy(
                    senseiBirthdayMonth = safeMonth,
                    senseiBirthdayDay = safeDay
                ),
                aronaLine = nextLine,
                showAronaBubble = isTodayBday || sharesMikuAnniv || sharesMikuDay || state.showAronaBubble
            )
        }
        viewModelScope.launch {
            prefsRepo.setSenseiBirthday(safeMonth, safeDay)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        val formatted = SpecialDates.formatBirthday(safeMonth, safeDay, isVi)
        showToast(
            if (isVi) "Đã lưu sinh nhật: $formatted"
            else "Sensei birthday saved: $formatted"
        )
    }

    fun clearSenseiBirthday() {
        _uiState.update {
            it.copy(settings = it.settings.copy(senseiBirthdayMonth = 0, senseiBirthdayDay = 0))
        }
        viewModelScope.launch {
            prefsRepo.setSenseiBirthday(0, 0)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(if (isVi) "Đã xóa ngày sinh nhật" else "Birthday cleared")
    }

    fun claimBirthdayGift() {
        val state = _uiState.value
        if (!state.canClaimBirthdayGift) return
        val year = state.todayYear
        val bonus = state.birthdayPyroxeneReward
        val isMikuGift = state.isMikuBirthdayGiftToday
        val isVi = state.settings.language == AppLanguage.VIETNAMESE
        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    lastBirthdayClaimYear = year,
                    pyroxenes = (it.settings.pyroxenes + bonus).coerceAtMost(999999),
                    aronaSyncXp = it.settings.aronaSyncXp + 100
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.claimBirthdayGift(year = year, pyroxeneBonus = bonus, syncXpBonus = 100)
        }
        showToast(
            when {
                isMikuGift && isVi -> "09/03 Sinh nhật từ Miku! +39.000 Pyroxene & +100 SYNC!"
                isMikuGift -> "03.09 Birthday gift from Miku! +39,000 Pyroxenes & +100 SYNC!"
                isVi -> "Chúc mừng sinh nhật! +1.200 Pyroxene & +100 SYNC!"
                else -> "Happy Birthday! +1,200 Pyroxenes & +100 SYNC!"
            }
        )
    }

    fun claimMikuAnniversaryGift() {
        val state = _uiState.value
        val year = state.todayYear
        val isVi = state.settings.language == AppLanguage.VIETNAMESE
        if (state.isMikuDayToday && state.canClaimMikuDayGift) {
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(
                        lastMikuDayClaimYear = year,
                        pyroxenes = (it.settings.pyroxenes + 390).coerceAtMost(999999),
                        aronaSyncXp = it.settings.aronaSyncXp + 39
                    )
                )
            }
            viewModelScope.launch {
                prefsRepo.claimMikuDayGift(year = year, pyroxeneBonus = 390, syncXpBonus = 39)
            }
            showToast(
                if (isVi) "09/03 Ngày Miku! +390 Pyroxene & +39 SYNC!"
                else "03.09 Miku Day! +390 Pyroxenes & +39 SYNC!"
            )
            return
        }
        if (!state.canClaimMikuAnnivGift) return
        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    lastMikuAnnivClaimYear = year,
                    pyroxenes = (it.settings.pyroxenes + 390).coerceAtMost(999999),
                    aronaSyncXp = it.settings.aronaSyncXp + 39
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.claimMikuAnniversaryGift(year = year, pyroxeneBonus = 390, syncXpBonus = 39)
        }
        showToast(
            if (isVi) "08.31 Kỷ niệm Miku! +390 Pyroxene & +39 SYNC!"
            else "08.31 Miku Anniversary! +390 Pyroxenes & +39 SYNC!"
        )
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { state ->
            val sensei = state.settings.senseiName
            val nextLine = when {
                state.settings.mikuModeEnabled -> if (language == AppLanguage.VIETNAMESE) {
                    AronaLine("39! Đã chuyển sang Tiếng Việt cho $sensei!", "MIKU 39", isSpecial = true)
                } else {
                    AronaLine("39! Switched back to English for you, $sensei!", "MIKU 39", isSpecial = true)
                }
                state.settings.planaDarkMode -> if (language == AppLanguage.VIETNAMESE) {
                    AronaLine("Đã chuyển ngôn ngữ hệ thống sang Tiếng Việt, $sensei.", "PLANA", isSpecial = true)
                } else {
                    AronaLine("System language restored to English, $sensei.", "PLANA", isSpecial = true)
                }
                else -> if (language == AppLanguage.VIETNAMESE) {
                    AronaLine("Xin chào $sensei! Arona OS đã chuyển sang Tiếng Việt!", "VI", isSpecial = true)
                } else {
                    AronaLine("Switched back to English! Ready for orders, $sensei!", "ONLINE")
                }
            }
            state.copy(
                settings = state.settings.copy(language = language),
                aronaLine = nextLine,
                showAronaBubble = true
            )
        }
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
        showToast(
            when (language) {
                AppLanguage.ENGLISH -> "Language: English"
                AppLanguage.VIETNAMESE -> "Ngôn ngữ: Tiếng Việt"
            }
        )
        MomoNotificationHelper.ensureChannel(getApplication(), language)
    }

    fun setAppInForeground(inForeground: Boolean) {
        _uiState.update { state ->
            val updatedUnread = if (inForeground && state.activeScreen == LauncherScreen.MOMOTALK) {
                MomoNotificationHelper.cancelStudentNotification(
                    getApplication(),
                    state.selectedMomoStudentId
                )
                state.unreadMomoStudentIds - state.selectedMomoStudentId
            } else {
                state.unreadMomoStudentIds
            }
            state.copy(
                isAppInForeground = inForeground,
                unreadMomoStudentIds = updatedUnread
            )
        }
    }

    fun refreshNotificationPermission() {
        val granted = MomoNotificationHelper.hasNotificationPermission(getApplication())
        _uiState.update { it.copy(notificationsPermissionGranted = granted) }
    }

    fun toggleStudentNotifications(enabled: Boolean) {
        _uiState.update {
            it.copy(settings = it.settings.copy(studentNotificationsEnabled = enabled))
        }
        viewModelScope.launch {
            prefsRepo.setStudentNotificationsEnabled(enabled)
        }
        if (enabled) {
            MomoNotificationHelper.ensureChannel(getApplication(), _uiState.value.settings.language)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(
            if (enabled) {
                if (isVi) "Đã bật thông báo MomoTalk" else "MomoTalk reply notifications enabled"
            } else {
                if (isVi) "Đã tắt thông báo MomoTalk" else "MomoTalk reply notifications muted"
            }
        )
    }

    fun onNotificationsPermissionDenied() {
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        refreshNotificationPermission()
        showToast(
            if (isVi) {
                "Chưa cấp quyền thông báo. Bạn có thể bật trong Cài đặt Android."
            } else {
                "Notification permission denied. Enable it in Android Settings."
            }
        )
    }

    fun addMemo(title: String, note: String, tag: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val newMemo = SenseiMemo(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            note = note.trim().ifBlank { "Recorded on Shittim Chest terminal." },
            tag = tag.ifBlank { "DUTY" },
            isDone = false
        )
        val updated = listOf(newMemo) + _uiState.value.settings.memos
        viewModelScope.launch {
            prefsRepo.saveMemos(updated)
            prefsRepo.addSyncXp(10)
        }
    }

    fun toggleMemoDone(id: String) {
        val updated = _uiState.value.settings.memos.map {
            if (it.id == id) it.copy(isDone = !it.isDone) else it
        }
        viewModelScope.launch { prefsRepo.saveMemos(updated) }
    }

    fun deleteMemo(id: String) {
        val updated = _uiState.value.settings.memos.filterNot { it.id == id }
        viewModelScope.launch { prefsRepo.saveMemos(updated) }
    }

    fun openDefaultHomeSettings() {
        suppressAutoLockForExternalIntent()
        systemRepo.openDefaultHomeSettings()
    }

    fun openAndroidSettings() {
        suppressAutoLockForExternalIntent()
        systemRepo.openAndroidSettings()
    }

    // --- LOGIN & ACCESS AUTHENTICATION ---

    fun suppressAutoLockForExternalIntent() {
        suppressNextAutoLock = true
    }

    fun onAppBackgrounded() {
        setAppInForeground(false)
        val method = _uiState.value.settings.authMethod
        if (method != AuthMethod.NONE && !suppressNextAutoLock) {
            _uiState.update {
                it.copy(
                    isSessionLocked = true,
                    pendingLockedAppLaunch = null,
                    authError = null
                )
            }
        }
    }

    fun onAppForegrounded() {
        setAppInForeground(true)
        suppressNextAutoLock = false
        val remaining = computeLockoutSeconds(_uiState.value.settings.authLockoutUntilMs)
        _uiState.update { it.copy(lockoutRemainingSeconds = remaining) }
        if (remaining > 0) {
            startLockoutCountdown(_uiState.value.settings.authLockoutUntilMs)
        }
    }

    fun lockNow() {
        if (_uiState.value.settings.authMethod == AuthMethod.NONE) return
        _uiState.update { it.copy(isSessionLocked = true, authError = null) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun selectAuthMethod(method: AuthMethod) {
        _uiState.update {
            it.copy(
                settings = it.settings.copy(
                    authMethod = method,
                    authFailedAttempts = 0,
                    authLockoutUntilMs = 0L
                ),
                isSessionLocked = false,
                pendingLockedAppLaunch = null,
                authError = null,
                lockoutRemainingSeconds = 0,
                caVerifyProgress = CaVerificationProgress()
            )
        }
        viewModelScope.launch {
            prefsRepo.setAuthMethod(method)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(
            if (isVi) "Đã chọn khóa: ${method.shortLabel}"
            else "Login method set: ${method.shortLabel}"
        )
    }

    fun enrollPattern(nodes: List<Int>) {
        if (!CredentialCrypto.isValidPattern(nodes)) return
        val serialized = CredentialCrypto.serializePattern(nodes)
        viewModelScope.launch(Dispatchers.Default) {
            val hashed = CredentialCrypto.hashSecret(serialized)
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(
                        authMethod = AuthMethod.PATTERN,
                        authSecretHash = hashed.hashBase64,
                        authSecretSalt = hashed.saltBase64,
                        authFailedAttempts = 0,
                        authLockoutUntilMs = 0L
                    ),
                    authError = null,
                    lockoutRemainingSeconds = 0
                )
            }
            prefsRepo.saveHashedCredential(AuthMethod.PATTERN, hashed.hashBase64, hashed.saltBase64)
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            showToast(if (isVi) "Đã lưu khóa hình vẽ (PBKDF2)" else "Pattern lock saved securely")
        }
    }

    fun enrollPin(pin: String) {
        if (!CredentialCrypto.isValidPin(pin)) return
        viewModelScope.launch(Dispatchers.Default) {
            val hashed = CredentialCrypto.hashSecret(pin)
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(
                        authMethod = AuthMethod.PIN,
                        authSecretHash = hashed.hashBase64,
                        authSecretSalt = hashed.saltBase64,
                        authFailedAttempts = 0,
                        authLockoutUntilMs = 0L
                    ),
                    authError = null,
                    lockoutRemainingSeconds = 0
                )
            }
            prefsRepo.saveHashedCredential(AuthMethod.PIN, hashed.hashBase64, hashed.saltBase64)
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            showToast(if (isVi) "Đã lưu mã PIN (PBKDF2)" else "PIN lock saved securely")
        }
    }

    fun enrollPassword(password: String) {
        if (!CredentialCrypto.isValidPassword(password)) return
        viewModelScope.launch(Dispatchers.Default) {
            val hashed = CredentialCrypto.hashSecret(password)
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(
                        authMethod = AuthMethod.PASSWORD,
                        authSecretHash = hashed.hashBase64,
                        authSecretSalt = hashed.saltBase64,
                        authFailedAttempts = 0,
                        authLockoutUntilMs = 0L
                    ),
                    authError = null,
                    lockoutRemainingSeconds = 0
                )
            }
            prefsRepo.saveHashedCredential(AuthMethod.PASSWORD, hashed.hashBase64, hashed.saltBase64)
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            showToast(if (isVi) "Đã lưu mật khẩu (PBKDF2)" else "Password lock saved securely")
        }
    }

    fun generateInternalTlsCert(commonName: String) {
        viewModelScope.launch(Dispatchers.Default) {
            runCatching {
                TlsClientCertManager.generateInternalCertificate(commonName = commonName)
            }.onSuccess { certInfo ->
                _uiState.update {
                    it.copy(
                        settings = it.settings.copy(
                            authMethod = AuthMethod.TLS_CERT,
                            enrolledTlsCert = certInfo,
                            authFailedAttempts = 0,
                            authLockoutUntilMs = 0L
                        ),
                        authError = null,
                        lockoutRemainingSeconds = 0
                    )
                }
                prefsRepo.saveEnrolledTlsCert(certInfo)
                val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
                showToast(
                    if (isVi) "Đã tạo chứng chỉ TLS nội bộ cho CN=${certInfo.subjectCn}"
                    else "Created internal TLS certificate for CN=${certInfo.subjectCn}"
                )
            }.onFailure { err ->
                showToast("Could not generate certificate: ${err.message ?: "error"}")
            }
        }
    }

    fun importExternalTlsCert(
        rawBytes: ByteArray,
        fileName: String?,
        password: String?,
        onPasswordNeeded: () -> Unit
    ) {
        viewModelScope.launch(Dispatchers.Default) {
            when (val result = TlsClientCertManager.parseExternalCertificate(rawBytes, fileName, password)) {
                is TlsClientCertManager.CertParseResult.PasswordRequired -> {
                    onPasswordNeeded()
                }
                is TlsClientCertManager.CertParseResult.Failure -> {
                    showToast(result.reason)
                }
                is TlsClientCertManager.CertParseResult.Success -> {
                    _uiState.update {
                        it.copy(
                            settings = it.settings.copy(
                                authMethod = AuthMethod.TLS_CERT,
                                enrolledTlsCert = result.info,
                                authFailedAttempts = 0,
                                authLockoutUntilMs = 0L
                            ),
                            authError = null,
                            lockoutRemainingSeconds = 0
                        )
                    }
                    prefsRepo.saveEnrolledTlsCert(result.info)
                    val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
                    showToast(
                        if (isVi) "Đã nhập chứng chỉ TLS: CN=${result.info.subjectCn}"
                        else "Imported TLS certificate: CN=${result.info.subjectCn}"
                    )
                }
            }
        }
    }

    fun clearAuthCredential() {
        viewModelScope.launch(Dispatchers.Default) {
            TlsClientCertManager.deleteInternalKeystoreKey()
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(
                        authMethod = AuthMethod.NONE,
                        authSecretHash = "",
                        authSecretSalt = "",
                        enrolledTlsCert = com.kienpapai.aronaos.launcher.model.EnrolledTlsCertInfo(),
                        enrolledCaBundle = EnrolledCaBundleInfo(),
                        authFailedAttempts = 0,
                        authLockoutUntilMs = 0L
                    ),
                    isSessionLocked = false,
                    pendingLockedAppLaunch = null,
                    authError = null,
                    lockoutRemainingSeconds = 0,
                    caVerifyProgress = CaVerificationProgress()
                )
            }
            prefsRepo.clearAuthCredential()
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            showToast(if (isVi) "Đã tắt và xóa thông tin khóa" else "Login lock disabled and credentials cleared")
        }
    }

    fun verifySwipeUnlock() {
        completeSuccessfulUnlock()
    }

    fun verifyPatternUnlock(nodes: List<Int>) {
        if (isCurrentlyLockedOut()) return
        val serialized = CredentialCrypto.serializePattern(nodes)
        verifyHashedCandidate(serialized)
    }

    fun verifyPinUnlock(pin: String) {
        if (isCurrentlyLockedOut()) return
        verifyHashedCandidate(pin)
    }

    fun verifyPasswordUnlock(password: String) {
        if (isCurrentlyLockedOut()) return
        verifyHashedCandidate(password)
    }

    private fun verifyHashedCandidate(candidate: String) {
        val settings = _uiState.value.settings
        viewModelScope.launch(Dispatchers.Default) {
            val ok = CredentialCrypto.verifySecret(
                candidate = candidate,
                expectedHashBase64 = settings.authSecretHash,
                saltBase64 = settings.authSecretSalt
            )
            if (ok) {
                completeSuccessfulUnlock()
            } else {
                registerAuthFailure()
            }
        }
    }

    fun verifyInternalTlsUnlock() {
        if (isCurrentlyLockedOut()) return
        val cert = _uiState.value.settings.enrolledTlsCert
        if (cert.origin != TlsCertOrigin.INTERNAL || cert.publicKeyBase64.isBlank()) {
            _uiState.update { it.copy(authError = "No internal Keystore certificate is enrolled.") }
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            val ok = TlsClientCertManager.proveInternalCertPossession(cert.publicKeyBase64)
            if (ok) {
                completeSuccessfulUnlock()
            } else {
                registerAuthFailure("Device certificate signature verification failed.")
            }
        }
    }

    fun enrollCaSlot(
        slot: Int,
        rawBytes: ByteArray,
        fileName: String?,
        password: String?,
        onPasswordNeeded: () -> Unit
    ) {
        if (slot !in 0..2) return
        viewModelScope.launch(Dispatchers.Default) {
            when (
                val parsed = TlsClientCertManager.parseExternalCertificate(
                    rawBytes = rawBytes,
                    fileName = fileName,
                    password = password
                )
            ) {
                is TlsClientCertManager.CertParseResult.PasswordRequired -> onPasswordNeeded()
                is TlsClientCertManager.CertParseResult.Failure -> showToast(parsed.reason)
                is TlsClientCertManager.CertParseResult.Success -> {
                    val info = parsed.info
                    val current = _uiState.value.settings.enrolledCaBundle
                    val updated = when (slot) {
                        0 -> current.copy(
                            primaryCaCn = info.subjectCn,
                            primaryCaFingerprint = info.sha256Fingerprint,
                            primaryCaPem = info.publicPem
                        )
                        1 -> current.copy(
                            chainCa1Cn = info.subjectCn,
                            chainCa1Fingerprint = info.sha256Fingerprint,
                            chainCa1Pem = info.publicPem
                        )
                        else -> current.copy(
                            chainCa2Cn = info.subjectCn,
                            chainCa2Fingerprint = info.sha256Fingerprint,
                            chainCa2Pem = info.publicPem
                        )
                    }
                    _uiState.update {
                        it.copy(
                            settings = it.settings.copy(enrolledCaBundle = updated),
                            caVerifyProgress = CaVerificationProgress(),
                            authError = null
                        )
                    }
                    prefsRepo.saveEnrolledCaBundle(updated)
                    val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
                    val slotLabel = when (slot) {
                        0 -> if (isVi) "CA chính" else "Primary CA"
                        1 -> if (isVi) "CA chuỗi #2" else "Chain CA #2"
                        else -> if (isVi) "CA chuỗi #3" else "Chain CA #3"
                    }
                    showToast(
                        if (isVi) "Đã lưu $slotLabel: CN=${info.subjectCn}"
                        else "Saved $slotLabel: CN=${info.subjectCn}"
                    )
                }
            }
        }
    }

    fun enrollCaOfflineCrl(rawBytes: ByteArray, fileName: String) {
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        if (rawBytes.isEmpty()) {
            showToast(if (isVi) "Tệp CRL trống." else "Selected CRL file is empty.")
            return
        }
        val maxOfflineCrlBytes = 512 * 1024 // 512 KB cap for DataStore storage
        if (rawBytes.size > maxOfflineCrlBytes) {
            showToast(
                if (isVi) "Tệp CRL vượt quá giới hạn 512 KB."
                else "Offline CRL file exceeds 512 KB storage limit."
            )
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            val parseOk = runCatching {
                val cf = CertificateFactory.getInstance("X.509")
                cf.generateCRL(ByteArrayInputStream(rawBytes)) as X509CRL
            }.isSuccess
            if (!parseOk) {
                showToast(
                    if (isVi) "Tệp CRL X.509 không hợp lệ."
                    else "Invalid X.509 CRL file."
                )
                return@launch
            }
            val encoded = Base64.encodeToString(rawBytes, Base64.NO_WRAP)
            val safeName = fileName.trim().ifBlank { "enrolled.crl" }.take(64)
            val updated = _uiState.value.settings.enrolledCaBundle.copy(
                offlineCrlBase64 = encoded,
                offlineCrlName = safeName
            )
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(enrolledCaBundle = updated),
                    caVerifyProgress = CaVerificationProgress()
                )
            }
            prefsRepo.saveEnrolledCaBundle(updated)
            showToast(
                if (isVi) "Đã gắn CRL ngoại tuyến: $safeName"
                else "Attached offline CRL: $safeName"
            )
        }
    }

    fun clearCaBundle() {
        viewModelScope.launch(Dispatchers.Default) {
            val empty = EnrolledCaBundleInfo()
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(enrolledCaBundle = empty),
                    caVerifyProgress = CaVerificationProgress(),
                    authError = null
                )
            }
            prefsRepo.saveEnrolledCaBundle(empty)
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            showToast(
                if (isVi) "Đã xóa bộ 3 CA và CRL ngoại tuyến"
                else "Cleared 3-CA trust bundle and offline CRL"
            )
        }
    }

    fun testCaVerificationPipeline() {
        val bundle = _uiState.value.settings.enrolledCaBundle
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        if (!bundle.hasPrimaryCa) {
            showToast(
                if (isVi) "Vui lòng chọn CA chính trước."
                else "Please select the Primary CA first."
            )
            return
        }
        val primaryCert = CrlCheckManager.parseX509CertificateFromPem(bundle.primaryCaPem)
        if (primaryCert == null) {
            val failed = CaVerificationProgress(
                step1CaMatch = CaStepState.FAILED,
                step2ChainVerify = CaStepState.SKIPPED,
                step3CrlCheck = CaStepState.SKIPPED,
                detailMessage = if (isVi) "Không thể đọc chứng chỉ CA chính đã lưu." else "Could not parse stored Primary CA certificate.",
                failedStep = 1
            )
            _uiState.update { it.copy(caVerifyProgress = failed) }
            showToast(failed.detailMessage)
            return
        }
        viewModelScope.launch(Dispatchers.Default) {
            val outcome = CaSignInVerifier.verifyThreeSteps(
                inputtedCert = primaryCert,
                bundle = bundle,
                onProgress = { progress ->
                    _uiState.update { it.copy(caVerifyProgress = progress) }
                }
            )
            when (outcome) {
                is CaSignInVerifier.CaVerifyOutcome.Passed -> showToast(
                    if (isVi) "Kiểm tra 3 bước CA thành công!"
                    else "3-step CA verification passed!"
                )
                is CaSignInVerifier.CaVerifyOutcome.Failed -> showToast(
                    if (isVi) "Thất bại ở bước ${outcome.progress.failedStep}: ${outcome.reason}"
                    else "Failed at step ${outcome.progress.failedStep}: ${outcome.reason}"
                )
            }
        }
    }

    fun verifyExternalTlsUnlock(
        rawBytes: ByteArray,
        fileName: String?,
        password: String?,
        onPasswordNeeded: () -> Unit
    ) {
        if (isCurrentlyLockedOut()) return
        val caBundle = _uiState.value.settings.enrolledCaBundle
        if (caBundle.hasPrimaryCa) {
            viewModelScope.launch(Dispatchers.Default) {
                when (
                    val parsed = TlsClientCertManager.parseExternalCertificate(
                        rawBytes = rawBytes,
                        fileName = fileName,
                        password = password
                    )
                ) {
                    is TlsClientCertManager.CertParseResult.PasswordRequired -> onPasswordNeeded()
                    is TlsClientCertManager.CertParseResult.Failure -> {
                        _uiState.update {
                            it.copy(
                                caVerifyProgress = CaVerificationProgress(
                                    step1CaMatch = CaStepState.FAILED,
                                    step2ChainVerify = CaStepState.SKIPPED,
                                    step3CrlCheck = CaStepState.SKIPPED,
                                    detailMessage = parsed.reason,
                                    failedStep = 1
                                )
                            )
                        }
                        registerAuthFailure(parsed.reason)
                    }
                    is TlsClientCertManager.CertParseResult.Success -> {
                        val outcome = CaSignInVerifier.verifyThreeSteps(
                            inputtedCert = parsed.cert,
                            bundle = caBundle,
                            onProgress = { progress ->
                                _uiState.update { it.copy(caVerifyProgress = progress) }
                            }
                        )
                        when (outcome) {
                            is CaSignInVerifier.CaVerifyOutcome.Passed -> completeSuccessfulUnlock()
                            is CaSignInVerifier.CaVerifyOutcome.Failed -> registerAuthFailure(outcome.reason)
                        }
                    }
                }
            }
            return
        }

        val enrolledFp = _uiState.value.settings.enrolledTlsCert.sha256Fingerprint
        viewModelScope.launch(Dispatchers.Default) {
            when (
                val res = TlsClientCertManager.verifyPresentedCertificateFile(
                    rawBytes = rawBytes,
                    enrolledFingerprint = enrolledFp,
                    fileName = fileName,
                    password = password
                )
            ) {
                is TlsClientCertManager.CertVerifyResult.Verified -> completeSuccessfulUnlock()
                is TlsClientCertManager.CertVerifyResult.PasswordRequired -> onPasswordNeeded()
                is TlsClientCertManager.CertVerifyResult.Failure -> registerAuthFailure(res.reason)
            }
        }
    }

    fun onBiometricUnlockSucceeded() {
        suppressNextAutoLock = false
        completeSuccessfulUnlock()
    }

    fun onBiometricUnlockError(message: String) {
        suppressNextAutoLock = false
        _uiState.update { it.copy(authError = message) }
    }

    fun onBiometricUnlockCancelled() {
        suppressNextAutoLock = false
    }

    private fun completeSuccessfulUnlock() {
        var appToLaunch: InstalledApp? = null
        _uiState.update { state ->
            val wasDeviceLocked = state.isSessionLocked
            val pendingApp = state.pendingLockedAppLaunch
            if (!wasDeviceLocked && pendingApp != null) {
                appToLaunch = pendingApp
            }
            state.copy(
                isSessionLocked = false,
                pendingLockedAppLaunch = null,
                authError = null,
                lockoutRemainingSeconds = 0,
                settings = state.settings.copy(
                    authFailedAttempts = 0,
                    authLockoutUntilMs = 0L
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.resetAuthFailures()
        }
        val targetApp = appToLaunch
        if (targetApp != null) {
            viewModelScope.launch(Dispatchers.Main.immediate) {
                executeLaunchApp(targetApp)
            }
        }
    }

    private fun registerAuthFailure(customMessage: String? = null) {
        val currentAttempts = _uiState.value.settings.authFailedAttempts + 1
        val shouldLockOut = currentAttempts >= CredentialCrypto.MAX_FAILED_ATTEMPTS
        val lockoutUntil = if (shouldLockOut) {
            System.currentTimeMillis() + CredentialCrypto.LOCKOUT_DURATION_MS
        } else {
            0L
        }
        val storedAttempts = if (shouldLockOut) 0 else currentAttempts
        val remainingAttempts = (CredentialCrypto.MAX_FAILED_ATTEMPTS - currentAttempts).coerceAtLeast(0)
        val remainingSec = computeLockoutSeconds(lockoutUntil)
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        val errorText = when {
            shouldLockOut -> if (isVi) "Nhập sai quá nhiều lần. Đã khóa trong ${remainingSec}s."
            else "Too many failed attempts. Locked for ${remainingSec}s."
            !customMessage.isNullOrBlank() -> customMessage
            else -> if (isVi) "Sai thông tin. Còn $remainingAttempts lần thử."
            else "Incorrect credential. $remainingAttempts attempt(s) left before cooldown."
        }
        _uiState.update {
            it.copy(
                authError = errorText,
                lockoutRemainingSeconds = remainingSec,
                settings = it.settings.copy(
                    authFailedAttempts = storedAttempts,
                    authLockoutUntilMs = lockoutUntil
                )
            )
        }
        viewModelScope.launch {
            prefsRepo.recordAuthFailure(storedAttempts, lockoutUntil)
        }
        if (shouldLockOut) {
            startLockoutCountdown(lockoutUntil)
        }
    }

    private fun isCurrentlyLockedOut(): Boolean {
        val remaining = computeLockoutSeconds(_uiState.value.settings.authLockoutUntilMs)
        if (remaining > 0) {
            _uiState.update { it.copy(lockoutRemainingSeconds = remaining) }
            return true
        }
        return false
    }

    private fun computeLockoutSeconds(lockoutUntilMs: Long): Int {
        val diff = lockoutUntilMs - System.currentTimeMillis()
        return if (diff > 0L) ((diff + 999L) / 1000L).toInt() else 0
    }

    private fun startLockoutCountdown(lockoutUntilMs: Long) {
        viewModelScope.launch {
            while (isActive) {
                val sec = computeLockoutSeconds(lockoutUntilMs)
                _uiState.update { state ->
                    state.copy(
                        lockoutRemainingSeconds = sec,
                        authError = if (sec == 0) null else state.authError
                    )
                }
                if (sec <= 0) break
                delay(1000L)
            }
        }
    }

    fun verifyTlsCertificate() {
        if (_uiState.value.tlsCheckState is TlsCheckState.Checking) return
        _uiState.update { it.copy(tlsCheckState = TlsCheckState.Checking, tlsCrlStatus = CrlCheckStatus.Idle) }
        viewModelScope.launch {
            val result = tlsRepo.verifyTlsCertificate()
            _uiState.update { it.copy(tlsCheckState = result) }
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            when (result) {
                is TlsCheckState.Verified -> showToast(
                    if (isVi) "TLS đã xác minh: ${result.info.protocol} (${result.info.issuerCn})"
                    else "TLS verified: ${result.info.protocol} (${result.info.issuerCn})"
                )
                is TlsCheckState.Failed -> showToast(
                    if (isVi) "Kiểm tra TLS thất bại" else "TLS verification failed"
                )
                else -> Unit
            }
        }
    }

    // --- X.509 CRL (CERTIFICATE REVOCATION LIST) CHECKS ---

    fun checkLiveTlsCrl() {
        val verified = _uiState.value.tlsCheckState as? TlsCheckState.Verified ?: return
        if (_uiState.value.tlsCrlStatus is CrlCheckStatus.Checking) return
        val cert = CrlCheckManager.parseX509CertificateFromPem(verified.info.publicPem) ?: run {
            _uiState.update {
                it.copy(
                    tlsCrlStatus = CrlCheckStatus.Failed(
                        source = verified.info.host,
                        reason = "Run a live TLS check first to inspect its certificate."
                    )
                )
            }
            return
        }
        _uiState.update { it.copy(tlsCrlStatus = CrlCheckStatus.Checking) }
        viewModelScope.launch {
            val status = CrlCheckManager.checkCertificateCrl(
                cert = cert,
                explicitUrls = verified.info.crlDistributionPoints
            )
            _uiState.update { it.copy(tlsCrlStatus = status) }
            showCrlResultToast(status)
        }
    }

    fun checkLiveTlsCrlFile(rawBytes: ByteArray, fileName: String) {
        val verified = _uiState.value.tlsCheckState as? TlsCheckState.Verified ?: return
        val cert = CrlCheckManager.parseX509CertificateFromPem(verified.info.publicPem) ?: return
        _uiState.update { it.copy(tlsCrlStatus = CrlCheckStatus.Checking) }
        viewModelScope.launch(Dispatchers.Default) {
            val status = CrlCheckManager.checkCertificateAgainstCrlBytes(
                cert = cert,
                rawBytes = rawBytes,
                source = fileName.ifBlank { "local.crl" }
            )
            _uiState.update { it.copy(tlsCrlStatus = status) }
            showCrlResultToast(status)
        }
    }

    fun checkUserCertCrl(entry: UserCertificateEntry) {
        val key = entry.sha256Fingerprint
        if (_uiState.value.userCertCrlStatuses[key] is CrlCheckStatus.Checking) return
        val cert = CrlCheckManager.parseX509CertificateFromPem(entry.publicPem) ?: return
        _uiState.update { state ->
            state.copy(userCertCrlStatuses = state.userCertCrlStatuses + (key to CrlCheckStatus.Checking))
        }
        viewModelScope.launch {
            val status = CrlCheckManager.checkCertificateCrl(
                cert = cert,
                explicitUrls = entry.crlDistributionPoints
            )
            _uiState.update { state ->
                state.copy(userCertCrlStatuses = state.userCertCrlStatuses + (key to status))
            }
            showCrlResultToast(status)
        }
    }

    fun checkUserCertCrlFile(entry: UserCertificateEntry, rawBytes: ByteArray, fileName: String) {
        val key = entry.sha256Fingerprint
        val cert = CrlCheckManager.parseX509CertificateFromPem(entry.publicPem) ?: return
        _uiState.update { state ->
            state.copy(userCertCrlStatuses = state.userCertCrlStatuses + (key to CrlCheckStatus.Checking))
        }
        viewModelScope.launch(Dispatchers.Default) {
            val status = CrlCheckManager.checkCertificateAgainstCrlBytes(
                cert = cert,
                rawBytes = rawBytes,
                source = fileName.ifBlank { "local.crl" }
            )
            _uiState.update { state ->
                state.copy(userCertCrlStatuses = state.userCertCrlStatuses + (key to status))
            }
            showCrlResultToast(status)
        }
    }

    private fun showCrlResultToast(status: CrlCheckStatus) {
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        val msg = when (status) {
            is CrlCheckStatus.NotRevoked -> if (status.isStale) {
                if (isVi) "CRL: Chưa thu hồi (bản CRL đã cũ)" else "CRL: Not revoked (stale CRL)"
            } else {
                if (isVi) "CRL: Chứng chỉ chưa bị thu hồi" else "CRL: Certificate is not revoked"
            }
            is CrlCheckStatus.Revoked -> if (isVi) "CẢNH BÁO: Chứng chỉ ĐÃ BỊ THU HỒI!" else "WARNING: Certificate is REVOKED!"
            is CrlCheckStatus.CleartextBlocked -> if (isVi) "CRL HTTP bị chặn bởi chính sách TLS" else "HTTP CRL blocked by TLS policy"
            is CrlCheckStatus.NoDistributionPoints -> if (isVi) "Không có CRL Distribution Point" else "No CRL Distribution Point listed"
            is CrlCheckStatus.Failed -> status.reason
            else -> return
        }
        showToast(msg)
    }

    // --- MOMOTALK EXTERNAL CHAT BACKUP & RESTORE ---

    fun buildChatBackupJson(): String {
        val state = _uiState.value
        val json = ChatBackupManager.exportToJson(
            senseiName = state.settings.senseiName,
            chats = state.settings.momoChats,
            studentBondXp = state.settings.studentBondXp
        )
        val summary = ChatBackupManager.summarize(state.settings.momoChats)
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US)
        val isVi = state.settings.language == AppLanguage.VIETNAMESE
        val statusMsg = if (isVi) {
            "Đã tạo bản sao lưu lúc ${timeFmt.format(Date())} (${summary.messageCount} tin nhắn)."
        } else {
            "Backup prepared at ${timeFmt.format(Date())} (${summary.messageCount} message(s))."
        }
        _uiState.update { it.copy(chatBackupStatus = statusMsg) }
        return json
    }

    fun importChatBackup(rawBytes: ByteArray, replaceExisting: Boolean) {
        viewModelScope.launch(Dispatchers.Default) {
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            when (val result = ChatBackupManager.parseBackupJson(rawBytes)) {
                is ChatBackupManager.BackupParseResult.Failure -> {
                    _uiState.update { it.copy(chatBackupStatus = result.reason) }
                    showToast(result.reason)
                }
                is ChatBackupManager.BackupParseResult.Success -> {
                    val existingChats = _uiState.value.settings.momoChats
                    val (updatedChats, addedCount) = if (replaceExisting) {
                        result.payload.chats to result.messageCount
                    } else {
                        ChatBackupManager.mergeChats(existingChats, result.payload.chats)
                    }
                    val updatedBonds = if (result.payload.studentBondXp.isEmpty()) {
                        _uiState.value.settings.studentBondXp
                    } else if (replaceExisting) {
                        result.payload.studentBondXp
                    } else {
                        _uiState.value.settings.studentBondXp.toMutableMap().apply {
                            result.payload.studentBondXp.forEach { (id, xp) ->
                                put(id, maxOf(get(id) ?: 0, xp))
                            }
                        }
                    }
                    prefsRepo.restoreMomoChatsAndBonds(
                        chats = updatedChats,
                        bondXp = result.payload.studentBondXp,
                        replaceExisting = replaceExisting
                    )
                    val statusMsg = if (isVi) {
                        if (replaceExisting) {
                            "Đã thay thế lịch sử bằng ${result.messageCount} tin nhắn (${result.threadCount} cuộc trò chuyện)."
                        } else {
                            "Đã gộp thêm $addedCount tin nhắn mới từ ${result.threadCount} cuộc trò chuyện."
                        }
                    } else {
                        if (replaceExisting) {
                            "Replaced history with ${result.messageCount} message(s) across ${result.threadCount} thread(s)."
                        } else {
                            "Merged $addedCount new message(s) across ${result.threadCount} thread(s)."
                        }
                    }
                    _uiState.update {
                        it.copy(
                            settings = it.settings.copy(
                                momoChats = updatedChats,
                                studentBondXp = updatedBonds
                            ),
                            chatBackupStatus = statusMsg
                        )
                    }
                    showToast(statusMsg)
                }
            }
        }
    }

    // --- USER-ADDED CERTIFICATES (CA + APP/VPN KEYCHAIN) ---

    fun refreshUserCertificates() {
        if (_uiState.value.isScanningUserCerts) return
        _uiState.update { it.copy(isScanningUserCerts = true, userCertScanError = null) }
        val appContext = getApplication<Application>().applicationContext
        val aliases = _uiState.value.settings.savedKeyChainCertAliases
        viewModelScope.launch(Dispatchers.IO) {
            val caScan = UserCertificateRepository.readUserCaCertificates()
            val appVpnList = aliases.mapNotNull { alias ->
                UserCertificateRepository.readKeyChainCertificateChain(appContext, alias)
            }.sortedBy { it.subjectCn.lowercase(Locale.US) }
            _uiState.update {
                it.copy(
                    userCaCerts = caScan.certificates,
                    appVpnCerts = appVpnList,
                    isScanningUserCerts = false,
                    userCertScanError = caScan.errorMessage
                )
            }
        }
    }

    fun onKeyChainAliasSelected(alias: String) {
        val cleanAlias = alias.trim()
        if (cleanAlias.isEmpty() || '|' in cleanAlias) return
        val appContext = getApplication<Application>().applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
            val entry = UserCertificateRepository.readKeyChainCertificateChain(appContext, cleanAlias)
            if (entry == null) {
                showToast(
                    if (isVi) "Không thể đọc chuỗi chứng chỉ cho \"$cleanAlias\"."
                    else "Could not read certificate chain for \"$cleanAlias\"."
                )
                return@launch
            }
            val updatedAliases = _uiState.value.settings.savedKeyChainCertAliases + cleanAlias
            prefsRepo.setSavedKeyChainCertAliases(updatedAliases)
            _uiState.update { state ->
                val others = state.appVpnCerts.filterNot { it.alias == cleanAlias }
                state.copy(
                    settings = state.settings.copy(savedKeyChainCertAliases = updatedAliases),
                    appVpnCerts = (others + entry).sortedBy { it.subjectCn.lowercase(Locale.US) }
                )
            }
            showToast(
                if (isVi) "Đã đọc chứng chỉ App/VPN: CN=${entry.subjectCn}"
                else "Loaded App/VPN certificate: CN=${entry.subjectCn}"
            )
        }
    }

    fun removeSavedKeyChainAlias(alias: String) {
        val updatedAliases = _uiState.value.settings.savedKeyChainCertAliases - alias
        _uiState.update { state ->
            state.copy(
                settings = state.settings.copy(savedKeyChainCertAliases = updatedAliases),
                appVpnCerts = state.appVpnCerts.filterNot { it.alias == alias }
            )
        }
        viewModelScope.launch {
            prefsRepo.setSavedKeyChainCertAliases(updatedAliases)
        }
        val isVi = _uiState.value.settings.language == AppLanguage.VIETNAMESE
        showToast(
            if (isVi) "Đã gỡ \"$alias\" khỏi danh sách đã xem."
            else "Removed \"$alias\" from inspected certificates."
        )
    }

    fun launchCommsShortcut() {
        val slot1 = _uiState.value.dockSlots.firstOrNull { it.slotIndex == 1 }
        if (slot1?.resolvedApp != null) {
            launchApp(slot1.resolvedApp)
        } else {
            systemRepo.launchSystemAction(1)
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(statusToast = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(statusToast = message) }
    }
}
