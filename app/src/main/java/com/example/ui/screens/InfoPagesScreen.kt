package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.components.GoldTapeMeasureDivider
import com.example.ui.components.SectionHeader
import com.example.ui.theme.*

@Composable
fun InfoPagesScreen(
    selectedPage: String,
    onSelectPage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val pages = listOf("About", "Contact", "Terms of Use", "Privacy Policy", "Refund Policy", "Seller Agreement")

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = HeritageGold)
                }
                Text("African One 101 Info & Policies", style = MaterialTheme.typography.titleMedium, color = HeritageGold)
            }
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pages.forEach { p ->
                    FilterChip(
                        selected = selectedPage == p,
                        onClick = { onSelectPage(p) },
                        label = { Text(p) }
                    )
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CharcoalSurface),
                border = BorderStroke(1.dp, HeritageGold),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = selectedPage, subtitle = "Africa to the world. Wear your heritage.")
                    GoldTapeMeasureDivider(showEndpoints = false)
                    Text(
                        text = infoBodyFor(selectedPage),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmCream
                    )
                }
            }
        }
    }
}

private fun infoBodyFor(page: String): String = when (page) {
    "About" -> """
        African One 101 is Kampala's verified marketplace and cultural "plug" for authentic African print fashion, wax and woven textiles, bespoke tailoring, and artisan handwork.

        We bridge under-seen creators—fashion students, neighborhood tailors, Kikuubo fabric traders, and rural craft cooperatives—with buyers across Uganda, East Africa, and the global diaspora.

        Every creator goes through ID and portfolio verification before publishing, and every payment is held safely in escrow until delivery is confirmed.
    """.trimIndent()
    "Contact" -> """
        Headquarters: Kamwokya & Acacia Hub, Kampala, Uganda
        Email: hello@africanone101.ug
        Creator Onboarding: creators@africanone101.ug
        WhatsApp Concierge: +256 772 101 001
        Hours: Monday – Saturday, 8:30 AM – 7:00 PM EAT
    """.trimIndent()
    "Terms of Use" -> """
        1. Marketplace Role: African One 101 connects verified independent creators with buyers.
        2. Account Security: Users must provide accurate details and keep credentials confidential.
        3. Escrow Protection: Buyer payments are held until delivery confirmation or Admin dispute resolution.
        4. Authentic Craftsmanship: Misrepresenting machine-printed or counterfeit goods as authentic handwork results in immediate suspension.
    """.trimIndent()
    "Privacy Policy" -> """
        1. Data Collected: Name, email, phone/WhatsApp, delivery addresses, custom measurements, and seller verification documents.
        2. Purpose: Used solely for order fulfillment, escrow payouts, creator verification, and order status notifications.
        3. Security: Passwords are stored using salted SHA-256 cryptographic hashes. We never sell personal data to third parties.
    """.trimIndent()
    "Refund Policy" -> """
        1. Ready-Made & Crafts: Eligible for refund or exchange within 5 days of delivery if unworn and in original condition.
        2. Made-to-Order & Custom Requests: 50% deposit secures fabric cutting and tailoring; balance is paid after fit confirmation. If measurements or craftsmanship deviate from the agreed brief, Admin mediates a partial or full escrow refund.
        3. Fabric Cuts & Swatches: Cut-to-order yardage is non-returnable unless defective or incorrect print was dispatched.
    """.trimIndent()
    else -> """
        1. Verification: Sellers submit valid ID, Mobile Money number, and 3–5 work sample photos (plus student ID or fabric origin where applicable).
        2. Commission: Standard category commissions apply (Shop 12%, Fabrics 10%, Crafts 14%, Trusted Partners 8%) unless overridden by Admin.
        3. Payouts: Released to the seller's registered Mobile Money number once the buyer confirms delivery.
        4. Trust Standard: Consistently high ratings and 10+ completed orders unlock the Trusted Partner badge.
    """.trimIndent()
}
