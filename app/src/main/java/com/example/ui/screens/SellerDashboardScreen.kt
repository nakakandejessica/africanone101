package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.data.security.FormatUtils
import com.example.ui.components.*
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SellerDashboardScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onApplySeller: () -> Unit
) {
    val user = state.currentUser
    if (user == null || (user.role != UserRole.SELLER.name && user.role != UserRole.ADMIN.name)) {
        Column(
            modifier = Modifier.fillMaxSize().background(ObsidianBlack).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = CrimsonDispute, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(10.dp))
            Text("Seller Studio Access Restricted", style = MaterialTheme.typography.headlineSmall, color = WarmCream)
            Text("Only Seller accounts can access Seller Studio.", style = MaterialTheme.typography.bodySmall, color = MutedSand)
            Spacer(Modifier.height(14.dp))
            GoldPrimaryButton("Apply to Sell With Us", onClick = onApplySeller)
        }
        return
    }

    val snap = state.snapshot
    val profile = snap.sellerProfiles.firstOrNull { it.userId == user.id }
    val isVerifiedOrTrusted = profile != null &&
        (profile.status == SellerStatus.VERIFIED.name || profile.status == SellerStatus.TRUSTED.name)

    val myProducts = snap.products.filter { it.sellerId == user.id }
    val myOrderIds = snap.orderItems.filter { it.sellerId == user.id }.map { it.orderId }.toSet()
    val myOrders = snap.orders.filter { it.id in myOrderIds }
    val myPayouts = snap.payouts.filter { it.sellerId == user.id }
    val openRequests = snap.customRequests.filter { it.status == CustomRequestStatus.OPEN.name || it.status == CustomRequestStatus.QUOTED.name }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("My Listings", "Orders", "Custom Quotes", "Earnings")

    var showListingEditor by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }

    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var section by remember { mutableStateOf(MarketplaceSection.SHOP) }
    var category by remember { mutableStateOf("Women") }
    var occasion by remember { mutableStateOf("Introductions") }
    var priceUgx by remember { mutableStateOf("") }
    var sizes by remember { mutableStateOf("S,M,L,XL,Custom") }
    var material by remember { mutableStateOf("100% Cotton Kitenge") }
    var stock by remember { mutableStateOf("5") }
    var isMadeToOrder by remember { mutableStateOf(true) }
    var turnaroundDays by remember { mutableStateOf("5") }
    val uploadedUris = remember { mutableStateListOf<String>() }

    var fabricUnitType by remember { mutableStateOf(FabricUnitType.YARD) }
    var fabricMinOrder by remember { mutableStateOf("2") }
    var swatchAvail by remember { mutableStateOf(true) }
    var swatchPrice by remember { mutableStateOf("4000") }
    var printOrigin by remember { mutableStateOf("Kampala, Uganda") }

    val scope = rememberCoroutineScope()
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(4)) { uris ->
        scope.launch {
            uris.forEach { u -> viewModel.resizePickedImage(u, "listing")?.let { uploadedUris.add(it) } }
        }
    }

    var quoteReqId by remember { mutableStateOf<Long?>(null) }
    var quotePrice by remember { mutableStateOf("") }
    var quoteDays by remember { mutableStateOf("7") }
    var quoteNotes by remember { mutableStateOf("") }

    fun loadEditorFor(prod: ProductEntity?) {
        editingProduct = prod
        if (prod == null) {
            title = ""; desc = ""; section = MarketplaceSection.SHOP; category = "Women"
            occasion = "Introductions"; priceUgx = ""; sizes = "S,M,L,XL,Custom"
            material = "100% Cotton Kitenge"; stock = "5"; isMadeToOrder = true; turnaroundDays = "5"
            uploadedUris.clear()
        } else {
            title = prod.title; desc = prod.description
            section = MarketplaceSection.entries.firstOrNull { it.name == prod.section } ?: MarketplaceSection.SHOP
            category = prod.category; occasion = prod.occasion; priceUgx = prod.priceUgx.toLong().toString()
            sizes = prod.sizes; material = prod.material; stock = prod.stock.toString()
            isMadeToOrder = prod.isMadeToOrder; turnaroundDays = prod.turnaroundDays.toString()
            uploadedUris.clear()
            val fab = snap.fabricDetails.firstOrNull { it.productId == prod.id }
            if (fab != null) {
                fabricUnitType = FabricUnitType.entries.firstOrNull { it.name == fab.unitType } ?: FabricUnitType.YARD
                fabricMinOrder = fab.minOrderUnits.toString()
                swatchAvail = fab.swatchAvailable
                swatchPrice = fab.swatchPriceUgx.toLong().toString()
                printOrigin = fab.printOrigin
            }
        }
        showListingEditor = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.2.dp, HeritageGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.shopName ?: user.fullName, style = MaterialTheme.typography.titleLarge, color = WarmCream)
                            Text("${profile?.category ?: "Seller"} • ${profile?.location ?: "Kampala"}", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                        }
                        if (profile != null) SellerVerificationBadge(status = profile.status)
                    }
                    if (!isVerifiedOrTrusted) {
                        Surface(color = ElevatedCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, AmberPending), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Verification Required: Only Verified or Trusted sellers can publish listings. Current status: ${profile?.status ?: "N/A"}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberPending,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        GoldPrimaryButton(
                            text = "Add New Listing",
                            onClick = { loadEditorFor(null) },
                            leadingIcon = Icons.Filled.Add,
                            modifier = Modifier.fillMaxWidth().testTag("seller_add_listing_btn")
                        )
                    }
                }
            }
        }

        item {
            ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = CharcoalSurface, contentColor = HeritageGold, edgePadding = 4.dp) {
                tabs.forEachIndexed { idx, t ->
                    Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(t) })
                }
            }
        }

        if (showListingEditor && isVerifiedOrTrusted) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (editingProduct == null) "CREATE LISTING" else "EDIT LISTING", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MarketplaceSection.entries.forEach { sec ->
                                FilterChip(selected = section == sec, onClick = { section = sec }, label = { Text(sec.label) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = occasion, onValueChange = { occasion = it }, label = { Text("Occasion") }, modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = priceUgx, onValueChange = { priceUgx = it }, label = { Text("Price (UGX)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Stock") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(value = sizes, onValueChange = { sizes = it }, label = { Text("Sizes / Units") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = material, onValueChange = { material = it }, label = { Text("Fabric / Material") }, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = isMadeToOrder, onCheckedChange = { isMadeToOrder = it })
                            Text("Made-to-Order (50% deposit eligible)", color = WarmCream, style = MaterialTheme.typography.bodySmall)
                        }
                        OutlinedTextField(value = turnaroundDays, onValueChange = { turnaroundDays = it }, label = { Text("Turnaround Days") }, modifier = Modifier.fillMaxWidth())

                        if (section == MarketplaceSection.FABRICS) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FabricUnitType.entries.forEach { ut ->
                                    FilterChip(selected = fabricUnitType == ut, onClick = { fabricUnitType = ut }, label = { Text(ut.label) })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = fabricMinOrder, onValueChange = { fabricMinOrder = it }, label = { Text("Min Order") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = swatchPrice, onValueChange = { swatchPrice = it }, label = { Text("Swatch UGX") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = printOrigin, onValueChange = { printOrigin = it }, label = { Text("Print Origin") }, modifier = Modifier.fillMaxWidth())
                        }

                        GoldOutlineButton(
                            text = "Pick Photos (Auto-Resized) (${uploadedUris.size})",
                            onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            leadingIcon = Icons.Filled.PhotoLibrary,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { showListingEditor = false }, modifier = Modifier.weight(1f)) { Text("Cancel", color = MutedSand) }
                            GoldPrimaryButton("Save Listing", onClick = {
                                viewModel.saveSellerProduct(
                                    editingProduct?.id, title, desc, section, category, occasion,
                                    priceUgx.toDoubleOrNull() ?: 0.0, sizes, material,
                                    stock.toIntOrNull() ?: 1, isMadeToOrder, turnaroundDays.toIntOrNull() ?: 3,
                                    uploadedUris.toList(),
                                    if (section == MarketplaceSection.FABRICS) fabricUnitType else null,
                                    fabricMinOrder.toIntOrNull() ?: 1, swatchAvail,
                                    swatchPrice.toDoubleOrNull() ?: 4000.0, printOrigin
                                ) { showListingEditor = false }
                            }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                items(myProducts, key = { it.id }) { p ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.title, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                Text("${p.section} • ${p.category} • ${viewModel.formatPrice(viewModel.effectivePrice(p))}", style = MaterialTheme.typography.bodySmall, color = HeritageGold)
                                Text("Stock: ${p.stock} • Active: ${p.isActive}", style = MaterialTheme.typography.labelSmall, color = MutedSand)
                            }
                            IconButton(onClick = { if (isVerifiedOrTrusted) loadEditorFor(p) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit listing", tint = HeritageGold)
                            }
                        }
                    }
                }
            }
            1 -> {
                if (myOrders.isEmpty()) {
                    item { Text("No orders for your shop yet.", color = MutedSand) }
                } else {
                    items(myOrders, key = { it.id }) { order ->
                        val items = snap.orderItems.filter { it.orderId == order.id && it.sellerId == user.id }
                        Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Order #${order.id}", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                    Text(order.status, style = MaterialTheme.typography.labelSmall, color = HeritageGold)
                                }
                                items.forEach { Text("• ${it.productTitle} x${it.quantity} (${it.selectedSize})", color = MutedSand, style = MaterialTheme.typography.bodySmall) }
                                Text("Deliver to: ${order.deliveryAddress}", color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (order.status == OrderStatus.PAID.name) {
                                        GoldOutlineButton("In Progress", onClick = { viewModel.updateOrderStatus(order.id, OrderStatus.IN_PROGRESS) }, modifier = Modifier.weight(1f))
                                    }
                                    if (order.status == OrderStatus.PAID.name || order.status == OrderStatus.IN_PROGRESS.name) {
                                        GoldOutlineButton("Mark Shipped", onClick = { viewModel.updateOrderStatus(order.id, OrderStatus.SHIPPED) }, modifier = Modifier.weight(1f))
                                    }
                                    if (order.status == OrderStatus.SHIPPED.name) {
                                        GoldPrimaryButton("Mark Delivered", onClick = { viewModel.updateOrderStatus(order.id, OrderStatus.DELIVERED) }, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                items(openRequests, key = { it.id }) { req ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(req.title, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                            Text("Budget: ${viewModel.formatPrice(req.budgetUgx)} • Measurements: ${req.measurements}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                            if (isVerifiedOrTrusted) {
                                GoldOutlineButton("Send Quote", onClick = { quoteReqId = req.id }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
            else -> {
                val payableSum = myPayouts.filter { it.status == PayoutStatus.PAYABLE.name || it.status == PayoutStatus.PAID_OUT.name }.sumOf { it.netPayableUgx }
                val pendingSum = myPayouts.filter { it.status == PayoutStatus.PENDING_DELIVERY.name }.sumOf { it.netPayableUgx }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface), border = BorderStroke(1.dp, HeritageGold), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("PAYOUT SUMMARY (MoMo: ${profile?.momoNumber ?: ""})", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            Spacer(Modifier.height(6.dp))
                            Text("Payable Now (Net of Commission): ${viewModel.formatPrice(payableSum)}", style = MaterialTheme.typography.titleMedium, color = EmeraldHeritage, fontWeight = FontWeight.Bold)
                            Text("Held in Escrow (Pending Buyer Delivery): ${viewModel.formatPrice(pendingSum)}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                        }
                    }
                }
                items(myPayouts, key = { it.id }) { p ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Order #${p.orderId}", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                Text(p.status, style = MaterialTheme.typography.labelSmall, color = HeritageGold)
                            }
                            Text("Gross: ${viewModel.formatPrice(p.grossAmountUgx)} • Fee (${(p.commissionRate * 100).toInt()}%): -${viewModel.formatPrice(p.commissionAmountUgx)}", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                            Text("Net Payable: ${viewModel.formatPrice(p.netPayableUgx)} • ${FormatUtils.formatShortDate(p.createdAt)}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                        }
                    }
                }
            }
        }
    }

    if (quoteReqId != null) {
        AlertDialog(
            onDismissRequest = { quoteReqId = null },
            containerColor = CharcoalSurface,
            title = { Text("Quote Custom Request", color = WarmCream) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = quotePrice, onValueChange = { quotePrice = it }, label = { Text("Price (UGX)") })
                    OutlinedTextField(value = quoteDays, onValueChange = { quoteDays = it }, label = { Text("Turnaround Days") })
                    OutlinedTextField(value = quoteNotes, onValueChange = { quoteNotes = it }, label = { Text("Quote details") })
                }
            },
            confirmButton = {
                GoldPrimaryButton("Send Quote", onClick = {
                    val rid = quoteReqId ?: return@GoldPrimaryButton
                    viewModel.submitQuote(rid, quotePrice.toDoubleOrNull() ?: 0.0, quoteDays.toIntOrNull() ?: 7, quoteNotes) {
                        quotePrice = ""; quoteNotes = ""; quoteReqId = null
                    }
                })
            },
            dismissButton = { TextButton(onClick = { quoteReqId = null }) { Text("Cancel", color = MutedSand) } }
        )
    }
}
