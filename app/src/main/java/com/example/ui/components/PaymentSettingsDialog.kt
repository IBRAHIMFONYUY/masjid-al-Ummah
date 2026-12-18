package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PaymentSettings

@Composable
fun PaymentSettingsDialog(
    initial: PaymentSettings,
    onDismiss: () -> Unit,
    onSave: (PaymentSettings) -> Unit
) {
    var currencyCode by remember(initial) { mutableStateOf(initial.currencyCode.ifBlank { "XAF" }) }
    var mtnName by remember(initial) { mutableStateOf(initial.mtnMomoName) }
    var mtnNumber by remember(initial) { mutableStateOf(initial.mtnMomoNumber) }
    var mtnUssd by remember(initial) { mutableStateOf(initial.mtnUssdCode.ifBlank { "*126#" }) }
    var orangeName by remember(initial) { mutableStateOf(initial.orangeMoneyName) }
    var orangeNumber by remember(initial) { mutableStateOf(initial.orangeMoneyNumber) }
    var orangeUssd by remember(initial) { mutableStateOf(initial.orangeUssdCode.ifBlank { "#150#" }) }
    var bankName by remember(initial) { mutableStateOf(initial.bankName) }
    var bankAccountName by remember(initial) { mutableStateOf(initial.bankAccountName) }
    var bankAccountNumber by remember(initial) { mutableStateOf(initial.bankAccountNumber) }
    var bankNotes by remember(initial) { mutableStateOf(initial.bankNotes) }
    var nisabText by remember(initial) { mutableStateOf(initial.nisabAmount.toString()) }
    var instructions by remember(initial) { mutableStateOf(initial.instructions) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Payment Account Details", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Members see these accounts live before sending money and pasting their USSD/SMS receipt for your review.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("Primary Currency", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = currencyCode == "XAF",
                        onClick = {
                            currencyCode = "XAF"
                            if (nisabText == "5750") nisabText = "3500000"
                        },
                        label = { Text("FCFA (XAF)") }
                    )
                    FilterChip(
                        selected = currencyCode == "USD",
                        onClick = {
                            currencyCode = "USD"
                            if (nisabText == "3500000") nisabText = "5750"
                        },
                        label = { Text("US Dollar (USD)") }
                    )
                }

                OutlinedTextField(
                    value = nisabText,
                    onValueChange = { nisabText = it.filter(Char::isDigit) },
                    label = { Text("Nisab Reference (${currencyDisplaySymbol(currencyCode)})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_nisab_input")
                )

                HorizontalDivider()
                Text("MTN Mobile Money", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = mtnName,
                    onValueChange = { mtnName = it },
                    label = { Text("Account Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_mtn_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mtnNumber,
                        onValueChange = { mtnNumber = it },
                        label = { Text("MoMo Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f).testTag("settings_mtn_number_input")
                    )
                    OutlinedTextField(
                        value = mtnUssd,
                        onValueChange = { mtnUssd = it },
                        label = { Text("USSD Code") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                HorizontalDivider()
                Text("Orange Money", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = orangeName,
                    onValueChange = { orangeName = it },
                    label = { Text("Account Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("settings_orange_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = orangeNumber,
                        onValueChange = { orangeNumber = it },
                        label = { Text("OM Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f).testTag("settings_orange_number_input")
                    )
                    OutlinedTextField(
                        value = orangeUssd,
                        onValueChange = { orangeUssd = it },
                        label = { Text("USSD Code") },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                HorizontalDivider()
                Text("Bank Transfer (Optional)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankAccountName,
                    onValueChange = { bankAccountName = it },
                    label = { Text("Account Holder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankAccountNumber,
                    onValueChange = { bankAccountNumber = it },
                    label = { Text("Account / IBAN Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bankNotes,
                    onValueChange = { bankNotes = it },
                    label = { Text("Branch / Routing Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions for Donors") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("settings_instructions_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val defaultNisab = if (currencyCode == "XAF") 3_500_000L else 5_750L
                    onSave(
                        PaymentSettings(
                            currencyCode = currencyCode,
                            mtnMomoName = mtnName,
                            mtnMomoNumber = mtnNumber,
                            mtnUssdCode = mtnUssd,
                            orangeMoneyName = orangeName,
                            orangeMoneyNumber = orangeNumber,
                            orangeUssdCode = orangeUssd,
                            bankName = bankName,
                            bankAccountName = bankAccountName,
                            bankAccountNumber = bankAccountNumber,
                            bankNotes = bankNotes,
                            instructions = instructions,
                            nisabAmount = nisabText.toLongOrNull()?.coerceAtLeast(100L) ?: defaultNisab
                        )
                    )
                },
                modifier = Modifier.testTag("save_payment_settings_button")
            ) {
                Text("Save Live")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
