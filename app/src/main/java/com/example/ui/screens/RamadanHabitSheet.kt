package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.FastingLog
import com.example.data.FastingStatus
import com.example.data.HabitLog
import com.example.data.IslamicCalendarHelper
import com.example.data.LivePrayerData
import com.example.data.LocalAppLanguage
import com.example.data.UiState
import com.example.data.tr
import com.example.data.trText
import com.example.ui.MasjidViewModel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.DeepEmeraldRich
import com.example.ui.theme.EmeraldMutedText
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val XP_QURAN = 15L
private const val XP_HIFZ = 20L
private const val XP_PRAYERS = 15L
private const val XP_ADHKAR = 10L
private const val DAILY_MAX_XP = XP_QURAN + XP_HIFZ + XP_PRAYERS + XP_ADHKAR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RamadanHabitSheet(
    viewModel: MasjidViewModel,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val appLanguage = LocalAppLanguage.current
    val livePrayerData by viewModel.livePrayerData.collectAsStateWithLifecycle()
    val fastingState by viewModel.fastingLogsState.collectAsStateWithLifecycle()
    val habitState by viewModel.habitLogsState.collectAsStateWithLifecycle()
    val academyProgressState by viewModel.academyProgressState.collectAsStateWithLifecycle()

    val todayKey = remember { IslamicCalendarHelper.todayDateKey() }
    val past14Keys = remember { IslamicCalendarHelper.pastDateKeys(14) }
    val fastingLogs = (fastingState as? UiState.Success)?.data.orEmpty()
    val habitLogs = (habitState as? UiState.Success)?.data.orEmpty()
    val fastingMap = remember(fastingLogs) { fastingLogs.associateBy { it.dateKey } }
    val habitMap = remember(habitLogs) { habitLogs.associateBy { it.dateKey } }

    val totalAcademyXp = remember(academyProgressState) {
        (academyProgressState as? UiState.Success)?.data?.sumOf { it.xp } ?: 0L
    }
    val currentHabitStreak = remember(habitMap, todayKey) {
        computeStreak(past14Keys) { key -> (habitMap[key]?.xpEarned ?: 0L) > 0L }
    }

    val completedCount = fastingLogs.count { it.status == FastingStatus.COMPLETED.name }
    val qadaMissed = fastingLogs.count { it.status == FastingStatus.QADA.name }
    val qadaMadeUp = fastingLogs.count { it.status == FastingStatus.MADE_UP.name }
    val sunnahCount = fastingLogs.count { it.status == FastingStatus.SUNNAH.name }
    val qadaRemaining = (qadaMissed - qadaMadeUp).coerceAtLeast(0)

    val todayHabit = habitMap[todayKey] ?: HabitLog(dateKey = todayKey)
    var editingDateKey by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Ramadan & Habits", "Ramadan & Habitudes", "رمضان ومتابعة العبادات"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            "Suhoor/Iftar timer, fasting & XP streak",
                            "Suhoor/Iftar, jeûne & série XP",
                            "عداد السحور والإفطار والصيام وسلسلة النقاط"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_ramadan_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Close", "Fermer", "إغلاق"))
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "countdown_hero") {
                    SuhoorIftarCountdownCard(prayerData = livePrayerData)
                }

                item(key = "streak_xp_summary") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            value = "$currentHabitStreak ${tr("d", "j", "ي")}",
                            label = tr("Habit Streak", "Série", "سلسلة الإنجاز"),
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            icon = Icons.Rounded.Star,
                            value = "$totalAcademyXp XP",
                            label = tr("Academy XP", "XP Académie", "نقاط الأكاديمية"),
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            icon = Icons.Rounded.WbTwilight,
                            value = "$completedCount",
                            label = tr("Fasts Logged", "Jours jeûnés", "أيام الصيام"),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item(key = "daily_habits_card") {
                    ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr("Today's Worship Habits", "Habitudes du jour", "عبادات اليوم"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${todayHabit.xpEarned}/$DAILY_MAX_XP XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (todayHabit.xpEarned.toFloat() / DAILY_MAX_XP.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )

                            fun toggleHabit(
                                quranRead: Boolean = todayHabit.quranRead,
                                hifzDone: Boolean = todayHabit.hifzDone,
                                prayersDone: Boolean = todayHabit.prayersDone,
                                adhkarDone: Boolean = todayHabit.adhkarDone
                            ) {
                                val nextXp = (if (quranRead) XP_QURAN else 0L) +
                                    (if (hifzDone) XP_HIFZ else 0L) +
                                    (if (prayersDone) XP_PRAYERS else 0L) +
                                    (if (adhkarDone) XP_ADHKAR else 0L)
                                val delta = nextXp - todayHabit.xpEarned
                                viewModel.updateDailyHabits(
                                    dateKey = todayKey,
                                    quranRead = quranRead,
                                    hifzDone = hifzDone,
                                    prayersDone = prayersDone,
                                    adhkarDone = adhkarDone,
                                    xpEarned = nextXp,
                                    xpDelta = delta
                                )
                            }

                            HabitToggleRow(
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                title = tr("Daily Qur'an Reading", "Lecture quotidienne du Coran", "قراءة الورد القرآني اليومي"),
                                subtitle = tr("At least 1 page or 20 ayahs", "Au moins 1 page ou 20 versets", "صفحة واحدة أو ٢٠ آية على الأقل"),
                                xp = XP_QURAN,
                                checked = todayHabit.quranRead,
                                testTag = "habit_quran_toggle",
                                onClick = { toggleHabit(quranRead = !todayHabit.quranRead) }
                            )
                            HabitToggleRow(
                                icon = Icons.Rounded.AutoAwesome,
                                title = tr("Memorization / Hifz Review", "Révision & Hifz", "الحفظ والمراجعة"),
                                subtitle = tr("New ayah or revision session", "Nouveau verset ou révision", "حفظ آية جديدة أو مراجعة"),
                                xp = XP_HIFZ,
                                checked = todayHabit.hifzDone,
                                testTag = "habit_hifz_toggle",
                                onClick = { toggleHabit(hifzDone = !todayHabit.hifzDone) }
                            )
                            HabitToggleRow(
                                icon = Icons.Rounded.SelfImprovement,
                                title = tr("5 Daily Prayers On Time", "5 prières à l'heure", "الصلوات الخمس في وقتها"),
                                subtitle = tr("Fajr, Dhuhr, Asr, Maghrib & Isha", "Fajr, Dhuhr, Asr, Maghrib & Isha", "الفجر والظهر والعصر والمغرب والعشاء"),
                                xp = XP_PRAYERS,
                                checked = todayHabit.prayersDone,
                                testTag = "habit_prayers_toggle",
                                onClick = { toggleHabit(prayersDone = !todayHabit.prayersDone) }
                            )
                            HabitToggleRow(
                                icon = Icons.Rounded.Bedtime,
                                title = tr("Morning & Evening Adhkar", "Adhkar matin & soir", "أذكار الصباح والمساء"),
                                subtitle = tr("Daily remembrance & du'a", "Invocations quotidiennes", "الأذكار والدعاء اليومي"),
                                xp = XP_ADHKAR,
                                checked = todayHabit.adhkarDone,
                                testTag = "habit_adhkar_toggle",
                                onClick = { toggleHabit(adhkarDone = !todayHabit.adhkarDone) }
                            )
                        }
                    }
                }

                item(key = "fasting_log_card") {
                    ElevatedCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = tr("Fasting & Qada Tracker", "Suivi du jeûne & Qada", "سجل الصيام والقضاء"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FastingStatChip(tr("Fasted", "Jeûné", "صائم"), completedCount, Color(0xFF1B7A56), Modifier.weight(1f))
                                FastingStatChip(tr("Qada Left", "Qada restant", "قضاء متبقي"), qadaRemaining, Color(0xFFB3261E), Modifier.weight(1f))
                                FastingStatChip(tr("Made Up", "Rattrapé", "تم قضاؤه"), qadaMadeUp, Color(0xFF9C721E), Modifier.weight(1f))
                                FastingStatChip(tr("Sunnah", "Sounna", "سنة"), sunnahCount, Color(0xFF1D6A54), Modifier.weight(1f))
                            }

                            val todayStatus = fastingMap[todayKey]?.let { FastingStatus.safeValueOf(it.status) }
                            Text(
                                text = tr("Log Today ($todayKey)", "Enregistrer aujourd'hui", "تسجيل اليوم"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(FastingStatus.entries) { st ->
                                    FilterChip(
                                        selected = todayStatus == st,
                                        onClick = {
                                            if (todayStatus == st) viewModel.deleteFastingLog(todayKey)
                                            else viewModel.upsertFastingLog(todayKey, st)
                                        },
                                        label = { Text(localizedFastingStatus(st, appLanguage)) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    )
                                }
                            }

                            Text(
                                text = tr("Last 14 Days (tap any day)", "14 derniers jours (appuyer)", "آخر ١٤ يومًا (اضغط للتعديل)"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(past14Keys) { key ->
                                    val entry = fastingMap[key]
                                    val status = entry?.let { FastingStatus.safeValueOf(it.status) }
                                    val pillColor = when (status) {
                                        FastingStatus.COMPLETED -> Color(0xFF1B7A56)
                                        FastingStatus.QADA -> Color(0xFFB3261E)
                                        FastingStatus.MADE_UP -> Color(0xFF9C721E)
                                        FastingStatus.SUNNAH -> Color(0xFF1D6A54)
                                        null -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    }
                                    Column(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(pillColor.copy(alpha = if (status != null) 0.16f else 0.7f))
                                            .border(
                                                width = if (key == todayKey) 1.5.dp else 0.dp,
                                                color = if (key == todayKey) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { editingDateKey = key }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = IslamicCalendarHelper.weekdayLetter(key, appLanguage.resolveLocale()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = key.takeLast(2),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(if (status != null) pillColor else Color.Transparent)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingDateKey?.let { dateKey ->
        val existing = fastingMap[dateKey]?.let { FastingStatus.safeValueOf(it.status) }
        AlertDialog(
            onDismissRequest = { editingDateKey = null },
            title = {
                Text(
                    tr("Log Fast · ", "Jeûne · ", "تسجيل الصيام · ") +
                        IslamicCalendarHelper.shortDayLabel(dateKey, appLanguage.resolveLocale())
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FastingStatus.entries.forEach { st ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (existing == st) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    viewModel.upsertFastingLog(dateKey, st)
                                    editingDateKey = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(localizedFastingStatus(st, appLanguage), fontWeight = FontWeight.SemiBold)
                                if (existing == st) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (existing != null) {
                    TextButton(
                        onClick = {
                            viewModel.deleteFastingLog(dateKey)
                            editingDateKey = null
                        }
                    ) {
                        Text(tr("Clear Day", "Effacer", "مسح اليوم"), color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { editingDateKey = null }) {
                    Text(tr("Close", "Fermer", "إغلاق"))
                }
            }
        )
    }
}

@Composable
private fun SuhoorIftarCountdownCard(prayerData: LivePrayerData) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val fajrStr = remember(prayerData.prayers) {
        prayerData.prayers.firstOrNull { it.name.contains("Fajr", ignoreCase = true) }?.adhanTime ?: "05:15 AM"
    }
    val maghribStr = remember(prayerData.prayers) {
        prayerData.prayers.firstOrNull { it.name.contains("Maghrib", ignoreCase = true) }?.adhanTime ?: "06:30 PM"
    }

    val timerInfo = remember(nowMs, fajrStr, maghribStr) {
        computeSuhoorIftarState(nowMs, fajrStr, maghribStr)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(DeepEmeraldCard, DeepEmeraldRich)))
                .border(1.dp, ChampagneGold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (timerInfo.isFastingWindow) {
                        tr("TIME UNTIL IFTAR", "TEMPS AVANT L'IFTAR", "الوقت المتبقي للإفطار")
                    } else {
                        tr("TIME UNTIL SUHOOR ENDS (FAJR)", "FIN DU SUHOOR (FAJR)", "الوقت المتبقي لنهاية السحور (الفجر)")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = timerInfo.formattedCountdown,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 1.5.sp
                )
                LinearProgressIndicator(
                    progress = { timerInfo.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = ChampagneGold,
                    trackColor = Color.White.copy(alpha = 0.18f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${tr("Suhoor / Fajr", "Suhoor / Fajr", "السحور / الفجر")}: $fajrStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMutedText
                    )
                    Text(
                        text = "${tr("Iftar / Maghrib", "Iftar / Maghrib", "الإفطار / المغرب")}: $maghribStr",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMutedText
                    )
                }
            }
        }
    }
}

private data class FastingTimerState(
    val isFastingWindow: Boolean,
    val formattedCountdown: String,
    val progress: Float
)

private fun computeSuhoorIftarState(nowMs: Long, fajrStr: String, maghribStr: String): FastingTimerState {
    val fajrToday = parseTodayTime(nowMs, fajrStr) ?: (nowMs + 3600_000L)
    val maghribToday = parseTodayTime(nowMs, maghribStr) ?: (nowMs + 12 * 3600_000L)
    return if (nowMs in fajrToday until maghribToday) {
        val total = (maghribToday - fajrToday).coerceAtLeast(1L)
        val remaining = (maghribToday - nowMs).coerceAtLeast(0L)
        val progress = ((nowMs - fajrToday).toFloat() / total.toFloat()).coerceIn(0f, 1f)
        FastingTimerState(true, formatHms(remaining), progress)
    } else {
        val nextFajr = if (nowMs >= maghribToday) fajrToday + 24 * 3600_000L else fajrToday
        val lastMaghrib = if (nowMs >= maghribToday) maghribToday else maghribToday - 24 * 3600_000L
        val total = (nextFajr - lastMaghrib).coerceAtLeast(1L)
        val remaining = (nextFajr - nowMs).coerceAtLeast(0L)
        val progress = ((nowMs - lastMaghrib).toFloat() / total.toFloat()).coerceIn(0f, 1f)
        FastingTimerState(false, formatHms(remaining), progress)
    }
}

private fun parseTodayTime(nowMs: Long, raw: String): Long? {
    val cleaned = raw.trim()
    val patterns = listOf("h:mm a", "hh:mm a", "HH:mm", "H:mm")
    for (p in patterns) {
        runCatching {
            val parsed = SimpleDateFormat(p, Locale.US).parse(cleaned) ?: return@runCatching
            val timeCal = Calendar.getInstance().apply { time = parsed }
            val result = Calendar.getInstance().apply {
                timeInMillis = nowMs
                set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return result.timeInMillis
        }
    }
    return null
}

private fun formatHms(ms: Long): String {
    val totalSec = ms / 1000L
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private fun computeStreak(keysDesc: List<String>, predicate: (String) -> Boolean): Int {
    var streak = 0
    for ((idx, key) in keysDesc.withIndex()) {
        if (predicate(key)) streak++
        else if (idx == 0) continue // allow today not finished yet
        else break
    }
    return streak
}

@Composable
private fun MetricTile(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HabitToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    xp: Long,
    checked: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (checked) ChampagneGold else MaterialTheme.colorScheme.surfaceContainerHighest
            ) {
                Text(
                    text = "+$xp XP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (checked) ChampagneGoldInk else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FastingStatChip(label: String, count: Int, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1, textAlign = TextAlign.Center)
        }
    }
}

private fun localizedFastingStatus(status: FastingStatus, lang: AppLanguage): String = when (status) {
    FastingStatus.COMPLETED -> trText(lang, "Fasted", "Jeûné", "صائم")
    FastingStatus.QADA -> trText(lang, "Qada", "Qada", "قضاء")
    FastingStatus.MADE_UP -> trText(lang, "Made Up", "Rattrapé", "تم قضاؤه")
    FastingStatus.SUNNAH -> trText(lang, "Sunnah", "Sounna", "سنة")
}
