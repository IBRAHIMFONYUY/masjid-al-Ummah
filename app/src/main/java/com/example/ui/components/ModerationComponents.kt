package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FeedPost
import com.example.data.LiveNisabQuote
import com.example.data.PaymentSettings
import com.example.data.PostReportReason
import com.example.data.tr

/**
 * Reusable overflow menu for Admin content lifecycle management:
 * Edit, Pin/Unpin, Close/Reopen, Archive/Restore, and Delete.
 */
@Composable
fun AdminLifecycleMenu(
    tagPrefix: String,
    isPinned: Boolean? = null,
    status: String = "ACTIVE",
    supportsCloseToggle: Boolean = false,
    canDelete: Boolean = true,
    onEdit: () -> Unit,
    onTogglePin: (() -> Unit)? = null,
    onToggleClose: (() -> Unit)? = null,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isArchived = status == "ARCHIVED"
    val isClosed = status == "CLOSED"

    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag("${tagPrefix}_menu_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = tr("Manage item", "Gérer l'élément", "إدارة العنصر"),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(tr("Edit", "Modifier", "تعديل")) },
                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                onClick = {
                    expanded = false
                    onEdit()
                },
                modifier = Modifier.testTag("${tagPrefix}_edit_option")
            )
            if (isPinned != null && onTogglePin != null) {
                DropdownMenuItem(
                    text = { Text(if (isPinned) tr("Unpin from top", "Désépingler", "إلغاء التثبيت") else tr("Pin to top", "Épingler en haut", "تثبيت في الأعلى")) },
                    leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
                    onClick = {
                        expanded = false
                        onTogglePin()
                    },
                    modifier = Modifier.testTag("${tagPrefix}_pin_option")
                )
            }
            if (supportsCloseToggle && !isArchived && onToggleClose != null) {
                DropdownMenuItem(
                    text = { Text(if (isClosed) tr("Reopen", "Rouvrir", "إعادة فتح") else tr("Close", "Clôturer", "إغلاق")) },
                    leadingIcon = {
                        Icon(
                            if (isClosed) Icons.Rounded.LockOpen else Icons.Rounded.Close,
                            contentDescription = null
                        )
                    },
                    onClick = {
                        expanded = false
                        onToggleClose()
                    },
                    modifier = Modifier.testTag("${tagPrefix}_close_option")
                )
            }
            DropdownMenuItem(
                text = { Text(if (isArchived) tr("Restore to live", "Restaurer", "استعادة") else tr("Archive", "Archiver", "أرشفة")) },
                leadingIcon = {
                    Icon(
                        if (isArchived) Icons.Rounded.RestoreFromTrash else Icons.Rounded.Archive,
                        contentDescription = null
                    )
                },
                onClick = {
                    expanded = false
                    onToggleArchive()
                },
                modifier = Modifier.testTag("${tagPrefix}_archive_option")
            )
            if (canDelete) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(tr("Delete permanently", "Supprimer définitivement", "حذف نهائياً"), color = MaterialTheme.colorScheme.error) },
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        expanded = false
                        onDelete()
                    },
                    modifier = Modifier.testTag("${tagPrefix}_delete_option")
                )
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    confirmLabel: String = tr("Delete", "Supprimer", "حذف"),
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
        }
    )
}

