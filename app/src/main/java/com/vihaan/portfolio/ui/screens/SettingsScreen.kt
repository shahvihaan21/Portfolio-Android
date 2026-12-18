package com.vihaan.portfolio.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.vihaan.portfolio.BuildConfig
import com.vihaan.portfolio.data.PortfolioConfig
import com.vihaan.portfolio.data.UserPreferences
import com.vihaan.portfolio.ui.components.AtmosphericBackground
import com.vihaan.portfolio.ui.components.GlassCard
import com.vihaan.portfolio.ui.theme.PortfolioColors
import com.vihaan.portfolio.ui.theme.PortfolioTypography
import com.vihaan.portfolio.utils.IntentLauncher

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onToggleOpeningAnimation: (Boolean) -> Unit,
    onToggleShareLabel: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    AtmosphericBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    top = statusBarTop + 14.dp,
                    bottom = navBarBottom + 36.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                SecondaryTopBar(title = "Settings & About", onBack = onBack)

                Text(
                    text = "PREFERENCES",
                    style = PortfolioTypography.PanelEyebrow
                )

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PreferenceToggleRow(
                            title = "Opening Card Animation",
                            subtitle = "Animate the visiting card on app launch",
                            checked = preferences.openingAnimationEnabled,
                            onCheckedChange = onToggleOpeningAnimation
                        )
                        PreferenceToggleRow(
                            title = "Labelled QR Exports",
                            subtitle = "Include title & category when saving or sharing QR images",
                            checked = preferences.includeLabelInSharedQr,
                            onCheckedChange = onToggleShareLabel
                        )
                    }
                }

                Text(
                    text = "APPLICATION",
                    style = PortfolioTypography.PanelEyebrow
                )

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoRow("Application", "Vihaan")
                        InfoRow("Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                        InfoRow("Package", BuildConfig.APPLICATION_ID)
                        InfoRow("Build Type", BuildConfig.BUILD_TYPE)
                    }
                }

                Text(
                    text = "PRIVACY & ABOUT",
                    style = PortfolioTypography.PanelEyebrow
                )

                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "This application is a self-contained, offline-capable personal portfolio for Vihaan Shah. It does not collect analytics, require accounts, or make background network requests. QR codes are generated locally on-device and encode public HTTPS destinations.",
                            style = PortfolioTypography.SummaryBody
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ExternalLinkRow(
                            label = "Open Mobile Web Hub",
                            onClick = {
                                IntentLauncher.openExternalUrl(
                                    context,
                                    PortfolioConfig.MOBILE_HUB_URL
                                )
                            }
                        )
                        ExternalLinkRow(
                            label = "View Source on GitHub",
                            onClick = {
                                IntentLauncher.openExternalUrl(
                                    context,
                                    PortfolioConfig.PORTFOLIO_ANDROID_REPO_URL
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = PortfolioTypography.SocialCardTitle)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = PortfolioTypography.SocialCardSubtitle)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PortfolioColors.BgBase,
                checkedTrackColor = PortfolioColors.AccentBright,
                uncheckedThumbColor = PortfolioColors.TextMuted,
                uncheckedTrackColor = PortfolioColors.ContactItemBg
            )
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = PortfolioTypography.SocialCardSubtitle, color = PortfolioColors.TextMuted)
        Text(text = value, style = PortfolioTypography.SocialCardSubtitle, color = PortfolioColors.TextPrimary)
    }
}

@Composable
private fun ExternalLinkRow(label: String, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 12.dp,
        onClick = onClick,
        contentDescription = label
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = PortfolioTypography.CopyButton)
            Icon(
                imageVector = Icons.Rounded.NorthEast,
                contentDescription = null,
                tint = PortfolioColors.TextSilver,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
