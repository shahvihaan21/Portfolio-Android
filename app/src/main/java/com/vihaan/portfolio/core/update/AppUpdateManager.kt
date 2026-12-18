package com.vihaan.portfolio.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.vihaan.portfolio.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Coordinates background GitHub release checking, verified APK downloading, and Android
 * package installer handoff.
 */
class AppUpdateManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    companion object {
        const val LATEST_RELEASE_API_URL =
            "https://api.github.com/repos/shahvihaan21/Portfolio-Android/releases/latest"
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 20_000
    }

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private var dismissedTagInSession: String? = null
    private var activeCheckJob: Job? = null
    private var activeDownloadJob: Job? = null

    fun checkForUpdates(manual: Boolean = false) {
        val current = _state.value
        if (current is UpdateState.Checking || current is UpdateState.Downloading) return
        if (activeCheckJob?.isActive == true) return

        activeCheckJob = scope.launch {
            if (manual) {
                _state.value = UpdateState.Checking
            }

            val result = withContext(Dispatchers.IO) {
                fetchLatestReleaseJson()
            }

            result.fold(
                onSuccess = { json ->
                    val parsed = ReleaseParser.parseLatestRelease(json)
                    parsed.fold(
                        onSuccess = { release ->
                            val isNewer = ReleaseParser.isNewerVersion(
                                installedVersionCode = BuildConfig.VERSION_CODE,
                                remoteVersionCode = release.versionCode
                            )
                            if (!isNewer) {
                                _state.value = if (manual) UpdateState.UpToDate else UpdateState.Idle
                            } else if (!manual && dismissedTagInSession == release.tagName) {
                                _state.value = UpdateState.Idle
                            } else {
                                _state.value = UpdateState.UpdateAvailable(release)
                            }
                        },
                        onFailure = { err ->
                            _state.value = if (manual) {
                                UpdateState.Error(err.message ?: "Invalid release metadata")
                            } else {
                                UpdateState.Idle
                            }
                        }
                    )
                },
                onFailure = { err ->
                    _state.value = if (manual) {
                        UpdateState.Error(err.message ?: "Unable to reach GitHub releases")
                    } else {
                        UpdateState.Idle
                    }
                }
            )
        }
    }

    fun dismissForSession() {
        val current = _state.value
        if (current is UpdateState.UpdateAvailable) {
            dismissedTagInSession = current.release.tagName
        }
        _state.value = UpdateState.Idle
    }

    fun resetStatus() {
        if (_state.value !is UpdateState.Downloading) {
            _state.value = UpdateState.Idle
        }
    }

    fun startDownload(release: AppReleaseInfo) {
        if (_state.value is UpdateState.Downloading || activeDownloadJob?.isActive == true) {
            return
        }

        activeDownloadJob = scope.launch {
            _state.value = UpdateState.Downloading(release, progress = null, 0L, release.apkSizeBytes)

            val downloadResult = withContext(Dispatchers.IO) {
                downloadAndVerifyApk(release)
            }

            downloadResult.fold(
                onSuccess = { apkFile ->
                    if (canInstallPackages()) {
                        _state.value = UpdateState.ReadyToInstall(release, apkFile)
                    } else {
                        _state.value = UpdateState.PermissionRequired(release, apkFile)
                    }
                },
                onFailure = { err ->
                    _state.value = UpdateState.Error(
                        message = err.message ?: "Download or verification failed",
                        release = release
                    )
                }
            )
        }
    }

    fun onResumeFromSettings() {
        val current = _state.value
        if (current is UpdateState.PermissionRequired && canInstallPackages()) {
            _state.value = UpdateState.ReadyToInstall(current.release, current.apkFile)
        }
    }

    fun onInstallCancelledOrFailed(message: String = "Installation was not completed.") {
        _state.value = UpdateState.Error(message = message)
    }

    fun canInstallPackages(): Boolean = context.packageManager.canRequestPackageInstalls()

    fun createUnknownSourcesSettingsIntent(): Intent =
        Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )

    fun createInstallIntent(apkFile: File): Intent {
        val contentUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        @Suppress("DEPRECATION")
        return Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
            data = contentUri
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
            putExtra(Intent.EXTRA_RETURN_RESULT, true)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun fetchLatestReleaseJson(): Result<String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "VihaanPortfolio-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            when {
                code in 200..299 -> {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    Result.success(body)
                }
                code == 404 -> Result.failure(IllegalStateException("No published release found"))
                code == 403 || code == 429 -> Result.failure(IllegalStateException("GitHub API rate limit reached"))
                else -> Result.failure(IllegalStateException("GitHub server error ($code)"))
            }
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Unable to check for updates (check internet connection)", e))
        } finally {
            conn?.disconnect()
        }
    }

    private fun downloadAndVerifyApk(release: AppReleaseInfo): Result<File> {
        val updatesDir = File(context.filesDir, "updates").apply {
            mkdirs()
            listFiles()?.forEach { it.delete() }
        }

        val checksumText = downloadText(release.checksumDownloadUrl)
            .getOrElse { return Result.failure(IllegalStateException("Unable to download SHA256SUMS.txt", it)) }

        val expectedSha256 = ChecksumVerifier.extractExpectedSha256(checksumText, release.apkAssetName)
            ?: return Result.failure(IllegalStateException("Checksum entry missing for ${release.apkAssetName}"))

        val targetApk = File(updatesDir, release.apkAssetName)
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(release.apkDownloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "VihaanPortfolio-Android/${BuildConfig.VERSION_NAME}")
            }

            if (conn.responseCode !in 200..299) {
                return Result.failure(IllegalStateException("APK download failed (${conn.responseCode})"))
            }

            val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            var downloaded = 0L
            val buffer = ByteArray(16 * 1024)

            conn.inputStream.use { input ->
                FileOutputStream(targetApk).use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val progress = if (totalBytes > 0L) {
                            (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                        } else null
                        _state.value = UpdateState.Downloading(release, progress, downloaded, totalBytes)
                    }
                }
            }

            if (!ChecksumVerifier.verifyFileSha256(targetApk, expectedSha256)) {
                targetApk.delete()
                return Result.failure(IllegalStateException("Downloaded APK failed SHA-256 verification"))
            }

            return Result.success(targetApk)
        } catch (e: Exception) {
            targetApk.delete()
            return Result.failure(IllegalStateException("Download interrupted or failed", e))
        } finally {
            conn?.disconnect()
        }
    }

    private fun downloadText(url: String): Result<String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("User-Agent", "VihaanPortfolio-Android/${BuildConfig.VERSION_NAME}")
            }
            if (conn.responseCode in 200..299) {
                Result.success(conn.inputStream.bufferedReader().use { it.readText() })
            } else {
                Result.failure(IllegalStateException("HTTP ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }
}
