package com.sante.priceindex.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sante.priceindex.model.MandiItem
import com.sante.priceindex.ui.components.PriceBoardItem
import com.sante.priceindex.ui.components.SectionHeader
import com.sante.priceindex.ui.theme.*

// Computes the default display RRP: mandi + 15% transport/overhead + 20% margin
private fun defaultRrp(item: MandiItem): Double {
    val costWithOverhead = item.mandiPricePerKg * 1.15
    return costWithOverhead * 1.20
}

@Composable
fun PriceBoardScreen(items: List<MandiItem>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
    ) {
        item {
            SectionHeader("Price Board", "Recommended selling prices for customers")
        }

        item {
            // Disclaimer chip
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                shape  = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = BgCard)
            ) {
                Text(
                    "💡  Prices include 15% overhead + 20% profit margin. Use Profit Calc tab to customise.",
                    color     = TextSecondary,
                    fontSize  = 12.sp,
                    modifier  = Modifier.padding(12.dp),
                    lineHeight = 18.sp
                )
            }
        }

        items(items) { item ->
            PriceBoardItem(item = item, rrp = defaultRrp(item))
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                "Show this screen to your customers",
                color     = TextHint,
                fontSize  = 11.sp,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth()
            )
        }
    }
}
