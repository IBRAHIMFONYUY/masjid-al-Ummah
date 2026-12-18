package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AcademyProgress
import com.example.data.AcademyQuestion
import com.example.data.AcademyTopic
import com.example.ui.components.AdminLifecycleMenu
import com.example.ui.components.InfoBadge

fun LazyListScope.academyQuizSection(
    questions: List<AcademyQuestion>,
    progressList: List<AcademyProgress>,
    selectedTopic: AcademyTopic?,
    onSelectTopic: (AcademyTopic?) -> Unit,
    currentIndex: Int,
    selectedOptionIndex: Int?,
    isGeneratingAi: Boolean,
    aiError: String?,
    isAdmin: Boolean,
    onSelectAnswer: (AcademyQuestion, Int) -> Unit,
    onNextQuestion: () -> Unit,
    onEditQuestion: (AcademyQuestion) -> Unit = {},
    onToggleArchiveQuestion: (AcademyQuestion) -> Unit = {},
    onDeleteQuestion: (AcademyQuestion) -> Unit = {},
    onGenerateAiQuestion: () -> Unit,
    onOpenAddQuestion: () -> Unit
) {
    val totalXp = progressList.sumOf { it.xp }
    val totalAnswered = progressList.sumOf { it.answeredCount }
    val totalCorrect = progressList.sumOf { it.correctCount }
    val accuracy = if (totalAnswered > 0) ((totalCorrect * 100) / totalAnswered).toInt() else 0

    // Live Synced Scoreboard
    item {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "MY ACADEMY PROGRESS",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = "$totalXp XP",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$totalCorrect/$totalAnswered correct · $accuracy% accuracy · Synced",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
    }

    // Topic Filter Chips
    item {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTopic == null,
                onClick = { onSelectTopic(null) },
                label = { Text("All Topics") }
            )
            AcademyTopic.entries.forEach { topic ->
                FilterChip(
                    selected = selectedTopic == topic,
                    onClick = { onSelectTopic(topic) },
                    label = { Text(topic.label) }
                )
            }
        }
    }

    // Action Bar: Gemini Generator + Admin Add
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onGenerateAiQuestion,
                enabled = !isGeneratingAi,
                modifier = Modifier.weight(1f).testTag("generate_ai_quiz_button")
            ) {
                if (isGeneratingAi) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(if (isGeneratingAi) "Generating..." else "New AI Question")
            }
            if (isAdmin) {
                Button(
                    onClick = onOpenAddQuestion,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.testTag("admin_add_academy_question_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Publish")
                }
            }
        }
    }

    if (aiError != null) {
        item {
            Text(
                text = aiError,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (questions.isNotEmpty()) {
        val safeIdx = currentIndex % questions.size
        val q = questions[safeIdx]
        val topicLabel = AcademyTopic.safeValueOf(q.topic).label
        val answered = selectedOptionIndex != null

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            InfoBadge(
                                label = topicLabel,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            InfoBadge(
                                label = if (q.questionType == "SCENARIO") "Scenario" else "MCQ",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (q.status == "ARCHIVED") {
                                InfoBadge(
                                    label = "Archived",
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${safeIdx + 1}/${questions.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isAdmin && q.id.isNotBlank() && q.authorId.isNotBlank()) {
                                AdminLifecycleMenu(
                                    tagPrefix = "acad_${q.id}",
                                    status = q.status,
                                    supportsCloseToggle = false,
                                    onEdit = { onEditQuestion(q) },
                                    onToggleArchive = { onToggleArchiveQuestion(q) },
                                    onDelete = { onDeleteQuestion(q) }
                                )
                            }
                        }
                    }

                    Text(
                        text = q.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )

                    q.options.forEachIndexed { optIdx, optionText ->
                        val isSelected = selectedOptionIndex == optIdx
                        val isCorrectOpt = optIdx.toLong() == q.correctIndex
                        val borderColor = when {
                            !answered -> MaterialTheme.colorScheme.outlineVariant
                            isCorrectOpt -> MaterialTheme.colorScheme.primary
                            isSelected -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        val bgColor = when {
                            !answered -> MaterialTheme.colorScheme.surfaceContainerLowest
                            isCorrectOpt -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            isSelected -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                        }

                        Surface(
                            onClick = { if (!answered) onSelectAnswer(q, optIdx) },
                            shape = MaterialTheme.shapes.medium,
                            color = bgColor,
                            border = BorderStroke(if (answered && (isCorrectOpt || isSelected)) 2.dp else 1.dp, borderColor),
                            modifier = Modifier.fillMaxWidth().testTag("academy_option_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${('A' + optIdx)}.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (answered && isCorrectOpt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (answered && isCorrectOpt) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                } else if (answered && isSelected) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    if (answered) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (selectedOptionIndex?.toLong() == q.correctIndex) "Correct! +25 XP" else "Good effort! +5 XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = q.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (q.reference.isNotBlank()) {
                                    Text(
                                        text = "Reference: ${q.reference}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onNextQuestion,
                            modifier = Modifier.fillMaxWidth().testTag("next_academy_question_button")
                        ) {
                            Text("Next Question")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateAcademyQuestionDialog(
    initial: AcademyQuestion? = null,
    onDismiss: () -> Unit,
    onSubmit: (AcademyTopic, String, String, List<String>, Int, String, String) -> Unit
) {
    var topic by remember(initial?.id) { mutableStateOf(AcademyTopic.safeValueOf(initial?.topic)) }
    var isScenario by remember(initial?.id) { mutableStateOf(initial?.questionType == "SCENARIO") }
    var prompt by remember(initial?.id) { mutableStateOf(initial?.prompt ?: "") }
    var optA by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(0) ?: "") }
    var optB by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(1) ?: "") }
    var optC by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(2) ?: "") }
    var optD by remember(initial?.id) { mutableStateOf(initial?.options?.getOrNull(3) ?: "") }
    var correctIdx by remember(initial?.id) { mutableIntStateOf(initial?.correctIndex?.toInt() ?: 0) }
    var explanation by remember(initial?.id) { mutableStateOf(initial?.explanation ?: "") }
    var reference by remember(initial?.id) { mutableStateOf(initial?.reference ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial != null) "Edit Academy Question" else "Publish Academy Question",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AcademyTopic.entries.forEach { t ->
                        FilterChip(selected = topic == t, onClick = { topic = t; isScenario = t == AcademyTopic.SCENARIO }, label = { Text(t.label) })
                    }
                }
                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Question / Scenario Prompt") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0..3).forEach { i ->
                        FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text("${'A' + i}") })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reference, onValueChange = { reference = it }, label = { Text("Source (e.g. Sahih al-Bukhari)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            val options = listOf(optA, optB, optC, optD).map { it.trim() }.filter { it.isNotEmpty() }
            Button(
                onClick = {
                    onSubmit(
                        topic,
                        if (isScenario) "SCENARIO" else "MCQ",
                        prompt,
                        options,
                        correctIdx.coerceIn(0, (options.size - 1).coerceAtLeast(0)),
                        explanation,
                        reference
                    )
                },
                enabled = prompt.trim().length >= 8 && options.size >= 2,
                modifier = Modifier.testTag("submit_academy_question_button")
            ) {
                Text(if (initial != null) "Save Changes" else "Publish Live")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
