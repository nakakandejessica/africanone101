package com.example.data.model

enum class UserRole {
    ADMIN,
    SELLER,
    BUYER
}

enum class SellerStatus(val label: String) {
    PENDING("Pending Review"),
    VERIFIED("Verified Creator"),
    TRUSTED("Trusted Partner"),
    REJECTED("Rejected"),
    SUSPENDED("Suspended")
}

enum class MarketplaceSection(val label: String) {
    SHOP("Shop"),
    FABRICS("Fabrics"),
    CRAFTS("Crafts"),
    HOME_ART("Home & Art")
}

enum class InternationalPartner(val label: String, val multiplier: Double, val etaDays: String) {
    DHL_EXPRESS("DHL Express", 1.25, "3–5 business days"),
    FEDEX_INTL("FedEx International", 1.15, "4–6 business days"),
    ARAMEX_AFRICA("Aramex East Africa & Diaspora", 1.0, "5–8 business days")
}

enum class DiasporaRegion(val label: String, val baseUgx: Double, val perKgUgx: Double) {
    EAST_AFRICA("East Africa (Kenya, Rwanda, TZ)", 45000.0, 12000.0),
    UK_EUROPE("UK & Europe", 145000.0, 38000.0),
    NORTH_AMERICA("USA & Canada", 165000.0, 44000.0),
    REST_OF_WORLD("Rest of World", 185000.0, 48000.0)
}

enum class FabricUnitType(val label: String) {
    YARD("Per Yard"),
    PIECE_6_YARDS("Piece (6 Yards)"),
    ROLL("Full Roll")
}

enum class OrderStatus(val label: String) {
    PLACED("Placed"),
    PAID("Paid (Escrow)"),
    IN_PROGRESS("In Progress"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    COMPLETED("Completed"),
    DISPUTED("Disputed")
}

enum class DeliveryOption(val label: String, val areaKey: String) {
    BODA_KAMPALA("Boda (Kampala)", "KAMPALA"),
    COURIER_UPCOUNTRY("Courier (Upcountry)", "UPCOUNTRY"),
    PICKUP_POINT("Kampala Pickup Hub", "PICKUP"),
    INTERNATIONAL_QUOTE("International Shipping (Quote)", "INTERNATIONAL")
}

enum class PaymentMethod(val label: String) {
    MTN_MOMO("MTN MoMo (Test Mode)"),
    AIRTEL_MONEY("Airtel Money (Test Mode)"),
    CARD("Card / Visa / Mastercard (Test Mode)")
}

enum class PaymentStatus(val label: String) {
    HELD_IN_ESCROW("Held in Escrow"),
    RELEASED("Released to Seller"),
    REFUNDED("Refunded to Buyer")
}

enum class PayoutStatus(val label: String) {
    PENDING_DELIVERY("Pending Delivery Confirmation"),
    PAYABLE("Payable"),
    PAID_OUT("Paid Out")
}

enum class CustomRequestStatus(val label: String) {
    OPEN("Open for Quotes"),
    QUOTED("Quotes Received"),
    ACCEPTED("Quote Accepted"),
    COMPLETED("Completed")
}

enum class QuoteStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    DECLINED("Declined")
}

enum class DisputeStatus(val label: String) {
    OPEN("Open"),
    RESOLVED_REFUND("Resolved - Refunded"),
    RESOLVED_RELEASE("Resolved - Released to Seller")
}

enum class CurrencyCode(val symbol: String, val code: String) {
    UGX("UGX", "UGX"),
    USD("$", "USD"),
    EUR("€", "EUR"),
    GBP("£", "GBP")
}
