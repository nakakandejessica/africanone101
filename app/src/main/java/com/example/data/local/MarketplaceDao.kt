package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketplaceDao {
    // Users
    @Query("SELECT * FROM users ORDER BY id ASC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // Seller Profiles
    @Query("SELECT * FROM seller_profiles ORDER BY isDesignerOfMonth DESC, isFeatured DESC, ratingAvg DESC")
    fun observeSellerProfiles(): Flow<List<SellerProfileEntity>>

    @Query("SELECT * FROM seller_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getSellerProfile(userId: Long): SellerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSellerProfile(profile: SellerProfileEntity)

    @Update
    suspend fun updateSellerProfile(profile: SellerProfileEntity)

    // Products & Images & Fabric Details
    @Query("SELECT * FROM products ORDER BY isFeatured DESC, id DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProductById(productId: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProduct(productId: Long)

    @Query("SELECT * FROM product_images ORDER BY sortOrder ASC, id ASC")
    fun observeProductImages(): Flow<List<ProductImageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProductImage(image: ProductImageEntity): Long

    @Query("DELETE FROM product_images WHERE productId = :productId")
    suspend fun deleteProductImages(productId: Long)

    @Query("SELECT * FROM fabric_details")
    fun observeFabricDetails(): Flow<List<FabricDetailEntity>>

    @Query("SELECT * FROM fabric_details WHERE productId = :productId LIMIT 1")
    suspend fun getFabricDetail(productId: Long): FabricDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFabricDetail(detail: FabricDetailEntity)

    // Cart
    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE buyerId = :buyerId")
    suspend fun getCartItemsForBuyer(buyerId: Long): List<CartItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItemEntity): Long

    @Update
    suspend fun updateCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE id = :cartItemId")
    suspend fun deleteCartItem(cartItemId: Long)

    @Query("DELETE FROM cart_items WHERE buyerId = :buyerId")
    suspend fun clearCartForBuyer(buyerId: Long)

    // Orders & Order Items
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: Long): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Update
    suspend fun updateOrder(order: OrderEntity)

    @Query("SELECT * FROM order_items")
    fun observeOrderItems(): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getOrderItemsByOrder(orderId: Long): List<OrderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItem(item: OrderItemEntity): Long

    // Payments & Payouts
    @Query("SELECT * FROM payments ORDER BY createdAt DESC")
    fun observePayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE orderId = :orderId LIMIT 1")
    suspend fun getPaymentByOrder(orderId: Long): PaymentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentEntity)

    @Query("SELECT * FROM payouts ORDER BY createdAt DESC")
    fun observePayouts(): Flow<List<PayoutEntity>>

    @Query("SELECT * FROM payouts WHERE orderId = :orderId")
    suspend fun getPayoutsByOrder(orderId: Long): List<PayoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayout(payout: PayoutEntity): Long

    @Update
    suspend fun updatePayout(payout: PayoutEntity)

    // Custom Requests & Quotes
    @Query("SELECT * FROM custom_requests ORDER BY createdAt DESC")
    fun observeCustomRequests(): Flow<List<CustomRequestEntity>>

    @Query("SELECT * FROM custom_requests WHERE id = :id LIMIT 1")
    suspend fun getCustomRequestById(id: Long): CustomRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomRequest(req: CustomRequestEntity): Long

    @Update
    suspend fun updateCustomRequest(req: CustomRequestEntity)

    @Query("SELECT * FROM quotes ORDER BY createdAt DESC")
    fun observeQuotes(): Flow<List<QuoteEntity>>

    @Query("SELECT * FROM quotes WHERE requestId = :requestId")
    suspend fun getQuotesByRequest(requestId: Long): List<QuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: QuoteEntity): Long

    @Update
    suspend fun updateQuote(quote: QuoteEntity)

    // Reviews
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeReviews(): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity): Long

    @Query("DELETE FROM reviews WHERE id = :reviewId")
    suspend fun deleteReview(reviewId: Long)

    // Disputes
    @Query("SELECT * FROM disputes ORDER BY createdAt DESC")
    fun observeDisputes(): Flow<List<DisputeEntity>>

    @Query("SELECT * FROM disputes WHERE id = :disputeId LIMIT 1")
    suspend fun getDisputeById(disputeId: Long): DisputeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDispute(dispute: DisputeEntity): Long

    @Update
    suspend fun updateDispute(dispute: DisputeEntity)

    // Messages
    @Query("SELECT * FROM messages ORDER BY createdAt DESC")
    fun observeMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: MessageEntity): Long

    // Settings
    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: SettingsEntity)

    // Price History
    @Query("SELECT * FROM price_history ORDER BY changedAt DESC")
    fun observePriceHistory(): Flow<List<PriceHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(entry: PriceHistoryEntity): Long

    // Saved Items
    @Query("SELECT * FROM saved_items ORDER BY savedAt DESC")
    fun observeSavedItems(): Flow<List<SavedItemEntity>>

    @Query("SELECT * FROM saved_items WHERE buyerId = :buyerId AND productId = :productId LIMIT 1")
    suspend fun getSavedItem(buyerId: Long, productId: Long): SavedItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedItem(item: SavedItemEntity): Long

    @Query("DELETE FROM saved_items WHERE id = :id")
    suspend fun deleteSavedItem(id: Long)

    // Buyer Addresses
    @Query("SELECT * FROM buyer_addresses ORDER BY isDefault DESC, id DESC")
    fun observeAddresses(): Flow<List<AddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: AddressEntity): Long

    @Query("DELETE FROM buyer_addresses WHERE id = :id")
    suspend fun deleteAddress(id: Long)

    // Reports
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun observeReports(): Flow<List<ReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity): Long

    @Update
    suspend fun updateReport(report: ReportEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markNotificationsRead(userId: Long)

    // Admin Activity Logs
    @Query("SELECT * FROM admin_activity_logs ORDER BY createdAt DESC")
    fun observeAdminLogs(): Flow<List<AdminLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminLog(log: AdminLogEntity): Long
}
