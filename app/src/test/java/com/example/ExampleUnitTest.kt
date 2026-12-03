package com.example

import com.example.data.local.MarketplaceDao
import com.example.data.model.*
import com.example.data.repository.MarketplaceRepository
import com.example.data.security.FormatUtils
import com.example.data.security.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ExampleUnitTest {

    private lateinit var dao: InMemoryMarketplaceDao
    private lateinit var repo: MarketplaceRepository

    @Before
    fun setup() {
        dao = InMemoryMarketplaceDao()
        repo = MarketplaceRepository(dao)
    }

    @Test
    fun `password hashing and currency formatting work accurately`() {
        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword("Admin@101!", salt)
        assertTrue(SecurityUtils.verifyPassword("Admin@101!", salt, hash))
        assertFalse(SecurityUtils.verifyPassword("WrongPass", salt, hash))

        val settings = SettingsEntity()
        assertEquals("UGX 100,000", FormatUtils.formatCurrency(100000.0, CurrencyCode.UGX, settings))
        assertEquals("$27.00", FormatUtils.formatCurrency(100000.0, CurrencyCode.USD, settings))
    }

    @Test
    fun `seed data creates 7 accounts 22 products including Home and Art and 2 custom requests`() = runTest {
        repo.initialize()
        val snap = repo.observeSnapshot().first()
        assertEquals(7, snap.users.size)
        assertEquals(22, snap.products.size)
        assertEquals(4, snap.products.count { it.section == MarketplaceSection.HOME_ART.name })
        assertEquals(2, snap.customRequests.size)
        assertEquals(2, snap.quotes.size)

        assertTrue(repo.login("admin@africanone101.ug", "Admin@101!").isSuccess)
        assertTrue(repo.login("designer@africanone101.ug", "Seller@101!").isSuccess)
        assertTrue(repo.login("fabrics@africanone101.ug", "Seller@101!").isSuccess)
        assertTrue(repo.login("crafts@africanone101.ug", "Seller@101!").isSuccess)
        assertTrue(repo.login("pending@africanone101.ug", "Seller@101!").isSuccess)
        assertTrue(repo.login("buyer1@africanone101.ug", "Buyer@101!").isSuccess)
        assertTrue(repo.login("buyer2@africanone101.ug", "Buyer@101!").isSuccess)
    }

    @Test
    fun `rbac blocks pending seller publishing and buyer price edits`() = runTest {
        repo.initialize()
        val pending = repo.login("pending@africanone101.ug", "Seller@101!").getOrThrow()
        val buyer = repo.login("buyer1@africanone101.ug", "Buyer@101!").getOrThrow()
        val snap = repo.observeSnapshot().first()
        val prod = snap.products.first()

        val pub = repo.saveSellerProduct(
            pending, null, "Test Item", "Desc", MarketplaceSection.SHOP,
            "Men", "Office", 50000.0, "M", "Cotton", 4, false, 2, emptyList(),
            null, 1, false, 0.0, ""
        )
        assertTrue(pub.isFailure)
        assertTrue(repo.adminUpdateProductPrice(buyer, prod.id, 90000.0, null, "Hack").isFailure)
    }

    @Test
    fun `checkout escrow diaspora quote delivery confirmation and momo disbursement work end to end`() = runTest {
        repo.initialize()
        val buyer = repo.login("buyer2@africanone101.ug", "Buyer@101!").getOrThrow()
        val admin = repo.login("admin@africanone101.ug", "Admin@101!").getOrThrow()
        val snap = repo.observeSnapshot().first()
        val homeArt = snap.products.first { it.section == MarketplaceSection.HOME_ART.name }

        assertTrue(repo.addToCart(buyer, homeArt, 1, homeArt.sizes, false).isSuccess)
        val orderId = repo.checkoutCart(
            buyer,
            DeliveryOption.INTERNATIONAL_QUOTE,
            "28 Rye Lane, London, UK",
            PaymentMethod.CARD,
            "HERITAGE10",
            false,
            InternationalPartner.DHL_EXPRESS,
            DiasporaRegion.UK_EUROPE
        ).getOrThrow()

        val midSnap = repo.observeSnapshot().first()
        val order = midSnap.orders.first { it.id == orderId }
        assertEquals("DHL Express", order.shippingPartner)
        assertTrue(order.trackingNumber.startsWith("DHL-UG-"))
        assertEquals(PaymentStatus.HELD_IN_ESCROW.name, midSnap.payments.first { it.orderId == orderId }.status)

        assertTrue(repo.buyerConfirmDelivery(buyer, orderId).isSuccess)
        val confirmSnap = repo.observeSnapshot().first()
        assertEquals(OrderStatus.COMPLETED.name, confirmSnap.orders.first { it.id == orderId }.status)
        val payout = confirmSnap.payouts.first { it.orderId == orderId }
        assertEquals(PayoutStatus.PAYABLE.name, payout.status)

        val disbRef = repo.adminDisbursePayout(admin, payout, "MTN_MOMO").getOrThrow()
        assertTrue(disbRef.startsWith("MOMO-PAYOUT-"))
        val disbursedSnap = repo.observeSnapshot().first()
        assertEquals(PayoutStatus.PAID_OUT.name, disbursedSnap.payouts.first { it.id == payout.id }.status)

        assertTrue(repo.adminUpdateProductPrice(admin, homeArt.id, 295000.0, null, "Season update").isSuccess)
        val priceSnap = repo.observeSnapshot().first()
        assertTrue(priceSnap.priceHistory.any { it.productId == homeArt.id && it.newPriceUgx == 295000.0 })
    }
}

