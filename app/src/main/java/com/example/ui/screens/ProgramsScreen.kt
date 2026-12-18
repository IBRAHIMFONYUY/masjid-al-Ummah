package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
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
import com.example.data.ServiceRequest
import com.example.data.ServiceRequestCategory
import com.example.data.UiState
import com.example.ui.MasjidViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader
import kotlinx.coroutines.launch

@Composable
fun ProgramsScreen(viewModel: MasjidViewModel) {
    // 0 = Qur'an Reader, 1 = Interactive Academy, 2 = Programs & Care
    var selectedSection by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val programsState by viewModel.programsState.collectAsStateWithLifecycle()
    val enrollmentsState by viewModel.enrollmentsState.collectAsStateWithLifecycle()
    val initiativesState by viewModel.initiativesState.collectAsStateWithLifecycle()
    val rsvpsState by viewModel.rsvpsState.collectAsStateWithLifecycle()
    val requestsState by viewModel.serviceRequestsState.collectAsStateWithLifecycle()

    // Qur'an state
    val surahListState by viewModel.surahListState.collectAsStateWithLifecycle()
    val currentSurahState by viewModel.currentSurahState.collectAsStateWithLifecycle()
    val quranBookmarkState by viewModel.quranBookmarkState.collectAsStateWithLifecycle()
    val quranBookmark = (quranBookmarkState as? UiState.Success)?.data
    var quranSearchQuery by remember { mutableStateOf("") }
    val (playingAyahGlobal, toggleQuranAudio, stopQuranAudio) = rememberQuranAudioPlayer()

    // Academy state
    val academyQuestionsState by viewModel.academyQuestionsState.collectAsStateWithLifecycle()
    val academyProgressState by viewModel.academyProgressState.collectAsStateWithLifecycle()
    val liveAcademyQuestions = (academyQuestionsState as? UiState.Success)?.data ?: emptyList()
    val academyProgressList = (academyProgressState as? UiState.Success)?.data ?: emptyList()
    val generatedAiQuestions = remember { mutableStateListOf<AcademyQuestion>() }
    var selectedAcademyTopic by remember { mutableStateOf<AcademyTopic?>(null) }
    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isGeneratingAiQuestion by remember { mutableStateOf(false) }
    var aiQuestionError by remember { mutableStateOf<String?>(null) }
    var showCreateQuestionDialog by remember { mutableStateOf(false) }

    val mergedAcademyQuestions = remember(liveAcademyQuestions, generatedAiQuestions.size, selectedAcademyTopic) {
        val all = generatedAiQuestions + liveAcademyQuestions + AcademySeedData.starterQuestions
        if (selectedAcademyTopic == null) all else all.filter { it.topic == selectedAcademyTopic?.name }
    }

    var selectedTrack by remember { mutableStateOf<LearningTrack?>(null) }
    var selectedInitiativeCategory by remember { mutableStateOf<InitiativeCategory?>(null) }
    var showCreateProgramDialog by remember { mutableStateOf(false) }
    var showCreateInitiativeDialog by remember { mutableStateOf(false) }
    var showRequestDialog by remember { mutableStateOf(false) }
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
            stopQuranAudio()
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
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
                            0 -> "114 Surahs · Arabic, Sahih International, audio & synced bookmark"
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
                    bookmark = quranBookmark,
                    searchQuery = quranSearchQuery,
                    onSearchChange = { quranSearchQuery = it },
                    onOpenSurah = { number ->
                        stopQuranAudio()
                        viewModel.openSurah(number)
                    },
                    onCloseSurah = {
                        stopQuranAudio()
                        viewModel.closeSurahReader()
                    },
                    onBookmarkAyah = { num, name, ayah ->
                        viewModel.saveQuranBookmark(num, name, ayah)
                    },
                    playingAyahGlobal = playingAyahGlobal,
                    onToggleAudio = toggleQuranAudio
                )
            } else if (selectedSection == 1) {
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
                    isGeneratingAi = isGeneratingAiQuestion,
                    aiError = aiQuestionError,
                    isAdmin = viewModel.adminAccess,
                    onSelectAnswer = { question, optionIdx ->
                        selectedOptionIndex = optionIdx
                        viewModel.recordAcademyAnswer(
                            topic = AcademyTopic.safeValueOf(question.topic),
                            isCorrect = optionIdx.toLong() == question.correctIndex
                        )
                    },
                    onNextQuestion = {
                        currentQuestionIndex += 1
                        selectedOptionIndex = null
                    },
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
                                        colors = listOf(Color(0x33090C0F), Color(0xD80D6E4E))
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
                        subtitle = "Live classes managed by mosque administrators",
                        actionLabel = if (viewModel.adminAccess) "Add Class" else null,
                        onActionClick = if (viewModel.adminAccess) {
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
                        val filtered = if (selectedTrack == null) {
                            state.data
                        } else {
                            state.data.filter { it.track == selectedTrack?.name }
                        }
                        if (filtered.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    icon = Icons.Rounded.AutoStories,
                                    title = "No live classes posted yet",
                                    message = "Admins publish Madarassatu L-Ummah cohorts, Tajweed tracks, and circle schedules here.",
                                    action = if (viewModel.adminAccess) {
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
                                    onEnroll = { viewModel.enrollInProgram(program) }
                                )
                            }
                        }
                    }
                }

                // Study Materials
                item {
                    SectionHeader(
                        title = "Handbooks & Guides",
                        subtitle = "Reference packs for families and students"
                    )
                }

                items(MosqueInfoData.studyMaterials) { material ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp,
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
                                        colors = listOf(Color(0x33090C0F), Color(0xDA1565A8))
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
                        ServiceRequestCard(request)
                    }
                }
            }
        }
    }

    if (showCreateProgramDialog) {
        CreateProgramDialog(
            onDismiss = { showCreateProgramDialog = false },
            onSubmit = { title, instructor, summary, schedule, track, level, lessons ->
                viewModel.createProgram(title, instructor, summary, schedule, track, level, lessons)
                showCreateProgramDialog = false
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

    if (showCreateQuestionDialog) {
        CreateAcademyQuestionDialog(
            onDismiss = { showCreateQuestionDialog = false },
            onSubmit = { topic, qType, prompt, options, correctIdx, explanation, reference ->
                viewModel.createAcademyQuestion(
                    topic = topic,
                    questionType = qType,
                    prompt = prompt,
                    options = options,
                    correctIndex = correctIdx,
                    explanation = explanation,
                    reference = reference
                )
                showCreateQuestionDialog = false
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
    onEnroll: () -> Unit
) {
    ElevatedCard(
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoBadge(label = LearningTrack.safeValueOf(program.track).label)
                    InfoBadge(
                        label = LearningLevel.safeValueOf(program.level).label,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${program.totalLessons} lessons",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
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
                if (enrolled) {
                    FilledTonalButton(onClick = {}, enabled = false) { Text("Enrolled") }
                } else {
                    Button(
                        onClick = onEnroll,
                        modifier = Modifier.testTag("enroll_program_button_${program.id}")
                    ) { Text("Enroll") }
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
private fun ServiceRequestCard(request: ServiceRequest) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                InfoBadge(label = ServiceRequestCategory.safeValueOf(request.category).label)
                InfoBadge(
                    label = request.status.replace('_', ' '),
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(request.subject, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(request.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, LearningTrack, LearningLevel, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var instructor by remember { mutableStateOf("Madarassatu L-Ummah Faculty") }
    var summary by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("Saturdays · 10:00 AM") }
    var lessonsText by remember { mutableStateOf("12") }
    var track by remember { mutableStateOf(LearningTrack.QURAN) }
    var level by remember { mutableStateOf(LearningLevel.ALL_LEVELS) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Learning Program", style = MaterialTheme.typography.headlineSmall) },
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
            ) { Text("Add") }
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
