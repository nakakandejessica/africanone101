package com.example.ui.state

import com.example.data.model.CurrencyCode
import com.example.data.model.UserEntity
import com.example.data.repository.MarketplaceSnapshot

enum class MainDestination(val route: String, val label: String) {
    HOME("home", "Home"),
    SHOP("shop", "Shop"),
    FABRICS("fabrics", "Fabrics"),
    CUSTOM("custom", "Custom"),
    CRAFTS("crafts", "Crafts"),
    CREATORS("creators", "Creators"),
    OCCASIONS("occasions", "Occasions"),
    SELL_WITH_US("sell_with_us", "Sell With Us"),
    HOME_AND_ART("home_and_art", "Home & Art"),
    COMPLETE_THE_LOOK("complete_look", "Complete Look"),
    PRODUCT_DETAIL("product_detail", "Product"),
    CREATOR_DETAIL("creator_detail", "Creator"),
    CART("cart", "Cart"),
    BUYER_ACCOUNT("buyer_account", "Account"),
    SELLER_DASHBOARD("seller_dashboard", "Seller Studio"),
    ADMIN_DASHBOARD("admin_dashboard", "Admin"),
    AUTH("auth", "Sign In"),
    INFO("info", "Info"),
    WEB_PREVIEW("web_preview", "Web Site Preview")
}

data class MarketplaceUiState(
    val isLoaded: Boolean = false,
    val currentUser: UserEntity? = null,
    val currency: CurrencyCode = CurrencyCode.UGX,
    val snapshot: MarketplaceSnapshot = MarketplaceSnapshot(),
    val selectedProductId: Long? = null,
    val selectedCreatorId: Long? = null,
    val selectedInfoPage: String = "About",
    val selectedOccasionFilter: String = "All",
    val snackbarMessage: String? = null
)
