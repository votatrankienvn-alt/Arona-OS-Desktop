package com.kienpapai.aronaos.desktop

import android.app.Application
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import com.kienpapai.aronaos.launcher.model.*
import com.kienpapai.aronaos.launcher.ui.LauncherViewModel
import com.kienpapai.aronaos.launcher.ui.components.*
import com.kienpapai.aronaos.launcher.ui.screens.*
import com.kienpapai.aronaos.launcher.ui.theme.*
import kotlinx.coroutines.delay

fun main() = application {
    val viewModel = remember { LauncherViewModel(Application()) }
    val state = rememberWindowState(placement = WindowPlacement.Fullscreen)
    LaunchedEffect(Unit) {
        AronaSoundPlayer.initGlobalTapListener()
        AronaSoundPlayer.play("boot_chime.wav")
        viewModel.onAppForegrounded()
        viewModel.refreshTelemetryNow()
        viewModel.refreshInstalledApps()
        viewModel.refreshUserCertificates()
    }
    Window(onCloseRequest = ::exitApplication, title = "Arona OS", state = state, undecorated = true) {
        val uiState by viewModel.uiState.collectAsState()
        AronaOsTheme(uiState.settings.planaDarkMode, uiState.isMikuStageActive, uiState.settings.renderingMode) {
            val isLockVisible = uiState.isSessionLocked || uiState.pendingLockedAppLaunch != null
            var wasLocked by remember { mutableStateOf(isLockVisible) }
            LaunchedEffect(isLockVisible) {
                if (wasLocked && !isLockVisible) {
                    AronaSoundPlayer.play("unlock.wav")
                }
                wasLocked = isLockVisible
            }
            CompositionLocalProvider(LocalAppStrings provides AppStrings.forLanguage(uiState.settings.language)) {
                Box(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxSize().then(if (isLockVisible) Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {} else Modifier)) {
                        AronaOsRoot(viewModel = viewModel)
                    }
                    if (isLockVisible) {
                        ShittimLockScreen(
                            state = uiState,
                            onSwipeUnlock = viewModel::verifySwipeUnlock,
                            onPatternUnlock = viewModel::verifyPatternUnlock,
                            onPinUnlock = viewModel::verifyPinUnlock,
                            onPasswordUnlock = viewModel::verifyPasswordUnlock,
                            onRequestBiometricUnlock = { viewModel.onBiometricUnlockError("Use X.509 Cert or PIN/Password on Desktop.") },
                            onTlsDeviceUnlock = viewModel::verifyInternalTlsUnlock,
                            onTlsFileUnlock = viewModel::verifyExternalTlsUnlock,
                            onSuppressAutoLock = viewModel::suppressAutoLockForExternalIntent,
                            onClearError = viewModel::clearAuthError,
                            lockedApp = if (uiState.isSessionLocked) null else uiState.pendingLockedAppLaunch,
                            onCancelAppUnlock = if (!uiState.isSessionLocked && uiState.pendingLockedAppLaunch != null) viewModel::cancelPendingAppUnlock else null
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun AronaOsRoot(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsState()
    val palette = LocalShittimPalette.current

    LaunchedEffect(state.statusToast) {
        if (state.statusToast != null) {
            delay(2400L)
            viewModel.dismissToast()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTabletRailCapable = resolveIsTabletDeck(state.settings.layoutMode, maxWidth) && maxWidth >= 600.dp
        val showTabletRail = isTabletRailCapable && state.activeScreen != LauncherScreen.LOBBY

        SchaleBackdrop(showHudGrid = state.settings.showHudGrid)

        Row(modifier = Modifier.fillMaxSize()) {
            if (showTabletRail) {
                SchaleTabletNavigationRail(
                    activeScreen = state.activeScreen,
                    unreadMomoCount = state.unreadMomoCount,
                    onSelectScreen = viewModel::navigateTo
                )
            }

            AnimatedContent(
                targetState = state.activeScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "shittimScreenTransition",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) { screen ->
                when (screen) {
                    LauncherScreen.LOBBY -> LobbyHomeScreen(
                        state = state,
                        onTapArona = viewModel::onAronaTapped,
                        onToggleAronaBubble = viewModel::toggleAronaBubble,
                        onToggleCleanMode = viewModel::toggleRecollectionMode,
                        onToggleTheme = {
                            viewModel.togglePlanaDarkMode(!state.settings.planaDarkMode)
                        },
                        onNavigate = viewModel::navigateTo,
                        onLaunchApp = viewModel::launchApp,
                        onDockSlotClick = viewModel::launchDockSlot,
                        onDockSlotLongClick = { slot ->
                            viewModel.openAppPicker(
                                AppPickerRequest(
                                    mode = AppPickerRequest.PickerMode.DOCK_SLOT,
                                    slotIndex = slot.slotIndex
                                )
                            )
                        },
                        onClaimMikuAnnivGift = viewModel::claimMikuAnniversaryGift,
                        onClaimBirthdayGift = viewModel::claimBirthdayGift
                    )

                    LauncherScreen.APP_DRAWER -> AppDrawerScreen(
                        state = state,
                        onBack = viewModel::navigateBackToLobby,
                        onSearchChange = viewModel::onSearchQueryChange,
                        onCategorySelected = viewModel::onCategorySelected,
                        onLaunchApp = viewModel::launchApp,
                        onTogglePin = viewModel::togglePinApp,
                        onToggleAppLock = viewModel::toggleAppLocked,
                        onOpenAppInfo = viewModel::openAppInfo,
                        onRefreshApps = viewModel::refreshInstalledApps
                    )

                    LauncherScreen.SQUAD_PINNED -> SquadFormationScreen(
                        state = state,
                        onBack = viewModel::navigateBackToLobby,
                        onOpenStudentSlotPicker = viewModel::openStudentSlotPicker,
                        onDismissStudentPicker = viewModel::closeStudentSlotPicker,
                        onAssignStudent = viewModel::assignStudentToFormation,
                        onAutoFormSquad = viewModel::autoFormSquad,
                        onOpenMomoTalkWith = viewModel::openMomoTalkWith,
                        onLaunchApp = viewModel::launchApp,
                        onUnpinApp = viewModel::togglePinApp,
                        onRequestAddUnit = {
                            viewModel.openAppPicker(
                                AppPickerRequest(mode = AppPickerRequest.PickerMode.ADD_SQUAD_PIN)
                            )
                        },
                        onOpenRecruitDatabase = viewModel::openStudentDatabase
                    )

                    LauncherScreen.MOMOTALK -> MomoTalkScreen(
                        state = state,
                        onBack = viewModel::navigateBackToLobby,
                        onSelectStudent = viewModel::selectMomoStudent,
                        onSendMomoMessage = viewModel::sendMomoChatMessage,
                        onClearMomoError = viewModel::clearMomoChatError,
                        onAddMemo = viewModel::addMemo,
                        onToggleMemoDone = viewModel::toggleMemoDone,
                        onDeleteMemo = viewModel::deleteMemo,
                        onOpenMessagingApp = viewModel::launchCommsShortcut,
                        onToggleStudentNotifications = viewModel::toggleStudentNotifications,
                        onNotificationsPermissionDenied = viewModel::onNotificationsPermissionDenied,
                        onRefreshNotificationPermission = viewModel::refreshNotificationPermission,
                        onOpenRecruitDatabase = viewModel::openStudentDatabase,
                        onBuildChatBackupJson = viewModel::buildChatBackupJson,
                        onImportChatBackup = viewModel::importChatBackup,
                        onSuppressAutoLock = viewModel::suppressAutoLockForExternalIntent,
                        onShowToast = viewModel::showToast
                    )

                    LauncherScreen.RECRUIT_SPOTLIGHT -> RecruitGachaScreen(
                        state = state,
                        onBack = viewModel::navigateBackToLobby,
                        onSelectBanner = viewModel::selectRecruitBanner,
                        onSelectDatabaseTab = viewModel::setRecruitDatabaseTab,
                        onPullOne = { viewModel.performStudentRecruit(1) },
                        onPullTen = { viewModel.performStudentRecruit(10) },
                        onOpenEnvelope = viewModel::openSealedEnvelope,
                        onResetBanner = viewModel::resetGachaBanner,
                        onClaimPyroxenes = viewModel::claimDailyPyroxenes,
                        onSparkStudent = viewModel::exchangeSparkStudent,
                        onExchangeEligmaForEleph = viewModel::exchangeEligmaForEleph,
                        onUnlockWithEleph = viewModel::unlockStudentWithEleph,
                        onChatWithStudent = viewModel::openMomoTalkWith
                    )

                    LauncherScreen.OS_SETTINGS -> OsSettingsScreen(
                        state = state,
                        onBack = viewModel::navigateBackToLobby,
                        onUpdateSenseiName = viewModel::updateSenseiName,
                        onTogglePlanaDarkMode = viewModel::togglePlanaDarkMode,
                        onToggleHudGrid = viewModel::toggleShowHudGrid,
                        onToggleMikuMode = viewModel::toggleMikuMode,
                        onSelectLayoutMode = viewModel::setLayoutMode,
                        onSelectRenderingMode = viewModel::setRenderingMode,
                        onSetSenseiBirthday = viewModel::setSenseiBirthday,
                        onClearSenseiBirthday = viewModel::clearSenseiBirthday,
                        onSelectLanguage = viewModel::setLanguage,
                        onToggleStudentNotifications = viewModel::toggleStudentNotifications,
                        onNotificationsPermissionDenied = viewModel::onNotificationsPermissionDenied,
                        onRefreshNotificationPermission = viewModel::refreshNotificationPermission,
                        onTapOsInfo = viewModel::onOsInfoTapped,
                        onSetDefaultLauncher = viewModel::openDefaultHomeSettings,
                        onOpenAndroidSettings = viewModel::openAndroidSettings,
                        onVerifyTlsCertificate = viewModel::verifyTlsCertificate,
                        onSelectAuthMethod = viewModel::selectAuthMethod,
                        onEnrollPattern = viewModel::enrollPattern,
                        onEnrollPin = viewModel::enrollPin,
                        onEnrollPassword = viewModel::enrollPassword,
                        onGenerateInternalTlsCert = viewModel::generateInternalTlsCert,
                        onImportExternalTlsCert = viewModel::importExternalTlsCert,
                        onClearAuthCredential = viewModel::clearAuthCredential,
                        onLockNow = viewModel::lockNow,
                        onSuppressAutoLock = viewModel::suppressAutoLockForExternalIntent,
                        onToggleAppLockEnabled = viewModel::toggleAppLockEnabled,
                        onSetLockedAppPackages = viewModel::setLockedAppPackages,
                        onClearLockedApps = viewModel::clearLockedApps,
                        onBuildChatBackupJson = viewModel::buildChatBackupJson,
                        onImportChatBackup = viewModel::importChatBackup,
                        onRefreshUserCerts = viewModel::refreshUserCertificates,
                        onKeyChainAliasSelected = viewModel::onKeyChainAliasSelected,
                        onRemoveKeyChainAlias = viewModel::removeSavedKeyChainAlias,
                        onCheckLiveTlsCrl = viewModel::checkLiveTlsCrl,
                        onCheckLiveTlsCrlFile = viewModel::checkLiveTlsCrlFile,
                        onCheckUserCertCrl = viewModel::checkUserCertCrl,
                        onCheckUserCertCrlFile = viewModel::checkUserCertCrlFile,
                        onEnrollCaSlot = viewModel::enrollCaSlot,
                        onEnrollCaOfflineCrl = viewModel::enrollCaOfflineCrl,
                        onClearCaBundle = viewModel::clearCaBundle,
                        onTestCaPipeline = viewModel::testCaVerificationPipeline,
                        onShowToast = viewModel::showToast,
                        onCustomizeDockSlot = { slot ->
                            viewModel.openAppPicker(
                                AppPickerRequest(
                                    mode = AppPickerRequest.PickerMode.DOCK_SLOT,
                                    slotIndex = slot.slotIndex
                                )
                            )
                        }
                    )
                }
            }
        }

        state.appPickerRequest?.let { request ->
            AppPickerDialog(
                request = request,
                apps = state.installedApps,
                onSelectApp = viewModel::onAppPicked,
                onDismiss = viewModel::closeAppPicker
            )
        }

        state.statusToast?.let { msg ->
            val toastShape = SlantedPanelShape(10.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    
                    .padding(top = 64.dp, start = 20.dp, end = 20.dp)
                    .shadow(8.dp, toastShape)
                    .clip(toastShape)
                    .background(palette.hudAccentDeep)
                    .border(BorderStroke(1.5.dp, palette.hudAccent), toastShape)
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}
