package com.sante.priceindex.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SanteTypography = Typography(
    displayLarge  = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 32.sp, color = TextPrimary),
    displayMedium = TextStyle(fontWeight = FontWeight.Bold,   fontSize = 26.sp, color = TextPrimary),
    headlineLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 22.sp, color = TextPrimary),
    headlineMedium= TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = TextPrimary),
    titleLarge    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 16.sp, color = TextPrimary),
    titleMedium   = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TextSecondary),
    bodyLarge     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, color = TextPrimary),
    bodyMedium    = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, color = TextSecondary),
    bodySmall     = TextStyle(fontWeight = FontWeight.Normal, fontSize = 12.sp, color = TextHint),
    labelLarge    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 13.sp, color = GoldYellow),
    labelSmall    = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, color = TextSecondary),
)

private val SanteDarkColorScheme = darkColorScheme(
    primary         = GoldYellow,
    onPrimary       = Color(0xFF111111),
    primaryContainer= Color(0xFF2A2600),
    secondary       = PriceGreen,
    onSecondary     = Color(0xFF111111),
    background      = BgBase,
    onBackground    = TextPrimary,
    surface         = BgSurface,
    onSurface       = TextPrimary,
    surfaceVariant  = BgCard,
    onSurfaceVariant= TextSecondary,
    outline         = BorderNormal,
    error           = PriceRed,
)

@Composable
fun SantePriceIndexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SanteDarkColorScheme,
        typography  = SanteTypography,
        content     = content
    )
}
