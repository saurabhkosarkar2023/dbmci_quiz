package com.example.quizapp.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.quizapp.domain.model.Question
import kotlin.math.roundToInt

private val CorrectGreen = Color(0xFF4CAF50)
private val IncorrectRed = Color(0xFFE53935)

@Composable
fun QuizScreen(
    onNavigateToResults: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isQuizComplete) {
        if (uiState.isQuizComplete) {
            onNavigateToResults()
        }
    }

    val currentQuestion = uiState.questions.getOrNull(uiState.currentIndex)

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            ProgressSection(
                currentIndex = uiState.currentIndex,
                totalQuestions = uiState.questions.size
            )

            StreakBadge(
                show = uiState.showStreakBadge,
                streak = uiState.currentStreak
            )

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = currentQuestion?.id ?: 0,
                transitionSpec = {
                    slideInHorizontally { it } + fadeIn() togetherWith
                            slideOutHorizontally { -it } + fadeOut()
                },
                label = "question_transition"
            ) {
                currentQuestion?.let { question ->
                    QuestionCard(
                        question = question,
                        selectedOptionIndex = uiState.selectedOptionIndex,
                        isAnswered = uiState.isAnswered,
                        onOptionSelected = { index -> viewModel.selectOption(index) },
                        onSkip = { viewModel.skipQuestion() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!uiState.isAnswered) {
                Button(
                    onClick = { viewModel.skipQuestion() },
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = "Skip question" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Text("Skip")
                }
            }
        }
    }
}

@Composable
private fun ProgressSection(currentIndex: Int, totalQuestions: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Q ${currentIndex + 1} / $totalQuestions",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                text = "${((currentIndex + 1).toFloat() / totalQuestions * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / totalQuestions },
            modifier = Modifier.fillMaxWidth().height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
private fun StreakBadge(show: Boolean, streak: Int) {
    val scale by animateFloatAsState(
        targetValue = if (show) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "streak_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .padding(top = 8.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer(scaleX = scale, scaleY = scale, alpha = scale)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = "\uD83D\uDD25 $streak Streak!",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun QuestionCard(
    question: Question,
    selectedOptionIndex: Int?,
    isAnswered: Boolean,
    onOptionSelected: (Int) -> Unit,
    onSkip: () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }

    val swipeThreshold = 150f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(offsetX.roundToInt(), 0) }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (offsetX > swipeThreshold) {
                            onSkip()
                        }
                        offsetX = 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount
                    }
                )
            }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
//            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(16.dp))
                question.options.forEachIndexed { index, option ->
                    OptionRow(
                        option = option,
                        index = index,
                        isSelected = selectedOptionIndex == index,
                        isCorrect = index == question.correctOptionIndex,
                        isAnswered = isAnswered,
                        onClick = { onOptionSelected(index) }
                    )
                    if (index < question.options.lastIndex) {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(
    option: String,
    index: Int,
    isSelected: Boolean,
    isCorrect: Boolean,
    isAnswered: Boolean,
    onClick: () -> Unit
) {
    val targetColor = when {
        !isAnswered -> MaterialTheme.colorScheme.surfaceVariant
        isSelected && isCorrect -> CorrectGreen
        isSelected && !isCorrect -> IncorrectRed
        !isSelected && isAnswered && isCorrect -> CorrectGreen
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val bgColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(300),
        label = "option_bg"
    )

    val interactionSource = remember { MutableInteractionSource() }

    val optionLabel = "${('A' + index)}"
    val desc = if (isAnswered) {
        if (isSelected && isCorrect) "$optionLabel: $option, correct"
        else if (isSelected && !isCorrect) "$optionLabel: $option, incorrect"
        else if (!isSelected && isCorrect) "$optionLabel: $option (correct answer)"
        else "$optionLabel: $option"
    } else {
        "$optionLabel: $option"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .semantics { contentDescription = desc }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isAnswered,
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(16.dp),
        border = if (!isAnswered) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val label = when {
                isAnswered && isSelected && isCorrect -> "\u2713"
                isAnswered && isSelected && !isCorrect -> "\u2717"
                isAnswered && !isSelected && isCorrect -> "\u2713"
                else -> optionLabel
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isAnswered && (isSelected || isCorrect))
                    Color.White
                else
                    MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = option,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isAnswered && (isSelected || isCorrect))
                    Color.White
                else
                    MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
