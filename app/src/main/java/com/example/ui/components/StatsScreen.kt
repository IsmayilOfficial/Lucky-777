package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.SlotUiState
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.VegasGold
import com.example.ui.theme.VegasGoldBright

@Composable
fun StatsContent(
    uiState: SlotUiState,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.profile

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Player Profile Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_profile_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
            border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.5f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ElevatedCharcoal,
                    border = BorderStroke(1.dp, VegasGold.copy(alpha = 0.5f)),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = VegasGoldBright,
                        modifier = Modifier
                            .padding(10.dp)
                            .size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText,
                    )
                    Text(
                        text = "Saved Locally on Device • Free Arcade Profile",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan,
                    )
                }
            }
        }

        // Lifetime Statistics Grid
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_stats_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DeepObsidian),
            border = BorderStroke(1.5.dp, VegasGold.copy(alpha = 0.5f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.BarChart,
                        contentDescription = null,
                        tint = VegasGoldBright,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PLAYER STATS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VegasGoldBright,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatGridTile(
                        label = "TOTAL SPINS",
                        value = profile.totalSpins.toString(),
                        accent = NeonCyan,
                        modifier = Modifier.weight(1f),
                    )
                    StatGridTile(
                        label = "WIN RATE",
                        value = "${profile.winRatePercent}%",
                        accent = EmeraldWin,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatGridTile(
                        label = "TOTAL WINS",
                        value = profile.totalWins.toString(),
                        accent = VegasGoldBright,
                        modifier = Modifier.weight(1f),
                    )
                    StatGridTile(
                        label = "JACKPOTS (3x)",
                        value = profile.jackpotsHit.toString(),
                        accent = NeonMagenta,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatGridTile(
                        label = "TRIPLE 777s",
                        value = profile.tripleSevensHit.toString(),
                        accent = VegasGoldBright,
                        modifier = Modifier.weight(1f),
                    )
                    StatGridTile(
                        label = "BIGGEST WIN",
                        value = "+${profile.biggestWin}",
                        accent = EmeraldWin,
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(color = VegasGold.copy(alpha = 0.2f))

                StatDetailRow(
                    label = "Cumulative Tokens Won",
                    value = "${profile.totalTokensWon} TOKENS",
                    valueColor = VegasGoldBright,
                )
                StatDetailRow(
                    label = "Daily Reward Streak",
                    value = "${profile.dailyStreak} / 7 DAYS",
                    valueColor = NeonCyan,
                )
                StatDetailRow(
                    label = "Achievements Unlocked",
                    value = "${profile.unlockedAchievements.size} / ${ALL_ACHIEVEMENTS.size}",
                    valueColor = EmeraldWin,
                )
            }
        }

        // Entertainment & Fair-Play Notice
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = ElevatedCharcoal),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Lucky 777 Arcade uses free virtual tokens only. There is no real-money betting, no in-app purchases, and no cash prizes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedLavender,
                )
            }
        }
    }
}

@Composable
private fun StatGridTile(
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
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedLavender,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall,
                color = accent,
            )
        }
    }
}

@Composable
private fun StatDetailRow(
    label: String,
    value: String,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = IvoryText,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
        )
    }
}
