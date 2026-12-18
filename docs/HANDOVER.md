# Handover — Vihaan Personal Portfolio Android App (`com.vihaan.portfolio`)

## 1. Current Repository State
- **Branch**: `main` (clean, synced with `origin/main`, no feature branches remaining).
- **Package / Application ID**: `com.vihaan.portfolio`
- **Version**: `versionCode = 1`, `versionName = "1.0.0"` (`app/build.gradle.kts`).
- **All Code & UI Complete**:
  - Faithful mobile Linktree Replica UI (`PortfolioScreen.kt`), card-flow opening animation (`OpeningCardTransition.kt`), QR Centre (`QRScreen.kt`), Projects & Certifications (`ProjectsScreen.kt`), and Settings & About (`SettingsScreen.kt`).
  - Phase 2 UI refinements complete (Instagram removed from QR Centre & kept in Social Profiles; `Portfolio Android Repo` removed; `About & Certifications` renamed to `Certifications`; `Mobile Web Hub` removed from Settings; `View Source` renamed to `SOURCE CODE`; `Check for Updates` added).
  - Native GitHub auto-updater complete (`core/update/AppUpdateManager.kt`, `ReleaseParser.kt`, `ChecksumVerifier.kt`, `UpdateDialog.kt`).

## 2. What Is Already Verified
- `./gradlew.bat testDebugUnitTest` — **Passing** (15 unit tests: `UrlValidatorTest`, `PortfolioConfigTest`, `QrGeneratorJvmTest`, `ReleaseParserTest`, `ChecksumVerifierTest`).
- `./gradlew.bat lintDebug` & `lintVitalRelease` — **Passing**.
- `./gradlew.bat assembleDebug` & `assembleRelease` — **Passing**.
- `./gradlew.bat compileDebugAndroidTestKotlin` — **Passing** (`PortfolioUiTest.kt`).

## 3. Remaining Blockers (Why `App V1.0` Was Not Yet Published)
1. **No Release Signing Keystore**:
   - No `.jks` / `.keystore` exists in the repo or environment (`RELEASE_KEYSTORE_PATH` is unset).
   - Generating a random replacement key or publishing `app-release-unsigned.apk` is strictly prohibited because future updates require the same signing certificate.
2. **GitHub CLI Not Authenticated Locally**:
   - `gh auth status` is not logged in (`You are not logged into any GitHub hosts`).
3. **Physical Device Verification**:
   - Requires an actual Android device to test WhatsApp Sharesheet, MediaStore gallery save, physical QR scanning, and in-place APK update installation.

## 4. Exact Steps for Next Agent / User to Finish `App V1.0` (`v1.0.0`)

### Option A — Publish Locally with Existing Keystore
1. Set the 4 signing environment variables:
   ```powershell
   $env:RELEASE_KEYSTORE_PATH = "C:\path\to\your-release.jks"
   $env:RELEASE_KEYSTORE_PASSWORD = "<store-password>"
   $env:RELEASE_KEY_ALIAS = "<key-alias>"
   $env:RELEASE_KEY_PASSWORD = "<key-password>"
   ```
2. Build the signed APK and generate `SHA256SUMS.txt`:
   ```powershell
   .\gradlew.bat assembleRelease --no-daemon
   Copy-Item app\build\outputs\apk\release\app-release.apk VihaanPortfolio-v1.0.0.apk
   $hash = (Get-FileHash VihaanPortfolio-v1.0.0.apk -Algorithm SHA256).Hash.ToLower()
   "$hash  VihaanPortfolio-v1.0.0.apk" | Out-File -Encoding ascii SHA256SUMS.txt
   ```
3. Authenticate GitHub CLI and publish `v1.0.0` (note `Version Code: 1` in notes is required by `ReleaseParser`):
   ```powershell
   gh auth login
   gh release create v1.0.0 VihaanPortfolio-v1.0.0.apk SHA256SUMS.txt `
     --title "App V1.0" --target main `
     --notes "Version Code: 1`n- Portfolio UI refinements & QR Centre cleanup`n- Resource & Settings & About updates`n- Native GitHub automatic update checking, SHA-256 verification, and installer handoff`n- Application ID: com.vihaan.portfolio | minSdk 29 | targetSdk 36"
   ```

### Option B — Publish via GitHub Actions Secrets
1. Add repository secrets in GitHub (`Settings -> Secrets and variables -> Actions`):
   - `RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`
2. Tag and push `v1.0.0` from `main`.
