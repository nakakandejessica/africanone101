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
fun BuyerAccountScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onRequireAuth: () -> Unit,
    onOpenProduct: (Long) -> Unit,
    onOpenCustom: () -> Unit,
    onOpenSellerDashboard: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onApplySeller: () -> Unit
) {
    val user = state.currentUser
    if (user == null) {
        Column(
            modifier = Modifier.fillMaxSize().background(ObsidianBlack).padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(12.dp))
            Text("Your African One 101 Account", style = MaterialTheme.typography.headlineSmall, color = WarmCream)
            Spacer(Modifier.height(8.dp))
            Text("Sign in to view orders, saved items, addresses, custom quotes, and reviews.", style = MaterialTheme.typography.bodySmall, color = MutedSand)
            Spacer(Modifier.height(16.dp))
            GoldPrimaryButton("Sign In / Sign Up", onClick = onRequireAuth, modifier = Modifier.fillMaxWidth().testTag("account_signin_btn"))
        }
        return
    }

    val snap = state.snapshot
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Orders", "Saved", "Addresses", "Custom & Reviews", "Alerts")

    val myOrders = snap.orders.filter { it.buyerId == user.id }
    val mySaved = snap.savedItems.filter { it.buyerId == user.id }
    val myAddresses = snap.addresses.filter { it.buyerId == user.id }
    val myCustomReqs = snap.customRequests.filter { it.buyerId == user.id }
    val myReviews = snap.reviews.filter { it.buyerId == user.id }
    val myNotifications = snap.notifications.filter { it.userId == user.id }

    var disputeOrderId by remember { mutableStateOf<Long?>(null) }
    var disputeReason by remember { mutableStateOf("") }

    var newAddrLabel by remember { mutableStateOf("") }
    var newAddrFull by remember { mutableStateOf("") }
    var newAddrCity by remember { mutableStateOf("Kampala") }
    var newAddrCountry by remember { mutableStateOf("Uganda") }
    var newAddrPhone by remember { mutableStateOf(user.phone) }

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
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, style = MaterialTheme.typography.titleLarge, color = WarmCream)
                            Text("${user.email} • ${user.role}", style = MaterialTheme.typography.bodySmall, color = HeritageGold)
                        }
                        TextButton(onClick = { viewModel.logout() }, modifier = Modifier.testTag("logout_btn")) {
                            Text("Sign Out", color = CrimsonDispute)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (user.role == UserRole.SELLER.name) {
                            GoldPrimaryButton("Open Seller Studio", onClick = onOpenSellerDashboard, modifier = Modifier.weight(1f))
                        } else if (user.role == UserRole.ADMIN.name) {
                            GoldPrimaryButton("Open Admin Console", onClick = onOpenAdminDashboard, modifier = Modifier.weight(1f))
                        } else {
                            GoldOutlineButton("Become a Seller", onClick = onApplySeller, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = CharcoalSurface,
                contentColor = HeritageGold,
                edgePadding = 4.dp
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = {
                            selectedTab = idx
                            if (idx == 4) viewModel.markNotificationsRead()
                        },
                        text = { Text(label, color = if (selectedTab == idx) HeritageGold else MutedSand) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> { // Orders
                if (myOrders.isEmpty()) {
                    item { Text("No orders placed yet.", color = MutedSand) }
                } else {
                    items(myOrders, key = { it.id }) { order ->
                        val itemsForOrder = snap.orderItems.filter { it.orderId == order.id }
                        val payment = snap.payments.firstOrNull { it.orderId == order.id }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                            border = BorderStroke(1.dp, GoldHairline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Order #${order.id}", style = MaterialTheme.typography.titleMedium, color = WarmCream)
                                    Surface(color = CharcoalSurface, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, HeritageGold)) {
                                        Text(order.status, color = HeritageGold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                    }
                                }
                                itemsForOrder.forEach { oi ->
                                    Text("• ${oi.productTitle} x${oi.quantity} (${oi.selectedSize})", style = MaterialTheme.typography.bodySmall, color = WarmCream)
                                }
                                Text("Total: ${viewModel.formatPrice(order.totalUgx)} • Paid: ${viewModel.formatPrice(order.depositPaidUgx)}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                                if (order.balanceDueUgx > 0) {
                                    Text("Balance Due After Fit: ${viewModel.formatPrice(order.balanceDueUgx)}", style = MaterialTheme.typography.bodySmall, color = KitengeOrange)
                                }
                                if (order.shippingPartner.isNotBlank()) {
                                    Text("Carrier: ${order.shippingPartner} • Tracking: ${order.trackingNumber}", style = MaterialTheme.typography.labelSmall, color = HeritageGold)
                                }
                                if (payment != null) {
                                    Text("Payment: ${payment.method} (${payment.status}) • Ref ${payment.reference}", style = MaterialTheme.typography.labelSmall, color = MutedSand)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (order.balanceDueUgx > 0) {
                                        GoldPrimaryButton(
                                            text = "Confirm Fit & Pay Balance",
                                            onClick = { viewModel.confirmFitAndPayBalance(order.id, PaymentMethod.MTN_MOMO) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else if (order.status == OrderStatus.DELIVERED.name || order.status == OrderStatus.SHIPPED.name || order.status == OrderStatus.PAID.name) {
                                        GoldPrimaryButton(
                                            text = "Confirm Delivery",
                                            onClick = { viewModel.buyerConfirmDelivery(order.id) },
                                            modifier = Modifier.weight(1f).testTag("confirm_delivery_${order.id}")
                                        )
                                    }
                                    if (order.status != OrderStatus.COMPLETED.name && order.status != OrderStatus.DISPUTED.name) {
                                        OutlinedButton(
                                            onClick = { disputeOrderId = order.id },
                                            border = BorderStroke(1.dp, CrimsonDispute),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Dispute", color = CrimsonDispute)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> { // Saved Items
                if (mySaved.isEmpty()) {
                    item { Text("No saved items yet. Tap the heart on any piece.", color = MutedSand) }
                } else {
                    items(mySaved, key = { it.id }) { s ->
                        val prod = snap.products.firstOrNull { it.id == s.productId }
                        if (prod != null) {
                            val img = snap.productImages.firstOrNull { it.productId == prod.id }
                            val seller = snap.sellerProfiles.firstOrNull { it.userId == prod.sellerId }
                            val eff = viewModel.effectivePrice(prod)
                            ProductCard(
                                product = prod,
                                image = img,
                                seller = seller,
                                formattedPrice = viewModel.formatPrice(eff),
                                formattedOriginalPrice = null,
                                isSaved = true,
                                onToggleSave = { viewModel.toggleSavedItem(prod.id) },
                                onClick = { onOpenProduct(prod.id) }
                            )
                        }
                    }
                }
            }
            2 -> { // Addresses
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = CharcoalSurface), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("ADD DELIVERY ADDRESS", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            OutlinedTextField(value = newAddrLabel, onValueChange = { newAddrLabel = it }, label = { Text("Label (e.g. Kampala Office)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = newAddrFull, onValueChange = { newAddrFull = it }, label = { Text("Street / Plot / Estate") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = newAddrCity, onValueChange = { newAddrCity = it }, label = { Text("City") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = newAddrCountry, onValueChange = { newAddrCountry = it }, label = { Text("Country") }, modifier = Modifier.weight(1f))
                            }
                            OutlinedTextField(value = newAddrPhone, onValueChange = { newAddrPhone = it }, label = { Text("Contact Phone") }, modifier = Modifier.fillMaxWidth())
                            GoldPrimaryButton("Save Address", onClick = {
                                viewModel.addAddress(newAddrLabel, newAddrFull, newAddrCity, newAddrCountry, newAddrPhone)
                                newAddrLabel = ""; newAddrFull = ""
                            }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                items(myAddresses, key = { it.id }) { addr ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(addr.label, style = MaterialTheme.typography.titleSmall, color = HeritageGold)
                                Text("${addr.fullAddress}, ${addr.city}, ${addr.country}", style = MaterialTheme.typography.bodySmall, color = WarmCream)
                                Text(addr.phone, style = MaterialTheme.typography.labelSmall, color = MutedSand)
                            }
                            IconButton(onClick = { viewModel.deleteAddress(addr.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete address", tint = CrimsonDispute)
                            }
                        }
                    }
                }
            }
            3 -> { // Custom Requests & Reviews
                item {
                    SectionHeader(title = "My Custom Requests (${myCustomReqs.size})", actionLabel = "Open Custom", onAction = onOpenCustom)
                }
                items(myCustomReqs, key = { "cr_${it.id}" }) { req ->
                    val qCount = snap.quotes.count { it.requestId == req.id }
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(req.title, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                            Text("${req.status} • $qCount quote(s) • Budget ${viewModel.formatPrice(req.budgetUgx)}", style = MaterialTheme.typography.bodySmall, color = HeritageGold)
                        }
                    }
                }
                item {
                    SectionHeader(title = "My Verified Reviews (${myReviews.size})")
                }
                items(myReviews, key = { "rev_${it.id}" }) { rev ->
                    Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${"★".repeat(rev.rating)} • ${FormatUtils.formatShortDate(rev.createdAt)}", color = HeritageGold, style = MaterialTheme.typography.labelSmall)
                            Text(rev.comment, color = WarmCream, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            else -> { // Notifications
                if (myNotifications.isEmpty()) {
                    item { Text("No notifications yet.", color = MutedSand) }
                } else {
                    items(myNotifications, key = { it.id }) { note ->
                        Card(colors = CardDefaults.cardColors(containerColor = ElevatedCard), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(note.title, style = MaterialTheme.typography.titleSmall, color = HeritageGold)
                                    Text(note.channel, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                }
                                Text(note.body, style = MaterialTheme.typography.bodySmall, color = WarmCream)
                                Text(FormatUtils.formatDate(note.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSand)
                            }
                        }
                    }
                }
            }
        }
    }

    if (disputeOrderId != null) {
        AlertDialog(
            onDismissRequest = { disputeOrderId = null },
            containerColor = CharcoalSurface,
            title = { Text("Open Order Dispute", color = WarmCream) },
            text = {
                OutlinedTextField(
                    value = disputeReason,
                    onValueChange = { disputeReason = it },
                    label = { Text("Describe the issue (Admin will mediate escrow)") },
                    minLines = 3
                )
            },
            confirmButton = {
                GoldPrimaryButton("Submit Dispute", onClick = {
                    val oid = disputeOrderId ?: return@GoldPrimaryButton
                    viewModel.openDispute(oid, disputeReason)
                    disputeReason = ""; disputeOrderId = null
                })
            },
            dismissButton = { TextButton(onClick = { disputeOrderId = null }) { Text("Cancel", color = MutedSand) } }
        )
    }
}
