package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AdminAccessRequest
import com.example.data.AttendanceCategory
import com.example.data.AttendanceRecord
import com.example.data.DonationRecord
import com.example.data.FundType
import com.example.data.InternalNotice
import com.example.data.MemberPrivateInfo
import com.example.data.MemberProfile
import com.example.data.MemberRole
import com.example.data.MosqueInfoData
import com.example.data.NoticeAudience
import com.example.data.NotificationHelper
import com.example.data.PaymentMethod
import com.example.data.PaymentSettings
import com.example.data.PostReport
import com.example.data.PostReportReason
import com.example.data.ServiceRequest
import com.example.data.ServiceRequestCategory
import com.example.data.UiState
import com.example.ui.MasjidViewModel
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.PaymentSettingsDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.UpdateNisabDialog
import com.example.ui.components.formatMoney
import com.example.ui.components.formatMoneyFromCents
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldGlassButton
import com.example.ui.theme.EmeraldMutedText
import com.example.widget.QuranVerseWidgetHelper

@Composable
fun ManageScreen(
    viewModel: MasjidViewModel,
    onSignOut: () -> Unit,
    onOpenGemini: () -> Unit = {}
) {
    val context = LocalContext.current
    val profileState by viewModel.memberProfileState.collectAsStateWithLifecycle()
    val privateState by viewModel.memberPrivateInfoState.collectAsStateWithLifecycle()
    val attendanceState by viewModel.attendanceState.collectAsStateWithLifecycle()
    val noticesState by viewModel.internalNoticesState.collectAsStateWithLifecycle()
    val allMembersState by viewModel.allMembersState.collectAsStateWithLifecycle()
    val allDonationsState by viewModel.allDonationsForAdminState.collectAsStateWithLifecycle()
    val allRequestsState by viewModel.allServiceRequestsForAdminState.collectAsStateWithLifecycle()
    val allAdminRequestsState by viewModel.allAdminRequestsState.collectAsStateWithLifecycle()
    val myAdminRequestState by viewModel.myAdminRequestState.collectAsStateWithLifecycle()
    val feedPostsState by viewModel.feedPostsState.collectAsStateWithLifecycle()
    val campaignsState by viewModel.campaignsState.collectAsStateWithLifecycle()
    val academyQuestionsState by viewModel.academyQuestionsState.collectAsStateWithLifecycle()
    val prayerAlertsEnabled by viewModel.prayerAlertsEnabled.collectAsStateWithLifecycle()
    val feedAlertsEnabled by viewModel.feedAlertsEnabled.collectAsStateWithLifecycle()
    val adhkarAlertsEnabled by viewModel.adhkarAlertsEnabled.collectAsStateWithLifecycle()
    val dawahAlertsEnabled by viewModel.dawahAlertsEnabled.collectAsStateWithLifecycle()
    val pushSyncReady by viewModel.pushSyncReady.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val paymentSettings by viewModel.paymentSettingsState.collectAsStateWithLifecycle()
    val allPostReportsState by viewModel.allPostReportsState.collectAsStateWithLifecycle()
    val liveNisabQuote by viewModel.liveNisabQuote.collectAsStateWithLifecycle()
    val isFetchingNisab by viewModel.isFetchingNisab.collectAsStateWithLifecycle()
    val nisabFetchError by viewModel.nisabFetchError.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val privateInfo = (privateState as? UiState.Success)?.data
    val myAdminRequest = (myAdminRequestState as? UiState.Success)?.data

    var showProfileDialog by remember { mutableStateOf(false) }
    var showAttendanceDialog by remember { mutableStateOf(false) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var showPaymentSettingsDialog by remember { mutableStateOf(false) }
    var showNisabDialog by remember { mutableStateOf(false) }
    var approveTargetRequest by remember { mutableStateOf<AdminAccessRequest?>(null) }
    var reviewDonationTarget by remember { mutableStateOf<Pair<DonationRecord, Boolean>?>(null) }
    var removeReportedPostTarget by remember { mutableStateOf<PostReport?>(null) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    var showAllAttendance by remember { mutableStateOf(false) }
    var showAllNotices by remember { mutableStateOf(false) }
    var showAllAdminRequests by remember { mutableStateOf(false) }
    var showAllPostReports by remember { mutableStateOf(false) }
    var showAllDonations by remember { mutableStateOf(false) }
    var showAllServiceRequests by remember { mutableStateOf(false) }
    var showAllMembers by remember { mutableStateOf(false) }

    var deletingAttendance by remember { mutableStateOf<AttendanceRecord?>(null) }
    var deletingNotice by remember { mutableStateOf<InternalNotice?>(null) }
    var deletingAdminRequest by remember { mutableStateOf<AdminAccessRequest?>(null) }
    var deletingPostReport by remember { mutableStateOf<PostReport?>(null) }
    var deletingDonation by remember { mutableStateOf<DonationRecord?>(null) }
    var deletingServiceRequestAdmin by remember { mutableStateOf<ServiceRequest?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotificationAction?.invoke()
        }
        pendingNotificationAction = null
    }

    val ensurePermissionThen: (() -> Unit) -> Unit = { action ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            pendingNotificationAction = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = when (currentRole) {
                            MemberRole.ADMIN -> "Admin & Management"
                            MemberRole.TREASURER -> "Treasury & Member Hub"
                            MemberRole.EDUCATOR -> "Educator & Member Hub"
                            MemberRole.VOLUNTEER -> "Volunteer & Member Hub"
                            MemberRole.MEMBER -> "Member Hub"
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (currentRole == MemberRole.ADMIN) {
                            "Official governance, announcements & legal notices · ${MosqueInfoData.communityLeaderName}"
                        } else {
                            currentRole.summary
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Member Registration & Identity Card
            item {
                val role = currentRole
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = DeepEmeraldCard,
                        contentColor = Color.White
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(ChampagneGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = (profile?.displayName ?: viewModel.currentUserName)
                                    .split(' ')
                                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                                    .take(2)
                                    .joinToString("")
                                    .ifEmpty { "MU" }
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ChampagneGoldInk,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile?.displayName ?: viewModel.currentUserName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = viewModel.currentUserEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldMutedText
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                InfoBadge(
                                    label = role.label,
                                    containerColor = ChampagneGold,
                                    contentColor = ChampagneGoldInk
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = role.summary,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldMutedText
                                )
                            }
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier.testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = "Sign out",
                                    tint = ChampagneGold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (profile == null) "Complete your registration" else "Household of ${profile.householdSize}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = ChampagneGold)
                                    Text(
                                        text = if (privateInfo?.phone.isNullOrBlank()) "Private contact details protected" else "Contact verified · Private",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldMutedText
                                    )
                                }
                            }
                            FilledTonalButton(
                                onClick = { showProfileDialog = true },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = EmeraldGlassButton,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("edit_member_profile_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (profile == null) "Register" else "Edit")
                            }
                        }
                    }
                }
            }

            // Applicant Admin Request Status Banner (if user applied while waiting in member mode)
            if (!viewModel.adminAccess && myAdminRequest != null) {
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Admin Account: ${myAdminRequest.status}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Text(
                                text = myAdminRequest.adminMessage.ifBlank {
                                    if (myAdminRequest.status == "PENDING") {
                                        "Your ${myAdminRequest.requestedTitle} application is awaiting leadership approval in the database."
                                    } else {
                                        "Contact mosque leadership for more details."
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // Realtime Device Notifications Card
            item {
                NotificationPreferencesCard(
                    prayerAlertsEnabled = prayerAlertsEnabled,
                    feedAlertsEnabled = feedAlertsEnabled,
                    adhkarAlertsEnabled = adhkarAlertsEnabled,
                    dawahAlertsEnabled = dawahAlertsEnabled,
                    pushSyncReady = pushSyncReady,
                    onTogglePrayerAlerts = { enabled ->
                        if (enabled) ensurePermissionThen { viewModel.togglePrayerAlerts(true) }
                        else viewModel.togglePrayerAlerts(false)
                    },
                    onToggleFeedAlerts = { enabled ->
                        if (enabled) ensurePermissionThen { viewModel.toggleFeedAlerts(true) }
                        else viewModel.toggleFeedAlerts(false)
                    },
                    onToggleAdhkarAlerts = { enabled ->
                        if (enabled) ensurePermissionThen { viewModel.toggleAdhkarAlerts(true) }
                        else viewModel.toggleAdhkarAlerts(false)
                    },
                    onToggleDawahAlerts = { enabled ->
                        if (enabled) ensurePermissionThen { viewModel.toggleDawahAlerts(true) }
                        else viewModel.toggleDawahAlerts(false)
                    },
                    onPinQuranWidget = {
                        if (!QuranVerseWidgetHelper.requestPinWidget(context)) {
                            Toast.makeText(
                                context,
                                "Long-press your home screen and select Widgets -> Masjid Umar to pin Qur'an verses.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            }

            // Gemini Islamic Assistant Card
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(MaterialTheme.colorScheme.secondary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gemini Islamic Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Draft announcements, check Zakat guidance, or prepare ceremony checklists.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Button(
                            onClick = onOpenGemini,
                            modifier = Modifier.testTag("manage_open_gemini_button")
                        ) {
                            Text("Ask")
                        }
                    }
                }
            }

            // Attendance & Activity Check-In
            item {
                SectionHeader(
                    title = "Attendance & Activity",
                    subtitle = "Log Jumu'ah, classes, and volunteer hours",
                    actionLabel = "Check In",
                    onActionClick = { showAttendanceDialog = true }
                )
            }

            when (val state = attendanceState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.HowToReg,
                        title = "Attendance unavailable",
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.HowToReg,
                                title = "No check-ins recorded yet",
                                message = "Keep track of your Jumu'ah prayers, halaqas, and volunteer shifts.",
                                action = {
                                    Button(
                                        onClick = { showAttendanceDialog = true },
                                        modifier = Modifier.testTag("empty_check_in_button")
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Log Attendance")
                                    }
                                }
                            )
                        }
                    } else {
                        val visibleAttendance = if (showAllAttendance) state.data else state.data.take(3)
                        items(visibleAttendance, key = { it.id }) { record ->
                            AttendanceRowCard(
                                record = record,
                                onDelete = { deletingAttendance = record }
                            )
                        }
                        if (state.data.size > 3) {
                            item(key = "show_more_attendance") {
                                ShowMoreListButton(
                                    expanded = showAllAttendance,
                                    totalCount = state.data.size,
                                    testTag = "show_more_attendance_button",
                                    onClick = { showAllAttendance = !showAllAttendance }
                                )
                            }
                        }
                    }
                }
            }

            // Internal Communications Board
            item {
                val noticeSubtitle = when {
                    currentRole == MemberRole.ADMIN -> "Leadership, volunteers & member bulletins"
                    currentRole.canAccessLeadershipNotices -> "Community, Volunteer & Leadership bulletins"
                    currentRole.canAccessVolunteerNotices -> "Community & Volunteer team briefings"
                    else -> "Community-wide operational notices"
                }
                SectionHeader(
                    title = "Internal Communications",
                    subtitle = noticeSubtitle,
                    actionLabel = if (viewModel.adminAccess) "Post" else null,
                    onActionClick = if (viewModel.adminAccess) {
                        { showNoticeDialog = true }
                    } else null
                )
            }

            when (val state = noticesState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Forum,
                        title = "Notices unavailable",
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Forum,
                                title = "No internal notices",
                                message = "Volunteer briefings, committee updates, and operational memos appear here.",
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showNoticeDialog = true },
                                            modifier = Modifier.testTag("empty_post_notice_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Post Notice")
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        val visibleNotices = if (showAllNotices) state.data else state.data.take(3)
                        items(visibleNotices, key = { it.id }) { notice ->
                            InternalNoticeCard(
                                notice = notice,
                                canDelete = viewModel.adminAccess,
                                onDelete = { deletingNotice = notice }
                            )
                        }
                        if (state.data.size > 3) {
                            item(key = "show_more_notices") {
                                ShowMoreListButton(
                                    expanded = showAllNotices,
                                    totalCount = state.data.size,
                                    testTag = "show_more_notices_button",
                                    onClick = { showAllNotices = !showAllNotices }
                                )
                            }
                        }
                    }
                }
            }

            // Role-Specific Desk (Automatically updates live when member role changes)
            if (!viewModel.adminAccess && currentRole == MemberRole.EDUCATOR) {
                item {
                    RoleCapabilityBannerCard(
                        icon = Icons.Rounded.School,
                        title = "Madarassatu Educator Access Active",
                        description = "Your account has live faculty privileges: publish, edit, and archive Academy quiz questions and Madarassatu learning classes in the Programs tab, plus receive Leadership & Volunteer bulletins."
                    )
                }
            } else if (!viewModel.adminAccess && currentRole == MemberRole.VOLUNTEER) {
                item {
                    RoleCapabilityBannerCard(
                        icon = Icons.Rounded.VolunteerActivism,
                        title = "Volunteer Service Team Active",
                        description = "You receive Volunteer team briefings and instant push alerts for mosque community events, service drives, and emergency announcements."
                    )
                }
            } else if (!viewModel.adminAccess && currentRole == MemberRole.TREASURER) {
                val donationsList = (allDonationsState as? UiState.Success)?.data ?: emptyList()
                val verifiedRaisedCents = donationsList
                    .filter { it.status == "VERIFIED" || it.status == "RECORDED" }
                    .sumOf { it.amountCents }
                val pendingReceipts = donationsList.count { it.status == "PENDING_REVIEW" }

                item {
                    SectionHeader(
                        title = "Baitul Mal Treasurer Desk",
                        subtitle = "Live receipt verification, accounts & Nisab stewardship"
                    )
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminKpiTile(
                            label = "Verified Funds",
                            value = formatMoneyFromCents(verifiedRaisedCents, paymentSettings.currencyCode.ifBlank { "XAF" }),
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiTile(
                            label = "Pending Receipts",
                            value = "$pendingReceipts",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    AdminPaymentConfigCard(
                        settings = paymentSettings,
                        onConfigure = { showPaymentSettingsDialog = true },
                        onUpdateNisab = {
                            viewModel.clearNisabError()
                            showNisabDialog = true
                        }
                    )
                }
                item {
                    SectionHeader(
                        title = "Donations & Receipt Review",
                        subtitle = if (pendingReceipts > 0) "$pendingReceipts pasted SMS receipt(s) awaiting review" else "Review USSD receipts to verify & credit campaigns"
                    )
                }
                when (val dState = allDonationsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Payments,
                            title = "Ledger unavailable",
                            message = dState.message
                        )
                    }
                    is UiState.Success -> {
                        if (dState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Payments,
                                    title = "No contributions submitted yet",
                                    message = "When members pay and paste their USSD/SMS receipt, it appears here live for verification."
                                )
                            }
                        } else {
                            val visibleDonations = if (showAllDonations) dState.data else dState.data.take(3)
                            items(visibleDonations, key = { "trs_don_${it.id}" }) { donation ->
                                AdminDonationLedgerRow(
                                    donation = donation,
                                    canDelete = false,
                                    onVerify = { reviewDonationTarget = donation to true },
                                    onReject = { reviewDonationTarget = donation to false },
                                    onDelete = {}
                                )
                            }
                            if (dState.data.size > 3) {
                                item(key = "show_more_trs_donations") {
                                    ShowMoreListButton(
                                        expanded = showAllDonations,
                                        totalCount = dState.data.size,
                                        testTag = "show_more_trs_donations_button",
                                        onClick = { showAllDonations = !showAllDonations }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Realtime Admin Command Dashboard
            if (viewModel.adminAccess) {
                val membersList = (allMembersState as? UiState.Success)?.data ?: emptyList()
                val donationsList = (allDonationsState as? UiState.Success)?.data ?: emptyList()
                val requestsList = (allRequestsState as? UiState.Success)?.data ?: emptyList()
                val postsList = (feedPostsState as? UiState.Success)?.data ?: emptyList()
                val campaignsList = (campaignsState as? UiState.Success)?.data ?: emptyList()
                val academyList = (academyQuestionsState as? UiState.Success)?.data ?: emptyList()
                val reportsList = (allPostReportsState as? UiState.Success)?.data ?: emptyList()

                val verifiedRaisedCents = donationsList
                    .filter { it.status == "VERIFIED" || it.status == "RECORDED" }
                    .sumOf { it.amountCents }
                val pendingReceiptsCount = donationsList.count { it.status == "PENDING_REVIEW" }
                val activeCampaignsCount = campaignsList.count { it.status == "ACTIVE" }
                val pendingRequestsCount = requestsList.count { it.status != "RESOLVED" }
                val openReportsCount = reportsList.count { it.status == "OPEN" }

                item {
                    SectionHeader(
                        title = "Realtime Admin Dashboard",
                        subtitle = "Live Firestore metrics across all members & verified funds"
                    )
                }

                item {
                    AdminCommandKpiGrid(
                        membersCount = membersList.size,
                        postsCount = postsList.size,
                        verifiedDonationsCents = verifiedRaisedCents,
                        currencyCode = paymentSettings.currencyCode.ifBlank { "XAF" },
                        pendingReceiptsCount = pendingReceiptsCount,
                        activeCampaignsCount = activeCampaignsCount,
                        pendingRequestsCount = pendingRequestsCount,
                        academyQuestionsCount = academyList.size,
                        openReportsCount = openReportsCount
                    )
                }

                // Payment Accounts & USSD Instructions Configuration Card
                item {
                    AdminPaymentConfigCard(
                        settings = paymentSettings,
                        onConfigure = { showPaymentSettingsDialog = true },
                        onUpdateNisab = {
                            viewModel.clearNisabError()
                            showNisabDialog = true
                        }
                    )
                }

                // Live Admin Account Approvals Queue
                item {
                    val pendingAdmins = ((allAdminRequestsState as? UiState.Success)?.data ?: emptyList()).count { it.status == "PENDING" }
                    SectionHeader(
                        title = "Admin Account Approvals",
                        subtitle = if (pendingAdmins > 0) "$pendingAdmins awaiting your approval" else "Approve or decline leadership account requests"
                    )
                }
                when (val aState = allAdminRequestsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.VerifiedUser,
                            title = "Approvals unavailable",
                            message = aState.message
                        )
                    }
                    is UiState.Success -> {
                        if (aState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.VerifiedUser,
                                    title = "No admin requests yet",
                                    message = "When someone requests an Admin account on the portal, it appears here live for approval."
                                )
                            }
                        } else {
                            val visibleAdminReqs = if (showAllAdminRequests) aState.data else aState.data.take(3)
                            items(visibleAdminReqs, key = { "adm_app_${it.uid}" }) { req ->
                                AdminApprovalRequestCard(
                                    request = req,
                                    onApprove = { approveTargetRequest = req },
                                    onReject = {
                                        viewModel.rejectAdminRequest(
                                            req,
                                            "Your admin access request was declined at this time. Please contact mosque leadership for verification."
                                        )
                                    },
                                    onDelete = { deletingAdminRequest = req }
                                )
                            }
                            if (aState.data.size > 3) {
                                item(key = "show_more_admin_requests") {
                                    ShowMoreListButton(
                                        expanded = showAllAdminRequests,
                                        totalCount = aState.data.size,
                                        testTag = "show_more_admin_requests_button",
                                        onClick = { showAllAdminRequests = !showAllAdminRequests }
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Community Moderation Queue (Reported Feed Posts)
                item {
                    SectionHeader(
                        title = "Community Moderation Queue",
                        subtitle = if (openReportsCount > 0) "$openReportsCount flagged post(s) awaiting review" else "Review posts flagged by community members"
                    )
                }
                when (val repState = allPostReportsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Flag,
                            title = "Moderation queue unavailable",
                            message = repState.message
                        )
                    }
                    is UiState.Success -> {
                        if (repState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Flag,
                                    title = "All clear — no flagged posts",
                                    message = "When members report a feed post, it appears here live for leadership review."
                                )
                            }
                        } else {
                            val visibleReports = if (showAllPostReports) repState.data else repState.data.take(3)
                            items(visibleReports, key = { "rep_${it.id}" }) { report ->
                                AdminPostReportCard(
                                    report = report,
                                    onRemovePost = { removeReportedPostTarget = report },
                                    onDismiss = {
                                        viewModel.resolvePostReport(
                                            report = report,
                                            newStatus = "DISMISSED",
                                            resolutionNote = "Reviewed by admin; post complies with community guidelines.",
                                            removePost = false
                                        )
                                    },
                                    onDelete = { deletingPostReport = report }
                                )
                            }
                            if (repState.data.size > 3) {
                                item(key = "show_more_post_reports") {
                                    ShowMoreListButton(
                                        expanded = showAllPostReports,
                                        totalCount = repState.data.size,
                                        testTag = "show_more_post_reports_button",
                                        onClick = { showAllPostReports = !showAllPostReports }
                                    )
                                }
                            }
                        }
                    }
                }

                // Live All-Donations Receipt Review Queue
                item {
                    val pendingReceipts = ((allDonationsState as? UiState.Success)?.data ?: emptyList()).count { it.status == "PENDING_REVIEW" }
                    SectionHeader(
                        title = "Donations & Receipt Review",
                        subtitle = if (pendingReceipts > 0) "$pendingReceipts pasted SMS receipt(s) awaiting review" else "Review USSD receipts to verify & update totals"
                    )
                }
                when (val dState = allDonationsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Payments,
                            title = "Ledger unavailable",
                            message = dState.message
                        )
                    }
                    is UiState.Success -> {
                        if (dState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Payments,
                                    title = "No contributions submitted yet",
                                    message = "When members pay and paste their USSD/SMS receipt, it appears here live for review."
                                )
                            }
                        } else {
                            val visibleDonations = if (showAllDonations) dState.data else dState.data.take(3)
                            items(visibleDonations, key = { "adm_don_${it.id}" }) { donation ->
                                AdminDonationLedgerRow(
                                    donation = donation,
                                    canDelete = true,
                                    onVerify = { reviewDonationTarget = donation to true },
                                    onReject = { reviewDonationTarget = donation to false },
                                    onDelete = { deletingDonation = donation }
                                )
                            }
                            if (dState.data.size > 3) {
                                item(key = "show_more_adm_donations") {
                                    ShowMoreListButton(
                                        expanded = showAllDonations,
                                        totalCount = dState.data.size,
                                        testTag = "show_more_adm_donations_button",
                                        onClick = { showAllDonations = !showAllDonations }
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Ceremony & Aid Queue
                item {
                    SectionHeader(
                        title = "Ceremony & Aid Queue",
                        subtitle = "Nikah, Aqiqah, counseling & Baitul Mal requests"
                    )
                }
                when (val rState = allRequestsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.SupportAgent,
                            title = "Queue unavailable",
                            message = rState.message
                        )
                    }
                    is UiState.Success -> {
                        if (rState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.SupportAgent,
                                    title = "No pending requests",
                                    message = "Confidential member requests will appear in real time for leadership review."
                                )
                            }
                        } else {
                            val visibleReqs = if (showAllServiceRequests) rState.data else rState.data.take(3)
                            items(visibleReqs, key = { "adm_req_${it.userId}_${it.id}" }) { req ->
                                AdminServiceRequestQueueCard(
                                    request = req,
                                    onUpdateStatus = { newStatus ->
                                        viewModel.updateServiceRequestStatus(req.userId, req.id, newStatus)
                                    },
                                    onDelete = { deletingServiceRequestAdmin = req }
                                )
                            }
                            if (rState.data.size > 3) {
                                item(key = "show_more_service_requests") {
                                    ShowMoreListButton(
                                        expanded = showAllServiceRequests,
                                        totalCount = rState.data.size,
                                        testTag = "show_more_service_requests_button",
                                        onClick = { showAllServiceRequests = !showAllServiceRequests }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Roles & Member Directory",
                        subtitle = "Admin view · Non-PII roster & role permissions"
                    )
                }
                when (val state = allMembersState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.AdminPanelSettings,
                            title = "Directory unavailable",
                            message = state.message
                        )
                    }
                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Person,
                                    title = "No registered members yet",
                                    message = "As community members register, you can manage their roles and committees here."
                                )
                            }
                        } else {
                            val visibleMembers = if (showAllMembers) state.data else state.data.take(3)
                            items(visibleMembers, key = { it.id }) { member ->
                                AdminMemberRoleRow(
                                    member = member,
                                    onRoleSelected = { newRole ->
                                        viewModel.updateMemberRole(member.userId, newRole)
                                    }
                                )
                            }
                            if (state.data.size > 3) {
                                item(key = "show_more_members") {
                                    ShowMoreListButton(
                                        expanded = showAllMembers,
                                        totalCount = state.data.size,
                                        testTag = "show_more_members_button",
                                        onClick = { showAllMembers = !showAllMembers }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        MemberRegistrationDialog(
            initialName = profile?.displayName ?: viewModel.currentUserName,
            initialHousehold = (profile?.householdSize ?: 1L).toString(),
            initialSkills = profile?.skills ?: "",
            initialCommittee = profile?.committee ?: "",
            initialEmail = privateInfo?.email ?: viewModel.currentUserEmail,
            initialPhone = privateInfo?.phone ?: "",
            initialAddress = privateInfo?.address ?: "",
            initialEmergency = privateInfo?.emergencyContact ?: "",
            onDismiss = { showProfileDialog = false },
            onSave = { name, household, skills, committee, email, phone, address, emergency ->
                viewModel.saveMemberProfile(
                    displayName = name,
                    householdSize = household,
                    skills = skills,
                    committee = committee,
                    email = email,
                    phone = phone,
                    address = address,
                    emergencyContact = emergency,
                    existingProfile = profile
                )
                showProfileDialog = false
            }
        )
    }

    if (showAttendanceDialog) {
        LogAttendanceDialog(
            onDismiss = { showAttendanceDialog = false },
            onSubmit = { title, cat, notes ->
                viewModel.logAttendance(title, cat, notes)
                showAttendanceDialog = false
            }
        )
    }

    if (showNoticeDialog) {
        PostNoticeDialog(
            onDismiss = { showNoticeDialog = false },
            onSubmit = { title, body, audience ->
                viewModel.postInternalNotice(title, body, audience)
                showNoticeDialog = false
            }
        )
    }

    approveTargetRequest?.let { applicant ->
        ApproveAdminDialog(
            request = applicant,
            onDismiss = { approveTargetRequest = null },
            onConfirm = { message ->
                viewModel.approveAdminRequest(applicant, message)
                approveTargetRequest = null
            }
        )
    }

    if (showPaymentSettingsDialog) {
        PaymentSettingsDialog(
            initial = paymentSettings,
            onDismiss = { showPaymentSettingsDialog = false },
            onSave = { updated ->
                viewModel.savePaymentSettings(updated)
                showPaymentSettingsDialog = false
            }
        )
    }

    if (showNisabDialog) {
        UpdateNisabDialog(
            settings = paymentSettings,
            liveQuote = liveNisabQuote,
            isFetching = isFetchingNisab,
            fetchError = nisabFetchError,
            onFetchLive = { currencyCode -> viewModel.fetchLiveNisab(currencyCode) },
            onDismiss = { showNisabDialog = false },
            onSave = { amount, standard, label ->
                viewModel.applyNisabBenchmark(amount, standard, label)
                showNisabDialog = false
            }
        )
    }

    removeReportedPostTarget?.let { report ->
        ConfirmDeleteDialog(
            title = "Remove Reported Post?",
            message = "This will permanently delete ${report.postAuthorName}'s post from the Community Feed and mark this report RESOLVED.",
            confirmLabel = "Remove Post",
            onDismiss = { removeReportedPostTarget = null },
            onConfirm = {
                viewModel.resolvePostReport(
                    report = report,
                    newStatus = "RESOLVED",
                    resolutionNote = "Post removed by mosque admin after moderation review.",
                    removePost = true
                )
                removeReportedPostTarget = null
            }
        )
    }

    reviewDonationTarget?.let { (donation, isApprove) ->
        ReviewDonationReceiptDialog(
            donation = donation,
            isApprove = isApprove,
            onDismiss = { reviewDonationTarget = null },
            onConfirm = { note ->
                if (isApprove) {
                    viewModel.verifyDonation(donation, note)
                } else {
                    viewModel.rejectDonation(donation, note)
                }
                reviewDonationTarget = null
            }
        )
    }

    deletingAttendance?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Attendance Check-In?",
            message = "Remove your \"${target.activityTitle}\" (${target.dateLabel}) check-in?",
            confirmLabel = "Delete",
            onDismiss = { deletingAttendance = null },
            onConfirm = {
                viewModel.deleteAttendance(target.id)
                deletingAttendance = null
            }
        )
    }

    deletingNotice?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Internal Notice?",
            message = "Remove \"${target.title}\" from the internal communications board?",
            confirmLabel = "Delete",
            onDismiss = { deletingNotice = null },
            onConfirm = {
                viewModel.deleteInternalNotice(target.id)
                deletingNotice = null
            }
        )
    }

    deletingAdminRequest?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Past Approval Record?",
            message = "Remove ${target.displayName}'s ${target.status.lowercase()} admin application from the archive?",
            confirmLabel = "Delete",
            onDismiss = { deletingAdminRequest = null },
            onConfirm = {
                viewModel.deleteAdminRequest(target.uid)
                deletingAdminRequest = null
            }
        )
    }

    deletingPostReport?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Report Record?",
            message = "Clear this ${target.status.lowercase()} moderation report from the queue?",
            confirmLabel = "Delete",
            onDismiss = { deletingPostReport = null },
            onConfirm = {
                viewModel.deletePostReport(target.id)
                deletingPostReport = null
            }
        )
    }

    deletingDonation?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Ledger Record?",
            message = "Permanently remove this ${target.status.lowercase().replace('_', ' ')} donation record from the queue?",
            confirmLabel = "Delete",
            onDismiss = { deletingDonation = null },
            onConfirm = {
                viewModel.deleteDonation(target.id)
                deletingDonation = null
            }
        )
    }

    deletingServiceRequestAdmin?.let { target ->
        ConfirmDeleteDialog(
            title = "Delete Resolved Request?",
            message = "Remove \"${target.subject}\" from the Ceremony & Aid queue?",
            confirmLabel = "Delete",
            onDismiss = { deletingServiceRequestAdmin = null },
            onConfirm = {
                viewModel.deleteServiceRequest(target.userId, target.id)
                deletingServiceRequestAdmin = null
            }
        )
    }
}

