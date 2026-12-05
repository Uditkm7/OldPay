package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE mobile = :mobile LIMIT 1")
    suspend fun getUserByMobile(mobile: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE pan = :pan LIMIT 1")
    suspend fun getUserByPan(pan: String): UserEntity?

    @Query("SELECT * FROM users WHERE aadhaar = :aadhaar LIMIT 1")
    suspend fun getUserByAadhaar(aadhaar: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'User' ORDER BY id DESC")
    fun observeManagedUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: Long)
}

@Dao
interface MerchantAccountDao {
    @Query("SELECT * FROM merchant_accounts WHERE userId = :userId ORDER BY id DESC")
    fun observeMerchantsForUser(userId: Long): Flow<List<MerchantAccountEntity>>

    @Query("SELECT * FROM merchant_accounts WHERE userId = :userId AND status = 'Active'")
    suspend fun getActiveMerchantsForUser(userId: Long): List<MerchantAccountEntity>

    @Query("SELECT * FROM merchant_accounts WHERE id = :id LIMIT 1")
    suspend fun getMerchantById(id: Long): MerchantAccountEntity?

    @Query("SELECT * FROM merchant_accounts WHERE userId = :userId AND merchantType = :type AND status = 'Active' LIMIT 1")
    suspend fun getActiveMerchantByType(userId: Long, type: String): MerchantAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMerchant(merchant: MerchantAccountEntity): Long

    @Update
    suspend fun updateMerchant(merchant: MerchantAccountEntity)

    @Query("DELETE FROM merchant_accounts WHERE id = :id")
    suspend fun deleteMerchantById(id: Long)

    @Query("UPDATE merchant_accounts SET userToken = :newToken WHERE userId = :userId")
    suspend fun updateUserTokenForMerchants(userId: Long, newToken: String)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeOrdersForUser(userId: Long): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    fun observeOrderById(id: Long): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE orderId = :orderId AND userId = :userId LIMIT 1")
    suspend fun getOrderByOrderId(orderId: String, userId: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("UPDATE orders SET userToken = :newToken WHERE userId = :userId")
    suspend fun updateUserTokenForOrders(userId: Long, newToken: String)
}

@Dao
interface WalletPayoutDao {
    @Query("SELECT * FROM wallet_payouts WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observePayoutsForUser(userId: Long): Flow<List<WalletPayoutEntity>>

    @Query("SELECT * FROM wallet_payouts ORDER BY createdAtMillis DESC")
    fun observeAllPayouts(): Flow<List<WalletPayoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayout(payout: WalletPayoutEntity): Long

    @Update
    suspend fun updatePayout(payout: WalletPayoutEntity)
}
