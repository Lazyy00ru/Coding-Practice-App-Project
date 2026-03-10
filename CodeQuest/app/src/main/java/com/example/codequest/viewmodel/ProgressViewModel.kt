package com.example.codequest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.codequest.data.model.Achievement
import com.example.codequest.data.model.Challenge
import com.example.codequest.data.model.ProgressUiState
import com.example.codequest.data.model.UserProgress
import com.example.codequest.data.repository.ChallengeRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProgressViewModel(
    private val repository: ChallengeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProgressUiState>(ProgressUiState.Loading)
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    val userProgress: StateFlow<UserProgress> = repository.getUserProgress()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProgress()
        )

    val achievements: StateFlow<List<Achievement>> = repository.getAchievements()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentChallenges: StateFlow<List<Challenge>> = repository.getRecentChallenges()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        loadProgressData()
        updateStreak()
    }

    private fun loadProgressData() {
        viewModelScope.launch {
            try {
                combine(
                    repository.getUserProgress(),
                    repository.getAchievements(),
                    repository.getRecentChallenges()
                ) { progress, achievements, challenges ->
                    ProgressUiState.Success(
                        progress = progress,
                        achievements = achievements,
                        recentChallenges = challenges
                    )
                }.catch { e ->
                    _uiState.value = ProgressUiState.Error(e.message ?: "Failed to load progress")
                }.collect { state ->
                    _uiState.value = state
                }
            } catch (e: Exception) {
                _uiState.value = ProgressUiState.Error(
                    e.message ?: "Failed to load progress data"
                )
            }
        }
    }

    fun updateStreak() {
        viewModelScope.launch {
            try {
                repository.checkAndUpdateStreak()
            } catch (e: Exception) {
                // Silently fail
            }
        }
    }

    fun initializeData() {
        viewModelScope.launch {
            try {
                repository.initializeDefaultData()
            } catch (e: Exception) {
                // Silently fail
            }
        }
    }

    fun getUnlockedCount(): Int {
        return achievements.value.count { it.unlocked }
    }

    fun getTotalCount(): Int {
        return achievements.value.size
    }

    fun getProgressPercentage(): Float {
        val progress = userProgress.value
        if (progress.totalChallenges == 0) return 0f
        return (progress.challengesCompleted.toFloat() / progress.totalChallenges) * 100
    }

    fun getXpForNextLevel(): Int {
        return userProgress.value.level * 100
    }

    fun getXpProgress(): Float {
        val progress = userProgress.value
        val currentLevelXp = (progress.level - 1) * 100
        val nextLevelXp = progress.level * 100
        val progressXp = progress.xp - currentLevelXp
        val totalXpNeeded = nextLevelXp - currentLevelXp

        return if (totalXpNeeded > 0) {
            (progressXp.toFloat() / totalXpNeeded)
        } else {
            0f
        }
    }
}