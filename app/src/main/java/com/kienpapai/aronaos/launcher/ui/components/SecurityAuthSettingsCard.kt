package com.kienpapai.aronaos.launcher.ui.components

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SwipeRight
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kienpapai.aronaos.launcher.data.BiometricAuthHelper
import com.kienpapai.aronaos.launcher.data.CredentialCrypto
import com.kienpapai.aronaos.launcher.data.TlsClientCertManager
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.BiometricAvailability
import com.kienpapai.aronaos.launcher.model.EnrolledTlsCertInfo
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.TlsCertOrigin
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecurityAuthSettingsCard(
    authMethod: AuthMethod,
    hasHashedCredential: Boolean,
    enrolledTlsCert: EnrolledTlsCertInfo,
    senseiName: String,
    onSelectAuthMethod: (AuthMethod) -> Unit,
    onEnrollPattern: (List<Int>) -> Unit,
    onEnrollPin: (String) -> Unit,
    onEnrollPassword: (String) -> Unit,
    onGenerateInternalTlsCert: (String) -> Unit,
    onImportExternalTlsCert: (bytes: ByteArray, fileName: String?, password: String?, onPasswordNeeded: () -> Unit) -> Unit,
    onClearAuthCredential: () -> Unit,
    onLockNow: () -> Unit,
    onSuppressAutoLock: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var showPatternDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showInternalCertDialog by remember { mutableStateOf(false) }
    var pendingPkcs12Bytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingPkcs12Name by remember { mutableStateOf<String?>(null) }

    val importCertLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val bytes = readBoundedBytes(context.contentResolver.openInputStream(uri))
            val name = uri.lastPathSegment
            onImportExternalTlsCert(bytes, name, null) {
                pendingPkcs12Bytes = bytes
                pendingPkcs12Name = name
            }
        }.onFailure {
            onShowToast("Could not read selected certificate file.")
        }
    }

    val exportCertLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/x-pem-file")
    ) { uri ->
        if (uri == null || enrolledTlsCert.publicPem.isBlank()) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(enrolledTlsCert.publicPem.toByteArray(Charsets.UTF_8))
            }
            onShowToast("Exported public X.509 certificate (.pem)")
        }.onFailure {
            onShowToast("Could not export certificate file.")
        }
    }

    val bioAvailability = remember(authMethod) {
        if (authMethod == AuthMethod.FINGERPRINT || authMethod == AuthMethod.FACE) {
            BiometricAuthHelper.checkAvailability(context, authMethod)
        } else {
            null
        }
    }

    Surface(
        shape = ChamferedPanelShape(14.dp),
        color = palette.panelGlass,
        border = BorderStroke(
            1.5.dp,
            if (authMethod != AuthMethod.NONE) palette.hudAccent else palette.panelBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("security_auth_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = if (authMethod != AuthMethod.NONE) palette.hudAccentDeep else palette.textSecondary
                    )
                    Text(
                        text = strings.authHeaderTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.hudAccentDeep
                    )
                }
                Surface(
                    shape = SlantedPanelShape(6.dp),
                    color = if (authMethod != AuthMethod.NONE) palette.hudSuccess.copy(alpha = 0.16f) else palette.panelSolid,
                    border = BorderStroke(
                        1.dp,
                        if (authMethod != AuthMethod.NONE) palette.hudSuccess else palette.panelBorder
                    )
                ) {
                    Text(
                        text = "${strings.authActivePrefix}: ${strings.authMethodLabel(authMethod)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (authMethod != AuthMethod.NONE) palette.hudSuccess else palette.textSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = strings.authHeaderDesc,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )

            // All 8 Login Method Chips (>= 48.dp touch height)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuthMethod.entries.forEach { method ->
                    val selected = authMethod == method
                    Surface(
                        onClick = {
                            when (method) {
                                AuthMethod.NONE -> onSelectAuthMethod(AuthMethod.NONE)
                                AuthMethod.SWIPE -> onSelectAuthMethod(AuthMethod.SWIPE)
                                AuthMethod.PATTERN -> showPatternDialog = true
                                AuthMethod.PIN -> showPinDialog = true
                                AuthMethod.PASSWORD -> showPasswordDialog = true
                                AuthMethod.FINGERPRINT -> onSelectAuthMethod(AuthMethod.FINGERPRINT)
                                AuthMethod.FACE -> onSelectAuthMethod(AuthMethod.FACE)
                                AuthMethod.TLS_CERT -> {
                                    if (enrolledTlsCert.isEnrolled) {
                                        onSelectAuthMethod(AuthMethod.TLS_CERT)
                                    } else {
                                        showInternalCertDialog = true
                                    }
                                }
                            }
                        },
                        shape = SlantedPanelShape(8.dp),
                        color = if (selected) palette.hudAccentDeep else palette.panelSolid,
                        border = BorderStroke(
                            1.2.dp,
                            if (selected) palette.hudAccent else palette.panelBorder
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("auth_method_${method.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = iconForAuthMethod(method),
                                contentDescription = null,
                                tint = if (selected) Color.White else palette.hudAccentDeep,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = strings.authMethodLabel(method),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else palette.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Contextual section for Pattern / PIN / Password update
            if (authMethod == AuthMethod.PATTERN || authMethod == AuthMethod.PIN || authMethod == AuthMethod.PASSWORD) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasHashedCredential) {
                            "${strings.authMethodLabel(authMethod)} • PBKDF2-SHA256"
                        } else {
                            "Credential required"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    OutlinedButton(
                        onClick = {
                            when (authMethod) {
                                AuthMethod.PATTERN -> showPatternDialog = true
                                AuthMethod.PIN -> showPinDialog = true
                                AuthMethod.PASSWORD -> showPasswordDialog = true
                                AuthMethod.NONE,
                                AuthMethod.SWIPE,
                                AuthMethod.FINGERPRINT,
                                AuthMethod.FACE,
                                AuthMethod.TLS_CERT -> Unit
                            }
                        },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.authUpdateCredBtn)
                    }
                }
            }

            // Contextual Biometric availability section
            if (bioAvailability != null) {
                Surface(
                    shape = SlantedPanelShape(8.dp),
                    color = palette.panelSolid.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (bioAvailability is BiometricAvailability.Available) palette.hudSuccess else palette.hudPink
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (bioAvailability) {
                                BiometricAvailability.Available -> strings.authBioAvailable
                                BiometricAvailability.NoneEnrolled -> strings.authBioNoneEnrolled
                                is BiometricAvailability.Unavailable -> strings.authBioUnavailable(bioAvailability.reason)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (bioAvailability is BiometricAvailability.NoneEnrolled) {
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = {
                                    onSuppressAutoLock()
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                                    }
                                },
                                shape = SlantedPanelShape(8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(strings.authBioSetupBtn, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.5f))

            // TLS Client Certificate Management (always visible for easy creation / import)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = palette.hudAccentDeep,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.authTlsCertLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary
                    )
                }

                if (enrolledTlsCert.isEnrolled) {
                    Surface(
                        shape = SlantedPanelShape(8.dp),
                        color = palette.panelSolid.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, palette.hudSuccess.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enrolled_tls_cert_info")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.hudSuccess,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (enrolledTlsCert.origin == TlsCertOrigin.INTERNAL) {
                                        strings.authTlsOriginInternal
                                    } else {
                                        strings.authTlsOriginExternal
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.hudSuccess
                                )
                            }
                            Text(
                                text = "${strings.authTlsSubjectLabel}: CN=${enrolledTlsCert.subjectCn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${strings.tlsValidUntilLabel}: ${enrolledTlsCert.validFrom} → ${enrolledTlsCert.validUntil}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                            Text(
                                text = "${strings.authTlsSerialLabel}: ${enrolledTlsCert.serialHex.take(18)}…",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = palette.textSecondary
                            )
                            Text(
                                text = "${strings.tlsFingerprintLabel}: ${enrolledTlsCert.sha256Fingerprint.take(29)}…",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = palette.textSecondary
                            )
                            Text(
                                text = strings.authTlsNoPrivateKeyHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary.copy(alpha = 0.85f)
                            )
                        }
                    }
                } else {
                    Text(
                        text = strings.authTlsNotEnrolled,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showInternalCertDialog = true },
                        shape = SlantedPanelShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudAccentDeep,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("create_internal_tls_cert_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Badge,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.authTlsCreateInternalBtn, style = MaterialTheme.typography.labelSmall)
                    }

                    OutlinedButton(
                        onClick = {
                            onSuppressAutoLock()
                            importCertLauncher.launch(arrayOf("*/*"))
                        },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("import_external_tls_cert_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.UploadFile,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.authTlsImportExternalBtn, style = MaterialTheme.typography.labelSmall)
                    }

                    if (enrolledTlsCert.publicPem.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                onSuppressAutoLock()
                                val safeName = enrolledTlsCert.subjectCn
                                    .replace(Regex("[^A-Za-z0-9_-]"), "_")
                                    .ifBlank { "sensei" }
                                exportCertLauncher.launch("arona_os_${safeName}.pem")
                            },
                            shape = SlantedPanelShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("export_tls_cert_pem_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.authTlsExportPemBtn, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (authMethod != AuthMethod.NONE) {
                HorizontalDivider(color = palette.panelBorder.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onLockNow,
                        shape = SlantedPanelShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudPink,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lock_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.authLockNowBtn, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = onClearAuthCredential,
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("clear_auth_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.authClearAllBtn, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }

    if (showPatternDialog) {
        PatternSetupDialog(
            onConfirm = { nodes ->
                onEnrollPattern(nodes)
                showPatternDialog = false
            },
            onDismiss = { showPatternDialog = false }
        )
    }

    if (showPinDialog) {
        PinSetupDialog(
            onConfirm = { pin ->
                onEnrollPin(pin)
                showPinDialog = false
            },
            onDismiss = { showPinDialog = false }
        )
    }

    if (showPasswordDialog) {
        PasswordSetupDialog(
            onConfirm = { password ->
                onEnrollPassword(password)
                showPasswordDialog = false
            },
            onDismiss = { showPasswordDialog = false }
        )
    }

    if (showInternalCertDialog) {
        InternalCertDialog(
            defaultCn = senseiName,
            onGenerate = { cn ->
                onGenerateInternalTlsCert(cn)
                showInternalCertDialog = false
            },
            onDismiss = { showInternalCertDialog = false }
        )
    }

    pendingPkcs12Bytes?.let { bytes ->
        Pkcs12PassphraseDialog(
            onSubmit = { passphrase ->
                onImportExternalTlsCert(bytes, pendingPkcs12Name, passphrase) {}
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

private fun iconForAuthMethod(method: AuthMethod): ImageVector = when (method) {
    AuthMethod.NONE -> Icons.Default.LockOpen
    AuthMethod.SWIPE -> Icons.Default.SwipeRight
    AuthMethod.PATTERN -> Icons.Default.Gesture
    AuthMethod.PIN -> Icons.Default.Pin
    AuthMethod.PASSWORD -> Icons.Default.Password
    AuthMethod.FINGERPRINT -> Icons.Default.Fingerprint
    AuthMethod.FACE -> Icons.Default.Face
    AuthMethod.TLS_CERT -> Icons.Default.Key
}

@Composable
private fun PatternSetupDialog(
    onConfirm: (List<Int>) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = LocalShittimPalette.current
    var firstPattern by remember { mutableStateOf<List<Int>?>(null) }
    var currentNodes by remember { mutableStateOf<List<Int>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun handleSubmit() {
        if (!CredentialCrypto.isValidPattern(currentNodes)) {
            errorMsg = strings.authPatternTooShort
            return
        }
        val first = firstPattern
        if (first == null) {
            firstPattern = currentNodes
            currentNodes = emptyList()
            errorMsg = null
        } else if (first == currentNodes) {
            onConfirm(currentNodes)
        } else {
            errorMsg = strings.authPatternMismatch
            currentNodes = emptyList()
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
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.authPatternSetupTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (firstPattern == null) strings.authPatternDrawPrompt else strings.authPatternConfirmPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.fillMaxWidth()
                )
                PatternLockView(
                    selectedNodes = currentNodes,
                    onNodesChanged = {
                        currentNodes = it
                        errorMsg = null
                    },
                    onPatternFinished = {
                        currentNodes = it
                        handleSubmit()
                    },
                    isError = errorMsg != null,
                    modifier = Modifier.size(240.dp)
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.hudPink
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            currentNodes = emptyList()
                            errorMsg = null
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.authPatternResetBtn)
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.cancelBtn)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = { handleSubmit() },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pattern_setup_confirm_button")
                    ) {
                        Text(if (firstPattern == null) "NEXT" else strings.saveBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun PinSetupDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = LocalShittimPalette.current
    var pin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.authPinSetupTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = {
                        if (it.length <= 12 && it.all { ch -> ch in '0'..'9' }) {
                            pin = it
                            errorMsg = null
                        }
                    },
                    label = { Text(strings.authPinEnterLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_setup_input")
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = {
                        if (it.length <= 12 && it.all { ch -> ch in '0'..'9' }) {
                            confirmPin = it
                            errorMsg = null
                        }
                    },
                    label = { Text(strings.authPinConfirmLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_setup_confirm_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.hudPink
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.cancelBtn)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            when {
                                !CredentialCrypto.isValidPin(pin) -> errorMsg = strings.authPinInvalid
                                pin != confirmPin -> errorMsg = strings.authPinMismatch
                                else -> onConfirm(pin)
                            }
                        },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pin_setup_save_button")
                    ) {
                        Text(strings.saveBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordSetupDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = LocalShittimPalette.current
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.authPasswordSetupTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        if (it.length <= 64) {
                            password = it
                            errorMsg = null
                        }
                    },
                    label = { Text(strings.authPasswordEnterLabel) },
                    singleLine = true,
                    visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { reveal = !reveal }) {
                            Icon(
                                imageVector = if (reveal) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (reveal) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_setup_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        if (it.length <= 64) {
                            confirmPassword = it
                            errorMsg = null
                        }
                    },
                    label = { Text(strings.authPasswordConfirmLabel) },
                    singleLine = true,
                    visualTransformation = if (reveal) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_setup_confirm_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.hudPink
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.cancelBtn)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            when {
                                !CredentialCrypto.isValidPassword(password) -> errorMsg = strings.authPasswordInvalid
                                password != confirmPassword -> errorMsg = strings.authPasswordMismatch
                                else -> onConfirm(password)
                            }
                        },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("password_setup_save_button")
                    ) {
                        Text(strings.saveBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun InternalCertDialog(
    defaultCn: String,
    onGenerate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = LocalShittimPalette.current
    var cn by remember(defaultCn) { mutableStateOf(defaultCn.ifBlank { "SENSEI" }) }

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
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.authTlsInternalDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Text(
                    text = strings.authTlsNoPrivateKeyHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                OutlinedTextField(
                    value = cn,
                    onValueChange = { cn = it.take(40) },
                    label = { Text(strings.authTlsCnLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("internal_cert_cn_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.cancelBtn)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onGenerate(cn.trim().ifBlank { "SENSEI" }) },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("internal_cert_generate_button")
                    ) {
                        Text(strings.authTlsGenerateBtn)
                    }
                }
            }
        }
    }
}

@Composable
fun Pkcs12PassphraseDialog(
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val palette = LocalShittimPalette.current
    var passphrase by remember { mutableStateOf("") }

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
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.authTlsPassphraseTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                OutlinedTextField(
                    value = passphrase,
                    onValueChange = { passphrase = it.take(128) },
                    label = { Text(strings.authTlsPassphraseLabel) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pkcs12_passphrase_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(strings.cancelBtn)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(passphrase) },
                        shape = SlantedPanelShape(8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("pkcs12_passphrase_submit_button")
                    ) {
                        Text(strings.lockUnlockBtn)
                    }
                }
            }
        }
    }
}

internal fun readBoundedBytes(stream: java.io.InputStream?): ByteArray {
    if (stream == null) return ByteArray(0)
    val maxBytes = TlsClientCertManager.MAX_CERT_FILE_BYTES + 1
    val buffer = ByteArray(4096)
    val out = ByteArrayOutputStream()
    stream.use { input ->
        while (out.size() < maxBytes) {
            val read = input.read(buffer, 0, minOf(buffer.size, maxBytes - out.size()))
            if (read <= 0) break
            out.write(buffer, 0, read)
        }
    }
    return out.toByteArray()
}
