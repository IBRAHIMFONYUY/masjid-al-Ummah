package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicySheet(
    onOpenDeleteAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Policy,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Privacy Policy & Data Safety", "Confidentialité & Données", "سياسة الخصوصية وأمان البيانات"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.masjid_full_name),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_privacy_policy_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = tr("Close", "Fermer", "إغلاق")
                    )
                }
            }

            PolicySectionCard(
                icon = Icons.Rounded.Security,
                title = tr(
                    "1. Account & Community Information",
                    "1. Compte et informations communautaires",
                    "١. بيانات الحساب والمجتمع"
                ),
                body = tr(
                    "We use Google Sign-In solely to authenticate your membership, protect private Imam counseling requests, sync your Qur'an bookmarks, Ramadan fasting logs, Academy XP, and verify Baitul Mal contributions.",
                    "Nous utilisons la connexion Google uniquement pour authentifier votre compte, protéger vos demandes privées à l'Imam, synchroniser vos signets du Coran, votre suivi du Ramadan et vérifier vos reçus Baitul Mal.",
                    "نستخدم تسجيل الدخول بحساب Google فقط للتحقق من عضويتك وحماية رسائلك الخاصة للإمام ومزامنة علامات القرآن وسجل الصيام ونقاط الأكاديمية وتوثيق مساهمات بيت المال."
                )
            )

            PolicySectionCard(
                icon = Icons.Rounded.LocationOn,
                title = tr(
                    "2. Optional Coarse Location (Prayer & Qibla)",
                    "2. Localisation approximative facultative (Prières & Qibla)",
                    "٢. الموقع التقريبي الاختياري (أوقات الصلاة والقبلة)"
                ),
                body = tr(
                    "If you tap 'Use Current GPS', the app requests approximate (coarse) foreground location only to compute accurate Aladhan prayer times and Qibla direction. We never track background location or store your GPS history on any server.",
                    "Si vous touchez « Utiliser le GPS actuel », l'application demande la position approximative au premier plan uniquement pour les horaires Aladhan et la direction de la Qibla. Aucun suivi en arrière-plan ni historique GPS n'est conservé.",
                    "عند الضغط على «استخدام GPS الحالي»، يطلب التطبيق الموقع التقريبي أثناء الاستخدام فقط لحساب أوقات الصلاة واتجاه القبلة بدقة. لا يتم تتبع الموقع في الخلفية ولا حفظ سجل موقعك على أي خادم."
                )
            )

            PolicySectionCard(
                icon = Icons.Rounded.Storage,
                title = tr(
                    "3. Offline Storage & Media Cache",
                    "3. Stockage hors ligne et cache média",
                    "٣. التخزين دون إنترنت والذاكرة المؤقتة"
                ),
                body = tr(
                    "Downloaded Surahs, Adhan/Khutbah audio files, feed bookmarks, and cached community posts are saved locally in private app storage so worship features keep working in low-connectivity areas.",
                    "Les sourates téléchargées, l'audio de l'Adhan et des Khutbahs, les signets et les publications mises en cache restent stockés localement sur votre appareil pour fonctionner même hors ligne.",
                    "تُحفظ السور المحمّلة وملفات الأذان والخطب والمنشورات المحفوظة محليًا في ذاكرة التطبيق الخاصة لتواصل الاستخدام بسلاسة حتى عند ضعف الشبكة."
                )
            )

            PolicySectionCard(
                icon = Icons.Rounded.Lock,
                title = tr(
                    "4. Zero Ads & No Data Selling",
                    "4. Aucune publicité et aucune vente de données",
                    "٤. بدون إعلانات أو بيع للبيانات"
                ),
                body = tr(
                    "Masjidul Umar never displays third-party advertising and never sells, rents, or shares your personal records with data brokers.",
                    "Masjidul Umar n'affiche aucune publicité tierce et ne vend, ne loue ni ne partage jamais vos données personnelles.",
                    "لا يعرض تطبيق مسجد عمر أي إعلانات خارجية ولا يبيع أو يؤجر أو يشارك بياناتك الشخصية مع أي جهة."
                )
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = tr(
                            "Your Right to Delete Account & Data",
                            "Votre droit à la suppression du compte",
                            "حقك في حذف الحساب والبيانات"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = tr(
                            "You may permanently delete your account, profile, Imam messages, worship logs, bookmarks, notifications, and local device caches at any time from Manage Settings or below.",
                            "Vous pouvez supprimer définitivement votre compte, profil, messages à l'Imam, journaux d'adoration, signets, notifications et caches locaux à tout moment ci-dessous.",
                            "يمكنك حذف حسابك وملفك الشخصي ورسائل الإمام وسجلات العبادة والمحفوظات والإشعارات والبيانات المحلية نهائيًا في أي وقت."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenDeleteAccount()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("privacy_sheet_delete_account_button")
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Delete My Account & Data", "Supprimer mon compte", "حذف حسابي وبياناتي"))
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    title: String,
    body: String
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DeleteAccountDialog(
    userEmail: String,
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    var acknowledged by remember { mutableStateOf(false) }
    var confirmationInput by remember { mutableStateOf("") }
    val canDelete = acknowledged && confirmationInput.trim().equals("DELETE", ignoreCase = true) && !isDeleting

    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(
                text = tr(
                    "Permanently Delete Account?",
                    "Supprimer définitivement le compte ?",
                    "حذف الحساب نهائيًا؟"
                ),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (userEmail.isNotBlank()) {
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = tr(
                        "This will permanently remove your member profile, private contact details, Qur'an bookmarks, Ramadan/habit logs, Imam Q&A messages, event RSVPs, notifications, local device caches, and sign-in credentials. This action cannot be undone.",
                        "Cette action supprimera définitivement votre profil, coordonnées privées, signets du Coran, journaux du Ramadan, messages à l'Imam, inscriptions, notifications, caches locaux et identifiants. Opération irréversible.",
                        "سيؤدي هذا إلى حذف ملفك الشخصي وبياناتك الخاصة وعلامات القرآن وسجلات الصيام ورسائل الإمام والحجوزات والإشعارات والبيانات المحلية نهائيًا دون إمكانية التراجع."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(enabled = !isDeleting) { acknowledged = !acknowledged },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acknowledged,
                        onCheckedChange = { if (!isDeleting) acknowledged = it },
                        modifier = Modifier.testTag("delete_account_ack_checkbox")
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = tr(
                            "I understand all my personal data will be deleted.",
                            "Je comprends que toutes mes données seront supprimées.",
                            "أفهم أنه سيتم حذف جميع بياناتي الشخصية."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedTextField(
                    value = confirmationInput,
                    onValueChange = { if (!isDeleting) confirmationInput = it },
                    label = {
                        Text(
                            tr(
                                "Type DELETE to confirm",
                                "Tapez DELETE pour confirmer",
                                "اكتب DELETE للتأكيد"
                            )
                        )
                    },
                    singleLine = true,
                    enabled = !isDeleting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_confirm_input")
                )

                if (isDeleting) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(
                            text = tr("Deleting account & data...", "Suppression en cours...", "جارٍ حذف الحساب والبيانات..."),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                enabled = canDelete,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_delete_account_button")
            ) {
                Text(tr("Delete Permanently", "Supprimer définitivement", "حذف نهائي"))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isDeleting
            ) {
                Text(tr("Cancel", "Annuler", "إلغاء"))
            }
        }
    )
}
