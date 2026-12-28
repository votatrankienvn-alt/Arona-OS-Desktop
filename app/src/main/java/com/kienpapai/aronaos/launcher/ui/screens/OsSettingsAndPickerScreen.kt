package com.kienpapai.aronaos.launcher.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kienpapai.aronaos.launcher.R
import com.kienpapai.aronaos.launcher.data.CrlCheckStatus
import com.kienpapai.aronaos.launcher.data.MomoNotificationHelper
import com.kienpapai.aronaos.launcher.data.TlsCertificateRepository
import com.kienpapai.aronaos.launcher.data.TlsCheckState
import com.kienpapai.aronaos.launcher.data.UserCertificateEntry
import com.kienpapai.aronaos.launcher.model.AppLanguage
import com.kienpapai.aronaos.launcher.model.AppPickerRequest
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.DisplayLayoutMode
import com.kienpapai.aronaos.launcher.model.DockSlotTarget
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.RenderingMode
import com.kienpapai.aronaos.launcher.model.SpecialDates
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.AppLockSettingsCard
import com.kienpapai.aronaos.launcher.ui.components.CaSignInBundleCard
import com.kienpapai.aronaos.launcher.ui.components.ChatBackupSettingsCard
import com.kienpapai.aronaos.launcher.ui.components.CrlCheckControls
import com.kienpapai.aronaos.launcher.ui.components.SchaleOverlayHeader
import com.kienpapai.aronaos.launcher.ui.components.SecurityAuthSettingsCard
import com.kienpapai.aronaos.launcher.ui.components.UserCertificatesCard
import com.kienpapai.aronaos.launcher.ui.components.readBoundedCrlBytes
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun OsSettingsScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onUpdateSenseiName: (String) -> Unit,
    onTogglePlanaDarkMode: (Boolean) -> Unit,
    onToggleHudGrid: (Boolean) -> Unit,
    onToggleMikuMode: (Boolean) -> Unit,
    onSelectLayoutMode: (DisplayLayoutMode) -> Unit,
    onSelectRenderingMode: (RenderingMode) -> Unit,
    onSetSenseiBirthday: (Int, Int) -> Unit,
    onClearSenseiBirthday: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleStudentNotifications: (Boolean) -> Unit,
    onNotificationsPermissionDenied: () -> Unit,
    onRefreshNotificationPermission: () -> Unit,
    onTapOsInfo: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenAndroidSettings: () -> Unit,
    onVerifyTlsCertificate: () -> Unit,
    onSelectAuthMethod: (AuthMethod) -> Unit,
    onEnrollPattern: (List<Int>) -> Unit,
    onEnrollPin: (String) -> Unit,
    onEnrollPassword: (String) -> Unit,
    onGenerateInternalTlsCert: (String) -> Unit,
    onImportExternalTlsCert: (bytes: ByteArray, fileName: String?, password: String?, onPasswordNeeded: () -> Unit) -> Unit,
    onClearAuthCredential: () -> Unit,
    onLockNow: () -> Unit,
    onSuppressAutoLock: () -> Unit,
    onToggleAppLockEnabled: (Boolean) -> Unit,
    onSetLockedAppPackages: (Set<String>) -> Unit,
    onClearLockedApps: () -> Unit,
    onBuildChatBackupJson: () -> String = { "" },
    onImportChatBackup: (bytes: ByteArray, replaceExisting: Boolean) -> Unit = { _, _ -> },
    onRefreshUserCerts: () -> Unit = {},
    onKeyChainAliasSelected: (String) -> Unit = {},
    onRemoveKeyChainAlias: (String) -> Unit = {},
    onCheckLiveTlsCrl: () -> Unit = {},
    onCheckLiveTlsCrlFile: (ByteArray, String) -> Unit = { _, _ -> },
    onCheckUserCertCrl: (UserCertificateEntry) -> Unit = {},
    onCheckUserCertCrlFile: (UserCertificateEntry, ByteArray, String) -> Unit = { _, _, _ -> },
    onEnrollCaSlot: (slot: Int, bytes: ByteArray, fileName: String?, password: String?, onPasswordNeeded: () -> Unit) -> Unit = { _, _, _, _, _ -> },
    onEnrollCaOfflineCrl: (bytes: ByteArray, fileName: String) -> Unit = { _, _ -> },
    onClearCaBundle: () -> Unit = {},
    onTestCaPipeline: () -> Unit = {},
    onShowToast: (String) -> Unit,
    onCustomizeDockSlot: (DockSlotTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var nameInput by remember(state.settings.senseiName) { mutableStateOf(state.settings.senseiName) }
    var showBirthdayPicker by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SchaleOverlayHeader(
            title = strings.settingsHeaderTitle,
            subtitle = strings.settingsHeaderSub,
            onBack = onBack
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(14.dp)
        ) {
            val isTwoPaneTablet = resolveIsTabletDeck(state.settings.layoutMode, maxWidth) && maxWidth >= 640.dp

            if (isTwoPaneTablet) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.48f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DefaultLauncherCard(
                            isDefaultLauncher = state.telemetry.isDefaultLauncher,
                            onSetDefaultLauncher = onSetDefaultLauncher
                        )
                        SenseiRegistrationCard(
                            syncLevel = state.syncLevel,
                            nameInput = nameInput,
                            birthdayMonth = state.settings.senseiBirthdayMonth,
                            birthdayDay = state.settings.senseiBirthdayDay,
                            onNameChange = { nameInput = it },
                            onSave = { onUpdateSenseiName(nameInput) },
                            onOpenBirthdayPicker = { showBirthdayPicker = true },
                            onClearBirthday = onClearSenseiBirthday
                        )
                        SecurityAuthSettingsCard(
                            authMethod = state.settings.authMethod,
                            hasHashedCredential = state.settings.authSecretHash.isNotBlank(),
                            enrolledTlsCert = state.settings.enrolledTlsCert,
                            senseiName = state.settings.senseiName,
                            onSelectAuthMethod = onSelectAuthMethod,
                            onEnrollPattern = onEnrollPattern,
                            onEnrollPin = onEnrollPin,
                            onEnrollPassword = onEnrollPassword,
                            onGenerateInternalTlsCert = onGenerateInternalTlsCert,
                            onImportExternalTlsCert = onImportExternalTlsCert,
                            onClearAuthCredential = onClearAuthCredential,
                            onLockNow = onLockNow,
                            onSuppressAutoLock = onSuppressAutoLock,
                            onShowToast = onShowToast
                        )
                        CaSignInBundleCard(
                            caBundle = state.settings.enrolledCaBundle,
                            progress = state.caVerifyProgress,
                            onEnrollCaSlot = onEnrollCaSlot,
                            onEnrollOfflineCrl = onEnrollCaOfflineCrl,
                            onClearCaBundle = onClearCaBundle,
                            onTestPipeline = onTestCaPipeline,
                            onSuppressAutoLock = onSuppressAutoLock,
                            onShowToast = onShowToast
                        )
                        AppLockSettingsCard(
                            appLockEnabled = state.settings.appLockEnabled,
                            authMethod = state.settings.authMethod,
                            lockedAppPackages = state.settings.lockedAppPackages,
                            installedApps = state.installedApps,
                            onToggleAppLockEnabled = onToggleAppLockEnabled,
                            onSetLockedAppPackages = onSetLockedAppPackages,
                            onClearLockedApps = onClearLockedApps
                        )
                        TlsSecurityCard(
                            tlsCheckState = state.tlsCheckState,
                            crlStatus = state.tlsCrlStatus,
                            onVerifyTlsCertificate = onVerifyTlsCertificate,
                            onCheckLiveTlsCrl = onCheckLiveTlsCrl,
                            onCheckLiveTlsCrlFile = onCheckLiveTlsCrlFile,
                            onSuppressAutoLock = onSuppressAutoLock,
                            onShowToast = onShowToast
                        )
                        UserCertificatesCard(
                            userCaCerts = state.userCaCerts,
                            appVpnCerts = state.appVpnCerts,
                            userCertCrlStatuses = state.userCertCrlStatuses,
                            isScanning = state.isScanningUserCerts,
                            scanError = state.userCertScanError,
                            onRefreshUserCerts = onRefreshUserCerts,
                            onKeyChainAliasSelected = onKeyChainAliasSelected,
                            onRemoveKeyChainAlias = onRemoveKeyChainAlias,
                            onCheckUserCertCrl = onCheckUserCertCrl,
                            onCheckUserCertCrlFile = onCheckUserCertCrlFile,
                            onSuppressAutoLock = onSuppressAutoLock,
                            onShowToast = onShowToast
                        )
                        ChatBackupSettingsCard(
                            momoChats = state.settings.momoChats,
                            lastBackupStatus = state.chatBackupStatus,
                            onBuildBackupJson = onBuildChatBackupJson,
                            onImportBackupBytes = onImportChatBackup,
                            onSuppressAutoLock = onSuppressAutoLock,
                            onShowToast = onShowToast
                        )
                        HardwareDiagnosticsCard(
                            state = state,
                            isTabletDeck = true,
                            onTapOsInfo = onTapOsInfo,
                            onOpenAndroidSettings = onOpenAndroidSettings
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.52f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DisplayInterfaceCard(
                            planaDarkMode = state.settings.planaDarkMode,
                            showHudGrid = state.settings.showHudGrid,
                            layoutMode = state.settings.layoutMode,
                            renderingMode = state.settings.renderingMode,
                            language = state.settings.language,
                            studentNotificationsEnabled = state.settings.studentNotificationsEnabled,
                            notificationsPermissionGranted = state.notificationsPermissionGranted,
                            mikuModeUnlocked = state.settings.mikuModeUnlocked,
                            mikuModeEnabled = state.settings.mikuModeEnabled,
                            onTogglePlanaDarkMode = onTogglePlanaDarkMode,
                            onToggleHudGrid = onToggleHudGrid,
                            onSelectLayoutMode = onSelectLayoutMode,
                            onSelectRenderingMode = onSelectRenderingMode,
                            onSelectLanguage = onSelectLanguage,
                            onToggleStudentNotifications = onToggleStudentNotifications,
                            onNotificationsPermissionDenied = onNotificationsPermissionDenied,
                            onRefreshNotificationPermission = onRefreshNotificationPermission,
                            onToggleMikuMode = onToggleMikuMode
                        )
                        BottomDockBindingsCard(
                            dockSlots = state.dockSlots,
                            onCustomizeDockSlot = onCustomizeDockSlot
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .align(Alignment.Center)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DefaultLauncherCard(
                        isDefaultLauncher = state.telemetry.isDefaultLauncher,
                        onSetDefaultLauncher = onSetDefaultLauncher
                    )
                    SenseiRegistrationCard(
                        syncLevel = state.syncLevel,
                        nameInput = nameInput,
                        birthdayMonth = state.settings.senseiBirthdayMonth,
                        birthdayDay = state.settings.senseiBirthdayDay,
                        onNameChange = { nameInput = it },
                        onSave = { onUpdateSenseiName(nameInput) },
                        onOpenBirthdayPicker = { showBirthdayPicker = true },
                        onClearBirthday = onClearSenseiBirthday
                    )
                    DisplayInterfaceCard(
                        planaDarkMode = state.settings.planaDarkMode,
                        showHudGrid = state.settings.showHudGrid,
                        layoutMode = state.settings.layoutMode,
                        renderingMode = state.settings.renderingMode,
                        language = state.settings.language,
                        studentNotificationsEnabled = state.settings.studentNotificationsEnabled,
                        notificationsPermissionGranted = state.notificationsPermissionGranted,
                        mikuModeUnlocked = state.settings.mikuModeUnlocked,
                        mikuModeEnabled = state.settings.mikuModeEnabled,
                        onTogglePlanaDarkMode = onTogglePlanaDarkMode,
                        onToggleHudGrid = onToggleHudGrid,
                        onSelectLayoutMode = onSelectLayoutMode,
                        onSelectRenderingMode = onSelectRenderingMode,
                        onSelectLanguage = onSelectLanguage,
                        onToggleStudentNotifications = onToggleStudentNotifications,
                        onNotificationsPermissionDenied = onNotificationsPermissionDenied,
                        onRefreshNotificationPermission = onRefreshNotificationPermission,
                        onToggleMikuMode = onToggleMikuMode
                    )
                    BottomDockBindingsCard(
                        dockSlots = state.dockSlots,
                        onCustomizeDockSlot = onCustomizeDockSlot
                    )
                    SecurityAuthSettingsCard(
                        authMethod = state.settings.authMethod,
                        hasHashedCredential = state.settings.authSecretHash.isNotBlank(),
                        enrolledTlsCert = state.settings.enrolledTlsCert,
                        senseiName = state.settings.senseiName,
                        onSelectAuthMethod = onSelectAuthMethod,
                        onEnrollPattern = onEnrollPattern,
                        onEnrollPin = onEnrollPin,
                        onEnrollPassword = onEnrollPassword,
                        onGenerateInternalTlsCert = onGenerateInternalTlsCert,
                        onImportExternalTlsCert = onImportExternalTlsCert,
                        onClearAuthCredential = onClearAuthCredential,
                        onLockNow = onLockNow,
                        onSuppressAutoLock = onSuppressAutoLock,
                        onShowToast = onShowToast
                    )
                    CaSignInBundleCard(
                        caBundle = state.settings.enrolledCaBundle,
                        progress = state.caVerifyProgress,
                        onEnrollCaSlot = onEnrollCaSlot,
                        onEnrollOfflineCrl = onEnrollCaOfflineCrl,
                        onClearCaBundle = onClearCaBundle,
                        onTestPipeline = onTestCaPipeline,
                        onSuppressAutoLock = onSuppressAutoLock,
                        onShowToast = onShowToast
                    )
                    AppLockSettingsCard(
                        appLockEnabled = state.settings.appLockEnabled,
                        authMethod = state.settings.authMethod,
                        lockedAppPackages = state.settings.lockedAppPackages,
                        installedApps = state.installedApps,
                        onToggleAppLockEnabled = onToggleAppLockEnabled,
                        onSetLockedAppPackages = onSetLockedAppPackages,
                        onClearLockedApps = onClearLockedApps
                    )
                    TlsSecurityCard(
                        tlsCheckState = state.tlsCheckState,
                        crlStatus = state.tlsCrlStatus,
                        onVerifyTlsCertificate = onVerifyTlsCertificate,
                        onCheckLiveTlsCrl = onCheckLiveTlsCrl,
                        onCheckLiveTlsCrlFile = onCheckLiveTlsCrlFile,
                        onSuppressAutoLock = onSuppressAutoLock,
                        onShowToast = onShowToast
                    )
                    UserCertificatesCard(
                        userCaCerts = state.userCaCerts,
                        appVpnCerts = state.appVpnCerts,
                        userCertCrlStatuses = state.userCertCrlStatuses,
                        isScanning = state.isScanningUserCerts,
                        scanError = state.userCertScanError,
                        onRefreshUserCerts = onRefreshUserCerts,
                        onKeyChainAliasSelected = onKeyChainAliasSelected,
                        onRemoveKeyChainAlias = onRemoveKeyChainAlias,
                        onCheckUserCertCrl = onCheckUserCertCrl,
                        onCheckUserCertCrlFile = onCheckUserCertCrlFile,
                        onSuppressAutoLock = onSuppressAutoLock,
                        onShowToast = onShowToast
                    )
                    ChatBackupSettingsCard(
                        momoChats = state.settings.momoChats,
                        lastBackupStatus = state.chatBackupStatus,
                        onBuildBackupJson = onBuildChatBackupJson,
                        onImportBackupBytes = onImportChatBackup,
                        onSuppressAutoLock = onSuppressAutoLock,
                        onShowToast = onShowToast
                    )
                    HardwareDiagnosticsCard(
                        state = state,
                        isTabletDeck = false,
                        onTapOsInfo = onTapOsInfo,
                        onOpenAndroidSettings = onOpenAndroidSettings
                    )
                }
            }
        }
    }

    if (showBirthdayPicker) {
        BirthdayPickerDialog(
            initialMonth = state.settings.senseiBirthdayMonth,
            initialDay = state.settings.senseiBirthdayDay,
            onSave = { month, day ->
                onSetSenseiBirthday(month, day)
                showBirthdayPicker = false
            },
            onDismiss = { showBirthdayPicker = false }
        )
    }
}

