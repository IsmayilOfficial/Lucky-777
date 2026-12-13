package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.AchievementDefinition
import com.example.model.SlotConstants
import com.example.model.SlotUiState
import com.example.model.achievementProgress
import com.example.ui.theme.ArcadeBlack
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.VegasGold
import com.example.ui.theme.VegasGoldBright

@Composable
fun RewardsContent(
    uiState: SlotUiState,
    onClaimDailyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 7-Day Daily Rewards Calendar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_rewards_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
            border = BorderStroke(1.5.dp, VegasGold.copy(alpha = 0.55f)),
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = VegasGoldBright,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "DAILY REWARDS",
                                style = MaterialTheme.typography.headlineSmall,
                                color = VegasGoldBright,
                            )
                            Text(
                                text = "7-Day Free Arcade Token Streak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedLavender,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ElevatedCharcoal,
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = "STREAK ${uiState.profile.dailyStreak}/7",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                // 2 rows of day tiles (Days 1-4, Days 5-7)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (day in 1..4) {
                            DailyDayTile(
                                day = day,
                                reward = SlotConstants.DAILY_REWARD_AMOUNTS[day - 1],
                                isClaimed = day <= uiState.profile.dailyStreak,
                                isNextReady = uiState.canClaimDailyReward && day == uiState.nextDailyRewardDay,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (day in 5..7) {
                            DailyDayTile(
                                day = day,
                                reward = SlotConstants.DAILY_REWARD_AMOUNTS[day - 1],
                                isClaimed = day <= uiState.profile.dailyStreak,
                                isNextReady = uiState.canClaimDailyReward && day == uiState.nextDailyRewardDay,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                Button(
                    onClick = onClaimDailyClick,
                    enabled = uiState.canClaimDailyReward && !uiState.isSpinning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("claim_daily_reward_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldWin,
                        contentColor = ArcadeBlack,
                        disabledContainerColor = ElevatedCharcoal,
                        disabledContentColor = MutedLavender,
                    ),
                ) {
                    Text(
                        text = if (uiState.canClaimDailyReward) {
                            "CLAIM DAY ${uiState.nextDailyRewardDay} (+${uiState.nextDailyRewardTokens} TOKENS)"
                        } else {
                            "CLAIMED TODAY • COME BACK TOMORROW"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }

        // Achievements List
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("achievements_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
            border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.45f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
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
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ACHIEVEMENTS",
                            style = MaterialTheme.typography.headlineSmall,
                            color = VegasGoldBright,
                        )
                    }
                    Text(
                        text = "${uiState.profile.unlockedAchievements.size}/${ALL_ACHIEVEMENTS.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan,
                    )
                }

                ALL_ACHIEVEMENTS.forEach { achievement ->
                    val unlocked = achievement.id in uiState.profile.unlockedAchievements
                    val progress = achievementProgress(achievement, uiState.profile)
                    AchievementRowItem(
                        achievement = achievement,
                        unlocked = unlocked,
                        progress = if (unlocked) achievement.targetProgress else progress,
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyDayTile(
    day: Int,
    reward: Int,
    isClaimed: Boolean,
    isNextReady: Boolean,
    modifier: Modifier = Modifier,
) {
    val containerColor = when {
        isNextReady -> EmeraldContainer
        isClaimed -> ElevatedCharcoal
        else -> ArcadeBlack.copy(alpha = 0.6f)
    }
    val borderColor = when {
        isNextReady -> EmeraldWin
        isClaimed -> VegasGold.copy(alpha = 0.7f)
        else -> MutedLavender.copy(alpha = 0.25f)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "DAY $day",
                style = MaterialTheme.typography.labelMedium,
                color = if (isNextReady) EmeraldWin else MutedLavender,
            )
            Text(
                text = "+$reward",
                style = MaterialTheme.typography.labelLarge,
                color = if (isClaimed || isNextReady) VegasGoldBright else IvoryText,
                textAlign = TextAlign.Center,
            )
            Icon(
                imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                contentDescription = if (isClaimed) "Day $day claimed" else "Day $day reward",
                tint = when {
                    isNextReady -> EmeraldWin
                    isClaimed -> VegasGoldBright
                    else -> MutedLavender.copy(alpha = 0.5f)
                },
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun AchievementRowItem(
    achievement: AchievementDefinition,
    unlocked: Boolean,
    progress: Int,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("achievement_${achievement.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (unlocked) EmeraldContainer.copy(alpha = 0.65f) else ElevatedCharcoal,
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) EmeraldWin.copy(alpha = 0.75f) else MutedLavender.copy(alpha = 0.2f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (unlocked) EmeraldWin else MutedLavender,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = achievement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) VegasGoldBright else IvoryText,
                        )
                        Text(
                            text = achievement.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedLavender,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ArcadeBlack.copy(alpha = 0.5f),
                    border = BorderStroke(
                        1.dp,
                        if (unlocked) EmeraldWin else VegasGold.copy(alpha = 0.5f),
                    ),
                ) {
                    Text(
                        text = if (unlocked) "UNLOCKED" else "+${achievement.bonusTokens}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unlocked) EmeraldWin else VegasGoldBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            if (!unlocked) {
                LinearProgressIndicator(
                    progress = {
                        (progress.toFloat() / achievement.targetProgress.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = NeonCyan,
                    trackColor = ArcadeBlack,
                )
            }
        }
    }
}
