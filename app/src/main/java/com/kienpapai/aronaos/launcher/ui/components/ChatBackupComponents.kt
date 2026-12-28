package com.kienpapai.aronaos.launcher.ui.components

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kienpapai.aronaos.launcher.data.ChatBackupManager
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.MomoChatMessage
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape
import java.io.ByteArrayOutputStream

@Composable
fun ChatBackupSettingsCard(
    momoChats: Map<String, List<MomoChatMessage>>,
    lastBackupStatus: String?,
    onBuildBackupJson: () -> String,
    onImportBackupBytes: (bytes: ByteArray, replaceExisting: Boolean) -> Unit,
    onSuppressAutoLock: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.hudPink),
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_backup_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = strings.chatBackupTitle,
                    tint = palette.hudPink,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.chatBackupTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.hudPink
                )
            }
            ChatBackupControlsBody(
                momoChats = momoChats,
                lastBackupStatus = lastBackupStatus,
                onBuildBackupJson = onBuildBackupJson,
                onImportBackupBytes = onImportBackupBytes,
                onSuppressAutoLock = onSuppressAutoLock,
                onShowToast = onShowToast
            )
        }
    }
}

@Composable
fun ChatBackupDialog(
    momoChats: Map<String, List<MomoChatMessage>>,
    lastBackupStatus: String?,
    onBuildBackupJson: () -> String,
    onImportBackupBytes: (bytes: ByteArray, replaceExisting: Boolean) -> Unit,
    onSuppressAutoLock: () -> Unit,
    onShowToast: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = ChamferedPanelShape(16.dp),
            color = palette.panelSolid,
            border = BorderStroke(1.5.dp, palette.hudPink),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .testTag("chat_backup_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = palette.hudPink,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = strings.chatBackupDialogTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                }

                ChatBackupControlsBody(
                    momoChats = momoChats,
                    lastBackupStatus = lastBackupStatus,
                    onBuildBackupJson = onBuildBackupJson,
                    onImportBackupBytes = onImportBackupBytes,
                    onSuppressAutoLock = onSuppressAutoLock,
                    onShowToast = onShowToast
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("chat_backup_close_button")
                    ) {
                        Text(strings.chatBackupCloseBtn, color = palette.hudAccentDeep)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBackupControlsBody(
    momoChats: Map<String, List<MomoChatMessage>>,
    lastBackupStatus: String?,
    onBuildBackupJson: () -> String,
    onImportBackupBytes: (bytes: ByteArray, replaceExisting: Boolean) -> Unit,
    onSuppressAutoLock: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup
    val context = LocalContext.current
    var replaceExisting by remember { mutableStateOf(false) }
    val summary = remember(momoChats) { ChatBackupManager.summarize(momoChats) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val payload = onBuildBackupJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Unable to open output stream")
        }.onSuccess {
            onShowToast("Exported ${summary.messageCount} message(s) to backup file.")
        }.onFailure { err ->
            onShowToast("Backup export failed: ${err.message ?: "I/O error"}")
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val bytes = readBoundedBytes(context, uri, ChatBackupManager.MAX_BACKUP_BYTES)
        if (bytes == null) {
            onShowToast("Could not read selected file.")
            return@rememberLauncherForActivityResult
        }
        onImportBackupBytes(bytes, replaceExisting)
    }

    Text(
        text = strings.chatBackupDesc,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textSecondary
    )

    Surface(
        shape = ChamferedPanelShape(8.dp),
        color = palette.panelSolid.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, palette.hudPink.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_backup_status_box")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = strings.chatBackupSummary(summary.threadCount, summary.messageCount),
                style = MaterialTheme.typography.labelLarge,
                color = palette.textPrimary
            )
            Text(
                text = if (!lastBackupStatus.isNullOrBlank()) {
                    lastBackupStatus
                } else if (summary.messageCount == 0) {
                    strings.chatBackupEmptyNotice
                } else {
                    strings.chatBackupSafHint
                },
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }
    }

    // Merge vs Replace toggle
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = { replaceExisting = false },
            shape = SlantedPanelShape(8.dp),
            color = if (!replaceExisting) palette.hudAccentDeep else palette.panelGlass,
            border = BorderStroke(1.2.dp, if (!replaceExisting) palette.hudAccent else palette.panelBorder),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("chat_backup_mode_merge")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = strings.chatBackupModeMerge,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (!replaceExisting) Color.White else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Surface(
            onClick = { replaceExisting = true },
            shape = SlantedPanelShape(8.dp),
            color = if (replaceExisting) palette.hudPink else palette.panelGlass,
            border = BorderStroke(1.2.dp, if (replaceExisting) palette.hudPink else palette.panelBorder),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("chat_backup_mode_replace")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = strings.chatBackupModeReplace,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (replaceExisting) Color.White else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    Button(
        onClick = {
            onSuppressAutoLock()
            exportLauncher.launch(ChatBackupManager.suggestedFileName())
        },
        shape = SlantedPanelShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.hudPink,
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("export_chat_backup_button")
    ) {
        Icon(
            imageVector = Icons.Default.Download,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(strings.chatBackupExportBtn, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }

    OutlinedButton(
        onClick = {
            onSuppressAutoLock()
            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
        },
        shape = SlantedPanelShape(8.dp),
        border = BorderStroke(1.5.dp, palette.hudAccentDeep),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("import_chat_backup_button")
    ) {
        Icon(
            imageVector = Icons.Default.CloudUpload,
            contentDescription = null,
            tint = palette.hudAccentDeep,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            strings.chatBackupImportBtn,
            style = MaterialTheme.typography.labelLarge,
            color = palette.hudAccentDeep,
            maxLines = 1
        )
    }
}

private fun readBoundedBytes(context: Context, uri: Uri, maxBytes: Int): ByteArray? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { input ->
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes + 1) {
                // Return oversize marker so ChatBackupManager produces a clean validation message
                out.write(buf, 0, (read - (total - (maxBytes + 1))).coerceAtLeast(0))
                break
            }
            out.write(buf, 0, read)
        }
        out.toByteArray()
    }
}.getOrNull()
