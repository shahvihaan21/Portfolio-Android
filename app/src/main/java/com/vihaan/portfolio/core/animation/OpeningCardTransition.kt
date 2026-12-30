package com.vihaan.portfolio.core.animation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vihaan.portfolio.ui.theme.PortfolioColors
import kotlinx.coroutines.delay

/**
 * Minimal identity reveal inspired by the supplied 5-second reference clip.
 * The name is revealed in two lines on black, then transitions to the portfolio.
 * The existing preference and system reduced-motion setting are respected.
 */
@Composable
fun OpeningIdentityTransitionHost(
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

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    val overlayAlpha = remember { Animatable(1f) }
    val contentAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(420)
        "Vihaan".forEach { character ->
            firstName += character
            delay(135)
        }
        delay(430)
        "Shah".forEach { character ->
            lastName += character
            delay(165)
        }
        delay(1250)

        // Fade the identity screen away while the portfolio comes into view.
        kotlinx.coroutines.coroutineScope {
            val fadeOverlay = launch {
                overlayAlpha.animateTo(
                    0f,
                    animationSpec = tween(480, easing = FastOutSlowInEasing)
                )
            }
            val revealPortfolio = launch {
                contentAlpha.animateTo(
                    1f,
                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                )
            }
            fadeOverlay.join()
            revealPortfolio.join()
        }
        introCompleted = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PortfolioColors.BgBase)
                .let { it },
            contentAlignment = Alignment.Center
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f)))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = firstName,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Light,
                    fontSize = 58.sp,
                    letterSpacing = (-2.2).sp,
                    lineHeight = 66.sp,
                    color = Color(0xFFD0D0D0),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = lastName,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Light,
                    fontSize = 58.sp,
                    letterSpacing = (-2.2).sp,
                    lineHeight = 66.sp,
                    color = Color(0xFFD0D0D0),
                    textAlign = TextAlign.Center
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PortfolioColors.BgBase)
                .let { it }
                .then(Modifier),
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f * overlayAlpha.value)))
            Box(modifier = Modifier.fillMaxSize().let { it }) {
                content()
            }
        }
    }
}
