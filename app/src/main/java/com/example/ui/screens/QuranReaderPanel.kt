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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranAyah
import com.example.data.QuranBookmark
import com.example.data.QuranOfflineSurahStatus
import com.example.data.QuranReciter
import com.example.data.QuranSurahContent
import com.example.data.QuranSurahSummary
import com.example.data.UiState
import com.example.data.formatBytesLabel
import com.example.data.tr
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InfoBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldGlassButton
import com.example.ui.theme.EmeraldMutedText
import com.example.ui.theme.QuranArabicFontFamily

enum class QuranReaderTheme(
    val label: String,
    val cardColor: Color,
    val arabicColor: Color,
    val bodyColor: Color
) {
    IVORY("Ivory", Color(0xFFFFFDF8), Color(0xFF0E2921), Color(0xFF42544D)),
    SEPIA("Sepia", Color(0xFFF6EFE0), Color(0xFF3E2E1A), Color(0xFF5C4B33)),
    NIGHT("Night", Color(0xFF0E261E), Color(0xFFF7E4B2), Color(0xFFD6E4DE))
}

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
    showTransliteration: Boolean = false,
    onToggleTransliteration: () -> Unit = {},
    showInlineFootnotes: Boolean = false,
    onToggleInlineFootnotes: () -> Unit = {},
    readerTheme: QuranReaderTheme = QuranReaderTheme.IVORY,
    onCycleReaderTheme: () -> Unit = {},
    offlineStatusMap: Map<Int, QuranOfflineSurahStatus> = emptyMap(),
    downloadingSurahNumber: Int? = null,
    downloadProgressText: String = "",
    downloadProgressFraction: Float = 0f,
    showOnlyOfflineSurahs: Boolean = false,
    onToggleOnlyOfflineSurahs: () -> Unit = {},
    totalOfflineBytes: Long = 0L,
    onDownloadSurah: (QuranSurahContent) -> Unit = {},
    onDownloadSurahFromList: (QuranSurahSummary) -> Unit = {},
    onDeleteOfflineSurah: (Int) -> Unit = {},
    onOpenTafsir: (surahNumber: Int, surahName: String, ayah: QuranAyah) -> Unit = { _, _, _ -> },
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
                        tr(
                            "Loading Surah with Arabic & Sahih International translation...",
                            "Chargement de la sourate avec le texte arabe et la traduction...",
                            "جاري تحميل السورة بالنص العربي والترجمة..."
                        ),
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
                        Text(tr("All Surahs", "Toutes les sourates", "جميع السور"))
                    }
                    EmptyStateCard(
                        icon = Icons.Rounded.MenuBook,
                        title = tr("Surah unavailable offline", "Sourate indisponible hors ligne", "السورة غير متاحة بدون إنترنت"),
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
                                        contentDescription = tr("Back to Surahs", "Retour aux sourates", "العودة إلى السور"),
                                        tint = Color.White
                                    )
                                }
                                val surahOffline = offlineStatusMap[content.summary.number]
                                InfoBadge(
                                    label = when {
                                        surahOffline?.isFullyOffline == true -> tr("Offline Audio + Tafsir", "Audio + Tafsir hors ligne", "صوت وتفسير بدون إنترنت")
                                        content.isOfflineCached || surahOffline?.hasText == true -> tr("Text Cached Offline", "Texte en cache hors ligne", "النص محفوظ بدون إنترنت")
                                        else -> "Al-Quran Cloud"
                                    },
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
                            val revelationLabel = if (content.summary.revelationType.equals("Meccan", true)) {
                                tr("Meccan", "Mecquoise", "مكية")
                            } else {
                                tr("Medinan", "Médinoise", "مدنية")
                            }
                            Text(
                                text = "$revelationLabel · ${content.summary.numberOfAyahs} ${tr("Ayahs", "versets", "آيات")} · ${selectedReciter.displayName}",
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
                                                isThisSurahActive && audioState.isBuffering -> tr("Buffering...", "Chargement...", "جاري التحميل...")
                                                isThisSurahPlaying -> tr("Pause", "Pause", "إيقاف مؤقت")
                                                isThisSurahActive -> tr("Resume", "Reprendre", "استئناف")
                                                else -> tr("Play Surah", "Lire la sourate", "تشغيل السورة")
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
                                            contentDescription = tr("Toggle translation", "Afficher/masquer la traduction", "تبديل الترجمة"),
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (showTranslation) tr("Mushaf + En", "Mushaf + Trad", "مصحف + ترجمة") else tr("Arabic Focus", "Arabe seul", "العربية فقط"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onToggleTransliteration,
                                    shape = RoundedCornerShape(50),
                                    color = if (showTransliteration) ChampagneGold.copy(alpha = 0.3f) else EmeraldGlassButton,
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("toggle_quran_translit_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.RecordVoiceOver,
                                            contentDescription = tr("Toggle transliteration", "Afficher/masquer la phonétique", "تبديل النطق اللاتيني"),
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (showTransliteration) tr("Translit On", "Phonétique On", "النطق مفعّل") else tr("Translit Off", "Phonétique Off", "النطق متوقف"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onToggleInlineFootnotes,
                                    shape = RoundedCornerShape(50),
                                    color = if (showInlineFootnotes) ChampagneGold.copy(alpha = 0.3f) else EmeraldGlassButton,
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("toggle_quran_footnotes_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.AutoStories,
                                            contentDescription = tr("Toggle footnotes", "Afficher/masquer les notes", "تبديل الحواشي"),
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (showInlineFootnotes) tr("Notes On", "Notes On", "الحواشي مفعّلة") else tr("Notes Off", "Notes Off", "الحواشي متوقفة"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }

                                Surface(
                                    onClick = onCycleReaderTheme,
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldGlassButton,
                                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("cycle_quran_theme_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Palette,
                                            contentDescription = tr("Switch reading theme", "Changer le thème de lecture", "تغيير نمط القراءة"),
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = when (readerTheme) {
                                                QuranReaderTheme.IVORY -> tr("Ivory", "Ivoire", "عاجي")
                                                QuranReaderTheme.SEPIA -> tr("Sepia", "Sépia", "دافئ")
                                                QuranReaderTheme.NIGHT -> tr("Night", "Nuit", "ليلي")
                                            },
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
                                                contentDescription = tr("Smaller Arabic text", "Texte arabe plus petit", "تصغير الخط العربي"),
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
                                                contentDescription = tr("Larger Arabic text", "Texte arabe plus grand", "تكبير الخط العربي"),
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Offline Surah + Audio + Tafsir Download Bar
                            val offlineStatus = offlineStatusMap[content.summary.number]
                            val isDownloadingThis = downloadingSurahNumber == content.summary.number
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = EmeraldGlassButton,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (offlineStatus?.isFullyOffline == true) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                                                contentDescription = null,
                                                tint = ChampagneGold,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = when {
                                                        isDownloadingThis -> tr("Downloading for offline...", "Téléchargement hors ligne...", "جاري التنزيل للاستخدام بدون إنترنت...")
                                                        offlineStatus?.isFullyOffline == true -> tr("Ready Offline (${selectedReciter.shortName})", "Prêt hors ligne (${selectedReciter.shortName})", "جاهز بدون إنترنت (${selectedReciter.shortName})")
                                                        else -> tr("Download Surah, Tafsir & Audio", "Télécharger sourate, Tafsir et audio", "تنزيل السورة والتفسير والصوت")
                                                    },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = when {
                                                        isDownloadingThis -> downloadProgressText
                                                        offlineStatus != null && offlineStatus.sizeBytes > 0L ->
                                                            "${offlineStatus.downloadedAyahs}/${content.summary.numberOfAyahs} ${tr("ayahs audio", "versets audio", "آيات صوتية")} · ${formatBytesLabel(offlineStatus.sizeBytes)}"
                                                        else -> tr(
                                                            "Read, listen & inspect Ibn Kathir Tafsir with no internet",
                                                            "Lisez, écoutez et consultez le Tafsir Ibn Kathir sans internet",
                                                            "اقرأ واستمع وتصفح تفسير ابن كثير بدون إنترنت"
                                                        )
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldMutedText
                                                )
                                            }
                                        }
                                        if (isDownloadingThis) {
                                            CircularProgressIndicator(
                                                progress = { downloadProgressFraction.coerceAtLeast(0.05f) },
                                                modifier = Modifier.size(22.dp),
                                                strokeWidth = 2.5.dp,
                                                color = ChampagneGold
                                            )
                                        } else if (offlineStatus?.isFullyOffline == true) {
                                            IconButton(
                                                onClick = { onDeleteOfflineSurah(content.summary.number) },
                                                modifier = Modifier.testTag("delete_offline_surah_button")
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = tr("Remove offline download", "Supprimer le téléchargement hors ligne", "حذف التنزيل بدون إنترنت"),
                                                    tint = EmeraldMutedText
                                                )
                                            }
                                        } else {
                                            Surface(
                                                onClick = { onDownloadSurah(content) },
                                                shape = RoundedCornerShape(50),
                                                color = ChampagneGold,
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("download_surah_offline_button")
                                            ) {
                                                Text(
                                                    text = tr("Save", "Enregistrer", "حفظ"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = ChampagneGoldInk,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (isDownloadingThis) {
                                        LinearProgressIndicator(
                                            progress = { downloadProgressFraction.coerceAtLeast(0.05f) },
                                            color = ChampagneGold,
                                            trackColor = Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier.fillMaxWidth()
                                        )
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

                // Ornate Bismillah Header Banner (shown for every Surah except Al-Fatihah #1 & At-Tawbah #9)
                if (content.summary.number != 1 && content.summary.number != 9) {
                    item(key = "quran_bismillah_banner") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = readerTheme.cardColor,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 28.sp,
                                lineHeight = 46.sp,
                                color = if (readerTheme == QuranReaderTheme.NIGHT) ChampagneGold else DeepEmeraldCard,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp, horizontal = 14.dp)
                            )
                        }
                    }
                }

                // [4..] Parchment Ayah Cards with Amiri Script
                items(content.ayahs, key = { it.globalNumber }) { ayah ->
                    val savedBookmark = bookmarkLookup["${content.summary.number}_${ayah.numberInSurah}"]
                    val isBookmarked = savedBookmark != null
                    val isCurrentAyah = audioState.currentAyah?.globalNumber == ayah.globalNumber
                    val isPlaying = isCurrentAyah && audioState.isPlaying
                    val isBuffering = isCurrentAyah && audioState.isBuffering

                    val containerColor = when {
                        isCurrentAyah -> if (readerTheme == QuranReaderTheme.NIGHT) Color(0xFF163D30) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        isBookmarked -> if (readerTheme == QuranReaderTheme.NIGHT) Color(0xFF1E3727) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f)
                        else -> readerTheme.cardColor
                    }
                    val borderColor = when {
                        isCurrentAyah -> ChampagneGold
                        isBookmarked -> MaterialTheme.colorScheme.secondary
                        readerTheme == QuranReaderTheme.NIGHT -> ChampagneGold.copy(alpha = 0.25f)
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
                                            label = if (isBuffering) tr("Loading", "Chargement", "تحميل") else if (isPlaying) tr("Playing", "Lecture", "يعمل") else tr("Paused", "En pause", "متوقف"),
                                            containerColor = DeepEmeraldCard,
                                            contentColor = ChampagneGold
                                        )
                                    } else if (isBookmarked) {
                                        InfoBadge(
                                            label = tr("Saved", "Enregistré", "محفوظ"),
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
                                                contentDescription = tr("Pause ayah recitation", "Mettre en pause le verset", "إيقاف تلاوة الآية مؤقتاً"),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            else -> Icon(
                                                imageVector = Icons.Rounded.PlayArrow,
                                                contentDescription = tr("Play ayah recitation", "Lire le verset", "تشغيل تلاوة الآية"),
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            onOpenTafsir(
                                                content.summary.number,
                                                content.summary.englishName,
                                                ayah
                                            )
                                        },
                                        modifier = Modifier.testTag("tafsir_ayah_${ayah.globalNumber}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoStories,
                                            contentDescription = tr("Open Tafsir & footnotes", "Ouvrir le Tafsir et les notes", "فتح التفسير والحواشي"),
                                            tint = if (readerTheme == QuranReaderTheme.NIGHT) ChampagneGold else MaterialTheme.colorScheme.primary
                                        )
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
                                            contentDescription = if (isBookmarked) tr("Edit or remove bookmark", "Modifier ou supprimer le signet", "تعديل أو حذف العلامة المرجعية") else tr("Bookmark ayah", "Marquer ce verset", "إضافة علامة مرجعية للآية"),
                                            tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Text(
                                text = ayah.arabicText,
                                fontFamily = QuranArabicFontFamily,
                                fontSize = arabicFontSizeSp.sp,
                                lineHeight = (arabicFontSizeSp * 1.75f).sp,
                                textAlign = TextAlign.End,
                                color = readerTheme.arabicColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onOpenTafsir(
                                            content.summary.number,
                                            content.summary.englishName,
                                            ayah
                                        )
                                    }
                            )
                            if (showTransliteration && ayah.transliteration.isNotBlank()) {
                                Text(
                                    text = ayah.transliteration,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontStyle = FontStyle.Italic,
                                        lineHeight = 20.sp
                                    ),
                                    color = if (readerTheme == QuranReaderTheme.NIGHT) ChampagneGold.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary
                                )
                            }
                            if (showTranslation) {
                                HorizontalDivider(color = if (readerTheme == QuranReaderTheme.NIGHT) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                                Text(
                                    text = ayah.englishText,
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = readerTheme.bodyColor
                                )
                            }
                            if (showInlineFootnotes && ayah.footnoteText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (readerTheme == QuranReaderTheme.NIGHT) Color(0xFF1A3A2E) else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${tr("Note", "Note", "ملاحظة")}: ${ayah.footnoteText}",
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                        color = if (readerTheme == QuranReaderTheme.NIGHT) EmeraldMutedText else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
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
                                text = tr("CONTINUE READING", "CONTINUER LA LECTURE", "متابعة القراءة"),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${lastReadBookmark.surahNumber}. ${lastReadBookmark.surahName} — ${tr("Ayah", "Verset", "آية")} ${lastReadBookmark.ayahNumber}",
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
                                tr("Open", "Ouvrir", "فتح"),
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
                                text = tr("Daily Qur'an Verse Home Widget", "Widget verset du Coran quotidien", "ويدجت الآية اليومية للشاشة الرئيسية"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = tr("Pin offline cycling Arabic + English ayahs on your home screen", "Épinglez des versets arabe + traduction hors ligne sur l'écran d'accueil", "ثبّت آيات قرآنية متجددة بدون إنترنت على شاشتك الرئيسية"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = tr("Pin", "Épingler", "تثبيت"),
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
                            text = tr("Saved Ayah Bookmarks (${savedBookmarks.size})", "Signets de versets enregistrés (${savedBookmarks.size})", "العلامات المرجعية المحفوظة (${savedBookmarks.size})"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = tr("Tap any ayah to jump straight there", "Appuyez sur un verset pour y accéder directement", "اضغط على أي آية للانتقال إليها مباشرة"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (savedBookmarks.size > 3) {
                        TextButton(
                            onClick = onToggleShowAllBookmarks,
                            modifier = Modifier.testTag("toggle_all_bookmarks_button")
                        ) {
                            Text(if (showAllBookmarks) tr("Show less", "Voir moins", "عرض أقل") else tr("View all", "Voir tout", "عرض الكل"))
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
                            Icon(Icons.Rounded.Close, contentDescription = tr("Clear search", "Effacer la recherche", "مسح البحث"))
                        }
                    }
                } else null,
                placeholder = { Text(tr("Search 114 Surahs (e.g. Fatiha, Kahf, 36)...", "Rechercher 114 sourates (ex. Fatiha, Kahf, 36)...", "ابحث في 114 سورة (مثال: الفاتحة، الكهف، 36)...")) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input")
            )
        }

        // Offline Filter & Storage Chip
        item(key = "quran_offline_filter_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = showOnlyOfflineSurahs,
                    onClick = onToggleOnlyOfflineSurahs,
                    leadingIcon = {
                        Icon(Icons.Rounded.OfflinePin, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = {
                        Text(if (showOnlyOfflineSurahs) tr("Showing Offline Only", "Hors ligne uniquement", "المحفوظة فقط") else tr("Offline Library", "Bibliothèque hors ligne", "المكتبة دون إنترنت"))
                    },
                    modifier = Modifier.testTag("quran_offline_filter_chip")
                )
                if (totalOfflineBytes > 0L) {
                    Text(
                        text = "${formatBytesLabel(totalOfflineBytes)} ${tr("saved", "enregistrés", "محفوظ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        when (surahListState) {
            is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
            is UiState.Error -> item {
                EmptyStateCard(
                    icon = Icons.Rounded.MenuBook,
                    title = tr("Could not load Surahs", "Impossible de charger les sourates", "تعذر تحميل السور"),
                    message = surahListState.message
                )
            }
            is UiState.Success -> {
                val q = searchQuery.trim().lowercase()
                val filtered = surahListState.data.filter { surah ->
                    val matchesQuery = q.isEmpty() ||
                        surah.englishName.lowercase().contains(q) ||
                        surah.englishTranslation.lowercase().contains(q) ||
                        surah.number.toString() == q
                    val status = offlineStatusMap[surah.number]
                    val matchesOffline = !showOnlyOfflineSurahs || status?.hasText == true || status?.downloadedAyahs ?: 0 > 0
                    matchesQuery && matchesOffline
                }
                items(filtered, key = { it.number }) { surah ->
                    val savedInSurah = savedBookmarks.count { it.surahNumber == surah.number.toLong() }
                    val surahOffline = offlineStatusMap[surah.number]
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
                                            contentDescription = tr("$savedInSurah saved bookmarks", "$savedInSurah signets enregistrés", "$savedInSurah علامات مرجعية محفوظة"),
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    if (surahOffline?.isFullyOffline == true) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = tr("Available offline with audio", "Disponible hors ligne avec audio", "متاح بدون إنترنت مع الصوت"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    } else if (surahOffline?.hasText == true) {
                                        Icon(
                                            Icons.Rounded.OfflinePin,
                                            contentDescription = tr("Text cached offline", "Texte en cache hors ligne", "النص محفوظ بدون إنترنت"),
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${surah.englishTranslation} · ${surah.numberOfAyahs} ${tr("ayahs", "versets", "آيات")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = surah.arabicName,
                                fontFamily = QuranArabicFontFamily,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            val isDownloadingRow = downloadingSurahNumber == surah.number
                            if (isDownloadingRow) {
                                CircularProgressIndicator(
                                    progress = { downloadProgressFraction.coerceAtLeast(0.05f) },
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else if (surahOffline?.isFullyOffline != true) {
                                IconButton(
                                    onClick = { onDownloadSurahFromList(surah) },
                                    enabled = downloadingSurahNumber == null,
                                    modifier = Modifier.testTag("download_surah_row_${surah.number}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = tr("Download ${surah.englishName} offline", "Télécharger ${surah.englishName} hors ligne", "تنزيل سورة ${surah.arabicName} بدون إنترنت"),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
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
                text = "${tr("Reciter", "Récitateur", "القارئ")} · ${selectedReciter.style}",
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
                    text = "${bookmark.surahNumber}. ${bookmark.surahName} · ${tr("Ayah", "Verset", "آية")} ${bookmark.ayahNumber}",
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
                        text = "${tr("Saved", "Enregistré", "تم الحفظ")} ${bookmark.updatedLabel}",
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
                    contentDescription = tr("Remove bookmark for ${bookmark.surahName} Ayah ${bookmark.ayahNumber}", "Supprimer le signet pour ${bookmark.surahName} verset ${bookmark.ayahNumber}", "حذف العلامة المرجعية لـ ${bookmark.surahName} آية ${bookmark.ayahNumber}"),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
