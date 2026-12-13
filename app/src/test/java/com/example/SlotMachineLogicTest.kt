package com.example

import com.example.audio.SlotAudioPlayer
import com.example.audio.SlotHapticPlayer
import com.example.data.PlayerProfileDataSource
import com.example.model.ArcadeTab
import com.example.model.PlayerProfile
import com.example.model.SlotConstants
import com.example.model.SlotSymbol
import com.example.model.SpinOutcome
import com.example.model.currentUtcDateString
import com.example.model.evaluateSpin
import com.example.viewmodel.SlotMachineViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlin.random.Random

private class FakeSoundPlayer : SlotAudioPlayer {
    override var isMuted: Boolean = false
    var uiTaps = 0
    var spinTicks = 0
    var reelStops = 0
    var smallWins = 0
    var jackpots = 0
    var outOfCoins = 0
    var refills = 0
    var rewardsClaimed = 0
    var achievementsUnlocked = 0
    var released = false

    override fun playUiTap() { uiTaps++ }
    override fun playSpinTick() { spinTicks++ }
    override fun playReelStop(reelIndex: Int) { reelStops++ }
    override fun playSmallWin() { smallWins++ }
    override fun playJackpot() { jackpots++ }
    override fun playOutOfCoins() { outOfCoins++ }
    override fun playCoinRefill() { refills++ }
    override fun playRewardClaimed() { rewardsClaimed++ }
    override fun playAchievementUnlocked() { achievementsUnlocked++ }
    override fun release() { released = true }
}

private class FakeHapticPlayer : SlotHapticPlayer {
    override var isEnabled: Boolean = true
    var taps = 0
    var spinTicks = 0
    var reelLocks = 0
    var smallWins = 0
    var jackpots = 0
    var rewardsClaimed = 0
    var outOfTokens = 0

    override fun playTap() { taps++ }
    override fun playSpinTick() { spinTicks++ }
    override fun playReelLock(reelIndex: Int) { reelLocks++ }
    override fun playSmallWin() { smallWins++ }
    override fun playJackpot() { jackpots++ }
    override fun playRewardClaimed() { rewardsClaimed++ }
    override fun playOutOfTokens() { outOfTokens++ }
}

private class FakeProfileRepository(
    initialProfile: PlayerProfile = PlayerProfile(displayName = "Test Player"),
) : PlayerProfileDataSource {

    val profileFlow = MutableStateFlow<PlayerProfile?>(initialProfile)
    var spinWrites = 0
    var dailyClaims = 0
    var refills = 0
    var prefUpdates = 0

    override fun observeProfile(): Flow<PlayerProfile?> = profileFlow

    override suspend fun ensureProfileExists() {
        if (profileFlow.value == null) {
            profileFlow.value = PlayerProfile()
        }
    }

    override suspend fun recordSpinResult(
        tokens: Int,
        totalSpins: Int,
        totalWins: Int,
        jackpotsHit: Int,
        tripleSevensHit: Int,
        biggestWin: Int,
        totalTokensWon: Int,
        unlockedAchievements: List<String>,
    ) {
        spinWrites++
        profileFlow.value = profileFlow.value?.copy(
            tokens = tokens,
            totalSpins = totalSpins,
            totalWins = totalWins,
            jackpotsHit = jackpotsHit,
            tripleSevensHit = tripleSevensHit,
            biggestWin = biggestWin,
            totalTokensWon = totalTokensWon,
            unlockedAchievements = unlockedAchievements,
        )
    }

    override suspend fun claimDailyReward(
        tokens: Int,
        dailyStreak: Int,
        lastClaimDate: String,
        unlockedAchievements: List<String>,
    ) {
        dailyClaims++
        profileFlow.value = profileFlow.value?.copy(
            tokens = tokens,
            dailyStreak = dailyStreak,
            lastClaimDate = lastClaimDate,
            unlockedAchievements = unlockedAchievements,
        )
    }

    override suspend fun refillTokens(tokens: Int) {
        refills++
        profileFlow.value = profileFlow.value?.copy(tokens = tokens)
    }

    override suspend fun updatePreferences(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
    ) {
        prefUpdates++
        profileFlow.value = profileFlow.value?.copy(
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
        )
    }
}

