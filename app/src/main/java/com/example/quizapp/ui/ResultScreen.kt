package com.example.quizapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ResultScreen(
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val totalQuestions = uiState.questions.size
    val correctCount = uiState.correctCount
    val skippedCount = uiState.skippedCount
    val highestStreak = uiState.highestStreak

    val congratsMessage = when {
        correctCount == totalQuestions -> "Perfect Score! Outstanding!"
        correctCount >= totalQuestions * 0.8 -> "Great job! Almost perfect!"
        correctCount >= totalQuestions * 0.6 -> "Good effort! Keep practicing!"
        else -> "Better luck next time!"
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ScoreRing(correctCount = correctCount, totalQuestions = totalQuestions)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Quiz Complete!",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = congratsMessage,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            StatCard(
                label = "Correct",
                value = "$correctCount / $totalQuestions",
                delay = 0
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatCard(
                label = "Skipped",
                value = "$skippedCount",
                delay = 200
            )

            Spacer(modifier = Modifier.height(12.dp))

            StatCard(
                label = "Highest Streak",
                value = "$highestStreak",
                delay = 400
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = {
                    viewModel.restartQuiz()
                    onRestart()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Restart quiz" },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Restart Quiz",
                    modifier = Modifier.padding(vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun ScoreRing(correctCount: Int, totalQuestions: Int) {
    val score = if (totalQuestions > 0) correctCount.toFloat() / totalQuestions else 0f

    val animatedProgress = remember { Animatable(0f) }
    val animatedCorrect = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        animatedProgress.animateTo(
            targetValue = score,
            animationSpec = tween(1500, delayMillis = 300)
        )
    }

    LaunchedEffect(Unit) {
        animatedCorrect.animateTo(
            targetValue = correctCount.toFloat(),
            animationSpec = tween(1500, delayMillis = 300)
        )
    }

    val ringColor = when {
        score >= 0.8f -> Color(0xFF4CAF50)
        score >= 0.6f -> Color(0xFFFFA000)
        else -> Color(0xFFE53935)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(150.dp)
    ) {
        CircularProgressIndicator(
            progress = { animatedProgress.value },
            modifier = Modifier.fillMaxSize(),
            strokeWidth = 10.dp,
            color = ringColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "🏆",
                fontSize = 32.sp,
                modifier = Modifier.semantics { contentDescription = "trophy" }
            )
            Text(
                text = "${animatedCorrect.value.toInt()}/$totalQuestions",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    delay: Int
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(durationMillis = 500, delayMillis = delay)) +
                slideInVertically(
                    animationSpec = tween(durationMillis = 500, delayMillis = delay)
                ) { it / 2 }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "$label: $value" },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
