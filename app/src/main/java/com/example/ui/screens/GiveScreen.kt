package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ReceiptLong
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BaitulMalCampaign
import com.example.data.DonationRecord
import com.example.data.FinancialReport
import com.example.data.FundType
import com.example.data.UiState
import com.example.ui.MasjidViewModel
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FundDonutChart
import com.example.ui.components.FundSlice
import com.example.ui.components.InfoBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatUsd
import com.example.ui.components.formatUsdFromCents

private const val NISAB_USD = 5750.0 // Approximate silver/gold Nisab reference

@Composable
fun GiveScreen(viewModel: MasjidViewModel) {
    val donationsState by viewModel.donationsState.collectAsStateWithLifecycle()
    val reportsState by viewModel.financialReportsState.collectAsStateWithLifecycle()
    val campaignsState by viewModel.campaignsState.collectAsStateWithLifecycle()

    var showDonateDialog by remember { mutableStateOf(false) }
    var prefillFund by remember { mutableStateOf(FundType.ZAKAT_AL_MAL) }
    var prefillAmount by remember { mutableStateOf("") }
    var selectedCampaignId by remember { mutableStateOf<String?>(null) }
    var selectedCampaignTitle by remember { mutableStateOf<String?>(null) }
    var showZakatCalculator by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showLaunchCampaignDialog by remember { mutableStateOf(false) }

    val donations = (donationsState as? UiState.Success)?.data ?: emptyList()
    val totalCents = donations.sumOf { it.amountCents }

    val colorPrimary = MaterialTheme.colorScheme.primary
    val colorSecondary = MaterialTheme.colorScheme.secondary
    val colorTertiary = MaterialTheme.colorScheme.tertiary
    val colorSage = MaterialTheme.colorScheme.outline

    val slices = remember(donations, colorPrimary, colorSecondary, colorTertiary, colorSage) {
        val grouped = donations.groupBy { FundType.safeValueOf(it.fundType) }
        val zakatTotal = (grouped[FundType.ZAKAT_AL_MAL]?.sumOf { it.amountCents } ?: 0L) +
            (grouped[FundType.ZAKAT_AL_FITR]?.sumOf { it.amountCents } ?: 0L)
        listOf(
            FundSlice("Zakat", zakatTotal, colorPrimary),
            FundSlice("Sadaqah & Aid", ((grouped[FundType.SADAQAH]?.sumOf { it.amountCents } ?: 0L) + (grouped[FundType.COMMUNITY_CARE]?.sumOf { it.amountCents } ?: 0L)), colorSecondary),
            FundSlice("General", grouped[FundType.GENERAL]?.sumOf { it.amountCents } ?: 0L, colorTertiary),
            FundSlice("Waqf & Edu", ((grouped[FundType.WAQF]?.sumOf { it.amountCents } ?: 0L) + (grouped[FundType.EDUCATION]?.sumOf { it.amountCents } ?: 0L)), colorSage)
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
                        text = "Baitul Mal & Giving",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Zakat al-Fitr, Zakat al-Mal, Sadaqah & transparent mosque stewardship",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "MY RECORDED GIVING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = formatUsdFromCents(totalCents),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            InfoBadge(
                                label = "${donations.size} entries",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        FundDonutChart(
                            slices = slices,
                            totalLabel = formatUsdFromCents(totalCents)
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
                                Text("Record Gift")
                            }
                            FilledTonalButton(
                                onClick = { showZakatCalculator = !showZakatCalculator },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("toggle_zakat_calc_button")
                            ) {
                                Icon(Icons.Rounded.Calculate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Zakat Calc")
                            }
                        }
                    }
                }
            }

            // Interactive Zakat Calculator
            if (showZakatCalculator) {
                item {
                    ZakatCalculatorCard(
                        onPledgeZakat = { calculatedAmount ->
                            prefillFund = FundType.ZAKAT_AL_MAL
                            prefillAmount = String.format(java.util.Locale.US, "%.2f", calculatedAmount)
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
                    title = "Baitul Mal Campaigns",
                    subtitle = if (viewModel.adminAccess) "Launch & manage Zakat al-Fitr / al-Mal drives" else "Active official drives managed by leadership",
                    actionLabel = if (viewModel.adminAccess) "Launch" else null,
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
                        title = "Campaigns unavailable",
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.Campaign,
                                title = "No active campaigns yet",
                                message = "Mosque admins launch official Zakat al-Fitr, Zakat al-Mal, and community relief campaigns here.",
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showLaunchCampaignDialog = true },
                                            modifier = Modifier.testTag("empty_launch_campaign_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Launch Campaign")
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        items(state.data, key = { it.id }) { campaign ->
                            BaitulMalCampaignCard(
                                campaign = campaign,
                                onContribute = {
                                    prefillFund = FundType.safeValueOf(campaign.fundType)
                                    prefillAmount = ""
                                    selectedCampaignId = campaign.id
                                    selectedCampaignTitle = campaign.title
                                    showDonateDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // Transparency & Financial Reports
            item {
                SectionHeader(
                    title = "Financial Transparency",
                    subtitle = "Published income, expenses & Zakat disbursement",
                    actionLabel = if (viewModel.adminAccess) "Publish" else null,
                    onActionClick = if (viewModel.adminAccess) {
                        { showReportDialog = true }
                    } else null
                )
            }

            when (val state = reportsState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Assessment,
                        title = "Reports unavailable",
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.AccountBalance,
                                title = "No reports published yet",
                                message = "Monthly income, expense summaries, and Zakat disbursements will appear here for full accountability.",
                                action = if (viewModel.adminAccess) {
                                    {
                                        FilledTonalButton(
                                            onClick = { showReportDialog = true },
                                            modifier = Modifier.testTag("empty_publish_report_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Publish Report")
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        items(state.data, key = { it.id }) { report ->
                            FinancialReportCard(report)
                        }
                    }
                }
            }

            // Personal Donation Ledger
            item {
                SectionHeader(
                    title = "My Giving History",
                    subtitle = "Private ledger visible only to you and treasury admins"
                )
            }

            when (val state = donationsState) {
                is UiState.Loading -> item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                is UiState.Error -> item {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "Unable to load history",
                        message = state.message
                    )
                }
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Rounded.ReceiptLong,
                                title = "No contributions recorded yet",
                                message = "Log your Sadaqah, Zakat, or Waqf pledge to keep a personal record."
                            )
                        }
                    } else {
                        items(state.data, key = { it.id }) { donation ->
                            DonationRowCard(donation)
                        }
                    }
                }
            }
        }
    }

    if (showDonateDialog) {
        RecordDonationDialog(
            defaultName = viewModel.currentUserName,
            initialFund = prefillFund,
            initialAmount = prefillAmount,
            campaignTitle = selectedCampaignTitle,
            onDismiss = { showDonateDialog = false },
            onSubmit = { donor, fund, amount, note ->
                viewModel.recordDonation(donor, fund, amount, note, selectedCampaignId)
                showDonateDialog = false
            }
        )
    }

    if (showReportDialog) {
        PublishReportDialog(
            onDismiss = { showReportDialog = false },
            onSubmit = { period, income, expense, zakat, summary ->
                viewModel.publishFinancialReport(period, income, expense, zakat, summary)
                showReportDialog = false
            }
        )
    }

    if (showLaunchCampaignDialog) {
        LaunchCampaignDialog(
            onDismiss = { showLaunchCampaignDialog = false },
            onSubmit = { title, desc, fund, goal, deadline ->
                viewModel.launchCampaign(title, desc, fund, goal, deadline)
                showLaunchCampaignDialog = false
            }
        )
    }
}

