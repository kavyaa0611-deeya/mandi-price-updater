package com.sante.priceindex.model

data class MandiItem(
    val id: String,
    val name: String,
    val emoji: String,
    val mandiPricePerKg: Double,       // city mandi buy price
    val previousPrice: Double,          // yesterday's price
    val category: Category
) {
    val priceChange: Double get() = mandiPricePerKg - previousPrice
    val priceChangePct: Double get() = if (previousPrice > 0) (priceChange / previousPrice) * 100 else 0.0
    val trend: Trend get() = when {
        priceChangePct > 2  -> Trend.RISING
        priceChangePct < -2 -> Trend.FALLING
        else                -> Trend.STABLE
    }
}

enum class Category { VEGETABLE, FRUIT }

enum class Trend { RISING, STABLE, FALLING }

data class ProfitCalcInput(
    val item: MandiItem,
    val quantityKg: Double      = 10.0,
    val transportCost: Double   = 30.0,
    val wastePct: Double        = 10.0,
    val targetMarginPct: Double = 20.0
)

data class ProfitCalcResult(
    val mandiTotal: Double,
    val sellableQty: Double,
    val effectiveCostPerKg: Double,
    val profitPerKg: Double,
    val recommendedRetailPrice: Double,
    val grossProfit: Double,
    val netProfit: Double
)

fun calculateProfit(input: ProfitCalcInput): ProfitCalcResult {
    val mandiTotal       = input.item.mandiPricePerKg * input.quantityKg
    val sellableQty      = input.quantityKg * (1.0 - input.wastePct / 100.0)
    val effectiveCost    = (mandiTotal + input.transportCost) / sellableQty.coerceAtLeast(0.1)
    val profitPerKg      = effectiveCost * (input.targetMarginPct / 100.0)
    val rrp              = effectiveCost + profitPerKg
    val grossProfit      = profitPerKg * sellableQty
    val netProfit        = grossProfit - input.transportCost

    return ProfitCalcResult(
        mandiTotal            = mandiTotal,
        sellableQty           = sellableQty,
        effectiveCostPerKg    = effectiveCost,
        profitPerKg           = profitPerKg,
        recommendedRetailPrice = rrp,
        grossProfit           = grossProfit,
        netProfit             = netProfit
    )
}
