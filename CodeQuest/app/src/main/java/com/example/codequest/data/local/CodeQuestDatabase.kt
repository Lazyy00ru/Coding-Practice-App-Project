package com.example.codequest.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [
        ChallengeEntity::class,
        ProgressEntity::class,
        AchievementEntity::class,
        ChallengeAttemptEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CodeQuestDatabase : RoomDatabase() {

    abstract fun challengeDao(): ChallengeDao
    abstract fun progressDao(): ProgressDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile
        private var INSTANCE: CodeQuestDatabase? = null

        fun getInstance(context: Context): CodeQuestDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CodeQuestDatabase::class.java,
                    "codequest.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

@Dao
interface ChallengeDao {

    @Query("SELECT * FROM challenges ORDER BY createdAt DESC LIMIT 20")
    fun getRecentChallenges(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE difficulty = :difficulty ORDER BY createdAt DESC LIMIT 10")
    fun getChallengesByDifficulty(difficulty: String): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges WHERE id = :id LIMIT 1")
    suspend fun getChallengeById(id: String): ChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: ChallengeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<ChallengeEntity>)

    @Delete
    suspend fun deleteChallenge(challenge: ChallengeEntity)

    @Query("DELETE FROM challenges")
    suspend fun clearAllChallenges()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: ChallengeAttemptEntity)

    @Query("SELECT * FROM challenge_attempts WHERE challengeId = :challengeId ORDER BY attemptedAt DESC")
    fun getAttempts(challengeId: String): Flow<List<ChallengeAttemptEntity>>
}

@Dao
interface ProgressDao {

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    fun getUserProgress(): Flow<ProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1 LIMIT 1")
    suspend fun getUserProgressSync(): ProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: ProgressEntity)

    @Query("UPDATE user_progress SET currentStreak = :streak WHERE id = 1")
    suspend fun updateStreak(streak: Int)

    @Query("UPDATE user_progress SET longestStreak = :streak WHERE id = 1")
    suspend fun updateLongestStreak(streak: Int)

    @Query("UPDATE user_progress SET lastActivityDate = :date WHERE id = 1")
    suspend fun updateLastActivity(date: String)

    @Query("UPDATE user_progress SET challengesCompleted = challengesCompleted + 1, totalChallenges = totalChallenges + 1, xp = xp + :xpGained WHERE id = 1")
    suspend fun incrementChallengeCompleted(xpGained: Int)

    @Query("UPDATE user_progress SET level = :level WHERE id = 1")
    suspend fun updateLevel(level: Int)

    @Query("UPDATE user_progress SET coins = coins + :amount WHERE id = 1")
    suspend fun addCoins(amount: Int)

    @Query("UPDATE user_progress SET coins = coins - :amount WHERE id = 1")
    suspend fun spendCoins(amount: Int)
}

@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements ORDER BY unlocked DESC, title ASC")
    fun getAllAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE unlocked = 1 ORDER BY unlockedAt DESC")
    fun getUnlockedAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Query("UPDATE achievements SET unlocked = 1, unlockedAt = :unlockedAt WHERE id = :achievementId")
    suspend fun unlockAchievement(achievementId: String, unlockedAt: Long)
}