package com.kienpapai.aronaos.launcher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.unit.sp
import com.kienpapai.aronaos.launcher.model.Academy
import com.kienpapai.aronaos.launcher.model.AvailabilityType
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.StudentFilterMode
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.model.StudentTypeFilter
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun StudentDatabasePane(
    state: LauncherUiState,
    onExchangeEligmaForEleph: (studentId: String, amount: Int) -> Unit,
    onUnlockWithEleph: (studentId: String) -> Unit,
    onChatWithStudent: (studentId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(StudentFilterMode.ALL) }
    var typeFilter by remember { mutableStateOf(StudentTypeFilter.ALL) }
    var academyFilter by remember { mutableStateOf<Academy?>(null) }

    val filteredStudents by remember(
        state.allStudents,
        state.settings.unlockedStudentIds,
        searchQuery,
        filterMode,
        typeFilter,
        academyFilter
    ) {
        derivedStateOf {
            val q = searchQuery.trim()
            state.allStudents.filter { student ->
                val isOwned = student.id in state.settings.unlockedStudentIds
                val matchesStatus = when (filterMode) {
                    StudentFilterMode.ALL -> true
                    StudentFilterMode.LOCKED -> !isOwned
                    StudentFilterMode.OWNED -> isOwned
                }
                val matchesType = when (typeFilter) {
                    StudentTypeFilter.ALL -> true
                    StudentTypeFilter.STANDARD -> student.availability == AvailabilityType.STANDARD
                    StudentTypeFilter.EVENT_LIMITED ->
                        student.availability == AvailabilityType.LIMITED ||
                            student.availability == AvailabilityType.FEST
                    StudentTypeFilter.WELFARE -> student.availability == AvailabilityType.WELFARE
                    StudentTypeFilter.COLLAB -> student.availability == AvailabilityType.COLLAB
                }
                val matchesAcademy = academyFilter == null || student.academy == academyFilter
                val matchesQuery = q.isEmpty() ||
                    student.name.contains(q, ignoreCase = true) ||
                    student.fullName.contains(q, ignoreCase = true) ||
                    student.academy.label.contains(q, ignoreCase = true) ||
                    student.exSkillName.contains(q, ignoreCase = true)
                matchesStatus && matchesType && matchesAcademy && matchesQuery
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .widthIn(max = 1080.dp)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Summary & strict unlock policy notice
        Surface(
            shape = ChamferedPanelShape(12.dp),
            color = palette.panelGlass,
            border = BorderStroke(1.2.dp, palette.panelBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.dbCountLabel(filteredStudents.size, state.allStudents.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.hudAccentDeep
                    )
                    Text(
                        text = strings.strictUnlockHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.size(8.dp))
                Surface(
                    shape = SlantedPanelShape(6.dp),
                    color = palette.hudPink.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, palette.hudPink)
                ) {
                    Text(
                        text = strings.eligmaLabel(state.settings.eligma),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.hudPink,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(strings.dbSearchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("student_db_search")
        )

        // Ownership status filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val statusOptions = listOf(
                StudentFilterMode.ALL to strings.dbFilterAll,
                StudentFilterMode.LOCKED to strings.dbFilterLocked,
                StudentFilterMode.OWNED to strings.dbFilterOwned
            )
            statusOptions.forEach { (mode, label) ->
                val selected = filterMode == mode
                Surface(
                    onClick = { filterMode = mode },
                    shape = SlantedPanelShape(8.dp),
                    color = if (selected) palette.hudAccentDeep else palette.panelGlass,
                    border = BorderStroke(1.2.dp, palette.hudAccent),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("db_filter_${mode.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Availability type filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val typeOptions = listOf(
                StudentTypeFilter.ALL to strings.dbTypeAll,
                StudentTypeFilter.STANDARD to strings.dbTypeStandard,
                StudentTypeFilter.EVENT_LIMITED to strings.dbTypeEvent,
                StudentTypeFilter.WELFARE to strings.dbTypeWelfare,
                StudentTypeFilter.COLLAB to strings.dbTypeCollab
            )
            typeOptions.forEach { (filter, label) ->
                val selected = typeFilter == filter
                Surface(
                    onClick = { typeFilter = filter },
                    shape = SlantedPanelShape(6.dp),
                    color = if (selected) palette.hudPink else palette.panelGlass,
                    border = BorderStroke(1.dp, if (selected) palette.hudPink else palette.panelBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("db_type_${filter.name.lowercase()}")
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color.White else palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Academy filter row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChipPill(
                label = strings.dbAllAcademies,
                selected = academyFilter == null,
                onClick = { academyFilter = null }
            )
            Academy.entries.forEach { academy ->
                FilterChipPill(
                    label = academy.shortLabel,
                    selected = academyFilter == academy,
                    onClick = { academyFilter = academy }
                )
            }
        }

        // Student grid
        if (filteredStudents.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.dbNoStudentsFound,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 260.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("student_database_grid")
            ) {
                items(filteredStudents, key = { it.id }) { student ->
                    val isOwned = student.id in state.settings.unlockedStudentIds
                    val elephOwned = state.elephFor(student.id)
                    StudentDatabaseCard(
                        student = student,
                        isOwned = isOwned,
                        elephOwned = elephOwned,
                        eligmaAvailable = state.settings.eligma,
                        onExchangeEligma = { amount -> onExchangeEligmaForEleph(student.id, amount) },
                        onUnlockWithEleph = { onUnlockWithEleph(student.id) },
                        onChat = { onChatWithStudent(student.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalShittimPalette.current
    Surface(
        onClick = onClick,
        shape = SlantedPanelShape(6.dp),
        color = if (selected) palette.hudAccent else palette.panelSolid.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, if (selected) palette.hudAccentDeep else palette.panelBorder),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else palette.textPrimary,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun StudentDatabaseCard(
    student: StudentProfile,
    isOwned: Boolean,
    elephOwned: Int,
    eligmaAvailable: Int,
    onExchangeEligma: (Int) -> Unit,
    onUnlockWithEleph: () -> Unit,
    onChat: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val accent = Color(student.accentHex)
    val unlockCost = student.elephUnlockCost
    val canUnlock = !isOwned && unlockCost > 0 && elephOwned >= unlockCost
    val availabilityColor = when (student.availability) {
        AvailabilityType.STANDARD -> palette.hudAccentDeep
        AvailabilityType.LIMITED -> palette.hudPink
        AvailabilityType.FEST -> Color(0xFF9C27B0)
        AvailabilityType.WELFARE -> palette.hudSuccess
        AvailabilityType.COLLAB -> Color(0xFFFF6D00)
        AvailabilityType.SYSTEM -> palette.hudAccent
    }

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            width = if (canUnlock || student.baseStars == 3 && isOwned) 1.8.dp else 1.2.dp,
            color = when {
                canUnlock -> palette.hudPink
                isOwned -> accent.copy(alpha = 0.75f)
                else -> palette.panelBorder
            }
        ),
        shadowElevation = if (canUnlock) 6.dp else 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("db_card_${student.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: avatar + name + availability badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (isOwned) accent else accent.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isOwned) {
                        Text(
                            text = student.name.take(1),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = strings.lockedStatusLabel,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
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
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "★".repeat(student.baseStars),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (student.baseStars == 3) palette.hudPink else palette.hudGold
                        )
                    }
                    Text(
                        text = "${student.academy.shortLabel} • ${student.role.label} • ${student.tacticalClass.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = availabilityColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, availabilityColor.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = student.availability.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = availabilityColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // EX skill line
            Text(
                text = "EX ${student.exSkillCost}: ${student.exSkillName} (${student.attackType.label})",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (isOwned) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = palette.hudSuccess,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${strings.ownedStatusLabel} • ${strings.elephOwnedLabel(elephOwned)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.hudSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onChat,
                        shape = SlantedPanelShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudPink,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("db_chat_${student.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(strings.chatBtn, style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                // Eleph progress bar + Eligma exchange + Unlock button
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.elephProgressLabel(elephOwned, unlockCost),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (canUnlock) palette.hudPink else palette.hudAccentDeep,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.lockedStatusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = palette.textSecondary
                        )
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (unlockCost > 0) (elephOwned.toFloat() / unlockCost).coerceIn(0f, 1f) else 1f
                        },
                        color = if (canUnlock) palette.hudPink else palette.hudAccent,
                        trackColor = palette.panelBorder.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onExchangeEligma(1) },
                            enabled = eligmaAvailable >= 1,
                            shape = SlantedPanelShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("db_exchange_1_${student.id}")
                        ) {
                            Text("+1", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onExchangeEligma(10) },
                            enabled = eligmaAvailable >= 10,
                            shape = SlantedPanelShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("db_exchange_10_${student.id}")
                        ) {
                            Text("+10", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        Button(
                            onClick = onUnlockWithEleph,
                            enabled = canUnlock,
                            shape = SlantedPanelShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.hudPink,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("db_unlock_${student.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = strings.unlockWithElephBtn(unlockCost),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
