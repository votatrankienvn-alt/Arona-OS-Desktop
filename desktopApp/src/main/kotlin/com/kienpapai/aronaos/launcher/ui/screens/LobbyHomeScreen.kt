package com.kienpapai.aronaos.launcher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kienpapai.aronaos.launcher.model.DisplayLayoutMode
import com.kienpapai.aronaos.launcher.model.DockSlotTarget
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.LobbyCelebrationBanner
import com.kienpapai.aronaos.launcher.ui.components.ShittimBottomDock
import com.kienpapai.aronaos.launcher.ui.components.ShittimTopTelemetryBar

fun resolveIsTabletDeck(mode: DisplayLayoutMode, availableWidth: Dp): Boolean = when (mode) {
    DisplayLayoutMode.MOBILE -> false
    DisplayLayoutMode.TABLET -> true
    DisplayLayoutMode.AUTO -> availableWidth >= 600.dp
}

@Composable
fun LobbyHomeScreen(
    state: LauncherUiState,
    onTapArona: () -> Unit,
    onToggleAronaBubble: () -> Unit,
    onToggleCleanMode: () -> Unit,
    onToggleTheme: () -> Unit,
    onNavigate: (LauncherScreen) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onDockSlotClick: (DockSlotTarget) -> Unit,
    onDockSlotLongClick: (DockSlotTarget) -> Unit,
    onClaimMikuAnnivGift: () -> Unit,
    onClaimBirthdayGift: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Keep the Home Launcher pinned on the lobby screen so Back never triggers an exit transition.
    BackHandler(enabled = true) { }

    val pendingCount = state.settings.memos.count { !it.isDone }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isTabletDeck = resolveIsTabletDeck(state.settings.layoutMode, maxWidth)

        Column(modifier = Modifier.fillMaxSize()) {
            ShittimTopTelemetryBar(
                senseiName = state.settings.senseiName,
                syncLevel = state.syncLevel,
                syncProgress = state.syncProgress,
                telemetry = state.telemetry,
                planaDarkMode = state.settings.planaDarkMode,
                isCleanMode = state.isRecollectionCleanMode,
                isTabletWidth = isTabletDeck,
                onProfileClick = { onNavigate(LauncherScreen.OS_SETTINGS) },
                onToggleTheme = onToggleTheme,
                onToggleCleanMode = onToggleCleanMode
            )

            AnimatedVisibility(
                visible = !state.isRecollectionCleanMode && (state.isMikuSpecialDateToday || state.isSenseiBirthdayToday),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LobbyCelebrationBanner(
                    isMikuAnniversaryToday = state.isMikuAnniversaryToday,
                    isMikuDayToday = state.isMikuDayToday,
                    canClaimMikuEventGift = state.canClaimMikuEventGift,
                    isSenseiBirthdayToday = state.isSenseiBirthdayToday,
                    isMikuBirthdayGiftToday = state.isMikuBirthdayGiftToday,
                    canClaimBirthdayGift = state.canClaimBirthdayGift,
                    senseiName = state.settings.senseiName,
                    onClaimMikuAnnivGift = onClaimMikuAnnivGift,
                    onClaimBirthdayGift = onClaimBirthdayGift
                )
            }

            if (isTabletDeck) {
                TabletLobbyDeck(
                    state = state,
                    pendingCount = pendingCount,
                    onTapArona = onTapArona,
                    onToggleAronaBubble = onToggleAronaBubble,
                    onNavigate = onNavigate,
                    onLaunchApp = onLaunchApp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                MobileLobbyDeck(
                    state = state,
                    pendingCount = pendingCount,
                    onTapArona = onTapArona,
                    onToggleAronaBubble = onToggleAronaBubble,
                    onNavigate = onNavigate,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }

            AnimatedVisibility(
                visible = !state.isRecollectionCleanMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ShittimBottomDock(
                    dockSlots = state.dockSlots,
                    isTabletWidth = isTabletDeck,
                    onDockSlotClick = onDockSlotClick,
                    onDockSlotLongClick = onDockSlotLongClick,
                    onOpenAllApps = { onNavigate(LauncherScreen.APP_DRAWER) }
                )
            }
        }
    }
}
