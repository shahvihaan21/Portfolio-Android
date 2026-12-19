package com.vihaan.portfolio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vihaan.portfolio.core.update.AppReleaseInfo
import com.vihaan.portfolio.core.update.UpdateState
import com.vihaan.portfolio.ui.theme.DmSansFontFamily
import com.vihaan.portfolio.ui.theme.PortfolioColors
import com.vihaan.portfolio.ui.theme.PortfolioTypography
import com.vihaan.portfolio.ui.theme.SoraFontFamily
import java.util.Locale

@Composable
fun UpdateDialogHost(
    state: UpdateState,
    onUpdateNow: (AppReleaseInfo) -> Unit,
    onLater: () -> Unit,
    onGrantInstallPermission: () -> Unit,
    onLaunchInstaller: (UpdateState.ReadyToInstall) -> Unit,
    onDismissStatus: () -> Unit
) {
    when (state) {
        is UpdateState.UpdateAvailable -> {
            UpdatePromptDialog(
                title = "Update Available",
                subtitle = "Version ${state.release.versionName} (${state.release.tagName})",
                body = state.release.releaseNotes,
                primaryLabel = "UPDATE NOW",
                secondaryLabel = "LATER",
                onPrimary = { onUpdateNow(state.release) },
                onSecondary = onLater
            )
        }

        is UpdateState.Downloading -> {
            DownloadProgressDialog(state = state)
        }

        is UpdateState.PermissionRequired -> {
            UpdatePromptDialog(
                title = "Allow App Installs",
                subtitle = "Permission required to install ${state.release.versionName}",
                body = "Android requires you to allow installing apps from this source before the package installer can open.",
                primaryLabel = "OPEN SETTINGS",
                secondaryLabel = "CANCEL",
                onPrimary = onGrantInstallPermission,
                onSecondary = onDismissStatus
            )
        }

        is UpdateState.ReadyToInstall -> {
            UpdatePromptDialog(
                title = "Ready to Install",
                subtitle = "Verified ${state.release.versionName}",
                body = "The update package passed SHA-256 verification. Tap INSTALL to open Android's package installer.",
                primaryLabel = "INSTALL",
                secondaryLabel = "LATER",
                onPrimary = { onLaunchInstaller(state) },
                onSecondary = onDismissStatus
            )
        }

        is UpdateState.Error -> {
            UpdatePromptDialog(
                title = "Update Notice",
                subtitle = state.release?.let { "Version ${it.versionName}" } ?: "Update Check",
                body = state.message,
                primaryLabel = if (state.release != null) "RETRY" else "OK",
                secondaryLabel = if (state.release != null) "LATER" else null,
                onPrimary = {
                    val rel = state.release
                    if (rel != null) onUpdateNow(rel) else onDismissStatus()
                },
                onSecondary = onDismissStatus
            )
        }

        UpdateState.Idle,
        UpdateState.Checking,
        UpdateState.UpToDate -> Unit
    }
}

@Composable
private fun UpdatePromptDialog(
    title: String,
    subtitle: String,
    body: String,
    primaryLabel: String,
    secondaryLabel: String?,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit
) {
    Dialog(
        onDismissRequest = onSecondary,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        GlassCard(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            cornerRadius = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PortfolioColors.BgBase.copy(alpha = 0.92f))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = subtitle.uppercase(),
                    style = PortfolioTypography.PanelEyebrow
                )
                Text(
                    text = title,
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = PortfolioColors.TextPrimary
                )
                Text(
                    text = body,
                    style = PortfolioTypography.SummaryBody
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                ) {
                    if (secondaryLabel != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PortfolioColors.ContactItemBg)
                                .border(
                                    1.dp,
                                    PortfolioColors.ContactItemBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable(onClick = onSecondary)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = secondaryLabel,
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = PortfolioColors.TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(PortfolioColors.AccentBright)
                            .clickable(onClick = onPrimary)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = primaryLabel,
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = PortfolioColors.BgBase
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadProgressDialog(state: UpdateState.Downloading) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        GlassCard(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            cornerRadius = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PortfolioColors.BgBase.copy(alpha = 0.94f))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "DOWNLOADING UPDATE",
                    style = PortfolioTypography.PanelEyebrow
                )
                Text(
                    text = "Version ${state.release.versionName}",
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = PortfolioColors.TextPrimary
                )
                if (state.progress != null) {
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = PortfolioColors.AccentBright,
                        trackColor = PortfolioColors.ContactItemBg
                    )
                    val pct = (state.progress * 100).toInt()
                    val mbDownloaded = String.format(Locale.US, "%.1f MB", state.bytesDownloaded / (1024f * 1024f))
                    Text(
                        text = "$pct% · $mbDownloaded",
                        style = PortfolioTypography.SocialCardSubtitle
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = PortfolioColors.AccentBright,
                        trackColor = PortfolioColors.ContactItemBg
                    )
                    Text(
                        text = "Preparing download…",
                        style = PortfolioTypography.SocialCardSubtitle
                    )
                }
            }
        }
    }
}
