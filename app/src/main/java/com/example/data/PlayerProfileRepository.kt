package com.example.data

import android.content.Context
import com.example.model.ArcadeAvatar
import com.example.model.PlayerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface PlayerProfileDataSource {
    fun observeProfile(): Flow<PlayerProfile?>
    suspend fun ensureProfileExists()
    suspend fun recordSpinResult(
        tokens: Int,
        totalSpins: Int,
        totalWins: Int,
        jackpotsHit: Int,
        tripleSevensHit: Int,
        biggestWin: Int,
        totalTokensWon: Int,
        unlockedAchievements: List<String>,
    )

    suspend fun claimDailyReward(
        tokens: Int,
        dailyStreak: Int,
        lastClaimDate: String,
        unlockedAchievements: List<String>,
    )

    suspend fun refillTokens(tokens: Int)

    suspend fun updatePreferences(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
    )

    suspend fun updateProfileIdentity(
        displayName: String,
        avatarId: String,
    )
}

class LocalPlayerProfileRepository(
    private val dao: PlayerProfileDao,
) : PlayerProfileDataSource {

    constructor(context: Context) : this(
        ArcadeDatabase.getInstance(context).playerProfileDao()
    )

    override fun observeProfile(): Flow<PlayerProfile?> =
        dao.observeProfile().map { entity -> entity?.toDomain() }

    override suspend fun ensureProfileExists() {
        if (dao.getProfileOnce() == null) {
            dao.upsertProfile(PlayerProfileEntity.fromDomain(PlayerProfile()))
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
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            current.copy(
                tokens = tokens.coerceIn(0, 10_000_000),
                totalSpins = totalSpins.coerceAtLeast(0),
                totalWins = totalWins.coerceAtLeast(0),
                jackpotsHit = jackpotsHit.coerceAtLeast(0),
                tripleSevensHit = tripleSevensHit.coerceAtLeast(0),
                biggestWin = biggestWin.coerceAtLeast(0),
                totalTokensWon = totalTokensWon.coerceAtLeast(0),
                unlockedAchievementsCsv = unlockedAchievements.distinct().take(20).joinToString(","),
            )
        )
    }

    override suspend fun claimDailyReward(
        tokens: Int,
        dailyStreak: Int,
        lastClaimDate: String,
        unlockedAchievements: List<String>,
    ) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            current.copy(
                tokens = tokens.coerceIn(0, 10_000_000),
                dailyStreak = dailyStreak.coerceIn(1, 7),
                lastClaimDate = lastClaimDate.take(16),
                unlockedAchievementsCsv = unlockedAchievements.distinct().take(20).joinToString(","),
            )
        )
    }

    override suspend fun refillTokens(tokens: Int) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(current.copy(tokens = tokens.coerceIn(0, 10_000_000)))
    }

    override suspend fun updatePreferences(
        soundEnabled: Boolean,
        hapticsEnabled: Boolean,
    ) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        dao.upsertProfile(
            current.copy(
                soundEnabled = soundEnabled,
                hapticsEnabled = hapticsEnabled,
            )
        )
    }

    override suspend fun updateProfileIdentity(
        displayName: String,
        avatarId: String,
    ) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        val sanitizedName = displayName.trim().ifBlank { "Neon Player" }.take(24)
        val sanitizedAvatar = ArcadeAvatar.fromId(avatarId).name
        dao.upsertProfile(
            current.copy(
                displayName = sanitizedName,
                avatarId = sanitizedAvatar,
            )
        )
    }
}
