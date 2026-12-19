package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import android.widget.Toast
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
import com.example.widget.QuranVerseWidgetHelper
import com.example.data.AcademyQuestion
import com.example.data.AcademySeedData
import com.example.data.AcademyTopic
import com.example.data.CeremonyServiceInfo
import com.example.data.CommunityInitiative
import com.example.data.EducationCircleInfo
import com.example.data.Enrollment
import com.example.data.InitiativeCategory
import com.example.data.KhutbahPlaybackService
import com.example.data.LearningLevel
import com.example.data.LearningProgram
import com.example.data.LearningTrack
import com.example.data.LocalAppLanguage
import com.example.data.MosqueInfoData
import com.example.data.NoorulBayanProgressRepository
import com.example.data.NoorulLesson
import com.example.data.NoorulProgressState
import com.example.data.QuranApiService
import com.example.data.QuranAyah
import com.example.data.QuranOfflineSurahStatus
import com.example.data.ServiceRequest
import com.example.data.ServiceRequestCategory
import com.example.data.UiState
import com.example.data.tr
import com.example.data.trText
import com.example.ui.MasjidViewModel
import com.example.ui.components.AdminLifecycleMenu
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.launch

@Composable
fun ProgramsScreen(viewModel: MasjidViewModel) {
    // 0 = Qur'an Reader, 1 = Interactive Academy, 2 = Programs & Care
    var selectedSection by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val currentRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val canManageEducation = currentRole.canManagePrograms || viewModel.adminAccess

    val programsState by viewModel.programsState.collectAsStateWithLifecycle()
    val enrollmentsState by viewModel.enrollmentsState.collectAsStateWithLifecycle()
    val initiativesState by viewModel.initiativesState.collectAsStateWithLifecycle()
    val rsvpsState by viewModel.rsvpsState.collectAsStateWithLifecycle()
    val requestsState by viewModel.serviceRequestsState.collectAsStateWithLifecycle()
    val khutbahsState by viewModel.khutbahsState.collectAsStateWithLifecycle()
    val khutbahPlayerState by KhutbahPlaybackService.playerState.collectAsStateWithLifecycle()
    var showFullKhutbahSheet by remember { mutableStateOf(false) }

    // Qur'an state
    val surahListState by viewModel.surahListState.collectAsStateWithLifecycle()
    val currentSurahState by viewModel.currentSurahState.collectAsStateWithLifecycle()
    val quranBookmarkState by viewModel.quranBookmarkState.collectAsStateWithLifecycle()
    val quranBookmarksState by viewModel.quranBookmarksState.collectAsStateWithLifecycle()
    val selectedReciter by viewModel.selectedReciter.collectAsStateWithLifecycle()
    val pendingScrollAyah by viewModel.pendingScrollAyah.collectAsStateWithLifecycle()

    val quranLastRead = (quranBookmarkState as? UiState.Success)?.data
    val allQuranBookmarks = (quranBookmarksState as? UiState.Success)?.data ?: emptyList()
    val savedAyahBookmarks = remember(allQuranBookmarks) {
        allQuranBookmarks.filter { it.id != "current" }
    }
    var quranSearchQuery by remember { mutableStateOf("") }
    var showAllBookmarks by remember { mutableStateOf(false) }
    var arabicFontSizeSp by remember { mutableIntStateOf(25) }
    var showQuranTranslation by remember { mutableStateOf(true) }
    var showTransliteration by remember { mutableStateOf(false) }
    var showInlineFootnotes by remember { mutableStateOf(false) }
    var readerTheme by remember { mutableStateOf(QuranReaderTheme.IVORY) }
    var showOnlyOfflineSurahs by remember { mutableStateOf(false) }
    var bookmarkDialogTarget by remember { mutableStateOf<Triple<Int, String, QuranAyah>?>(null) }
    var tafsirDialogTarget by remember { mutableStateOf<Triple<Int, String, QuranAyah>?>(null) }

    val quranApiService = remember(context) { QuranApiService(context) }
    val offlineStatusMap = remember { mutableStateMapOf<Int, QuranOfflineSurahStatus>() }
    var totalOfflineBytes by remember { mutableStateOf(0L) }
    var downloadingSurahNumber by remember { mutableStateOf<Int?>(null) }
    var downloadProgressText by remember { mutableStateOf("") }
    var downloadProgressFraction by remember { mutableFloatStateOf(0f) }

    fun refreshOfflineStatuses() {
        val list = (surahListState as? UiState.Success)?.data ?: return
        list.forEach { s ->
            offlineStatusMap[s.number] = quranApiService.getOfflineSurahStatus(s.number, s.numberOfAyahs, selectedReciter)
        }
        totalOfflineBytes = quranApiService.getTotalOfflineStorageBytes()
    }

    LaunchedEffect(surahListState, selectedReciter) {
        refreshOfflineStatuses()
    }

    // Noorul Bayan Arabic Academy state (100% offline)
    var academyMode by remember { mutableIntStateOf(0) } // 0 = Noorul Bayan, 1 = Islamic Quiz MCQs
    val noorulRepo = remember(context) { NoorulBayanProgressRepository(context) }
    val noorulProgress by noorulRepo.progressFlow.collectAsStateWithLifecycle(initialValue = NoorulProgressState())
    var showAlphabetChart by remember { mutableStateOf(false) }
    var activeNoorulLesson by remember { mutableStateOf<NoorulLesson?>(null) }
    val arabicSpeechHelper = remember(context) { ArabicSpeechHelper(context) }
    DisposableEffect(arabicSpeechHelper) {
        onDispose { arabicSpeechHelper.release() }
    }

    val listState = rememberLazyListState()

    val audioController = rememberQuranAudioController(
        reciter = selectedReciter,
        localAudioResolver = { rec, surahNum, globalNum ->
            quranApiService.getLocalAyahAudioFile(rec, surahNum, globalNum)
        },
        onAyahChanged = { surahNum, surahName, ayahNum, isAutoAdvance ->
            if (!isAutoAdvance) {
                viewModel.updateLastReadBookmark(surahNum, surahName, ayahNum)
            }
            val currentLoaded = (currentSurahState as? UiState.Success)?.data
            if (isAutoAdvance && selectedSection == 0 && currentLoaded?.summary?.number == surahNum) {
                val ayahIdx = currentLoaded.ayahs.indexOfFirst { it.numberInSurah == ayahNum }
                if (ayahIdx >= 0) {
                    scope.launch {
                        listState.animateScrollToItem(QURAN_READER_AYAH_START_INDEX + ayahIdx)
                    }
                }
            }
        }
    )

    // Academy state
    val academyQuestionsState by viewModel.academyQuestionsState.collectAsStateWithLifecycle()
    val academyProgressState by viewModel.academyProgressState.collectAsStateWithLifecycle()
    val liveAcademyQuestions = (academyQuestionsState as? UiState.Success)?.data ?: emptyList()
    val academyProgressList = (academyProgressState as? UiState.Success)?.data ?: emptyList()
    val generatedAiQuestions = remember { mutableStateListOf<AcademyQuestion>() }
    var selectedAcademyTopic by remember { mutableStateOf<AcademyTopic?>(null) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var academySessionStreak by remember { mutableIntStateOf(0) }
    var academyShuffleSeed by remember { mutableIntStateOf(0) }
    var isGeneratingAiQuestion by remember { mutableStateOf(false) }
    var aiQuestionError by remember { mutableStateOf<String?>(null) }
    var showCreateQuestionDialog by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<AcademyQuestion?>(null) }
    var deletingQuestion by remember { mutableStateOf<AcademyQuestion?>(null) }
    var showArchivedQuestions by remember { mutableStateOf(false) }

    val archivedQuestionCount = remember(liveAcademyQuestions) {
        liveAcademyQuestions.count { it.status == "ARCHIVED" }
    }
    val mergedAcademyQuestions = remember(
        liveAcademyQuestions,
        generatedAiQuestions.size,
        selectedAcademyTopic,
        canManageEducation,
        showArchivedQuestions,
        academyShuffleSeed
    ) {
        val visibleLive = liveAcademyQuestions.filter {
            it.status != "ARCHIVED" || (canManageEducation && showArchivedQuestions)
        }
        val base = generatedAiQuestions + visibleLive + AcademySeedData.starterQuestions
        val filtered = if (selectedAcademyTopic == null) base else base.filter { it.topic == selectedAcademyTopic?.name }
        if (academyShuffleSeed == 0) filtered else filtered.shuffled(java.util.Random(academyShuffleSeed.toLong()))
    }

    var selectedTrack by remember { mutableStateOf<LearningTrack?>(null) }
    var selectedInitiativeCategory by remember { mutableStateOf<InitiativeCategory?>(null) }
    var showCreateProgramDialog by remember { mutableStateOf(false) }
    var editingProgram by remember { mutableStateOf<LearningProgram?>(null) }
    var deletingProgram by remember { mutableStateOf<LearningProgram?>(null) }
    var showArchivedPrograms by remember { mutableStateOf(false) }
    var showHandbooks by remember { mutableStateOf(false) }
    var showCreateInitiativeDialog by remember { mutableStateOf(false) }
    var showRequestDialog by remember { mutableStateOf(false) }
    var deletingServiceRequest by remember { mutableStateOf<ServiceRequest?>(null) }
    var requestInitialCategory by remember { mutableStateOf(ServiceRequestCategory.NIKAH) }

    val enrollments = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
    val enrolledIds = remember(enrollments) { enrollments.map { it.programId }.toSet() }
    val joinedIds = remember(rsvpsState) {
        (rsvpsState as? UiState.Success)?.data?.map { it.targetId }?.toSet() ?: emptySet()
    }

    LaunchedEffect(Unit) {
        viewModel.loadSurahList()
    }

    LaunchedEffect(selectedSection) {
        if (selectedSection != 0) {
            audioController.stop()
        }
    }

    LaunchedEffect(pendingScrollAyah, currentSurahState, selectedSection) {
        val targetAyah = pendingScrollAyah ?: return@LaunchedEffect
        val loaded = (currentSurahState as? UiState.Success)?.data ?: return@LaunchedEffect
        if (selectedSection != 0) return@LaunchedEffect
        val idx = loaded.ayahs.indexOfFirst { it.numberInSurah == targetAyah }
        if (idx >= 0) {
            listState.animateScrollToItem(QURAN_READER_AYAH_START_INDEX + idx)
        }
        viewModel.consumePendingScrollAyah()
    }

    BackHandler(enabled = selectedSection == 0 && currentSurahState != null) {
        viewModel.closeSurahReader()
    }

    val bottomPadding = when {
        selectedSection == 0 && audioController.uiState.isActive -> 232.dp
        selectedSection == 3 && khutbahPlayerState.recordingId.isNotBlank() -> 240.dp
        else -> 104.dp
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = when (selectedSection) {
                            0 -> stringResource(R.string.programs_quran_title)
                            1 -> stringResource(R.string.programs_academy_title)
                            2 -> stringResource(R.string.programs_care_title)
                            else -> tr("Khutbah Archive", "Archives Khutbah", "أرشيف الخطب")
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when (selectedSection) {
                            0 -> stringResource(R.string.programs_quran_subtitle)
                            1 -> stringResource(R.string.programs_academy_subtitle)
                            2 -> stringResource(R.string.programs_care_subtitle)
                            else -> tr(
                                "Recorded Friday sermons & Islamic classes with offline playback",
                                "Sermons du vendredi et cours avec écoute hors ligne",
                                "خطب الجمعة والدروس المسجلة للاستماع دون إنترنت"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Segmented Switcher (4 tabs)
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedSection == 0,
                        onClick = { selectedSection = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 4),
                        icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        modifier = Modifier.testTag("programs_quran_tab")
                    ) {
                        Text(stringResource(R.string.programs_tab_quran), maxLines = 1)
                    }
                    SegmentedButton(
                        selected = selectedSection == 1,
                        onClick = { selectedSection = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 4),
                        icon = { Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        modifier = Modifier.testTag("programs_academy_tab")
                    ) {
                        Text(stringResource(R.string.programs_tab_academy), maxLines = 1)
                    }
                    SegmentedButton(
                        selected = selectedSection == 2,
                        onClick = { selectedSection = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 4),
                        icon = { Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        modifier = Modifier.testTag("programs_care_tab")
                    ) {
                        Text(stringResource(R.string.programs_tab_care), maxLines = 1)
                    }
                    SegmentedButton(
                        selected = selectedSection == 3,
                        onClick = { selectedSection = 3 },
                        shape = SegmentedButtonDefaults.itemShape(index = 3, count = 4),
                        icon = { Icon(Icons.Rounded.Headphones, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        modifier = Modifier.testTag("programs_khutbah_tab")
                    ) {
                        Text(tr("Khutbahs", "Khutbahs", "الخطب"), maxLines = 1)
                    }
                }
            }

            if (selectedSection == 0) {
                quranReaderSection(
                    surahListState = surahListState,
                    currentSurahState = currentSurahState,
                    lastReadBookmark = quranLastRead,
                    savedBookmarks = savedAyahBookmarks,
                    showAllBookmarks = showAllBookmarks,
                    onToggleShowAllBookmarks = { showAllBookmarks = !showAllBookmarks },
                    searchQuery = quranSearchQuery,
                    onSearchChange = { quranSearchQuery = it },
                    selectedReciter = selectedReciter,
                    onSelectReciter = { viewModel.setReciter(it) },
                    arabicFontSizeSp = arabicFontSizeSp,
                    onFontSizeChange = { arabicFontSizeSp = it },
                    showTranslation = showQuranTranslation,
                    onToggleTranslation = { showQuranTranslation = !showQuranTranslation },
                    showTransliteration = showTransliteration,
                    onToggleTransliteration = { showTransliteration = !showTransliteration },
                    showInlineFootnotes = showInlineFootnotes,
                    onToggleInlineFootnotes = { showInlineFootnotes = !showInlineFootnotes },
                    readerTheme = readerTheme,
                    onCycleReaderTheme = {
                        readerTheme = when (readerTheme) {
                            QuranReaderTheme.IVORY -> QuranReaderTheme.SEPIA
                            QuranReaderTheme.SEPIA -> QuranReaderTheme.NIGHT
                            QuranReaderTheme.NIGHT -> QuranReaderTheme.IVORY
                        }
                    },
                    offlineStatusMap = offlineStatusMap,
                    downloadingSurahNumber = downloadingSurahNumber,
                    downloadProgressText = downloadProgressText,
                    downloadProgressFraction = downloadProgressFraction,
                    showOnlyOfflineSurahs = showOnlyOfflineSurahs,
                    onToggleOnlyOfflineSurahs = { showOnlyOfflineSurahs = !showOnlyOfflineSurahs },
                    totalOfflineBytes = totalOfflineBytes,
                    onDownloadSurah = { content ->
                        if (downloadingSurahNumber == null) {
                            downloadingSurahNumber = content.summary.number
                            downloadProgressFraction = 0f
                            downloadProgressText = trText(appLanguage, "Preparing download...", "Préparation du téléchargement...", "جارٍ تجهيز التحميل...")
                            scope.launch {
                                val res = quranApiService.downloadSurahForOffline(content, selectedReciter) { done, total, msg ->
                                    downloadProgressFraction = if (total > 0) done.toFloat() / total.toFloat() else 0f
                                    downloadProgressText = msg
                                }
                                downloadingSurahNumber = null
                                refreshOfflineStatuses()
                                if (res.isSuccess) {
                                    Toast.makeText(
                                        context,
                                        trText(
                                            appLanguage,
                                            "${content.summary.englishName} saved for offline reading, Tafsir & audio!",
                                            "${content.summary.englishName} enregistrée hors ligne (lecture, Tafsir & audio) !",
                                            "تم حفظ سورة ${content.summary.arabicName} للقراءة والتفسير والصوت دون إنترنت!"
                                        ),
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        trText(appLanguage, "Download failed: check internet connection.", "Échec du téléchargement : vérifiez la connexion.", "فشل التحميل: تحقق من الاتصال بالإنترنت."),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    },
                    onDownloadSurahFromList = { summary ->
                        if (downloadingSurahNumber == null) {
                            downloadingSurahNumber = summary.number
                            downloadProgressFraction = 0f
                            downloadProgressText = trText(appLanguage, "Downloading ${summary.englishName}...", "Téléchargement de ${summary.englishName}...", "جارٍ تحميل سورة ${summary.arabicName}...")
                            scope.launch {
                                val res = quranApiService.downloadSurahByNumber(summary.number, selectedReciter) { done, total, msg ->
                                    downloadProgressFraction = if (total > 0) done.toFloat() / total.toFloat() else 0f
                                    downloadProgressText = msg
                                }
                                downloadingSurahNumber = null
                                refreshOfflineStatuses()
                                if (res.isSuccess) {
                                    Toast.makeText(
                                        context,
                                        trText(
                                            appLanguage,
                                            "${summary.englishName} saved for offline use!",
                                            "${summary.englishName} enregistrée hors ligne !",
                                            "تم حفظ سورة ${summary.arabicName} للاستخدام دون إنترنت!"
                                        ),
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        trText(appLanguage, "Download failed: check internet connection.", "Échec du téléchargement : vérifiez la connexion.", "فشل التحميل: تحقق من الاتصال بالإنترنت."),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    },
                    onDeleteOfflineSurah = { num ->
                        scope.launch {
                            quranApiService.deleteOfflineSurah(num, selectedReciter)
                            refreshOfflineStatuses()
                            Toast.makeText(
                                context,
                                trText(appLanguage, "Removed offline Surah download.", "Téléchargement hors ligne supprimé.", "تم حذف السورة المحفوظة دون إنترنت."),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onOpenTafsir = { num, name, ayah ->
                        tafsirDialogTarget = Triple(num, name, ayah)
                    },
                    onOpenSurah = { number ->
                        viewModel.openSurah(number)
                        scope.launch { listState.scrollToItem(0) }
                    },
                    onOpenBookmark = { surahNum, ayahNum ->
                        viewModel.openSurahAtAyah(surahNum, ayahNum)
                    },
                    onCloseSurah = {
                        viewModel.closeSurahReader()
                        scope.launch { listState.scrollToItem(0) }
                    },
                    onBookmarkClick = { num, name, ayah ->
                        bookmarkDialogTarget = Triple(num, name, ayah)
                    },
                    onRemoveBookmark = { bm ->
                        viewModel.removeQuranBookmark(
                            bookmarkId = bm.id,
                            label = "${bm.surahName} · Ayah ${bm.ayahNumber}"
                        )
                    },
                    audioState = audioController.uiState,
                    onPlaySurah = { content ->
                        if (audioController.uiState.currentSurahNumber == content.summary.number) {
                            audioController.togglePlayPause()
                        } else {
                            audioController.playSurahFromStart(
                                surahNumber = content.summary.number,
                                surahName = content.summary.englishName,
                                ayahs = content.ayahs
                            )
                        }
                    },
                    onToggleAyahAudio = { surahNum, surahName, ayah, playlist ->
                        audioController.toggleAyah(ayah, surahNum, surahName, playlist)
                    },
                    onPinWidget = {
                        if (!QuranVerseWidgetHelper.requestPinWidget(context)) {
                            Toast.makeText(
                                context,
                                trText(
                                    appLanguage,
                                    "Long-press your home screen and open Widgets -> Masjid Umar to pin Qur'an verses.",
                                    "Appuyez longuement sur l'écran d'accueil puis Widgets -> Masjid Umar pour épingler les versets.",
                                    "اضغط مطولًا على الشاشة الرئيسية وافتح الأدوات -> مسجد عمر لتثبيت آيات القرآن."
                                ),
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            } else if (selectedSection == 3) {
                khutbahArchiveSection(
                    viewModel = viewModel,
                    khutbahsState = khutbahsState,
                    playerState = khutbahPlayerState,
                    canManage = canManageEducation,
                    isAdmin = viewModel.adminAccess,
                    onOpenFullSheet = { showFullKhutbahSheet = true },
                    onAddClick = { showFullKhutbahSheet = true }
                )
            } else if (selectedSection == 1) {
                val activeLesson = activeNoorulLesson
                if (activeLesson != null) {
                    item(key = "noorul_active_lesson") {
                        NoorulBayanLessonView(
                            lesson = activeLesson,
                            speechHelper = arabicSpeechHelper,
                            autoAdvanceEnabled = noorulProgress.autoAdvance,
                            soundFxEnabled = noorulProgress.soundFxEnabled,
                            onToggleAutoAdvance = { enabled ->
                                scope.launch { noorulRepo.setAutoAdvance(enabled) }
                            },
                            onToggleSoundFx = { enabled ->
                                scope.launch { noorulRepo.setSoundFxEnabled(enabled) }
                            },
                            onCompleteLesson = { xp, solved ->
                                scope.launch {
                                    noorulRepo.recordLessonComplete(activeLesson.id, xp, solved)
                                }
                            },
                            onExit = { activeNoorulLesson = null }
                        )
                    }
                } else {
                    item(key = "academy_mode_switcher") {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = academyMode == 0,
                                onClick = { academyMode = 0 },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                modifier = Modifier.testTag("academy_noorul_bayan_tab")
                            ) {
                                Text(tr("Noorul Bayan", "Noorul Bayan", "نور البيان"), maxLines = 1)
                            }
                            SegmentedButton(
                                selected = academyMode == 1,
                                onClick = { academyMode = 1 },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                modifier = Modifier.testTag("academy_quiz_mcq_tab")
                            ) {
                                Text(tr("Islamic Quiz", "Quiz islamique", "اختبار إسلامي"), maxLines = 1)
                            }
                        }
                    }

                    if (academyMode == 0) {
                        noorulBayanPathSection(
                            progress = noorulProgress,
                            showAlphabetChart = showAlphabetChart,
                            onToggleAlphabetChart = { showAlphabetChart = !showAlphabetChart },
                            onStartLesson = { lesson ->
                                activeNoorulLesson = lesson
                                scope.launch { listState.scrollToItem(0) }
                            },
                            onSpeakPreview = { ar, latin ->
                                arabicSpeechHelper.speakArabic(ar, latin, slow = false)
                            }
                        )
                    } else {
                        if (canManageEducation && archivedQuestionCount > 0) {
                            item {
                                FilterChip(
                                    selected = showArchivedQuestions,
                                    onClick = {
                                        showArchivedQuestions = !showArchivedQuestions
                                        currentQuestionIndex = 0
                                        selectedOptionIndex = null
                                    },
                                    label = {
                                        Text(
                                            if (showArchivedQuestions) tr("Hide archived ($archivedQuestionCount)", "Masquer archivées ($archivedQuestionCount)", "إخفاء المؤرشف ($archivedQuestionCount)")
                                            else tr("Show archived ($archivedQuestionCount)", "Afficher archivées ($archivedQuestionCount)", "عرض المؤرشف ($archivedQuestionCount)")
                                        )
                                    },
                                    modifier = Modifier.testTag("toggle_archived_questions_chip")
                                )
                            }
                        }
                        academyQuizSection(
                    questions = mergedAcademyQuestions,
                    progressList = academyProgressList,
                    selectedTopic = selectedAcademyTopic,
                    onSelectTopic = { topic ->
                        selectedAcademyTopic = topic
                        currentQuestionIndex = 0
                        selectedOptionIndex = null
                    },
                    currentIndex = currentQuestionIndex,
                    selectedOptionIndex = selectedOptionIndex,
                    sessionStreak = academySessionStreak,
                    isGeneratingAi = isGeneratingAiQuestion,
                    aiError = aiQuestionError,
                    isAdmin = canManageEducation,
                    canDelete = viewModel.adminAccess,
                    onSelectAnswer = { question, optionIdx ->
                        selectedOptionIndex = optionIdx
                        val isCorrect = optionIdx.toLong() == question.correctIndex
                        academySessionStreak = if (isCorrect) academySessionStreak + 1 else 0
                        viewModel.recordAcademyAnswer(
                            topic = AcademyTopic.safeValueOf(question.topic),
                            isCorrect = isCorrect
                        )
                    },
                    onPreviousQuestion = {
                        val size = mergedAcademyQuestions.size.coerceAtLeast(1)
                        currentQuestionIndex = (currentQuestionIndex - 1 + size) % size
                        selectedOptionIndex = null
                    },
                    onNextQuestion = {
                        currentQuestionIndex += 1
                        selectedOptionIndex = null
                    },
                    onShuffleDeck = {
                        academyShuffleSeed += 1
                        currentQuestionIndex = 0
                        selectedOptionIndex = null
                    },
                    onEditQuestion = { editingQuestion = it },
                    onToggleArchiveQuestion = { q ->
                        val next = if (q.status == "ARCHIVED") "ACTIVE" else "ARCHIVED"
                        viewModel.setAcademyQuestionStatus(q.id, next)
                    },
                    onDeleteQuestion = { deletingQuestion = it },
                    onGenerateAiQuestion = {
                        if (!isGeneratingAiQuestion) {
                            isGeneratingAiQuestion = true
                            aiQuestionError = null
                            val topic = selectedAcademyTopic ?: AcademyTopic.entries.random()
                            scope.launch {
                                viewModel.generateAcademyQuestionWithGemini(topic)
                                    .onSuccess { generated ->
                                        generatedAiQuestions.add(0, generated)
                                        currentQuestionIndex = 0
                                        selectedOptionIndex = null
                                    }
                                    .onFailure { err ->
                                        aiQuestionError = err.localizedMessage ?: trText(
                                            appLanguage,
                                            "Could not generate question right now.",
                                            "Impossible de générer une question pour le moment.",
                                            "تعذر إنشاء سؤال في الوقت الحالي."
                                        )
                                    }
                                isGeneratingAiQuestion = false
                            }
                        }
                    },
                    onOpenAddQuestion = { showCreateQuestionDialog = true }
                        )
                    }
                }
            } else {
                // Featured Education Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_quran_study_1797620507256),
                            contentDescription = tr("Madarassatu L-Ummah learning hall", "Salle d'étude Madarassatu L-Ummah", "قاعة مدرسة الأمة"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x44071E17), Color(0xE00B3B2E))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            InfoBadge(
                                label = tr("Islamic Education", "Éducation islamique", "التعليم الإسلامي"),
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Madarassatu L-Ummah",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = tr(
                                    "Qur'an classes for all ages, Men's Study Circles & An-Nur Women's Group",
                                    "Cours de Coran pour tous âges, cercles d'hommes & groupe An-Nur",
                                    "حلقات القرآن لجميع الأعمار وحلقات الرجال ومجموعة النور للنساء"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Core Mosque Circles
                item {
                    SectionHeader(
                        title = tr("Core Study Circles", "Cercles d'étude principaux", "حلقات العلم الأساسية"),
                        subtitle = tr("Dedicated learning spaces for every generation", "Des espaces d'apprentissage pour chaque génération", "مساحات تعليمية مخصصة لكل جيل")
                    )
                }

                items(MosqueInfoData.educationCircles) { circle ->
                    EducationCircleCard(circle)
                }

                // Active Enrollments Progress
                if (enrollments.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = tr("My Learning Progress", "Ma progression", "تقدمي التعليمي"),
                            subtitle = tr(
                                "${enrollments.size} active enrollment${if (enrollments.size == 1) "" else "s"}",
                                "${enrollments.size} inscription${if (enrollments.size == 1) "" else "s"} active${if (enrollments.size == 1) "" else "s"}",
                                "${enrollments.size} تسجيل نشط"
                            )
                        )
                    }
                    items(enrollments, key = { it.id }) { enrollment ->
                        EnrollmentProgressCard(
                            enrollment = enrollment,
                            onMarkLesson = { viewModel.advanceEnrollment(enrollment) }
                        )
                    }
                }

                // Live Programs Catalog
                item {
                    SectionHeader(
                        title = tr("Enrolled Class Catalog", "Catalogue des cours", "دليل الحلقات والدروس"),
                        subtitle = if (canManageEducation) {
                            tr("Managed live by Educators & Admins", "Géré en direct par les enseignants et admins", "يدار مباشرة بواسطة المعلمين والمشرفين")
                        } else {
                            tr("Live classes managed by Madarassatu faculty", "Cours en direct animés par les enseignants de Madarassatu", "حلقات مباشرة بإشراف هيئة التدريس")
                        },
                        actionLabel = if (canManageEducation) tr("Add Class", "Ajouter", "إضافة حلقة") else null,
                        onActionClick = if (canManageEducation) {
                            { showCreateProgramDialog = true }
                        } else null
                    )
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedTrack == null,
                            onClick = { selectedTrack = null },
                            label = { Text(tr("All Tracks", "Tous les parcours", "جميع المسارات")) }
                        )
                        LearningTrack.entries.forEach { track ->
                            FilterChip(
                                selected = selectedTrack == track,
                                onClick = { selectedTrack = track },
                                label = { Text(localizedLearningTrack(track)) }
                            )
                        }
                    }
                }

                when (val state = programsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.AutoStories,
                            title = tr("Could not load programs", "Impossible de charger les cours", "تعذر تحميل البرامج"),
                            message = state.message
                        )
                    }
                    is UiState.Success -> {
                        val archivedPrograms = state.data.count { it.status == "ARCHIVED" }
                        val visiblePrograms = state.data.filter {
                            it.status != "ARCHIVED" || (canManageEducation && showArchivedPrograms)
                        }
                        val filtered = if (selectedTrack == null) {
                            visiblePrograms
                        } else {
                            visiblePrograms.filter { it.track == selectedTrack?.name }
                        }
                        if (canManageEducation && archivedPrograms > 0) {
                            item {
                                FilterChip(
                                    selected = showArchivedPrograms,
                                    onClick = { showArchivedPrograms = !showArchivedPrograms },
                                    label = {
                                        Text(
                                            if (showArchivedPrograms) tr("Hide archived ($archivedPrograms)", "Masquer archivés ($archivedPrograms)", "إخفاء المؤرشف ($archivedPrograms)")
                                            else tr("Show archived ($archivedPrograms)", "Afficher archivés ($archivedPrograms)", "عرض المؤرشف ($archivedPrograms)")
                                        )
                                    },
                                    modifier = Modifier.testTag("toggle_archived_programs_chip")
                                )
                            }
                        }
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.AutoStories,
                                    title = tr("No live classes posted yet", "Aucun cours publié", "لا توجد حلقات منشورة بعد"),
                                    message = tr(
                                        "Educators and Admins publish Madarassatu L-Ummah cohorts, Tajweed tracks, and circle schedules here.",
                                        "Les enseignants et admins publient ici les sessions, parcours de Tajwid et horaires des cercles.",
                                        "ينشر المعلمون والمشرفون هنا مجموعات المدرسة ومسارات التجويد وجداول الحلقات."
                                    ),
                                    action = if (canManageEducation) {
                                        {
                                            FilledTonalButton(
                                                onClick = { showCreateProgramDialog = true },
                                                modifier = Modifier.testTag("empty_add_program_button")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(tr("Add Class", "Ajouter un cours", "إضافة حلقة"))
                                            }
                                        }
                                    } else null
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { program ->
                                LearningProgramCard(
                                    program = program,
                                    enrolled = enrolledIds.contains(program.id),
                                    isAdmin = canManageEducation,
                                    canDelete = viewModel.adminAccess,
                                    onEnroll = { viewModel.enrollInProgram(program) },
                                    onEdit = { editingProgram = program },
                                    onToggleClose = {
                                        val next = if (program.status == "CLOSED") "ACTIVE" else "CLOSED"
                                        viewModel.setProgramStatus(program.id, next)
                                    },
                                    onToggleArchive = {
                                        val next = if (program.status == "ARCHIVED") "ACTIVE" else "ARCHIVED"
                                        viewModel.setProgramStatus(program.id, next)
                                    },
                                    onDelete = { deletingProgram = program }
                                )
                            }
                        }
                    }
                }

                // Collapsible Handbooks & Guides (keeps Programs tab clean & uncluttered)
                item {
                    SectionHeader(
                        title = tr("Handbooks & Guides", "Guides & Manuels", "الأدلة والكتيبات"),
                        subtitle = tr("Reference packs for families and students", "Ressources de référence pour familles et étudiants", "مراجع تعليمية للأسر والطلاب"),
                        actionLabel = if (showHandbooks) tr("Hide", "Masquer", "إخفاء") else tr("Show (${MosqueInfoData.studyMaterials.size})", "Afficher (${MosqueInfoData.studyMaterials.size})", "عرض (${MosqueInfoData.studyMaterials.size})"),
                        onActionClick = { showHandbooks = !showHandbooks }
                    )
                }

                if (showHandbooks) {
                    items(MosqueInfoData.studyMaterials) { material ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        InfoBadge(
                                            label = material.category,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = material.formatLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(material.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(material.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // Ceremonies & Community Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                            .clip(MaterialTheme.shapes.large)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_community_hall_1797620510409),
                            contentDescription = tr("Masjidul Umar community courtyard", "Cour communautaire de Masjidul Umar", "فناء مجتمع مسجد عمر"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x44071E17), Color(0xE00B3B2E))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(18.dp)
                        ) {
                            InfoBadge(
                                label = tr("Worship & Life Milestones", "Culte & Étapes de vie", "العبادة ومحطات الحياة"),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tr("Nikah, Aqiqah & Care", "Nikah, Aqiqa & Soutien", "النكاح والعقيقة والرعاية"),
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = tr(
                                    "Eid gatherings, marriages, naming ceremonies & confidential Baitul Mal aid",
                                    "Célébrations de l'Aïd, mariages, baptêmes et aide confidentielle du Baitul Mal",
                                    "لقاءات العيد والزواج والعقيقة ومساعدات بيت المال السرية"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Ceremonies & Pastoral Services
                item {
                    SectionHeader(
                        title = tr("Ceremonies & Support Desk", "Cérémonies & Bureau d'aide", "المناسبات ومكتب الدعم"),
                        subtitle = tr("Submit confidential requests directly to leadership", "Envoyez des demandes confidentielles à la direction", "أرسل طلبات سرية مباشرة إلى الإدارة")
                    )
                }

                items(MosqueInfoData.ceremonyServices) { service ->
                    CeremonyServiceCard(
                        service = service,
                        onRequestClick = {
                            requestInitialCategory = service.category
                            showRequestDialog = true
                        }
                    )
                }

                // Active Community Initiatives
                item {
                    SectionHeader(
                        title = tr("Community Initiatives", "Initiatives communautaires", "المبادرات المجتمعية"),
                        subtitle = tr("An-Nur outreach, youth mentorship & volunteer drives", "Action An-Nur, mentorat jeunesse et bénévolat", "أنشطة النور وإرشاد الشباب وحملات التطوع"),
                        actionLabel = if (viewModel.adminAccess) tr("New", "Nouveau", "جديد") else null,
                        onActionClick = if (viewModel.adminAccess) {
                            { showCreateInitiativeDialog = true }
                        } else null
                    )
                }

                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedInitiativeCategory == null,
                            onClick = { selectedInitiativeCategory = null },
                            label = { Text(tr("All", "Tout", "الكل")) }
                        )
                        InitiativeCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedInitiativeCategory == cat,
                                onClick = { selectedInitiativeCategory = cat },
                                label = { Text(localizedInitiativeCategory(cat)) }
                            )
                        }
                    }
                }

                when (val state = initiativesState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Groups,
                            title = tr("Unable to load initiatives", "Impossible de charger les initiatives", "تعذر تحميل المبادرات"),
                            message = state.message
                        )
                    }
                    is UiState.Success -> {
                        val filtered = if (selectedInitiativeCategory == null) {
                            state.data
                        } else {
                            state.data.filter { it.category == selectedInitiativeCategory?.name }
                        }
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.Handshake,
                                    title = tr("No initiatives posted yet", "Aucune initiative publiée", "لا توجد مبادرات منشورة بعد"),
                                    message = tr("Volunteer drives, Eid preparations, and An-Nur community projects appear here.", "Les actions bénévoles, préparatifs de l'Aïd et projets An-Nur apparaissent ici.", "تظهر هنا حملات التطوع وتحضيرات العيد ومشاريع مجموعة النور."),
                                    action = if (viewModel.adminAccess) {
                                        {
                                            FilledTonalButton(
                                                onClick = { showCreateInitiativeDialog = true },
                                                modifier = Modifier.testTag("empty_add_initiative_button")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(tr("Add Initiative", "Ajouter une initiative", "إضافة مبادرة"))
                                            }
                                        }
                                    } else null
                                )
                            }
                        } else {
                            items(filtered, key = { it.id }) { initiative ->
                                InitiativeCard(
                                    initiative = initiative,
                                    joined = joinedIds.contains(initiative.id),
                                    onToggleJoin = {
                                        viewModel.toggleRsvp(
                                            targetId = initiative.id,
                                            targetTitle = initiative.title,
                                            kind = "INITIATIVE",
                                            currentlyJoined = joinedIds.contains(initiative.id)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // My Confidential Requests
                val myRequests = (requestsState as? UiState.Success)?.data ?: emptyList()
                if (myRequests.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = tr("My Ceremony & Aid Requests", "Mes demandes de cérémonie & aide", "طلباتي للمناسبات والمساعدة"),
                            subtitle = tr("Private to you and mosque administrators", "Confidentiel : visible par vous et les admins", "خاص بك وبإدارة المسجد")
                        )
                    }
                    items(myRequests, key = { it.id }) { request ->
                        ServiceRequestCard(
                            request = request,
                            onDelete = { deletingServiceRequest = request }
                        )
                    }
                }
            }
        }

        if (selectedSection == 0) {
            QuranMiniPlayerBar(
                controller = audioController,
                onOpenCurrentSurah = {
                    val surahNum = audioController.uiState.currentSurahNumber
                    val ayahNum = audioController.uiState.currentAyah?.numberInSurah
                    if (surahNum != null && ayahNum != null) {
                        viewModel.openSurahAtAyah(surahNum, ayahNum)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
            )
        } else if (selectedSection == 3 && khutbahPlayerState.recordingId.isNotBlank()) {
            KhutbahPersistentPlayerBar(
                state = khutbahPlayerState,
                onTogglePause = { KhutbahPlaybackService.togglePause(context) },
                onSeek = { KhutbahPlaybackService.seekTo(context, it) },
                onSkipBack = { KhutbahPlaybackService.skipBy(context, -15_000L) },
                onSkipForward = { KhutbahPlaybackService.skipBy(context, 15_000L) },
                onCycleSpeed = {
                    val next = when (khutbahPlayerState.playbackSpeed) {
                        1.0f -> 1.25f
                        1.25f -> 1.5f
                        else -> 1.0f
                    }
                    KhutbahPlaybackService.setSpeed(context, next)
                },
                onStop = { KhutbahPlaybackService.stop(context) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 84.dp)
            )
        }
    }

    if (showFullKhutbahSheet) {
        KhutbahArchiveSheet(
            viewModel = viewModel,
            canManage = canManageEducation,
            isAdmin = viewModel.adminAccess,
            onDismiss = { showFullKhutbahSheet = false }
        )
    }

    bookmarkDialogTarget?.let { (surahNumber, surahName, ayah) ->
        val existing = savedAyahBookmarks.firstOrNull {
            it.surahNumber == surahNumber.toLong() && it.ayahNumber == ayah.numberInSurah.toLong()
        }
        BookmarkAyahDialog(
            surahNumber = surahNumber,
            surahName = surahName,
            ayah = ayah,
            existingBookmark = existing,
            onDismiss = { bookmarkDialogTarget = null },
            onSave = { note ->
                viewModel.saveAyahBookmark(
                    surahNumber = surahNumber,
                    surahName = surahName,
                    ayahNumber = ayah.numberInSurah,
                    note = note,
                    excerpt = ayah.englishText.take(220)
                )
                bookmarkDialogTarget = null
            },
            onRemove = {
                val id = existing?.id ?: "s${surahNumber}_a${ayah.numberInSurah}"
                viewModel.removeQuranBookmark(id, "$surahName · Ayah ${ayah.numberInSurah}")
                bookmarkDialogTarget = null
            }
        )
    }

    tafsirDialogTarget?.let { (surahNumber, surahName, ayah) ->
        val isSaved = savedAyahBookmarks.any {
            it.surahNumber == surahNumber.toLong() && it.ayahNumber == ayah.numberInSurah.toLong()
        }
        val currentAyahs = (currentSurahState as? UiState.Success)?.data?.ayahs ?: listOf(ayah)
        QuranTafsirSheet(
            surahNumber = surahNumber,
            surahName = surahName,
            ayah = ayah,
            allAyahs = currentAyahs,
            isBookmarked = isSaved,
            quranApiService = quranApiService,
            onSelectAyah = { nextAyah ->
                tafsirDialogTarget = Triple(surahNumber, surahName, nextAyah)
            },
            onPlayAyah = { target ->
                audioController.toggleAyah(target, surahNumber, surahName, currentAyahs)
            },
            onBookmarkClick = { target ->
                tafsirDialogTarget = null
                bookmarkDialogTarget = Triple(surahNumber, surahName, target)
            },
            onDismiss = { tafsirDialogTarget = null }
        )
    }

    if (showCreateProgramDialog || editingProgram != null) {
        val editing = editingProgram
        CreateProgramDialog(
            initial = editing,
            onDismiss = {
                showCreateProgramDialog = false
                editingProgram = null
            },
            onSubmit = { title, instructor, summary, schedule, track, level, lessons ->
                if (editing != null) {
                    viewModel.updateProgram(editing.id, title, instructor, summary, schedule, track, level, lessons)
                } else {
                    viewModel.createProgram(title, instructor, summary, schedule, track, level, lessons)
                }
                showCreateProgramDialog = false
                editingProgram = null
            }
        )
    }

    deletingProgram?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Program", "Supprimer le programme", "حذف البرنامج"),
            message = tr(
                "Permanently remove \"${target.title}\"? Member enrollment logs remain intact.",
                "Supprimer définitivement « ${target.title} » ? Les inscriptions restent conservées.",
                "هل تريد حذف \"${target.title}\" نهائيًا؟ ستبقى سجلات التسجيل محفوظة."
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingProgram = null },
            onConfirm = {
                viewModel.deleteProgram(target.id)
                deletingProgram = null
            }
        )
    }

    if (showRequestDialog) {
        SubmitServiceRequestDialog(
            initialCategory = requestInitialCategory,
            onDismiss = { showRequestDialog = false },
            onSubmit = { category, subject, details ->
                viewModel.submitServiceRequest(category, subject, details)
                showRequestDialog = false
            }
        )
    }

    if (showCreateInitiativeDialog) {
        CreateInitiativeDialog(
            onDismiss = { showCreateInitiativeDialog = false },
            onSubmit = { title, summary, cat, schedule, coordinator, spots ->
                viewModel.createInitiative(title, summary, cat, schedule, coordinator, spots)
                showCreateInitiativeDialog = false
            }
        )
    }

    if (showCreateQuestionDialog || editingQuestion != null) {
        val editing = editingQuestion
        CreateAcademyQuestionDialog(
            initial = editing,
            onDismiss = {
                showCreateQuestionDialog = false
                editingQuestion = null
            },
            onSubmit = { topic, qType, prompt, options, correctIdx, explanation, reference ->
                if (editing != null) {
                    viewModel.updateAcademyQuestion(
                        questionId = editing.id,
                        topic = topic,
                        questionType = qType,
                        prompt = prompt,
                        options = options,
                        correctIndex = correctIdx,
                        explanation = explanation,
                        reference = reference
                    )
                } else {
                    viewModel.createAcademyQuestion(
                        topic = topic,
                        questionType = qType,
                        prompt = prompt,
                        options = options,
                        correctIndex = correctIdx,
                        explanation = explanation,
                        reference = reference
                    )
                }
                showCreateQuestionDialog = false
                editingQuestion = null
            }
        )
    }

    deletingQuestion?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Academy Question", "Supprimer la question", "حذف سؤال الأكاديمية"),
            message = tr(
                "Permanently remove this question from the live Islamic Academy?",
                "Supprimer définitivement cette question de l'Académie ?",
                "هل تريد حذف هذا السؤال نهائيًا من الأكاديمية؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingQuestion = null },
            onConfirm = {
                viewModel.deleteAcademyQuestion(target.id)
                deletingQuestion = null
                currentQuestionIndex = 0
                selectedOptionIndex = null
            }
        )
    }

    deletingServiceRequest?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Service Request?", "Supprimer la demande ?", "حذف الطلب؟"),
            message = tr(
                "Permanently remove \"${target.subject}\" from your confidential requests?",
                "Supprimer définitivement « ${target.subject} » de vos demandes confidentielles ?",
                "هل تريد حذف \"${target.subject}\" نهائيًا من طلباتك السرية؟"
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingServiceRequest = null },
            onConfirm = {
                viewModel.deleteServiceRequest(target.userId.ifBlank { viewModel.currentUserId }, target.id)
                deletingServiceRequest = null
            }
        )
    }
}

@Composable
private fun EducationCircleCard(circle: EducationCircleInfo) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(
                    label = circle.audience,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = circle.schedule,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = circle.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = circle.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CeremonyServiceCard(
    service: CeremonyServiceInfo,
    onRequestClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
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
                    .background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SupportAgent,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = service.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onRequestClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.testTag("request_service_${service.category.name.lowercase()}")
            ) {
                Text(tr("Request", "Demander", "طلب"))
            }
        }
    }
}

@Composable
private fun EnrollmentProgressCard(
    enrollment: Enrollment,
    onMarkLesson: () -> Unit
) {
    val total = enrollment.totalLessons.coerceAtLeast(1L)
    val progress = (enrollment.completedLessons.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val completed = enrollment.completedLessons >= total

    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = enrollment.programTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                InfoBadge(
                    label = if (completed) tr("Completed", "Terminé", "مكتمل") else "${enrollment.completedLessons}/$total",
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(MaterialTheme.shapes.extraSmall),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FilledTonalButton(
                    onClick = onMarkLesson,
                    enabled = !completed,
                    modifier = Modifier.testTag("advance_lesson_button_${enrollment.id}")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (completed) tr("Finished", "Terminé", "انتهى") else tr("Log Next Lesson", "Valider la leçon", "تسجيل الدرس التالي"))
                }
            }
        }
    }
}

@Composable
private fun LearningProgramCard(
    program: LearningProgram,
    enrolled: Boolean,
    isAdmin: Boolean,
    canDelete: Boolean = isAdmin,
    onEnroll: () -> Unit,
    onEdit: () -> Unit,
    onToggleClose: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val isArchived = program.status == "ARCHIVED"
    val isClosed = program.status == "CLOSED"
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    InfoBadge(label = localizedLearningTrack(LearningTrack.safeValueOf(program.track)))
                    InfoBadge(
                        label = localizedLearningLevel(LearningLevel.safeValueOf(program.level)),
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = tr("${program.totalLessons} lessons", "${program.totalLessons} leçons", "${program.totalLessons} درس"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isAdmin) {
                        AdminLifecycleMenu(
                            tagPrefix = "program_${program.id}",
                            status = program.status,
                            supportsCloseToggle = true,
                            canDelete = canDelete,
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
                Text(program.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text(program.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(program.instructor, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(program.schedule, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    when {
                        isArchived -> FilledTonalButton(onClick = {}, enabled = false) { Text(tr("Archived", "Archivé", "مؤرشف")) }
                        isClosed -> FilledTonalButton(onClick = {}, enabled = false) { Text(tr("Closed", "Fermé", "مغلق")) }
                        enrolled -> FilledTonalButton(onClick = {}, enabled = false) { Text(tr("Enrolled", "Inscrit", "مسجل")) }
                        else -> {
                            Button(
                                onClick = onEnroll,
                                modifier = Modifier.testTag("enroll_program_button_${program.id}")
                            ) { Text(tr("Enroll", "S'inscrire", "تسجيل")) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InitiativeCard(
    initiative: CommunityInitiative,
    joined: Boolean,
    onToggleJoin: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(label = localizedInitiativeCategory(InitiativeCategory.safeValueOf(initiative.category)))
                Text(
                    text = tr("${initiative.spotsAvailable} spots", "${initiative.spotsAvailable} places", "${initiative.spotsAvailable} مقعد"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(initiative.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(4.dp))
            Text(initiative.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                        Text(initiative.coordinator, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(initiative.schedule, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (joined) {
                    FilledTonalButton(
                        onClick = onToggleJoin,
                        modifier = Modifier.testTag("join_initiative_button_${initiative.id}")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Joined", "Inscrit", "منضم"))
                    }
                } else {
                    Button(
                        onClick = onToggleJoin,
                        modifier = Modifier.testTag("join_initiative_button_${initiative.id}")
                    ) { Text(tr("Volunteer", "Bénévole", "تطوع")) }
                }
            }
        }
    }
}

@Composable
private fun ServiceRequestCard(
    request: ServiceRequest,
    onDelete: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    InfoBadge(label = localizedServiceRequestCategory(ServiceRequestCategory.safeValueOf(request.category)))
                    InfoBadge(
                        label = localizedRequestStatus(request.status),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_my_service_request_${request.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = tr("Delete request ${request.subject}", "Supprimer la demande ${request.subject}", "حذف الطلب ${request.subject}"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(request.subject, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(request.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SubmitServiceRequestDialog(
    initialCategory: ServiceRequestCategory,
    onDismiss: () -> Unit,
    onSubmit: (ServiceRequestCategory, String, String) -> Unit
) {
    var category by remember(initialCategory) { mutableStateOf(initialCategory) }
    var subject by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Confidential Request", "Demande confidentielle", "طلب سري"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ServiceRequestCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(localizedServiceRequestCategory(cat)) })
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(tr("Subject", "Objet", "الموضوع")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text(tr("Details (preferred date, family notes, etc.)", "Détails (date souhaitée, notes, etc.)", "التفاصيل (التاريخ المفضل، ملاحظات...)")) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("support_details_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(category, subject, details) },
                enabled = subject.trim().length >= 3 && details.trim().length >= 10,
                modifier = Modifier.testTag("submit_support_request_button")
            ) { Text(tr("Submit", "Envoyer", "إرسال")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}

@Composable
private fun CreateProgramDialog(
    initial: LearningProgram? = null,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, LearningTrack, LearningLevel, Long) -> Unit
) {
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var instructor by remember(initial?.id) { mutableStateOf(initial?.instructor ?: "Madarassatu L-Ummah Faculty") }
    var summary by remember(initial?.id) { mutableStateOf(initial?.summary ?: "") }
    var schedule by remember(initial?.id) { mutableStateOf(initial?.schedule ?: "Saturdays · 10:00 AM") }
    var lessonsText by remember(initial?.id) { mutableStateOf((initial?.totalLessons ?: 12L).toString()) }
    var track by remember(initial?.id) { mutableStateOf(LearningTrack.safeValueOf(initial?.track)) }
    var level by remember(initial?.id) { mutableStateOf(LearningLevel.safeValueOf(initial?.level)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial != null) tr("Edit Learning Program", "Modifier le programme", "تعديل البرنامج التعليمي")
                else tr("Add Learning Program", "Ajouter un programme", "إضافة برنامج تعليمي"),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Title", "Titre", "العنوان")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = instructor, onValueChange = { instructor = it }, label = { Text(tr("Instructor", "Enseignant", "المعلم")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text(tr("Summary", "Résumé", "الملخص")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text(tr("Schedule", "Horaire", "الجدول")) }, singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = lessonsText, onValueChange = { lessonsText = it.filter(Char::isDigit) }, label = { Text(tr("Lessons", "Leçons", "الدروس")) }, singleLine = true, modifier = Modifier.weight(0.6f))
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LearningTrack.entries.forEach { t ->
                        FilterChip(selected = track == t, onClick = { track = t }, label = { Text(localizedLearningTrack(t)) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LearningLevel.entries.forEach { l ->
                        FilterChip(selected = level == l, onClick = { level = l }, label = { Text(localizedLearningLevel(l)) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lessons = lessonsText.toLongOrNull()?.coerceIn(1L, 200L) ?: 12L
                    onSubmit(title, instructor, summary, schedule, track, level, lessons)
                },
                enabled = title.trim().length >= 3 && instructor.trim().length >= 2 && summary.trim().length >= 5,
                modifier = Modifier.testTag("submit_program_button")
            ) { Text(if (initial != null) tr("Save", "Enregistrer", "حفظ") else tr("Add", "Ajouter", "إضافة")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}

@Composable
private fun CreateInitiativeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, InitiativeCategory, String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(InitiativeCategory.SUPPORT) }
    var schedule by remember { mutableStateOf("Sundays · 1:30 PM") }
    var coordinator by remember { mutableStateOf("An-Nur Women's Group") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("New Community Initiative", "Nouvelle initiative", "مبادرة مجتمعية جديدة"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(tr("Title", "Titre", "العنوان")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text(tr("Summary", "Résumé", "الملخص")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text(tr("Schedule", "Horaire", "الجدول")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coordinator, onValueChange = { coordinator = it }, label = { Text(tr("Coordinator", "Coordinateur", "المنسق")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InitiativeCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(localizedInitiativeCategory(cat)) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, summary, category, schedule, coordinator, 30L) },
                enabled = title.trim().length >= 3 && summary.trim().length >= 5,
                modifier = Modifier.testTag("submit_initiative_button")
            ) { Text(tr("Publish", "Publier", "نشر")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}

@Composable
private fun localizedLearningTrack(track: LearningTrack): String = when (track) {
    LearningTrack.QURAN -> tr(track.label, "Coran", "القرآن")
    LearningTrack.TAJWEED -> tr(track.label, "Tajwid", "التجويد")
    LearningTrack.ARABIC -> tr(track.label, "Arabe", "اللغة العربية")
    LearningTrack.FIQH -> tr(track.label, "Fiqh", "الفقه")
    LearningTrack.SEERAH -> tr(track.label, "Sîrah", "السيرة")
    LearningTrack.YOUTH -> tr(track.label, "An-Nur / Jeunesse", "النور / الشباب")
}

@Composable
private fun localizedLearningLevel(level: LearningLevel): String = when (level) {
    LearningLevel.BEGINNER -> tr(level.label, "Débutant", "مبتدئ")
    LearningLevel.INTERMEDIATE -> tr(level.label, "Intermédiaire", "متوسط")
    LearningLevel.ADVANCED -> tr(level.label, "Avancé", "متقدم")
    LearningLevel.ALL_LEVELS -> tr(level.label, "Tous âges", "جميع الأعمار")
}

@Composable
private fun localizedInitiativeCategory(cat: InitiativeCategory): String = when (cat) {
    InitiativeCategory.SUPPORT -> tr(cat.label, "Baitul Mal", "بيت المال")
    InitiativeCategory.YOUTH -> tr(cat.label, "Jeunesse", "الشباب")
    InitiativeCategory.SOCIAL -> tr(cat.label, "An-Nur & Social", "النور والاجتماعي")
    InitiativeCategory.VOLUNTEER -> tr(cat.label, "Bénévolat", "التطوع")
}

@Composable
internal fun localizedServiceRequestCategory(cat: ServiceRequestCategory): String = when (cat) {
    ServiceRequestCategory.NIKAH -> tr(cat.label, "Mariage (Nikah)", "الزواج (النكاح)")
    ServiceRequestCategory.AQIQAH -> tr(cat.label, "Baptême (Aqiqa)", "العقيقة")
    ServiceRequestCategory.ZAKAT_AID -> tr(cat.label, "Aide Baitul Mal", "مساعدة بيت المال")
    ServiceRequestCategory.FAMILY -> tr(cat.label, "Soutien familial", "دعم الأسرة")
    ServiceRequestCategory.COUNSELING -> tr(cat.label, "Conseil", "استشارة")
    ServiceRequestCategory.NEW_MUSLIM -> tr(cat.label, "Nouveaux musulmans", "رعاية المسلمين الجدد")
    ServiceRequestCategory.OTHER -> tr(cat.label, "Autre", "أخرى")
}

@Composable
internal fun localizedRequestStatus(status: String): String = when (status) {
    "SUBMITTED" -> tr("SUBMITTED", "ENVOYÉ", "تم الإرسال")
    "IN_REVIEW" -> tr("IN REVIEW", "EN REVUE", "قيد المراجعة")
    "RESOLVED" -> tr("RESOLVED", "RÉSOLU", "تم الحل")
    "PENDING" -> tr("PENDING", "EN ATTENTE", "قيد الانتظار")
    "APPROVED" -> tr("APPROVED", "APPROUVÉ", "معتمد")
    "REJECTED" -> tr("REJECTED", "REFUSÉ", "مرفوض")
    "OPEN" -> tr("OPEN", "OUVERT", "مفتوح")
    "DISMISSED" -> tr("DISMISSED", "REJETÉ", "مرفوض")
    else -> status.replace('_', ' ')
}
