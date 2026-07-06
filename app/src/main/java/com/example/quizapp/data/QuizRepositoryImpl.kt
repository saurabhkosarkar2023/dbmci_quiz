package com.example.quizapp.data

import com.example.quizapp.data.remote.QuizApiService
import com.example.quizapp.domain.model.Question
import com.example.quizapp.domain.repository.QuizRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepositoryImpl @Inject constructor(
    private val apiService: QuizApiService
) : QuizRepository {
    override suspend fun getQuestions(): List<Question> {
        return apiService.getQuestions()
    }
}
