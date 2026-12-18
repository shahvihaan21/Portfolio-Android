package com.vihaan.portfolio.core.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vihaan.portfolio.core.update.UpdateState
import com.vihaan.portfolio.data.PortfolioRepository
import com.vihaan.portfolio.data.UserPreferences
import com.vihaan.portfolio.ui.screens.PortfolioScreen
import com.vihaan.portfolio.ui.screens.ProjectsScreen
import com.vihaan.portfolio.ui.screens.QRScreen
import com.vihaan.portfolio.ui.screens.SettingsScreen

object PortfolioRoutes {
    const val PORTFOLIO = "portfolio"
    const val QR = "qr"
    const val QR_WITH_ARG = "qr?entryId={entryId}"
    const val PROJECTS = "projects"
    const val SETTINGS = "settings"

    fun qrRoute(entryId: String? = null): String =
        if (entryId.isNullOrBlank()) QR else "$QR?entryId=$entryId"
}

@Composable
fun PortfolioNavHost(
    repository: PortfolioRepository,
    preferences: UserPreferences,
    updateState: UpdateState = UpdateState.Idle,
    onCheckForUpdates: () -> Unit = {},
    onToggleOpeningAnimation: (Boolean) -> Unit,
    onToggleShareLabel: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val data = repository.getPortfolioData()

    NavHost(
        navController = navController,
        startDestination = PortfolioRoutes.PORTFOLIO,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() }
    ) {
        composable(PortfolioRoutes.PORTFOLIO) {
            PortfolioScreen(
                data = data,
                onOpenQrCentre = { navController.navigate(PortfolioRoutes.qrRoute()) },
                onOpenProjects = { navController.navigate(PortfolioRoutes.PROJECTS) },
                onOpenSettings = { navController.navigate(PortfolioRoutes.SETTINGS) }
            )
        }

        composable(
            route = PortfolioRoutes.QR_WITH_ARG,
            arguments = listOf(
                navArgument("entryId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getString("entryId")
            QRScreen(
                entries = data.qrEntries,
                initialEntryId = entryId,
                includeLabelInSharedQr = preferences.includeLabelInSharedQr,
                onBack = { navController.popBackStack() }
            )
        }

        composable(PortfolioRoutes.PROJECTS) {
            ProjectsScreen(
                data = data,
                onOpenQrForUrl = { entryId ->
                    navController.navigate(PortfolioRoutes.qrRoute(entryId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(PortfolioRoutes.SETTINGS) {
            SettingsScreen(
                preferences = preferences,
                updateState = updateState,
                onCheckForUpdates = onCheckForUpdates,
                onToggleOpeningAnimation = onToggleOpeningAnimation,
                onToggleShareLabel = onToggleShareLabel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
