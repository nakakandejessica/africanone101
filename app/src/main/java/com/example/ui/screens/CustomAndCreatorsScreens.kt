package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun CustomRequestsScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onRequireAuth: () -> Unit
) {
    val snap = state.snapshot
    val scope = rememberCoroutineScope()
    val currentUser = state.currentUser
    val sellerProfile = currentUser?.let { u -> snap.sellerProfiles.firstOrNull { it.userId == u.id } }
    val canQuote = currentUser?.role == UserRole.ADMIN.name ||
        (currentUser?.role == UserRole.SELLER.name &&
            (sellerProfile?.status == SellerStatus.VERIFIED.name || sellerProfile?.status == SellerStatus.TRUSTED.name))

    var showNewRequestSheet by remember { mutableStateOf(false) }
    var reqTitle by remember { mutableStateOf("") }
    var reqOccasion by remember { mutableStateOf("Introductions") }
    var reqDate by remember { mutableStateOf("") }
    var reqBudget by remember { mutableStateOf("") }
    var reqMeasurements by remember { mutableStateOf("") }
    var reqNotes by remember { mutableStateOf("") }
    var reqPhotoUri by remember { mutableStateOf("") }

    var quoteTargetReqId by remember { mutableStateOf<Long?>(null) }
    var quotePrice by remember { mutableStateOf("") }
    var quoteDays by remember { mutableStateOf("7") }
    var quoteNotes by remember { mutableStateOf("") }

    var acceptTarget by remember { mutableStateOf<Pair<Long, QuoteEntity>?>(null) }
    var acceptAddress by remember { mutableStateOf("Kampala Delivery") }
    var acceptPayment by remember { mutableStateOf(PaymentMethod.MTN_MOMO) }

    val refPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                viewModel.resizePickedImage(uri, "custom_ref")?.let { reqPhotoUri = it }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Custom Tailoring & Design",
                subtitle = "Post inspiration, occasion, measurements & budget — verified designers send quotes"
            )
            Spacer(Modifier.height(10.dp))
            GoldPrimaryButton(
                text = "Post a Custom Design Request",
                onClick = {
                    if (currentUser == null) onRequireAuth()
                    else showNewRequestSheet = !showNewRequestSheet
                },
                leadingIcon = Icons.Filled.Straighten,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("post_custom_request_btn")
            )
        }

        if (showNewRequestSheet) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("NEW CUSTOM DESIGN BRIEF", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                        OutlinedTextField(
                            value = reqTitle,
                            onValueChange = { reqTitle = it },
                            label = { Text("Design Title (e.g. Kwanjula Silk Gomesi)") },
                            modifier = Modifier.fillMaxWidth().testTag("custom_title_input")
                        )
                        OutlinedTextField(
                            value = reqOccasion,
                            onValueChange = { reqOccasion = it },
                            label = { Text("Occasion (Weddings, Introductions, Graduation, Office)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = reqDate,
                                onValueChange = { reqDate = it },
                                label = { Text("Needed By Date") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = reqBudget,
                                onValueChange = { reqBudget = it },
                                label = { Text("Budget (UGX)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = reqMeasurements,
                            onValueChange = { reqMeasurements = it },
                            label = { Text("Measurements (Bust/Chest, Waist, Hip, Length)") },
                            leadingIcon = { Icon(Icons.Filled.Straighten, contentDescription = null, tint = HeritageGold) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = reqNotes,
                            onValueChange = { reqNotes = it },
                            label = { Text("Fabric preferences & styling notes") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        GoldOutlineButton(
                            text = if (reqPhotoUri.isBlank()) "Upload Reference Photo" else "Reference Photo Attached ✓",
                            onClick = { refPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            leadingIcon = Icons.Filled.PhotoLibrary,
                            modifier = Modifier.fillMaxWidth()
                        )
                        GoldPrimaryButton(
                            text = "Publish Request",
                            onClick = {
                                val b = reqBudget.toDoubleOrNull() ?: 0.0
                                viewModel.submitCustomRequest(reqTitle, reqOccasion, reqDate, b, reqMeasurements, reqNotes, reqPhotoUri) {
                                    reqTitle = ""; reqDate = ""; reqBudget = ""; reqMeasurements = ""; reqNotes = ""; reqPhotoUri = ""
                                    showNewRequestSheet = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("submit_custom_request_btn")
                        )
                    }
                }
            }
        }

        items(snap.customRequests, key = { it.id }) { req ->
            val reqQuotes = snap.quotes.filter { it.requestId == req.id }
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                border = BorderStroke(1.dp, GoldHairline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(req.title, style = MaterialTheme.typography.titleMedium, color = WarmCream, modifier = Modifier.weight(1f))
                        Surface(color = CharcoalSurface, shape = RoundedCornerShape(50), border = BorderStroke(1.dp, HeritageGold)) {
                            Text(req.status, color = HeritageGold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                    Text("By ${req.buyerName} • ${req.occasion} • Needed: ${req.neededByDate}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    Text("Budget: ${viewModel.formatPrice(req.budgetUgx)}", style = MaterialTheme.typography.labelLarge, color = HeritageGold)
                    Text("Measurements: ${req.measurements}", style = MaterialTheme.typography.bodySmall, color = WarmCream)
                    if (req.notes.isNotBlank()) {
                        Text(req.notes, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                    }
                    if (req.referencePhotoUri.isNotBlank()) {
                        AsyncImage(
                            model = req.referencePhotoUri,
                            contentDescription = "Custom reference",
                            modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(10.dp))
                        )
                    }

                    if (canQuote && req.status != CustomRequestStatus.ACCEPTED.name && req.status != CustomRequestStatus.COMPLETED.name) {
                        GoldOutlineButton(
                            text = "Send Tailor Quote",
                            onClick = { quoteTargetReqId = req.id },
                            leadingIcon = Icons.Filled.EditNote,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (reqQuotes.isNotEmpty()) {
                        GoldTapeMeasureDivider(showEndpoints = false)
                        Text("Designer Quotes (${reqQuotes.size})", style = MaterialTheme.typography.titleSmall, color = HeritageGold)
                        reqQuotes.forEach { q ->
                            Surface(
                                color = CharcoalSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (q.status == QuoteStatus.ACCEPTED.name) EmeraldHeritage else GoldHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text(q.sellerName, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                        Text(viewModel.formatPrice(q.priceUgx), style = MaterialTheme.typography.titleSmall, color = HeritageGold, fontWeight = FontWeight.Bold)
                                    }
                                    Text("50% Deposit: ${viewModel.formatPrice(q.depositUgx)} • Turnaround: ${q.turnaroundDays} days • ${q.status}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                    Text(q.notes, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                                    if (currentUser?.id == req.buyerId && q.status == QuoteStatus.PENDING.name) {
                                        Spacer(Modifier.height(6.dp))
                                        GoldPrimaryButton(
                                            text = "Accept Quote & Pay 50% Deposit",
                                            onClick = { acceptTarget = req.id to q },
                                            modifier = Modifier.fillMaxWidth().testTag("accept_quote_${q.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (quoteTargetReqId != null) {
        AlertDialog(
            onDismissRequest = { quoteTargetReqId = null },
            containerColor = CharcoalSurface,
            title = { Text("Send Quote to Buyer", color = WarmCream) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = quotePrice, onValueChange = { quotePrice = it }, label = { Text("Total Price (UGX)") })
                    OutlinedTextField(value = quoteDays, onValueChange = { quoteDays = it }, label = { Text("Turnaround (days)") })
                    OutlinedTextField(value = quoteNotes, onValueChange = { quoteNotes = it }, label = { Text("Fabric, fittings & delivery note") }, minLines = 2)
                }
            },
            confirmButton = {
                GoldPrimaryButton("Submit Quote", onClick = {
                    val rid = quoteTargetReqId ?: return@GoldPrimaryButton
                    viewModel.submitQuote(rid, quotePrice.toDoubleOrNull() ?: 0.0, quoteDays.toIntOrNull() ?: 7, quoteNotes) {
                        quotePrice = ""; quoteNotes = ""; quoteTargetReqId = null
                    }
                })
            },
            dismissButton = {
                TextButton(onClick = { quoteTargetReqId = null }) { Text("Cancel", color = MutedSand) }
            }
        )
    }

    val pendingAccept = acceptTarget
    if (pendingAccept != null) {
        AlertDialog(
            onDismissRequest = { acceptTarget = null },
            containerColor = CharcoalSurface,
            title = { Text("Pay 50% Deposit (Test Mode)", color = WarmCream) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Deposit: ${viewModel.formatPrice(pendingAccept.second.depositUgx)} to ${pendingAccept.second.sellerName}", color = HeritageGold)
                    OutlinedTextField(value = acceptAddress, onValueChange = { acceptAddress = it }, label = { Text("Delivery Address") })
                    PaymentMethod.entries.forEach { pm ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = acceptPayment == pm, onClick = { acceptPayment = pm })
                            Text(pm.label, color = WarmCream, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                GoldPrimaryButton("Pay Test Deposit", onClick = {
                    viewModel.acceptQuote(pendingAccept.first, pendingAccept.second.id, acceptPayment, acceptAddress)
                    acceptTarget = null
                })
            },
            dismissButton = {
                TextButton(onClick = { acceptTarget = null }) { Text("Cancel", color = MutedSand) }
            }
        )
    }
}

@Composable
fun CreatorsDirectoryScreen(
    state: MarketplaceUiState,
    onOpenCreator: (Long) -> Unit,
    onApplyToSell: () -> Unit
) {
    val visibleCreators = state.snapshot.sellerProfiles.filter {
        it.status == SellerStatus.VERIFIED.name || it.status == SellerStatus.TRUSTED.name
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Verified Creators & Students",
                subtitle = "Discover Kampala designers, Makerere students, fabric traders & cooperatives",
                actionLabel = "Sell With Us",
                onAction = onApplyToSell
            )
        }
        items(visibleCreators, key = { it.userId }) { creator ->
            Card(
                onClick = { onOpenCreator(creator.userId) },
                colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                border = BorderStroke(1.dp, if (creator.isDesignerOfMonth) HeritageGold else GoldHairline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (creator.isDesignerOfMonth) {
                                Text("★ DESIGNER OF THE MONTH", style = MaterialTheme.typography.labelSmall, color = HeritageGold)
                            } else if (creator.isNewCreatorSpotlight) {
                                Text("✦ NEW CREATOR SPOTLIGHT", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            }
                            Text(creator.shopName, style = MaterialTheme.typography.titleLarge, color = WarmCream)
                            Text("${creator.category} • ${creator.location}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                        }
                        SellerVerificationBadge(status = creator.status)
                    }
                    Text(creator.bio, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                    if (creator.studentIdOrSchool.isNotBlank()) {
                        Text("School / Guild: ${creator.studentIdOrSchool}", style = MaterialTheme.typography.labelSmall, color = HeritageGold)
                    }
                    Text("★ ${String.format("%.1f", creator.ratingAvg)} • ${creator.completedOrders} completed orders", style = MaterialTheme.typography.labelSmall, color = WarmCream)
                }
            }
        }
    }
}

@Composable
fun CreatorDetailScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onBack: () -> Unit,
    onOpenProduct: (Long) -> Unit,
    onRequireAuth: () -> Unit
) {
    BackHandler { onBack() }
    val snap = state.snapshot
    val creator = snap.sellerProfiles.firstOrNull { it.userId == state.selectedCreatorId }
    if (creator == null) {
        Box(modifier = Modifier.fillMaxSize().background(ObsidianBlack), contentAlignment = Alignment.Center) {
            Text("Creator not found.", color = WarmCream)
        }
        return
    }
    val listings = snap.products.filter { it.sellerId == creator.userId && it.isActive }
    var showReport by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = HeritageGold) }
                Text("Creator Studio", style = MaterialTheme.typography.titleMedium, color = HeritageGold, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    if (state.currentUser == null) onRequireAuth() else showReport = true
                }) {
                    Icon(Icons.Filled.Flag, contentDescription = "Report profile", tint = MutedSand)
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.2.dp, HeritageGold),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(creator.shopName, style = MaterialTheme.typography.headlineSmall, color = WarmCream)
                            Text("${creator.category} • ${creator.location}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                        }
                        SellerVerificationBadge(status = creator.status)
                    }
                    GoldTapeMeasureDivider()
                    Text("MEET THE MAKER", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                    Text(creator.bio, style = MaterialTheme.typography.bodyMedium, color = WarmCream)
                    if (creator.printMeaning.isNotBlank()) {
                        Text("Meaning of our print: ${creator.printMeaning}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                    }
                    if (creator.fabricType.isNotBlank()) {
                        Text("Fabrics: ${creator.fabricType} (${creator.printOrigin})", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                    }
                }
            }
        }
        item {
            SectionHeader(title = "Listings by ${creator.shopName} (${listings.size})")
        }
        items(listings, key = { it.id }) { prod ->
            val img = snap.productImages.firstOrNull { it.productId == prod.id }
            val eff = viewModel.effectivePrice(prod)
            val isSaved = state.currentUser != null && snap.savedItems.any { it.buyerId == state.currentUser.id && it.productId == prod.id }
            ProductCard(
                product = prod,
                image = img,
                seller = creator,
                formattedPrice = viewModel.formatPrice(eff),
                formattedOriginalPrice = if (eff < prod.priceUgx) viewModel.formatPrice(prod.priceUgx) else null,
                isSaved = isSaved,
                onToggleSave = { viewModel.toggleSavedItem(prod.id) },
                onClick = { onOpenProduct(prod.id) }
            )
        }
    }

    if (showReport) {
        AlertDialog(
            onDismissRequest = { showReport = false },
            containerColor = CharcoalSurface,
            title = { Text("Report Creator Profile", color = WarmCream) },
            text = { OutlinedTextField(value = reportReason, onValueChange = { reportReason = it }, label = { Text("Reason") }) },
            confirmButton = {
                GoldPrimaryButton("Submit", onClick = {
                    viewModel.submitReport("SELLER", creator.userId, creator.shopName, reportReason)
                    reportReason = ""; showReport = false
                })
            },
            dismissButton = { TextButton(onClick = { showReport = false }) { Text("Cancel", color = MutedSand) } }
        )
    }
}

@Composable
fun SellWithUsScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onSubmitted: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val user = state.currentUser

    var fullName by remember(user) { mutableStateOf(user?.fullName ?: "") }
    var email by remember(user) { mutableStateOf(user?.email ?: "") }
    var phone by remember(user) { mutableStateOf(user?.phone ?: "") }
    var password by remember { mutableStateOf("") }
    var shopName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Kampala, Uganda") }
    var category by remember { mutableStateOf("Designer") }
    var bio by remember { mutableStateOf("") }
    var momoNumber by remember(user) { mutableStateOf(user?.phone ?: "") }
    var studentId by remember { mutableStateOf("") }
    var idUri by remember { mutableStateOf("") }
    val sampleUris = remember { mutableStateListOf<String>() }

    var fabricType by remember { mutableStateOf("") }
    var unitSize by remember { mutableStateOf("Yard / 6-Yard Piece / Roll") }
    var printOrigin by remember { mutableStateOf("") }
    var printMeaning by remember { mutableStateOf("") }

    val idPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch { viewModel.resizePickedImage(uri, "seller_id")?.let { idUri = it } }
        }
    }
    val samplePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(5)) { uris ->
        scope.launch {
            uris.take(5).forEach { uri ->
                viewModel.resizePickedImage(uri, "sample")?.let {
                    if (sampleUris.size < 5) sampleUris.add(it)
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = "Sell With African One 101",
                subtitle = "Verification protects buyers & unlocks MoMo escrow payouts"
            )
        }
        item {
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Legal Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            if (user == null) {
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password (min 6 chars)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone / WhatsApp Number") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = momoNumber, onValueChange = { momoNumber = it }, label = { Text("Mobile Money Number (MTN / Airtel)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Brand / Studio / Shop Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location (e.g. Kamwokya, Kampala)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("Creator Category:", style = MaterialTheme.typography.titleSmall, color = HeritageGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Designer", "Student Designer", "Fabric Seller", "Craft Maker").forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = studentId, onValueChange = { studentId = it }, label = { Text("Optional Student ID / School or Guild") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Meet the Maker Story") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = printMeaning, onValueChange = { printMeaning = it }, label = { Text("Meaning Behind Your Prints / Craft") }, modifier = Modifier.fillMaxWidth())

            if (category == "Fabric Seller") {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = fabricType, onValueChange = { fabricType = it }, label = { Text("Fabric Type (Kitenge, Ankara, Kente, Bark Cloth)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = unitSize, onValueChange = { unitSize = it }, label = { Text("Size per Unit (Yard / 6 Yards / Roll)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = printOrigin, onValueChange = { printOrigin = it }, label = { Text("Print Origin") }, modifier = Modifier.fillMaxWidth())
            }

            Spacer(Modifier.height(10.dp))
            GoldOutlineButton(
                text = if (idUri.isBlank()) "Upload National ID / Student ID Photo" else "ID Document Uploaded ✓",
                onClick = { idPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                leadingIcon = Icons.Filled.Badge,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            GoldOutlineButton(
                text = "Upload 3–5 Work Sample Photos (${sampleUris.size}/5)",
                onClick = { samplePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                leadingIcon = Icons.Filled.Collections,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            GoldPrimaryButton(
                text = "Submit Seller Application",
                onClick = {
                    viewModel.applyAsSeller(
                        fullName, email, phone, password, shopName, location, category, bio,
                        momoNumber, studentId, idUri, sampleUris.toList(), fabricType, unitSize, printOrigin, printMeaning,
                        onSuccess = onSubmitted
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("submit_seller_application_btn")
            )
        }
    }
}
