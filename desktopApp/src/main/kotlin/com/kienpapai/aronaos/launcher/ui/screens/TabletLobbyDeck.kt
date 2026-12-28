package com.kienpapai.aronaos.launcher.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.kienpapai.aronaos.launcher.R
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.AronaInteractiveStage
import com.kienpapai.aronaos.launcher.ui.components.ShittimClockAndDutyCard
import com.kienpapai.aronaos.launcher.ui.components.SlantedLobbyMenuButton
import com.kienpapai.aronaos.launcher.ui.components.TabletMomoTalkFeedCard
import com.kienpapai.aronaos.launcher.ui.components.TabletQuickSquadCard
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette

@Composable
fun TabletLobbyDeck(
    state: LauncherUiState,
    pendingCount: Int,
    onTapArona: () -> Unit,
    onToggleAronaBubble: () -> Unit,
    onNavigate: (LauncherScreen) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        val isTabletLandscape = maxWidth >= 720.dp
        val isCompactDeckHeight = maxHeight < 520.dp

        if (isTabletLandscape) {
            // Tab S10 FE 16:10 Widescreen Shittim Chest 3-Zone Command Deck
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = !state.isRecollectionCleanMode,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.weight(0.28f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
                    ) {
                        ShittimClockAndDutyCard(
                            telemetry = state.telemetry,
                            pendingMemoCount = pendingCount,
                            onOpenMomoTalk = { onNavigate(LauncherScreen.MOMOTALK) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        TabletQuickSquadCard(
                            pinnedApps = state.pinnedApps,
                            onLaunchApp = onLaunchApp,
                            onManageSquad = { onNavigate(LauncherScreen.SQUAD_PINNED) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        TabletMomoTalkFeedCard(
                            memos = state.settings.memos,
                            onOpenMomoTalk = { onNavigate(LauncherScreen.MOMOTALK) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                AronaInteractiveStage(
                    aronaLine = state.aronaLine,
                    showBubble = state.showAronaBubble && !state.isRecollectionCleanMode,
                    tapCount = state.aronaTapCount,
                    planaDarkMode = state.settings.planaDarkMode,
                    mikuModeEnabled = state.isMikuStageActive,
                    isMikuAnniversaryToday = state.isMikuAnniversaryToday,
                    isMikuDayToday = state.isMikuDayToday,
                    onTapArona = onTapArona,
                    onDismissBubble = onToggleAronaBubble,
                    modifier = Modifier
                        .weight(if (state.isRecollectionCleanMode) 1f else 0.43f)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp)
                )

                AnimatedVisibility(
                    visible = !state.isRecollectionCleanMode,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.weight(0.29f)
                ) {
                    TabletMenuColumn(
                        installedCount = state.installedApps.size,
                        pinnedCount = state.pinnedApps.size,
                        pendingMemos = pendingCount,
                        unreadMomoCount = state.unreadMomoCount,
                        isDefaultLauncher = state.telemetry.isDefaultLauncher,
                        compactVertical = isCompactDeckHeight,
                        onNavigate = onNavigate,
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        } else {
            // Tab S10 FE Portrait Layout (10.9" Vertical Tablet Deck)
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedVisibility(
                    visible = !state.isRecollectionCleanMode,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShittimClockAndDutyCard(
                            telemetry = state.telemetry,
                            pendingMemoCount = pendingCount,
                            onOpenMomoTalk = { onNavigate(LauncherScreen.MOMOTALK) },
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight()
                        )
                        TabletQuickSquadCard(
                            pinnedApps = state.pinnedApps,
                            onLaunchApp = onLaunchApp,
                            onManageSquad = { onNavigate(LauncherScreen.SQUAD_PINNED) },
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AronaInteractiveStage(
                        aronaLine = state.aronaLine,
                        showBubble = state.showAronaBubble && !state.isRecollectionCleanMode,
                        tapCount = state.aronaTapCount,
                        planaDarkMode = state.settings.planaDarkMode,
                        mikuModeEnabled = state.isMikuStageActive,
                        isMikuAnniversaryToday = state.isMikuAnniversaryToday,
                        isMikuDayToday = state.isMikuDayToday,
                        onTapArona = onTapArona,
                        onDismissBubble = onToggleAronaBubble,
                        modifier = Modifier
                            .weight(if (state.isRecollectionCleanMode) 1f else 0.56f)
                            .fillMaxHeight()
                    )

                    AnimatedVisibility(
                        visible = !state.isRecollectionCleanMode,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.weight(0.44f)
                    ) {
                        TabletMenuColumn(
                            installedCount = state.installedApps.size,
                            pinnedCount = state.pinnedApps.size,
                            pendingMemos = pendingCount,
                            unreadMomoCount = state.unreadMomoCount,
                            isDefaultLauncher = state.telemetry.isDefaultLauncher,
                            compactVertical = false,
                            onNavigate = onNavigate,
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabletMenuColumn(
    installedCount: Int,
    pinnedCount: Int,
    pendingMemos: Int,
    unreadMomoCount: Int,
    isDefaultLauncher: Boolean,
    compactVertical: Boolean,
    onNavigate: (LauncherScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            if (compactVertical) 7.dp else 10.dp,
            Alignment.CenterVertically
        )
    ) {
        SlantedLobbyMenuButton(
            title = strings.menuAppsTitle,
            subtitle = strings.menuAppsSub,
            icon = Icons.Default.Apps,
            accentColor = palette.hudAccentDeep,
            badgeText = "$installedCount",
            compactVertical = compactVertical,
            onClick = { onNavigate(LauncherScreen.APP_DRAWER) },
            modifier = Modifier.testTag("menu_apps_button")
        )
        SlantedLobbyMenuButton(
            title = strings.menuSquadTitle,
            subtitle = strings.menuSquadSub,
            icon = Icons.Default.Groups,
            accentColor = palette.hudAccent,
            badgeText = "$pinnedCount",
            compactVertical = compactVertical,
            onClick = { onNavigate(LauncherScreen.SQUAD_PINNED) },
            modifier = Modifier.testTag("menu_squad_button")
        )
        SlantedLobbyMenuButton(
            title = strings.menuMomoTalkTitle,
            subtitle = strings.menuMomoTalkSub,
            icon = Icons.Default.Chat,
            accentColor = palette.hudPink,
            badgeText = when {
                unreadMomoCount > 0 -> strings.unreadBadge(unreadMomoCount)
                pendingMemos > 0 -> "$pendingMemos"
                else -> null
            },
            compactVertical = compactVertical,
            onClick = { onNavigate(LauncherScreen.MOMOTALK) },
            modifier = Modifier.testTag("menu_momotalk_button")
        )
        SlantedLobbyMenuButton(
            title = strings.menuRecruitTitle,
            subtitle = strings.menuRecruitSub,
            icon = Icons.Default.AutoAwesome,
            accentColor = palette.hudGold,
            badgeText = "3★",
            compactVertical = compactVertical,
            onClick = { onNavigate(LauncherScreen.RECRUIT_SPOTLIGHT) },
            modifier = Modifier.testTag("menu_recruit_button")
        )
        SlantedLobbyMenuButton(
            title = strings.menuSystemTitle,
            subtitle = strings.menuSystemSub,
            icon = Icons.Default.Settings,
            accentColor = palette.textSecondary,
            badgeText = if (!isDefaultLauncher) strings.setBadge else null,
            compactVertical = compactVertical,
            onClick = { onNavigate(LauncherScreen.OS_SETTINGS) },
            modifier = Modifier.testTag("menu_system_button")
        )
    }
}
