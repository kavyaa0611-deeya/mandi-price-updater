package com.sante.priceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sante.priceindex.model.MandiItem
import com.sante.priceindex.model.Trend
import com.sante.priceindex.ui.components.SectionHeader
import com.sante.priceindex.ui.components.TrendBadge
import com.sante.priceindex.ui.components.TrendBarChart
import com.sante.priceindex.ui.theme.*

data class TrendTip(val emoji: String, val tip: String, val bg: androidx.compose.ui.graphics.Color)

@Composable
fun TrendsScreen(
    items: List<MandiItem>,
    getTrendHistory: (String) -> List<Double>
) {
    val risingItems  = items.filter { it.trend == Trend.RISING }
    val fallingItems = items.filter { it.trend == Trend.FALLING }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionHeader("Price Trends", "7-day market movement") }

        // Market tips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (risingItems.isNotEmpty()) {
                    TipCard(
                        emoji = "📈",
                        message = "${risingItems.joinToString(", ") { it.name }} prices are RISING. " +
                                "Stock up before the weekend to maximise profit.",
                        bg = PriceRedLight
                    )
                }
                if (fallingItems.isNotEmpty()) {
                    TipCard(
                        emoji = "📉",
                        message = "${fallingItems.joinToString(", ") { it.name }} prices are FALLING. " +
                                "Buy small quantities and sell quickly to avoid loss.",
                        bg = PriceGreenLight
                    )
                }
            }
        }

        // Summary row for each item
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BgCard)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Market Summary", color = GoldYellow, fontSize = 13.sp,
                    fontWeight = FontWeight.Medium)
                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.emoji, fontSize = 18.sp)
                            Text(item.name, color = TextPrimary, fontSize = 14.sp)
                        }
                        TrendBadge(item.trend, item.priceChangePct)
                    }
                }
            }
        }

        // Bar charts for items that have history
        item {
            Text("Price Charts (7 days)", color = GoldYellow, fontSize = 13.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
        }

        items(items.filter { getTrendHistory(it.id).isNotEmpty() }) { item ->
            TrendBarChart(
                history  = getTrendHistory(item.id),
                itemName = "${item.emoji} ${item.name}"
            )
        }
    }
}

@Composable
private fun TipCard(emoji: String, message: String, bg: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(emoji, fontSize = 20.sp)
        Text(message, color = TextPrimary, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.weight(1f))
    }
}
