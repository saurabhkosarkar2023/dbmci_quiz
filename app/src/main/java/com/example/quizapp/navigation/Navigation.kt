package com.example.quizapp.navigation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quizapp.navigation.LoadingScreen as LoadingRoute
import com.example.quizapp.navigation.QuizScreen as QuizRoute
import com.example.quizapp.navigation.ResultScreen as ResultRoute
import com.example.quizapp.ui.LoadingScreen
import com.example.quizapp.ui.QuizScreen
import com.example.quizapp.ui.QuizViewModel
import com.example.quizapp.ui.ResultScreen

@Composable
fun Navigation() {
    val navController = rememberNavController()
    val viewModel: QuizViewModel = hiltViewModel()

    NavHost(
        navController = navController,
        startDestination = LoadingRoute
    ) {
        composable<LoadingRoute> {
            LoadingScreen(
                onNavigateToQuiz = {
                    navController.navigate(QuizRoute) {
                        popUpTo(LoadingRoute) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }
        composable<QuizRoute> {
            QuizScreen(
                onNavigateToResults = {
                    navController.navigate(ResultRoute) {
                        popUpTo(LoadingRoute) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }
        composable<ResultRoute> {
            ResultScreen(
                onRestart = {
                    navController.navigate(QuizRoute) {
                        popUpTo(ResultRoute) { inclusive = true }
                    }
                },
                viewModel = viewModel
            )
        }
    }
}
