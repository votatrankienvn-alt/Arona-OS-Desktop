package com.kienpapai.aronaos.launcher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kienpapai.aronaos.launcher.R
import com.kienpapai.aronaos.launcher.model.AppCategory
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.SchaleOverlayHeader
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun AppDrawerScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (AppCategory) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (InstalledApp) -> Unit,
    onToggleAppLock: (InstalledApp) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onRefreshApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var selectedAppForOptions by remember { mutableStateOf<InstalledApp?>(null) }

    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SchaleOverlayHeader(
            title = strings.drawerHeaderTitle,
            subtitle = strings.drawerHeaderSub(state.filteredApps.size),
            onBack = onBack,
            trailingContent = {
                IconButton(
                    onClick = onRefreshApps,
                    modifier = Modifier.testTag("refresh_apps_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh installed applications",
                        tint = palette.hudAccentDeep
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1140.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Search input
            Surface(
                shape = ChamferedPanelShape(12.dp),
                color = palette.panelGlass,
                border = BorderStroke(1.5.dp, palette.panelBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = strings.searchInstalledHint,
                            color = palette.textSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = palette.hudAccentDeep
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = palette.textSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_search_input")
                )
            }

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppCategory.entries.forEach { category ->
                    val selected = state.selectedCategory == category
                    Surface(
                        onClick = { onCategorySelected(category) },
                        shape = SlantedPanelShape(8.dp),
                        color = if (selected) palette.hudAccentDeep else palette.panelGlass,
                        border = BorderStroke(
                            1.2.dp,
                            if (selected) palette.hudAccent else palette.panelBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("category_chip_${category.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.categoryLabel(category),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else palette.textPrimary
                            )
                        }
                    }
                }
            }

            // App Grid
            if (state.isLoadingApps) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = palette.hudAccent)
                        Text(
                            text = strings.scanningPackages,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    }
                }
            } else if (state.filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = ChamferedPanelShape(16.dp),
                        color = palette.panelGlass,
                        border = BorderStroke(1.5.dp, palette.panelBorder),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Android,
                                contentDescription = null,
                                tint = palette.hudAccent,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = strings.noModulesFound,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Arona couldn't find any installed apps matching that filter, Sensei.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                val pinnedSet = state.settings.pinnedPackages.toSet()
                val lockedSet = state.settings.lockedAppPackages
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 94.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("app_drawer_grid")
                ) {
                    items(
                        items = state.filteredApps,
                        key = { "${it.packageName}/${it.activityName}" }
                    ) { app ->
                        AppGridTile(
                            app = app,
                            isPinned = app.packageName in pinnedSet,
                            isLocked = app.packageName in lockedSet,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { selectedAppForOptions = app }
                        )
                    }
                }
            }
        }
    }

    selectedAppForOptions?.let { app ->
        val isPinned = app.packageName in state.settings.pinnedPackages
        val isLocked = app.packageName in state.settings.lockedAppPackages
        AlertDialog(
            onDismissRequest = { selectedAppForOptions = null },
            containerColor = palette.panelSolid,
            title = {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                    Button(
                        onClick = {
                            onTogglePin(app)
                            selectedAppForOptions = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(if (isPinned) "Remove from Squad" else "Pin to Squad")
                    }
                    OutlinedButton(
                        onClick = {
                            onToggleAppLock(app)
                            selectedAppForOptions = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("drawer_toggle_app_lock_button")
                    ) {
                        Icon(
                            imageVector = if (isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(if (isLocked) strings.appLockDrawerUnlockBtn else strings.appLockDrawerLockBtn)
                    }
                    OutlinedButton(
                        onClick = {
                            onOpenAppInfo(app)
                            selectedAppForOptions = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Android App Info")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onLaunchApp(app)
                        selectedAppForOptions = null
                    }
                ) {
                    Text("LAUNCH")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedAppForOptions = null }) {
                    Text("CLOSE")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridTile(
    app: InstalledApp,
    isPinned: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalShittimPalette.current
    Surface(
        shape = ChamferedPanelShape(10.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            1.dp,
            if (isPinned) palette.hudAccent else palette.panelBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(ChamferedPanelShape(10.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("app_tile_${app.packageName}")
    ) {
        Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)) {
            if (isLocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked before opening",
                    tint = palette.hudAccentDeep,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(14.dp)
                        .testTag("app_locked_badge_${app.packageName}")
                )
            }
            if (isPinned) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Pinned to Squad",
                    tint = palette.hudGold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(14.dp)
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(palette.hudAccent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Android,
                            contentDescription = app.label,
                            tint = palette.hudAccentDeep,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
