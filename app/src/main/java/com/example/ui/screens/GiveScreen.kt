package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BaitulMalCampaign
import com.example.data.DonationRecord
import com.example.data.FinancialReport
import com.example.data.FundType
import com.example.data.LocalAppLanguage
import com.example.data.MemberRole
import com.example.data.PaymentMethod
import com.example.data.PaymentSettings
import com.example.data.UiState
import com.example.data.tr
import com.example.data.trText
import com.example.ui.MasjidViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FundDonutChart
import com.example.ui.components.FundSlice
import com.example.ui.components.InfoBadge
import com.example.ui.components.AdminLifecycleMenu
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.PaymentSettingsDialog
import com.example.ui.components.SectionHeader
import com.example.ui.components.computeZakatBreakdown
import com.example.ui.components.currencyDisplaySymbol
import com.example.ui.components.extractTransactionRef
import com.example.ui.components.formatMoney
import com.example.ui.components.formatMoneyFromCents
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldInk
import com.example.ui.theme.DeepEmeraldCard
import com.example.ui.theme.EmeraldMutedText

@Composable
fun GiveScreen(viewModel: MasjidViewModel) {
    val donationsState by viewModel.donationsState.collectAsStateWithLifecycle()
    val reportsState by viewModel.financialReportsState.collectAsStateWithLifecycle()
    val campaignsState by viewModel.campaignsState.collectAsStateWithLifecycle()
    val paymentSettings by viewModel.paymentSettingsState.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val allAdminDonationsState by viewModel.allDonationsForAdminState.collectAsStateWithLifecycle()
    val canManageFinance = currentRole.canReviewFinance || viewModel.adminAccess
    val pendingFinanceReviews = ((allAdminDonationsState as? UiState.Success)?.data ?: emptyList())
        .count { it.status == "PENDING_REVIEW" }

    val currency = paymentSettings.currencyCode.ifBlank { "XAF" }
    val nisabAmount = paymentSettings.nisabAmount.toDouble().coerceAtLeast(100.0)

    var showDonateDialog by remember { mutableStateOf(false) }
    var prefillFund by remember { mutableStateOf(FundType.ZAKAT_AL_MAL) }
    var prefillAmount by remember { mutableStateOf("") }
    var selectedCampaignId by remember { mutableStateOf<String?>(null) }
    var selectedCampaignTitle by remember { mutableStateOf<String?>(null) }
    var showZakatCalculator by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showLaunchCampaignDialog by remember { mutableStateOf(false) }
    var editingCampaign by remember { mutableStateOf<BaitulMalCampaign?>(null) }
    var deletingCampaign by remember { mutableStateOf<BaitulMalCampaign?>(null) }
    var showArchivedCampaigns by remember { mutableStateOf(false) }
    var showPaymentSettingsDialog by remember { mutableStateOf(false) }
    var showAllReports by remember { mutableStateOf(false) }
    var showAllMyDonations by remember { mutableStateOf(false) }

    val donations = (donationsState as? UiState.Success)?.data ?: emptyList()
    val verifiedDonations = remember(donations) {
        donations.filter { it.status == "VERIFIED" || it.status == "RECORDED" }
    }
    val pendingDonations = remember(donations) {
        donations.filter { it.status == "PENDING_REVIEW" }
    }
    val totalVerifiedCents = verifiedDonations.sumOf { it.amountCents }
    val totalPendingCents = pendingDonations.sumOf { it.amountCents }

    val colorPrimary = MaterialTheme.colorScheme.primary
    val colorSecondary = MaterialTheme.colorScheme.secondary
    val colorTertiary = MaterialTheme.colorScheme.tertiary
    val colorSage = MaterialTheme.colorScheme.outline

    val zakatSliceLabel = tr("Zakat", "Zakat", "الزكاة")
    val sadaqahSliceLabel = tr("Sadaqah & Aid", "Sadaqa & Aide", "صدقة ومساعدة")
    val generalSliceLabel = tr("General", "Général", "عام")
    val waqfSliceLabel = tr("Waqf & Edu", "Waqf & Édu", "وقف وتعليم")

    val slices = remember(verifiedDonations, colorPrimary, colorSecondary, colorTertiary, colorSage, zakatSliceLabel, sadaqahSliceLabel, generalSliceLabel, waqfSliceLabel) {
        val grouped = verifiedDonations.groupBy { FundType.safeValueOf(it.fundType) }
        val zakatTotal = (grouped[FundType.ZAKAT_AL_MAL]?.sumOf { it.amountCents } ?: 0L) +
            (grouped[FundType.ZAKAT_AL_FITR]?.sumOf { it.amountCents } ?: 0L)
        listOf(
            FundSlice(zakatSliceLabel, zakatTotal, colorPrimary),
            FundSlice(sadaqahSliceLabel, ((grouped[FundType.SADAQAH]?.sumOf { it.amountCents } ?: 0L) + (grouped[FundType.COMMUNITY_CARE]?.sumOf { it.amountCents } ?: 0L)), colorSecondary),
            FundSlice(generalSliceLabel, grouped[FundType.GENERAL]?.sumOf { it.amountCents } ?: 0L, colorTertiary),
            FundSlice(waqfSliceLabel, ((grouped[FundType.WAQF]?.sumOf { it.amountCents } ?: 0L) + (grouped[FundType.EDUCATION]?.sumOf { it.amountCents } ?: 0L)), colorSage)
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.give_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.give_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (canManageFinance) {
                item {
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth().testTag("finance_steward_banner"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(
                                        "${currentRole.label} Baitul Mal Access Active",
                                        "Accès Baitul Mal ${localizedMemberRoleLabel(currentRole)} actif",
                                        "صلاحية بيت المال (${localizedMemberRoleLabel(currentRole)}) مفعّلة"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = if (pendingFinanceReviews > 0) {
                                        tr(
                                            "$pendingFinanceReviews USSD receipt(s) pending review in Manage · Can edit accounts & publish reports",
                                            "$pendingFinanceReviews reçu(s) USSD en attente dans Gérer · Édition des comptes et rapports",
                                            "$pendingFinanceReviews إيصال USSD بانتظار المراجعة في الإدارة · يمكنك تعديل الحسابات ونشر التقارير"
                                        )
                                    } else {
                                        tr(
                                            "You can configure payment rails, publish financial reports & verify receipts in Manage",
                                            "Configurez les comptes de paiement, publiez les rapports et vérifiez les reçus dans Gérer",
                                            "يمكنك ضبط حسابات الدفع ونشر التقارير المالية ومراجعة الإيصالات في الإدارة"
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }
            }

            // Summary + Donut Card
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = DeepEmeraldCard,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(R.string.give_my_verified),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = formatMoneyFromCents(totalVerifiedCents, currency),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = Color.White
                                    )
                                    if (pendingDonations.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = tr(
                                                "${pendingDonations.size} pending review (${formatMoneyFromCents(totalPendingCents, currency)})",
                                                "${pendingDonations.size} en attente (${formatMoneyFromCents(totalPendingCents, currency)})",
                                                "${pendingDonations.size} قيد المراجعة (${formatMoneyFromCents(totalPendingCents, currency)})"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldMutedText
                                        )
                                    }
                                }
                                InfoBadge(
                                    label = currencyDisplaySymbol(currency),
                                    containerColor = ChampagneGold,
                                    contentColor = ChampagneGoldInk
                                )
                            }
                        }

                        FundDonutChart(
                            slices = slices,
                            totalLabel = formatMoneyFromCents(totalVerifiedCents, currency),
                            centerSubtitle = tr("Verified", "Vérifié", "موثق"),
                            currencyCode = currency
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    prefillFund = FundType.ZAKAT_AL_MAL
                                    prefillAmount = ""
                                    selectedCampaignId = null
                                    selectedCampaignTitle = null
                                    showDonateDialog = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("record_donation_button")
                            ) {
                                Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.give_and_verify))
                            }
                            FilledTonalButton(
                                onClick = { showZakatCalculator = !showZakatCalculator },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("toggle_zakat_calc_button")
                            ) {
                                Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.give_zakat_calc))
                            }
                        }
                    }
                }
            }

            // Live Payment Accounts & Instructions Card
            item {
                PaymentInstructionsCard(
                    settings = paymentSettings,
                    isAdmin = canManageFinance,
                    onEditAccounts = { showPaymentSettingsDialog = true },
                    onStartDonation = {
                        prefillFund = FundType.SADAQAH
                        prefillAmount = ""
                        selectedCampaignId = null
                        selectedCampaignTitle = null
                        showDonateDialog = true
                    }
                )
            }

            // Interactive Zakat Calculator
            if (showZakatCalculator) {
                item {
                    ZakatCalculatorCard(
                        currencyCode = currency,
                        nisabAmount = nisabAmount,
                        onPledgeZakat = { calculatedAmount ->
                            prefillFund = FundType.ZAKAT_AL_MAL
                            prefillAmount = if (currency == "XAF") {
                                kotlin.math.round(calculatedAmount).toLong().toString()
                            } else {
                                String.format(java.util.Locale.US, "%.2f", calculatedAmount)
                            }
                            selectedCampaignId = null
                            selectedCampaignTitle = null
                            showDonateDialog = true
                        }
                    )
                }
            }

            // Admin-Launched Baitul Mal Campaigns
            item {
                SectionHeader(
                    title = stringResource(R.string.give_campaigns_title),
                    subtitle = if (viewModel.adminAccess) {
                        tr("Totals update automatically once receipts are verified", "Les totaux se mettent à jour après vérification", "تتحدث الإجماليات تلقائيًا بعد تأكيد الإيصالات")
                    } else {
                        tr("Active official drives managed by leadership", "Campagnes officielles gérées par la direction", "حملات رسمية نشطة بإشراف الإدارة")
                    },
                    actionLabel = if (viewModel.adminAccess) tr("Launch", "Lancer", "إطلاق") else null,
                    onActionClick = if (viewModel.adminAccess) {
                        { showLaunchCampaignDialog = true }
                    } else null
                )
            }

            when (val state = campaignsState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Campaign,
                        title = tr("Campaigns unavailable", "Campagnes indisponibles", "الحملات غير متاحة"),
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    val archivedCount = state.data.count { it.status == "ARCHIVED" }
                    val visibleCampaigns = state.data.filter {
                        it.status != "ARCHIVED" || (viewModel.adminAccess && showArchivedCampaigns)
                    }
                    if (viewModel.adminAccess && archivedCount > 0) {
                        item {
                            FilterChip(
                                selected = showArchivedCampaigns,
                                onClick = { showArchivedCampaigns = !showArchivedCampaigns },
                                label = {
                                    Text(
                                        if (showArchivedCampaigns) tr("Hide archived ($archivedCount)", "Masquer archivées ($archivedCount)", "إخفاء المؤرشف ($archivedCount)")
                                        else tr("Show archived ($archivedCount)", "Afficher archivées ($archivedCount)", "عرض المؤرشف ($archivedCount)")
                                    )
                                },
                                modifier = Modifier.testTag("toggle_archived_campaigns_chip")
                            )
                        }
                    }
                    if (visibleCampaigns.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Campaign,
                                title = tr("No active campaigns yet", "Aucune campagne active", "لا توجد حملات نشطة بعد"),
                                message = tr(
                                    "Mosque admins launch official Zakat al-Fitr, Zakat al-Mal, and community relief campaigns here.",
                                    "Les administrateurs lancent ici les campagnes officielles de Zakat et d'aide.",
                                    "يطلق مشرفو المسجد هنا حملات زكاة الفطر والمال والإغاثة المجتمعية."
                                ),
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showLaunchCampaignDialog = true },
                                            modifier = Modifier.testTag("empty_launch_campaign_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(tr("Launch Campaign", "Lancer une campagne", "إطلاق حملة"))
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        items(visibleCampaigns, key = { it.id }) { campaign ->
                            BaitulMalCampaignCard(
                                campaign = campaign,
                                fallbackCurrency = currency,
                                isAdmin = viewModel.adminAccess,
                                onContribute = {
                                    prefillFund = FundType.safeValueOf(campaign.fundType)
                                    prefillAmount = ""
                                    selectedCampaignId = campaign.id
                                    selectedCampaignTitle = campaign.title
                                    showDonateDialog = true
                                },
                                onEdit = { editingCampaign = campaign },
                                onToggleClose = {
                                    val next = if (campaign.status == "CLOSED") "ACTIVE" else "CLOSED"
                                    viewModel.setCampaignStatus(campaign.id, next)
                                },
                                onToggleArchive = {
                                    val next = if (campaign.status == "ARCHIVED") "ACTIVE" else "ARCHIVED"
                                    viewModel.setCampaignStatus(campaign.id, next)
                                },
                                onDelete = { deletingCampaign = campaign }
                            )
                        }
                    }
                }
            }

            // Transparency & Financial Reports
            item {
                SectionHeader(
                    title = stringResource(R.string.give_reports_title),
                    subtitle = tr("Published income, expenses & Zakat disbursement", "Revenus, dépenses et distribution de la Zakat", "الإيرادات والمصروفات وتوزيع الزكاة المنشورة"),
                    actionLabel = if (canManageFinance) tr("Publish", "Publier", "نشر") else null,
                    onActionClick = if (canManageFinance) {
                        { showReportDialog = true }
                    } else null
                )
            }

            when (val state = reportsState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Assessment,
                        title = tr("Reports unavailable", "Rapports indisponibles", "التقارير غير متاحة"),
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.AccountBalance,
                                title = tr("No reports published yet", "Aucun rapport publié", "لا توجد تقارير منشورة بعد"),
                                message = tr(
                                    "Monthly income, expense summaries, and Zakat disbursements will appear here for full accountability.",
                                    "Les bilans mensuels et distributions de Zakat apparaîtront ici en toute transparence.",
                                    "ستظهر هنا ملخصات الإيرادات والمصروفات وتوزيعات الزكاة بشفافية كاملة."
                                ),
                                action = if (canManageFinance) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showReportDialog = true },
                                            modifier = Modifier.testTag("empty_publish_report_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(tr("Publish Report", "Publier un rapport", "نشر تقرير"))
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        val visibleReports = if (showAllReports) state.data else state.data.take(3)
                        items(visibleReports, key = { it.id }) { report ->
                            FinancialReportCard(report, fallbackCurrency = currency)
                        }
                        if (state.data.size > 3) {
                            item(key = "show_more_reports") {
                                TextButton(
                                    onClick = { showAllReports = !showAllReports },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("show_more_reports_button")
                                ) {
                                    Icon(
                                        imageVector = if (showAllReports) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (showAllReports) tr("Show less", "Voir moins", "عرض أقل")
                                        else tr(
                                            "Show all (${state.data.size} · +${state.data.size - 3} more)",
                                            "Tout afficher (${state.data.size} · +${state.data.size - 3})",
                                            "عرض الكل (${state.data.size} · +${state.data.size - 3})"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Personal Donation Ledger
            item {
                SectionHeader(
                    title = stringResource(R.string.give_history_title),
                    subtitle = tr("Track pending receipt reviews & verified contributions", "Suivez vos reçus en attente et dons vérifiés", "تابع الإيصالات قيد المراجعة والمساهمات الموثقة")
                )
            }

            when (val state = donationsState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = tr("Unable to load history", "Impossible de charger l'historique", "تعذر تحميل السجل"),
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.ReceiptLong,
                                title = tr("No contributions submitted yet", "Aucune contribution envoyée", "لم يتم إرسال أي مساهمة بعد"),
                                message = tr(
                                    "Transfer using the mosque accounts above, then paste your USSD/SMS receipt for verification.",
                                    "Effectuez un transfert vers les comptes ci-dessus puis collez votre reçu SMS pour vérification.",
                                    "قم بالتحويل إلى حسابات المسجد أعلاه ثم الصق رسالة الإيصال للتحقق."
                                )
                            )
                        }
                    } else {
                        val visibleDonations = if (showAllMyDonations) state.data else state.data.take(3)
                        items(visibleDonations, key = { it.id }) { donation ->
                            DonationRowCard(donation)
                        }
                        if (state.data.size > 3) {
                            item(key = "show_more_my_donations") {
                                TextButton(
                                    onClick = { showAllMyDonations = !showAllMyDonations },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("show_more_my_donations_button")
                                ) {
                                    Icon(
                                        imageVector = if (showAllMyDonations) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (showAllMyDonations) tr("Show less", "Voir moins", "عرض أقل")
                                        else tr(
                                            "Show all (${state.data.size} · +${state.data.size - 3} more)",
                                            "Tout afficher (${state.data.size} · +${state.data.size - 3})",
                                            "عرض الكل (${state.data.size} · +${state.data.size - 3})"
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDonateDialog) {
        SubmitDonationReceiptDialog(
            defaultName = viewModel.currentUserName,
            initialFund = prefillFund,
            initialAmount = prefillAmount,
            campaignTitle = selectedCampaignTitle,
            settings = paymentSettings,
            onDismiss = { showDonateDialog = false },
            onSubmit = { donor, fund, amount, method, receiptMsg, txRef, note ->
                viewModel.recordDonation(
                    donorName = donor,
                    fundType = fund,
                    amount = amount,
                    currency = currency,
                    paymentMethod = method,
                    receiptMessage = receiptMsg,
                    transactionRef = txRef,
                    note = note,
                    campaignId = selectedCampaignId
                )
                showDonateDialog = false
            }
        )
    }

    if (showReportDialog) {
        PublishReportDialog(
            currencyCode = currency,
            onDismiss = { showReportDialog = false },
            onSubmit = { period, income, expense, zakat, summary ->
                viewModel.publishFinancialReport(period, income, expense, zakat, currency, summary)
                showReportDialog = false
            }
        )
    }

    if (showLaunchCampaignDialog || editingCampaign != null) {
        val editing = editingCampaign
        LaunchCampaignDialog(
            initial = editing,
            currencyCode = currency,
            onDismiss = {
                showLaunchCampaignDialog = false
                editingCampaign = null
            },
            onSubmit = { title, desc, fund, goal, deadline ->
                if (editing != null) {
                    viewModel.updateCampaign(editing.id, title, desc, goal, editing.currency.ifBlank { currency }, deadline)
                } else {
                    viewModel.launchCampaign(title, desc, fund, goal, currency, deadline)
                }
                showLaunchCampaignDialog = false
                editingCampaign = null
            }
        )
    }

    deletingCampaign?.let { target ->
        ConfirmDeleteDialog(
            title = tr("Delete Campaign", "Supprimer la campagne", "حذف الحملة"),
            message = tr(
                "Permanently remove \"${target.title}\"? Existing verified donations stay in the ledger.",
                "Supprimer définitivement « ${target.title} » ? Les dons vérifiés restent conservés.",
                "هل تريد حذف \"${target.title}\" نهائيًا؟ ستبقى التبرعات الموثقة في السجل."
            ),
            confirmLabel = tr("Delete", "Supprimer", "حذف"),
            onDismiss = { deletingCampaign = null },
            onConfirm = {
                viewModel.deleteCampaign(target.id)
                deletingCampaign = null
            }
        )
    }

    if (showPaymentSettingsDialog) {
        PaymentSettingsDialog(
            initial = paymentSettings,
            onDismiss = { showPaymentSettingsDialog = false },
            onSave = { updated ->
                viewModel.savePaymentSettings(updated)
                showPaymentSettingsDialog = false
            }
        )
    }
}

@Composable
private fun PaymentInstructionsCard(
    settings: PaymentSettings,
    isAdmin: Boolean,
    onEditAccounts: () -> Unit,
    onStartDonation: () -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current

    val copyText: (String, String) -> Unit = { label, value ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, value))
        Toast.makeText(
            context,
            trText(appLanguage, "Copied $label: $value", "$label copié : $value", "تم نسخ $label: $value"),
            Toast.LENGTH_SHORT
        ).show()
    }

    val dialUssd: (String) -> Unit = { code ->
        val encoded = Uri.encode(code)
        try {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$encoded")))
        } catch (_: Exception) {
            Toast.makeText(
                context,
                trText(appLanguage, "Dial $code in your phone app", "Composez $code dans l'application Téléphone", "اطلب الرمز $code من تطبيق الهاتف"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth().testTag("payment_instructions_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = tr("How to Pay (Baitul Mal)", "Comment payer (Baitul Mal)", "طريقة الدفع (بيت المال)"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(
                                "1. Transfer  ·  2. Copy SMS receipt  ·  3. Send for review",
                                "1. Transférer  ·  2. Copier le SMS  ·  3. Envoyer pour revue",
                                "١. حوّل  ·  ٢. انسخ رسالة الإيصال  ·  ٣. أرسل للمراجعة"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isAdmin) {
                    TextButton(
                        onClick = onEditAccounts,
                        modifier = Modifier.testTag("edit_payment_accounts_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Edit", "Modifier", "تعديل"))
                    }
                }
            }

            if (settings.instructions.isNotBlank()) {
                Text(
                    text = settings.instructions,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!settings.hasAnyAccountConfigured) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isAdmin) {
                                tr(
                                    "Set up your MTN MoMo, Orange Money, or bank account details so members know where to send funds.",
                                    "Configurez vos comptes MTN MoMo, Orange Money ou bancaires pour les membres.",
                                    "أضف بيانات MTN MoMo أو Orange Money أو الحساب البنكي ليتمكن الأعضاء من التحويل."
                                )
                            } else {
                                tr(
                                    "Official mosque payment account details are being configured by leadership.",
                                    "Les comptes officiels de la mosquée sont en cours de configuration.",
                                    "تقوم إدارة المسجد حاليًا بإعداد حسابات الدفع الرسمية."
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isAdmin) {
                            FilledTonalButton(
                                onClick = onEditAccounts,
                                modifier = Modifier.testTag("setup_payment_accounts_button")
                            ) {
                                Text(tr("Configure Accounts", "Configurer les comptes", "إعداد الحسابات"))
                            }
                        }
                    }
                }
            } else {
                if (settings.mtnMomoNumber.isNotBlank()) {
                    PaymentAccountTile(
                        title = "MTN Mobile Money",
                        accountName = settings.mtnMomoName.ifBlank { tr("Baitul Mal Account", "Compte Baitul Mal", "حساب بيت المال") },
                        accountNumber = settings.mtnMomoNumber,
                        ussdCode = settings.mtnUssdCode.ifBlank { "*126#" },
                        onCopy = { copyText("MTN MoMo", settings.mtnMomoNumber) },
                        onDial = { dialUssd(settings.mtnUssdCode.ifBlank { "*126#" }) }
                    )
                }
                if (settings.orangeMoneyNumber.isNotBlank()) {
                    PaymentAccountTile(
                        title = "Orange Money",
                        accountName = settings.orangeMoneyName.ifBlank { tr("Baitul Mal Account", "Compte Baitul Mal", "حساب بيت المال") },
                        accountNumber = settings.orangeMoneyNumber,
                        ussdCode = settings.orangeUssdCode.ifBlank { "#150#" },
                        onCopy = { copyText("Orange Money", settings.orangeMoneyNumber) },
                        onDial = { dialUssd(settings.orangeUssdCode.ifBlank { "#150#" }) }
                    )
                }
                if (settings.bankAccountNumber.isNotBlank()) {
                    PaymentAccountTile(
                        title = settings.bankName.ifBlank { tr("Bank Transfer", "Virement bancaire", "تحويل بنكي") },
                        accountName = settings.bankAccountName.ifBlank { tr("Masjidul Umar Baitul Mal", "Baitul Mal Masjidul Umar", "بيت مال مسجد عمر") },
                        accountNumber = settings.bankAccountNumber,
                        ussdCode = "",
                        subtitle = settings.bankNotes,
                        onCopy = { copyText(trText(appLanguage, "Account Number", "Numéro de compte", "رقم الحساب"), settings.bankAccountNumber) },
                        onDial = null
                    )
                }
                Button(
                    onClick = onStartDonation,
                    modifier = Modifier.fillMaxWidth().testTag("paste_receipt_cta_button")
                ) {
                    Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Already Paid? Paste Receipt Message", "Déjà payé ? Coller le SMS de reçu", "هل دفعت بالفعل؟ الصق رسالة الإيصال"))
                }
            }
        }
    }
}

@Composable
private fun PaymentAccountTile(
    title: String,
    accountName: String,
    accountNumber: String,
    ussdCode: String,
    subtitle: String = "",
    onCopy: () -> Unit,
    onDial: (() -> Unit)?
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (ussdCode.isNotBlank()) Icons.Rounded.PhoneAndroid else Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                if (ussdCode.isNotBlank()) {
                    InfoBadge(
                        label = "USSD $ussdCode",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Text(
                text = accountNumber,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = tr("Name: $accountName", "Nom : $accountName", "الاسم: $accountName"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onCopy) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Copy Number", "Copier le numéro", "نسخ الرقم"))
                }
                if (onDial != null && ussdCode.isNotBlank()) {
                    FilledTonalButton(onClick = onDial) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Dial $ussdCode", "Composer $ussdCode", "اتصال $ussdCode"))
                    }
                }
            }
        }
    }
}

@Composable
private fun BaitulMalCampaignCard(
    campaign: BaitulMalCampaign,
    fallbackCurrency: String,
    isAdmin: Boolean,
    onContribute: () -> Unit,
    onEdit: () -> Unit,
    onToggleClose: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val displayCurrency = campaign.currency.ifBlank { fallbackCurrency }
    val goal = campaign.goalCents.coerceAtLeast(100L)
    val progress = (campaign.raisedCents.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val pct = (progress * 100).toInt()
    val fund = FundType.safeValueOf(campaign.fundType)
    val isArchived = campaign.status == "ARCHIVED"

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isArchived) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.surfaceContainerLowest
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    InfoBadge(
                        label = localizedFundType(fund),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (campaign.status != "ACTIVE") {
                        InfoBadge(
                            label = if (isArchived) tr("Archived", "Archivé", "مؤرشف") else tr("Closed", "Fermé", "مغلق"),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tr("Due ${campaign.deadlineLabel}", "Échéance ${campaign.deadlineLabel}", "الموعد: ${campaign.deadlineLabel}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isAdmin) {
                        AdminLifecycleMenu(
                            tagPrefix = "camp_${campaign.id}",
                            status = campaign.status,
                            supportsCloseToggle = true,
                            onEdit = onEdit,
                            onToggleClose = onToggleClose,
                            onToggleArchive = onToggleArchive,
                            onDelete = onDelete
                        )
                    }
                }
            }
            Text(
                text = campaign.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = campaign.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(MaterialTheme.shapes.extraSmall),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = tr(
                            "${formatMoneyFromCents(campaign.raisedCents, displayCurrency)} verified ($pct%)",
                            "${formatMoneyFromCents(campaign.raisedCents, displayCurrency)} vérifiés ($pct%)",
                            "${formatMoneyFromCents(campaign.raisedCents, displayCurrency)} موثق ($pct%)"
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(
                            "Goal ${formatMoneyFromCents(goal, displayCurrency)}",
                            "Objectif ${formatMoneyFromCents(goal, displayCurrency)}",
                            "الهدف ${formatMoneyFromCents(goal, displayCurrency)}"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onContribute,
                    enabled = campaign.status == "ACTIVE",
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("contribute_campaign_${campaign.id}")
                ) {
                    Text(
                        when (campaign.status) {
                            "ACTIVE" -> tr("Contribute", "Contribuer", "مساهمة")
                            "ARCHIVED" -> tr("Archived", "Archivé", "مؤرشف")
                            else -> tr("Closed", "Fermé", "مغلق")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ZakatCalculatorCard(
    currencyCode: String,
    nisabAmount: Double,
    onPledgeZakat: (Double) -> Unit
) {
    val sym = currencyDisplaySymbol(currencyCode)
    var cashText by remember { mutableStateOf("") }
    var goldText by remember { mutableStateOf("") }
    var investText by remember { mutableStateOf("") }
    var debtsText by remember { mutableStateOf("") }

    val cash = cashText.toDoubleOrNull() ?: 0.0
    val gold = goldText.toDoubleOrNull() ?: 0.0
    val invest = investText.toDoubleOrNull() ?: 0.0
    val debts = debtsText.toDoubleOrNull() ?: 0.0
    val breakdown = computeZakatBreakdown(cash, gold, invest, debts, nisabAmount)
    val netZakatable = breakdown.netZakatable
    val meetsNisab = breakdown.meetsNisab
    val zakatDue = breakdown.zakatDue

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = tr("Zakat al-Mal Calculator", "Calculateur de Zakat al-Mal", "حاسبة زكاة المال"),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = tr(
                    "Nisab reference: ${formatMoney(nisabAmount, currencyCode)} · Rate: 2.5% of eligible net wealth",
                    "Nisab de référence : ${formatMoney(nisabAmount, currencyCode)} · Taux : 2,5 % du patrimoine net",
                    "النصاب المرجعي: ${formatMoney(nisabAmount, currencyCode)} · النسبة: ٢.٥٪ من صافي المال"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cashText,
                    onValueChange = { cashText = it },
                    label = { Text(tr("Cash & Bank ($sym)", "Espèces & Banque ($sym)", "نقد وبنك ($sym)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("zakat_cash_input")
                )
                OutlinedTextField(
                    value = goldText,
                    onValueChange = { goldText = it },
                    label = { Text(tr("Gold / Silver ($sym)", "Or / Argent ($sym)", "ذهب / فضة ($sym)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = investText,
                    onValueChange = { investText = it },
                    label = { Text(tr("Investments ($sym)", "Investissements ($sym)", "استثمارات ($sym)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = debtsText,
                    onValueChange = { debtsText = it },
                    label = { Text(tr("Debts ($sym)", "Dettes ($sym)", "ديون ($sym)")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = tr("Net Eligible: ${formatMoney(netZakatable, currencyCode)}", "Montant éligible : ${formatMoney(netZakatable, currencyCode)}", "الصافي الخاضع للزكاة: ${formatMoney(netZakatable, currencyCode)}"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = if (meetsNisab) tr("Zakat Due: ${formatMoney(zakatDue, currencyCode)}", "Zakat due : ${formatMoney(zakatDue, currencyCode)}", "الزكاة الواجبة: ${formatMoney(zakatDue, currencyCode)}")
                        else tr("Below Nisab threshold", "Sous le seuil du Nisab", "أقل من حد النصاب"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Button(
                    onClick = { onPledgeZakat(zakatDue) },
                    enabled = zakatDue >= 1.0,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("pledge_zakat_button")
                ) {
                    Text(tr("Pay Zakat", "Payer la Zakat", "أداء الزكاة"))
                }
            }
        }
    }
}

@Composable
private fun FinancialReportCard(report: FinancialReport, fallbackCurrency: String) {
    val displayCurrency = report.currency.ifBlank { fallbackCurrency }
    val net = report.incomeCents - report.expenseCents
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(report.periodLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                InfoBadge(
                    label = if (net >= 0) tr("Net +${formatMoneyFromCents(net, displayCurrency)}", "Solde +${formatMoneyFromCents(net, displayCurrency)}", "الصافي +${formatMoneyFromCents(net, displayCurrency)}")
                    else tr("Net ${formatMoneyFromCents(net, displayCurrency)}", "Solde ${formatMoneyFromCents(net, displayCurrency)}", "الصافي ${formatMoneyFromCents(net, displayCurrency)}"),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricCol(tr("Income", "Revenus", "الإيرادات"), formatMoneyFromCents(report.incomeCents, displayCurrency))
                MetricCol(tr("Expenses", "Dépenses", "المصروفات"), formatMoneyFromCents(report.expenseCents, displayCurrency))
                MetricCol(tr("Zakat Disbursed", "Zakat versée", "الزكاة الموزعة"), formatMoneyFromCents(report.zakatDistributedCents, displayCurrency))
            }
            Text(report.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MetricCol(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DonationRowCard(donation: DonationRecord) {
    val fund = FundType.safeValueOf(donation.fundType)
    val method = PaymentMethod.safeValueOf(donation.paymentMethod)
    val displayCurrency = donation.currency.ifBlank { "USD" }
    val statusLabel = when (donation.status) {
        "VERIFIED" -> tr("Verified", "Vérifié", "موثق")
        "PENDING_REVIEW" -> tr("Pending Review", "En attente", "قيد المراجعة")
        "REJECTED" -> tr("Declined", "Refusé", "مرفوض")
        else -> tr("Recorded", "Enregistré", "مسجل")
    }
    val statusBg = when (donation.status) {
        "VERIFIED", "RECORDED" -> MaterialTheme.colorScheme.primaryContainer
        "REJECTED" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val statusFg = when (donation.status) {
        "VERIFIED", "RECORDED" -> MaterialTheme.colorScheme.onPrimaryContainer
        "REJECTED" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(statusBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (donation.status == "VERIFIED") Icons.Rounded.CheckCircle else Icons.Rounded.HourglassTop,
                        contentDescription = null,
                        tint = statusFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(localizedFundType(fund), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = "${localizedPaymentMethodShort(method)} · ${donation.dateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatMoneyFromCents(donation.amountCents, displayCurrency),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    InfoBadge(label = statusLabel, containerColor = statusBg, contentColor = statusFg)
                }
            }
            if (donation.transactionRef.isNotBlank()) {
                Text(
                    text = tr("Ref: ${donation.transactionRef}", "Réf : ${donation.transactionRef}", "المرجع: ${donation.transactionRef}"),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (donation.reviewNote.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = statusBg.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr("Admin: ${donation.reviewNote}", "Admin : ${donation.reviewNote}", "الإدارة: ${donation.reviewNote}"),
                        style = MaterialTheme.typography.bodySmall,
                        color = statusFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SubmitDonationReceiptDialog(
    defaultName: String,
    initialFund: FundType,
    initialAmount: String,
    campaignTitle: String? = null,
    settings: PaymentSettings,
    onDismiss: () -> Unit,
    onSubmit: (String, FundType, Double, PaymentMethod, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val currency = settings.currencyCode.ifBlank { "XAF" }
    val sym = currencyDisplaySymbol(currency)

    var step by remember { mutableIntStateOf(1) }
    var donorName by remember { mutableStateOf(defaultName) }
    var fundType by remember { mutableStateOf(initialFund) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.MTN_MOMO) }
    var amountText by remember { mutableStateOf(initialAmount) }
    var receiptMessage by remember { mutableStateOf("") }
    var transactionRef by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull() ?: 0.0

    val accountName = when (paymentMethod) {
        PaymentMethod.MTN_MOMO -> settings.mtnMomoName
        PaymentMethod.ORANGE_MONEY -> settings.orangeMoneyName
        PaymentMethod.BANK_TRANSFER -> settings.bankAccountName
        else -> ""
    }
    val accountNumber = when (paymentMethod) {
        PaymentMethod.MTN_MOMO -> settings.mtnMomoNumber
        PaymentMethod.ORANGE_MONEY -> settings.orangeMoneyNumber
        PaymentMethod.BANK_TRANSFER -> settings.bankAccountNumber
        else -> ""
    }
    val ussdCode = when (paymentMethod) {
        PaymentMethod.MTN_MOMO -> settings.mtnUssdCode.ifBlank { "*126#" }
        PaymentMethod.ORANGE_MONEY -> settings.orangeUssdCode.ifBlank { "#150#" }
        else -> ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (step == 1) tr("Step 1: Send Payment", "Étape 1 : Envoyer le paiement", "الخطوة ١: إرسال الدفعة")
                    else tr("Step 2: Paste Receipt SMS", "Étape 2 : Coller le SMS de reçu", "الخطوة ٢: لصق رسالة الإيصال"),
                    style = MaterialTheme.typography.headlineSmall
                )
                LinearProgressIndicator(
                    progress = { if (step == 1) 0.5f else 1f },
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(MaterialTheme.shapes.extraSmall)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!campaignTitle.isNullOrBlank()) {
                    InfoBadge(
                        label = tr("Campaign: $campaignTitle", "Campagne : $campaignTitle", "الحملة: $campaignTitle"),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                if (step == 1) {
                    OutlinedTextField(
                        value = donorName,
                        onValueChange = { donorName = it },
                        label = { Text(tr("Donor Name", "Nom du donateur", "اسم المتبرع")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text(tr("Amount ($sym)", "Montant ($sym)", "المبلغ ($sym)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("donation_amount_input")
                    )
                    Text(tr("Fund Type", "Type de fonds", "نوع التبرع"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FundType.entries.forEach { fund ->
                            FilterChip(selected = fundType == fund, onClick = { fundType = fund }, label = { Text(localizedFundType(fund)) })
                        }
                    }
                    Text(tr("Payment Method", "Mode de paiement", "طريقة الدفع"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            PaymentMethod.MTN_MOMO,
                            PaymentMethod.ORANGE_MONEY,
                            PaymentMethod.BANK_TRANSFER,
                            PaymentMethod.CASH
                        ).forEach { method ->
                            FilterChip(
                                selected = paymentMethod == method,
                                onClick = { paymentMethod = method },
                                label = { Text(localizedPaymentMethodShort(method)) }
                            )
                        }
                    }

                    // Show exact destination account details inline
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = localizedPaymentMethodLabel(paymentMethod),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (accountNumber.isNotBlank()) {
                                Text(
                                    text = accountNumber,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (accountName.isNotBlank()) {
                                    Text(tr("Account Name: $accountName", "Titulaire : $accountName", "اسم الحساب: $accountName"), style = MaterialTheme.typography.bodySmall)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        clipboard?.setPrimaryClip(ClipData.newPlainText(paymentMethod.shortLabel, accountNumber))
                                        Toast.makeText(
                                            context,
                                            trText(appLanguage, "Copied: $accountNumber", "Copié : $accountNumber", "تم النسخ: $accountNumber"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Copy", "Copier", "نسخ"))
                                    }
                                    if (ussdCode.isNotBlank()) {
                                        FilledTonalButton(onClick = {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(ussdCode)}")))
                                            } catch (_: Exception) {
                                                Toast.makeText(
                                                    context,
                                                    trText(appLanguage, "Dial $ussdCode", "Composer $ussdCode", "اطلب $ussdCode"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }) {
                                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(tr("Dial $ussdCode", "Composer $ussdCode", "اتصال $ussdCode"))
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = if (paymentMethod == PaymentMethod.CASH) {
                                        tr(
                                            "Hand your cash contribution to the Baitul Mal desk and paste/type your receipt note on the next step.",
                                            "Remettez votre don en espèces au bureau Baitul Mal puis notez le reçu à l'étape suivante.",
                                            "سلّم تبرعك النقدي لمكتب بيت المال ثم اكتب ملاحظة الإيصال في الخطوة التالية."
                                        )
                                    } else {
                                        tr(
                                            "Account number not yet configured by Admin. You can still submit a transfer receipt note on the next step.",
                                            "Numéro de compte non encore configuré. Vous pouvez tout de même envoyer une note de reçu.",
                                            "لم يتم ضبط رقم الحساب بعد. لا يزال بإمكانك إرسال ملاحظة الإيصال في الخطوة التالية."
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = tr(
                            "Copy the confirmation SMS you received after dialing ${ussdCode.ifBlank { "your transfer" }}, then paste it below for Admin verification.",
                            "Copiez le SMS de confirmation reçu après ${ussdCode.ifBlank { "votre transfert" }}, puis collez-le ci-dessous.",
                            "انسخ رسالة التأكيد التي وصلتك بعد ${ussdCode.ifBlank { "التحويل" }} ثم الصقها أدناه للتحقق."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FilledTonalButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty().trim()
                            if (clipText.isNotEmpty()) {
                                receiptMessage = clipText.take(1000)
                                val extracted = extractTransactionRef(clipText)
                                if (extracted.isNotBlank() && transactionRef.isBlank()) {
                                    transactionRef = extracted
                                }
                                Toast.makeText(
                                    context,
                                    trText(appLanguage, "Receipt message pasted!", "Reçu collé !", "تم لصق رسالة الإيصال!"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    trText(appLanguage, "Clipboard is empty — copy your SMS first.", "Presse-papiers vide — copiez d'abord votre SMS.", "الحافظة فارغة — انسخ الرسالة أولًا."),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("paste_clipboard_receipt_button")
                    ) {
                        Icon(Icons.Rounded.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Paste Receipt from Clipboard", "Coller le reçu depuis le presse-papiers", "لصق الإيصال من الحافظة"))
                    }
                    OutlinedTextField(
                        value = receiptMessage,
                        onValueChange = {
                            receiptMessage = it.take(1000)
                            if (transactionRef.isBlank()) {
                                val extracted = extractTransactionRef(it)
                                if (extracted.isNotBlank()) transactionRef = extracted
                            }
                        },
                        label = { Text(tr("USSD / SMS Receipt Message *", "Message SMS / USSD de reçu *", "رسالة إيصال USSD / SMS *")) },
                        placeholder = { Text(tr("e.g. You have transferred 25,000 FCFA to... Financial Transaction Id: 123456789", "ex. Transfert de 25 000 FCFA... ID transaction : 123456789", "مثال: تم تحويل 25,000 فرنك... رقم العملية: 123456789")) },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth().testTag("donation_receipt_input")
                    )
                    OutlinedTextField(
                        value = transactionRef,
                        onValueChange = { transactionRef = it.take(120) },
                        label = { Text(tr("Transaction Ref / ID (auto-detected)", "Réf / ID transaction (auto)", "رقم المرجع (تلقائي)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("donation_tx_ref_input")
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it.take(300) },
                        label = { Text(tr("Intention / Note (optional)", "Intention / Note (optionnel)", "النية / ملاحظة (اختياري)")) },
                        minLines = 1,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (step == 1) {
                Button(
                    onClick = { step = 2 },
                    enabled = donorName.trim().length >= 2 && amount >= 1.0,
                    modifier = Modifier.testTag("donation_next_step_button")
                ) {
                    Text(tr("I've Paid · Next", "J'ai payé · Suivant", "لقد دفعت · التالي"))
                }
            } else {
                Button(
                    onClick = {
                        onSubmit(donorName, fundType, amount, paymentMethod, receiptMessage, transactionRef, note)
                    },
                    enabled = receiptMessage.trim().length >= 6,
                    modifier = Modifier.testTag("submit_donation_button")
                ) {
                    Text(tr("Send for Review", "Envoyer pour revue", "إرسال للمراجعة"))
                }
            }
        },
        dismissButton = {
            if (step == 2) {
                TextButton(onClick = { step = 1 }) { Text(tr("Back", "Retour", "رجوع")) }
            } else {
                TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) }
            }
        }
    )
}

@Composable
private fun LaunchCampaignDialog(
    initial: BaitulMalCampaign? = null,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, FundType, Double, String) -> Unit
) {
    val activeCurrency = initial?.currency?.ifBlank { currencyCode } ?: currencyCode
    val sym = currencyDisplaySymbol(activeCurrency)
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var fundType by remember(initial?.id) {
        mutableStateOf(FundType.safeValueOf(initial?.fundType))
    }
    var goalText by remember(initial?.id) {
        mutableStateOf(
            if (initial != null) (initial.goalCents / 100L).toString()
            else if (activeCurrency == "XAF") "1000000" else "5000"
        )
    }
    var deadline by remember(initial?.id) { mutableStateOf(initial?.deadlineLabel ?: "End of Month") }

    val campaignFunds = listOf(
        FundType.ZAKAT_AL_MAL,
        FundType.ZAKAT_AL_FITR,
        FundType.SADAQAH,
        FundType.WAQF,
        FundType.COMMUNITY_CARE,
        FundType.GENERAL
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial != null) tr("Edit Baitul Mal Campaign", "Modifier la campagne", "تعديل حملة بيت المال")
                else tr("Launch Baitul Mal Campaign", "Lancer une campagne", "إطلاق حملة بيت المال"),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(tr("Campaign Title", "Titre de la campagne", "عنوان الحملة")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("campaign_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(tr("Purpose & Distribution Plan", "Objectif et plan de distribution", "الغرض وخطة التوزيع")) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("campaign_desc_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it },
                        label = { Text(tr("Goal ($sym)", "Objectif ($sym)", "الهدف ($sym)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        label = { Text(tr("Deadline", "Échéance", "الموعد النهائي")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (initial == null) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        campaignFunds.forEach { fund ->
                            FilterChip(selected = fundType == fund, onClick = { fundType = fund }, label = { Text(localizedFundType(fund)) })
                        }
                    }
                }
            }
        },
        confirmButton = {
            val goal = goalText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = { onSubmit(title, description, fundType, goal, deadline) },
                enabled = title.trim().length >= 3 && description.trim().length >= 5 && goal >= 1.0,
                modifier = Modifier.testTag("submit_campaign_button")
            ) { Text(if (initial != null) tr("Save Changes", "Enregistrer", "حفظ التغييرات") else tr("Launch", "Lancer", "إطلاق")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}

@Composable
private fun PublishReportDialog(
    currencyCode: String,
    onDismiss: () -> Unit,
    onSubmit: (String, Double, Double, Double, String) -> Unit
) {
    val sym = currencyDisplaySymbol(currencyCode)
    var period by remember { mutableStateOf("December 2026") }
    var income by remember { mutableStateOf("") }
    var expense by remember { mutableStateOf("") }
    var zakat by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Publish Financial Report", "Publier un rapport financier", "نشر تقرير مالي"), style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text(tr("Reporting Period", "Période", "الفترة المالية")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = income, onValueChange = { income = it }, label = { Text(tr("Total Income ($sym)", "Revenus totaux ($sym)", "إجمالي الإيرادات ($sym)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = expense, onValueChange = { expense = it }, label = { Text(tr("Total Expenses ($sym)", "Dépenses totales ($sym)", "إجمالي المصروفات ($sym)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = zakat, onValueChange = { zakat = it }, label = { Text(tr("Zakat Disbursed ($sym)", "Zakat versée ($sym)", "الزكاة الموزعة ($sym)")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text(tr("Summary & Notes", "Résumé et notes", "الملخص والملاحظات")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        period,
                        income.toDoubleOrNull() ?: 0.0,
                        expense.toDoubleOrNull() ?: 0.0,
                        zakat.toDoubleOrNull() ?: 0.0,
                        summary
                    )
                },
                enabled = period.trim().length >= 3 && summary.trim().length >= 5,
                modifier = Modifier.testTag("submit_report_button")
            ) { Text(tr("Publish", "Publier", "نشر")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel", "Annuler", "إلغاء")) } }
    )
}

@Composable
internal fun localizedFundType(fund: FundType): String = when (fund) {
    FundType.ZAKAT_AL_MAL -> tr(fund.label, "Zakat al-Mal", "زكاة المال")
    FundType.ZAKAT_AL_FITR -> tr(fund.label, "Zakat al-Fitr", "زكاة الفطر")
    FundType.SADAQAH -> tr(fund.label, "Sadaqa", "صدقة")
    FundType.GENERAL -> tr(fund.label, "Fonds général", "الصندوق العام")
    FundType.WAQF -> tr(fund.label, "Dotation Waqf", "وقف")
    FundType.EDUCATION -> tr(fund.label, "Madarassatu", "التعليم")
    FundType.COMMUNITY_CARE -> tr(fund.label, "Soutien communautaire", "رعاية المجتمع")
}

@Composable
internal fun localizedPaymentMethodShort(method: PaymentMethod): String = when (method) {
    PaymentMethod.MTN_MOMO -> tr(method.shortLabel, "MTN MoMo", "MTN MoMo")
    PaymentMethod.ORANGE_MONEY -> tr(method.shortLabel, "Orange Money", "Orange Money")
    PaymentMethod.BANK_TRANSFER -> tr(method.shortLabel, "Virement", "تحويل بنكي")
    PaymentMethod.CASH -> tr(method.shortLabel, "Espèces", "نقدًا")
    PaymentMethod.OTHER -> tr(method.shortLabel, "Autre", "أخرى")
}

@Composable
private fun localizedPaymentMethodLabel(method: PaymentMethod): String = when (method) {
    PaymentMethod.MTN_MOMO -> tr(method.label, "MTN Mobile Money", "MTN Mobile Money")
    PaymentMethod.ORANGE_MONEY -> tr(method.label, "Orange Money", "Orange Money")
    PaymentMethod.BANK_TRANSFER -> tr(method.label, "Virement bancaire", "تحويل بنكي")
    PaymentMethod.CASH -> tr(method.label, "Espèces à la mosquée", "نقدًا في المسجد")
    PaymentMethod.OTHER -> tr(method.label, "Autre méthode", "طريقة أخرى")
}
