package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.ArcadeAvatar
import com.example.model.ArcadeTheme
import com.example.model.PlayerProfile
import com.example.model.SlotConstants
import com.example.model.SlotSymbol
import com.example.model.SpinHistoryEntry
import com.example.model.SpinOutcome
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = SINGLE_PROFILE_ID,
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
    val unlockedAchievementsCsv: String = "",
    val unlockedThemesCsv: String = ArcadeTheme.MIDNIGHT_NEON.name,
    val activeThemeId: String = ArcadeTheme.MIDNIGHT_NEON.name,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    fun toDomain(): PlayerProfile {
        val parsedThemes = unlockedThemesCsv
            .split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableList()
        if (ArcadeTheme.MIDNIGHT_NEON.name !in parsedThemes) {
            parsedThemes.add(0, ArcadeTheme.MIDNIGHT_NEON.name)
        }
        return PlayerProfile(
            displayName = displayName,
            avatarId = ArcadeAvatar.fromId(avatarId).name,
            tokens = tokens,
            totalSpins = totalSpins,
            totalWins = totalWins,
            jackpotsHit = jackpotsHit,
            tripleSevensHit = tripleSevensHit,
            biggestWin = biggestWin,
            totalTokensWon = totalTokensWon,
            dailyStreak = dailyStreak,
            lastClaimDate = lastClaimDate,
            lastWheelDate = lastWheelDate,
            unlockedAchievements = unlockedAchievementsCsv
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() },
            unlockedThemes = parsedThemes.distinct(),
            activeThemeId = ArcadeTheme.fromId(activeThemeId).name,
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
        )
    }

    companion object {
        const val SINGLE_PROFILE_ID = 1

        fun fromDomain(profile: PlayerProfile): PlayerProfileEntity = PlayerProfileEntity(
            id = SINGLE_PROFILE_ID,
            displayName = profile.displayName.ifBlank { "Neon Player" }.take(24),
            avatarId = ArcadeAvatar.fromId(profile.avatarId).name,
            tokens = profile.tokens.coerceIn(0, 10_000_000),
            totalSpins = profile.totalSpins.coerceAtLeast(0),
            totalWins = profile.totalWins.coerceAtLeast(0),
            jackpotsHit = profile.jackpotsHit.coerceAtLeast(0),
            tripleSevensHit = profile.tripleSevensHit.coerceAtLeast(0),
            biggestWin = profile.biggestWin.coerceAtLeast(0),
            totalTokensWon = profile.totalTokensWon.coerceAtLeast(0),
            dailyStreak = profile.dailyStreak.coerceIn(0, 7),
            lastClaimDate = profile.lastClaimDate.take(16),
            lastWheelDate = profile.lastWheelDate.take(16),
            unlockedAchievementsCsv = profile.unlockedAchievements.distinct().take(20).joinToString(","),
            unlockedThemesCsv = (listOf(ArcadeTheme.MIDNIGHT_NEON.name) + profile.unlockedThemes)
                .distinct()
                .take(10)
                .joinToString(","),
            activeThemeId = ArcadeTheme.fromId(profile.activeThemeId).name,
            soundEnabled = profile.soundEnabled,
            hapticsEnabled = profile.hapticsEnabled,
        )
    }
}

@Entity(tableName = "spin_history")
data class SpinHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMillis: Long,
    val reelsCsv: String,
    val betAmount: Int,
    val payout: Int,
    val outcomeName: String,
    val balanceAfter: Int,
) {
    fun toDomain(): SpinHistoryEntry {
        val reels = reelsCsv
            .split(',')
            .map { name -> SlotSymbol.entries.firstOrNull { it.name == name.trim() } ?: SlotSymbol.CHERRY }
            .take(SlotConstants.REEL_COUNT)
            .let { parsed ->
                if (parsed.size == SlotConstants.REEL_COUNT) parsed else List(SlotConstants.REEL_COUNT) { SlotSymbol.CHERRY }
            }
        val outcome = SpinOutcome.entries.firstOrNull { it.name == outcomeName } ?: SpinOutcome.NO_MATCH
        return SpinHistoryEntry(
            id = id,
            timestampMillis = timestampMillis,
            reels = reels,
            betAmount = betAmount,
            payout = payout,
            outcome = outcome,
            balanceAfter = balanceAfter,
        )
    }

    companion object {
        fun fromDomain(entry: SpinHistoryEntry): SpinHistoryEntity = SpinHistoryEntity(
            timestampMillis = entry.timestampMillis,
            reelsCsv = entry.reels.joinToString(",") { it.name },
            betAmount = entry.betAmount.coerceAtLeast(0),
            payout = entry.payout.coerceAtLeast(0),
            outcomeName = entry.outcome.name,
            balanceAfter = entry.balanceAfter.coerceAtLeast(0),
        )
    }
}

@Dao
interface PlayerProfileDao {
    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)
}

@Dao
interface SpinHistoryDao {
    @Query("SELECT * FROM spin_history ORDER BY timestampMillis DESC, id DESC LIMIT :limit")
    fun observeRecentSpins(limit: Int = 25): Flow<List<SpinHistoryEntity>>

    @Insert
    suspend fun insertSpin(entry: SpinHistoryEntity)

    @Query(
        "DELETE FROM spin_history WHERE id NOT IN (" +
            "SELECT id FROM spin_history ORDER BY timestampMillis DESC, id DESC LIMIT :keepCount" +
            ")"
    )
    suspend fun trimHistory(keepCount: Int = SlotConstants.MAX_SPIN_HISTORY)
}

@Database(
    entities = [PlayerProfileEntity::class, SpinHistoryEntity::class],
    version = 3,
    exportSchema = false,
)
abstract class ArcadeDatabase : RoomDatabase() {
    abstract fun playerProfileDao(): PlayerProfileDao
    abstract fun spinHistoryDao(): SpinHistoryDao

    companion object {
        @Volatile
        private var instance: ArcadeDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE player_profile ADD COLUMN avatarId TEXT NOT NULL DEFAULT 'SEVEN'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE player_profile ADD COLUMN lastWheelDate TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE player_profile ADD COLUMN unlockedThemesCsv TEXT NOT NULL DEFAULT 'MIDNIGHT_NEON'"
                )
                db.execSQL(
                    "ALTER TABLE player_profile ADD COLUMN activeThemeId TEXT NOT NULL DEFAULT 'MIDNIGHT_NEON'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS spin_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        timestampMillis INTEGER NOT NULL,
                        reelsCsv TEXT NOT NULL,
                        betAmount INTEGER NOT NULL,
                        payout INTEGER NOT NULL,
                        outcomeName TEXT NOT NULL,
                        balanceAfter INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): ArcadeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArcadeDatabase::class.java,
                    "lucky_777_arcade.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { instance = it }
            }
    }
}
