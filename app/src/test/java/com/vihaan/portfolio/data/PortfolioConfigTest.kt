package com.vihaan.portfolio.data

import com.vihaan.portfolio.data.models.QrCategory
import com.vihaan.portfolio.utils.UrlValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PortfolioConfigTest {

    private val repository = PortfolioRepository()
    private val data = repository.getPortfolioData()

    @Test
    fun profileIdentityIsPopulated() {
        assertTrue(data.profile.fullName.isNotBlank())
        assertTrue(data.profile.signatureName.isNotBlank())
        assertTrue(data.profile.aboutSummary.isNotBlank())
        assertTrue(data.primarySocialLinks.isNotEmpty())
        assertTrue(data.projects.isNotEmpty())
    }

    @Test
    fun allPortfolioLinksAndProjectsHaveValidDestinations() {
        data.primarySocialLinks.forEach { link ->
            assertTrue("Invalid primary link: ${link.url}", UrlValidator.isValidDestination(link.url))
        }
        data.secondarySocialLinks.forEach { link ->
            assertTrue("Invalid secondary link: ${link.url}", UrlValidator.isValidDestination(link.url))
        }
        data.projects.forEach { project ->
            assertTrue("Invalid project URL: ${project.destinationUrl}", UrlValidator.isValidDestination(project.destinationUrl))
        }
        assertTrue(UrlValidator.isValidDestination(data.contact.mailtoUrl))
    }

    @Test
    fun qrCatalogueIdsAndUrlsAreUniqueAndPublicHttps() {
        val ids = data.qrEntries.map { it.id }
        assertEquals("Duplicate QR entry IDs found", ids.size, ids.toSet().size)

        val urls = data.qrEntries.map { it.destinationUrl }
        assertEquals("Duplicate QR destination URLs found", urls.size, urls.toSet().size)

        data.qrEntries.forEach { entry ->
            assertTrue(
                "QR entry ${entry.id} must be public HTTPS: ${entry.destinationUrl}",
                UrlValidator.isPublicHttpsUrl(entry.destinationUrl)
            )
        }
    }

    @Test
    fun phase2UiRefinementsAreAppliedInConfig() {
        // Instagram and Digital Visiting Card are removed from Projects & Links.
        assertFalse(data.secondarySocialLinks.any { it.id == "instagram" || it.title == "Instagram" })
        assertFalse(data.secondarySocialLinks.any { it.id == "virtual_card" || it.title.contains("Visiting Card", ignoreCase = true) })
        assertFalse(data.projects.any { it.id == "virtual_card_web" || it.name.contains("Visiting Card", ignoreCase = true) })

        // Portfolio Android Repo removed from Projects and QR Centre
        assertFalse(data.projects.any { it.id == "vihaan_android" || it.name.contains("Portfolio Android", ignoreCase = true) })
        assertFalse(data.qrEntries.any { it.id == "qr_android_repo" || it.displayName == "Portfolio Android Repo" })

        // Other Resources item renamed to "Certifications"
        val certsQr = repository.getQrEntryById("qr_portfolio_web")
        assertEquals("Portfolio Website", certsQr?.displayName)
    }

    @Test
    fun sourceCodeLinkTargetsThisPortfolioRepository() {
        assertEquals(
            "https://github.com/shahvihaan21/Portfolio-Android",
            PortfolioConfig.PORTFOLIO_ANDROID_REPO_URL
        )
    }

    @Test
    fun primaryLinksAndProjectsShareSingleSourceOfTruthWithQrCatalogue() {
        val qrUrls = data.qrEntries.map { it.destinationUrl }.toSet()
        data.primarySocialLinks.forEach { link ->
            assertTrue("Primary link ${link.id} missing from QR catalogue", link.url in qrUrls)
        }
        data.projects.forEach { project ->
            assertTrue("Project ${project.id} missing from QR catalogue", project.destinationUrl in qrUrls)
        }
    }

    @Test
    fun repositoryQueriesReturnExpectedEntries() {
        val mainPortfolio = repository.getQrEntryById("qr_main_portfolio")
        assertNotNull(mainPortfolio)
        assertEquals(PortfolioConfig.MOBILE_HUB_URL, mainPortfolio?.destinationUrl)

        val grouped = repository.getQrEntriesByCategory()
        assertTrue(grouped[QrCategory.MAIN_IDENTITY]?.isNotEmpty() == true)
        assertTrue(grouped[QrCategory.SOCIAL_PROFILES]?.isNotEmpty() == true)
        assertTrue(grouped[QrCategory.PROJECTS_AND_APPS]?.isNotEmpty() == true)
        assertTrue(grouped[QrCategory.OTHER_RESOURCES]?.isNotEmpty() == true)
    }
}
