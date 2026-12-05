package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.data.model.GatewayCatalog
import com.example.ui.components.CodeSnippetCard
import com.example.ui.components.StatusPill
import com.example.ui.components.copyTextToClipboard
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MagentaPrimary

@Composable
fun MoreHubScreen(
    user: UserEntity,
    isPlanExpired: Boolean,
    onOpenSubscription: () -> Unit,
    onOpenDevelopers: () -> Unit,
    onOpenSdks: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAdminUsers: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Account & Developer Hub", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(user.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${user.company} • ${user.mobile}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Plan Expires: ${user.expiryDate}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isPlanExpired) CrimsonError else EmeraldGreen
                        )
                    }
                    StatusPill(status = user.role)
                }
            }
        }

        item {
            MoreMenuItem(
                title = "Subscription & Plans",
                subtitle = "Upgrade or renew gateway plans (Trial, Starter, Business, Enterprise)",
                icon = Icons.Filled.ShoppingCart,
                onClick = onOpenSubscription,
                modifier = Modifier.testTag("menu_subscription")
            )
        }
        item {
            MoreMenuItem(
                title = "Developers & API Docs",
                subtitle = "API user_token, Webhook URL, Create Order & Check Status specs",
                icon = Icons.Filled.Code,
                onClick = onOpenDevelopers,
                modifier = Modifier.testTag("menu_developers")
            )
        }
        item {
            MoreMenuItem(
                title = "SDKs & Plugins",
                subtitle = "Android, Kotlin, PHP, WooCommerce, JS/TS, Python & Swift kits",
                icon = Icons.Filled.Extension,
                onClick = onOpenSdks,
                modifier = Modifier.testTag("menu_sdks")
            )
        }
        item {
            MoreMenuItem(
                title = "Profile & Password",
                subtitle = "Instance ID, KYC details (PAN/Aadhaar), and Change Password",
                icon = Icons.Filled.Person,
                onClick = onOpenProfile,
                modifier = Modifier.testTag("menu_profile")
            )
        }

        if (user.role == "Admin") {
            item {
                MoreMenuItem(
                    title = "Admin: Manage Users",
                    subtitle = "Add merchant users, extend plans, ban/unlock or remove accounts",
                    icon = Icons.Filled.AdminPanelSettings,
                    onClick = onOpenAdminUsers,
                    modifier = Modifier.testTag("menu_admin_users")
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out")
            }
        }
    }
}