private class ScriptedRandom(private val values: List<Int>) : Random() {
    private var index = 0

    override fun nextBits(bitCount: Int): Int = 0

    override fun nextInt(until: Int): Int {
        val next = if (index < values.size) values[index++] else 0
        return next.coerceIn(0, until - 1)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SlotMachineLogicTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fixedClockMillis = 1_797_164_690_000L // 2026-12-13 UTC

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        repo: FakeProfileRepository = FakeProfileRepository(),
        sound: FakeSoundPlayer = FakeSoundPlayer(),
        haptics: FakeHapticPlayer = FakeHapticPlayer(),
        random: Random = Random(42),
    ): SlotMachineViewModel = SlotMachineViewModel(
        repository = repo,
        soundPlayer = sound,
        hapticPlayer = haptics,
        random = random,
        clockMillis = { fixedClockMillis },
    )

    @Test
    fun `evaluateSpin awards 100 tokens on three matching symbols`() {
        val result = evaluateSpin(listOf(SlotSymbol.SEVEN, SlotSymbol.SEVEN, SlotSymbol.SEVEN))
        assertEquals(SpinOutcome.THREE_MATCH, result.outcome)
        assertEquals(SlotConstants.THREE_MATCH_PAYOUT, result.payout)
        assertEquals(setOf(0, 1, 2), result.winningIndices)
    }

    @Test
    fun `evaluateSpin awards 20 tokens on two matching symbols`() {
        val pair01 = evaluateSpin(listOf(SlotSymbol.CHERRY, SlotSymbol.CHERRY, SlotSymbol.BELL))
        assertEquals(SpinOutcome.TWO_MATCH, pair01.outcome)
        assertEquals(20, pair01.payout)
        assertEquals(setOf(0, 1), pair01.winningIndices)

        val pair12 = evaluateSpin(listOf(SlotSymbol.LEMON, SlotSymbol.BELL, SlotSymbol.BELL))
        assertEquals(SpinOutcome.TWO_MATCH, pair12.outcome)
        assertEquals(20, pair12.payout)
        assertEquals(setOf(1, 2), pair12.winningIndices)

        val pair02 = evaluateSpin(listOf(SlotSymbol.LEMON, SlotSymbol.CHERRY, SlotSymbol.LEMON))
        assertEquals(SpinOutcome.TWO_MATCH, pair02.outcome)
        assertEquals(20, pair02.payout)
        assertEquals(setOf(0, 2), pair02.winningIndices)
    }

    @Test
    fun `evaluateSpin awards 0 tokens when all symbols differ`() {
        val result = evaluateSpin(listOf(SlotSymbol.CHERRY, SlotSymbol.LEMON, SlotSymbol.BELL))
        assertEquals(SpinOutcome.NO_MATCH, result.outcome)
        assertEquals(0, result.payout)
        assertTrue(result.winningIndices.isEmpty())
    }

    @Test
    fun `viewModel starts on Home tab with 1000 tokens and toggles sound and haptics`() = runTest {
        val repo = FakeProfileRepository()
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val vm = createViewModel(repo, sound, haptics)
        advanceUntilIdle()

        assertEquals(ArcadeTab.HOME, vm.uiState.value.selectedTab)
        assertEquals(1000, vm.uiState.value.balance)
        assertFalse(vm.uiState.value.isMuted)
        assertTrue(vm.uiState.value.hapticsEnabled)

        vm.toggleMute()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.isMuted)
        assertTrue(sound.isMuted)

