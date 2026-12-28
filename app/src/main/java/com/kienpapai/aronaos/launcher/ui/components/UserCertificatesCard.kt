package com.kienpapai.aronaos.launcher.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.security.KeyChain
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.kienpapai.aronaos.launcher.data.CrlCheckStatus
import com.kienpapai.aronaos.launcher.data.TlsCertificateRepository
import com.kienpapai.aronaos.launcher.data.UserCertificateEntry
import com.kienpapai.aronaos.launcher.data.UserCertificateRepository
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun UserCertificatesCard(
    userCaCerts: List<UserCertificateEntry>,
    appVpnCerts: List<UserCertificateEntry>,
    userCertCrlStatuses: Map<String, CrlCheckStatus> = emptyMap(),
    isScanning: Boolean,
    scanError: String?,
    onRefreshUserCerts: () -> Unit,
    onKeyChainAliasSelected: (String) -> Unit,
    onRemoveKeyChainAlias: (String) -> Unit,
    onCheckUserCertCrl: (UserCertificateEntry) -> Unit = {},
    onCheckUserCertCrlFile: (UserCertificateEntry, ByteArray, String) -> Unit = { _, _, _ -> },
    onSuppressAutoLock: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup
    val context = LocalContext.current
    var pendingExportCert by remember { mutableStateOf<UserCertificateEntry?>(null) }
    var pendingCrlCert by remember { mutableStateOf<UserCertificateEntry?>(null) }

    val loadCrlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        val entry = pendingCrlCert
        pendingCrlCert = null
        if (uri == null || entry == null) return@rememberLauncherForActivityResult
        val loaded = readBoundedCrlBytes(context, uri)
        if (loaded == null) {
            onShowToast("Could not read selected CRL file.")
            return@rememberLauncherForActivityResult
        }
        onCheckUserCertCrlFile(entry, loaded.first, loaded.second)
    }

    val exportPemLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/x-pem-file")
    ) { uri: Uri? ->
        val entry = pendingExportCert
        pendingExportCert = null
        if (uri == null || entry == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(entry.publicPem.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Unable to open output stream")
        }.onSuccess {
            onShowToast("Exported public certificate for CN=${entry.subjectCn}")
        }.onFailure { err ->
            onShowToast("PEM export failed: ${err.message ?: "I/O error"}")
        }
    }

    LaunchedEffect(Unit) {
        if (userCaCerts.isEmpty() && appVpnCerts.isEmpty() && !isScanning) {
            onRefreshUserCerts()
        }
    }

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.hudAccentDeep),
        modifier = modifier
            .fillMaxWidth()
            .testTag("user_certificates_card")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = strings.userCertsTitle,
                        tint = palette.hudAccentDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.userCertsTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.hudAccentDeep
                    )
                }
            }

            Text(
                text = strings.userCertsDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            Surface(
                shape = ChamferedPanelShape(8.dp),
                color = palette.hudAccent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, palette.hudAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = palette.hudAccentDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.userCertsPolicyNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onRefreshUserCerts,
                    enabled = !isScanning,
                    shape = SlantedPanelShape(8.dp),
                    border = BorderStroke(1.2.dp, palette.hudAccentDeep),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("scan_user_certs_button")
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = palette.hudAccentDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = palette.hudAccentDeep,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = if (isScanning) strings.userCertsScanningBtn else strings.userCertsScanBtn,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.hudAccentDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        val activity = context.findActivity()
                        if (activity == null) {
                            onShowToast("Unable to open system certificate chooser.")
                            return@Button
                        }
                        onSuppressAutoLock()
                        runCatching {
                            KeyChain.choosePrivateKeyAlias(
                                activity,
                                { alias ->
                                    activity.runOnUiThread {
                                        if (!alias.isNullOrBlank()) {
                                            onKeyChainAliasSelected(alias)
                                        }
                                    }
                                },
                                null,
                                null,
                                null,
                                -1,
                                null
                            )
                        }.onFailure { err ->
                            onShowToast("KeyChain chooser unavailable: ${err.message ?: "error"}")
                        }
                    },
                    shape = SlantedPanelShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.hudAccentDeep,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pick_keychain_cert_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.VpnKey,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = strings.userCertsPickKeyChainBtn,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!scanError.isNullOrBlank()) {
                Text(
                    text = scanError,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudDanger
                )
            }

            HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.5f))

            // Section 1: User-added CA certificates from AndroidCAStore
            Text(
                text = strings.userCertsCaSection(userCaCerts.size),
                style = MaterialTheme.typography.labelLarge,
                color = palette.hudAccentDeep
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("user_ca_certs_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (userCaCerts.isEmpty()) {
                    Text(
                        text = strings.userCertsCaEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                } else {
                    userCaCerts.forEachIndexed { idx, cert ->
                        UserCertItemRow(
                            entry = cert,
                            tagPrefix = "user_ca_cert_$idx",
                            crlStatus = userCertCrlStatuses[cert.sha256Fingerprint] ?: CrlCheckStatus.Idle,
                            onCheckRemoteCrl = { onCheckUserCertCrl(cert) },
                            onPickLocalCrlFile = {
                                pendingCrlCert = cert
                                onSuppressAutoLock()
                                loadCrlLauncher.launch(arrayOf("application/pkix-crl", "application/octet-stream", "*/*"))
                            },
                            onExportPem = {
                                pendingExportCert = cert
                                onSuppressAutoLock()
                                exportPemLauncher.launch(UserCertificateRepository.suggestedPemFileName(cert))
                            },
                            onRemove = null
                        )
                    }
                }
            }

            HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.5f))

            // Section 2: App & VPN certificates granted via KeyChain
            Text(
                text = strings.userCertsAppVpnSection(appVpnCerts.size),
                style = MaterialTheme.typography.labelLarge,
                color = palette.hudPink
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("app_vpn_certs_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (appVpnCerts.isEmpty()) {
                    Text(
                        text = strings.userCertsAppVpnEmpty,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                } else {
                    appVpnCerts.forEachIndexed { idx, cert ->
                        UserCertItemRow(
                            entry = cert,
                            tagPrefix = "app_vpn_cert_$idx",
                            crlStatus = userCertCrlStatuses[cert.sha256Fingerprint] ?: CrlCheckStatus.Idle,
                            onCheckRemoteCrl = { onCheckUserCertCrl(cert) },
                            onPickLocalCrlFile = {
                                pendingCrlCert = cert
                                onSuppressAutoLock()
                                loadCrlLauncher.launch(arrayOf("application/pkix-crl", "application/octet-stream", "*/*"))
                            },
                            onExportPem = {
                                pendingExportCert = cert
                                onSuppressAutoLock()
                                exportPemLauncher.launch(UserCertificateRepository.suggestedPemFileName(cert))
                            },
                            onRemove = { onRemoveKeyChainAlias(cert.alias) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserCertItemRow(
    entry: UserCertificateEntry,
    tagPrefix: String,
    crlStatus: CrlCheckStatus,
    onCheckRemoteCrl: () -> Unit,
    onPickLocalCrlFile: () -> Unit,
    onExportPem: () -> Unit,
    onRemove: (() -> Unit)?
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup
    var expanded by remember(entry.alias, entry.sha256Fingerprint) { mutableStateOf(false) }
    val statusColor = if (entry.isValidNow) palette.hudSuccess else palette.hudDanger

    Surface(
        onClick = { expanded = !expanded },
        shape = ChamferedPanelShape(10.dp),
        color = palette.panelSolid.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tagPrefix)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.subjectCn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${strings.userCertsIssuerLabel}: ${entry.issuerCn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = SlantedPanelShape(4.dp),
                        color = statusColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (entry.isValidNow) strings.userCertsValidBadge else strings.userCertsExpiredBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (entry.isCa) {
                        Surface(
                            shape = SlantedPanelShape(4.dp),
                            color = palette.hudAccent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = strings.userCertsCaFlagBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.hudAccentDeep,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (expanded) {
                HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.4f))
                val keySpec = if (entry.keySizeBits > 0) {
                    "${entry.keyAlgorithm} ${entry.keySizeBits}-bit"
                } else {
                    entry.keyAlgorithm
                }
                val details = buildString {
                    append("${strings.userCertsAliasLabel}: ${entry.alias}\n")
                    if (entry.organization.isNotBlank()) {
                        append("${strings.userCertsOrgLabel}: ${entry.organization}\n")
                    }
                    append("${strings.userCertsValidLabel}: ${entry.validFrom} → ${entry.validUntil}\n")
                    append("${strings.userCertsKeyLabel}: $keySpec  |  ${strings.userCertsChainLabel}: ${entry.chainLength}\n")
                    append("${strings.userCertsSerialLabel}: ${entry.serialHex}\n")
                    append("${strings.userCertsFingerprintLabel}: ${TlsCertificateRepository.shortenFingerprint(entry.sha256Fingerprint)}")
                }
                Text(
                    text = details,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary
                )

                if (entry.extendedKeyUsage.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        entry.extendedKeyUsage.forEach { usage ->
                            Surface(
                                shape = SlantedPanelShape(4.dp),
                                color = palette.hudAccentDeep.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, palette.hudAccentDeep.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = usage,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.hudAccentDeep,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.4f))

                CrlCheckControls(
                    distributionPoints = entry.crlDistributionPoints,
                    status = crlStatus,
                    tagPrefix = tagPrefix,
                    onCheckRemoteCrl = onCheckRemoteCrl,
                    onPickLocalCrlFile = onPickLocalCrlFile
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onExportPem,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("${tagPrefix}_export_pem")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(strings.userCertsExportPemBtn, style = MaterialTheme.typography.labelSmall)
                    }
                    if (onRemove != null) {
                        TextButton(
                            onClick = onRemove,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("${tagPrefix}_remove")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = palette.hudDanger,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                strings.userCertsRemoveBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.hudDanger
                            )
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
