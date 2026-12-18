package com.vihaan.portfolio.core.update

import java.io.File

data class AppReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val versionName: String,
    val versionCode: Int,
    val releaseNotes: String,
    val apkAssetName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val checksumDownloadUrl: String
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class UpdateAvailable(val release: AppReleaseInfo) : UpdateState
    data class Downloading(
        val release: AppReleaseInfo,
        val progress: Float?,
        val bytesDownloaded: Long,
        val totalBytes: Long
    ) : UpdateState
    data class PermissionRequired(
        val release: AppReleaseInfo,
        val apkFile: File
    ) : UpdateState
    data class ReadyToInstall(
        val release: AppReleaseInfo,
        val apkFile: File
    ) : UpdateState
    data class Error(
        val message: String,
        val release: AppReleaseInfo? = null
    ) : UpdateState
}
