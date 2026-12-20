package com.example.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademyProgress
import com.example.data.AcademyQuestion
import com.example.data.AcademyTopic
import com.example.data.AdminAccessRequest
import com.example.data.AiResponseState
import com.example.data.Announcement
import com.example.data.AnnouncementCategory
import com.example.data.AppLanguage
import com.example.data.AppNotification
import com.example.data.AppNotificationType
import com.example.data.AttendanceCategory
import com.example.data.AttendanceRecord
import com.example.data.BaitulMalCampaign
import com.example.data.CommunityInitiative
import com.example.data.DonationRecord
import com.example.data.Enrollment
import com.example.data.EventCategory
import com.example.data.EventRsvp
import com.example.data.FastingLog
import com.example.data.FastingStatus
import com.example.data.FcmTokenManager
import com.example.data.FeedCategory
import com.example.data.FeedComment
import com.example.data.FeedMediaType
import com.example.data.FeedPost
import com.example.data.FinancialReport
import com.example.data.FundType
import com.example.data.HabitLog
import com.example.data.ImamRequest
import com.example.data.ImamRequestStatus
import com.example.data.ImamRequestTopic
import com.example.data.ImamRequestType
import com.example.data.InitiativeCategory
import com.example.data.InternalNotice
import com.example.data.IslamicCalendarHelper
import com.example.data.KhutbahCategory
import com.example.data.KhutbahRecording
import com.example.data.LearningLevel
import com.example.data.LearningProgram
import com.example.data.LearningTrack
import com.example.data.LivePrayerData
import com.example.data.LocationHelper
import com.example.data.MasjidGeminiService
import com.example.data.MasjidMessagingService
import com.example.data.MasjidRepository
import com.example.data.MemberPrivateInfo
import com.example.data.MemberProfile
import com.example.data.LiveNisabQuote
import com.example.data.MemberRole
import com.example.data.MosqueEvent
import com.example.data.MosqueInfoData
import com.example.data.NetworkMonitor
import com.example.data.NextPrayerCountdown
import com.example.data.NisabRateService
import com.example.data.NoticeAudience
import com.example.data.NotificationHelper
import com.example.data.PaymentMethod
import com.example.data.PaymentSettings
import com.example.data.PostReport
import com.example.data.PostReportReason
import com.example.data.PrayerTimesService
import com.example.data.QuranApiService
import com.example.data.QuranBookmark
import com.example.data.QuranReciter
import com.example.data.QuranSurahContent
import com.example.data.QuranSurahSummary
import com.example.data.ServiceRequest
import com.example.data.ServiceRequestCategory
import com.example.data.TravelingCityPreset
import com.example.data.UiState
import com.example.data.extractFirestoreError
import com.example.data.friendlyMessage
import com.example.data.isVerifiedAdminEmail
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MasjidViewModel(
    private val repository: MasjidRepository,
    appContext: Context? = null,
    private val geminiService: MasjidGeminiService = MasjidGeminiService()
) : ViewModel() {

    private val context: Context? = appContext?.applicationContext
    private val networkMonitor: NetworkMonitor? = context?.let { NetworkMonitor(it) }
    private val prayerService: PrayerTimesService? = context?.let { PrayerTimesService(it) }
    private val quranService: QuranApiService? = context?.let { QuranApiService(it) }

    private val currentUser = Firebase.auth.currentUser
    val currentUserId: String = currentUser?.uid ?: ""
    val currentUserName: String = currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Community Member"
    val currentUserEmail: String = currentUser?.email ?: ""
    private val isSuperAdminEmail: Boolean = isVerifiedAdminEmail(currentUser?.email, currentUser?.isEmailVerified == true)

    private val _adminAccessFlow = MutableStateFlow(isSuperAdminEmail)
    val adminAccessFlow: StateFlow<Boolean> = _adminAccessFlow.asStateFlow()

    // Observable Compose state so all screens recompose live when admin approval completes
    var adminAccess: Boolean by mutableStateOf(isSuperAdminEmail)
        private set

    private val _adminStatusChecked = MutableStateFlow(isSuperAdminEmail)
    val adminStatusChecked: StateFlow<Boolean> = _adminStatusChecked.asStateFlow()

    private val _feedback = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val feedback: SharedFlow<String> = _feedback.asSharedFlow()

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()
    private var aiJob: Job? = null

    // --- Connectivity & Offline Sync Status ---
    private val _isOnline = MutableStateFlow(networkMonitor?.isCurrentlyOnline() ?: true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    // --- Live Prayer Times & Alerts ---
    private val _livePrayerData = MutableStateFlow(
        LivePrayerData(
            city = PrayerTimesService.DEFAULT_CITY,
            country = PrayerTimesService.DEFAULT_COUNTRY,
            hijriDate = "Live schedule loading...",
            gregorianDate = "",
            prayers = MosqueInfoData.prayerSchedule,
            isLiveFromApi = false,
            updatedLabel = "Syncing..."
        )
    )
    val livePrayerData: StateFlow<LivePrayerData> = _livePrayerData.asStateFlow()

    private val _nextPrayer = MutableStateFlow<NextPrayerCountdown?>(null)
    val nextPrayer: StateFlow<NextPrayerCountdown?> = _nextPrayer.asStateFlow()

    private val _prayerAlertsEnabled = MutableStateFlow(false)
    val prayerAlertsEnabled: StateFlow<Boolean> = _prayerAlertsEnabled.asStateFlow()

    private val _feedAlertsEnabled = MutableStateFlow(true)
    val feedAlertsEnabled: StateFlow<Boolean> = _feedAlertsEnabled.asStateFlow()

    private val _adhkarAlertsEnabled = MutableStateFlow(true)
    val adhkarAlertsEnabled: StateFlow<Boolean> = _adhkarAlertsEnabled.asStateFlow()

    private val _dawahAlertsEnabled = MutableStateFlow(true)
    val dawahAlertsEnabled: StateFlow<Boolean> = _dawahAlertsEnabled.asStateFlow()

    private val _pushSyncReady = MutableStateFlow(false)
    val pushSyncReady: StateFlow<Boolean> = _pushSyncReady.asStateFlow()

    private val _appLanguage = MutableStateFlow(AppLanguage.SYSTEM)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    // --- Live Qur'an Reader ---
    private val _surahListState = MutableStateFlow<UiState<List<QuranSurahSummary>>>(UiState.Loading)
    val surahListState: StateFlow<UiState<List<QuranSurahSummary>>> = _surahListState.asStateFlow()

    private val _currentSurahState = MutableStateFlow<UiState<QuranSurahContent>?>(null)
    val currentSurahState: StateFlow<UiState<QuranSurahContent>?> = _currentSurahState.asStateFlow()

    private val _selectedReciter = MutableStateFlow(QuranReciter.ALAFASY)
    val selectedReciter: StateFlow<QuranReciter> = _selectedReciter.asStateFlow()

    private val _pendingScrollAyah = MutableStateFlow<Int?>(null)
    val pendingScrollAyah: StateFlow<Int?> = _pendingScrollAyah.asStateFlow()

    // --- Live Nisab Spot Rate ---
    private val _liveNisabQuote = MutableStateFlow<LiveNisabQuote?>(null)
    val liveNisabQuote: StateFlow<LiveNisabQuote?> = _liveNisabQuote.asStateFlow()

    private val _isFetchingNisab = MutableStateFlow(false)
    val isFetchingNisab: StateFlow<Boolean> = _isFetchingNisab.asStateFlow()

    private val _nisabFetchError = MutableStateFlow<String?>(null)
    val nisabFetchError: StateFlow<String?> = _nisabFetchError.asStateFlow()

    // --- Seen IDs for Real-Time Device Notifications (skip initial load) ---
    private var seenAnnouncements: MutableSet<String>? = null
    private var seenEvents: MutableSet<String>? = null
    private var seenPrograms: MutableSet<String>? = null
    private var seenCampaigns: MutableSet<String>? = null
    private var seenPosts: MutableSet<String>? = null
    private var seenInternalNotices: MutableSet<String>? = null
    private var seenAdminRequests: MutableSet<String>? = null
    private var seenPendingDonations: MutableSet<String>? = null
    private var seenOpenPostReports: MutableSet<String>? = null
    private var myDonationStatuses: MutableMap<String, String>? = null
    private var seenUserNotifications: MutableSet<String>? = null
    private var seenStaffImamRequests: MutableSet<String>? = null
    private var lastObservedMyRequestStatus: String? = null
    private var hasObservedInitialMyRequest: Boolean = false
    private var lastObservedRole: MemberRole? = null

    private val _isFeedRefreshing = MutableStateFlow(false)
    val isFeedRefreshing: StateFlow<Boolean> = _isFeedRefreshing.asStateFlow()

    private val _isLocatingGps = MutableStateFlow(false)
    val isLocatingGps: StateFlow<Boolean> = _isLocatingGps.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private fun <T> Flow<T>.asUiState(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsError = error.extractFirestoreError()
                if (fsError == null && error is CancellationException) throw error
                emit(UiState.Error(error.friendlyMessage(fallbackError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val feedPostsState: StateFlow<UiState<List<FeedPost>>> =
        repository.observeFeedPosts().asUiState("Failed to load community feed.")

    val campaignsState: StateFlow<UiState<List<BaitulMalCampaign>>> =
        repository.observeCampaigns().asUiState("Failed to load Baitul Mal campaigns.")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements().asUiState("Failed to load announcements.")

    val eventsState: StateFlow<UiState<List<MosqueEvent>>> =
        repository.observeEvents().asUiState("Failed to load upcoming events.")

    val programsState: StateFlow<UiState<List<LearningProgram>>> =
        repository.observePrograms().asUiState("Failed to load learning programs.")

    val initiativesState: StateFlow<UiState<List<CommunityInitiative>>> =
        repository.observeInitiatives().asUiState("Failed to load community services.")

    val memberProfileState: StateFlow<UiState<MemberProfile?>> =
        repository.observeMyProfile().asUiState("Failed to load member profile.")

    val currentUserRole: StateFlow<MemberRole> =
        combine(memberProfileState, adminAccessFlow) { profileState, isAdmin ->
            val profileRole = (profileState as? UiState.Success)?.data?.role
            val parsed = MemberRole.safeValueOf(profileRole)
            val resolved = if (isAdmin) MemberRole.ADMIN else parsed
            repository.currentMemberRole = resolved
            resolved
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = if (isSuperAdminEmail) MemberRole.ADMIN else MemberRole.MEMBER
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val internalNoticesState: StateFlow<UiState<List<InternalNotice>>> =
        currentUserRole.flatMapLatest { role -> repository.observeInternalNotices(role) }
            .asUiState("Failed to load internal notices.")

    val financialReportsState: StateFlow<UiState<List<FinancialReport>>> =
        repository.observeFinancialReports().asUiState("Failed to load financial reports.")

    val memberPrivateInfoState: StateFlow<UiState<MemberPrivateInfo?>> =
        repository.observeMyPrivateInfo().asUiState("Failed to load contact info.")

    val myAdminRequestState: StateFlow<UiState<AdminAccessRequest?>> =
        repository.observeMyAdminRequest().asUiState("Failed to load admin approval status.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allMembersState: StateFlow<UiState<List<MemberProfile>>> =
        adminAccessFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllMembersForAdmin() else flowOf(emptyList())
        }.asUiState("Failed to load member directory.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allDonationsForAdminState: StateFlow<UiState<List<DonationRecord>>> =
        currentUserRole.flatMapLatest { role ->
            if (role == MemberRole.ADMIN || role.canReviewFinance) {
                repository.observeAllDonationsForAdmin()
            } else {
                flowOf(emptyList())
            }
        }.asUiState("Failed to load donations ledger.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allServiceRequestsForAdminState: StateFlow<UiState<List<ServiceRequest>>> =
        adminAccessFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllServiceRequestsForAdmin() else flowOf(emptyList())
        }.asUiState("Failed to load ceremony & aid queue.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allAdminRequestsState: StateFlow<UiState<List<AdminAccessRequest>>> =
        adminAccessFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllAdminRequestsForAdmin() else flowOf(emptyList())
        }.asUiState("Failed to load admin approval requests.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allPostReportsState: StateFlow<UiState<List<PostReport>>> =
        adminAccessFlow.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observePostReportsForAdmin() else flowOf(emptyList())
        }.asUiState("Failed to load moderation queue.")

    val academyQuestionsState: StateFlow<UiState<List<AcademyQuestion>>> =
        repository.observeAcademyQuestions().asUiState("Failed to load academy questions.")

    val academyProgressState: StateFlow<UiState<List<AcademyProgress>>> =
        repository.observeMyAcademyProgress().asUiState("Failed to load academy progress.")

    val quranBookmarkState: StateFlow<UiState<QuranBookmark?>> =
        repository.observeMyQuranBookmark().asUiState("Failed to load Qur'an bookmark.")

    val quranBookmarksState: StateFlow<UiState<List<QuranBookmark>>> =
        repository.observeAllQuranBookmarks().asUiState("Failed to load saved ayah bookmarks.")

    val enrollmentsState: StateFlow<UiState<List<Enrollment>>> =
        repository.observeMyEnrollments().asUiState("Failed to load enrollments.")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.observeMyAttendance().asUiState("Failed to load attendance history.")

    val rsvpsState: StateFlow<UiState<List<EventRsvp>>> =
        repository.observeMyRsvps().asUiState("Failed to load RSVPs.")

    val serviceRequestsState: StateFlow<UiState<List<ServiceRequest>>> =
        repository.observeMyServiceRequests().asUiState("Failed to load requests.")

    val donationsState: StateFlow<UiState<List<DonationRecord>>> =
        repository.observeMyDonations().asUiState("Failed to load giving records.")

    val paymentSettingsState: StateFlow<PaymentSettings> =
        repository.observePaymentSettings()
            .catch { emit(PaymentSettings()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = PaymentSettings()
            )

    val khutbahsState: StateFlow<UiState<List<KhutbahRecording>>> =
        repository.observeKhutbahs().asUiState("Failed to load Khutbah archive.")

    val fastingLogsState: StateFlow<UiState<List<FastingLog>>> =
        repository.observeMyFastingLogs().asUiState("Failed to load fasting log.")

    val habitLogsState: StateFlow<UiState<List<HabitLog>>> =
        repository.observeMyHabitLogs().asUiState("Failed to load worship habits.")

    val myImamRequestsState: StateFlow<UiState<List<ImamRequest>>> =
        repository.observeMyImamRequests().asUiState("Failed to load Imam inbox.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val allImamRequestsState: StateFlow<UiState<List<ImamRequest>>> =
        currentUserRole.flatMapLatest { role ->
            if (role == MemberRole.ADMIN || role == MemberRole.EDUCATOR) {
                repository.observeAllImamRequestsForStaff()
            } else {
                flowOf(emptyList())
            }
        }.asUiState("Failed to load Imam Q&A queue.")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeMyNotifications().asUiState("Failed to load notifications.")

    val unreadNotificationCount: StateFlow<Int> =
        notificationsState.map { state ->
            (state as? UiState.Success)?.data?.count { !it.read } ?: 0
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
        )

    init {
        ensureMyProfileExists()
        startAdminApprovalWatcher()
        startConnectivityWatcher()
        startPrayerCountdownTicker()
        loadInitialPreferencesAndPrayers()
        startRealtimeNotificationWatchers()
        startPushTokenSyncWatcher()
    }

    private fun ensureMyProfileExists() {
        viewModelScope.launch {
            runCatching {
                repository.ensureMyProfileExists(currentUserName, currentUserEmail, isSuperAdminEmail)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun startAdminApprovalWatcher() {
        viewModelScope.launch {
            repository.observeIsApprovedAdmin()
                .catch { _adminStatusChecked.value = true }
                .collect { approved ->
                    val resolved = isSuperAdminEmail || approved
                    repository.hasApprovedAdminRecord = resolved
                    _adminAccessFlow.value = resolved
                    adminAccess = resolved
                    _adminStatusChecked.value = true
                }
        }

        // Watch own request status for live APPROVED / REJECTED notification
        viewModelScope.launch {
            repository.observeMyAdminRequest()
                .catch { }
                .collect { req ->
                    val newStatus = req?.status
                    if (hasObservedInitialMyRequest && newStatus != lastObservedMyRequestStatus) {
                        val ctx = context
                        if (newStatus == "APPROVED") {
                            val msg = req.adminMessage.ifBlank {
                                "Assalamu Alaikum! Your admin account has been approved. You can now access the Admin Dashboard."
                            }
                            _feedback.tryEmit(msg)
                            if (ctx != null) {
                                NotificationHelper.showNotification(
                                    ctx,
                                    NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                                    7001,
                                    "Admin Account Approved!",
                                    msg
                                )
                            }
                        } else if (newStatus == "REJECTED") {
                            val msg = req.adminMessage.ifBlank {
                                "Your admin access request was declined. Contact mosque leadership for assistance."
                            }
                            _feedback.tryEmit(msg)
                            if (ctx != null) {
                                NotificationHelper.showNotification(
                                    ctx,
                                    NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                                    7002,
                                    "Admin Request Update",
                                    msg
                                )
                            }
                        }
                    }
                    hasObservedInitialMyRequest = true
                    lastObservedMyRequestStatus = newStatus
                }
        }

        // Admins receive realtime notification whenever a new pending admin request arrives
        viewModelScope.launch {
            adminAccessFlow.flatMapLatest { isAdmin ->
                if (isAdmin) repository.observeAllAdminRequestsForAdmin() else flowOf(emptyList())
            }.catch { }.collect { list ->
                val pending = list.filter { it.status == "PENDING" }
                val currentIds = pending.map { it.uid }.toMutableSet()
                val seen = seenAdminRequests
                if (seen == null) {
                    if (adminAccess) seenAdminRequests = currentIds
                } else {
                    pending.firstOrNull { it.uid !in seen }?.let { newest ->
                        context?.let { ctx ->
                            NotificationHelper.showNotification(
                                ctx,
                                NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                                7100 + newest.uid.hashCode().and(0x03FF),
                                "New Admin Approval Request",
                                "${newest.displayName} requested ${newest.requestedTitle} access.",
                                navTarget = NotificationHelper.NAV_TARGET_MANAGE,
                                navRefId = newest.uid
                            )
                        }
                    }
                    seen.addAll(currentIds)
                }
            }
        }
    }

    private fun startConnectivityWatcher() {
        val monitor = networkMonitor ?: return
        var wasOffline = !monitor.isCurrentlyOnline()
        viewModelScope.launch {
            monitor.isOnline.collect { online ->
                _isOnline.value = online
                if (online && wasOffline) {
                    _feedback.tryEmit("Back online — syncing offline changes automatically.")
                    refreshPrayerTimes()
                }
                wasOffline = !online
            }
        }
    }

    private fun loadInitialPreferencesAndPrayers() {
        val pService = prayerService ?: return
        viewModelScope.launch {
            quranService?.let { qService ->
                _selectedReciter.value = qService.getSelectedReciter()
            }
            _prayerAlertsEnabled.value = pService.getPrayerAlertsEnabled()
            _feedAlertsEnabled.value = pService.getFeedAlertsEnabled()
            _adhkarAlertsEnabled.value = pService.getAdhkarAlertsEnabled()
            _dawahAlertsEnabled.value = pService.getDawahAlertsEnabled()
            _appLanguage.value = pService.getAppLanguage()

            val cachedPrayer = pService.getCachedOrFallbackPrayerData()
            _livePrayerData.value = cachedPrayer
            _nextPrayer.value = pService.computeNextPrayer(cachedPrayer.prayers)

            val data = pService.fetchPrayerTimes()
            _livePrayerData.value = data
            _nextPrayer.value = pService.computeNextPrayer(data.prayers)
            val ctx = context
            if (ctx != null) {
                if (_prayerAlertsEnabled.value) {
                    NotificationHelper.schedulePrayerAlerts(ctx, data.prayers)
                }
                if (_adhkarAlertsEnabled.value) {
                    NotificationHelper.scheduleAdhkarAlerts(ctx)
                }
                if (_dawahAlertsEnabled.value) {
                    NotificationHelper.scheduleDawahReminder(ctx)
                }
            }
        }
    }

    private fun startPushTokenSyncWatcher() {
        val ctx = context ?: return
        viewModelScope.launch {
            combine(
                adminAccessFlow,
                feedAlertsEnabled,
                _adminStatusChecked,
                currentUserRole
            ) { isAdmin, feedEnabled, checked, role ->
                listOf(isAdmin, feedEnabled, checked, role)
            }.collect { tuple ->
                val isAdmin = tuple[0] as Boolean
                val feedEnabled = tuple[1] as Boolean
                val checked = tuple[2] as Boolean
                val role = tuple[3] as MemberRole
                if (!checked) return@collect

                prayerService?.saveUserRole(role)

                val prevRole = lastObservedRole
                if (prevRole != null && prevRole != role) {
                    val roleMsg = "Your Masjidul Umar role updated to ${role.label} — ${role.summary}"
                    _feedback.tryEmit(roleMsg)
                    NotificationHelper.showNotification(
                        ctx,
                        NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                        7002,
                        "Role Updated: ${role.label}",
                        roleMsg,
                        navTarget = NotificationHelper.NAV_TARGET_MANAGE
                    )
                    // Reset role-scoped notification trackers when role shifts
                    seenInternalNotices = null
                    seenPendingDonations = null
                    seenStaffImamRequests = null
                }
                lastObservedRole = role

                val result = FcmTokenManager.syncTokenToFirestore(
                    context = ctx,
                    repository = repository,
                    isAdmin = isAdmin,
                    feedAlertsEnabled = feedEnabled,
                    role = role
                )
                _pushSyncReady.value = result.isSuccess
            }
        }
    }

    suspend fun prepareForSignOut() {
        val ctx = context ?: return
        FcmTokenManager.clearOnSignOut(ctx, repository)
    }

    private fun startPrayerCountdownTicker() {
        val pService = prayerService ?: return
        viewModelScope.launch {
            while (true) {
                _nextPrayer.value = pService.computeNextPrayer(_livePrayerData.value.prayers)
                delay(1000L)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun startRealtimeNotificationWatchers() {
        val ctx = context ?: return

        viewModelScope.launch {
            repository.observeAnnouncements()
                .catch { }
                .collect { items ->
                    val currentIds = items.map { it.id }.toMutableSet()
                    val seen = seenAnnouncements
                    if (seen == null) {
                        seenAnnouncements = currentIds
                    } else if (_feedAlertsEnabled.value) {
                        items.firstOrNull { it.id !in seen }?.let { newest ->
                            NotificationHelper.showNotification(
                                ctx,
                                NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                                1000 + newest.id.hashCode().and(0x0FFF),
                                "Official Announcement: ${newest.title}",
                                newest.body.take(140),
                                navTarget = NotificationHelper.NAV_TARGET_HOME,
                                navRefId = newest.id
                            )
                            launch {
                                repository.createNotificationForUser(
                                    targetUserId = currentUserId,
                                    actorName = newest.authorName.ifBlank { "Masjidul Umar" },
                                    type = AppNotificationType.ANNOUNCEMENT,
                                    title = newest.title,
                                    body = newest.body.take(240),
                                    targetRefId = newest.id,
                                    deterministicId = "ann_${newest.id}"
                                )
                            }
                        }
                        seen.addAll(currentIds)
                    } else {
                        seen.addAll(currentIds)
                    }
                }
        }

        viewModelScope.launch {
            repository.observeEvents()
                .catch { }
                .collect { items ->
                    val currentIds = items.map { it.id }.toMutableSet()
                    val seen = seenEvents
                    if (seen == null) {
                        seenEvents = currentIds
                    } else if (_feedAlertsEnabled.value) {
                        items.firstOrNull { it.id !in seen && it.status != "ARCHIVED" }?.let { newest ->
                            NotificationHelper.showNotification(
                                ctx,
                                NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                                1500 + newest.id.hashCode().and(0x0FFF),
                                "New Event: ${newest.title}",
                                "${newest.dateLabel} · ${newest.location}".take(140),
                                navTarget = NotificationHelper.NAV_TARGET_CALENDAR,
                                navRefId = newest.id
                            )
                            launch {
                                repository.createNotificationForUser(
                                    targetUserId = currentUserId,
                                    actorName = "Mosque Calendar",
                                    type = AppNotificationType.EVENT_REMINDER,
                                    title = "New Event: ${newest.title}",
                                    body = "${newest.dateLabel} · ${newest.timeLabel} at ${newest.location}".take(240),
                                    targetRefId = newest.id,
                                    deterministicId = "evt_${newest.id}"
                                )
                            }
                        }
                        seen.addAll(currentIds)
                    } else {
                        seen.addAll(currentIds)
                    }
                }
        }

        viewModelScope.launch {
            repository.observePrograms()
                .catch { }
                .collect { items ->
                    val currentIds = items.map { it.id }.toMutableSet()
                    val seen = seenPrograms
                    if (seen == null) {
                        seenPrograms = currentIds
                    } else if (_feedAlertsEnabled.value) {
                        items.firstOrNull { it.id !in seen && it.status != "ARCHIVED" }?.let { newest ->
                            NotificationHelper.showNotification(
                                ctx,
                                NotificationHelper.CHANNEL_COMMUNITY,
                                1800 + newest.id.hashCode().and(0x0FFF),
                                "New Program: ${newest.title}",
                                "${newest.schedule} · ${newest.instructor}".take(140),
                                navTarget = NotificationHelper.NAV_TARGET_PROGRAMS,
                                navRefId = newest.id
                            )
                            launch {
                                repository.createNotificationForUser(
                                    targetUserId = currentUserId,
                                    actorName = newest.instructor.ifBlank { "Academy" },
                                    type = AppNotificationType.EVENT_REMINDER,
                                    title = "New Class: ${newest.title}",
                                    body = "${newest.schedule} · ${newest.instructor}".take(240),
                                    targetRefId = newest.id,
                                    deterministicId = "prg_${newest.id}"
                                )
                            }
                        }
                        seen.addAll(currentIds)
                    } else {
                        seen.addAll(currentIds)
                    }
                }
        }

        viewModelScope.launch {
            repository.observeCampaigns()
                .catch { }
                .collect { items ->
                    val currentIds = items.map { it.id }.toMutableSet()
                    val seen = seenCampaigns
                    if (seen == null) {
                        seenCampaigns = currentIds
                    } else if (_feedAlertsEnabled.value) {
                        items.firstOrNull { it.id !in seen }?.let { newest ->
                            NotificationHelper.showNotification(
                                ctx,
                                NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                                2000 + newest.id.hashCode().and(0x0FFF),
                                "New Baitul Mal Campaign: ${newest.title}",
                                newest.description.take(140),
                                navTarget = NotificationHelper.NAV_TARGET_BAITUL_MAL,
                                navRefId = newest.id
                            )
                            launch {
                                repository.createNotificationForUser(
                                    targetUserId = currentUserId,
                                    actorName = "Baitul Mal",
                                    type = AppNotificationType.DONATION_STATUS,
                                    title = "New Campaign: ${newest.title}",
                                    body = newest.description.take(240),
                                    targetRefId = newest.id,
                                    deterministicId = "cmp_${newest.id}"
                                )
                            }
                        }
                        seen.addAll(currentIds)
                    } else {
                        seen.addAll(currentIds)
                    }
                }
        }

        viewModelScope.launch {
            repository.observeFeedPosts()
                .catch { }
                .collect { items ->
                    val currentIds = items.map { it.id }.toMutableSet()
                    val seen = seenPosts
                    if (seen == null) {
                        seenPosts = currentIds
                    } else if (_feedAlertsEnabled.value) {
                        items.firstOrNull { it.id !in seen && it.authorId != currentUserId }?.let { newest ->
                            NotificationHelper.showNotification(
                                ctx,
                                NotificationHelper.CHANNEL_COMMUNITY,
                                5000 + newest.id.hashCode().and(0x0FFF),
                                "${newest.authorName} posted in Masjidul Umar",
                                newest.title.ifBlank { newest.content.take(120) },
                                navTarget = NotificationHelper.NAV_TARGET_FEED,
                                navRefId = newest.id
                            )
                        }
                        seen.addAll(currentIds)
                    } else {
                        seen.addAll(currentIds)
                    }
                }
        }

        // Notify donors in real time when admin verifies or declines their pasted receipt
        viewModelScope.launch {
            repository.observeMyDonations()
                .catch { }
                .collect { items ->
                    val prev = myDonationStatuses
                    val nextMap = items.associate { it.id to it.status }.toMutableMap()
                    if (prev != null) {
                        items.forEach { d ->
                            val old = prev[d.id]
                            if (old != null && old != d.status && (d.status == "VERIFIED" || d.status == "REJECTED")) {
                                val title = if (d.status == "VERIFIED") "Donation Verified!" else "Receipt Review Update"
                                val body = d.reviewNote.ifBlank {
                                    if (d.status == "VERIFIED") "Your contribution has been verified. JazakAllah Khair!"
                                    else "Please check your pasted receipt message and resubmit."
                                }
                                _feedback.tryEmit("$title $body")
                                NotificationHelper.showNotification(
                                    ctx,
                                    NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                                    8000 + d.id.hashCode().and(0x03FF),
                                    title,
                                    body,
                                    navTarget = NotificationHelper.NAV_TARGET_BAITUL_MAL,
                                    navRefId = d.id
                                )
                            }
                        }
                    }
                    myDonationStatuses = nextMap
                }
        }

        // Watch role-targeted internal notices (All Members, Volunteers, Leadership)
        viewModelScope.launch {
            currentUserRole.flatMapLatest { role ->
                repository.observeInternalNotices(role)
            }.catch { }.collect { list ->
                val currentIds = list.map { it.id }.toMutableSet()
                val seen = seenInternalNotices
                if (seen == null) {
                    seenInternalNotices = currentIds
                } else {
                    list.firstOrNull { it.id !in seen && it.authorId != currentUserId }?.let { newest ->
                        val aud = NoticeAudience.safeValueOf(newest.audience).label
                        NotificationHelper.showNotification(
                            ctx,
                            NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                            7100 + newest.id.hashCode().and(0x03FF),
                            "$aud Notice: ${newest.title}",
                            newest.body.take(140),
                            navTarget = NotificationHelper.NAV_TARGET_MANAGE,
                            navRefId = newest.id
                        )
                    }
                    seen.addAll(currentIds)
                }
            }
        }

        // Notify Treasurers & Admins in real time when a member submits a new payment receipt
        viewModelScope.launch {
            currentUserRole.flatMapLatest { role ->
                if (role == MemberRole.ADMIN || role.canReviewFinance) {
                    repository.observeAllDonationsForAdmin()
                } else {
                    flowOf(emptyList())
                }
            }.catch { }.collect { list ->
                val canReview = currentUserRole.value == MemberRole.ADMIN || currentUserRole.value.canReviewFinance
                val pending = list.filter { it.status == "PENDING_REVIEW" }
                val currentIds = pending.map { it.id }.toMutableSet()
                val seen = seenPendingDonations
                if (seen == null) {
                    if (canReview) seenPendingDonations = currentIds
                } else {
                    pending.firstOrNull { it.id !in seen }?.let { newest ->
                        NotificationHelper.showNotification(
                            ctx,
                            NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                            8500 + newest.id.hashCode().and(0x03FF),
                            "New Donation Receipt Submitted",
                            "${newest.donorName} sent a ${PaymentMethod.safeValueOf(newest.paymentMethod).shortLabel} receipt for review.",
                            navTarget = NotificationHelper.NAV_TARGET_MANAGE,
                            navRefId = newest.id
                        )
                    }
                    seen.addAll(currentIds)
                }
            }
        }

        // Notify Educators & Admins in real time (Spark-plan compatible) when a new Imam Q&A / Counseling request arrives
        viewModelScope.launch {
            combine(currentUserRole, adminAccessFlow) { role, isAdmin ->
                isAdmin || role == MemberRole.EDUCATOR || role == MemberRole.ADMIN
            }.flatMapLatest { isStaff ->
                if (isStaff) repository.observeAllImamRequestsForStaff() else flowOf(emptyList())
            }.catch { }.collect { list ->
                val isStaff = adminAccess || currentUserRole.value == MemberRole.EDUCATOR || currentUserRole.value == MemberRole.ADMIN
                val submitted = list.filter { it.status == ImamRequestStatus.SUBMITTED.name }
                val currentIds = submitted.map { it.id }.toMutableSet()
                val seen = seenStaffImamRequests
                if (seen == null) {
                    if (isStaff) seenStaffImamRequests = currentIds
                } else {
                    submitted.firstOrNull { it.id !in seen && it.userId != currentUserId }?.let { newest ->
                        val sender = if (newest.anonymous) "Anonymous Member" else newest.senderName.ifBlank { "A member" }
                        NotificationHelper.showNotification(
                            ctx,
                            NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                            8800 + newest.id.hashCode().and(0x03FF),
                            "New Imam Q&A / Counseling Request",
                            "$sender asked: ${newest.subject.take(120)}",
                            navTarget = NotificationHelper.NAV_TARGET_IMAM_INBOX,
                            navRefId = newest.id
                        )
                    }
                    seen.addAll(currentIds)
                }
            }
        }

        // Notify admins in real time when a member reports a feed post
        viewModelScope.launch {
            adminAccessFlow.flatMapLatest { isAdmin ->
                if (isAdmin) repository.observePostReportsForAdmin() else flowOf(emptyList())
            }.catch { }.collect { list ->
                val open = list.filter { it.status == "OPEN" }
                val currentIds = open.map { it.id }.toMutableSet()
                val seen = seenOpenPostReports
                if (seen == null) {
                    if (adminAccess) seenOpenPostReports = currentIds
                } else {
                    open.firstOrNull { it.id !in seen }?.let { newest ->
                        NotificationHelper.showNotification(
                            ctx,
                            NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                            9000 + newest.id.hashCode().and(0x03FF),
                            "Post Reported for Moderation",
                            "${newest.reporterName} flagged a post (${PostReportReason.safeValueOf(newest.reason).label}).",
                            navTarget = NotificationHelper.NAV_TARGET_MANAGE,
                            navRefId = newest.id
                        )
                    }
                    seen.addAll(currentIds)
                }
            }
        }

        // Watch personal social, donation & Imam alerts written to /users/{uid}/notifications
        viewModelScope.launch {
            repository.observeMyNotifications()
                .catch { }
                .collect { items ->
                    val currentIds = items.map { it.id }.toMutableSet()
                    val seen = seenUserNotifications
                    if (seen == null) {
                        seenUserNotifications = currentIds
                    } else {
                        items.firstOrNull { !it.read && it.id !in seen }?.let { newest ->
                            val type = AppNotificationType.safeValueOf(newest.type)
                            val isPersonalAlert = MasjidMessagingService.isPersonalDirectAlertType(newest.type)
                            if (isPersonalAlert || _feedAlertsEnabled.value) {
                                val channel = if (type == AppNotificationType.DONATION_STATUS || type == AppNotificationType.IMAM_REPLY) {
                                    NotificationHelper.CHANNEL_ANNOUNCEMENTS
                                } else {
                                    NotificationHelper.CHANNEL_COMMUNITY
                                }
                                NotificationHelper.showNotification(
                                    ctx,
                                    channel,
                                    9500 + newest.id.hashCode().and(0x03FF),
                                    newest.title,
                                    newest.body.take(150),
                                    navTarget = NotificationHelper.navTargetForType(newest.type),
                                    navRefId = newest.targetRefId.ifBlank { newest.id }
                                )
                            }
                        }
                        seen.addAll(currentIds)
                    }
                }
        }
    }

    fun refreshPrayerTimes(city: String? = null, country: String? = null) {
        val pService = prayerService ?: return
        viewModelScope.launch {
            val data = pService.fetchPrayerTimes(city, country)
            _livePrayerData.value = data
            _nextPrayer.value = pService.computeNextPrayer(data.prayers)
            if (_prayerAlertsEnabled.value && context != null) {
                NotificationHelper.schedulePrayerAlerts(context, data.prayers)
            }
            if (city != null || country != null) {
                _feedback.tryEmit("Prayer times updated for ${data.city}, ${data.country}.")
            }
        }
    }

    fun refreshPrayerTimesWithGps(onSuccess: (() -> Unit)? = null) {
        val pService = prayerService ?: return
        val ctx = context ?: return
        viewModelScope.launch {
            _isLocatingGps.value = true
            LocationHelper.getCurrentLocationAndCity(ctx)
                .onSuccess { resolved ->
                    val data = pService.fetchPrayerTimesByCoordinates(
                        latitude = resolved.latitude,
                        longitude = resolved.longitude,
                        resolvedCity = resolved.city,
                        resolvedCountry = resolved.country,
                        fromGps = true
                    )
                    _livePrayerData.value = data
                    _nextPrayer.value = pService.computeNextPrayer(data.prayers)
                    if (_prayerAlertsEnabled.value) {
                        NotificationHelper.schedulePrayerAlerts(ctx, data.prayers)
                    }
                    _feedback.tryEmit("GPS location updated: ${data.city}, ${data.country}.")
                    onSuccess?.invoke()
                }
                .onFailure { err ->
                    _feedback.tryEmit(err.localizedMessage ?: "Unable to read GPS location. Select a city below.")
                }
            _isLocatingGps.value = false
        }
    }

    fun refreshPrayerTimesWithPreset(preset: TravelingCityPreset) {
        val pService = prayerService ?: return
        viewModelScope.launch {
            val data = pService.fetchPrayerTimesByCoordinates(
                latitude = preset.latitude,
                longitude = preset.longitude,
                resolvedCity = preset.city,
                resolvedCountry = preset.country,
                fromGps = false
            )
            _livePrayerData.value = data
            _nextPrayer.value = pService.computeNextPrayer(data.prayers)
            if (_prayerAlertsEnabled.value && context != null) {
                NotificationHelper.schedulePrayerAlerts(context, data.prayers)
            }
            _feedback.tryEmit("Prayer times & Qibla updated for ${preset.city}, ${preset.country}.")
        }
    }

    fun togglePrayerAlerts(enabled: Boolean) {
        val pService = prayerService ?: return
        val ctx = context ?: return
        viewModelScope.launch {
            pService.setPrayerAlertsEnabled(enabled)
            _prayerAlertsEnabled.value = enabled
            if (enabled) {
                NotificationHelper.schedulePrayerAlerts(ctx, _livePrayerData.value.prayers)
                _feedback.tryEmit("Daily prayer time notifications enabled.")
            } else {
                NotificationHelper.cancelPrayerAlerts(ctx)
                _feedback.tryEmit("Prayer time notifications turned off.")
            }
        }
    }

    fun toggleFeedAlerts(enabled: Boolean) {
        val pService = prayerService ?: return
        viewModelScope.launch {
            pService.setFeedAlertsEnabled(enabled)
            _feedAlertsEnabled.value = enabled
            _feedback.tryEmit(if (enabled) "Realtime & background community alerts enabled." else "Community alerts muted.")
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        _appLanguage.value = language
        val pService = prayerService ?: return
        viewModelScope.launch {
            pService.setAppLanguage(language)
        }
    }

    fun toggleAdhkarAlerts(enabled: Boolean) {
        val pService = prayerService ?: return
        val ctx = context ?: return
        viewModelScope.launch {
            pService.setAdhkarAlertsEnabled(enabled)
            _adhkarAlertsEnabled.value = enabled
            if (enabled) {
                NotificationHelper.scheduleAdhkarAlerts(ctx)
                _feedback.tryEmit("Daily Morning & Evening Adhkar alerts enabled.")
            } else {
                NotificationHelper.cancelAdhkarAlerts(ctx)
                _feedback.tryEmit("Adhkar reminders paused.")
            }
        }
    }

    fun toggleDawahAlerts(enabled: Boolean) {
        val pService = prayerService ?: return
        val ctx = context ?: return
        viewModelScope.launch {
            pService.setDawahAlertsEnabled(enabled)
            _dawahAlertsEnabled.value = enabled
            if (enabled) {
                NotificationHelper.scheduleDawahReminder(ctx)
                _feedback.tryEmit("Daily Da'wah reminder scheduled.")
            } else {
                NotificationHelper.cancelDawahReminder(ctx)
                _feedback.tryEmit("Daily Da'wah reminder paused.")
            }
        }
    }

    // --- Real Qur'an Reader ---

    fun loadSurahList() {
        val qService = quranService ?: return
        if (_surahListState.value is UiState.Success) return
        viewModelScope.launch {
            _surahListState.value = UiState.Loading
            qService.fetchSurahList()
                .onSuccess { _surahListState.value = UiState.Success(it) }
                .onFailure { err ->
                    _surahListState.value = UiState.Error(err.localizedMessage ?: "Unable to load Surahs offline.")
                }
        }
    }

    fun openSurah(number: Int) {
        val qService = quranService ?: return
        viewModelScope.launch {
            _currentSurahState.value = UiState.Loading
            qService.fetchSurah(number)
                .onSuccess { _currentSurahState.value = UiState.Success(it) }
                .onFailure { err ->
                    _currentSurahState.value = UiState.Error(err.localizedMessage ?: "Connect to internet once to cache this Surah.")
                }
        }
    }

    fun openSurahAtAyah(number: Int, ayahNumber: Int) {
        _pendingScrollAyah.value = ayahNumber
        val current = (_currentSurahState.value as? UiState.Success)?.data
        if (current == null || current.summary.number != number) {
            openSurah(number)
        }
    }

    fun consumePendingScrollAyah() {
        _pendingScrollAyah.value = null
    }

    fun closeSurahReader() {
        _pendingScrollAyah.value = null
        _currentSurahState.value = null
    }

    fun setReciter(reciter: QuranReciter) {
        _selectedReciter.value = reciter
        viewModelScope.launch {
            quranService?.setSelectedReciter(reciter)
        }
    }

    fun saveQuranBookmark(surahNumber: Int, surahName: String, ayahNumber: Int) =
        launchMutation("Bookmarked $surahName · Ayah $ayahNumber.") {
            repository.saveQuranBookmark(surahNumber, surahName, ayahNumber)
        }

    fun saveAyahBookmark(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        note: String,
        excerpt: String
    ) = launchMutation("Saved bookmark for $surahName · Ayah $ayahNumber.") {
        repository.saveAyahBookmark(surahNumber, surahName, ayahNumber, note, excerpt)
    }

    fun updateLastReadBookmark(surahNumber: Int, surahName: String, ayahNumber: Int) {
        viewModelScope.launch {
            repository.updateLastReadBookmark(surahNumber, surahName, ayahNumber)
        }
    }

    fun removeQuranBookmark(bookmarkId: String, label: String = "bookmark") =
        launchMutation("Removed $label.") {
            repository.removeQuranBookmark(bookmarkId)
        }

    // --- Islamic Academy ---

    fun recordAcademyAnswer(topic: AcademyTopic, isCorrect: Boolean) {
        viewModelScope.launch {
            repository.recordAcademyAnswer(topic, isCorrect)
        }
    }

    fun createAcademyQuestion(
        topic: AcademyTopic,
        questionType: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        reference: String
    ) = launchMutation("New Academy question published live!") {
        repository.createAcademyQuestion(topic, questionType, prompt, options, correctIndex, explanation, reference)
    }

    fun updateAcademyQuestion(
        questionId: String,
        topic: AcademyTopic,
        questionType: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
        reference: String
    ) = launchMutation("Academy question updated.") {
        repository.updateAcademyQuestion(questionId, topic, questionType, prompt, options, correctIndex, explanation, reference)
    }

    fun setAcademyQuestionStatus(questionId: String, status: String) =
        launchMutation(if (status == "ARCHIVED") "Question archived." else "Question restored to Academy.") {
            repository.setAcademyQuestionStatus(questionId, status)
        }

    fun deleteAcademyQuestion(questionId: String) =
        launchMutation("Academy question deleted.") {
            repository.deleteAcademyQuestion(questionId)
        }

    suspend fun generateAcademyQuestionWithGemini(topic: AcademyTopic): Result<AcademyQuestion> =
        geminiService.generateAcademyQuestion(topic)

    // --- Feed & Comments ---

    fun observeLikedByMe(postId: String): Flow<Boolean> =
        repository.observePostLikedByMe(postId).catch { emit(false) }

    fun observeComments(postId: String): Flow<List<FeedComment>> =
        repository.observePostComments(postId).catch { emit(emptyList()) }

    fun observeCommentLikedByMe(postId: String, commentId: String): Flow<Boolean> =
        repository.observeCommentLikedByMe(postId, commentId).catch { emit(false) }

    private fun launchMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val result = block()
            result.onSuccess {
                _feedback.tryEmit(successMessage)
            }.onFailure { err ->
                _feedback.tryEmit(err.friendlyMessage("Action could not be completed."))
            }
        }
    }

    // --- Gemini AI Assistant ---

    fun askGemini(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            geminiService.streamGuidance(clean).collect { state ->
                _aiState.value = state
            }
        }
    }

    fun clearAiState() {
        aiJob?.cancel()
        _aiState.value = AiResponseState.Idle
    }

    suspend fun draftFeedPostWithGemini(topic: String): Result<String> =
        geminiService.draftCommunityPost(topic)

    // --- Social Feed Actions ---

    fun createFeedPost(
        title: String,
        content: String,
        category: FeedCategory,
        mediaType: FeedMediaType = FeedMediaType.NONE,
        mediaUrl: String = "",
        imageBase64: String = "",
        videoBase64: String = ""
    ) = launchMutation("Post shared live to the Islamic Feed.") {
        repository.createFeedPost(
            title = title,
            content = content,
            category = category,
            authorName = currentUserName,
            authorRole = currentUserRole.value,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            imageBase64 = imageBase64,
            videoBase64 = videoBase64
        )
    }

    fun updateFeedPost(
        postId: String,
        title: String,
        content: String,
        category: FeedCategory,
        mediaType: FeedMediaType = FeedMediaType.NONE,
        mediaUrl: String = "",
        imageBase64: String = "",
        videoBase64: String = ""
    ) = launchMutation("Post updated live.") {
        repository.updateFeedPost(
            postId = postId,
            title = title,
            content = content,
            category = category,
            mediaType = mediaType,
            mediaUrl = mediaUrl,
            imageBase64 = imageBase64,
            videoBase64 = videoBase64
        )
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _isFeedRefreshing.value = true
            repository.refreshFeedPosts()
                .onSuccess {
                    _feedback.tryEmit("Islamic Feed synced.")
                }
                .onFailure { err ->
                    _feedback.tryEmit(err.friendlyMessage("Offline — showing cached posts."))
                }
            _isFeedRefreshing.value = false
        }
    }

    fun toggleLikePost(postId: String, currentlyLiked: Boolean) {
        viewModelScope.launch {
            repository.toggleLikePost(postId, currentlyLiked, actorName = currentUserName).onFailure { err ->
                _feedback.tryEmit(err.friendlyMessage("Could not update like."))
            }
        }
    }

    fun addComment(
        postId: String,
        text: String,
        parentCommentId: String = "",
        replyToName: String = ""
    ) = launchMutation(if (parentCommentId.isBlank()) "Comment posted." else "Reply posted.") {
        repository.addComment(postId, currentUserName, text, parentCommentId, replyToName)
    }

    fun toggleLikeComment(postId: String, commentId: String, currentlyLiked: Boolean) {
        viewModelScope.launch {
            repository.toggleLikeComment(postId, commentId, currentlyLiked).onFailure { err ->
                _feedback.tryEmit(err.friendlyMessage("Could not update comment reaction."))
            }
        }
    }

    fun deleteComment(postId: String, commentId: String) =
        launchMutation("Comment removed.") {
            repository.deleteComment(postId, commentId)
        }

    fun incrementShareCount(postId: String) {
        viewModelScope.launch {
            repository.incrementShareCount(postId)
        }
    }

    fun deleteFeedPost(postId: String) =
        launchMutation("Post removed.") {
            repository.deleteFeedPost(postId)
        }

    fun reportFeedPost(post: FeedPost, reason: PostReportReason, details: String) =
        launchMutation("Thank you — report sent to mosque admins for review.") {
            repository.reportFeedPost(post, currentUserName, reason, details)
        }

    fun resolvePostReport(
        report: PostReport,
        newStatus: String,
        resolutionNote: String,
        removePost: Boolean
    ) = launchMutation(
        if (removePost) "Reported post removed & report resolved."
        else "Report marked ${newStatus.lowercase().replaceFirstChar { it.uppercase() }}."
    ) {
        repository.resolvePostReport(report, newStatus, resolutionNote, removePost)
    }

    fun deletePostReport(reportId: String) =
        launchMutation("Report removed from queue.") {
            repository.deletePostReport(reportId)
        }

    // --- Baitul Mal Campaigns ---

    fun launchCampaign(
        title: String,
        description: String,
        fundType: FundType,
        goalAmount: Double,
        currency: String,
        deadlineLabel: String
    ) = launchMutation("Baitul Mal campaign launched live.") {
        repository.launchCampaign(title, description, fundType, goalAmount, currency, deadlineLabel)
    }

    fun updateCampaign(
        campaignId: String,
        title: String,
        description: String,
        goalAmount: Double,
        currency: String,
        deadlineLabel: String
    ) = launchMutation("Campaign updated.") {
        repository.updateCampaign(campaignId, title, description, goalAmount, currency, deadlineLabel)
    }

    fun setCampaignStatus(campaignId: String, status: String) =
        launchMutation(
            when (status) {
                "CLOSED" -> "Campaign closed to new contributions."
                "ARCHIVED" -> "Campaign archived."
                else -> "Campaign reopened."
            }
        ) {
            repository.setCampaignStatus(campaignId, status)
        }

    fun deleteCampaign(campaignId: String) =
        launchMutation("Campaign deleted.") {
            repository.deleteCampaign(campaignId)
        }

    fun savePaymentSettings(settings: PaymentSettings) =
        launchMutation("Payment account instructions updated live!") {
            repository.savePaymentSettings(settings)
        }

    fun fetchLiveNisab(currencyCode: String) {
        viewModelScope.launch {
            _isFetchingNisab.value = true
            _nisabFetchError.value = null
            NisabRateService.fetchLiveNisab(currencyCode)
                .onSuccess { quote ->
                    _liveNisabQuote.value = quote
                }
                .onFailure { err ->
                    _nisabFetchError.value = "Could not reach live spot rates. Enter Nisab manually or retry."
                }
            _isFetchingNisab.value = false
        }
    }

    fun clearNisabError() {
        _nisabFetchError.value = null
    }

    fun applyNisabBenchmark(amount: Long, standard: String, updatedLabel: String) =
        launchMutation("Live Nisab benchmark updated.") {
            val current = paymentSettingsState.value
            repository.savePaymentSettings(
                current.copy(
                    nisabAmount = amount,
                    nisabStandard = standard,
                    nisabUpdatedLabel = updatedLabel
                )
            )
        }

    // --- Admin Service Request Management ---

    fun updateServiceRequestStatus(targetUserId: String, requestId: String, newStatus: String) =
        launchMutation("Request marked $newStatus.") {
            repository.updateServiceRequestStatus(targetUserId, requestId, newStatus)
        }

    fun deleteServiceRequest(targetUserId: String, requestId: String) =
        launchMutation("Service request deleted.") {
            repository.deleteServiceRequest(targetUserId, requestId)
        }

    // --- Profile, Admin & Mosque Actions ---

    fun saveMemberProfile(
        displayName: String,
        householdSize: Long,
        skills: String,
        committee: String,
        email: String,
        phone: String,
        address: String,
        emergencyContact: String,
        existingProfile: MemberProfile?
    ) = launchMutation("Member registration saved.") {
        repository.saveMemberProfile(
            displayName, householdSize, skills, committee, email, phone, address, emergencyContact, existingProfile
        )
    }

    fun updateMemberRole(targetUserId: String, newRole: MemberRole) =
        launchMutation("Role updated to ${newRole.label}.") {
            repository.updateMemberRole(targetUserId, newRole)
        }

    fun createAnnouncement(title: String, body: String, category: AnnouncementCategory, pinned: Boolean) =
        launchMutation("Official announcement published live.") {
            repository.createAnnouncement(title, body, category, pinned, currentUserName)
        }

    fun updateAnnouncement(id: String, title: String, body: String, category: AnnouncementCategory, pinned: Boolean) =
        launchMutation("Announcement updated.") {
            repository.updateAnnouncement(id, title, body, category, pinned)
        }

    fun setAnnouncementPinned(id: String, pinned: Boolean) =
        launchMutation(if (pinned) "Announcement pinned to top." else "Announcement unpinned.") {
            repository.setAnnouncementPinned(id, pinned)
        }

    fun setAnnouncementStatus(id: String, status: String) =
        launchMutation(if (status == "ARCHIVED") "Announcement archived." else "Announcement restored.") {
            repository.setAnnouncementStatus(id, status)
        }

    fun deleteAnnouncement(id: String) =
        launchMutation("Announcement deleted.") {
            repository.deleteAnnouncement(id)
        }

    fun createEvent(
        title: String,
        description: String,
        dateLabel: String,
        timeLabel: String,
        location: String,
        category: EventCategory,
        capacity: Long
    ) = launchMutation("Event created.") {
        repository.createEvent(title, description, dateLabel, timeLabel, location, category, capacity)
    }

    fun updateEvent(
        id: String,
        title: String,
        description: String,
        dateLabel: String,
        timeLabel: String,
        location: String,
        category: EventCategory,
        capacity: Long
    ) = launchMutation("Event updated.") {
        repository.updateEvent(id, title, description, dateLabel, timeLabel, location, category, capacity)
    }

    fun setEventStatus(id: String, status: String) =
        launchMutation(
            when (status) {
                "CLOSED" -> "Event RSVPs closed."
                "ARCHIVED" -> "Event archived."
                else -> "Event reopened."
            }
        ) {
            repository.setEventStatus(id, status)
        }

    fun deleteEvent(id: String) =
        launchMutation("Event deleted.") {
            repository.deleteEvent(id)
        }

    fun createProgram(
        title: String,
        instructor: String,
        summary: String,
        schedule: String,
        track: LearningTrack,
        level: LearningLevel,
        totalLessons: Long
    ) = launchMutation("Program added.") {
        repository.createProgram(title, instructor, summary, schedule, track, level, totalLessons)
    }

    fun updateProgram(
        id: String,
        title: String,
        instructor: String,
        summary: String,
        schedule: String,
        track: LearningTrack,
        level: LearningLevel,
        totalLessons: Long
    ) = launchMutation("Program updated.") {
        repository.updateProgram(id, title, instructor, summary, schedule, track, level, totalLessons)
    }

    fun setProgramStatus(id: String, status: String) =
        launchMutation(
            when (status) {
                "CLOSED" -> "Program enrollment closed."
                "ARCHIVED" -> "Program archived."
                else -> "Program reopened."
            }
        ) {
            repository.setProgramStatus(id, status)
        }

    fun deleteProgram(id: String) =
        launchMutation("Program deleted.") {
            repository.deleteProgram(id)
        }

    fun enrollInProgram(program: LearningProgram) =
        launchMutation("Enrolled in ${program.title}.") {
            val res = repository.enrollInProgram(program)
            if (res.isSuccess && context != null) {
                val cal = java.util.Calendar.getInstance().apply {
                    add(java.util.Calendar.DAY_OF_YEAR, 1)
                    set(java.util.Calendar.HOUR_OF_DAY, 18)
                    set(java.util.Calendar.MINUTE, 0)
                    set(java.util.Calendar.SECOND, 0)
                }
                NotificationHelper.scheduleEventReminderAlert(
                    context = context,
                    eventId = "prog_${program.id}",
                    title = program.title,
                    whenLabel = program.schedule,
                    location = "Masjidul Umar Academy",
                    triggerAtMillis = cal.timeInMillis
                )
            }
            res
        }

    fun advanceEnrollment(enrollment: Enrollment) =
        launchMutation("Progress updated.") {
            repository.advanceEnrollment(enrollment)
        }

    fun createInitiative(
        title: String,
        summary: String,
        category: InitiativeCategory,
        schedule: String,
        coordinator: String,
        spotsAvailable: Long
    ) = launchMutation("Initiative published.") {
        repository.createInitiative(title, summary, category, schedule, coordinator, spotsAvailable)
    }

    fun toggleRsvp(targetId: String, targetTitle: String, kind: String, currentlyJoined: Boolean) =
        launchMutation(if (currentlyJoined) "RSVP cancelled." else "Spot reserved.") {
            val res = repository.toggleRsvp(targetId, targetTitle, kind, currentlyJoined)
            val ctx = context
            if (res.isSuccess && ctx != null) {
                if (currentlyJoined) {
                    NotificationHelper.cancelEventReminderAlert(ctx, targetId)
                } else {
                    val event = (eventsState.value as? UiState.Success)?.data?.firstOrNull { it.id == targetId }
                    val triggerAt = event?.let {
                        IslamicCalendarHelper.parseEventStartMillis(it.dateLabel, it.timeLabel)
                    } ?: (System.currentTimeMillis() + 3_600_000L)
                    NotificationHelper.scheduleEventReminderAlert(
                        context = ctx,
                        eventId = targetId,
                        title = targetTitle,
                        whenLabel = event?.let { "${it.dateLabel} · ${it.timeLabel}" }.orEmpty(),
                        location = event?.location ?: "Masjidul Umar",
                        triggerAtMillis = triggerAt
                    )
                }
            }
            res
        }

    fun scheduleEventReminder(event: MosqueEvent) {
        val ctx = context ?: return
        val triggerAt = IslamicCalendarHelper.parseEventStartMillis(event.dateLabel, event.timeLabel)
        NotificationHelper.scheduleEventReminderAlert(
            context = ctx,
            eventId = event.id,
            title = event.title,
            whenLabel = "${event.dateLabel} · ${event.timeLabel}",
            location = event.location,
            triggerAtMillis = triggerAt
        )
        viewModelScope.launch {
            repository.createNotificationForUser(
                targetUserId = currentUserId,
                actorName = "Mosque Calendar",
                type = AppNotificationType.EVENT_REMINDER,
                title = "Reminder set: ${event.title}",
                body = "${event.dateLabel} · ${event.timeLabel} at ${event.location}",
                targetRefId = event.id
            )
        }
        _feedback.tryEmit("Reminder set for ${event.title}.")
    }

    fun submitServiceRequest(category: ServiceRequestCategory, subject: String, details: String) =
        launchMutation("Request submitted confidentially.") {
            repository.submitServiceRequest(category, subject, details)
        }

    fun logAttendance(activityTitle: String, category: AttendanceCategory, notes: String) =
        launchMutation("Attendance recorded.") {
            repository.logAttendance(activityTitle, category, notes)
        }

    fun deleteAttendance(attendanceId: String) =
        launchMutation("Check-in removed.") {
            repository.deleteAttendance(attendanceId)
        }

    fun postInternalNotice(title: String, body: String, audience: NoticeAudience) =
        launchMutation("Official notice posted.") {
            repository.postInternalNotice(title, body, audience, currentUserName)
        }

    fun deleteInternalNotice(noticeId: String) =
        launchMutation("Notice deleted.") {
            repository.deleteInternalNotice(noticeId)
        }

    fun recordDonation(
        donorName: String,
        fundType: FundType,
        amount: Double,
        currency: String,
        paymentMethod: PaymentMethod,
        receiptMessage: String,
        transactionRef: String,
        note: String,
        campaignId: String? = null
    ) = launchMutation("Receipt submitted for Admin verification! JazakAllah Khair.") {
        repository.recordDonation(
            donorName, fundType, amount, currency, paymentMethod, receiptMessage, transactionRef, note, campaignId
        )
    }

    fun verifyDonation(donation: DonationRecord, reviewNote: String) =
        launchMutation("Verified ${donation.donorName}'s contribution & updated dashboard!") {
            repository.verifyDonation(donation, reviewNote)
        }

    fun rejectDonation(donation: DonationRecord, reviewNote: String) =
        launchMutation("Updated review status for ${donation.donorName}.") {
            repository.rejectDonation(donation, reviewNote)
        }

    fun deleteDonation(donationId: String) =
        launchMutation("Donation record deleted.") {
            repository.deleteDonation(donationId)
        }

    fun publishFinancialReport(
        periodLabel: String,
        incomeAmount: Double,
        expenseAmount: Double,
        zakatAmount: Double,
        currency: String,
        summary: String
    ) = launchMutation("Financial report published.") {
        repository.publishFinancialReport(periodLabel, incomeAmount, expenseAmount, zakatAmount, currency, summary)
    }

    // --- Admin Account Approval Actions ---

    fun submitAdminAccessRequest(displayName: String, requestedTitle: String, note: String) =
        launchMutation("Admin account submitted! Awaiting database approval.") {
            repository.submitAdminAccessRequest(displayName, requestedTitle, note)
        }

    fun approveAdminRequest(request: AdminAccessRequest, message: String) =
        launchMutation("Approved ${request.displayName}! Notification sent.") {
            repository.approveAdminRequest(request, message)
        }

    fun rejectAdminRequest(request: AdminAccessRequest, message: String) =
        launchMutation("Updated request status for ${request.displayName}.") {
            repository.rejectAdminRequest(request, message)
        }

    fun deleteAdminRequest(targetUid: String) =
        launchMutation("Admin request deleted.") {
            repository.deleteAdminRequest(targetUid)
        }

    // --- Khutbah / Lecture Audio Archive ---

    fun createKhutbah(
        title: String,
        speaker: String,
        category: KhutbahCategory,
        summary: String,
        audioUrl: String,
        durationLabel: String,
        dateLabel: String
    ) = launchMutation("Recording published to archive.") {
        repository.createKhutbah(title, speaker, category, summary, audioUrl, durationLabel, dateLabel)
    }

    fun updateKhutbah(
        khutbahId: String,
        title: String,
        speaker: String,
        category: KhutbahCategory,
        summary: String,
        audioUrl: String,
        durationLabel: String,
        dateLabel: String
    ) = launchMutation("Recording updated.") {
        repository.updateKhutbah(khutbahId, title, speaker, category, summary, audioUrl, durationLabel, dateLabel)
    }

    fun deleteKhutbah(khutbahId: String) =
        launchMutation("Recording removed from archive.") {
            repository.deleteKhutbah(khutbahId)
        }

    // --- Ramadan & Habit Tracker ---

    fun upsertFastingLog(dateKey: String, status: FastingStatus, note: String = "") =
        launchMutation("Fasting log updated.") {
            repository.upsertFastingLog(dateKey, status, note)
        }

    fun deleteFastingLog(dateKey: String) =
        launchMutation("Fasting entry cleared.") {
            repository.deleteFastingLog(dateKey)
        }

    fun updateDailyHabits(
        dateKey: String,
        quranRead: Boolean,
        hifzDone: Boolean,
        prayersDone: Boolean,
        adhkarDone: Boolean,
        xpEarned: Long,
        xpDelta: Long
    ) = launchMutation(
        if (xpDelta > 0) "Habit saved · +$xpDelta Academy XP!" else "Daily habits updated."
    ) {
        repository.upsertHabitLogAndAwardXp(
            dateKey, quranRead, hifzDone, prayersDone, adhkarDone, xpEarned, xpDelta
        )
    }

    // --- Private Imam Q&A & Counseling Inbox ---

    fun submitImamRequest(
        senderName: String,
        requestType: ImamRequestType,
        topic: ImamRequestTopic,
        subject: String,
        message: String,
        preferredDate: String,
        preferredTime: String,
        anonymous: Boolean
    ) = launchMutation("Sent privately to the Imam.") {
        repository.submitImamRequest(
            senderName, requestType, topic, subject, message, preferredDate, preferredTime, anonymous
        )
    }

    fun replyToImamRequest(
        targetUserId: String,
        requestId: String,
        status: ImamRequestStatus,
        imamReply: String,
        repliedByName: String,
        scheduledSlot: String
    ) = launchMutation("Response sent to member.") {
        repository.replyToImamRequest(
            targetUserId, requestId, status, imamReply, repliedByName, scheduledSlot
        )
    }

    fun deleteImamRequest(targetUserId: String, requestId: String) =
        launchMutation("Message deleted.") {
            repository.deleteImamRequest(targetUserId, requestId)
        }

    // --- In-App Notifications Inbox Actions ---

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val unreadIds = (notificationsState.value as? UiState.Success)?.data
            ?.filter { !it.read }
            ?.map { it.id }
            .orEmpty()
        if (unreadIds.isEmpty()) return
        launchMutation("All notifications marked as read.") {
            repository.markAllNotificationsRead(unreadIds)
        }
    }

    fun deleteNotification(notificationId: String) =
        launchMutation("Notification removed.") {
            repository.deleteNotification(notificationId)
        }

    // --- Google Play Compliant Account Deletion ---

    fun deleteAccount(onDeleted: () -> Unit) {
        val ctx = context ?: return
        viewModelScope.launch {
            _isDeletingAccount.value = true
            val result = repository.deleteAccountAndData(ctx)
            _isDeletingAccount.value = false
            result.onSuccess {
                _feedback.tryEmit("Your account and personal records have been permanently deleted.")
                onDeleted()
            }.onFailure { err ->
                if (err is FirebaseAuthRecentLoginRequiredException) {
                    _feedback.tryEmit(
                        "Security check: please sign out, sign right back in with Google, and tap Delete Account again."
                    )
                } else {
                    _feedback.tryEmit(err.friendlyMessage("Could not complete account deletion."))
                }
            }
        }
    }
}

