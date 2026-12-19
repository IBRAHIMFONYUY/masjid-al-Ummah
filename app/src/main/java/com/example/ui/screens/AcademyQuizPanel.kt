package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AcademyProgress
import com.example.data.AcademyQuestion
import com.example.data.AcademyTopic
import com.example.data.tr
import com.example.ui.components.AdminLifecycleMenu
import com.example.ui.components.InfoBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldGlassButton
import com.example.ui.theme.EmeraldMutedText

fun LazyListScope.academyQuizSection(
    questions: List<AcademyQuestion>,
    progressList: List<AcademyProgress>,
    selectedTopic: AcademyTopic?,
    onSelectTopic: (AcademyTopic?) -> Unit,
    currentIndex: Int,
    selectedOptionIndex: Int?,
    sessionStreak: Int = 0,
    isGeneratingAi: Boolean,
    aiError: String?,
    isAdmin: Boolean,
    canDelete: Boolean = isAdmin,
    onSelectAnswer: (AcademyQuestion, Int) -> Unit,
    onPreviousQuestion: () -> Unit = {},
    onNextQuestion: () -> Unit,
    onShuffleDeck: () -> Unit = {},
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
    val progressByTopic = progressList.associateBy { it.topic }

    // Emerald & Champagne Gold Scoreboard with Streak + Topic Mastery
    item {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = DeepEmeraldCard,
                contentColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = tr("MY ACADEMY PROGRESS", "MA PROGRESSION ACADÉMIE", "تقدمي في الأكاديمية"),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "$totalXp XP",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            if (sessionStreak > 0) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ChampagneGold
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = ChampagneGoldInk,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = tr("$sessionStreak streak", "$sessionStreak suite", "سلسلة $sessionStreak"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGoldInk,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = tr(
                                "$totalCorrect/$totalAnswered correct · $accuracy% accuracy · ${questions.size} prompts",
                                "$totalCorrect/$totalAnswered exact · $accuracy% précision · ${questions.size} questions",
                                "$totalCorrect/$totalAnswered صحيح · الدقة $accuracy% · ${questions.size} سؤال"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldMutedText
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AcademyTopic.entries.forEach { topic ->
                        val topicProg = progressByTopic[topic.name]
                        val topicCorrect = topicProg?.correctCount ?: 0L
                        val topicAnswered = topicProg?.answeredCount ?: 0L
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldGlassButton
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = topic.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldMutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (topicAnswered > 0L) "$topicCorrect/$topicAnswered" else tr("Ready", "Prêt", "جاهز"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChampagneGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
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
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                label = { Text(tr("All (${questions.size})", "Tout (${questions.size})", "الكل (${questions.size})")) }
            )
            AcademyTopic.entries.forEach { topic ->
                FilterChip(
                    selected = selectedTopic == topic,
                    onClick = { onSelectTopic(topic) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    label = { Text(topic.label) }
                )
            }
        }
    }

    // Action Bar: AI Question Generator + Shuffle Deck + Admin Publish
    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = onGenerateAiQuestion,
                enabled = !isGeneratingAi,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("generate_ai_quiz_button")
            ) {
                if (isGeneratingAi) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    if (isGeneratingAi) tr("Generating...", "Génération...", "جارٍ التوليد...")
                    else tr("New AI Question", "Question IA", "سؤال ذكي جديد"),
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = onShuffleDeck,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("shuffle_academy_deck_button")
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = tr("Shuffle questions", "Mélanger", "خلط الأسئلة"), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(tr("Shuffle", "Mélanger", "خلط"))
            }
            if (isAdmin) {
                Button(
                    onClick = onOpenAddQuestion,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ChampagneGoldInk
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("admin_add_academy_question_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Publish", "Publier", "نشر"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (aiError != null) {
        item {
            AppCheckAwareErrorCard(message = aiError)
        }
    }

    if (questions.isNotEmpty()) {
        val safeIdx = currentIndex.mod(questions.size)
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            InfoBadge(
                                label = topicLabel,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            InfoBadge(
                                label = if (q.questionType == "SCENARIO") tr("Scenario", "Scénario", "موقف") else tr("MCQ", "QCM", "اختيار"),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (q.status == "ARCHIVED") {
                                InfoBadge(
                                    label = tr("Archived", "Archivé", "مؤرشف"),
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${safeIdx + 1}/${questions.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            if (isAdmin && q.id.isNotBlank() && q.authorId.isNotBlank()) {
                                AdminLifecycleMenu(
                                    tagPrefix = "acad_${q.id}",
                                    status = q.status,
                                    supportsCloseToggle = false,
                                    canDelete = canDelete,
                                    onEdit = { onEditQuestion(q) },
                                    onToggleArchive = { onToggleArchiveQuestion(q) },
                                    onDelete = { onDeleteQuestion(q) }
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (safeIdx + 1).toFloat() / questions.size.toFloat() },
                        modifier = Modifier.fillMaxWidth().height(5.dp),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )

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
                            !answered -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f)
                            isCorrectOpt -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                            isSelected -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.68f)
                            else -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f)
                        }

                        Surface(
                            onClick = { if (!answered) onSelectAnswer(q, optIdx) },
                            shape = MaterialTheme.shapes.medium,
                            color = bgColor,
                            border = BorderStroke(if (answered && (isCorrectOpt || isSelected)) 2.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("academy_option_$optIdx")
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
                                    color = if (answered && isCorrectOpt) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.secondary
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

                    AnimatedVisibility(visible = answered) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (selectedOptionIndex?.toLong() == q.correctIndex) {
                                        tr("MashaAllah! Correct · +25 XP", "MashaAllah ! Correct · +25 XP", "ما شاء الله! إجابة صحيحة · +25 XP")
                                    } else {
                                        tr("Keep Learning · +5 XP", "Continuez d'apprendre · +5 XP", "واصل التعلم · +5 XP")
                                    },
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
                                        text = "${tr("Source", "Source", "المصدر")}: ${q.reference}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPreviousQuestion,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("previous_academy_question_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr("Previous", "Précédent", "السابق"))
                        }
                        Button(
                            onClick = onNextQuestion,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (answered) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 48.dp)
                                .testTag("next_academy_question_button")
                        ) {
                            Text(
                                if (answered) tr("Next Question", "Question suivante", "السؤال التالي")
                                else tr("Skip", "Passer", "تخطي")
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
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
                if (initial != null) tr("Edit Academy Question", "Modifier la question", "تعديل السؤال")
                else tr("Publish Academy Question", "Publier une question", "نشر سؤال للأكاديمية"),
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
                OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text(tr("Question / Scenario Prompt", "Question / Scénario", "السؤال أو الموقف")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text(tr("Option A", "Option A", "الخيار أ")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text(tr("Option B", "Option B", "الخيار ب")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text(tr("Option C (optional)", "Option C (optionnel)", "الخيار ج (اختياري)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text(tr("Option D (optional)", "Option D (optionnel)", "الخيار د (اختياري)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0..3).forEach { i ->
                        FilterChip(selected = correctIdx == i, onClick = { correctIdx = i }, label = { Text("${'A' + i}") })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text(tr("Explanation", "Explication", "الشرح")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reference, onValueChange = { reference = it }, label = { Text(tr("Source (e.g. Sahih al-Bukhari)", "Source (ex. Sahih al-Bukhari)", "المصدر (مثال: صحيح البخاري)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
                Text(if (initial != null) tr("Save Changes", "Enregistrer", "حفظ التغييرات") else tr("Publish Live", "Publier en direct", "نشر مباشر"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}
