package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AchievementDefinition
import com.example.model.SlotConstants
import com.example.model.SlotSymbol
import com.example.model.SlotUiState
import com.example.model.SpinOutcome
import com.example.ui.theme.ArcadeBlack
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCharcoal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedLavender
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMagentaDeep
import com.example.ui.theme.ReelWellDark
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.VegasGold
import com.example.ui.theme.VegasGoldBright
import com.example.ui.theme.VegasGoldDeep

import com.example.ui.theme.LocalArcadePalette

@Composable
fun MarqueeHeader(
    isMuted: Boolean,
    hapticsEnabled: Boolean,
    isSpinning: Boolean,
    onToggleMute: () -> Unit,
    onToggleHaptics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    val infiniteTransition = rememberInfiniteTransition(label = "marquee_bulbs")
    val bulbPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSpinning) 280 else 850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bulb_phase",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.horizontalGradient(
                listOf(palette.secondaryAccent, palette.goldBright, palette.primaryAccent, palette.goldBright, palette.secondaryAccent)
            ),
        ),
        shadowElevation = 10.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BulbStrip(phase = bulbPhase, count = 13)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onToggleHaptics,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("haptics_toggle_button"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = ElevatedCharcoal,
                        contentColor = if (hapticsEnabled) NeonCyan else MutedLavender.copy(alpha = 0.5f),
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Vibration,
                        contentDescription = stringResource(
                            if (hapticsEnabled) R.string.disable_haptics_cd else R.string.enable_haptics_cd
                        ),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.marquee_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = VegasGoldBright,
                    )
                    Text(
                        text = stringResource(R.string.marquee_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                        textAlign = TextAlign.Center,
                    )
                }

                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mute_toggle_button"),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = ElevatedCharcoal,
                        contentColor = if (isMuted) MutedLavender.copy(alpha = 0.5f) else VegasGold,
                    ),
                ) {
                    Icon(
                        imageVector = if (isMuted) {
                            Icons.AutoMirrored.Filled.VolumeOff
                        } else {
                            Icons.AutoMirrored.Filled.VolumeUp
                        },
                        contentDescription = stringResource(
                            if (isMuted) R.string.unmute_sound_cd else R.string.mute_sound_cd
                        ),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            BulbStrip(phase = 1f - bulbPhase, count = 13)
        }
    }
}

@Composable
private fun BulbStrip(phase: Float, count: Int) {
    val palette = LocalArcadePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val lit = if (index % 2 == 0) phase > 0.45f else phase <= 0.55f
            val color = when {
                lit && index % 3 == 0 -> palette.secondaryAccent
                lit && index % 3 == 1 -> palette.goldBright
                lit -> palette.primaryAccent
                else -> palette.surfaceElevated
            }
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun BalanceHudCard(
    balance: Int,
    selectedBet: Int = SlotConstants.DEFAULT_BET,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    val animatedBalance by animateIntAsState(
        targetValue = balance,
        animationSpec = tween(durationMillis = 360),
        label = "balance_counter",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(1.5.dp, palette.goldAccent.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(palette.goldBright, VegasGoldDeep))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = palette.backgroundBase,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.balance_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.secondaryAccent,
                    )
                    Text(
                        text = "$animatedBalance ${stringResource(R.string.coins_unit)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = MaterialTheme.typography.labelLarge.fontFamily,
                        ),
                        color = palette.goldBright,
                        modifier = Modifier.testTag("balance_text"),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.primaryDeep.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, palette.primaryAccent.copy(alpha = 0.8f)),
            ) {
                Text(
                    text = stringResource(R.string.spin_cost_badge_format, selectedBet),
                    style = MaterialTheme.typography.labelMedium,
                    color = IvoryText,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("spin_cost_badge"),
                )
            }
        }
    }
}

