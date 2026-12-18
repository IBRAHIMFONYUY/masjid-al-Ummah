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
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Announcement
import com.example.data.AnnouncementCategory
import com.example.data.EventCategory
import com.example.data.LivePrayerData
import com.example.data.MosqueEvent
import com.example.data.MosqueInfoData
import com.example.data.NextPrayerCountdown
import com.example.data.NotificationHelper
import com.example.data.QiblaCalculator
import com.example.data.UiState
import com.example.ui.MasjidViewModel
import kotlin.math.roundToInt
import com.example.ui.components.AdminLifecycleMenu
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GeometricStarWatermark
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader

@Composable
fun HomeScreen(
    viewModel: MasjidViewModel,
    onOpenGemini: () -> Unit = {},
    onOpenBaitulMal: () -> Unit = {}
) {
    val context = LocalContext.current
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val rsvpsState by viewModel.rsvpsState.collectAsStateWithLifecycle()
    val livePrayerData by viewModel.livePrayerData.collectAsStateWithLifecycle()
    val nextPrayer by viewModel.nextPrayer.collectAsStateWithLifecycle()
    val prayerAlertsEnabled by viewModel.prayerAlertsEnabled.collectAsStateWithLifecycle()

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
                    isAdmin = viewModel.adminAccess,
                    onOpenGemini = onOpenGemini,
                    onOpenBaitulMal = onOpenBaitulMal
                )
            }

            // Live Realtime Prayer Schedule Strip
            item {
                PrayerScheduleCard(
                    prayerData = livePrayerData,
                    nextPrayer = nextPrayer,
                    alertsEnabled = prayerAlertsEnabled,
                    onOpenQibla = { showQiblaSheet = true },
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

            // Official Admin Announcements Section
            item {
                SectionHeader(
                    title = "Official Announcements",
                    subtitle = if (viewModel.adminAccess) "Admin-only broadcasts & legal notices" else "Verified updates from Masjidul Umar leadership",
                    actionLabel = if (viewModel.adminAccess) "Post" else null,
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
                        title = "Unable to load announcements",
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
                                    label = { Text(if (showArchivedAnnouncements) "Hide archived ($archivedCount)" else "Show archived ($archivedCount)") },
                                    modifier = Modifier.testTag("toggle_archived_announcements_chip")
                                )
                            }
                        }
                    }
                    if (visibleAnnouncements.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Campaign,
                                title = "No active announcements",
                                message = "Friday reminders, Ramadan schedules, and urgent notices will appear here.",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showAnnouncementDialog = true },
                                            modifier = Modifier.testTag("empty_post_announcement_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Post Announcement")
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
                    title = "Upcoming Events",
                    subtitle = "Gatherings, classes & family nights",
                    actionLabel = if (viewModel.adminAccess) "Add Event" else null,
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
                        title = "Unable to load events",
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
                                    label = { Text(if (showArchivedEvents) "Hide archived ($archivedEvents)" else "Show archived ($archivedEvents)") },
                                    modifier = Modifier.testTag("toggle_archived_events_chip")
                                )
                            }
                        }
                    }
                    if (visibleEvents.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Event,
                                title = "No upcoming events scheduled",
                                message = "Check back soon for community dinners, youth workshops, and guest lectures.",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showEventDialog = true },
                                            modifier = Modifier.testTag("empty_add_event_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add Event")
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

            // Facilities & Environment Highlights
            item {
                EnvironmentHighlightsCard(
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Facilities & Photo Gallery
            item {
                SectionHeader(
                    title = "Sanctuary & Facilities",
                    subtitle = "Separate prayer halls, classrooms & amenities",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(MosqueInfoData.facilitiesGallery) { item ->
                        ElevatedCard(
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.width(260.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                        ) {
                            Column {
                                Image(
                                    painter = painterResource(id = item.imageRes),
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(148.dp)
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
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // History, Mission & Vision
            item {
                SectionHeader(
                    title = "Our Heritage & Purpose",
                    subtitle = "Led by ${MosqueInfoData.communityLeaderName}",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = MosqueInfoData.historySummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "MISSION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = MosqueInfoData.missionStatement,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "VISION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = MosqueInfoData.visionStatement,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Leadership Team
            item {
                SectionHeader(
                    title = "Mosque Leadership",
                    subtitle = "Ameer, Madarassatu faculty, An-Nur & Baitul Mal",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MosqueInfoData.leadershipTeam.forEach { leader ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = leader.initials,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = leader.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = leader.role,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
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
            title = "Delete Announcement?",
            message = "Permanently remove \"${target.title}\" for all members?",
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
            title = "Delete Event?",
            message = "Permanently remove \"${target.title}\" from the mosque calendar?",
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

    if (showLocationDialog) {
        EditPrayerLocationDialog(
            initialCity = livePrayerData.city,
            initialCountry = livePrayerData.country,
            onDismiss = { showLocationDialog = false },
            onSave = { city, country ->
                viewModel.refreshPrayerTimes(city, country)
                showLocationDialog = false
            }
        )
    }
}

@Composable
private fun MosqueHeroBanner(
    userName: String,
    isAdmin: Boolean,
    onOpenGemini: () -> Unit,
    onOpenBaitulMal: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(272.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_masjid_hero_1797620509262),
            contentDescription = "Masjidul Umar sanctuary",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x66090C0F),
                            Color(0xAA0D6E4E),
                            Color(0xEE0D1114)
                        )
                    )
                )
        )
        GeometricStarWatermark(
            color = Color(0x28FFFFFF),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(92.dp)
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(
                    label = "Assalamu Alaikum, ${userName.substringBefore(' ')}",
                    containerColor = Color(0x33FFFFFF),
                    contentColor = Color.White
                )
                if (isAdmin) {
                    InfoBadge(
                        label = "Admin",
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.masjid_full_name),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.masjid_tagline),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.88f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = onOpenGemini,
                    modifier = Modifier.testTag("home_open_gemini_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ask Gemini")
                }
                Button(
                    onClick = onOpenBaitulMal,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("home_open_baitul_mal_button")
                ) {
                    Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Baitul Mal")
                }
            }
        }
    }
}

@Composable
private fun EnvironmentHighlightsCard(modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Facilities & Environment",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                InfoBadge(
                    label = "Open 24 Hours",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            MosqueInfoData.environmentHighlights.forEach { highlight ->
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = highlight,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
    onEditLocation: () -> Unit,
    onToggleAlerts: () -> Unit,
    modifier: Modifier = Modifier
) {
    val qiblaBearing = remember(prayerData.latitude, prayerData.longitude) {
        QiblaCalculator.calculateQiblaBearing(prayerData.latitude, prayerData.longitude)
    }
    val qiblaCardinal = remember(qiblaBearing) {
        QiblaCalculator.cardinalDirection(qiblaBearing)
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Daily Prayer Times",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = "${prayerData.city}, ${prayerData.country} · ${prayerData.hijriDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                    Text(
                        text = "${prayerData.updatedLabel} · Adhan / Iqamah",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.72f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenQibla,
                        modifier = Modifier.testTag("open_qibla_compass_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "Open Qibla compass",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onEditLocation,
                        modifier = Modifier.testTag("edit_prayer_location_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditLocationAlt,
                            contentDescription = "Change prayer city",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onToggleAlerts,
                        modifier = Modifier.testTag("toggle_prayer_alerts_button")
                    ) {
                        Icon(
                            imageVector = if (alertsEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                            contentDescription = if (alertsEnabled) "Disable prayer alerts" else "Enable prayer alerts",
                            tint = if (alertsEnabled) Color(0xFFFFE082) else Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            if (nextPrayer != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = Color(0x28FFFFFF),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "NEXT PRAYER",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Text(
                                text = "${nextPrayer.name} · ${nextPrayer.timeLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        InfoBadge(
                            label = "in ${nextPrayer.countdownText}",
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                prayerData.prayers.forEach { prayer ->
                    val isNext = nextPrayer?.name == prayer.name
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = when {
                            isNext -> MaterialTheme.colorScheme.secondary
                            prayer.peakTime -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
                            else -> Color(0x22FFFFFF)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = prayer.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = prayer.adhanTime,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = prayer.iqamahTime,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (prayer.peakTime) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Peak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                onClick = onOpenQibla,
                shape = MaterialTheme.shapes.medium,
                color = Color(0x22FFFFFF),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("open_qibla_compass_strip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = Color(0xFFFFE082),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Qibla Compass · ${qiblaBearing.roundToInt()}° $qiblaCardinal",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "Open →",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditPrayerLocationDialog(
    initialCity: String,
    initialCountry: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var city by remember { mutableStateOf(initialCity) }
    var country by remember { mutableStateOf(initialCountry) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Prayer Times Location", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Times are fetched live from Aladhan API and cached automatically for offline use.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("City") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("prayer_city_input")
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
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
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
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
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    InfoBadge(
                        label = AnnouncementCategory.safeValueOf(announcement.category).label
                    )
                    if (isArchived) {
                        InfoBadge(
                            label = "Archived",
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
                    text = "By ${announcement.authorName}",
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
                        label = EventCategory.safeValueOf(event.category).label,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (isArchived) {
                        InfoBadge(
                            label = "Archived",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (isClosed) {
                        InfoBadge(
                            label = "Closed",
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
                    when {
                        isArchived -> {
                            FilledTonalButton(onClick = {}, enabled = false) {
                                Text("Archived")
                            }
                        }
                        isClosed -> {
                            FilledTonalButton(onClick = {}, enabled = false) {
                                Text("Closed")
                            }
                        }
                        joined -> {
                            FilledTonalButton(
                                onClick = onToggleRsvp,
                                modifier = Modifier.testTag("rsvp_event_button_${event.id}")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Going")
                            }
                        }
                        else -> {
                            Button(
                                onClick = onToggleRsvp,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.testTag("rsvp_event_button_${event.id}")
                            ) {
                                Text("RSVP")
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
                    text = "Visit & Contact",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                InfoBadge(
                    label = "Open 24/7",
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
                    Text("Directions")
                }
                FilledTonalButton(
                    onClick = {
                        val tel = phone.replace(" ", "")
                        launchSafe(
                            Intent(Intent.ACTION_DIAL, Uri.parse("tel:$tel")),
                            "Phone: $phone"
                        )
                    },
                    modifier = Modifier.testTag("contact_call_button")
                ) {
                    Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Call")
                }
                OutlinedButton(
                    onClick = {
                        launchSafe(
                            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")),
                            "Email: $email"
                        )
                    },
                    modifier = Modifier.testTag("contact_email_button")
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Email")
                }
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Plus Code", plusCode))
                        Toast.makeText(context, "Copied Plus Code: $plusCode", Toast.LENGTH_SHORT).show()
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
                            "Masjid Al-Ummah Facebook Page"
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
                if (initial != null) "Edit Announcement" else "Post Announcement",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("announcement_title_input")
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Message") },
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
                            label = { Text(cat.label) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pin to top", style = MaterialTheme.typography.bodyMedium)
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
                Text(if (initial != null) "Save Changes" else "Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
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
                if (initial != null) "Edit Mosque Event" else "Create Mosque Event",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Event Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateLabel,
                        onValueChange = { dateLabel = it },
                        label = { Text("Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text("Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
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
                            label = { Text(cat.label) }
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
                Text(if (initial != null) "Save Changes" else "Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
