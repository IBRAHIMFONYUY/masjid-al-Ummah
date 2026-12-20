package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AdhkarDawahData
import com.example.data.Announcement
import com.example.data.AnnouncementCategory
import com.example.data.EventCategory
import com.example.data.LivePrayerData
import com.example.data.LocalAppLanguage
import com.example.data.LocationHelper
import com.example.data.MemberRole
import com.example.data.MosqueEvent
import com.example.data.MosqueInfoData
import com.example.data.NextPrayerCountdown
import com.example.data.NotificationHelper
import com.example.data.QiblaCalculator
import com.example.data.TravelingCityPreset
import com.example.data.UiState
import com.example.data.tr
import com.example.data.trText
import com.example.ui.MasjidViewModel
import com.example.ui.components.AdminLifecycleMenu
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GeometricStarWatermark
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.DeepEmeraldMotif
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldGlassButton
import com.example.ui.theme.EmeraldMutedText
import com.example.widget.QuranVerseWidgetHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    viewModel: MasjidViewModel,
    pendingDeepLinkSheet: String? = null,
    onDeepLinkSheetConsumed: () -> Unit = {},
    onOpenGemini: () -> Unit = {},
    onOpenBaitulMal: () -> Unit = {}
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val rsvpsState by viewModel.rsvpsState.collectAsStateWithLifecycle()
    val livePrayerData by viewModel.livePrayerData.collectAsStateWithLifecycle()
    val nextPrayer by viewModel.nextPrayer.collectAsStateWithLifecycle()
    val prayerAlertsEnabled by viewModel.prayerAlertsEnabled.collectAsStateWithLifecycle()
    val adhkarAlertsEnabled by viewModel.adhkarAlertsEnabled.collectAsStateWithLifecycle()
    val dawahAlertsEnabled by viewModel.dawahAlertsEnabled.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val unreadNotifications by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val isLocatingGps by viewModel.isLocatingGps.collectAsStateWithLifecycle()

    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var editingAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var deletingAnnouncement by remember { mutableStateOf<Announcement?>(null) }
    var showArchivedAnnouncements by remember { mutableStateOf(false) }

    var showEventDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<MosqueEvent?>(null) }
    var deletingEvent by remember { mutableStateOf<MosqueEvent?>(null) }
    var showArchivedEvents by remember { mutableStateOf(false) }

    var showLocationDialog by remember { mutableStateOf(false) }
    var showQiblaSheet by remember { mutableStateOf(false) }
    var showAdhanSheet by remember { mutableStateOf(false) }
    var showAdhkarDawahDialog by remember { mutableStateOf(false) }
    var showKhutbahSheet by remember { mutableStateOf(false) }
    var showCalendarSheet by remember { mutableStateOf(false) }
    var showRamadanSheet by remember { mutableStateOf(false) }
    var showImamInboxSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(pendingDeepLinkSheet) {
        when (pendingDeepLinkSheet) {
            NotificationHelper.NAV_TARGET_IMAM_INBOX -> {
                showImamInboxSheet = true
                onDeepLinkSheetConsumed()
            }
            NotificationHelper.NAV_TARGET_CALENDAR -> {
                showCalendarSheet = true
                onDeepLinkSheetConsumed()
            }
            NotificationHelper.NAV_TARGET_NOTIFICATIONS -> {
                showNotificationsSheet = true
                onDeepLinkSheetConsumed()
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.togglePrayerAlerts(true)
        } else {
            viewModel.togglePrayerAlerts(false)
        }
    }

    val joinedTargetIds = remember(rsvpsState) {
        (rsvpsState as? UiState.Success)?.data?.map { it.targetId }?.toSet() ?: emptySet()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Banner
            item {
                MosqueHeroBanner(
                    userName = viewModel.currentUserName,
                    role = currentRole,
                    unreadNotificationCount = unreadNotifications,
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenGemini = onOpenGemini,
                    onOpenBaitulMal = onOpenBaitulMal
                )
            }

            // Live Realtime Prayer Schedule Card (Deep Emerald & Champagne Gold)
            item {
                PrayerScheduleCard(
                    prayerData = livePrayerData,
                    nextPrayer = nextPrayer,
                    alertsEnabled = prayerAlertsEnabled,
                    onOpenQibla = { showQiblaSheet = true },
                    onOpenAdhanSettings = { showAdhanSheet = true },
                    onEditLocation = { showLocationDialog = true },
                    onToggleAlerts = {
                        if (prayerAlertsEnabled) {
                            viewModel.togglePrayerAlerts(false)
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.togglePrayerAlerts(true)
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Spiritual Tools (Adhkar, Da'wah & Pinnable Qur'an Verse Widget) + Dynamic Role Banner
            item {
                HomeSpiritualAndRoleHub(
                    role = currentRole,
                    onOpenAdhkarDawah = { showAdhkarDawahDialog = true },
                    onPinQuranWidget = {
                        val launched = QuranVerseWidgetHelper.requestPinWidget(context)
                        if (launched) {
                            Toast.makeText(
                                context,
                                trText(
                                    appLanguage,
                                    "Follow the prompt to pin the Qur'an Verse widget to your home screen.",
                                    "Suivez l'invite pour épingler le widget Versets du Coran sur l'écran d'accueil.",
                                    "اتبع التعليمات لتثبيت أداة آية القرآن على الشاشة الرئيسية."
                                ),
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                trText(
                                    appLanguage,
                                    "Long-press your Home Screen -> Widgets -> Masjid Umar to pin Qur'an verses.",
                                    "Appuyez longuement sur l'écran d'accueil -> Widgets -> Masjid Umar pour épingler les versets.",
                                    "اضغط مطولًا على الشاشة الرئيسية -> الأدوات -> مسجد عمر لتثبيت آيات القرآن."
                                ),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Community & Worship Hub (Khutbahs, Hijri Calendar + QR, Ramadan & Habits, Imam Q&A)
            item(key = "community_worship_hub") {
                CommunityWorshipHub(
                    onOpenKhutbahs = { showKhutbahSheet = true },
                    onOpenCalendar = { showCalendarSheet = true },
                    onOpenRamadan = { showRamadanSheet = true },
                    onOpenImamInbox = { showImamInboxSheet = true },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Official Admin Announcements Section
            item {
                SectionHeader(
                    title = tr("Official Announcements", "Annonces officielles", "الإعلانات الرسمية"),
                    subtitle = if (viewModel.adminAccess) {
                        tr("Admin-only broadcasts & legal notices", "Diffusions réservées aux admins et avis officiels", "بث خاص بالمشرفين وإشعارات رسمية")
                    } else {
                        tr("Verified updates from Masjidul Umar leadership", "Mises à jour vérifiées de la direction de Masjidul Umar", "تحديثات موثوقة من إدارة مسجد عمر")
                    },
                    actionLabel = if (viewModel.adminAccess) tr("Post", "Publier", "نشر") else null,
                    onActionClick = if (viewModel.adminAccess) {
                        { showAnnouncementDialog = true }
                    } else null,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            when (val state = announcementsState) {
                is UiState.Loading -> item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Campaign,
                        title = tr("Unable to load announcements", "Impossible de charger les annonces", "تعذر تحميل الإعلانات"),
                        message = state.message,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                is UiState.Success -> {
                    val archivedCount = state.data.count { it.status == "ARCHIVED" }
                    val visibleAnnouncements = state.data.filter {
                        it.status != "ARCHIVED" || (viewModel.adminAccess && showArchivedAnnouncements)
                    }
                    if (viewModel.adminAccess && archivedCount > 0) {
                        item {
                            Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                                FilterChip(
                                    selected = showArchivedAnnouncements,
                                    onClick = { showArchivedAnnouncements = !showArchivedAnnouncements },
                                    label = {
                                        Text(
                                            if (showArchivedAnnouncements) {
                                                tr("Hide archived ($archivedCount)", "Masquer les archivées ($archivedCount)", "إخفاء المؤرشف ($archivedCount)")
                                            } else {
                                                tr("Show archived ($archivedCount)", "Afficher les archivées ($archivedCount)", "عرض المؤرشف ($archivedCount)")
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("toggle_archived_announcements_chip")
                                )
                            }
                        }
                    }
                    if (visibleAnnouncements.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Campaign,
                                title = tr("No active announcements", "Aucune annonce active", "لا توجد إعلانات نشطة"),
                                message = tr("Friday reminders, Ramadan schedules, and urgent notices will appear here.", "Les rappels du vendredi, horaires du Ramadan et avis urgents apparaîtront ici.", "ستظهر هنا تذكيرات الجمعة وجداول رمضان والإشعارات العاجلة."),
                                modifier = Modifier.padding(horizontal = 16.dp),
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showAnnouncementDialog = true },
                                            modifier = Modifier.testTag("empty_post_announcement_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(tr("Post Announcement", "Publier une annonce", "نشر إعلان"))
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        items(visibleAnnouncements, key = { it.id }) { announcement ->
                            AnnouncementCard(
                                announcement = announcement,
                                isAdmin = viewModel.adminAccess,
                                onEdit = { editingAnnouncement = announcement },
                                onTogglePin = { viewModel.setAnnouncementPinned(announcement.id, !announcement.pinned) },
                                onToggleArchive = {
                                    val next = if (announcement.status == "ARCHIVED") "ACTIVE" else "ARCHIVED"
                                    viewModel.setAnnouncementStatus(announcement.id, next)
                                },
                                onDelete = { deletingAnnouncement = announcement },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            // Upcoming Events Section
            item {
                SectionHeader(
                    title = tr("Upcoming Events", "Événements à venir", "الفعاليات القادمة"),
                    subtitle = tr("Gatherings, classes & family nights", "Rencontres, cours et soirées familiales", "تجمعات ودروس وأمسيات عائلية"),
                    actionLabel = if (viewModel.adminAccess) tr("Add Event", "Ajouter", "إضافة فعالية") else null,
                    onActionClick = if (viewModel.adminAccess) {
                        { showEventDialog = true }
                    } else null,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            when (val state = eventsState) {
                is UiState.Loading -> item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Event,
                        title = tr("Unable to load events", "Impossible de charger les événements", "تعذر تحميل الفعاليات"),
                        message = state.message,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                is UiState.Success -> {
                    val archivedEvents = state.data.count { it.status == "ARCHIVED" }
                    val visibleEvents = state.data.filter {
                        it.status != "ARCHIVED" || (viewModel.adminAccess && showArchivedEvents)
                    }
                    if (viewModel.adminAccess && archivedEvents > 0) {
                        item {
                            Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                                FilterChip(
                                    selected = showArchivedEvents,
                                    onClick = { showArchivedEvents = !showArchivedEvents },
                                    label = {
                                        Text(
                                            if (showArchivedEvents) {
                                                tr("Hide archived ($archivedEvents)", "Masquer les archivés ($archivedEvents)", "إخفاء المؤرشف ($archivedEvents)")
                                            } else {
                                                tr("Show archived ($archivedEvents)", "Afficher les archivés ($archivedEvents)", "عرض المؤرشف ($archivedEvents)")
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("toggle_archived_events_chip")
                                )
                            }
                        }
                    }
                    if (visibleEvents.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Event,
                                title = tr("No upcoming events scheduled", "Aucun événement prévu", "لا توجد فعاليات قادمة مجدولة"),
                                message = tr("Check back soon for community dinners, youth workshops, and guest lectures.", "Revenez bientôt pour les dîners communautaires, ateliers jeunesse et conférences.", "عد قريبًا للاطلاع على اللقاءات وورش الشباب والمحاضرات."),
                                modifier = Modifier.padding(horizontal = 16.dp),
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showEventDialog = true },
                                            modifier = Modifier.testTag("empty_add_event_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(tr("Add Event", "Ajouter un événement", "إضافة فعالية"))
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        items(visibleEvents, key = { it.id }) { event ->
                            EventCard(
                                event = event,
                                joined = joinedTargetIds.contains(event.id),
                                isAdmin = viewModel.adminAccess,
                                onToggleRsvp = {
                                    viewModel.toggleRsvp(
                                        targetId = event.id,
                                        targetTitle = event.title,
                                        kind = "EVENT",
                                        currentlyJoined = joinedTargetIds.contains(event.id)
                                    )
                                },
                                onScheduleReminder = { viewModel.scheduleEventReminder(event) },
                                onEdit = { editingEvent = event },
                                onToggleClose = {
                                    val next = if (event.status == "CLOSED") "ACTIVE" else "CLOSED"
                                    viewModel.setEventStatus(event.id, next)
                                },
                                onToggleArchive = {
                                    val next = if (event.status == "ARCHIVED") "ACTIVE" else "ARCHIVED"
                                    viewModel.setEventStatus(event.id, next)
                                },
                                onDelete = { deletingEvent = event },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }

            // Sanctuary & Facilities Gallery + Compact Highlights
            item {
                SectionHeader(
                    title = tr("Sanctuary & Facilities", "Sanctuaire & Installations", "المصلى والمرافق"),
                    subtitle = tr("Prayer halls, classrooms & community amenities", "Salles de prière, classes et espaces communautaires", "قاعات الصلاة والفصول الدراسية والمرافق المجتمعية"),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(MosqueInfoData.facilitiesGallery) { item ->
                        ElevatedCard(
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.width(248.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(id = item.imageRes),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(136.dp)
                                )
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Consolidated Heritage & Leadership Card (clean & expandable)
            item {
                HeritageAndLeadershipCard(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Contact & Location
            item {
                ContactLocationCard(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

    if (showAnnouncementDialog || editingAnnouncement != null) {
        val editing = editingAnnouncement
        CreateAnnouncementDialog(
            initial = editing,
            onDismiss = {
                showAnnouncementDialog = false
                editingAnnouncement = null
            },
            onSubmit = { title, body, category, pinned ->
                if (editing != null) {
                    viewModel.updateAnnouncement(editing.id, title, body, category, pinned)
                } else {
                    viewModel.createAnnouncement(title, body, category, pinned)
                }
                showAnnouncementDialog = false
                editingAnnouncement = null
            }
        )
    }

    deletingAnnouncement?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Announcement?", "Supprimer l'annonce ?", "حذف الإعلان؟"),
            message = tr(
                "Permanently remove \"${target.title}\" for all members?",
                "Supprimer définitivement « ${target.title} » pour tous les membres ?",
                "هل تريد إزالة \"${target.title}\" نهائيًا لجميع الأعضاء؟"
            ),
            onDismiss = { deletingAnnouncement = null },
            onConfirm = {
                viewModel.deleteAnnouncement(target.id)
                deletingAnnouncement = null
            }
        )
    }

    if (showEventDialog || editingEvent != null) {
        val editing = editingEvent
        CreateEventDialog(
            initial = editing,
            onDismiss = {
                showEventDialog = false
                editingEvent = null
            },
            onSubmit = { title, desc, date, time, location, category, capacity ->
                if (editing != null) {
                    viewModel.updateEvent(editing.id, title, desc, date, time, location, category, capacity)
                } else {
                    viewModel.createEvent(title, desc, date, time, location, category, capacity)
                }
                showEventDialog = false
                editingEvent = null
            }
        )
    }

    deletingEvent?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Event?", "Supprimer l'événement ?", "حذف الفعالية؟"),
            message = tr(
                "Permanently remove \"${target.title}\" from the mosque calendar?",
                "Supprimer définitivement « ${target.title} » du calendrier de la mosquée ?",
                "هل تريد إزالة \"${target.title}\" نهائيًا من تقويم المسجد؟"
            ),
            onDismiss = { deletingEvent = null },
            onConfirm = {
                viewModel.deleteEvent(target.id)
                deletingEvent = null
            }
        )
    }

    if (showQiblaSheet) {
        QiblaCompassSheet(
            prayerData = livePrayerData,
            onEditLocation = { showLocationDialog = true },
            onDismiss = { showQiblaSheet = false }
        )
    }

    if (showAdhanSheet) {
        @OptIn(ExperimentalMaterial3Api::class)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        @OptIn(ExperimentalMaterial3Api::class)
        ModalBottomSheet(
            onDismissRequest = { showAdhanSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("Adhan Voice & Offline Audio", "Voix de l'Adhan & audio hors ligne", "صوت الأذان والصوت دون إنترنت"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = tr(
                        "Choose your preferred Adhan recitation and save it offline so prayers call automatically even without internet.",
                        "Choisissez votre Adhan préféré et enregistrez-le hors ligne pour que l'appel retentisse même sans internet.",
                        "اختر صوت الأذان المفضل واحفظه للاستخدام دون إنترنت ليعمل تلقائيًا عند وقت الصلاة."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AdhanAudioSettingsPanel()
            }
        }
    }

    if (showLocationDialog) {
        EditPrayerLocationDialog(
            initialCity = livePrayerData.city,
            initialCountry = livePrayerData.country,
            activeLatitude = livePrayerData.latitude,
            activeLongitude = livePrayerData.longitude,
            isLocatingGps = isLocatingGps,
            onUseGps = {
                viewModel.refreshPrayerTimesWithGps {
                    showLocationDialog = false
                }
            },
            onSelectPreset = { preset ->
                viewModel.refreshPrayerTimesWithPreset(preset)
                showLocationDialog = false
            },
            onDismiss = { showLocationDialog = false },
            onSave = { city, country ->
                viewModel.refreshPrayerTimes(city, country)
                showLocationDialog = false
            }
        )
    }

    if (showAdhkarDawahDialog) {
        AdhkarDawahDialog(
            adhkarAlertsEnabled = adhkarAlertsEnabled,
            dawahAlertsEnabled = dawahAlertsEnabled,
            onToggleAdhkarAlerts = { viewModel.toggleAdhkarAlerts(it) },
            onToggleDawahAlerts = { viewModel.toggleDawahAlerts(it) },
            onDismiss = { showAdhkarDawahDialog = false }
        )
    }

    if (showKhutbahSheet) {
        KhutbahArchiveSheet(
            viewModel = viewModel,
            canManage = currentRole.canManagePrograms || viewModel.adminAccess,
            isAdmin = viewModel.adminAccess,
            onDismiss = { showKhutbahSheet = false }
        )
    }

    if (showCalendarSheet) {
        IslamicCalendarSheet(
            viewModel = viewModel,
            onDismiss = { showCalendarSheet = false }
        )
    }

    if (showRamadanSheet) {
        RamadanHabitSheet(
            viewModel = viewModel,
            onDismiss = { showRamadanSheet = false }
        )
    }

    if (showImamInboxSheet) {
        ImamInboxSheet(
            viewModel = viewModel,
            canAnswerQueue = currentRole == MemberRole.EDUCATOR || currentRole == MemberRole.ADMIN || viewModel.adminAccess,
            isAdmin = viewModel.adminAccess,
            onDismiss = { showImamInboxSheet = false }
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            viewModel = viewModel,
            onNavigateNotification = { item ->
                when (com.example.data.AppNotificationType.safeValueOf(item.type)) {
                    com.example.data.AppNotificationType.IMAM_REPLY -> {
                        showNotificationsSheet = false
                        showImamInboxSheet = true
                    }
                    com.example.data.AppNotificationType.EVENT_REMINDER -> {
                        showNotificationsSheet = false
                        showCalendarSheet = true
                    }
                    com.example.data.AppNotificationType.DONATION_STATUS -> {
                        showNotificationsSheet = false
                        onOpenBaitulMal()
                    }
                    else -> Unit
                }
            },
            onDismiss = { showNotificationsSheet = false }
        )
    }
}

@Composable
private fun MosqueHeroBanner(
    userName: String,
    role: MemberRole,
    unreadNotificationCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenGemini: () -> Unit,
    onOpenBaitulMal: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 278.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_masjid_hero_1797620509262),
            contentDescription = tr("Masjidul Umar sanctuary", "Sanctuaire Masjidul Umar", "مصلى مسجد عمر"),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x88062018),
                            Color(0xB80B3B2E),
                            Color(0xF5071E17)
                        )
                    )
                )
        )
        GeometricStarWatermark(
            color = ChampagneGold.copy(alpha = 0.22f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 10.dp, end = 16.dp)
                .size(92.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 26.dp, bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    InfoBadge(
                        label = stringResource(R.string.home_greeting_format, userName.substringBefore(' ')),
                        containerColor = EmeraldGlassButton,
                        contentColor = Color.White
                    )
                    InfoBadge(
                        label = localizedMemberRoleLabel(role),
                        containerColor = if (role.isStaff) ChampagneGold else EmeraldGlassButton,
                        contentColor = if (role.isStaff) ChampagneGoldInk else ChampagneGold
                    )
                }

                Surface(
                    onClick = onOpenNotifications,
                    shape = RoundedCornerShape(50),
                    color = EmeraldGlassButton,
                    border = BorderStroke(
                        1.dp,
                        if (unreadNotificationCount > 0) ChampagneGold else Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_notifications_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (unreadNotificationCount > 0) {
                                Icons.Rounded.NotificationsActive
                            } else {
                                Icons.Rounded.Notifications
                            },
                            contentDescription = tr("Open notifications", "Ouvrir les notifications", "فتح الإشعارات"),
                            tint = if (unreadNotificationCount > 0) ChampagneGold else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        if (unreadNotificationCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = ChampagneGold
                            ) {
                                Text(
                                    text = if (unreadNotificationCount > 99) "99+" else "$unreadNotificationCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGoldInk,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.masjid_full_name),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.masjid_tagline),
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldMutedText
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    onClick = onOpenGemini,
                    shape = RoundedCornerShape(50),
                    color = EmeraldGlassButton,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_open_gemini_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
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
                            stringResource(R.string.action_ask_gemini),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
                Button(
                    onClick = onOpenBaitulMal,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ChampagneGoldInk
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("home_open_baitul_mal_button")
                ) {
                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.action_baitul_mal), fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(2.dp)
                .background(ChampagneGold.copy(alpha = 0.5f))
        )
    }
}

@Composable
private fun HomeSpiritualAndRoleHub(
    role: MemberRole,
    onOpenAdhkarDawah: () -> Unit,
    onPinQuranWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayDawah = remember { AdhkarDawahData.dawahReminderForToday() }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (role != MemberRole.MEMBER) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ChampagneGold
                    ) {
                        Text(
                            text = localizedMemberRoleLabel(role).uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGoldInk,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = localizedMemberRoleSummary(role),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ElevatedCard(
                onClick = onOpenAdhkarDawah,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 96.dp)
                    .testTag("home_open_adhkar_dawah_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.home_adhkar_dawah),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = todayDawah.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ElevatedCard(
                onClick = onPinQuranWidget,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 96.dp)
                    .testTag("home_pin_quran_widget_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tr("Qur'an Widget", "Widget Coran", "أداة القرآن"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = tr(
                            "Pin daily random Qur'an verses to your Home Screen",
                            "Épinglez un verset quotidien du Coran sur l'écran d'accueil",
                            "ثبّت آيات قرآنية يومية على شاشتك الرئيسية"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HeritageAndLeadershipCard(modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Heritage & Leadership", "Héritage & Direction", "الإرث والقيادة"),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = tr(
                            "Led by ${MosqueInfoData.communityLeaderName}",
                            "Dirigé par ${MosqueInfoData.communityLeaderName}",
                            "بإشراف ${MosqueInfoData.communityLeaderName}"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                InfoBadge(
                    label = tr("Yaoundé", "Yaoundé", "ياوندي"),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Text(
                text = MosqueInfoData.missionStatement,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = MosqueInfoData.historySummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = tr(
                            "VISION: ${MosqueInfoData.visionStatement}",
                            "VISION : ${MosqueInfoData.visionStatement}",
                            "الرؤية: ${MosqueInfoData.visionStatement}"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MosqueInfoData.leadershipTeam.forEach { leader ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = leader.initials,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${leader.name} · ${leader.role}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = leader.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp)
                    .testTag("toggle_heritage_leadership_button")
            ) {
                Text(
                    if (expanded) tr("Show less", "Voir moins", "عرض أقل")
                    else tr(
                        "Read heritage & team (${MosqueInfoData.leadershipTeam.size})",
                        "Voir l'histoire & l'équipe (${MosqueInfoData.leadershipTeam.size})",
                        "اقرأ الإرث والفريق (${MosqueInfoData.leadershipTeam.size})"
                    )
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PrayerScheduleCard(
    prayerData: LivePrayerData,
    nextPrayer: NextPrayerCountdown?,
    alertsEnabled: Boolean,
    onOpenQibla: () -> Unit,
    onOpenAdhanSettings: () -> Unit,
    onEditLocation: () -> Unit,
    onToggleAlerts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyFive = remember(prayerData.prayers) {
        prayerData.prayers.filter { !it.name.equals("Jumu'ah", ignoreCase = true) }.take(5)
    }
    val jumuah = remember(prayerData.prayers) {
        prayerData.prayers.firstOrNull { it.name.equals("Jumu'ah", ignoreCase = true) }
    }
    val formattedDate = remember(prayerData.gregorianDate) {
        prayerData.gregorianDate.takeIf { it.isNotBlank() }
            ?: SimpleDateFormat("EEEE, d MMM", Locale.US).format(Date())
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = DeepEmeraldCard,
            contentColor = Color.White
        )
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle overlapping rotated squares geometric motif in top-right (matching design reference)
            Canvas(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(168.dp)
            ) {
                val stroke = Stroke(width = 2.2f)
                val boxSize = Size(size.width * 0.62f, size.width * 0.62f)
                val topLeft = Offset(size.width * 0.30f, size.height * 0.06f)
                drawRect(
                    color = DeepEmeraldMotif,
                    topLeft = topLeft,
                    size = boxSize,
                    style = stroke
                )
                rotate(
                    degrees = 45f,
                    pivot = Offset(topLeft.x + boxSize.width / 2f, topLeft.y + boxSize.height / 2f)
                ) {
                    drawRect(
                        color = DeepEmeraldMotif,
                        topLeft = topLeft,
                        size = boxSize,
                        style = stroke
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Row: NEXT PRAYER + Date/Location trigger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("NEXT PRAYER", "PROCHAINE PRIÈRE", "الصلاة القادمة"),
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ChampagneGold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onEditLocation)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("edit_prayer_location_button")
                    ) {
                        Text(
                            text = "$formattedDate · ${prayerData.city}",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldMutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.EditLocationAlt,
                            contentDescription = tr("Change prayer city", "Changer la ville de prière", "تغيير مدينة الصلاة"),
                            tint = EmeraldMutedText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Active Next Prayer Title + Time + Gold Countdown Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = localizedPrayerName(nextPrayer?.name ?: dailyFive.firstOrNull()?.name ?: "Fajr"),
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 42.sp,
                            lineHeight = 46.sp,
                            color = Color.White
                        )
                        Text(
                            text = nextPrayer?.timeLabel ?: dailyFive.firstOrNull()?.adhanTime ?: "",
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldMutedText
                        )
                    }

                    if (nextPrayer != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ChampagneGold
                        ) {
                            Text(
                                text = nextPrayer.shortCountdownText,
                                style = MaterialTheme.typography.titleSmall,
                                color = ChampagneGoldInk,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // 5-Prayer Strip with Gold Active Card (Fajr, Dhuhr, Asr, Maghrib, Isha)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dailyFive.forEach { prayer ->
                        val isNext = nextPrayer?.name == prayer.name
                        val compactTime = prayer.adhanTime
                            .replace(" AM", "")
                            .replace(" PM", "")
                            .trim()
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isNext) ChampagneGold else Color.Transparent,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = localizedPrayerName(prayer.name),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isNext) ChampagneGoldInk else EmeraldMutedText,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                                Text(
                                    text = compactTime,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isNext) ChampagneGoldInk else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                if (jumuah != null) {
                    Text(
                        text = tr(
                            "Jumu'ah Khutbah & Prayer: ${jumuah.adhanTime} · Hijri: ${prayerData.hijriDate}",
                            "Khutbah & Prière du Jumu'ah : ${jumuah.adhanTime} · Hégire : ${prayerData.hijriDate}",
                            "خطبة وصلاة الجمعة: ${jumuah.adhanTime} · هجري: ${prayerData.hijriDate}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMutedText.copy(alpha = 0.85f)
                    )
                }

                // Bottom 2-Pill Row: Adhan reminder & Qibla
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onToggleAlerts,
                        shape = RoundedCornerShape(50),
                        color = if (alertsEnabled) Color(0x3BE4C578) else EmeraldGlassButton,
                        border = if (alertsEnabled) BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)) else null,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("toggle_prayer_alerts_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (alertsEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                                contentDescription = if (alertsEnabled) tr("Adhan reminder active", "Rappel Adhan actif", "تذكير الأذان مفعل") else tr("Enable Adhan reminder", "Activer le rappel Adhan", "تفعيل تذكير الأذان"),
                                tint = if (alertsEnabled) ChampagneGold else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (alertsEnabled) tr("Adhan on", "Adhan actif", "الأذان مفعل") else tr("Adhan reminder", "Rappel Adhan", "تذكير الأذان"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = onOpenQibla,
                        shape = RoundedCornerShape(50),
                        color = EmeraldGlassButton,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("open_qibla_compass_strip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = tr("Open Qibla compass", "Ouvrir la boussole Qibla", "فتح بوصلة القبلة"),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr("Qibla", "Qibla", "القبلة"),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Direct access to Adhan Voice Picker & Offline Download
                Surface(
                    onClick = onOpenAdhanSettings,
                    shape = RoundedCornerShape(50),
                    color = EmeraldGlassButton,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("home_open_adhan_voice_sheet")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = tr("Choose and download Adhan audio", "Choisir et télécharger l'Adhan", "اختر وحمّل صوت الأذان"),
                            tint = ChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tr("Adhan Voice & Offline Download", "Voix de l'Adhan & hors ligne", "صوت الأذان والتحميل دون إنترنت"),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditPrayerLocationDialog(
    initialCity: String,
    initialCountry: String,
    activeLatitude: Double,
    activeLongitude: Double,
    isLocatingGps: Boolean,
    onUseGps: () -> Unit,
    onSelectPreset: (TravelingCityPreset) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val context = LocalContext.current
    var city by remember { mutableStateOf(initialCity) }
    var country by remember { mutableStateOf(initialCountry) }
    val deniedMessage = tr(
        "Location permission denied. Pick a traveling city or type your city below.",
        "Autorisation refusée. Choisissez une ville ou saisissez-la ci-dessous.",
        "تم رفض إذن الموقع. اختر مدينة سفر أو اكتب مدينتك أدناه."
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUseGps()
        } else {
            Toast.makeText(context, deniedMessage, Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr("Prayer & Qibla Location", "Localisation Prières & Qibla", "موقع الصلاة والقبلة"),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(
                        "Use approximate GPS while traveling or pick a city to update both prayer times and your Qibla direction.",
                        "Utilisez le GPS approximatif en voyage ou choisissez une ville pour mettre à jour les horaires et la Qibla.",
                        "استخدم الموقع التقريبي أثناء السفر أو اختر مدينة لتحديث أوقات الصلاة واتجاه القبلة."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = String.format(
                            Locale.US,
                            "%s: %s, %s (%.2f°, %.2f°)",
                            tr("Active", "Actif", "النشط"),
                            initialCity,
                            initialCountry,
                            activeLatitude,
                            activeLongitude
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                FilledTonalButton(
                    onClick = {
                        if (LocationHelper.hasCoarseLocationPermission(context)) {
                            onUseGps()
                        } else {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    enabled = !isLocatingGps,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("use_gps_location_button")
                ) {
                    if (isLocatingGps) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Detecting city...", "Détection en cours...", "جارٍ تحديد الموقع..."))
                    } else {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Use Current GPS Location", "Utiliser ma position GPS", "استخدام موقعي الحالي (GPS)"))
                    }
                }

                Text(
                    text = tr("Traveling Cities Quick Picker", "Villes fréquentes", "اختيار سريع للمدن"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LocationHelper.popularCities.forEach { preset ->
                        FilterChip(
                            selected = city.equals(preset.city, ignoreCase = true) &&
                                country.equals(preset.country, ignoreCase = true),
                            onClick = { onSelectPreset(preset) },
                            label = { Text("${preset.city}, ${preset.country}") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text(tr("City", "Ville", "المدينة")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("prayer_city_input")
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text(tr("Country", "Pays", "البلد")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("prayer_country_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(city.trim(), country.trim()) },
                enabled = city.trim().length >= 2 && country.trim().length >= 2,
                modifier = Modifier.testTag("save_prayer_location_button")
            ) {
                Text(tr("Update", "Mettre à jour", "تحديث"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
        }
    )
}

@Composable
private fun AnnouncementCard(
    announcement: Announcement,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArchived = announcement.status == "ARCHIVED"
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isArchived) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        )
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = if (isAdmin) 6.dp else 16.dp, top = if (isAdmin) 6.dp else 16.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (announcement.pinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = tr("Pinned", "Épinglé", "مثبت"),
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    InfoBadge(
                        label = localizedAnnouncementCategory(AnnouncementCategory.safeValueOf(announcement.category))
                    )
                    if (isArchived) {
                        InfoBadge(
                            label = tr("Archived", "Archivé", "مؤرشف"),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = announcement.dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isAdmin) {
                        AdminLifecycleMenu(
                            tagPrefix = "announcement_${announcement.id}",
                            isPinned = announcement.pinned,
                            status = announcement.status,
                            supportsCloseToggle = false,
                            onEdit = onEdit,
                            onTogglePin = onTogglePin,
                            onToggleArchive = onToggleArchive,
                            onDelete = onDelete
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(if (isAdmin) 4.dp else 10.dp))
            Column(modifier = Modifier.padding(end = if (isAdmin) 10.dp else 0.dp)) {
                Text(
                    text = announcement.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = announcement.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tr("By ${announcement.authorName}", "Par ${announcement.authorName}", "بقلم ${announcement.authorName}"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun EventCard(
    event: MosqueEvent,
    joined: Boolean,
    isAdmin: Boolean,
    onToggleRsvp: () -> Unit,
    onScheduleReminder: () -> Unit,
    onEdit: () -> Unit,
    onToggleClose: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArchived = event.status == "ARCHIVED"
    val isClosed = event.status == "CLOSED"
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isArchived) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            }
        )
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = if (isAdmin) 6.dp else 16.dp, top = if (isAdmin) 6.dp else 16.dp, bottom = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    InfoBadge(
                        label = localizedEventCategory(EventCategory.safeValueOf(event.category)),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (isArchived) {
                        InfoBadge(
                            label = tr("Archived", "Archivé", "مؤرشف"),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (isClosed) {
                        InfoBadge(
                            label = tr("Closed", "Fermé", "مغلق"),
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${event.dateLabel} · ${event.timeLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isAdmin) {
                        AdminLifecycleMenu(
                            tagPrefix = "event_${event.id}",
                            status = event.status,
                            supportsCloseToggle = true,
                            onEdit = onEdit,
                            onToggleClose = onToggleClose,
                            onToggleArchive = onToggleArchive,
                            onDelete = onDelete
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(if (isAdmin) 4.dp else 10.dp))
            Column(modifier = Modifier.padding(end = if (isAdmin) 10.dp else 0.dp)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!isArchived && !isClosed) {
                        IconButton(
                            onClick = onScheduleReminder,
                            modifier = Modifier.testTag("remind_event_${event.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = tr("Set event reminder", "Définir un rappel", "ضبط تذكير للفعالية"),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    when {
                        isArchived -> {
                            FilledTonalButton(onClick = {}, enabled = false) {
                                Text(tr("Archived", "Archivé", "مؤرشف"))
                            }
                        }
                        isClosed -> {
                            FilledTonalButton(onClick = {}, enabled = false) {
                                Text(tr("Closed", "Fermé", "مغلق"))
                            }
                        }
                        joined -> {
                            FilledTonalButton(
                                onClick = onToggleRsvp,
                                modifier = Modifier.testTag("rsvp_event_button_${event.id}")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Going", "Inscrit", "سأحضر"))
                            }
                        }
                        else -> {
                            Button(
                                onClick = onToggleRsvp,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("rsvp_event_button_${event.id}")
                            ) {
                                Text(tr("RSVP", "Participer", "تأكيد الحضور"))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactLocationCard(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val plusCode = stringResource(R.string.masjid_plus_code)
    val phone = stringResource(R.string.masjid_phone)
    val email = stringResource(R.string.masjid_email)

    val launchSafe: (Intent, String) -> Unit = { intent, fallbackMsg ->
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show()
        }
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth().testTag("contact_location_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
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
                Text(
                    text = tr("Visit & Contact", "Visite & Contact", "الزيارة والتواصل"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                InfoBadge(
                    label = tr("Open 24/7", "Ouvert 24h/24", "مفتوح ٢٤/٧"),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            ContactRow(Icons.Rounded.LocationOn, stringResource(R.string.masjid_address))
            ContactRow(Icons.Rounded.Phone, phone)
            ContactRow(Icons.Rounded.Email, email)
            ContactRow(Icons.Rounded.Public, stringResource(R.string.masjid_social))
            ContactRow(Icons.Rounded.Schedule, stringResource(R.string.masjid_hours))

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val query = Uri.encode("XG7Q+5J3 Nkozoa Lac Yaounde Cameroon")
                        launchSafe(
                            Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")),
                            "Plus Code: $plusCode"
                        )
                    },
                    modifier = Modifier.testTag("contact_directions_button")
                ) {
                    Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Directions", "Itinéraire", "الاتجاهات"))
                }
                FilledTonalButton(
                    onClick = {
                        val tel = phone.replace(" ", "")
                        launchSafe(
                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel")),
                            trText(appLanguage, "Phone: $phone", "Téléphone : $phone", "الهاتف: $phone")
                        )
                    },
                    modifier = Modifier.testTag("contact_call_button")
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Call", "Appeler", "اتصال"))
                }
                OutlinedButton(
                    onClick = {
                        launchSafe(
                            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")),
                            trText(appLanguage, "Email: $email", "E-mail : $email", "البريد: $email")
                        )
                    },
                    modifier = Modifier.testTag("contact_email_button")
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Email", "E-mail", "البريد"))
                }
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Plus Code", plusCode))
                        Toast.makeText(
                            context,
                            trText(appLanguage, "Copied Plus Code: $plusCode", "Plus Code copié : $plusCode", "تم نسخ الرمز: $plusCode"),
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.testTag("contact_copy_plus_code_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(plusCode)
                }
                OutlinedButton(
                    onClick = {
                        launchSafe(
                            Intent(Intent.ACTION_VIEW, Uri.parse(MosqueInfoData.facebookSearchUrl)),
                            trText(appLanguage, "Masjid Al-Ummah Facebook Page", "Page Facebook Masjid Al-Ummah", "صفحة مسجد الأمة على فيسبوك")
                        )
                    },
                    modifier = Modifier.testTag("contact_facebook_button")
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Facebook")
                }
            }
        }
    }
}

@Composable
private fun ContactRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CreateAnnouncementDialog(
    initial: Announcement? = null,
    onDismiss: () -> Unit,
    onSubmit: (String, String, AnnouncementCategory, Boolean) -> Unit
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var body by remember(initial?.id) { mutableStateOf(initial?.body ?: "") }
    var category by remember(initial?.id) {
        mutableStateOf(AnnouncementCategory.safeValueOf(initial?.category))
    }
    var pinned by remember(initial?.id) { mutableStateOf(initial?.pinned ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial != null) tr("Edit Announcement", "Modifier l'annonce", "تعديل الإعلان")
                else tr("Post Announcement", "Publier une annonce", "نشر إعلان"),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Title", "Titre", "العنوان")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("announcement_title_input")
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text(tr("Message", "Message", "الرسالة")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("announcement_body_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnnouncementCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(localizedAnnouncementCategory(cat)) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tr("Pin to top", "Épingler en haut", "تثبيت في الأعلى"), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, body, category, pinned) },
                enabled = title.trim().length >= 3 && body.trim().length >= 5,
                modifier = Modifier.testTag("submit_announcement_button")
            ) {
                Text(if (initial != null) tr("Save Changes", "Enregistrer", "حفظ التغييرات") else tr("Publish", "Publier", "نشر"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
        }
    )
}

@Composable
private fun CreateEventDialog(
    initial: MosqueEvent? = null,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, EventCategory, Long) -> Unit
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var dateLabel by remember(initial?.id) { mutableStateOf(initial?.dateLabel ?: "Friday, Dec 25") }
    var timeLabel by remember(initial?.id) { mutableStateOf(initial?.timeLabel ?: "6:30 PM") }
    var location by remember(initial?.id) { mutableStateOf(initial?.location ?: "Main Prayer Hall") }
    var category by remember(initial?.id) { mutableStateOf(EventCategory.safeValueOf(initial?.category)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial != null) tr("Edit Mosque Event", "Modifier l'événement", "تعديل فعالية المسجد")
                else tr("Create Mosque Event", "Créer un événement", "إنشاء فعالية للمسجد"),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Event Title", "Titre de l'événement", "عنوان الفعالية")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr("Description", "Description", "الوصف")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateLabel,
                        onValueChange = { dateLabel = it },
                        label = { Text(tr("Date", "Date", "التاريخ")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text(tr("Time", "Heure", "الوقت")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text(tr("Location", "Lieu", "المكان")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EventCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(localizedEventCategory(cat)) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(title, description, dateLabel, timeLabel, location, category, initial?.capacity ?: 150L)
                },
                enabled = title.trim().length >= 3 && description.trim().length >= 5,
                modifier = Modifier.testTag("submit_event_button")
            ) {
                Text(if (initial != null) tr("Save Changes", "Enregistrer", "حفظ التغييرات") else tr("Create", "Créer", "إنشاء"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
        }
    )
}

@Composable
internal fun localizedMemberRoleLabel(role: MemberRole): String = when (role) {
    MemberRole.MEMBER -> tr("Member", "Membre", "عضو")
    MemberRole.VOLUNTEER -> tr("Volunteer", "Bénévole", "متطوع")
    MemberRole.EDUCATOR -> tr("Educator", "Enseignant", "معلم")
    MemberRole.TREASURER -> tr("Treasurer", "Trésorier", "أمين الصندوق")
    MemberRole.ADMIN -> tr("Admin", "Admin", "مشرف")
}

@Composable
internal fun localizedMemberRoleSummary(role: MemberRole): String = when (role) {
    MemberRole.MEMBER -> tr(role.summary, "Accès communauté, prières, programmes et dons", "وصول كامل للمجتمع والصلاة والبرامج والتبرعات")
    MemberRole.VOLUNTEER -> tr(role.summary, "Briefings bénévoles et alertes des événements du masjid", "إشعارات المتطوعين وتنبيهات فعاليات المسجد")
    MemberRole.EDUCATOR -> tr(role.summary, "Gestion des classes Madarassatu et des quiz de l'Académie", "إدارة حلقات المدرسة وأسئلة الأكاديمية")
    MemberRole.TREASURER -> tr(role.summary, "Vérification des reçus, rapports financiers et Nisab", "مراجعة الإيصالات والتقارير المالية والنصاب")
    MemberRole.ADMIN -> tr(role.summary, "Gouvernance complète, modération et approbations du masjid", "إدارة كاملة للمسجد والإشراف والموافقات")
}

@Composable
private fun localizedPrayerName(name: String): String = when (name.lowercase(Locale.US)) {
    "fajr" -> tr("Fajr", "Fajr", "الفجر")
    "dhuhr", "zuhr" -> tr("Dhuhr", "Dhuhr", "الظهر")
    "asr" -> tr("Asr", "Asr", "العصر")
    "maghrib" -> tr("Maghrib", "Maghrib", "المغرب")
    "isha" -> tr("Isha", "Isha", "العشاء")
    "jumuah", "jumu'ah" -> tr("Jumu'ah", "Jumu'ah", "الجمعة")
    else -> name
}

@Composable
private fun localizedAnnouncementCategory(cat: AnnouncementCategory): String = when (cat) {
    AnnouncementCategory.PRAYER -> tr(cat.label, "Prière", "صلاة")
    AnnouncementCategory.COMMUNITY -> tr(cat.label, "Communauté", "مجتمع")
    AnnouncementCategory.EDUCATION -> tr(cat.label, "Éducation", "تعليم")
    AnnouncementCategory.EMERGENCY -> tr(cat.label, "Urgent", "عاجل")
    AnnouncementCategory.GENERAL -> tr(cat.label, "Général", "عام")
}

@Composable
private fun localizedEventCategory(cat: EventCategory): String = when (cat) {
    EventCategory.WORSHIP -> tr(cat.label, "Culte", "عبادة")
    EventCategory.YOUTH -> tr(cat.label, "Jeunesse", "شباب")
    EventCategory.FAMILY -> tr(cat.label, "Famille", "عائلي")
    EventCategory.LEARNING -> tr(cat.label, "Apprentissage", "تعلم")
    EventCategory.SERVICE -> tr(cat.label, "Service", "خدمة")
}

@Composable
private fun CommunityWorshipHub(
    onOpenKhutbahs: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenRamadan: () -> Unit,
    onOpenImamInbox: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = tr("Community & Worship", "Communauté & Culte", "المجتمع والعبادة"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorshipHubTile(
                icon = Icons.Rounded.Headphones,
                title = tr("Khutbah Archive", "Archives Khutbah", "أرشيف الخطب"),
                subtitle = tr("Sermons & offline MP3", "Sermons & hors ligne", "دروس واستماع محلي"),
                testTag = "hub_khutbah_card",
                onClick = onOpenKhutbahs,
                modifier = Modifier.weight(1f)
            )
            WorshipHubTile(
                icon = Icons.Rounded.CalendarMonth,
                title = tr("Hijri Calendar", "Calendrier Hégire", "التقويم الهجري"),
                subtitle = tr("Events & QR pass", "Événements & QR", "فعاليات وبطاقة QR"),
                testTag = "hub_calendar_card",
                onClick = onOpenCalendar,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorshipHubTile(
                icon = Icons.Rounded.Bedtime,
                title = tr("Ramadan & Habits", "Ramadan & Habitudes", "رمضان والعبادات"),
                subtitle = tr("Fasting, Qada & XP", "Jeûne, Qada & XP", "الصيام والقضاء والنقاط"),
                testTag = "hub_ramadan_card",
                onClick = onOpenRamadan,
                modifier = Modifier.weight(1f)
            )
            WorshipHubTile(
                icon = Icons.Rounded.QuestionAnswer,
                title = tr("Ask the Imam", "Boîte de l'Imam", "اسأل الإمام"),
                subtitle = tr("Private Q&A & booking", "Questions privées", "فتاوى واستشارات سرية"),
                testTag = "hub_imam_card",
                onClick = onOpenImamInbox,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WorshipHubTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = modifier
            .heightIn(min = 96.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

