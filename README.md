# Vihaan Portfolio — Android App

A native Android portfolio app built with **Kotlin** and **Jetpack Compose**. It brings the personal profile, projects, QR centre and portfolio links into one mobile experience.

[![Android CI](https://github.com/shahvihaan21/Portfolio-Android/actions/workflows/android.yml/badge.svg)](https://github.com/shahvihaan21/Portfolio-Android/actions/workflows/android.yml)
[![Latest Release](https://img.shields.io/github/v/release/shahvihaan21/Portfolio-Android?label=latest%20release)](https://github.com/shahvihaan21/Portfolio-Android/releases/latest)

## Download

The latest signed Android APK is available from **[GitHub Releases](https://github.com/shahvihaan21/Portfolio-Android/releases/latest)**.

- Download the `VihaanPortfolio-*.apk` asset.
- Open the downloaded APK on your Android device and approve installation when Android asks.
- The app checks for GitHub releases and can download and verify an update before handing it to Android's installer. Installation approval remains under the user's control.

The repository also builds a separate Google Play App Bundle. The Play distribution excludes the in-app external APK updater and its package-install permission.

## Features

- **Portfolio home:** personal profile, introduction, social links and featured project content.
- **Midnight Azure interface:** dark navy surfaces, restrained blue accents and glass-inspired components.
- **Bottom navigation:** quick access to the existing Portfolio, Projects, QR Centre and Settings destinations.
- **Opening experience:** animated visiting-card transition with reduced-motion support.
- **Projects and links:** project information and relevant external destinations.
- **QR Centre:** locally generated QR codes using ZXing, full-screen viewing, saving to the gallery and sharing through Android's Sharesheet.
- **Share portfolio:** native Android sharing of the portfolio link.
- **Settings:** persisted preferences, app/build information and source-code access.
- **GitHub updater:** release checking, signed APK download, SHA-256 verification and Android installer handoff.
- **Two distribution variants:** GitHub APK and Google Play App Bundle with separate capabilities.

## Technology

- Kotlin
- Jetpack Compose and Material 3
- Navigation Compose
- Jetpack DataStore Preferences
- ZXing Core
- Android MediaStore and FileProvider
- Java 17
- Minimum Android SDK: 29
- Compile SDK / Target SDK: 36

## Repository layout

```text
.
├── .github/workflows/       # Android CI and signed release automation
├── app/
│   └── src/
│       ├── main/            # Shared UI, data, core logic and resources
│       ├── github/          # GitHub updater and APK install capability
│       ├── play/            # Play-specific application entry point
│       ├── test/            # Shared JVM unit tests
│       ├── testGithub/      # GitHub updater unit tests
│       └── androidTest/     # Instrumented Android UI tests
├── assets/branding/         # Source branding artwork
├── docs/                    # Architecture, design, QR and release guides
├── gradle/                  # Gradle wrapper configuration
├── build.gradle.kts         # Root build configuration
└── settings.gradle.kts      # Gradle project configuration
```

**Source-set separation is intentional.** Gradle combines `main` with either `github` or `play`. Keep distribution-specific updater code and install permission in the GitHub source set; do not move them into `main` without reviewing both merged manifests and APK contents.

## Build and test

Run these commands from the repository root:

```bash
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest
./gradlew lintGithubDebug lintPlayDebug
./gradlew assembleGithubDebug assemblePlayDebug
```

To build release outputs locally, configure the signing environment described in [docs/RELEASING.md](docs/RELEASING.md), then run:

```bash
./gradlew assembleGithubRelease bundlePlayRelease
```

## CI and releases

The Android CI workflow tests, lints and builds both distribution variants. The signed release workflow is triggered by pushing a version tag matching `v*`. It:

1. Confirms the tagged commit is contained in `main`.
2. Validates the configured signing secrets and keystore.
3. Runs unit tests and lint for both variants.
4. Builds the signed GitHub APK and Play App Bundle.
5. Verifies the APK signature, application ID and version.
6. Publishes the APK and its SHA-256 checksum as a GitHub Release asset.
7. Uploads the Play App Bundle as a workflow artifact for manual Play Console submission.

Never commit the signing keystore, passwords or encoded signing material. Keep a secure backup of the release keystore: future APK updates must use the same signing identity.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Design system](docs/DESIGN_SYSTEM.md)
- [QR catalogue](docs/QR_CATALOG.md)
- [Release guide](docs/RELEASING.md)
- [Project handover](docs/HANDOVER.md)

## App identity

- **App name:** Vihaan Portfolio
- **Application ID:** `com.vihaan.portfolio`
- **Latest published version:** [See GitHub Releases](https://github.com/shahvihaan21/Portfolio-Android/releases/latest)
