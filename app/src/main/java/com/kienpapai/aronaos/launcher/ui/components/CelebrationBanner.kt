package com.kienpapai.aronaos.launcher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun LobbyCelebrationBanner(
    isMikuAnniversaryToday: Boolean,
    isMikuDayToday: Boolean,
    canClaimMikuEventGift: Boolean,
    isSenseiBirthdayToday: Boolean,
    isMikuBirthdayGiftToday: Boolean,
    canClaimBirthdayGift: Boolean,
    senseiName: String,
    onClaimMikuAnnivGift: () -> Unit,
    onClaimBirthdayGift: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isMikuAnniversaryToday && !isMikuDayToday && !isSenseiBirthdayToday) return

    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isMikuDayToday) {
            CelebrationCard(
                icon = Icons.Default.MusicNote,
                accentColor = palette.hudAccent,
                title = strings.mikuDayBannerTitle,
                subtitle = strings.mikuDayBannerSub,
                canClaim = canClaimMikuEventGift,
                claimLabel = strings.mikuAnnivClaimBtn,
                claimedLabel = strings.mikuAnnivClaimedBadge,
                onClaim = onClaimMikuAnnivGift,
                cardTag = "miku_day_banner",
                buttonTag = "claim_miku_anniv_button"
            )
        } else if (isMikuAnniversaryToday) {
            CelebrationCard(
                icon = Icons.Default.MusicNote,
                accentColor = palette.hudAccent,
                title = strings.mikuAnnivBannerTitle,
                subtitle = strings.mikuAnnivBannerSub,
                canClaim = canClaimMikuEventGift,
                claimLabel = strings.mikuAnnivClaimBtn,
                claimedLabel = strings.mikuAnnivClaimedBadge,
                onClaim = onClaimMikuAnnivGift,
                cardTag = "miku_anniv_banner",
                buttonTag = "claim_miku_anniv_button"
            )
        }
        if (isSenseiBirthdayToday) {
            CelebrationCard(
                icon = if (isMikuBirthdayGiftToday) Icons.Default.MusicNote else Icons.Default.Cake,
                accentColor = if (isMikuBirthdayGiftToday) palette.hudAccent else palette.hudPink,
                title = if (isMikuBirthdayGiftToday) {
                    strings.birthdayMikuBannerTitle(senseiName)
                } else {
                    strings.birthdayBannerTitle(senseiName)
                },
                subtitle = if (isMikuBirthdayGiftToday) {
                    strings.birthdayMikuBannerSub
                } else {
                    strings.birthdayBannerSub
                },
                canClaim = canClaimBirthdayGift,
                claimLabel = if (isMikuBirthdayGiftToday) {
                    strings.birthdayMikuClaimBtn
                } else {
                    strings.birthdayClaimBtn
                },
                claimedLabel = strings.birthdayClaimedBadge,
                onClaim = onClaimBirthdayGift,
                cardTag = "sensei_birthday_banner",
                buttonTag = "claim_birthday_gift_button"
            )
        }
    }
}

@Composable
private fun CelebrationCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    canClaim: Boolean,
    claimLabel: String,
    claimedLabel: String,
    onClaim: () -> Unit,
    cardTag: String,
    buttonTag: String
) {
    val palette = LocalShittimPalette.current
    Surface(
        shape = ChamferedPanelShape(12.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.8.dp, accentColor),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (canClaim) {
                Button(
                    onClick = onClaim,
                    shape = SlantedPanelShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag(buttonTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.CardGiftcard,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(claimLabel, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            } else {
                Surface(
                    shape = SlantedPanelShape(6.dp),
                    color = accentColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = claimedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
