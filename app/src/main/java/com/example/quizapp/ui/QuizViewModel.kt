package com.example.quizapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quizapp.domain.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(QuizUIState())
    val uiState: StateFlow<QuizUIState> = _uiState.asStateFlow()

    private var advanceJob: Job? = null
    private var streakBadgeJob: Job? = null

    init {
        loadQuestions()
    }

    fun loadQuestions() {
        _uiState.value = QuizUIState(isLoading = true)
        try {
            val questions = quizRepository.getQuestions()
            _uiState.value = QuizUIState(isLoading = false, questions = questions)
        } catch (e: Exception) {
            _uiState.value = QuizUIState(
                isLoading = false,
                error = e.message ?: "Failed to load questions"
            )
        }
    }

    fun selectOption(index: Int) {
        val state = _uiState.value
        if (state.isLoading || state.isAnswered || state.isQuizComplete) return

        val currentQuestion = state.questions.getOrNull(state.currentIndex) ?: return
        val isCorrect = index == currentQuestion.correctOptionIndex

        _uiState.value = state.copy(
            selectedOptionIndex = index,
            isAnswered = true,
            correctCount = if (isCorrect) state.correctCount + 1 else state.correctCount,
            currentStreak = if (isCorrect) state.currentStreak + 1 else 0,
            highestStreak = maxOf(
                state.highestStreak,
                if (isCorrect) state.currentStreak + 1 else 0
            )
        )

        val newState = _uiState.value
        if (newState.currentStreak > 0 && newState.currentStreak % 3 == 0) {
            triggerStreakBadge()
        }

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(2000L)
            advanceQuestion()
        }
    }

    fun skipQuestion() {
        val state = _uiState.value
        if (state.isLoading || state.isAnswered || state.isQuizComplete) return

        advanceJob?.cancel()

        val newSkippedCount = state.skippedCount + 1
        if (state.currentIndex >= state.questions.lastIndex) {
            _uiState.value = state.copy(
                skippedCount = newSkippedCount,
                isQuizComplete = true
            )
        } else {
            _uiState.value = state.copy(
                skippedCount = newSkippedCount,
                currentIndex = state.currentIndex + 1,
                selectedOptionIndex = null,
                isAnswered = false
            )
        }
    }

    fun restartQuiz() {
        advanceJob?.cancel()
        streakBadgeJob?.cancel()
        _uiState.value = QuizUIState(
            isLoading = false,
            questions = _uiState.value.questions
        )
    }

    private fun advanceQuestion() {
        val state = _uiState.value

        if (state.currentIndex >= state.questions.lastIndex) {
            _uiState.value = state.copy(isQuizComplete = true)
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedOptionIndex = null,
                isAnswered = false
            )
        }
    }

    private fun triggerStreakBadge() {
        streakBadgeJob?.cancel()
        _uiState.value = _uiState.value.copy(showStreakBadge = true)
        streakBadgeJob = viewModelScope.launch {
            delay(1500L)
            _uiState.value = _uiState.value.copy(showStreakBadge = false)
        }
    }

    override fun onCleared() {
        super.onCleared()
        advanceJob?.cancel()
        streakBadgeJob?.cancel()
    }
}