@Composable
private fun ShowMoreListButton(
    expanded: Boolean,
    totalCount: Int,
    previewCount: Int = 3,
    testTag: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (expanded) "Show less" else "Show all ($totalCount · +${totalCount - previewCount} more)",
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun AttendanceRowCard(
    record: AttendanceRecord,
    onDelete: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(record.activityTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "${AttendanceCategory.safeValueOf(record.category).label} · ${record.dateLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (record.notes.isNotBlank()) {
                    Text(record.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_attendance_${record.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete check-in",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InternalNoticeCard(
    notice: InternalNotice,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(
                    label = NoticeAudience.safeValueOf(notice.audience).label,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(notice.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (canDelete) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_notice_${notice.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete notice",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(notice.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(notice.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Text("— ${notice.authorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun AdminMemberRoleRow(
    member: MemberProfile,
    onRoleSelected: (MemberRole) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val currentRole = MemberRole.safeValueOf(member.role)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Column {
                    Text(member.displayName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = buildString {
                            append("Household ${member.householdSize}")
                            if (member.committee.isNotBlank()) append(" · ${member.committee}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.testTag("change_role_button_${member.userId}")
                ) {
                    Text(currentRole.label)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    MemberRole.entries.forEach { role ->
                        DropdownMenuItem(
                            text = { Text(role.label) },
                            onClick = {
                                expanded = false
                                if (role != currentRole) onRoleSelected(role)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberRegistrationDialog(
    initialName: String,
    initialHousehold: String,
    initialSkills: String,
    initialCommittee: String,
    initialEmail: String,
    initialPhone: String,
    initialAddress: String,
    initialEmergency: String,
    onDismiss: () -> Unit,
    onSave: (String, Long, String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var household by remember { mutableStateOf(initialHousehold) }
    var skills by remember { mutableStateOf(initialSkills) }
    var committee by remember { mutableStateOf(initialCommittee) }
    var email by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf(initialPhone) }
    var address by remember { mutableStateOf(initialAddress) }
    var emergency by remember { mutableStateOf(initialEmergency) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Member Registration", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("member_name_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = household, onValueChange = { household = it.filter(Char::isDigit) }, label = { Text("Household") }, singleLine = true, modifier = Modifier.weight(0.55f))
                    OutlinedTextField(value = committee, onValueChange = { committee = it }, label = { Text("Committee") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Skills / Interests") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Private Contact Info (Owner & Admin Only)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = emergency, onValueChange = { emergency = it }, label = { Text("Emergency Contact") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val size = household.toLongOrNull()?.coerceIn(1L, 30L) ?: 1L
                    onSave(name, size, skills, committee, email, phone, address, emergency)
                },
                enabled = name.trim().length >= 2,
                modifier = Modifier.testTag("save_member_profile_button")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LogAttendanceDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, AttendanceCategory, String) -> Unit
) {
    var title by remember { mutableStateOf("Jumu'ah Prayer") }
    var category by remember { mutableStateOf(AttendanceCategory.JUMUAH) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Check In Attendance", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AttendanceCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                title = cat.label
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Activity") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("attendance_title_input"))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, category, notes) },
                enabled = title.trim().length >= 3,
                modifier = Modifier.testTag("submit_attendance_button")
            ) { Text("Record") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun PostNoticeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, NoticeAudience) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf(NoticeAudience.ALL_MEMBERS) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post Internal Notice", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoticeAudience.entries.forEach { aud ->
                        FilterChip(selected = audience == aud, onClick = { audience = aud }, label = { Text(aud.label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, body, audience) },
                enabled = title.trim().length >= 3 && body.trim().length >= 5,
                modifier = Modifier.testTag("submit_notice_button")
            ) { Text("Post") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun RoleCapabilityBannerCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().testTag("role_capability_banner"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                )
            }
        }
    }
}

@Composable
private fun NotificationPreferencesCard(
    prayerAlertsEnabled: Boolean,
    feedAlertsEnabled: Boolean,
    adhkarAlertsEnabled: Boolean,
    dawahAlertsEnabled: Boolean,
    pushSyncReady: Boolean,
    onTogglePrayerAlerts: (Boolean) -> Unit,
    onToggleFeedAlerts: (Boolean) -> Unit,
    onToggleAdhkarAlerts: (Boolean) -> Unit,
    onToggleDawahAlerts: (Boolean) -> Unit,
    onPinQuranWidget: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Realtime & Offline Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (pushSyncReady) {
                            "Online FCM push + offline daily alarms active"
                        } else {
                            "Syncing background push (FCM) · Offline alarms ready"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (pushSyncReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily Prayer Alerts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Scheduled Adhan · Restores automatically after restart", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = prayerAlertsEnabled,
                    onCheckedChange = onTogglePrayerAlerts,
                    modifier = Modifier.testTag("manage_prayer_alerts_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Morning & Evening Adhkar", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Offline daily dhikr alarms at 6:15 AM & 5:30 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = adhkarAlertsEnabled,
                    onCheckedChange = onToggleAdhkarAlerts,
                    modifier = Modifier.testTag("manage_adhkar_alerts_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily Da'wah Reminder", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Offline Hadith & wisdom reflection each day at 12:45 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = dawahAlertsEnabled,
                    onCheckedChange = onToggleDawahAlerts,
                    modifier = Modifier.testTag("manage_dawah_alerts_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Announcements, Role & Feed Push", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Role-targeted push + live alerts when closed or online", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = feedAlertsEnabled,
                    onCheckedChange = onToggleFeedAlerts,
                    modifier = Modifier.testTag("manage_feed_alerts_switch")
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Home-Screen Qur'an Widget", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("Pin rotating Arabic & English verses right on your home screen", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(
                    onClick = onPinQuranWidget,
                    modifier = Modifier.testTag("manage_pin_quran_widget_button")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pin")
                }
            }
        }
    }
}

@Composable
private fun AdminCommandKpiGrid(
    membersCount: Int,
    postsCount: Int,
    verifiedDonationsCents: Long,
    currencyCode: String,
    pendingReceiptsCount: Int,
    activeCampaignsCount: Int,
    pendingRequestsCount: Int,
    academyQuestionsCount: Int,
    openReportsCount: Int
) {
    val currencyText = remember(verifiedDonationsCents, currencyCode) {
        formatMoneyFromCents(verifiedDonationsCents, currencyCode)
    }
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().testTag("admin_kpi_dashboard_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = DeepEmeraldCard,
            contentColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Dashboard, contentDescription = null, tint = ChampagneGold)
                Text(
                    text = "Live Command Metrics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile("Members", "$membersCount", Modifier.weight(1f), darkSurface = true)
                AdminKpiTile("Feed Posts", "$postsCount", Modifier.weight(1f), darkSurface = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile("Verified Raised", currencyText, Modifier.weight(1f), darkSurface = true)
                AdminKpiTile("Pending Receipts", "$pendingReceiptsCount", Modifier.weight(1f), darkSurface = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile("Active Funds", "$activeCampaignsCount", Modifier.weight(1f), darkSurface = true)
                AdminKpiTile("Pending Aid", "$pendingRequestsCount", Modifier.weight(1f), darkSurface = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile("Live Quiz Qs", "$academyQuestionsCount", Modifier.weight(1f), darkSurface = true)
                AdminKpiTile("Open Reports", "$openReportsCount", Modifier.weight(1f), darkSurface = true)
            }
        }
    }
}

@Composable
private fun AdminPaymentConfigCard(
    settings: PaymentSettings,
    onConfigure: () -> Unit,
    onUpdateNisab: () -> Unit
) {
    val activeCurrency = settings.currencyCode.ifBlank { "XAF" }
    val nisabDisplay = remember(settings.nisabAmount, activeCurrency) {
        formatMoney(settings.nisabAmount.toDouble(), activeCurrency)
    }
    val nisabMeta = remember(settings.nisabStandard, settings.nisabUpdatedLabel) {
        settings.nisabUpdatedLabel.ifBlank {
            when (settings.nisabStandard) {
                "GOLD" -> "Gold (85g)"
                "SILVER" -> "Silver (595g)"
                else -> "Manual benchmark"
            }
        }
    }
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().testTag("admin_payment_config_card"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Payment Accounts ($activeCurrency)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val summary = buildList {
                        if (settings.mtnMomoNumber.isNotBlank()) add("MTN MoMo")
                        if (settings.orangeMoneyNumber.isNotBlank()) add("Orange Money")
                        if (settings.bankAccountNumber.isNotBlank()) add("Bank")
                    }.joinToString(" · ").ifBlank { "No account details configured yet" }
                    Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(
                    onClick = onConfigure,
                    modifier = Modifier.testTag("manage_configure_payments_button")
                ) {
                    Text(if (settings.hasAnyAccountConfigured) "Edit" else "Set Up")
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Scale, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Zakat Nisab Benchmark", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$nisabDisplay · $nisabMeta",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onUpdateNisab,
                    modifier = Modifier.testTag("manage_update_nisab_button")
                ) {
                    Text("Nisab")
                }
            }
        }
    }
}

@Composable
private fun AdminPostReportCard(
    report: PostReport,
    onRemovePost: () -> Unit,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    val reasonLabel = PostReportReason.safeValueOf(report.reason).label
    val statusBg = when (report.status) {
        "RESOLVED" -> MaterialTheme.colorScheme.primaryContainer
        "DISMISSED" -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val statusFg = when (report.status) {
        "RESOLVED" -> MaterialTheme.colorScheme.onPrimaryContainer
        "DISMISSED" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onErrorContainer
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("admin_post_report_card_${report.id}"),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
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
                InfoBadge(
                    label = reasonLabel,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoBadge(
                        label = report.status,
                        containerColor = statusBg,
                        contentColor = statusFg
                    )
                    if (report.status != "OPEN") {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_post_report_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete report",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Text(
                text = "Post by ${report.postAuthorName.ifBlank { "Member" }}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (report.postExcerpt.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = report.postExcerpt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            Text(
                text = "Reported by ${report.reporterName.ifBlank { "Member" }} · ${report.dateLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (report.details.isNotBlank()) {
                Text(
                    text = "\"${report.details}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (report.status == "OPEN") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRemovePost,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f).testTag("remove_reported_post_button_${report.id}")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Remove Post")
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_post_report_button_${report.id}")
                    ) {
                        Text("Dismiss")
                    }
                }
            } else if (report.resolutionNote.isNotBlank()) {
                Text(
                    text = report.resolutionNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun AdminKpiTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (darkSurface) Color(0xFF0F4838) else MaterialTheme.colorScheme.surface,
        border = if (darkSurface) BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)) else null
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (darkSurface) EmeraldMutedText else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (darkSurface) ChampagneGold else MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun AdminDonationLedgerRow(
    donation: DonationRecord,
    canDelete: Boolean,
    onVerify: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    val displayCurrency = donation.currency.ifBlank { "USD" }
    val amount = remember(donation.amountCents, displayCurrency) {
        formatMoneyFromCents(donation.amountCents, displayCurrency)
    }
    val method = PaymentMethod.safeValueOf(donation.paymentMethod)
    val statusBg = when (donation.status) {
        "VERIFIED", "RECORDED" -> MaterialTheme.colorScheme.primaryContainer
        "REJECTED" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val statusFg = when (donation.status) {
        "VERIFIED", "RECORDED" -> MaterialTheme.colorScheme.onPrimaryContainer
        "REJECTED" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier.fillMaxWidth().testTag("admin_donation_card_${donation.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(donation.donorName.ifBlank { "Community Donor" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${FundType.safeValueOf(donation.fundType).label} · ${method.shortLabel} · ${donation.dateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = amount,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        InfoBadge(
                            label = donation.status.replace('_', ' '),
                            containerColor = statusBg,
                            contentColor = statusFg
                        )
                    }
                    if (canDelete && donation.status != "PENDING_REVIEW" && donation.status != "RECORDED") {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_donation_${donation.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete donation record",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (donation.transactionRef.isNotBlank()) {
                Text(
                    text = "Ref: ${donation.transactionRef}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (donation.receiptMessage.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = donation.receiptMessage,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            if (donation.note.isNotBlank()) {
                Text("Note: ${donation.note}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (donation.status == "PENDING_REVIEW" || donation.status == "RECORDED") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onVerify,
                        modifier = Modifier.weight(1f).testTag("verify_donation_button_${donation.id}")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Verify & Credit")
                    }
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("reject_donation_button_${donation.id}")
                    ) {
                        Text("Decline")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewDonationReceiptDialog(
    donation: DonationRecord,
    isApprove: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val displayCurrency = donation.currency.ifBlank { "USD" }
    val formatted = formatMoneyFromCents(donation.amountCents, displayCurrency)
    var note by remember {
        mutableStateOf(
            if (isApprove) {
                "Verified $formatted receipt. JazakAllah Khair!"
            } else {
                "Could not match this USSD receipt message. Please double-check the SMS and resubmit."
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isApprove) "Verify Payment Receipt" else "Decline Receipt",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isApprove) {
                        "Confirm you received $formatted from ${donation.donorName}. This marks it VERIFIED and updates dashboard & campaign totals live."
                    } else {
                        "Notify ${donation.donorName} why this $formatted receipt could not be verified:"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Message to donor") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("review_donation_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(note) },
                colors = if (isApprove) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_review_donation_button")
            ) {
                Text(if (isApprove) "Confirm Verified" else "Send Decline")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AdminServiceRequestQueueCard(
    request: ServiceRequest,
    onUpdateStatus: (String) -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(label = ServiceRequestCategory.safeValueOf(request.category).label)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoBadge(
                        label = request.status.replace('_', ' '),
                        containerColor = if (request.status == "RESOLVED") {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                        contentColor = if (request.status == "RESOLVED") {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        }
                    )
                    if (request.status == "RESOLVED") {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_admin_service_request_${request.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete resolved request",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Text(request.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(request.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (request.status == "SUBMITTED") {
                    OutlinedButton(
                        onClick = { onUpdateStatus("IN_REVIEW") },
                        modifier = Modifier.testTag("review_request_${request.id}")
                    ) { Text("Mark In Review") }
                }
                if (request.status != "RESOLVED") {
                    Button(
                        onClick = { onUpdateStatus("RESOLVED") },
                        modifier = Modifier.testTag("resolve_request_${request.id}")
                    ) { Text("Mark Resolved") }
                }
            }
        }
    }
}

@Composable
private fun AdminApprovalRequestCard(
    request: AdminAccessRequest,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("admin_approval_card_${request.uid}"),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(
                    label = request.requestedTitle.ifBlank { "Mosque Admin" },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoBadge(
                        label = request.status,
                        containerColor = when (request.status) {
                            "APPROVED" -> MaterialTheme.colorScheme.primaryContainer
                            "REJECTED" -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.tertiaryContainer
                        },
                        contentColor = when (request.status) {
                            "APPROVED" -> MaterialTheme.colorScheme.onPrimaryContainer
                            "REJECTED" -> MaterialTheme.colorScheme.onErrorContainer
                            else -> MaterialTheme.colorScheme.onTertiaryContainer
                        }
                    )
                    if (request.status != "PENDING") {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_admin_request_${request.uid}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete past approval",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Text(request.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = "${request.email} · Applied ${request.dateLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (request.note.isNotBlank()) {
                Text(request.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            }
            if (request.status == "PENDING") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f).testTag("approve_admin_button_${request.uid}")
                    ) {
                        Text("Approve & Notify")
                    }
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("reject_admin_button_${request.uid}")
                    ) {
                        Text("Decline")
                    }
                }
            }
        }
    }
}

@Composable
private fun ApproveAdminDialog(
    request: AdminAccessRequest,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var message by remember {
        mutableStateOf(
            "Assalamu Alaikum ${request.displayName.substringBefore(' ')}! Your Masjidul Umar Admin account (${request.requestedTitle}) has been approved. You can now access all admin tools."
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Approve Admin Account", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Grant full database admin privileges to ${request.displayName} (${request.email}) and send them this instant approval message:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Approval message") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("approve_admin_message_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(message) },
                enabled = message.trim().length >= 5,
                modifier = Modifier.testTag("confirm_approve_admin_button")
            ) {
                Text("Approve & Send")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}


