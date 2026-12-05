package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.data.local.WalletPayoutEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MerchantMethodChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SlateNavy
import java.util.Locale

@Composable
fun WalletScreen(
    user: UserEntity,
    payouts: List<WalletPayoutEntity>,
    onAddMoney: (String, () -> Unit) -> Unit,
    onRequestWithdrawal: (
        beneficiaryName: String,
        type: String,
        accountOrUpi: String,
        ifsc: String,
        amount: String,
        note: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onTogglePayoutStatus: (WalletPayoutEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    val isAdmin = user.role == "Admin"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Wallet & Payouts",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        // Balance Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(SlateNavy, EmeraldGreen)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Available Wallet Balance",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFD1FAE5)
                    )
                    Text(
                        text = "₹ ${String.format(Locale.US, "%.2f", user.walletBalance)}",
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Add money min ₹50 (2% gateway charge) • Payout min ₹10",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE2E8F0)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showAddMoneyDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = SlateNavy
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_add_money_button")
                        ) {
                            Icon(Icons.Filled.AddCard, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Money")
                        }
                        OutlinedButton(
                            onClick = { showWithdrawDialog = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_payout_button")
                        ) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Payout")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Payout & Top-Up Reports (${payouts.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                if (isAdmin) {
                    Text(
                        text = "Tap status to toggle",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (payouts.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Wallet Activity",
                    subtitle = "Add funds or submit a UPI/Bank payout request to see reports here."
                )
            }
        } else {
            items(payouts, key = { it.id }) { report ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                MerchantMethodChip(method = report.type)
                                Text(
                                    text = report.accountName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            StatusPill(
                                status = report.status,
                                modifier = if (isAdmin) {
                                    Modifier.clickable { onTogglePayoutStatus(report) }
                                } else {
                                    Modifier
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${report.accountOrUpi} • IFSC: ${report.ifsc}",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Order: ${report.orderId} • ${report.createdAt}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (report.note.isNotBlank()) {
                                    Text(
                                        text = report.note,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "₹${String.format(Locale.US, "%.2f", report.amount)}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddMoneyDialog) {
        AddMoneyDialog(
            onDismiss = { showAddMoneyDialog = false },
            onSubmit = { amt ->
                onAddMoney(amt) { showAddMoneyDialog = false }
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawPayoutDialog(
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { name, type, acOrUpi, ifsc, amt, note ->
                onRequestWithdrawal(name, type, acOrUpi, ifsc, amt, note) {
                    showWithdrawDialog = false
                }
            }
        )
    }
}

@Composable
private fun AddMoneyDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var amount by remember { mutableStateOf("100") }
    val num = amount.toDoubleOrNull() ?: 0.0
    val charge = (num * 2.0) / 100.0
    val totalPayable = num + charge

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Money to Wallet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Minimum ₹50. A 2% payout gateway charge applies on top-ups.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.testTag("add_money_amount_input")
                )
                if (num > 0) {
                    Text(
                        text = "Gateway Charge (2%): ₹${String.format(Locale.US, "%.2f", charge)}\nTotal Checkout: ₹${String.format(Locale.US, "%.2f", totalPayable)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldGreen
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount) },
                modifier = Modifier.testTag("confirm_add_money_button")
            ) {
                Text("Add Funds")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun WithdrawPayoutDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String) -> Unit
) {
    var payoutType by remember { mutableStateOf("UPI") }
    var beneficiaryName by remember { mutableStateOf("") }
    var acOrUpi by remember { mutableStateOf("") }
    var ifsc by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("50") }
    var note by remember { mutableStateOf("Merchant Payout") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.AccountBalance, contentDescription = null) },
        title = { Text("Request Payout / Withdraw") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("UPI", "BANK").forEach { type ->
                        FilterChip(
                            selected = payoutType == type,
                            onClick = { payoutType = type },
                            label = { Text(type) }
                        )
                    }
                }
                OutlinedTextField(
                    value = beneficiaryName,
                    onValueChange = { beneficiaryName = it },
                    label = { Text("Beneficiary Name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = acOrUpi,
                    onValueChange = { acOrUpi = it },
                    label = { Text(if (payoutType == "UPI") "UPI ID (e.g. name@okaxis)" else "Bank Account Number") },
                    singleLine = true
                )
                if (payoutType == "BANK") {
                    OutlinedTextField(
                        value = ifsc,
                        onValueChange = { ifsc = it.uppercase() },
                        label = { Text("IFSC Code") },
                        singleLine = true
                    )
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (Min ₹10)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Payout Note") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(beneficiaryName, payoutType, acOrUpi, ifsc, amount, note) },
                modifier = Modifier.testTag("confirm_payout_button")
            ) {
                Text("Submit Payout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
