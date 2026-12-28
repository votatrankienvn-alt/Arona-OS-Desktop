package com.kienpapai.aronaos.launcher.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kienpapai.aronaos.launcher.R
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.SystemTelemetry
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.AronaInteractiveStage
import com.kienpapai.aronaos.launcher.ui.components.SlantedLobbyMenuButton
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.JetBrainsMonoFontFamily
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette

@Composable
fun MobileLobbyDeck(
    state: LauncherUiState,
    pendingCount: Int,
    onTapArona: () -> Unit,
    onToggleAronaBubble: () -> Unit,
    onNavigate: (LauncherScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        val isPhoneLandscape = maxWidth > maxHeight && maxHeight < 500.dp

        if (isPhoneLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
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
                        .weight(if (state.isRecollectionCleanMode) 1f else 0.48f)
                        .fillMaxHeight()
                )

                AnimatedVisibility(
                    visible = !state.isRecollectionCleanMode,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.weight(0.52f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                    ) {
                        MobileClockCompactBar(
                            telemetry = state.telemetry,
                            pendingMemoCount = pendingCount,
                            onOpenMomoTalk = { onNavigate(LauncherScreen.MOMOTALK) }
                        )
                        MobileCommandGrid(
                            installedCount = state.installedApps.size,
                            pinnedCount = state.pinnedApps.size,
                            pendingMemos = pendingCount,
                            unreadMomoCount = state.unreadMomoCount,
                            isDefaultLauncher = state.telemetry.isDefaultLauncher,
                            onNavigate = onNavigate
                        )
                    }
                }
            }
        } else {
            // Dedicated Mobile Portrait Deck:
            // Full-width hero stage on top so Arona (and Arona x Miku) are never cropped narrow,
            // plus a spacious 2-column command grid below so no button text is crushed or truncated.
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(
                    visible = !state.isRecollectionCleanMode,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    MobileClockCompactBar(
                        telemetry = state.telemetry,
                        pendingMemoCount = pendingCount,
                        onOpenMomoTalk = { onNavigate(LauncherScreen.MOMOTALK) }
                    )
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
                        .weight(1f)
                        .fillMaxWidth()
                )

                AnimatedVisibility(
                    visible = !state.isRecollectionCleanMode,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    MobileCommandGrid(
                        installedCount = state.installedApps.size,
                        pinnedCount = state.pinnedApps.size,
                        pendingMemos = pendingCount,
                        unreadMomoCount = state.unreadMomoCount,
                        isDefaultLauncher = state.telemetry.isDefaultLauncher,
                        onNavigate = onNavigate
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileClockCompactBar(
    telemetry: SystemTelemetry,
    pendingMemoCount: Int,
    onOpenMomoTalk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    Surface(
        onClick = onOpenMomoTalk,
        shape = ChamferedPanelShape(12.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_duty_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 6.dp, end = 4.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(palette.hudAccent)
                )
                Text(
                    text = telemetry.timeText,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 26.sp
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = ":${telemetry.secondsText}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = palette.hudAccent,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = telemetry.dateText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (pendingMemoCount > 0) palette.hudPink.copy(alpha = 0.16f) else palette.hudSuccess.copy(alpha = 0.16f)
                ) {
                    val strings = LocalAppStrings.current
                    Text(
                        text = if (pendingMemoCount > 0) {
                            "$pendingMemoCount ${strings.dutiesLabel} • MOMO"
                        } else {
                            "${strings.allClearLabel} • MOMO"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (pendingMemoCount > 0) palette.hudPink else palette.hudSuccess,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileCommandGrid(
    installedCount: Int,
    pinnedCount: Int,
    pendingMemos: Int,
    unreadMomoCount: Int,
    isDefaultLauncher: Boolean,
    onNavigate: (LauncherScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SlantedLobbyMenuButton(
                title = strings.menuAppsTitle,
                subtitle = strings.menuAppsShort,
                icon = Icons.Default.Apps,
                accentColor = palette.hudAccentDeep,
                badgeText = "$installedCount",
                compactVertical = true,
                onClick = { onNavigate(LauncherScreen.APP_DRAWER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("menu_apps_button")
            )
            SlantedLobbyMenuButton(
                title = strings.menuSquadTitle,
                subtitle = strings.menuSquadShort,
                icon = Icons.Default.Groups,
                accentColor = palette.hudAccent,
                badgeText = "$pinnedCount",
                compactVertical = true,
                onClick = { onNavigate(LauncherScreen.SQUAD_PINNED) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("menu_squad_button")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SlantedLobbyMenuButton(
                title = strings.menuMomoTalkTitle,
                subtitle = strings.menuMomoTalkShort,
                icon = Icons.Default.Chat,
                accentColor = palette.hudPink,
                badgeText = when {
                    unreadMomoCount > 0 -> strings.unreadBadge(unreadMomoCount)
                    pendingMemos > 0 -> "$pendingMemos"
                    else -> null
                },
                compactVertical = true,
                onClick = { onNavigate(LauncherScreen.MOMOTALK) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("menu_momotalk_button")
            )
            SlantedLobbyMenuButton(
                title = strings.menuRecruitTitle,
                subtitle = strings.menuRecruitShort,
                icon = Icons.Default.AutoAwesome,
                accentColor = palette.hudGold,
                badgeText = "3★",
                compactVertical = true,
                onClick = { onNavigate(LauncherScreen.RECRUIT_SPOTLIGHT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("menu_recruit_button")
            )
        }

        SlantedLobbyMenuButton(
            title = strings.menuSystemTitle,
            subtitle = strings.menuSystemSub,
            icon = Icons.Default.Settings,
            accentColor = palette.textSecondary,
            badgeText = if (!isDefaultLauncher) strings.setBadge else null,
            compactVertical = true,
            onClick = { onNavigate(LauncherScreen.OS_SETTINGS) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("menu_system_button")
        )
    }
}
