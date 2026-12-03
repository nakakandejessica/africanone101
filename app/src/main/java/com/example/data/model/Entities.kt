package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// 1. users
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val fullName: String,
    val phone: String,
    val role: String, // ADMIN, SELLER, BUYER
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 2. seller_profiles
@Entity(tableName = "seller_profiles")
data class SellerProfileEntity(
    @PrimaryKey val userId: Long,
    val shopName: String,
    val bio: String,
    val location: String,
    val category: String, // Designer, Student Designer, Fabric Seller, Craft Maker
    val status: String, // PENDING, VERIFIED, TRUSTED, REJECTED, SUSPENDED
    val momoNumber: String,
    val studentIdOrSchool: String = "",
    val idDocumentUri: String = "",
    val samplePhotoUris: String = "", // comma-separated URIs or drawable keys
    val fabricType: String = "",
    val unitSize: String = "",
    val printOrigin: String = "",
    val printMeaning: String = "",
    val isFeatured: Boolean = false,
    val isDesignerOfMonth: Boolean = false,
    val isNewCreatorSpotlight: Boolean = false,
    val ratingAvg: Double = 4.8,
    val completedOrders: Int = 0,
    val commissionOverride: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// 3. products
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val title: String,
    val description: String,
    val section: String, // SHOP, FABRICS, CRAFTS
    val category: String, // Women, Men, Kids, Plus Size, Kitenge, Ankara, Kente, Bark Cloth, Beadwork, Weaving, Leather, Wood, Pottery, Jewellery
    val occasion: String, // Weddings, Introductions, Graduation, Office, Church, Christmas, Everyday
    val priceUgx: Double,
    val salePriceUgx: Double? = null,
    val saleStartMs: Long? = null,
    val saleEndMs: Long? = null,
    val sizes: String, // e.g. "S,M,L,XL,Plus,Custom" or "6 Yards"
    val material: String,
    val stock: Int,
    val isMadeToOrder: Boolean,
    val turnaroundDays: Int,
    val location: String,
    val isFeatured: Boolean = false,
    val isActive: Boolean = true,
    val completeLookGroup: String = "", // e.g. "KAMPALA_ROYAL_LOOK" or "SUNDAY_HERITAGE_LOOK"
    val weightKg: Double = 0.8,
    val ratingAvg: Double = 4.9,
    val reviewCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

// 4. product_images
@Entity(tableName = "product_images")
data class ProductImageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val imageUri: String, // content/file URI or empty if bundled drawable
    val drawableKey: String, // "hero", "fabrics", "crafts", "atelier"
    val sortOrder: Int = 0
)

// 5. fabric_details
@Entity(tableName = "fabric_details")
data class FabricDetailEntity(
    @PrimaryKey val productId: Long,
    val unitType: String, // YARD, PIECE_6_YARDS, ROLL
    val minOrderUnits: Int,
    val swatchAvailable: Boolean,
    val swatchPriceUgx: Double,
    val printOrigin: String,
    val widthInches: Int = 45
)

// 6. cart_items
@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val productId: Long,
    val quantity: Int,
    val selectedSize: String,
    val isSwatch: Boolean = false,
    val customNotes: String = "",
    val addedAt: Long = System.currentTimeMillis()
)

// 7. orders
@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val status: String, // PLACED, PAID, IN_PROGRESS, SHIPPED, DELIVERED, COMPLETED, DISPUTED
    val deliveryOption: String,
    val deliveryAddress: String,
    val deliveryFeeUgx: Double,
    val discountCode: String = "",
    val discountAmountUgx: Double = 0.0,
    val subtotalUgx: Double,
    val totalUgx: Double,
    val depositPaidUgx: Double,
    val balanceDueUgx: Double,
    val isMadeToOrderDeposit: Boolean = false,
    val fitConfirmed: Boolean = false,
    val shippingPartner: String = "",
    val trackingNumber: String = "",
    val totalWeightKg: Double = 1.0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// 8. order_items
@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val sellerId: Long,
    val productTitle: String,
    val quantity: Int,
    val unitPriceUgx: Double,
    val selectedSize: String,
    val isSwatch: Boolean = false,
    val lineTotalUgx: Double
)

// 9. payments
@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val buyerId: Long,
    val method: String, // MTN_MOMO, AIRTEL_MONEY, CARD
    val providerMode: String = "TEST_SIMULATED", // Ready for FLUTTERWAVE / PESAPAL / STRIPE keys
    val reference: String,
    val amountUgx: Double,
    val isEscrowHeld: Boolean = true,
    val releasedToSeller: Boolean = false,
    val status: String, // HELD_IN_ESCROW, RELEASED, REFUNDED
    val createdAt: Long = System.currentTimeMillis()
)

