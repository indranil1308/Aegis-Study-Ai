package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ai.QuizDifficulty
import com.example.data.local.QuizHistoryEntity
import com.example.ui.StudyUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FirebaseNoticeBanner
import com.example.ui.theme.AegisTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    uiState: StudyUiState,
    quizHistory: List<QuizHistoryEntity>,
    onTopicChange: (String) -> Unit,
    onDifficultyChange: (QuizDifficulty) -> Unit,
    onGenerateQuiz: () -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onResetQuiz: () -> Unit,
    onDeleteQuizHistory: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.quiz_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.quiz_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (uiState.isPlaceholderMode) {
            item { FirebaseNoticeBanner(compact = true) }
        }

        // Quiz Parameters
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.quizTopic,
                        onValueChange = onTopicChange,
                        label = { Text(stringResource(R.string.quiz_topic_label)) },
                        placeholder = { Text(stringResource(R.string.quiz_topic_placeholder)) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_topic_input"),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.quiz_difficulty_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            QuizDifficulty.entries.forEach { diff ->
                                FilterChip(
                                    selected = uiState.quizDifficulty == diff,
                                    onClick = { onDifficultyChange(diff) },
                                    label = { Text(diff.shortLabel) },
                                    modifier = Modifier.testTag("difficulty_chip_${diff.name.lowercase()}"),
                                )
                            }
                        }
                    }
                    Button(
                        onClick = {
                            keyboard?.hide()
                            onGenerateQuiz()
                        },
                        enabled = uiState.quizTopic.isNotBlank() && !uiState.isGeneratingQuiz,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_generate_button"),
                    ) {
                        if (uiState.isGeneratingQuiz) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(10.dp))
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(stringResource(R.string.quiz_generate_btn))
                    }
                }
            }
        }

        // Quiz Questions
        if (uiState.currentQuiz.isNotEmpty()) {
            // Results Banner when submitted
            if (uiState.isQuizSubmitted) {
                item {
                    val total = uiState.currentQuiz.size
                    val pct = if (total > 0) (uiState.quizScore * 100) / total else 0
                    val strong = pct >= 67
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (strong) AegisTheme.colors.successContainer else AegisTheme.colors.noticeContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quiz_score_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(
                                    text = stringResource(R.string.quiz_score_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (strong) AegisTheme.colors.onSuccessContainer else AegisTheme.colors.onNoticeContainer,
                                )
                                Text(
                                    text = "${uiState.quizScore} / $total",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = if (strong) AegisTheme.colors.onSuccessContainer else AegisTheme.colors.onNoticeContainer,
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (strong) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            items(uiState.currentQuiz.size) { qIdx ->
                val question = uiState.currentQuiz[qIdx]
                val pickedIdx = uiState.selectedAnswers[qIdx]
                val correctIdx = question.options.indexOf(question.answer)
                val isCorrect = pickedIdx == correctIdx

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "Q${qIdx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            if (uiState.isQuizSubmitted) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = stringResource(
                                        if (isCorrect) R.string.quiz_correct else R.string.quiz_incorrect
                                    ),
                                    tint = if (isCorrect) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        question.options.forEachIndexed { oIdx, option ->
                            val selected = pickedIdx == oIdx
                            val isOptionCorrect = uiState.isQuizSubmitted && oIdx == correctIdx
                            val isOptionWrong = uiState.isQuizSubmitted && selected && oIdx != correctIdx
                            val borderColor = when {
                                isOptionCorrect -> MaterialTheme.colorScheme.tertiary
                                isOptionWrong -> MaterialTheme.colorScheme.error
                                selected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val bgColor = when {
                                isOptionCorrect -> AegisTheme.colors.successContainer.copy(alpha = 0.7f)
                                isOptionWrong -> AegisTheme.colors.errorSoftContainer.copy(alpha = 0.7f)
                                selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surfaceContainerLow
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bgColor,
                                border = BorderStroke(if (selected || isOptionCorrect || isOptionWrong) 1.5.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !uiState.isQuizSubmitted) {
                                        onSelectAnswer(qIdx, oIdx)
                                    }
                                    .testTag("quiz_q${qIdx}_opt${oIdx}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = if (uiState.isQuizSubmitted) null else {
                                            { onSelectAnswer(qIdx, oIdx) }
                                        },
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                        AnimatedVisibility(visible = uiState.isQuizSubmitted, enter = fadeIn()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AegisTheme.colors.accentBlueContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = AegisTheme.colors.onAccentBlueContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = question.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AegisTheme.colors.onAccentBlueContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                if (!uiState.isQuizSubmitted) {
                    val allAnswered = uiState.selectedAnswers.size == uiState.currentQuiz.size
                    Button(
                        onClick = onSubmitQuiz,
                        enabled = allAnswered,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_submit_button"),
                    ) {
                        Text(stringResource(R.string.quiz_submit_btn))
                    }
                } else {
                    OutlinedButton(
                        onClick = onResetQuiz,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_retake_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.quiz_retake))
                    }
                }
            }
        } else if (!uiState.isGeneratingQuiz) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Quiz,
                    title = "No Active Quiz",
                    subtitle = "Enter any topic above and tap Create Quiz to start testing your knowledge.",
                )
            }
        }

        // Past Quiz Attempts
        if (quizHistory.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.quiz_past_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(quizHistory, key = { it.id }) { attempt ->
                val pct = if (attempt.totalQuestions > 0) (attempt.score * 100) / attempt.totalQuestions else 0
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (pct >= 67) AegisTheme.colors.successContainer else AegisTheme.colors.noticeContainer
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (pct >= 67) AegisTheme.colors.onSuccessContainer else AegisTheme.colors.onNoticeContainer,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = attempt.topic,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${attempt.score}/${attempt.totalQuestions} · ${attempt.difficulty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onDeleteQuizHistory(attempt.id) }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}
