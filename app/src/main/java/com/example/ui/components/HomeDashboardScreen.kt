package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.SlotUiState
import com.example.ui.theme.ArcadeBlack
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LocalArcadePalette
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.VegasGold
import com.example.ui.theme.VegasGoldBright

@Composable
fun HomeDashboardContent(
    uiState: SlotUiState,
    onPlayClick: () -> Unit,
    onClaimDailyClick: () -> Unit,
    onOpenRewardsClick: () -> Unit,
    onOpenStatsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Arcade Showcase Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(palette.secondaryAccent, palette.goldBright, palette.primaryAccent)),
            ),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.img_arcade_hero),
                    contentDescription = "Lucky 777 Neon Arcade showcase",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ArcadeBlack.copy(alpha = 0.90f),
                                    ArcadeBlack.copy(alpha = 0.55f),
                                    Color.Transparent,
                                )
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ElevatedCharcoal.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.65f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "FREE PLAY • NO REAL-MONEY BETTING",
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryText,
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val avatar = uiState.profile.avatar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = avatar.icon,
                                contentDescription = avatar.label,
                                tint = avatar.accentColor,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "WELCOME, ${uiState.profile.displayName.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                            )
                        }
                        Text(
                            text = "NEON 777 ARCADE",
                            style = MaterialTheme.typography.displaySmall,
                            color = VegasGoldBright,
                        )
                        Text(
                            text = "Spin up to 50x on Gold 777s, pick your stake & collect daily streaks.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText.copy(alpha = 0.9f),
                            modifier = Modifier.fillMaxWidth(0.76f),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("home_play_button"),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primaryAccent,
                        contentColor = IvoryText,
                    ),
                    border = BorderStroke(1.5.dp, palette.goldBright),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Casino,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.play_now_button),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // Daily Reward Spotlight Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (uiState.canClaimDailyReward) EmeraldContainer else DeepObsidian,
            ),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (uiState.canClaimDailyReward) EmeraldWin else VegasGold.copy(alpha = 0.35f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = if (uiState.canClaimDailyReward) EmeraldWin else VegasGold,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (uiState.canClaimDailyReward) {
                                "DAY ${uiState.nextDailyRewardDay} BONUS READY"
                            } else if (uiState.canSpinDailyWheel) {
                                "DAILY PRIZE WHEEL READY"
                            } else {
                                "DAILY STREAK: DAY ${uiState.profile.dailyStreak}/7"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.hasAnyDailyBonus) EmeraldWin else palette.secondaryAccent,
                        )
                        Text(
                            text = if (uiState.canClaimDailyReward) {
                                "+${uiState.nextDailyRewardTokens} Free Tokens"
                            } else if (uiState.canSpinDailyWheel) {
                                "Spin free wheel for up to +1,000 tokens!"
                            } else {
                                "Today's bonuses claimed — back tomorrow!"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                if (uiState.canClaimDailyReward) {
                    Button(
                        onClick = onClaimDailyClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_claim_daily_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VegasGold,
                            contentColor = ArcadeBlack,
                        ),
                    ) {
                        Text(
                            text = "CLAIM",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                } else {
                    Button(
                        onClick = onOpenRewardsClick,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElevatedCharcoal,
                            contentColor = VegasGoldBright,
                        ),
                    ) {
                        Text(
                            text = "VIEW",
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }

        // Quick Player Stats & Achievements Snapshot
        Card(
            onClick = onOpenStatsClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_stats_snapshot"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
            border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.4f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ARCADE SNAPSHOT",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VegasGoldBright,
                    )
                    Text(
                        text = "VIEW STATS →",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HomeStatChip(
                        label = "SPINS",
                        value = uiState.profile.totalSpins.toString(),
                        accent = NeonCyan,
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatChip(
                        label = "WIN RATE",
                        value = "${uiState.profile.winRatePercent}%",
                        accent = EmeraldWin,
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatChip(
                        label = "JACKPOTS",
                        value = uiState.profile.jackpotsHit.toString(),
                        accent = VegasGoldBright,
                        modifier = Modifier.weight(1f),
                    )
                }

                val unlockedCount = uiState.profile.unlockedAchievements.size
                val totalAchievements = ALL_ACHIEVEMENTS.size
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = VegasGoldBright,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Achievements",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText,
                            )
                        }
                        Text(
                            text = "$unlockedCount / $totalAchievements",
                            style = MaterialTheme.typography.labelLarge,
                            color = VegasGoldBright,
                        )
                    }
                    LinearProgressIndicator(
                        progress = {
                            if (totalAchievements == 0) 0f else unlockedCount.toFloat() / totalAchievements
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = VegasGoldBright,
                        trackColor = ElevatedCharcoal,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ElevatedCharcoal,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MaterialTheme.typography.labelLarge.fontFamily,
                ),
                color = accent,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedLavender,
            )
        }
    }
}