@Composable
fun SlotCabinet(
    reels: List<SlotSymbol>,
    lockedReels: List<Boolean>,
    winningIndices: Set<Int>,
    outcome: SpinOutcome,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    val cabinetBorderColor by animateColorAsState(
        targetValue = when (outcome) {
            SpinOutcome.THREE_MATCH -> palette.winAccent
            SpinOutcome.TWO_MATCH -> palette.goldBright
            SpinOutcome.SPINNING -> palette.secondaryAccent
            else -> palette.primaryAccent
        },
        animationSpec = tween(250),
        label = "cabinet_border",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(palette.backgroundSpotlight, palette.surface, palette.backgroundMid)
                )
            )
            .border(
                width = 2.5.dp,
                brush = Brush.linearGradient(
                    listOf(palette.secondaryAccent, cabinetBorderColor, palette.goldBright)
                ),
                shape = RoundedCornerShape(24.dp),
            )
            .padding(14.dp),
    ) {
        // Subtle horizontal laser payline behind the three reel wells
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            cabinetBorderColor.copy(alpha = 0.65f),
                            Color.Transparent,
                        )
                    )
                ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            reels.forEachIndexed { index, symbol ->
                val isLocked = lockedReels.getOrElse(index) { true }
                val isWinning = index in winningIndices
                ReelSlotWindow(
                    symbol = symbol,
                    isLocked = isLocked,
                    isWinning = isWinning,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("reel_$index"),
                )
            }
        }
    }
}

@Composable
private fun ReelSlotWindow(
    symbol: SlotSymbol,
    isLocked: Boolean,
    isWinning: Boolean,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isWinning -> 1.09f
            isLocked -> 1f
            else -> 0.93f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "reel_scale",
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isWinning -> EmeraldWin
            !isLocked -> NeonCyan
            else -> VegasGold.copy(alpha = 0.45f)
        },
        animationSpec = tween(200),
        label = "reel_border",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        ArcadeBlack,
                        ReelWellDark,
                        Color(0xFF1B1035),
                        ReelWellDark,
                        ArcadeBlack,
                    )
                )
            )
            .border(
                width = if (isWinning) 2.5.dp else 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            .padding(vertical = 16.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .size(66.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = symbol,
                transitionSpec = {
                    val duration = if (isLocked) 140 else 55
                    (slideInVertically(animationSpec = tween(duration)) { height -> -height } +
                        fadeIn(animationSpec = tween(duration)))
                        .togetherWith(
                            slideOutVertically(animationSpec = tween(duration)) { height -> height } +
                                fadeOut(animationSpec = tween(duration))
                        )
                },
                label = "reel_symbol_roll",
            ) { animatedSymbol ->
                SlotSymbolArtwork(
                    symbol = animatedSymbol,
                    iconSize = 62.dp,
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = symbol.displayName.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = if (isWinning) EmeraldWin else MutedLavender,
            maxLines = 1,
        )
    }
}

@Composable
fun ResultBanner(
    outcome: SpinOutcome,
    message: String,
    modifier: Modifier = Modifier,
) {
    val (bgColor, borderColor, textColor) = when (outcome) {
        SpinOutcome.THREE_MATCH -> Triple(EmeraldContainer, EmeraldWin, EmeraldWin)
        SpinOutcome.TWO_MATCH -> Triple(EmeraldContainer.copy(alpha = 0.78f), VegasGoldBright, VegasGoldBright)
        SpinOutcome.OUT_OF_COINS -> Triple(CoralContainer, SoftCoral, SoftCoral)
        SpinOutcome.SPINNING -> Triple(ElevatedCharcoal, NeonCyan.copy(alpha = 0.75f), IvoryText)
        else -> Triple(ElevatedCharcoal, VegasGold.copy(alpha = 0.35f), IvoryText)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, borderColor),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = textColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("result_message"),
        )
    }
}

