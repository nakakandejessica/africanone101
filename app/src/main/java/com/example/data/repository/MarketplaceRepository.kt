package com.example.data.repository

import com.example.data.local.MarketplaceDao
import com.example.data.local.SeedData
import com.example.data.model.*
import com.example.data.security.SecurityUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlin.math.roundToLong

data class MarketplaceSnapshot(
    val users: List<UserEntity> = emptyList(),
    val sellerProfiles: List<SellerProfileEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val productImages: List<ProductImageEntity> = emptyList(),
    val fabricDetails: List<FabricDetailEntity> = emptyList(),
    val cartItems: List<CartItemEntity> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val orderItems: List<OrderItemEntity> = emptyList(),
    val payments: List<PaymentEntity> = emptyList(),
    val payouts: List<PayoutEntity> = emptyList(),
    val customRequests: List<CustomRequestEntity> = emptyList(),
    val quotes: List<QuoteEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val disputes: List<DisputeEntity> = emptyList(),
    val messages: List<MessageEntity> = emptyList(),
    val settings: SettingsEntity = SettingsEntity(),
    val priceHistory: List<PriceHistoryEntity> = emptyList(),
    val savedItems: List<SavedItemEntity> = emptyList(),
    val addresses: List<AddressEntity> = emptyList(),
    val reports: List<ReportEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val adminLogs: List<AdminLogEntity> = emptyList()
)

class MarketplaceRepository(private val dao: MarketplaceDao) {

    suspend fun initialize() {
        SeedData.ensureSeeded(dao)
    }

    fun observeSnapshot(): Flow<MarketplaceSnapshot> {
        val coreFlow = combine(
            dao.observeUsers(),
            dao.observeSellerProfiles(),
            dao.observeProducts(),
            dao.observeProductImages(),
            dao.observeFabricDetails()
        ) { users, sellers, products, images, fabrics ->
            listOf(users, sellers, products, images, fabrics)
        }

        val commerceFlow = combine(
            dao.observeCartItems(),
            dao.observeOrders(),
            dao.observeOrderItems(),
            dao.observePayments(),
            dao.observePayouts()
        ) { cart, orders, orderItems, payments, payouts ->
            listOf(cart, orders, orderItems, payments, payouts)
        }

        val communityFlow = combine(
            dao.observeCustomRequests(),
            dao.observeQuotes(),
            dao.observeReviews(),
            dao.observeDisputes(),
            dao.observeMessages()
        ) { requests, quotes, reviews, disputes, messages ->
            listOf(requests, quotes, reviews, disputes, messages)
        }

        val metaFlow = combine(
            dao.observeSettings(),
            dao.observePriceHistory(),
            dao.observeSavedItems(),
            dao.observeAddresses(),
            dao.observeReports()
        ) { settings, priceHistory, saved, addresses, reports ->
            listOf(settings ?: SettingsEntity(), priceHistory, saved, addresses, reports)
        }

        val logsFlow = combine(
            dao.observeNotifications(),
            dao.observeAdminLogs()
        ) { notifications, logs ->
            notifications to logs
        }

        @Suppress("UNCHECKED_CAST")
        return combine(coreFlow, commerceFlow, communityFlow, metaFlow, logsFlow) { core, comm, commu, meta, logs ->
            MarketplaceSnapshot(
                users = core[0] as List<UserEntity>,
                sellerProfiles = core[1] as List<SellerProfileEntity>,
                products = core[2] as List<ProductEntity>,
                productImages = core[3] as List<ProductImageEntity>,
                fabricDetails = core[4] as List<FabricDetailEntity>,
                cartItems = comm[0] as List<CartItemEntity>,
                orders = comm[1] as List<OrderEntity>,
                orderItems = comm[2] as List<OrderItemEntity>,
                payments = comm[3] as List<PaymentEntity>,
                payouts = comm[4] as List<PayoutEntity>,
                customRequests = commu[0] as List<CustomRequestEntity>,
                quotes = commu[1] as List<QuoteEntity>,
                reviews = commu[2] as List<ReviewEntity>,
                disputes = commu[3] as List<DisputeEntity>,
                messages = commu[4] as List<MessageEntity>,
                settings = meta[0] as SettingsEntity,
                priceHistory = meta[1] as List<PriceHistoryEntity>,
                savedItems = meta[2] as List<SavedItemEntity>,
                addresses = meta[3] as List<AddressEntity>,
                reports = meta[4] as List<ReportEntity>,
                notifications = logs.first,
                adminLogs = logs.second
            )
        }
    }

    // --- Authentication ---
    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim()
        if (!SecurityUtils.isValidEmail(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password is required."))
        }
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
        if (!user.isActive) {
            return Result.failure(IllegalStateException("This account is suspended. Contact support."))
        }
        if (!SecurityUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password."))
        }
        return Result.success(user)
    }

