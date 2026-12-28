package com.kienpapai.aronaos.launcher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.withResumed
import com.kienpapai.aronaos.launcher.model.AuthMethod
import com.kienpapai.aronaos.launcher.model.CaStepState
import com.kienpapai.aronaos.launcher.model.InstalledApp
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.TlsCertOrigin
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.CaVerificationStatusBar
import com.kienpapai.aronaos.launcher.ui.components.PatternLockView
import com.kienpapai.aronaos.launcher.ui.components.Pkcs12PassphraseDialog
import com.kienpapai.aronaos.launcher.ui.components.readBoundedBytes
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun ShittimLockScreen(
    state: LauncherUiState,
    onSwipeUnlock: () -> Unit,
    onPatternUnlock: (List<Int>) -> Unit,
    onPinUnlock: (String) -> Unit,
    onPasswordUnlock: (String) -> Unit,
    onRequestBiometricUnlock: (AuthMethod) -> Unit,
    onTlsDeviceUnlock: () -> Unit,
    onTlsFileUnlock: (bytes: ByteArray, fileName: String?, password: String?, onPasswordNeeded: () -> Unit) -> Unit,
    onSuppressAutoLock: () -> Unit,
    onClearError: () -> Unit,
    lockedApp: InstalledApp? = null,
    onCancelAppUnlock: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val isLockedOut = state.lockoutRemainingSeconds > 0
    val method = state.settings.authMethod
    val cancelAppUnlock = onCancelAppUnlock
    val isAppGate = lockedApp != null && cancelAppUnlock != null

    // Intercept Back: block bypass on device lock screen, or cancel launch in App Lock gate mode
    BackHandler(enabled = true) {
        if (isAppGate) {
            cancelAppUnlock.invoke()
        }
    }

    val timeText = state.telemetry.timeText
    val dateText = state.telemetry.dateText

    var pendingCertBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingCertName by remember { mutableStateOf<String?>(null) }

    val presentCertLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val bytes = readBoundedBytes(context.contentResolver.openInputStream(uri))
            val name = uri.lastPathSegment
            onTlsFileUnlock(bytes, name, null) {
                pendingCertBytes = bytes
                pendingCertName = name
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.hudAccentDeep,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.92f),
                        MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("shittim_lock_screen")
    ) {
        // Consume any touches or drags outside the auth panel so underlying UI cannot be tapped
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        do {
                            val event = awaitPointerEvent()
                            event.changes.forEach { it.consume() }
                        } while (event.changes.any { it.pressed })
                    }
                }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Clock & Badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = SlantedPanelShape(8.dp),
                    color = palette.panelGlass.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, palette.hudAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = palette.hudAccentDeep,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (lockedApp != null) {
                                strings.appLockGateBadge(lockedApp.label)
                            } else {
                                strings.lockScreenBadge
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.hudAccentDeep
                        )
                    }
                }

                if (lockedApp != null) {
                    if (lockedApp.icon != null) {
                        Image(
                            bitmap = lockedApp.icon,
                            contentDescription = lockedApp.label,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }
                    Text(
                        text = lockedApp.label,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.appLockGatePrompt(lockedApp.label),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = timeText,
                        fontSize = 62.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = "$dateText  //  ${state.settings.senseiName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Auth Panel
            Surface(
                shape = ChamferedPanelShape(18.dp),
                color = palette.panelGlass.copy(alpha = 0.95f),
                border = BorderStroke(1.5.dp, palette.hudAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (isLockedOut) {
                        Surface(
                            shape = SlantedPanelShape(8.dp),
                            color = palette.hudPink.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, palette.hudPink),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.lockCooldownMsg(state.lockoutRemainingSeconds),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.hudPink,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else if (!state.authError.isNullOrBlank()) {
                        Surface(
                            shape = SlantedPanelShape(8.dp),
                            color = palette.hudPink.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, palette.hudPink.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lock_error_banner")
                        ) {
                            Text(
                                text = state.authError,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.hudPink,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    when (method) {
                        AuthMethod.SWIPE -> SwipeUnlockSection(
                            hint = strings.lockSwipeHint,
                            onUnlocked = onSwipeUnlock
                        )

                        AuthMethod.PATTERN -> PatternUnlockSection(
                            hint = strings.lockPatternHint,
                            enabled = !isLockedOut,
                            isError = !state.authError.isNullOrBlank(),
                            onSubmit = onPatternUnlock,
                            onClearError = onClearError
                        )

                        AuthMethod.PIN -> PinUnlockSection(
                            hint = strings.lockPinHint,
                            enabled = !isLockedOut,
                            onSubmit = onPinUnlock,
                            onClearError = onClearError
                        )

                        AuthMethod.PASSWORD -> PasswordUnlockSection(
                            hint = strings.lockPasswordHint,
                            fieldLabel = strings.lockPasswordFieldLabel,
                            unlockLabel = strings.lockUnlockBtn,
                            enabled = !isLockedOut,
                            onSubmit = onPasswordUnlock,
                            onClearError = onClearError
                        )

                        AuthMethod.FINGERPRINT, AuthMethod.FACE -> BiometricUnlockSection(
                            method = method,
                            autoPromptKey = lockedApp?.let {
                                "app:${it.packageName}:${method.name}"
                            } ?: "device:${method.name}",
                            prompt = if (method == AuthMethod.FINGERPRINT) {
                                strings.lockFingerprintPrompt
                            } else {
                                strings.lockFacePrompt
                            },
                            buttonLabel = strings.lockScanBiometricBtn,
                            enabled = !isLockedOut,
                            onAuthenticate = { onRequestBiometricUnlock(method) }
                        )

                        AuthMethod.TLS_CERT -> TlsCertUnlockSection(
                            state = state,
                            enabled = !isLockedOut,
                            onUnlockWithDeviceCert = onTlsDeviceUnlock,
                            onPresentCertFile = {
                                onSuppressAutoLock()
                                presentCertLauncher.launch(arrayOf("*/*"))
                            }
                        )

                        AuthMethod.NONE -> Unit
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            if (isAppGate) {
                OutlinedButton(
                    onClick = { cancelAppUnlock.invoke() },
                    shape = SlantedPanelShape(8.dp),
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("app_lock_cancel_button")
                ) {
                    Text(
                        text = strings.cancelBtn,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Text(
                    text = strings.authMethodLabel(method),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }
    }

    pendingCertBytes?.let { bytes ->
        Pkcs12PassphraseDialog(
            onSubmit = { passphrase ->
                onTlsFileUnlock(bytes, pendingCertName, passphrase) {}
                pendingCertBytes = null
                pendingCertName = null
            },
            onDismiss = {
                pendingCertBytes = null
                pendingCertName = null
            }
        )
    }
}

@Composable
private fun SwipeUnlockSection(
    hint: String,
    onUnlocked: () -> Unit
) {
    val palette = LocalShittimPalette.current
    var sliderValue by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = hint,
            style = MaterialTheme.typography.labelLarge,
            color = palette.hudAccentDeep,
            fontWeight = FontWeight.Bold
        )
        Slider(
            value = sliderValue,
            onValueChange = { value ->
                sliderValue = value
                if (value >= 0.92f) {
                    sliderValue = 0f
                    onUnlocked()
                }
            },
            onValueChangeFinished = {
                if (sliderValue >= 0.85f) {
                    onUnlocked()
                }
                sliderValue = 0f
            },
            colors = SliderDefaults.colors(
                thumbColor = palette.hudAccentDeep,
                activeTrackColor = palette.hudAccent,
                inactiveTrackColor = palette.panelBorder
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("lock_swipe_track")
        )
    }
}

@Composable
private fun PatternUnlockSection(
    hint: String,
    enabled: Boolean,
    isError: Boolean,
    onSubmit: (List<Int>) -> Unit,
    onClearError: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    var nodes by remember { mutableStateOf<List<Int>>(emptyList()) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.testTag("lock_pattern_pad")
    ) {
        Text(
            text = hint,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary
        )
        PatternLockView(
            selectedNodes = nodes,
            onNodesChanged = {
                nodes = it
                onClearError()
            },
            onPatternFinished = { completed ->
                nodes = emptyList()
                onSubmit(completed)
            },
            isError = isError,
            enabled = enabled,
            modifier = Modifier.size(240.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = { nodes = emptyList() },
                shape = SlantedPanelShape(8.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(strings.authPatternResetBtn)
            }
            Button(
                onClick = {
                    val submitted = nodes
                    nodes = emptyList()
                    onSubmit(submitted)
                },
                enabled = enabled && nodes.size >= 4,
                shape = SlantedPanelShape(8.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("lock_pattern_submit_button")
            ) {
                Text(strings.lockUnlockBtn)
            }
        }
    }
}

@Composable
private fun PinUnlockSection(
    hint: String,
    enabled: Boolean,
    onSubmit: (String) -> Unit,
    onClearError: () -> Unit
) {
    val palette = LocalShittimPalette.current
    var enteredPin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lock_pin_pad"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = hint,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary
        )

        // Masked PIN indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(24.dp)
        ) {
            val dotCount = enteredPin.length.coerceAtLeast(4).coerceAtMost(12)
            repeat(dotCount) { idx ->
                val filled = idx < enteredPin.length
                Box(
                    modifier = Modifier
                        .size(if (filled) 12.dp else 10.dp)
                        .clip(CircleShape)
                        .background(
                            if (filled) palette.hudAccentDeep else palette.panelBorder
                        )
                )
            }
        }

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("BACK", "0", "OK")
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEach { key ->
                        when (key) {
                            "BACK" -> Surface(
                                onClick = {
                                    if (enteredPin.isNotEmpty()) {
                                        enteredPin = enteredPin.dropLast(1)
                                    }
                                },
                                enabled = enabled,
                                shape = CircleShape,
                                color = palette.panelSolid,
                                border = BorderStroke(1.dp, palette.panelBorder),
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("pin_key_back")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Delete digit",
                                        tint = palette.textPrimary
                                    )
                                }
                            }

                            "OK" -> Surface(
                                onClick = {
                                    if (enteredPin.isNotEmpty()) {
                                        val candidate = enteredPin
                                        enteredPin = ""
                                        onSubmit(candidate)
                                    }
                                },
                                enabled = enabled && enteredPin.length >= 4,
                                shape = CircleShape,
                                color = palette.hudAccentDeep,
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("pin_submit_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Submit PIN",
                                        tint = Color.White
                                    )
                                }
                            }

                            else -> Surface(
                                onClick = {
                                    if (enteredPin.length < 12) {
                                        enteredPin += key
                                        onClearError()
                                    }
                                },
                                enabled = enabled,
                                shape = CircleShape,
                                color = palette.panelSolid,
                                border = BorderStroke(1.dp, palette.panelBorder),
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("pin_key_$key")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasswordUnlockSection(
    hint: String,
    fieldLabel: String,
    unlockLabel: String,
    enabled: Boolean,
    onSubmit: (String) -> Unit,
    onClearError: () -> Unit
) {
    val palette = LocalShittimPalette.current
    var password by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = hint,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary
        )
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it.take(64)
                onClearError()
            },
            label = { Text(fieldLabel) },
            singleLine = true,
            enabled = enabled,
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
                .testTag("lock_password_input")
        )
        Button(
            onClick = {
                val candidate = password
                password = ""
                onSubmit(candidate)
            },
            enabled = enabled && password.isNotEmpty(),
            shape = SlantedPanelShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.hudAccentDeep,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("lock_unlock_button")
        ) {
            Text(unlockLabel)
        }
    }
}

@Composable
private fun BiometricUnlockSection(
    method: AuthMethod,
    autoPromptKey: String,
    prompt: String,
    buttonLabel: String,
    enabled: Boolean,
    onAuthenticate: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnAuthenticate by rememberUpdatedState(onAuthenticate)
    var hasAutoPrompted by rememberSaveable(autoPromptKey) { mutableStateOf(false) }
    val icon = if (method == AuthMethod.FINGERPRINT) Icons.Default.Fingerprint else Icons.Default.Face

    // Automatically open the system biometric prompt once per lock screen appearance once resumed
    LaunchedEffect(autoPromptKey, enabled, lifecycleOwner) {
        if (enabled && !hasAutoPrompted) {
            lifecycleOwner.lifecycle.withResumed {
                if (!hasAutoPrompted) {
                    hasAutoPrompted = true
                    currentOnAuthenticate()
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = palette.hudAccent.copy(alpha = 0.14f),
            border = BorderStroke(2.dp, palette.hudAccent),
            modifier = Modifier
                .size(88.dp)
                .clickable(enabled = enabled, onClick = onAuthenticate)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = prompt,
                    tint = palette.hudAccentDeep,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        Text(
            text = prompt,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = onAuthenticate,
            enabled = enabled,
            shape = SlantedPanelShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.hudAccentDeep,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("lock_biometric_button")
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(buttonLabel)
        }
    }
}

@Composable
private fun TlsCertUnlockSection(
    state: LauncherUiState,
    enabled: Boolean,
    onUnlockWithDeviceCert: () -> Unit,
    onPresentCertFile: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val cert = state.settings.enrolledTlsCert

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Key,
            contentDescription = null,
            tint = palette.hudAccentDeep,
            modifier = Modifier.size(40.dp)
        )
        Text(
            text = strings.lockTlsPrompt,
            style = MaterialTheme.typography.titleSmall,
            color = palette.textPrimary,
            textAlign = TextAlign.Center
        )

        if (cert.isEnrolled) {
            Surface(
                shape = SlantedPanelShape(8.dp),
                color = palette.panelSolid,
                border = BorderStroke(1.dp, palette.panelBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "CN=${cert.subjectCn}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${strings.tlsValidUntilLabel}: ${cert.validFrom} → ${cert.validUntil}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Text(
                        text = "SHA-256: ${cert.sha256Fingerprint.take(26)}…",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = palette.textSecondary
                    )
                }
            }
        }

        if (state.settings.enrolledCaBundle.isAnyConfigured || state.caVerifyProgress.step1CaMatch != CaStepState.IDLE) {
            CaVerificationStatusBar(
                progress = state.caVerifyProgress,
                tagPrefix = "lock_ca_status"
            )
        }

        if (cert.isEnrolled && cert.origin == TlsCertOrigin.INTERNAL) {
            Button(
                onClick = onUnlockWithDeviceCert,
                enabled = enabled,
                shape = SlantedPanelShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.hudAccentDeep,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("lock_tls_keystore_button")
            ) {
                Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.lockTlsDeviceBtn, style = MaterialTheme.typography.labelSmall)
            }
        }

        OutlinedButton(
            onClick = onPresentCertFile,
            enabled = enabled,
            shape = SlantedPanelShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("lock_tls_file_button")
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(strings.lockTlsFileBtn, style = MaterialTheme.typography.labelSmall)
        }
    }
}
