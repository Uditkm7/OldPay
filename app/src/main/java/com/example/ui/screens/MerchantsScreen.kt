package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.MerchantAccountEntity
import com.example.data.local.UserEntity
import com.example.data.model.MerchantType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MerchantMethodChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MerchantsScreen(
    user: UserEntity,
    merchants: List<MerchantAccountEntity>,
    onAddMerchant: (MerchantType, String, () -> Unit) -> Unit,
    onVerifyMerchant: (Long, String, String, String, () -> Unit) -> Unit,
    onDeleteMerchant: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedType by remember { mutableStateOf(MerchantType.HDFC) }
    var cashierMobile by remember { mutableStateOf("") }
    var verifyingMerchant by remember { mutableStateOf<MerchantAccountEntity?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "UPI Merchant Settings",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Connect HDFC Vyapar, PhonePe, Paytm, BharatPe, or Google Pay Business.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Add Merchant Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Add Merchant Gateway", style = MaterialTheme.typography.titleMedium)

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MerchantType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = { selectedType = type },
                                label = { Text(type.code) },
                                modifier = Modifier.testTag("select_merchant_${type.code.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = cashierMobile,
                        onValueChange = { input ->
                            cashierMobile = input.filter { it.isDigit() }.take(10)
                        },
                        label = { Text("Cashier Mobile Number") },
                        placeholder = { Text("10-digit merchant mobile") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cashier_mobile_input")
                    )

                    Button(
                        onClick = {
                            onAddMerchant(selectedType, cashierMobile) {
                                cashierMobile = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_merchant_button")
                    ) {
                        Icon(Icons.Filled.AddBusiness, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add ${selectedType.displayName}")
                    }
                }
            }
        }

        item {
            Text(
                text = "Connected & Pending Merchants (${merchants.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (merchants.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Merchants Linked",
                    subtitle = "Add a merchant account above and verify it to generate live UPI QR orders."
                )
            }
        } else {
            items(merchants, key = { it.id }) { merchant ->
                val isActive = merchant.status.equals("Active", ignoreCase = true)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                MerchantMethodChip(method = merchant.merchantType)
                                Text(
                                    text = merchant.mobileNumber,
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            StatusPill(status = merchant.status)
                        }

                        if (merchant.upiId.isNotBlank()) {
                            Text(
                                text = "UPI ID: ${merchant.upiId}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        if (merchant.merchantId.isNotBlank()) {
                            Text(
                                text = "Merchant / MID: ${merchant.merchantId}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Last Sync: ${merchant.lastSyncAt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!isActive) {
                                Button(
                                    onClick = { verifyingMerchant = merchant },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("verify_merchant_${merchant.id}")
                                ) {
                                    Icon(Icons.Filled.Verified, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Verify")
                                }
                            }
                            OutlinedButton(
                                onClick = { onDeleteMerchant(merchant.id) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("delete_merchant_${merchant.id}")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    verifyingMerchant?.let { target ->
        VerifyMerchantDialog(
            user = user,
            merchant = target,
            onDismiss = { verifyingMerchant = null },
            onSubmit = { f1, f2, f3 ->
                onVerifyMerchant(target.id, f1, f2, f3) {
                    verifyingMerchant = null
                }
            }
        )
    }
}

@Composable
private fun VerifyMerchantDialog(
    user: UserEntity,
    merchant: MerchantAccountEntity,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    val type = MerchantType.fromCode(merchant.merchantType)
    var field1 by remember {
        mutableStateOf(
            when (type) {
                MerchantType.GOOGLEPAY -> user.instanceId
                else -> ""
            }
        )
    }
    var field2 by remember {
        mutableStateOf(
            when (type) {
                MerchantType.PAYTM -> "${merchant.mobileNumber}@paytm"
                MerchantType.GOOGLEPAY -> "${merchant.mobileNumber}-1@okaxis"
                else -> ""
            }
        )
    }
    var field3 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Verify ${type.displayName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (type) {
                    MerchantType.HDFC -> {
                        Text("Enter the OTP and Vyapar PIN for ${merchant.mobileNumber}:")
                        OutlinedTextField(
                            value = field1,
                            onValueChange = { field1 = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text("Enter OTP") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = field2,
                            onValueChange = { field2 = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text("Enter PIN") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    MerchantType.PHONEPE -> {
                        Text("Enter the OTP sent to PhonePe Business (${merchant.mobileNumber}):")
                        OutlinedTextField(
                            value = field1,
                            onValueChange = { field1 = it.filter { c -> c.isDigit() }.take(6) },
                            label = { Text("Enter OTP") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                    MerchantType.PAYTM -> {
                        Text("Link your Paytm Business Merchant ID & UPI ID:")
                        OutlinedTextField(
                            value = field1,
                            onValueChange = { field1 = it },
                            label = { Text("Merchant ID (MID)") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = field2,
                            onValueChange = { field2 = it },
                            label = { Text("UPI ID") },
                            singleLine = true
                        )
                    }
                    MerchantType.BHARATPE -> {
                        Text("Enter BharatPe Merchant credentials:")
                        OutlinedTextField(
                            value = field1,
                            onValueChange = { field1 = it },
                            label = { Text("Merchant ID") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = field2,
                            onValueChange = { field2 = it },
                            label = { Text("BharatPe Cookie") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = field3,
                            onValueChange = { field3 = it },
                            label = { Text("BharatPe Token") },
                            singleLine = true
                        )
                    }
                    MerchantType.GOOGLEPAY -> {
                        Text("Verify Google Pay Instance Event Listener:")
                        OutlinedTextField(
                            value = field1,
                            onValueChange = { field1 = it },
                            label = { Text("Instance ID") },
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = "https://udittechz.in/api/instance/events/google-pay?instance=${user.instanceId}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Instance URL") }
                        )
                        OutlinedTextField(
                            value = field2,
                            onValueChange = { field2 = it },
                            label = { Text("Google Pay UPI ID") },
                            singleLine = true
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(field1, field2, field3) },
                modifier = Modifier.testTag("confirm_verify_merchant_button")
            ) {
                Text("Verify & Connect")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
