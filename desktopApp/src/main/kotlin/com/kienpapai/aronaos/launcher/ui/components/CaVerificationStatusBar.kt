package com.kienpapai.aronaos.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kienpapai.aronaos.launcher.model.CaStepState
import com.kienpapai.aronaos.launcher.model.CaVerificationProgress
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

/**
 * 3-step visual status bar for CA sign-in verification:
 *   1. Check CA inputted  ->  2. Verify chain with the other 2 CAs  ->  3. Check CRL
 */
@Composable
fun CaVerificationStatusBar(
    progress: CaVerificationProgress,
    tagPrefix: String = "ca_status",
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current.backup
    val animatedProgress by animateFloatAsState(
        targetValue = progress.progressFraction,
        label = "caVerificationProgress"
    )
    val barColor = when {
        progress.hasFailed -> palette.hudDanger
        progress.allPassed -> palette.hudSuccess
        progress.isRunning -> palette.hudAccent
        else -> palette.hudAccentDeep.copy(alpha = 0.45f)
    }

    Surface(
        shape = ChamferedPanelShape(10.dp),
        color = palette.panelSolid.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, barColor.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("${tagPrefix}_bar")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CaStepPill(
                    label = strings.caStep1Label,
                    state = progress.step1CaMatch,
                    tag = "${tagPrefix}_step_1",
                    modifier = Modifier.weight(1f)
                )
                CaStepPill(
                    label = strings.caStep2Label,
                    state = progress.step2ChainVerify,
                    tag = "${tagPrefix}_step_2",
                    modifier = Modifier.weight(1f)
                )
                CaStepPill(
                    label = strings.caStep3Label,
                    state = progress.step3CrlCheck,
                    tag = "${tagPrefix}_step_3",
                    modifier = Modifier.weight(1f)
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                color = barColor,
                trackColor = palette.panelBorder.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .testTag("${tagPrefix}_progress")
            )

            if (progress.detailMessage.isNotBlank()) {
                Text(
                    text = progress.detailMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        progress.hasFailed -> palette.hudDanger
                        progress.allPassed -> palette.hudSuccess
                        else -> palette.textSecondary
                    },
                    fontWeight = if (progress.hasFailed || progress.allPassed) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.testTag("${tagPrefix}_message")
                )
            }
        }
    }
}

@Composable
private fun CaStepPill(
    label: String,
    state: CaStepState,
    tag: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val tint: Color = when (state) {
        CaStepState.PASSED -> palette.hudSuccess
        CaStepState.FAILED -> palette.hudDanger
        CaStepState.CHECKING -> palette.hudAccentDeep
        CaStepState.SKIPPED -> palette.textSecondary.copy(alpha = 0.65f)
        CaStepState.IDLE -> palette.textSecondary
    }
    val bg: Color = when (state) {
        CaStepState.PASSED -> palette.hudSuccess.copy(alpha = 0.14f)
        CaStepState.FAILED -> palette.hudDanger.copy(alpha = 0.14f)
        CaStepState.CHECKING -> palette.hudAccent.copy(alpha = 0.18f)
        else -> palette.panelGlass.copy(alpha = 0.6f)
    }

    Surface(
        shape = SlantedPanelShape(6.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.65f)),
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            when (state) {
                CaStepState.CHECKING -> CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = tint,
                    modifier = Modifier.size(14.dp)
                )
                CaStepState.PASSED -> Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "$label passed",
                    tint = tint,
                    modifier = Modifier.size(14.dp)
                )
                CaStepState.FAILED -> Icon(
                    imageVector = Icons.Default.Cancel,
                    contentDescription = "$label failed",
                    tint = tint,
                    modifier = Modifier.size(14.dp)
                )
                CaStepState.SKIPPED -> Icon(
                    imageVector = Icons.Default.RemoveCircleOutline,
                    contentDescription = "$label skipped",
                    tint = tint,
                    modifier = Modifier.size(14.dp)
                )
                CaStepState.IDLE -> Icon(
                    imageVector = Icons.Default.RadioButtonUnchecked,
                    contentDescription = "$label pending",
                    tint = tint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (state == CaStepState.CHECKING || state == CaStepState.PASSED || state == CaStepState.FAILED) {
                    FontWeight.Bold
                } else {
                    FontWeight.Medium
                },
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
