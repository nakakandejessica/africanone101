package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.*
import kotlin.math.roundToLong

@Composable
fun CartAndCheckoutScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onRequireAuth: () -> Unit,
    onOrderPlaced: (Long) -> Unit,
    onBrowseShop: () -> Unit
) {
    val user = state.currentUser
    if (user == null) {
        Column(
            modifier = Modifier.fillMaxSize().background(ObsidianBlack).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(54.dp))
            Spacer(Modifier.height(12.dp))
            Text("Sign In to View Your Cart", style = MaterialTheme.typography.headlineSmall, color = WarmCream)
            Spacer(Modifier.height(8.dp))
            Text("Your cart, escrow protection, and MoMo test checkout sync to your account.", style = MaterialTheme.typography.bodySmall, color = MutedSand)
            Spacer(Modifier.height(16.dp))
            GoldPrimaryButton("Sign In / Sign Up", onClick = onRequireAuth, modifier = Modifier.fillMaxWidth())
        }
        return
    }

    val snap = state.snapshot
    val cartItems = snap.cartItems.filter { it.buyerId == user.id }
    if (cartItems.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().background(ObsidianBlack).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(54.dp))
            Spacer(Modifier.height(12.dp))
            Text("Your Heritage Cart is Empty", style = MaterialTheme.typography.headlineSmall, color = WarmCream)
            Spacer(Modifier.height(8.dp))
            Text("Explore Kampala kitenge outfits, fabrics by the yard, and handcrafted accessories.", style = MaterialTheme.typography.bodySmall, color = MutedSand)
            Spacer(Modifier.height(16.dp))
            GoldPrimaryButton("Browse Shop", onClick = onBrowseShop, modifier = Modifier.fillMaxWidth())
        }
        return
    }

    val savedAddresses = snap.addresses.filter { it.buyerId == user.id }
    var deliveryOption by remember { mutableStateOf(DeliveryOption.BODA_KAMPALA) }
    var deliveryAddress by remember(savedAddresses) {
        mutableStateOf(savedAddresses.firstOrNull()?.let { "${it.fullAddress}, ${it.city}, ${it.country}" } ?: "Plot 14 Kololo, Kampala")
    }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.MTN_MOMO) }
    var promoCode by remember { mutableStateOf("") }
    var payDepositOnly by remember { mutableStateOf(true) }
    var selectedPartner by remember { mutableStateOf(InternationalPartner.DHL_EXPRESS) }
    var selectedRegion by remember { mutableStateOf(DiasporaRegion.UK_EUROPE) }

    val settings = snap.settings
    var subtotal = 0.0
    var totalWeightKg = 0.0
    var hasMadeToOrder = false
    val lines = cartItems.mapNotNull { c ->
        val prod = snap.products.firstOrNull { it.id == c.productId } ?: return@mapNotNull null
        val fab = snap.fabricDetails.firstOrNull { it.productId == prod.id }
        val unitPrice = if (c.isSwatch && fab != null) fab.swatchPriceUgx else viewModel.effectivePrice(prod)
        subtotal += unitPrice * c.quantity
        totalWeightKg += (if (c.isSwatch) 0.1 else prod.weightKg) * c.quantity
        if (prod.isMadeToOrder && !c.isSwatch) hasMadeToOrder = true
        Triple(c, prod, unitPrice)
    }

    val now = System.currentTimeMillis()
    val cleanCode = promoCode.trim().uppercase()
    val promoValid = cleanCode.isNotBlank() &&
        cleanCode == settings.activePromoCode.uppercase() &&
        now in settings.promoStartMs..settings.promoEndMs
    val discount = if (promoValid) (subtotal * (settings.activePromoPercent / 100.0)).roundToLong().toDouble() else 0.0
    val baseDeliveryFee = when (deliveryOption) {
        DeliveryOption.BODA_KAMPALA -> settings.bodaKampalaFeeUgx
        DeliveryOption.COURIER_UPCOUNTRY -> settings.courierUpcountryFeeUgx
        DeliveryOption.PICKUP_POINT -> settings.pickupPointFeeUgx
        DeliveryOption.INTERNATIONAL_QUOTE -> viewModel.calculateInternationalQuoteUgx(totalWeightKg, selectedRegion, selectedPartner)
    }
    val freeDelivery = subtotal - discount >= settings.freeDeliveryThresholdUgx &&
        deliveryOption != DeliveryOption.INTERNATIONAL_QUOTE
    val deliveryFee = if (freeDelivery) 0.0 else baseDeliveryFee
    val total = (subtotal - discount + deliveryFee).coerceAtLeast(0.0)
    val dueNow = if (hasMadeToOrder && payDepositOnly) (total * 0.5).roundToLong().toDouble() else total

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Cart & Test Checkout",
                subtitle = "Payments run in TEST/SIMULATED escrow mode (Flutterwave / Pesapal / Stripe ready)"
            )
        }

        items(lines, key = { it.first.id }) { (cartItem, prod, unitPrice) ->
            val img = snap.productImages.firstOrNull { it.productId == prod.id }
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                border = BorderStroke(1.dp, GoldHairline),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    ProductVisual(
                        imageUri = img?.imageUri,
                        drawableKey = img?.drawableKey ?: "hero",
                        contentDescription = prod.title,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (cartItem.isSwatch) "${prod.title} (Swatch)" else prod.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmCream
                        )
                        Text("Size/Unit: ${cartItem.selectedSize}", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                        Text(viewModel.formatPrice(unitPrice * cartItem.quantity), style = MaterialTheme.typography.labelLarge, color = HeritageGold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.updateCartQuantity(cartItem, -1) }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = HeritageGold)
                        }
                        Text("${cartItem.quantity}", color = WarmCream)
                        IconButton(onClick = { viewModel.updateCartQuantity(cartItem, 1) }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase", tint = HeritageGold)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, GoldHairline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("DELIVERY OPTION", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                    DeliveryOption.entries.forEach { opt ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = deliveryOption == opt, onClick = { deliveryOption = opt })
                            Text(opt.label, color = WarmCream, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (deliveryOption == DeliveryOption.INTERNATIONAL_QUOTE) {
                        Surface(
                            color = ElevatedCard,
                            border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "DIASPORA SHIPPING QUOTE (${String.format("%.1f", totalWeightKg.coerceAtLeast(0.5))} kg)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = HeritageGold
                                )
                                Text("Destination Region:", style = MaterialTheme.typography.labelSmall, color = MutedSand)
                                DiasporaRegion.entries.forEach { reg ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = selectedRegion == reg, onClick = { selectedRegion = reg })
                                        Text(reg.label, color = WarmCream, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                                Text("Shipping Partner:", style = MaterialTheme.typography.labelSmall, color = MutedSand)
                                InternationalPartner.entries.forEach { partner ->
                                    val q = viewModel.calculateInternationalQuoteUgx(totalWeightKg, selectedRegion, partner)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = selectedPartner == partner, onClick = { selectedPartner = partner })
                                        Text(
                                            "${partner.label} (${partner.etaDays}) — ${viewModel.formatPrice(q)}",
                                            color = if (selectedPartner == partner) ChampagneGold else WarmCream,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("Delivery Address / Pickup Note") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                    )
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        label = { Text("Discount Code (Try ${settings.activePromoCode})") },
                        modifier = Modifier.fillMaxWidth().testTag("checkout_promo_input")
                    )
                    if (hasMadeToOrder) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = payDepositOnly, onCheckedChange = { payDepositOnly = it })
                            Text("Pay 50% Made-to-Order deposit first (balance after fit confirmation)", color = ChampagneGold, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.2.dp, HeritageGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("PAYMENT METHOD (TEST ESCROW MODE)", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                    PaymentMethod.entries.forEach { pm ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = paymentMethod == pm, onClick = { paymentMethod = pm })
                            Text(pm.label, color = WarmCream, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    GoldTapeMeasureDivider(showEndpoints = false)
                    SummaryRow("Subtotal", viewModel.formatPrice(subtotal))
                    if (discount > 0) SummaryRow("Promo (${settings.activePromoCode})", "-${viewModel.formatPrice(discount)}", EmeraldHeritage)
                    SummaryRow("Delivery", if (freeDelivery) "FREE" else viewModel.formatPrice(deliveryFee))
                    SummaryRow("Order Total", viewModel.formatPrice(total), HeritageGold)
                    if (hasMadeToOrder && payDepositOnly) {
                        SummaryRow("Due Now (50% Deposit)", viewModel.formatPrice(dueNow), ChampagneGold)
                    }
                    Spacer(Modifier.height(6.dp))
                    GoldPrimaryButton(
                        text = "Pay ${viewModel.formatPrice(dueNow)} (Test Mode)",
                        onClick = {
                            viewModel.checkout(
                                deliveryOption,
                                deliveryAddress,
                                paymentMethod,
                                promoCode,
                                payDepositOnly,
                                if (deliveryOption == DeliveryOption.INTERNATIONAL_QUOTE) selectedPartner else null,
                                if (deliveryOption == DeliveryOption.INTERNATIONAL_QUOTE) selectedRegion else null,
                                onOrderPlaced
                            )
                        },
                        leadingIcon = Icons.Filled.Lock,
                        modifier = Modifier.fillMaxWidth().testTag("place_order_test_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = WarmCream) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedSand)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AuthScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onAuthenticated: (UserEntity) -> Unit,
    onApplyAsSeller: () -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+256") }
    var password by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = if (isRegister) "Create Buyer Account" else "Sign In to African One 101",
                subtitle = "One login system for Buyers, Verified Sellers, and Admin"
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.2.dp, HeritageGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (isRegister) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone / WhatsApp (+256...)") },
                            modifier = Modifier.fillMaxWidth().testTag("auth_phone_input")
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )
                    GoldPrimaryButton(
                        text = if (isRegister) "Create Buyer Account" else "Sign In",
                        onClick = {
                            if (isRegister) {
                                viewModel.registerBuyer(fullName, email, phone, password, onAuthenticated)
                            } else {
                                viewModel.login(email, password, onAuthenticated)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("auth_submit_btn")
                    )
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { isRegister = !isRegister }) {
                            Text(if (isRegister) "Already have an account? Sign In" else "New buyer? Create Account", color = HeritageGold)
                        }
                        TextButton(onClick = onApplyAsSeller) {
                            Text("Apply as Seller", color = ChampagneGold)
                        }
                    }
                }
            }
        }

        // Quick Test Accounts Panel so user can test all 7 seeded accounts in 1 tap or inspect emails/passwords
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                border = BorderStroke(1.dp, GoldHairline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("TEST ACCOUNTS (TAP TO SIGN IN IMMEDIATELY)", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                    val testAccounts = listOf(
                        Triple("Admin (Full Control)", "admin@africanone101.ug", "Admin@101!"),
                        Triple("Verified Designer (Namono Couture)", "designer@africanone101.ug", "Seller@101!"),
                        Triple("Trusted Fabric Seller (Kikuubo)", "fabrics@africanone101.ug", "Seller@101!"),
                        Triple("Verified Craft Maker (Rwenzori)", "crafts@africanone101.ug", "Seller@101!"),
                        Triple("Pending Seller (Entebbe Studio)", "pending@africanone101.ug", "Seller@101!"),
                        Triple("Buyer 1 (Kampala)", "buyer1@africanone101.ug", "Buyer@101!"),
                        Triple("Buyer 2 (London Diaspora)", "buyer2@africanone101.ug", "Buyer@101!")
                    )
                    testAccounts.forEachIndexed { idx, (label, em, pw) ->
                        OutlinedButton(
                            onClick = {
                                email = em
                                password = pw
                                viewModel.login(em, pw, onAuthenticated)
                            },
                            border = BorderStroke(1.dp, GoldHairline),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_login_$idx")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(label, color = WarmCream, style = MaterialTheme.typography.labelLarge)
                                Text("$em  •  $pw", color = HeritageGold, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
