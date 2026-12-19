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
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Policy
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AdminAccessRequest
import com.example.data.AppLanguage
import com.example.data.AttendanceCategory
import com.example.data.AttendanceRecord
import com.example.data.DonationRecord
import com.example.data.FundType
import com.example.data.InternalNotice
import com.example.data.LocalAppLanguage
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
import com.example.data.tr
import com.example.data.trText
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
    currentLanguage: AppLanguage = AppLanguage.SYSTEM,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onSignOut: () -> Unit,
    onOpenGemini: () -> Unit = {}
) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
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
    val unreadNotifications by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val isDeletingAccount by viewModel.isDeletingAccount.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val privateInfo = (privateState as? UiState.Success)?.data
    val myAdminRequest = (myAdminRequestState as? UiState.Success)?.data

    var showProfileDialog by remember { mutableStateOf(false) }
    var showAttendanceDialog by remember { mutableStateOf(false) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var showPaymentSettingsDialog by remember { mutableStateOf(false) }
    var showNisabDialog by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showPrivacyPolicySheet by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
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
                            MemberRole.ADMIN -> stringResource(R.string.manage_title_admin)
                            MemberRole.TREASURER -> stringResource(R.string.manage_title_treasurer)
                            MemberRole.EDUCATOR -> stringResource(R.string.manage_title_educator)
                            MemberRole.VOLUNTEER -> stringResource(R.string.manage_title_volunteer)
                            MemberRole.MEMBER -> stringResource(R.string.manage_title_member)
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (currentRole == MemberRole.ADMIN) {
                            tr(
                                en = "Official governance, announcements & legal notices · ${MosqueInfoData.communityLeaderName}",
                                fr = "Gouvernance officielle, annonces et avis légaux · ${MosqueInfoData.communityLeaderName}",
                                ar = "الحوكمة الرسمية والإعلانات والإشعارات القانونية · ${MosqueInfoData.communityLeaderName}"
                            )
                        } else {
                            localizedMemberRoleSummary(currentRole)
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
                                    label = localizedMemberRoleLabel(role),
                                    containerColor = ChampagneGold,
                                    contentColor = ChampagneGoldInk
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = localizedMemberRoleSummary(role),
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
                                    contentDescription = tr("Sign out", "Se déconnecter", "تسجيل الخروج"),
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
                                    text = if (profile == null) {
                                        tr("Complete your registration", "Complétez votre inscription", "أكمل تسجيلك")
                                    } else {
                                        tr(
                                            en = "Household of ${profile.householdSize}",
                                            fr = "Foyer de ${profile.householdSize}",
                                            ar = "أسرة مكونة من ${profile.householdSize}"
                                        )
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = ChampagneGold)
                                    Text(
                                        text = if (privateInfo?.phone.isNullOrBlank()) {
                                            tr("Private contact details protected", "Coordonnées privées protégées", "بيانات الاتصال الخاصة محمية")
                                        } else {
                                            tr("Contact verified · Private", "Contact vérifié · Privé", "تم التحقق من الاتصال · خاص")
                                        },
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
                                Text(
                                    if (profile == null) tr("Register", "S'inscrire", "تسجيل")
                                    else tr("Edit", "Modifier", "تعديل")
                                )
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
                                    text = tr(
                                        en = "Admin Account: ${localizedAdminStatus(myAdminRequest.status)}",
                                        fr = "Compte Admin : ${localizedAdminStatus(myAdminRequest.status)}",
                                        ar = "حساب المسؤول: ${localizedAdminStatus(myAdminRequest.status)}"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Text(
                                text = myAdminRequest.adminMessage.ifBlank {
                                    if (myAdminRequest.status == "PENDING") {
                                        tr(
                                            en = "Your ${myAdminRequest.requestedTitle} application is awaiting leadership approval in the database.",
                                            fr = "Votre demande ${myAdminRequest.requestedTitle} attend l'approbation de la direction.",
                                            ar = "طلبك (${myAdminRequest.requestedTitle}) بانتظار موافقة إدارة المسجد في قاعدة البيانات."
                                        )
                                    } else {
                                        tr(
                                            en = "Contact mosque leadership for more details.",
                                            fr = "Contactez la direction de la mosquée pour plus de détails.",
                                            ar = "تواصل مع إدارة المسجد لمزيد من التفاصيل."
                                        )
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }
                }
            }

            // App Language Switcher Card (English / Français / العربية)
            item {
                LanguageSelectorCard(
                    currentLanguage = currentLanguage,
                    onSelectLanguage = onSelectLanguage
                )
            }

            // Notifications Inbox, Privacy Policy & Account Deletion Card
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().testTag("manage_privacy_card"),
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
                                imageVector = Icons.Rounded.Policy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("Notifications & Account Safety", "Notifications & Confidentialité", "الإشعارات وأمان الحساب"),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = tr(
                                        "View alerts inbox, review privacy policy, or delete your account & data",
                                        "Consultez vos alertes, la confidentialité ou supprimez votre compte",
                                        "اعرض سجل الإشعارات وسياسة الخصوصية أو احذف حسابك وبياناتك"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = { showNotificationsSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("manage_open_notifications_button")
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (unreadNotifications > 0) {
                                    tr(
                                        "In-App Notifications ($unreadNotifications unread)",
                                        "Notifications ($unreadNotifications non lues)",
                                        "الإشعارات ($unreadNotifications غير مقروءة)"
                                    )
                                } else {
                                    tr("In-App Notifications Inbox", "Boîte de notifications", "صندوق الإشعارات")
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showPrivacyPolicySheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_privacy_policy_button")
                            ) {
                                Icon(Icons.Rounded.Policy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Privacy Policy", "Confidentialité", "الخصوصية"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { showDeleteAccountDialog = true },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_delete_account_button")
                            ) {
                                Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Delete Account", "Supprimer compte", "حذف الحساب"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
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
                                trText(
                                    language = language,
                                    en = "Long-press your home screen and select Widgets -> Masjid Umar to pin Qur'an verses.",
                                    fr = "Appuyez longuement sur l'écran d'accueil puis sélectionnez Widgets -> Masjid Umar pour épingler les versets du Coran.",
                                    ar = "اضغط مطولًا على الشاشة الرئيسية واختر الأدوات المصغّرة -> مسجد عمر لتثبيت آيات القرآن."
                                ),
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
                                text = tr("Gemini Islamic Assistant", "Assistant islamique Gemini", "المساعد الإسلامي الذكي"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = tr(
                                    en = "Draft announcements, check Zakat guidance, or prepare ceremony checklists.",
                                    fr = "Rédigez des annonces, vérifiez la Zakat ou préparez les listes de cérémonies.",
                                    ar = "صياغة الإعلانات، أو مراجعة أحكام الزكاة، أو إعداد قوائم المناسبات."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Button(
                            onClick = onOpenGemini,
                            modifier = Modifier.testTag("manage_open_gemini_button")
                        ) {
                            Text(tr("Ask", "Demander", "اسأل"))
                        }
                    }
                }
            }

            // Attendance & Activity Check-In
            item {
                SectionHeader(
                    title = stringResource(R.string.manage_attendance_title),
                    subtitle = tr(
                        en = "Log Jumu'ah, classes, and volunteer hours",
                        fr = "Enregistrez Jumu'ah, les cours et le bénévolat",
                        ar = "سجّل صلاة الجمعة والدروس وساعات التطوع"
                    ),
                    actionLabel = tr("Check In", "Pointage", "تسجيل"),
                    onActionClick = { showAttendanceDialog = true }
                )
            }

            when (val state = attendanceState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.HowToReg,
                        title = tr("Attendance unavailable", "Présences indisponibles", "سجل الحضور غير متاح"),
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.HowToReg,
                                title = tr("No check-ins recorded yet", "Aucune présence enregistrée", "لم يتم تسجيل أي حضور بعد"),
                                message = tr(
                                    en = "Keep track of your Jumu'ah prayers, halaqas, and volunteer shifts.",
                                    fr = "Suivez vos prières du vendredi, vos halaqas et vos tours de bénévolat.",
                                    ar = "تتبع صلوات الجمعة وحلقات العلم ومناوبات التطوع."
                                ),
                                action = {
                                    Button(
                                        onClick = { showAttendanceDialog = true },
                                        modifier = Modifier.testTag("empty_check_in_button")
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(tr("Log Attendance", "Enregistrer", "تسجيل الحضور"))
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
                    currentRole == MemberRole.ADMIN -> tr(
                        en = "Leadership, volunteers & member bulletins",
                        fr = "Bulletins de la direction, des bénévoles et des membres",
                        ar = "نشرات الإدارة والمتطوعين والأعضاء"
                    )
                    currentRole.canAccessLeadershipNotices -> tr(
                        en = "Community, Volunteer & Leadership bulletins",
                        fr = "Bulletins communauté, bénévoles et direction",
                        ar = "نشرات المجتمع والمتطوعين والإدارة"
                    )
                    currentRole.canAccessVolunteerNotices -> tr(
                        en = "Community & Volunteer team briefings",
                        fr = "Briefings communauté et équipe bénévole",
                        ar = "إحاطات المجتمع وفريق التطوع"
                    )
                    else -> tr(
                        en = "Community-wide operational notices",
                        fr = "Avis opérationnels de la communauté",
                        ar = "إشعارات تشغيلية لجميع أفراد المجتمع"
                    )
                }
                SectionHeader(
                    title = stringResource(R.string.manage_notices_title),
                    subtitle = noticeSubtitle,
                    actionLabel = if (viewModel.adminAccess) tr("Post", "Publier", "نشر") else null,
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
                        title = tr("Notices unavailable", "Avis indisponibles", "الإشعارات غير متاحة"),
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Forum,
                                title = tr("No internal notices", "Aucun avis interne", "لا توجد إشعارات داخلية"),
                                message = tr(
                                    en = "Volunteer briefings, committee updates, and operational memos appear here.",
                                    fr = "Les briefings bénévoles, mises à jour de comités et notes internes apparaissent ici.",
                                    ar = "تظهر هنا إحاطات المتطوعين وتحديثات اللجان والمذكرات الداخلية."
                                ),
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showNoticeDialog = true },
                                            modifier = Modifier.testTag("empty_post_notice_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(tr("Post Notice", "Publier un avis", "نشر إشعار"))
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
                        title = tr(
                            en = "Madarassatu Educator Access Active",
                            fr = "Accès enseignant Madarassatu actif",
                            ar = "صلاحية معلم المدرسة نشطة"
                        ),
                        description = tr(
                            en = "Your account has live faculty privileges: publish, edit, and archive Academy quiz questions and Madarassatu learning classes in the Programs tab, plus receive Leadership & Volunteer bulletins.",
                            fr = "Votre compte dispose des droits d'enseignant : publier, modifier et archiver les quiz de l'Académie et les cours de la Madarassatu dans l'onglet Programmes, et recevoir les bulletins direction et bénévoles.",
                            ar = "يتمتع حسابك بصلاحيات الهيئة التعليمية: نشر وتعديل وأرشفة أسئلة المسابقة ودروس المدرسة في تبويب البرامج، واستلام نشرات الإدارة والمتطوعين."
                        )
                    )
                }
            } else if (!viewModel.adminAccess && currentRole == MemberRole.VOLUNTEER) {
                item {
                    RoleCapabilityBannerCard(
                        icon = Icons.Rounded.VolunteerActivism,
                        title = tr(
                            en = "Volunteer Service Team Active",
                            fr = "Équipe bénévole active",
                            ar = "فريق العمل التطوعي نشط"
                        ),
                        description = tr(
                            en = "You receive Volunteer team briefings and instant push alerts for mosque community events, service drives, and emergency announcements.",
                            fr = "Vous recevez les briefings bénévoles et les alertes instantanées pour les événements de la mosquée, les actions solidaires et les annonces urgentes.",
                            ar = "تتلقى إحاطات فريق المتطوعين والتنبيهات الفورية لفعاليات المسجد وحملات الخدمة والإعلانات الطارئة."
                        )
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
                        title = tr("Baitul Mal Treasurer Desk", "Bureau du trésorier Baitul Mal", "مكتب أمين مال بيت المال"),
                        subtitle = tr(
                            en = "Live receipt verification, accounts & Nisab stewardship",
                            fr = "Vérification des reçus, comptes et gestion du Nisab",
                            ar = "التحقق من الإيصالات والحسابات وإدارة النصاب"
                        )
                    )
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AdminKpiTile(
                            label = tr("Verified Funds", "Fonds vérifiés", "الأموال المؤكدة"),
                            value = formatMoneyFromCents(verifiedRaisedCents, paymentSettings.currencyCode.ifBlank { "XAF" }),
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiTile(
                            label = tr("Pending Receipts", "Reçus en attente", "إيصالات قيد المراجعة"),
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
                        title = tr("Donations & Receipt Review", "Dons et vérification des reçus", "التبرعات ومراجعة الإيصالات"),
                        subtitle = if (pendingReceipts > 0) {
                            tr(
                                en = "$pendingReceipts pasted SMS receipt(s) awaiting review",
                                fr = "$pendingReceipts reçu(s) SMS en attente de vérification",
                                ar = "$pendingReceipts إيصال(ات) SMS بانتظار المراجعة"
                            )
                        } else {
                            tr(
                                en = "Review USSD receipts to verify & credit campaigns",
                                fr = "Vérifiez les reçus USSD pour créditer les campagnes",
                                ar = "راجع إيصالات USSD للتأكيد وإضافة المبالغ للحملات"
                            )
                        }
                    )
                }
                when (val dState = allDonationsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Payments,
                            title = tr("Ledger unavailable", "Registre indisponible", "السجل غير متاح"),
                            message = dState.message
                        )
                    }
                    is UiState.Success -> {
                        if (dState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Payments,
                                    title = tr("No contributions submitted yet", "Aucune contribution reçue", "لم تُقدّم أي تبرعات بعد"),
                                    message = tr(
                                        en = "When members pay and paste their USSD/SMS receipt, it appears here live for verification.",
                                        fr = "Lorsque les membres collent leur reçu USSD/SMS, il apparaît ici pour vérification.",
                                        ar = "عندما يدفع الأعضاء ويلصقون إيصال USSD/SMS يظهر هنا مباشرة للتحقق."
                                    )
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
                        title = stringResource(R.string.manage_dashboard_title),
                        subtitle = tr(
                            en = "Live Firestore metrics across all members & verified funds",
                            fr = "Indicateurs en direct pour les membres et les fonds vérifiés",
                            ar = "إحصاءات فورية لجميع الأعضاء والأموال المؤكدة"
                        )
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
                        title = tr("Admin Account Approvals", "Approbations de comptes Admin", "موافقات حسابات المسؤولين"),
                        subtitle = if (pendingAdmins > 0) {
                            tr(
                                en = "$pendingAdmins awaiting your approval",
                                fr = "$pendingAdmins en attente de votre approbation",
                                ar = "$pendingAdmins بانتظار موافقتك"
                            )
                        } else {
                            tr(
                                en = "Approve or decline leadership account requests",
                                fr = "Approuvez ou refusez les demandes de direction",
                                ar = "قبول أو رفض طلبات حسابات الإدارة"
                            )
                        }
                    )
                }
                when (val aState = allAdminRequestsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.VerifiedUser,
                            title = tr("Approvals unavailable", "Approbations indisponibles", "الموافقات غير متاحة"),
                            message = aState.message
                        )
                    }
                    is UiState.Success -> {
                        if (aState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.VerifiedUser,
                                    title = tr("No admin requests yet", "Aucune demande Admin", "لا توجد طلبات إدارة بعد"),
                                    message = tr(
                                        en = "When someone requests an Admin account on the portal, it appears here live for approval.",
                                        fr = "Lorsqu'un utilisateur demande un compte Admin, la demande apparaît ici pour approbation.",
                                        ar = "عندما يطلب شخص حساب مسؤول من البوابة يظهر هنا مباشرة للموافقة."
                                    )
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
                                            trText(
                                                language = language,
                                                en = "Your admin access request was declined at this time. Please contact mosque leadership for verification.",
                                                fr = "Votre demande d'accès Admin a été refusée pour le moment. Contactez la direction de la mosquée.",
                                                ar = "تم رفض طلب صلاحية المسؤول حاليًا. يرجى التواصل مع إدارة المسجد للتحقق."
                                            )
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
                        title = tr("Community Moderation Queue", "File de modération", "قائمة مراجعة المحتوى"),
                        subtitle = if (openReportsCount > 0) {
                            tr(
                                en = "$openReportsCount flagged post(s) awaiting review",
                                fr = "$openReportsCount publication(s) signalée(s) en attente",
                                ar = "$openReportsCount منشور(ات) مُبلّغ عنها بانتظار المراجعة"
                            )
                        } else {
                            tr(
                                en = "Review posts flagged by community members",
                                fr = "Examinez les publications signalées par la communauté",
                                ar = "راجع المنشورات المُبلّغ عنها من أعضاء المجتمع"
                            )
                        }
                    )
                }
                when (val repState = allPostReportsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Flag,
                            title = tr("Moderation queue unavailable", "Modération indisponible", "قائمة المراجعة غير متاحة"),
                            message = repState.message
                        )
                    }
                    is UiState.Success -> {
                        if (repState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Flag,
                                    title = tr("All clear — no flagged posts", "Tout est clair — aucun signalement", "لا توجد منشورات مُبلّغ عنها"),
                                    message = tr(
                                        en = "When members report a feed post, it appears here live for leadership review.",
                                        fr = "Lorsqu'un membre signale une publication, elle apparaît ici pour examen.",
                                        ar = "عندما يبلّغ الأعضاء عن منشور يظهر هنا مباشرة لمراجعة الإدارة."
                                    )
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
                                            resolutionNote = trText(
                                                language = language,
                                                en = "Reviewed by admin; post complies with community guidelines.",
                                                fr = "Vérifié par l'admin ; la publication respecte les règles.",
                                                ar = "تمت المراجعة من المسؤول؛ المنشور مطابق لإرشادات المجتمع."
                                            ),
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
                        title = tr("Donations & Receipt Review", "Dons et vérification des reçus", "التبرعات ومراجعة الإيصالات"),
                        subtitle = if (pendingReceipts > 0) {
                            tr(
                                en = "$pendingReceipts pasted SMS receipt(s) awaiting review",
                                fr = "$pendingReceipts reçu(s) SMS en attente de vérification",
                                ar = "$pendingReceipts إيصال(ات) SMS بانتظار المراجعة"
                            )
                        } else {
                            tr(
                                en = "Review USSD receipts to verify & update totals",
                                fr = "Vérifiez les reçus USSD pour mettre à jour les totaux",
                                ar = "راجع إيصالات USSD للتأكيد وتحديث الإجماليات"
                            )
                        }
                    )
                }
                when (val dState = allDonationsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Payments,
                            title = tr("Ledger unavailable", "Registre indisponible", "السجل غير متاح"),
                            message = dState.message
                        )
                    }
                    is UiState.Success -> {
                        if (dState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Payments,
                                    title = tr("No contributions submitted yet", "Aucune contribution reçue", "لم تُقدّم أي تبرعات بعد"),
                                    message = tr(
                                        en = "When members pay and paste their USSD/SMS receipt, it appears here live for review.",
                                        fr = "Lorsque les membres collent leur reçu USSD/SMS, il apparaît ici pour examen.",
                                        ar = "عندما يدفع الأعضاء ويلصقون إيصال USSD/SMS يظهر هنا مباشرة للمراجعة."
                                    )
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
                        title = tr("Ceremony & Aid Queue", "Cérémonies et demandes d'aide", "طلبات المناسبات والمساعدات"),
                        subtitle = tr(
                            en = "Nikah, Aqiqah, counseling & Baitul Mal requests",
                            fr = "Nikah, Aqiqah, accompagnement et demandes Baitul Mal",
                            ar = "طلبات النكاح والعقيقة والاستشارات وبيت المال"
                        )
                    )
                }
                when (val rState = allRequestsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.SupportAgent,
                            title = tr("Queue unavailable", "File indisponible", "القائمة غير متاحة"),
                            message = rState.message
                        )
                    }
                    is UiState.Success -> {
                        if (rState.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.SupportAgent,
                                    title = tr("No pending requests", "Aucune demande en attente", "لا توجد طلبات معلّقة"),
                                    message = tr(
                                        en = "Confidential member requests will appear in real time for leadership review.",
                                        fr = "Les demandes confidentielles apparaîtront ici en temps réel pour examen.",
                                        ar = "ستظهر طلبات الأعضاء السرية هنا فورًا لمراجعة الإدارة."
                                    )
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
                        title = tr("Roles & Member Directory", "Rôles et annuaire des membres", "الأدوار ودليل الأعضاء"),
                        subtitle = tr(
                            en = "Admin view · Non-PII roster & role permissions",
                            fr = "Vue Admin · Liste des membres et permissions de rôle",
                            ar = "عرض المسؤول · قائمة الأعضاء وصلاحيات الأدوار"
                        )
                    )
                }
                when (val state = allMembersState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.AdminPanelSettings,
                            title = tr("Directory unavailable", "Annuaire indisponible", "الدليل غير متاح"),
                            message = state.message
                        )
                    }
                    is UiState.Success -> {
                        if (state.data.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Person,
                                    title = tr("No registered members yet", "Aucun membre inscrit", "لا يوجد أعضاء مسجلون بعد"),
                                    message = tr(
                                        en = "As community members register, you can manage their roles and committees here.",
                                        fr = "À mesure que les membres s'inscrivent, gérez leurs rôles et comités ici.",
                                        ar = "مع تسجيل أعضاء المجتمع يمكنك إدارة أدوارهم ولجانهم هنا."
                                    )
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

    if (showNotificationsSheet) {
        NotificationsSheet(
            viewModel = viewModel,
            onDismiss = { showNotificationsSheet = false }
        )
    }

    if (showPrivacyPolicySheet) {
        PrivacyPolicySheet(
            onOpenDeleteAccount = { showDeleteAccountDialog = true },
            onDismiss = { showPrivacyPolicySheet = false }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountDialog(
            userEmail = viewModel.currentUserEmail,
            isDeleting = isDeletingAccount,
            onDismiss = { showDeleteAccountDialog = false },
            onConfirmDelete = {
                viewModel.deleteAccount {
                    showDeleteAccountDialog = false
                    onSignOut()
                }
            }
        )
    }

    removeReportedPostTarget?.let { report ->
        ConfirmDeleteDialog(
            title = tr("Remove Reported Post?", "Supprimer la publication signalée ?", "حذف المنشور المُبلّغ عنه؟"),
            message = tr(
                en = "This will permanently delete ${report.postAuthorName}'s post from the Community Feed and mark this report RESOLVED.",
                fr = "Cela supprimera définitivement la publication de ${report.postAuthorName} du fil et marquera ce signalement comme RÉSOLU.",
                ar = "سيؤدي هذا إلى حذف منشور ${report.postAuthorName} نهائيًا من الساحة وتحديد البلاغ كـ «تم الحل»."
            ),
            confirmLabel = tr("Remove Post", "Supprimer", "حذف المنشور"),
            onDismiss = { removeReportedPostTarget = null },
            onConfirm = {
                viewModel.resolvePostReport(
                    report = report,
                    newStatus = "RESOLVED",
                    resolutionNote = trText(
                        language = language,
                        en = "Post removed by mosque admin after moderation review.",
                        fr = "Publication supprimée par l'administrateur après modération.",
                        ar = "تم حذف المنشور من قِبل مسؤول المسجد بعد المراجعة."
                    ),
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
            title = tr("Delete Attendance Check-In?", "Supprimer ce pointage ?", "حذف تسجيل الحضور؟"),
            message = tr(
                en = "Remove your \"${target.activityTitle}\" (${target.dateLabel}) check-in?",
                fr = "Supprimer votre pointage « ${target.activityTitle} » (${target.dateLabel}) ?",
                ar = "هل تريد حذف تسجيل «${target.activityTitle}» (${target.dateLabel})؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingAttendance = null },
            onConfirm = {
                viewModel.deleteAttendance(target.id)
                deletingAttendance = null
            }
        )
    }

    deletingNotice?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Internal Notice?", "Supprimer cet avis interne ?", "حذف الإشعار الداخلي؟"),
            message = tr(
                en = "Remove \"${target.title}\" from the internal communications board?",
                fr = "Supprimer « ${target.title} » du tableau interne ?",
                ar = "هل تريد حذف «${target.title}» من لوحة الإشعارات الداخلية؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingNotice = null },
            onConfirm = {
                viewModel.deleteInternalNotice(target.id)
                deletingNotice = null
            }
        )
    }

    deletingAdminRequest?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Past Approval Record?", "Supprimer cet ancien dossier ?", "حذف سجل الموافقة السابق؟"),
            message = tr(
                en = "Remove ${target.displayName}'s ${localizedAdminStatus(target.status)} admin application from the archive?",
                fr = "Supprimer la demande Admin (${localizedAdminStatus(target.status)}) de ${target.displayName} ?",
                ar = "هل تريد حذف طلب الإدارة (${localizedAdminStatus(target.status)}) الخاص بـ ${target.displayName}؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingAdminRequest = null },
            onConfirm = {
                viewModel.deleteAdminRequest(target.uid)
                deletingAdminRequest = null
            }
        )
    }

    deletingPostReport?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Report Record?", "Supprimer ce signalement ?", "حذف سجل البلاغ؟"),
            message = tr(
                en = "Clear this ${localizedReportStatus(target.status)} moderation report from the queue?",
                fr = "Effacer ce signalement (${localizedReportStatus(target.status)}) de la file ?",
                ar = "هل تريد مسح هذا البلاغ (${localizedReportStatus(target.status)}) من القائمة؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingPostReport = null },
            onConfirm = {
                viewModel.deletePostReport(target.id)
                deletingPostReport = null
            }
        )
    }

    deletingDonation?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Ledger Record?", "Supprimer cette écriture ?", "حذف سجل التبرع؟"),
            message = tr(
                en = "Permanently remove this ${localizedDonationStatus(target.status)} donation record from the queue?",
                fr = "Supprimer définitivement ce don (${localizedDonationStatus(target.status)}) de la file ?",
                ar = "هل تريد حذف سجل التبرع هذا (${localizedDonationStatus(target.status)}) نهائيًا من القائمة؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingDonation = null },
            onConfirm = {
                viewModel.deleteDonation(target.id)
                deletingDonation = null
            }
        )
    }

    deletingServiceRequestAdmin?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Resolved Request?", "Supprimer la demande traitée ?", "حذف الطلب المكتمل؟"),
            message = tr(
                en = "Remove \"${target.subject}\" from the Ceremony & Aid queue?",
                fr = "Supprimer « ${target.subject} » de la file cérémonies et aide ?",
                ar = "هل تريد حذف «${target.subject}» من قائمة المناسبات والمساعدات؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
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
            text = if (expanded) {
                tr("Show less", "Afficher moins", "عرض أقل")
            } else {
                tr(
                    en = "Show all ($totalCount · +${totalCount - previewCount} more)",
                    fr = "Tout afficher ($totalCount · +${totalCount - previewCount} de plus)",
                    ar = "عرض الكل ($totalCount · +${totalCount - previewCount} أخرى)"
                )
            },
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
                    text = "${localizedAttendanceCategory(AttendanceCategory.safeValueOf(record.category))} · ${record.dateLabel}",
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
                    contentDescription = tr("Delete check-in", "Supprimer le pointage", "حذف تسجيل الحضور"),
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
                    label = localizedNoticeAudience(NoticeAudience.safeValueOf(notice.audience)),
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
                                contentDescription = tr("Delete notice", "Supprimer l'avis", "حذف الإشعار"),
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
                            append(tr("Household ${member.householdSize}", "Foyer ${member.householdSize}", "الأسرة ${member.householdSize}"))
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
                    Text(localizedMemberRoleLabel(currentRole))
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    MemberRole.entries.forEach { role ->
                        DropdownMenuItem(
                            text = { Text(localizedMemberRoleLabel(role)) },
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
        title = { Text(tr("Member Registration", "Inscription du membre", "تسجيل العضو"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr("Full Name", "Nom complet", "الاسم الكامل")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("member_name_input"))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = household, onValueChange = { household = it.filter(Char::isDigit) }, label = { Text(tr("Household", "Foyer", "أفراد الأسرة")) }, singleLine = true, modifier = Modifier.weight(0.55f))
                    OutlinedTextField(value = committee, onValueChange = { committee = it }, label = { Text(tr("Committee", "Comité", "اللجنة")) }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text(tr("Skills / Interests", "Compétences / Intérêts", "المهارات / الاهتمامات")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text(tr("Private Contact Info (Owner & Admin Only)", "Coordonnées privées (membre et admin uniquement)", "معلومات الاتصال الخاصة (للمالك والمسؤول فقط)"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text(tr("Email", "E-mail", "البريد الإلكتروني")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text(tr("Phone", "Téléphone", "الهاتف")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(tr("Address", "Adresse", "العنوان")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = emergency, onValueChange = { emergency = it }, label = { Text(tr("Emergency Contact", "Contact d'urgence", "جهة اتصال للطوارئ")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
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
            ) { Text(tr("Save", "Enregistrer", "حفظ")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}

@Composable
private fun LogAttendanceDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, AttendanceCategory, String) -> Unit
) {
    val language = LocalAppLanguage.current
    var title by remember { mutableStateOf(trText(language, "Jumu'ah Prayer", "Prière du vendredi", "صلاة الجمعة")) }
    var category by remember { mutableStateOf(AttendanceCategory.JUMUAH) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Check In Attendance", "Enregistrer une présence", "تسجيل الحضور"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AttendanceCategory.entries.forEach { cat ->
                        val catLabel = localizedAttendanceCategory(cat)
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                title = catLabel
                            },
                            label = { Text(catLabel) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Activity", "Activité", "النشاط")) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("attendance_title_input"))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text(tr("Notes (optional)", "Notes (facultatif)", "ملاحظات (اختياري)")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, category, notes) },
                enabled = title.trim().length >= 3,
                modifier = Modifier.testTag("submit_attendance_button")
            ) { Text(tr("Record", "Enregistrer", "تسجيل")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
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
        title = { Text(tr("Post Internal Notice", "Publier un avis interne", "نشر إشعار داخلي"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Subject", "Objet", "الموضوع")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text(tr("Message", "Message", "الرسالة")) }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    NoticeAudience.entries.forEach { aud ->
                        FilterChip(
                            selected = audience == aud,
                            onClick = { audience = aud },
                            label = { Text(localizedNoticeAudience(aud)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, body, audience) },
                enabled = title.trim().length >= 3 && body.trim().length >= 5,
                modifier = Modifier.testTag("submit_notice_button")
            ) { Text(tr("Post", "Publier", "نشر")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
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
                        text = stringResource(R.string.manage_reminders_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (pushSyncReady) {
                            tr("Online FCM push + offline daily alarms active", "Push FCM en ligne + alarmes quotidiennes hors ligne actifs", "إشعارات FCM المتصلة + المنبهات اليومية دون إنترنت نشطة")
                        } else {
                            tr("Syncing background push (FCM) · Offline alarms ready", "Synchronisation push (FCM) · Alarmes hors ligne prêtes", "جارٍ مزامنة الإشعارات (FCM) · المنبهات دون إنترنت جاهزة")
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
                    Text(tr("Daily Prayer Alerts", "Alertes de prière quotidiennes", "تنبيهات الصلاة اليومية"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(tr("Scheduled Adhan · Restores automatically after restart", "Adhan programmé · Restauré automatiquement au redémarrage", "أذان مجدول · يُستعاد تلقائيًا بعد إعادة التشغيل"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = prayerAlertsEnabled,
                    onCheckedChange = onTogglePrayerAlerts,
                    modifier = Modifier.testTag("manage_prayer_alerts_switch")
                )
            }
            AdhanAudioSettingsPanel(modifier = Modifier.padding(top = 4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("Morning & Evening Adhkar", "Adhkar du matin et du soir", "أذكار الصباح والمساء"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(tr("Offline daily dhikr alarms at 6:15 AM & 5:30 PM", "Rappels de dhikr hors ligne à 6h15 et 17h30", "منبهات أذكار يومية دون إنترنت الساعة 6:15 ص و5:30 م"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Text(tr("Daily Da'wah Reminder", "Rappel Da'wah quotidien", "تذكير الدعوة اليومي"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(tr("Offline Hadith & wisdom reflection each day at 12:45 PM", "Hadith et réflexion hors ligne chaque jour à 12h45", "حديث وحكمة يومية دون إنترنت الساعة 12:45 ظهرًا"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Text(tr("Announcements, Role & Feed Push", "Notifications annonces, rôle et fil", "إشعارات الإعلانات والأدوار والساحة"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(tr("Role-targeted push + live alerts when closed or online", "Alertes ciblées par rôle en direct ou en arrière-plan", "إشعارات موجّهة حسب الدور وتنبيهات مباشرة"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    Text(tr("Home-Screen Qur'an Widget", "Widget Coran sur l'écran d'accueil", "أداة القرآن للشاشة الرئيسية"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(tr("Pin rotating Arabic & English verses right on your home screen", "Épinglez des versets rotatifs sur votre écran d'accueil", "ثبّت آيات متجددة بالعربية والترجمة على شاشتك الرئيسية"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(
                    onClick = onPinQuranWidget,
                    modifier = Modifier.testTag("manage_pin_quran_widget_button")
                ) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Pin", "Épingler", "تثبيت"))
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
                    text = tr("Live Command Metrics", "Indicateurs de pilotage", "مؤشرات القيادة المباشرة"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile(tr("Members", "Membres", "الأعضاء"), "$membersCount", Modifier.weight(1f), darkSurface = true)
                AdminKpiTile(tr("Feed Posts", "Publications", "المنشورات"), "$postsCount", Modifier.weight(1f), darkSurface = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile(tr("Verified Raised", "Collecté vérifié", "المجموع المؤكد"), currencyText, Modifier.weight(1f), darkSurface = true)
                AdminKpiTile(tr("Pending Receipts", "Reçus en attente", "إيصالات معلقة"), "$pendingReceiptsCount", Modifier.weight(1f), darkSurface = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile(tr("Active Funds", "Fonds actifs", "الحملات النشطة"), "$activeCampaignsCount", Modifier.weight(1f), darkSurface = true)
                AdminKpiTile(tr("Pending Aid", "Aides en attente", "طلبات المساعدة"), "$pendingRequestsCount", Modifier.weight(1f), darkSurface = true)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminKpiTile(tr("Live Quiz Qs", "Questions Quiz", "أسئلة المسابقة"), "$academyQuestionsCount", Modifier.weight(1f), darkSurface = true)
                AdminKpiTile(tr("Open Reports", "Signalements", "بلاغات مفتوحة"), "$openReportsCount", Modifier.weight(1f), darkSurface = true)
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
    val nisabMeta = settings.nisabUpdatedLabel.ifBlank {
        when (settings.nisabStandard) {
            "GOLD" -> tr("Gold (85g)", "Or (85g)", "ذهب (85غ)")
            "SILVER" -> tr("Silver (595g)", "Argent (595g)", "فضة (595غ)")
            else -> tr("Manual benchmark", "Référence manuelle", "معيار يدوي")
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
                    Text(
                        tr("Payment Accounts ($activeCurrency)", "Comptes de paiement ($activeCurrency)", "حسابات الدفع ($activeCurrency)"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val summary = buildList {
                        if (settings.mtnMomoNumber.isNotBlank()) add("MTN MoMo")
                        if (settings.orangeMoneyNumber.isNotBlank()) add("Orange Money")
                        if (settings.bankAccountNumber.isNotBlank()) add(tr("Bank", "Banque", "بنك"))
                    }.joinToString(" · ").ifBlank {
                        tr("No account details configured yet", "Aucun compte configuré", "لم يتم إعداد حسابات بعد")
                    }
                    Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(
                    onClick = onConfigure,
                    modifier = Modifier.testTag("manage_configure_payments_button")
                ) {
                    Text(
                        if (settings.hasAnyAccountConfigured) tr("Edit", "Modifier", "تعديل")
                        else tr("Set Up", "Configurer", "إعداد")
                    )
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
                    Text(
                        tr("Zakat Nisab Benchmark", "Référence Nisab Zakat", "معيار نصاب الزكاة"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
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
                    Text(tr("Nisab", "Nisab", "النصاب"))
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
    val reasonLabel = localizedPostReportReason(PostReportReason.safeValueOf(report.reason))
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
                        label = localizedReportStatus(report.status),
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
                                contentDescription = tr("Delete report", "Supprimer le signalement", "حذف البلاغ"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            val memberFallback = tr("Member", "Membre", "عضو")
            Text(
                text = tr(
                    en = "Post by ${report.postAuthorName.ifBlank { memberFallback }}",
                    fr = "Publication de ${report.postAuthorName.ifBlank { memberFallback }}",
                    ar = "منشور من ${report.postAuthorName.ifBlank { memberFallback }}"
                ),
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
                text = tr(
                    en = "Reported by ${report.reporterName.ifBlank { memberFallback }} · ${report.dateLabel}",
                    fr = "Signalé par ${report.reporterName.ifBlank { memberFallback }} · ${report.dateLabel}",
                    ar = "بلاغ من ${report.reporterName.ifBlank { memberFallback }} · ${report.dateLabel}"
                ),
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
                        Text(tr("Remove Post", "Supprimer", "حذف المنشور"))
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_post_report_button_${report.id}")
                    ) {
                        Text(tr("Dismiss", "Ignorer", "تجاهل"))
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
                    Text(
                        donation.donorName.ifBlank { tr("Community Donor", "Donateur de la communauté", "متبرع من المجتمع") },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${localizedFundType(FundType.safeValueOf(donation.fundType))} · ${localizedPaymentMethodShort(method)} · ${donation.dateLabel}",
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
                            label = localizedDonationStatus(donation.status),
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
                                contentDescription = tr("Delete donation record", "Supprimer l'enregistrement du don", "حذف سجل التبرع"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (donation.transactionRef.isNotBlank()) {
                Text(
                    text = tr("Ref: ${donation.transactionRef}", "Réf : ${donation.transactionRef}", "المرجع: ${donation.transactionRef}"),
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
                Text(
                    tr("Note: ${donation.note}", "Note : ${donation.note}", "ملاحظة: ${donation.note}"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                        Text(tr("Verify & Credit", "Vérifier et créditer", "تأكيد وإضافة"))
                    }
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("reject_donation_button_${donation.id}")
                    ) {
                        Text(tr("Decline", "Refuser", "رفض"))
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
    val language = LocalAppLanguage.current
    val displayCurrency = donation.currency.ifBlank { "USD" }
    val formatted = formatMoneyFromCents(donation.amountCents, displayCurrency)
    var note by remember(language, isApprove, formatted) {
        mutableStateOf(
            if (isApprove) {
                trText(
                    language = language,
                    en = "Verified $formatted receipt. JazakAllah Khair!",
                    fr = "Reçu de $formatted vérifié. JazakAllah Khair !",
                    ar = "تم التحقق من إيصال $formatted. جزاك الله خيرًا!"
                )
            } else {
                trText(
                    language = language,
                    en = "Could not match this USSD receipt message. Please double-check the SMS and resubmit.",
                    fr = "Impossible de vérifier ce reçu USSD. Veuillez revérifier le SMS et renvoyer.",
                    ar = "تعذّرت مطابقة رسالة إيصال USSD هذه. يرجى التحقق من الرسالة وإعادة الإرسال."
                )
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isApprove) {
                    tr("Verify Payment Receipt", "Vérifier le reçu de paiement", "التحقق من إيصال الدفع")
                } else {
                    tr("Decline Receipt", "Refuser le reçu", "رفض الإيصال")
                },
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isApprove) {
                        tr(
                            en = "Confirm you received $formatted from ${donation.donorName}. This marks it VERIFIED and updates dashboard & campaign totals live.",
                            fr = "Confirmez la réception de $formatted de ${donation.donorName}. Le don sera marqué VÉRIFIÉ et les totaux seront mis à jour.",
                            ar = "أكّد استلام $formatted من ${donation.donorName}. سيُعتمد الإيصال وتُحدّث إجماليات الحملات مباشرة."
                        )
                    } else {
                        tr(
                            en = "Notify ${donation.donorName} why this $formatted receipt could not be verified:",
                            fr = "Informez ${donation.donorName} pourquoi ce reçu de $formatted n'a pas pu être vérifié :",
                            ar = "أبلغ ${donation.donorName} بسبب تعذّر التحقق من إيصال $formatted:"
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(tr("Message to donor", "Message au donateur", "رسالة للمتبرع")) },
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
                Text(
                    if (isApprove) tr("Confirm Verified", "Confirmer", "تأكيد الاعتماد")
                    else tr("Send Decline", "Refuser", "إرسال الرفض")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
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
                InfoBadge(label = localizedServiceRequestCategory(ServiceRequestCategory.safeValueOf(request.category)))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoBadge(
                        label = localizedRequestStatus(request.status),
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
                                contentDescription = tr("Delete resolved request", "Supprimer la demande traitée", "حذف الطلب المكتمل"),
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
                    ) { Text(tr("Mark In Review", "En examen", "قيد المراجعة")) }
                }
                if (request.status != "RESOLVED") {
                    Button(
                        onClick = { onUpdateStatus("RESOLVED") },
                        modifier = Modifier.testTag("resolve_request_${request.id}")
                    ) { Text(tr("Mark Resolved", "Résolu", "تم الحل")) }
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
                    label = request.requestedTitle.ifBlank { tr("Mosque Admin", "Admin de la mosquée", "مسؤول المسجد") },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InfoBadge(
                        label = localizedAdminStatus(request.status),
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
                                contentDescription = tr("Delete past approval", "Supprimer l'ancien dossier", "حذف سجل الموافقة السابق"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Text(request.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = tr(
                    en = "${request.email} · Applied ${request.dateLabel}",
                    fr = "${request.email} · Demandé le ${request.dateLabel}",
                    ar = "${request.email} · بتاريخ ${request.dateLabel}"
                ),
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
                        Text(tr("Approve & Notify", "Approuver", "موافقة وإشعار"))
                    }
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("reject_admin_button_${request.uid}")
                    ) {
                        Text(tr("Decline", "Refuser", "رفض"))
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
    val language = LocalAppLanguage.current
    var message by remember(language, request.uid) {
        mutableStateOf(
            trText(
                language = language,
                en = "Assalamu Alaikum ${request.displayName.substringBefore(' ')}! Your Masjidul Umar Admin account (${request.requestedTitle}) has been approved. You can now access all admin tools.",
                fr = "Assalamu Alaikum ${request.displayName.substringBefore(' ')} ! Votre compte Admin Masjidul Umar (${request.requestedTitle}) a été approuvé. Vous pouvez désormais accéder à tous les outils.",
                ar = "السلام عليكم ${request.displayName.substringBefore(' ')}! تمت الموافقة على حساب مسؤول مسجد عمر (${request.requestedTitle}). يمكنك الآن الوصول إلى جميع أدوات الإدارة."
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Approve Admin Account", "Approuver le compte Admin", "الموافقة على حساب المسؤول"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = tr(
                        en = "Grant full database admin privileges to ${request.displayName} (${request.email}) and send them this instant approval message:",
                        fr = "Accorder tous les privilèges administrateur à ${request.displayName} (${request.email}) et envoyer ce message de confirmation :",
                        ar = "منح صلاحيات المسؤول الكاملة لـ ${request.displayName} (${request.email}) وإرسال رسالة الموافقة الفورية:"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text(tr("Approval message", "Message d'approbation", "رسالة الموافقة")) },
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
                Text(tr("Approve & Send", "Approuver et envoyer", "موافقة وإرسال"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
        }
    )
}

@Composable
private fun LanguageSelectorCard(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("manage_language_card"),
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
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.manage_language_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.manage_language_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppLanguage.entries.forEach { lang ->
                    FilterChip(
                        selected = currentLanguage == lang,
                        onClick = { onSelectLanguage(lang) },
                        label = {
                            Text(
                                text = lang.nativeLabel,
                                fontWeight = if (currentLanguage == lang) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("manage_lang_chip_${lang.code}")
                    )
                }
            }
        }
    }
}

@Composable
private fun localizedAttendanceCategory(category: AttendanceCategory): String = when (category) {
    AttendanceCategory.JUMUAH -> tr("Jumu'ah Prayer", "Prière du vendredi", "صلاة الجمعة")
    AttendanceCategory.HALAQA -> tr("Halaqa / Lecture", "Halaqa / Conférence", "حلقة / محاضرة")
    AttendanceCategory.QURAN_CLASS -> tr("Qur'an Class", "Cours de Coran", "درس قرآن")
    AttendanceCategory.VOLUNTEER -> tr("Volunteer Shift", "Tour bénévole", "مناوبة تطوع")
    AttendanceCategory.BOARD -> tr("Committee / Board", "Comité / Conseil", "لجنة / مجلس")
}

@Composable
private fun localizedNoticeAudience(audience: NoticeAudience): String = when (audience) {
    NoticeAudience.ALL_MEMBERS -> tr("All Members", "Tous les membres", "جميع الأعضاء")
    NoticeAudience.VOLUNTEERS -> tr("Volunteers", "Bénévoles", "المتطوعون")
    NoticeAudience.LEADERSHIP -> tr("Leadership", "Direction", "الإدارة")
}

@Composable
private fun localizedPostReportReason(reason: PostReportReason): String = when (reason) {
    PostReportReason.INAPPROPRIATE -> tr("Inappropriate Content", "Contenu inapproprié", "محتوى غير لائق")
    PostReportReason.MISINFORMATION -> tr("Misinformation", "Désinformation", "معلومات مضللة")
    PostReportReason.SPAM -> tr("Spam / Promotion", "Spam / Publicité", "رسائل مزعجة / ترويج")
    PostReportReason.HARASSMENT -> tr("Harassment", "Harcèlement", "مضايقة")
    PostReportReason.OFF_TOPIC -> tr("Off-Topic", "Hors sujet", "خارج الموضوع")
    PostReportReason.OTHER -> tr("Other", "Autre", "أخرى")
}

@Composable
private fun localizedAdminStatus(status: String): String = when (status.uppercase()) {
    "PENDING" -> tr("Pending", "En attente", "قيد الانتظار")
    "APPROVED" -> tr("Approved", "Approuvé", "موافق عليه")
    "REJECTED" -> tr("Rejected", "Refusé", "مرفوض")
    else -> status.replace('_', ' ')
}

@Composable
private fun localizedDonationStatus(status: String): String = when (status.uppercase()) {
    "VERIFIED" -> tr("Verified", "Vérifié", "مؤكد")
    "RECORDED" -> tr("Recorded", "Enregistré", "مسجل")
    "PENDING_REVIEW" -> tr("Pending Review", "En attente", "قيد المراجعة")
    "REJECTED" -> tr("Declined", "Refusé", "مرفوض")
    else -> status.replace('_', ' ')
}

@Composable
private fun localizedReportStatus(status: String): String = when (status.uppercase()) {
    "OPEN" -> tr("Open", "Ouvert", "مفتوح")
    "RESOLVED" -> tr("Resolved", "Résolu", "تم الحل")
    "DISMISSED" -> tr("Dismissed", "Ignoré", "تم التجاهل")
    else -> status.replace('_', ' ')
}