@Composable
private fun DefaultLauncherCard(
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            1.5.dp,
            if (isDefaultLauncher) palette.hudSuccess else palette.hudAccent
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isDefaultLauncher) Icons.Default.CheckCircle else Icons.Default.Home,
                    contentDescription = null,
                    tint = if (isDefaultLauncher) palette.hudSuccess else palette.hudAccentDeep
                )
                Text(
                    text = if (isDefaultLauncher) strings.homeLauncherActiveTitle else strings.homeLauncherTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
            }
            Text(
                text = if (isDefaultLauncher) strings.homeLauncherActiveDesc else strings.homeLauncherInactiveDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Button(
                onClick = onSetDefaultLauncher,
                shape = SlantedPanelShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.hudAccentDeep,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("set_default_launcher_button")
            ) {
                Text(strings.setDefaultLauncherBtn)
            }
        }
    }
}

@Composable
private fun SenseiRegistrationCard(
    syncLevel: Int,
    nameInput: String,
    birthdayMonth: Int,
    birthdayDay: Int,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onOpenBirthdayPicker: () -> Unit,
    onClearBirthday: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val isVi = strings.language == AppLanguage.VIETNAMESE
    val hasBirthday = birthdayMonth in 1..12 && birthdayDay in 1..31
    val sharesMikuAnniv = SpecialDates.isMikuAnniversary(birthdayMonth, birthdayDay)
    val sharesMikuDay = SpecialDates.isMikuDay(birthdayMonth, birthdayDay)
    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${strings.senseiRegHeader} // SYNC LV.$syncLevel",
                style = MaterialTheme.typography.labelLarge,
                color = palette.hudAccentDeep
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { onNameChange(it.take(18)) },
                    label = { Text(strings.senseiCallsignLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("sensei_name_input")
                )
                Button(
                    onClick = onSave,
                    shape = SlantedPanelShape(8.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("save_sensei_name_button")
                ) {
                    Text(strings.saveBtn)
                }
            }

            HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.5f))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cake,
                                contentDescription = null,
                                tint = palette.hudPink,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.birthdayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                        }
                        Text(
                            text = if (hasBirthday) {
                                SpecialDates.formatBirthday(birthdayMonth, birthdayDay, isVi)
                            } else {
                                strings.birthdayNotSet
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (hasBirthday) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (hasBirthday) palette.hudPink else palette.textSecondary,
                            modifier = Modifier.testTag("sensei_birthday_value")
                        )
                        Text(
                            text = strings.birthdayDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (hasBirthday) {
                            OutlinedButton(
                                onClick = onClearBirthday,
                                shape = SlantedPanelShape(8.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("birthday_clear_button")
                            ) {
                                Text(strings.birthdayClearBtn, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Button(
                            onClick = onOpenBirthdayPicker,
                            shape = SlantedPanelShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.hudPink,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("birthday_edit_button")
                        ) {
                            Text(
                                if (hasBirthday) strings.birthdayChangeBtn else strings.birthdaySetBtn,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                if (sharesMikuAnniv || sharesMikuDay) {
                    Surface(
                        shape = SlantedPanelShape(6.dp),
                        color = palette.hudAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, palette.hudAccent.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag(
                            if (sharesMikuDay) "birthday_miku_day_note" else "birthday_miku_note"
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = palette.hudAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (sharesMikuDay) strings.birthdayShareMikuDayNote else strings.birthdayShareMikuNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.hudAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisplayInterfaceCard(
    planaDarkMode: Boolean,
    showHudGrid: Boolean,
    layoutMode: DisplayLayoutMode,
    renderingMode: RenderingMode,
    language: AppLanguage,
    studentNotificationsEnabled: Boolean,
    notificationsPermissionGranted: Boolean,
    mikuModeUnlocked: Boolean,
    mikuModeEnabled: Boolean,
    onTogglePlanaDarkMode: (Boolean) -> Unit,
    onToggleHudGrid: (Boolean) -> Unit,
    onSelectLayoutMode: (DisplayLayoutMode) -> Unit,
    onSelectRenderingMode: (RenderingMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleStudentNotifications: (Boolean) -> Unit,
    onNotificationsPermissionDenied: () -> Unit,
    onRefreshNotificationPermission: () -> Unit,
    onToggleMikuMode: (Boolean) -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRefreshNotificationPermission()
        if (granted) {
            onToggleStudentNotifications(true)
        } else {
            onToggleStudentNotifications(false)
            onNotificationsPermissionDenied()
        }
    }
    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            1.5.dp,
            if (mikuModeEnabled) palette.hudAccent else palette.panelBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.displayInterfaceHeader,
                style = MaterialTheme.typography.labelLarge,
                color = palette.hudAccentDeep
            )

            // Language section (English / Tiếng Việt)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = palette.hudAccentDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.languageSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Text(
                    text = strings.languageSectionDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { option ->
                        val selected = language == option
                        Surface(
                            onClick = { onSelectLanguage(option) },
                            shape = SlantedPanelShape(8.dp),
                            color = if (selected) palette.hudAccentDeep else palette.panelSolid,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) palette.hudAccent else palette.panelBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("language_${option.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = option.nativeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else palette.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.editionSectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = strings.editionSectionDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DisplayLayoutMode.entries.forEach { mode ->
                        val selected = layoutMode == mode
                        Surface(
                            onClick = { onSelectLayoutMode(mode) },
                            shape = SlantedPanelShape(8.dp),
                            color = if (selected) palette.hudAccentDeep else palette.panelSolid,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) palette.hudAccent else palette.panelBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("layout_mode_${mode.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = strings.layoutLabel(mode),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else palette.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = palette.hudAccentDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.renderingSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }
                Text(
                    text = strings.renderingSectionDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RenderingMode.entries.forEach { mode ->
                        val selected = renderingMode == mode
                        Surface(
                            onClick = { onSelectRenderingMode(mode) },
                            shape = SlantedPanelShape(8.dp),
                            color = if (selected) palette.hudAccentDeep else palette.panelSolid,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) palette.hudAccent else palette.panelBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("rendering_mode_${mode.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = strings.renderingLabel(mode),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else palette.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.planaMidnightTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = strings.planaMidnightDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                Switch(
                    checked = planaDarkMode,
                    onCheckedChange = onTogglePlanaDarkMode,
                    modifier = Modifier.testTag("switch_plana_dark_mode")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.schaleGridTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = strings.schaleGridDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                Switch(
                    checked = showHudGrid,
                    onCheckedChange = onToggleHudGrid,
                    modifier = Modifier.testTag("switch_hud_grid")
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (studentNotificationsEnabled && notificationsPermissionGranted) {
                                    Icons.Default.NotificationsActive
                                } else {
                                    Icons.Default.NotificationsOff
                                },
                                contentDescription = null,
                                tint = if (studentNotificationsEnabled && notificationsPermissionGranted) {
                                    palette.hudPink
                                } else {
                                    palette.textSecondary
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.studentNotificationsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                        }
                        Text(
                            text = strings.studentNotificationsDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                    Switch(
                        checked = studentNotificationsEnabled && notificationsPermissionGranted,
                        onCheckedChange = { wantEnabled ->
                            if (wantEnabled &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !MomoNotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleStudentNotifications(wantEnabled)
                            }
                        },
                        modifier = Modifier.testTag("switch_student_notifications")
                    )
                }
                if (studentNotificationsEnabled && !notificationsPermissionGranted) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.notificationsPermNeeded,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.hudPink,
                            modifier = Modifier.weight(1f)
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            TextButton(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.testTag("allow_notifications_button")
                            ) {
                                Text(strings.notificationsAllowBtn, color = palette.hudPink)
                            }
                        }
                    }
                }
            }

            if (mikuModeUnlocked) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = palette.hudAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.mikuModeTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.hudAccent
                            )
                        }
                        Text(
                            text = strings.mikuModeDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                    Switch(
                        checked = mikuModeEnabled,
                        onCheckedChange = onToggleMikuMode,
                        modifier = Modifier.testTag("switch_miku_mode")
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomDockBindingsCard(
    dockSlots: List<DockSlotTarget>,
    onCustomizeDockSlot: (DockSlotTarget) -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = palette.hudAccentDeep
                )
                Text(
                    text = strings.dockBindingsHeader,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.hudAccentDeep
                )
            }
            dockSlots.forEach { slot ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.slotPrefix} ${slot.defaultLabel}",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = slot.resolvedApp?.label ?: strings.systemDefaultAction,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                    OutlinedButton(
                        onClick = { onCustomizeDockSlot(slot) },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier.testTag("customize_dock_${slot.slotIndex}")
                    ) {
                        Text(strings.bindAppBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun HardwareDiagnosticsCard(
    state: LauncherUiState,
    isTabletDeck: Boolean,
    onTapOsInfo: () -> Unit,
    onOpenAndroidSettings: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.TabletAndroid,
                    contentDescription = null,
                    tint = palette.hudAccentDeep
                )
                Text(
                    text = if (isTabletDeck) strings.hardwareHeaderTablet else strings.hardwareHeaderMobile,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.hudAccentDeep
                )
            }
            Text(
                text = "Terminal: ${Build.MANUFACTURER} ${Build.MODEL} (${if (isTabletDeck) "TABLET DECK" else "COMPACT"})\n" +
                    "${strings.pwrLabel}: ${state.telemetry.batteryPercent}% (${if (state.telemetry.isCharging) strings.chargingLabel else strings.dischargingLabel})\n" +
                    "${strings.storageLabel}: ${"%.1f".format(state.telemetry.usedStorageGb)} / ${"%.0f".format(state.telemetry.totalStorageGb)} GB\n" +
                    "${strings.ramLabel}: ${state.telemetry.ramUsagePercent}%  |  ${strings.netLabel}: ${state.telemetry.networkLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textPrimary
            )

            Surface(
                onClick = onTapOsInfo,
                shape = ChamferedPanelShape(10.dp),
                color = palette.panelSolid.copy(alpha = 0.8f),
                border = BorderStroke(
                    1.dp,
                    if (state.settings.mikuModeUnlocked) palette.hudAccent else palette.panelBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("os_info_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (state.settings.mikuModeUnlocked) Icons.Default.MusicNote else Icons.Default.Info,
                        contentDescription = "OS Info",
                        tint = palette.hudAccent
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OS INFO // Arona OS v3.0",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = when {
                                state.isMikuDayToday -> strings.osInfoMikuDaySub
                                state.isMikuAnniversaryToday -> strings.osInfoMikuAnnivSub
                                state.settings.mikuModeUnlocked -> strings.osInfoUnlockedSub
                                state.osInfoTapCount >= 5 -> strings.osInfoStepsAway(39 - state.osInfoTapCount)
                                else -> strings.osInfoDefaultSub
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (state.isMikuSpecialDateToday) palette.hudAccent else palette.textSecondary
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenAndroidSettings,
                shape = SlantedPanelShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_android_settings_button")
            ) {
                Icon(Icons.Default.Settings, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(strings.openAndroidSettingsBtn)
            }
        }
    }
}

@Composable
fun AppPickerDialog(
    request: AppPickerRequest,
    apps: List<InstalledApp>,
    onSelectApp: (InstalledApp) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter {
            it.label.contains(query, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.panelSolid,
        title = {
            Text(
                text = if (request.mode == AppPickerRequest.PickerMode.DOCK_SLOT) {
                    strings.pickerBindDockTitle
                } else {
                    strings.pickerAssignSquadTitle
                },
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchAppsShort) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items = filtered, key = { "${it.packageName}/${it.activityName}" }) { app ->
                        Surface(
                            onClick = { onSelectApp(app) },
                            shape = ChamferedPanelShape(8.dp),
                            color = palette.panelGlass,
                            border = BorderStroke(1.dp, palette.panelBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.label,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Android,
                                        contentDescription = app.label,
                                        tint = palette.hudAccentDeep,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancelBtn)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BirthdayPickerDialog(
    initialMonth: Int,
    initialDay: Int,
    onSave: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var selectedMonth by remember { mutableIntStateOf(if (initialMonth in 1..12) initialMonth else 8) }
    var selectedDay by remember {
        mutableIntStateOf(
            if (initialDay in 1..SpecialDates.maxDaysInMonth(selectedMonth)) initialDay else 31
        )
    }
    val maxDays = SpecialDates.maxDaysInMonth(selectedMonth)
    if (selectedDay > maxDays) selectedDay = maxDays

    val monthLabels = if (strings.language == AppLanguage.VIETNAMESE) {
        (1..12).map { "T$it" }
    } else {
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.panelSolid,
        title = {
            Text(
                text = strings.birthdayDialogTitle,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.birthdayMonthLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.hudAccentDeep
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..12).forEach { month ->
                        val active = selectedMonth == month
                        Surface(
                            onClick = {
                                selectedMonth = month
                                selectedDay = selectedDay.coerceAtMost(SpecialDates.maxDaysInMonth(month))
                            },
                            shape = SlantedPanelShape(6.dp),
                            color = if (active) palette.hudAccentDeep else palette.panelGlass,
                            border = BorderStroke(
                                1.2.dp,
                                if (active) palette.hudAccent else palette.panelBorder
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .widthIn(min = 56.dp)
                                .testTag("birthday_month_$month")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = monthLabels[month - 1],
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else palette.textPrimary
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "${strings.birthdayDayLabel} (1–$maxDays)",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.hudAccentDeep
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..maxDays).forEach { day ->
                        val active = selectedDay == day
                        val isMikuDate = SpecialDates.isMikuSpecialDate(selectedMonth, day)
                        Surface(
                            onClick = { selectedDay = day },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                active -> palette.hudPink
                                isMikuDate -> palette.hudAccent.copy(alpha = 0.18f)
                                else -> palette.panelGlass
                            },
                            border = BorderStroke(
                                1.2.dp,
                                when {
                                    active -> palette.hudPink
                                    isMikuDate -> palette.hudAccent
                                    else -> palette.panelBorder
                                }
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("birthday_day_$day")
                        ) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$day",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (active || isMikuDate) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        active -> Color.White
                                        isMikuDate -> palette.hudAccent
                                        else -> palette.textPrimary
                                    }
                                )
                            }
                        }
                    }
                }

                if (SpecialDates.isMikuDay(selectedMonth, selectedDay)) {
                    Text(
                        text = strings.birthdayShareMikuDayNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.hudAccent,
                        fontWeight = FontWeight.Bold
                    )
                } else if (SpecialDates.isMikuAnniversary(selectedMonth, selectedDay)) {
                    Text(
                        text = strings.birthdayShareMikuNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.hudAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedMonth, selectedDay) },
                shape = SlantedPanelShape(8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("birthday_save_button")
            ) {
                Text(strings.saveBtn)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("birthday_cancel_button")
            ) {
                Text(strings.cancelBtn)
            }
        }
    )
}

@Composable
private fun TlsSecurityCard(
    tlsCheckState: TlsCheckState,
    crlStatus: CrlCheckStatus,
    onVerifyTlsCertificate: () -> Unit,
    onCheckLiveTlsCrl: () -> Unit,
    onCheckLiveTlsCrlFile: (ByteArray, String) -> Unit,
    onSuppressAutoLock: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val loadCrlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val loaded = readBoundedCrlBytes(context, uri)
        if (loaded == null) {
            onShowToast("Could not read selected CRL file.")
            return@rememberLauncherForActivityResult
        }
        onCheckLiveTlsCrlFile(loaded.first, loaded.second)
    }
    val isFailed = tlsCheckState is TlsCheckState.Failed
    val isVerified = tlsCheckState is TlsCheckState.Verified
    val accent = when {
        isFailed -> palette.hudDanger
        isVerified -> palette.hudSuccess
        else -> palette.hudAccentDeep
    }

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, accent),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tls_security_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isFailed) Icons.Default.GppMaybe else Icons.Default.VerifiedUser,
                        contentDescription = strings.tlsHeaderTitle,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.tlsHeaderTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                }
                Surface(
                    shape = SlantedPanelShape(6.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = when (tlsCheckState) {
                            is TlsCheckState.Verified -> "${strings.tlsVerifiedLabel} • ${tlsCheckState.info.protocol}"
                            is TlsCheckState.Failed -> strings.tlsFailedLabel
                            else -> strings.tlsPolicyBadge
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = strings.tlsPolicyDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            Surface(
                shape = ChamferedPanelShape(8.dp),
                color = palette.panelSolid.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tls_check_result_box")
            ) {
                when (tlsCheckState) {
                    is TlsCheckState.Idle -> {
                        Text(
                            text = strings.tlsIdleHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    is TlsCheckState.Checking -> {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = palette.hudAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.tlsVerifyingBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textPrimary
                            )
                        }
                    }
                    is TlsCheckState.Verified -> {
                        val info = tlsCheckState.info
                        Text(
                            text = "${strings.tlsHostLabel}: ${info.host}\n" +
                                "${strings.tlsProtocolLabel}: ${info.protocol} / ${info.cipherSuite}\n" +
                                "${strings.tlsIssuerLabel}: ${info.issuerCn}\n" +
                                "${strings.tlsValidUntilLabel}: ${info.validFrom} → ${info.validUntil}  |  ${strings.tlsChainLabel}: ${info.chainLength}\n" +
                                "${strings.tlsFingerprintLabel}: ${TlsCertificateRepository.shortenFingerprint(info.sha256Fingerprint)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    is TlsCheckState.Failed -> {
                        Text(
                            text = "${strings.tlsHostLabel}: ${tlsCheckState.host}\n${tlsCheckState.reason}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.hudDanger,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onVerifyTlsCertificate,
                enabled = tlsCheckState !is TlsCheckState.Checking,
                shape = SlantedPanelShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("verify_tls_button")
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    if (tlsCheckState is TlsCheckState.Checking) strings.tlsVerifyingBtn else strings.tlsVerifyBtn,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (tlsCheckState is TlsCheckState.Verified) {
                HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.5f))
                Text(
                    text = strings.backup.crlSectionTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent
                )
                CrlCheckControls(
                    distributionPoints = tlsCheckState.info.crlDistributionPoints,
                    status = crlStatus,
                    tagPrefix = "tls_live",
                    onCheckRemoteCrl = onCheckLiveTlsCrl,
                    onPickLocalCrlFile = {
                        onSuppressAutoLock()
                        loadCrlLauncher.launch(arrayOf("application/pkix-crl", "application/octet-stream", "*/*"))
                    }
                )
            }
        }
    }
}
