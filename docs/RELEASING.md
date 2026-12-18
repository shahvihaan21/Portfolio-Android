# Release & Automatic Update Guide

## How Automatic Updates Work

1. **Background Check on Launch**: `MainActivity` triggers `AppUpdateManager.checkForUpdates(manual = false)` asynchronously on `Dispatchers.IO` without blocking app startup.
2. **GitHub Releases API**: Queries `https://api.github.com/repos/shahvihaan21/TaskFlow-Android/releases/latest`. Drafts and prereleases are ignored.
3. **Version Comparison**: `ReleaseParser` extracts `Version Code: <int>` from the release notes and compares it numerically against `BuildConfig.VERSION_CODE`. Alphabetical tag comparison is never used.
4. **Update Prompt**: If `remote.versionCode > installedVersionCode`, a native `Update Available` dialog is shown with `UPDATE NOW` and `LATER` (dismissing for the current session only).
5. **Download & SHA-256 Verification**: Tapping `UPDATE NOW` downloads `SHA256SUMS.txt` and the signed `.apk` asset into `filesDir/updates/`, verifies the SHA-256 digest using `ChecksumVerifier`, and rejects/deletes corrupted or unverified files.
6. **Android Installer Handoff**: If `Install unknown apps` is permitted (`REQUEST_INSTALL_PACKAGES`), `AppUpdateManager` launches Android's package installer via `FileProvider` (`${applicationId}.fileprovider`). Android requires the user to tap **Install** to approve the update.

## Required Release Metadata Format

Every official GitHub Release must include:

1. **Tag & Version**:
   - Tag: `v<versionName>` (e.g., `v1.0.0`)
   - `versionCode` in `app/build.gradle.kts` strictly incremented (`> previous versionCode`)
   - `versionName` updated (e.g., `"1.0.0"`, `"1.1.0"`)
2. **Release Notes (`body`)**:
   - Must contain a line: `Version Code: <integer>` (e.g., `Version Code: 2`)
3. **Signed APK Asset**:
   - Filename convention: `VihaanPortfolio-v<versionName>.apk` (e.g., `VihaanPortfolio-v1.0.0.apk`)
   - Must be signed with the **same release keystore** and **same `applicationId` (`com.vihaan.portfolio`)** so Android can update in-place without uninstalling.
   - Unsigned APKs (`*unsigned*`) are rejected by the updater.
4. **SHA-256 Checksum Asset (`SHA256SUMS.txt`)**:
   - Standard `sha256sum` line matching the exact APK filename:
     ```text
     <64-char-hex-sha256>  VihaanPortfolio-v1.0.0.apk
     ```

## Signing Configuration

`app/build.gradle.kts` reads release signing credentials from environment variables (never committed to Git):

- `RELEASE_KEYSTORE_PATH`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

## Publishing Future Releases

1. Implement and test changes.
2. Increment `versionCode` and `versionName` in `app/build.gradle.kts`.
3. Build the signed release APK with the signing environment variables set:
   ```bash
   ./gradlew assembleRelease
   cp app/build/outputs/apk/release/app-release.apk VihaanPortfolio-v1.1.0.apk
   ```
4. Generate the checksum file:
   ```bash
   sha256sum VihaanPortfolio-v1.1.0.apk > SHA256SUMS.txt
   ```
5. Commit and push changes to `main`.
6. Publish a **stable, public** GitHub Release (`draft = false`, `prerelease = false`) with `Version Code: <int>` in the notes and attach both `VihaanPortfolio-v<versionName>.apk` and `SHA256SUMS.txt`.
