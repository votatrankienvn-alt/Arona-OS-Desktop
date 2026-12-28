package com.kienpapai.aronaos.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kienpapai.aronaos.launcher.R
import com.kienpapai.aronaos.launcher.model.AronaLine
import com.kienpapai.aronaos.launcher.model.DockSlotTarget
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LauncherScreen
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.SenseiMemo
import com.kienpapai.aronaos.launcher.model.SystemTelemetry
import com.kienpapai.aronaos.launcher.model.RenderingMode
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.JetBrainsMonoFontFamily
import com.kienpapai.aronaos.launcher.ui.theme.LocalRenderingMode
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.drawSchaleGridOverlay
import kotlinx.coroutines.delay

@Composable
fun SchaleBackdrop(
    showHudGrid: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val renderingMode = LocalRenderingMode.current
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_shittim_bg_1797591893092),
            contentDescription = stringResource(R.string.cd_shittim_bg),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    when {
                        palette.isMikuMode -> Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD4071A20),
                                Color(0xB80E333C),
                                Color(0xDE07161B)
                            )
                        )
                        palette.isDark -> Brush.verticalGradient(
                            colors = listOf(
                                Color(0xCC091322),
                                Color(0xBB0D1D36),
                                Color(0xDD070F1C)
                            )
                        )
                        else -> Brush.verticalGradient(
                            colors = listOf(
                                Color(0x30D8F0FF),
                                Color(0x18FFFFFF),
                                Color(0x55CAE8FF)
                            )
                        )
                    }
                )
        )
        if (showHudGrid && renderingMode != RenderingMode.PERFORMANCE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawSchaleGridOverlay(
                    lineColor = palette.gridLine,
                    dotColor = palette.gridDot,
                    stepPx = if (renderingMode == RenderingMode.QUALITY) 64f else 96f
                )
            }
        }
    }
}

