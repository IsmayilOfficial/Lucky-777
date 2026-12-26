package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.audio.SlotHapticEngine
import com.example.audio.SlotSoundEngine
import com.example.data.LocalPlayerProfileRepository
import com.example.model.ArcadeTab
import com.example.model.SlotUiState
import com.example.ui.components.AchievementUnlockedBanner
import com.example.ui.components.ActionControls
import com.example.ui.components.BalanceHudCard
import com.example.ui.components.HomeDashboardContent
import com.example.ui.components.MarqueeHeader
import com.example.ui.components.PaytableCard
import com.example.ui.components.ResultBanner
import com.example.ui.components.RewardsContent
import com.example.ui.components.SlotCabinet
import com.example.ui.components.StatsContent
import com.example.ui.components.WinFlashOverlay
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LocalArcadePalette
import com.example.ui.theme.LuckySlotsTheme
import com.example.ui.theme.SoftCoral
import com.example.viewmodel.SlotMachineViewModel

@Composable
fun SlotMachineScreen() {
    val viewModel: SlotMachineViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repository = LocalPlayerProfileRepository(app)
                val soundPlayer = SlotSoundEngine()
                val hapticPlayer = SlotHapticEngine(app)
                SlotMachineViewModel(
                    repository = repository,
                    soundPlayer = soundPlayer,
                    hapticPlayer = hapticPlayer,
                )
            }
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = uiState.selectedTab != ArcadeTab.HOME) {
        viewModel.selectTab(ArcadeTab.HOME)
    }

    LuckySlotsTheme(theme = uiState.profile.activeTheme) {
        val palette = LocalArcadePalette.current

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            palette.backgroundSpotlight,
                            palette.backgroundMid,
                            palette.backgroundBase,
                        ),
                        radius = 1400f,
                    )
                ),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 640.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    bottomBar = {
                        if (!isWideScreen) {
                            ArcadeBottomNavBar(
                                selectedTab = uiState.selectedTab,
                                hasClaimableReward = uiState.hasAnyDailyBonus,
                                onSelectTab = viewModel::selectTab,
                            )
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (isWideScreen) {
                            ArcadeNavRail(
                                selectedTab = uiState.selectedTab,
                                hasClaimableReward = uiState.hasAnyDailyBonus,
                                onSelectTab = viewModel::selectTab,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .windowInsetsPadding(WindowInsets.safeDrawing),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = if (isWideScreen) 920.dp else 540.dp)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                if (!uiState.profileError.isNullOrBlank()) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = CoralContainer,
                                        border = BorderStroke(1.dp, SoftCoral),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = uiState.profileError ?: "",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SoftCoral,
                                                modifier = Modifier.weight(1f),
                                            )
                                            TextButton(onClick = viewModel::clearError) {
                                                Text("OK", color = IvoryText)
                                            }
                                        }
                                    }
                                }

                                when (uiState.selectedTab) {
                                    ArcadeTab.HOME -> {
                                        MarqueeHeader(
                                            isMuted = uiState.isMuted,
                                            hapticsEnabled = uiState.hapticsEnabled,
                                            isSpinning = uiState.isSpinning,
                                            onToggleMute = viewModel::toggleMute,
                                            onToggleHaptics = viewModel::toggleHaptics,
                                        )
                                        BalanceHudCard(
                                            balance = uiState.balance,
                                            selectedBet = uiState.selectedBet,
                                        )
                                        HomeDashboardContent(
                                            uiState = uiState,
                                            onPlayClick = { viewModel.selectTab(ArcadeTab.PLAY) },
                                            onClaimDailyClick = viewModel::claimDailyReward,
                                            onOpenRewardsClick = { viewModel.selectTab(ArcadeTab.REWARDS) },
                                            onOpenStatsClick = { viewModel.selectTab(ArcadeTab.STATS) },
                                        )
                                    }

                                    ArcadeTab.PLAY -> {
                                        PlayCabinetSection(
                                            uiState = uiState,
                                            isWideScreen = isWideScreen,
                                            onToggleMute = viewModel::toggleMute,
                                            onToggleHaptics = viewModel::toggleHaptics,
                                            onSelectBet = viewModel::selectBet,
                                            onStartAutoSpin = viewModel::startAutoSpin,
                                            onStopAutoSpin = viewModel::stopAutoSpin,
                                            onSpinClick = viewModel::spin,
                                            onResetCoinsClick = viewModel::resetCoins,
                                        )
                                    }

                                    ArcadeTab.REWARDS -> {
                                        MarqueeHeader(
                                            isMuted = uiState.isMuted,
                                            hapticsEnabled = uiState.hapticsEnabled,
                                            isSpinning = uiState.isSpinning,
                                            onToggleMute = viewModel::toggleMute,
                                            onToggleHaptics = viewModel::toggleHaptics,
                                        )
                                        BalanceHudCard(
                                            balance = uiState.balance,
                                            selectedBet = uiState.selectedBet,
                                        )
                                        RewardsContent(
                                            uiState = uiState,
                                            onClaimDailyClick = viewModel::claimDailyReward,
                                            onSpinWheelClick = viewModel::spinDailyWheel,
                                            onSelectOrPurchaseTheme = viewModel::selectOrPurchaseTheme,
                                        )
                                    }

                                    ArcadeTab.STATS -> {
                                        MarqueeHeader(
                                            isMuted = uiState.isMuted,
                                            hapticsEnabled = uiState.hapticsEnabled,
                                            isSpinning = uiState.isSpinning,
                                            onToggleMute = viewModel::toggleMute,
                                            onToggleHaptics = viewModel::toggleHaptics,
                                        )
                                        StatsContent(
                                            uiState = uiState,
                                            onUpdateProfile = viewModel::updateProfileIdentity,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Achievement toast anchored safely below status bar
            AchievementUnlockedBanner(
                achievement = uiState.newlyUnlockedAchievement,
                onDismiss = viewModel::dismissAchievementBanner,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            )

            // Full-bleed tiered Neon Arcade screen-flash, confetti & floating payout overlay
            WinFlashOverlay(winFlashEffect = uiState.winFlashEffect)
        }
    }
}

