package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.*
import com.example.ui.theme.*

/**
 * Renders a sleek gold outline of a tailor's tape measure with measurement ticks,
 * honoring the African One 101 black-and-gold tailored atelier identity.
 */
@Composable
fun GoldTapeMeasureDivider(
    modifier: Modifier = Modifier,
    showEndpoints: Boolean = true
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val strokeColor = HeritageGold
        val topY = 2.dp.toPx()
        val rectH = size.height - 4.dp.toPx()
        drawRoundRect(
            color = strokeColor.copy(alpha = 0.72f),
            topLeft = Offset(0f, topY),
            size = Size(size.width, rectH),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = 1.2.dp.toPx())
        )
        val step = 10.dp.toPx()
        var x = step
        var idx = 1
        while (x < size.width - 4.dp.toPx()) {
            val tickLen = when {
                idx % 5 == 0 -> rectH * 0.62f
                idx % 2 == 0 -> rectH * 0.42f
                else -> rectH * 0.28f
            }
            drawLine(
                color = strokeColor.copy(alpha = 0.85f),
                start = Offset(x, topY),
                end = Offset(x, topY + tickLen),
                strokeWidth = if (idx % 5 == 0) 1.5.dp.toPx() else 0.9.dp.toPx()
            )
            x += step
            idx++
        }
        if (showEndpoints) {
            drawCircle(
                color = strokeColor,
                radius = 2.5.dp.toPx(),
                center = Offset(6.dp.toPx(), size.height / 2f),
                style = Stroke(width = 1.dp.toPx())
            )
        }
    }
}

/**
 * Bold African print geometric trim bar (deep orange, gold, emerald, indigo).
 */
@Composable
fun AfricanPrintPatternStrip(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
    ) {
        val colors = listOf(KitengeOrange, HeritageGold, EmeraldHeritage, RoyalIndigo, WarmCream)
        val segW = 24.dp.toPx()
        var x = 0f
        var i = 0
        while (x < size.width) {
            drawRect(
                color = colors[i % colors.size],
                topLeft = Offset(x, 0f),
                size = Size(segW, size.height)
            )
            x += segW
            i++
        }
    }
}

@Composable
fun ProductVisual(
    imageUri: String?,
    drawableKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val fallbackRes = when (drawableKey) {
        "fabrics" -> R.drawable.img_fabrics_showcase
        "crafts" -> R.drawable.img_crafts_showcase
        "atelier" -> R.drawable.img_creators_atelier
        "home_art" -> R.drawable.img_home_art_showcase
        else -> R.drawable.img_hero_heritage
    }
    if (!imageUri.isNullOrBlank()) {
        AsyncImage(
            model = imageUri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun SellerVerificationBadge(status: String, modifier: Modifier = Modifier) {
    val (label, bgColor, fgColor, icon) = when (status) {
        SellerStatus.TRUSTED.name -> Quad("Trusted Partner", HeritageGold, ObsidianBlack, Icons.Filled.WorkspacePremium)
        SellerStatus.VERIFIED.name -> Quad("Verified", EmeraldHeritage, WarmCream, Icons.Filled.Verified)
        SellerStatus.PENDING.name -> Quad("Pending", AmberPending, ObsidianBlack, Icons.Filled.HourglassTop)
        SellerStatus.SUSPENDED.name -> Quad("Suspended", CrimsonDispute, WarmCream, Icons.Filled.Block)
        else -> Quad("Rejected", CrimsonDispute, WarmCream, Icons.Filled.Cancel)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fgColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = fgColor,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun CurrencySwitcher(
    current: CurrencyCode,
    onSelect: (CurrencyCode) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            border = BorderStroke(1.dp, HeritageGold),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier
                .height(36.dp)
                .testTag("currency_switcher_button")
        ) {
            Text(
                text = current.code,
                color = HeritageGold,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = "Switch currency",
                tint = HeritageGold,
                modifier = Modifier.size(16.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(ElevatedCard)
        ) {
            CurrencyCode.entries.forEach { code ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${code.code} (${code.symbol})",
                            color = if (code == current) HeritageGold else WarmCream
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(code)
                    }
                )
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    image: ProductImageEntity?,
    seller: SellerProfileEntity?,
    formattedPrice: String,
    formattedOriginalPrice: String?,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = ElevatedCard),
        border = BorderStroke(1.dp, if (product.isFeatured) HeritageGold.copy(alpha = 0.7f) else GoldHairline),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
            ) {
                ProductVisual(
                    imageUri = image?.imageUri,
                    drawableKey = image?.drawableKey ?: "hero",
                    contentDescription = product.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.75f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, HeritageGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = product.section,
                            color = HeritageGold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack.copy(alpha = 0.7f))
                            .testTag("save_product_${product.id}")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Save item",
                            tint = if (isSaved) KitengeOrange else HeritageGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (product.isMadeToOrder) {
                    Surface(
                        color = RoyalIndigo,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Made-to-Order • ${product.turnaroundDays}d",
                            color = WarmCream,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmCream,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = seller?.shopName ?: "Kampala Creator",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (seller != null && (seller.status == SellerStatus.VERIFIED.name || seller.status == SellerStatus.TRUSTED.name)) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = if (seller.status == SellerStatus.TRUSTED.name) Icons.Filled.WorkspacePremium else Icons.Filled.Verified,
                            contentDescription = seller.status,
                            tint = if (seller.status == SellerStatus.TRUSTED.name) HeritageGold else EmeraldHeritage,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = formattedPrice,
                            style = MaterialTheme.typography.titleSmall,
                            color = HeritageGold,
                            fontWeight = FontWeight.Bold
                        )
                        if (formattedOriginalPrice != null) {
                            Text(
                                text = formattedOriginalPrice,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSand,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = HeritageGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = String.format("%.1f", product.ratingAvg),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmCream
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = WarmCream
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSand
                    )
                }
            }
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(actionLabel, color = HeritageGold)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        GoldTapeMeasureDivider(showEndpoints = false)
    }
}

@Composable
fun GoldOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.2.dp, HeritageGold),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = HeritageGold)
    }
}

@Composable
fun GoldPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = HeritageGold,
            contentColor = ObsidianBlack,
            disabledContainerColor = SubtleSurface,
            disabledContentColor = MutedSand
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, fontWeight = FontWeight.Bold)
    }
}
