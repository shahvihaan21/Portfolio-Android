package com.vihaan.portfolio.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vihaan.portfolio.data.models.LinkIconType
import com.vihaan.portfolio.data.models.PortfolioData
import com.vihaan.portfolio.data.models.ProjectItem
import com.vihaan.portfolio.data.models.SocialLink
import com.vihaan.portfolio.ui.components.AtmosphericBackground
import com.vihaan.portfolio.ui.components.GlassCard
import com.vihaan.portfolio.ui.theme.PortfolioColors
import com.vihaan.portfolio.ui.theme.PortfolioTypography
import com.vihaan.portfolio.utils.IntentLauncher
import kotlinx.coroutines.delay

/**
 * Primary portfolio screen reproducing https://linktree-replica.vihaanlabs.workers.dev/mobile/
 * with discreet top-right actions for QR Centre, Projects, and Settings.
 */
@Composable
fun PortfolioScreen(
    data: PortfolioData,
    onOpenQrCentre: () -> Unit,
    onOpenProjects: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var emailCopied by remember { mutableStateOf(false) }
    LaunchedEffect(emailCopied) {
        if (emailCopied) {
            delay(2000)
            emailCopied = false
        }
    }

    val featuredProject = remember(data.projects) {
        data.projects.firstOrNull { it.isFeatured } ?: data.projects.firstOrNull()
    }

    AtmosphericBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    top = statusBarTop + 12.dp,
                    bottom = navBarBottom + 44.dp,
                    start = 20.dp,
                    end = 20.dp
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Discreet utility controls in top-right without disturbing the mobile layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DiscreetUtilityButton(
                        icon = Icons.Rounded.QrCode2,
                        contentDescription = "Open QR Centre",
                        onClick = onOpenQrCentre
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    DiscreetUtilityButton(
                        icon = Icons.Rounded.WorkOutline,
                        contentDescription = "Open Projects",
                        onClick = onOpenProjects
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    DiscreetUtilityButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Open Settings",
                        onClick = onOpenSettings
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 1 & 2. Circular Profile Photo & Name
                IdentityHeader(
                    avatarResId = data.profile.avatarResId,
                    fullName = data.profile.fullName
                )

                Spacer(modifier = Modifier.height(26.dp))

                // 3. Side-by-Side Rectangular Clickable Social Cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    data.primarySocialLinks.forEach { link ->
                        SocialCard(
                            link = link,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { IntentLauncher.openExternalUrl(context, link.url) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // 4. Dedicated Summary Panel (ABOUT)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Text(
                            text = data.profile.aboutEyebrow,
                            style = PortfolioTypography.PanelEyebrow
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = data.profile.aboutSummary,
                            style = PortfolioTypography.SummaryBody
                        )
                    }
                }

                // 5. Featured Project (AirKeys)
                if (featuredProject != null) {
                    Spacer(modifier = Modifier.height(26.dp))
                    FeaturedProjectSection(
                        project = featuredProject,
                        onOpenProject = {
                            IntentLauncher.openExternalUrl(context, featuredProject.destinationUrl)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // 6. Contact Box Directly in Flow (GET IN TOUCH)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Text(
                            text = "GET IN TOUCH",
                            style = PortfolioTypography.PanelEyebrow
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PortfolioColors.ContactItemBg)
                                .border(
                                    1.dp,
                                    PortfolioColors.ContactItemBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable(
                                        role = Role.Button,
                                        onClickLabel = "Send email to ${data.contact.email}"
                                    ) {
                                        IntentLauncher.openExternalUrl(context, data.contact.mailtoUrl)
                                    }
                            ) {
                                Text(
                                    text = "EMAIL",
                                    style = PortfolioTypography.ContactLabel
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = data.contact.email,
                                    style = PortfolioTypography.ContactValue
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 64.dp, minHeight = 40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PortfolioColors.CopyButtonBg)
                                    .border(
                                        1.dp,
                                        PortfolioColors.CopyButtonBorder,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable(
                                        role = Role.Button,
                                        onClickLabel = "Copy email address ${data.contact.email}"
                                    ) {
                                        if (IntentLauncher.copyToClipboard(
                                                context,
                                                "Email",
                                                data.contact.email
                                            )
                                        ) {
                                            emailCopied = true
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (emailCopied) "Copied" else "Copy",
                                    style = PortfolioTypography.CopyButton
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                // 7. Signature Footer
                HorizontalDivider(
                    color = PortfolioColors.FooterDivider,
                    thickness = 1.dp
                )
                Spacer(modifier = Modifier.height(26.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = data.profile.signatureName,
                        style = PortfolioTypography.FooterSignature,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = data.profile.tagline,
                        style = PortfolioTypography.FooterTagline,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = data.profile.copyright,
                        style = PortfolioTypography.FooterCopyright,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscreetUtilityButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(PortfolioColors.SurfaceTop)
            .border(1.dp, PortfolioColors.BorderSubtle, CircleShape)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = PortfolioColors.TextSecondary,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun IdentityHeader(
    avatarResId: Int,
    fullName: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 108dp circular avatar with 6dp outer violet halo & 1dp border
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(PortfolioColors.AvatarHalo),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                PortfolioColors.AvatarBgTop,
                                PortfolioColors.AvatarBgBottom
                            )
                        )
                    )
                    .border(1.dp, PortfolioColors.AvatarBorder, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = avatarResId),
                    contentDescription = "Portrait of $fullName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.08f)
                        .clip(CircleShape)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                        .border(1.dp, PortfolioColors.AvatarInnerRing, CircleShape)
                )
            }
        }

        Text(
            text = fullName,
            style = PortfolioTypography.ProfileName,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SocialCard(
    link: SocialLink,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier
            .defaultMinSize(minHeight = 84.dp)
            .semantics { contentDescription = "${link.title}: ${link.subtitle}" },
        cornerRadius = 16.dp,
        onClick = onClick,
        contentDescription = "Open ${link.title}"
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (link.thumbnailResId != null) {
                    Image(
                        painter = painterResource(id = link.thumbnailResId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PortfolioColors.ThumbBg)
                            .border(1.dp, PortfolioColors.ThumbBorder, RoundedCornerShape(10.dp))
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = when (link.iconType) {
                            LinkIconType.GITHUB -> Icons.Rounded.Code
                            else -> Icons.AutoMirrored.Rounded.ArrowForward
                        },
                        contentDescription = null,
                        tint = PortfolioColors.AccentBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = link.title,
                        style = PortfolioTypography.SocialCardTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = link.subtitle,
                    style = PortfolioTypography.SocialCardSubtitle,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp)
                )
                Icon(
                    imageVector = Icons.Rounded.NorthEast,
                    contentDescription = null,
                    tint = PortfolioColors.TextMuted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedProjectSection(
    project: ProjectItem,
    onOpenProject: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "FEATURED PROJECT",
            style = PortfolioTypography.PanelEyebrow
        )
        Spacer(modifier = Modifier.height(12.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            onClick = onOpenProject,
            contentDescription = "Open ${project.name}"
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (project.imageResId != null) {
                    Image(
                        painter = painterResource(id = project.imageResId),
                        contentDescription = "${project.name} illustration",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                1.dp,
                                Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(12.dp)
                            )
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                        modifier = Modifier.padding(top = 4.dp),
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
                }
            }
        }
    }
}
