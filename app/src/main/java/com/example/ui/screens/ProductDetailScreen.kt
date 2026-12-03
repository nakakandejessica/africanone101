package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.data.security.FormatUtils
import com.example.ui.components.*
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ProductDetailScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    onOpenCreator: (Long) -> Unit,
    onOpenCompleteLook: () -> Unit,
    onRequireAuth: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snap = state.snapshot
    val product = snap.products.firstOrNull { it.id == state.selectedProductId }
    if (product == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            Text("Product not found.", color = WarmCream)
        }
        return
    }

    val images = snap.productImages.filter { it.productId == product.id }
    val seller = snap.sellerProfiles.firstOrNull { it.userId == product.sellerId }
    val sellerUser = snap.users.firstOrNull { it.id == product.sellerId }
    val fabricDetail = snap.fabricDetails.firstOrNull { it.productId == product.id }
    val reviews = snap.reviews.filter { it.productId == product.id }
    val effPrice = viewModel.effectivePrice(product)

    val sizesList = remember(product.sizes) {
        product.sizes.split(",").map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Standard") }
    }
    var selectedSize by remember(product.id) { mutableStateOf(sizesList.first()) }
    var quantity by remember(product.id) { mutableIntStateOf(fabricDetail?.minOrderUnits ?: 1) }
    var isSwatchSelected by remember(product.id) { mutableStateOf(false) }
    var customMeasurements by remember { mutableStateOf("") }

    var showMessageDialog by remember { mutableStateOf(false) }
    var messageBody by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewRating by remember { mutableIntStateOf(5) }
    var reviewComment by remember { mutableStateOf("") }
    var reviewPhotoUri by remember { mutableStateOf("") }

    val reviewPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = viewModel.resizePickedImage(uri, "review")
                if (saved != null) reviewPhotoUri = saved
            }
        }
    }

    val hasVerifiedOrderForProduct = remember(state.currentUser, snap.orders, snap.orderItems) {
        val uid = state.currentUser?.id ?: return@remember false
        val buyerOrderIds = snap.orders.filter {
            it.buyerId == uid && (it.status == OrderStatus.DELIVERED.name || it.status == OrderStatus.COMPLETED.name || it.status == OrderStatus.PAID.name)
        }.map { it.id }.toSet()
        snap.orderItems.any { it.orderId in buyerOrderIds && it.productId == product.id }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("product_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = HeritageGold)
                }
                Text(product.section, style = MaterialTheme.typography.titleMedium, color = HeritageGold)
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = {
                        if (state.currentUser == null) onRequireAuth()
                        else showReportDialog = true
                    },
                    modifier = Modifier.testTag("report_listing_btn")
                ) {
                    Icon(Icons.Filled.Flag, contentDescription = "Report listing", tint = MutedSand)
                }
            }
        }

        // Gallery
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val gallery = images.ifEmpty {
                    listOf(ProductImageEntity(productId = product.id, imageUri = "", drawableKey = "hero"))
                }
                items(gallery) { img ->
                    ProductVisual(
                        imageUri = img.imageUri,
                        drawableKey = img.drawableKey,
                        contentDescription = product.title,
                        modifier = Modifier
                            .width(300.dp)
                            .height(230.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, HeritageGold.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                    )
                }
            }
        }

        // Core Title & Price
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = ElevatedCard, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, GoldHairline)) {
                        Text(product.category, color = ChampagneGold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    Surface(color = ElevatedCard, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, GoldHairline)) {
                        Text(product.occasion, color = WarmCream, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    if (product.isMadeToOrder) {
                        Surface(color = RoyalIndigo, shape = RoundedCornerShape(50)) {
                            Text("Made-to-Order • ${product.turnaroundDays}d", color = WarmCream, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(product.title, style = MaterialTheme.typography.headlineMedium, color = WarmCream)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val displayedPrice = if (isSwatchSelected && fabricDetail != null) fabricDetail.swatchPriceUgx else effPrice
                    Text(
                        text = viewModel.formatPrice(displayedPrice),
                        style = MaterialTheme.typography.headlineSmall,
                        color = HeritageGold,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isSwatchSelected && effPrice < product.priceUgx) {
                        Text(
                            text = viewModel.formatPrice(product.priceUgx),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSand,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(product.description, style = MaterialTheme.typography.bodyLarge, color = MutedSand)
                Spacer(Modifier.height(8.dp))
                Text("Material: ${product.material} • Stock: ${if (product.isMadeToOrder) "Made to Order" else "${product.stock} left"} • ${product.location}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
            }
        }

        // Fabric Unit & Swatch Options
        if (fabricDetail != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, EmeraldHeritage),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("FABRIC SPECIFICATIONS", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                        Spacer(Modifier.height(4.dp))
                        Text("Unit: ${FabricUnitType.entries.firstOrNull { it.name == fabricDetail.unitType }?.label ?: fabricDetail.unitType} • Min Order: ${fabricDetail.minOrderUnits}", color = WarmCream, style = MaterialTheme.typography.bodyMedium)
                        Text("Origin: ${fabricDetail.printOrigin} • Width: ${fabricDetail.widthInches}\"", color = MutedSand, style = MaterialTheme.typography.bodySmall)
                        if (fabricDetail.swatchAvailable) {
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FilterChip(
                                    selected = isSwatchSelected,
                                    onClick = {
                                        isSwatchSelected = !isSwatchSelected
                                        quantity = if (isSwatchSelected) 1 else fabricDetail.minOrderUnits
                                    },
                                    label = { Text("Order Fabric Swatch (${viewModel.formatPrice(fabricDetail.swatchPriceUgx)})") },
                                    modifier = Modifier.testTag("fabric_swatch_toggle")
                                )
                            }
                        }
                    }
                }
            }
        }

        // Size & Quantity Selector
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Select Size / Unit", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sizesList.forEach { sz ->
                        FilterChip(
                            selected = selectedSize == sz,
                            onClick = { selectedSize = sz },
                            label = { Text(sz) }
                        )
                    }
                }
                if (selectedSize.equals("Custom", true) || product.isMadeToOrder) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customMeasurements,
                        onValueChange = { customMeasurements = it },
                        label = { Text("Tape Measure Notes (Bust/Chest, Waist, Hip, Length)") },
                        leadingIcon = { Icon(Icons.Filled.Straighten, contentDescription = null, tint = HeritageGold) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Quantity:", style = MaterialTheme.typography.titleSmall, color = WarmCream)
                    OutlinedIconButton(
                        onClick = {
                            val minQ = if (isSwatchSelected) 1 else (fabricDetail?.minOrderUnits ?: 1)
                            if (quantity > minQ) quantity--
                        }
                    ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity", tint = HeritageGold) }
                    Text(quantity.toString(), style = MaterialTheme.typography.titleMedium, color = HeritageGold)
                    OutlinedIconButton(onClick = { quantity++ }) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity", tint = HeritageGold)
                    }
                }
                Spacer(Modifier.height(12.dp))
                GoldPrimaryButton(
                    text = if (isSwatchSelected) "Add Swatch to Cart" else "Add to Cart",
                    onClick = {
                        if (state.currentUser == null) onRequireAuth()
                        else viewModel.addToCart(product, quantity, selectedSize, isSwatchSelected, customMeasurements)
                    },
                    leadingIcon = Icons.Filled.AddShoppingCart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_to_cart_btn")
                )
                if (product.completeLookGroup.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    GoldOutlineButton(
                        text = "View Complete the Look Bundle",
                        onClick = onOpenCompleteLook,
                        leadingIcon = Icons.Filled.AutoAwesome,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Meet the Maker & Meaning of the Print + WhatsApp & Message
        if (seller != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("MEET THE MAKER", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(seller.shopName, style = MaterialTheme.typography.titleMedium, color = WarmCream)
                                Text("${seller.location} • ${seller.category}", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                            }
                            SellerVerificationBadge(status = seller.status)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(seller.bio, style = MaterialTheme.typography.bodySmall, color = WarmCream)
                        if (seller.printMeaning.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Surface(color = ElevatedCard, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Meaning of the print: ${seller.printMeaning}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampagneGold,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            GoldOutlineButton(
                                text = "Creator Page",
                                onClick = { onOpenCreator(seller.userId) },
                                modifier = Modifier.weight(1f)
                            )
                            GoldOutlineButton(
                                text = "Message",
                                onClick = {
                                    if (state.currentUser == null) onRequireAuth()
                                    else showMessageDialog = true
                                },
                                leadingIcon = Icons.Filled.Chat,
                                modifier = Modifier.weight(1f).testTag("message_seller_btn")
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val phone = (sellerUser?.phone ?: seller.momoNumber).filter { it.isDigit() }
                                val msg = Uri.encode("Hello ${seller.shopName}, I found '${product.title}' on African One 101 and would like to order / ask a question.")
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$phone?text=$msg"))
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    viewModel.postMessage("WhatsApp inquiry prepared for ${seller.shopName} (${seller.momoNumber}).")
                                }
                                if (state.currentUser != null) {
                                    viewModel.sendMessage(
                                        receiverId = seller.userId,
                                        productId = product.id,
                                        body = "WhatsApp inquiry: ${product.title}",
                                        channel = "WHATSAPP_LOG"
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldHeritage, contentColor = WarmCream),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("whatsapp_seller_btn")
                        ) {
                            Icon(Icons.Filled.PhoneInTalk, contentDescription = "WhatsApp")
                            Spacer(Modifier.width(8.dp))
                            Text("Order / Ask the Seller on WhatsApp", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Verified Buyer Reviews
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Verified Buyer Reviews (${reviews.size})",
                    actionLabel = if (hasVerifiedOrderForProduct) "Write Review" else null,
                    onAction = if (hasVerifiedOrderForProduct) ({ showReviewDialog = true }) else null
                )
                Spacer(Modifier.height(8.dp))
                if (reviews.isEmpty()) {
                    Text("No reviews yet. Verified buyers can post photo reviews after purchase.", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                } else {
                    reviews.forEach { rev ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(rev.buyerName, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                    Text("${"★".repeat(rev.rating)} • Verified", style = MaterialTheme.typography.labelSmall, color = HeritageGold)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                                if (rev.photoUri.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    AsyncImage(
                                        model = rev.photoUri,
                                        contentDescription = "Review photo",
                                        modifier = Modifier.size(84.dp).clip(RoundedCornerShape(8.dp))
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(FormatUtils.formatShortDate(rev.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedSand)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMessageDialog && seller != null) {
        AlertDialog(
            onDismissRequest = { showMessageDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Message ${seller.shopName}", color = WarmCream) },
            text = {
                OutlinedTextField(
                    value = messageBody,
                    onValueChange = { messageBody = it },
                    label = { Text("Ask about sizing, fabric, or delivery") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                GoldPrimaryButton("Send", onClick = {
                    viewModel.sendMessage(seller.userId, product.id, messageBody)
                    messageBody = ""
                    showMessageDialog = false
                })
            },
            dismissButton = {
                TextButton(onClick = { showMessageDialog = false }) { Text("Cancel", color = MutedSand) }
            }
        )
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Report Listing", color = WarmCream) },
            text = {
                OutlinedTextField(
                    value = reportReason,
                    onValueChange = { reportReason = it },
                    label = { Text("Reason (counterfeit, misleading, offensive)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                GoldPrimaryButton("Submit Report", onClick = {
                    viewModel.submitReport("PRODUCT", product.id, product.title, reportReason)
                    reportReason = ""
                    showReportDialog = false
                })
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel", color = MutedSand) }
            }
        )
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            containerColor = CharcoalSurface,
            title = { Text("Write Verified Review", color = WarmCream) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { reviewRating = star }) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= reviewRating) HeritageGold else SubtleSurface
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = { reviewComment = it },
                        label = { Text("Your review") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldOutlineButton(
                        text = if (reviewPhotoUri.isBlank()) "Attach Photo (Optional)" else "Photo Attached ✓",
                        onClick = {
                            reviewPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                GoldPrimaryButton("Post Review", onClick = {
                    viewModel.addReview(product.id, reviewRating, reviewComment, reviewPhotoUri)
                    reviewComment = ""
                    reviewPhotoUri = ""
                    showReviewDialog = false
                })
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("Cancel", color = MutedSand) }
            }
        )
    }
}