@Composable
private fun PlayCabinetSection(
    uiState: SlotUiState,
    isWideScreen: Boolean,
    onToggleMute: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectBet: (Int) -> Unit,
    onStartAutoSpin: (Int) -> Unit,
    onStopAutoSpin: () -> Unit,
    onSpinClick: () -> Unit,
    onResetCoinsClick: () -> Unit,
) {
    if (isWideScreen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1.15f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                MarqueeHeader(
                    isMuted = uiState.isMuted,
                    hapticsEnabled = uiState.hapticsEnabled,
                    isSpinning = uiState.isSpinning,
                    onToggleMute = onToggleMute,
                    onToggleHaptics = onToggleHaptics,
                )
                SlotCabinet(
                    reels = uiState.reels,
                    lockedReels = uiState.lockedReels,
                    winningIndices = uiState.winningIndices,
                    outcome = uiState.outcome,
                )
                ResultBanner(
                    outcome = uiState.outcome,
                    message = uiState.resultMessage,
                )
            }

            Column(
                modifier = Modifier.weight(0.85f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                BalanceHudCard(
                    balance = uiState.balance,
                    selectedBet = uiState.selectedBet,
                )
                ActionControls(
                    uiState = uiState,
                    onSelectBet = onSelectBet,
                    onStartAutoSpin = onStartAutoSpin,
                    onStopAutoSpin = onStopAutoSpin,
                    onSpinClick = onSpinClick,
                    onResetCoinsClick = onResetCoinsClick,
                )
                PaytableCard(selectedBet = uiState.selectedBet)
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MarqueeHeader(
                isMuted = uiState.isMuted,
                hapticsEnabled = uiState.hapticsEnabled,
                isSpinning = uiState.isSpinning,
                onToggleMute = onToggleMute,
                onToggleHaptics = onToggleHaptics,
            )
            BalanceHudCard(
                balance = uiState.balance,
                selectedBet = uiState.selectedBet,
            )
            SlotCabinet(
                reels = uiState.reels,
                lockedReels = uiState.lockedReels,
                winningIndices = uiState.winningIndices,
                outcome = uiState.outcome,
            )
            ResultBanner(
                outcome = uiState.outcome,
                message = uiState.resultMessage,
            )
            ActionControls(
                uiState = uiState,
                onSelectBet = onSelectBet,
                onStartAutoSpin = onStartAutoSpin,
                onStopAutoSpin = onStopAutoSpin,
                onSpinClick = onSpinClick,
                onResetCoinsClick = onResetCoinsClick,
            )
            PaytableCard(selectedBet = uiState.selectedBet)
        }
    }
}

