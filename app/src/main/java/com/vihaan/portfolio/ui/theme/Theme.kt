package com.vihaan.portfolio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val PortfolioDarkColorScheme = darkColorScheme(
    primary = PortfolioColors.AccentBright,
    onPrimary = PortfolioColors.BgBase,
    background = PortfolioColors.BgBase,
    onBackground = PortfolioColors.TextPrimary,
    surface = PortfolioColors.SurfaceBottom,
    onSurface = PortfolioColors.TextPrimary,
    surfaceVariant = PortfolioColors.ContactItemBg,
    onSurfaceVariant = PortfolioColors.TextSecondary,
    outline = PortfolioColors.BorderSubtle
)

@Composable
fun VihaanPortfolioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PortfolioDarkColorScheme,
        content = content
    )
}