@Composable
private fun BaitulMalCampaignCard(
    campaign: BaitulMalCampaign,
    onContribute: () -> Unit
) {
    val goal = campaign.goalCents.coerceAtLeast(100L)
    val progress = (campaign.raisedCents.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val pct = (progress * 100).toInt()
    val fund = FundType.safeValueOf(campaign.fundType)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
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
                InfoBadge(
                    label = fund.label,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Due ${campaign.deadlineLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
                        text = "${formatUsdFromCents(campaign.raisedCents)} raised ($pct%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Goal ${formatUsdFromCents(goal)}",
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
                    Text(if (campaign.status == "ACTIVE") "Contribute" else "Closed")
                }
            }
        }
    }
}

@Composable
private fun ZakatCalculatorCard(
    onPledgeZakat: (Double) -> Unit
) {
    var cashText by remember { mutableStateOf("") }
    var goldText by remember { mutableStateOf("") }
    var investText by remember { mutableStateOf("") }
    var debtsText by remember { mutableStateOf("") }

    val cash = cashText.toDoubleOrNull() ?: 0.0
    val gold = goldText.toDoubleOrNull() ?: 0.0
    val invest = investText.toDoubleOrNull() ?: 0.0
    val debts = debtsText.toDoubleOrNull() ?: 0.0
    val netZakatable = (cash + gold + invest - debts).coerceAtLeast(0.0)
    val meetsNisab = netZakatable >= NISAB_USD
    val zakatDue = if (meetsNisab) netZakatable * 0.025 else 0.0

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
                text = "Zakat al-Mal Calculator",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = "Nisab reference: ${formatUsd(NISAB_USD)} · Rate: 2.5% of eligible net wealth",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cashText,
                    onValueChange = { cashText = it },
                    label = { Text("Cash & Bank ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("zakat_cash_input")
                )
                OutlinedTextField(
                    value = goldText,
                    onValueChange = { goldText = it },
                    label = { Text("Gold / Silver ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = investText,
                    onValueChange = { investText = it },
                    label = { Text("Investments ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = debtsText,
                    onValueChange = { debtsText = it },
                    label = { Text("Short-Term Debts ($)") },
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
                        text = "Net Eligible: ${formatUsd(netZakatable)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = if (meetsNisab) "Zakat Due: ${formatUsd(zakatDue)}" else "Below Nisab threshold",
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
                    Text("Record Zakat")
                }
            }
        }
    }
}

@Composable
private fun FinancialReportCard(report: FinancialReport) {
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
                    label = if (net >= 0) "Net +${formatUsdFromCents(net)}" else "Net ${formatUsdFromCents(net)}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricCol("Income", formatUsdFromCents(report.incomeCents))
                MetricCol("Expenses", formatUsdFromCents(report.expenseCents))
                MetricCol("Zakat Disbursed", formatUsdFromCents(report.zakatDistributedCents))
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
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolunteerActivism,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(fund.label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "${donation.dateLabel} · ${donation.status}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (donation.note.isNotBlank()) {
                    Text(donation.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(
                text = formatUsdFromCents(donation.amountCents),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RecordDonationDialog(
    defaultName: String,
    initialFund: FundType,
    initialAmount: String,
    campaignTitle: String? = null,
    onDismiss: () -> Unit,
    onSubmit: (String, FundType, Double, String) -> Unit
) {
    var donorName by remember { mutableStateOf(defaultName) }
    var fundType by remember { mutableStateOf(initialFund) }
    var amountText by remember { mutableStateOf(initialAmount) }
    var note by remember { mutableStateOf("") }
    val amount = amountText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Contribution", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!campaignTitle.isNullOrBlank()) {
                    InfoBadge(
                        label = "Campaign: $campaignTitle",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                OutlinedTextField(
                    value = donorName,
                    onValueChange = { donorName = it },
                    label = { Text("Donor Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (USD)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("donation_amount_input")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FundType.entries.forEach { fund ->
                        FilterChip(selected = fundType == fund, onClick = { fundType = fund }, label = { Text(fund.label) })
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Intention / Note (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(donorName, fundType, amount, note) },
                enabled = donorName.trim().length >= 2 && amount >= 1.0,
                modifier = Modifier.testTag("submit_donation_button")
            ) { Text("Record") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LaunchCampaignDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, FundType, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var fundType by remember { mutableStateOf(FundType.ZAKAT_AL_MAL) }
    var goalText by remember { mutableStateOf("5000") }
    var deadline by remember { mutableStateOf("End of Month") }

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
        title = { Text("Launch Baitul Mal Campaign", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Campaign Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("campaign_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Purpose & Distribution Plan") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("campaign_desc_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it },
                        label = { Text("Goal ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = deadline,
                        onValueChange = { deadline = it },
                        label = { Text("Deadline") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    campaignFunds.forEach { fund ->
                        FilterChip(selected = fundType == fund, onClick = { fundType = fund }, label = { Text(fund.label) })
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
            ) { Text("Launch") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun PublishReportDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, Double, Double, Double, String) -> Unit
) {
    var period by remember { mutableStateOf("December 2026") }
    var income by remember { mutableStateOf("") }
    var expense by remember { mutableStateOf("") }
    var zakat by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Financial Report", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text("Reporting Period") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = income, onValueChange = { income = it }, label = { Text("Total Income ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = expense, onValueChange = { expense = it }, label = { Text("Total Expenses ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = zakat, onValueChange = { zakat = it }, label = { Text("Zakat Disbursed ($)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Summary & Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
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
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
