package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.NoorulBayanData
import com.example.data.NoorulLesson
import com.example.data.NoorulProgressState
import com.example.data.tr
import com.example.ui.components.InfoBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldGlassButton
import com.example.ui.theme.EmeraldMutedText
import com.example.ui.theme.QuranArabicFontFamily

fun LazyListScope.noorulBayanPathSection(
    progress: NoorulProgressState,
    showAlphabetChart: Boolean,
    onToggleAlphabetChart: () -> Unit,
    onStartLesson: (NoorulLesson) -> Unit,
    onSpeakPreview: (arabic: String, latin: String) -> Unit
) {
    val totalLessons = NoorulBayanData.units.sumOf { it.lessons.size }
    val completedCount = progress.completedLessonIds.count { id -> id != "quick_voice_drill" }.coerceAtMost(totalLessons)
    val overallProgress = if (totalLessons > 0) completedCount.toFloat() / totalLessons.toFloat() else 0f
    val dailyProgress = (progress.dailyXp.toFloat() / progress.dailyGoalXp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    // Hero Mastery & Daily Goal Card (Deep Emerald + Champagne Gold)
    item(key = "nb_hero_stats") {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = DeepEmeraldCard,
                contentColor = Color.White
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "نُورُ الْبَيَانِ",
                            fontFamily = QuranArabicFontFamily,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold
                        )
                        Text(
                            text = tr("Interactive Arabic & Qur'an Academy", "Académie interactive Arabe & Coran", "أكاديمية العربية والقرآن التفاعلية"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    InfoBadge(
                        label = tr("100% Offline", "100% Hors ligne", "دون إنترنت 100%"),
                        containerColor = ChampagneGold,
                        contentColor = ChampagneGoldInk
                    )
                }

                Text(
                    text = tr(
                        "Master all 28 Arabic letters, Harakaat, Tanween, Qalqalah, joining rules, Qur'anic words, and complete Ayat with hands-free voice validation.",
                        "Maîtrisez les 28 lettres arabes, Harakaat, Tanween, Qalqalah, la liaison, les mots coraniques et les versets complets avec validation vocale.",
                        "أتقن الحروف الهجائية الـ28 والحركات والتنوين والقلقلة ووصل الحروف وكلمات القرآن والآيات الكاملة مع التحقق الصوتي."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = EmeraldMutedText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NoorulStatBadge(Icons.Rounded.Star, "${progress.xp} XP", ChampagneGold, Modifier.weight(1f))
                    NoorulStatBadge(Icons.Rounded.LocalFireDepartment, tr("${progress.streak} Streak", "${progress.streak} Série", "سلسلة ${progress.streak}"), Color(0xFFFFB74D), Modifier.weight(1f))
                    NoorulStatBadge(Icons.Rounded.CheckCircle, "$completedCount/$totalLessons", Color(0xFF81C784), Modifier.weight(1f))
                }

                // Daily Goal Progress
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = tr("Daily Goal", "Objectif quotidien", "الهدف اليومي"),
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldMutedText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (progress.dailyXp >= progress.dailyGoalXp) {
                                tr(
                                    "${progress.dailyXp}/${progress.dailyGoalXp} XP · Goal reached!",
                                    "${progress.dailyXp}/${progress.dailyGoalXp} XP · Objectif atteint !",
                                    "${progress.dailyXp}/${progress.dailyGoalXp} XP · تحقق الهدف!"
                                )
                            } else {
                                tr(
                                    "${progress.dailyXp}/${progress.dailyGoalXp} XP today",
                                    "${progress.dailyXp}/${progress.dailyGoalXp} XP aujourd'hui",
                                    "${progress.dailyXp}/${progress.dailyGoalXp} XP اليوم"
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { dailyProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = ChampagneGold,
                        trackColor = EmeraldGlassButton
                    )
                }

                // Quick Voice Drill + 28-Letter Chart Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onStartLesson(NoorulBayanData.buildQuickVoiceDrill()) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = ChampagneGold,
                            contentColor = ChampagneGoldInk
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("nb_quick_voice_drill_button")
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Voice Drill", "Exercice vocal", "تدريب صوتي"), fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    FilledTonalButton(
                        onClick = onToggleAlphabetChart,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = EmeraldGlassButton,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("nb_toggle_alphabet_chart_button")
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (showAlphabetChart) tr("Hide Chart", "Masquer", "إخفاء الجدول")
                            else tr("28 Letters", "28 Lettres", "28 حرفاً"),
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = tr(
                        "Overall Course Mastery: ${(overallProgress * 100).toInt()}%",
                        "Maîtrise globale : ${(overallProgress * 100).toInt()}%",
                        "إتقان الدورة الكلي: ${(overallProgress * 100).toInt()}%"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldMutedText
                )
            }
        }
    }

    if (showAlphabetChart) {
        item(key = "nb_alphabet_chart") {
            AlphabetChartCard(onSpeak = onSpeakPreview)
        }
    }

    // Learning Path Units 1..5 with Unit Mastery Indicators
    NoorulBayanData.units.forEach { unit ->
        val unitDone = unit.lessons.count { it.id in progress.completedLessonIds }
        val unitMastered = unitDone == unit.lessons.size && unit.lessons.isNotEmpty()

        item(key = "nb_unit_${unit.id}") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (unitMastered) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                },
                border = BorderStroke(
                    1.dp,
                    if (unitMastered) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${tr("UNIT", "UNITÉ", "الوحدة")} ${unit.number} · ${unit.title.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (unitMastered) {
                                    InfoBadge(
                                        label = tr("Mastered", "Maîtrisé", "متقن"),
                                        containerColor = ChampagneGold,
                                        contentColor = ChampagneGoldInk
                                    )
                                }
                            }
                            Text(
                                text = unit.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = unit.arabicTitle,
                            fontFamily = QuranArabicFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { if (unit.lessons.isNotEmpty()) unitDone.toFloat() / unit.lessons.size.toFloat() else 0f },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp),
                            color = if (unitMastered) ChampagneGoldInk else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$unitDone/${unit.lessons.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        items(unit.lessons, key = { it.id }) { lesson ->
            val isCompleted = lesson.id in progress.completedLessonIds
            Surface(
                onClick = { onStartLesson(lesson) },
                shape = RoundedCornerShape(20.dp),
                color = if (isCompleted) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (isCompleted) 1.5.dp else 1.dp,
                    color = if (isCompleted) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nb_lesson_card_${lesson.id}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(
                                color = if (isCompleted) ChampagneGold else DeepEmeraldCard,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Completed",
                                tint = ChampagneGoldInk,
                                modifier = Modifier.size(26.dp)
                            )
                        } else {
                            Text(
                                text = "${unit.number}.${lesson.numberInUnit}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGold
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = lesson.arabicPreview,
                            fontFamily = QuranArabicFontFamily,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = tr(
                                "${lesson.subtitle} · ${lesson.challenges.size} exercises · +${lesson.xpReward} XP",
                                "${lesson.subtitle} · ${lesson.challenges.size} exercices · +${lesson.xpReward} XP",
                                "${lesson.subtitle} · ${lesson.challenges.size} تمرين · +${lesson.xpReward} XP"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isCompleted) MaterialTheme.colorScheme.primaryContainer else ChampagneGold
                    ) {
                        Text(
                            text = if (isCompleted) tr("Practice", "Réviser", "مراجعة") else tr("Start", "Commencer", "ابدأ"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isCompleted) MaterialTheme.colorScheme.onPrimaryContainer else ChampagneGoldInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun NoorulStatBadge(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = EmeraldGlassButton,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlphabetChartCard(
    onSpeak: (arabic: String, latin: String) -> Unit
) {
    var selectedLetter by remember { mutableStateOf(NoorulBayanData.alphabet.first()) }
    var filterMode by remember { mutableIntStateOf(0) } // 0 = All (28), 1 = Heavy (Tafkheem), 2 = Non-Joining (6)

    val displayedLetters = remember(filterMode) {
        when (filterMode) {
            1 -> NoorulBayanData.alphabet.filter { it.isHeavy }
            2 -> NoorulBayanData.alphabet.filter { !it.connectsLeft }
            else -> NoorulBayanData.alphabet
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = tr(
                    "28 Arabic Letters · Sounds, Forms & Qur'an Examples",
                    "28 Lettres arabes · Sons, Formes & Exemples du Coran",
                    "الحروف العربية الـ28 · الأصوات والأشكال وأمثلة القرآن"
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            // Filter Pills
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filterMode == 0,
                    onClick = { filterMode = 0 },
                    label = { Text(tr("All 28 Letters", "Toutes (28)", "الكل (28)")) }
                )
                FilterChip(
                    selected = filterMode == 1,
                    onClick = { filterMode = 1 },
                    label = { Text(tr("Heavy (Tafkheem)", "Emphatiques (Tafkheem)", "المفخمة")) }
                )
                FilterChip(
                    selected = filterMode == 2,
                    onClick = { filterMode = 2 },
                    label = { Text(tr("Non-Joining (6)", "Non-liantes (6)", "غير متصلة (6)")) }
                )
            }

            // Deep Inspector Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = DeepEmeraldCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${selectedLetter.englishName} · ${selectedLetter.arabicName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                if (selectedLetter.isHeavy) {
                                    InfoBadge(
                                        label = tr("Heavy", "Emphatique", "مفخم"),
                                        containerColor = ChampagneGold,
                                        contentColor = ChampagneGoldInk
                                    )
                                }
                            }
                            Text(
                                text = "${tr("Sound", "Son", "الصوت")}: ${selectedLetter.phonetic}" +
                                    if (!selectedLetter.connectsLeft) " · ${tr("Does not join left", "Ne se lie pas à gauche", "لا يتصل بما بعده")}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                        FilledTonalButton(
                            onClick = { onSpeak(selectedLetter.arabicName, selectedLetter.englishName) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = ChampagneGold,
                                contentColor = ChampagneGoldInk
                            )
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Hear", "Écouter", "استمع"))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormBox(tr("Isolated", "Isolé", "منفصل"), selectedLetter.letter, Modifier.weight(1f))
                        FormBox(tr("Initial", "Initial", "أول الكلمة"), selectedLetter.initialForm, Modifier.weight(1f))
                        FormBox(tr("Medial", "Médian", "وسط الكلمة"), selectedLetter.medialForm, Modifier.weight(1f))
                        FormBox(tr("Final", "Final", "آخر الكلمة"), selectedLetter.finalForm, Modifier.weight(1f))
                    }

                    if (selectedLetter.exampleWord.isNotBlank()) {
                        Surface(
                            onClick = { onSpeak(selectedLetter.exampleWord, selectedLetter.exampleTranslit) },
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldGlassButton,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${tr("Qur'an Example", "Exemple du Coran", "مثال قرآني")}: ${selectedLetter.exampleTranslit} (${selectedLetter.exampleMeaning})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldMutedText
                                    )
                                    Text(
                                        text = tr("Tap to hear word", "Touchez pour écouter", "اضغط لسماع الكلمة"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = ChampagneGold
                                    )
                                }
                                Text(
                                    text = selectedLetter.exampleWord,
                                    fontFamily = QuranArabicFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGold
                                )
                            }
                        }
                    }

                    Text(
                        text = "${tr("Makhraj", "Makhraj", "المخرج")}: ${selectedLetter.makhraj}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldMutedText
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                displayedLetters.forEach { info ->
                    val isSelected = selectedLetter.id == info.id
                    Surface(
                        onClick = {
                            selectedLetter = info
                            onSpeak(info.arabicName, info.englishName)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) ChampagneGold else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) ChampagneGoldInk else if (info.isHeavy) MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .size(width = 56.dp, height = 56.dp)
                            .testTag("nb_chart_letter_${info.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = info.letter,
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) ChampagneGoldInk else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = info.englishName.take(5),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = if (isSelected) ChampagneGoldInk else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormBox(label: String, glyph: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = EmeraldGlassButton,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = glyph,
                fontFamily = QuranArabicFontFamily,
                fontSize = 24.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = EmeraldMutedText
            )
        }
    }
}
