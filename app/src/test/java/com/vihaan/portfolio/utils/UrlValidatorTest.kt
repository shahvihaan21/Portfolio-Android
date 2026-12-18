package com.vihaan.portfolio.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlValidatorTest {

    @Test
    fun acceptsValidHttpsMailtoAndTelUrls() {
        assertTrue(UrlValidator.isValidDestination("https://linktree-replica.vihaanlabs.workers.dev/mobile/"))
        assertTrue(UrlValidator.isValidDestination("https://github.com/shahvihaan21/AirKeys"))
        assertTrue(UrlValidator.isValidDestination("mailto:shahvihaan39@gmail.com"))
        assertTrue(UrlValidator.isValidDestination("tel:+919876543210"))
    }

    @Test
    fun rejectsUnsafeOrMalformedUrls() {
        assertFalse(UrlValidator.isValidDestination(""))
        assertFalse(UrlValidator.isValidDestination("   "))
        assertFalse(UrlValidator.isValidDestination("http://example.com"))
        assertFalse(UrlValidator.isValidDestination("javascript:alert(1)"))
        assertFalse(UrlValidator.isValidDestination("file:///etc/passwd"))
        assertFalse(UrlValidator.isValidDestination("mailto:invalid"))
        assertFalse(UrlValidator.isValidDestination("tel:abc"))
        assertFalse(UrlValidator.isValidDestination("not a url"))
    }

    @Test
    fun validatesPublicHttpsUrlsForQrCodes() {
        assertTrue(UrlValidator.isPublicHttpsUrl("https://virtual-card.vihaanlabs.workers.dev/"))
        assertFalse(UrlValidator.isPublicHttpsUrl("mailto:shahvihaan39@gmail.com"))
        assertFalse(UrlValidator.isPublicHttpsUrl("http://example.com"))
        assertFalse(UrlValidator.isPublicHttpsUrl("vihaan://portfolio"))
    }
}
