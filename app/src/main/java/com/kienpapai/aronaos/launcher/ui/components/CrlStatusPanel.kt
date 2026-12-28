package com.kienpapai.aronaos.launcher.ui.components

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kienpapai.aronaos.launcher.data.CrlCheckManager
import com.kienpapai.aronaos.launcher.data.CrlCheckStatus
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape
import java.io.ByteArrayOutputStream

@Composable
fun CrlCheckControls(
    distributionPoints: List<String>,
    status: CrlCheckStatus,
    tagPrefix: String,
    onCheckRemoteCrl: () -> Unit,
    onPickLocalCrlFile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup
    val isChecking = status is CrlCheckStatus.Checking

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = if (distributionPoints.isEmpty()) {
                "${strings.crlDpLabel}: ${strings.crlDpNone}"
            } else {
                "${strings.crlDpLabel}: ${distributionPoints.joinToString("\n")}"
            },
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCheckRemoteCrl,
                enabled = !isChecking,
                shape = SlantedPanelShape(8.dp),
                border = BorderStroke(1.2.dp, palette.hudAccentDeep),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_check_crl")
            ) {
                if (isChecking) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        color = palette.hudAccentDeep,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FactCheck,
                        contentDescription = null,
                        tint = palette.hudAccentDeep,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = if (isChecking) strings.crlCheckingBtn else strings.crlCheckBtn,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudAccentDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = onPickLocalCrlFile,
                enabled = !isChecking,
                shape = SlantedPanelShape(8.dp),
                border = BorderStroke(1.2.dp, palette.hudPink),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_load_crl_file")
            ) {
                Icon(
                    imageVector = Icons.Default.UploadFile,
                    contentDescription = null,
                    tint = palette.hudPink,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = strings.crlLoadFileBtn,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudPink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (status !is CrlCheckStatus.Idle && status !is CrlCheckStatus.Checking) {
            CrlStatusBanner(
                status = status,
                tag = "${tagPrefix}_crl_result"
            )
        }
    }
}

@Composable
private fun CrlStatusBanner(
    status: CrlCheckStatus,
    tag: String
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup

    val accent = when (status) {
        is CrlCheckStatus.NotRevoked -> if (status.isStale) palette.hudAccentDeep else palette.hudSuccess
        is CrlCheckStatus.Revoked -> palette.hudDanger
        is CrlCheckStatus.CleartextBlocked -> palette.hudAccentDeep
        is CrlCheckStatus.NoDistributionPoints -> palette.textSecondary
        is CrlCheckStatus.Failed -> palette.hudDanger
        else -> palette.hudAccentDeep
    }
    val icon = when (status) {
        is CrlCheckStatus.NotRevoked -> if (status.isStale) Icons.Default.GppMaybe else Icons.Default.VerifiedUser
        is CrlCheckStatus.Revoked -> Icons.Default.GppBad
        is CrlCheckStatus.Failed -> Icons.Default.GppMaybe
        else -> Icons.AutoMirrored.Filled.FactCheck
    }
    val badge = when (status) {
        is CrlCheckStatus.NotRevoked -> if (status.isStale) strings.crlStaleBadge else strings.crlNotRevokedBadge
        is CrlCheckStatus.Revoked -> strings.crlRevokedBadge
        is CrlCheckStatus.CleartextBlocked -> strings.crlHttpBlockedBadge
        is CrlCheckStatus.NoDistributionPoints -> strings.crlNoDpBadge
        is CrlCheckStatus.Failed -> strings.crlFailedBadge
        else -> ""
    }
    val detail = when (status) {
        is CrlCheckStatus.NotRevoked ->
            "${strings.crlIssuerLabel}: ${status.crlIssuerCn}\n" +
                "${strings.crlWindowLabel}: ${status.thisUpdate} → ${status.nextUpdate}  |  ${strings.crlEntriesLabel}: ${status.revokedEntriesCount}"
        is CrlCheckStatus.Revoked ->
            "${strings.crlIssuerLabel}: ${status.crlIssuerCn}\n" +
                "${strings.crlRevokedDateLabel}: ${status.revocationDate}  |  ${strings.crlReasonLabel}: ${status.reason}"
        is CrlCheckStatus.CleartextBlocked ->
            "${status.message}\n${status.httpUrls.joinToString("\n")}"
        is CrlCheckStatus.NoDistributionPoints -> status.message
        is CrlCheckStatus.Failed -> status.reason
        else -> ""
    }

    Surface(
        shape = ChamferedPanelShape(8.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = badge,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
            if (detail.isNotBlank()) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary
                )
            }
        }
    }
}

fun readBoundedCrlBytes(context: Context, uri: Uri): Pair<ByteArray, String>? = runCatching {
    val fileName = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
        ?: uri.lastPathSegment
        ?: "local.crl"
    val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > CrlCheckManager.MAX_CRL_BYTES + 1) {
                out.write(buf, 0, (read - (total - (CrlCheckManager.MAX_CRL_BYTES + 1))).coerceAtLeast(0))
                break
            }
            out.write(buf, 0, read)
        }
        out.toByteArray()
    } ?: return@runCatching null
    bytes to fileName
}.getOrNull()