private class InMemoryMarketplaceDao : MarketplaceDao {
    private var seq = 1L
    private val users = MutableStateFlow<List<UserEntity>>(emptyList())
    private val sellers = MutableStateFlow<List<SellerProfileEntity>>(emptyList())
    private val products = MutableStateFlow<List<ProductEntity>>(emptyList())
    private val images = MutableStateFlow<List<ProductImageEntity>>(emptyList())
    private val fabrics = MutableStateFlow<List<FabricDetailEntity>>(emptyList())
    private val cart = MutableStateFlow<List<CartItemEntity>>(emptyList())
    private val orders = MutableStateFlow<List<OrderEntity>>(emptyList())
    private val orderItems = MutableStateFlow<List<OrderItemEntity>>(emptyList())
    private val payments = MutableStateFlow<List<PaymentEntity>>(emptyList())
    private val payouts = MutableStateFlow<List<PayoutEntity>>(emptyList())
    private val customReqs = MutableStateFlow<List<CustomRequestEntity>>(emptyList())
    private val quotes = MutableStateFlow<List<QuoteEntity>>(emptyList())
    private val reviews = MutableStateFlow<List<ReviewEntity>>(emptyList())
    private val disputes = MutableStateFlow<List<DisputeEntity>>(emptyList())
    private val messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    private val settings = MutableStateFlow<SettingsEntity?>(null)
    private val priceHistory = MutableStateFlow<List<PriceHistoryEntity>>(emptyList())
    private val saved = MutableStateFlow<List<SavedItemEntity>>(emptyList())
    private val addresses = MutableStateFlow<List<AddressEntity>>(emptyList())
    private val reports = MutableStateFlow<List<ReportEntity>>(emptyList())
    private val notifications = MutableStateFlow<List<NotificationEntity>>(emptyList())
    private val logs = MutableStateFlow<List<AdminLogEntity>>(emptyList())

    override fun observeUsers(): Flow<List<UserEntity>> = users
    override suspend fun getUserByEmail(email: String) = users.value.firstOrNull { it.email.equals(email, true) }
    override suspend fun getUserById(id: Long) = users.value.firstOrNull { it.id == id }
    override suspend fun insertUser(user: UserEntity): Long {
        val id = if (user.id == 0L) seq++ else user.id
        users.value = users.value.filterNot { it.id == id } + user.copy(id = id)
        return id
    }
    override suspend fun updateUser(user: UserEntity) { users.value = users.value.map { if (it.id == user.id) user else it } }

    override fun observeSellerProfiles() = sellers
    override suspend fun getSellerProfile(userId: Long) = sellers.value.firstOrNull { it.userId == userId }
    override suspend fun insertSellerProfile(profile: SellerProfileEntity) {
        sellers.value = sellers.value.filterNot { it.userId == profile.userId } + profile
    }
    override suspend fun updateSellerProfile(profile: SellerProfileEntity) { insertSellerProfile(profile) }

