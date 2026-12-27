package com.vihaan.portfolio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.vihaan.portfolio.ui.theme.PortfolioColors

/**
 * Renders the charcoal and deep-navy foundation with restrained neutral lighting for depth.
 */
@Composable
fun AtmosphericBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PortfolioColors.BgBase)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val topRadius = maxOf(width * 0.95f, height * 0.44f)
            val bottomRadius = maxOf(width * 0.95f, height * 0.44f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PortfolioColors.BgGlowTop,
                        PortfolioColors.BgGlowTopSoft,
                        Color.Transparent
                    ),
                    center = Offset(width * 0.5f, -height * 0.06f),
                    radius = topRadius
                ),
                radius = topRadius,
                center = Offset(width * 0.5f, -height * 0.06f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PortfolioColors.BgGlowCenter,
                        PortfolioColors.BgGlowCenterSoft,
                        Color.Transparent
                    ),
                    center = Offset(width * 0.5f, height * 0.48f),
                    radius = maxOf(width * 0.52f, height * 0.26f)
                ),
                radius = maxOf(width * 0.52f, height * 0.26f),
                center = Offset(width * 0.5f, height * 0.48f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        PortfolioColors.BgGlowBottom,
                        PortfolioColors.BgGlowBottomSoft,
                        Color.Transparent
                    ),
                    center = Offset(width * 0.5f, height * 1.06f),
                    radius = bottomRadius
                ),
                radius = bottomRadius,
                center = Offset(width * 0.5f, height * 1.06f)
            )
        }
        content()
    }
}