@Composable
private fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MagentaPrimary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    user: UserEntity,
    onPurchasePlan: (Int) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscription & Plans") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "Current expiry: ${user.expiryDate}. Note: Your previous plan is replaced upon upgrade (Simulated Billing).",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            items(GatewayCatalog.plans, key = { it.id }) { plan ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (plan.isPopular) 4.dp else 1.dp)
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
                            Column {
                                Text(plan.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "${plan.durationLabel} • ${plan.transactionLimitLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "₹${plan.priceInr}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MagentaPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        plan.features.forEach { (feature, included) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (included) Icons.Filled.Check else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = if (included) EmeraldGreen else CrimsonError,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(feature, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onPurchasePlan(plan.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("buy_plan_${plan.id}")
                        ) {
                            Text("Buy ${plan.name} (₹${plan.priceInr})")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDocsScreen(
    user: UserEntity,
    onRegenerateToken: () -> Unit,
    onUpdateWebhook: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var webhookInput by remember(user.callbackUrl) { mutableStateOf(user.callbackUrl) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Developers & API Docs") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("API Authentication Token", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = user.userToken,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("user_token") },
                            trailingIcon = {
                                IconButton(
                                    onClick = { copyTextToClipboard(context, "API Token", user.userToken) }
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy token")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = onRegenerateToken,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("regenerate_token_button")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate New API Token")
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Webhook Callback URL", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = webhookInput,
                            onValueChange = { webhookInput = it },
                            label = { Text("https://yourdomain.com/webhook") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("webhook_url_input")
                        )
                        Button(
                            onClick = { onUpdateWebhook(webhookInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("update_webhook_button")
                        ) {
                            Text("Update Webhook URL")
                        }
                    }
                }
            }

            item {
                Text("Create Order API (POST /api/create-order)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                CodeSnippetCard(
                    title = "Payload (x-www-form-urlencoded)",
                    code = """
{
  "customer_mobile": "8797690941",
  "user_token": "${user.userToken}",
  "amount": "100",
  "order_id": "ORD1705047510",
  "redirect_url": "https://udittechz.in/success",
  "remark1": "testremark",
  "remark2": "testremark2"
}
                    """.trimIndent()
                )
            }

            item {
                Text("Check Order Status API (POST /api/check-order-status)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                CodeSnippetCard(
                    title = "Success Response",
                    code = """
{
  "status": "COMPLETED",
  "message": "Transaction Successfully",
  "result": {
    "txnStatus": "COMPLETED",
    "orderId": "ORD1705047510",
    "status": "SUCCESS",
    "amount": "100",
    "utr": "454525454245"
  }
}
                    """.trimIndent()
                )
            }

            item {
                Text("Payout API (POST /payment/widthdaw.php)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                CodeSnippetCard(
                    title = "Payout Payload",
                    code = """
{
  "name": "Merchant Beneficiary",
  "user_token": "${user.userToken}",
  "amount": "50",
  "ifsc": "UTIB0000123",
  "order_id": "PO1705047890",
  "Ac_or_upi": "merchant@okaxis",
  "note": "Settlement",
  "type": "UPI"
}
                    """.trimIndent()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SdksScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SDK Downloads & Plugins") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(GatewayCatalog.sdks) { sdk ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = sdk.platformTag,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(sdk.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                sdk.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                copyTextToClipboard(
                                    context,
                                    sdk.title,
                                    "https://udittechz.in/auth/${sdk.artifactName}"
                                )
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = "Copy ${sdk.title} link", tint = MagentaPrimary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: UserEntity,
    onUpdateProfile: (String, String, String) -> Unit,
    onChangePassword: (String, String, String, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var name by remember(user.name) { mutableStateOf(user.name) }
    var company by remember(user.company) { mutableStateOf(user.company) }
    var location by remember(user.location) { mutableStateOf(user.location) }
    var showChangePassword by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile & Security") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = user.instanceId,
                onValueChange = {},
                readOnly = true,
                label = { Text("Instance ID") },
                trailingIcon = {
                    IconButton(onClick = { copyTextToClipboard(context, "Instance ID", user.instanceId) }) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Instance ID")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = user.mobile,
                onValueChange = {},
                readOnly = true,
                label = { Text("Mobile Number") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = user.email,
                onValueChange = {},
                readOnly = true,
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = company,
                onValueChange = { company = it },
                label = { Text("Company Name") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = user.pan,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("PAN Number") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = user.aadhaar,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Aadhaar Number") },
                    modifier = Modifier.weight(1.2f)
                )
            }

            Button(
                onClick = { onUpdateProfile(name, company, location) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_profile_button")
            ) {
                Text("Save Profile")
            }

            OutlinedButton(
                onClick = { showChangePassword = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("open_change_password_button")
            ) {
                Icon(Icons.Filled.Key, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Change Password")
            }
        }
    }

    if (showChangePassword) {
        ChangePasswordDialog(
            onDismiss = { showChangePassword = false },
            onSubmit = { cur, newPass, confirm ->
                onChangePassword(cur, newPass, confirm) { showChangePassword = false }
            }
        )
    }
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("Current Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(current, newPass, confirm) }) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    users: List<UserEntity>,
    onAddUser: (String, String, String, String, String, String, String, String, String, () -> Unit) -> Unit,
    onToggleBan: (UserEntity) -> Unit,
    onExtendExpiry: (UserEntity) -> Unit,
    onDeleteUser: (Long) -> Unit,
    onBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Users (${users.size})") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = "Add User")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(users, key = { it.id }) { target ->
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
                            Column {
                                Text(target.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${target.company} • ${target.mobile}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(
                                status = if (target.isBanned || target.failedLoginAttempts >= 3) "Locked" else "Active"
                            )
                        }
                        Text(
                            text = "PAN: ${target.pan} • Expiry: ${target.expiryDate}",
                            fontFamily = JetBrainsMonoFamily,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onExtendExpiry(target) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+30d")
                            }
                            OutlinedButton(
                                onClick = { onToggleBan(target) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (target.isBanned) "Unlock" else "Lock")
                            }
                            OutlinedButton(
                                onClick = { onDeleteUser(target.id) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonError),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AdminAddUserDialog(
            onDismiss = { showAddDialog = false },
            onSubmit = { mob, pass, email, name, comp, pin, pan, aadhaar, loc ->
                onAddUser(mob, pass, email, name, comp, pin, pan, aadhaar, loc) {
                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
private fun AdminAddUserDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String, String, String, String) -> Unit
) {
    var mobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var pan by remember { mutableStateOf("") }
    var aadhaar by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Merchant User") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = mobile, onValueChange = { mobile = it.filter { c -> c.isDigit() }.take(10) }, label = { Text("Mobile (10 digits)") }, singleLine = true)
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company") }, singleLine = true)
                OutlinedTextField(value = pin, onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) }, label = { Text("Area PIN") }, singleLine = true)
                OutlinedTextField(value = pan, onValueChange = { pan = it.uppercase().take(10) }, label = { Text("PAN") }, singleLine = true)
                OutlinedTextField(value = aadhaar, onValueChange = { aadhaar = it.filter { c -> c.isDigit() }.take(12) }, label = { Text("Aadhaar") }, singleLine = true)
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(mobile, password, email, name, company, pin, pan, aadhaar, location) }) {
                Text("Add User")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
