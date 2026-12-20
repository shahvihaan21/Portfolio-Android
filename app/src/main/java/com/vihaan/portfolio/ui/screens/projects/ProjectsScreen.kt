package com.vihaan.portfolio.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.vihaan.portfolio.data.models.PortfolioData
import com.vihaan.portfolio.data.models.ProjectItem
import com.vihaan.portfolio.ui.components.AtmosphericBackground
import com.vihaan.portfolio.ui.components.GlassCard
import com.vihaan.portfolio.ui.components.SecondaryTopBar
import com.vihaan.portfolio.ui.theme.PortfolioColors
import com.vihaan.portfolio.ui.theme.PortfolioTypography
import com.vihaan.portfolio.utils.IntentLauncher

@Composable
fun ProjectsScreen(
    data: PortfolioData,
    onOpenQrForUrl: (String) -> Unit,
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
                SecondaryTopBar(title = "Projects & Links", onBack = onBack)

                Text(
                    text = "APPLICATIONS & PROJECTS",
                    style = PortfolioTypography.PanelEyebrow
                )

                data.projects.forEach { project ->
                    val matchingQrId = data.qrEntries
                        .firstOrNull { it.destinationUrl == project.destinationUrl }
                        ?.id
                    ProjectDetailCard(
                        project = project,
                        onOpen = { IntentLauncher.openExternalUrl(context, project.destinationUrl) },
                        onOpenQr = matchingQrId?.let { qrId -> { onOpenQrForUrl(qrId) } }
                    )
                }

                if (data.certifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "CERTIFICATIONS",
                        style = PortfolioTypography.PanelEyebrow
                    )
                    data.certifications.forEach { cert ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = cert.title,
                                    style = PortfolioTypography.SocialCardTitle
                                )
                                Text(
                                    text = "${cert.issuer} · ${cert.year}",
                                    style = PortfolioTypography.SocialCardSubtitle
                                )
                            }
                        }
                    }
                }

                if (data.secondarySocialLinks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "MORE PROFILES & RESOURCES",
                        style = PortfolioTypography.PanelEyebrow
                    )
                    data.secondarySocialLinks.forEach { link ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp,
                            onClick = { IntentLauncher.openExternalUrl(context, link.url) },
                            contentDescription = "Open ${link.title}"
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = link.title,
                                        style = PortfolioTypography.SocialCardTitle
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = link.subtitle,
                                        style = PortfolioTypography.SocialCardSubtitle
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.NorthEast,
                                    contentDescription = null,
                                    tint = PortfolioColors.TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectDetailCard(
    project: ProjectItem,
    onOpen: () -> Unit,
    onOpenQr: (() -> Unit)?
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        onClick = onOpen,
        contentDescription = "Open ${project.name}"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (project.imageResId != null) {
                Image(
                    painter = painterResource(id = project.imageResId),
                    contentDescription = "${project.name} preview",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                )
            }

            Text(
                text = project.name,
                style = PortfolioTypography.ProjectTitle
            )
            Text(
                text = project.quote,
                style = PortfolioTypography.ProjectQuote
            )
            Text(
                text = project.description,
                style = PortfolioTypography.ProjectDescription
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = project.ctaLabel,
                        style = PortfolioTypography.ProjectCta
                    )
                    Icon(
                        imageVector = Icons.Rounded.NorthEast,
                        contentDescription = null,
                        tint = PortfolioColors.TextSilver,
                        modifier = Modifier.size(14.dp)
                    )
                }

                if (onOpenQr != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(PortfolioColors.CopyButtonBg)
                            .border(
                                1.dp,
                                PortfolioColors.CopyButtonBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable(onClick = onOpenQr)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.QrCode2,
                            contentDescription = "View ${project.name} QR",
                            tint = PortfolioColors.CopyButtonText,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "QR",
                            style = PortfolioTypography.CopyButton
                        )
                    }
                }
            }
        }
    }
}
