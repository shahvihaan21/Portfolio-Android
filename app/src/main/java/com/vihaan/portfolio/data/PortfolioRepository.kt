package com.vihaan.portfolio.data

import com.vihaan.portfolio.data.models.PortfolioData
import com.vihaan.portfolio.data.models.QrCategory
import com.vihaan.portfolio.data.models.QrEntry

/**
 * Repository providing a single source of truth for portfolio content and QR catalogue queries.
 */
class PortfolioRepository(
    private val config: PortfolioData = PortfolioConfig.data
) {
    fun getPortfolioData(): PortfolioData = config

    fun getQrEntries(): List<QrEntry> = config.qrEntries

    fun getQrEntriesByCategory(): Map<QrCategory, List<QrEntry>> =
        config.qrEntries.groupBy { it.category }

    fun getQrEntryById(id: String): QrEntry? =
        config.qrEntries.firstOrNull { it.id == id }

    fun getFeaturedProject() = config.projects.firstOrNull { it.isFeatured }
}