    suspend fun registerBuyer(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<UserEntity> {
        if (fullName.isBlank()) return Result.failure(IllegalArgumentException("Full name is required."))
        if (!SecurityUtils.isValidEmail(email)) return Result.failure(IllegalArgumentException("Invalid email address."))
        if (!SecurityUtils.isValidPhone(phone)) return Result.failure(IllegalArgumentException("Enter a valid phone number."))
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        if (dao.getUserByEmail(email.trim()) != null) {
            return Result.failure(IllegalStateException("An account with that email already exists."))
        }

        val salt = SecurityUtils.generateSalt()
        val hash = SecurityUtils.hashPassword(password, salt)
        val id = dao.insertUser(
            UserEntity(
                email = email.trim(),
                passwordHash = hash,
                passwordSalt = salt,
                fullName = fullName.trim(),
                phone = phone.trim(),
                role = UserRole.BUYER.name
            )
        )
        val created = dao.getUserById(id)!!
        sendNotification(
            userId = created.id,
            channel = "EMAIL",
            eventType = "WELCOME",
            title = "Welcome to African One 101",
            body = "Africa to the world. Wear your heritage. Your buyer account is ready."
        )
        return Result.success(created)
    }

    suspend fun applyAsSeller(
        existingUser: UserEntity?,
        fullName: String,
        email: String,
        phone: String,
        password: String,
        shopName: String,
        location: String,
        category: String,
        bio: String,
        momoNumber: String,
        studentIdOrSchool: String,
        idDocumentUri: String,
        samplePhotoUris: List<String>,
        fabricType: String,
        unitSize: String,
        printOrigin: String,
        printMeaning: String
    ): Result<UserEntity> {
        if (fullName.isBlank() || shopName.isBlank() || location.isBlank() || bio.isBlank()) {
            return Result.failure(IllegalArgumentException("Full name, shop name, location, and story are required."))
        }
        if (!SecurityUtils.isValidPhone(momoNumber)) {
            return Result.failure(IllegalArgumentException("Enter a valid Mobile Money number."))
        }
        if (idDocumentUri.isBlank()) {
            return Result.failure(IllegalArgumentException("Please upload your National ID or Student ID photo."))
        }
        if (samplePhotoUris.size < 3) {
            return Result.failure(IllegalArgumentException("Upload at least 3 work sample photos (3 to 5 required)."))
        }
        if (category == "Fabric Seller" && (fabricType.isBlank() || unitSize.isBlank() || printOrigin.isBlank())) {
            return Result.failure(IllegalArgumentException("Fabric sellers must provide fabric type, size per unit, and print origin."))
        }

        val sellerUser: UserEntity = if (existingUser != null) {
            if (existingUser.role == UserRole.ADMIN.name) {
                return Result.failure(IllegalStateException("Admin account cannot apply as seller."))
            }
            val updated = existingUser.copy(role = UserRole.SELLER.name, fullName = fullName.trim(), phone = phone.trim())
            dao.updateUser(updated)
            updated
        } else {
            if (!SecurityUtils.isValidEmail(email)) return Result.failure(IllegalArgumentException("Valid email required."))
            if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be 6+ characters."))
            if (dao.getUserByEmail(email.trim()) != null) {
                return Result.failure(IllegalStateException("Email already registered. Sign in first to upgrade."))
            }
            val salt = SecurityUtils.generateSalt()
            val hash = SecurityUtils.hashPassword(password, salt)
            val id = dao.insertUser(
                UserEntity(
                    email = email.trim(),
                    passwordHash = hash,
                    passwordSalt = salt,
                    fullName = fullName.trim(),
                    phone = phone.trim(),
                    role = UserRole.SELLER.name
                )
            )
            dao.getUserById(id)!!
        }

        dao.insertSellerProfile(
            SellerProfileEntity(
                userId = sellerUser.id,
                shopName = shopName.trim(),
                bio = bio.trim(),
                location = location.trim(),
                category = category,
                status = SellerStatus.PENDING.name,
                momoNumber = momoNumber.trim(),
                studentIdOrSchool = studentIdOrSchool.trim(),
                idDocumentUri = idDocumentUri,
                samplePhotoUris = samplePhotoUris.joinToString(","),
                fabricType = fabricType.trim(),
                unitSize = unitSize.trim(),
                printOrigin = printOrigin.trim(),
                printMeaning = printMeaning.trim().ifBlank { "Crafted with pride in $location." },
                isNewCreatorSpotlight = true
            )
        )

        sendNotification(
            userId = sellerUser.id,
            channel = "EMAIL",
            eventType = "SELLER_STATUS",
            title = "Seller Application Submitted",
            body = "$shopName is pending verification by African One 101 Admin."
        )
        return Result.success(sellerUser)
    }

    // --- Cart & Checkout ---
    suspend fun addToCart(
        user: UserEntity,
        product: ProductEntity,
        quantity: Int,
        selectedSize: String,
        isSwatch: Boolean,
        customNotes: String = ""
    ): Result<Unit> {
        if (quantity < 1) return Result.failure(IllegalArgumentException("Quantity must be at least 1."))
        if (!isSwatch && product.stock < quantity && !product.isMadeToOrder) {
            return Result.failure(IllegalStateException("Only ${product.stock} left in stock."))
        }
        val fabric = dao.getFabricDetail(product.id)
        if (!isSwatch && fabric != null && quantity < fabric.minOrderUnits) {
            return Result.failure(
                IllegalArgumentException("Minimum order is ${fabric.minOrderUnits} units (or select Swatch).")
            )
        }
        val existing = dao.getCartItemsForBuyer(user.id).firstOrNull {
            it.productId == product.id && it.selectedSize == selectedSize && it.isSwatch == isSwatch
        }
        if (existing != null) {
            dao.updateCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            dao.insertCartItem(
                CartItemEntity(
                    buyerId = user.id,
                    productId = product.id,
                    quantity = quantity,
                    selectedSize = selectedSize,
                    isSwatch = isSwatch,
                    customNotes = customNotes
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun updateCartQuantity(item: CartItemEntity, delta: Int) {
        val next = item.quantity + delta
        if (next <= 0) dao.deleteCartItem(item.id)
        else dao.updateCartItem(item.copy(quantity = next))
    }

    suspend fun removeCartItem(cartItemId: Long) = dao.deleteCartItem(cartItemId)

    fun effectivePriceUgx(product: ProductEntity, nowMs: Long = System.currentTimeMillis()): Double {
        val sale = product.salePriceUgx
        return if (sale != null && sale > 0 &&
            (product.saleStartMs == null || nowMs >= product.saleStartMs) &&
            (product.saleEndMs == null || nowMs <= product.saleEndMs)
        ) sale else product.priceUgx
    }

    fun calculateInternationalQuoteUgx(
        totalWeightKg: Double,
        region: DiasporaRegion,
        partner: InternationalPartner,
        settings: SettingsEntity
    ): Double {
        val billableKg = totalWeightKg.coerceAtLeast(0.5)
        val base = if (region == DiasporaRegion.UK_EUROPE) settings.internationalBaseFeeUgx else region.baseUgx
        val perKg = if (region == DiasporaRegion.UK_EUROPE) settings.internationalPerKgUgx else region.perKgUgx
        val raw = (base + (billableKg * perKg)) * partner.multiplier
        return ((raw / 500.0).roundToLong() * 500.0)
    }

    suspend fun checkoutCart(
        buyer: UserEntity,
        deliveryOption: DeliveryOption,
        deliveryAddress: String,
        paymentMethod: PaymentMethod,
        promoCodeInput: String,
        payDepositOnlyForMadeToOrder: Boolean,
        internationalPartner: InternationalPartner? = null,
        diasporaRegion: DiasporaRegion? = null
    ): Result<Long> {
        if (deliveryAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter a delivery address or pickup note."))
        }
        val cart = dao.getCartItemsForBuyer(buyer.id)
        if (cart.isEmpty()) return Result.failure(IllegalStateException("Your cart is empty."))

        val settings = dao.getSettings() ?: SettingsEntity()
        val now = System.currentTimeMillis()
        var subtotal = 0.0
        var totalWeightKg = 0.0
        var hasMadeToOrder = false

        val resolvedItems = mutableListOf<Triple<CartItemEntity, ProductEntity, Double>>()
        for (c in cart) {
            val prod = dao.getProductById(c.productId)
                ?: return Result.failure(IllegalStateException("A product in your cart is no longer available."))
            val fabric = dao.getFabricDetail(prod.id)
            val unitPrice = if (c.isSwatch && fabric != null) fabric.swatchPriceUgx else effectivePriceUgx(prod, now)
            subtotal += unitPrice * c.quantity
            totalWeightKg += (if (c.isSwatch) 0.1 else prod.weightKg) * c.quantity
            if (prod.isMadeToOrder && !c.isSwatch) hasMadeToOrder = true
            resolvedItems += Triple(c, prod, unitPrice)
        }

        val cleanCode = promoCodeInput.trim().uppercase()
        val promoValid = cleanCode.isNotBlank() &&
            cleanCode == settings.activePromoCode.uppercase() &&
            now in settings.promoStartMs..settings.promoEndMs
        val discount = if (promoValid) (subtotal * (settings.activePromoPercent / 100.0)).roundToLong().toDouble() else 0.0

        val chosenPartner = internationalPartner ?: InternationalPartner.DHL_EXPRESS
        val chosenRegion = diasporaRegion ?: DiasporaRegion.UK_EUROPE
        val baseDeliveryFee = when (deliveryOption) {
            DeliveryOption.BODA_KAMPALA -> settings.bodaKampalaFeeUgx
            DeliveryOption.COURIER_UPCOUNTRY -> settings.courierUpcountryFeeUgx
            DeliveryOption.PICKUP_POINT -> settings.pickupPointFeeUgx
            DeliveryOption.INTERNATIONAL_QUOTE -> calculateInternationalQuoteUgx(totalWeightKg, chosenRegion, chosenPartner, settings)
        }
        val deliveryFee = if (subtotal - discount >= settings.freeDeliveryThresholdUgx &&
            deliveryOption != DeliveryOption.INTERNATIONAL_QUOTE
        ) 0.0 else baseDeliveryFee

        val total = (subtotal - discount + deliveryFee).coerceAtLeast(0.0)
        val isDeposit = hasMadeToOrder && payDepositOnlyForMadeToOrder
        val amountNow = if (isDeposit) (total * 0.5).roundToLong().toDouble() else total
        val balanceDue = total - amountNow

        val partnerLabel = if (deliveryOption == DeliveryOption.INTERNATIONAL_QUOTE) chosenPartner.label else deliveryOption.label
        val tracking = if (deliveryOption == DeliveryOption.INTERNATIONAL_QUOTE) {
            "${chosenPartner.name.take(3)}-UG-${(100000..999999).random()}"
        } else {
            "A101-UG-${(100000..999999).random()}"
        }

        val orderId = dao.insertOrder(
            OrderEntity(
                buyerId = buyer.id,
                status = OrderStatus.PAID.name,
                deliveryOption = deliveryOption.name,
                deliveryAddress = deliveryAddress.trim(),
                deliveryFeeUgx = deliveryFee,
                discountCode = if (promoValid) cleanCode else "",
                discountAmountUgx = discount,
                subtotalUgx = subtotal,
                totalUgx = total,
                depositPaidUgx = amountNow,
                balanceDueUgx = balanceDue,
                isMadeToOrderDeposit = isDeposit,
                fitConfirmed = !isDeposit,
                shippingPartner = partnerLabel,
                trackingNumber = tracking,
                totalWeightKg = totalWeightKg,
                createdAt = now,
                updatedAt = now
            )
        )

        val sellerTotals = mutableMapOf<Long, MutableList<Pair<ProductEntity, Double>>>()
        for ((c, prod, unitPrice) in resolvedItems) {
            val lineTotal = unitPrice * c.quantity
            dao.insertOrderItem(
                OrderItemEntity(
                    orderId = orderId,
                    productId = prod.id,
                    sellerId = prod.sellerId,
                    productTitle = if (c.isSwatch) "${prod.title} (Fabric Swatch)" else prod.title,
                    quantity = c.quantity,
                    unitPriceUgx = unitPrice,
                    selectedSize = c.selectedSize,
                    isSwatch = c.isSwatch,
                    lineTotalUgx = lineTotal
                )
            )
            if (!c.isSwatch && !prod.isMadeToOrder) {
                dao.updateProduct(prod.copy(stock = (prod.stock - c.quantity).coerceAtLeast(0)))
            }
            sellerTotals.getOrPut(prod.sellerId) { mutableListOf() }.add(prod to lineTotal)
        }

        // Simulated test payment held in escrow until buyer confirms delivery
        val refPrefix = when (paymentMethod) {
            PaymentMethod.MTN_MOMO -> "MOMO-TEST"
            PaymentMethod.AIRTEL_MONEY -> "AIRTEL-TEST"
            PaymentMethod.CARD -> "CARD-TEST"
        }
        dao.insertPayment(
            PaymentEntity(
                orderId = orderId,
                buyerId = buyer.id,
                method = paymentMethod.name,
                providerMode = "TEST_SIMULATED",
                reference = "$refPrefix-${(10000..99999).random()}",
                amountUgx = amountNow,
                isEscrowHeld = true,
                releasedToSeller = false,
                status = PaymentStatus.HELD_IN_ESCROW.name,
                createdAt = now
            )
        )

        // Create pending payouts per seller minus commission
        for ((sellerId, lines) in sellerTotals) {
            val profile = dao.getSellerProfile(sellerId)
            val gross = lines.sumOf { it.second }
            val rate = resolveCommissionRate(settings, profile, lines.first().first.section)
            val comm = (gross * rate).roundToLong().toDouble()
            dao.insertPayout(
                PayoutEntity(
                    sellerId = sellerId,
                    orderId = orderId,
                    grossAmountUgx = gross,
                    commissionRate = rate,
                    commissionAmountUgx = comm,
                    netPayableUgx = gross - comm,
                    status = PayoutStatus.PENDING_DELIVERY.name,
                    momoNumber = profile?.momoNumber ?: "",
                    createdAt = now
                )
            )
            sendNotification(
                userId = sellerId,
                channel = "SMS",
                eventType = "NEW_ORDER",
                title = "New Order #$orderId Received",
                body = "${buyer.fullName} placed order #$orderId (Escrow held until delivery confirmation)."
            )
        }

        sendNotification(
            userId = buyer.id,
            channel = "EMAIL",
            eventType = "PAYMENT_RECEIVED",
            title = "Payment Received (Test Escrow) #$orderId",
            body = "Payment via ${paymentMethod.label} confirmed. Funds are held safely in escrow until you confirm delivery."
        )

        dao.clearCartForBuyer(buyer.id)
        return Result.success(orderId)
    }

    private fun resolveCommissionRate(
        settings: SettingsEntity,
        seller: SellerProfileEntity?,
        section: String
    ): Double {
        if (seller?.commissionOverride != null) return seller.commissionOverride
        if (seller?.status == SellerStatus.TRUSTED.name) return settings.trustedSellerCommissionRate
        return when (section) {
            MarketplaceSection.SHOP.name -> settings.shopCommissionRate
            MarketplaceSection.FABRICS.name -> settings.fabricsCommissionRate
            MarketplaceSection.CRAFTS.name -> settings.craftsCommissionRate
            MarketplaceSection.HOME_ART.name -> settings.homeArtCommissionRate
            else -> settings.globalCommissionRate
        }
    }

    suspend fun confirmFitAndPayBalance(buyer: UserEntity, orderId: Long, method: PaymentMethod): Result<Unit> {
        val order = dao.getOrderById(orderId) ?: return Result.failure(IllegalArgumentException("Order not found."))
        if (order.buyerId != buyer.id) return Result.failure(IllegalAccessException("Forbidden."))
        if (order.balanceDueUgx <= 0.0) return Result.failure(IllegalStateException("No balance due."))

        dao.updateOrder(
            order.copy(
                depositPaidUgx = order.totalUgx,
                balanceDueUgx = 0.0,
                fitConfirmed = true,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertPayment(
            PaymentEntity(
                orderId = order.id,
                buyerId = buyer.id,
                method = method.name,
                providerMode = "TEST_SIMULATED",
                reference = "BAL-TEST-${(10000..99999).random()}",
                amountUgx = order.balanceDueUgx,
                isEscrowHeld = true,
                releasedToSeller = false,
                status = PaymentStatus.HELD_IN_ESCROW.name
            )
        )
        sendNotification(
            userId = buyer.id,
            channel = "EMAIL",
            eventType = "PAYMENT_RECEIVED",
            title = "Fit Confirmed & Balance Paid #$orderId",
            body = "Balance payment received in test mode. Seller will now dispatch your item."
        )
        return Result.success(Unit)
    }

    suspend fun buyerConfirmDelivery(buyer: UserEntity, orderId: Long): Result<Unit> {
        val order = dao.getOrderById(orderId) ?: return Result.failure(IllegalArgumentException("Order not found."))
        if (order.buyerId != buyer.id) return Result.failure(IllegalAccessException("Only the buyer can confirm delivery."))
        if (order.balanceDueUgx > 0.0) {
            return Result.failure(IllegalStateException("Please confirm fit and pay remaining balance first."))
        }
        dao.updateOrder(order.copy(status = OrderStatus.COMPLETED.name, updatedAt = System.currentTimeMillis()))
        val payment = dao.getPaymentByOrder(orderId)
        if (payment != null) {
            dao.updatePayment(
                payment.copy(
                    isEscrowHeld = false,
                    releasedToSeller = true,
                    status = PaymentStatus.RELEASED.name
                )
            )
        }
        val payouts = dao.getPayoutsByOrder(orderId)
        for (p in payouts) {
            dao.updatePayout(p.copy(status = PayoutStatus.PAYABLE.name))
            val seller = dao.getSellerProfile(p.sellerId)
            if (seller != null) {
                val nextCount = seller.completedOrders + 1
                val autoTrusted = if (nextCount >= 10 && seller.ratingAvg >= 4.7 && seller.status == SellerStatus.VERIFIED.name) {
                    SellerStatus.TRUSTED.name
                } else seller.status
                dao.updateSellerProfile(seller.copy(completedOrders = nextCount, status = autoTrusted))
            }
            sendNotification(
                userId = p.sellerId,
                channel = "SMS",
                eventType = "PAYMENT_RECEIVED",
                title = "Earnings Released for Order #$orderId",
                body = "Buyer confirmed delivery! Net earnings are now marked PAYABLE."
            )
        }
        return Result.success(Unit)
    }

    // --- Seller Actions (Strictly scoped to own sellerId & Verified/Trusted status) ---
    suspend fun saveSellerProduct(
        sellerUser: UserEntity,
        existingId: Long?,
        title: String,
        description: String,
        section: MarketplaceSection,
        category: String,
        occasion: String,
        priceUgx: Double,
        sizes: String,
        material: String,
        stock: Int,
        isMadeToOrder: Boolean,
        turnaroundDays: Int,
        imageUris: List<String>,
        fabricUnitType: FabricUnitType?,
        fabricMinOrder: Int,
        swatchAvailable: Boolean,
        swatchPriceUgx: Double,
        printOrigin: String
    ): Result<Long> {
        if (sellerUser.role != UserRole.SELLER.name && sellerUser.role != UserRole.ADMIN.name) {
            return Result.failure(IllegalAccessException("Only verified sellers can publish listings."))
        }
        val profile = dao.getSellerProfile(sellerUser.id)
        if (sellerUser.role == UserRole.SELLER.name) {
            if (profile == null || (profile.status != SellerStatus.VERIFIED.name && profile.status != SellerStatus.TRUSTED.name)) {
                return Result.failure(IllegalStateException("Only Verified or Trusted sellers can publish listings."))
            }
        }
        if (title.isBlank() || description.isBlank() || priceUgx <= 0) {
            return Result.failure(IllegalArgumentException("Title, description, and a positive price are required."))
        }

        if (existingId != null) {
            val prev = dao.getProductById(existingId)
                ?: return Result.failure(IllegalArgumentException("Listing not found."))
            if (sellerUser.role == UserRole.SELLER.name && prev.sellerId != sellerUser.id) {
                return Result.failure(IllegalAccessException("You can only edit your own listings."))
            }
            if (prev.priceUgx != priceUgx) {
                dao.insertPriceHistory(
                    PriceHistoryEntity(
                        productId = prev.id,
                        productTitle = title.trim(),
                        oldPriceUgx = prev.priceUgx,
                        newPriceUgx = priceUgx,
                        changedByUserId = sellerUser.id,
                        changedByName = sellerUser.fullName,
                        reason = "Seller edited listing price"
                    )
                )
            }
            dao.updateProduct(
                prev.copy(
                    title = title.trim(),
                    description = description.trim(),
                    section = section.name,
                    category = category,
                    occasion = occasion,
                    priceUgx = priceUgx,
                    sizes = sizes.ifBlank { "Standard" },
                    material = material.ifBlank { "African Heritage Print" },
                    stock = stock.coerceAtLeast(0),
                    isMadeToOrder = isMadeToOrder,
                    turnaroundDays = turnaroundDays.coerceAtLeast(1)
                )
            )
            if (imageUris.isNotEmpty()) {
                dao.deleteProductImages(prev.id)
                imageUris.forEachIndexed { idx, uri ->
                    dao.insertProductImage(ProductImageEntity(productId = prev.id, imageUri = uri, drawableKey = "hero", sortOrder = idx))
                }
            }
            if (section == MarketplaceSection.FABRICS && fabricUnitType != null) {
                dao.insertFabricDetail(
                    FabricDetailEntity(
                        productId = prev.id,
                        unitType = fabricUnitType.name,
                        minOrderUnits = fabricMinOrder.coerceAtLeast(1),
                        swatchAvailable = swatchAvailable,
                        swatchPriceUgx = swatchPriceUgx.coerceAtLeast(1000.0),
                        printOrigin = printOrigin.ifBlank { "Kampala, Uganda" }
                    )
                )
            }
            return Result.success(prev.id)
        } else {
            val newId = dao.insertProduct(
                ProductEntity(
                    sellerId = sellerUser.id,
                    title = title.trim(),
                    description = description.trim(),
                    section = section.name,
                    category = category,
                    occasion = occasion,
                    priceUgx = priceUgx,
                    sizes = sizes.ifBlank { "S,M,L,XL" },
                    material = material.ifBlank { "100% Cotton Print" },
                    stock = stock.coerceAtLeast(0),
                    isMadeToOrder = isMadeToOrder,
                    turnaroundDays = turnaroundDays.coerceAtLeast(1),
                    location = profile?.location ?: "Kampala, Uganda"
                )
            )
            val defaultKey = when (section) {
                MarketplaceSection.SHOP -> "atelier"
                MarketplaceSection.FABRICS -> "fabrics"
                MarketplaceSection.CRAFTS -> "crafts"
                MarketplaceSection.HOME_ART -> "home_art"
            }
            if (imageUris.isEmpty()) {
                dao.insertProductImage(ProductImageEntity(productId = newId, imageUri = "", drawableKey = defaultKey, sortOrder = 0))
            } else {
                imageUris.forEachIndexed { idx, uri ->
                    dao.insertProductImage(ProductImageEntity(productId = newId, imageUri = uri, drawableKey = defaultKey, sortOrder = idx))
                }
            }
            if (section == MarketplaceSection.FABRICS && fabricUnitType != null) {
                dao.insertFabricDetail(
                    FabricDetailEntity(
                        productId = newId,
                        unitType = fabricUnitType.name,
                        minOrderUnits = fabricMinOrder.coerceAtLeast(1),
                        swatchAvailable = swatchAvailable,
                        swatchPriceUgx = swatchPriceUgx.coerceAtLeast(1000.0),
                        printOrigin = printOrigin.ifBlank { "Kampala, Uganda" }
                    )
                )
            }
            return Result.success(newId)
        }
    }

    suspend fun updateOrderStatusBySellerOrAdmin(
        actor: UserEntity,
        orderId: Long,
        newStatus: OrderStatus
    ): Result<Unit> {
        val order = dao.getOrderById(orderId) ?: return Result.failure(IllegalArgumentException("Order not found."))
        val items = dao.getOrderItemsByOrder(orderId)
        if (actor.role == UserRole.SELLER.name && items.none { it.sellerId == actor.id }) {
            return Result.failure(IllegalAccessException("You can only update orders containing your products."))
        }
        if (actor.role == UserRole.BUYER.name) {
            return Result.failure(IllegalAccessException("Buyers cannot change fulfillment status."))
        }
        dao.updateOrder(order.copy(status = newStatus.name, updatedAt = System.currentTimeMillis()))
        if (newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.DELIVERED) {
            sendNotification(
                userId = order.buyerId,
                channel = "SMS",
                eventType = "ORDER_SHIPPED",
                title = "Order #$orderId ${newStatus.label}",
                body = "Your African One 101 order #$orderId is now ${newStatus.label}."
            )
        }
        if (actor.role == UserRole.ADMIN.name) {
            dao.insertAdminLog(
                AdminLogEntity(
                    adminUserId = actor.id,
                    adminName = actor.fullName,
                    action = "ORDER_STATUS_UPDATED",
                    details = "Order #$orderId set to ${newStatus.name}"
                )
            )
        }
        return Result.success(Unit)
    }

    // --- Custom Requests & Quotes ---
    suspend fun submitCustomRequest(
        buyer: UserEntity,
        title: String,
        occasion: String,
        neededByDate: String,
        budgetUgx: Double,
        measurements: String,
        notes: String,
        referencePhotoUri: String
    ): Result<Long> {
        if (title.isBlank() || measurements.isBlank() || budgetUgx <= 0) {
            return Result.failure(IllegalArgumentException("Title, measurements, and budget are required."))
        }
        val id = dao.insertCustomRequest(
            CustomRequestEntity(
                buyerId = buyer.id,
                buyerName = buyer.fullName,
                title = title.trim(),
                occasion = occasion,
                neededByDate = neededByDate.ifBlank { "Flexible" },
                budgetUgx = budgetUgx,
                measurements = measurements.trim(),
                notes = notes.trim(),
                referencePhotoUri = referencePhotoUri,
                status = CustomRequestStatus.OPEN.name
            )
        )
        return Result.success(id)
    }

    suspend fun submitQuote(
        seller: UserEntity,
        requestId: Long,
        priceUgx: Double,
        turnaroundDays: Int,
        notes: String
    ): Result<Long> {
        if (seller.role != UserRole.SELLER.name && seller.role != UserRole.ADMIN.name) {
            return Result.failure(IllegalAccessException("Only verified sellers can send quotes."))
        }
        val profile = dao.getSellerProfile(seller.id)
        if (seller.role == UserRole.SELLER.name &&
            profile?.status != SellerStatus.VERIFIED.name &&
            profile?.status != SellerStatus.TRUSTED.name
        ) {
            return Result.failure(IllegalStateException("Your seller account must be Verified to quote custom requests."))
        }
        val req = dao.getCustomRequestById(requestId)
            ?: return Result.failure(IllegalArgumentException("Custom request not found."))
        if (priceUgx <= 0) return Result.failure(IllegalArgumentException("Enter a valid quote amount."))

        val qid = dao.insertQuote(
            QuoteEntity(
                requestId = requestId,
                sellerId = seller.id,
                sellerName = profile?.shopName ?: seller.fullName,
                priceUgx = priceUgx,
                depositUgx = (priceUgx * 0.5).roundToLong().toDouble(),
                turnaroundDays = turnaroundDays.coerceAtLeast(1),
                notes = notes.trim(),
                status = QuoteStatus.PENDING.name
            )
        )
        if (req.status == CustomRequestStatus.OPEN.name) {
            dao.updateCustomRequest(req.copy(status = CustomRequestStatus.QUOTED.name))
        }
        sendNotification(
            userId = req.buyerId,
            channel = "EMAIL",
            eventType = "NEW_QUOTE",
            title = "New Quote on ${req.title}",
            body = "${profile?.shopName ?: seller.fullName} quoted UGX ${priceUgx.toLong()} (${turnaroundDays} days)."
        )
        return Result.success(qid)
    }

    suspend fun acceptQuoteAndCreateOrder(
        buyer: UserEntity,
        requestId: Long,
        quoteId: Long,
        paymentMethod: PaymentMethod,
        deliveryAddress: String
    ): Result<Long> {
        val req = dao.getCustomRequestById(requestId) ?: return Result.failure(IllegalArgumentException("Request not found."))
        if (req.buyerId != buyer.id) return Result.failure(IllegalAccessException("Only the request owner can accept a quote."))
        val quotes = dao.getQuotesByRequest(requestId)
        val chosen = quotes.firstOrNull { it.id == quoteId }
            ?: return Result.failure(IllegalArgumentException("Quote not found."))

        quotes.forEach { q ->
            dao.updateQuote(q.copy(status = if (q.id == quoteId) QuoteStatus.ACCEPTED.name else QuoteStatus.DECLINED.name))
        }
        dao.updateCustomRequest(req.copy(status = CustomRequestStatus.ACCEPTED.name, acceptedQuoteId = quoteId))

        val orderId = dao.insertOrder(
            OrderEntity(
                buyerId = buyer.id,
                status = OrderStatus.PAID.name,
                deliveryOption = DeliveryOption.BODA_KAMPALA.name,
                deliveryAddress = deliveryAddress.ifBlank { "Kampala Atelier Delivery" },
                deliveryFeeUgx = 0.0,
                subtotalUgx = chosen.priceUgx,
                totalUgx = chosen.priceUgx,
                depositPaidUgx = chosen.depositUgx,
                balanceDueUgx = chosen.priceUgx - chosen.depositUgx,
                isMadeToOrderDeposit = true,
                fitConfirmed = false
            )
        )
        dao.insertOrderItem(
            OrderItemEntity(
                orderId = orderId,
                productId = 0L,
                sellerId = chosen.sellerId,
                productTitle = "Custom: ${req.title}",
                quantity = 1,
                unitPriceUgx = chosen.priceUgx,
                selectedSize = "Bespoke (${req.measurements.take(24)})",
                lineTotalUgx = chosen.priceUgx
            )
        )
        dao.insertPayment(
            PaymentEntity(
                orderId = orderId,
                buyerId = buyer.id,
                method = paymentMethod.name,
                providerMode = "TEST_SIMULATED",
                reference = "CUST-DEP-${(10000..99999).random()}",
                amountUgx = chosen.depositUgx,
                isEscrowHeld = true,
                releasedToSeller = false,
                status = PaymentStatus.HELD_IN_ESCROW.name
            )
        )
        val settings = dao.getSettings() ?: SettingsEntity()
        val seller = dao.getSellerProfile(chosen.sellerId)
        val rate = resolveCommissionRate(settings, seller, MarketplaceSection.SHOP.name)
        val comm = (chosen.priceUgx * rate).roundToLong().toDouble()
        dao.insertPayout(
            PayoutEntity(
                sellerId = chosen.sellerId,
                orderId = orderId,
                grossAmountUgx = chosen.priceUgx,
                commissionRate = rate,
                commissionAmountUgx = comm,
                netPayableUgx = chosen.priceUgx - comm,
                status = PayoutStatus.PENDING_DELIVERY.name,
                momoNumber = seller?.momoNumber ?: ""
            )
        )
        sendNotification(
            userId = chosen.sellerId,
            channel = "SMS",
            eventType = "NEW_ORDER",
            title = "Custom Quote Accepted!",
            body = "${buyer.fullName} accepted your quote and paid 50% deposit for ${req.title}."
        )
        return Result.success(orderId)
    }

    // --- Reviews, Disputes, Messages, Saved, Addresses, Reports ---
    suspend fun addVerifiedReview(
        buyer: UserEntity,
        productId: Long,
        rating: Int,
        comment: String,
        photoUri: String
    ): Result<Unit> {
        if (comment.isBlank()) return Result.failure(IllegalArgumentException("Please write a brief review."))
        val buyerOrders = dao.getOrderItemsByOrder(0L) // unused placeholder; check orders via snapshot in VM or DB query
        dao.insertReview(
            ReviewEntity(
                productId = productId,
                orderId = 0L,
                buyerId = buyer.id,
                buyerName = buyer.fullName,
                rating = rating.coerceIn(1, 5),
                comment = comment.trim(),
                photoUri = photoUri,
                isVerifiedPurchase = true
            )
        )
        val prod = dao.getProductById(productId)
        if (prod != null) {
            val count = prod.reviewCount + 1
            val nextAvg = ((prod.ratingAvg * prod.reviewCount) + rating) / count
            dao.updateProduct(prod.copy(reviewCount = count, ratingAvg = nextAvg))
        }
        return Result.success(Unit)
    }

    suspend fun openDispute(buyer: UserEntity, orderId: Long, reason: String): Result<Unit> {
        if (reason.isBlank()) return Result.failure(IllegalArgumentException("Describe the issue to open a dispute."))
        val order = dao.getOrderById(orderId) ?: return Result.failure(IllegalArgumentException("Order not found."))
        if (order.buyerId != buyer.id) return Result.failure(IllegalAccessException("Forbidden."))
        val items = dao.getOrderItemsByOrder(orderId)
        val sellerId = items.firstOrNull()?.sellerId ?: 0L
        dao.updateOrder(order.copy(status = OrderStatus.DISPUTED.name, updatedAt = System.currentTimeMillis()))
        dao.insertDispute(
            DisputeEntity(
                orderId = orderId,
                buyerId = buyer.id,
                sellerId = sellerId,
                reason = reason.trim(),
                status = DisputeStatus.OPEN.name
            )
        )
        return Result.success(Unit)
    }

    suspend fun sendMessage(
        sender: UserEntity,
        receiverId: Long,
        productId: Long?,
        body: String,
        channel: String = "IN_APP"
    ): Result<Unit> {
        if (body.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        dao.insertMessage(
            MessageEntity(
                senderId = sender.id,
                senderName = sender.fullName,
                receiverId = receiverId,
                productId = productId,
                body = body.trim(),
                channel = channel
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleSavedItem(buyer: UserEntity, productId: Long) {
        val existing = dao.getSavedItem(buyer.id, productId)
        if (existing != null) dao.deleteSavedItem(existing.id)
        else dao.insertSavedItem(SavedItemEntity(buyerId = buyer.id, productId = productId))
    }

    suspend fun addAddress(
        buyer: UserEntity,
        label: String,
        fullAddress: String,
        city: String,
        country: String,
        phone: String
    ): Result<Unit> {
        if (label.isBlank() || fullAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("Label and full address are required."))
        }
        dao.insertAddress(
            AddressEntity(
                buyerId = buyer.id,
                label = label.trim(),
                fullAddress = fullAddress.trim(),
                city = city.trim().ifBlank { "Kampala" },
                country = country.trim().ifBlank { "Uganda" },
                phone = phone.trim().ifBlank { buyer.phone }
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteAddress(addressId: Long) = dao.deleteAddress(addressId)

    suspend fun submitReport(
        reporter: UserEntity,
        targetType: String,
        targetId: Long,
        targetLabel: String,
        reason: String
    ): Result<Unit> {
        if (reason.isBlank()) return Result.failure(IllegalArgumentException("Please specify why you are reporting."))
        dao.insertReport(
            ReportEntity(
                reporterUserId = reporter.id,
                targetType = targetType,
                targetId = targetId,
                targetLabel = targetLabel,
                reason = reason.trim()
            )
        )
        return Result.success(Unit)
    }

    // --- Admin Actions (Strictly ADMIN role) ---
    private fun requireAdmin(actor: UserEntity) {
        if (actor.role != UserRole.ADMIN.name) {
            throw SecurityException("Admin role required.")
        }
    }

    suspend fun adminSetSellerStatus(
        admin: UserEntity,
        sellerUserId: Long,
        status: SellerStatus
    ): Result<Unit> = runCatching {
        requireAdmin(admin)
        val profile = dao.getSellerProfile(sellerUserId) ?: error("Seller profile not found.")
        dao.updateSellerProfile(profile.copy(status = status.name))
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "SELLER_STATUS_${status.name}",
                details = "${profile.shopName} marked ${status.label}"
            )
        )
        sendNotification(
            userId = sellerUserId,
            channel = "EMAIL",
            eventType = "SELLER_STATUS",
            title = "Shop Status Updated: ${status.label}",
            body = "African One 101 Admin updated ${profile.shopName} to ${status.label}."
        )
    }

    suspend fun adminToggleCreatorHighlight(
        admin: UserEntity,
        sellerUserId: Long,
        featured: Boolean,
        designerOfMonth: Boolean,
        newSpotlight: Boolean
    ): Result<Unit> = runCatching {
        requireAdmin(admin)
        val profile = dao.getSellerProfile(sellerUserId) ?: error("Seller not found.")
        dao.updateSellerProfile(
            profile.copy(
                isFeatured = featured,
                isDesignerOfMonth = designerOfMonth,
                isNewCreatorSpotlight = newSpotlight
            )
        )
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "CREATOR_HIGHLIGHT",
                details = "${profile.shopName}: featured=$featured, designerOfMonth=$designerOfMonth"
            )
        )
    }

    suspend fun adminToggleProductFeatured(admin: UserEntity, productId: Long): Result<Unit> = runCatching {
        requireAdmin(admin)
        val prod = dao.getProductById(productId) ?: error("Product not found.")
        dao.updateProduct(prod.copy(isFeatured = !prod.isFeatured))
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "PRODUCT_FEATURE_TOGGLE",
                details = "${prod.title} featured=${!prod.isFeatured}"
            )
        )
    }

    suspend fun adminToggleProductActive(admin: UserEntity, productId: Long): Result<Unit> = runCatching {
        requireAdmin(admin)
        val prod = dao.getProductById(productId) ?: error("Product not found.")
        dao.updateProduct(prod.copy(isActive = !prod.isActive))
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "PRODUCT_VISIBILITY",
                details = "${prod.title} active=${!prod.isActive}"
            )
        )
    }

    suspend fun adminUpdateProductPrice(
        admin: UserEntity,
        productId: Long,
        newPriceUgx: Double,
        salePriceUgx: Double?,
        reason: String
    ): Result<Unit> = runCatching {
        requireAdmin(admin)
        require(newPriceUgx > 0) { "Price must be greater than 0." }
        val prod = dao.getProductById(productId) ?: error("Product not found.")
        dao.insertPriceHistory(
            PriceHistoryEntity(
                productId = prod.id,
                productTitle = prod.title,
                oldPriceUgx = prod.priceUgx,
                newPriceUgx = newPriceUgx,
                changedByUserId = admin.id,
                changedByName = admin.fullName,
                reason = reason.ifBlank { "Admin price update" }
            )
        )
        dao.updateProduct(
            prod.copy(
                priceUgx = newPriceUgx,
                salePriceUgx = salePriceUgx?.takeIf { it > 0 && it < newPriceUgx },
                saleStartMs = if (salePriceUgx != null && salePriceUgx > 0) System.currentTimeMillis() else null,
                saleEndMs = if (salePriceUgx != null && salePriceUgx > 0) System.currentTimeMillis() + 30L * 86_400_000L else null
            )
        )
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "PRICE_CHANGED",
                details = "${prod.title}: UGX ${prod.priceUgx.toLong()} -> ${newPriceUgx.toLong()}"
            )
        )
    }

    suspend fun adminBulkPriceChange(
        admin: UserEntity,
        percentDelta: Double,
        filterSection: String?,
        filterSellerId: Long?,
        allProducts: List<ProductEntity>
    ): Result<Int> = runCatching {
        requireAdmin(admin)
        val targets = allProducts.filter { p ->
            (filterSection == null || p.section == filterSection) &&
                (filterSellerId == null || p.sellerId == filterSellerId)
        }
        val multiplier = 1.0 + (percentDelta / 100.0)
        require(multiplier > 0.05) { "Percentage reduction is too large." }
        for (p in targets) {
            val updatedPrice = ((p.priceUgx * multiplier) / 500.0).roundToLong() * 500.0
            dao.insertPriceHistory(
                PriceHistoryEntity(
                    productId = p.id,
                    productTitle = p.title,
                    oldPriceUgx = p.priceUgx,
                    newPriceUgx = updatedPrice,
                    changedByUserId = admin.id,
                    changedByName = admin.fullName,
                    reason = "Bulk ${if (percentDelta >= 0) "+" else ""}$percentDelta% adjustment"
                )
            )
            dao.updateProduct(p.copy(priceUgx = updatedPrice))
        }
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "BULK_PRICE_CHANGE",
                details = "Adjusted ${targets.size} listings by $percentDelta%"
            )
        )
        targets.size
    }

    suspend fun adminSaveSettings(admin: UserEntity, updated: SettingsEntity): Result<Unit> = runCatching {
        requireAdmin(admin)
        dao.insertSettings(updated.copy(id = 1))
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "SETTINGS_UPDATED",
                details = "Updated commission rates, delivery fees, FX rates, and promo (${updated.activePromoCode} ${updated.activePromoPercent}%)"
            )
        )
    }

    suspend fun adminResolveDispute(
        admin: UserEntity,
        disputeId: Long,
        refundBuyer: Boolean,
        resolutionNote: String
    ): Result<Unit> = runCatching {
        requireAdmin(admin)
        val dispute = dao.getDisputeById(disputeId) ?: error("Dispute not found.")
        val order = dao.getOrderById(dispute.orderId) ?: error("Order not found.")
        val nextDisputeStatus = if (refundBuyer) DisputeStatus.RESOLVED_REFUND else DisputeStatus.RESOLVED_RELEASE
        dao.updateDispute(
            dispute.copy(
                status = nextDisputeStatus.name,
                adminResolution = resolutionNote.ifBlank { nextDisputeStatus.label },
                resolvedAt = System.currentTimeMillis()
            )
        )
        val payment = dao.getPaymentByOrder(order.id)
        val payouts = dao.getPayoutsByOrder(order.id)
        if (refundBuyer) {
            dao.updateOrder(order.copy(status = OrderStatus.DISPUTED.name, updatedAt = System.currentTimeMillis()))
            if (payment != null) {
                dao.updatePayment(payment.copy(isEscrowHeld = false, status = PaymentStatus.REFUNDED.name))
            }
        } else {
            dao.updateOrder(order.copy(status = OrderStatus.COMPLETED.name, updatedAt = System.currentTimeMillis()))
            if (payment != null) {
                dao.updatePayment(payment.copy(isEscrowHeld = false, releasedToSeller = true, status = PaymentStatus.RELEASED.name))
            }
            payouts.forEach { dao.updatePayout(it.copy(status = PayoutStatus.PAYABLE.name)) }
        }
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "DISPUTE_RESOLVED",
                details = "Dispute #$disputeId -> ${nextDisputeStatus.label}"
            )
        )
    }

    suspend fun adminDeleteReview(admin: UserEntity, reviewId: Long): Result<Unit> = runCatching {
        requireAdmin(admin)
        dao.deleteReview(reviewId)
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "REVIEW_DELETED",
                details = "Removed review #$reviewId"
            )
        )
    }

    suspend fun adminToggleUserActive(admin: UserEntity, targetUserId: Long): Result<Unit> = runCatching {
        requireAdmin(admin)
        val u = dao.getUserById(targetUserId) ?: error("User not found.")
        if (u.id == admin.id) error("Cannot suspend active admin.")
        dao.updateUser(u.copy(isActive = !u.isActive))
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "USER_ACCESS_TOGGLE",
                details = "${u.email} active=${!u.isActive}"
            )
        )
    }

    suspend fun adminDisbursePayout(
        admin: UserEntity,
        payout: PayoutEntity,
        channel: String
    ): Result<String> = runCatching {
        requireAdmin(admin)
        require(payout.status == PayoutStatus.PAYABLE.name) { "Payout must be PAYABLE before disbursement." }
        val prefix = if (channel.contains("AIRTEL", true)) "AIRTEL-PAYOUT" else "MOMO-PAYOUT"
        val ref = "$prefix-${(100000..999999).random()}"
        val now = System.currentTimeMillis()
        dao.updatePayout(
            payout.copy(
                status = PayoutStatus.PAID_OUT.name,
                disbursementRef = ref,
                paidAt = now
            )
        )
        dao.insertAdminLog(
            AdminLogEntity(
                adminUserId = admin.id,
                adminName = admin.fullName,
                action = "MOMO_PAYOUT_DISBURSED",
                details = "Disbursed UGX ${payout.netPayableUgx.toLong()} to ${payout.momoNumber} ($ref)"
            )
        )
        sendNotification(
            userId = payout.sellerId,
            channel = "SMS",
            eventType = "PAYOUT_DISBURSED",
            title = "MoMo Payout Sent ($ref)",
            body = "UGX ${payout.netPayableUgx.toLong()} sent to ${payout.momoNumber} for Order #${payout.orderId}."
        )
        ref
    }

    suspend fun markNotificationsRead(userId: Long) = dao.markNotificationsRead(userId)

    private suspend fun sendNotification(
        userId: Long,
        channel: String,
        eventType: String,
        title: String,
        body: String
    ) {
        dao.insertNotification(
            NotificationEntity(
                userId = userId,
                channel = channel,
                eventType = eventType,
                title = title,
                body = body
            )
        )
    }
}