    override fun observeProducts() = products
    override suspend fun getProductById(productId: Long) = products.value.firstOrNull { it.id == productId }
    override suspend fun insertProduct(product: ProductEntity): Long {
        val id = if (product.id == 0L) seq++ else product.id
        products.value = products.value.filterNot { it.id == id } + product.copy(id = id)
        return id
    }
    override suspend fun updateProduct(product: ProductEntity) { products.value = products.value.map { if (it.id == product.id) product else it } }
    override suspend fun deleteProduct(productId: Long) { products.value = products.value.filterNot { it.id == productId } }

    override fun observeProductImages() = images
    override suspend fun insertProductImage(image: ProductImageEntity): Long {
        val id = if (image.id == 0L) seq++ else image.id
        images.value = images.value + image.copy(id = id)
        return id
    }
    override suspend fun deleteProductImages(productId: Long) { images.value = images.value.filterNot { it.productId == productId } }

    override fun observeFabricDetails() = fabrics
    override suspend fun getFabricDetail(productId: Long) = fabrics.value.firstOrNull { it.productId == productId }
    override suspend fun insertFabricDetail(detail: FabricDetailEntity) {
        fabrics.value = fabrics.value.filterNot { it.productId == detail.productId } + detail
    }

    override fun observeCartItems() = cart
    override suspend fun getCartItemsForBuyer(buyerId: Long) = cart.value.filter { it.buyerId == buyerId }
    override suspend fun insertCartItem(item: CartItemEntity): Long {
        val id = if (item.id == 0L) seq++ else item.id
        cart.value = cart.value + item.copy(id = id)
        return id
    }
    override suspend fun updateCartItem(item: CartItemEntity) { cart.value = cart.value.map { if (it.id == item.id) item else it } }
    override suspend fun deleteCartItem(cartItemId: Long) { cart.value = cart.value.filterNot { it.id == cartItemId } }
    override suspend fun clearCartForBuyer(buyerId: Long) { cart.value = cart.value.filterNot { it.buyerId == buyerId } }

    override fun observeOrders() = orders
    override suspend fun getOrderById(orderId: Long) = orders.value.firstOrNull { it.id == orderId }
    override suspend fun insertOrder(order: OrderEntity): Long {
        val id = if (order.id == 0L) seq++ else order.id
        orders.value = orders.value + order.copy(id = id)
        return id
    }
    override suspend fun updateOrder(order: OrderEntity) { orders.value = orders.value.map { if (it.id == order.id) order else it } }

    override fun observeOrderItems() = orderItems
    override suspend fun getOrderItemsByOrder(orderId: Long) = orderItems.value.filter { it.orderId == orderId }
    override suspend fun insertOrderItem(item: OrderItemEntity): Long {
        val id = if (item.id == 0L) seq++ else item.id
        orderItems.value = orderItems.value + item.copy(id = id)
        return id
    }

    override fun observePayments() = payments
    override suspend fun getPaymentByOrder(orderId: Long) = payments.value.firstOrNull { it.orderId == orderId }
    override suspend fun insertPayment(payment: PaymentEntity): Long {
        val id = if (payment.id == 0L) seq++ else payment.id
        payments.value = payments.value + payment.copy(id = id)
        return id
    }
    override suspend fun updatePayment(payment: PaymentEntity) { payments.value = payments.value.map { if (it.id == payment.id) payment else it } }

    override fun observePayouts() = payouts
    override suspend fun getPayoutsByOrder(orderId: Long) = payouts.value.filter { it.orderId == orderId }
    override suspend fun insertPayout(payout: PayoutEntity): Long {
        val id = if (payout.id == 0L) seq++ else payout.id
        payouts.value = payouts.value + payout.copy(id = id)
        return id
    }
    override suspend fun updatePayout(payout: PayoutEntity) { payouts.value = payouts.value.map { if (it.id == payout.id) payout else it } }

    override fun observeCustomRequests() = customReqs
    override suspend fun getCustomRequestById(id: Long) = customReqs.value.firstOrNull { it.id == id }
    override suspend fun insertCustomRequest(req: CustomRequestEntity): Long {
        val id = if (req.id == 0L) seq++ else req.id
        customReqs.value = customReqs.value + req.copy(id = id)
        return id
    }
    override suspend fun updateCustomRequest(req: CustomRequestEntity) { customReqs.value = customReqs.value.map { if (it.id == req.id) req else it } }

