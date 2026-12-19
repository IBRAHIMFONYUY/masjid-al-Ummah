package com.example.ui.screens

import android.media.MediaMetadataRetriever
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.CloudinaryService
import com.example.data.KhutbahAudioManager
import com.example.data.KhutbahCategory
import com.example.data.KhutbahPlaybackService
import com.example.data.KhutbahPlayerState
import com.example.data.KhutbahRecording
import com.example.data.LocalAppLanguage
import com.example.data.MediaUtils
import com.example.data.UiState
import com.example.data.tr
import com.example.data.trText
import com.example.ui.MasjidViewModel
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.DeepEmeraldRich
import com.example.ui.theme.EmeraldMutedText
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhutbahArchiveSheet(
    viewModel: MasjidViewModel,
    canManage: Boolean,
    isAdmin: Boolean,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Khutbah & Lecture Archive", "Archives des Khutbahs", "أرشيف الخطب والمحاضرات"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            "Friday sermons & classes · offline ready",
                            "Sermons du vendredi & cours · hors ligne",
                            "خطب الجمعة والدروس · متاح دون إنترنت"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_khutbah_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = tr("Close", "Fermer", "إغلاق")
                    )
                }
            }
            KhutbahArchiveFullView(
                viewModel = viewModel,
                canManage = canManage,
                isAdmin = isAdmin
            )
        }
    }
}

