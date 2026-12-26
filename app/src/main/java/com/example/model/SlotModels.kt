package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stars
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.VegasGold
import com.example.ui.theme.VegasGoldBright
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object SlotConstants {
    const val STARTING_BALANCE = 1000
    val BET_OPTIONS = listOf(10, 25, 50)
    val AUTO_SPIN_OPTIONS = listOf(5, 10, 25)
    const val DEFAULT_BET = 10
    val MIN_BET: Int get() = BET_OPTIONS.first()
    const val REEL_COUNT = 3
    const val MAX_SPIN_HISTORY = 50
    val DAILY_REWARD_AMOUNTS = listOf(150, 200, 250, 300, 400, 500, 1000)
    val WHEEL_SEGMENTS = listOf(100, 250, 500, 150, 1000, 200, 350, 777)

    fun threeMatchMultiplier(symbol: SlotSymbol): Int = when (symbol) {
        SlotSymbol.SEVEN -> 50
        SlotSymbol.BELL -> 15
        SlotSymbol.LEMON -> 12
        SlotSymbol.CHERRY -> 10
    }

    fun twoMatchMultiplier(symbol: SlotSymbol): Int = when (symbol) {
        SlotSymbol.SEVEN -> 4
        else -> 2
    }
}

enum class ArcadeTheme(
    val displayName: String,
    val description: String,
    val costTokens: Int,
) {
    MIDNIGHT_NEON(
        displayName = "Midnight Neon",
        description = "Classic purple, electric cyan & hot magenta",
        costTokens = 0,
    ),
    CYBER_EMERALD(
        displayName = "Cyber Emerald",
        description = "Obsidian grid with laser emerald & aqua",
        costTokens = 1500,
    ),
    SOLAR_GOLD(
        displayName = "Solar Gold",
        description = "Molten amber & high-voltage Vegas gold",
        costTokens = 3000,
    ),
    VAPOR_SUNSET(
        displayName = "Vapor Sunset",
        description = "Deep indigo with sunset coral & neon aqua",
        costTokens = 5000,
    );

    companion object {
        fun fromId(id: String?): ArcadeTheme =
            entries.firstOrNull { it.name == id } ?: MIDNIGHT_NEON
    }
}

enum class ArcadeTab(val label: String) {
    HOME("Home"),
    PLAY("Play"),
    REWARDS("Rewards"),
    STATS("Stats"),
}

enum class ArcadeAvatar(
    val label: String,
    val icon: ImageVector,
    val accentColor: Color,
) {
    SEVEN("Lucky Star", Icons.Filled.Stars, VegasGoldBright),
    BOLT("Neon Volt", Icons.Filled.Bolt, NeonCyan),
    CROWN("Jackpot Ace", Icons.Filled.EmojiEvents, EmeraldWin),
    DIAMOND("Cyber Gem", Icons.Filled.Diamond, NeonMagenta),
    ROCKET("Astro Spin", Icons.Filled.RocketLaunch, VegasGold),
    GAMEPAD("Arcade Pro", Icons.Filled.SportsEsports, NeonCyan);

    companion object {
        fun fromId(id: String?): ArcadeAvatar =
            entries.firstOrNull { it.name == id } ?: SEVEN
    }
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
    val isTripleSeven: Boolean,
    val message: String,
)

data class SpinHistoryEntry(
    val id: Long = 0L,
    val timestampMillis: Long,
    val reels: List<SlotSymbol>,
    val betAmount: Int,
    val payout: Int,
    val outcome: SpinOutcome,
    val balanceAfter: Int,
) {
    val netDelta: Int get() = payout - betAmount
}

data class WheelSpinEvent(
    val id: Long,
    val segmentIndex: Int,
    val rewardTokens: Int,
)

data class WinFlashEffect(
    val id: Long,
    val payout: Int,
    val isJackpot: Boolean,
    val isTripleSeven: Boolean,
    val headline: String,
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
    val avatarId: String = ArcadeAvatar.SEVEN.name,
    val tokens: Int = SlotConstants.STARTING_BALANCE,
    val totalSpins: Int = 0,
    val totalWins: Int = 0,
    val jackpotsHit: Int = 0,
    val tripleSevensHit: Int = 0,
    val biggestWin: Int = 0,
    val totalTokensWon: Int = 0,
    val dailyStreak: Int = 0,
    val lastClaimDate: String = "",
    val lastWheelDate: String = "",
    val unlockedAchievements: List<String> = emptyList(),
    val unlockedThemes: List<String> = listOf(ArcadeTheme.MIDNIGHT_NEON.name),
    val activeThemeId: String = ArcadeTheme.MIDNIGHT_NEON.name,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    val avatar: ArcadeAvatar
        get() = ArcadeAvatar.fromId(avatarId)

    val activeTheme: ArcadeTheme
        get() = ArcadeTheme.fromId(activeThemeId)

    fun isThemeUnlocked(theme: ArcadeTheme): Boolean =
        theme == ArcadeTheme.MIDNIGHT_NEON || theme.name in unlockedThemes

    val winRatePercent: Int
        get() = if (totalSpins == 0) 0 else ((totalWins * 100f) / totalSpins).toInt()
}

