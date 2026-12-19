package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranApiService
import com.example.data.QuranAyah
import com.example.data.QuranAyahTafsir
import com.example.data.tr
import com.example.ui.components.InfoBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldMutedText
import com.example.ui.theme.QuranArabicFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranTafsirSheet(
    surahNumber: Int,
    surahName: String,
    ayah: QuranAyah,
    allAyahs: List<QuranAyah> = listOf(ayah),
    isBookmarked: Boolean,
    quranApiService: QuranApiService,
    onSelectAyah: (QuranAyah) -> Unit = {},
    onPlayAyah: (QuranAyah) -> Unit,
    onBookmarkClick: (QuranAyah) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentIndex = allAyahs.indexOfFirst { it.globalNumber == ayah.globalNumber }
    val canPrev = currentIndex > 0
    val canNext = currentIndex in 0 until allAyahs.lastIndex

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Tafsir, 1 = Notes, 2 = Study
    var tafsir by remember(surahNumber, ayah.numberInSurah) {
        mutableStateOf(
            if (ayah.tafsirText.isNotBlank()) {
                QuranAyahTafsir(
                    surahNumber = surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    tafsirText = ayah.tafsirText,
                    footnoteText = ayah.footnoteText,
                    sourceLabel = "Tafsir Ibn Kathir (Abridged)",
                    isCachedOffline = true
                )
            } else {
                null
            }
        )
    }
    var isLoading by remember(surahNumber, ayah.numberInSurah) { mutableStateOf(tafsir == null) }

    LaunchedEffect(surahNumber, ayah.numberInSurah) {
        if (tafsir == null) {
            isLoading = true
            tafsir = quranApiService.fetchAyahTafsir(
                surahNumber = surahNumber,
                ayahNumber = ayah.numberInSurah,
                fallbackFootnote = ayah.footnoteText
            )
            isLoading = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Prev/Next Ayah navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            text = tr("Tafsir & Explanations", "Tafsir & Explications", "التفسير والشرح"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(
                                "Surah $surahNumber · $surahName · Ayah ${ayah.numberInSurah}",
                                "Sourate $surahNumber · $surahName · Verset ${ayah.numberInSurah}",
                                "سورة $surahNumber · $surahName · الآية ${ayah.numberInSurah}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (allAyahs.size > 1) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (canPrev) onSelectAyah(allAyahs[currentIndex - 1]) },
                            enabled = canPrev,
                            modifier = Modifier.testTag("tafsir_prev_ayah")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous ayah")
                        }
                        IconButton(
                            onClick = { if (canNext) onSelectAyah(allAyahs[currentIndex + 1]) },
                            enabled = canNext,
                            modifier = Modifier.testTag("tafsir_next_ayah")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Next ayah")
                        }
                    }
                }
            }

            // Deep Emerald Ayah Banner
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DeepEmeraldCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InfoBadge(
                            label = tr("Ayah ${ayah.numberInSurah}", "Verset ${ayah.numberInSurah}", "آية ${ayah.numberInSurah}"),
                            containerColor = ChampagneGold,
                            contentColor = ChampagneGoldInk
                        )
                        if (tafsir?.isCachedOffline == true) {
                            InfoBadge(
                                label = tr("Offline Ready", "Hors ligne", "متاح دون إنترنت"),
                                containerColor = Color(0x33E4C578),
                                contentColor = ChampagneGold
                            )
                        }
                    }
                    Text(
                        text = ayah.arabicText,
                        fontFamily = QuranArabicFontFamily,
                        fontSize = 26.sp,
                        lineHeight = 44.sp,
                        color = ChampagneGold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (ayah.transliteration.isNotBlank()) {
                        Text(
                            text = ayah.transliteration,
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = EmeraldMutedText
                        )
                    }
                    HorizontalDivider(color = ChampagneGold.copy(alpha = 0.25f))
                    Text(
                        text = ayah.englishText,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = Color.White
                    )
                }
            }

            // Quick Actions Strip (Recite / Bookmark / Copy / Share)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalButton(
                    onClick = { onPlayAyah(ayah) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tafsir_play_ayah_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(tr("Recite", "Réciter", "تلاوة"), maxLines = 1)
                }
                FilledTonalButton(
                    onClick = { onBookmarkClick(ayah) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tafsir_bookmark_button")
                ) {
                    Icon(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        if (isBookmarked) tr("Saved", "Enregistré", "محفوظ")
                        else tr("Save", "Sauver", "حفظ"),
                        maxLines = 1
                    )
                }
                val copiedMsg = tr("Ayah copied", "Verset copié", "تم نسخ الآية")
                FilledTonalButton(
                    onClick = {
                        val text = buildString {
                            append("${ayah.arabicText}\n")
                            if (ayah.transliteration.isNotBlank()) append("${ayah.transliteration}\n")
                            append("\"${ayah.englishText}\"\n— $surahName ($surahNumber:${ayah.numberInSurah})")
                        }
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cb?.setPrimaryClip(ClipData.newPlainText("Quran Ayah", text))
                        Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("tafsir_copy_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = tr("Copy ayah", "Copier le verset", "نسخ الآية"), modifier = Modifier.size(16.dp))
                }
                val shareTitle = tr("Share Ayah", "Partager le verset", "مشاركة الآية")
                FilledTonalButton(
                    onClick = {
                        val shareText = buildString {
                            append("${ayah.arabicText}\n\n")
                            if (ayah.transliteration.isNotBlank()) append("${ayah.transliteration}\n\n")
                            append("\"${ayah.englishText}\"\n")
                            append("— Surah $surahName ($surahNumber:${ayah.numberInSurah})")
                            val note = tafsir?.footnoteText.orEmpty().ifBlank { ayah.footnoteText }
                            if (note.isNotBlank()) append("\n\nExplanation: $note")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching { context.startActivity(Intent.createChooser(intent, shareTitle)) }
                    },
                    modifier = Modifier.testTag("tafsir_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = shareTitle, modifier = Modifier.size(16.dp))
                }
            }

            // 3-Tab Switcher: Tafsir | Footnotes | Study
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                ) { Text(tr("Tafsir", "Tafsir", "التفسير"), maxLines = 1) }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                ) { Text(tr("Notes", "Notes", "حواشي"), maxLines = 1) }
                SegmentedButton(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                ) { Text(tr("Study", "Étude", "دراسة"), maxLines = 1) }
            }

            when (selectedTab) {
                0 -> {
                    val loadedTafsir = tafsir?.tafsirText
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = tafsir?.sourceLabel ?: tr("Tafsir Ibn Kathir (Abridged)", "Tafsir Ibn Kathir (Abrégé)", "تفسير ابن كثير (مختصر)"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            when {
                                isLoading -> {
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                    Text(
                                        text = tr(
                                            "Loading authentic Tafsir explanation & caching offline...",
                                            "Chargement du Tafsir et mise en cache hors ligne...",
                                            "جارٍ تحميل التفسير وحفظه للعمل دون إنترنت..."
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                !loadedTafsir.isNullOrBlank() -> {
                                    Text(
                                        text = loadedTafsir,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                else -> {
                                    Text(
                                        text = tr(
                                            "Detailed Tafsir for this ayah isn't cached offline yet. Connect to the internet or tap Save on the Surah header to download text, transliteration, footnotes, Tafsir, and audio together.",
                                            "Le Tafsir de ce verset n'est pas encore en cache hors ligne. Connectez-vous ou touchez Sauver en haut de la sourate.",
                                            "تفسير هذه الآية غير محفوظ دون إنترنت بعد. اتصل بالإنترنت أو اضغط حفظ في أعلى السورة لتحميل النص والتفسير والصوت معاً."
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val footnote = tafsir?.footnoteText.orEmpty().ifBlank { ayah.footnoteText }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = tr(
                                    "EXPLANATORY FOOTNOTE (MUHAMMAD ASAD)",
                                    "NOTE EXPLICATIVE (MUHAMMAD ASAD)",
                                    "حاشية تفسيرية (محمد أسد)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = footnote.ifBlank {
                                    tr(
                                        "No alternate explanatory footnote recorded for this ayah — check the Tafsir tab for classical commentary.",
                                        "Aucune note explicative enregistrée pour ce verset — consultez l'onglet Tafsir.",
                                        "لا توجد حاشية إضافية مسجلة لهذه الآية — راجع تبويب التفسير."
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = tr("Quick Reading & Reference Guide", "Guide rapide de lecture & référence", "دليل القراءة والمرجع السريع"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = tr(
                                    "Reference: Surah $surahNumber ($surahName), Ayah ${ayah.numberInSurah} · Global Ayah #${ayah.globalNumber}",
                                    "Référence : Sourate $surahNumber ($surahName), Verset ${ayah.numberInSurah} · Global #${ayah.globalNumber}",
                                    "المرجع: سورة $surahNumber ($surahName)، الآية ${ayah.numberInSurah} · رقم الآية #${ayah.globalNumber}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (ayah.transliteration.isNotBlank()) {
                                Text(
                                    text = tr(
                                        "Pronunciation: ${ayah.transliteration}",
                                        "Prononciation : ${ayah.transliteration}",
                                        "النطق: ${ayah.transliteration}"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = tr(
                                    "Tip: Tap Recite to hear this verse, or Save to add a personal reflection note synced across your devices.",
                                    "Astuce : Touchez Réciter pour écouter ce verset, ou Sauver pour ajouter une note personnelle.",
                                    "معلومة: اضغط تلاوة للاستماع إلى الآية أو حفظ لإضافة ملاحظة تدبر متزامنة."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
