package com.vihaan.portfolio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vihaan.portfolio.ui.theme.PortfolioColors

/**
 * Translucent teal glass card with a subtle border, pressed state and tactile feedback.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val bgBrush = if (isPressed && onClick != null) {
        Brush.linearGradient(
            colors = listOf(PortfolioColors.SurfacePressedTop, PortfolioColors.SurfacePressedBottom)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(PortfolioColors.SurfaceTop, PortfolioColors.SurfaceBottom)
        )
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = PortfolioColors.AccentBright.copy(alpha = 0.25f)),
            role = Role.Button,
            onClickLabel = contentDescription,
            onClick = {
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                onClick()
            }
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush, shape)
            .border(1.dp, PortfolioColors.BorderSubtle, shape)
            .drawBehind {
                // Subtle top inner reflection line matching inset 0 1px 0 rgba(196, 181, 253, 0.18)
                drawLine(
                    color = PortfolioColors.BorderHighlight,
                    start = Offset(cornerRadius.toPx() * 0.5f, 1.dp.toPx()),
                    end = Offset(size.width - cornerRadius.toPx() * 0.5f, 1.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .then(clickableModifier),
        content = content
    )
}
