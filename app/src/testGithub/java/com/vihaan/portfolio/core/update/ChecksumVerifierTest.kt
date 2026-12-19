package com.vihaan.portfolio.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ChecksumVerifierTest {

    @Test
    fun extractsMatchingSha256FromManifest() {
        val manifest = """
            0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef  other-file.txt
            fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210 *VihaanPortfolio-v1.0.0.apk
        """.trimIndent()

        assertEquals(
            "fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210",
            ChecksumVerifier.extractExpectedSha256(manifest, "VihaanPortfolio-v1.0.0.apk")
        )
        assertNull(ChecksumVerifier.extractExpectedSha256(manifest, "Missing.apk"))
    }

    @Test
    fun verifiesActualFileSha256AndRejectsMismatch() {
        val tempFile = File.createTempFile("apk_test_", ".bin")
        try {
            tempFile.writeText("vihaan-portfolio-update-payload")
            val actualHash = ChecksumVerifier.computeSha256(tempFile)
            assertTrue(ChecksumVerifier.verifyFileSha256(tempFile, actualHash))
            assertFalse(ChecksumVerifier.verifyFileSha256(tempFile, "0".repeat(64)))
        } finally {
            tempFile.delete()
        }
    }
}
