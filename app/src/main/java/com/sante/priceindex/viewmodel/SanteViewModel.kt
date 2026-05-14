package com.sante.priceindex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sante.priceindex.data.MandiRepository
import com.sante.priceindex.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AppUiState(
    val items: List<MandiItem>          = emptyList(),
    val isLoading: Boolean              = true,
    val lastUpdated: String             = "",
    // Profit calculator state
    val calcSelectedItem: MandiItem?    = null,
    val calcQty: Double                 = 10.0,
    val calcTransport: Double           = 30.0,
    val calcWastePct: Double            = 10.0,
    val calcMarginPct: Double           = 20.0,
    val calcResult: ProfitCalcResult?   = null,
)

class SanteViewModel(
    private val repository: MandiRepository = MandiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init { loadPrices() }

    private fun loadPrices() {
        viewModelScope.launch {
            repository.getMandiItems().collect { items ->
                val now = java.text.SimpleDateFormat("dd-MMM-yyyy, hh:mm a", java.util.Locale.getDefault())
                    .format(java.util.Date())
                _uiState.update {
                    it.copy(
                        items        = items,
                        isLoading    = false,
                        lastUpdated  = now,
                        calcSelectedItem = it.calcSelectedItem ?: items.firstOrNull()
                    )
                }
                recalculate()
            }
        }
    }

    fun selectCalcItem(item: MandiItem) {
        _uiState.update { it.copy(calcSelectedItem = item) }
        recalculate()
    }

    fun updateQty(v: Double)       { _uiState.update { it.copy(calcQty = v) };       recalculate() }
    fun updateTransport(v: Double) { _uiState.update { it.copy(calcTransport = v) };  recalculate() }
    fun updateWaste(v: Double)     { _uiState.update { it.copy(calcWastePct = v) };   recalculate() }
    fun updateMargin(v: Double)    { _uiState.update { it.copy(calcMarginPct = v) };  recalculate() }

    private fun recalculate() {
        val s = _uiState.value
        val item = s.calcSelectedItem ?: return
        val result = calculateProfit(
            ProfitCalcInput(
                item            = item,
                quantityKg      = s.calcQty,
                transportCost   = s.calcTransport,
                wastePct        = s.calcWastePct,
                targetMarginPct = s.calcMarginPct
            )
        )
        _uiState.update { it.copy(calcResult = result) }
    }

    fun getTrendHistory(itemId: String) = repository.getTrendHistory(itemId)
}
