package com.example.ui.screens.workspace

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TestEntity
import com.example.data.model.TestQuestionEntity
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.SynapsePrimary
import com.example.viewmodel.SynapseViewModel
import com.example.viewmodel.TestMakerState
import kotlinx.coroutines.delay
import org.json.JSONArray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestMakerScreen(
    viewModel: SynapseViewModel,
    prefilledSourceTitle: String? = null,
    prefilledSourceText: String? = null
) {
    val state by viewModel.testMakerState.collectAsState()
    val allTests by viewModel.allTests.collectAsState()

    // Configuration state
    var sourceTitle by remember { mutableStateOf(prefilledSourceTitle ?: "Transformer Mechanisms & Attention") }
    var sourceText by remember { mutableStateOf(prefilledSourceText ?: "Self-attention mechanisms calculate weights between token Query and Key projections to scale Value vectors.") }
    var selectedDifficulty by remember { mutableStateOf("Medium") }
    var questionCount by remember { mutableFloatStateOf(5f) }
    val selectedTypes = remember { mutableStateListOf("MCQ", "TRUE_FALSE", "FILL_BLANK") }

    LaunchedEffect(prefilledSourceTitle, prefilledSourceText) {
        if (!prefilledSourceTitle.isNullOrBlank()) sourceTitle = prefilledSourceTitle
        if (!prefilledSourceText.isNullOrBlank()) sourceText = prefilledSourceText
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        when (val currentState = state) {
            is TestMakerState.Idle, is TestMakerState.Configuring -> {
                // Test Configurator Wizard View
                Text("AI Test Maker Wizard", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Generate practice tests from Notes, threads, or custom topics", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("1. Select Study Material Source", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = sourceTitle,
                                    onValueChange = { sourceTitle = it },
                                    label = { Text("Topic / Source Title") },
                                    modifier = Modifier.fillMaxWidth().testTag("test_source_title")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = sourceText,
                                    onValueChange = { sourceText = it },
                                    label = { Text("Source Notes / Text Content") },
                                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("test_source_text")
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("2. Parameters & Difficulty", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Easy", "Medium", "Hard").forEach { diff ->
                                        FilterChip(
                                            selected = selectedDifficulty == diff,
                                            onClick = { selectedDifficulty = diff },
                                            label = { Text(diff) }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Questions Count: ${questionCount.toInt()}", style = MaterialTheme.typography.bodyMedium)
                                Slider(
                                    value = questionCount,
                                    onValueChange = { questionCount = it },
                                    valueRange = 3f..10f,
                                    steps = 6,
                                    modifier = Modifier.testTag("question_count_slider")
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("3. Included Question Types", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = selectedTypes.contains("MCQ"),
                                        onClick = { if (selectedTypes.contains("MCQ")) selectedTypes.remove("MCQ") else selectedTypes.add("MCQ") },
                                        label = { Text("Multiple Choice") }
                                    )
                                    FilterChip(
                                        selected = selectedTypes.contains("TRUE_FALSE"),
                                        onClick = { if (selectedTypes.contains("TRUE_FALSE")) selectedTypes.remove("TRUE_FALSE") else selectedTypes.add("TRUE_FALSE") },
                                        label = { Text("True/False") }
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = selectedTypes.contains("FILL_BLANK"),
                                        onClick = { if (selectedTypes.contains("FILL_BLANK")) selectedTypes.remove("FILL_BLANK") else selectedTypes.add("FILL_BLANK") },
                                        label = { Text("Fill Blank") }
                                    )
                                    FilterChip(
                                        selected = selectedTypes.contains("OPEN_ENDED"),
                                        onClick = { if (selectedTypes.contains("OPEN_ENDED")) selectedTypes.remove("OPEN_ENDED") else selectedTypes.add("OPEN_ENDED") },
                                        label = { Text("Open Ended") }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        viewModel.startTestCreation(
                            sourceTitle = sourceTitle,
                            sourceText = sourceText,
                            difficulty = selectedDifficulty,
                            questionCount = questionCount.toInt(),
                            questionTypes = selectedTypes
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_test_ai_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SynapsePrimary)
                ) {
                    Icon(Icons.Filled.AutoAwesome, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Test with AI")
                }
            }

            is TestMakerState.Generating -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SynapsePrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Synapse AI is generating questions...", style = MaterialTheme.typography.titleMedium)
                        Text("Extracting key concepts & answers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            is TestMakerState.TakingTest -> {
                TakingTestView(viewModel, currentState)
            }

            is TestMakerState.TestResult -> {
                TestResultView(viewModel, currentState)
            }
        }
    }
}

@Composable
fun TakingTestView(
    viewModel: SynapseViewModel,
    state: TestMakerState.TakingTest
) {
    var timerSeconds by remember { mutableStateOf(state.test.timeLimitMinutes * 60) }

    LaunchedEffect(Unit) {
        while (timerSeconds > 0) {
            delay(1000)
            timerSeconds--
        }
    }

    val currentQIndex = state.currentQuestionIndex
    val question = state.questions.getOrNull(currentQIndex)
    val totalQ = state.questions.size

    Column(modifier = Modifier.fillMaxSize()) {
        // Test Header with Countdown Timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(state.test.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Question ${currentQIndex + 1} of $totalQ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Outlined.Timer, null, modifier = Modifier.size(16.dp))
                    Text("${timerSeconds / 60}:${"%02d".format(timerSeconds % 60)}", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        LinearProgressIndicator(
            progress = { (currentQIndex + 1).toFloat() / totalQ },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = SynapsePrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (question != null) {
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SynapsePrimary.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = question.questionType,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = SynapsePrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = question.questionText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Parse Options
                    val options = remember(question) {
                        try {
                            val arr = JSONArray(question.optionsJson)
                            val list = mutableListOf<String>()
                            for (i in 0 until arr.length()) {
                                list.add(arr.getString(i))
                            }
                            list
                        } catch (e: Exception) {
                            emptyList()
                        }
                    }

                    val selectedAnswer = state.userAnswers[currentQIndex] ?: ""

                    if (options.isNotEmpty()) {
                        options.forEach { option ->
                            val isSelected = selectedAnswer == option
                            OutlinedButton(
                                onClick = { viewModel.submitAnswer(currentQIndex, option) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .testTag("quiz_option_$option"),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) SynapsePrimary.copy(alpha = 0.2f) else Color.Transparent
                                )
                            ) {
                                Text(
                                    text = option,
                                    modifier = Modifier.fillMaxWidth(),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = selectedAnswer,
                            onValueChange = { viewModel.submitAnswer(currentQIndex, it) },
                            placeholder = { Text("Type your answer here...") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("quiz_text_answer")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Instant Explanation Accordion
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.AutoAwesome, null, tint = SynapsePrimary, modifier = Modifier.size(14.dp))
                                Text("AI Concept Explanation:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                            }
                            Text(question.explanation, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = {
                        val prev = (currentQIndex - 1).coerceAtLeast(0)
                        viewModel.testMakerState.value = state.copy(currentQuestionIndex = prev)
                    },
                    enabled = currentQIndex > 0
                ) {
                    Text("Previous")
                }

                if (currentQIndex < totalQ - 1) {
                    Button(
                        onClick = {
                            val next = currentQIndex + 1
                            viewModel.testMakerState.value = state.copy(currentQuestionIndex = next)
                        },
                        modifier = Modifier.testTag("next_question_button")
                    ) {
                        Text("Next Question")
                    }
                } else {
                    Button(
                        onClick = { viewModel.finishTest() },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                        modifier = Modifier.testTag("submit_test_button")
                    ) {
                        Text("Submit Test")
                    }
                }
            }
        }
    }
}

@Composable
fun TestResultView(
    viewModel: SynapseViewModel,
    state: TestMakerState.TestResult
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Icon(Icons.Filled.EmojiEvents, null, tint = SynapsePrimary, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text("Practice Quiz Complete!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("${state.result.scorePercentage}%", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = SynapsePrimary)
                Text("${state.result.correctCount} / ${state.result.totalQuestions} Correct Answers", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(state.result.detailedFeedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Smart AI Review Prompt if Score < 80%
        if (state.result.scorePercentage < 80) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CalendarMonth, null, tint = SynapsePrimary)
                        Text("AI Smart Scheduler Recommendation", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "You scored ${state.result.scorePercentage}%. Would you like Synapse AI to schedule a 45-minute focus review session for ${state.test.sourceName} in your Google Calendar tomorrow at 4 PM?",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.addSmartReviewSession(state.test.sourceName)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SynapsePrimary),
                        modifier = Modifier.testTag("accept_smart_schedule_button")
                    ) {
                        Text("Schedule Review in Google Calendar")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.publishTestToCommunity(state.test) },
                modifier = Modifier.weight(1f).testTag("publish_test_community_button")
            ) {
                Icon(Icons.Filled.Share, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Share with Community")
            }

            OutlinedButton(
                onClick = { viewModel.testMakerState.value = TestMakerState.Idle },
                modifier = Modifier.weight(1f)
            ) {
                Text("Done")
            }
        }
    }
}
