package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.data.QuranSurahContent
import com.example.data.QuranSurahSummary
import com.example.data.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge

/**
 * Number of LazyColumn items rendered before the first Ayah item in Surah Reader mode:
 * [0] Screen Header, [1] Segmented Switcher, [2] Surah Hero Card, [3] Reciter Selector Row.
 */
const val QURAN_READER_AYAH_START_INDEX = 4

fun LazyListScope.quranReaderSection(
    surahListState: UiState<List<QuranSurahSummary>>,
    currentSurahState: UiState<QuranSurahContent>?,
    lastReadBookmark: QuranBookmark?,
    savedBookmarks: List<QuranBookmark>,
    showAllBookmarks: Boolean,
    onToggleShowAllBookmarks: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedReciter: QuranReciter,
    onSelectReciter: (QuranReciter) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenBookmark: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onCloseSurah: () -> Unit,
    onBookmarkClick: (surahNumber: Int, surahName: String, ayah: QuranAyah) -> Unit,
    onRemoveBookmark: (QuranBookmark) -> Unit,
    audioState: QuranAudioUiState,
    onPlaySurah: (QuranSurahContent) -> Unit,
    onToggleAyahAudio: (surahNumber: Int, surahName: String, ayah: QuranAyah, playlist: List<QuranAyah>) -> Unit
) {
    val bookmarkLookup = savedBookmarks.associateBy { "${it.surahNumber}_${it.ayahNumber}" }

    if (currentSurahState != null) {
        when (currentSurahState) {
            is UiState.Loading -> item(key = "quran_surah_loading") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        "Loading Surah with Arabic & Sahih International translation...",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            is UiState.Error -> item(key = "quran_surah_error") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(onClick = onCloseSurah) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("All Surahs")
                    }
                    EmptyStateCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "Surah unavailable offline",
                        message = currentSurahState.message
                    )
                }
            }
            is UiState.Success -> {
                val content = currentSurahState.data
                val isThisSurahActive = audioState.currentSurahNumber == content.summary.number
                val isThisSurahPlaying = isThisSurahActive && audioState.isPlaying

                // [2] Surah Hero Header
                item(key = "quran_surah_hero") {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onCloseSurah,
                                    modifier = Modifier.testTag("quran_back_to_list_button")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to Surahs",
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                InfoBadge(
                                    label = if (content.isOfflineCached) "Cached Offline" else "Live · Al-Quran Cloud",
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                )
                            }
                            Text(
                                text = content.summary.arabicName,
                                style = MaterialTheme.typography.displaySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "${content.summary.number}. ${content.summary.englishName} · ${content.summary.englishTranslation}",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "${content.summary.revelationType} · ${content.summary.numberOfAyahs} Ayahs · ${selectedReciter.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                FilledTonalButton(
                                    onClick = { onPlaySurah(content) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.onPrimary,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("play_full_surah_button")
                                ) {
                                    Icon(
                                        imageVector = if (isThisSurahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isThisSurahActive && audioState.isBuffering -> "Buffering..."
                                            isThisSurahPlaying -> "Pause Recitation"
                                            isThisSurahActive -> "Resume Recitation"
                                            else -> "Play Full Surah"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // [3] Reciter Switcher Row
                item(key = "quran_reader_reciters") {
                    ReciterSelectorRow(
                        selectedReciter = selectedReciter,
                        onSelectReciter = onSelectReciter
                    )
                }

                // [4..] Ayah Cards
                items(content.ayahs, key = { it.globalNumber }) { ayah ->
                    val savedBookmark = bookmarkLookup["${content.summary.number}_${ayah.numberInSurah}"]
                    val isBookmarked = savedBookmark != null
                    val isCurrentAyah = audioState.currentAyah?.globalNumber == ayah.globalNumber
                    val isPlaying = isCurrentAyah && audioState.isPlaying
                    val isBuffering = isCurrentAyah && audioState.isBuffering

                    val containerColor = when {
                        isCurrentAyah -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        isBookmarked -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderColor = when {
                        isCurrentAyah -> MaterialTheme.colorScheme.primary
                        isBookmarked -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = containerColor,
                        border = BorderStroke(if (isCurrentAyah || isBookmarked) 1.5.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ayah_card_${ayah.globalNumber}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(
                                                if (isCurrentAyah) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.primaryContainer,
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${ayah.numberInSurah}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isCurrentAyah) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (isCurrentAyah) {
                                        InfoBadge(
                                            label = if (isBuffering) "Loading" else if (isPlaying) "Playing" else "Paused",
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else if (isBookmarked) {
                                        InfoBadge(
                                            label = "Saved",
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            onToggleAyahAudio(
                                                content.summary.number,
                                                content.summary.englishName,
                                                ayah,
                                                content.ayahs
                                            )
                                        },
                                        modifier = Modifier.testTag("play_ayah_${ayah.globalNumber}")
                                    ) {
                                        when {
                                            isBuffering -> CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            isPlaying -> Icon(
                                                imageVector = Icons.Rounded.Pause,
                                                contentDescription = "Pause ayah recitation",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            else -> Icon(
                                                imageVector = Icons.Rounded.PlayArrow,
                                                contentDescription = "Play ayah recitation",
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            onBookmarkClick(
                                                content.summary.number,
                                                content.summary.englishName,
                                                ayah
                                            )
                                        },
                                        modifier = Modifier.testTag("bookmark_ayah_${ayah.globalNumber}")
                                    ) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = if (isBookmarked) "Edit or remove bookmark" else "Bookmark ayah",
                                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = ayah.arabicText,
                                fontSize = 22.sp,
                                lineHeight = 36.sp,
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = ayah.englishText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (savedBookmark != null && savedBookmark.note.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EditNote,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = savedBookmark.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Synced Continue Reading Banner
        if (lastReadBookmark != null) {
            item(key = "resume_quran_bookmark") {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onOpenBookmark(
                                lastReadBookmark.surahNumber.toInt(),
                                lastReadBookmark.ayahNumber.toInt()
                            )
                        }
                        .testTag("resume_quran_bookmark_card"),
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
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Continue Reading · Synced",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "${lastReadBookmark.surahNumber}. ${lastReadBookmark.surahName} — Ayah ${lastReadBookmark.ayahNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            "Open",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Reciter Selector Strip
        item(key = "quran_list_reciters") {
            ReciterSelectorRow(
                selectedReciter = selectedReciter,
                onSelectReciter = onSelectReciter
            )
        }

        // Saved Ayah Bookmarks List
        if (savedBookmarks.isNotEmpty()) {
            item(key = "saved_bookmarks_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Saved Ayah Bookmarks (${savedBookmarks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Tap any ayah to jump straight there",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (savedBookmarks.size > 3) {
                        TextButton(
                            onClick = onToggleShowAllBookmarks,
                            modifier = Modifier.testTag("toggle_all_bookmarks_button")
                        ) {
                            Text(if (showAllBookmarks) "Show less" else "View all")
                        }
                    }
                }
            }

            val visibleBookmarks = if (showAllBookmarks) savedBookmarks else savedBookmarks.take(3)
            items(visibleBookmarks, key = { "bm_${it.id}" }) { bm ->
                SavedBookmarkCard(
                    bookmark = bm,
                    onOpen = { onOpenBookmark(bm.surahNumber.toInt(), bm.ayahNumber.toInt()) },
                    onRemove = { onRemoveBookmark(bm) }
                )
            }
        }

        // Surah Search
        item(key = "quran_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                } else null,
                placeholder = { Text("Search 114 Surahs (e.g. Fatiha, Kahf, 36)...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input")
            )
        }

        when (surahListState) {
            is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            is UiState.Error -> item {
                EmptyStateCard(
                    icon = Icons.Rounded.MenuBook,
                    title = "Could not load Surahs",
                    message = surahListState.message
                )
            }
            is UiState.Success -> {
                val q = searchQuery.trim().lowercase()
                val filtered = if (q.isEmpty()) {
                    surahListState.data
                } else {
                    surahListState.data.filter {
                        it.englishName.lowercase().contains(q) ||
                            it.englishTranslation.lowercase().contains(q) ||
                            it.number.toString() == q
                    }
                }
                items(filtered, key = { it.number }) { surah ->
                    val savedInSurah = savedBookmarks.count { it.surahNumber == surah.number.toLong() }
                    Surface(
                        onClick = { onOpenSurah(surah.number) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("surah_row_${surah.number}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${surah.number}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        surah.englishName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (savedInSurah > 0) {
                                        Icon(
                                            Icons.Rounded.Bookmark,
                                            contentDescription = "$savedInSurah saved bookmarks",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${surah.englishTranslation} · ${surah.numberOfAyahs} ayahs",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = surah.arabicName,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReciterSelectorRow(
    selectedReciter: QuranReciter,
    onSelectReciter: (QuranReciter) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.RecordVoiceOver,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Reciter · ${selectedReciter.style}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuranReciter.entries.forEach { reciter ->
                FilterChip(
                    selected = selectedReciter == reciter,
                    onClick = { onSelectReciter(reciter) },
                    label = { Text(reciter.shortName, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("reciter_chip_${reciter.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun SavedBookmarkCard(
    bookmark: QuranBookmark,
    onOpen: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_bookmark_card_${bookmark.id}")
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bookmark,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${bookmark.surahNumber}. ${bookmark.surahName} · Ayah ${bookmark.ayahNumber}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (bookmark.excerpt.isNotBlank()) {
                    Text(
                        text = bookmark.excerpt,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (bookmark.note.isNotBlank()) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = bookmark.note,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (bookmark.updatedLabel.isNotBlank()) {
                    Text(
                        text = "Saved ${bookmark.updatedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("delete_bookmark_${bookmark.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Remove bookmark for ${bookmark.surahName} Ayah ${bookmark.ayahNumber}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