@Composable
fun KhutbahArchiveFullView(
    viewModel: MasjidViewModel,
    canManage: Boolean,
    isAdmin: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLanguage = LocalAppLanguage.current
    val khutbahsState by viewModel.khutbahsState.collectAsStateWithLifecycle()
    val playerState by KhutbahPlaybackService.playerState.collectAsStateWithLifecycle()
    val audioManager = remember(context) { KhutbahAudioManager(context) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<KhutbahCategory?>(null) }
    var offlineOnly by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<KhutbahRecording?>(null) }
    var downloadedKeys by remember { mutableStateOf(audioManager.getDownloadedIds()) }
    var totalOfflineBytes by remember { mutableStateOf(audioManager.getTotalOfflineBytes()) }
    val downloadProgress = remember { mutableStateMapOf<String, Float>() }
    val downloadErrors = remember { mutableStateMapOf<String, String>() }

    fun refreshOfflineState() {
        downloadedKeys = audioManager.getDownloadedIds()
        totalOfflineBytes = audioManager.getTotalOfflineBytes()
    }

    val allRecordings = (khutbahsState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(allRecordings, searchQuery, selectedCategory, offlineOnly, downloadedKeys) {
        allRecordings.filter { rec ->
            val matchesCat = selectedCategory == null || KhutbahCategory.safeValueOf(rec.category) == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                rec.title.lowercase().contains(q) ||
                rec.speaker.lowercase().contains(q) ||
                rec.summary.lowercase().contains(q)
            val matchesOffline = !offlineOnly || audioManager.isIdDownloaded(rec.id, downloadedKeys)
            matchesCat && matchesQuery && matchesOffline
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "khutbah_hero") {
                KhutbahHeaderBanner(
                    totalCount = allRecordings.size,
                    offlineCount = allRecordings.count { audioManager.isIdDownloaded(it.id, downloadedKeys) },
                    storageLabel = audioManager.formatBytes(totalOfflineBytes),
                    canManage = canManage,
                    onAddClick = { showAddDialog = true }
                )
            }

            item(key = "khutbah_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("khutbah_search_input"),
                    placeholder = {
                        Text(tr("Search title or speaker...", "Rechercher un titre ou orateur...", "ابحث بالعنوان أو الخطيب..."))
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = tr("Clear", "Effacer", "مسح"))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            item(key = "khutbah_filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null && !offlineOnly,
                            onClick = {
                                selectedCategory = null
                                offlineOnly = false
                            },
                            label = { Text(tr("All", "Tout", "الكل")) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                    item {
                        FilterChip(
                            selected = offlineOnly,
                            onClick = { offlineOnly = !offlineOnly },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            label = { Text(tr("Offline", "Hors ligne", "دون إنترنت")) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                    items(KhutbahCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(localizedKhutbahCategory(cat, appLanguage)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
            }

            when (khutbahsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (khutbahsState as UiState.Error).message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (filtered.isEmpty()) {
                        item {
                            KhutbahEmptyState(
                                offlineOnly = offlineOnly,
                                canManage = canManage,
                                onAddClick = { showAddDialog = true }
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { recording ->
                            val isActive = playerState.recordingId == recording.id
                            val isDownloaded = audioManager.isIdDownloaded(recording.id, downloadedKeys)
                            val progress = downloadProgress[recording.id]
                            val dlError = downloadErrors[recording.id]
                            KhutbahRecordingCard(
                                recording = recording,
                                appLanguage = appLanguage,
                                isActive = isActive,
                                isPlaying = isActive && playerState.isPlaying,
                                isPreparing = isActive && playerState.isPreparing,
                                isDownloaded = isDownloaded,
                                downloadProgress = progress,
                                downloadError = dlError,
                                isAdmin = isAdmin,
                                onPlayToggle = {
                                    if (isActive) {
                                        KhutbahPlaybackService.togglePause(context)
                                    } else {
                                        KhutbahPlaybackService.playRecording(context, recording)
                                    }
                                },
                                onDownloadClick = {
                                    if (isDownloaded) {
                                        audioManager.deleteLocalFile(recording.id)
                                        refreshOfflineState()
                                    } else if (progress == null) {
                                        downloadErrors.remove(recording.id)
                                        downloadProgress[recording.id] = 0.02f
                                        scope.launch {
                                            val result = audioManager.downloadRecording(recording) { pct ->
                                                downloadProgress[recording.id] = pct
                                            }
                                            downloadProgress.remove(recording.id)
                                            result.onSuccess {
                                                refreshOfflineState()
                                            }.onFailure { err ->
                                                downloadErrors[recording.id] =
                                                    err.message ?: "Download failed"
                                            }
                                        }
                                    }
                                },
                                onDeleteRecording = { pendingDelete = recording }
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = playerState.recordingId.isNotBlank()) {
            KhutbahPersistentPlayerBar(
                state = playerState,
                onTogglePause = { KhutbahPlaybackService.togglePause(context) },
                onSeek = { KhutbahPlaybackService.seekTo(context, it) },
                onSkipBack = { KhutbahPlaybackService.skipBy(context, -15_000L) },
                onSkipForward = { KhutbahPlaybackService.skipBy(context, 15_000L) },
                onCycleSpeed = {
                    val next = when (playerState.playbackSpeed) {
                        1.0f -> 1.25f
                        1.25f -> 1.5f
                        else -> 1.0f
                    }
                    KhutbahPlaybackService.setSpeed(context, next)
                },
                onStop = { KhutbahPlaybackService.stop(context) }
            )
        }
    }

    if (showAddDialog) {
        AddKhutbahDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, speaker, cat, summary, url, duration, date ->
                viewModel.createKhutbah(title, speaker, cat, summary, url, duration, date)
                showAddDialog = false
            }
        )
    }

    pendingDelete?.let { rec ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(tr("Delete Recording?", "Supprimer l'enregistrement ?", "حذف التسجيل؟")) },
            text = { Text(rec.title) },
            confirmButton = {
                Button(
                    onClick = {
                        if (playerState.recordingId == rec.id) {
                            KhutbahPlaybackService.stop(context)
                        }
                        audioManager.deleteLocalFile(rec.id)
                        viewModel.deleteKhutbah(rec.id)
                        pendingDelete = null
                        refreshOfflineState()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(tr("Delete", "Supprimer", "حذف"))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(tr("Cancel", "Annuler", "إلغاء"))
                }
            }
        )
    }
}

fun LazyListScope.khutbahArchiveSection(
    viewModel: MasjidViewModel,
    khutbahsState: UiState<List<KhutbahRecording>>,
    playerState: KhutbahPlayerState,
    canManage: Boolean,
    isAdmin: Boolean,
    onOpenFullSheet: () -> Unit,
    onAddClick: () -> Unit
) {
    item(key = "programs_khutbah_banner") {
        val context = LocalContext.current
        val manager = remember(context) { KhutbahAudioManager(context) }
        val count = (khutbahsState as? UiState.Success)?.data?.size ?: 0
        KhutbahHeaderBanner(
            totalCount = count,
            offlineCount = manager.getDownloadedIds().size,
            storageLabel = manager.formatBytes(manager.getTotalOfflineBytes()),
            canManage = canManage,
            onAddClick = onAddClick
        )
    }

    val list = (khutbahsState as? UiState.Success)?.data.orEmpty()
    if (khutbahsState is UiState.Loading) {
        item(key = "programs_khutbah_loading") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 36.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    } else if (list.isEmpty()) {
        item(key = "programs_khutbah_empty") {
            KhutbahEmptyState(
                offlineOnly = false,
                canManage = canManage,
                onAddClick = onAddClick
            )
        }
    } else {
        item(key = "programs_khutbah_open_all") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr("Latest Sermons & Classes", "Derniers sermons & cours", "أحدث الخطب والدروس"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onOpenFullSheet,
                    modifier = Modifier.testTag("open_full_khutbah_archive")
                ) {
                    Text(tr("Open Player & Filter", "Lecteur & filtres", "المشغل والتصفية"))
                }
            }
        }
        items(list, key = { "prog_kh_${it.id}" }) { recording ->
            val context = LocalContext.current
            val appLanguage = LocalAppLanguage.current
            val manager = remember(context) { KhutbahAudioManager(context) }
            val isActive = playerState.recordingId == recording.id
            var isDownloaded by remember(recording.id) { mutableStateOf(manager.isDownloaded(recording.id)) }
            var progress by remember(recording.id) { mutableStateOf<Float?>(null) }
            var dlErr by remember(recording.id) { mutableStateOf<String?>(null) }
            val scope = rememberCoroutineScope()

            KhutbahRecordingCard(
                recording = recording,
                appLanguage = appLanguage,
                isActive = isActive,
                isPlaying = isActive && playerState.isPlaying,
                isPreparing = isActive && playerState.isPreparing,
                isDownloaded = isDownloaded,
                downloadProgress = progress,
                downloadError = dlErr,
                isAdmin = isAdmin,
                onPlayToggle = {
                    if (isActive) KhutbahPlaybackService.togglePause(context)
                    else KhutbahPlaybackService.playRecording(context, recording)
                },
                onDownloadClick = {
                    if (isDownloaded) {
                        manager.deleteLocalFile(recording.id)
                        isDownloaded = false
                    } else if (progress == null) {
                        dlErr = null
                        progress = 0.05f
                        scope.launch {
                            val res = manager.downloadRecording(recording) { progress = it }
                            progress = null
                            res.onSuccess { isDownloaded = true }
                                .onFailure { dlErr = it.message ?: "Download failed" }
                        }
                    }
                },
                onDeleteRecording = {
                    if (isActive) KhutbahPlaybackService.stop(context)
                    manager.deleteLocalFile(recording.id)
                    viewModel.deleteKhutbah(recording.id)
                }
            )
        }
    }
}

@Composable
private fun KhutbahHeaderBanner(
    totalCount: Int,
    offlineCount: Int,
    storageLabel: String,
    canManage: Boolean,
    onAddClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(DeepEmeraldCard, DeepEmeraldRich)))
                .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("Audio Library", "Médiathèque Audio", "المكتبة الصوتية"),
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = tr(
                                "Khutbahs & Islamic Classes",
                                "Khutbahs & Cours Islamiques",
                                "الخطب والدروس الشرعية"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    if (canManage) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ChampagneGold,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onAddClick)
                                .testTag("add_khutbah_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = ChampagneGoldInk,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = tr("Add", "Ajouter", "إضافة"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ChampagneGoldInk,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMiniPill(label = tr("$totalCount recordings", "$totalCount audios", "$totalCount تسجيل"))
                    StatMiniPill(label = tr("$offlineCount offline", "$offlineCount hors ligne", "$offlineCount محمل"))
                    StatMiniPill(label = storageLabel)
                }
            }
        }
    }
}

@Composable
private fun StatMiniPill(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = EmeraldMutedText,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun KhutbahRecordingCard(
    recording: KhutbahRecording,
    appLanguage: AppLanguage,
    isActive: Boolean,
    isPlaying: Boolean,
    isPreparing: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    downloadError: String?,
    isAdmin: Boolean,
    onPlayToggle: () -> Unit,
    onDownloadClick: () -> Unit,
    onDeleteRecording: () -> Unit
) {
    val category = KhutbahCategory.safeValueOf(recording.category)
    val cardShape = RoundedCornerShape(18.dp)
    ElevatedCard(
        shape = cardShape,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isActive) Modifier.border(1.5.dp, ChampagneGold, cardShape) else Modifier
            )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isActive) ChampagneGold else MaterialTheme.colorScheme.primaryContainer
                        )
                        .clickable(onClick = onPlayToggle)
                        .testTag("play_khutbah_${recording.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPreparing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = ChampagneGoldInk
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = tr("Play or pause", "Lire ou pause", "تشغيل أو إيقاف"),
                            tint = if (isActive) ChampagneGoldInk else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = localizedKhutbahCategory(category, appLanguage),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (isDownloaded) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = tr("Offline", "Hors ligne", "محلي"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = recording.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(recording.speaker)
                            if (recording.dateLabel.isNotBlank()) append(" · ").append(recording.dateLabel)
                            if (recording.durationLabel.isNotBlank()) append(" · ").append(recording.durationLabel)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDownloadClick,
                    modifier = Modifier.testTag("download_khutbah_${recording.id}")
                ) {
                    if (downloadProgress != null) {
                        CircularProgressIndicator(
                            progress = { downloadProgress.coerceIn(0.05f, 1f) },
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = if (isDownloaded) {
                                tr("Remove offline audio", "Supprimer l'audio", "حذف الصوت المحفوظ")
                            } else {
                                tr("Download offline", "Télécharger", "تحميل للاستماع دون إنترنت")
                            },
                            tint = if (isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isAdmin) {
                    IconButton(onClick = onDeleteRecording) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = tr("Delete", "Supprimer", "حذف"),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (recording.summary.isNotBlank()) {
                Text(
                    text = recording.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (downloadProgress != null) {
                LinearProgressIndicator(
                    progress = { downloadProgress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (!downloadError.isNullOrBlank()) {
                Text(
                    text = downloadError,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun KhutbahPersistentPlayerBar(
    state: KhutbahPlayerState,
    onTogglePause: () -> Unit,
    onSeek: (Long) -> Unit,
    onSkipBack: () -> Unit,
    onSkipForward: () -> Unit,
    onCycleSpeed: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DeepEmeraldCard,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (state.speaker.isNotBlank()) append(state.speaker).append(" · ")
                            append(if (state.isOffline) tr("Offline", "Hors ligne", "محلي") else tr("Streaming", "Lecture en ligne", "بث مباشر"))
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldMutedText,
                        maxLines = 1
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ChampagneGold.copy(alpha = 0.22f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onCycleSpeed)
                        .testTag("khutbah_speed_button")
                ) {
                    Text(
                        text = if (state.playbackSpeed == 1.0f) "1x" else "${state.playbackSpeed}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                IconButton(onClick = onStop) {
                    Icon(Icons.Rounded.Stop, contentDescription = tr("Stop", "Arrêter", "إيقاف"), tint = Color.White)
                }
            }

            if (state.durationMs > 0L) {
                Slider(
                    value = state.positionMs.toFloat().coerceIn(0f, state.durationMs.toFloat()),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..state.durationMs.toFloat().coerceAtLeast(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = ChampagneGold,
                        activeTrackColor = ChampagneGold,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    )
                )
            }
            if (!state.errorMessage.isNullOrBlank()) {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.errorContainer
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = KhutbahPlaybackService.formatDurationMs(state.positionMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldMutedText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = onSkipBack) {
                        Icon(
                            Icons.Rounded.Replay10,
                            contentDescription = tr("Back 15s", "-15s", "تراجع ١٥ ثانية"),
                            tint = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ChampagneGold)
                            .clickable(onClick = onTogglePause)
                            .testTag("khutbah_player_toggle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = tr("Play/Pause", "Lire/Pause", "تشغيل/إيقاف"),
                            tint = ChampagneGoldInk
                        )
                    }
                    IconButton(onClick = onSkipForward) {
                        Icon(
                            Icons.Rounded.Forward10,
                            contentDescription = tr("Forward 15s", "+15s", "تقديم ١٥ ثانية"),
                            tint = Color.White
                        )
                    }
                }
                Text(
                    text = KhutbahPlaybackService.formatDurationMs(state.durationMs),
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldMutedText
                )
            }
        }
    }
}

@Composable
private fun KhutbahEmptyState(
    offlineOnly: Boolean,
    canManage: Boolean,
    onAddClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Headphones,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = if (offlineOnly) {
                    tr("No downloaded audio yet", "Aucun audio téléchargé", "لا توجد تسجيلات محملة بعد")
                } else {
                    tr("No recordings published yet", "Aucun enregistrement publié", "لم تُنشر تسجيلات بعد")
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (offlineOnly) {
                    tr(
                        "Tap the download icon on any Khutbah to save it for offline listening.",
                        "Appuyez sur télécharger pour écouter hors ligne.",
                        "اضغط على زر التحميل لحفظ أي خطبة للاستماع دون إنترنت."
                    )
                } else {
                    tr(
                        "Friday sermons and Islamic classes uploaded by the Imam or educators will appear here.",
                        "Les sermons du vendredi et cours ajoutés par l'Imam apparaîtront ici.",
                        "ستظهر هنا خطب الجمعة والدروس التي يضيفها الإمام أو المعلمون."
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (canManage && !offlineOnly) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(onClick = onAddClick) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Add First Recording", "Ajouter un enregistrement", "إضافة أول تسجيل"))
                }
            }
        }
    }
}

@Composable
private fun AddKhutbahDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, KhutbahCategory, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var speaker by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(KhutbahCategory.JUMUAH) }
    var audioUrl by remember { mutableStateOf("") }
    var durationLabel by remember { mutableStateOf("") }
    var dateLabel by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var isUploadingAudio by remember { mutableStateOf(false) }
    var uploadedBytes by remember { mutableStateOf(0L) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isUploadingAudio = true
            errorText = null
            if (durationLabel.isBlank()) {
                runCatching {
                    val mmr = MediaMetadataRetriever()
                    mmr.setDataSource(context, uri)
                    val ms = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                    mmr.release()
                    if (ms > 0L) {
                        durationLabel = KhutbahPlaybackService.formatDurationMs(ms)
                    }
                }
            }
            scope.launch {
                CloudinaryService.uploadAudioUri(context, uri)
                    .onSuccess { uploaded ->
                        audioUrl = uploaded.optimizedUrl
                        uploadedBytes = uploaded.bytes
                    }
                    .onFailure { err ->
                        errorText = err.localizedMessage ?: trText(
                            appLanguage,
                            "Could not upload audio file.",
                            "Impossible d'envoyer le fichier audio.",
                            "تعذر رفع الملف الصوتي."
                        )
                    }
                isUploadingAudio = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Add Khutbah or Lecture", "Ajouter une Khutbah / Cours", "إضافة خطبة أو محاضرة")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Title *", "Titre *", "العنوان *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = speaker,
                    onValueChange = { speaker = it },
                    label = { Text(tr("Speaker / Imam *", "Orateur / Imam *", "الخطيب / الإمام *")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = tr("Category", "Catégorie", "التصنيف"),
                    style = MaterialTheme.typography.labelMedium
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(KhutbahCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(localizedKhutbahCategory(cat, appLanguage)) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        )
                    }
                }
                FilledTonalButton(
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    enabled = !isUploadingAudio,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("upload_khutbah_audio_button")
                ) {
                    if (isUploadingAudio) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (isUploadingAudio) {
                            tr("Uploading audio to Cloudinary...", "Envoi audio en cours...", "جاري رفع الصوت...")
                        } else {
                            tr("Upload Recording (.mp3 / .m4a)", "Importer un audio (.mp3 / .m4a)", "رفع تسجيل صوتي (.mp3 / .m4a)")
                        }
                    )
                }
                if (MediaUtils.isCloudinaryUrl(audioUrl)) {
                    val sizeMb = if (uploadedBytes > 0L) {
                        " (${String.format(java.util.Locale.US, "%.1f", uploadedBytes / (1024.0 * 1024.0))} MB)"
                    } else ""
                    Text(
                        text = tr(
                            "Audio uploaded to Cloudinary CDN$sizeMb",
                            "Audio hébergé sur Cloudinary CDN$sizeMb",
                            "تم رفع الصوت إلى Cloudinary$sizeMb"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = audioUrl,
                    onValueChange = {
                        audioUrl = it
                        uploadedBytes = 0L
                    },
                    label = { Text(tr("Direct HTTPS Audio URL *", "Lien audio HTTPS *", "رابط الصوت HTTPS *")) },
                    placeholder = { Text("https://.../khutbah.mp3") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationLabel,
                        onValueChange = { durationLabel = it },
                        label = { Text(tr("Duration", "Durée", "المدة")) },
                        placeholder = { Text("34:20") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dateLabel,
                        onValueChange = { dateLabel = it },
                        label = { Text(tr("Date", "Date", "التاريخ")) },
                        placeholder = { Text("May 2, 2025") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text(tr("Short Summary", "Résumé court", "ملخص قصير")) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isUploadingAudio,
                onClick = {
                    when {
                        title.isBlank() || speaker.isBlank() -> {
                            errorText = trText(
                                appLanguage,
                                "Title and speaker are required.",
                                "Le titre et l'orateur sont requis.",
                                "العنوان واسم الخطيب مطلوبان."
                            )
                        }
                        !audioUrl.trim().startsWith("https://") -> {
                            errorText = trText(
                                appLanguage,
                                "Upload an audio file or provide a valid https:// audio link.",
                                "Importez un audio ou saisissez un lien https:// valide.",
                                "يرجى رفع ملف صوتي أو إدخال رابط يبدأ بـ https://."
                            )
                        }
                        else -> onSave(title, speaker, category, summary, audioUrl, durationLabel, dateLabel)
                    }
                }
            ) {
                Text(tr("Publish", "Publier", "نشر"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancel", "Annuler", "إلغاء"))
            }
        }
    )
}

private fun localizedKhutbahCategory(cat: KhutbahCategory, lang: AppLanguage): String = when (cat) {
    KhutbahCategory.JUMUAH -> trText(lang, "Jumu'ah", "Jumu'ah", "الجمعة")
    KhutbahCategory.TAFSIR -> trText(lang, "Tafsir", "Tafsir", "التفسير")
    KhutbahCategory.FIQH -> trText(lang, "Fiqh", "Fiqh", "الفقه")
    KhutbahCategory.SEERAH -> trText(lang, "Seerah", "Sîra", "السيرة")
    KhutbahCategory.YOUTH -> trText(lang, "Youth", "Jeunesse", "الشباب")
    KhutbahCategory.RAMADAN -> trText(lang, "Ramadan", "Ramadan", "رمضان")
}