@Composable
fun ShittimTopTelemetryBar(
    senseiName: String,
    syncLevel: Int,
    syncProgress: Float,
    telemetry: SystemTelemetry,
    planaDarkMode: Boolean,
    isCleanMode: Boolean,
    isTabletWidth: Boolean = false,
    onProfileClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleCleanMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = if (isTabletWidth) 20.dp else 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sensei Level & Profile Pill
        Surface(
            onClick = onProfileClick,
            shape = SlantedPanelShape(10.dp),
            color = palette.panelGlass,
            border = BorderStroke(1.5.dp, palette.panelBorder),
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1f)
                .widthIn(max = if (isTabletWidth) 280.dp else 196.dp)
                .testTag("sensei_profile_button")
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = if (isTabletWidth) 12.dp else 9.dp,
                    vertical = 6.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sensei_badge_1797591892930),
                    contentDescription = stringResource(R.string.cd_sensei_badge),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(if (isTabletWidth) 32.dp else 28.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, palette.hudAccent, CircleShape)
                )
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (palette.isMikuMode) "39 // LV.$syncLevel" else "LV.$syncLevel",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (palette.isMikuMode) palette.hudAccent else palette.hudAccentDeep,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = senseiName,
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(palette.panelBorder.copy(alpha = 0.5f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(syncProgress.coerceIn(0.08f, 1f))
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.hudAccent, palette.hudAccentDeep)
                                    )
                                )
                        )
                    }
                }
            }
        }

        if (isTabletWidth) {
            Spacer(modifier = Modifier.weight(1f))
        }

        // Right-side Blue Archive Resource Telemetry Capsules + Quick Toggles
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isTabletWidth) 8.dp else 6.dp)
        ) {
            if (!isCleanMode) {
                if (isTabletWidth) {
                    TelemetryCapsule(
                        icon = Icons.Default.Bolt,
                        iconTint = if (telemetry.batteryPercent <= 20 && !telemetry.isCharging) {
                            palette.hudDanger
                        } else if (telemetry.isCharging) {
                            palette.hudSuccess
                        } else {
                            palette.hudAccent
                        },
                        label = "${telemetry.batteryPercent}%",
                        subLabel = if (telemetry.isCharging) "CHG" else "PWR",
                        modifier = Modifier.testTag("telemetry_battery")
                    )

                    TelemetryCapsule(
                        icon = Icons.Default.SdStorage,
                        iconTint = palette.hudAccent,
                        label = "${"%.0f".format(telemetry.usedStorageGb)}/${"%.0f".format(telemetry.totalStorageGb)}G",
                        subLabel = "STORAGE",
                        modifier = Modifier.testTag("telemetry_storage")
                    )

                    TelemetryCapsule(
                        icon = Icons.Default.Wifi,
                        iconTint = if (telemetry.networkLabel == "OFFLINE") palette.hudWarning else palette.hudAccentDeep,
                        label = telemetry.networkLabel,
                        subLabel = "RAM ${telemetry.ramUsagePercent}%",
                        modifier = Modifier.testTag("telemetry_network")
                    )
                } else {
                    // Compact single-capsule status on Mobile so theme/clean buttons never clip
                    TelemetryCapsule(
                        icon = Icons.Default.Bolt,
                        iconTint = if (telemetry.batteryPercent <= 20 && !telemetry.isCharging) {
                            palette.hudDanger
                        } else if (telemetry.isCharging) {
                            palette.hudSuccess
                        } else {
                            palette.hudAccent
                        },
                        label = "${telemetry.batteryPercent}%",
                        subLabel = telemetry.networkLabel,
                        modifier = Modifier.testTag("telemetry_battery")
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.panelGlass,
                border = BorderStroke(1.dp, palette.panelBorder)
            ) {
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("toggle_theme_button")
                ) {
                    Icon(
                        imageVector = if (planaDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (planaDarkMode) "Switch to Arona Daylight theme" else "Switch to Plana Midnight theme",
                        tint = if (planaDarkMode) palette.hudGold else palette.hudAccentDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.panelGlass,
                border = BorderStroke(1.dp, palette.panelBorder)
            ) {
                IconButton(
                    onClick = onToggleCleanMode,
                    modifier = Modifier.testTag("toggle_clean_mode_button")
                ) {
                    Icon(
                        imageVector = if (isCleanMode) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (isCleanMode) "Show Shittim Chest HUD" else "Hide HUD for Recollection View",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryCapsule(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    subLabel: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    Surface(
        shape = SlantedPanelShape(8.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.2.dp, palette.panelBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun ShittimClockAndDutyCard(
    telemetry: SystemTelemetry,
    pendingMemoCount: Int,
    onOpenMomoTalk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    Surface(
        onClick = onOpenMomoTalk,
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        shadowElevation = 6.dp,
        modifier = modifier.testTag("clock_duty_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(palette.hudAccent)
                )
                Text(
                    text = stringResource(R.string.schale_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudAccentDeep,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = telemetry.timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 36.sp,
                        lineHeight = 38.sp
                    ),
                    color = palette.textPrimary
                )
                Text(
                    text = ":${telemetry.secondsText}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = palette.hudAccent,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = telemetry.dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (pendingMemoCount > 0) palette.hudPink.copy(alpha = 0.16f) else palette.hudSuccess.copy(alpha = 0.16f)
                ) {
                    val strings = LocalAppStrings.current
                    Text(
                        text = if (pendingMemoCount > 0) "$pendingMemoCount ${strings.dutiesLabel}" else strings.allClearLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (pendingMemoCount > 0) palette.hudPink else palette.hudSuccess,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SdStorage,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "MEM ${"%.1f".format(telemetry.usedStorageGb)}/${"%.0f".format(telemetry.totalStorageGb)} GB",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun TabletQuickSquadCard(
    pinnedApps: List<InstalledApp>,
    onLaunchApp: (InstalledApp) -> Unit,
    onManageSquad: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val visibleApps = pinnedApps.take(6)

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        shadowElevation = 5.dp,
        modifier = modifier.testTag("tablet_quick_squad_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val strings = LocalAppStrings.current
                Text(
                    text = strings.quickSquadTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudAccentDeep,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    onClick = onManageSquad,
                    shape = SlantedPanelShape(6.dp),
                    color = palette.hudAccent.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = strings.manageLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = palette.hudAccentDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // 2 rows x 3 columns quick grid
            val rows = visibleApps.chunked(3)
            rows.forEach { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowApps.forEach { app ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val hovered by interactionSource.collectIsHoveredAsState()
                        Surface(
                            onClick = { onLaunchApp(app) },
                            shape = ChamferedPanelShape(8.dp),
                            color = if (hovered) palette.hudAccent.copy(alpha = 0.18f) else palette.panelSolid.copy(alpha = 0.72f),
                            border = BorderStroke(
                                1.dp,
                                if (hovered) palette.hudAccent else palette.panelBorder
                            ),
                            interactionSource = interactionSource,
                            modifier = Modifier
                                .weight(1f)
                                .hoverable(interactionSource)
                                .testTag("tablet_squad_quick_${app.packageName}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.label,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Android,
                                        contentDescription = app.label,
                                        tint = palette.hudAccentDeep,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    repeat(3 - rowApps.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun TabletMomoTalkFeedCard(
    memos: List<SenseiMemo>,
    onOpenMomoTalk: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val nextMemo = memos.firstOrNull { !it.isDone } ?: memos.firstOrNull()

    Surface(
        onClick = onOpenMomoTalk,
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.hudPink.copy(alpha = 0.65f)),
        shadowElevation = 4.dp,
        modifier = modifier.testTag("tablet_momotalk_feed_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MomoTalk // NEXT DUTY",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudPink,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "OPEN →",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = palette.textSecondary
                )
            }
            if (nextMemo != null) {
                Text(
                    text = nextMemo.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = nextMemo.note,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = "All SCHALE duties complete, Sensei!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
fun AronaInteractiveStage(
    aronaLine: AronaLine,
    showBubble: Boolean,
    tapCount: Int,
    planaDarkMode: Boolean = false,
    mikuModeEnabled: Boolean = false,
    isMikuAnniversaryToday: Boolean = false,
    isMikuDayToday: Boolean = false,
    onTapArona: () -> Unit,
    onDismissBubble: () -> Unit,
    modifier: Modifier = Modifier
) {
    val effectiveMiku = mikuModeEnabled || isMikuDayToday || isMikuAnniversaryToday
    val isPlanaMode = planaDarkMode && !effectiveMiku
    val palette = LocalShittimPalette.current
    val renderingMode = LocalRenderingMode.current
    val animateFloat = renderingMode == RenderingMode.QUALITY
    val floatOffsetY = if (animateFloat) {
        val infiniteTransition = rememberInfiniteTransition(label = "aronaFloat")
        val y by infiniteTransition.animateFloat(
            initialValue = -4f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "aronaFloatY"
        )
        y
    } else {
        0f
    }

    var bounceTrigger by remember { mutableStateOf(false) }
    var showHearts by remember { mutableStateOf(false) }
    LaunchedEffect(tapCount) {
        if (tapCount > 0) {
            bounceTrigger = true
            showHearts = true
            delay(180)
            bounceTrigger = false
            delay(650)
            showHearts = false
        }
    }

    val tapScale by animateFloatAsState(
        targetValue = if (bounceTrigger) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
        label = "aronaTapScale"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = floatOffsetY.dp)
                .scale(tapScale)
                .clip(ChamferedPanelShape(20.dp))
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(palette.hudAccent, palette.hudAccentDeep.copy(alpha = 0.4f), palette.hudPink.copy(alpha = 0.6f))
                    ),
                    shape = ChamferedPanelShape(20.dp)
                )
                .clickable(onClick = onTapArona)
                .testTag("arona_mascot_stage")
        ) {
            Image(
                painter = painterResource(
                    id = when {
                        isMikuDayToday -> R.drawable.img_miku_solo_lobby_1797686968318
                        effectiveMiku -> R.drawable.img_arona_miku_lobby_1797595813476
                        isPlanaMode -> R.drawable.img_plana_lobby_1797607089635
                        else -> R.drawable.img_arona_lobby_1797591891891
                    }
                ),
                contentDescription = stringResource(
                    when {
                        isMikuDayToday -> R.string.cd_miku_solo_mascot
                        effectiveMiku -> R.string.cd_arona_miku_mascot
                        isPlanaMode -> R.string.cd_plana_mascot
                        else -> R.string.cd_arona_mascot
                    }
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                when {
                                    effectiveMiku -> Color(0xCC082127)
                                    palette.isDark -> Color(0xCC091322)
                                    else -> Color(0xB80E2A4A)
                                }
                            )
                        )
                    )
            )

            Surface(
                shape = SlantedPanelShape(8.dp),
                color = palette.panelGlass,
                border = BorderStroke(1.dp, if (isPlanaMode) palette.hudPink else palette.hudAccent),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (effectiveMiku) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = palette.hudAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isPlanaMode) palette.hudPink else palette.hudSuccess)
                        )
                    }
                    Text(
                        text = when {
                            isMikuDayToday -> "03.09 MIKU // ${aronaLine.tag}"
                            isMikuAnniversaryToday -> "08.31 MIKU // ${aronaLine.tag}"
                            effectiveMiku -> "ARONA × MIKU // ${aronaLine.tag}"
                            isPlanaMode -> "PLANA // ${aronaLine.tag}"
                            else -> "ARONA // ${aronaLine.tag}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("arona_stage_badge")
                    )
                }
            }

            if ((isMikuDayToday || isMikuAnniversaryToday) && renderingMode != RenderingMode.PERFORMANCE) {
                Surface(
                    shape = SlantedPanelShape(8.dp),
                    color = palette.hudPink.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .testTag(if (isMikuDayToday) "miku_day_stage_chip" else "miku_anniv_stage_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (isMikuDayToday) "03.09 ★ 39" else "08.31 ★ 39",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showHearts,
                enter = fadeIn() + scaleIn(initialScale = 0.5f),
                exit = fadeOut() + scaleOut(targetScale = 1.3f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.hudPink.copy(alpha = 0.9f),
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "+SYNC",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showBubble,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(10.dp)
            ) {
                Surface(
                    onClick = onDismissBubble,
                    shape = ChamferedPanelShape(10.dp),
                    color = palette.panelGlass,
                    border = BorderStroke(
                        1.5.dp,
                        if (aronaLine.isSpecial) palette.hudPink else palette.hudAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arona_dialogue_bubble")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    isMikuDayToday -> "MIKU // 39 DAY OS"
                                    effectiveMiku -> "ARONA & MIKU // 39 OS"
                                    isPlanaMode -> "PLANA OS"
                                    else -> "ARONA OS"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (aronaLine.isSpecial || isPlanaMode) palette.hudPink else palette.hudAccentDeep,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("arona_dialogue_speaker")
                            )
                            val strings = LocalAppStrings.current
                            Text(
                                text = when {
                                    effectiveMiku -> strings.tapPromptMiku
                                    isPlanaMode -> strings.tapPromptPlana
                                    else -> strings.tapPromptArona
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = palette.textSecondary
                            )
                        }
                        Text(
                            text = aronaLine.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SlantedLobbyMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    badgeText: String? = null,
    compactVertical: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val renderingMode = LocalRenderingMode.current
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    Box(modifier = modifier.hoverable(interactionSource)) {
        if (renderingMode != RenderingMode.PERFORMANCE) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = if (hovered) 5.dp else 3.dp, y = if (hovered) 5.dp else 4.dp)
                    .clip(SlantedPanelShape(10.dp))
                    .background(if (hovered) accentColor.copy(alpha = 0.45f) else palette.panelDropShadow)
            )
        }
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = SlantedPanelShape(10.dp),
            color = palette.panelGlass,
            border = BorderStroke(
                if (hovered) 2.dp else 1.5.dp,
                accentColor.copy(alpha = if (hovered) 1f else 0.75f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = if (compactVertical) 8.dp else 10.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compactVertical) 30.dp else 34.dp)
                        .clip(SlantedPanelShape(6.dp))
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (compactVertical) 16.dp else 18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (badgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accentColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShittimBottomDock(
    dockSlots: List<DockSlotTarget>,
    isTabletWidth: Boolean = false,
    onDockSlotClick: (DockSlotTarget) -> Unit,
    onDockSlotLongClick: (DockSlotTarget) -> Unit,
    onOpenAllApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val slot0 = dockSlots.firstOrNull { it.slotIndex == 0 }
    val slot1 = dockSlots.firstOrNull { it.slotIndex == 1 }
    val slot3 = dockSlots.firstOrNull { it.slotIndex == 3 }
    val slot4 = dockSlots.firstOrNull { it.slotIndex == 4 }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = ChamferedPanelShape(16.dp),
            color = palette.panelGlass,
            border = BorderStroke(1.5.dp, palette.panelBorder),
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = if (isTabletWidth) 680.dp else 560.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isTabletWidth) 18.dp else 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (slot0 != null) {
                    DockAppSlotItem(
                        slot = slot0,
                        fallbackIcon = Icons.Default.Phone,
                        onClick = { onDockSlotClick(slot0) },
                        onLongClick = { onDockSlotLongClick(slot0) },
                        modifier = Modifier.testTag("dock_slot_0")
                    )
                }
                if (slot1 != null) {
                    DockAppSlotItem(
                        slot = slot1,
                        fallbackIcon = Icons.Default.ChatBubble,
                        onClick = { onDockSlotClick(slot1) },
                        onLongClick = { onDockSlotLongClick(slot1) },
                        modifier = Modifier.testTag("dock_slot_1")
                    )
                }

                Surface(
                    onClick = onOpenAllApps,
                    shape = SlantedPanelShape(10.dp),
                    color = palette.hudAccentDeep,
                    border = BorderStroke(2.dp, palette.hudAccent),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .widthIn(min = if (isTabletWidth) 110.dp else 64.dp)
                        .testTag("dock_all_apps_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (isTabletWidth) 16.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = "Open all installed apps",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isTabletWidth) "ALL APPS" else "APPS",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }

                if (slot3 != null) {
                    DockAppSlotItem(
                        slot = slot3,
                        fallbackIcon = Icons.Default.Public,
                        onClick = { onDockSlotClick(slot3) },
                        onLongClick = { onDockSlotLongClick(slot3) },
                        modifier = Modifier.testTag("dock_slot_3")
                    )
                }
                if (slot4 != null) {
                    DockAppSlotItem(
                        slot = slot4,
                        fallbackIcon = Icons.Default.CameraAlt,
                        onClick = { onDockSlotClick(slot4) },
                        onLongClick = { onDockSlotLongClick(slot4) },
                        modifier = Modifier.testTag("dock_slot_4")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockAppSlotItem(
    slot: DockSlotTarget,
    fallbackIcon: ImageVector,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (hovered) palette.hudAccent.copy(alpha = 0.14f) else Color.Transparent)
            .hoverable(interactionSource)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .widthIn(min = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        val iconBitmap = slot.resolvedApp?.icon
        if (iconBitmap != null) {
            Image(
                bitmap = iconBitmap,
                contentDescription = slot.resolvedApp.label,
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = slot.defaultLabel,
                tint = palette.hudAccentDeep,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = (slot.resolvedApp?.label ?: slot.defaultLabel).take(10),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SchaleTabletNavigationRail(
    activeScreen: LauncherScreen,
    unreadMomoCount: Int = 0,
    onSelectScreen: (LauncherScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    NavigationRail(
        containerColor = palette.panelGlass,
        contentColor = palette.textPrimary,
        modifier = modifier
            .fillMaxHeight()
            .border(1.dp, palette.panelBorder)
            .testTag("tablet_navigation_rail")
    ) {
        Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars))
        val strings = LocalAppStrings.current
        val items = listOf(
            Triple(LauncherScreen.LOBBY, strings.navHome, Icons.Default.Home),
            Triple(LauncherScreen.APP_DRAWER, strings.navApps, Icons.Default.Apps),
            Triple(LauncherScreen.SQUAD_PINNED, strings.navSquad, Icons.Default.Groups),
            Triple(LauncherScreen.MOMOTALK, strings.navMomo, Icons.AutoMirrored.Filled.Chat),
            Triple(LauncherScreen.RECRUIT_SPOTLIGHT, strings.navRecruit, Icons.Default.AutoAwesome),
            Triple(LauncherScreen.OS_SETTINGS, strings.navSystem, Icons.Default.Settings)
        )
        items.forEach { (screen, label, icon) ->
            val selected = activeScreen == screen
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectScreen(screen) },
                icon = {
                    Box {
                        Icon(
                            imageVector = icon,
                            contentDescription = label
                        )
                        if (screen == LauncherScreen.MOMOTALK && unreadMomoCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(palette.hudPink)
                            )
                        }
                    }
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = palette.hudAccentDeep,
                    indicatorColor = palette.hudAccentDeep,
                    unselectedIconColor = palette.textSecondary,
                    unselectedTextColor = palette.textSecondary
                ),
                modifier = Modifier.testTag("rail_item_${screen.name.lowercase()}")
            )
        }
    }
}

@Composable
fun SchaleOverlayHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    trailingContent: @Composable () -> Unit = {}
) {
    val palette = LocalShittimPalette.current
    Surface(
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = SlantedPanelShape(8.dp),
                color = palette.hudAccentDeep.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, palette.hudAccent)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("overlay_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Shittim Chest lobby",
                        tint = palette.textPrimary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudAccentDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            trailingContent()
        }
    }
}