@Composable
private fun ArcadeBottomNavBar(
    selectedTab: ArcadeTab,
    hasClaimableReward: Boolean,
    onSelectTab: (ArcadeTab) -> Unit,
) {
    val palette = LocalArcadePalette.current
    NavigationBar(
        containerColor = palette.surface,
        contentColor = IvoryText,
    ) {
        ArcadeTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                icon = {
                    TabIcon(tab = tab, selected = selected, showBadge = tab == ArcadeTab.REWARDS && hasClaimableReward)
                },
                label = {
                    Text(
                        text = tabLabel(tab),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = palette.goldBright,
                    selectedTextColor = palette.goldBright,
                    indicatorColor = palette.surfaceElevated,
                    unselectedIconColor = palette.mutedText,
                    unselectedTextColor = palette.mutedText,
                ),
            )
        }
    }
}

@Composable
private fun ArcadeNavRail(
    selectedTab: ArcadeTab,
    hasClaimableReward: Boolean,
    onSelectTab: (ArcadeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    NavigationRail(
        modifier = modifier,
        containerColor = palette.surface,
        contentColor = IvoryText,
    ) {
        ArcadeTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                icon = {
                    TabIcon(tab = tab, selected = selected, showBadge = tab == ArcadeTab.REWARDS && hasClaimableReward)
                },
                label = {
                    Text(
                        text = tabLabel(tab),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = palette.goldBright,
                    selectedTextColor = palette.goldBright,
                    indicatorColor = palette.surfaceElevated,
                    unselectedIconColor = palette.mutedText,
                    unselectedTextColor = palette.mutedText,
                ),
            )
        }
    }
}

@Composable
private fun TabIcon(
    tab: ArcadeTab,
    selected: Boolean,
    showBadge: Boolean,
) {
    val palette = LocalArcadePalette.current
    val icon = when (tab) {
        ArcadeTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        ArcadeTab.PLAY -> if (selected) Icons.Filled.Casino else Icons.Outlined.Casino
        ArcadeTab.REWARDS -> if (selected) Icons.Filled.CardGiftcard else Icons.Outlined.CardGiftcard
        ArcadeTab.STATS -> if (selected) Icons.Filled.BarChart else Icons.Outlined.BarChart
    }
    if (showBadge) {
        BadgedBox(
            badge = {
                Badge(containerColor = palette.winAccent, contentColor = palette.backgroundBase)
            }
        ) {
            Icon(imageVector = icon, contentDescription = tabLabel(tab))
        }
    } else {
        Icon(imageVector = icon, contentDescription = tabLabel(tab))
    }
}

@Composable
private fun tabLabel(tab: ArcadeTab): String = when (tab) {
    ArcadeTab.HOME -> stringResource(R.string.nav_home)
    ArcadeTab.PLAY -> stringResource(R.string.nav_play)
    ArcadeTab.REWARDS -> stringResource(R.string.nav_rewards)
    ArcadeTab.STATS -> stringResource(R.string.nav_stats)
}
