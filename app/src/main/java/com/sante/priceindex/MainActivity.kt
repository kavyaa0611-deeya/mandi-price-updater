package com.sante.priceindex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sante.priceindex.ui.screens.*
import com.sante.priceindex.ui.theme.*
import com.sante.priceindex.viewmodel.SanteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SantePriceIndexTheme {
                SanteApp()
            }
        }
    }
}

enum class Tab(val label: String, val icon: String) {
    WATCH("Watch",  "👁"),
    CALC ("Calc",   "🧮"),
    BOARD("Board",  "📋"),
    TRENDS("Trends","📊")
}

@Composable
fun SanteApp(vm: SanteViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(Tab.WATCH) }

    Scaffold(
        containerColor = BgBase,
        topBar         = { SanteTopBar() },
        bottomBar      = {
            SanteBottomBar(
                selected  = selectedTab,
                onSelect  = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState  = selectedTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            label = "tab_transition"
        ) { tab ->
            when (tab) {
                Tab.WATCH  -> PriceWatchScreen(
                    items       = state.items,
                    isLoading   = state.isLoading,
                    lastUpdated = state.lastUpdated
                )
                Tab.CALC   -> ProfitCalcScreen(
                    items          = state.items,
                    selectedItem   = state.calcSelectedItem,
                    qty            = state.calcQty,
                    transport      = state.calcTransport,
                    waste          = state.calcWastePct,
                    margin         = state.calcMarginPct,
                    result         = state.calcResult,
                    onItemSelect   = vm::selectCalcItem,
                    onQtyChange    = vm::updateQty,
                    onTransportChange = vm::updateTransport,
                    onWasteChange  = vm::updateWaste,
                    onMarginChange = vm::updateMargin,
                )
                Tab.BOARD  -> PriceBoardScreen(items = state.items)
                Tab.TRENDS -> TrendsScreen(
                    items           = state.items,
                    getTrendHistory = vm::getTrendHistory
                )
            }
        }
    }
}

// ─── Top Bar ──────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SanteTopBar() {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GoldYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Text("S", color = Color(0xFF111111), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                }
                Column {
                    Text("Sante-Price Index", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("Vendor Intelligence Tool", color = TextHint, fontSize = 11.sp)
                }
            }
        },
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(PriceGreen.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("● Live", color = PriceGreen, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BgSurface,
            titleContentColor = TextPrimary
        )
    )
}

// ─── Bottom Navigation Bar ────────────────────────────────────────────────────

@Composable
fun SanteBottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    NavigationBar(
        containerColor = BgSurface,
        tonalElevation = 0.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
    ) {
        Tab.values().forEach { tab ->
            val isSelected = tab == selected
            NavigationBarItem(
                selected = isSelected,
                onClick  = { onSelect(tab) },
                icon     = {
                    Text(tab.icon, fontSize = if (isSelected) 22.sp else 18.sp)
                },
                label    = {
                    Text(
                        tab.label,
                        fontSize   = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = GoldYellow,
                    selectedTextColor   = GoldYellow,
                    unselectedIconColor = TextHint,
                    unselectedTextColor = TextHint,
                    indicatorColor      = GoldYellow.copy(alpha = 0.12f)
                )
            )
        }
    }
}
