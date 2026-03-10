package com.example.codequest.data.repository

import com.example.codequest.data.local.*
import com.example.codequest.data.model.*
import com.example.codequest.network.ClaudeApiService
import com.example.codequest.network.ClaudeRequest
import com.example.codequest.network.Message
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.util.UUID

class ChallengeRepository(
    private val apiService: ClaudeApiService,
    private val database: CodeQuestDatabase
) {
    private val challengeDao = database.challengeDao()
    private val progressDao = database.progressDao()
    private val achievementDao = database.achievementDao()
    private val gson = Gson()

    suspend fun generateChallenge(difficulty: String, topic: String, language: String = "Python"): Challenge {
        val prompt = buildChallengePrompt(difficulty, topic, language)

        val response = apiService.generateContent(
            ClaudeRequest(
                model = "claude-sonnet-4-20250514",
                maxTokens = 1500,
                messages = listOf(Message("user", prompt))
            )
        )

        val challenge = parseChallenge(response.content.first().text, difficulty, topic)
        challengeDao.insertChallenge(challenge.toEntity())

        return challenge
    }

    suspend fun evaluateCode(code: String, challenge: Challenge): EvaluationResult {
        val prompt = buildEvaluationPrompt(code, challenge)

        val response = apiService.generateContent(
            ClaudeRequest(
                model = "claude-sonnet-4-20250514",
                maxTokens = 800,
                messages = listOf(Message("user", prompt))
            )
        )

        val result = parseEvaluation(response.content.first().text)

        challengeDao.insertAttempt(
            ChallengeAttemptEntity(
                challengeId = challenge.id,
                userCode = code,
                passed = result.passed,
                score = result.score
            )
        )

        if (result.passed) {
            updateProgressAfterSuccess(result.score)
        }

        return result
    }

    suspend fun getHint(challenge: Challenge, currentCode: String): String {
        val prompt = """
            I'm working on this coding challenge: ${challenge.description}
            
            My current code is:
            $currentCode
            
            Give me ONE helpful hint (not the full solution) to guide me in the right direction.
            Keep it brief and encouraging.
        """.trimIndent()

        val response = apiService.generateContent(
            ClaudeRequest(
                model = "claude-sonnet-4-20250514",
                maxTokens = 300,
                messages = listOf(Message("user", prompt))
            )
        )

        return response.content.first().text
    }

    fun getUserProgress(): Flow<UserProgress> {
        return progressDao.getUserProgress().map { entity ->
            entity?.toProgress() ?: UserProgress()
        }
    }

    fun getAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements().map { entities ->
            entities.map { it.toAchievement() }
        }
    }

    fun getRecentChallenges(): Flow<List<Challenge>> {
        return challengeDao.getRecentChallenges().map { entities ->
            entities.map { it.toChallenge() }
        }
    }

    suspend fun checkAndUpdateStreak() {
        val progress = progressDao.getUserProgressSync() ?: ProgressEntity()
        val today = LocalDate.now().toString()
        val yesterday = LocalDate.now().minusDays(1).toString()

        when {
            progress.lastActivityDate == today -> {
                // Already active today
            }
            progress.lastActivityDate == yesterday -> {
                val newStreak = progress.currentStreak + 1
                progressDao.updateStreak(newStreak)
                progressDao.updateLastActivity(today)

                if (newStreak > progress.longestStreak) {
                    progressDao.updateLongestStreak(newStreak)
                }

                checkStreakAchievements(newStreak)
            }
            else -> {
                progressDao.updateStreak(1)
                progressDao.updateLastActivity(today)
            }
        }
    }

    suspend fun initializeDefaultData() {
        val progress = progressDao.getUserProgressSync()
        if (progress == null) {
            progressDao.insertProgress(ProgressEntity())
        }
        initializeAchievements()
    }

    private fun buildChallengePrompt(difficulty: String, topic: String, language: String): String {
        return """
            You are a coding instructor creating practice challenges for mobile learners.
            
            Create a $difficulty level $language coding challenge about $topic.
            The challenge should be solvable in 10-20 lines of $language code.
            Make sure the starter code and examples use proper $language syntax.
            
            Respond ONLY with valid JSON in this exact format (no markdown, no extra text):
            {
              "title": "Short challenge title",
              "description": "Clear problem description with example input/output for $language",
              "starterCode": "// $language function signature or template code",
              "hints": ["hint 1", "hint 2", "hint 3"]
            }
            
            Make it engaging and educational for $language developers!
        """.trimIndent()
    }

    private fun buildEvaluationPrompt(code: String, challenge: Challenge): String {
        return """
            Evaluate this coding solution.
            
            Challenge: ${challenge.description}
            
            Student's code:
            $code
            
            Analyze the solution for:
            1. Correctness (does it solve the problem?)
            2. Code quality (is it readable and well-structured?)
            3. Best practices (does it follow good coding standards?)
            
            Respond ONLY with JSON (no markdown):
            {
              "passed": true or false,
              "feedback": "Detailed feedback on the solution",
              "suggestions": ["suggestion 1", "suggestion 2"],
              "score": 0-100
            }
        """.trimIndent()
    }

    private fun parseChallenge(jsonText: String, difficulty: String, topic: String): Challenge {
        try {
            val cleanJson = jsonText.replace("```json", "").replace("```", "").trim()
            val jsonObject = JsonParser.parseString(cleanJson).asJsonObject

            return Challenge(
                id = UUID.randomUUID().toString(),
                title = jsonObject.get("title")?.asString ?: "Coding Challenge",
                description = jsonObject.get("description")?.asString ?: "Solve this challenge",
                difficulty = difficulty,
                topic = topic,
                starterCode = jsonObject.get("starterCode")?.asString ?: "// Write your solution here",
                hints = jsonObject.get("hints")?.asJsonArray?.map { it.asString } ?: emptyList()
            )
        } catch (e: Exception) {
            return Challenge(
                id = UUID.randomUUID().toString(),
                title = "Sample Challenge",
                description = "Write a function that returns the sum of two numbers.",
                difficulty = difficulty,
                topic = topic,
                starterCode = "fun sum(a: Int, b: Int): Int {\n    // Your code here\n}"
            )
        }
    }

    private fun parseEvaluation(jsonText: String): EvaluationResult {
        try {
            val cleanJson = jsonText.replace("```json", "").replace("```", "").trim()
            val jsonObject = JsonParser.parseString(cleanJson).asJsonObject

            return EvaluationResult(
                passed = jsonObject.get("passed")?.asBoolean ?: false,
                feedback = jsonObject.get("feedback")?.asString ?: "Evaluation completed",
                suggestions = jsonObject.get("suggestions")?.asJsonArray?.map { it.asString } ?: emptyList(),
                score = jsonObject.get("score")?.asInt ?: 0
            )
        } catch (e: Exception) {
            return EvaluationResult(
                passed = false,
                feedback = "Unable to evaluate solution. Please try again.",
                suggestions = emptyList(),
                score = 0
            )
        }
    }

    private suspend fun updateProgressAfterSuccess(score: Int) {
        val xpGained = when {
            score >= 90 -> 50
            score >= 70 -> 30
            else -> 20
        }

        val coinsGained = when {
            score >= 90 -> 10
            score >= 70 -> 7
            else -> 5
        }

        progressDao.incrementChallengeCompleted(xpGained)
        progressDao.addCoins(coinsGained)
        checkAndUpdateStreak()

        val progress = progressDao.getUserProgressSync()
        if (progress != null) {
            val newLevel = (progress.xp / 100) + 1
            if (newLevel > progress.level) {
                progressDao.updateLevel(newLevel)
            }

            // Check achievements
            checkAchievements(progress, score)
        }
    }

    private suspend fun checkAchievements(progress: ProgressEntity, score: Int) {
        // First challenge achievement
        if (progress.challengesCompleted == 1) {
            achievementDao.unlockAchievement("first_challenge", System.currentTimeMillis())
        }

        // Challenge count achievements
        when (progress.challengesCompleted) {
            10 -> achievementDao.unlockAchievement("challenges_10", System.currentTimeMillis())
            50 -> achievementDao.unlockAchievement("challenges_50", System.currentTimeMillis())
        }

        // Perfect score achievement
        if (score == 100) {
            achievementDao.unlockAchievement("perfect_score", System.currentTimeMillis())
        }
    }

    private suspend fun checkStreakAchievements(streak: Int) {
        when (streak) {
            3 -> achievementDao.unlockAchievement("streak_3", System.currentTimeMillis())
            7 -> achievementDao.unlockAchievement("streak_7", System.currentTimeMillis())
            30 -> achievementDao.unlockAchievement("streak_30", System.currentTimeMillis())
        }
    }

    private suspend fun initializeAchievements() {
        val defaultAchievements = listOf(
            AchievementEntity("first_challenge", "First Steps", "Complete your first challenge", "🎯"),
            AchievementEntity("streak_3", "On Fire", "3 day streak", "🔥"),
            AchievementEntity("streak_7", "Week Warrior", "7 day streak", "⭐"),
            AchievementEntity("streak_30", "Month Master", "30 day streak", "👑"),
            AchievementEntity("challenges_10", "Ten Timer", "Complete 10 challenges", "💪"),
            AchievementEntity("challenges_50", "Half Century", "Complete 50 challenges", "🏆"),
            AchievementEntity("perfect_score", "Perfectionist", "Get 100% on a challenge", "💯")
        )
        achievementDao.insertAchievements(defaultAchievements)
    }
}

fun ChallengeEntity.toChallenge(): Challenge {
    return Challenge(
        id = id,
        title = title,
        description = description,
        difficulty = difficulty,
        topic = topic,
        starterCode = starterCode,
        hints = Gson().fromJson(hintsJson, Array<String>::class.java).toList(),
        createdAt = createdAt
    )
}

fun Challenge.toEntity(): ChallengeEntity {
    return ChallengeEntity(
        id = id,
        title = title,
        description = description,
        difficulty = difficulty,
        topic = topic,
        starterCode = starterCode,
        hintsJson = Gson().toJson(hints),
        createdAt = createdAt
    )
}

fun ProgressEntity.toProgress(): UserProgress {
    return UserProgress(
        totalChallenges = totalChallenges,
        challengesCompleted = challengesCompleted,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        lastActivityDate = lastActivityDate,
        xp = xp,
        level = level,
        coins = coins
    )
}

fun AchievementEntity.toAchievement(): Achievement {
    return Achievement(
        id = id,
        title = title,
        description = description,
        icon = icon,
        unlocked = unlocked,
        unlockedAt = unlockedAt
    )
}