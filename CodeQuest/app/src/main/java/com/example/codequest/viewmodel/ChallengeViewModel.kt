package com.example.codequest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.codequest.data.model.Challenge
import com.example.codequest.data.model.ChallengeUiState
import com.example.codequest.data.repository.ChallengeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChallengeViewModel(
    private val repository: ChallengeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ChallengeUiState>(ChallengeUiState.Initial)
    val uiState: StateFlow<ChallengeUiState> = _uiState.asStateFlow()

    private val _currentHint = MutableStateFlow<String?>(null)
    val currentHint: StateFlow<String?> = _currentHint.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    fun generateChallenge(difficulty: String, topic: String, language: String = "Python") {
        viewModelScope.launch {
            try {
                _isGenerating.value = true
                _uiState.value = ChallengeUiState.Loading
                _currentHint.value = null

                val challenge = repository.generateChallenge(difficulty, topic, language)
                _uiState.value = ChallengeUiState.Success(challenge)

            } catch (e: Exception) {
                _uiState.value = ChallengeUiState.Error(
                    e.message ?: "Failed to generate challenge. Please check your internet connection."
                )
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun submitSolution(code: String, challenge: Challenge) {
        if (code.trim().isEmpty()) {
            _uiState.value = ChallengeUiState.Error("Please write some code before submitting!")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = ChallengeUiState.Evaluating

                val result = repository.evaluateCode(code, challenge)
                _uiState.value = ChallengeUiState.Evaluated(result)

            } catch (e: Exception) {
                _uiState.value = ChallengeUiState.Error(
                    e.message ?: "Failed to evaluate code. Please try again."
                )
            }
        }
    }

    fun getHint(challenge: Challenge, currentCode: String) {
        viewModelScope.launch {
            try {
                val hint = repository.getHint(challenge, currentCode)
                _currentHint.value = hint
            } catch (e: Exception) {
                _currentHint.value = "Unable to get hint. Please try again."
            }
        }
    }

    fun reset() {
        _uiState.value = ChallengeUiState.Initial
        _currentHint.value = null
    }

    fun clearError() {
        if (_uiState.value is ChallengeUiState.Error) {
            _uiState.value = ChallengeUiState.Initial
        }
    }
}