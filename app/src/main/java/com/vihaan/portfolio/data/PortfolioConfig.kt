package com.vihaan.portfolio.data

import com.vihaan.portfolio.R
import com.vihaan.portfolio.data.models.CertificationItem
import com.vihaan.portfolio.data.models.ContactInfo
import com.vihaan.portfolio.data.models.LinkIconType
import com.vihaan.portfolio.data.models.PortfolioData
import com.vihaan.portfolio.data.models.ProfileInfo
import com.vihaan.portfolio.data.models.ProjectItem
import com.vihaan.portfolio.data.models.QrCategory
import com.vihaan.portfolio.data.models.QrEntry
import com.vihaan.portfolio.data.models.SocialLink

/**
 * Single source of truth for all verified portfolio identity, link, project, and QR data.
 * Every URL and text string is sourced directly from Vihaan's three reference websites.
 */
object PortfolioConfig {

    const val MOBILE_HUB_URL = "https://linktree-replica.vihaanlabs.workers.dev/mobile/"
    const val DESKTOP_HUB_URL = "https://linktree-replica.vihaanlabs.workers.dev/"
    const val PORTFOLIO_WEB_URL = "https://linktree-replica.vihaanlabs.workers.dev/portfolio/"
    const val VIRTUAL_CARD_URL = "https://virtual-card.vihaanlabs.workers.dev/"
    const val RESUME_PDF_URL = "https://linktree-replica.vihaanlabs.workers.dev/Assets/resume.pdf"

    const val GITHUB_URL = "https://github.com/shahvihaan21"
    const val LINKEDIN_URL = "https://www.linkedin.com/in/vk-shah-6947863a5"
    const val INSTAGRAM_URL = "https://www.instagram.com/v_shah2007/"
    const val AIRKEYS_URL = "https://github.com/shahvihaan21/AirKeys"
    const val PORTFOLIO_ANDROID_REPO_URL = "https://github.com/shahvihaan21/TaskFlow-Android"

    const val EMAIL_ADDRESS = "shahvihaan39@gmail.com"
    const val EMAIL_MAILTO = "mailto:shahvihaan39@gmail.com"

