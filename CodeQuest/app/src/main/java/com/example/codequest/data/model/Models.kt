package com.example.codequest.data.model

data class Challenge(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: String,
    val topic: String,
    val starterCode: String,
    val testCases: List<TestCase> = emptyList(),
    val hints: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class TestCase(
    val input: String,
    val expectedOutput: String,
    val description: String = ""
)

data class EvaluationResult(
    val passed: Boolean,
    val feedback: String,
    val suggestions: List<String> = emptyList(),
    val score: Int = 0
)

data class UserProgress(
    val totalChallenges: Int = 0,
    val challengesCompleted: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActivityDate: String? = null,
    val xp: Int = 0,
    val level: Int = 1,
    val coins: Int = 0
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val unlocked: Boolean = false,
    val unlockedAt: Long? = null
)

sealed class ChallengeUiState {
    object Initial : ChallengeUiState()
    object Loading : ChallengeUiState()
    object Evaluating : ChallengeUiState()
    data class Success(val challenge: Challenge) : ChallengeUiState()
    data class Evaluated(val result: EvaluationResult) : ChallengeUiState()
    data class Error(val message: String) : ChallengeUiState()
}

sealed class ProgressUiState {
    object Loading : ProgressUiState()
    data class Success(
        val progress: UserProgress,
        val achievements: List<Achievement>,
        val recentChallenges: List<Challenge>
    ) : ProgressUiState()
    data class Error(val message: String) : ProgressUiState()
}