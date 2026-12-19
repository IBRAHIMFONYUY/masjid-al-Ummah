package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AdminAccessRequest
import com.example.data.UiState
import com.example.data.tr
import com.example.ui.components.InfoBadge

private val LEADERSHIP_ROLES = listOf(
    "Imam / Khateeb",
    "Treasurer",
    "Secretary",
    "Madarassatu Lead",
    "Youth Coordinator",
    "Board Trustee"
)

@Composable
private fun localizedRoleLabel(role: String): String = when (role) {
    "Imam / Khateeb" -> tr("Imam / Khateeb", "Imam / Khatib", "إمام / خطيب")
    "Treasurer" -> tr("Treasurer", "Trésorier", "أمين الصندوق")
    "Secretary" -> tr("Secretary", "Secrétaire", "كاتب / سكرتير")
    "Madarassatu Lead" -> tr("Madarassatu Lead", "Responsable Madarassatu", "مشرف مدرسة الأمة")
    "Youth Coordinator" -> tr("Youth Coordinator", "Coordinateur Jeunesse", "منسق الشباب")
    "Board Trustee" -> tr("Board Trustee", "Membre du conseil", "عضو مجلس الإدارة")
    else -> role
}

@Composable
fun PendingAdminScreen(
    defaultName: String,
    userEmail: String,
    adminRequestState: UiState<AdminAccessRequest?>,
    isAdminApproved: Boolean,
    onSubmitRequest: (String, String, String) -> Unit,
    onEnterApprovedAdmin: () -> Unit,
    onContinueAsMember: () -> Unit,
    onSignOut: () -> Unit
) {
    val request = (adminRequestState as? UiState.Success)?.data

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                isAdminApproved || request?.status == "APPROVED" -> {
                    ApprovedStateCard(
                        message = request?.adminMessage?.takeIf { it.isNotBlank() }
                            ?: tr(
                                "Assalamu Alaikum! Your Masjidul Umar Admin account has been approved. You now have full administrative access.",
                                "Assalamu Alaikum ! Votre compte Admin Masjidul Umar a été approuvé. Vous avez désormais un accès complet.",
                                "السلام عليكم! تم اعتماد حساب المشرف الخاص بك في مسجد عمر. لديك الآن صلاحية الإدارة الكاملة."
                            ),
                        title = request?.requestedTitle?.ifBlank { tr("Mosque Admin", "Admin Mosquée", "مشرف المسجد") }
                            ?: tr("Mosque Admin", "Admin Mosquée", "مشرف المسجد"),
                        onEnterDashboard = onEnterApprovedAdmin
                    )
                }

                adminRequestState is UiState.Loading -> {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Text(
                                text = tr(
                                    "Verifying admin approval status...",
                                    "Vérification du statut d'approbation...",
                                    "جارٍ التحقق من حالة اعتماد المشرف..."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                request?.status == "PENDING" -> {
                    WaitingApprovalCard(
                        request = request,
                        onContinueAsMember = onContinueAsMember,
                        onSignOut = onSignOut
                    )
                }

                request?.status == "REJECTED" -> {
                    RejectedStateCard(
                        request = request,
                        onContinueAsMember = onContinueAsMember,
                        onSignOut = onSignOut
                    )
                }

                else -> {
                    RequestAdminAccessForm(
                        defaultName = defaultName,
                        userEmail = userEmail,
                        onSubmit = onSubmitRequest,
                        onContinueAsMember = onContinueAsMember,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}

@Composable
private fun RequestAdminAccessForm(
    defaultName: String,
    userEmail: String,
    onSubmit: (String, String, String) -> Unit,
    onContinueAsMember: () -> Unit,
    onSignOut: () -> Unit
) {
    var name by remember { mutableStateOf(defaultName) }
    var selectedRole by remember { mutableStateOf(LEADERSHIP_ROLES.first()) }
    var note by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tr("Request Admin Account", "Demander un compte Admin", "طلب حساب مشرف"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = tr(
                        "Submit your leadership details for database approval. You will be notified as soon as you are verified.",
                        "Envoyez vos informations de responsabilité pour validation. Vous serez averti dès votre vérification.",
                        "أرسل بياناتك القيادية للمراجعة والاعتماد. سيتم إشعارك فور التحقق من حسابك."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(tr("Full Name", "Nom complet", "الاسم الكامل")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("admin_request_name_input")
            )

            OutlinedTextField(
                value = userEmail,
                onValueChange = {},
                enabled = false,
                label = { Text(tr("Verified Google Email", "E-mail Google vérifié", "البريد الإلكتروني الموثق")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tr("Leadership Role / Title", "Rôle / Titre de direction", "الدور / المسمى القيادي"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LEADERSHIP_ROLES.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(localizedRoleLabel(role)) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(tr("Brief note for verification (optional)", "Note brève de vérification (optionnel)", "ملاحظة مختصرة للتحقق (اختياري)")) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth().testTag("admin_request_note_input")
            )

            Button(
                onClick = { onSubmit(name, selectedRole, note) },
                enabled = name.trim().length >= 2 && selectedRole.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_admin_request_button")
            ) {
                Text(
                    tr("Submit for Approval", "Soumettre pour approbation", "إرسال للموافقة"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onContinueAsMember,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("continue_as_member_button")
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr("Continue as Community Member", "Continuer comme Membre", "المتابعة كعضو في المجتمع"))
            }

            TextButton(
                onClick = onSignOut,
                modifier = Modifier.align(Alignment.CenterHorizontally).testTag("pending_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Sign Out", "Se déconnecter", "تسجيل الخروج"))
            }
        }
    }
}

@Composable
private fun WaitingApprovalCard(
    request: AdminAccessRequest,
    onContinueAsMember: () -> Unit,
    onSignOut: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth().testTag("admin_waiting_approval_card")
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.HourglassTop,
                    contentDescription = "Awaiting approval",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(36.dp)
                )
            }

            InfoBadge(
                label = tr("Submitted · Awaiting Approval", "Envoyé · En attente", "تم الإرسال · قيد المراجعة"),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )

            Text(
                text = tr("Your Admin Account Is Under Review", "Votre compte Admin est en cours d'examen", "حساب المشرف قيد المراجعة"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = tr(
                    "Your request was submitted successfully and saved to the Masjidul Umar database. As soon as leadership approves your account, you will receive a message and instant access here.",
                    "Votre demande a été enregistrée. Dès l'approbation par la direction, vous recevrez un message et un accès immédiat ici.",
                    "تم إرسال طلبك وحفظه بنجاح. فور موافقة الإدارة ستصلك رسالة ويتاح لك الدخول مباشرة."
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.secondaryContainer
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SummaryRow(tr("Applicant", "Demandeur", "مقدم الطلب"), request.displayName)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryRow(tr("Email", "E-mail", "البريد الإلكتروني"), request.email)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryRow(tr("Requested Role", "Rôle demandé", "الدور المطلوب"), request.requestedTitle)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SummaryRow(tr("Submitted", "Soumis le", "تاريخ الإرسال"), request.dateLabel)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = tr("Listening live for approval...", "En attente d'approbation en direct...", "في انتظار الموافقة مباشرة..."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = onContinueAsMember,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("waiting_continue_member_button")
            ) {
                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr("Use Community App While Waiting", "Utiliser l'app en attendant", "استخدام التطبيق أثناء الانتظار"))
            }

            TextButton(
                onClick = onSignOut,
                modifier = Modifier.testTag("waiting_sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Sign Out", "Se déconnecter", "تسجيل الخروج"))
            }
        }
    }
}

@Composable
private fun ApprovedStateCard(
    message: String,
    title: String,
    onEnterDashboard: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth().testTag("admin_approved_card")
    ) {
        Column(
            modifier = Modifier.padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Approved",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(42.dp)
                )
            }

            InfoBadge(
                label = "${tr("Approved", "Approuvé", "معتمد")} · $title",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )

            Text(
                text = tr("Welcome, Admin!", "Bienvenue, Admin !", "مرحباً بك أيها المشرف!"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onEnterDashboard,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("enter_approved_admin_button")
            ) {
                Text(
                    tr("Access Admin Account", "Accéder au compte Admin", "دخول لوحة المشرف"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RejectedStateCard(
    request: AdminAccessRequest,
    onContinueAsMember: () -> Unit,
    onSignOut: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.errorContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp)
                )
            }

            Text(
                text = tr("Admin Request Not Approved", "Demande Admin non approuvée", "لم تتم الموافقة على طلب الإدارة"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = request.adminMessage.ifBlank {
                    tr(
                        "Your admin access request was not approved at this time. Please reach out to mosque leadership for verification.",
                        "Votre demande d'accès admin n'a pas été approuvée pour le moment. Veuillez contacter la direction de la mosquée.",
                        "لم تتم الموافقة على طلب صلاحية الإدارة حالياً. يرجى التواصل مع إدارة المسجد للتحقق."
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onContinueAsMember,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(tr("Continue as Community Member", "Continuer comme Membre", "المتابعة كعضو في المجتمع"))
            }

            TextButton(onClick = onSignOut) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(tr("Sign Out", "Se déconnecter", "تسجيل الخروج"))
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}
