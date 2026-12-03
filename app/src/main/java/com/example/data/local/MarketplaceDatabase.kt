package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.*

@Database(
    entities = [
        UserEntity::class,
        SellerProfileEntity::class,
        ProductEntity::class,
        ProductImageEntity::class,
        FabricDetailEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        PaymentEntity::class,
        PayoutEntity::class,
        CustomRequestEntity::class,
        QuoteEntity::class,
        ReviewEntity::class,
        DisputeEntity::class,
        MessageEntity::class,
        SettingsEntity::class,
        PriceHistoryEntity::class,
        SavedItemEntity::class,
        AddressEntity::class,
        ReportEntity::class,
        NotificationEntity::class,
        AdminLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class MarketplaceDatabase : RoomDatabase() {
    abstract fun dao(): MarketplaceDao

    companion object {
        @Volatile
        private var INSTANCE: MarketplaceDatabase? = null

        fun getInstance(context: Context): MarketplaceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MarketplaceDatabase::class.java,
                    "african_one_101.db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
