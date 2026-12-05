package com.example.data.repository

import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.MerchantAccountEntity
import com.example.data.local.OrderEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserEntity
import com.example.data.local.WalletPayoutEntity
import com.example.data.model.ActionResult
import com.example.data.model.GatewayCatalog
import com.example.data.model.MerchantType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.random.Random

class GatewayRepository(
    private val db: AppDatabase,
    private val prefs: SessionPreferences
) {
    private val userDao = db.userDao()
    private val merchantDao = db.merchantAccountDao()
    private val orderDao = db.orderDao()
    private val payoutDao = db.walletPayoutDao()

    val disclaimerAccepted: Flow<Boolean> = prefs.disclaimerAccepted
    val loggedInUserId: Flow<Long?> = prefs.loggedInUserId

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = prefs.loggedInUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observeUserById(id)
    }

    fun observeMerchants(userId: Long): Flow<List<MerchantAccountEntity>> =
        merchantDao.observeMerchantsForUser(userId)

    fun observeOrders(userId: Long, isAdmin: Boolean): Flow<List<OrderEntity>> =
        if (isAdmin) orderDao.observeAllOrders() else orderDao.observeOrdersForUser(userId)

    fun observeOrderById(orderId: Long): Flow<OrderEntity?> =
        orderDao.observeOrderById(orderId)

    fun observePayouts(userId: Long, isAdmin: Boolean): Flow<List<WalletPayoutEntity>> =
        if (isAdmin) payoutDao.observeAllPayouts() else payoutDao.observePayoutsForUser(userId)

    fun observeManagedUsers(): Flow<List<UserEntity>> =
        userDao.observeManagedUsers()

    suspend fun acceptDisclaimer() {
        prefs.setDisclaimerAccepted(true)
    }

    suspend fun ensureSeeded() {
        if (userDao.getUserCount() > 0) return

        val now = formatDateTime(Date())
        val expiryFuture = addDaysToDate(30)
        val demoToken = "2048f66bef68633fa3262d7a398ab577"
        val demoInstance = "IUdit7892170504"

        val demoUserId = userDao.insertUser(
            UserEntity(
                name = "Udit Merchants",
                mobile = "9876543210",
                role = "User",
                passwordHash = hashPassword("demo1234"),
                email = "merchant@udittechz.in",
                company = "UditTechz Retail Pvt Ltd",
                pin = "110001",
                pan = "ABCDE1234F",
                aadhaar = "452189632147",
                location = "NewDelhi",
                userToken = demoToken,
                instanceId = demoInstance,
                expiryDate = expiryFuture,
                walletBalance = 2450.0,
                callbackUrl = "https://udittechz.in/api/webhook"
            )
        )

        userDao.insertUser(
            UserEntity(
                name = "Gateway Admin",
                mobile = "9999999999",
                role = "Admin",
                passwordHash = hashPassword("admin1234"),
                email = "admin@udittechz.in",
                company = "UditTechz UpiGetway HQ",
                pin = "400001",
                pan = "ADMNX9999K",
                aadhaar = "998877665544",
                location = "Mumbai",
                userToken = generateHexToken(),
                instanceId = generateInstanceId(),
                expiryDate = addDaysToDate(365),
                walletBalance = 15000.0,
                callbackUrl = "https://udittechz.in/admin/webhook"
            )
        )

        merchantDao.insertMerchant(
            MerchantAccountEntity(
                userId = demoUserId,
                userToken = demoToken,
                merchantType = MerchantType.HDFC.code,
                mobileNumber = "9876543210",
                upiId = "udittechz.vyapar@hdfcbank",
                merchantId = "TID9982410",
                sessionOrToken = "SESS_HDFC_ACTIVE",
                extraConfig = "PIN:****",
                status = "Active",
                lastSyncAt = now
            )
        )

        merchantDao.insertMerchant(
            MerchantAccountEntity(
                userId = demoUserId,
                userToken = demoToken,
                merchantType = MerchantType.PHONEPE.code,
                mobileNumber = "9876543210",
                upiId = "Q987654321@ybl",
                merchantId = "MERCH_PPE_8821",
                sessionOrToken = "PPE_TOKEN_VERIFIED",
                extraConfig = "Store: Main Counter",
                status = "Active",
                lastSyncAt = now
            )
        )

        merchantDao.insertMerchant(
            MerchantAccountEntity(
                userId = demoUserId,
                userToken = demoToken,
                merchantType = MerchantType.PAYTM.code,
                mobileNumber = "9811223344",
                upiId = "9811223344@paytm",
                merchantId = "PaytmMid7712",
                sessionOrToken = "",
                extraConfig = "",
                status = "Deactive",
                lastSyncAt = now
            )
        )

        orderDao.insertOrder(
            OrderEntity(
                userId = demoUserId,
                userToken = demoToken,
                orderId = "ORD1705047510",
                byteTransactionId = "BYTE48211705047510",
                gatewayTxn = "7845259912",
                customerMobile = "8797690941",
                amount = 499.0,
                method = "HDFC",
                utr = "454525454245",
                upiLink = buildUpiUri("udittechz.vyapar@hdfcbank", "Udit Merchants", 499.0, "ORD1705047510", "7845259912"),
                redirectUrl = "https://udittechz.in/success",
                remark1 = "Starter Plan Renewal",
                remark2 = "Counter 1",
                status = "SUCCESS",
                createdAt = now,
                createdAtMillis = System.currentTimeMillis() - 3600_000L
            )
        )

        orderDao.insertOrder(
            OrderEntity(
                userId = demoUserId,
                userToken = demoToken,
                orderId = "ORD1705048821",
                byteTransactionId = "BYTE91341705048821",
                gatewayTxn = "8839201441",
                customerMobile = "9123456780",
                amount = 1250.0,
                method = "PhonePe",
                utr = "",
                upiLink = buildUpiUri("Q987654321@ybl", "Udit Merchants", 1250.0, "ORD1705048821", "8839201441"),
                redirectUrl = "https://udittechz.in/success",
                remark1 = "Invoice #204",
                remark2 = "Online Store",
                status = "PENDING",
                createdAt = now,
                createdAtMillis = System.currentTimeMillis() - 900_000L
            )
        )

        payoutDao.insertPayout(
            WalletPayoutEntity(
                userId = demoUserId,
                userToken = demoToken,
                transactionId = "WDL8841209341",
                orderId = "PAYOUT1024",
                accountName = "Udit Kumar",
                accountOrUpi = "udit@okaxis",
                ifsc = "UTIB0000123",
                type = "UPI",
                amount = 500.0,
                chargeAmount = 0.0,
                note = "Vendor Settlement",
                status = "Success",
                createdAt = now,
                createdAtMillis = System.currentTimeMillis() - 7200_000L
            )
        )
    }

    suspend fun login(mobile: String, password: String): ActionResult<UserEntity> {
        val cleanMobile = mobile.trim()
        if (cleanMobile.length != 10 || !cleanMobile.all { it.isDigit() }) {
            return ActionResult.Error("Enter a valid 10-digit mobile number.")
        }
        if (password.isBlank()) {
            return ActionResult.Error("Please enter your password.")
        }

        val user = userDao.getUserByMobile(cleanMobile)
            ?: return ActionResult.Error("Mobile number does not exist.")

        if (user.isBanned) {
            return ActionResult.Error("Account locked by administrator. Contact support.")
        }
        if (user.failedLoginAttempts >= 3) {
            return ActionResult.Error("Account locked after 3 failed attempts. Contact administrator.")
        }

        if (hashPassword(password) == user.passwordHash) {
            val updated = user.copy(failedLoginAttempts = 0)
            userDao.updateUser(updated)
            prefs.setLoggedInUserId(updated.id)
            return ActionResult.Success(updated, "Login successful!")
        } else {
            val attempts = user.failedLoginAttempts + 1
            userDao.updateUser(user.copy(failedLoginAttempts = attempts))
            return if (attempts >= 3) {
                ActionResult.Error("Account locked! Too many failed login attempts.")
            } else {
                ActionResult.Error("Invalid password! Attempt $attempts of 3.")
            }
        }
    }

    suspend fun register(
        mobile: String,
        password: String,
        email: String,
        name: String,
        company: String,
        pin: String,
        pan: String,
        aadhaar: String,
        location: String,
        autoLogin: Boolean = false
    ): ActionResult<UserEntity> {
        val cleanMobile = mobile.trim()
        val cleanEmail = email.trim()
        val cleanPan = pan.trim().uppercase(Locale.US)
        val cleanAadhaar = aadhaar.trim()
        val cleanPin = pin.trim()

        if (cleanMobile.length != 10 || !cleanMobile.all { it.isDigit() }) {
            return ActionResult.Error("Mobile number must be 10 digits.")
        }
        if (password.length < 4) {
            return ActionResult.Error("Password must be at least 4 characters.")
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return ActionResult.Error("Enter a valid email address.")
        }
        if (name.isBlank() || company.isBlank() || location.isBlank()) {
            return ActionResult.Error("Name, Company, and Location are required.")
        }
        if (cleanPin.length != 6 || !cleanPin.all { it.isDigit() }) {
            return ActionResult.Error("Area PIN must be 6 digits.")
        }
        if (!Regex("^[A-Z]{5}[0-9]{4}[A-Z]$").matches(cleanPan)) {
            return ActionResult.Error("PAN format must be AAAAANNNNA (e.g. ABCDE1234F).")
        }
        if (cleanAadhaar.length != 12 || !cleanAadhaar.all { it.isDigit() }) {
            return ActionResult.Error("Aadhaar number must be 12 digits.")
        }

        if (userDao.getUserByMobile(cleanMobile) != null) {
            return ActionResult.Error("Mobile number already exists.")
        }
        if (userDao.getUserByEmail(cleanEmail) != null) {
            return ActionResult.Error("Email address already exists.")
        }
        if (userDao.getUserByPan(cleanPan) != null) {
            return ActionResult.Error("PAN number already exists.")
        }
        if (userDao.getUserByAadhaar(cleanAadhaar) != null) {
            return ActionResult.Error("Aadhaar number already exists.")
        }

        val newUser = UserEntity(
            name = name.trim(),
            mobile = cleanMobile,
            role = "User",
            passwordHash = hashPassword(password),
            email = cleanEmail,
            company = company.trim(),
            pin = cleanPin,
            pan = cleanPan,
            aadhaar = cleanAadhaar,
            location = location.trim(),
            userToken = generateHexToken(),
            instanceId = generateInstanceId(),
            expiryDate = addDaysToDate(3),
            walletBalance = 0.0,
            callbackUrl = ""
        )

        val insertedId = userDao.insertUser(newUser)
        val saved = newUser.copy(id = insertedId)
        if (autoLogin) {
            prefs.setLoggedInUserId(insertedId)
        }
        return ActionResult.Success(saved, "Registration successful! 3-day trial activated.")
    }

    suspend fun logout() {
        prefs.setLoggedInUserId(null)
    }

    suspend fun resetPasswordByMobileAndPan(
        mobile: String,
        pan: String,
        newPassword: String
    ): ActionResult<Unit> {
        val user = userDao.getUserByMobile(mobile.trim())
            ?: return ActionResult.Error("No account found for this mobile number.")
        if (!user.pan.equals(pan.trim(), ignoreCase = true)) {
            return ActionResult.Error("PAN number does not match our records.")
        }
        if (newPassword.length < 4) {
            return ActionResult.Error("New password must be at least 4 characters.")
        }
        userDao.updateUser(
            user.copy(
                passwordHash = hashPassword(newPassword),
                failedLoginAttempts = 0
            )
        )
        return ActionResult.Success(Unit, "Password reset successfully. You can now log in.")
    }

    suspend fun changePassword(
        userId: Long,
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): ActionResult<Unit> {
        val user = userDao.getUserById(userId) ?: return ActionResult.Error("User not found.")
        if (hashPassword(currentPassword) != user.passwordHash) {
            return ActionResult.Error("Current password does not match.")
        }
        if (newPassword.length < 4) {
            return ActionResult.Error("New password must be at least 4 characters.")
        }
        if (newPassword != confirmPassword) {
            return ActionResult.Error("New password and confirm password do not match.")
        }
        userDao.updateUser(user.copy(passwordHash = hashPassword(newPassword)))
        return ActionResult.Success(Unit, "Password changed successfully.")
    }

    suspend fun updateProfile(
        userId: Long,
        name: String,
        company: String,
        location: String
    ): ActionResult<Unit> {
        val user = userDao.getUserById(userId) ?: return ActionResult.Error("User not found.")
        if (name.isBlank() || company.isBlank() || location.isBlank()) {
            return ActionResult.Error("Name, company, and location cannot be empty.")
        }
        userDao.updateUser(
            user.copy(
                name = name.trim(),
                company = company.trim(),
                location = location.trim()
            )
        )
        return ActionResult.Success(Unit, "Profile updated.")
    }

    suspend fun addMerchant(
        user: UserEntity,
        type: MerchantType,
        cashierMobile: String
    ): ActionResult<MerchantAccountEntity> {
        val cleanMobile = cashierMobile.trim()
        if (cleanMobile.length != 10 || !cleanMobile.all { it.isDigit() }) {
            return ActionResult.Error("Enter a valid 10-digit cashier mobile number.")
        }
        val entity = MerchantAccountEntity(
            userId = user.id,
            userToken = user.userToken,
            merchantType = type.code,
            mobileNumber = cleanMobile,
            upiId = "$cleanMobile${type.defaultUpiSuffix}",
            status = "Deactive",
            lastSyncAt = formatDateTime(Date())
        )
        val id = merchantDao.insertMerchant(entity)
        return ActionResult.Success(entity.copy(id = id), "${type.displayName} added. Verify to activate.")
    }

    suspend fun verifyMerchant(
        merchantId: Long,
        user: UserEntity,
        field1: String,
        field2: String = "",
        field3: String = ""
    ): ActionResult<Unit> {
        val merchant = merchantDao.getMerchantById(merchantId)
            ?: return ActionResult.Error("Merchant record not found.")

        val type = MerchantType.fromCode(merchant.merchantType)
        val f1 = field1.trim()
        val f2 = field2.trim()
        val f3 = field3.trim()

        val updated = when (type) {
            MerchantType.HDFC -> {
                if (f1.length < 4 || f2.length < 4) {
                    return ActionResult.Error("Enter valid OTP and PIN (min 4 digits).")
                }
                merchant.copy(
                    merchantId = "TID${Random.nextInt(100000, 999999)}",
                    sessionOrToken = "HDFC_SESS_${Random.nextInt(10000, 99999)}",
                    extraConfig = "PIN Verified",
                    upiId = "${merchant.mobileNumber}@hdfcbank",
                    status = "Active",
                    lastSyncAt = formatDateTime(Date())
                )
            }
            MerchantType.PHONEPE -> {
                if (f1.length < 4) {
                    return ActionResult.Error("Enter the 4-6 digit PhonePe OTP.")
                }
                merchant.copy(
                    merchantId = "PPE_${Random.nextInt(10000, 99999)}",
                    sessionOrToken = "PPE_AUTH_${generateHexToken().take(12)}",
                    extraConfig = "Store Linked",
                    upiId = "Q${merchant.mobileNumber.takeLast(6)}@ybl",
                    status = "Active",
                    lastSyncAt = formatDateTime(Date())
                )
            }
            MerchantType.PAYTM -> {
                if (f1.isBlank() || f2.isBlank() || !f2.contains("@")) {
                    return ActionResult.Error("Enter valid Paytm Merchant ID (MID) and UPI ID.")
                }
                merchant.copy(
                    merchantId = f1,
                    upiId = f2,
                    sessionOrToken = "PAYTM_MID_ACTIVE",
                    status = "Active",
                    lastSyncAt = formatDateTime(Date())
                )
            }
            MerchantType.BHARATPE -> {
                if (f1.isBlank() || f2.isBlank() || f3.isBlank()) {
                    return ActionResult.Error("Merchant ID, Cookie, and Token are all required.")
                }
                merchant.copy(
                    merchantId = f1,
                    sessionOrToken = f3,
                    extraConfig = "Cookie: ${f2.take(16)}...",
                    upiId = "${merchant.mobileNumber}@bharatpe",
                    status = "Active",
                    lastSyncAt = formatDateTime(Date())
                )
            }
            MerchantType.GOOGLEPAY -> {
                if (f1.isBlank() || f2.isBlank() || !f2.contains("@")) {
                    return ActionResult.Error("Valid Instance ID and UPI ID are required.")
                }
                if (f1 != user.instanceId) {
                    return ActionResult.Error("Instance ID does not match your profile (${user.instanceId}).")
                }
                merchant.copy(
                    merchantId = f1,
                    upiId = f2,
                    sessionOrToken = "https://udittechz.in/api/instance/events/google-pay?instance=$f1",
                    status = "Active",
                    lastSyncAt = formatDateTime(Date())
                )
            }
        }

        merchantDao.updateMerchant(updated)
        return ActionResult.Success(Unit, "${type.displayName} connected successfully!")
    }

    suspend fun deleteMerchant(merchantId: Long): ActionResult<Unit> {
        merchantDao.deleteMerchantById(merchantId)
        return ActionResult.Success(Unit, "Merchant removed.")
    }

    suspend fun createOrder(
        user: UserEntity,
        customerMobile: String,
        amount: Double,
        customOrderId: String,
        preferredMethod: MerchantType?,
        redirectUrl: String,
        remark1: String,
        remark2: String
    ): ActionResult<OrderEntity> {
        if (amount <= 0.0) {
            return ActionResult.Error("Enter an amount greater than ₹0.")
        }
        val cleanMobile = customerMobile.trim()
        if (cleanMobile.length != 10 || !cleanMobile.all { it.isDigit() }) {
            return ActionResult.Error("Customer mobile number must be 10 digits.")
        }
        if (isPlanExpired(user.expiryDate)) {
            return ActionResult.Error("Your subscription plan has expired. Please renew.")
        }

        val activeMerchants = merchantDao.getActiveMerchantsForUser(user.id)
        val chosenMerchant = if (preferredMethod != null) {
            activeMerchants.firstOrNull { it.merchantType.equals(preferredMethod.code, ignoreCase = true) }
        } else {
            activeMerchants.firstOrNull()
        } ?: return ActionResult.Error("No active merchant linked. Connect & verify a merchant in UPI Settings first.")

        val finalOrderId = customOrderId.trim().ifBlank { "ORD${System.currentTimeMillis()}" }
        if (orderDao.getOrderByOrderId(finalOrderId, user.id) != null) {
            return ActionResult.Error("Order ID '$finalOrderId' already exists.")
        }

        val gatewayTxn = Random.nextLong(1_000_000_000L, 9_999_999_999L).toString()
        val byteTxn = "BYTE${Random.nextInt(1111, 9999)}${System.currentTimeMillis() / 1000}"
        val payeeVpa = chosenMerchant.upiId.ifBlank { "${chosenMerchant.mobileNumber}@upi" }
        val upiUri = buildUpiUri(
            vpa = payeeVpa,
            payeeName = user.company.ifBlank { user.name },
            amount = amount,
            txnNote = remark1.ifBlank { finalOrderId },
            txnRef = gatewayTxn
        )

        val order = OrderEntity(
            userId = user.id,
            userToken = user.userToken,
            orderId = finalOrderId,
            byteTransactionId = byteTxn,
            gatewayTxn = gatewayTxn,
            customerMobile = cleanMobile,
            amount = amount,
            method = chosenMerchant.merchantType,
            utr = "",
            upiLink = upiUri,
            redirectUrl = redirectUrl.trim().ifBlank { "https://udittechz.in/success" },
            remark1 = remark1.trim(),
            remark2 = remark2.trim(),
            status = "PENDING",
            createdAt = formatDateTime(Date())
        )
        val insertedId = orderDao.insertOrder(order)
        return ActionResult.Success(order.copy(id = insertedId), "Order created! Ready for UPI QR payment.")
    }

    suspend fun settleOrder(order: OrderEntity, isSuccess: Boolean): ActionResult<OrderEntity> {
        val utr = if (isSuccess) {
            buildString {
                repeat(12) { append(Random.nextInt(0, 10)) }
            }
        } else {
            ""
        }
        val updated = order.copy(
            status = if (isSuccess) "SUCCESS" else "FAILED",
            utr = utr
        )
        orderDao.updateOrder(updated)
        return ActionResult.Success(
            updated,
            if (isSuccess) "Payment received! UTR: $utr" else "Order marked as failed."
        )
    }

    suspend fun addWalletMoney(user: UserEntity, amount: Double): ActionResult<Double> {
        if (amount < 50.0) {
            return ActionResult.Error("Minimum add money amount is ₹50.")
        }
        val rounded = amount.roundToInt().toDouble()
        val charge = ((rounded * 2.0) / 100.0)
        val updatedBalance = user.walletBalance + rounded
        userDao.updateUser(user.copy(walletBalance = updatedBalance))

        payoutDao.insertPayout(
            WalletPayoutEntity(
                userId = user.id,
                userToken = user.userToken,
                transactionId = "TOP${System.currentTimeMillis()}",
                orderId = "ADD${Random.nextInt(100000, 999999)}",
                accountName = user.name,
                accountOrUpi = "Wallet Top-up",
                ifsc = "-",
                type = "ADD_MONEY",
                amount = rounded,
                chargeAmount = charge,
                note = "2% Gateway Charge (₹${String.format(Locale.US, "%.2f", charge)})",
                status = "Success",
                createdAt = formatDateTime(Date())
            )
        )
        return ActionResult.Success(updatedBalance, "₹${rounded.toInt()} added to wallet.")
    }

    suspend fun requestWithdrawal(
        user: UserEntity,
        beneficiaryName: String,
        type: String,
        accountOrUpi: String,
        ifsc: String,
        amount: Double,
        note: String
    ): ActionResult<Unit> {
        if (beneficiaryName.isBlank() || accountOrUpi.isBlank()) {
            return ActionResult.Error("Beneficiary name and Account/UPI ID are required.")
        }
        if (type != "UPI" && type != "BANK") {
            return ActionResult.Error("Payout type must be UPI or BANK.")
        }
        if (type == "BANK" && ifsc.isBlank()) {
            return ActionResult.Error("IFSC code is required for bank transfers.")
        }
        if (amount < 10.0) {
            return ActionResult.Error("Minimum withdrawal amount is ₹10.")
        }
        if (user.walletBalance < amount) {
            return ActionResult.Error("Wallet balance is low (Available: ₹${String.format(Locale.US, "%.2f", user.walletBalance)}).")
        }

        val updatedBal = user.walletBalance - amount
        userDao.updateUser(user.copy(walletBalance = updatedBal))

        payoutDao.insertPayout(
            WalletPayoutEntity(
                userId = user.id,
                userToken = user.userToken,
                transactionId = "WDL${Random.nextLong(10000000L, 99999999L)}",
                orderId = "PO${System.currentTimeMillis() / 1000}",
                accountName = beneficiaryName.trim(),
                accountOrUpi = accountOrUpi.trim(),
                ifsc = if (type == "UPI") "UPI" else ifsc.trim().uppercase(Locale.US),
                type = type,
                amount = amount,
                chargeAmount = 0.0,
                note = note.trim().ifBlank { "Merchant Payout" },
                status = "Pending",
                createdAt = formatDateTime(Date())
            )
        )
        return ActionResult.Success(Unit, "Payout order submitted successfully!")
    }

    suspend fun togglePayoutStatus(payout: WalletPayoutEntity) {
        val next = if (payout.status == "Success") "Pending" else "Success"
        payoutDao.updatePayout(payout.copy(status = next))
    }

    suspend fun regenerateApiToken(user: UserEntity): ActionResult<String> {
        val newToken = generateHexToken()
        userDao.updateUser(user.copy(userToken = newToken))
        merchantDao.updateUserTokenForMerchants(user.id, newToken)
        orderDao.updateUserTokenForOrders(user.id, newToken)
        return ActionResult.Success(newToken, "New API Token generated!")
    }

    suspend fun updateWebhookUrl(user: UserEntity, url: String): ActionResult<Unit> {
        val trimmed = url.trim()
        val regex = Regex("^https?://[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$")
        if (!regex.matches(trimmed)) {
            return ActionResult.Error("Invalid webhook URL. Must start with http:// or https:// and include a valid domain.")
        }
        userDao.updateUser(user.copy(callbackUrl = trimmed))
        return ActionResult.Success(Unit, "Webhook URL updated successfully.")
    }

    suspend fun purchaseSubscription(user: UserEntity, planId: Int): ActionResult<String> {
        val plan = GatewayCatalog.plans.firstOrNull { it.id == planId }
            ?: return ActionResult.Error("Invalid plan selected.")
        // TODO: Integrate live billing checkout callback when connected to production backend.
        val newExpiry = addMonthsFromBestDate(user.expiryDate, plan.durationMonths)
        userDao.updateUser(user.copy(expiryDate = newExpiry))
        return ActionResult.Success(
            newExpiry,
            "${plan.name} Plan activated (Simulated Checkout)! Valid until $newExpiry."
        )
    }

    suspend fun adminToggleBan(targetUser: UserEntity) {
        userDao.updateUser(
            targetUser.copy(
                isBanned = !targetUser.isBanned,
                failedLoginAttempts = 0
            )
        )
    }

    suspend fun adminExtendExpiry(targetUser: UserEntity, days: Int) {
        userDao.updateUser(targetUser.copy(expiryDate = addDaysToDate(days)))
    }

    suspend fun adminDeleteUser(targetUserId: Long) {
        userDao.deleteUserById(targetUserId)
    }

    fun isPlanExpired(expiryDate: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val exp = sdf.parse(expiryDate) ?: return true
            val todayStr = sdf.format(Date())
            val today = sdf.parse(todayStr) ?: return true
            exp.before(today)
        } catch (_: Exception) {
            true
        }
    }

    companion object {
        fun buildUpiUri(
            vpa: String,
            payeeName: String,
            amount: Double,
            txnNote: String,
            txnRef: String
        ): String {
            val formattedAmt = String.format(Locale.US, "%.2f", amount)
            return Uri.Builder()
                .scheme("upi")
                .authority("pay")
                .appendQueryParameter("pa", vpa)
                .appendQueryParameter("pn", payeeName)
                .appendQueryParameter("am", formattedAmt)
                .appendQueryParameter("cu", "INR")
                .appendQueryParameter("tn", txnNote)
                .appendQueryParameter("tr", txnRef)
                .build()
                .toString()
        }

        fun hashPassword(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
            return digest.joinToString("") { "%02x".format(it) }
        }

        fun generateHexToken(): String {
            val seed = "${System.nanoTime()}-${Random.nextLong()}"
            val digest = MessageDigest.getInstance("MD5").digest(seed.toByteArray())
            return digest.joinToString("") { "%02x".format(it) }
        }

        fun generateInstanceId(): String {
            val chars = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
            val prefix = buildString {
                append('I')
                repeat(9) { append(chars[Random.nextInt(chars.length)]) }
            }
            val rand3 = Random.nextInt(100, 999)
            val ts = (System.currentTimeMillis() / 1000).toString().takeLast(6)
            return "$prefix$rand3$ts"
        }

        fun formatDateTime(date: Date): String =
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(date)

        fun addDaysToDate(days: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, days)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }

        fun addMonthsFromBestDate(currentExpiry: String, months: Int): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val cal = Calendar.getInstance()
            val parsed = runCatching { sdf.parse(currentExpiry) }.getOrNull()
            if (parsed != null && parsed.after(Date())) {
                cal.time = parsed
            }
            cal.add(Calendar.MONTH, months)
            return sdf.format(cal.time)
        }
    }
}
