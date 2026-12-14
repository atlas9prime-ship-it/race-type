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
import androidx.room.withTransaction
import com.example.model.LevelResult
import com.example.model.TypingLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.math.max

@Entity(
    tableName = "level_progress",
    primaryKeys = ["typingLanguage", "levelNumber"]
)
data class LevelProgressEntity(
    val typingLanguage: String,
    val levelNumber: Int,
    val isCompleted: Boolean = false,
    val stars: Int = 0,
    val bestScore: Int = 0,
    val bestWpm: Int = 0,
    val bestAccuracy: Float = 0f,
    val bestTimeMs: Long = Long.MAX_VALUE,
    val attempts: Int = 0,
    val lastPlayedAt: Long = 0L
)

@Entity(tableName = "language_stats")
data class LanguageStatsEntity(
    @PrimaryKey val typingLanguage: String,
    val highestUnlockedLevel: Int = 1,
    val totalXp: Int = 0,
    val bestWpm: Int = 0,
    val highestScore: Int = 0,
    val totalSessions: Int = 0,
    val passedSessions: Int = 0,
    val totalWpmSum: Int = 0,
    val totalAccuracySum: Float = 0f,
    val totalPlayTimeMs: Long = 0L,
    val bestStreak: Int = 0
) {
    val averageWpm: Int
        get() = if (totalSessions > 0) totalWpmSum / totalSessions else 0

    val averageAccuracy: Float
        get() = if (totalSessions > 0) totalAccuracySum / totalSessions else 0f
}

@Entity(tableName = "session_history")
data class SessionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val typingLanguage: String,
    val levelNumber: Int,
    val wpm: Int,
    val accuracy: Float,
    val score: Int,
    val xpEarned: Int,
    val durationMs: Long,
    val passed: Boolean,
    val timestamp: Long
)

@Dao
interface RaceTypeDao {
    @Query("SELECT * FROM level_progress WHERE typingLanguage = :language ORDER BY levelNumber ASC")
    fun observeLevelProgress(language: String): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE typingLanguage = :language AND levelNumber = :levelNumber LIMIT 1")
    suspend fun getLevelProgress(language: String, levelNumber: Int): LevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(progress: LevelProgressEntity)

    @Query("SELECT * FROM language_stats WHERE typingLanguage = :language LIMIT 1")
    fun observeLanguageStats(language: String): Flow<LanguageStatsEntity?>

    @Query("SELECT * FROM language_stats WHERE typingLanguage = :language LIMIT 1")
    suspend fun getLanguageStats(language: String): LanguageStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLanguageStats(stats: LanguageStatsEntity)

