package com.vihaan.portfolio.core.update

import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * Parses `SHA256SUMS.txt` manifests and verifies downloaded APK files using SHA-256.
 */
object ChecksumVerifier {

    private val SHA256_LINE_REGEX = Regex("""^\s*([a-fA-F0-9]{64})(?:\s+\*?(.+?))?\s*$""")

    /**
     * Extracts the expected 64-char hex SHA-256 digest for [apkFileName] from [checksumContent].
     */
    fun extractExpectedSha256(checksumContent: String, apkFileName: String): String? {
        val lines = checksumContent.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        for (line in lines) {
            val match = SHA256_LINE_REGEX.matchEntire(line) ?: continue
            val hash = match.groupValues[1].lowercase()
            val filePart = match.groupValues[2].trim().substringAfterLast('/')
            if (filePart.equals(apkFileName, ignoreCase = true)) {
                return hash
            }
        }

        // Fallback only if file contains a single bare hash line with no filename
        if (lines.size == 1) {
            val single = SHA256_LINE_REGEX.matchEntire(lines.first())
            if (single != null && single.groupValues[2].isBlank()) {
                return single.groupValues[1].lowercase()
            }
        }
        return null
    }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        FileInputStream(file).use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun verifyFileSha256(file: File, expectedHex: String): Boolean {
        if (!file.exists() || !file.isFile) return false
        val normalizedExpected = expectedHex.trim().lowercase()
        if (normalizedExpected.length != 64) return false
        return computeSha256(file).equals(normalizedExpected, ignoreCase = true)
    }
}
