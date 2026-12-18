package com.vihaan.portfolio.utils

import java.net.URI

/**
 * Validates external destination URLs before launching Android intents or generating QR codes.
 */
object UrlValidator {

    private val ALLOWED_SCHEMES = setOf("https", "mailto", "tel")

    /**
     * Returns true if [rawUrl] uses an allowed scheme (`https`, `mailto`, `tel`) and is well-formed.
     */
    fun isValidDestination(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return false

        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return false
        }

        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme !in ALLOWED_SCHEMES) return false

        return when (scheme) {
            "https" -> !uri.host.isNullOrBlank()
            "mailto" -> !uri.schemeSpecificPart.isNullOrBlank() && uri.schemeSpecificPart.contains("@")
            "tel" -> uri.schemeSpecificPart?.any { it.isDigit() } == true
            else -> false
        }
    }

    /**
     * Returns true if [rawUrl] is a public HTTPS URL suitable for cross-device QR scanning.
     */
    fun isPublicHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return false
        }
        return uri.scheme?.lowercase() == "https" && !uri.host.isNullOrBlank()
    }
}
