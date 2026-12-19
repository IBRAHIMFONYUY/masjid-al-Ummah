package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AdhanAudioManager
import com.example.data.AdhanPlaybackService
import com.example.data.AdhanReciter
import com.example.data.formatBytesLabel
import com.example.data.tr
import kotlinx.coroutines.launch

@Composable
fun AdhanAudioSettingsPanel(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val manager = remember(context) { AdhanAudioManager(context) }

    var selectedReciter by remember { mutableStateOf(AdhanReciter.MAKKAH) }
    var audioEnabled by remember { mutableStateOf(true) }
    var isPreviewing by remember { mutableStateOf(false) }
    var downloadingId by remember { mutableStateOf<String?>(null) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    val downloadedSizes = remember { mutableStateMapOf<String, Long>() }

    fun refreshDownloaded() {
        AdhanReciter.entries.forEach { reciter ->
            downloadedSizes[reciter.id] = manager.downloadedSizeBytes(reciter)
        }
    }

    LaunchedEffect(Unit) {
        selectedReciter = manager.getSelectedReciter()
        audioEnabled = manager.isAdhanAudioEnabled()
        refreshDownloaded()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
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
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = tr("Call Full Adhan Audio at Prayer Time", "Appeler l'Adhan complet à l'heure de prière", "تشغيل الأذان الكامل عند دخول وقت الصلاة"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = tr("Plays offline once downloaded · Tap Stop to silence", "Fonctionne hors ligne une fois téléchargé · Touchez Arrêter", "يعمل دون إنترنت بعد التحميل · اضغط إيقاف للصمت"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = audioEnabled,
                onCheckedChange = { enabled ->
                    audioEnabled = enabled
                    scope.launch { manager.setAdhanAudioEnabled(enabled) }
                },
                modifier = Modifier.testTag("adhan_audio_enabled_switch")
            )
        }

        AdhanReciter.entries.forEach { reciter ->
            val isSelected = selectedReciter == reciter
            val sizeBytes = downloadedSizes[reciter.id] ?: 0L
            val isDownloaded = sizeBytes > 16_000L
            val isDownloadingThis = downloadingId == reciter.id

            Surface(
                onClick = {
                    selectedReciter = reciter
                    scope.launch { manager.setSelectedReciter(reciter) }
                },
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("adhan_reciter_card_${reciter.id}")
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                selectedReciter = reciter
                                scope.launch { manager.setSelectedReciter(reciter) }
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reciter.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isDownloaded) {
                                    "${reciter.originLabel} · Offline (${formatBytesLabel(sizeBytes)})"
                                } else {
                                    "${reciter.originLabel} · ${reciter.durationLabel}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDownloaded) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        if (isDownloadingThis) {
                            CircularProgressIndicator(
                                progress = { downloadProgress.coerceAtLeast(0.05f) },
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else if (isDownloaded) {
                            val removedMsg = tr("Removed offline Adhan", "Adhan hors ligne supprimé", "تم حذف الأذان المحفوظ")
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = tr("Downloaded offline", "Téléchargé hors ligne", "محمل دون إنترنت"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            IconButton(
                                onClick = {
                                    manager.deleteDownloaded(reciter)
                                    refreshDownloaded()
                                    Toast.makeText(context, removedMsg, Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("adhan_delete_${reciter.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = tr("Delete downloaded Adhan", "Supprimer l'Adhan", "حذف الأذان"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            val savedMsg = tr(
                                "${reciter.displayName} saved for offline Adhan",
                                "${reciter.displayName} enregistré hors ligne",
                                "تم حفظ ${reciter.displayName} للعمل دون إنترنت"
                            )
                            val failMsg = tr(
                                "Download failed: check internet connection",
                                "Échec du téléchargement : vérifiez la connexion",
                                "فشل التحميل: تحقق من الاتصال بالإنترنت"
                            )
                            IconButton(
                                onClick = {
                                    downloadingId = reciter.id
                                    downloadProgress = 0f
                                    scope.launch {
                                        val res = manager.downloadAdhan(reciter) { p ->
                                            downloadProgress = p
                                        }
                                        downloadingId = null
                                        refreshDownloaded()
                                        if (res.isSuccess) {
                                            selectedReciter = reciter
                                            manager.setSelectedReciter(reciter)
                                            Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, failMsg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                enabled = downloadingId == null,
                                modifier = Modifier.testTag("adhan_download_${reciter.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = tr("Download Adhan for offline use", "Télécharger l'Adhan", "تحميل الأذان دون إنترنت"),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (isDownloadingThis) {
                        LinearProgressIndicator(
                            progress = { downloadProgress.coerceAtLeast(0.05f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val previewLabel = tr("Preview", "Aperçu", "معاينة")
            FilledTonalButton(
                onClick = {
                    if (isPreviewing) {
                        AdhanPlaybackService.stopAdhan(context)
                        isPreviewing = false
                    } else {
                        AdhanPlaybackService.startAdhan(
                            context = context,
                            prayerName = selectedReciter.displayName,
                            prayerTime = previewLabel,
                            isPreview = true
                        )
                        isPreviewing = true
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("adhan_preview_button")
            ) {
                Icon(
                    imageVector = if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (isPreviewing) tr("Stop Adhan", "Arrêter l'Adhan", "إيقاف الأذان")
                    else tr("Test Selected Adhan", "Tester l'Adhan choisi", "تجربة الأذان المختار")
                )
            }

            TextButton(
                onClick = {
                    AdhanPlaybackService.stopAdhan(context)
                    isPreviewing = false
                },
                modifier = Modifier.testTag("adhan_stop_button")
            ) {
                Text(tr("Silence", "Silence", "صمت"))
            }
        }
    }
}
