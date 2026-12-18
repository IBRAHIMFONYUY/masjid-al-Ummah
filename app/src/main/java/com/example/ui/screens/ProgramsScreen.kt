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
import com.example.data.LearningLevel
import com.example.data.LearningProgram
import com.example.data.LearningTrack
import com.example.data.MosqueInfoData
import com.example.data.QuranAyah
import com.example.data.ServiceRequest
import com.example.data.ServiceRequestCategory
import com.example.data.UiState
import com.example.ui.MasjidViewModel
import com.example.ui.components.AdminLifecycleMenu
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader
import kotlinx.coroutines.launch

@Composable
fun ProgramsScreen(viewModel: MasjidViewModel) {
    // 0 = Qur'an Reader, 1 = Interactive Academy, 2 = Programs & Care
    var selectedSection by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val canManageEducation = currentRole.canManagePrograms || viewModel.adminAccess

    val programsState by viewModel.programsState.collectAsStateWithLifecycle()
    val enrollmentsState by viewModel.enrollmentsState.collectAsStateWithLifecycle()
    val initiativesState by viewModel.initiativesState.collectAsStateWithLifecycle()
    val rsvpsState by viewModel.rsvpsState.collectAsStateWithLifecycle()
    val requestsState by viewModel.serviceRequestsState.collectAsStateWithLifecycle()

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
    var bookmarkDialogTarget by remember { mutableStateOf<Triple<Int, String, QuranAyah>?>(null) }
    val listState = rememberLazyListState()

    val audioController = rememberQuranAudioController(
        reciter = selectedReciter,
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

    val bottomPadding = if (selectedSection == 0 && audioController.uiState.isActive) 232.dp else 104.dp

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
                            0 -> "Noble Qur'an"
                            1 -> "Islamic Academy"
                            else -> "Programs & Care"
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when (selectedSection) {
                            0 -> "114 Surahs · Multi-reciter audio & synced ayah bookmarks"
                            1 -> "MCQs, real-life scenarios & AI quizzes · Live XP sync"
                            else -> "Madarassatu L-Ummah, An-Nur Group, Nikah & Aqiqah"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Segmented Switcher (3 tabs)
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedSection == 0,
                        onClick = { selectedSection = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                        icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("programs_quran_tab")
                    ) {
                        Text("Qur'an", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = selectedSection == 1,
                        onClick = { selectedSection = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                        icon = { Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("programs_academy_tab")
                    ) {
                        Text("Academy", maxLines = 1)
                    }
                    SegmentedButton(
                        selected = selectedSection == 2,
                        onClick = { selectedSection = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                        icon = { Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("programs_care_tab")
                    ) {
                        Text("Programs", maxLines = 1)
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
                                "Long-press your home screen and open Widgets -> Masjid Umar to pin Qur'an verses.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )
            } else if (selectedSection == 1) {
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
                                    if (showArchivedQuestions) "Hide archived ($archivedQuestionCount)"
                                    else "Show archived ($archivedQuestionCount)"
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
                                        aiQuestionError = err.localizedMessage ?: "Could not generate question right now."
                                    }
                                isGeneratingAiQuestion = false
                            }
                        }
                    },
                    onOpenAddQuestion = { showCreateQuestionDialog = true }
                )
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
                            contentDescription = "Madarassatu L-Ummah learning hall",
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
                                label = "Islamic Education",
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
                                text = "Qur'an classes for all ages, Men's Study Circles & An-Nur Women's Group",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Core Mosque Circles
                item {
                    SectionHeader(
                        title = "Core Study Circles",
                        subtitle = "Dedicated learning spaces for every generation"
                    )
                }

                items(MosqueInfoData.educationCircles) { circle ->
                    EducationCircleCard(circle)
                }

                // Active Enrollments Progress
                if (enrollments.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = "My Learning Progress",
                            subtitle = "${enrollments.size} active enrollment${if (enrollments.size == 1) "" else "s"}"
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
                        title = "Enrolled Class Catalog",
                        subtitle = if (canManageEducation) "Managed live by Educators & Admins" else "Live classes managed by Madarassatu faculty",
                        actionLabel = if (canManageEducation) "Add Class" else null,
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
                            label = { Text("All Tracks") }
                        )
                        LearningTrack.entries.forEach { track ->
                            FilterChip(
                                selected = selectedTrack == track,
                                onClick = { selectedTrack = track },
                                label = { Text(track.label) }
                            )
                        }
                    }
                }

                when (val state = programsState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.AutoStories,
                            title = "Could not load programs",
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
                                            if (showArchivedPrograms) "Hide archived ($archivedPrograms)"
                                            else "Show archived ($archivedPrograms)"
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
                                    title = "No live classes posted yet",
                                    message = "Educators and Admins publish Madarassatu L-Ummah cohorts, Tajweed tracks, and circle schedules here.",
                                    action = if (canManageEducation) {
                                        {
                                            FilledTonalButton(
                                                onClick = { showCreateProgramDialog = true },
                                                modifier = Modifier.testTag("empty_add_program_button")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Add Class")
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
                        title = "Handbooks & Guides",
                        subtitle = "Reference packs for families and students",
                        actionLabel = if (showHandbooks) "Hide" else "Show (${MosqueInfoData.studyMaterials.size})",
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
                            contentDescription = "Masjidul Umar community courtyard",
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
                                label = "Worship & Life Milestones",
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Nikah, Aqiqah & Care",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Eid gatherings, marriages, naming ceremonies & confidential Baitul Mal aid",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }

                // Ceremonies & Pastoral Services
                item {
                    SectionHeader(
                        title = "Ceremonies & Support Desk",
                        subtitle = "Submit confidential requests directly to leadership"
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
                        title = "Community Initiatives",
                        subtitle = "An-Nur outreach, youth mentorship & volunteer drives",
                        actionLabel = if (viewModel.adminAccess) "New" else null,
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
                            label = { Text("All") }
                        )
                        InitiativeCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedInitiativeCategory == cat,
                                onClick = { selectedInitiativeCategory = cat },
                                label = { Text(cat.label) }
                            )
                        }
                    }
                }

                when (val state = initiativesState) {
                    is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                    is UiState.Error -> item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Groups,
                            title = "Unable to load initiatives",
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
                                    title = "No initiatives posted yet",
                                    message = "Volunteer drives, Eid preparations, and An-Nur community projects appear here.",
                                    action = if (viewModel.adminAccess) {
                                        {
                                            FilledTonalButton(
                                                onClick = { showCreateInitiativeDialog = true },
                                                modifier = Modifier.testTag("empty_add_initiative_button")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Add Initiative")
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
                            title = "My Ceremony & Aid Requests",
                            subtitle = "Private to you and mosque administrators"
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
        }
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
            title = "Delete Program",
            message = "Permanently remove \"${target.title}\"? Member enrollment logs remain intact.",
            confirmLabel = "Delete",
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
            title = "Delete Academy Question",
            message = "Permanently remove this question from the live Islamic Academy?",
            confirmLabel = "Delete",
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
            title = "Delete Service Request?",
            message = "Permanently remove \"${target.subject}\" from your confidential requests?",
            confirmLabel = "Delete",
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
                Text("Request")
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
                    label = if (completed) "Completed" else "${enrollment.completedLessons}/$total",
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
                    Text(if (completed) "Finished" else "Log Next Lesson")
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
                    InfoBadge(label = LearningTrack.safeValueOf(program.track).label)
                    InfoBadge(
                        label = LearningLevel.safeValueOf(program.level).label,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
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
                        text = "${program.totalLessons} lessons",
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
                        isArchived -> FilledTonalButton(onClick = {}, enabled = false) { Text("Archived") }
                        isClosed -> FilledTonalButton(onClick = {}, enabled = false) { Text("Closed") }
                        enrolled -> FilledTonalButton(onClick = {}, enabled = false) { Text("Enrolled") }
                        else -> {
                            Button(
                                onClick = onEnroll,
                                modifier = Modifier.testTag("enroll_program_button_${program.id}")
                            ) { Text("Enroll") }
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
                InfoBadge(label = InitiativeCategory.safeValueOf(initiative.category).label)
                Text(
                    text = "${initiative.spotsAvailable} spots",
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
                        Text("Joined")
                    }
                } else {
                    Button(
                        onClick = onToggleJoin,
                        modifier = Modifier.testTag("join_initiative_button_${initiative.id}")
                    ) { Text("Volunteer") }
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
                    InfoBadge(label = ServiceRequestCategory.safeValueOf(request.category).label)
                    InfoBadge(
                        label = request.status.replace('_', ' '),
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
                        contentDescription = "Delete request ${request.subject}",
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
        title = { Text("Confidential Request", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ServiceRequestCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Details (preferred date, family notes, etc.)") },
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
            ) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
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
                if (initial != null) "Edit Learning Program" else "Add Learning Program",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = instructor, onValueChange = { instructor = it }, label = { Text("Instructor") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = lessonsText, onValueChange = { lessonsText = it.filter(Char::isDigit) }, label = { Text("Lessons") }, singleLine = true, modifier = Modifier.weight(0.6f))
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LearningTrack.entries.forEach { t ->
                        FilterChip(selected = track == t, onClick = { track = t }, label = { Text(t.label) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LearningLevel.entries.forEach { l ->
                        FilterChip(selected = level == l, onClick = { level = l }, label = { Text(l.label) })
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
            ) { Text(if (initial != null) "Save" else "Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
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
        title = { Text("New Community Initiative", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coordinator, onValueChange = { coordinator = it }, label = { Text("Coordinator") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InitiativeCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.label) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, summary, category, schedule, coordinator, 30L) },
                enabled = title.trim().length >= 3 && summary.trim().length >= 5,
                modifier = Modifier.testTag("submit_initiative_button")
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
