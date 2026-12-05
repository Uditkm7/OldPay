package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.MerchantAccountEntity
import com.example.data.local.OrderEntity
import com.example.data.model.MerchantType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MerchantMethodChip
import com.example.ui.components.StatusPill
import com.example.ui.components.UpiQrCodeView
import com.example.ui.components.copyTextToClipboard
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MagentaBright
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.SlateNavy
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TransactionsScreen(
    orders: List<OrderEntity>,
    activeMerchants: List<MerchantAccountEntity>,
    searchQuery: String,
    statusFilter: String,
    onSearchQueryChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onCreateOrder: (
        customerMobile: String,
        amount: String,
        orderId: String,
        method: MerchantType?,
        redirectUrl: String,
        remark1: String,
        remark2: String
    ) -> Unit,
    onOpenOrderQr: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Create QR Order") },
                containerColor = MagentaPrimary,
                contentColor = Color.White,
                modifier = Modifier.testTag("create_order_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Transactions & UTR Lookup",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    label = { Text("Search Order ID / Txn ID / Bank RRN / UTR") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    if (searchQuery.length == 12 && searchQuery.all { it.isDigit() }) {
                                        val match = orders.firstOrNull { it.utr == searchQuery }
                                        Toast.makeText(
                                            context,
                                            if (match != null) "UTR found: ₹${match.amount} (${match.status})"
                                            else "No order matches 12-digit UTR $searchQuery",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        onSearchQueryChange("")
                                    }
                                }
                            ) {
                                Text(
                                    if (searchQuery.length == 12 && searchQuery.all { it.isDigit() }) "Verify UTR"
                                    else "Clear"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("txn_search_input")
                )
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("ALL", "SUCCESS", "PENDING", "FAILED").forEach { filter ->
                        FilterChip(
                            selected = statusFilter == filter,
                            onClick = { onStatusFilterChange(filter) },
                            label = { Text(filter) },
                            modifier = Modifier.testTag("filter_${filter.lowercase()}")
                        )
                    }
                }
            }

            if (orders.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No Matching Transactions",
                        subtitle = "Create a payment order with the + button or adjust your search filter."
                    )
                }
            } else {
                items(orders, key = { it.id }) { order ->
                    Card(
                        onClick = { onOpenOrderQr(order.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("order_card_${order.id}")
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
                                    MerchantMethodChip(method = order.method)
                                    Text(
                                        text = order.orderId,
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                StatusPill(status = order.status)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Txn: ${order.byteTransactionId}",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Customer: ${order.customerMobile} • ${order.createdAt}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (order.utr.isNotBlank()) {
                                        Text(
                                            text = "Bank RRN / UTR: ${order.utr}",
                                            fontFamily = JetBrainsMonoFamily,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldGreen
                                        )
                                    }
                                }
                                Text(
                                    text = "₹${String.format(Locale.US, "%.2f", order.amount)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateOrderDialog(
            activeMerchants = activeMerchants,
            onDismiss = { showCreateDialog = false },
            onSubmit = { mob, amt, oid, method, redirect, r1, r2 ->
                showCreateDialog = false
                onCreateOrder(mob, amt, oid, method, redirect, r1, r2)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateOrderDialog(
    activeMerchants: List<MerchantAccountEntity>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, MerchantType?, String, String, String) -> Unit
) {
    var customerMobile by remember { mutableStateOf("8797690941") }
    var amount by remember { mutableStateOf("100") }
    var orderId by remember { mutableStateOf("ORD${System.currentTimeMillis() / 1000}") }
    var remark1 by remember { mutableStateOf("Payment via UpiGetway") }
    var selectedMethod by remember {
        mutableStateOf(
            activeMerchants.firstOrNull()?.let { MerchantType.fromCode(it.merchantType) }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create UPI Payment Order") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeMerchants.isEmpty()) {
                    Text(
                        "No active merchant linked! Go to Merchants tab to verify a gateway first.",
                        color = CrimsonError,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text("Select Active Merchant:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        activeMerchants.distinctBy { it.merchantType }.forEach { m ->
                            val type = MerchantType.fromCode(m.merchantType)
                            FilterChip(
                                selected = selectedMethod == type,
                                onClick = { selectedMethod = type },
                                label = { Text(type.code) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customerMobile,
                    onValueChange = { customerMobile = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("Customer Mobile") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = orderId,
                    onValueChange = { orderId = it },
                    label = { Text("Order ID") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = remark1,
                    onValueChange = { remark1 = it },
                    label = { Text("Remark / Note") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        customerMobile,
                        amount,
                        orderId,
                        selectedMethod,
                        "https://udittechz.in/success",
                        remark1,
                        ""
                    )
                },
                enabled = activeMerchants.isNotEmpty(),
                modifier = Modifier.testTag("submit_create_order_button")
            ) {
                Text("Generate QR")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrCheckoutScreen(
    order: OrderEntity?,
    merchantDisplayName: String,
    onSettleOrder: (OrderEntity, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var remainingSeconds by remember(order?.id) { mutableIntStateOf(300) }

    LaunchedEffect(order?.id, order?.status) {
        if (order?.status == "PENDING") {
            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds--
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPI QR Checkout") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (order == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Order not found.")
            }
            return@Scaffold
        }

        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        val timeText = String.format(Locale.US, "%02d:%02d", minutes, seconds)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(SlateNavy, MagentaPrimary.copy(alpha = 0.9f))
                    )
                )
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = SlateNavy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = merchantDisplayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Order: ${order.orderId}",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFCBD5E1)
                                )
                            }
                            StatusPill(status = order.status)
                        }
                    }

                    UpiQrCodeView(
                        upiUri = order.upiLink,
                        qrSize = 220.dp
                    )

                    Text(
                        text = "Scan to Pay ₹${String.format(Locale.US, "%.2f", order.amount)}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = SlateNavy,
                        fontWeight = FontWeight.Bold
                    )

                    if (order.status == "PENDING") {
                        Text(
                            text = if (remainingSeconds > 0) "Valid until: $timeText" else "Session Timed Out",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (remainingSeconds > 30) MagentaPrimary else CrimsonError
                        )

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(order.upiLink))
                                runCatching { context.startActivity(intent) }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "No UPI app installed on this device. Scan QR or simulate callback below.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pay_via_upi_app_button")
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pay via UPI App")
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSettleOrder(order, true) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("simulate_success_button")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Simulate Paid")
                            }
                            OutlinedButton(
                                onClick = { onSettleOrder(order, false) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("simulate_fail_button")
                            ) {
                                Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Mark Failed")
                            }
                        }
                    } else if (order.status == "SUCCESS") {
                        Surface(
                            color = Color(0xFFD1FAE5),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Payment Received Successfully",
                                    color = EmeraldGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                if (order.utr.isNotBlank()) {
                                    Text(
                                        text = "UTR / Bank RRN: ${order.utr}",
                                        fontFamily = JetBrainsMonoFamily,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SlateNavy
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { copyTextToClipboard(context, "UPI Payment URI", order.upiLink) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy UPI Intent Link")
                    }
                }
            }
        }
    }
}
