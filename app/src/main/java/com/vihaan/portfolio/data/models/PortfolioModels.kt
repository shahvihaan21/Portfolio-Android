package com.vihaan.portfolio.data.models

import androidx.annotation.DrawableRes

enum class LinkIconType {
    PORTFOLIO,
    VIRTUAL_CARD,
    GITHUB,
    LINKEDIN,
    INSTAGRAM,
    WHATSAPP,
    PROJECT,
    RESUME,
    EMAIL
}

enum class QrCategory(val displayTitle: String) {
    MAIN_IDENTITY("Main Identity"),
    SOCIAL_PROFILES("Social Profiles"),
    PROJECTS_AND_APPS("Projects & Applications"),
    OTHER_RESOURCES("Other Resources")
}

data class ProfileInfo(
    val fullName: String,
    val signatureName: String,
    val tagline: String,
    val copyright: String,
    val aboutEyebrow: String,
    val aboutSummary: String,
    val extendedBio: List<String>,
    @param:DrawableRes val avatarResId: Int
)

data class SocialLink(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String,
    val iconType: LinkIconType,
    @param:DrawableRes val thumbnailResId: Int? = null
)

data class ProjectItem(
    val id: String,
    val name: String,
    val quote: String,
    val description: String,
    val destinationUrl: String,
    val repositoryUrl: String? = null,
    val ctaLabel: String,
    val isFeatured: Boolean = false,
    @param:DrawableRes val imageResId: Int? = null
)

data class ContactInfo(
    val email: String,
    val mailtoUrl: String
)

data class CertificationItem(
    val id: String,
    val title: String,
    val issuer: String,
    val year: String
)

data class QrEntry(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val category: QrCategory,
    val destinationUrl: String,
    val iconType: LinkIconType,
    @param:DrawableRes val bundledQrAssetResId: Int? = null
)

data class PortfolioData(
    val profile: ProfileInfo,
    val primarySocialLinks: List<SocialLink>,
    val secondarySocialLinks: List<SocialLink>,
    val projects: List<ProjectItem>,
    val contact: ContactInfo,
    val certifications: List<CertificationItem>,
    val qrEntries: List<QrEntry>
)
