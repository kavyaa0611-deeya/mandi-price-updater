package com.sante.priceindex.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.sante.priceindex.model.*
import com.sante.priceindex.ui.theme.*
import java.util.Locale

// ─── Price chip (up / down / stable badge) ────────────────────────────────────

@Composable
fun TrendBadge(trend: Trend, pct: Double) {
    val (bg, fg, symbol) = when (trend) {
        Trend.RISING  -> Triple(PriceRedLight,   PriceRed,   "▲")
        Trend.FALLING -> Triple(PriceGreenLight, PriceGreen, "▼")
        Trend.STABLE  -> Triple(Color(0xFF2A2600), GoldYellow, "—")
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text  = "$symbol ${String.format(Locale.getDefault(), "%.1f", Math.abs(pct))}%",
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ─── Mandi price list card ────────────────────────────────────────────────────

@Composable
fun MandiPriceCard(item: MandiItem, onClick: (() -> Unit)? = null) {
    val modifier = if (onClick != null)
        Modifier.clickable { onClick() } else Modifier

    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape    = RoundedCornerShape(14.dp),
        colors   = CardDefaults.cardColors(containerColor = BgCard),
        border   = BorderStroke(0.5.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(item.emoji, fontSize = 26.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleLarge)
                Text("Mandi price", style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "₹${item.mandiPricePerKg.toInt()}/kg",
                    color      = TextPrimary,
                    fontSize   = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                TrendBadge(item.trend, item.priceChangePct)
            }
        }
    }
}

// ─── Section Header ───────────────────────────────────────────────────────────

@Composable
fun SectionHeader(title: String, subtitle: String = "") {
    Column(Modifier.padding(bottom = 10.dp, top = 4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = GoldYellow)
        if (subtitle.isNotEmpty())
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

// ─── Labelled Metric ──────────────────────────────────────────────────────────

@Composable
fun MetricCard(label: String, value: String, valueColor: Color = TextPrimary) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgElevated)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(4.dp))
        Text(value, color = valueColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

// ─── Input Row ────────────────────────────────────────────────────────────────

@Composable
fun LabelledInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    suffix: String = ""
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value             = value,
            onValueChange     = onValueChange,
            modifier          = Modifier.fillMaxWidth(),
            singleLine        = true,
            suffix            = if (suffix.isNotEmpty()) ({ Text(suffix, color = TextHint) }) else null,
            shape             = RoundedCornerShape(10.dp),
            colors            = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = GoldYellow,
                unfocusedBorderColor = BorderNormal,
                focusedTextColor     = TextPrimary,
                unfocusedTextColor   = TextPrimary,
                cursorColor          = GoldYellow,
                focusedContainerColor   = BgCard,
                unfocusedContainerColor = BgCard,
            )
        )
    }
}

// ─── Trend mini-bar chart ─────────────────────────────────────────────────────

@Composable
fun TrendBarChart(history: List<Double>, itemName: String) {
    if (history.isEmpty()) return
    val maxPrice = history.maxOrNull() ?: 1.0
    val minPrice = history.minOrNull() ?: 0.0
    val range    = (maxPrice - minPrice).coerceAtLeast(1.0)
    val days     = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BgCard)
            .border(BorderStroke(0.5.dp, BorderSubtle), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(itemName, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(80.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            history.forEachIndexed { i, price ->
                val fraction = ((price - minPrice) / range).toFloat().coerceIn(0.1f, 1f)
                val isLast   = i == history.lastIndex
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isLast) {
                        Text(
                            "₹${price.toInt()}",
                            color = GoldYellow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(2.dp))
                    } else Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .fillMaxWidth()
                            .fillMaxHeight(fraction)
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(if (isLast) GoldYellow else BgElevated)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            history.indices.forEach { i ->
                Text(days.getOrElse(i) { "" }, fontSize = 9.sp, color = TextHint,
                    modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}

// ─── Price Board Big Display ──────────────────────────────────────────────────

@Composable
fun PriceBoardItem(item: MandiItem, rrp: Double) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        shape    = RoundedCornerShape(16.dp),
        colors   = CardDefaults.cardColors(containerColor = BgCard),
        border   = BorderStroke(0.5.dp, BorderSubtle)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(item.emoji, fontSize = 30.sp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleLarge)
                Text("Buy @ ₹${item.mandiPricePerKg.toInt()}/kg", style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("SELL AT", style = MaterialTheme.typography.bodySmall)
                Text(
                    "₹${rrp.toInt()}",
                    color      = GoldYellow,
                    fontSize   = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("/kg", color = TextHint, fontSize = 11.sp)
            }
        }
    }
}

// ─── Gold Primary Button ──────────────────────────────────────────────────────

@Composable
fun GoldButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick   = onClick,
        modifier  = modifier.fillMaxWidth().height(52.dp),
        shape     = RoundedCornerShape(12.dp),
        colors    = ButtonDefaults.buttonColors(
            containerColor = GoldYellow,
            contentColor   = Color(0xFF111111)
        )
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
    }
}
