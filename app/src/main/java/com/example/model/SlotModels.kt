package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.VegasGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SlotConstants {
    const val STARTING_BALANCE = 1000
    const val SPIN_COST = 10
    const val THREE_MATCH_PAYOUT = 100
    const val TWO_MATCH_PAYOUT = 20
    const val REEL_COUNT = 3
    val DAILY_REWARD_AMOUNTS = listOf(150, 200, 250, 300, 400, 500, 1000)
}

enum class ArcadeTab(val label: String) {
    HOME("Home"),
    PLAY("Play"),
    REWARDS("Rewards"),
    STATS("Stats"),
}

enum class SlotSymbol(
    val displayName: String,
    val accentColor: Color,
) {
    CHERRY(displayName = "Cherry", accentColor = NeonMagenta),
    LEMON(displayName = "Lemon", accentColor = VegasGold),
    BELL(displayName = "Bell", accentColor = NeonCyan),
    SEVEN(displayName = "Gold 777", accentColor = EmeraldWin),
}

enum class SpinOutcome {
    IDLE,
    SPINNING,
    THREE_MATCH,
    TWO_MATCH,
    NO_MATCH,
    OUT_OF_COINS,
}

data class SpinEvaluation(
    val outcome: SpinOutcome,
    val payout: Int,
    val winningIndices: Set<Int>,
    val message: String,
)

data class WinFlashEffect(
    val id: Long,
    val isJackpot: Boolean,
)

data class AchievementDefinition(
    val id: String,
    val title: String,
    val description: String,
    val bonusTokens: Int,
    val targetProgress: Int,
)

val ALL_ACHIEVEMENTS = listOf(
    AchievementDefinition(
        id = "first_spin",
        title = "Neon Ignition",
        description = "Complete your very first arcade spin",
        bonusTokens = 50,
        targetProgress = 1,
    ),
    AchievementDefinition(
        id = "first_two_match",
        title = "Double Voltage",
        description = "Land your first 2-matching symbol combo",
        bonusTokens = 75,
        targetProgress = 1,
    ),
    AchievementDefinition(
        id = "first_jackpot",
        title = "Triple Crown",
        description = "Hit a 3-matching symbol jackpot",
        bonusTokens = 150,
        targetProgress = 1,
    ),
    AchievementDefinition(
        id = "triple_seven",
        title = "Golden 777",
        description = "Align three glowing Gold 777 symbols",
        bonusTokens = 300,
        targetProgress = 1,
    ),
    AchievementDefinition(
        id = "spins_25",
        title = "Arcade Regular",
        description = "Complete 25 total arcade spins",
        bonusTokens = 150,
        targetProgress = 25,
    ),
    AchievementDefinition(
        id = "tokens_2000",
        title = "High Voltage",
        description = "Hold 2,000 free arcade tokens at once",
        bonusTokens = 200,
        targetProgress = 2000,
    ),
    AchievementDefinition(
        id = "streak_3",
        title = "Streak Starter",
        description = "Reach a 3-day Daily Reward streak",
        bonusTokens = 200,
        targetProgress = 3,
    ),
)

data class PlayerProfile(
    val displayName: String = "Neon Player",
    val tokens: Int = SlotConstants.STARTING_BALANCE,
    val totalSpins: Int = 0,
    val totalWins: Int = 0,
    val jackpotsHit: Int = 0,
    val tripleSevensHit: Int = 0,
    val biggestWin: Int = 0,
    val totalTokensWon: Int = 0,
    val dailyStreak: Int = 0,
    val lastClaimDate: String = "",
    val unlockedAchievements: List<String> = emptyList(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    val winRatePercent: Int
        get() = if (totalSpins == 0) 0 else ((totalWins * 100f) / totalSpins).toInt()
}

data class SlotUiState(
    val selectedTab: ArcadeTab = ArcadeTab.HOME,
    val profile: PlayerProfile = PlayerProfile(),
    val isProfileLoading: Boolean = false,
    val profileError: String? = null,
    val balance: Int = SlotConstants.STARTING_BALANCE,
    val reels: List<SlotSymbol> = listOf(SlotSymbol.SEVEN, SlotSymbol.SEVEN, SlotSymbol.SEVEN),
    val lockedReels: List<Boolean> = listOf(true, true, true),
    val winningIndices: Set<Int> = emptySet(),
    val isSpinning: Boolean = false,
    val outcome: SpinOutcome = SpinOutcome.IDLE,
    val resultMessage: String = "Tap SPIN to play with free arcade tokens!",
    val lastPayout: Int = 0,
    val isMuted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val winFlashEffect: WinFlashEffect? = null,
    val newlyUnlockedAchievement: AchievementDefinition? = null,
    val todayUtcDate: String = currentUtcDateString(),
) {
    val canSpin: Boolean
        get() = !isSpinning && balance >= SlotConstants.SPIN_COST

    val isOutOfCoins: Boolean
        get() = !isSpinning && balance < SlotConstants.SPIN_COST

    val canClaimDailyReward: Boolean
        get() = profile.lastClaimDate != todayUtcDate

    val nextDailyRewardDay: Int
        get() {
            if (!canClaimDailyReward) return profile.dailyStreak.coerceIn(1, 7)
            val next = if (profile.dailyStreak >= 7) 1 else profile.dailyStreak + 1
            return next.coerceIn(1, 7)
        }

    val nextDailyRewardTokens: Int
        get() = SlotConstants.DAILY_REWARD_AMOUNTS[nextDailyRewardDay - 1]
}

fun currentUtcDateString(timeMillis: Long = System.currentTimeMillis()): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(timeMillis))
}

