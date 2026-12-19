package com.example.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranAyah
import com.example.data.QuranBookmark
import com.example.data.QuranReciter
import com.example.data.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class QuranRepeatMode(val label: String) {
    AUTO_NEXT("Auto-Next"),
    REPEAT_AYAH("Repeat 1"),
    SINGLE("Single")
}

data class QuranAudioUiState(
    val currentAyah: QuranAyah? = null,
    val currentSurahNumber: Int? = null,
    val currentSurahName: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: QuranRepeatMode = QuranRepeatMode.AUTO_NEXT,
    val reciter: QuranReciter = QuranReciter.ALAFASY,
    val isOfflinePlayback: Boolean = false,
    val errorMessage: String? = null
) {
    val isActive: Boolean get() = currentAyah != null
    val hasNext: Boolean get() = currentAyah != null
    val hasPrevious: Boolean get() = currentAyah != null
}

class QuranAudioController(
    private val scope: CoroutineScope,
    initialReciter: QuranReciter,
    private val localAudioResolver: ((reciter: QuranReciter, surahNumber: Int, globalNumber: Int) -> java.io.File?)? = null,
    private val onAyahChanged: ((surahNumber: Int, surahName: String, ayahNumber: Int, isAutoAdvance: Boolean) -> Unit)? = null
) {
    var uiState by mutableStateOf(QuranAudioUiState(reciter = initialReciter))
        private set

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var playlist: List<QuranAyah> = emptyList()
    private var attemptedFallback = false

    fun updateReciter(newReciter: QuranReciter) {
        if (uiState.reciter == newReciter) return
        val current = uiState.currentAyah
        val surahNum = uiState.currentSurahNumber
        val surahName = uiState.currentSurahName
        uiState = uiState.copy(reciter = newReciter, errorMessage = null)
        if (current != null && surahNum != null) {
            startStreaming(
                ayah = current,
                surahNumber = surahNum,
                surahName = surahName,
                reciterToUse = newReciter,
                isFallback = false,
                isAutoAdvance = false
            )
        }
    }

    fun playSurahFromStart(surahNumber: Int, surahName: String, ayahs: List<QuranAyah>) {
        if (ayahs.isEmpty()) return
        playlist = ayahs
        startStreaming(
            ayah = ayahs.first(),
            surahNumber = surahNumber,
            surahName = surahName,
            reciterToUse = uiState.reciter,
            isFallback = false,
            isAutoAdvance = false
        )
    }

    fun toggleAyah(ayah: QuranAyah, surahNumber: Int, surahName: String, surahAyahs: List<QuranAyah>) {
        playlist = surahAyahs
        val isSameAyah = uiState.currentAyah?.globalNumber == ayah.globalNumber
        if (isSameAyah && mediaPlayer != null && uiState.errorMessage == null) {
            togglePlayPause()
        } else {
            startStreaming(
                ayah = ayah,
                surahNumber = surahNumber,
                surahName = surahName,
                reciterToUse = uiState.reciter,
                isFallback = false,
                isAutoAdvance = false
            )
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer
        if (player == null) {
            retry()
            return
        }
        if (uiState.isBuffering) return
        runCatching {
            if (player.isPlaying) {
                player.pause()
                stopProgressTicker()
                uiState = uiState.copy(isPlaying = false)
            } else {
                applyPlaybackSpeed(player, uiState.playbackSpeed)
                player.start()
                startProgressTicker()
                uiState = uiState.copy(isPlaying = true, errorMessage = null)
            }
        }.onFailure {
            retry()
        }
    }

    fun playNext(isAutoAdvance: Boolean = false) {
        val current = uiState.currentAyah ?: return
        val surahNum = uiState.currentSurahNumber ?: return
        val index = playlist.indexOfFirst { it.globalNumber == current.globalNumber }
        if (index in 0 until playlist.lastIndex) {
            startStreaming(
                ayah = playlist[index + 1],
                surahNumber = surahNum,
                surahName = uiState.currentSurahName,
                reciterToUse = uiState.reciter,
                isFallback = false,
                isAutoAdvance = isAutoAdvance
            )
        } else if (isAutoAdvance) {
            stopProgressTicker()
            uiState = uiState.copy(isPlaying = false, positionMs = uiState.durationMs)
        }
    }

    fun playPrevious() {
        val current = uiState.currentAyah ?: return
        val surahNum = uiState.currentSurahNumber ?: return
        if (uiState.positionMs > 3000) {
            seekTo(0)
            return
        }
        val index = playlist.indexOfFirst { it.globalNumber == current.globalNumber }
        if (index > 0) {
            startStreaming(
                ayah = playlist[index - 1],
                surahNumber = surahNum,
                surahName = uiState.currentSurahName,
                reciterToUse = uiState.reciter,
                isFallback = false,
                isAutoAdvance = false
            )
        } else {
            seekTo(0)
        }
    }

    fun canSkipPrevious(): Boolean {
        val current = uiState.currentAyah ?: return false
        val index = playlist.indexOfFirst { it.globalNumber == current.globalNumber }
        return index > 0 || uiState.positionMs > 3000
    }

    fun canSkipNext(): Boolean {
        val current = uiState.currentAyah ?: return false
        val index = playlist.indexOfFirst { it.globalNumber == current.globalNumber }
        return index in 0 until playlist.lastIndex
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        runCatching {
            val clamped = positionMs.coerceIn(0, uiState.durationMs.coerceAtLeast(0))
            player.seekTo(clamped)
            uiState = uiState.copy(positionMs = clamped)
        }
    }

    fun cycleSpeed() {
        val next = when (uiState.playbackSpeed) {
            1.0f -> 1.25f
            1.25f -> 0.75f
            else -> 1.0f
        }
        uiState = uiState.copy(playbackSpeed = next)
        mediaPlayer?.let { player ->
            if (uiState.isPlaying) {
                applyPlaybackSpeed(player, next)
            }
        }
    }

    fun cycleRepeatMode() {
        val next = when (uiState.repeatMode) {
            QuranRepeatMode.AUTO_NEXT -> QuranRepeatMode.REPEAT_AYAH
            QuranRepeatMode.REPEAT_AYAH -> QuranRepeatMode.SINGLE
            QuranRepeatMode.SINGLE -> QuranRepeatMode.AUTO_NEXT
        }
        uiState = uiState.copy(repeatMode = next)
    }

    fun retry() {
        val current = uiState.currentAyah ?: return
        val surahNum = uiState.currentSurahNumber ?: return
        startStreaming(
            ayah = current,
            surahNumber = surahNum,
            surahName = uiState.currentSurahName,
            reciterToUse = uiState.reciter,
            isFallback = false,
            isAutoAdvance = false
        )
    }

    fun stop() {
        stopProgressTicker()
        releasePlayer()
        attemptedFallback = false
        uiState = QuranAudioUiState(
            playbackSpeed = uiState.playbackSpeed,
            repeatMode = uiState.repeatMode,
            reciter = uiState.reciter
        )
    }

    private fun startStreaming(
        ayah: QuranAyah,
        surahNumber: Int,
        surahName: String,
        reciterToUse: QuranReciter,
        isFallback: Boolean,
        isAutoAdvance: Boolean
    ) {
        stopProgressTicker()
        releasePlayer()
        attemptedFallback = isFallback
        val localFile = localAudioResolver?.invoke(reciterToUse, surahNumber, ayah.globalNumber)
        val isLocal = localFile != null && localFile.exists() && localFile.length() > 1024L
        val streamUrl = if (isLocal && localFile != null) localFile.absolutePath else ayah.audioUrlFor(reciterToUse)

        uiState = uiState.copy(
            currentAyah = ayah,
            currentSurahNumber = surahNumber,
            currentSurahName = surahName,
            isPlaying = false,
            isBuffering = true,
            positionMs = 0,
            durationMs = 0,
            isOfflinePlayback = isLocal,
            errorMessage = if (isFallback) "Using Alafasy fallback for this ayah" else null
        )
        onAyahChanged?.invoke(surahNumber, surahName, ayah.numberInSurah, isAutoAdvance)

        val player = MediaPlayer()
        mediaPlayer = player
        runCatching {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            player.setOnPreparedListener { mp ->
                if (mediaPlayer !== mp) return@setOnPreparedListener
                applyPlaybackSpeed(mp, uiState.playbackSpeed)
                val dur = runCatching { mp.duration.coerceAtLeast(0) }.getOrDefault(0)
                mp.start()
                uiState = uiState.copy(
                    isPlaying = true,
                    isBuffering = false,
                    durationMs = dur,
                    positionMs = 0
                )
                startProgressTicker()
            }
            player.setOnCompletionListener { mp ->
                if (mediaPlayer !== mp) return@setOnCompletionListener
                when (uiState.repeatMode) {
                    QuranRepeatMode.REPEAT_AYAH -> {
                        runCatching {
                            mp.seekTo(0)
                            applyPlaybackSpeed(mp, uiState.playbackSpeed)
                            mp.start()
                            uiState = uiState.copy(positionMs = 0, isPlaying = true)
                        }.onFailure {
                            retry()
                        }
                    }
                    QuranRepeatMode.AUTO_NEXT -> {
                        playNext(isAutoAdvance = true)
                    }
                    QuranRepeatMode.SINGLE -> {
                        stopProgressTicker()
                        uiState = uiState.copy(isPlaying = false, positionMs = uiState.durationMs)
                    }
                }
            }
            player.setOnErrorListener { mp, _, _ ->
                if (mediaPlayer !== mp) return@setOnErrorListener true
                if (!attemptedFallback && reciterToUse != QuranReciter.ALAFASY) {
                    startStreaming(
                        ayah = ayah,
                        surahNumber = surahNumber,
                        surahName = surahName,
                        reciterToUse = QuranReciter.ALAFASY,
                        isFallback = true,
                        isAutoAdvance = false
                    )
                } else {
                    stopProgressTicker()
                    releasePlayer()
                    uiState = uiState.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Unable to stream recitation. Check your internet connection and tap retry."
                    )
                }
                true
            }
            player.setDataSource(streamUrl)
            player.prepareAsync()
        }.onFailure {
            stopProgressTicker()
            releasePlayer()
            uiState = uiState.copy(
                isPlaying = false,
                isBuffering = false,
                errorMessage = "Audio stream unavailable right now. Please retry."
            )
        }
    }

    private fun applyPlaybackSpeed(player: MediaPlayer, speed: Float) {
        runCatching {
            val params: PlaybackParams = player.playbackParams
            player.playbackParams = params.setSpeed(speed)
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && uiState.isPlaying) {
                    runCatching {
                        val pos = player.currentPosition.coerceAtLeast(0)
                        val dur = player.duration.coerceAtLeast(uiState.durationMs)
                        uiState = uiState.copy(positionMs = pos, durationMs = dur)
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayer() {
        val player = mediaPlayer
        mediaPlayer = null
        if (player != null) {
            runCatching { player.stop() }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
    }
}

@Composable
fun rememberQuranAudioController(
    reciter: QuranReciter,
    localAudioResolver: ((reciter: QuranReciter, surahNumber: Int, globalNumber: Int) -> java.io.File?)? = null,
    onAyahChanged: ((surahNumber: Int, surahName: String, ayahNumber: Int, isAutoAdvance: Boolean) -> Unit)? = null
): QuranAudioController {
    val scope = rememberCoroutineScope()
    val latestOnAyahChanged by rememberUpdatedState(onAyahChanged)
    val latestResolver by rememberUpdatedState(localAudioResolver)
    val controller = remember {
        QuranAudioController(
            scope = scope,
            initialReciter = reciter,
            localAudioResolver = { r, s, g -> latestResolver?.invoke(r, s, g) }
        ) { surahNum, surahName, ayahNum, isAutoAdvance ->
            latestOnAyahChanged?.invoke(surahNum, surahName, ayahNum, isAutoAdvance)
        }
    }

    LaunchedEffect(reciter) {
        controller.updateReciter(reciter)
    }

    DisposableEffect(Unit) {
        onDispose { controller.stop() }
    }

    return controller
}

@Composable
fun QuranMiniPlayerBar(
    controller: QuranAudioController,
    onOpenCurrentSurah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state = controller.uiState
    AnimatedVisibility(
        visible = state.isActive,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        val ayah = state.currentAyah ?: return@AnimatedVisibility
        Surface(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .testTag("quran_mini_player_bar"),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = "${state.currentSurahName} · ${tr("Ayah", "Verset", "آية")} ${ayah.numberInSurah}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.errorMessage ?: when {
                                state.isBuffering -> if (state.isOfflinePlayback) tr("Loading offline audio...", "Chargement hors ligne...", "جارٍ تحميل الصوت المحلي...")
                                else tr("Buffering ${state.reciter.shortName}...", "Chargement ${state.reciter.shortName}...", "جارٍ التحميل ${state.reciter.shortName}...")
                                state.isOfflinePlayback -> "${state.reciter.shortName} · ${tr("Offline", "Hors ligne", "دون إنترنت")} · ${state.repeatMode.label}"
                                else -> "${state.reciter.shortName} · ${state.repeatMode.label}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.errorMessage != null && !state.isPlaying) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(
                        onClick = onOpenCurrentSurah,
                        modifier = Modifier.testTag("mini_player_open_surah")
                    ) {
                        Text(tr("View", "Voir", "عرض"), style = MaterialTheme.typography.labelMedium)
                    }
                    IconButton(
                        onClick = { controller.stop() },
                        modifier = Modifier.testTag("mini_player_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = tr("Stop and close player", "Fermer le lecteur", "إيقاف وإغلاق المشغل"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Scrubber + Time labels
                if (state.durationMs > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatAudioTime(state.positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = state.positionMs.coerceIn(0, state.durationMs).toFloat(),
                            onValueChange = { controller.seekTo(it.toInt()) },
                            valueRange = 0f..state.durationMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mini_player_seek_slider")
                        )
                        Text(
                            text = formatAudioTime(state.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Transport Controls Row (all >= 48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { controller.cycleSpeed() },
                        modifier = Modifier.testTag("mini_player_speed_button")
                    ) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatSpeedLabel(state.playbackSpeed),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { controller.playPrevious() },
                            enabled = controller.canSkipPrevious(),
                            modifier = Modifier.testTag("mini_player_prev_button")
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous ayah")
                        }

                        if (state.errorMessage != null && !state.isPlaying && !state.isBuffering) {
                            FilledIconButton(
                                onClick = { controller.retry() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                modifier = Modifier.testTag("mini_player_retry_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Retry audio stream")
                            }
                        } else {
                            FilledIconButton(
                                onClick = { controller.togglePlayPause() },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("mini_player_play_pause_button")
                            ) {
                                when {
                                    state.isBuffering -> CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    state.isPlaying -> Icon(Icons.Rounded.Pause, contentDescription = "Pause recitation")
                                    else -> Icon(Icons.Rounded.PlayArrow, contentDescription = "Play recitation")
                                }
                            }
                        }

                        IconButton(
                            onClick = { controller.playNext(isAutoAdvance = false) },
                            enabled = controller.canSkipNext(),
                            modifier = Modifier.testTag("mini_player_next_button")
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next ayah")
                        }
                    }

                    IconButton(
                        onClick = { controller.cycleRepeatMode() },
                        modifier = Modifier.testTag("mini_player_repeat_button")
                    ) {
                        val tint = if (state.repeatMode == QuranRepeatMode.SINGLE) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                        Icon(
                            imageVector = if (state.repeatMode == QuranRepeatMode.REPEAT_AYAH) {
                                Icons.Rounded.RepeatOne
                            } else {
                                Icons.Rounded.Repeat
                            },
                            contentDescription = "Repeat mode: ${state.repeatMode.label}",
                            tint = tint
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarkAyahDialog(
    surahNumber: Int,
    surahName: String,
    ayah: QuranAyah,
    existingBookmark: QuranBookmark?,
    onDismiss: () -> Unit,
    onSave: (note: String) -> Unit,
    onRemove: () -> Unit
) {
    var note by remember(existingBookmark?.id) { mutableStateOf(existingBookmark?.note ?: "") }
    val isEditing = existingBookmark != null

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
        title = {
            Text(
                text = if (isEditing) tr("Edit Ayah Bookmark", "Modifier le signet", "تعديل العلامة")
                else tr("Bookmark Ayah", "Ajouter un signet", "حفظ علامة للآية"),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tr(
                                "Surah $surahNumber · $surahName · Ayah ${ayah.numberInSurah}",
                                "Sourate $surahNumber · $surahName · Verset ${ayah.numberInSurah}",
                                "سورة $surahNumber · $surahName · الآية ${ayah.numberInSurah}"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = ayah.arabicText,
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = ayah.englishText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 300) note = it },
                    label = { Text(tr("Personal reflection / Tajweed note (optional)", "Note personnelle / Tajweed (optionnel)", "ملاحظة تدبر أو تجويد (اختياري)")) },
                    placeholder = { Text(tr("e.g., Memorize for Jumu'ah, key lesson on patience...", "ex. À mémoriser pour le Jumu'ah...", "مثال: للحفظ يوم الجمعة...")) },
                    supportingText = { Text(tr("${note.length}/300 · Synced across your devices", "${note.length}/300 · Synchronisé", "${note.length}/300 · متزامن عبر أجهزتك")) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bookmark_note_input")
                )

                if (isEditing) {
                    Spacer(Modifier.height(2.dp))
                    TextButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_bookmark_dialog_button")
                    ) {
                        Icon(
                            Icons.Rounded.BookmarkRemove,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Remove bookmark", "Supprimer le signet", "إزالة العلامة"), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(note.trim()) },
                modifier = Modifier.testTag("save_bookmark_dialog_button")
            ) {
                Text(if (isEditing) tr("Update", "Mettre à jour", "تحديث") else tr("Save Bookmark", "Enregistrer", "حفظ العلامة"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancel", "Annuler", "إلغاء"))
            }
        }
    )
}

private fun formatAudioTime(ms: Int): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(java.util.Locale.US, "%d:%02d", minutes, seconds)
}

private fun formatSpeedLabel(speed: Float): String = when (speed) {
    0.75f -> "0.75×"
    1.25f -> "1.25×"
    else -> "1×"
}
