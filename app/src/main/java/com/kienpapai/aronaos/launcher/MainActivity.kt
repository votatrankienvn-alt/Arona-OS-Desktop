package com.kienpapai.aronaos.launcher

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kienpapai.aronaos.launcher.data.BiometricAuthHelper
import com.kienpapai.aronaos.launcher.data.MomoNotificationHelper
import com.kienpapai.aronaos.launcher.data.configureAppCheck
import com.kienpapai.aronaos.launcher.model.AppPickerRequest
import com.kienpapai.aronaos.launcher.model.AppStrings
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.BiometricAvailability
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.LauncherViewModel
import com.kienpapai.aronaos.launcher.ui.components.SchaleBackdrop
import com.kienpapai.aronaos.launcher.ui.components.SchaleTabletNavigationRail
import com.kienpapai.aronaos.launcher.ui.screens.AppDrawerScreen
import com.kienpapai.aronaos.launcher.ui.screens.AppPickerDialog
import com.kienpapai.aronaos.launcher.ui.screens.LobbyHomeScreen
import com.kienpapai.aronaos.launcher.ui.screens.MomoTalkScreen
import com.kienpapai.aronaos.launcher.ui.screens.OsSettingsScreen
import com.kienpapai.aronaos.launcher.ui.screens.RecruitGachaScreen
import com.kienpapai.aronaos.launcher.ui.screens.ShittimLockScreen
import com.kienpapai.aronaos.launcher.ui.screens.SquadFormationScreen
import com.kienpapai.aronaos.launcher.ui.screens.resolveIsTabletDeck
import com.kienpapai.aronaos.launcher.ui.theme.AronaOsTheme
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape
import kotlinx.coroutines.delay

