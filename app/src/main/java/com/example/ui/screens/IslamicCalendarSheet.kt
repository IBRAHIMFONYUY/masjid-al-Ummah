package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AttendanceCategory
import com.example.data.IslamicCalendarDay
import com.example.data.IslamicCalendarHelper
import com.example.data.LocalAppLanguage
import com.example.data.MosqueEvent
import com.example.data.QrCodeGenerator
import com.example.data.UiState
import com.example.data.tr
import com.example.ui.MasjidViewModel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.DeepEmeraldRich
import com.example.ui.theme.EmeraldMutedText
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicCalendarSheet(
    viewModel: MasjidViewModel,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val profileState by viewModel.memberProfileState.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()

    val now = remember { Calendar.getInstance() }
    var displayedYear by remember { mutableIntStateOf(now.get(Calendar.YEAR)) }
    var displayedMonth by remember { mutableIntStateOf(now.get(Calendar.MONTH)) }

    val monthDays = remember(displayedYear, displayedMonth) {
        IslamicCalendarHelper.buildMonthDays(displayedYear, displayedMonth)
    }
    var selectedDateKey by remember { mutableStateOf(IslamicCalendarHelper.todayDateKey()) }
    val selectedDay = monthDays.firstOrNull { it.dateKey == selectedDateKey }
        ?: monthDays.firstOrNull { it.isToday }
        ?: monthDays.firstOrNull { it.isInCurrentMonth }

    val events = (eventsState as? UiState.Success)?.data.orEmpty().filter { it.status != "ARCHIVED" }
    val memberProfile = (profileState as? UiState.Success)?.data
    val memberName = memberProfile?.displayName?.ifBlank { "Member" } ?: "Member"
    val memberUid = memberProfile?.userId?.ifBlank { viewModel.currentUserId } ?: viewModel.currentUserId
    val checkedInTitles = (attendanceState as? UiState.Success)?.data?.map { it.activityTitle }?.toSet().orEmpty()

    var qrEventTarget by remember { mutableStateOf<MosqueEvent?>(null) }
    var showVolunteerPass by remember { mutableStateOf(false) }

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
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Islamic Calendar", "Calendrier Islamique", "التقويم الهجري"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            "Hijri dates, events & QR check-in",
                            "Dates hégiriennes, événements & QR",
                            "التواريخ الهجرية والفعاليات وبطاقة QR"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_calendar_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = tr("Close", "Fermer", "إغلاق"))
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "calendar_card") {
                    ElevatedCard(shape = RoundedCornerShape(22.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = {
                                        if (displayedMonth == 0) {
                                            displayedMonth = 11
                                            displayedYear -= 1
                                        } else displayedMonth -= 1
                                    },
                                    modifier = Modifier.testTag("calendar_prev_month")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                        contentDescription = tr("Previous month", "Mois précédent", "الشهر السابق")
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = IslamicCalendarHelper.monthTitle(
                                            displayedYear, displayedMonth, appLanguage.resolveLocale()
                                        ),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = IslamicCalendarHelper.hijriSpanLabel(monthDays, appLanguage.resolveEffective().code),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (displayedMonth == 11) {
                                            displayedMonth = 0
                                            displayedYear += 1
                                        } else displayedMonth += 1
                                    },
                                    modifier = Modifier.testTag("calendar_next_month")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = tr("Next month", "Mois suivant", "الشهر التالي")
                                    )
                                }
                            }

                            val weekdays = listOf(
                                tr("Sun", "Dim", "أحد"),
                                tr("Mon", "Lun", "إثنين"),
                                tr("Tue", "Mar", "ثلاثاء"),
                                tr("Wed", "Mer", "أربعاء"),
                                tr("Thu", "Jeu", "خميس"),
                                tr("Fri", "Ven", "جمعة"),
                                tr("Sat", "Sam", "سبت")
                            )
                            Row(modifier = Modifier.fillMaxWidth()) {
                                weekdays.forEachIndexed { idx, label ->
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        color = if (idx == 5) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            monthDays.chunked(7).forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    week.forEach { day ->
                                        CalendarDayCell(
                                            day = day,
                                            isSelected = day.dateKey == selectedDay?.dateKey,
                                            onClick = { selectedDateKey = day.dateKey },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
                            ) {
                                LegendDot(MaterialTheme.colorScheme.primary, tr("Today", "Aujourd'hui", "اليوم"))
                                LegendDot(ChampagneGold, tr("Special / Eid", "Fête / Ramadan", "مناسبة إسلامية"))
                                LegendDot(MaterialTheme.colorScheme.tertiary, tr("White Days", "Jours blancs", "الأيام البيض"))
                            }
                        }
                    }
                }

                selectedDay?.let { day ->
                    item(key = "selected_day_detail") {
                        val occasion = when (appLanguage.resolveEffective().code) {
                            "fr" -> day.specialEventFr
                            "ar" -> day.specialEventAr
                            else -> day.specialEventEn
                        }
                        val hName = when (appLanguage.resolveEffective().code) {
                            "fr" -> day.hijriMonthNameFr
                            "ar" -> day.hijriMonthNameAr
                            else -> day.hijriMonthNameEn
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.linearGradient(listOf(DeepEmeraldCard, DeepEmeraldRich)))
                                    .padding(16.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${day.hijriDay} $hName ${day.hijriYear} AH",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = ChampagneGold
                                            )
                                            Text(
                                                text = day.dateKey + if (day.isFriday) " · ${tr("Jumu'ah", "Jumu'ah", "يوم الجمعة")}" else "",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = EmeraldMutedText
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { showVolunteerPass = true },
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneGold),
                                            modifier = Modifier.testTag("open_volunteer_qr_pass")
                                        ) {
                                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(tr("My QR Pass", "Mon Pass QR", "بطاقة QR"))
                                        }
                                    }
                                    if (occasion != null) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = ChampagneGold.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = occasion,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ChampagneGold,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    } else if (day.isWhiteDay) {
                                        Text(
                                            text = tr(
                                                "Sunnah White Day — recommended voluntary fast (13th–15th Hijri).",
                                                "Jour blanc Sounna — jeûne surérogatoire recommandé.",
                                                "من الأيام البيض — يُستحب صيامه."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = EmeraldMutedText
                                        )
                                    }
                                    if (occasion != null || day.isFriday) {
                                        TextButton(
                                            onClick = {
                                                IslamicCalendarHelper.launchAddToCalendar(
                                                    context = context,
                                                    title = occasion ?: "Jumu'ah Prayer · Masjidul Umar",
                                                    description = "${day.hijriDay} $hName ${day.hijriYear} AH",
                                                    location = "Masjidul Umar",
                                                    startMillis = day.timeMillis
                                                )
                                            },
                                            colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                                        ) {
                                            Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(tr("Add to Phone Calendar", "Ajouter à l'agenda", "إضافة إلى التقويم"))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "mosque_events_header") {
                    Text(
                        text = tr("Upcoming Mosque Events", "Événements à venir", "فعاليات المسجد القادمة"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (events.isEmpty()) {
                    item(key = "no_events_card") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = tr(
                                    "No active mosque events posted yet. Check back for Jumu'ah programs and Ramadan gatherings.",
                                    "Aucun événement actif publié pour le moment.",
                                    "لا توجد فعاليات منشورة حاليًا."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(events, key = { it.id }) { event ->
                        val isCheckedIn = checkedInTitles.contains(event.title)
                        ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = event.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                            Text(
                                                text = listOf(event.dateLabel, event.timeLabel).filter { it.isNotBlank() }.joinToString(" · "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (event.location.isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                                Text(
                                                    text = event.location,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (isCheckedIn) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = tr("Checked in", "Présent", "تم التسجيل"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (event.description.isNotBlank()) {
                                    Text(
                                        text = event.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            IslamicCalendarHelper.launchAddToCalendar(
                                                context = context,
                                                title = event.title,
                                                description = event.description,
                                                location = event.location,
                                                startMillis = IslamicCalendarHelper.parseEventDateMillis(event.dateLabel)
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.EventAvailable, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(tr("Calendar", "Agenda", "التقويم"), maxLines = 1)
                                    }
                                    Button(
                                        onClick = { qrEventTarget = event },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            if (isCheckedIn) tr("View Pass", "Voir Pass", "عرض البطاقة")
                                            else tr("QR Check-In", "Check-in QR", "حضور QR"),
                                            maxLines = 1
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

    qrEventTarget?.let { event ->
        QrCheckInDialog(
            title = event.title,
            subtitle = listOf(event.dateLabel, event.location).filter { it.isNotBlank() }.joinToString(" · "),
            qrPayload = "MASJIDUMAR|EVENT|${event.id}|$memberUid|$memberName",
            memberName = memberName,
            alreadyCheckedIn = checkedInTitles.contains(event.title),
            onConfirmCheckIn = {
                viewModel.logAttendance(
                    activityTitle = event.title,
                    category = AttendanceCategory.VOLUNTEER,
                    notes = "QR Pass check-in · ${event.dateLabel}"
                )
                qrEventTarget = null
            },
            onDismiss = { qrEventTarget = null }
        )
    }

    if (showVolunteerPass) {
        QrCheckInDialog(
            title = tr("Member & Volunteer QR Pass", "Pass QR Membre & Bénévole", "بطاقة QR للعضو والمتطوع"),
            subtitle = tr("Present this pass to the Masjid coordinator", "Présentez ce pass au coordinateur", "اعرض هذه البطاقة لمنسق المسجد"),
            qrPayload = "MASJIDUMAR|MEMBER|$memberUid|$memberName",
            memberName = memberName,
            alreadyCheckedIn = false,
            onConfirmCheckIn = {
                viewModel.logAttendance(
                    activityTitle = "Mosque Volunteer Shift · ${IslamicCalendarHelper.todayDateKey()}",
                    category = AttendanceCategory.VOLUNTEER,
                    notes = "Self QR volunteer check-in"
                )
                showVolunteerPass = false
            },
            onDismiss = { showVolunteerPass = false }
        )
    }
}

@Composable
private fun CalendarDayCell(
    day: IslamicCalendarDay,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isSelected -> DeepEmeraldCard
        day.isToday -> MaterialTheme.colorScheme.primaryContainer
        day.isMajorHoliday -> ChampagneGold.copy(alpha = 0.25f)
        else -> Color.Transparent
    }
    val fg = when {
        isSelected -> Color.White
        !day.isInCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        day.isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .aspectRatio(0.92f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .then(
                if (day.isToday && !isSelected) Modifier.border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (day.isToday || isSelected || day.isFriday) FontWeight.Bold else FontWeight.Normal,
                color = fg
            )
            Text(
                text = day.hijriDay.toString(),
                fontSize = 9.sp,
                color = if (isSelected) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = if (day.isInCurrentMonth) 0.8f else 0.3f
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            if (day.specialEventEn != null || day.isWhiteDay) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            if (day.specialEventEn != null) ChampagneGold
                            else MaterialTheme.colorScheme.tertiary
                        )
                )
            } else {
                Spacer(modifier = Modifier.height(5.dp))
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun QrCheckInDialog(
    title: String,
    subtitle: String,
    qrPayload: String,
    memberName: String,
    alreadyCheckedIn: Boolean,
    onConfirmCheckIn: () -> Unit,
    onDismiss: () -> Unit
) {
    val bitmap = remember(qrPayload) {
        QrCodeGenerator.generateBitmap(qrPayload, sizePx = 560)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                if (bitmap != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        tonalElevation = 2.dp
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = tr("Check-in QR code", "Code QR d'arrivée", "رمز QR لتسجيل الحضور"),
                            modifier = Modifier
                                .padding(12.dp)
                                .size(200.dp)
                        )
                    }
                }
                Text(
                    text = memberName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (alreadyCheckedIn) {
                    Text(
                        text = tr("Already checked in", "Déjà enregistré", "تم تسجيل حضورك مسبقًا"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            if (!alreadyCheckedIn) {
                Button(
                    onClick = onConfirmCheckIn,
                    modifier = Modifier.testTag("confirm_qr_checkin_button")
                ) {
                    Text(tr("Confirm Check-In", "Confirmer présence", "تأكيد الحضور"))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Close", "Fermer", "إغلاق"))
            }
        }
    )
}