@Composable
fun ActionControls(
    uiState: SlotUiState,
    onSelectBet: (Int) -> Unit,
    onStartAutoSpin: (Int) -> Unit,
    onStopAutoSpin: () -> Unit,
    onSpinClick: () -> Unit,
    onResetCoinsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BetStakeSelector(
            selectedBet = uiState.selectedBet,
            balance = uiState.balance,
            isSpinning = uiState.isSpinning || uiState.isAutoSpinning,
            onSelectBet = onSelectBet,
        )

        AutoSpinControls(
            autoSpinRemaining = uiState.autoSpinRemaining,
            canStartAutoSpin = uiState.canSpin,
            onStartAutoSpin = onStartAutoSpin,
            onStopAutoSpin = onStopAutoSpin,
        )

        if (uiState.needsLowerBet) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lower_bet_hint"),
                shape = RoundedCornerShape(12.dp),
                color = CoralContainer.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, SoftCoral.copy(alpha = 0.7f)),
            ) {
                Text(
                    text = stringResource(
                        R.string.lower_bet_hint,
                        uiState.selectedBet,
                        SlotConstants.MIN_BET,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftCoral,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        Button(
            onClick = onSpinClick,
            enabled = uiState.canSpin,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .minimumInteractiveComponentSize()
                .testTag("spin_button"),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primaryAccent,
                contentColor = IvoryText,
                disabledContainerColor = palette.surfaceElevated,
                disabledContentColor = palette.mutedText.copy(alpha = 0.6f),
            ),
            border = BorderStroke(
                width = 2.dp,
                color = if (uiState.canSpin) palette.goldBright else palette.mutedText.copy(alpha = 0.25f),
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 8.dp,
                pressedElevation = 2.dp,
                disabledElevation = 0.dp,
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.Casino,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (uiState.isSpinning || uiState.isAutoSpinning) {
                    stringResource(R.string.spinning_button)
                } else {
                    "${stringResource(R.string.spin_button)}  •  -${uiState.selectedBet} ${stringResource(R.string.coins_unit)}"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
        }

        if (uiState.isOutOfCoins) {
            Button(
                onClick = onResetCoinsClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("reset_coins_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.goldAccent,
                    contentColor = palette.backgroundBase,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.reset_coins_cd),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.reset_coins_button),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun AutoSpinControls(
    autoSpinRemaining: Int,
    canStartAutoSpin: Boolean,
    onStartAutoSpin: (Int) -> Unit,
    onStopAutoSpin: () -> Unit,
) {
    val palette = LocalArcadePalette.current
    val isRunning = autoSpinRemaining > 0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auto_spin_card"),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isRunning) palette.goldBright else palette.primaryAccent.copy(alpha = 0.35f),
        ),
    ) {
        if (isRunning) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Autorenew,
                        contentDescription = null,
                        tint = palette.goldBright,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "AUTO-SPIN ACTIVE • $autoSpinRemaining LEFT",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.goldBright,
                        modifier = Modifier.testTag("auto_spin_remaining_text"),
                    )
                }

                Button(
                    onClick = onStopAutoSpin,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("stop_auto_spin_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftCoral,
                        contentColor = ArcadeBlack,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "Stop auto-spin",
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("STOP", style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Autorenew,
                        contentDescription = null,
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "AUTO",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.secondaryAccent,
                    )
                }

                SlotConstants.AUTO_SPIN_OPTIONS.forEach { count ->
                    Surface(
                        onClick = { onStartAutoSpin(count) },
                        enabled = canStartAutoSpin,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("auto_spin_chip_$count"),
                        shape = RoundedCornerShape(12.dp),
                        color = palette.surfaceElevated,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (canStartAutoSpin) palette.primaryAccent.copy(alpha = 0.5f) else palette.mutedText.copy(alpha = 0.2f),
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${count}×",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (canStartAutoSpin) IvoryText else palette.mutedText.copy(alpha = 0.45f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BetStakeSelector(
    selectedBet: Int,
    balance: Int,
    isSpinning: Boolean,
    onSelectBet: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DeepObsidian,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.bet_stake_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                )
                Text(
                    text = "MAX 777: +${selectedBet * SlotConstants.threeMatchMultiplier(SlotSymbol.SEVEN)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = VegasGoldBright,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SlotConstants.BET_OPTIONS.forEach { bet ->
                    val isSelected = selectedBet == bet
                    val isAffordable = balance >= bet
                    Surface(
                        onClick = { onSelectBet(bet) },
                        enabled = !isSpinning,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("bet_chip_$bet"),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isSelected -> NeonCyan.copy(alpha = 0.18f)
                            else -> ElevatedCharcoal
                        },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = when {
                                isSelected -> VegasGoldBright
                                isAffordable -> NeonCyan.copy(alpha = 0.4f)
                                else -> MutedLavender.copy(alpha = 0.25f)
                            },
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "$bet",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    isSelected -> VegasGoldBright
                                    isAffordable -> IvoryText
                                    else -> MutedLavender.copy(alpha = 0.55f)
                                },
                            )
                            Text(
                                text = stringResource(R.string.coins_unit),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) NeonCyan else MutedLavender.copy(alpha = 0.75f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaytableCard(
    selectedBet: Int = SlotConstants.DEFAULT_BET,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("paytable_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DeepObsidian),
        border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.paytable_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = VegasGoldBright,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SlotSymbol.entries.forEach { symbol ->
                        SlotSymbolArtwork(
                            symbol = symbol,
                            iconSize = 24.dp,
                            includeContentDescription = false,
                        )
                    }
                }
            }

            HorizontalDivider(color = NeonCyan.copy(alpha = 0.22f))

            PaytableRow(
                label = "3× Gold 777 (50×)",
                value = "+${selectedBet * SlotConstants.threeMatchMultiplier(SlotSymbol.SEVEN)} TOKENS",
                valueColor = VegasGoldBright,
            )
            PaytableRow(
                label = "3× Neon Bell (15×)",
                value = "+${selectedBet * SlotConstants.threeMatchMultiplier(SlotSymbol.BELL)} TOKENS",
                valueColor = NeonCyan,
            )
            PaytableRow(
                label = "3× Neon Lemon (12×)",
                value = "+${selectedBet * SlotConstants.threeMatchMultiplier(SlotSymbol.LEMON)} TOKENS",
                valueColor = EmeraldWin,
            )
            PaytableRow(
                label = "3× Neon Cherry (10×)",
                value = "+${selectedBet * SlotConstants.threeMatchMultiplier(SlotSymbol.CHERRY)} TOKENS",
                valueColor = EmeraldWin,
            )
            PaytableRow(
                label = "2× Gold 777 (4×)",
                value = "+${selectedBet * SlotConstants.twoMatchMultiplier(SlotSymbol.SEVEN)} TOKENS",
                valueColor = VegasGold,
            )
            PaytableRow(
                label = "2× Bell / Lemon / Cherry (2×)",
                value = "+${selectedBet * SlotConstants.twoMatchMultiplier(SlotSymbol.CHERRY)} TOKENS",
                valueColor = VegasGold,
            )
            PaytableRow(
                label = stringResource(R.string.paytable_spin_cost),
                value = "$selectedBet ${stringResource(R.string.coins_unit)}",
                valueColor = SoftCoral,
            )

            Text(
                text = stringResource(R.string.entertainment_disclaimer),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedLavender,
            )
        }
    }
}

@Composable
private fun PaytableRow(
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

@Composable
fun AchievementUnlockedBanner(
    achievement: AchievementDefinition?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = achievement != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier,
    ) {
        if (achievement != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("achievement_unlocked_banner"),
                shape = RoundedCornerShape(16.dp),
                color = EmeraldContainer,
                border = BorderStroke(1.5.dp, VegasGoldBright),
                shadowElevation = 12.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = VegasGoldBright,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ACHIEVEMENT UNLOCKED • +${achievement.bonusTokens} TOKENS",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldWin,
                            )
                            Text(
                                text = achievement.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss achievement notification",
                            tint = MutedLavender,
                        )
                    }
                }
            }
        }
    }
}
