package com.vihaan.portfolio

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.vihaan.portfolio.core.animation.OpeningCardTransitionHost
import com.vihaan.portfolio.core.navigation.PortfolioNavHost
import com.vihaan.portfolio.core.qr.QrGenerator
import com.vihaan.portfolio.data.PortfolioConfig
import com.vihaan.portfolio.data.PortfolioRepository
import com.vihaan.portfolio.data.UserPreferences
import com.vihaan.portfolio.ui.theme.VihaanPortfolioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PortfolioUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun portfolioScreenRendersCoreIdentityAndCopyAction() {
        val repository = PortfolioRepository()
        composeRule.setContent {
            VihaanPortfolioTheme {
                OpeningCardTransitionHost(
                    animationsEnabled = false,
                    reduceMotion = true
                ) {
                    PortfolioNavHost(
                        repository = repository,
                        preferences = UserPreferences(openingAnimationEnabled = false),
                        onToggleOpeningAnimation = {},
                        onToggleShareLabel = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("Vihaan Shah").assertIsDisplayed()
        composeRule.onNodeWithText("GitHub").assertIsDisplayed()
        composeRule.onNodeWithText("LinkedIn").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Share portfolio").assertIsDisplayed()
        composeRule.onNodeWithText("QR Centre").assertIsDisplayed()
        composeRule.onNodeWithText("Projects").assertIsDisplayed()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("ABOUT").assertIsDisplayed()
        composeRule.onNodeWithText("Copy").performClick()
        composeRule.onNodeWithText("Copied").assertIsDisplayed()
    }

    @Test
    fun navigationAndPhase2RefinementsWork() {
        val repository = PortfolioRepository()
        composeRule.setContent {
            VihaanPortfolioTheme {
                PortfolioNavHost(
                    repository = repository,
                    preferences = UserPreferences(openingAnimationEnabled = false),
                    onToggleOpeningAnimation = {},
                    onToggleShareLabel = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription("Open QR Centre").performClick()
        composeRule.onNodeWithText("QR Centre").assertIsDisplayed()
        composeRule.onNodeWithText("Instagram").assertDoesNotExist()
        composeRule.onNodeWithText("Portfolio Android Repo").assertDoesNotExist()
        composeRule.onNodeWithText("Portfolio Website").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithContentDescription("Open Projects").performClick()
        composeRule.onNodeWithText("Projects & Links").assertIsDisplayed()
        composeRule.onNodeWithText("Vihaan Portfolio (Android)").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithContentDescription("Open Settings").performClick()
        composeRule.onNodeWithText("Settings & About").assertIsDisplayed()
        composeRule.onNodeWithText("Open Mobile Web Hub").assertDoesNotExist()
        composeRule.onNodeWithText("SOURCE CODE").assertIsDisplayed()
        composeRule.onNodeWithText("Technical Details").assertIsDisplayed()
        composeRule.onNodeWithText("Check for Updates").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Vihaan Shah").assertIsDisplayed()
    }

    @Test
    fun generatedQrBitmapDecodesToExpectedUrl() {
        val url = PortfolioConfig.MOBILE_HUB_URL
        val bitmap = QrGenerator.generateQrBitmap(url, 512)
        val decoded = QrGenerator.decodeQrBitmap(bitmap)
        assertEquals(url, decoded)
    }
}
