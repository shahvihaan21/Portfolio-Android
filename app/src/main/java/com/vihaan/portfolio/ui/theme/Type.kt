package com.vihaan.portfolio.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.vihaan.portfolio.R

val SoraFontFamily = FontFamily(
    Font(R.font.sora_semibold, FontWeight.SemiBold),
    Font(R.font.sora_bold, FontWeight.Bold)
)

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold)
)

val DmSansFontFamily = FontFamily(
    Font(R.font.dm_sans, FontWeight.Normal),
    Font(R.font.dm_sans, FontWeight.Medium),
    Font(R.font.dm_sans, FontWeight.SemiBold),
    Font(R.font.dm_sans, FontWeight.Bold)
)

val AlluraFontFamily = FontFamily(
    Font(R.font.allura_regular, FontWeight.Normal)
)

object PortfolioTypography {
    val ProfileName = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 31.sp,
        letterSpacing = (-1.12).sp,
        color = PortfolioColors.TextPrimary
    )

    val SocialCardTitle = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.5.sp,
        letterSpacing = (-0.22).sp,
        color = PortfolioColors.TextPrimary
    )

    val SocialCardSubtitle = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.2.sp,
        color = PortfolioColors.TextSecondary
    )

    val PanelEyebrow = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.76.sp,
        color = PortfolioColors.TextMuted
    )

    val SummaryBody = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 24.6.sp,
        letterSpacing = (-0.07).sp,
        color = PortfolioColors.TextSecondary
    )

    val ProjectTitle = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        letterSpacing = (-0.36).sp,
        color = PortfolioColors.TextPrimary
    )

    val ProjectQuote = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = PortfolioColors.AccentBright
    )

    val ProjectDescription = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 22.3.sp,
        color = PortfolioColors.TextSecondary
    )

    val ProjectCta = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 1.2.sp,
        color = PortfolioColors.TextSilver
    )

    val ContactLabel = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.88.sp,
        color = PortfolioColors.TextMuted
    )

    val ContactValue = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        color = PortfolioColors.TextPrimary
    )

    val CopyButton = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = PortfolioColors.CopyButtonText
    )

    val FooterSignature = TextStyle(
        fontFamily = AlluraFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 38.sp,
        lineHeight = 40.sp,
        color = PortfolioColors.TextSilver.copy(alpha = 0.84f)
    )

    val FooterTagline = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        letterSpacing = 0.24.sp,
        color = PortfolioColors.FooterTagline
    )

    val FooterCopyright = TextStyle(
        fontFamily = DmSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        color = PortfolioColors.FooterCopyright
    )
}
