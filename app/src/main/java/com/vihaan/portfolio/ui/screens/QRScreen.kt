package com.vihaan.portfolio.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vihaan.portfolio.core.qr.QrGenerator
import com.vihaan.portfolio.core.sharing.QrShareManager
import com.vihaan.portfolio.data.models.QrCategory
import com.vihaan.portfolio.data.models.QrEntry
import com.vihaan.portfolio.ui.components.AtmosphericBackground
import com.vihaan.portfolio.ui.components.GlassCard
import com.vihaan.portfolio.ui.theme.DmSansFontFamily
import com.vihaan.portfolio.ui.theme.PortfolioColors
import com.vihaan.portfolio.ui.theme.PortfolioTypography
import com.vihaan.portfolio.ui.theme.SoraFontFamily
import com.vihaan.portfolio.utils.IntentLauncher

@Composable
fun QRScreen(
    entries: List<QrEntry>,
    initialEntryId: String?,
    includeLabelInSharedQr: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var selectedEntry by remember(initialEntryId, entries) {
        mutableStateOf(initialEntryId?.let { id -> entries.firstOrNull { it.id == id } })
    }

    val heroEntry = remember(entries) {
        entries.firstOrNull { it.id == "qr_main_portfolio" } ?: entries.firstOrNull()
    }
    val grouped = remember(entries) {
        entries.groupBy { it.category }
    }

    fun buildExportBitmap(entry: QrEntry): Bitmap =
        if (includeLabelInSharedQr) {
            QrGenerator.createShareableCardBitmap(entry)
        } else {
            QrGenerator.generateQrBitmap(entry.destinationUrl, 1024)
        }

    fun handleSave(entry: QrEntry) {
        val result = QrShareManager.saveQrToGallery(context, buildExportBitmap(entry), entry)
        val msg = result.fold(
            onSuccess = { "Saved QR to Pictures/VihaanPortfolio" },
            onFailure = { "Unable to save QR image" }
        )
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    fun handleShare(entry: QrEntry) {
        val result = QrShareManager.shareQrImage(context, buildExportBitmap(entry), entry)
        result.onFailure {
            Toast.makeText(context, "Unable to share QR image", Toast.LENGTH_SHORT).show()
        }
    }

    fun handleCopy(entry: QrEntry) {
        if (IntentLauncher.copyToClipboard(context, entry.displayName, entry.destinationUrl)) {
            Toast.makeText(context, "Copied ${entry.displayName} URL", Toast.LENGTH_SHORT).show()
        }
    }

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
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                SecondaryTopBar(title = "QR Centre", onBack = onBack)

                if (heroEntry != null) {
                    HeroQrCard(
                        entry = heroEntry,
                        onFullscreen = { selectedEntry = heroEntry },
                        onShare = { handleShare(heroEntry) },
                        onSave = { handleSave(heroEntry) },
                        onCopy = { handleCopy(heroEntry) },
                        onOpen = { IntentLauncher.openExternalUrl(context, heroEntry.destinationUrl) }
                    )
                }

                QrCategory.entries.forEach { category ->
                    val items = grouped[category].orEmpty()
                    if (items.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = category.displayTitle.uppercase(),
                                style = PortfolioTypography.PanelEyebrow
                            )
                            items.forEach { entry ->
                                QrEntryRow(
                                    entry = entry,
                                    onClick = { selectedEntry = entry },
                                    onShare = { handleShare(entry) },
                                    onSave = { handleSave(entry) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedEntry?.let { entry ->
        FullScreenQrDialog(
            entry = entry,
            onDismiss = { selectedEntry = null },
            onSave = { handleSave(entry) },
            onShare = { handleShare(entry) },
            onCopy = { handleCopy(entry) },
            onOpen = { IntentLauncher.openExternalUrl(context, entry.destinationUrl) }
        )
    }
}

@Composable
fun SecondaryTopBar(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(PortfolioColors.SurfaceTop)
                .border(1.dp, PortfolioColors.BorderSubtle, CircleShape)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = PortfolioColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = title,
            fontFamily = SoraFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = (-0.5).sp,
            color = PortfolioColors.TextPrimary
        )
    }
}

@Composable
private fun HeroQrCard(
    entry: QrEntry,
    onFullscreen: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit
) {
    val qrBitmap = remember(entry.destinationUrl) {
        QrGenerator.generateQrBitmap(entry.destinationUrl, 512)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        onClick = onFullscreen,
        contentDescription = "View ${entry.displayName} QR full screen"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "PRIMARY PORTFOLIO QR",
                style = PortfolioTypography.PanelEyebrow
            )

            Box(
                modifier = Modifier
                    .size(188.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "${entry.displayName} QR Code",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = entry.displayName,
                    style = PortfolioTypography.ProjectTitle
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.destinationUrl,
                    style = PortfolioTypography.SocialCardSubtitle,
                    color = PortfolioColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QrActionChip(Icons.Rounded.Fullscreen, "Full", onFullscreen)
                QrActionChip(Icons.Rounded.Share, "Share", onShare)
                QrActionChip(Icons.Rounded.Download, "Save", onSave)
                QrActionChip(Icons.Rounded.ContentCopy, "Copy", onCopy)
                QrActionChip(Icons.AutoMirrored.Rounded.OpenInNew, "Open", onOpen)
            }
        }
    }
}

@Composable
private fun QrEntryRow(
    entry: QrEntry,
    onClick: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit
) {
    val thumbBitmap = remember(entry.destinationUrl) {
        QrGenerator.generateQrBitmap(entry.destinationUrl, 256)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        onClick = onClick,
        contentDescription = "View ${entry.displayName} QR"
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(4.dp)
            ) {
                Image(
                    bitmap = thumbBitmap.asImageBitmap(),
                    contentDescription = "${entry.displayName} QR preview",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.displayName,
                    style = PortfolioTypography.SocialCardTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = entry.subtitle,
                    style = PortfolioTypography.SocialCardSubtitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onSave, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Save ${entry.displayName} QR",
                    tint = PortfolioColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onShare, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Share ${entry.displayName} QR",
                    tint = PortfolioColors.AccentBright,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FullScreenQrDialog(
    entry: QrEntry,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit
) {
    val qrBitmap = remember(entry.destinationUrl) {
        QrGenerator.generateQrBitmap(entry.destinationUrl, 1024)
    }
    var showOriginalCardAsset by remember(entry.id) { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PortfolioColors.BgBase.copy(alpha = 0.96f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entry.category.displayTitle.uppercase(),
                        style = PortfolioTypography.PanelEyebrow
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(PortfolioColors.SurfaceTop)
                            .border(1.dp, PortfolioColors.BorderSubtle, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close full screen QR",
                            tint = PortfolioColors.TextPrimary
                        )
                    }
                }

                Text(
                    text = entry.displayName,
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = PortfolioColors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(if (showOriginalCardAsset) 0.dp else 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (showOriginalCardAsset && entry.bundledQrAssetResId != null) {
                        Image(
                            painter = painterResource(id = entry.bundledQrAssetResId),
                            contentDescription = "${entry.displayName} original QR card",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "${entry.displayName} QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                if (entry.bundledQrAssetResId != null) {
                    Text(
                        text = if (showOriginalCardAsset) "Switch to Standard QR" else "View Original Card QR",
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = PortfolioColors.AccentBright,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showOriginalCardAsset = !showOriginalCardAsset }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Text(
                    text = entry.destinationUrl,
                    style = PortfolioTypography.SocialCardSubtitle,
                    color = PortfolioColors.TextMuted,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    QrActionChip(Icons.Rounded.Share, "Share", onShare)
                    QrActionChip(Icons.Rounded.Download, "Save", onSave)
                    QrActionChip(Icons.Rounded.ContentCopy, "Copy", onCopy)
                    QrActionChip(Icons.AutoMirrored.Rounded.OpenInNew, "Open", onOpen)
                }
            }
        }
    }
}

@Composable
private fun QrActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PortfolioColors.CopyButtonBg)
            .border(1.dp, PortfolioColors.CopyButtonBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = PortfolioColors.CopyButtonText,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontFamily = DmSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = PortfolioColors.CopyButtonText
        )
    }
}
