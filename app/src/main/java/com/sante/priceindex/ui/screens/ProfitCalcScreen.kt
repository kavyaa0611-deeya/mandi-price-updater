package com.sante.priceindex.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sante.priceindex.model.MandiItem
import com.sante.priceindex.model.ProfitCalcResult
import com.sante.priceindex.ui.components.*
import com.sante.priceindex.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfitCalcScreen(
    items: List<MandiItem>,
    selectedItem: MandiItem?,
    qty: Double,
    transport: Double,
    waste: Double,
    margin: Double,
    result: ProfitCalcResult?,
    onItemSelect: (MandiItem) -> Unit,
    onQtyChange: (Double) -> Unit,
    onTransportChange: (Double) -> Unit,
    onWasteChange: (Double) -> Unit,
    onMarginChange: (Double) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader("Profit Calculator", "Find your ideal selling price")

        // Item selector dropdown
        Card(
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = BgCard),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderSubtle)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Select Item", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 6.dp))
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = selectedItem?.let { "${it.emoji} ${it.name}" } ?: "Choose item…",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        shape  = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor    = GoldYellow,
                            unfocusedBorderColor  = BorderNormal,
                            focusedTextColor      = TextPrimary,
                            unfocusedTextColor    = TextPrimary,
                            focusedContainerColor = BgCard,
                            unfocusedContainerColor = BgCard,
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(BgElevated)
                    ) {
                        items.forEach { item ->
                            DropdownMenuItem(
                                text = { Text("${item.emoji} ${item.name}  —  ₹${item.mandiPricePerKg.toInt()}/kg", color = TextPrimary) },
                                onClick = { onItemSelect(item); expanded = false }
                            )
                        }
                    }
                }
            }
        }

        // Inputs card
        Card(
            shape  = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = BgCard),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderSubtle)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Input Costs", color = GoldYellow, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp))

                var qtyText       by remember(qty)       { mutableStateOf(qty.toString()) }
                var transText     by remember(transport)  { mutableStateOf(transport.toString()) }
                var wasteText     by remember(waste)      { mutableStateOf(waste.toString()) }
                var marginText    by remember(margin)     { mutableStateOf(margin.toString()) }

                LabelledInput("Quantity Bought", qtyText, { qtyText = it; it.toDoubleOrNull()?.let(onQtyChange) }, "kg")
                LabelledInput("Transport Cost",  transText, { transText = it; it.toDoubleOrNull()?.let(onTransportChange) }, "₹")
                LabelledInput("Waste / Spoilage", wasteText, { wasteText = it; it.toDoubleOrNull()?.let(onWasteChange) }, "%")
                LabelledInput("Target Profit Margin", marginText, { marginText = it; it.toDoubleOrNull()?.let(onMarginChange) }, "%")
            }
        }

        // Result card
        if (result != null) {
            ResultCard(result)
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ResultCard(result: ProfitCalcResult) {
    Card(
        shape  = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderSubtle)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Calculation Result", color = GoldYellow, fontSize = 13.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 12.dp))

            ResultRow("Mandi Cost",        "₹${fmt(result.mandiTotal)}")
            ResultRow("Sellable Qty",       "${fmt(result.sellableQty)} kg")
            ResultRow("Effective Cost/kg",  "₹${fmt(result.effectiveCostPerKg)}")
            ResultRow("Profit/kg",          "₹${fmt(result.profitPerKg)}", valueColor = PriceGreen)

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BorderSubtle)

            // Big RRP
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1600))
                    .border(1.dp, GoldYellow.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(vertical = 16.dp),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    Text("RECOMMENDED RETAIL PRICE", color = GoldYellow.copy(alpha = 0.7f),
                        fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("₹${fmt(result.recommendedRetailPrice)}/kg",
                        color = GoldYellow, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard("Gross Profit", "₹${fmt(result.grossProfit)}", PriceGreen, Modifier.weight(1f))
                MetricCard("Net Profit",   "₹${fmt(result.netProfit)}",
                    if (result.netProfit >= 0) PriceGreen else PriceRed, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun MetricCard(label: String, value: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgElevated)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Text(value, color = color, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

private fun fmt(v: Double) = String.format(Locale.getDefault(), "%.1f", v)
