package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MerchantAccountEntity
import com.example.data.local.OrderEntity
import com.example.data.local.UserEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.MerchantMethodChip
import com.example.ui.components.StatusPill
import com.example.ui.components.TickerBanner
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MagentaPrimary
import com.example.ui.theme.SlateNavy
import java.util.Locale

@Composable
fun DashboardScreen(
    user: UserEntity,
    merchants: List<MerchantAccountEntity>,
    orders: List<OrderEntity>,
    isPlanExpired: Boolean,
    onOpenMerchants: () -> Unit,
    onOpenTransactions: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenSubscription: () -> Unit,
    onOpenDevelopers: () -> Unit,
    onOpenOrderQr: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showComplianceAlert by remember { mutableStateOf(true) }
    val activeMerchantsCount = merchants.count { it.status.equals("Active", ignoreCase = true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Summary Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gateway_hero_1796479329353),
                    contentDescription = "Gateway Dashboard Banner",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    SlateNavy.copy(alpha = 0.88f),
                                    MagentaPrimary.copy(alpha = 0.72f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Welcome, ${user.name}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "${user.company} • ${user.role}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                            Surface(
                                color = EmeraldGreen,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .clickable { onOpenWallet() }
                                    .testTag("dashboard_wallet_badge")
                            ) {
                                Text(
                                    text = "₹${String.format(Locale.US, "%.2f", user.walletBalance)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$activeMerchantsCount Active UPI Gateways",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = "ID: ${user.instanceId}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFBCFE8)
                            )
                        }
                    }
                }
            }
        }

        // Compliance Notice (from dashboard.php)
        if (showComplianceAlert) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = "Compliance Notice",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Pay Via UPI works with supported linked Merchant Accounts. Unlawful, gambling, crypto, or betting use is strictly prohibited.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { showComplianceAlert = false },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss notice",
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        // Live Announcement Ticker
        item {
            TickerBanner(text = stringResource(id = R.string.gateway_ticker))
        }

        // 4 KPI Cards (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        title = "Gateway Health",
                        value = "OK",
                        icon = Icons.Filled.HealthAndSafety,
                        accentColor = EmeraldGreen,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Used Transactions",
                        value = orders.size.toString(),
                        icon = Icons.Filled.ReceiptLong,
                        accentColor = MagentaPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenTransactions
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiMetricCard(
                        title = "Plan Expire Date",
                        value = user.expiryDate,
                        icon = Icons.Filled.CalendarMonth,
                        accentColor = Color(0xFF0284C7),
                        modifier = Modifier.weight(1f),
                        onClick = onOpenSubscription
                    )
                    KpiMetricCard(
                        title = "Plan Purchased",
                        value = if (isPlanExpired) "Expired" else "Active",
                        icon = Icons.Filled.VerifiedUser,
                        accentColor = if (isPlanExpired) CrimsonError else EmeraldGreen,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_plan_card"),
                        onClick = onOpenSubscription
                    )
                }
            }
        }

        // Quick Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick Gateway Actions",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "QR Order",
                        icon = Icons.Filled.QrCode2,
                        onClick = onOpenTransactions,
                        modifier = Modifier.weight(1f).testTag("qa_qr_order")
                    )
                    QuickActionTile(
                        title = "Merchants",
                        icon = Icons.Filled.Storefront,
                        onClick = onOpenMerchants,
                        modifier = Modifier.weight(1f).testTag("qa_merchants")
                    )
                    QuickActionTile(
                        title = "Wallet",
                        icon = Icons.Filled.AccountBalanceWallet,
                        onClick = onOpenWallet,
                        modifier = Modifier.weight(1f).testTag("qa_wallet")
                    )
                    QuickActionTile(
                        title = "API Docs",
                        icon = Icons.Filled.Code,
                        onClick = onOpenDevelopers,
                        modifier = Modifier.weight(1f).testTag("qa_api_docs")
                    )
                }
            }
        }

        // Recent Orders Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Gateway Orders",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onOpenTransactions) {
                    Text("View All")
                }
            }
        }

        if (orders.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Orders Yet",
                    subtitle = "Create a test UPI QR payment order or connect an active merchant to start."
                )
            }
        } else {
            items(orders.take(5), key = { it.id }) { order ->
                Card(
                    onClick = { onOpenOrderQr(order.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MerchantMethodChip(method = order.method)
                                Text(
                                    text = order.orderId,
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Customer: ${order.customerMobile} • ${order.createdAt}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (order.utr.isNotBlank()) {
                                Text(
                                    text = "UTR: ${order.utr}",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldGreen
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "₹${String.format(Locale.US, "%.2f", order.amount)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusPill(status = order.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MagentaPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}
