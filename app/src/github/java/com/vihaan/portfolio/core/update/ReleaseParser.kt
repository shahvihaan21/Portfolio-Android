package com.vihaan.portfolio.core.update

import org.json.JSONObject

/**
 * Parses GitHub's `/releases/latest` JSON payload and compares Android `versionCode` integers.
 */
object ReleaseParser {

    private val VERSION_CODE_REGEX = Regex("""(?i)\bversion\s*code\s*[:=]\s*(\d+)\b""")

    fun parseLatestRelease(json: String): Result<AppReleaseInfo> {
        return try {
            val root = JSONObject(json)
            if (root.optBoolean("draft", false) || root.optBoolean("prerelease", false)) {
                return Result.failure(IllegalStateException("Release is not a stable published release"))
            }

            val tagName = root.optString("tag_name", "").trim()
            if (tagName.isEmpty()) {
                return Result.failure(IllegalArgumentException("Missing tag_name in release"))
            }

            val releaseName = root.optString("name", tagName).trim().ifEmpty { tagName }
            val body = root.optString("body", "").trim()
            val versionCode = extractVersionCode(body)
                ?: return Result.failure(IllegalArgumentException("Missing valid versionCode in release notes"))

            val versionName = tagName.removePrefix("v").removePrefix("V").ifEmpty { tagName }

            val assets = root.optJSONArray("assets")
                ?: return Result.failure(IllegalStateException("No assets attached to release"))

            var apkName: String? = null
            var apkUrl: String? = null
            var apkSize = -1L
            var checksumUrl: String? = null

            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "").trim()
                val url = asset.optString("browser_download_url", "").trim()
                if (name.isEmpty() || !url.startsWith("https://")) continue

                if (name.equals("SHA256SUMS.txt", ignoreCase = true)) {
                    checksumUrl = url
                } else if (name.endsWith(".apk", ignoreCase = true) &&
                    !name.contains("unsigned", ignoreCase = true)
                ) {
                    val isPreferred = name.startsWith("VihaanPortfolio", ignoreCase = true)
                    if (apkUrl == null || isPreferred) {
                        apkName = name
                        apkUrl = url
                        apkSize = asset.optLong("size", -1L)
                    }
                }
            }

            if (apkName == null || apkUrl == null) {
                return Result.failure(IllegalStateException("No signed APK asset found in release"))
            }
            if (checksumUrl == null) {
                return Result.failure(IllegalStateException("Missing SHA256SUMS.txt asset in release"))
            }

            Result.success(
                AppReleaseInfo(
                    tagName = tagName,
                    releaseName = releaseName,
                    versionName = versionName,
                    versionCode = versionCode,
                    releaseNotes = formatReleaseNotes(body),
                    apkAssetName = apkName,
                    apkDownloadUrl = apkUrl,
                    apkSizeBytes = apkSize,
                    checksumDownloadUrl = checksumUrl
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun extractVersionCode(releaseBody: String): Int? {
        val match = VERSION_CODE_REGEX.find(releaseBody) ?: return null
        return match.groupValues.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }
    }

    fun isNewerVersion(installedVersionCode: Int, remoteVersionCode: Int): Boolean =
        remoteVersionCode > installedVersionCode

    private fun formatReleaseNotes(rawBody: String): String {
        if (rawBody.isBlank()) return "Includes latest improvements and fixes."
        val cleaned = rawBody.lines()
            .filterNot { VERSION_CODE_REGEX.containsMatchIn(it) }
            .joinToString("\n")
            .trim()
        return if (cleaned.length > 420) cleaned.take(417).trimEnd() + "..." else cleaned
    }
}
