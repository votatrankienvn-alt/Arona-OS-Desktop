package com.kienpapai.aronaos.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.DisplayLayoutMode
import com.kienpapai.aronaos.launcher.model.EnrolledCaBundleInfo
import com.kienpapai.aronaos.launcher.model.EnrolledTlsCertInfo
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import com.kienpapai.aronaos.launcher.model.RenderingMode
import com.kienpapai.aronaos.launcher.model.SenseiMemo
import com.kienpapai.aronaos.launcher.model.TlsCertOrigin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "arona_os_preferences"
)

data class LauncherSettingsData(
    val senseiName: String = "SENSEI",
    val planaDarkMode: Boolean = false,
    val showHudGrid: Boolean = true,
    val aronaSyncXp: Int = 120,
    val pinnedPackages: List<String> = emptyList(),
    val dockSlot0: String = "",
    val dockSlot1: String = "",
    val dockSlot3: String = "",
    val dockSlot4: String = "",
    val memos: List<SenseiMemo> = defaultMemos(),
    // Blue Archive Student Gacha, Formation, & MomoTalk persistence
    val pyroxenes: Int = 3600,
    val eligma: Int = 0,
    val recruitmentPoints: Int = 0,
    val unlockedStudentIds: Set<String> = StudentRoster.starterUnlockedIds,
    val studentEleph: Map<String, Int> = emptyMap(),
    val studentBondXp: Map<String, Int> = mapOf("arona" to 120),
    val formationStrikers: List<String> = StudentRoster.defaultStrikers,
    val formationSpecials: List<String> = StudentRoster.defaultSpecials,
    val momoChats: Map<String, List<MomoChatMessage>> = emptyMap(),
    val mikuModeUnlocked: Boolean = false,
    val mikuModeEnabled: Boolean = false,
    val layoutMode: DisplayLayoutMode = DisplayLayoutMode.AUTO,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val studentNotificationsEnabled: Boolean = true,
    val renderingMode: RenderingMode = RenderingMode.QUALITY,
    val senseiBirthdayMonth: Int = 0,
    val senseiBirthdayDay: Int = 0,
    val lastBirthdayClaimYear: Int = 0,
    val lastMikuAnnivClaimYear: Int = 0,
    val lastMikuDayClaimYear: Int = 0,
    // Lock Screen & TLS Client Certificate authentication (never stores plaintext secrets or private keys)
    val authMethod: AuthMethod = AuthMethod.NONE,
    val authSecretHash: String = "",
    val authSecretSalt: String = "",
    val enrolledTlsCert: EnrolledTlsCertInfo = EnrolledTlsCertInfo(),
    val enrolledCaBundle: EnrolledCaBundleInfo = EnrolledCaBundleInfo(),
    val authFailedAttempts: Int = 0,
    val authLockoutUntilMs: Long = 0L,
    val appLockEnabled: Boolean = true,
    val lockedAppPackages: Set<String> = emptySet(),
    val savedKeyChainCertAliases: Set<String> = emptySet()
)