/**
 * Evaluates a 3-reel spin result according to the Neon Arcade paytable:
 * - 3 matching symbols: +100 tokens
 * - 2 matching symbols: +20 tokens
 * - Otherwise: 0 tokens
 */
fun evaluateSpin(reels: List<SlotSymbol>): SpinEvaluation {
    require(reels.size == SlotConstants.REEL_COUNT) {
        "Expected ${SlotConstants.REEL_COUNT} reels, got ${reels.size}"
    }

    val (r0, r1, r2) = reels
    return when {
        r0 == r1 && r1 == r2 -> SpinEvaluation(
            outcome = SpinOutcome.THREE_MATCH,
            payout = SlotConstants.THREE_MATCH_PAYOUT,
            winningIndices = setOf(0, 1, 2),
            message = "JACKPOT! Triple ${r0.displayName} wins +${SlotConstants.THREE_MATCH_PAYOUT} tokens!",
        )
        r0 == r1 -> twoMatchResult(r0, setOf(0, 1))
        r1 == r2 -> twoMatchResult(r1, setOf(1, 2))
        r0 == r2 -> twoMatchResult(r0, setOf(0, 2))
        else -> SpinEvaluation(
            outcome = SpinOutcome.NO_MATCH,
            payout = 0,
            winningIndices = emptySet(),
            message = "No match this time — spin again!",
        )
    }
}

private fun twoMatchResult(symbol: SlotSymbol, indices: Set<Int>): SpinEvaluation =
    SpinEvaluation(
        outcome = SpinOutcome.TWO_MATCH,
        payout = SlotConstants.TWO_MATCH_PAYOUT,
        winningIndices = indices,
        message = "Nice! Double ${symbol.displayName} wins +${SlotConstants.TWO_MATCH_PAYOUT} tokens!",
    )

fun evaluateNewlyUnlockedAchievements(
    profile: PlayerProfile,
    outcome: SpinOutcome,
    isTripleSeven: Boolean,
): List<AchievementDefinition> {
    val alreadyUnlocked = profile.unlockedAchievements.toSet()
    val candidates = mutableListOf<AchievementDefinition>()

    fun check(id: String, condition: Boolean) {
        if (id !in alreadyUnlocked && condition) {
            ALL_ACHIEVEMENTS.firstOrNull { it.id == id }?.let(candidates::add)
        }
    }

    check("first_spin", profile.totalSpins >= 1)
    check("first_two_match", outcome == SpinOutcome.TWO_MATCH)
    check("first_jackpot", outcome == SpinOutcome.THREE_MATCH)
    check("triple_seven", isTripleSeven)
    check("spins_25", profile.totalSpins >= 25)
    check("tokens_2000", profile.tokens >= 2000)
    check("streak_3", profile.dailyStreak >= 3)

    return candidates
}

fun achievementProgress(definition: AchievementDefinition, profile: PlayerProfile): Int =
    when (definition.id) {
        "first_spin", "spins_25" -> profile.totalSpins
        "first_two_match" -> if (definition.id in profile.unlockedAchievements || profile.totalWins > profile.jackpotsHit) 1 else 0
        "first_jackpot" -> profile.jackpotsHit.coerceAtMost(1)
        "triple_seven" -> profile.tripleSevensHit.coerceAtMost(1)
        "tokens_2000" -> profile.tokens
        "streak_3" -> profile.dailyStreak
        else -> 0
    }.coerceIn(0, definition.targetProgress)
