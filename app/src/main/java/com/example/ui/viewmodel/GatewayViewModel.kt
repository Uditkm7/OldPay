package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.MerchantAccountEntity
import com.example.data.local.OrderEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserEntity
import com.example.data.local.WalletPayoutEntity
import com.example.data.model.ActionResult
import com.example.data.model.MerchantType
import com.example.data.repository.GatewayRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Loading : AuthUiState
    data object Unauthenticated : AuthUiState
    data class Authenticated(val user: UserEntity) : AuthUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class GatewayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GatewayRepository

    init {
        val db = AppDatabase.getInstance(application)
        val prefs = SessionPreferences(application)
        repository = GatewayRepository(db, prefs)
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val disclaimerAccepted: StateFlow<Boolean> = repository.disclaimerAccepted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val authState: StateFlow<AuthUiState> = combine(
        repository.loggedInUserId,
        repository.currentUser
    ) { userId, user ->
        when {
            userId == null -> AuthUiState.Unauthenticated
            user == null -> AuthUiState.Unauthenticated
            else -> AuthUiState.Authenticated(user)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuthUiState.Loading)

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val merchants: StateFlow<List<MerchantAccountEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else repository.observeMerchants(user.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.observeOrders(user.id, user.role == "Admin")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPayouts: StateFlow<List<WalletPayoutEntity>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.observePayouts(user.id, user.role == "Admin")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val managedUsers: StateFlow<List<UserEntity>> = currentUser
        .flatMapLatest { user ->
            if (user?.role == "Admin") repository.observeManagedUsers() else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _txnSearchQuery = MutableStateFlow("")
    val txnSearchQuery: StateFlow<String> = _txnSearchQuery.asStateFlow()

    private val _txnStatusFilter = MutableStateFlow("ALL")
    val txnStatusFilter: StateFlow<String> = _txnStatusFilter.asStateFlow()

    val filteredOrders: StateFlow<List<OrderEntity>> = combine(
        allOrders,
        _txnSearchQuery,
        _txnStatusFilter
    ) { orders, query, statusFilter ->
        orders.filter { order ->
            val matchesStatus = statusFilter == "ALL" || order.status.equals(statusFilter, ignoreCase = true)
            val q = query.trim()
            val matchesQuery = q.isBlank() ||
                order.orderId.contains(q, ignoreCase = true) ||
                order.byteTransactionId.contains(q, ignoreCase = true) ||
                order.utr.contains(q, ignoreCase = true) ||
                order.customerMobile.contains(q, ignoreCase = true) ||
                order.gatewayTxn.contains(q, ignoreCase = true) ||
                order.method.contains(q, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages = _messages.asSharedFlow()

    private val _openOrderCheckout = MutableSharedFlow<Long>(extraBufferCapacity = 4)
    val openOrderCheckout = _openOrderCheckout.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    fun observeOrder(orderId: Long): StateFlow<OrderEntity?> =
        repository.observeOrderById(orderId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun isPlanExpired(expiryDate: String): Boolean = repository.isPlanExpired(expiryDate)

    fun acceptDisclaimer() {
        viewModelScope.launch { repository.acceptDisclaimer() }
    }

    fun updateTxnSearchQuery(query: String) {
        _txnSearchQuery.value = query
    }

    fun updateTxnStatusFilter(filter: String) {
        _txnStatusFilter.value = filter
    }

    fun login(mobile: String, password: String) {
        viewModelScope.launch {
            _isBusy.value = true
            when (val res = repository.login(mobile, password)) {
                is ActionResult.Success -> _messages.tryEmit(res.message)
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
            _isBusy.value = false
        }
    }

    fun register(
        mobile: String,
        password: String,
        email: String,
        name: String,
        company: String,
        pin: String,
        pan: String,
        aadhaar: String,
        location: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            when (
                val res = repository.register(
                    mobile = mobile,
                    password = password,
                    email = email,
                    name = name,
                    company = company,
                    pin = pin,
                    pan = pan,
                    aadhaar = aadhaar,
                    location = location,
                    autoLogin = true
                )
            ) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    onSuccess()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
            _isBusy.value = false
        }
    }

    fun resetPassword(mobile: String, pan: String, newPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            when (val res = repository.resetPasswordByMobileAndPan(mobile, pan, newPassword)) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    onSuccess()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _messages.tryEmit("Logged out safely.")
        }
    }

    fun addMerchant(type: MerchantType, cashierMobile: String, onAdded: () -> Unit = {}) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.addMerchant(user, type, cashierMobile)) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    onAdded()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun verifyMerchant(
        merchantId: Long,
        field1: String,
        field2: String = "",
        field3: String = "",
        onVerified: () -> Unit = {}
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.verifyMerchant(merchantId, user, field1, field2, field3)) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    onVerified()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun deleteMerchant(merchantId: Long) {
        viewModelScope.launch {
            val res = repository.deleteMerchant(merchantId)
            if (res is ActionResult.Success) _messages.tryEmit(res.message)
        }
    }

    fun createOrder(
        customerMobile: String,
        amountText: String,
        customOrderId: String,
        preferredMethod: MerchantType?,
        redirectUrl: String,
        remark1: String,
        remark2: String,
        onCreated: (Long) -> Unit = {}
    ) {
        val user = currentUser.value ?: return
        val amount = amountText.toDoubleOrNull() ?: -1.0
        viewModelScope.launch {
            when (
                val res = repository.createOrder(
                    user = user,
                    customerMobile = customerMobile,
                    amount = amount,
                    customOrderId = customOrderId,
                    preferredMethod = preferredMethod,
                    redirectUrl = redirectUrl,
                    remark1 = remark1,
                    remark2 = remark2
                )
            ) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    _openOrderCheckout.tryEmit(res.data.id)
                    onCreated(res.data.id)
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun settleOrder(order: OrderEntity, isSuccess: Boolean) {
        viewModelScope.launch {
            when (val res = repository.settleOrder(order, isSuccess)) {
                is ActionResult.Success -> _messages.tryEmit(res.message)
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun addWalletMoney(amountText: String, onSuccess: () -> Unit = {}) {
        val user = currentUser.value ?: return
        val amount = amountText.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            when (val res = repository.addWalletMoney(user, amount)) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    onSuccess()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun requestWithdrawal(
        beneficiaryName: String,
        type: String,
        accountOrUpi: String,
        ifsc: String,
        amountText: String,
        note: String,
        onSuccess: () -> Unit = {}
    ) {
        val user = currentUser.value ?: return
        val amount = amountText.toDoubleOrNull() ?: 0.0
        viewModelScope.launch {
            when (
                val res = repository.requestWithdrawal(
                    user = user,
                    beneficiaryName = beneficiaryName,
                    type = type,
                    accountOrUpi = accountOrUpi,
                    ifsc = ifsc,
                    amount = amount,
                    note = note
                )
            ) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    onSuccess()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun togglePayoutStatus(payout: WalletPayoutEntity) {
        viewModelScope.launch {
            repository.togglePayoutStatus(payout)
            _messages.tryEmit("Payout status updated.")
        }
    }

    fun regenerateApiToken() {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.regenerateApiToken(user)) {
                is ActionResult.Success -> _messages.tryEmit(res.message)
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun updateWebhookUrl(url: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.updateWebhookUrl(user, url)) {
                is ActionResult.Success -> _messages.tryEmit(res.message)
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun purchasePlan(planId: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.purchaseSubscription(user, planId)) {
                is ActionResult.Success -> _messages.tryEmit(res.message)
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onSuccess: () -> Unit = {}
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.changePassword(user.id, currentPassword, newPassword, confirmPassword)) {
                is ActionResult.Success -> {
                    _messages.tryEmit(res.message)
                    onSuccess()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun updateProfile(name: String, company: String, location: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.updateProfile(user.id, name, company, location)) {
                is ActionResult.Success -> _messages.tryEmit(res.message)
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun adminAddUser(
        mobile: String,
        password: String,
        email: String,
        name: String,
        company: String,
        pin: String,
        pan: String,
        aadhaar: String,
        location: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            when (
                val res = repository.register(
                    mobile = mobile,
                    password = password,
                    email = email,
                    name = name,
                    company = company,
                    pin = pin,
                    pan = pan,
                    aadhaar = aadhaar,
                    location = location,
                    autoLogin = false
                )
            ) {
                is ActionResult.Success -> {
                    _messages.tryEmit("Merchant user '${res.data.name}' added.")
                    onSuccess()
                }
                is ActionResult.Error -> _messages.tryEmit(res.message)
            }
        }
    }

    fun adminToggleBan(user: UserEntity) {
        viewModelScope.launch {
            repository.adminToggleBan(user)
            _messages.tryEmit(if (user.isBanned) "User unbanned & unlocked." else "User banned.")
        }
    }

    fun adminExtendExpiry(user: UserEntity, days: Int = 30) {
        viewModelScope.launch {
            repository.adminExtendExpiry(user, days)
            _messages.tryEmit("Extended ${user.name}'s plan by $days days.")
        }
    }

    fun adminDeleteUser(userId: Long) {
        viewModelScope.launch {
            repository.adminDeleteUser(userId)
            _messages.tryEmit("User deleted.")
        }
    }
}
