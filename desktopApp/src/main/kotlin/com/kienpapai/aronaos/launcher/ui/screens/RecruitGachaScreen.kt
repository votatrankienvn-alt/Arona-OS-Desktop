package com.kienpapai.aronaos.launcher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Markunread
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kienpapai.aronaos.launcher.model.GachaPhase
import com.kienpapai.aronaos.launcher.model.LocalAppStrings
import com.kienpapai.aronaos.launcher.model.RecruitBanner
import com.kienpapai.aronaos.launcher.model.RecruitPullResult
import com.kienpapai.aronaos.launcher.model.StudentProfile
import com.kienpapai.aronaos.launcher.ui.LauncherUiState
import com.kienpapai.aronaos.launcher.ui.components.SchaleOverlayHeader
import com.kienpapai.aronaos.launcher.ui.theme.ChamferedPanelShape
import com.kienpapai.aronaos.launcher.ui.theme.LocalShittimPalette
import com.kienpapai.aronaos.launcher.ui.theme.SlantedPanelShape

@Composable
fun RecruitGachaScreen(
    state: LauncherUiState,
    onBack: () -> Unit,
    onSelectBanner: (RecruitBanner) -> Unit,
    onSelectDatabaseTab: (Boolean) -> Unit,
    onPullOne: () -> Unit,
    onPullTen: () -> Unit,
    onOpenEnvelope: () -> Unit,
    onResetBanner: () -> Unit,
    onClaimPyroxenes: () -> Unit,
    onSparkStudent: (String) -> Unit,
    onExchangeEligmaForEleph: (String, Int) -> Unit,
    onUnlockWithEleph: (String) -> Unit,
    onChatWithStudent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    BackHandler(onBack = onBack)

    val ownedRecruitable = state.unlockedStudents.count { !it.isAlwaysUnlocked }

    Column(modifier = modifier.fillMaxSize()) {
        SchaleOverlayHeader(
            title = strings.recruitHeaderTitle,
            subtitle = strings.recruitHeaderSub(ownedRecruitable, state.recruitableStudents.size),
            onBack = onBack,
            trailingContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = SlantedPanelShape(8.dp),
                        color = palette.hudAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, palette.hudAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Diamond,
                                contentDescription = null,
                                tint = palette.hudAccentDeep,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${state.settings.pyroxenes}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    Button(
                        onClick = onClaimPyroxenes,
                        shape = SlantedPanelShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.hudPink,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("claim_pyroxenes_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CardGiftcard,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("+1200", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
        )

        // Top mode switch: BANNER | DATABASE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = { onSelectDatabaseTab(false) },
                shape = SlantedPanelShape(8.dp),
                color = if (!state.recruitDatabaseTab) palette.hudAccentDeep else palette.panelGlass,
                border = BorderStroke(1.5.dp, palette.hudAccentDeep),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("recruit_tab_banner")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = strings.recruitTabBanner,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!state.recruitDatabaseTab) Color.White else palette.textPrimary,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = { onSelectDatabaseTab(true) },
                shape = SlantedPanelShape(8.dp),
                color = if (state.recruitDatabaseTab) palette.hudPink else palette.panelGlass,
                border = BorderStroke(1.5.dp, palette.hudPink),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("recruit_tab_database")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${strings.recruitTabDatabase} (${state.allStudents.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.recruitDatabaseTab) Color.White else palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (state.recruitDatabaseTab) {
            StudentDatabasePane(
                state = state,
                onExchangeEligmaForEleph = onExchangeEligmaForEleph,
                onUnlockWithEleph = onUnlockWithEleph,
                onChatWithStudent = onChatWithStudent,
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterHorizontally)
            )
        } else {
            AnimatedContent(
                targetState = state.gachaPhase,
                label = "gachaPhase",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { phase ->
                when (phase) {
                    GachaPhase.BANNER -> GachaBannerView(
                        state = state,
                        onSelectBanner = onSelectBanner,
                        onPullOne = onPullOne,
                        onPullTen = onPullTen,
                        onSparkStudent = onSparkStudent,
                        onOpenDatabase = { onSelectDatabaseTab(true) }
                    )

                    GachaPhase.ENVELOPE_SEALED -> SealedEnvelopeView(
                        isThreeStarPink = state.gachaHasThreeStar,
                        pullCount = state.latestPullResults.size,
                        onOpenEnvelope = onOpenEnvelope
                    )

                    GachaPhase.RESULTS -> PullResultsView(
                        results = state.latestPullResults,
                        bonusEleph = state.latestBonusEleph,
                        pyroxenes = state.settings.pyroxenes,
                        onPullTenAgain = onPullTen,
                        onBackToBanner = onResetBanner,
                        onChatWithStudent = onChatWithStudent
                    )
                }
            }
        }
    }
}

@Composable
private fun GachaBannerView(
    state: LauncherUiState,
    onSelectBanner: (RecruitBanner) -> Unit,
    onPullOne: () -> Unit,
    onPullTen: () -> Unit,
    onSparkStudent: (String) -> Unit,
    onOpenDatabase: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val bannerPool = state.activeBannerPool
    val featuredThreeStars = bannerPool.filter { it.baseStars == 3 }.take(12)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
    ) {
        val isWide = resolveIsTabletDeck(state.settings.layoutMode, maxWidth) && maxWidth >= 640.dp

        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Banner selector strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RecruitBanner.entries.forEach { banner ->
                    val selected = state.activeRecruitBanner == banner
                    val label = when (banner) {
                        RecruitBanner.ALL_ARCHIVE -> strings.bannerAllArchive
                        RecruitBanner.STANDARD -> strings.bannerStandard
                        RecruitBanner.EVENT_LIMITED -> strings.bannerEventLimited
                    }
                    Surface(
                        onClick = { onSelectBanner(banner) },
                        shape = SlantedPanelShape(8.dp),
                        color = if (selected) palette.hudPink else palette.panelGlass,
                        border = BorderStroke(1.5.dp, if (selected) palette.hudPink else palette.panelBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("banner_chip_${banner.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else palette.textPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Top Status Row: Recruitment Points & Eligma
            Surface(
                shape = ChamferedPanelShape(14.dp),
                color = palette.panelGlass,
                border = BorderStroke(1.5.dp, palette.panelBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.recruitmentPointsLabel(state.settings.recruitmentPoints),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.hudAccentDeep
                        )
                        Text(
                            text = strings.eligmaLabel(state.settings.eligma),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.hudPink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (state.settings.recruitmentPoints / 200f).coerceIn(0f, 1f) },
                        color = palette.hudPink,
                        trackColor = palette.panelBorder.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    if (state.settings.recruitmentPoints >= 200) {
                        Text(
                            text = strings.sparkReadyHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.hudPink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Main Banner + Pull Controls
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BannerShowcaseCard(
                        banner = state.activeRecruitBanner,
                        poolSize = bannerPool.size,
                        featuredThreeStars = featuredThreeStars,
                        unlockedIds = state.settings.unlockedStudentIds,
                        canSpark = state.settings.recruitmentPoints >= 200,
                        onSparkStudent = onSparkStudent,
                        onOpenDatabase = onOpenDatabase,
                        modifier = Modifier.weight(0.6f)
                    )
                    RecruitActionPanel(
                        pyroxenes = state.settings.pyroxenes,
                        onPullOne = onPullOne,
                        onPullTen = onPullTen,
                        modifier = Modifier.weight(0.4f)
                    )
                }
            } else {
                BannerShowcaseCard(
                    banner = state.activeRecruitBanner,
                    poolSize = bannerPool.size,
                    featuredThreeStars = featuredThreeStars,
                    unlockedIds = state.settings.unlockedStudentIds,
                    canSpark = state.settings.recruitmentPoints >= 200,
                    onSparkStudent = onSparkStudent,
                    onOpenDatabase = onOpenDatabase,
                    modifier = Modifier.fillMaxWidth()
                )
                RecruitActionPanel(
                    pyroxenes = state.settings.pyroxenes,
                    onPullOne = onPullOne,
                    onPullTen = onPullTen,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun BannerShowcaseCard(
    banner: RecruitBanner,
    poolSize: Int,
    featuredThreeStars: List<StudentProfile>,
    unlockedIds: Set<String>,
    canSpark: Boolean,
    onSparkStudent: (String) -> Unit,
    onOpenDatabase: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val bannerTitle = when (banner) {
        RecruitBanner.ALL_ARCHIVE -> strings.bannerAllArchive
        RecruitBanner.STANDARD -> strings.bannerStandard
        RecruitBanner.EVENT_LIMITED -> strings.bannerEventLimited
    }
    val bannerSub = when (banner) {
        RecruitBanner.ALL_ARCHIVE -> strings.bannerAllArchiveSub
        RecruitBanner.STANDARD -> strings.bannerStandardSub
        RecruitBanner.EVENT_LIMITED -> strings.bannerEventLimitedSub
    }

    Surface(
        shape = ChamferedPanelShape(16.dp),
        color = palette.panelGlass,
        border = BorderStroke(2.dp, palette.hudAccent),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = SlantedPanelShape(8.dp),
                    color = palette.hudPink
                ) {
                    Text(
                        text = "$bannerTitle ($poolSize)",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = strings.pullRatesLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = bannerSub,
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
            Text(
                text = strings.strictUnlockHint,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            // Featured 3-star roster chips (up to 12 preview)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                featuredThreeStars.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { student ->
                            val isUnlocked = student.id in unlockedIds
                            val accent = Color(student.accentHex)
                            Surface(
                                onClick = { if (canSpark) onSparkStudent(student.id) else onOpenDatabase() },
                                shape = ChamferedPanelShape(10.dp),
                                color = accent.copy(alpha = 0.12f),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (canSpark) palette.hudPink else accent.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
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
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                canSpark -> "TAP TO SPARK"
                                                isUnlocked -> strings.ownedStatusLabel
                                                else -> "${student.availability.label} • ${student.academy.shortLabel}"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = if (canSpark) palette.hudPink else palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenDatabase,
                shape = SlantedPanelShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_student_db_button")
            ) {
                Text(strings.openDatabaseBtn)
            }
        }
    }
}

@Composable
private fun RecruitActionPanel(
    pyroxenes: Int,
    onPullOne: () -> Unit,
    onPullTen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalShittimPalette.current
    Surface(
        shape = ChamferedPanelShape(16.dp),
        color = palette.panelGlass,
        border = BorderStroke(1.5.dp, palette.panelBorder),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SUBMIT RECRUIT ORDER",
                style = MaterialTheme.typography.labelLarge,
                color = palette.hudAccentDeep
            )
            Text(
                text = "10x Recruitment guarantees at least one 2★ or higher student, plus +3 bonus Eleph per pull for locked students!",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            Button(
                onClick = onPullOne,
                enabled = pyroxenes >= 120,
                shape = SlantedPanelShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.hudAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("gacha_pull_1_button")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "1x RECRUIT  •  120 PYROXENE",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = onPullTen,
                enabled = pyroxenes >= 1200,
                shape = SlantedPanelShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.hudAccentDeep,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("gacha_pull_10_button")
            ) {
                Icon(Icons.Default.Star, contentDescription = null, tint = palette.hudGold)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "10x RECRUIT  •  1,200 PYROXENE",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SealedEnvelopeView(
    isThreeStarPink: Boolean,
    pullCount: Int,
    onOpenEnvelope: () -> Unit
) {
    val palette = LocalShittimPalette.current
    val glowColor = if (isThreeStarPink) palette.hudPink else palette.hudAccent

    val infiniteTransition = rememberInfiniteTransition(label = "envelopePulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onOpenEnvelope,
            shape = ChamferedPanelShape(24.dp),
            color = palette.panelGlass,
            border = BorderStroke(3.dp, glowColor),
            shadowElevation = 14.dp,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .scale(pulse)
                .testTag("gacha_sealed_envelope")
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = SlantedPanelShape(8.dp),
                    color = glowColor
                ) {
                    Text(
                        text = if (isThreeStarPink) "★★★ ARCHIVE SIGNAL DETECTED" else "SCHALE APPLICATION SEALED ($pullCount)",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(ChamferedPanelShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(glowColor, glowColor.copy(alpha = 0.65f))
                            )
                        )
                        .border(2.dp, Color.White.copy(alpha = 0.7f), ChamferedPanelShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Markunread,
                        contentDescription = "Sealed Shittim Chest recruitment envelope",
                        tint = Color.White,
                        modifier = Modifier.size(64.dp)
                    )
                }

                Text(
                    text = if (isThreeStarPink) "Arona's envelope is glowing PINK!" else "Shittim Chest Envelope Ready",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary,
                    textAlign = TextAlign.Center
                )

                Surface(
                    shape = SlantedPanelShape(10.dp),
                    color = glowColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, glowColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenEnvelope)
                        .testTag("sign_envelope_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Draw,
                            contentDescription = null,
                            tint = glowColor
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "TAP TO SIGN & BREAK SEAL",
                            style = MaterialTheme.typography.labelLarge,
                            color = glowColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PullResultsView(
    results: List<RecruitPullResult>,
    bonusEleph: Map<String, Int>,
    pyroxenes: Int,
    onPullTenAgain: () -> Unit,
    onBackToBanner: () -> Unit,
    onChatWithStudent: (String) -> Unit
) {
    val palette = LocalShittimPalette.current
    val strings = LocalAppStrings.current
    val bonusTotal = bonusEleph.values.sum()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .widthIn(max = 1040.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (bonusTotal > 0) {
            Surface(
                shape = SlantedPanelShape(8.dp),
                color = palette.hudAccent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, palette.hudAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = strings.bonusElephSummary(bonusTotal, bonusEleph.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.hudAccentDeep,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 154.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("gacha_results_grid")
        ) {
            items(results) { item ->
                val student = item.student
                val isPink = student.baseStars == 3
                val isGold = student.baseStars == 2
                val borderColor = when {
                    isPink -> palette.hudPink
                    isGold -> palette.hudGold
                    else -> palette.hudAccent
                }
                val studentAccent = Color(student.accentHex)

                Surface(
                    onClick = { onChatWithStudent(student.id) },
                    shape = ChamferedPanelShape(14.dp),
                    color = palette.panelGlass,
                    border = BorderStroke(if (isPink) 2.2.dp else 1.4.dp, borderColor),
                    shadowElevation = if (isPink) 8.dp else 3.dp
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
                            Text(
                                text = "★".repeat(student.baseStars),
                                style = MaterialTheme.typography.labelLarge,
                                color = borderColor
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (item.isNew) palette.hudPink else palette.hudAccent.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (item.isNew) "NEW!" else "+${item.elephEarned} ELEPH",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = if (item.isNew) Color.White else palette.hudAccentDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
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
                                    text = student.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${student.availability.label} • ${student.academy.shortLabel}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = palette.hudPink,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (item.isNew) {
                                    "MomoTalk Unlocked"
                                } else {
                                    "+${item.eligmaEarned} Eligma"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = palette.hudPink
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onBackToBanner,
                shape = SlantedPanelShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("gacha_back_banner_button")
            ) {
                Text(strings.recruitTabBanner)
            }
            Button(
                onClick = onPullTenAgain,
                enabled = pyroxenes >= 1200,
                shape = SlantedPanelShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.hudAccentDeep,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("gacha_pull_again_10_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("10x AGAIN")
            }
        }
    }
}