        vm.toggleHaptics()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.hapticsEnabled)
        assertFalse(haptics.isEnabled)
        assertEquals(2, repo.prefUpdates)
    }

    @Test
    fun `viewModel unlocks achievements updates stats and emits tiered winFlashEffect`() = runTest {
        val repo = FakeProfileRepository()
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val spinPadding = List(36) { 0 }
        // Spin 1: Triple 777 (3,3,3) -> +100 payout + first_spin(+50) + first_jackpot(+150) + triple_seven(+300) = +600
        // Spin 2: Double Cherry (0,0,2) -> +20 payout + first_two_match(+75)
        // Spin 3: No match (0,1,2) -> 0 payout
        val scripted = ScriptedRandom(
            listOf(3, 3, 3) + spinPadding +
                listOf(0, 0, 2) + spinPadding +
                listOf(0, 1, 2) + spinPadding
        )
        val vm = createViewModel(repo, sound, haptics, scripted)
        advanceUntilIdle()

        // Spin 1 -> Triple 777 Jackpot
        vm.spin()
        assertTrue(vm.uiState.value.isSpinning)
        assertEquals(990, vm.uiState.value.balance)
        advanceUntilIdle()

        val afterSpin1 = vm.uiState.value
        assertFalse(afterSpin1.isSpinning)
        assertEquals(1590, afterSpin1.balance) // 990 + 100 + 50 + 150 + 300
        assertEquals(1, afterSpin1.profile.totalSpins)
        assertEquals(1, afterSpin1.profile.jackpotsHit)
        assertEquals(1, afterSpin1.profile.tripleSevensHit)
        assertTrue("triple_seven" in afterSpin1.profile.unlockedAchievements)
        assertNotNull(afterSpin1.winFlashEffect)
        assertTrue(afterSpin1.winFlashEffect!!.isJackpot)
        assertEquals(1, sound.jackpots)
        assertEquals(1, haptics.jackpots)

        // Spin 2 -> Two Match
        vm.spin()
        assertNull(vm.uiState.value.winFlashEffect)
        advanceUntilIdle()
        val afterSpin2 = vm.uiState.value
        assertEquals(1675, afterSpin2.balance) // 1580 + 20 + 75
        assertNotNull(afterSpin2.winFlashEffect)
        assertFalse(afterSpin2.winFlashEffect!!.isJackpot)
        assertEquals(1, sound.smallWins)
        assertEquals(1, haptics.smallWins)

        // Spin 3 -> No Match
        vm.spin()
        advanceUntilIdle()
        assertNull(vm.uiState.value.winFlashEffect)
        assertEquals(3, repo.spinWrites)
    }

    @Test
    fun `claimDailyReward adds streak tokens once per UTC day and unlocks streak_3 on day 3`() = runTest {
        val repo = FakeProfileRepository(
            PlayerProfile(
                displayName = "Test Player",
                tokens = 1000,
                dailyStreak = 2,
                lastClaimDate = "2026-12-12",
            )
        )
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val vm = createViewModel(repo, sound, haptics)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.canClaimDailyReward)
        assertEquals(3, vm.uiState.value.nextDailyRewardDay)
        assertEquals(250, vm.uiState.value.nextDailyRewardTokens)

        vm.claimDailyReward()
        advanceUntilIdle()

        // 1000 + 250 (Day 3) + 200 (streak_3 achievement bonus) = 1450
        assertEquals(1450, vm.uiState.value.balance)
        assertEquals(3, vm.uiState.value.profile.dailyStreak)
        assertEquals(currentUtcDateString(fixedClockMillis), vm.uiState.value.profile.lastClaimDate)
        assertFalse(vm.uiState.value.canClaimDailyReward)
        assertTrue("streak_3" in vm.uiState.value.profile.unlockedAchievements)
        assertEquals(1, sound.rewardsClaimed)
        assertEquals(1, haptics.rewardsClaimed)
        assertEquals(1, repo.dailyClaims)

        // Second claim same day is ignored
        vm.claimDailyReward()
        advanceUntilIdle()
        assertEquals(1, repo.dailyClaims)
    }

    @Test
    fun `resetCoins restores 1000 tokens and syncs with repository`() = runTest {
        val repo = FakeProfileRepository(
            PlayerProfile(displayName = "Test Player", tokens = 0)
        )
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val vm = createViewModel(repo, sound, haptics)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isOutOfCoins)
        vm.resetCoins()
        advanceUntilIdle()

        assertEquals(1000, vm.uiState.value.balance)
        assertEquals(1, sound.refills)
        assertEquals(1, repo.refills)
    }
}
