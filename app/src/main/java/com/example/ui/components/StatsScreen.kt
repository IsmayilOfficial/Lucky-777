package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.ArcadeAvatar
import com.example.model.SlotUiState
import com.example.ui.theme.ArcadeBlack
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.VegasGold
import com.example.ui.theme.VegasGoldBright

@Composable
fun StatsContent(
    uiState: SlotUiState,
    onUpdateProfile: (displayName: String, avatar: ArcadeAvatar) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profile = uiState.profile
    val activeAvatar = profile.avatar
    var showEditDialog by remember { mutableStateOf(false) }

    if (showEditDialog) {
        ProfileEditorDialog(
            initialName = profile.displayName,
            initialAvatar = activeAvatar,
            onDismiss = { showEditDialog = false },
            onSave = { newName, newAvatar ->
                onUpdateProfile(newName, newAvatar)
                showEditDialog = false
            },
        )
    }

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
            border = BorderStroke(1.5.dp, activeAvatar.accentColor.copy(alpha = 0.6f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElevatedCharcoal,
                        border = BorderStroke(1.5.dp, activeAvatar.accentColor.copy(alpha = 0.8f)),
                    ) {
                        Icon(
                            imageVector = activeAvatar.icon,
                            contentDescription = activeAvatar.label,
                            tint = activeAvatar.accentColor,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.titleLarge,
                            color = IvoryText,
                            modifier = Modifier.testTag("profile_display_name"),
                        )
                        Text(
                            text = "${activeAvatar.label} • Saved on Device",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonCyan,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("edit_profile_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = VegasGoldBright),
                    border = BorderStroke(1.dp, VegasGold.copy(alpha = 0.6f)),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Edit arcade profile",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.labelMedium,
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

        // Token Balance Trend Chart
        BalanceTrendChartCard(history = uiState.spinHistory)

        // Recent Spins Feed
        RecentSpinsFeedCard(history = uiState.spinHistory)

        // Entertainment & Fair-Play Notice
        val palette = com.example.ui.theme.LocalArcadePalette.current
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = palette.surfaceElevated),
            border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.35f)),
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
                    tint = palette.secondaryAccent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Lucky 777 Arcade uses free virtual tokens only. There is no real-money betting, no in-app purchases, and no cash prizes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedText,
                )
            }
        }
    }
}

@Composable
private fun ProfileEditorDialog(
    initialName: String,
    initialAvatar: ArcadeAvatar,
    onDismiss: () -> Unit,
    onSave: (String, ArcadeAvatar) -> Unit,
) {
    var draftName by remember(initialName) { mutableStateOf(initialName) }
    var selectedAvatar by remember(initialAvatar) { mutableStateOf(initialAvatar) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepObsidian,
        titleContentColor = VegasGoldBright,
        textContentColor = IvoryText,
        title = {
            Text(
                text = "Customize Arcade Profile",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 24) draftName = it },
                    label = { Text("Arcade Nickname") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nickname_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = MutedLavender.copy(alpha = 0.45f),
                        focusedLabelColor = NeonCyan,
                        unfocusedLabelColor = MutedLavender,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        cursorColor = VegasGoldBright,
                    ),
                )

                Text(
                    text = "CHOOSE AVATAR BADGE",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                )

                val avatarRows = ArcadeAvatar.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    avatarRows.forEach { rowAvatars ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowAvatars.forEach { avatar ->
                                val isSelected = avatar == selectedAvatar
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable { selectedAvatar = avatar }
                                        .testTag("avatar_option_${avatar.name}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) {
                                        avatar.accentColor.copy(alpha = 0.18f)
                                    } else {
                                        ElevatedCharcoal
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) avatar.accentColor else MutedLavender.copy(alpha = 0.25f),
                                    ),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = avatar.icon,
                                                contentDescription = avatar.label,
                                                tint = avatar.accentColor,
                                                modifier = Modifier.size(24.dp),
                                            )
                                            Text(
                                                text = avatar.label.substringBefore(' '),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) IvoryText else MutedLavender,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draftName, selectedAvatar) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("save_profile_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VegasGold,
                    contentColor = ArcadeBlack,
                ),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Text("Cancel", color = MutedLavender)
            }
        },
    )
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
