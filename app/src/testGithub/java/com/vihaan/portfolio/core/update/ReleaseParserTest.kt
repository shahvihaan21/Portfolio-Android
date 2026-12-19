package com.vihaan.portfolio.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseParserTest {

    @Test
    fun parsesValidStableReleaseRegardlessOfAssetOrder() {
        val json = """
            {
              "tag_name": "v1.1.0",
              "name": "App V1.1",
              "draft": false,
              "prerelease": false,
              "body": "Version Code: 2\n- Added improvements",
              "assets": [
                {
                  "name": "SHA256SUMS.txt",
                  "size": 128,
                  "browser_download_url": "https://github.com/shahvihaan21/TaskFlow-Android/releases/download/v1.1.0/SHA256SUMS.txt"
                },
                {
                  "name": "VihaanPortfolio-v1.1.0.apk",
                  "size": 48000000,
                  "browser_download_url": "https://github.com/shahvihaan21/TaskFlow-Android/releases/download/v1.1.0/VihaanPortfolio-v1.1.0.apk"
                }
              ]
            }
        """.trimIndent()

        val result = ReleaseParser.parseLatestRelease(json)
        assertTrue(result.isSuccess)
        val release = result.getOrThrow()
        assertEquals("v1.1.0", release.tagName)
        assertEquals("1.1.0", release.versionName)
        assertEquals(2, release.versionCode)
        assertEquals("VihaanPortfolio-v1.1.0.apk", release.apkAssetName)
        assertFalse(release.releaseNotes.contains("Version Code"))
    }

    @Test
    fun rejectsDraftPrereleaseUnsignedAndMissingAssets() {
        val draftJson = """{"tag_name":"v1.1.0","draft":true,"prerelease":false,"body":"Version Code: 2","assets":[]}"""
        assertTrue(ReleaseParser.parseLatestRelease(draftJson).isFailure)

        val prereleaseJson = """{"tag_name":"v1.1.0","draft":false,"prerelease":true,"body":"Version Code: 2","assets":[]}"""
        assertTrue(ReleaseParser.parseLatestRelease(prereleaseJson).isFailure)

        val unsignedOnlyJson = """
            {
              "tag_name": "v1.1.0",
              "draft": false,
              "prerelease": false,
              "body": "Version Code: 2",
              "assets": [
                {"name": "app-release-unsigned.apk", "browser_download_url": "https://example.com/a.apk"},
                {"name": "SHA256SUMS.txt", "browser_download_url": "https://example.com/SHA256SUMS.txt"}
              ]
            }
        """.trimIndent()
        assertTrue(ReleaseParser.parseLatestRelease(unsignedOnlyJson).isFailure)

        val missingChecksumJson = """
            {
              "tag_name": "v1.1.0",
              "draft": false,
              "prerelease": false,
              "body": "Version Code: 2",
              "assets": [
                {"name": "VihaanPortfolio-v1.1.0.apk", "browser_download_url": "https://example.com/a.apk"}
              ]
            }
        """.trimIndent()
        assertTrue(ReleaseParser.parseLatestRelease(missingChecksumJson).isFailure)

        assertTrue(ReleaseParser.parseLatestRelease("not json").isFailure)
    }

    @Test
    fun comparesVersionCodesNumerically() {
        assertTrue(ReleaseParser.isNewerVersion(installedVersionCode = 1, remoteVersionCode = 2))
        assertTrue(ReleaseParser.isNewerVersion(installedVersionCode = 9, remoteVersionCode = 10))
        assertFalse(ReleaseParser.isNewerVersion(installedVersionCode = 2, remoteVersionCode = 2))
        assertFalse(ReleaseParser.isNewerVersion(installedVersionCode = 3, remoteVersionCode = 2))
    }
}
