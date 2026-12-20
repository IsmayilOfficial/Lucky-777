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
import com.example.model.PlayerProfile
import com.example.model.SlotConstants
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
    val unlockedAchievementsCsv: String = "",
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    fun toDomain(): PlayerProfile = PlayerProfile(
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
        unlockedAchievements = unlockedAchievementsCsv
            .split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() },
        soundEnabled = soundEnabled,
        hapticsEnabled = hapticsEnabled,
    )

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
            unlockedAchievementsCsv = profile.unlockedAchievements.distinct().take(20).joinToString(","),
            soundEnabled = profile.soundEnabled,
            hapticsEnabled = profile.hapticsEnabled,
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

@Database(entities = [PlayerProfileEntity::class], version = 2, exportSchema = false)
abstract class ArcadeDatabase : RoomDatabase() {
    abstract fun playerProfileDao(): PlayerProfileDao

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

        fun getInstance(context: Context): ArcadeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArcadeDatabase::class.java,
                    "lucky_777_arcade.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