@Composable
fun ReportFeedPostDialog(
    post: FeedPost,
    onDismiss: () -> Unit,
    onSubmit: (PostReportReason, String) -> Unit
) {
    var selectedReason by remember { mutableStateOf(PostReportReason.INAPPROPRIATE) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = { Text(tr("Report Community Post", "Signaler la publication", "الإبلاغ عن المنشور"), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = post.authorName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = post.title.ifBlank { post.content },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Text(
                    text = tr("Select reason", "Choisir le motif", "اختر السبب"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PostReportReason.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { reason ->
                                FilterChip(
                                    selected = selectedReason == reason,
                                    onClick = { selectedReason = reason },
                                    label = { Text(localizedReportReason(reason), maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { if (it.length <= 500) details = it },
                    label = { Text(tr("Additional details (optional)", "Détails supplémentaires (optionnel)", "تفاصيل إضافية (اختياري)")) },
                    placeholder = { Text(tr("Help mosque leadership understand the concern...", "Aidez la direction de la mosquée à comprendre le problème...", "ساعد إدارة المسجد على فهم المشكلة...")) },
                    supportingText = { Text(tr("${details.length}/500 · Only visible to admins", "${details.length}/500 · Visible uniquement par les admins", "${details.length}/500 · مرئي للمشرفين فقط")) },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_post_details_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedReason, details.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("submit_post_report_button")
            ) {
                Text(tr("Submit Report", "Envoyer le signalement", "إرسال البلاغ"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
        }
    )
}

@Composable
fun UpdateNisabDialog(
    settings: PaymentSettings,
    liveQuote: LiveNisabQuote?,
    isFetching: Boolean,
    fetchError: String?,
    onFetchLive: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (amount: Long, standard: String, updatedLabel: String) -> Unit
) {
    val currency = settings.currencyCode.ifBlank { "XAF" }
    val sym = currencyDisplaySymbol(currency)
    var amountText by remember(settings.nisabAmount) { mutableStateOf(settings.nisabAmount.toString()) }
    var standard by remember(settings.nisabStandard) {
        mutableStateOf(settings.nisabStandard.ifBlank { "MANUAL" })
    }
    var updatedLabel by remember(settings.nisabUpdatedLabel) {
        mutableStateOf(settings.nisabUpdatedLabel)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Scale,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text(tr("Update Nisab Benchmark", "Mettre à jour le seuil du Nisab", "تحديث نصاب الزكاة"), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tr(
                        "Set the live Zakat al-Mal threshold shown to members in Baitul Mal ($currency).",
                        "Définissez le seuil Zakat al-Mal en direct affiché aux membres dans Baitul Mal ($currency).",
                        "حدد قيمة نصاب الزكاة المعروضة مباشرة للأعضاء في بيت المال ($currency)."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FilledTonalButton(
                    onClick = { onFetchLive(currency) },
                    enabled = !isFetching,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fetch_live_nisab_button")
                ) {
                    if (isFetching) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(if (isFetching) tr("Fetching live spot rates...", "Récupération des cours en direct...", "جاري جلب الأسعار المباشرة...") else tr("Pull Live Gold & Silver Rates", "Charger les cours or & argent en direct", "جلب أسعار الذهب والفضة المباشرة"))
                }

                if (fetchError != null) {
                    Text(
                        text = fetchError,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (liveQuote != null) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = liveQuote.sourceLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        amountText = liveQuote.goldNisabAmount.toString()
                                        standard = "GOLD"
                                        updatedLabel = "Live Gold (85g)"
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("apply_gold_nisab_button")
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(tr("Gold · 85g", "Or · 85 g", "ذهب · 85 جم"), style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            formatMoney(liveQuote.goldNisabAmount.toDouble(), currency),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        amountText = liveQuote.silverNisabAmount.toString()
                                        standard = "SILVER"
                                        updatedLabel = "Live Silver (595g)"
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("apply_silver_nisab_button")
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(tr("Silver · 595g", "Argent · 595 g", "فضة · 595 جم"), style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            formatMoney(liveQuote.silverNisabAmount.toDouble(), currency),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text(
                    text = tr("Benchmark standard", "Référence du seuil", "معيار النصاب"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "GOLD" to tr("Gold (85g)", "Or (85 g)", "ذهب (85 جم)"),
                        "SILVER" to tr("Silver (595g)", "Argent (595 g)", "فضة (595 جم)"),
                        "MANUAL" to tr("Manual", "Manuel", "يدوي")
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = standard == key,
                            onClick = { standard = key },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it.filter(Char::isDigit)
                        if (standard != "GOLD" && standard != "SILVER") updatedLabel = "Manual"
                    },
                    label = { Text(tr("Nisab Amount ($sym)", "Montant du Nisab ($sym)", "مقدار النصاب ($sym)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nisab_amount_input")
                )
            }
        },
        confirmButton = {
            val amount = amountText.toLongOrNull() ?: 0L
            Button(
                onClick = {
                    val label = updatedLabel.ifBlank {
                        when (standard) {
                            "GOLD" -> "Gold (85g)"
                            "SILVER" -> "Silver (595g)"
                            else -> "Manual"
                        }
                    }
                    onSave(amount, standard, label)
                },
                enabled = amount >= 100L,
                modifier = Modifier.testTag("save_nisab_benchmark_button")
            ) {
                Text(tr("Save Live", "Enregistrer", "حفظ مباشر"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
        }
    )
}

@Composable
private fun localizedReportReason(reason: PostReportReason): String = when (reason) {
    PostReportReason.INAPPROPRIATE -> tr("Inappropriate", "Inapproprié", "غير لائق")
    PostReportReason.SPAM -> tr("Spam", "Indésirable", "مزعج")
    PostReportReason.MISINFORMATION -> tr("Misinfo", "Désinformation", "معلومات مغلوطة")
    PostReportReason.HARASSMENT -> tr("Harassment", "Harcèlement", "مضايقة")
    PostReportReason.OFF_TOPIC -> tr("Off-topic", "Hors sujet", "خارج الموضوع")
    PostReportReason.OTHER -> tr("Other", "Autre", "أخرى")
}