private fun defaultMemos(): List<SenseiMemo> = listOf(
    SenseiMemo(
        id = "m1",
        title = "SCHALE Daily Briefing",
        note = "Review pending communications and check device power reserves.",
        tag = "DUTY",
        isDone = false
    ),
    SenseiMemo(
        id = "m2",
        title = "Customize Student Formation",
        note = "Recruit new students in Archive and assign 4 Strikers + 2 Specials.",
        tag = "SYSTEM",
        isDone = false
    ),
    SenseiMemo(
        id = "m3",
        title = "Check MomoTalk Messages",
        note = "Chat with unlocked students via live Gemini AI relay.",
        tag = "ARONA",
        isDone = false
    )
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val SENSEI_NAME = stringPreferencesKey("sensei_name")
        val PLANA_DARK_MODE = booleanPreferencesKey("plana_dark_mode")
        val SHOW_HUD_GRID = booleanPreferencesKey("show_hud_grid")
        val ARONA_SYNC_XP = intPreferencesKey("arona_sync_xp")
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages")
        val DOCK_SLOT_0 = stringPreferencesKey("dock_slot_0")
        val DOCK_SLOT_1 = stringPreferencesKey("dock_slot_1")
        val DOCK_SLOT_3 = stringPreferencesKey("dock_slot_3")
        val DOCK_SLOT_4 = stringPreferencesKey("dock_slot_4")
        val MEMOS_RAW = stringPreferencesKey("memos_raw")

        val PYROXENES = intPreferencesKey("pyroxenes")
        val ELIGMA = intPreferencesKey("eligma")
        val RECRUIT_POINTS = intPreferencesKey("recruit_points")
        val UNLOCKED_STUDENTS = stringPreferencesKey("unlocked_students")
        val STUDENT_ELEPH = stringPreferencesKey("student_eleph")
        val STUDENT_BOND_XP = stringPreferencesKey("student_bond_xp")
        val FORMATION_STRIKERS = stringPreferencesKey("formation_strikers")
        val FORMATION_SPECIALS = stringPreferencesKey("formation_specials")
        val MOMO_CHATS_RAW = stringPreferencesKey("momo_chats_raw")
        val MIKU_MODE_UNLOCKED = booleanPreferencesKey("miku_mode_unlocked")
        val MIKU_MODE_ENABLED = booleanPreferencesKey("miku_mode_enabled")
        val DISPLAY_LAYOUT_MODE = stringPreferencesKey("display_layout_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val STUDENT_NOTIFICATIONS_ENABLED = booleanPreferencesKey("student_notifications_enabled")
        val RENDERING_MODE = stringPreferencesKey("rendering_mode")
        val SENSEI_BIRTHDAY_MONTH = intPreferencesKey("sensei_birthday_month")
        val SENSEI_BIRTHDAY_DAY = intPreferencesKey("sensei_birthday_day")
        val LAST_BIRTHDAY_CLAIM_YEAR = intPreferencesKey("last_birthday_claim_year")
        val LAST_MIKU_ANNIV_CLAIM_YEAR = intPreferencesKey("last_miku_anniv_claim_year")
        val LAST_MIKU_DAY_CLAIM_YEAR = intPreferencesKey("last_miku_day_claim_year")
        val AUTH_METHOD = stringPreferencesKey("auth_method")
        val AUTH_SECRET_HASH = stringPreferencesKey("auth_secret_hash")
        val AUTH_SECRET_SALT = stringPreferencesKey("auth_secret_salt")
        val AUTH_TLS_SUBJECT = stringPreferencesKey("auth_tls_subject")
        val AUTH_TLS_ISSUER = stringPreferencesKey("auth_tls_issuer")
        val AUTH_TLS_FINGERPRINT = stringPreferencesKey("auth_tls_fingerprint")
        val AUTH_TLS_VALID_FROM = stringPreferencesKey("auth_tls_valid_from")
        val AUTH_TLS_VALID_UNTIL = stringPreferencesKey("auth_tls_valid_until")
        val AUTH_TLS_SERIAL = stringPreferencesKey("auth_tls_serial")
        val AUTH_TLS_ORIGIN = stringPreferencesKey("auth_tls_origin")
        val AUTH_TLS_PUBKEY = stringPreferencesKey("auth_tls_pubkey")
        val AUTH_TLS_PEM = stringPreferencesKey("auth_tls_pem")
        val AUTH_CA_PRIMARY_CN = stringPreferencesKey("auth_ca_primary_cn")
        val AUTH_CA_PRIMARY_FP = stringPreferencesKey("auth_ca_primary_fp")
        val AUTH_CA_PRIMARY_PEM = stringPreferencesKey("auth_ca_primary_pem")
        val AUTH_CA_CHAIN1_CN = stringPreferencesKey("auth_ca_chain1_cn")
        val AUTH_CA_CHAIN1_FP = stringPreferencesKey("auth_ca_chain1_fp")
        val AUTH_CA_CHAIN1_PEM = stringPreferencesKey("auth_ca_chain1_pem")
        val AUTH_CA_CHAIN2_CN = stringPreferencesKey("auth_ca_chain2_cn")
        val AUTH_CA_CHAIN2_FP = stringPreferencesKey("auth_ca_chain2_fp")
        val AUTH_CA_CHAIN2_PEM = stringPreferencesKey("auth_ca_chain2_pem")
        val AUTH_CA_CRL_B64 = stringPreferencesKey("auth_ca_crl_b64")
        val AUTH_CA_CRL_NAME = stringPreferencesKey("auth_ca_crl_name")
        val AUTH_FAILED_ATTEMPTS = intPreferencesKey("auth_failed_attempts")
        val AUTH_LOCKOUT_UNTIL_MS = longPreferencesKey("auth_lockout_until_ms")
        val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val LOCKED_APP_PACKAGES = stringPreferencesKey("locked_app_packages")
        val SAVED_KEYCHAIN_CERT_ALIASES = stringPreferencesKey("saved_keychain_cert_aliases")
    }

    val settingsFlow: Flow<LauncherSettingsData> = context.launcherDataStore.data.map { prefs ->
        val pinnedRaw = prefs[Keys.PINNED_PACKAGES] ?: ""
        val pinned = if (pinnedRaw.isBlank()) emptyList() else pinnedRaw.split("|").filter { it.isNotBlank() }
        val memosRaw = prefs[Keys.MEMOS_RAW]
        val memos = if (memosRaw == null) defaultMemos() else decodeMemos(memosRaw)

        val unlockedRaw = prefs[Keys.UNLOCKED_STUDENTS]
        val unlocked = if (unlockedRaw == null) {
            StudentRoster.starterUnlockedIds
        } else {
            (unlockedRaw.split("|").filter { it.isNotBlank() } + "arona").toSet()
        }

        val elephRaw = prefs[Keys.STUDENT_ELEPH]
        val elephMap = if (elephRaw.isNullOrBlank()) emptyMap() else decodeBondMap(elephRaw)

        val bondRaw = prefs[Keys.STUDENT_BOND_XP]
        val bondMap = if (bondRaw == null) {
            mapOf("arona" to 120)
        } else {
            decodeBondMap(bondRaw)
        }

        val strikersRaw = prefs[Keys.FORMATION_STRIKERS]
        val strikers = if (strikersRaw == null) {
            StudentRoster.defaultStrikers
        } else {
            strikersRaw.split("|").let { list -> List(4) { idx -> list.getOrElse(idx) { "" } } }
        }

        val specialsRaw = prefs[Keys.FORMATION_SPECIALS]
        val specials = if (specialsRaw == null) {
            StudentRoster.defaultSpecials
        } else {
            specialsRaw.split("|").let { list -> List(2) { idx -> list.getOrElse(idx) { "" } } }
        }

        val chatsRaw = prefs[Keys.MOMO_CHATS_RAW]
        val chats = if (chatsRaw.isNullOrBlank()) emptyMap() else decodeChats(chatsRaw)

        LauncherSettingsData(
            senseiName = prefs[Keys.SENSEI_NAME] ?: "SENSEI",
            planaDarkMode = prefs[Keys.PLANA_DARK_MODE] ?: false,
            showHudGrid = prefs[Keys.SHOW_HUD_GRID] ?: true,
            aronaSyncXp = prefs[Keys.ARONA_SYNC_XP] ?: 120,
            pinnedPackages = pinned,
            dockSlot0 = prefs[Keys.DOCK_SLOT_0] ?: "",
            dockSlot1 = prefs[Keys.DOCK_SLOT_1] ?: "",
            dockSlot3 = prefs[Keys.DOCK_SLOT_3] ?: "",
            dockSlot4 = prefs[Keys.DOCK_SLOT_4] ?: "",
            memos = memos,
            pyroxenes = prefs[Keys.PYROXENES] ?: 3600,
            eligma = prefs[Keys.ELIGMA] ?: 0,
            recruitmentPoints = prefs[Keys.RECRUIT_POINTS] ?: 0,
            unlockedStudentIds = unlocked,
            studentEleph = elephMap,
            studentBondXp = bondMap,
            formationStrikers = strikers,
            formationSpecials = specials,
            momoChats = chats,
            mikuModeUnlocked = prefs[Keys.MIKU_MODE_UNLOCKED] ?: false,
            mikuModeEnabled = prefs[Keys.MIKU_MODE_ENABLED] ?: false,
            layoutMode = prefs[Keys.DISPLAY_LAYOUT_MODE]?.let { raw ->
                DisplayLayoutMode.entries.firstOrNull { it.name == raw }
            } ?: DisplayLayoutMode.AUTO,
            language = prefs[Keys.APP_LANGUAGE]?.let { raw ->
                AppLanguage.entries.firstOrNull { it.code == raw }
            } ?: AppLanguage.ENGLISH,
            studentNotificationsEnabled = prefs[Keys.STUDENT_NOTIFICATIONS_ENABLED] ?: true,
            renderingMode = prefs[Keys.RENDERING_MODE]?.let { raw ->
                RenderingMode.entries.firstOrNull { it.name == raw }
            } ?: RenderingMode.QUALITY,
            senseiBirthdayMonth = (prefs[Keys.SENSEI_BIRTHDAY_MONTH] ?: 0).coerceIn(0, 12),
            senseiBirthdayDay = (prefs[Keys.SENSEI_BIRTHDAY_DAY] ?: 0).coerceIn(0, 31),
            lastBirthdayClaimYear = prefs[Keys.LAST_BIRTHDAY_CLAIM_YEAR] ?: 0,
            lastMikuAnnivClaimYear = prefs[Keys.LAST_MIKU_ANNIV_CLAIM_YEAR] ?: 0,
            lastMikuDayClaimYear = prefs[Keys.LAST_MIKU_DAY_CLAIM_YEAR] ?: 0,
            authMethod = prefs[Keys.AUTH_METHOD]?.let { raw ->
                AuthMethod.entries.firstOrNull { it.name == raw }
            } ?: AuthMethod.NONE,
            authSecretHash = prefs[Keys.AUTH_SECRET_HASH] ?: "",
            authSecretSalt = prefs[Keys.AUTH_SECRET_SALT] ?: "",
            enrolledTlsCert = EnrolledTlsCertInfo(
                subjectCn = prefs[Keys.AUTH_TLS_SUBJECT] ?: "",
                issuerCn = prefs[Keys.AUTH_TLS_ISSUER] ?: "",
                sha256Fingerprint = prefs[Keys.AUTH_TLS_FINGERPRINT] ?: "",
                validFrom = prefs[Keys.AUTH_TLS_VALID_FROM] ?: "",
                validUntil = prefs[Keys.AUTH_TLS_VALID_UNTIL] ?: "",
                serialHex = prefs[Keys.AUTH_TLS_SERIAL] ?: "",
                origin = prefs[Keys.AUTH_TLS_ORIGIN]?.let { raw ->
                    TlsCertOrigin.entries.firstOrNull { it.name == raw }
                } ?: TlsCertOrigin.INTERNAL,
                publicKeyBase64 = prefs[Keys.AUTH_TLS_PUBKEY] ?: "",
                publicPem = prefs[Keys.AUTH_TLS_PEM] ?: ""
            ),
            enrolledCaBundle = EnrolledCaBundleInfo(
                primaryCaCn = prefs[Keys.AUTH_CA_PRIMARY_CN] ?: "",
                primaryCaFingerprint = prefs[Keys.AUTH_CA_PRIMARY_FP] ?: "",
                primaryCaPem = prefs[Keys.AUTH_CA_PRIMARY_PEM] ?: "",
                chainCa1Cn = prefs[Keys.AUTH_CA_CHAIN1_CN] ?: "",
                chainCa1Fingerprint = prefs[Keys.AUTH_CA_CHAIN1_FP] ?: "",
                chainCa1Pem = prefs[Keys.AUTH_CA_CHAIN1_PEM] ?: "",
                chainCa2Cn = prefs[Keys.AUTH_CA_CHAIN2_CN] ?: "",
                chainCa2Fingerprint = prefs[Keys.AUTH_CA_CHAIN2_FP] ?: "",
                chainCa2Pem = prefs[Keys.AUTH_CA_CHAIN2_PEM] ?: "",
                offlineCrlBase64 = prefs[Keys.AUTH_CA_CRL_B64] ?: "",
                offlineCrlName = prefs[Keys.AUTH_CA_CRL_NAME] ?: ""
            ),
            authFailedAttempts = prefs[Keys.AUTH_FAILED_ATTEMPTS] ?: 0,
            authLockoutUntilMs = prefs[Keys.AUTH_LOCKOUT_UNTIL_MS] ?: 0L,
            appLockEnabled = prefs[Keys.APP_LOCK_ENABLED] ?: true,
            lockedAppPackages = prefs[Keys.LOCKED_APP_PACKAGES]
                ?.split("|")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: emptySet(),
            savedKeyChainCertAliases = prefs[Keys.SAVED_KEYCHAIN_CERT_ALIASES]
                ?.split("|")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: emptySet()
        )
    }

    suspend fun setSenseiName(name: String) {
        val clean = name.trim().take(18).ifBlank { "SENSEI" }
        context.launcherDataStore.edit { it[Keys.SENSEI_NAME] = clean }
    }

    suspend fun setPlanaDarkMode(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.PLANA_DARK_MODE] = enabled }
    }

    suspend fun setShowHudGrid(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_HUD_GRID] = enabled }
    }

    suspend fun unlockMikuMode() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.MIKU_MODE_UNLOCKED] = true
            val current = prefs[Keys.ARONA_SYNC_XP] ?: 120
            prefs[Keys.ARONA_SYNC_XP] = (current + 39).coerceAtMost(99999)
        }
    }

    suspend fun setMikuModeEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.MIKU_MODE_ENABLED] = enabled }
    }

    suspend fun setLayoutMode(mode: DisplayLayoutMode) {
        context.launcherDataStore.edit { it[Keys.DISPLAY_LAYOUT_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.launcherDataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setStudentNotificationsEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.STUDENT_NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setRenderingMode(mode: RenderingMode) {
        context.launcherDataStore.edit { it[Keys.RENDERING_MODE] = mode.name }
    }

    suspend fun setSenseiBirthday(month: Int, day: Int) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SENSEI_BIRTHDAY_MONTH] = month.coerceIn(0, 12)
            prefs[Keys.SENSEI_BIRTHDAY_DAY] = day.coerceIn(0, 31)
        }
    }

    suspend fun claimBirthdayGift(year: Int, pyroxeneBonus: Int, syncXpBonus: Int): Boolean {
        var claimed = false
        context.launcherDataStore.edit { prefs ->
            if ((prefs[Keys.LAST_BIRTHDAY_CLAIM_YEAR] ?: 0) >= year) return@edit
            prefs[Keys.LAST_BIRTHDAY_CLAIM_YEAR] = year
            prefs[Keys.PYROXENES] = ((prefs[Keys.PYROXENES] ?: 3600) + pyroxeneBonus).coerceAtMost(999999)
            prefs[Keys.ARONA_SYNC_XP] = ((prefs[Keys.ARONA_SYNC_XP] ?: 120) + syncXpBonus).coerceAtMost(99999)
            claimed = true
        }
        return claimed
    }

    suspend fun claimMikuAnniversaryGift(year: Int, pyroxeneBonus: Int, syncXpBonus: Int): Boolean {
        var claimed = false
        context.launcherDataStore.edit { prefs ->
            if ((prefs[Keys.LAST_MIKU_ANNIV_CLAIM_YEAR] ?: 0) >= year) return@edit
            prefs[Keys.LAST_MIKU_ANNIV_CLAIM_YEAR] = year
            prefs[Keys.PYROXENES] = ((prefs[Keys.PYROXENES] ?: 3600) + pyroxeneBonus).coerceAtMost(999999)
            prefs[Keys.ARONA_SYNC_XP] = ((prefs[Keys.ARONA_SYNC_XP] ?: 120) + syncXpBonus).coerceAtMost(99999)
            claimed = true
        }
        return claimed
    }

    suspend fun claimMikuDayGift(year: Int, pyroxeneBonus: Int, syncXpBonus: Int): Boolean {
        var claimed = false
        context.launcherDataStore.edit { prefs ->
            if ((prefs[Keys.LAST_MIKU_DAY_CLAIM_YEAR] ?: 0) >= year) return@edit
            prefs[Keys.LAST_MIKU_DAY_CLAIM_YEAR] = year
            prefs[Keys.PYROXENES] = ((prefs[Keys.PYROXENES] ?: 3600) + pyroxeneBonus).coerceAtMost(999999)
            prefs[Keys.ARONA_SYNC_XP] = ((prefs[Keys.ARONA_SYNC_XP] ?: 120) + syncXpBonus).coerceAtMost(99999)
            claimed = true
        }
        return claimed
    }

    suspend fun setAuthMethod(method: AuthMethod) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTH_METHOD] = method.name
            prefs[Keys.AUTH_FAILED_ATTEMPTS] = 0
            prefs[Keys.AUTH_LOCKOUT_UNTIL_MS] = 0L
        }
    }

    suspend fun saveHashedCredential(method: AuthMethod, hashBase64: String, saltBase64: String) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTH_METHOD] = method.name
            prefs[Keys.AUTH_SECRET_HASH] = hashBase64
            prefs[Keys.AUTH_SECRET_SALT] = saltBase64
            prefs[Keys.AUTH_FAILED_ATTEMPTS] = 0
            prefs[Keys.AUTH_LOCKOUT_UNTIL_MS] = 0L
        }
    }

    suspend fun saveEnrolledTlsCert(info: EnrolledTlsCertInfo) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTH_METHOD] = AuthMethod.TLS_CERT.name
            prefs[Keys.AUTH_TLS_SUBJECT] = info.subjectCn
            prefs[Keys.AUTH_TLS_ISSUER] = info.issuerCn
            prefs[Keys.AUTH_TLS_FINGERPRINT] = info.sha256Fingerprint
            prefs[Keys.AUTH_TLS_VALID_FROM] = info.validFrom
            prefs[Keys.AUTH_TLS_VALID_UNTIL] = info.validUntil
            prefs[Keys.AUTH_TLS_SERIAL] = info.serialHex
            prefs[Keys.AUTH_TLS_ORIGIN] = info.origin.name
            prefs[Keys.AUTH_TLS_PUBKEY] = info.publicKeyBase64
            prefs[Keys.AUTH_TLS_PEM] = info.publicPem
            prefs[Keys.AUTH_FAILED_ATTEMPTS] = 0
            prefs[Keys.AUTH_LOCKOUT_UNTIL_MS] = 0L
        }
    }

    suspend fun saveEnrolledCaBundle(bundle: EnrolledCaBundleInfo) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTH_CA_PRIMARY_CN] = bundle.primaryCaCn
            prefs[Keys.AUTH_CA_PRIMARY_FP] = bundle.primaryCaFingerprint
            prefs[Keys.AUTH_CA_PRIMARY_PEM] = bundle.primaryCaPem
            prefs[Keys.AUTH_CA_CHAIN1_CN] = bundle.chainCa1Cn
            prefs[Keys.AUTH_CA_CHAIN1_FP] = bundle.chainCa1Fingerprint
            prefs[Keys.AUTH_CA_CHAIN1_PEM] = bundle.chainCa1Pem
            prefs[Keys.AUTH_CA_CHAIN2_CN] = bundle.chainCa2Cn
            prefs[Keys.AUTH_CA_CHAIN2_FP] = bundle.chainCa2Fingerprint
            prefs[Keys.AUTH_CA_CHAIN2_PEM] = bundle.chainCa2Pem
            prefs[Keys.AUTH_CA_CRL_B64] = bundle.offlineCrlBase64
            prefs[Keys.AUTH_CA_CRL_NAME] = bundle.offlineCrlName
        }
    }

    suspend fun clearAuthCredential() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTH_METHOD] = AuthMethod.NONE.name
            prefs.remove(Keys.AUTH_SECRET_HASH)
            prefs.remove(Keys.AUTH_SECRET_SALT)
            prefs.remove(Keys.AUTH_TLS_SUBJECT)
            prefs.remove(Keys.AUTH_TLS_ISSUER)
            prefs.remove(Keys.AUTH_TLS_FINGERPRINT)
            prefs.remove(Keys.AUTH_TLS_VALID_FROM)
            prefs.remove(Keys.AUTH_TLS_VALID_UNTIL)
            prefs.remove(Keys.AUTH_TLS_SERIAL)
            prefs.remove(Keys.AUTH_TLS_ORIGIN)
            prefs.remove(Keys.AUTH_TLS_PUBKEY)
            prefs.remove(Keys.AUTH_TLS_PEM)
            prefs.remove(Keys.AUTH_CA_PRIMARY_CN)
            prefs.remove(Keys.AUTH_CA_PRIMARY_FP)
            prefs.remove(Keys.AUTH_CA_PRIMARY_PEM)
            prefs.remove(Keys.AUTH_CA_CHAIN1_CN)
            prefs.remove(Keys.AUTH_CA_CHAIN1_FP)
            prefs.remove(Keys.AUTH_CA_CHAIN1_PEM)
            prefs.remove(Keys.AUTH_CA_CHAIN2_CN)
            prefs.remove(Keys.AUTH_CA_CHAIN2_FP)
            prefs.remove(Keys.AUTH_CA_CHAIN2_PEM)
            prefs.remove(Keys.AUTH_CA_CRL_B64)
            prefs.remove(Keys.AUTH_CA_CRL_NAME)
            prefs[Keys.AUTH_FAILED_ATTEMPTS] = 0
            prefs[Keys.AUTH_LOCKOUT_UNTIL_MS] = 0L
        }
    }

    suspend fun recordAuthFailure(failedAttempts: Int, lockoutUntilMs: Long) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTH_FAILED_ATTEMPTS] = failedAttempts.coerceAtLeast(0)
            prefs[Keys.AUTH_LOCKOUT_UNTIL_MS] = lockoutUntilMs.coerceAtLeast(0L)
        }
    }

    suspend fun resetAuthFailures() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.AUTH_FAILED_ATTEMPTS] = 0
            prefs[Keys.AUTH_LOCKOUT_UNTIL_MS] = 0L
        }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.APP_LOCK_ENABLED] = enabled
        }
    }

    suspend fun setLockedAppPackages(packages: Set<String>) {
        context.launcherDataStore.edit { prefs ->
            val cleaned = packages.map { it.trim() }.filter { it.isNotBlank() }.distinct().sorted()
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.LOCKED_APP_PACKAGES)
            } else {
                prefs[Keys.LOCKED_APP_PACKAGES] = cleaned.joinToString("|")
            }
        }
    }

    suspend fun setSavedKeyChainCertAliases(aliases: Set<String>) {
        context.launcherDataStore.edit { prefs ->
            val cleaned = aliases.map { it.trim() }.filter { it.isNotBlank() && '|' !in it }.distinct().sorted()
            if (cleaned.isEmpty()) {
                prefs.remove(Keys.SAVED_KEYCHAIN_CERT_ALIASES)
            } else {
                prefs[Keys.SAVED_KEYCHAIN_CERT_ALIASES] = cleaned.joinToString("|")
            }
        }
    }

    suspend fun addSyncXp(delta: Int) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.ARONA_SYNC_XP] ?: 120
            prefs[Keys.ARONA_SYNC_XP] = (current + delta).coerceAtMost(99999)
        }
    }

    suspend fun setPinnedPackages(packages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PINNED_PACKAGES] = packages.distinct().take(8).joinToString("|")
        }
    }

    suspend fun setDockSlot(slotIndex: Int, packageName: String) {
        context.launcherDataStore.edit { prefs ->
            when (slotIndex) {
                0 -> prefs[Keys.DOCK_SLOT_0] = packageName
                1 -> prefs[Keys.DOCK_SLOT_1] = packageName
                3 -> prefs[Keys.DOCK_SLOT_3] = packageName
                4 -> prefs[Keys.DOCK_SLOT_4] = packageName
            }
        }
    }

    suspend fun saveMemos(memos: List<SenseiMemo>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.MEMOS_RAW] = encodeMemos(memos)
        }
    }

    suspend fun updateGachaState(
        pyroxenes: Int,
        eligma: Int,
        recruitmentPoints: Int,
        unlockedIds: Set<String>,
        elephDeltas: Map<String, Int> = emptyMap()
    ) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PYROXENES] = pyroxenes.coerceAtLeast(0)
            prefs[Keys.ELIGMA] = eligma.coerceAtLeast(0)
            prefs[Keys.RECRUIT_POINTS] = recruitmentPoints.coerceAtLeast(0)
            prefs[Keys.UNLOCKED_STUDENTS] = (unlockedIds + "arona").joinToString("|")
            if (elephDeltas.isNotEmpty()) {
                val currentEleph = decodeBondMap(prefs[Keys.STUDENT_ELEPH].orEmpty()).toMutableMap()
                elephDeltas.forEach { (studentId, delta) ->
                    if (delta != 0) {
                        currentEleph[studentId] = ((currentEleph[studentId] ?: 0) + delta).coerceIn(0, 99999)
                    }
                }
                prefs[Keys.STUDENT_ELEPH] = encodeBondMap(currentEleph)
            }
        }
    }

    suspend fun exchangeEligmaForEleph(
        studentId: String,
        amount: Int,
        eligmaCost: Int
    ): Boolean {
        if (amount <= 0 || eligmaCost < 0) return false
        var succeeded = false
        context.launcherDataStore.edit { prefs ->
            val currentEligma = prefs[Keys.ELIGMA] ?: 0
            if (currentEligma < eligmaCost) return@edit
            prefs[Keys.ELIGMA] = currentEligma - eligmaCost
            val currentEleph = decodeBondMap(prefs[Keys.STUDENT_ELEPH].orEmpty()).toMutableMap()
            currentEleph[studentId] = ((currentEleph[studentId] ?: 0) + amount).coerceAtMost(99999)
            prefs[Keys.STUDENT_ELEPH] = encodeBondMap(currentEleph)
            succeeded = true
        }
        return succeeded
    }

    suspend fun unlockStudentWithEleph(
        studentId: String,
        elephCost: Int
    ): Boolean {
        if (elephCost <= 0) return false
        var succeeded = false
        context.launcherDataStore.edit { prefs ->
            val unlockedRaw = prefs[Keys.UNLOCKED_STUDENTS]
            val unlocked = if (unlockedRaw == null) {
                StudentRoster.starterUnlockedIds.toMutableSet()
            } else {
                (unlockedRaw.split("|").filter { it.isNotBlank() } + "arona").toMutableSet()
            }
            if (studentId in unlocked) return@edit
            val currentEleph = decodeBondMap(prefs[Keys.STUDENT_ELEPH].orEmpty()).toMutableMap()
            val owned = currentEleph[studentId] ?: 0
            if (owned < elephCost) return@edit
            currentEleph[studentId] = owned - elephCost
            unlocked.add(studentId)
            prefs[Keys.STUDENT_ELEPH] = encodeBondMap(currentEleph)
            prefs[Keys.UNLOCKED_STUDENTS] = unlocked.joinToString("|")
            succeeded = true
        }
        return succeeded
    }

    suspend fun addPyroxenes(amount: Int) {
        context.launcherDataStore.edit { prefs ->
            val current = prefs[Keys.PYROXENES] ?: 3600
            prefs[Keys.PYROXENES] = (current + amount).coerceAtMost(999999)
        }
    }

    suspend fun saveFormation(strikers: List<String>, specials: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.FORMATION_STRIKERS] = List(4) { strikers.getOrElse(it) { "" } }.joinToString("|")
            prefs[Keys.FORMATION_SPECIALS] = List(2) { specials.getOrElse(it) { "" } }.joinToString("|")
        }
    }

    suspend fun addStudentBondXp(studentId: String, delta: Int) {
        context.launcherDataStore.edit { prefs ->
            val raw = prefs[Keys.STUDENT_BOND_XP]
            val currentMap = if (raw == null) {
                mutableMapOf("arona" to 120)
            } else {
                decodeBondMap(raw).toMutableMap()
            }
            currentMap[studentId] = ((currentMap[studentId] ?: 0) + delta).coerceAtMost(99999)
            prefs[Keys.STUDENT_BOND_XP] = encodeBondMap(currentMap)
        }
    }

    suspend fun saveMomoChats(chats: Map<String, List<MomoChatMessage>>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.MOMO_CHATS_RAW] = encodeChats(chats)
        }
    }

    suspend fun restoreMomoChatsAndBonds(
        chats: Map<String, List<MomoChatMessage>>,
        bondXp: Map<String, Int>,
        replaceExisting: Boolean
    ) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.MOMO_CHATS_RAW] = encodeChats(chats)
            if (bondXp.isNotEmpty()) {
                val targetBonds = if (replaceExisting) {
                    bondXp.mapValues { it.value.coerceIn(0, 99999) }.toMutableMap()
                } else {
                    val existing = decodeBondMap(prefs[Keys.STUDENT_BOND_XP].orEmpty()).toMutableMap()
                    bondXp.forEach { (id, xp) ->
                        val clamped = xp.coerceIn(0, 99999)
                        existing[id] = maxOf(existing[id] ?: 0, clamped)
                    }
                    existing
                }
                prefs[Keys.STUDENT_BOND_XP] = encodeBondMap(targetBonds)
            }
        }
    }

    suspend fun appendMomoMessage(
        studentId: String,
        message: MomoChatMessage,
        introMessageIfEmpty: MomoChatMessage? = null
    ) {
        context.launcherDataStore.edit { prefs ->
            val currentMap = decodeChats(prefs[Keys.MOMO_CHATS_RAW].orEmpty()).toMutableMap()
            val existing = currentMap[studentId].orEmpty()
            val base = if (existing.isEmpty() && introMessageIfEmpty != null) {
                listOf(introMessageIfEmpty)
            } else {
                existing
            }
            if (base.none { it.id == message.id }) {
                currentMap[studentId] = (base + message).takeLast(60)
            }
            prefs[Keys.MOMO_CHATS_RAW] = encodeChats(currentMap)
        }
    }

    private fun encodeMemos(memos: List<SenseiMemo>): String =
        memos.joinToString("\n") { memo ->
            listOf(
                sanitize(memo.id),
                sanitize(memo.title),
                sanitize(memo.note),
                sanitize(memo.tag),
                memo.isDone.toString()
            ).joinToString("\t")
        }

    private fun decodeMemos(raw: String): List<SenseiMemo> {
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size >= 5) {
                SenseiMemo(
                    id = parts[0],
                    title = parts[1],
                    note = parts[2],
                    tag = parts[3],
                    isDone = parts[4].toBooleanStrictOrNull() ?: false
                )
            } else null
        }
    }

    private fun encodeBondMap(map: Map<String, Int>): String =
        map.entries.joinToString("|") { "${sanitize(it.key)}=${it.value}" }

    private fun decodeBondMap(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split("|").mapNotNull { entry ->
            val idx = entry.indexOf('=')
            if (idx > 0) {
                val key = entry.substring(0, idx)
                val value = entry.substring(idx + 1).toIntOrNull() ?: 0
                key to value
            } else null
        }.toMap()
    }

    private fun encodeChats(chats: Map<String, List<MomoChatMessage>>): String =
        chats.values.flatMap { it.takeLast(60) }.joinToString("\n") { msg ->
            listOf(
                sanitize(msg.id),
                sanitize(msg.studentId),
                msg.isFromSensei.toString(),
                sanitize(msg.text),
                sanitize(msg.timestamp)
            ).joinToString("\t")
        }

    private fun decodeChats(raw: String): Map<String, List<MomoChatMessage>> {
        if (raw.isBlank()) return emptyMap()
        val messages = raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t")
            if (parts.size >= 5) {
                MomoChatMessage(
                    id = parts[0],
                    studentId = parts[1],
                    isFromSensei = parts[2].toBooleanStrictOrNull() ?: false,
                    text = parts[3],
                    timestamp = parts[4]
                )
            } else null
        }
        return messages.groupBy { it.studentId }
    }

    private fun sanitize(value: String): String =
        value.replace("\t", " ").replace("\n", " ").trim()
}
