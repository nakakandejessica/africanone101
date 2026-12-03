package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.data.security.FormatUtils
import com.example.ui.components.*
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.*

@Composable
fun AdminDashboardScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel
) {
    val user = state.currentUser
    if (user == null || user.role != UserRole.ADMIN.name) {
        Column(
            modifier = Modifier.fillMaxSize().background(ObsidianBlack).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = CrimsonDispute, modifier = Modifier.size(52.dp))
            Spacer(Modifier.height(10.dp))
            Text("Admin Access Only", style = MaterialTheme.typography.headlineSmall, color = WarmCream)
            Text("Buyers and Sellers cannot access Admin Console.", style = MaterialTheme.typography.bodySmall, color = MutedSand)
        }
        return
    }

    val context = LocalContext.current
    val snap = state.snapshot
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Sellers", "Pricing & Fees", "Payouts", "Orders & Disputes", "Users & Reviews", "Logs & Export")

    // Pricing & Fees local state
    var productSearch by remember { mutableStateOf("") }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var newPriceInput by remember { mutableStateOf("") }
    var salePriceInput by remember { mutableStateOf("") }
    var priceReasonInput by remember { mutableStateOf("") }

    var bulkPercentInput by remember { mutableStateOf("10") }
    var bulkSectionFilter by remember { mutableStateOf<String?>(null) }
    var bulkSellerFilter by remember { mutableStateOf<Long?>(null) }

    val s = snap.settings
    var globalComm by remember(s) { mutableStateOf((s.globalCommissionRate * 100).toInt().toString()) }
    var shopComm by remember(s) { mutableStateOf((s.shopCommissionRate * 100).toInt().toString()) }
    var fabricsComm by remember(s) { mutableStateOf((s.fabricsCommissionRate * 100).toInt().toString()) }
    var craftsComm by remember(s) { mutableStateOf((s.craftsCommissionRate * 100).toInt().toString()) }
    var homeArtComm by remember(s) { mutableStateOf((s.homeArtCommissionRate * 100).toInt().toString()) }
    var trustedComm by remember(s) { mutableStateOf((s.trustedSellerCommissionRate * 100).toInt().toString()) }

    var bodaFee by remember(s) { mutableStateOf(s.bodaKampalaFeeUgx.toLong().toString()) }
    var upcountryFee by remember(s) { mutableStateOf(s.courierUpcountryFeeUgx.toLong().toString()) }
    var pickupFee by remember(s) { mutableStateOf(s.pickupPointFeeUgx.toLong().toString()) }
    var intlFee by remember(s) { mutableStateOf(s.internationalBaseFeeUgx.toLong().toString()) }
    var intlPerKg by remember(s) { mutableStateOf(s.internationalPerKgUgx.toLong().toString()) }
    var freeOver by remember(s) { mutableStateOf(s.freeDeliveryThresholdUgx.toLong().toString()) }

    var usdRate by remember(s) { mutableStateOf(s.usdRate.toString()) }
    var eurRate by remember(s) { mutableStateOf(s.eurRate.toString()) }
    var gbpRate by remember(s) { mutableStateOf(s.gbpRate.toString()) }
    var promoCode by remember(s) { mutableStateOf(s.activePromoCode) }
    var promoPercent by remember(s) { mutableStateOf(s.activePromoPercent.toInt().toString()) }

    var disputeResolutionNote by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Admin Control Tower",
                subtitle = "Verified Sellers: ${snap.sellerProfiles.count { it.status == SellerStatus.VERIFIED.name || it.status == SellerStatus.TRUSTED.name }} • Pending: ${snap.sellerProfiles.count { it.status == SellerStatus.PENDING.name }} • Orders: ${snap.orders.size}"
            )
        }

        item {
            ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = CharcoalSurface, contentColor = HeritageGold, edgePadding = 4.dp) {
                tabs.forEachIndexed { idx, t ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(t) },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> { // Sellers Approval & Highlights
                items(snap.sellerProfiles, key = { it.userId }) { sp ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                        border = BorderStroke(1.dp, if (sp.status == SellerStatus.PENDING.name) AmberPending else GoldHairline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sp.shopName, style = MaterialTheme.typography.titleMedium, color = WarmCream)
                                    Text("${sp.category} • ${sp.location} • MoMo ${sp.momoNumber}", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                                }
                                SellerVerificationBadge(status = sp.status)
                            }
                            if (sp.studentIdOrSchool.isNotBlank()) {
                                Text("Student/Guild: ${sp.studentIdOrSchool}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            }
                            Text("ID Ref: ${sp.idDocumentUri.ifBlank { "None" }}", style = MaterialTheme.typography.labelSmall, color = MutedSand)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                OutlinedButton(onClick = { viewModel.adminSetSellerStatus(sp.userId, SellerStatus.VERIFIED) }) {
                                    Text("Approve", color = EmeraldHeritage)
                                }
                                OutlinedButton(onClick = { viewModel.adminSetSellerStatus(sp.userId, SellerStatus.TRUSTED) }) {
                                    Text("Trusted", color = HeritageGold)
                                }
                                OutlinedButton(onClick = { viewModel.adminSetSellerStatus(sp.userId, SellerStatus.REJECTED) }) {
                                    Text("Reject", color = CrimsonDispute)
                                }
                                OutlinedButton(onClick = { viewModel.adminSetSellerStatus(sp.userId, SellerStatus.SUSPENDED) }) {
                                    Text("Suspend", color = CrimsonDispute)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = sp.isFeatured,
                                    onClick = { viewModel.adminToggleCreatorHighlight(sp.userId, !sp.isFeatured, sp.isDesignerOfMonth, sp.isNewCreatorSpotlight) },
                                    label = { Text("Feature Home") }
                                )
                                FilterChip(
                                    selected = sp.isDesignerOfMonth,
                                    onClick = { viewModel.adminToggleCreatorHighlight(sp.userId, sp.isFeatured, !sp.isDesignerOfMonth, sp.isNewCreatorSpotlight) },
                                    label = { Text("Designer of Month") }
                                )
                            }
                        }
                    }
                }
            }

            1 -> { // PRICING & FEES
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface), border = BorderStroke(1.2.dp, HeritageGold), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("SEARCH PRODUCT & EDIT PRICE (LOGS TO PRICE HISTORY)", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            OutlinedTextField(
                                value = productSearch,
                                onValueChange = { productSearch = it },
                                label = { Text("Search product title or category") },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = HeritageGold) },
                                modifier = Modifier.fillMaxWidth().testTag("admin_price_search")
                            )
                            val matched = snap.products.filter {
                                productSearch.isBlank() || it.title.contains(productSearch, true) || it.category.contains(productSearch, true)
                            }.take(6)
                            matched.forEach { prod ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(prod.title, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                        Text("${viewModel.formatPrice(prod.priceUgx)} • Featured: ${prod.isFeatured}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                    }
                                    TextButton(onClick = { viewModel.adminToggleProductFeatured(prod.id) }) {
                                        Text(if (prod.isFeatured) "Unfeature" else "Feature", color = HeritageGold)
                                    }
                                    GoldOutlineButton("Edit Price", onClick = {
                                        editingProduct = prod
                                        newPriceInput = prod.priceUgx.toLong().toString()
                                        salePriceInput = prod.salePriceUgx?.toLong()?.toString() ?: ""
                                        priceReasonInput = "Admin price adjustment"
                                    })
                                }
                            }
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), border = BorderStroke(1.dp, GoldHairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("BULK PRICE CHANGE BY % (CATEGORY OR SELLER)", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            OutlinedTextField(
                                value = bulkPercentInput,
                                onValueChange = { bulkPercentInput = it },
                                label = { Text("Percentage Change (e.g. 10 or -15)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                FilterChip(selected = bulkSectionFilter == null, onClick = { bulkSectionFilter = null }, label = { Text("All Sections") })
                                MarketplaceSection.entries.forEach { sec ->
                                    FilterChip(selected = bulkSectionFilter == sec.name, onClick = { bulkSectionFilter = sec.name }, label = { Text(sec.label) })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                FilterChip(selected = bulkSellerFilter == null, onClick = { bulkSellerFilter = null }, label = { Text("All Sellers") })
                                snap.sellerProfiles.forEach { sp ->
                                    FilterChip(selected = bulkSellerFilter == sp.userId, onClick = { bulkSellerFilter = sp.userId }, label = { Text(sp.shopName) })
                                }
                            }
                            GoldPrimaryButton(
                                text = "Apply Bulk % Price Update",
                                onClick = {
                                    viewModel.adminBulkPriceChange(bulkPercentInput.toDoubleOrNull() ?: 0.0, bulkSectionFilter, bulkSellerFilter)
                                },
                                modifier = Modifier.fillMaxWidth().testTag("admin_bulk_price_btn")
                            )
                        }
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface), border = BorderStroke(1.dp, GoldHairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("COMMISSION RATES (%), DELIVERY FEES (UGX), FX RATES & PROMO", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = globalComm, onValueChange = { globalComm = it }, label = { Text("Global %") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = shopComm, onValueChange = { shopComm = it }, label = { Text("Shop %") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = fabricsComm, onValueChange = { fabricsComm = it }, label = { Text("Fabrics %") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = craftsComm, onValueChange = { craftsComm = it }, label = { Text("Crafts %") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = homeArtComm, onValueChange = { homeArtComm = it }, label = { Text("Home&Art %") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = trustedComm, onValueChange = { trustedComm = it }, label = { Text("Trusted %") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = bodaFee, onValueChange = { bodaFee = it }, label = { Text("Kampala Boda") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = upcountryFee, onValueChange = { upcountryFee = it }, label = { Text("Upcountry") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = pickupFee, onValueChange = { pickupFee = it }, label = { Text("Pickup Hub") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = intlFee, onValueChange = { intlFee = it }, label = { Text("Intl Base") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = intlPerKg, onValueChange = { intlPerKg = it }, label = { Text("Intl /Kg") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = freeOver, onValueChange = { freeOver = it }, label = { Text("Free Local Delivery Over (UGX)") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = usdRate, onValueChange = { usdRate = it }, label = { Text("1 UGX->USD") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = eurRate, onValueChange = { eurRate = it }, label = { Text("1 UGX->EUR") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = gbpRate, onValueChange = { gbpRate = it }, label = { Text("1 UGX->GBP") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = promoCode, onValueChange = { promoCode = it }, label = { Text("Promo Code") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = promoPercent, onValueChange = { promoPercent = it }, label = { Text("Promo % Off") }, modifier = Modifier.weight(1f))
                            }
                            GoldPrimaryButton(
                                text = "Save Pricing & Platform Settings",
                                onClick = {
                                    viewModel.adminSaveSettings(
                                        s.copy(
                                            globalCommissionRate = (globalComm.toDoubleOrNull() ?: 12.0) / 100.0,
                                            shopCommissionRate = (shopComm.toDoubleOrNull() ?: 12.0) / 100.0,
                                            fabricsCommissionRate = (fabricsComm.toDoubleOrNull() ?: 10.0) / 100.0,
                                            craftsCommissionRate = (craftsComm.toDoubleOrNull() ?: 14.0) / 100.0,
                                            homeArtCommissionRate = (homeArtComm.toDoubleOrNull() ?: 13.0) / 100.0,
                                            trustedSellerCommissionRate = (trustedComm.toDoubleOrNull() ?: 8.0) / 100.0,
                                            bodaKampalaFeeUgx = bodaFee.toDoubleOrNull() ?: s.bodaKampalaFeeUgx,
                                            courierUpcountryFeeUgx = upcountryFee.toDoubleOrNull() ?: s.courierUpcountryFeeUgx,
                                            pickupPointFeeUgx = pickupFee.toDoubleOrNull() ?: s.pickupPointFeeUgx,
                                            internationalBaseFeeUgx = intlFee.toDoubleOrNull() ?: s.internationalBaseFeeUgx,
                                            internationalPerKgUgx = intlPerKg.toDoubleOrNull() ?: s.internationalPerKgUgx,
                                            freeDeliveryThresholdUgx = freeOver.toDoubleOrNull() ?: s.freeDeliveryThresholdUgx,
                                            usdRate = usdRate.toDoubleOrNull() ?: s.usdRate,
                                            eurRate = eurRate.toDoubleOrNull() ?: s.eurRate,
                                            gbpRate = gbpRate.toDoubleOrNull() ?: s.gbpRate,
                                            activePromoCode = promoCode.trim().uppercase(),
                                            activePromoPercent = promoPercent.toDoubleOrNull() ?: s.activePromoPercent
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("admin_save_settings_btn")
                            )
                        }
                    }
                }

                item { SectionHeader(title = "Price History Audit (${snap.priceHistory.size})") }
                items(snap.priceHistory, key = { it.id }) { ph ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(ph.productTitle, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                            Text("Old: ${viewModel.formatPrice(ph.oldPriceUgx)} -> New: ${viewModel.formatPrice(ph.newPriceUgx)}", style = MaterialTheme.typography.bodySmall, color = HeritageGold)
                            Text("By ${ph.changedByName} • ${FormatUtils.formatDate(ph.changedAt)} • ${ph.reason}", style = MaterialTheme.typography.labelSmall, color = MutedSand)
                        }
                    }
                }
            }

            2 -> { // MoMo / Airtel Payouts Disbursement
                item {
                    val payableTotal = snap.payouts.filter { it.status == PayoutStatus.PAYABLE.name }.sumOf { it.netPayableUgx }
                    val paidTotal = snap.payouts.filter { it.status == PayoutStatus.PAID_OUT.name }.sumOf { it.netPayableUgx }
                    Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface), border = BorderStroke(1.2.dp, HeritageGold), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("SELLER PAYOUT DISBURSEMENTS (TEST MODE)", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            Spacer(Modifier.height(4.dp))
                            Text("Ready to Disburse: ${viewModel.formatPrice(payableTotal)}", style = MaterialTheme.typography.titleMedium, color = EmeraldHeritage, fontWeight = FontWeight.Bold)
                            Text("Already Paid Out: ${viewModel.formatPrice(paidTotal)}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                        }
                    }
                }
                items(snap.payouts, key = { "adm_pay_${it.id}" }) { p ->
                    val seller = snap.sellerProfiles.firstOrNull { it.userId == p.sellerId }
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), border = BorderStroke(1.dp, GoldHairline), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${seller?.shopName ?: "Seller #${p.sellerId}"} • Order #${p.orderId}", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                Text(p.status, style = MaterialTheme.typography.labelSmall, color = HeritageGold)
                            }
                            Text("MoMo: ${p.momoNumber} • Net: ${viewModel.formatPrice(p.netPayableUgx)} (Fee ${(p.commissionRate * 100).toInt()}%)", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                            if (p.disbursementRef.isNotBlank()) {
                                Text("Ref: ${p.disbursementRef}", style = MaterialTheme.typography.labelSmall, color = EmeraldHeritage)
                            }
                            if (p.status == PayoutStatus.PAYABLE.name) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldPrimaryButton(
                                        text = "Pay MTN MoMo",
                                        onClick = { viewModel.adminDisbursePayout(p, "MTN_MOMO") },
                                        modifier = Modifier.weight(1f).testTag("disburse_momo_${p.id}")
                                    )
                                    GoldOutlineButton(
                                        text = "Pay Airtel Money",
                                        onClick = { viewModel.adminDisbursePayout(p, "AIRTEL_MONEY") },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            3 -> { // Orders & Disputes
                item { SectionHeader(title = "Disputes (${snap.disputes.size})") }
                if (snap.disputes.isEmpty()) {
                    item { Text("No disputes filed.", color = MutedSand) }
                } else {
                    items(snap.disputes, key = { it.id }) { d ->
                        Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), border = BorderStroke(1.dp, CrimsonDispute), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Dispute #${d.id} (Order #${d.orderId}) • ${d.status}", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                Text(d.reason, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                                if (d.status == DisputeStatus.OPEN.name) {
                                    OutlinedTextField(value = disputeResolutionNote, onValueChange = { disputeResolutionNote = it }, label = { Text("Resolution note") }, modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { viewModel.adminResolveDispute(d.id, true, disputeResolutionNote) }, modifier = Modifier.weight(1f)) {
                                            Text("Refund Buyer", color = CrimsonDispute)
                                        }
                                        GoldPrimaryButton("Release to Seller", onClick = { viewModel.adminResolveDispute(d.id, false, disputeResolutionNote) }, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                item { SectionHeader(title = "All Orders (${snap.orders.size})") }
                items(snap.orders, key = { it.id }) { ord ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Order #${ord.id} (Buyer #${ord.buyerId})", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                Text(ord.status, color = HeritageGold, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("Total: ${viewModel.formatPrice(ord.totalUgx)} • ${ord.shippingPartner.ifBlank { ord.deliveryOption }} • ${ord.trackingNumber}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                listOf(OrderStatus.IN_PROGRESS, OrderStatus.SHIPPED, OrderStatus.DELIVERED).forEach { st ->
                                    OutlinedButton(onClick = { viewModel.updateOrderStatus(ord.id, st) }) {
                                        Text(st.label, color = WarmCream)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            4 -> { // Users, Reviews & Reports
                item { SectionHeader(title = "Users (${snap.users.size})") }
                items(snap.users, key = { it.id }) { u ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${u.fullName} (${u.role})", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                Text("${u.email} • Active: ${u.isActive}", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                            }
                            if (u.id != user.id) {
                                TextButton(onClick = { viewModel.adminToggleUserActive(u.id) }) {
                                    Text(if (u.isActive) "Suspend" else "Activate", color = if (u.isActive) CrimsonDispute else EmeraldHeritage)
                                }
                            }
                        }
                    }
                }
                item { SectionHeader(title = "Reviews (${snap.reviews.size}) & Reports (${snap.reports.size})") }
                items(snap.reviews, key = { "adm_rev_${it.id}" }) { rev ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rev.buyerName} (${"★".repeat(rev.rating)})", color = HeritageGold, style = MaterialTheme.typography.labelLarge)
                                Text(rev.comment, color = WarmCream, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.adminDeleteReview(rev.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove review", tint = CrimsonDispute)
                            }
                        }
                    }
                }
                items(snap.reports, key = { "rep_${it.id}" }) { rep ->
                    Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface), border = BorderStroke(1.dp, AmberPending), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Report: ${rep.targetType} — ${rep.targetLabel}", color = AmberPending, style = MaterialTheme.typography.titleSmall)
                            Text(rep.reason, color = WarmCream, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            else -> { // Activity Log & Data Export
                item {
                    val jsonSummary = remember(snap) { viewModel.buildExportSummaryJson() }
                    Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface), border = BorderStroke(1.dp, HeritageGold), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("EXPORT MARKETPLACE DATA (JSON)", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            Text(jsonSummary, style = MaterialTheme.typography.labelSmall, color = MutedSand)
                            GoldPrimaryButton(
                                text = "Share / Export Marketplace Snapshot",
                                onClick = {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "African One 101 Export")
                                        putExtra(Intent.EXTRA_TEXT, jsonSummary)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Export African One 101 Data"))
                                },
                                leadingIcon = Icons.Filled.FileDownload,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                item { SectionHeader(title = "Admin Activity Log (${snap.adminLogs.size})") }
                items(snap.adminLogs, key = { it.id }) { log ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${log.action} • ${log.adminName}", style = MaterialTheme.typography.titleSmall, color = HeritageGold)
                            Text(log.details, style = MaterialTheme.typography.bodySmall, color = WarmCream)
                            Text(FormatUtils.formatDate(log.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSand)
                        }
                    }
                }
            }
        }
    }

    val targetProd = editingProduct
    if (targetProd != null) {
        AlertDialog(
            onDismissRequest = { editingProduct = null },
            containerColor = CharcoalSurface,
            title = { Text("Edit Price: ${targetProd.title}", color = WarmCream) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newPriceInput, onValueChange = { newPriceInput = it }, label = { Text("New Base Price (UGX)") })
                    OutlinedTextField(value = salePriceInput, onValueChange = { salePriceInput = it }, label = { Text("Sale Price (UGX, optional)") })
                    OutlinedTextField(value = priceReasonInput, onValueChange = { priceReasonInput = it }, label = { Text("Audit Reason") })
                }
            },
            confirmButton = {
                GoldPrimaryButton("Update Price", onClick = {
                    val np = newPriceInput.toDoubleOrNull() ?: targetProd.priceUgx
                    val sp = salePriceInput.toDoubleOrNull()
                    viewModel.adminUpdateProductPrice(targetProd.id, np, sp, priceReasonInput)
                    editingProduct = null
                })
            },
            dismissButton = { TextButton(onClick = { editingProduct = null }) { Text("Cancel", color = MutedSand) } }
        )
    }
}
