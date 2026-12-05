package com.example.ui

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.DisclaimerDialog
import com.example.ui.screens.AdminUsersScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeveloperDocsScreen
import com.example.ui.screens.LandingWelcomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MerchantsScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QrCheckoutScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SdksScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.GatewayViewModel
import kotlinx.serialization.Serializable

@Serializable data object LandingRoute
@Serializable data object LoginRoute
@Serializable data object RegisterRoute

@Serializable data object DashboardRoute
@Serializable data object MerchantsRoute
@Serializable data object TransactionsRoute
@Serializable data object WalletRoute
@Serializable data object MoreHubRoute
@Serializable data class QrCheckoutRoute(val orderId: Long)
@Serializable data object SubscriptionRoute
@Serializable data object DevelopersRoute
@Serializable data object SdksRoute
@Serializable data object ProfileRoute
@Serializable data object AdminUsersRoute

private data class TopTab(
    val label: String,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val topTabs = listOf(
    TopTab("Home", DashboardRoute, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_home"),
    TopTab("Merchants", MerchantsRoute, Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_merchants"),
    TopTab("Orders", TransactionsRoute, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
    TopTab("Wallet", WalletRoute, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    TopTab("More", MoreHubRoute, Icons.Filled.Menu, Icons.Outlined.Menu, "nav_more")
)

@Composable
fun UpiGetwayApp(
    viewModel: GatewayViewModel = viewModel()
) {
    val context = LocalContext.current
    val disclaimerAccepted by viewModel.disclaimerAccepted.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (!disclaimerAccepted) {
        DisclaimerDialog(
            onAgree = { viewModel.acceptDisclaimer() },
            onDecline = { (context as? Activity)?.finish() }
        )
    }

    when (val state = authState) {
        AuthUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        AuthUiState.Unauthenticated -> {
            val authNav = rememberNavController()
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                NavHost(
                    navController = authNav,
                    startDestination = LandingRoute,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable<LandingRoute> {
                        LandingWelcomeScreen(
                            onLoginClick = { authNav.navigate(LoginRoute) },
                            onRegisterClick = { authNav.navigate(RegisterRoute) }
                        )
                    }
                    composable<LoginRoute> {
                        LoginScreen(
                            isBusy = isBusy,
                            onLogin = { mob, pass -> viewModel.login(mob, pass) },
                            onResetPassword = { mob, pan, newPass, done ->
                                viewModel.resetPassword(mob, pan, newPass, done)
                            },
                            onNavigateToRegister = {
                                authNav.navigate(RegisterRoute) {
                                    popUpTo(LandingRoute)
                                }
                            },
                            onBack = { authNav.popBackStack() }
                        )
                    }
                    composable<RegisterRoute> {
                        RegisterScreen(
                            isBusy = isBusy,
                            onRegister = { mob, pass, email, name, comp, pin, pan, aadhaar, loc ->
                                viewModel.register(mob, pass, email, name, comp, pin, pan, aadhaar, loc)
                            },
                            onNavigateToLogin = {
                                authNav.navigate(LoginRoute) {
                                    popUpTo(LandingRoute)
                                }
                            },
                            onBack = { authNav.popBackStack() }
                        )
                    }
                }
            }
        }

        is AuthUiState.Authenticated -> {
            val user = state.user
            val navController = rememberNavController()
            val merchants by viewModel.merchants.collectAsStateWithLifecycle()
            val filteredOrders by viewModel.filteredOrders.collectAsStateWithLifecycle()
            val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
            val payouts by viewModel.allPayouts.collectAsStateWithLifecycle()
            val managedUsers by viewModel.managedUsers.collectAsStateWithLifecycle()
            val searchQuery by viewModel.txnSearchQuery.collectAsStateWithLifecycle()
            val statusFilter by viewModel.txnStatusFilter.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                viewModel.openOrderCheckout.collect { orderId ->
                    navController.navigate(QrCheckoutRoute(orderId))
                }
            }

            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val isTopLevelRoute = currentDestination?.let { dest ->
                dest.hasRoute<DashboardRoute>() ||
                    dest.hasRoute<MerchantsRoute>() ||
                    dest.hasRoute<TransactionsRoute>() ||
                    dest.hasRoute<WalletRoute>() ||
                    dest.hasRoute<MoreHubRoute>()
            } ?: true

            fun navigateTab(route: Any) {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        if (isTopLevelRoute && !useNavigationRail) {
                            NavigationBar {
                                topTabs.forEach { tab ->
                                    val selected = when (tab.route) {
                                        DashboardRoute -> currentDestination?.hasRoute<DashboardRoute>() == true
                                        MerchantsRoute -> currentDestination?.hasRoute<MerchantsRoute>() == true
                                        TransactionsRoute -> currentDestination?.hasRoute<TransactionsRoute>() == true
                                        WalletRoute -> currentDestination?.hasRoute<WalletRoute>() == true
                                        MoreHubRoute -> currentDestination?.hasRoute<MoreHubRoute>() == true
                                        else -> false
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isTopLevelRoute && useNavigationRail) {
                            NavigationRail {
                                topTabs.forEach { tab ->
                                    val selected = when (tab.route) {
                                        DashboardRoute -> currentDestination?.hasRoute<DashboardRoute>() == true
                                        MerchantsRoute -> currentDestination?.hasRoute<MerchantsRoute>() == true
                                        TransactionsRoute -> currentDestination?.hasRoute<TransactionsRoute>() == true
                                        WalletRoute -> currentDestination?.hasRoute<WalletRoute>() == true
                                        MoreHubRoute -> currentDestination?.hasRoute<MoreHubRoute>() == true
                                        else -> false
                                    }
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = DashboardRoute,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable<DashboardRoute> {
                                DashboardScreen(
                                    user = user,
                                    merchants = merchants,
                                    orders = allOrders,
                                    isPlanExpired = viewModel.isPlanExpired(user.expiryDate),
                                    onOpenMerchants = { navigateTab(MerchantsRoute) },
                                    onOpenTransactions = { navigateTab(TransactionsRoute) },
                                    onOpenWallet = { navigateTab(WalletRoute) },
                                    onOpenSubscription = { navController.navigate(SubscriptionRoute) },
                                    onOpenDevelopers = { navController.navigate(DevelopersRoute) },
                                    onOpenOrderQr = { orderId -> navController.navigate(QrCheckoutRoute(orderId)) }
                                )
                            }

                            composable<MerchantsRoute> {
                                MerchantsScreen(
                                    user = user,
                                    merchants = merchants,
                                    onAddMerchant = { type, mob, onDone ->
                                        viewModel.addMerchant(type, mob, onDone)
                                    },
                                    onVerifyMerchant = { id, f1, f2, f3, onDone ->
                                        viewModel.verifyMerchant(id, f1, f2, f3, onDone)
                                    },
                                    onDeleteMerchant = { id -> viewModel.deleteMerchant(id) }
                                )
                            }

                            composable<TransactionsRoute> {
                                TransactionsScreen(
                                    orders = filteredOrders,
                                    activeMerchants = merchants.filter { it.status.equals("Active", ignoreCase = true) },
                                    searchQuery = searchQuery,
                                    statusFilter = statusFilter,
                                    onSearchQueryChange = viewModel::updateTxnSearchQuery,
                                    onStatusFilterChange = viewModel::updateTxnStatusFilter,
                                    onCreateOrder = { mob, amt, oid, method, redirect, r1, r2 ->
                                        viewModel.createOrder(mob, amt, oid, method, redirect, r1, r2)
                                    },
                                    onOpenOrderQr = { orderId -> navController.navigate(QrCheckoutRoute(orderId)) }
                                )
                            }

                            composable<WalletRoute> {
                                WalletScreen(
                                    user = user,
                                    payouts = payouts,
                                    onAddMoney = { amt, onDone -> viewModel.addWalletMoney(amt, onDone) },
                                    onRequestWithdrawal = { name, type, acOrUpi, ifsc, amt, note, onDone ->
                                        viewModel.requestWithdrawal(name, type, acOrUpi, ifsc, amt, note, onDone)
                                    },
                                    onTogglePayoutStatus = { payout -> viewModel.togglePayoutStatus(payout) }
                                )
                            }

                            composable<MoreHubRoute> {
                                MoreHubScreen(
                                    user = user,
                                    isPlanExpired = viewModel.isPlanExpired(user.expiryDate),
                                    onOpenSubscription = { navController.navigate(SubscriptionRoute) },
                                    onOpenDevelopers = { navController.navigate(DevelopersRoute) },
                                    onOpenSdks = { navController.navigate(SdksRoute) },
                                    onOpenProfile = { navController.navigate(ProfileRoute) },
                                    onOpenAdminUsers = { navController.navigate(AdminUsersRoute) },
                                    onLogout = { viewModel.logout() }
                                )
                            }

                            composable<QrCheckoutRoute> { entry ->
                                val route = entry.toRoute<QrCheckoutRoute>()
                                val order by viewModel.observeOrder(route.orderId).collectAsStateWithLifecycle()
                                QrCheckoutScreen(
                                    order = order,
                                    merchantDisplayName = user.company.ifBlank { user.name },
                                    onSettleOrder = { o, success -> viewModel.settleOrder(o, success) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<SubscriptionRoute> {
                                SubscriptionScreen(
                                    user = user,
                                    onPurchasePlan = { planId -> viewModel.purchasePlan(planId) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<DevelopersRoute> {
                                DeveloperDocsScreen(
                                    user = user,
                                    onRegenerateToken = { viewModel.regenerateApiToken() },
                                    onUpdateWebhook = { url -> viewModel.updateWebhookUrl(url) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<SdksRoute> {
                                SdksScreen(onBack = { navController.popBackStack() })
                            }

                            composable<ProfileRoute> {
                                ProfileScreen(
                                    user = user,
                                    onUpdateProfile = { name, comp, loc -> viewModel.updateProfile(name, comp, loc) },
                                    onChangePassword = { cur, newPass, conf, onDone ->
                                        viewModel.changePassword(cur, newPass, conf, onDone)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable<AdminUsersRoute> {
                                AdminUsersScreen(
                                    users = managedUsers,
                                    onAddUser = { mob, pass, email, name, comp, pin, pan, aadhaar, loc, onDone ->
                                        viewModel.adminAddUser(mob, pass, email, name, comp, pin, pan, aadhaar, loc, onDone)
                                    },
                                    onToggleBan = { target -> viewModel.adminToggleBan(target) },
                                    onExtendExpiry = { target -> viewModel.adminExtendExpiry(target, 30) },
                                    onDeleteUser = { id -> viewModel.adminDeleteUser(id) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
