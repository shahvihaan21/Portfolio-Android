package com.vihaan.portfolio

import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vihaan.portfolio.core.animation.OpeningCardTransitionHost
import com.vihaan.portfolio.core.navigation.PortfolioNavHost
import com.vihaan.portfolio.data.PortfolioRepository
import com.vihaan.portfolio.data.UserPreferences
import com.vihaan.portfolio.data.UserPreferencesRepository
import com.vihaan.portfolio.ui.theme.VihaanPortfolioTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val repository by lazy { PortfolioRepository() }
    private val preferencesRepository by lazy { UserPreferencesRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val reduceMotion = isSystemAnimatorDisabled()

        setContent {
            val scope = rememberCoroutineScope()
            val prefsFlow = remember { preferencesRepository.preferences }
            val preferences by prefsFlow.collectAsStateWithLifecycle(initialValue = UserPreferences())

            VihaanPortfolioTheme {
                OpeningCardTransitionHost(
                    animationsEnabled = preferences.openingAnimationEnabled,
                    reduceMotion = reduceMotion
                ) {
                    PortfolioNavHost(
                        repository = repository,
                        preferences = preferences,
                        onToggleOpeningAnimation = { enabled ->
                            scope.launch {
                                preferencesRepository.setOpeningAnimationEnabled(enabled)
                            }
                        },
                        onToggleShareLabel = { enabled ->
                            scope.launch {
                                preferencesRepository.setIncludeLabelInSharedQr(enabled)
                            }
                        }
                    )
                }
            }
        }
    }

    private fun isSystemAnimatorDisabled(): Boolean {
        val scale = try {
            Settings.Global.getFloat(
                contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Exception) {
            1f
        }
        return scale == 0f
    }
}
