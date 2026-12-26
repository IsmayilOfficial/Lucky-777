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
import com.example.model.ArcadeTheme
import com.example.model.SlotConstants
import com.example.model.SlotUiState
import com.example.model.achievementProgress
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LocalArcadePalette

@Composable
fun RewardsContent(
    uiState: SlotUiState,
    onClaimDailyClick: () -> Unit,
    onSpinWheelClick: () -> Unit,
    onSelectOrPurchaseTheme: (ArcadeTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Daily Bonus Prize Wheel
        PrizeWheelCard(
            canSpinWheel = uiState.canSpinDailyWheel,
            isWheelSpinning = uiState.isWheelSpinning,
            wheelSpinEvent = uiState.wheelSpinEvent,
            lastWheelReward = uiState.lastWheelReward,
            onSpinWheelClick = onSpinWheelClick,
        )

        // 7-Day Daily Rewards Calendar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("daily_rewards_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.5.dp, palette.goldAccent.copy(alpha = 0.55f)),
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
                            tint = palette.goldBright,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "DAILY REWARDS",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.goldBright,
                            )
                            Text(
                                text = "7-Day Free Arcade Token Streak",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedText,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.55f)),
                    ) {
                        Text(
                            text = "STREAK ${uiState.profile.dailyStreak}/7",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.secondaryAccent,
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
                        containerColor = palette.winAccent,
                        contentColor = palette.backgroundBase,
                        disabledContainerColor = palette.surfaceElevated,
                        disabledContentColor = palette.mutedText,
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

        // Neon Theme Shop
        ThemeShopCard(
            profile = uiState.profile,
            balance = uiState.balance,
            controlsDisabled = uiState.isSpinning || uiState.isAutoSpinning || uiState.isWheelSpinning,
            onSelectOrPurchaseTheme = onSelectOrPurchaseTheme,
        )

        // Achievements List
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("achievements_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surface),
            border = BorderStroke(1.5.dp, palette.secondaryAccent.copy(alpha = 0.45f)),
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
                            tint = palette.goldBright,
                            modifier = Modifier.size(26.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ACHIEVEMENTS",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.goldBright,
                        )
                    }
                    Text(
                        text = "${uiState.profile.unlockedAchievements.size}/${ALL_ACHIEVEMENTS.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.secondaryAccent,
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
    val palette = LocalArcadePalette.current
    val containerColor = when {
        isNextReady -> palette.winContainer
        isClaimed -> palette.surfaceElevated
        else -> palette.backgroundBase.copy(alpha = 0.6f)
    }
    val borderColor = when {
        isNextReady -> palette.winAccent
        isClaimed -> palette.goldAccent.copy(alpha = 0.7f)
        else -> palette.mutedText.copy(alpha = 0.25f)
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
                color = if (isNextReady) palette.winAccent else palette.mutedText,
            )
            Text(
                text = "+$reward",
                style = MaterialTheme.typography.labelLarge,
                color = if (isClaimed || isNextReady) palette.goldBright else IvoryText,
                textAlign = TextAlign.Center,
            )
            Icon(
                imageVector = if (isClaimed) Icons.Filled.CheckCircle else Icons.Filled.CardGiftcard,
                contentDescription = if (isClaimed) "Day $day claimed" else "Day $day reward",
                tint = when {
                    isNextReady -> palette.winAccent
                    isClaimed -> palette.goldBright
                    else -> palette.mutedText.copy(alpha = 0.5f)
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
    val palette = LocalArcadePalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("achievement_${achievement.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (unlocked) palette.winContainer.copy(alpha = 0.65f) else palette.surfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) palette.winAccent.copy(alpha = 0.75f) else palette.mutedText.copy(alpha = 0.2f),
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
                        tint = if (unlocked) palette.winAccent else palette.mutedText,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = achievement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) palette.goldBright else IvoryText,
                        )
                        Text(
                            text = achievement.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.backgroundBase.copy(alpha = 0.5f),
                    border = BorderStroke(
                        1.dp,
                        if (unlocked) palette.winAccent else palette.goldAccent.copy(alpha = 0.5f),
                    ),
                ) {
                    Text(
                        text = if (unlocked) "UNLOCKED" else "+${achievement.bonusTokens}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unlocked) palette.winAccent else palette.goldBright,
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
                    color = palette.secondaryAccent,
                    trackColor = palette.backgroundBase,
                )
            }
        }
    }
}
