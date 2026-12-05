package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        MerchantAccountEntity::class,
        OrderEntity::class,
        WalletPayoutEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun merchantAccountDao(): MerchantAccountDao
    abstract fun orderDao(): OrderDao
    abstract fun walletPayoutDao(): WalletPayoutDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "upigetway.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