    @Query("SELECT * FROM session_history WHERE typingLanguage = :language ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentSessions(language: String): Flow<List<SessionHistoryEntity>>

    @Query("SELECT * FROM session_history ORDER BY timestamp DESC LIMIT 30")
    fun observeAllRecentSessions(): Flow<List<SessionHistoryEntity>>

    @Insert
    suspend fun insertSession(session: SessionHistoryEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearLevelProgress()

    @Query("DELETE FROM language_stats")
    suspend fun clearLanguageStats()

    @Query("DELETE FROM session_history")
    suspend fun clearSessions()
}

@Database(
    entities = [
        LevelProgressEntity::class,
        LanguageStatsEntity::class,
        SessionHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RaceTypeDatabase : RoomDatabase() {
    abstract fun raceTypeDao(): RaceTypeDao

    companion object {
        @Volatile
        private var INSTANCE: RaceTypeDatabase? = null

        fun getInstance(context: Context): RaceTypeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RaceTypeDatabase::class.java,
                    "race_type_offline.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

data class LanguageProgressBundle(
    val stats: LanguageStatsEntity,
    val levels: Map<Int, LevelProgressEntity>,
    val completedCount: Int,
    val recentSessions: List<SessionHistoryEntity>
)

class GameProgressRepository(private val db: RaceTypeDatabase) {
    private val dao = db.raceTypeDao()

    fun observeProgress(language: TypingLanguage): Flow<LanguageProgressBundle> {
        val key = language.name
        return combine(
            dao.observeLanguageStats(key),
            dao.observeLevelProgress(key),
            dao.observeRecentSessions(key)
        ) { stats, levelList, sessions ->
            val resolvedStats = stats ?: LanguageStatsEntity(typingLanguage = key)
            val levelMap = levelList.associateBy { it.levelNumber }
            val completedCount = levelList.count { it.isCompleted }
            LanguageProgressBundle(
                stats = resolvedStats,
                levels = levelMap,
                completedCount = completedCount,
                recentSessions = sessions
            )
        }
    }

    fun observeAllRecentSessions(): Flow<List<SessionHistoryEntity>> =
        dao.observeAllRecentSessions()

    suspend fun getSnapshotStats(language: TypingLanguage): LanguageStatsEntity {
        return dao.getLanguageStats(language.name) ?: LanguageStatsEntity(typingLanguage = language.name)
    }

    suspend fun recordAttempt(result: LevelResult, totalLevelCount: Int) {
        val langKey = result.typingLanguage.name
        val now = System.currentTimeMillis()

        db.withTransaction {
            val currentStats = dao.getLanguageStats(langKey)
                ?: LanguageStatsEntity(typingLanguage = langKey)

            val existingLevel = dao.getLevelProgress(langKey, result.levelNumber)
                ?: LevelProgressEntity(typingLanguage = langKey, levelNumber = result.levelNumber)

            val updatedLevel = existingLevel.copy(
                isCompleted = existingLevel.isCompleted || result.passed,
                stars = max(existingLevel.stars, result.stars),
                bestScore = max(existingLevel.bestScore, result.totalScore),
                bestWpm = max(existingLevel.bestWpm, result.wpm),
                bestAccuracy = max(existingLevel.bestAccuracy, result.accuracy),
                bestTimeMs = if (result.passed && result.completionTimeMs < existingLevel.bestTimeMs) {
                    result.completionTimeMs
                } else {
                    existingLevel.bestTimeMs
                },
                attempts = existingLevel.attempts + 1,
                lastPlayedAt = now
            )
            dao.upsertLevelProgress(updatedLevel)

            val nextHighestUnlocked = if (result.passed) {
                max(
                    currentStats.highestUnlockedLevel,
                    (result.levelNumber + 1).coerceAtMost(totalLevelCount)
                )
            } else {
                currentStats.highestUnlockedLevel
            }

            val updatedStats = currentStats.copy(
                highestUnlockedLevel = nextHighestUnlocked,
                totalXp = currentStats.totalXp + result.xpEarned,
                bestWpm = max(currentStats.bestWpm, result.wpm),
                highestScore = max(currentStats.highestScore, result.totalScore),
                totalSessions = currentStats.totalSessions + 1,
                passedSessions = currentStats.passedSessions + if (result.passed) 1 else 0,
                totalWpmSum = currentStats.totalWpmSum + result.wpm,
                totalAccuracySum = currentStats.totalAccuracySum + result.accuracy,
                totalPlayTimeMs = currentStats.totalPlayTimeMs + result.completionTimeMs,
                bestStreak = max(currentStats.bestStreak, result.maxCombo)
            )
            dao.upsertLanguageStats(updatedStats)

            dao.insertSession(
                SessionHistoryEntity(
                    typingLanguage = langKey,
                    levelNumber = result.levelNumber,
                    wpm = result.wpm,
                    accuracy = result.accuracy,
                    score = result.totalScore,
                    xpEarned = result.xpEarned,
                    durationMs = result.completionTimeMs,
                    passed = result.passed,
                    timestamp = now
                )
            )
        }
    }

    suspend fun resetAllProgress() {
        db.withTransaction {
            dao.clearLevelProgress()
            dao.clearLanguageStats()
            dao.clearSessions()
        }
    }
}
