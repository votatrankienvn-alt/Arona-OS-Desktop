package com.kienpapai.aronaos.launcher.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kienpapai.aronaos.launcher.data.MomoNotificationHelper
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import com.kienpapai.aronaos.launcher.model.SenseiMemo
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.MomoChatState
import com.kienpapai.aronaos.launcher.ui.components.ChatBackupDialog
import com.kienpapai.aronaos.launcher.ui.components.SchaleOverlayHeader
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun MomoTalkScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onSelectStudent: (String) -> Unit,
    onSendMomoMessage: (String) -> Unit,
    onClearMomoError: () -> Unit,
    onAddMemo: (title: String, note: String, tag: String) -> Unit,
    onToggleMemoDone: (String) -> Unit,
    onDeleteMemo: (String) -> Unit,
    onOpenMessagingApp: () -> Unit,
    onToggleStudentNotifications: (Boolean) -> Unit,
    onNotificationsPermissionDenied: () -> Unit,
    onRefreshNotificationPermission: () -> Unit,
    onOpenRecruitDatabase: () -> Unit,
    onBuildChatBackupJson: () -> String = { "" },
    onImportChatBackup: (bytes: ByteArray, replaceExisting: Boolean) -> Unit = { _, _ -> },
    onSuppressAutoLock: () -> Unit = {},
    onShowToast: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Student Chats (Gemini), 1 = Duty Notes
    var showBackupDialog by remember { mutableStateOf(false) }
    val notificationsActive = state.settings.studentNotificationsEnabled && state.notificationsPermissionGranted
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onRefreshNotificationPermission()
        if (granted) {
            onToggleStudentNotifications(true)
        } else {
            onToggleStudentNotifications(false)
            onNotificationsPermissionDenied()
        }
    }

    BackHandler(onBack = onBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        SchaleOverlayHeader(
            title = "MomoTalk",
            subtitle = if (activeTab == 0) {
                strings.momoSubChats(state.unlockedStudents.size)
            } else {
                strings.momoSubDuties
            },
            onBack = onBack,
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { showBackupDialog = true },
                        modifier = Modifier.testTag("momotalk_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = strings.backup.chatBackupCdOpen,
                            tint = palette.hudAccentDeep
                        )
                    }
                    IconButton(
                        onClick = {
                            if (!notificationsActive &&
                                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !MomoNotificationHelper.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onToggleStudentNotifications(!notificationsActive)
                            }
                        },
                        modifier = Modifier.testTag("momotalk_notifications_button")
                    ) {
                        Icon(
                            imageVector = if (notificationsActive) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.NotificationsOff
                            },
                            contentDescription = if (notificationsActive) {
                                strings.cdNotificationsOn
                            } else {
                                strings.cdNotificationsOff
                            },
                            tint = if (notificationsActive) palette.hudPink else palette.textSecondary
                        )
                    }
                    Button(
                        onClick = onOpenMessagingApp,
                        shape = SlantedPanelShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudPink,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("open_external_comms_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("SMS", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        )

        if (showBackupDialog) {
            ChatBackupDialog(
                momoChats = state.settings.momoChats,
                lastBackupStatus = state.chatBackupStatus,
                onBuildBackupJson = onBuildChatBackupJson,
                onImportBackupBytes = onImportChatBackup,
                onSuppressAutoLock = onSuppressAutoLock,
                onShowToast = onShowToast,
                onDismiss = { showBackupDialog = false }
            )
        }

        // Sub-tab switch (Student Chats vs Duty Notes)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = { activeTab = 0 },
                shape = SlantedPanelShape(8.dp),
                color = if (activeTab == 0) palette.hudPink else palette.panelGlass,
                border = BorderStroke(1.2.dp, palette.hudPink),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("momotalk_tab_chats")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.momoTabChats,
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
                border = BorderStroke(1.2.dp, palette.hudAccentDeep),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("momotalk_tab_duties")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.momoTabDuties(state.settings.memos.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (activeTab == 1) Color.White else palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (activeTab == 0) {
            if (state.unlockedStudents.size <= 1) {
                Surface(
                    onClick = onOpenRecruitDatabase,
                    shape = SlantedPanelShape(8.dp),
                    color = palette.hudAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.hudAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                        .height(48.dp)
                        .testTag("momo_open_database_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.emptyMomoHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = strings.openDatabaseBtn,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.hudPink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            StudentChatWorkspace(
                state = state,
                onSelectStudent = onSelectStudent,
                onSendMomoMessage = onSendMomoMessage,
                onClearError = onClearMomoError,
                modifier = Modifier.weight(1f)
            )
        } else {
            DutyLogWorkspace(
                state = state,
                onAddMemo = onAddMemo,
                onToggleMemoDone = onToggleMemoDone,
                onDeleteMemo = onDeleteMemo,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StudentChatWorkspace(
    state: LauncherUiState,
    onSelectStudent: (String) -> Unit,
    onSendMomoMessage: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 4.dp)
    ) {
        val isTwoPaneTablet = resolveIsTabletDeck(state.settings.layoutMode, maxWidth) && maxWidth >= 640.dp

        if (isTwoPaneTablet) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Pane: Unlocked Student Contact List
                StudentContactList(
                    students = state.unlockedStudents,
                    selectedId = state.selectedMomoStudent.id,
                    unreadIds = state.unreadMomoStudentIds,
                    bondRankProvider = state::bondRankFor,
                    lastMessageProvider = { id -> state.messagesFor(id).lastOrNull()?.text.orEmpty() },
                    onSelectStudent = onSelectStudent,
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                )

                // Right Pane: Live Gemini Chat Thread
                StudentChatThreadPane(
                    student = state.selectedMomoStudent,
                    bondRank = state.bondRankFor(state.selectedMomoStudent.id),
                    messages = state.messagesFor(state.selectedMomoStudent.id),
                    chatState = state.momoChatState,
                    onSendMessage = onSendMomoMessage,
                    onClearError = onClearError,
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxHeight()
                )
            }
        } else {
            // Compact Phone: Horizontal contact strip + Chat Thread below
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.unlockedStudents.forEach { student ->
                        val selected = student.id == state.selectedMomoStudent.id
                        val accent = Color(student.accentHex)
                        Surface(
                            onClick = { onSelectStudent(student.id) },
                            shape = SlantedPanelShape(8.dp),
                            color = if (selected) accent else LocalShittimPalette.current.panelGlass,
                            border = BorderStroke(1.2.dp, accent),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("momo_contact_chip_${student.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else LocalShittimPalette.current.textPrimary,
                                    maxLines = 1
                                )
                                if (student.id in state.unreadMomoStudentIds) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) Color.White else LocalShittimPalette.current.hudPink
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                StudentChatThreadPane(
                    student = state.selectedMomoStudent,
                    bondRank = state.bondRankFor(state.selectedMomoStudent.id),
                    messages = state.messagesFor(state.selectedMomoStudent.id),
                    chatState = state.momoChatState,
                    onSendMessage = onSendMomoMessage,
                    onClearError = onClearError,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StudentContactList(
    students: List<StudentProfile>,
    selectedId: String,
    unreadIds: Set<String>,
    bondRankProvider: (String) -> Int,
    lastMessageProvider: (String) -> String,
    onSelectStudent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        modifier = modifier
    ) {
        LazyColumn(
            contentPadding = PaddingValues(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("momotalk_contact_list")
        ) {
            items(students, key = { it.id }) { student ->
                val selected = student.id == selectedId
                val accent = Color(student.accentHex)
                Surface(
                    onClick = { onSelectStudent(student.id) },
                    shape = ChamferedPanelShape(10.dp),
                    color = if (selected) palette.hudPink.copy(alpha = 0.16f) else palette.panelSolid.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.2.dp,
                        if (selected) palette.hudPink else palette.panelBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("momo_contact_${student.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (student.id in unreadIds) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(palette.hudPink)
                                        )
                                    }
                                    Text(
                                        text = "♥ ${bondRankProvider(student.id)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.hudPink
                                    )
                                }
                            }
                            Text(
                                text = lastMessageProvider(student.id),
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = palette.textSecondary,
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

@Composable
private fun StudentChatThreadPane(
    student: StudentProfile,
    bondRank: Int,
    messages: List<MomoChatMessage>,
    chatState: MomoChatState,
    onSendMessage: (String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val studentAccent = Color(student.accentHex)
    var inputText by remember(student.id) { mutableStateOf("") }
    val listState = rememberLazyListState()

    val isBusy = chatState is MomoChatState.Loading ||
        (chatState is MomoChatState.Streaming && chatState.studentId == student.id)

    LaunchedEffect(messages.size, chatState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Surface(
        shape = ChamferedPanelShape(16.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.hudPink.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Student Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(studentAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = student.name.take(1),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = student.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${student.academy.label} • GEMINI LIVE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = palette.hudAccentDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = SlantedPanelShape(6.dp),
                    color = palette.hudPink.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = palette.hudPink,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "BOND $bondRank",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.hudPink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("momotalk_chat_messages"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubbleRow(
                        message = msg,
                        studentName = student.name,
                        studentAccent = studentAccent
                    )
                }

                if (chatState is MomoChatState.Loading) {
                    item(key = "loading_indicator") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                color = palette.hudPink,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${student.name} is typing...",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else if (chatState is MomoChatState.Streaming && chatState.studentId == student.id) {
                    item(key = "streaming_bubble") {
                        ChatBubbleRow(
                            message = MomoChatMessage(
                                id = "streaming",
                                studentId = student.id,
                                isFromSensei = false,
                                text = chatState.partialText,
                                timestamp = "LIVE",
                                isStreaming = true
                            ),
                            studentName = student.name,
                            studentAccent = studentAccent
                        )
                    }
                }
            }

            // Error surface (transparent propagation, never mocked)
            if (chatState is MomoChatState.Error) {
                Surface(
                    shape = ChamferedPanelShape(10.dp),
                    color = palette.hudDanger.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, palette.hudDanger),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("momotalk_error_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = palette.hudDanger)
                        Text(
                            text = chatState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClearError) {
                            Text("DISMISS")
                        }
                    }
                }
            }

            // Quick Topic Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                student.quickPrompts.forEach { prompt ->
                    Surface(
                        onClick = { if (!isBusy) onSendMessage(prompt) },
                        shape = SlantedPanelShape(6.dp),
                        color = palette.hudAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, palette.hudAccent.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = palette.hudAccentDeep,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = prompt,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Message ${student.name}...") },
                    singleLine = true,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("momotalk_message_input")
                )
                Button(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onSendMessage(inputText)
                            inputText = ""
                        }
                    },
                    enabled = !isBusy && inputText.isNotBlank(),
                    shape = SlantedPanelShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.hudPink,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("momotalk_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message")
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(
    message: MomoChatMessage,
    studentName: String,
    studentAccent: Color
) {
    val palette = LocalShittimPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromSensei) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (message.isFromSensei) 14.dp else 4.dp,
                bottomEnd = if (message.isFromSensei) 4.dp else 14.dp
            ),
            color = if (message.isFromSensei) palette.hudAccentDeep else palette.panelSolid,
            border = if (message.isFromSensei) null else BorderStroke(1.2.dp, studentAccent.copy(alpha = 0.7f)),
            modifier = Modifier.widthIn(max = 380.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (!message.isFromSensei) {
                    Text(
                        text = studentName,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = studentAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isFromSensei) Color.White else palette.textPrimary
                )
            }
        }
    }
}

@Composable
private fun DutyLogWorkspace(
    state: LauncherUiState,
    onAddMemo: (title: String, note: String, tag: String) -> Unit,
    onToggleMemoDone: (String) -> Unit,
    onDeleteMemo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    var showAddDialog by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        val isTwoPaneTablet = resolveIsTabletDeck(state.settings.layoutMode, maxWidth) && maxWidth >= 640.dp

        if (isTwoPaneTablet) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                InlineDutyComposer(
                    onAddMemo = onAddMemo,
                    modifier = Modifier.weight(0.4f)
                )
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxHeight()
                        .testTag("momotalk_memo_list")
                ) {
                    items(items = state.settings.memos, key = { it.id }) { memo ->
                        MemoCard(
                            memo = memo,
                            onToggle = { onToggleMemoDone(memo.id) },
                            onDelete = { onDeleteMemo(memo.id) }
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    shape = SlantedPanelShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.hudAccentDeep,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_memo_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("NEW SCHALE DUTY NOTE")
                }

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("momotalk_memo_list")
                ) {
                    items(items = state.settings.memos, key = { it.id }) { memo ->
                        MemoCard(
                            memo = memo,
                            onToggle = { onToggleMemoDone(memo.id) },
                            onDelete = { onDeleteMemo(memo.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var selectedTag by remember { mutableStateOf("DUTY") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = palette.panelSolid,
            title = { Text("New SCHALE Duty Note", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Duty Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("memo_title_input")
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Details (optional)") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("memo_note_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddMemo(title, note, selectedTag)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("confirm_add_memo_button")
                ) {
                    Text("SAVE")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("CANCEL")
                }
            }
        )
    }
}

@Composable
private fun InlineDutyComposer(
    onAddMemo: (title: String, note: String, tag: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("DUTY") }

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "QUICK DUTY ENTRY",
                style = MaterialTheme.typography.labelLarge,
                color = palette.hudAccentDeep
            )
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Duty Title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("inline_memo_title_input")
            )
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Details (optional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("DUTY", "SYSTEM", "ARONA").forEach { tag ->
                    val active = selectedTag == tag
                    Surface(
                        onClick = { selectedTag = tag },
                        shape = SlantedPanelShape(6.dp),
                        color = if (active) palette.hudAccentDeep else palette.panelSolid,
                        border = BorderStroke(1.dp, palette.hudAccent)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else palette.textPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onAddMemo(title, note, selectedTag)
                        title = ""
                        note = ""
                    }
                },
                shape = SlantedPanelShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.hudAccentDeep,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("inline_save_memo_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("RECORD DUTY NOTE")
            }
        }
    }
}

@Composable
private fun MemoCard(
    memo: SenseiMemo,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalShittimPalette.current
    Surface(
        shape = ChamferedPanelShape(12.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            1.2.dp,
            if (memo.isDone) palette.panelBorder else palette.hudAccent.copy(alpha = 0.7f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.testTag("toggle_memo_${memo.id}")
            ) {
                Icon(
                    imageVector = if (memo.isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (memo.isDone) "Mark duty pending" else "Mark duty complete",
                    tint = if (memo.isDone) palette.hudSuccess else palette.hudAccentDeep
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.hudAccent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = memo.tag,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = palette.hudAccentDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = memo.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (memo.isDone) palette.textSecondary else palette.textPrimary,
                        textDecoration = if (memo.isDone) TextDecoration.LineThrough else TextDecoration.None
                    )
                }
                Text(
                    text = memo.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_memo_${memo.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete memo",
                    tint = palette.textSecondary
                )
            }
        }
    }
}
