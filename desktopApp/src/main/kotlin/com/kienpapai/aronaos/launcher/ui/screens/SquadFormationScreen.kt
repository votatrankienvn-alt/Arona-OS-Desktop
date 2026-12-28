package com.kienpapai.aronaos.launcher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentRole
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.SchaleOverlayHeader
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun SquadFormationScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onOpenStudentSlotPicker: (StudentRole, Int) -> Unit,
    onDismissStudentPicker: () -> Unit,
    onAssignStudent: (StudentProfile) -> Unit,
    onAutoFormSquad: () -> Unit,
    onOpenMomoTalkWith: (String) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onUnpinApp: (InstalledApp) -> Unit,
    onRequestAddUnit: () -> Unit,
    onOpenRecruitDatabase: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Student Formation, 1 = App Squad

    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SchaleOverlayHeader(
            title = if (activeTab == 0) strings.squadHeaderTitle else strings.appSquadHeaderTitle,
            subtitle = if (activeTab == 0) {
                strings.squadHeaderSub
            } else {
                strings.appSquadHeaderSub(state.pinnedApps.size)
            },
            onBack = onBack,
            trailingContent = {
                if (activeTab == 0) {
                    Button(
                        onClick = onAutoFormSquad,
                        shape = SlantedPanelShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudAccentDeep,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("auto_form_squad_button")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(strings.autoFormBtn, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                } else {
                    Button(
                        onClick = onRequestAddUnit,
                        shape = SlantedPanelShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudAccentDeep,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("add_squad_unit_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(strings.assignBtn, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1040.dp)
                .align(Alignment.CenterHorizontally)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tab Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { activeTab = 0 },
                    shape = SlantedPanelShape(8.dp),
                    color = if (activeTab == 0) palette.hudPink else palette.panelGlass,
                    border = BorderStroke(1.5.dp, palette.hudPink),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("tab_student_formation")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.tabStudents,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == 0) Color.White else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = { activeTab = 1 },
                    shape = SlantedPanelShape(8.dp),
                    color = if (activeTab == 1) palette.hudAccentDeep else palette.panelGlass,
                    border = BorderStroke(1.5.dp, palette.hudAccentDeep),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("tab_app_squad")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.tabAppSquad,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == 1) Color.White else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (activeTab == 0) {
                StudentFormationContent(
                    state = state,
                    onSlotClick = onOpenStudentSlotPicker,
                    onOpenMomoTalkWith = onOpenMomoTalkWith,
                    onOpenDatabase = onOpenRecruitDatabase
                )
            } else {
                AppSquadContent(
                    state = state,
                    onLaunchApp = onLaunchApp,
                    onUnpinApp = onUnpinApp
                )
            }
        }
    }

    state.formationPickSlot?.let { (role, slotIdx) ->
        val candidates = state.unlockedStudents.filter { it.role == role && !it.isAlwaysUnlocked }
        AlertDialog(
            onDismissRequest = onDismissStudentPicker,
            containerColor = palette.panelSolid,
            title = {
                Text(
                    text = strings.assignSlotTitle(role.label, slotIdx + 1),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
            },
            text = {
                if (candidates.isEmpty()) {
                    Text(
                        text = strings.noUnlockedRole(role.label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(candidates, key = { it.id }) { student ->
                            val accent = Color(student.accentHex)
                            Surface(
                                onClick = { onAssignStudent(student) },
                                shape = ChamferedPanelShape(10.dp),
                                color = palette.panelGlass,
                                border = BorderStroke(1.2.dp, accent.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pick_student_${student.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.name.take(1),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${student.name} (${"★".repeat(student.baseStars)})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "${student.tacticalClass.label} • ${student.attackType.label} • COST ${student.exSkillCost}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismissStudentPicker) {
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
private fun StudentFormationContent(
    state: LauncherUiState,
    onSlotClick: (StudentRole, Int) -> Unit,
    onOpenMomoTalkWith: (String) -> Unit,
    onOpenDatabase: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val strikers = state.strikerLineup
    val specials = state.specialLineup
    val allAssigned = (strikers + specials).filterNotNull()
    val avgCost = if (allAssigned.isNotEmpty()) {
        allAssigned.map { it.exSkillCost }.average()
    } else 0.0
    val combatPower = allAssigned.sumOf { (it.baseStars * 1400) + (state.bondRankFor(it.id) * 180) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tactical Summary Bar
        Surface(
            shape = ChamferedPanelShape(12.dp),
            color = palette.panelGlass,
            border = BorderStroke(1.5.dp, palette.panelBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SQUAD COMBAT POWER",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "$combatPower",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.hudAccentDeep
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "AVG EX COST",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "%.1f".format(avgCost),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.hudPink
                    )
                }
            }
        }

        if (allAssigned.isEmpty()) {
            Surface(
                shape = ChamferedPanelShape(12.dp),
                color = palette.hudPink.copy(alpha = 0.12f),
                border = BorderStroke(1.2.dp, palette.hudPink),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.emptyFormationHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onOpenDatabase,
                        shape = SlantedPanelShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudPink,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("formation_open_database_button")
                    ) {
                        Text(strings.openDatabaseBtn, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = resolveIsTabletDeck(state.settings.layoutMode, maxWidth) && maxWidth >= 640.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(0.65f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionLabel("STRIKER UNITS (FRONTLINE 01–04)", palette.hudDanger)
                        strikers.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEachIndexed { colIdx, student ->
                                    val slotIdx = rowIdx * 2 + colIdx
                                    StudentFormationSlotCard(
                                        role = StudentRole.STRIKER,
                                        slotIndex = slotIdx,
                                        student = student,
                                        bondRank = student?.let { state.bondRankFor(it.id) } ?: 1,
                                        onSwapClick = { onSlotClick(StudentRole.STRIKER, slotIdx) },
                                        onChatClick = { student?.let { onOpenMomoTalkWith(it.id) } },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(0.35f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionLabel("SPECIAL UNITS (SUPPORT 01–02)", palette.hudAccentDeep)
                        specials.forEachIndexed { slotIdx, student ->
                            StudentFormationSlotCard(
                                role = StudentRole.SPECIAL,
                                slotIndex = slotIdx,
                                student = student,
                                bondRank = student?.let { state.bondRankFor(it.id) } ?: 1,
                                onSwapClick = { onSlotClick(StudentRole.SPECIAL, slotIdx) },
                                onChatClick = { student?.let { onOpenMomoTalkWith(it.id) } },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel("STRIKER UNITS (01–04)", palette.hudDanger)
                    strikers.forEachIndexed { slotIdx, student ->
                        StudentFormationSlotCard(
                            role = StudentRole.STRIKER,
                            slotIndex = slotIdx,
                            student = student,
                            bondRank = student?.let { state.bondRankFor(it.id) } ?: 1,
                            onSwapClick = { onSlotClick(StudentRole.STRIKER, slotIdx) },
                            onChatClick = { student?.let { onOpenMomoTalkWith(it.id) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    SectionLabel("SPECIAL UNITS (01–02)", palette.hudAccentDeep)
                    specials.forEachIndexed { slotIdx, student ->
                        StudentFormationSlotCard(
                            role = StudentRole.SPECIAL,
                            slotIndex = slotIdx,
                            student = student,
                            bondRank = student?.let { state.bondRankFor(it.id) } ?: 1,
                            onSwapClick = { onSlotClick(StudentRole.SPECIAL, slotIdx) },
                            onChatClick = { student?.let { onOpenMomoTalkWith(it.id) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Surface(
        shape = SlantedPanelShape(6.dp),
        color = color
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StudentFormationSlotCard(
    role: StudentRole,
    slotIndex: Int,
    student: StudentProfile?,
    bondRank: Int,
    onSwapClick: () -> Unit,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val roleColor = if (role == StudentRole.STRIKER) palette.hudDanger else palette.hudAccentDeep
    val accent = if (student != null) Color(student.accentHex) else palette.textSecondary

    Surface(
        onClick = onSwapClick,
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, roleColor.copy(alpha = 0.7f)),
        shadowElevation = 4.dp,
        modifier = modifier.testTag("formation_slot_${role.name.lowercase()}_$slotIndex")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = SlantedPanelShape(6.dp),
                    color = roleColor
                ) {
                    Text(
                        text = "${role.label} 0${slotIndex + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (student != null) {
                        IconButton(
                            onClick = onChatClick,
                            modifier = Modifier.testTag("formation_chat_${student.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = "Chat with ${student.name}",
                                tint = palette.hudPink,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Swap unit",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (student != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = student.name.take(1),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = student.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "★".repeat(student.baseStars),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.hudGold
                            )
                        }
                        Text(
                            text = "${student.tacticalClass.label} • ${student.attackType.label}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = palette.textSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = palette.hudPink,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "BOND $bondRank • EX ${student.exSkillCost}: ${student.exSkillName}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = palette.hudAccentDeep,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = palette.hudAccentDeep)
                    Text(
                        text = "Tap to deploy ${role.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AppSquadContent(
    state: LauncherUiState,
    onLaunchApp: (InstalledApp) -> Unit,
    onUnpinApp: (InstalledApp) -> Unit
) {
    val palette = LocalShittimPalette.current
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("squad_formation_grid")
    ) {
        itemsIndexed(
            items = state.pinnedApps,
            key = { _, app -> app.packageName }
        ) { index, app ->
            val roleTag = if (index < 4) "STRIKER 0${index + 1}" else "SPECIAL 0${index - 3}"
            val accent = if (index < 4) palette.hudPink else palette.hudAccentDeep

            Surface(
                onClick = { onLaunchApp(app) },
                shape = ChamferedPanelShape(14.dp),
                color = palette.panelGlass,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("squad_card_${app.packageName}")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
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
                            Surface(
                                shape = SlantedPanelShape(6.dp),
                                color = accent
                            ) {
                                Text(
                                    text = roleTag,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (app.packageName in state.settings.lockedAppPackages) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "App locked",
                                    tint = palette.hudAccentDeep,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .testTag("squad_locked_badge_${app.packageName}")
                                )
                            }
                        }
                        if (state.settings.pinnedPackages.isNotEmpty()) {
                            IconButton(
                                onClick = { onUnpinApp(app) },
                                modifier = Modifier.testTag("unpin_${app.packageName}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove ${app.label} from App Squad",
                                    tint = palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (app.icon != null) {
                            Image(
                                bitmap = app.icon,
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.hudAccent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = app.label,
                                    tint = palette.hudAccentDeep
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = palette.hudAccentDeep,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "DEPLOY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.hudAccentDeep
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
