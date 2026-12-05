package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["mobile"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobile: String,
    val role: String = "User",
    val passwordHash: String,
    val email: String,
    val company: String,
    val pin: String,
    val pan: String,
    val aadhaar: String,
    val location: String,
    val userToken: String,
    val instanceId: String,
    val expiryDate: String,
    val walletBalance: Double = 0.0,
    val callbackUrl: String = "",
    val failedLoginAttempts: Int = 0,
    val isBanned: Boolean = false
)

@Entity(tableName = "merchant_accounts")
data class MerchantAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userToken: String,
    val merchantType: String,
    val mobileNumber: String,
    val upiId: String = "",
    val merchantId: String = "",
    val sessionOrToken: String = "",
    val extraConfig: String = "",
    val status: String = "Deactive",
    val lastSyncAt: String
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userToken: String,
    val orderId: String,
    val byteTransactionId: String,
    val gatewayTxn: String,
    val customerMobile: String,
    val amount: Double,
    val method: String,
    val utr: String = "",
    val upiLink: String = "",
    val redirectUrl: String = "",
    val remark1: String = "",
    val remark2: String = "",
    val status: String = "PENDING",
    val createdAt: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_payouts")
data class WalletPayoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val userToken: String,
    val transactionId: String,
    val orderId: String,
    val accountName: String,
    val accountOrUpi: String,
    val ifsc: String = "",
    val type: String,
    val amount: Double,
    val chargeAmount: Double = 0.0,
    val note: String = "",
    val status: String = "Pending",
    val createdAt: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
