package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AdhkarDawahData
import com.example.data.DhikrItem
import com.example.data.AdhkarPeriod
import com.example.data.tr
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldGlassButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdhkarDawahDialog(
    adhkarAlertsEnabled: Boolean,
    dawahAlertsEnabled: Boolean,
    onToggleAdhkarAlerts: (Boolean) -> Unit,
    onToggleDawahAlerts: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    var selectedPeriod by remember { mutableStateOf(AdhkarPeriod.MORNING) }
    val counts = remember { mutableStateMapOf<String, Int>() }
    var dawahIndex by remember {
        val initial = AdhkarDawahData.dailyDawahReminders.indexOf(AdhkarDawahData.dawahReminderForToday())
            .coerceAtLeast(0)
        mutableIntStateOf(initial)
    }

    val filteredAdhkar = remember(selectedPeriod) {
        AdhkarDawahData.adhkarItems.filter { it.period == selectedPeriod }
    }
    val currentDawah = AdhkarDawahData.dailyDawahReminders[dawahIndex]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = tr("Daily Adhkar & Da'wah", "Adhkar & Da'wah quotidiens", "الأذكار والدعوة اليومية"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tr("Works offline · Scheduled reminders & Tasbih", "Hors ligne · Rappels programmés et Tasbih", "يعمل دون إنترنت · تذكيرات مجدولة وتسبيح"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("adhkar_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = tr("Close Adhkar", "Fermer", "إغلاق الأذكار"))
                        }
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepEmeraldCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ChampagneGold
                                ) {
                                    Text(
                                        text = tr("TODAY'S DA'WAH", "DA'WAH DU JOUR", "دعوة اليوم"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGoldInk,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                val shareDawahTitle = tr("Share Da'wah", "Partager le rappel", "مشاركة التذكير")
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            dawahIndex = (dawahIndex + 1) % AdhkarDawahData.dailyDawahReminders.size
                                        },
                                        modifier = Modifier.testTag("next_dawah_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Refresh,
                                            contentDescription = tr("Next Da'wah reminder", "Rappel suivant", "التذكير التالي"),
                                            tint = Color.White
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val shareText = "${currentDawah.title}\n\n${currentDawah.body}\n— ${currentDawah.source}\n\nShared via Masjidul Umar"
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                                type = "text/plain"
                                            }
                                            runCatching { context.startActivity(Intent.createChooser(sendIntent, shareDawahTitle)) }
                                        },
                                        modifier = Modifier.testTag("share_dawah_button")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Share,
                                            contentDescription = shareDawahTitle,
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                            Text(
                                text = currentDawah.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = currentDawah.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldGlassButton
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = currentDawah.source,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = tr("Offline Daily Reminder Alarms", "Alarmes quotidiennes hors ligne", "منبهات التذكير اليومي دون إنترنت"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Morning & Evening Adhkar", "Adhkar du matin et du soir", "أذكار الصباح والمساء"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(tr("6:15 AM & 5:30 PM daily", "06h15 & 17h30 chaque jour", "6:15 صباحاً و 5:30 مساءً يومياً"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = adhkarAlertsEnabled,
                                    onCheckedChange = onToggleAdhkarAlerts,
                                    modifier = Modifier.testTag("sheet_adhkar_alert_switch")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Daily Da'wah Reminder", "Rappel Da'wah quotidien", "تذكير الدعوة اليومي"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text(tr("12:45 PM daily offline inspiration", "12h45 inspiration hors ligne", "12:45 ظهراً يومياً دون إنترنت"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = dawahAlertsEnabled,
                                    onCheckedChange = onToggleDawahAlerts,
                                    modifier = Modifier.testTag("sheet_dawah_alert_switch")
                                )
                            }
                        }
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AdhkarPeriod.entries) { period ->
                            val periodLabel = when (period) {
                                AdhkarPeriod.MORNING -> tr("Morning", "Matin", "الصباح")
                                AdhkarPeriod.EVENING -> tr("Evening", "Soir", "المساء")
                                AdhkarPeriod.AFTER_SALAH -> tr("After Salah", "Après la prière", "بعد الصلاة")
                                AdhkarPeriod.SLEEP -> tr("Before Sleep", "Avant de dormir", "قبل النوم")
                            }
                            FilterChip(
                                selected = selectedPeriod == period,
                                onClick = { selectedPeriod = period },
                                label = { Text(periodLabel) },
                                modifier = Modifier.testTag("adhkar_period_${period.name.lowercase()}")
                            )
                        }
                    }
                }

                items(filteredAdhkar, key = { it.id }) { item ->
                    val currentCount = counts[item.id] ?: 0
                    AdhkarTasbihCard(
                        item = item,
                        currentCount = currentCount,
                        onTapCount = {
                            val next = if (currentCount >= item.targetCount) 0 else currentCount + 1
                            counts[item.id] = next
                        },
                        onReset = { counts[item.id] = 0 }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdhkarTasbihCard(
    item: DhikrItem,
    currentCount: Int,
    onTapCount: () -> Unit,
    onReset: () -> Unit
) {
    val completed = currentCount >= item.targetCount
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (completed) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = "$currentCount / ${item.targetCount}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (completed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = item.arabic,
                style = MaterialTheme.typography.titleLarge.copy(lineHeight = 32.sp),
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = item.transliteration,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = item.translation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = item.reference,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { (currentCount.toFloat() / item.targetCount.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onTapCount,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (completed) MaterialTheme.colorScheme.primary else DeepEmeraldCard
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tasbih_count_${item.id}")
                ) {
                    Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (completed) tr("Completed · Reset", "Terminé · Réinitialiser", "اكتمل · إعادة")
                        else tr("Count Dhikr", "Compter", "تسبيح")
                    )
                }
                if (currentCount > 0) {
                    OutlinedButton(onClick = onReset) {
                        Text(tr("Reset", "Réinitialiser", "إعادة"))
                    }
                }
            }
        }
    }
}
