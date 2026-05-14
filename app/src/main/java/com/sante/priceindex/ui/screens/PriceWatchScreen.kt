package com.sante.priceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sante.priceindex.model.Category
import com.sante.priceindex.model.MandiItem
import com.sante.priceindex.ui.components.MandiPriceCard
import com.sante.priceindex.ui.components.SectionHeader
import com.sante.priceindex.ui.theme.*

@Composable
fun PriceWatchScreen(
    items: List<MandiItem>,
    isLoading: Boolean,
    lastUpdated: String
) {
    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = GoldYellow)
                Text("Fetching Mandi Prices...", color = TextSecondary, fontSize = 14.sp)
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
    ) {
        // Live badge + update time
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(PriceGreen)
                    )
                    Text("Live Prices", color = PriceGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Text(lastUpdated, color = TextHint, fontSize = 11.sp)
            }
        }

        // Summary chips
        item {
            val rising  = items.count { it.priceChangePct > 2 }
            val falling = items.count { it.priceChangePct < -2 }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryChip("↑ $rising Rising",  PriceRed,   Modifier.weight(1f))
                SummaryChip("↓ $falling Falling", PriceGreen, Modifier.weight(1f))
                SummaryChip("${items.size} Items", GoldYellow, Modifier.weight(1f))
            }
        }

        // Vegetables
        item { SectionHeader("Vegetables 🥦", "City Mandi buy prices") }
        items(items.filter { it.category == Category.VEGETABLE }) { item ->
            MandiPriceCard(item)
        }

        // Fruits
        item { Spacer(Modifier.height(8.dp)); SectionHeader("Fruits 🍎", "City Mandi buy prices") }
        items(items.filter { it.category == Category.FRUIT }) { item ->
            MandiPriceCard(item)
        }
    }
}

@Composable
private fun SummaryChip(label: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
