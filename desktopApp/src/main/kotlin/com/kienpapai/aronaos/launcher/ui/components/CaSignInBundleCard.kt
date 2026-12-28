package com.kienpapai.aronaos.launcher.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.kienpapai.aronaos.launcher.model.CaVerificationProgress
import com.kienpapai.aronaos.launcher.model.EnrolledCaBundleInfo
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun CaSignInBundleCard(
    caBundle: EnrolledCaBundleInfo,
    progress: CaVerificationProgress,
    onEnrollCaSlot: (slot: Int, bytes: ByteArray, fileName: String?, password: String?, onPasswordNeeded: () -> Unit) -> Unit,
    onEnrollOfflineCrl: (bytes: ByteArray, fileName: String) -> Unit,
    onClearCaBundle: () -> Unit,
    onTestPipeline: () -> Unit,
    onSuppressAutoLock: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup
    val context = LocalContext.current

    var activeSlot by remember { mutableIntStateOf(0) }
    var pendingPkcs12Bytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingPkcs12Name by remember { mutableStateOf<String?>(null) }
    var pendingPkcs12Slot by remember { mutableIntStateOf(0) }

    val caPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val bytes = readBoundedBytes(context.contentResolver.openInputStream(uri))
            val name = uri.lastPathSegment
            val slot = activeSlot
            onEnrollCaSlot(slot, bytes, name, null) {
                pendingPkcs12Bytes = bytes
                pendingPkcs12Name = name
                pendingPkcs12Slot = slot
            }
        }.onFailure {
            onShowToast("Could not read selected CA certificate file.")
        }
    }

    val crlPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val loaded = readBoundedCrlBytes(context, uri)
        if (loaded == null) {
            onShowToast("Could not read selected CRL file.")
            return@rememberLauncherForActivityResult
        }
        onEnrollOfflineCrl(loaded.first, loaded.second)
    }

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            1.5.dp,
            when {
                progress.hasFailed -> palette.hudDanger
                caBundle.isCompleteThreeCaBundle -> palette.hudSuccess
                else -> palette.hudAccentDeep
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("ca_signin_bundle_card")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountTree,
                        contentDescription = strings.caPipelineTitle,
                        tint = palette.hudAccentDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.caPipelineTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.hudAccentDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = SlantedPanelShape(6.dp),
                    color = if (caBundle.isCompleteThreeCaBundle) {
                        palette.hudSuccess.copy(alpha = 0.16f)
                    } else {
                        palette.hudAccent.copy(alpha = 0.14f)
                    }
                ) {
                    Text(
                        text = "${caBundle.enrolledCount}/3 CA",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (caBundle.isCompleteThreeCaBundle) palette.hudSuccess else palette.hudAccentDeep,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = strings.caPipelineDesc,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )

            // Live 3-step verification status bar
            CaVerificationStatusBar(
                progress = progress,
                tagPrefix = "settings_ca_status"
            )

            // 3 CA Slots + Optional Offline CRL
            CaSlotRow(
                label = strings.caPrimarySlotLabel,
                valueText = if (caBundle.hasPrimaryCa) "CN=${caBundle.primaryCaCn}" else strings.caNotSetLabel,
                isSet = caBundle.hasPrimaryCa,
                buttonLabel = strings.caPickBtn,
                tag = "ca_slot_primary_button",
                onPick = {
                    activeSlot = 0
                    onSuppressAutoLock()
                    caPickerLauncher.launch(arrayOf("*/*"))
                }
            )
            CaSlotRow(
                label = strings.caChain1SlotLabel,
                valueText = if (caBundle.hasChainCa1) "CN=${caBundle.chainCa1Cn}" else strings.caNotSetLabel,
                isSet = caBundle.hasChainCa1,
                buttonLabel = strings.caPickBtn,
                tag = "ca_slot_chain1_button",
                onPick = {
                    activeSlot = 1
                    onSuppressAutoLock()
                    caPickerLauncher.launch(arrayOf("*/*"))
                }
            )
            CaSlotRow(
                label = strings.caChain2SlotLabel,
                valueText = if (caBundle.hasChainCa2) "CN=${caBundle.chainCa2Cn}" else strings.caNotSetLabel,
                isSet = caBundle.hasChainCa2,
                buttonLabel = strings.caPickBtn,
                tag = "ca_slot_chain2_button",
                onPick = {
                    activeSlot = 2
                    onSuppressAutoLock()
                    caPickerLauncher.launch(arrayOf("*/*"))
                }
            )
            CaSlotRow(
                label = strings.caOfflineCrlSlotLabel,
                valueText = if (caBundle.hasOfflineCrl) caBundle.offlineCrlName.ifBlank { "enrolled.crl" } else strings.caNotSetLabel,
                isSet = caBundle.hasOfflineCrl,
                buttonLabel = strings.caPickBtn,
                tag = "ca_slot_crl_button",
                onPick = {
                    onSuppressAutoLock()
                    crlPickerLauncher.launch(arrayOf("application/pkix-crl", "application/octet-stream", "*/*"))
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onTestPipeline,
                    enabled = caBundle.hasPrimaryCa && !progress.isRunning,
                    shape = SlantedPanelShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.hudAccentDeep,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ca_test_pipeline_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FactCheck,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        strings.caTestPipelineBtn,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (caBundle.isAnyConfigured) {
                    OutlinedButton(
                        onClick = onClearCaBundle,
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("ca_clear_bundle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.caClearBtn, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }

    pendingPkcs12Bytes?.let { bytes ->
        Pkcs12PassphraseDialog(
            onSubmit = { passphrase ->
                onEnrollCaSlot(pendingPkcs12Slot, bytes, pendingPkcs12Name, passphrase) {}
                pendingPkcs12Bytes = null
                pendingPkcs12Name = null
            },
            onDismiss = {
                pendingPkcs12Bytes = null
                pendingPkcs12Name = null
            }
        )
    }
}

@Composable
private fun CaSlotRow(
    label: String,
    valueText: String,
    isSet: Boolean,
    buttonLabel: String,
    tag: String,
    onPick: () -> Unit
) {
    val palette = LocalShittimPalette.current
    Surface(
        shape = SlantedPanelShape(8.dp),
        color = palette.panelSolid.copy(alpha = 0.85f),
        border = BorderStroke(
            1.dp,
            if (isSet) palette.hudSuccess.copy(alpha = 0.55f) else palette.panelBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isSet) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = palette.hudSuccess,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSet) palette.hudSuccess else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = onPick,
                shape = SlantedPanelShape(6.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(tag)
            ) {
                Icon(
                    imageVector = Icons.Default.UploadFile,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(buttonLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
