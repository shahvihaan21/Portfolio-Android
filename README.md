# Vihaan — Personal Portfolio Android App

A native Android portfolio built with Kotlin and Jetpack Compose. It combines a mobile portfolio, digital visiting-card experience, projects, settings and a shareable QR centre.

## Features

- **Portfolio:** profile, links, about section and featured projects.
- **Opening experience:** animated visiting-card transition with reduced-motion support.
- **QR Centre:** local ZXing QR generation, full-screen viewing, gallery saving and Android Sharesheet sharing.
- **Projects and certifications:** project details, certifications and secondary links.
- **Settings:** persistent preferences, build information and source-code link.
- **GitHub distribution updates:** checks GitHub releases, downloads the signed APK, verifies its SHA-256 checksum and hands installation to Android.
- **Play distribution:** separate build variant without the external APK updater.

## Repository layout

```text
.
├── .github/workflows/       # CI and signed release automation
├── app/src/
│   ├── main/                # Shared app code, manifest and resources
│   ├── github/              # GitHub-only updater and install capability
│   ├── play/                # Play-specific application entry point
│   ├── test/                # Shared JVM unit tests
│   ├── testGithub/          # GitHub updater unit tests
│   └── androidTest/         # Instrumented Android UI tests
├── assets/branding/         # Original source artwork
├── docs/                    # Architecture, design, QR and release guides
├── gradle/                  # Gradle wrapper files
├── build.gradle.kts         # Root plugin versions
└── settings.gradle.kts      # Gradle project configuration
```

The Android source-set names are intentional. Gradle combines `main` with either `github` or `play`; do not merge these folders or move flavor-specific files into `main` without checking the resulting APK contents.

## Technology

- Kotlin, Jetpack Compose and Material 3
- Navigation Compose
- Jetpack DataStore Preferences
- ZXing Core 3.5.3
- Android MediaStore and FileProvider
- Java 17; compile/target SDK 36; min SDK 29

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Design system](docs/DESIGN_SYSTEM.md)
- [QR catalogue](docs/QR_CATALOG.md)
- [Release guide](docs/RELEASING.md)
- [Project handover](docs/HANDOVER.md)

## Build and test

Run the following from the repository root:

```bash
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest
./gradlew lintGithubDebug lintPlayDebug
./gradlew assembleGithubDebug assemblePlayDebug
```

To build the signed distribution outputs locally, configure the release signing environment variables documented in [RELEASING.md](docs/RELEASING.md), then run:

```bash
./gradlew assembleGithubRelease bundlePlayRelease
```

CI builds and verifies both debug variants. The tag-triggered release workflow builds the GitHub APK and Play App Bundle.
