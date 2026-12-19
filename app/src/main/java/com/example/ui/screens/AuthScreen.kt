package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.AppLanguage
import com.example.data.GoogleSignInButton
import com.example.data.LocalHostActivity
import com.example.data.LoginRolePortal
import com.example.data.MosqueInfoData
import com.example.data.attemptAutoSignIn
import com.example.data.tr
import com.example.ui.components.GeometricStarWatermark
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldGlassButton

@Composable
fun AuthScreen(
    selectedLanguage: AppLanguage = AppLanguage.SYSTEM,
    onSelectLanguage: (AppLanguage) -> Unit = {},
    onAuthSuccess: (LoginRolePortal) -> Unit
) {
    val context = LocalContext.current
    val hostActivity = LocalHostActivity.current
    val authContext = hostActivity ?: context
    val scope = rememberCoroutineScope()
    val credentialManager = remember(authContext) { CredentialManager.create(authContext) }
    var selectedPortal by remember { mutableStateOf(LoginRolePortal.MEMBER) }
    var authError by remember { mutableStateOf<String?>(null) }

    val isAdminSelected = selectedPortal == LoginRolePortal.ADMIN
    val activeAccent by animateColorAsState(
        targetValue = if (isAdminSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        animationSpec = tween(220),
        label = "portal_accent"
    )

    LaunchedEffect(authContext) {
        attemptAutoSignIn(
            context = authContext,
            credentialManager = credentialManager,
            onAuthSuccess = { onAuthSuccess(selectedPortal) },
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Architectural Sanctuary Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(296.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_masjid_hero_1797620509262),
                    contentDescription = "Masjidul Umar sanctuary",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x99062018),
                                    Color(0xC00B3B2E),
                                    Color(0xF2071A14)
                                )
                            )
                        )
                )
                GeometricStarWatermark(
                    color = ChampagneGold.copy(alpha = 0.22f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 12.dp, end = 16.dp)
                        .size(116.dp)
                )

                // Compact Language Selector Row (EN / FR / عر)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 12.dp, start = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(AppLanguage.ENGLISH, AppLanguage.FRENCH, AppLanguage.ARABIC).forEach { lang ->
                        val active = selectedLanguage == lang
                        Surface(
                            onClick = { onSelectLanguage(lang) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) ChampagneGold else EmeraldGlassButton,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = if (active) 0.9f else 0.4f)),
                            modifier = Modifier.testTag("auth_lang_${lang.code}")
                        ) {
                            Text(
                                text = lang.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color(0xFF1A291F) else Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 52.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = EmeraldGlassButton,
                        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f))
                    ) {
                        Box(
                            modifier = Modifier.size(56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mosque,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.masjid_full_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.auth_hero_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Elevated Overlapping Portal Sheet
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 480.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Subtle handle indicator
                        Box(
                            modifier = Modifier
                                .size(width = 40.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = stringResource(R.string.auth_select_portal),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.auth_select_portal_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // Clean Dual Role Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PortalChoiceCard(
                                title = stringResource(R.string.auth_member_title),
                                subtitle = stringResource(R.string.auth_member_subtitle),
                                icon = Icons.Rounded.Groups,
                                selected = !isAdminSelected,
                                accentColor = MaterialTheme.colorScheme.primary,
                                onClick = { selectedPortal = LoginRolePortal.MEMBER },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("select_member_portal_card")
                            )
                            PortalChoiceCard(
                                title = stringResource(R.string.auth_admin_title),
                                subtitle = stringResource(R.string.auth_admin_subtitle),
                                icon = Icons.Rounded.AdminPanelSettings,
                                selected = isAdminSelected,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                onClick = { selectedPortal = LoginRolePortal.ADMIN },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("select_admin_portal_card")
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Animated Role Details Card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AnimatedContent(
                                targetState = isAdminSelected,
                                transitionSpec = {
                                    fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                                },
                                label = "portal_details"
                            ) { adminMode ->
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    val title = if (adminMode) {
                                        tr("Mosque Admin Access", "Accès Admin de la Mosquée", "صلاحية مشرف المسجد")
                                    } else {
                                        tr("Community Member Access", "Accès Membre de la Communauté", "صلاحية عضو المجتمع")
                                    }
                                    val items = if (adminMode) {
                                        listOf(
                                            tr("Publish official announcements & notices", "Publier les annonces et avis officiels", "نشر الإعلانات والتنبيهات الرسمية"),
                                            tr("Launch Baitul Mal Zakat & relief campaigns", "Lancer les campagnes Zakat & entraide Baitul Mal", "إطلاق حملات الزكاة والإغاثة في بيت المال"),
                                            tr("Manage programs, requests & member roles", "Gérer les programmes, demandes et rôles", "إدارة البرامج والطلبات وأدوار الأعضاء"),
                                            tr("Approve new leadership admin accounts", "Approuver les nouveaux comptes admin", "اعتماد حسابات المشرفين الجدد")
                                        )
                                    } else {
                                        listOf(
                                            tr("Share reminders, photos & videos on the Feed", "Partager rappels, photos et vidéos sur le Fil", "مشاركة التذكيرات والصور ومقاطع الفيديو"),
                                            tr("Read Noble Qur'an & take Academy quizzes", "Lire le Noble Coran et faire les quiz", "قراءة القرآن الكريم وحل اختبارات الأكاديمية"),
                                            tr("Join Madarassatu & An-Nur study circles", "Rejoindre les cercles Madarassatu & An-Nur", "الانضمام إلى حلقات مدرسة الأمة والنور"),
                                            tr("Give Zakat & track live prayer reminders", "Verser la Zakat et suivre les prières en direct", "دفع الزكاة ومتابعة تنبيهات الصلاة المباشرة")
                                        )
                                    }

                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = activeAccent
                                    )
                                    items.forEach { point ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .background(activeAccent, CircleShape)
                                            )
                                            Text(
                                                text = point,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    if (adminMode) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.VerifiedUser,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = tr(
                                                        "New admin accounts stay pending until approved in the database by leadership.",
                                                        "Les nouveaux comptes admin restent en attente jusqu'à validation par la direction.",
                                                        "تبقى حسابات المشرفين الجدد قيد الانتظار حتى توافق عليها القيادة."
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = stringResource(
                                if (isAdminSelected) R.string.auth_sign_in_admin_hint
                                else R.string.auth_sign_in_member_hint
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        GoogleSignInButton(
                            onAuthSuccess = {
                                authError = null
                                onAuthSuccess(selectedPortal)
                            },
                            onAuthError = { message -> authError = message }
                        )

                        if (authError != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = authError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = tr(
                                "Under leadership of ${MosqueInfoData.communityLeaderName}",
                                "Sous la direction de ${MosqueInfoData.communityLeaderName}",
                                "بإشراف ${stringResource(R.string.masjid_leader_name)}"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PortalChoiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainerLowest,
        animationSpec = tween(200),
        label = "card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(200),
        label = "card_border"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        modifier = modifier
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
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = if (selected) accentColor else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) Color.White else accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (selected) "Selected" else "Not selected",
                    tint = if (selected) accentColor else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
