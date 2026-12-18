package com.vihaan.portfolio.core.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vihaan.portfolio.ui.theme.DmSansFontFamily
import com.vihaan.portfolio.ui.theme.PortfolioColors
import com.vihaan.portfolio.ui.theme.SoraFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Opening experience: a digital visiting card flows upwards from below the viewport into its
 * resting position, then fades into the interactive main portfolio screen (900–1300 ms total).
 *
 * Uses [rememberSaveable] so rotation or recomposition never replays the intro, and respects
 * [reduceMotion] / OS animator scale preferences.
 */
@Composable
fun OpeningCardTransitionHost(
    animationsEnabled: Boolean,
    reduceMotion: Boolean,
    content: @Composable () -> Unit
) {
    val shouldSkip = !animationsEnabled || reduceMotion
    var introCompleted by rememberSaveable { mutableStateOf(shouldSkip) }

    if (introCompleted) {
        content()
        return
    }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }

    // Stage A: card starts below visible screen; main portfolio starts hidden
    val cardOffsetY = remember { Animatable(screenHeightPx * 0.68f) }
    val cardScale = remember { Animatable(0.95f) }
    val cardAlpha = remember { Animatable(1f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Stage B: smooth upward flow with subtle spring physics (~650ms)
        val moveJob = launch {
            cardOffsetY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        val scaleJob = launch {
            cardScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
            )
        }
        moveJob.join()
        scaleJob.join()

        // Brief settle beat (~180ms)
        delay(180)

        // Stage C: cross-fade visiting card out as main portfolio fades in (~360ms)
        val fadeOutCard = launch {
            cardAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
            )
        }
        val fadeInPortfolio = launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
        fadeOutCard.join()
        fadeInPortfolio.join()

        // Stage D: remove overlay completely so no invisible touch blockers remain
        introCompleted = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(contentAlpha.value)
        ) {
            content()
        }

        if (cardAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PortfolioColors.BgBase.copy(alpha = cardAlpha.value))
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                VisitingCardSplashGraphic(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth()
                        .offset { IntOffset(0, cardOffsetY.value.roundToInt()) }
                        .scale(cardScale.value)
                        .graphicsLayer { alpha = cardAlpha.value }
                )
            }
        }
    }
}

@Composable
private fun VisitingCardSplashGraphic(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .aspectRatio(1.586f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        PortfolioColors.CardFaceStart,
                        PortfolioColors.CardFaceMid,
                        PortfolioColors.CardFaceEnd
                    )
                )
            )
            .border(1.dp, PortfolioColors.CardBorder, shape)
            .padding(24.dp)
    ) {
        // Decorative concentric orb in bottom-right matching virtual-card.vihaanlabs.workers.dev
        Box(
            modifier = Modifier
                .size(84.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 34.dp, y = 40.dp)
                .border(1.dp, PortfolioColors.CardCyan.copy(alpha = 0.24f), CircleShape)
                .padding(11.dp)
                .border(1.dp, PortfolioColors.CardViolet.copy(alpha = 0.25f), CircleShape)
                .padding(11.dp)
                .border(1.dp, PortfolioColors.CardCyan.copy(alpha = 0.30f), CircleShape)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DIGITAL CARD",
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.sp,
                    letterSpacing = 1.8.sp,
                    color = PortfolioColors.CardLabel
                )
                Text(
                    text = "VIHAAN SHAH",
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 9.sp,
                    letterSpacing = 1.8.sp,
                    color = PortfolioColors.CardCyan.copy(alpha = 0.8f)
                )
            }

            Column {
                Text(
                    text = "Vihaan Shah",
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 27.sp,
                    letterSpacing = (-1.1).sp,
                    color = Color(0xFFF4F8FF)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Business & Technology Student",
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp,
                    color = PortfolioColors.CardRole
                )
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PortfolioColors.CardCyan, PortfolioColors.CardViolet)
                            )
                        )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "PROFESSIONAL CARD",
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 9.sp,
                    letterSpacing = 1.5.sp,
                    color = PortfolioColors.CardMicro
                )
                Text(
                    text = "EST. 2026",
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 9.sp,
                    letterSpacing = 1.8.sp,
                    color = PortfolioColors.CardLabel
                )
            }
        }
    }
}
