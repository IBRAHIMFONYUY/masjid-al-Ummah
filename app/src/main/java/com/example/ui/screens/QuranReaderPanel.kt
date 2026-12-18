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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldGlassButton
import com.example.ui.theme.EmeraldMutedText
import com.example.ui.theme.QuranArabicFontFamily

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
    arabicFontSizeSp: Int = 25,
    onFontSizeChange: (Int) -> Unit = {},
    showTranslation: Boolean = true,
    onToggleTranslation: () -> Unit = {},
    onOpenSurah: (Int) -> Unit,
    onOpenBookmark: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onCloseSurah: () -> Unit,
    onBookmarkClick: (surahNumber: Int, surahName: String, ayah: QuranAyah) -> Unit,
    onRemoveBookmark: (QuranBookmark) -> Unit,
    audioState: QuranAudioUiState,
    onPlaySurah: (QuranSurahContent) -> Unit,
    onToggleAyahAudio: (surahNumber: Int, surahName: String, ayah: QuranAyah, playlist: List<QuranAyah>) -> Unit,
    onPinWidget: (() -> Unit)? = null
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

                // [2] Deep Emerald & Champagne Gold Surah Hero Header + Inline Reading Controls
                item(key = "quran_surah_hero") {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = DeepEmeraldCard,
                            contentColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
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
                                        tint = Color.White
                                    )
                                }
                                InfoBadge(
                                    label = if (content.isOfflineCached) "Cached Offline" else "Al-Quran Cloud",
                                    containerColor = ChampagneGold,
                                    contentColor = ChampagneGoldInk
                                )
                            }
                            Text(
                                text = content.summary.arabicName,
                                fontFamily = QuranArabicFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                lineHeight = 48.sp,
                                color = ChampagneGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "${content.summary.number}. ${content.summary.englishName} · ${content.summary.englishTranslation}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "${content.summary.revelationType} · ${content.summary.numberOfAyahs} Ayahs · ${selectedReciter.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldMutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(color = ChampagneGold.copy(alpha = 0.2f))

                            // Play Full Surah + Typography Size + Translation Focus Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = { onPlaySurah(content) },
                                    shape = RoundedCornerShape(50),
                                    color = ChampagneGold,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("play_full_surah_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isThisSurahPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = ChampagneGoldInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = when {
                                                isThisSurahActive && audioState.isBuffering -> "Buffering..."
                                                isThisSurahPlaying -> "Pause"
                                                isThisSurahActive -> "Resume"
                                                else -> "Play Surah"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ChampagneGoldInk,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onToggleTranslation,
                                    shape = RoundedCornerShape(50),
                                    color = if (showTranslation) EmeraldGlassButton else ChampagneGold.copy(alpha = 0.25f),
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("toggle_quran_translation_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Translate,
                                            contentDescription = "Toggle translation",
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (showTranslation) "Mushaf + En" else "Arabic Focus",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldGlassButton
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onFontSizeChange((arabicFontSizeSp - 2).coerceAtLeast(18)) },
                                            enabled = arabicFontSizeSp > 18,
                                            modifier = Modifier.testTag("quran_font_decrease_button")
                                        ) {
                                            Icon(
                                                Icons.Rounded.TextDecrease,
                                                contentDescription = "Smaller Arabic text",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = "${arabicFontSizeSp}sp",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        IconButton(
                                            onClick = { onFontSizeChange((arabicFontSizeSp + 2).coerceAtMost(36)) },
                                            enabled = arabicFontSizeSp < 36,
                                            modifier = Modifier.testTag("quran_font_increase_button")
                                        ) {
                                            Icon(
                                                Icons.Rounded.TextIncrease,
                                                contentDescription = "Larger Arabic text",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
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

                // [4..] Parchment Ayah Cards with Amiri Script
                items(content.ayahs, key = { it.globalNumber }) { ayah ->
                    val savedBookmark = bookmarkLookup["${content.summary.number}_${ayah.numberInSurah}"]
                    val isBookmarked = savedBookmark != null
                    val isCurrentAyah = audioState.currentAyah?.globalNumber == ayah.globalNumber
                    val isPlaying = isCurrentAyah && audioState.isPlaying
                    val isBuffering = isCurrentAyah && audioState.isBuffering

                    val containerColor = when {
                        isCurrentAyah -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        isBookmarked -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val borderColor = when {
                        isCurrentAyah -> MaterialTheme.colorScheme.primary
                        isBookmarked -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = containerColor,
                        border = BorderStroke(if (isCurrentAyah || isBookmarked) 1.5.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ayah_card_${ayah.globalNumber}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isCurrentAyah) DeepEmeraldCard else MaterialTheme.colorScheme.secondaryContainer,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isCurrentAyah) ChampagneGold else MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.size(34.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${ayah.numberInSurah}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isCurrentAyah) ChampagneGold else MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    if (isCurrentAyah) {
                                        InfoBadge(
                                            label = if (isBuffering) "Loading" else if (isPlaying) "Playing" else "Paused",
                                            containerColor = DeepEmeraldCard,
                                            contentColor = ChampagneGold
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
                                fontFamily = QuranArabicFontFamily,
                                fontSize = arabicFontSizeSp.sp,
                                lineHeight = (arabicFontSizeSp * 1.72f).sp,
                                textAlign = TextAlign.End,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (showTranslation) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                                Text(
                                    text = ayah.englishText,
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (savedBookmark != null && savedBookmark.note.isNotBlank()) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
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
        // Deep Emerald & Gold Continue Reading Banner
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
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = DeepEmeraldCard,
                        contentColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(EmeraldGlassButton, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CONTINUE READING",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${lastReadBookmark.surahNumber}. ${lastReadBookmark.surahName} — Ayah ${lastReadBookmark.ayahNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ChampagneGold
                        ) {
                            Text(
                                "Open",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGoldInk,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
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

        if (onPinWidget != null) {
            item(key = "quran_pin_widget_banner") {
                Surface(
                    onClick = onPinWidget,
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_panel_pin_widget_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Qur'an Verse Home Widget",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Pin offline cycling Arabic + English ayahs on your home screen",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Pin",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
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
                        shape = RoundedCornerShape(18.dp),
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
                                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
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
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 21.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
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
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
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
