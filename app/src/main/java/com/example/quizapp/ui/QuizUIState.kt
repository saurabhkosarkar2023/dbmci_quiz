package com.example.quizapp.ui

import com.example.quizapp.domain.model.Question

data class QuizUIState(
    val isLoading: Boolean = true,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswered: Boolean = false,
    val correctCount: Int = 0,
    val skippedCount: Int = 0,
    val currentStreak: Int = 0,
    val highestStreak: Int = 0,
    val showStreakBadge: Boolean = false,
    val isQuizComplete: Boolean = false,
    val error: String? = null
)
