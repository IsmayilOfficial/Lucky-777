package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.model.ArcadeTheme
import com.example.model.PlayerProfile
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LocalArcadePalette
import com.example.ui.theme.arcadePaletteFor

@Composable
fun ThemeShopCard(
    profile: PlayerProfile,
    balance: Int,
    controlsDisabled: Boolean,
    onSelectOrPurchaseTheme: (ArcadeTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_shop_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.5.dp, palette.goldAccent.copy(alpha = 0.55f)),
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
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        tint = palette.goldBright,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "NEON THEME SHOP",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.goldBright,
                        )
                        Text(
                            text = "Unlock cabinet palettes with virtual tokens",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText,
                        )
                    }
                }
            }

            ArcadeTheme.entries.forEach { theme ->
                val isUnlocked = profile.isThemeUnlocked(theme)
                val isActive = profile.activeTheme == theme
                val canAfford = balance >= theme.costTokens
                val preview = arcadePaletteFor(theme)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_item_${theme.name}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isActive) palette.surfaceElevated else preview.backgroundMid.copy(alpha = 0.85f),
                    border = BorderStroke(
                        width = if (isActive) 2.dp else 1.dp,
                        color = if (isActive) preview.goldBright else preview.secondaryAccent.copy(alpha = 0.45f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Mini palette swatch preview
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(
                                    preview.backgroundSpotlight,
                                    preview.primaryAccent,
                                    preview.secondaryAccent,
                                    preview.goldBright,
                                ).forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(swatch),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = theme.displayName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isActive) preview.goldBright else IvoryText,
                                )
                                Text(
                                    text = theme.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = preview.mutedText,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = { onSelectOrPurchaseTheme(theme) },
                            enabled = !controlsDisabled && !isActive && (isUnlocked || canAfford),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("theme_action_${theme.name}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = when {
                                    isActive -> palette.winContainer
                                    isUnlocked -> palette.secondaryAccent
                                    canAfford -> palette.goldAccent
                                    else -> palette.surfaceElevated
                                },
                                contentColor = when {
                                    isActive -> palette.winAccent
                                    isUnlocked || canAfford -> palette.backgroundBase
                                    else -> palette.mutedText
                                },
                                disabledContainerColor = if (isActive) palette.winContainer else palette.surfaceElevated,
                                disabledContentColor = if (isActive) palette.winAccent else palette.mutedText.copy(alpha = 0.65f),
                            ),
                        ) {
                            when {
                                isActive -> {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ACTIVE", style = MaterialTheme.typography.labelMedium)
                                }
                                isUnlocked -> {
                                    Text("EQUIP", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${theme.costTokens}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
