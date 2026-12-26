package com.example

import com.example.audio.SlotAudioPlayer
import com.example.audio.SlotHapticPlayer
import com.example.data.PlayerProfileDataSource
import com.example.model.ArcadeAvatar
import com.example.model.ArcadeTab
import com.example.model.ArcadeTheme
import com.example.model.PlayerProfile
import com.example.model.SlotConstants
import com.example.model.SlotSymbol
import com.example.model.SpinHistoryEntry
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
    val historyFlow = MutableStateFlow<List<SpinHistoryEntry>>(emptyList())
    var spinWrites = 0
    var historyWrites = 0
    var dailyClaims = 0
    var wheelClaims = 0
    var themePurchases = 0
    var themeSelections = 0
    var refills = 0
    var prefUpdates = 0
    var profileUpdates = 0

    override fun observeProfile(): Flow<PlayerProfile?> = profileFlow

    override fun observeSpinHistory(limit: Int): Flow<List<SpinHistoryEntry>> = historyFlow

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

    override suspend fun appendSpinHistory(entry: SpinHistoryEntry) {
        historyWrites++
        historyFlow.value = (listOf(entry) + historyFlow.value).take(SlotConstants.MAX_SPIN_HISTORY)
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

    override suspend fun claimDailyWheel(
        tokens: Int,
        lastWheelDate: String,
        unlockedAchievements: List<String>,
    ) {
        wheelClaims++
        profileFlow.value = profileFlow.value?.copy(
            tokens = tokens,
            lastWheelDate = lastWheelDate,
            unlockedAchievements = unlockedAchievements,
        )
    }

    override suspend fun purchaseTheme(
        tokens: Int,
        unlockedThemes: List<String>,
        activeThemeId: String,
    ) {
        themePurchases++
        profileFlow.value = profileFlow.value?.copy(
            tokens = tokens,
            unlockedThemes = unlockedThemes,
            activeThemeId = activeThemeId,
        )
    }

    override suspend fun selectActiveTheme(activeThemeId: String) {
        themeSelections++
        profileFlow.value = profileFlow.value?.copy(activeThemeId = activeThemeId)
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

    override suspend fun updateProfileIdentity(
        displayName: String,
        avatarId: String,
    ) {
        profileUpdates++
        profileFlow.value = profileFlow.value?.copy(
            displayName = displayName,
            avatarId = avatarId,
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
    fun `evaluateSpin applies tiered symbol multipliers scaled by bet amount`() {
        val sevenJackpot = evaluateSpin(listOf(SlotSymbol.SEVEN, SlotSymbol.SEVEN, SlotSymbol.SEVEN), betAmount = 10)
        assertEquals(SpinOutcome.THREE_MATCH, sevenJackpot.outcome)
        assertEquals(500, sevenJackpot.payout)
        assertTrue(sevenJackpot.isTripleSeven)
        assertEquals(setOf(0, 1, 2), sevenJackpot.winningIndices)

        val bellJackpot = evaluateSpin(listOf(SlotSymbol.BELL, SlotSymbol.BELL, SlotSymbol.BELL), betAmount = 25)
        assertEquals(SpinOutcome.THREE_MATCH, bellJackpot.outcome)
        assertEquals(375, bellJackpot.payout)
        assertFalse(bellJackpot.isTripleSeven)

        val lemonJackpot = evaluateSpin(listOf(SlotSymbol.LEMON, SlotSymbol.LEMON, SlotSymbol.LEMON), betAmount = 10)
        assertEquals(120, lemonJackpot.payout)

        val cherryJackpot = evaluateSpin(listOf(SlotSymbol.CHERRY, SlotSymbol.CHERRY, SlotSymbol.CHERRY), betAmount = 50)
        assertEquals(500, cherryJackpot.payout)
    }

    @Test
    fun `evaluateSpin awards 4x on two Gold 777s and 2x on other pairs`() {
        val sevenPair = evaluateSpin(listOf(SlotSymbol.SEVEN, SlotSymbol.CHERRY, SlotSymbol.SEVEN), betAmount = 25)
        assertEquals(SpinOutcome.TWO_MATCH, sevenPair.outcome)
        assertEquals(100, sevenPair.payout)
        assertFalse(sevenPair.isTripleSeven)
        assertEquals(setOf(0, 2), sevenPair.winningIndices)

        val pair01 = evaluateSpin(listOf(SlotSymbol.CHERRY, SlotSymbol.CHERRY, SlotSymbol.BELL), betAmount = 10)
        assertEquals(SpinOutcome.TWO_MATCH, pair01.outcome)
        assertEquals(20, pair01.payout)
        assertEquals(setOf(0, 1), pair01.winningIndices)

        val pair12 = evaluateSpin(listOf(SlotSymbol.LEMON, SlotSymbol.BELL, SlotSymbol.BELL), betAmount = 10)
        assertEquals(SpinOutcome.TWO_MATCH, pair12.outcome)
        assertEquals(20, pair12.payout)
        assertEquals(setOf(1, 2), pair12.winningIndices)
    }

    @Test
    fun `evaluateSpin awards 0 tokens when all symbols differ`() {
        val result = evaluateSpin(listOf(SlotSymbol.CHERRY, SlotSymbol.LEMON, SlotSymbol.BELL))
        assertEquals(SpinOutcome.NO_MATCH, result.outcome)
        assertEquals(0, result.payout)
        assertFalse(result.isTripleSeven)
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
        assertEquals(10, vm.uiState.value.selectedBet)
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
        // Spin 1 (10 bet): Triple 777 (3,3,3) -> 990 + 500 + first_spin(50) + first_jackpot(150) + triple_seven(300) = 1990
        // Spin 2 (10 bet): Double Cherry (0,0,2) -> 1980 + 20 (= 2000 provisional) + first_two_match(75) + tokens_2000(200) = 2275
        // Spin 3 (10 bet): No match (0,1,2) -> 0 payout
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
        assertEquals(1990, afterSpin1.balance)
        assertEquals(1, afterSpin1.profile.totalSpins)
        assertEquals(1, afterSpin1.profile.jackpotsHit)
        assertEquals(1, afterSpin1.profile.tripleSevensHit)
        assertEquals(500, afterSpin1.profile.biggestWin)
        assertTrue("triple_seven" in afterSpin1.profile.unlockedAchievements)
        val flash1 = afterSpin1.winFlashEffect
        assertNotNull(flash1)
        assertTrue(flash1!!.isJackpot)
        assertTrue(flash1.isTripleSeven)
        assertEquals(500, flash1.payout)
        assertEquals(1, sound.jackpots)
        assertEquals(1, haptics.jackpots)

        // Spin 2 -> Two Match
        vm.spin()
        assertNull(vm.uiState.value.winFlashEffect)
        advanceUntilIdle()
        val afterSpin2 = vm.uiState.value
        assertEquals(2275, afterSpin2.balance)
        val flash2 = afterSpin2.winFlashEffect
        assertNotNull(flash2)
        assertFalse(flash2!!.isJackpot)
        assertFalse(flash2.isTripleSeven)
        assertEquals(20, flash2.payout)
        assertEquals(1, sound.smallWins)
        assertEquals(1, haptics.smallWins)

        // Spin 3 -> No Match
        vm.spin()
        advanceUntilIdle()
        assertNull(vm.uiState.value.winFlashEffect)
        assertEquals(3, repo.spinWrites)
    }

    @Test
    fun `selectBet scales payouts and auto-steps down when remaining balance falls below stake`() = runTest {
        val repo = FakeProfileRepository(
            PlayerProfile(
                displayName = "High Roller",
                tokens = 60,
                totalSpins = 1,
                unlockedAchievements = listOf("first_spin"),
            )
        )
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val spinPadding = List(36) { 0 }
        // Spin on 50 bet with no match (0,1,2) -> remaining balance = 10 -> selectedBet auto-steps to 10
        val scripted = ScriptedRandom(listOf(0, 1, 2) + spinPadding)
        val vm = createViewModel(repo, sound, haptics, scripted)
        advanceUntilIdle()

        vm.selectBet(50)
        assertEquals(50, vm.uiState.value.selectedBet)
        assertTrue(vm.uiState.value.canSpin)

        vm.spin()
        assertEquals(10, vm.uiState.value.balance)
        advanceUntilIdle()

        assertEquals(10, vm.uiState.value.balance)
        assertEquals(10, vm.uiState.value.selectedBet)
        assertTrue(vm.uiState.value.canSpin)
    }

    @Test
    fun `updateProfileIdentity trims nickname and saves chosen ArcadeAvatar`() = runTest {
        val repo = FakeProfileRepository()
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val vm = createViewModel(repo, sound, haptics)
        advanceUntilIdle()

        vm.updateProfileIdentity("  Cyber Ace  ", ArcadeAvatar.DIAMOND)
        advanceUntilIdle()

        assertEquals("Cyber Ace", vm.uiState.value.profile.displayName)
        assertEquals(ArcadeAvatar.DIAMOND, vm.uiState.value.profile.avatar)
        assertEquals(1, repo.profileUpdates)

        // Blank nickname falls back safely to default name
        vm.updateProfileIdentity("   ", ArcadeAvatar.CROWN)
        advanceUntilIdle()
        assertEquals("Neon Player", vm.uiState.value.profile.displayName)
        assertEquals(ArcadeAvatar.CROWN, vm.uiState.value.profile.avatar)
        assertEquals(2, repo.profileUpdates)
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

    @Test
    fun `startAutoSpin executes requested spins logs history and stops when complete`() = runTest {
        val repo = FakeProfileRepository(
            PlayerProfile(displayName = "Auto Ace", tokens = 1000, totalSpins = 1, unlockedAchievements = listOf("first_spin"))
        )
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val noMatch = listOf(0, 1, 2) + List(36) { 0 }
        val scripted = ScriptedRandom(noMatch + noMatch + noMatch)
        val vm = createViewModel(repo, sound, haptics, scripted)
        advanceUntilIdle()

        vm.startAutoSpin(3)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isAutoSpinning)
        assertEquals(0, vm.uiState.value.autoSpinRemaining)
        assertEquals(970, vm.uiState.value.balance)
        assertEquals(3, repo.historyWrites)
        assertEquals(3, vm.uiState.value.spinHistory.size)
        assertEquals(970, vm.uiState.value.spinHistory.first().balanceAfter)
    }

    @Test
    fun `spinDailyWheel awards prize once per UTC day and emits wheel event`() = runTest {
        val repo = FakeProfileRepository(
            PlayerProfile(displayName = "Wheel Fan", tokens = 1000)
        )
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        // Index 4 in WHEEL_SEGMENTS is 1000 tokens
        val scripted = ScriptedRandom(listOf(4))
        val vm = createViewModel(repo, sound, haptics, scripted)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.canSpinDailyWheel)
        vm.spinDailyWheel()
        assertNotNull(vm.uiState.value.wheelSpinEvent)
        assertEquals(1000, vm.uiState.value.wheelSpinEvent?.rewardTokens)
        advanceUntilIdle()

        // 1000 + 1000 wheel + 200 tokens_2000 achievement bonus = 2200
        assertEquals(2200, vm.uiState.value.balance)
        assertEquals(1000, vm.uiState.value.lastWheelReward)
        assertFalse(vm.uiState.value.canSpinDailyWheel)
        assertEquals(1, repo.wheelClaims)

        // Second spin same UTC day is ignored
        vm.spinDailyWheel()
        advanceUntilIdle()
        assertEquals(1, repo.wheelClaims)
    }

    @Test
    fun `selectOrPurchaseTheme unlocks affordable theme deducts tokens and allows free switching`() = runTest {
        val repo = FakeProfileRepository(
            PlayerProfile(displayName = "Theme Hunter", tokens = 2000)
        )
        val sound = FakeSoundPlayer()
        val haptics = FakeHapticPlayer()
        val vm = createViewModel(repo, sound, haptics)
        advanceUntilIdle()

        // Cannot afford Solar Gold (3000)
        vm.selectOrPurchaseTheme(ArcadeTheme.SOLAR_GOLD)
        advanceUntilIdle()
        assertEquals(ArcadeTheme.MIDNIGHT_NEON, vm.uiState.value.profile.activeTheme)
        assertNotNull(vm.uiState.value.profileError)
        assertEquals(0, repo.themePurchases)

        // Purchase Cyber Emerald (1500)
        vm.selectOrPurchaseTheme(ArcadeTheme.CYBER_EMERALD)
        advanceUntilIdle()
        assertEquals(500, vm.uiState.value.balance)
        assertEquals(ArcadeTheme.CYBER_EMERALD, vm.uiState.value.profile.activeTheme)
        assertTrue(vm.uiState.value.profile.isThemeUnlocked(ArcadeTheme.CYBER_EMERALD))
        assertEquals(1, repo.themePurchases)

        // Switch back to Midnight Neon for free
        vm.selectOrPurchaseTheme(ArcadeTheme.MIDNIGHT_NEON)
        advanceUntilIdle()
        assertEquals(500, vm.uiState.value.balance)
        assertEquals(ArcadeTheme.MIDNIGHT_NEON, vm.uiState.value.profile.activeTheme)
        assertEquals(1, repo.themeSelections)
    }
}
