package com.example.quizapp.data

import com.example.quizapp.data.source.QuizData
import com.example.quizapp.domain.model.Question
import com.example.quizapp.domain.repository.QuizRepository
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepositoryImpl @Inject constructor() : QuizRepository {
    override fun getQuestions(): List<Question> {
        return Json.decodeFromString(QuizData.json)
    }
}