    val data: PortfolioData = PortfolioData(
        profile = ProfileInfo(
            fullName = "Vihaan Shah",
            signatureName = "Vihaan",
            tagline = "Learning · Building · Exploring",
            copyright = "© 2026 Vihaan Shah",
            aboutEyebrow = "ABOUT",
            aboutSummary = "BBA student at Parul University interested in Business, Technology, Data Analytics, and Investing. I enjoy exploring new ideas, building practical projects, and understanding how technology can solve real-world problems. Always learning, experimenting, and improving through practical experience.",
            extendedBio = listOf(
                "Second Year BBA student at Parul University, Vadodara, passionate about Business, Technology, Analytics, and Investing.",
                "Experiences in international virtual exchange, student coordination, assisting international delegates, and building a local AI interface with Ollama."
            ),
            avatarResId = R.drawable.avatar_vihaan
        ),
        primarySocialLinks = listOf(
            SocialLink(
                id = "github",
                title = "GitHub",
                subtitle = "Explore my projects & experiments",
                url = GITHUB_URL,
                iconType = LinkIconType.GITHUB,
                thumbnailResId = R.drawable.thumb_github
            ),
            SocialLink(
                id = "linkedin",
                title = "LinkedIn",
                subtitle = "Professional profile & experience",
                url = LINKEDIN_URL,
                iconType = LinkIconType.LINKEDIN,
                thumbnailResId = R.drawable.thumb_linkedin
            )
        ),
        secondarySocialLinks = listOf(
            SocialLink(
                id = "instagram",
                title = "Instagram",
                subtitle = "Let's Chat \uD83D\uDE00",
                url = INSTAGRAM_URL,
                iconType = LinkIconType.INSTAGRAM
            ),
            SocialLink(
                id = "portfolio_web",
                title = "Portfolio",
                subtitle = "More about me",
                url = PORTFOLIO_WEB_URL,
                iconType = LinkIconType.PORTFOLIO
            ),
            SocialLink(
                id = "virtual_card",
                title = "Digital Visiting Card",
                subtitle = "Interactive two-sided card",
                url = VIRTUAL_CARD_URL,
                iconType = LinkIconType.VIRTUAL_CARD
            ),
            SocialLink(
                id = "resume",
                title = "Resume",
                subtitle = "Download PDF resume",
                url = RESUME_PDF_URL,
                iconType = LinkIconType.RESUME
            )
        ),
        projects = listOf(
            ProjectItem(
                id = "airkeys",
                name = "AirKeys",
                quote = "“Turn your laptop into a wireless keyboard for compatible devices.”",
                description = "AirKeys is a Windows-based application that lets you use your laptop keyboard to interact with compatible phones and other receiving devices through Bluetooth Low Energy (BLE).",
                destinationUrl = AIRKEYS_URL,
                repositoryUrl = AIRKEYS_URL,
                ctaLabel = "VIEW ON GITHUB",
                isFeatured = true,
                imageResId = R.drawable.project_airkeys
            ),
            ProjectItem(
                id = "portfolio_hub",
                name = "Linktree Replica & Portfolio Hub",
                quote = "“A central hub for projects, continuous learning, and professional profiles.”",
                description = "Mobile-first and desktop personal portfolio web hub hosted on Cloudflare Workers.",
                destinationUrl = MOBILE_HUB_URL,
                repositoryUrl = null,
                ctaLabel = "OPEN WEBSITE",
                isFeatured = false,
                imageResId = null
            ),
            ProjectItem(
                id = "virtual_card_web",
                name = "Digital Visiting Card",
                quote = "“Personal identity · digital card.”",
                description = "Interactive two-sided digital visiting card with instant QR code access for LinkedIn and WhatsApp.",
                destinationUrl = VIRTUAL_CARD_URL,
                repositoryUrl = null,
                ctaLabel = "OPEN CARD",
                isFeatured = false,
                imageResId = null
            ),
            ProjectItem(
                id = "vihaan_android",
                name = "Vihaan Portfolio (Android)",
                quote = "“Native Kotlin & Jetpack Compose personal identity application.”",
                description = "Offline-capable native Android portfolio reproducing the mobile hub experience with local QR generation and sharing.",
                destinationUrl = PORTFOLIO_ANDROID_REPO_URL,
                repositoryUrl = PORTFOLIO_ANDROID_REPO_URL,
                ctaLabel = "VIEW ON GITHUB",
                isFeatured = false,
                imageResId = null
            )
        ),
        contact = ContactInfo(
            email = EMAIL_ADDRESS,
            mailtoUrl = EMAIL_MAILTO
        ),
        certifications = listOf(
            CertificationItem(
                id = "student_buddy",
                title = "Student Buddy Coordinator",
                issuer = "Parul University",
                year = "2025 – 2026"
            )
        ),
        qrEntries = listOf(
            QrEntry(
                id = "qr_main_portfolio",
                displayName = "Main Portfolio",
                subtitle = "Mobile Linktree Replica Hub",
                category = QrCategory.MAIN_IDENTITY,
                destinationUrl = MOBILE_HUB_URL,
                iconType = LinkIconType.PORTFOLIO
            ),
            QrEntry(
                id = "qr_virtual_card",
                displayName = "Digital Visiting Card",
                subtitle = "Interactive 2-sided virtual card",
                category = QrCategory.MAIN_IDENTITY,
                destinationUrl = VIRTUAL_CARD_URL,
                iconType = LinkIconType.VIRTUAL_CARD
            ),
            QrEntry(
                id = "qr_linkedin",
                displayName = "LinkedIn",
                subtitle = "Connect on LinkedIn",
                category = QrCategory.SOCIAL_PROFILES,
                destinationUrl = LINKEDIN_URL,
                iconType = LinkIconType.LINKEDIN,
                bundledQrAssetResId = R.drawable.qr_card_linkedin
            ),
            QrEntry(
                id = "qr_github",
                displayName = "GitHub",
                subtitle = "Explore projects & experiments",
                category = QrCategory.SOCIAL_PROFILES,
                destinationUrl = GITHUB_URL,
                iconType = LinkIconType.GITHUB
            ),
            QrEntry(
                id = "qr_instagram",
                displayName = "Instagram",
                subtitle = "@v_shah2007",
                category = QrCategory.SOCIAL_PROFILES,
                destinationUrl = INSTAGRAM_URL,
                iconType = LinkIconType.INSTAGRAM
            ),
            QrEntry(
                id = "qr_airkeys",
                displayName = "AirKeys",
                subtitle = "BLE Wireless Keyboard (GitHub)",
                category = QrCategory.PROJECTS_AND_APPS,
                destinationUrl = AIRKEYS_URL,
                iconType = LinkIconType.PROJECT
            ),
            QrEntry(
                id = "qr_android_repo",
                displayName = "Portfolio Android Repo",
                subtitle = "Source repository on GitHub",
                category = QrCategory.PROJECTS_AND_APPS,
                destinationUrl = PORTFOLIO_ANDROID_REPO_URL,
                iconType = LinkIconType.PROJECT
            ),
            QrEntry(
                id = "qr_portfolio_web",
                displayName = "About & Certifications",
                subtitle = "Portfolio web page",
                category = QrCategory.OTHER_RESOURCES,
                destinationUrl = PORTFOLIO_WEB_URL,
                iconType = LinkIconType.PORTFOLIO
            ),
            QrEntry(
                id = "qr_desktop_hub",
                displayName = "Desktop Hub",
                subtitle = "Full Linktree Replica website",
                category = QrCategory.OTHER_RESOURCES,
                destinationUrl = DESKTOP_HUB_URL,
                iconType = LinkIconType.PORTFOLIO
            ),
            QrEntry(
                id = "qr_resume",
                displayName = "Resume (PDF)",
                subtitle = "Download Vihaan Shah's resume",
                category = QrCategory.OTHER_RESOURCES,
                destinationUrl = RESUME_PDF_URL,
                iconType = LinkIconType.RESUME
            )
        )
    )
}