class MainActivity : FragmentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private var isBiometricPromptShowing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModel creation
        configureAppCheck(this, intent)
        handleLaunchIntent(intent)

        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            AronaOsTheme(
                planaDarkMode = uiState.settings.planaDarkMode,
                mikuMode = uiState.isMikuStageActive,
                renderingMode = uiState.settings.renderingMode
            ) {
                val showDeviceLock = uiState.isSessionLocked
                val pendingLockedApp = if (showDeviceLock) null else uiState.pendingLockedAppLaunch
                val isLockScreenVisible = showDeviceLock || pendingLockedApp != null
                SystemBarsAppearanceEffect(
                    isDark = uiState.settings.planaDarkMode ||
                        uiState.isMikuStageActive ||
                        isLockScreenVisible,
                    hideNavigationBar = isLockScreenVisible
                )
                CompositionLocalProvider(
                    LocalAppStrings provides AppStrings.forLanguage(uiState.settings.language)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (isLockScreenVisible) {
                                        Modifier
                                            .focusProperties { canFocus = false }
                                            .clearAndSetSemantics {}
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            AronaOsRoot(viewModel = viewModel)
                        }
                        if (isLockScreenVisible) {
                            ShittimLockScreen(
                                state = uiState,
                                onSwipeUnlock = viewModel::verifySwipeUnlock,
                                onPatternUnlock = viewModel::verifyPatternUnlock,
                                onPinUnlock = viewModel::verifyPinUnlock,
                                onPasswordUnlock = viewModel::verifyPasswordUnlock,
                                onRequestBiometricUnlock = { method -> launchBiometricUnlock(method) },
                                onTlsDeviceUnlock = viewModel::verifyInternalTlsUnlock,
                                onTlsFileUnlock = viewModel::verifyExternalTlsUnlock,
                                onSuppressAutoLock = viewModel::suppressAutoLockForExternalIntent,
                                onClearError = viewModel::clearAuthError,
                                lockedApp = pendingLockedApp,
                                onCancelAppUnlock = if (pendingLockedApp != null) {
                                    viewModel::cancelPendingAppUnlock
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun launchBiometricUnlock(method: AuthMethod) {
        if (isBiometricPromptShowing) return
        val availability = BiometricAuthHelper.checkAvailability(this, method)
        if (availability !is BiometricAvailability.Available) {
            val message = when (availability) {
                BiometricAvailability.NoneEnrolled -> "No fingerprint or face enrolled in Android Settings."
                is BiometricAvailability.Unavailable -> availability.reason
                BiometricAvailability.Available -> ""
            }
            viewModel.onBiometricUnlockError(message)
            return
        }
        val strings = AppStrings.forLanguage(viewModel.uiState.value.settings.language)
        isBiometricPromptShowing = true
        viewModel.suppressAutoLockForExternalIntent()
        BiometricAuthHelper.authenticate(
            activity = this,
            title = strings.lockScreenBadge,
            subtitle = if (method == AuthMethod.FINGERPRINT) {
                strings.lockFingerprintPrompt
            } else {
                strings.lockFacePrompt
            },
            negativeButtonText = strings.cancelBtn,
            onSuccess = {
                isBiometricPromptShowing = false
                viewModel.onBiometricUnlockSucceeded()
            },
            onError = { message ->
                isBiometricPromptShowing = false
                viewModel.onBiometricUnlockError(message)
            },
            onDismiss = {
                isBiometricPromptShowing = false
                viewModel.onBiometricUnlockCancelled()
            },
            onAuthFailed = { message ->
                viewModel.onBiometricUnlockError(message)
            }
        )
    }

    override fun onStart() {
        super.onStart()
        viewModel.onAppForegrounded()
    }

    override fun onStop() {
        viewModel.onAppBackgrounded()
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTelemetryNow()
        viewModel.refreshInstalledApps()
        viewModel.refreshNotificationPermission()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            val state = viewModel.uiState.value
            val hideNav = state.isSessionLocked || state.pendingLockedAppLaunch != null
            applyNavigationBarLockMode(window, window.decorView, hideNav)
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val state = viewModel.uiState.value
        val isLockVisible = state.isSessionLocked || state.pendingLockedAppLaunch != null
        if (isLockVisible && isBlockedNavigationKey(event.keyCode, blockBack = state.isSessionLocked)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val state = viewModel.uiState.value
        if (state.isSessionLocked || state.pendingLockedAppLaunch != null) {
            return
        }
        if (!handleLaunchIntent(intent) && intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.navigateBackToLobby()
        }
    }

    private fun handleLaunchIntent(intent: Intent?): Boolean {
        val studentId = intent?.getStringExtra(MomoNotificationHelper.EXTRA_OPEN_MOMOTALK_STUDENT_ID)
        if (!studentId.isNullOrBlank()) {
            viewModel.openMomoTalkWith(studentId)
            intent.removeExtra(MomoNotificationHelper.EXTRA_OPEN_MOMOTALK_STUDENT_ID)
            return true
        }
        return false
    }
}

private fun isBlockedNavigationKey(keyCode: Int, blockBack: Boolean): Boolean {
    if (blockBack && (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE)) {
        return true
    }
    return when (keyCode) {
        KeyEvent.KEYCODE_HOME,
        KeyEvent.KEYCODE_APP_SWITCH,
        KeyEvent.KEYCODE_MENU,
        KeyEvent.KEYCODE_NAVIGATE_PREVIOUS,
        KeyEvent.KEYCODE_NAVIGATE_NEXT,
        KeyEvent.KEYCODE_NAVIGATE_IN,
        KeyEvent.KEYCODE_NAVIGATE_OUT,
        KeyEvent.KEYCODE_TAB,
        KeyEvent.KEYCODE_ASSIST,
        KeyEvent.KEYCODE_VOICE_ASSIST,
        KeyEvent.KEYCODE_SEARCH -> true
        else -> false
    }
}

private fun applyNavigationBarLockMode(
    window: android.view.Window,
    view: android.view.View,
    hideNavigationBar: Boolean
) {
    val controller = WindowCompat.getInsetsController(window, view)
    if (hideNavigationBar) {
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.navigationBars())
    } else {
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
        controller.show(WindowInsetsCompat.Type.navigationBars())
    }
}

@Composable
private fun SystemBarsAppearanceEffect(
    isDark: Boolean,
    hideNavigationBar: Boolean
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? ComponentActivity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
            applyNavigationBarLockMode(window, view, hideNavigationBar)
        }
    }
}

@Composable
private fun AronaOsRoot(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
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
                    .windowInsetsPadding(WindowInsets.statusBars)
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
