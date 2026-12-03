package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.state.MainDestination
import com.example.ui.state.MarketplaceUiState
import com.example.ui.state.MarketplaceViewModel
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onNavigate: (MainDestination) -> Unit
) {
    val snap = state.snapshot
    val activeProducts = snap.products.filter { it.isActive }
    val featuredProducts = activeProducts.filter { it.isFeatured }.ifEmpty { activeProducts.take(6) }
    val featuredCreators = snap.sellerProfiles.filter {
        (it.status == SellerStatus.VERIFIED.name || it.status == SellerStatus.TRUSTED.name) && it.isFeatured
    }
    val newSpotlights = snap.sellerProfiles.filter {
        (it.status == SellerStatus.VERIFIED.name || it.status == SellerStatus.TRUSTED.name) && it.isNewCreatorSpotlight
    }
    val designerOfMonth = snap.sellerProfiles.firstOrNull { it.isDesignerOfMonth }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Hero Banner with Tagline & Gold Tape Measure Outline
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_heritage),
                    contentDescription = "African One 101 Heritage Couture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianBlack.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HeritageGold)
                    ) {
                        Text(
                            text = "KAMPALA • EAST AFRICA • DIASPORA",
                            color = HeritageGold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "African One 101",
                        style = MaterialTheme.typography.displaySmall,
                        color = WarmCream
                    )
                    Text(
                        text = "Africa to the world. Wear your heritage.",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold
                    )
                    Spacer(Modifier.height(10.dp))
                    GoldTapeMeasureDivider()
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GoldPrimaryButton(
                            text = "Explore Shop",
                            onClick = { onNavigate(MainDestination.SHOP) },
                            modifier = Modifier.testTag("hero_explore_shop_btn")
                        )
                        GoldOutlineButton(
                            text = "Custom Design",
                            onClick = { onNavigate(MainDestination.CUSTOM) },
                            leadingIcon = Icons.Filled.Straighten,
                            modifier = Modifier.testTag("hero_custom_btn")
                        )
                    }
                }
            }
        }

        // Promo banner if active
        item {
            val promoCode = snap.settings.activePromoCode
            if (promoCode.isNotBlank()) {
                Surface(
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.LocalOffer, contentDescription = null, tint = KitengeOrange)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Use code $promoCode for ${snap.settings.activePromoPercent.toInt()}% off",
                                style = MaterialTheme.typography.titleSmall,
                                color = HeritageGold
                            )
                            Text(
                                text = "Free local delivery over ${viewModel.formatPrice(snap.settings.freeDeliveryThresholdUgx)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSand
                            )
                        }
                    }
                }
            }
        }

        // 2. Category Cards (All 8 main sections accessible cleanly)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Marketplace Sections",
                    subtitle = "Verified prints, fabrics, bespoke tailoring & crafts"
                )
                Spacer(Modifier.height(12.dp))
                val sections = listOf(
                    Triple("Shop", "Ready-made & tailored", MainDestination.SHOP) to KitengeOrange,
                    Triple("Fabrics", "Yard, 6-yd piece, roll & swatches", MainDestination.FABRICS) to EmeraldHeritage,
                    Triple("Custom", "Post request, get tailor quotes", MainDestination.CUSTOM) to HeritageGold,
                    Triple("Crafts", "Beadwork, bark cloth, leather", MainDestination.CRAFTS) to RoyalIndigo,
                    Triple("Creators", "Meet verified Ugandan makers", MainDestination.CREATORS) to DeepBronzeGold,
                    Triple("Occasions", "Weddings, Kwanjula, Church", MainDestination.OCCASIONS) to KitengeOrange,
                    Triple("Complete Look", "Curated multi-seller outfits", MainDestination.COMPLETE_THE_LOOK) to HeritageGold,
                    Triple("Home & Art", "Bark-cloth art, furniture & lighting", MainDestination.HOME_AND_ART) to EmeraldHeritage
                )
                sections.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        pair.forEach { (info, accent) ->
                            val (title, desc, dest) = info
                            Card(
                                onClick = { onNavigate(dest) },
                                colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("section_card_${dest.route}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (dest) {
                                                MainDestination.SHOP -> Icons.Filled.Checkroom
                                                MainDestination.FABRICS -> Icons.Filled.Layers
                                                MainDestination.CUSTOM -> Icons.Filled.Straighten
                                                MainDestination.CRAFTS -> Icons.Filled.Handyman
                                                MainDestination.CREATORS -> Icons.Filled.Groups
                                                MainDestination.OCCASIONS -> Icons.Filled.Celebration
                                                MainDestination.COMPLETE_THE_LOOK -> Icons.Filled.AutoAwesome
                                                else -> Icons.Filled.Weekend
                                            },
                                            contentDescription = title,
                                            tint = if (accent == SubtleSurface) MutedSand else HeritageGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(title, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MutedSand, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Designer of the Month & Featured Creators
        if (designerOfMonth != null || featuredCreators.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "Featured Creators",
                        subtitle = "Verified studios & Designer of the Month",
                        actionLabel = "All Creators",
                        onAction = { onNavigate(MainDestination.CREATORS) }
                    )
                    Spacer(Modifier.height(10.dp))
                    if (designerOfMonth != null) {
                        Card(
                            onClick = {
                                viewModel.selectCreator(designerOfMonth.userId)
                                onNavigate(MainDestination.CREATOR_DETAIL)
                            },
                            colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                            border = BorderStroke(1.5.dp, HeritageGold),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductVisual(
                                    imageUri = null,
                                    drawableKey = "atelier",
                                    contentDescription = designerOfMonth.shopName,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, HeritageGold, RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(color = HeritageGold, shape = RoundedCornerShape(50)) {
                                        Text(
                                            text = "DESIGNER OF THE MONTH",
                                            color = ObsidianBlack,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(designerOfMonth.shopName, style = MaterialTheme.typography.titleMedium, color = WarmCream)
                                    Text(designerOfMonth.location, style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                    Text(
                                        text = designerOfMonth.bio,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSand,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredCreators, key = { it.userId }) { creator ->
                        CreatorMiniCard(creator = creator) {
                            viewModel.selectCreator(creator.userId)
                            onNavigate(MainDestination.CREATOR_DETAIL)
                        }
                    }
                }
            }
        }

        // 4. Featured Products
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Curated Heritage Pieces",
                    subtitle = "Handpicked garments, fabrics & artisan crafts",
                    actionLabel = "View Shop",
                    onAction = { onNavigate(MainDestination.SHOP) }
                )
            }
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredProducts, key = { it.id }) { prod ->
                    val img = snap.productImages.firstOrNull { it.productId == prod.id }
                    val seller = snap.sellerProfiles.firstOrNull { it.userId == prod.sellerId }
                    val eff = viewModel.effectivePrice(prod)
                    val isSaved = state.currentUser != null && snap.savedItems.any {
                        it.buyerId == state.currentUser.id && it.productId == prod.id
                    }
                    ProductCard(
                        product = prod,
                        image = img,
                        seller = seller,
                        formattedPrice = viewModel.formatPrice(eff),
                        formattedOriginalPrice = if (eff < prod.priceUgx) viewModel.formatPrice(prod.priceUgx) else null,
                        isSaved = isSaved,
                        onToggleSave = { viewModel.toggleSavedItem(prod.id) },
                        onClick = {
                            viewModel.selectProduct(prod.id)
                            onNavigate(MainDestination.PRODUCT_DETAIL)
                        },
                        modifier = Modifier.width(210.dp)
                    )
                }
            }
        }

        // 5. Occasions Strip
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = "Shop by Occasion",
                    subtitle = "From Kampala Kwanjula to graduation & diaspora galas",
                    actionLabel = "All Occasions",
                    onAction = { onNavigate(MainDestination.OCCASIONS) }
                )
                Spacer(Modifier.height(10.dp))
                val occasions = listOf("Weddings", "Introductions", "Graduation", "Office", "Church", "Christmas")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    occasions.forEach { occ ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                viewModel.setOccasionFilter(occ)
                                onNavigate(MainDestination.OCCASIONS)
                            },
                            label = { Text(occ, color = WarmCream) },
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = HeritageGold.copy(alpha = 0.7f)
                            )
                        )
                    }
                }
            }
        }

        // 6. Complete The Look Banner
        item {
            Card(
                onClick = { onNavigate(MainDestination.COMPLETE_THE_LOOK) },
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, HeritageGold),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column {
                    AfricanPrintPatternStrip()
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("COMPLETE THE LOOK", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Style Across Ugandan Creators",
                                style = MaterialTheme.typography.headlineSmall,
                                color = WarmCream
                            )
                            Text(
                                "Pair tailored kitenge blazers with Kikuubo fabrics and Rwenzori beadwork in one cart.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSand
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(34.dp))
                    }
                }
            }
        }

        // 7. New Creators Spotlight
        if (newSpotlights.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "New Creators Spotlight",
                        subtitle = "Rising student designers, tailors & cooperatives"
                    )
                }
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(newSpotlights, key = { it.userId }) { creator ->
                        CreatorMiniCard(creator = creator) {
                            viewModel.selectCreator(creator.userId)
                            onNavigate(MainDestination.CREATOR_DETAIL)
                        }
                    }
                }
            }
        }

        // 8. Sell With Us Banner + Legal/Info Footer
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                border = BorderStroke(1.2.dp, HeritageGold),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("SELL WITH AFRICAN ONE 101", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Are you a student designer, tailor, fabric trader, or artisan?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = WarmCream
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Get verified, showcase your heritage story, receive MoMo escrow payouts, and reach diaspora buyers worldwide.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand
                    )
                    Spacer(Modifier.height(12.dp))
                    GoldPrimaryButton(
                        text = "Apply as a Verified Seller",
                        onClick = { onNavigate(MainDestination.SELL_WITH_US) },
                        leadingIcon = Icons.Filled.Storefront,
                        modifier = Modifier.testTag("home_sell_with_us_btn")
                    )
                }
            }
        }

        // Footer Links (About, Contact, Terms, Privacy, Refund, Seller Agreement)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                GoldTapeMeasureDivider()
                Spacer(Modifier.height(10.dp))
                Text("AFRICAN ONE 101 • KAMPALA, UGANDA", style = MaterialTheme.typography.labelMedium, color = HeritageGold)
                Spacer(Modifier.height(8.dp))
                val infoLinks = listOf("About", "Contact", "Terms of Use", "Privacy Policy", "Refund Policy", "Seller Agreement")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    infoLinks.forEach { page ->
                        TextButton(
                            onClick = {
                                viewModel.selectInfoPage(page)
                                onNavigate(MainDestination.INFO)
                            }
                        ) {
                            Text(page, color = MutedSand, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreatorMiniCard(creator: SellerProfileEntity, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = ElevatedCard),
        border = BorderStroke(1.dp, GoldHairline),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.width(200.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(HeritageGold.copy(alpha = 0.16f))
                        .border(1.dp, HeritageGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = creator.shopName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = HeritageGold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        creator.shopName,
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(creator.category, style = MaterialTheme.typography.bodySmall, color = MutedSand)
                }
            }
            Spacer(Modifier.height(8.dp))
            SellerVerificationBadge(status = creator.status)
            Spacer(Modifier.height(6.dp))
            Text(
                creator.location,
                style = MaterialTheme.typography.bodySmall,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CatalogBrowseScreen(
    title: String,
    subtitle: String,
    fixedSection: MarketplaceSection?,
    initialOccasion: String = "All",
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onOpenProduct: (Long) -> Unit
) {
    val snap = state.snapshot
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember(fixedSection) { mutableStateOf("All") }
    var selectedOccasion by remember(initialOccasion) { mutableStateOf(initialOccasion) }
    var selectedLocation by remember { mutableStateOf("All") }
    var maxPriceBand by remember { mutableStateOf("All") }
    var madeToOrderOnly by remember { mutableStateOf(false) }

    val verifiedSellerIds = remember(snap.sellerProfiles) {
        snap.sellerProfiles
            .filter { it.status == SellerStatus.VERIFIED.name || it.status == SellerStatus.TRUSTED.name }
            .map { it.userId }
            .toSet()
    }

    val baseProducts = remember(snap.products, fixedSection, verifiedSellerIds) {
        snap.products.filter { p ->
            p.isActive &&
                p.sellerId in verifiedSellerIds &&
                (fixedSection == null || p.section == fixedSection.name)
        }
    }

    val categories = remember(baseProducts) {
        listOf("All") + baseProducts.map { it.category }.distinct()
    }
    val occasions = listOf("All", "Weddings", "Introductions", "Graduation", "Office", "Church", "Christmas")
    val locations = remember(baseProducts) {
        listOf("All", "Kampala", "Fort Portal", "Masaka", "Kikuubo")
    }

    val filtered = remember(
        baseProducts, query, selectedCategory, selectedOccasion, selectedLocation, maxPriceBand, madeToOrderOnly
    ) {
        baseProducts.filter { p ->
            val qMatch = query.isBlank() ||
                p.title.contains(query, true) ||
                p.material.contains(query, true) ||
                p.description.contains(query, true)
            val cMatch = selectedCategory == "All" || p.category.equals(selectedCategory, true)
            val oMatch = selectedOccasion == "All" || p.occasion.equals(selectedOccasion, true)
            val lMatch = selectedLocation == "All" || p.location.contains(selectedLocation, true)
            val eff = viewModel.effectivePrice(p)
            val pMatch = when (maxPriceBand) {
                "< 100k UGX" -> eff < 100_000.0
                "100k-250k" -> eff in 100_000.0..250_000.0
                "250k+" -> eff > 250_000.0
                else -> true
            }
            val mMatch = !madeToOrderOnly || p.isMadeToOrder
            qMatch && cMatch && oMatch && lMatch && pMatch && mMatch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = title, subtitle = subtitle)
        }

        if (fixedSection == MarketplaceSection.FABRICS) {
            item {
                Surface(
                    color = CharcoalSurface,
                    border = BorderStroke(1.dp, EmeraldHeritage),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Fabrics are sold by the Yard, 6-Yard Piece, or Full Roll. Minimum order rules apply, or order a low-cost Swatch first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmCream,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search prints, fabrics, craft makers...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = HeritageGold) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HeritageGold,
                    unfocusedBorderColor = GoldHairline,
                    focusedTextColor = WarmCream,
                    unfocusedTextColor = WarmCream
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input")
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    occasions.forEach { occ ->
                        FilterChip(
                            selected = selectedOccasion == occ,
                            onClick = { selectedOccasion = occ },
                            label = { Text(occ) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "< 100k UGX", "100k-250k", "250k+").forEach { band ->
                        FilterChip(
                            selected = maxPriceBand == band,
                            onClick = { maxPriceBand = band },
                            label = { Text("Price: $band") }
                        )
                    }
                    locations.forEach { loc ->
                        FilterChip(
                            selected = selectedLocation == loc,
                            onClick = { selectedLocation = loc },
                            label = { Text("Loc: $loc") }
                        )
                    }
                    FilterChip(
                        selected = madeToOrderOnly,
                        onClick = { madeToOrderOnly = !madeToOrderOnly },
                        label = { Text("Made-to-Order") }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ElevatedCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.SearchOff, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No matching items found", style = MaterialTheme.typography.titleMedium, color = WarmCream)
                        Text("Try clearing one of your category, occasion, or price filters.", style = MaterialTheme.typography.bodySmall, color = MutedSand)
                    }
                }
            }
        } else {
            val pairs = filtered.chunked(2)
            items(pairs) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { prod ->
                        val img = snap.productImages.firstOrNull { it.productId == prod.id }
                        val seller = snap.sellerProfiles.firstOrNull { it.userId == prod.sellerId }
                        val eff = viewModel.effectivePrice(prod)
                        val isSaved = state.currentUser != null && snap.savedItems.any {
                            it.buyerId == state.currentUser.id && it.productId == prod.id
                        }
                        ProductCard(
                            product = prod,
                            image = img,
                            seller = seller,
                            formattedPrice = viewModel.formatPrice(eff),
                            formattedOriginalPrice = if (eff < prod.priceUgx) viewModel.formatPrice(prod.priceUgx) else null,
                            isSaved = isSaved,
                            onToggleSave = { viewModel.toggleSavedItem(prod.id) },
                            onClick = { onOpenProduct(prod.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CompleteTheLookScreen(
    state: MarketplaceUiState,
    viewModel: MarketplaceViewModel,
    onOpenProduct: (Long) -> Unit
) {
    val snap = state.snapshot
    val groups = snap.products.filter { it.isActive && it.completeLookGroup.isNotBlank() }
        .groupBy { it.completeLookGroup }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Complete the Look",
                subtitle = "Curated multi-seller ensembles pairing outfits, fabrics & artisan crafts"
            )
        }
        groups.forEach { (groupKey, itemsInLook) ->
            item(key = groupKey) {
                val label = groupKey.replace("_", " ")
                val bundleTotal = itemsInLook.sumOf { viewModel.effectivePrice(it) }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                    border = BorderStroke(1.2.dp, HeritageGold),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        AfricanPrintPatternStrip()
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(label, style = MaterialTheme.typography.titleLarge, color = HeritageGold)
                                Text(
                                    "${itemsInLook.size} pieces from ${itemsInLook.map { it.sellerId }.distinct().size} Ugandan creators",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSand
                                )
                            }
                            Text(
                                viewModel.formatPrice(bundleTotal),
                                style = MaterialTheme.typography.titleMedium,
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        itemsInLook.forEach { prod ->
                            val seller = snap.sellerProfiles.firstOrNull { it.userId == prod.sellerId }
                            val img = snap.productImages.firstOrNull { it.productId == prod.id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElevatedCard)
                                    .clickable { onOpenProduct(prod.id) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductVisual(
                                    imageUri = img?.imageUri,
                                    drawableKey = img?.drawableKey ?: "hero",
                                    contentDescription = prod.title,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.title, style = MaterialTheme.typography.titleSmall, color = WarmCream)
                                    Text(
                                        "${prod.section} • ${seller?.shopName ?: "Creator"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSand
                                    )
                                    Text(
                                        viewModel.formatPrice(viewModel.effectivePrice(prod)),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = HeritageGold
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val firstSize = prod.sizes.split(",").firstOrNull()?.trim() ?: "Standard"
                                        val fabric = snap.fabricDetails.firstOrNull { it.productId == prod.id }
                                        viewModel.addToCart(prod, fabric?.minOrderUnits ?: 1, firstSize, false)
                                    }
                                ) {
                                    Icon(Icons.Filled.AddShoppingCart, contentDescription = "Add piece", tint = HeritageGold)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        GoldPrimaryButton(
                            text = "Add Entire Look to Cart",
                            onClick = {
                                itemsInLook.forEach { prod ->
                                    val firstSize = prod.sizes.split(",").firstOrNull()?.trim() ?: "Standard"
                                    val fabric = snap.fabricDetails.firstOrNull { it.productId == prod.id }
                                    viewModel.addToCart(prod, fabric?.minOrderUnits ?: 1, firstSize, false)
                                }
                            },
                            leadingIcon = Icons.Filled.ShoppingBag,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeAndArtComingSoonScreen(onBackToShop: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = CharcoalSurface,
            border = BorderStroke(1.5.dp, HeritageGold),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.Weekend, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(14.dp))
                Surface(color = HeritageGold, shape = RoundedCornerShape(50)) {
                    Text(
                        "COMING SOON • PHASE 2",
                        color = ObsidianBlack,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("Home & Art & Interior Design", style = MaterialTheme.typography.headlineMedium, color = WarmCream)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Handcrafted bark-cloth wall hangings, Ugandan hardwood furniture, woven lighting, and bespoke interior textiles are launching in Phase 2.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSand
                )
                Spacer(Modifier.height(16.dp))
                GoldTapeMeasureDivider()
                Spacer(Modifier.height(16.dp))
                GoldPrimaryButton(
                    text = "Browse Crafts & Decor Now",
                    onClick = onBackToShop,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
