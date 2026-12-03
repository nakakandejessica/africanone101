package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MarketplaceDatabase
import com.example.data.model.*
import com.example.data.repository.MarketplaceRepository
import com.example.data.security.FormatUtils
import com.example.data.security.SecurityUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MarketplaceViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MarketplaceDatabase.getInstance(application)
    private val repository = MarketplaceRepository(database.dao())

    private val _currentUserId = MutableStateFlow<Long?>(null)
    private val _currency = MutableStateFlow(CurrencyCode.UGX)
    private val _selectedProductId = MutableStateFlow<Long?>(null)
    private val _selectedCreatorId = MutableStateFlow<Long?>(null)
    private val _selectedInfoPage = MutableStateFlow("About")
    private val _selectedOccasion = MutableStateFlow("All")
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private val _snapshotFlow = repository.observeSnapshot()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val uiState: StateFlow<MarketplaceUiState> = combine(
        _snapshotFlow,
        _currentUserId,
        _currency,
        _selectedProductId,
        _selectedCreatorId,
        _selectedInfoPage,
        _selectedOccasion,
        _snackbarMessage
    ) { values ->
        val snap = values[0] as? com.example.data.repository.MarketplaceSnapshot
        val userId = values[1] as? Long
        val curr = values[2] as CurrencyCode
        val prodId = values[3] as? Long
        val creatorId = values[4] as? Long
        val infoPage = values[5] as String
        val occasion = values[6] as String
        val msg = values[7] as? String

        val user = snap?.users?.firstOrNull { it.id == userId }
        MarketplaceUiState(
            isLoaded = snap != null,
            currentUser = user,
            currency = curr,
            snapshot = snap ?: com.example.data.repository.MarketplaceSnapshot(),
            selectedProductId = prodId,
            selectedCreatorId = creatorId,
            selectedInfoPage = infoPage,
            selectedOccasionFilter = occasion,
            snackbarMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MarketplaceUiState())

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.initialize()
            }
        }
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setCurrency(currency: CurrencyCode) {
        _currency.value = currency
    }

    fun selectProduct(productId: Long) {
        _selectedProductId.value = productId
    }

    fun selectCreator(sellerUserId: Long) {
        _selectedCreatorId.value = sellerUserId
    }

    fun selectInfoPage(title: String) {
        _selectedInfoPage.value = title
    }

    fun setOccasionFilter(occasion: String) {
        _selectedOccasion.value = occasion
    }

    fun formatPrice(amountUgx: Double): String {
        val st = uiState.value
        return FormatUtils.formatCurrency(amountUgx, st.currency, st.snapshot.settings)
    }

    fun effectivePrice(product: ProductEntity): Double = repository.effectivePriceUgx(product)

    suspend fun resizePickedImage(uri: Uri, prefix: String): String? = withContext(Dispatchers.IO) {
        SecurityUtils.resizeAndSavePickedImage(getApplication(), uri, prefix)
    }

    // --- Auth ---
    fun login(email: String, password: String, onSuccess: (UserEntity) -> Unit = {}) {
        viewModelScope.launch {
            repository.login(email, password)
                .onSuccess { user ->
                    _currentUserId.value = user.id
                    _snackbarMessage.value = "Signed in as ${user.fullName} (${user.role})"
                    onSuccess(user)
                }
                .onFailure { _snackbarMessage.value = it.message ?: "Sign in failed." }
        }
    }

    fun registerBuyer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: (UserEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.registerBuyer(fullName, email, phone, password)
                .onSuccess { user ->
                    _currentUserId.value = user.id
                    _snackbarMessage.value = "Welcome to African One 101, ${user.fullName}!"
                    onSuccess(user)
                }
                .onFailure { _snackbarMessage.value = it.message ?: "Registration failed." }
        }
    }

    fun logout() {
        _currentUserId.value = null
        _snackbarMessage.value = "Signed out."
    }

    fun applyAsSeller(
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
        printMeaning: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.applyAsSeller(
                existingUser = uiState.value.currentUser,
                fullName = fullName,
                email = email,
                phone = phone,
                password = password,
                shopName = shopName,
                location = location,
                category = category,
                bio = bio,
                momoNumber = momoNumber,
                studentIdOrSchool = studentIdOrSchool,
                idDocumentUri = idDocumentUri,
                samplePhotoUris = samplePhotoUris,
                fabricType = fabricType,
                unitSize = unitSize,
                printOrigin = printOrigin,
                printMeaning = printMeaning
            ).onSuccess { user ->
                _currentUserId.value = user.id
                _snackbarMessage.value = "Application submitted! Status: Pending Verification."
                onSuccess()
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Failed to submit application."
            }
        }
    }

    // --- Cart & Orders ---
    fun addToCart(
        product: ProductEntity,
        quantity: Int,
        selectedSize: String,
        isSwatch: Boolean,
        customNotes: String = ""
    ) {
        val user = uiState.value.currentUser
        if (user == null) {
            _snackbarMessage.value = "Please sign in first to add items to your cart."
            return
        }
        viewModelScope.launch {
            repository.addToCart(user, product, quantity, selectedSize, isSwatch, customNotes)
                .onSuccess {
                    _snackbarMessage.value = if (isSwatch) "Swatch added to cart" else "Added ${product.title} to cart"
                }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun updateCartQuantity(item: CartItemEntity, delta: Int) {
        viewModelScope.launch { repository.updateCartQuantity(item, delta) }
    }

    fun removeCartItem(id: Long) {
        viewModelScope.launch { repository.removeCartItem(id) }
    }

    fun calculateInternationalQuoteUgx(
        totalWeightKg: Double,
        region: DiasporaRegion,
        partner: InternationalPartner
    ): Double = repository.calculateInternationalQuoteUgx(
        totalWeightKg,
        region,
        partner,
        uiState.value.snapshot.settings
    )

    fun checkout(
        deliveryOption: DeliveryOption,
        deliveryAddress: String,
        paymentMethod: PaymentMethod,
        promoCode: String,
        payDepositOnly: Boolean,
        internationalPartner: InternationalPartner? = null,
        diasporaRegion: DiasporaRegion? = null,
        onSuccess: (Long) -> Unit
    ) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.checkoutCart(
                user, deliveryOption, deliveryAddress, paymentMethod,
                promoCode, payDepositOnly, internationalPartner, diasporaRegion
            )
                .onSuccess { orderId ->
                    _snackbarMessage.value = "Test payment held in escrow! Order #$orderId placed."
                    onSuccess(orderId)
                }
                .onFailure { _snackbarMessage.value = it.message ?: "Checkout failed." }
        }
    }

    fun confirmFitAndPayBalance(orderId: Long, method: PaymentMethod) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.confirmFitAndPayBalance(user, orderId, method)
                .onSuccess { _snackbarMessage.value = "Fit confirmed and balance paid in test mode." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun buyerConfirmDelivery(orderId: Long) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.buyerConfirmDelivery(user, orderId)
                .onSuccess { _snackbarMessage.value = "Delivery confirmed! Seller earnings released." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    // --- Custom Requests & Quotes ---
    fun submitCustomRequest(
        title: String,
        occasion: String,
        neededByDate: String,
        budgetUgx: Double,
        measurements: String,
        notes: String,
        referencePhotoUri: String,
        onSuccess: () -> Unit
    ) {
        val user = uiState.value.currentUser
        if (user == null) {
            _snackbarMessage.value = "Sign in to post a custom design request."
            return
        }
        viewModelScope.launch {
            repository.submitCustomRequest(user, title, occasion, neededByDate, budgetUgx, measurements, notes, referencePhotoUri)
                .onSuccess {
                    _snackbarMessage.value = "Custom design request published to verified designers!"
                    onSuccess()
                }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun submitQuote(requestId: Long, priceUgx: Double, turnaroundDays: Int, notes: String, onSuccess: () -> Unit) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.submitQuote(user, requestId, priceUgx, turnaroundDays, notes)
                .onSuccess {
                    _snackbarMessage.value = "Quote sent to buyer."
                    onSuccess()
                }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun acceptQuote(requestId: Long, quoteId: Long, method: PaymentMethod, address: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.acceptQuoteAndCreateOrder(user, requestId, quoteId, method, address)
                .onSuccess { orderId ->
                    _snackbarMessage.value = "Quote accepted! 50% test deposit paid (Order #$orderId)."
                }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    // --- Seller Actions ---
    fun saveSellerProduct(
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
        printOrigin: String,
        onSuccess: () -> Unit
    ) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.saveSellerProduct(
                user, existingId, title, description, section, category, occasion,
                priceUgx, sizes, material, stock, isMadeToOrder, turnaroundDays, imageUris,
                fabricUnitType, fabricMinOrder, swatchAvailable, swatchPriceUgx, printOrigin
            ).onSuccess {
                _snackbarMessage.value = "Listing saved successfully."
                onSuccess()
            }.onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun updateOrderStatus(orderId: Long, status: OrderStatus) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.updateOrderStatusBySellerOrAdmin(user, orderId, status)
                .onSuccess { _snackbarMessage.value = "Order #$orderId updated to ${status.label}." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    // --- Trust, Saved, Addresses, Messages ---
    fun toggleSavedItem(productId: Long) {
        val user = uiState.value.currentUser
        if (user == null) {
            _snackbarMessage.value = "Sign in to save favourite items."
            return
        }
        viewModelScope.launch { repository.toggleSavedItem(user, productId) }
    }

    fun addAddress(label: String, fullAddress: String, city: String, country: String, phone: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.addAddress(user, label, fullAddress, city, country, phone)
                .onSuccess { _snackbarMessage.value = "Address saved." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun deleteAddress(id: Long) {
        viewModelScope.launch { repository.deleteAddress(id) }
    }

    fun addReview(productId: Long, rating: Int, comment: String, photoUri: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.addVerifiedReview(user, productId, rating, comment, photoUri)
                .onSuccess { _snackbarMessage.value = "Verified review posted!" }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun openDispute(orderId: Long, reason: String) {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.openDispute(user, orderId, reason)
                .onSuccess { _snackbarMessage.value = "Dispute opened. Admin notified." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun sendMessage(receiverId: Long, productId: Long?, body: String, channel: String = "IN_APP") {
        val user = uiState.value.currentUser
        if (user == null) {
            _snackbarMessage.value = "Sign in to message the seller."
            return
        }
        viewModelScope.launch {
            repository.sendMessage(user, receiverId, productId, body, channel)
                .onSuccess { _snackbarMessage.value = "Message sent." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun submitReport(targetType: String, targetId: Long, targetLabel: String, reason: String) {
        val user = uiState.value.currentUser
        if (user == null) {
            _snackbarMessage.value = "Sign in to submit a safety report."
            return
        }
        viewModelScope.launch {
            repository.submitReport(user, targetType, targetId, targetLabel, reason)
                .onSuccess { _snackbarMessage.value = "Report logged for Admin review." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun markNotificationsRead() {
        val user = uiState.value.currentUser ?: return
        viewModelScope.launch { repository.markNotificationsRead(user.id) }
    }

    // --- Admin Actions ---
    fun adminSetSellerStatus(sellerUserId: Long, status: SellerStatus) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminSetSellerStatus(admin, sellerUserId, status)
                .onSuccess { _snackbarMessage.value = "Seller marked ${status.label}." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminToggleCreatorHighlight(
        sellerUserId: Long,
        featured: Boolean,
        designerOfMonth: Boolean,
        newSpotlight: Boolean
    ) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminToggleCreatorHighlight(admin, sellerUserId, featured, designerOfMonth, newSpotlight)
                .onSuccess { _snackbarMessage.value = "Creator spotlight updated." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminToggleProductFeatured(productId: Long) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminToggleProductFeatured(admin, productId)
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminToggleProductActive(productId: Long) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminToggleProductActive(admin, productId)
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminUpdateProductPrice(productId: Long, newPriceUgx: Double, salePriceUgx: Double?, reason: String) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminUpdateProductPrice(admin, productId, newPriceUgx, salePriceUgx, reason)
                .onSuccess { _snackbarMessage.value = "Price updated and logged to Price History." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminBulkPriceChange(percentDelta: Double, filterSection: String?, filterSellerId: Long?) {
        val admin = uiState.value.currentUser ?: return
        val products = uiState.value.snapshot.products
        viewModelScope.launch {
            repository.adminBulkPriceChange(admin, percentDelta, filterSection, filterSellerId, products)
                .onSuccess { count -> _snackbarMessage.value = "Updated $count products ($percentDelta%)." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminSaveSettings(updated: SettingsEntity) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminSaveSettings(admin, updated)
                .onSuccess { _snackbarMessage.value = "Pricing, commissions, FX rates & promos saved." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminResolveDispute(disputeId: Long, refundBuyer: Boolean, note: String) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminResolveDispute(admin, disputeId, refundBuyer, note)
                .onSuccess { _snackbarMessage.value = "Dispute resolved." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminDeleteReview(reviewId: Long) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminDeleteReview(admin, reviewId)
                .onSuccess { _snackbarMessage.value = "Review removed." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminToggleUserActive(targetUserId: Long) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminToggleUserActive(admin, targetUserId)
                .onSuccess { _snackbarMessage.value = "User access updated." }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun adminDisbursePayout(payout: PayoutEntity, channel: String) {
        val admin = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.adminDisbursePayout(admin, payout, channel)
                .onSuccess { ref -> _snackbarMessage.value = "Disbursed via $channel ($ref)!" }
                .onFailure { _snackbarMessage.value = it.message }
        }
    }

    fun buildExportSummaryJson(): String {
        val snap = uiState.value.snapshot
        return buildString {
            appendLine("{")
            appendLine("  \"marketplace\": \"African One 101\",")
            appendLine("  \"usersCount\": ${snap.users.size},")
            appendLine("  \"sellersCount\": ${snap.sellerProfiles.size},")
            appendLine("  \"productsCount\": ${snap.products.size},")
            appendLine("  \"ordersCount\": ${snap.orders.size},")
            appendLine("  \"totalGmvUgx\": ${snap.orders.sumOf { it.totalUgx }.toLong()},")
            appendLine("  \"priceHistoryEntries\": ${snap.priceHistory.size},")
            appendLine("  \"disputesCount\": ${snap.disputes.size},")
            appendLine("  \"recentPriceHistory\": [")
            snap.priceHistory.take(5).forEachIndexed { idx, ph ->
                val comma = if (idx < snap.priceHistory.take(5).lastIndex) "," else ""
                appendLine("    {\"product\": \"${ph.productTitle}\", \"old\": ${ph.oldPriceUgx.toLong()}, \"new\": ${ph.newPriceUgx.toLong()}, \"by\": \"${ph.changedByName}\"}$comma")
            }
            appendLine("  ]")
            appendLine("}")
        }
    }
}
