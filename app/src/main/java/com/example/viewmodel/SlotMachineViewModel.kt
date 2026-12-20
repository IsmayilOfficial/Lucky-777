package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SlotAudioPlayer
import com.example.audio.SlotHapticPlayer
import com.example.data.PlayerProfileDataSource
import com.example.model.AchievementDefinition
import com.example.model.ArcadeAvatar
import com.example.model.ArcadeTab
import com.example.model.PlayerProfile
import com.example.model.SlotConstants
import com.example.model.SlotSymbol
import com.example.model.SlotUiState
import com.example.model.SpinOutcome
import com.example.model.WinFlashEffect
import com.example.model.currentUtcDateString
import com.example.model.evaluateNewlyUnlockedAchievements
import com.example.model.evaluateSpin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class SlotMachineViewModel(
    private val repository: PlayerProfileDataSource,
    private val soundPlayer: SlotAudioPlayer,
    private val hapticPlayer: SlotHapticPlayer,
    private val random: Random = Random.Default,
    private val clockMillis: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SlotUiState(
            profile = PlayerProfile(),
            isProfileLoading = true,
            todayUtcDate = currentUtcDateString(clockMillis()),
        )
    )
    val uiState: StateFlow<SlotUiState> = _uiState.asStateFlow()

    private var spinJob: Job? = null
    private var achievementBannerJob: Job? = null
    private var nextWinFlashId = 0L

    init {
        loadLocalProfile()
    }

    private fun loadLocalProfile() {
        viewModelScope.launch {
            repository.ensureProfileExists()
            repository.observeProfile().collect { localProfile ->
                if (localProfile != null) {
                    soundPlayer.isMuted = !localProfile.soundEnabled
                    hapticPlayer.isEnabled = localProfile.hapticsEnabled
                    _uiState.update { current ->
                        val syncedBalance = if (current.isSpinning) current.balance else localProfile.tokens
                        current.copy(
                            profile = localProfile,
                            balance = syncedBalance,
                            isProfileLoading = false,
                            profileError = null,
                            isMuted = !localProfile.soundEnabled,
                            hapticsEnabled = localProfile.hapticsEnabled,
                            todayUtcDate = currentUtcDateString(clockMillis()),
                        )
                    }
                }
            }
        }
    }

    fun selectTab(tab: ArcadeTab) {
        if (_uiState.value.selectedTab == tab) return
        soundPlayer.playUiTap()
        hapticPlayer.playTap()
        _uiState.update {
            it.copy(
                selectedTab = tab,
                todayUtcDate = currentUtcDateString(clockMillis()),
            )
        }
    }

    fun selectBet(betAmount: Int) {
        val current = _uiState.value
        if (current.isSpinning || betAmount !in SlotConstants.BET_OPTIONS || current.selectedBet == betAmount) {
            return
        }
        soundPlayer.playUiTap()
        hapticPlayer.playTap()
        _uiState.update { it.copy(selectedBet = betAmount) }
    }

    fun spin() {
        val current = _uiState.value
        if (!current.canSpin) return

        val betAmount = current.selectedBet
        val balanceAfterBet = current.balance - betAmount
        val finalReels = List(SlotConstants.REEL_COUNT) {
            SlotSymbol.entries[random.nextInt(SlotSymbol.entries.size)]
        }

        hapticPlayer.playTap()
        _uiState.update {
            it.copy(
                balance = balanceAfterBet,
                lockedReels = listOf(false, false, false),
                winningIndices = emptySet(),
                isSpinning = true,
                outcome = SpinOutcome.SPINNING,
                resultMessage = "Spinning for ${betAmount * SlotConstants.threeMatchMultiplier(SlotSymbol.SEVEN)} max tokens…",
                lastPayout = 0,
                winFlashEffect = null,
                profileError = null,
            )
        }

        spinJob?.cancel()
        spinJob = viewModelScope.launch {
            val symbols = SlotSymbol.entries
            val totalSteps = 18
            val stepDelayMs = 65L

            for (step in 1..totalSteps) {
                val lockReel0 = step >= 8
                val lockReel1 = step >= 13
                val lockReel2 = step >= totalSteps

                val currentReels = listOf(
                    if (lockReel0) finalReels[0] else symbols[(step + random.nextInt(symbols.size)) % symbols.size],
                    if (lockReel1) finalReels[1] else symbols[(step + 1 + random.nextInt(symbols.size)) % symbols.size],
                    if (lockReel2) finalReels[2] else symbols[(step + 2 + random.nextInt(symbols.size)) % symbols.size],
                )

                val previousLocks = _uiState.value.lockedReels
                val newLocks = listOf(lockReel0, lockReel1, lockReel2)

                _uiState.update {
                    it.copy(
                        reels = currentReels,
                        lockedReels = newLocks,
                    )
                }

                when {
                    !previousLocks[0] && lockReel0 -> {
                        soundPlayer.playReelStop(0)
                        hapticPlayer.playReelLock(0)
                    }
                    !previousLocks[1] && lockReel1 -> {
                        soundPlayer.playReelStop(1)
                        hapticPlayer.playReelLock(1)
                    }
                    !previousLocks[2] && lockReel2 -> {
                        soundPlayer.playReelStop(2)
                        hapticPlayer.playReelLock(2)
                    }
                    step % 2 == 0 -> {
                        soundPlayer.playSpinTick()
                        hapticPlayer.playSpinTick()
                    }
                }

                if (!lockReel2) {
                    delay(stepDelayMs)
                }
            }

            finishSpin(finalReels, balanceAfterBet, betAmount)
        }
    }

    private suspend fun finishSpin(
        finalReels: List<SlotSymbol>,
        balanceAfterBet: Int,
        betAmount: Int,
    ) {
        val evaluation = evaluateSpin(finalReels, betAmount)
        val isTripleSeven = evaluation.isTripleSeven
        val baseUpdatedBalance = balanceAfterBet + evaluation.payout

        val prevProfile = _uiState.value.profile
        val nextSpins = prevProfile.totalSpins + 1
        val nextWins = prevProfile.totalWins + if (evaluation.payout > 0) 1 else 0
        val nextJackpots = prevProfile.jackpotsHit + if (evaluation.outcome == SpinOutcome.THREE_MATCH) 1 else 0
        val nextTripleSevens = prevProfile.tripleSevensHit + if (isTripleSeven) 1 else 0
        val nextBiggestWin = maxOf(prevProfile.biggestWin, evaluation.payout)
        val nextTotalWon = prevProfile.totalTokensWon + evaluation.payout

        val provisionalProfile = prevProfile.copy(
            tokens = baseUpdatedBalance,
            totalSpins = nextSpins,
            totalWins = nextWins,
            jackpotsHit = nextJackpots,
            tripleSevensHit = nextTripleSevens,
            biggestWin = nextBiggestWin,
            totalTokensWon = nextTotalWon,
        )

        val newlyUnlocked = evaluateNewlyUnlockedAchievements(
            profile = provisionalProfile,
            outcome = evaluation.outcome,
            isTripleSeven = isTripleSeven,
        )
        val achievementBonus = newlyUnlocked.sumOf { it.bonusTokens }
        val finalBalance = (baseUpdatedBalance + achievementBonus).coerceIn(0, 10_000_000)
        val updatedAchievementIds = (prevProfile.unlockedAchievements + newlyUnlocked.map { it.id })
            .distinct()
            .take(20)

        val finalProfile = provisionalProfile.copy(
            tokens = finalBalance,
            unlockedAchievements = updatedAchievementIds,
        )

        val outOfTokens = finalBalance < SlotConstants.MIN_BET
        val finalOutcome = if (outOfTokens && evaluation.payout == 0) {
            SpinOutcome.OUT_OF_COINS
        } else {
            evaluation.outcome
        }

        val finalMessage = if (outOfTokens && evaluation.payout == 0) {
            "Out of arcade tokens! Tap Refill for 1,000 free tokens."
        } else {
            evaluation.message
        }

        val adjustedBet = if (finalBalance in SlotConstants.MIN_BET until betAmount) {
            SlotConstants.BET_OPTIONS.lastOrNull { it <= finalBalance } ?: SlotConstants.DEFAULT_BET
        } else {
            betAmount
        }

        val flashEffect = when (evaluation.outcome) {
            SpinOutcome.THREE_MATCH -> WinFlashEffect(
                id = ++nextWinFlashId,
                payout = evaluation.payout,
                isJackpot = true,
                isTripleSeven = isTripleSeven,
                headline = if (isTripleSeven) "MEGA 777!" else "JACKPOT!",
            )
            SpinOutcome.TWO_MATCH -> WinFlashEffect(
                id = ++nextWinFlashId,
                payout = evaluation.payout,
                isJackpot = false,
                isTripleSeven = false,
                headline = "NICE WIN!",
            )
            else -> null
        }

        _uiState.update {
            it.copy(
                profile = finalProfile,
                balance = finalBalance,
                selectedBet = adjustedBet,
                reels = finalReels,
                lockedReels = listOf(true, true, true),
                winningIndices = evaluation.winningIndices,
                isSpinning = false,
                outcome = finalOutcome,
                resultMessage = finalMessage,
                lastPayout = evaluation.payout,
                winFlashEffect = flashEffect,
            )
        }

        when {
            evaluation.outcome == SpinOutcome.THREE_MATCH -> {
                soundPlayer.playJackpot()
                hapticPlayer.playJackpot()
            }
            evaluation.outcome == SpinOutcome.TWO_MATCH -> {
                soundPlayer.playSmallWin()
                hapticPlayer.playSmallWin()
            }
            outOfTokens -> {
                soundPlayer.playOutOfCoins()
                hapticPlayer.playOutOfTokens()
            }
        }

        if (newlyUnlocked.isNotEmpty()) {
            showAchievementBanner(newlyUnlocked.first())
        }

        repository.recordSpinResult(
            tokens = finalBalance,
            totalSpins = nextSpins,
            totalWins = nextWins,
            jackpotsHit = nextJackpots,
            tripleSevensHit = nextTripleSevens,
            biggestWin = nextBiggestWin,
            totalTokensWon = nextTotalWon,
            unlockedAchievements = updatedAchievementIds,
        )
    }

    fun claimDailyReward() {
        val current = _uiState.value
        val today = currentUtcDateString(clockMillis())
        if (current.isSpinning || current.profile.lastClaimDate == today) return

        val nextDay = current.nextDailyRewardDay
        val rewardAmount = SlotConstants.DAILY_REWARD_AMOUNTS[nextDay - 1]
        val provisionalBalance = (current.balance + rewardAmount).coerceIn(0, 10_000_000)

        val provisionalProfile = current.profile.copy(
            tokens = provisionalBalance,
            dailyStreak = nextDay,
            lastClaimDate = today,
        )
        val newlyUnlocked = evaluateNewlyUnlockedAchievements(
            profile = provisionalProfile,
            outcome = SpinOutcome.IDLE,
            isTripleSeven = false,
        )
        val achievementBonus = newlyUnlocked.sumOf { it.bonusTokens }
        val finalBalance = (provisionalBalance + achievementBonus).coerceIn(0, 10_000_000)
        val updatedAchievements = (current.profile.unlockedAchievements + newlyUnlocked.map { it.id })
            .distinct()
            .take(20)

        val updatedProfile = provisionalProfile.copy(
            tokens = finalBalance,
            unlockedAchievements = updatedAchievements,
        )

        _uiState.update {
            it.copy(
                profile = updatedProfile,
                balance = finalBalance,
                todayUtcDate = today,
                resultMessage = "Day $nextDay reward claimed! +$rewardAmount free tokens added.",
                profileError = null,
            )
        }

        soundPlayer.playRewardClaimed()
        hapticPlayer.playRewardClaimed()

        if (newlyUnlocked.isNotEmpty()) {
            showAchievementBanner(newlyUnlocked.first())
        }

        viewModelScope.launch {
            repository.claimDailyReward(
                tokens = finalBalance,
                dailyStreak = nextDay,
                lastClaimDate = today,
                unlockedAchievements = updatedAchievements,
            )
        }
    }

    fun resetCoins() {
        val current = _uiState.value
        if (current.isSpinning) return

        val updatedProfile = current.profile.copy(tokens = SlotConstants.STARTING_BALANCE)
        _uiState.update {
            it.copy(
                profile = updatedProfile,
                balance = SlotConstants.STARTING_BALANCE,
                winningIndices = emptySet(),
                outcome = SpinOutcome.IDLE,
                resultMessage = "Fresh stack! 1,000 free arcade tokens ready.",
                lastPayout = 0,
                winFlashEffect = null,
                profileError = null,
            )
        }
        soundPlayer.playCoinRefill()
        hapticPlayer.playTap()

        viewModelScope.launch {
            repository.refillTokens(tokens = SlotConstants.STARTING_BALANCE)
        }
    }

    fun updateProfileIdentity(displayName: String, avatar: ArcadeAvatar) {
        val cleanName = displayName.trim().ifBlank { "Neon Player" }.take(24)
        soundPlayer.playUiTap()
        hapticPlayer.playTap()

        _uiState.update {
            it.copy(
                profile = it.profile.copy(
                    displayName = cleanName,
                    avatarId = avatar.name,
                )
            )
        }

        viewModelScope.launch {
            repository.updateProfileIdentity(
                displayName = cleanName,
                avatarId = avatar.name,
            )
        }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        val soundEnabled = !nextMuted
        soundPlayer.isMuted = nextMuted
        if (soundEnabled) soundPlayer.playUiTap()
        hapticPlayer.playTap()

        val currentHaptics = _uiState.value.hapticsEnabled
        _uiState.update {
            it.copy(
                isMuted = nextMuted,
                profile = it.profile.copy(soundEnabled = soundEnabled),
            )
        }

        viewModelScope.launch {
            repository.updatePreferences(
                soundEnabled = soundEnabled,
                hapticsEnabled = currentHaptics,
            )
        }
    }

    fun toggleHaptics() {
        val nextHaptics = !_uiState.value.hapticsEnabled
        hapticPlayer.isEnabled = nextHaptics
        if (nextHaptics) hapticPlayer.playTap()
        soundPlayer.playUiTap()

        val soundEnabled = !_uiState.value.isMuted
        _uiState.update {
            it.copy(
                hapticsEnabled = nextHaptics,
                profile = it.profile.copy(hapticsEnabled = nextHaptics),
            )
        }

        viewModelScope.launch {
            repository.updatePreferences(
                soundEnabled = soundEnabled,
                hapticsEnabled = nextHaptics,
            )
        }
    }

    fun dismissAchievementBanner() {
        achievementBannerJob?.cancel()
        _uiState.update { it.copy(newlyUnlockedAchievement = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(profileError = null) }
    }

    private fun showAchievementBanner(achievement: AchievementDefinition) {
        soundPlayer.playAchievementUnlocked()
        _uiState.update { it.copy(newlyUnlockedAchievement = achievement) }
        achievementBannerJob?.cancel()
        achievementBannerJob = viewModelScope.launch {
            delay(3400L)
            _uiState.update { it.copy(newlyUnlockedAchievement = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        spinJob?.cancel()
        achievementBannerJob?.cancel()
        soundPlayer.release()
    }
}
