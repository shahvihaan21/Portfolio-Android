package com.vihaan.portfolio

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.vihaan.portfolio.core.animation.OpeningIdentityTransitionHost
import com.vihaan.portfolio.core.navigation.PortfolioNavHost
import com.vihaan.portfolio.core.update.AppUpdateManager
import com.vihaan.portfolio.core.update.UpdateState
import com.vihaan.portfolio.data.PortfolioRepository
import com.vihaan.portfolio.data.UserPreferences
import com.vihaan.portfolio.data.UserPreferencesRepository
import com.vihaan.portfolio.ui.components.UpdateDialogHost
import com.vihaan.portfolio.ui.theme.VihaanPortfolioTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val repository by lazy { PortfolioRepository() }
    private val preferencesRepository by lazy { UserPreferencesRepository(applicationContext) }
    private val updateManager by lazy { AppUpdateManager(applicationContext, lifecycleScope) }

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
            val updateState by updateManager.state.collectAsStateWithLifecycle()

            val installerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == Activity.RESULT_CANCELED) {
                    updateManager.onInstallCancelledOrFailed("Installation was cancelled.")
                } else if (result.resultCode != Activity.RESULT_OK) {
                    updateManager.onInstallCancelledOrFailed("Installation did not complete.")
                }
            }

            val unknownSourcesLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                updateManager.onResumeFromSettings()
            }

            LaunchedEffect(Unit) {
                updateManager.checkForUpdates(manual = false)
            }

            LaunchedEffect(updateState) {
                val ready = updateState as? UpdateState.ReadyToInstall
                if (ready != null) {
                    installerLauncher.launch(updateManager.createInstallIntent(ready.apkFile))
                }
            }

            VihaanPortfolioTheme {
                OpeningIdentityTransitionHost(
                    animationsEnabled = preferences.openingAnimationEnabled,
                    reduceMotion = reduceMotion
                ) {
                    PortfolioNavHost(
                        repository = repository,
                        preferences = preferences,
                        updateState = updateState,
                        onCheckForUpdates = { updateManager.checkForUpdates(manual = true) },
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

                UpdateDialogHost(
                    state = updateState,
                    onUpdateNow = { release -> updateManager.startDownload(release) },
                    onLater = { updateManager.dismissForSession() },
                    onGrantInstallPermission = {
                        unknownSourcesLauncher.launch(
                            updateManager.createUnknownSourcesSettingsIntent()
                        )
                    },
                    onLaunchInstaller = { ready ->
                        installerLauncher.launch(updateManager.createInstallIntent(ready.apkFile))
                    },
                    onDismissStatus = { updateManager.resetStatus() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateManager.onResumeFromSettings()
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
