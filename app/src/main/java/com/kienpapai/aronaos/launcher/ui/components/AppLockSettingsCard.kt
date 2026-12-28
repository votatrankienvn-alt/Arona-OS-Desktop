package com.kienpapai.aronaos.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AppBlocking
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppLockSettingsCard(
    appLockEnabled: Boolean,
    authMethod: AuthMethod,
    lockedAppPackages: Set<String>,
    installedApps: List<InstalledApp>,
    onToggleAppLockEnabled: (Boolean) -> Unit,
    onSetLockedAppPackages: (Set<String>) -> Unit,
    onClearLockedApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var showAppPicker by remember { mutableStateOf(false) }

    val byPackage = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val lockedCount = lockedAppPackages.size
    val isActiveAndEnforced = appLockEnabled && authMethod != AuthMethod.NONE && lockedCount > 0

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            1.5.dp,
            if (isActiveAndEnforced) palette.hudAccent else palette.panelBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_lock_settings_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AppBlocking,
                        contentDescription = null,
                        tint = if (isActiveAndEnforced) palette.hudAccentDeep else palette.textSecondary
                    )
                    Column {
                        Text(
                            text = strings.appLockTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.hudAccentDeep
                        )
                        Text(
                            text = strings.appLockCountBadge(lockedCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isActiveAndEnforced) palette.hudSuccess else palette.textSecondary,
                            modifier = Modifier.testTag("app_lock_count_badge")
                        )
                    }
                }
                Switch(
                    checked = appLockEnabled,
                    onCheckedChange = onToggleAppLockEnabled,
                    modifier = Modifier.testTag("app_lock_master_switch")
                )
            }

            Text(
                text = strings.appLockDesc,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )

            if (appLockEnabled && authMethod == AuthMethod.NONE) {
                Surface(
                    shape = SlantedPanelShape(8.dp),
                    color = palette.hudWarning.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.hudWarning),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_lock_needs_method_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = palette.hudWarning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.appLockNeedsMethodHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary
                        )
                    }
                }
            }

            if (lockedAppPackages.isNotEmpty()) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    lockedAppPackages.sorted().take(8).forEach { pkg ->
                        val label = byPackage[pkg]?.label ?: pkg
                        Surface(
                            shape = SlantedPanelShape(6.dp),
                            color = palette.panelSolid,
                            border = BorderStroke(1.dp, palette.hudAccent.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = palette.hudAccentDeep,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAppPicker = true },
                    shape = SlantedPanelShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.hudAccentDeep,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("manage_locked_apps_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.appLockManageBtn, style = MaterialTheme.typography.labelSmall)
                }

                if (lockedAppPackages.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearLockedApps,
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clear_locked_apps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.appLockClearBtn, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }

    if (showAppPicker) {
        AppLockPickerDialog(
            installedApps = installedApps,
            lockedPackages = lockedAppPackages,
            onTogglePackage = { pkg ->
                val updated = if (pkg in lockedAppPackages) {
                    lockedAppPackages - pkg
                } else {
                    lockedAppPackages + pkg
                }
                onSetLockedAppPackages(updated)
            },
            onDismiss = { showAppPicker = false }
        )
    }
}

@Composable
private fun AppLockPickerDialog(
    installedApps: List<InstalledApp>,
    lockedPackages: Set<String>,
    onTogglePackage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(installedApps, query) {
        if (query.isBlank()) {
            installedApps
        } else {
            installedApps.filter {
                it.label.contains(query, ignoreCase = true) ||
                    it.packageName.contains(query, ignoreCase = true)
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = ChamferedPanelShape(16.dp),
            color = palette.panelSolid,
            border = BorderStroke(1.5.dp, palette.hudAccent),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.appLockDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.appLockSearchHint) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_lock_search_input")
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = strings.appLockNoApps,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { "${it.packageName}/${it.activityName}" }) { app ->
                            val isLocked = app.packageName in lockedPackages
                            Surface(
                                onClick = { onTogglePackage(app.packageName) },
                                shape = ChamferedPanelShape(10.dp),
                                color = palette.panelGlass,
                                border = BorderStroke(
                                    1.dp,
                                    if (isLocked) palette.hudAccent else palette.panelBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("app_lock_row_${app.packageName}")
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
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(palette.hudAccent.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Android,
                                                contentDescription = null,
                                                tint = palette.hudAccentDeep,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Switch(
                                        checked = isLocked,
                                        onCheckedChange = { onTogglePackage(app.packageName) },
                                        modifier = Modifier.testTag("app_lock_toggle_${app.packageName}")
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("app_lock_picker_done_button")
                    ) {
                        Text(strings.appLockDoneBtn)
                    }
                }
            }
        }
    }
}