data class SlotUiState(
    val selectedTab: ArcadeTab = ArcadeTab.HOME,
    val profile: PlayerProfile = PlayerProfile(),
    val isProfileLoading: Boolean = false,
    val profileError: String? = null,
    val balance: Int = SlotConstants.STARTING_BALANCE,
    val selectedBet: Int = SlotConstants.DEFAULT_BET,
    val reels: List<SlotSymbol> = listOf(SlotSymbol.SEVEN, SlotSymbol.SEVEN, SlotSymbol.SEVEN),
    val lockedReels: List<Boolean> = listOf(true, true, true),
    val winningIndices: Set<Int> = emptySet(),
    val isSpinning: Boolean = false,
    val autoSpinRemaining: Int = 0,
    val isWheelSpinning: Boolean = false,
    val wheelSpinEvent: WheelSpinEvent? = null,
    val lastWheelReward: Int? = null,
    val outcome: SpinOutcome = SpinOutcome.IDLE,
    val resultMessage: String = "Tap SPIN to play with free arcade tokens!",
    val lastPayout: Int = 0,
    val isMuted: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val winFlashEffect: WinFlashEffect? = null,
    val newlyUnlockedAchievement: AchievementDefinition? = null,
    val spinHistory: List<SpinHistoryEntry> = emptyList(),
    val todayUtcDate: String = currentUtcDateString(),
) {
    val isAutoSpinning: Boolean
        get() = autoSpinRemaining > 0

    val canSpin: Boolean
        get() = !isSpinning && !isAutoSpinning && !isWheelSpinning && balance >= selectedBet

    val isOutOfCoins: Boolean
        get() = !isSpinning && !isAutoSpinning && balance < SlotConstants.MIN_BET

    val needsLowerBet: Boolean
        get() = !isSpinning && balance >= SlotConstants.MIN_BET && balance < selectedBet

    val canClaimDailyReward: Boolean
        get() = profile.lastClaimDate != todayUtcDate

    val canSpinDailyWheel: Boolean
        get() = !isSpinning && !isAutoSpinning && !isWheelSpinning && profile.lastWheelDate != todayUtcDate

    val hasAnyDailyBonus: Boolean
        get() = canClaimDailyReward || profile.lastWheelDate != todayUtcDate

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
 * Evaluates a 3-reel spin result according to tiered Neon Arcade symbol multipliers:
 * - 3x Gold 777: 50x bet
 * - 3x Bell: 15x bet
 * - 3x Lemon: 12x bet
 * - 3x Cherry: 10x bet
 * - 2x Gold 777: 4x bet
 * - 2x Other Symbols: 2x bet
 */
fun evaluateSpin(
    reels: List<SlotSymbol>,
    betAmount: Int = SlotConstants.DEFAULT_BET,
): SpinEvaluation {
    require(reels.size == SlotConstants.REEL_COUNT) {
        "Expected ${SlotConstants.REEL_COUNT} reels, got ${reels.size}"
    }
    require(betAmount > 0) { "Bet amount must be positive" }

    val (r0, r1, r2) = reels
    return when {
        r0 == r1 && r1 == r2 -> {
            val payout = betAmount * SlotConstants.threeMatchMultiplier(r0)
            val isTripleSeven = r0 == SlotSymbol.SEVEN
            SpinEvaluation(
                outcome = SpinOutcome.THREE_MATCH,
                payout = payout,
                winningIndices = setOf(0, 1, 2),
                isTripleSeven = isTripleSeven,
                message = if (isTripleSeven) {
                    "MEGA 777 JACKPOT! Triple Gold 777 wins +$payout tokens!"
                } else {
                    "JACKPOT! Triple ${r0.displayName} wins +$payout tokens!"
                },
            )
        }
        r0 == r1 -> twoMatchResult(r0, setOf(0, 1), betAmount)
        r1 == r2 -> twoMatchResult(r1, setOf(1, 2), betAmount)
        r0 == r2 -> twoMatchResult(r0, setOf(0, 2), betAmount)
        else -> SpinEvaluation(
            outcome = SpinOutcome.NO_MATCH,
            payout = 0,
            winningIndices = emptySet(),
            isTripleSeven = false,
            message = "No match this time — spin again!",
        )
    }
}

private fun twoMatchResult(
    symbol: SlotSymbol,
    indices: Set<Int>,
    betAmount: Int,
): SpinEvaluation {
    val payout = betAmount * SlotConstants.twoMatchMultiplier(symbol)
    return SpinEvaluation(
        outcome = SpinOutcome.TWO_MATCH,
        payout = payout,
        winningIndices = indices,
        isTripleSeven = false,
        message = "Nice! Double ${symbol.displayName} wins +$payout tokens!",
    )
}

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