// 10. payouts
@Entity(tableName = "payouts")
data class PayoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val orderId: Long,
    val grossAmountUgx: Double,
    val commissionRate: Double,
    val commissionAmountUgx: Double,
    val netPayableUgx: Double,
    val status: String, // PENDING_DELIVERY, PAYABLE, PAID_OUT
    val momoNumber: String,
    val disbursementRef: String = "",
    val paidAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// 11. custom_requests
@Entity(tableName = "custom_requests")
data class CustomRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val buyerName: String,
    val title: String,
    val occasion: String,
    val neededByDate: String,
    val budgetUgx: Double,
    val measurements: String,
    val notes: String,
    val referencePhotoUri: String = "",
    val status: String, // OPEN, QUOTED, ACCEPTED, COMPLETED
    val acceptedQuoteId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// 12. quotes
@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val requestId: Long,
    val sellerId: Long,
    val sellerName: String,
    val priceUgx: Double,
    val depositUgx: Double,
    val turnaroundDays: Int,
    val notes: String,
    val status: String, // PENDING, ACCEPTED, DECLINED
    val createdAt: Long = System.currentTimeMillis()
)

// 13. reviews
@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val orderId: Long,
    val buyerId: Long,
    val buyerName: String,
    val rating: Int,
    val comment: String,
    val photoUri: String = "",
    val isVerifiedPurchase: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

// 14. disputes
@Entity(tableName = "disputes")
data class DisputeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val buyerId: Long,
    val sellerId: Long,
    val reason: String,
    val status: String, // OPEN, RESOLVED_REFUND, RESOLVED_RELEASE
    val adminResolution: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long? = null
)

// 15. messages
@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderId: Long,
    val senderName: String,
    val receiverId: Long,
    val productId: Long? = null,
    val body: String,
    val channel: String = "IN_APP", // IN_APP, WHATSAPP_LOG
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// 16. settings
@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val globalCommissionRate: Double = 0.12,
    val shopCommissionRate: Double = 0.12,
    val fabricsCommissionRate: Double = 0.10,
    val craftsCommissionRate: Double = 0.14,
    val homeArtCommissionRate: Double = 0.13,
    val trustedSellerCommissionRate: Double = 0.08,
    val bodaKampalaFeeUgx: Double = 10000.0,
    val courierUpcountryFeeUgx: Double = 25000.0,
    val pickupPointFeeUgx: Double = 3000.0,
    val internationalBaseFeeUgx: Double = 145000.0,
    val internationalPerKgUgx: Double = 38000.0,
    val freeDeliveryThresholdUgx: Double = 350000.0,
    val usdRate: Double = 0.00027,
    val eurRate: Double = 0.00025,
    val gbpRate: Double = 0.00021,
    val activePromoCode: String = "HERITAGE10",
    val activePromoPercent: Double = 10.0,
    val promoStartMs: Long = 0L,
    val promoEndMs: Long = Long.MAX_VALUE / 2
)

// 17. price_history
@Entity(tableName = "price_history")
data class PriceHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productTitle: String,
    val oldPriceUgx: Double,
    val newPriceUgx: Double,
    val changedByUserId: Long,
    val changedByName: String,
    val reason: String,
    val changedAt: Long = System.currentTimeMillis()
)

// Supporting tables for Buyer Account, Trust Reports, Notifications, and Admin Audit Log
@Entity(tableName = "saved_items")
data class SavedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val productId: Long,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "buyer_addresses")
data class AddressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val buyerId: Long,
    val label: String,
    val fullAddress: String,
    val city: String,
    val country: String,
    val phone: String,
    val isDefault: Boolean = false
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reporterUserId: Long,
    val targetType: String, // PRODUCT or SELLER
    val targetId: Long,
    val targetLabel: String,
    val reason: String,
    val status: String = "OPEN",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val channel: String, // EMAIL, SMS, WHATSAPP
    val eventType: String, // NEW_ORDER, PAYMENT_RECEIVED, ORDER_SHIPPED, NEW_QUOTE, SELLER_STATUS
    val title: String,
    val body: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "admin_activity_logs")
data class AdminLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val adminUserId: Long,
    val adminName: String,
    val action: String,
    val details: String,
    val createdAt: Long = System.currentTimeMillis()
)