    override fun observeQuotes() = quotes
    override suspend fun getQuotesByRequest(requestId: Long) = quotes.value.filter { it.requestId == requestId }
    override suspend fun insertQuote(quote: QuoteEntity): Long {
        val id = if (quote.id == 0L) seq++ else quote.id
        quotes.value = quotes.value + quote.copy(id = id)
        return id
    }
    override suspend fun updateQuote(quote: QuoteEntity) { quotes.value = quotes.value.map { if (it.id == quote.id) quote else it } }

    override fun observeReviews() = reviews
    override suspend fun insertReview(review: ReviewEntity): Long {
        val id = if (review.id == 0L) seq++ else review.id
        reviews.value = reviews.value + review.copy(id = id)
        return id
    }
    override suspend fun deleteReview(reviewId: Long) { reviews.value = reviews.value.filterNot { it.id == reviewId } }

    override fun observeDisputes() = disputes
    override suspend fun getDisputeById(disputeId: Long) = disputes.value.firstOrNull { it.id == disputeId }
    override suspend fun insertDispute(dispute: DisputeEntity): Long {
        val id = if (dispute.id == 0L) seq++ else dispute.id
        disputes.value = disputes.value + dispute.copy(id = id)
        return id
    }
    override suspend fun updateDispute(dispute: DisputeEntity) { disputes.value = disputes.value.map { if (it.id == dispute.id) dispute else it } }

    override fun observeMessages() = messages
    override suspend fun insertMessage(msg: MessageEntity): Long {
        val id = if (msg.id == 0L) seq++ else msg.id
        messages.value = messages.value + msg.copy(id = id)
        return id
    }

    override fun observeSettings() = settings
    override suspend fun getSettings() = settings.value
    override suspend fun insertSettings(settings: SettingsEntity) { this.settings.value = settings }

    override fun observePriceHistory() = priceHistory
    override suspend fun insertPriceHistory(entry: PriceHistoryEntity): Long {
        val id = if (entry.id == 0L) seq++ else entry.id
        priceHistory.value = priceHistory.value + entry.copy(id = id)
        return id
    }

    override fun observeSavedItems() = saved
    override suspend fun getSavedItem(buyerId: Long, productId: Long) = saved.value.firstOrNull { it.buyerId == buyerId && it.productId == productId }
    override suspend fun insertSavedItem(item: SavedItemEntity): Long {
        val id = if (item.id == 0L) seq++ else item.id
        saved.value = saved.value + item.copy(id = id)
        return id
    }
    override suspend fun deleteSavedItem(id: Long) { saved.value = saved.value.filterNot { it.id == id } }

    override fun observeAddresses() = addresses
    override suspend fun insertAddress(address: AddressEntity): Long {
        val id = if (address.id == 0L) seq++ else address.id
        addresses.value = addresses.value + address.copy(id = id)
        return id
    }
    override suspend fun deleteAddress(id: Long) { addresses.value = addresses.value.filterNot { it.id == id } }

    override fun observeReports() = reports
    override suspend fun insertReport(report: ReportEntity): Long {
        val id = if (report.id == 0L) seq++ else report.id
        reports.value = reports.value + report.copy(id = id)
        return id
    }
    override suspend fun updateReport(report: ReportEntity) { reports.value = reports.value.map { if (it.id == report.id) report else it } }

    override fun observeNotifications() = notifications
    override suspend fun insertNotification(notification: NotificationEntity): Long {
        val id = if (notification.id == 0L) seq++ else notification.id
        notifications.value = notifications.value + notification.copy(id = id)
        return id
    }
    override suspend fun markNotificationsRead(userId: Long) {
        notifications.value = notifications.value.map { if (it.userId == userId) it.copy(isRead = true) else it }
    }

    override fun observeAdminLogs() = logs
    override suspend fun insertAdminLog(log: AdminLogEntity): Long {
        val id = if (log.id == 0L) seq++ else log.id
        logs.value = logs.value + log.copy(id = id)
        return id
    }
}
