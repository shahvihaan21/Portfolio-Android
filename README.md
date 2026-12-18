# Vihaan — Personal Portfolio Android App

A native, offline-capable personal portfolio Android application built with Kotlin and Jetpack Compose, consolidating Vihaan Shah's mobile Linktree hub, digital visiting card, and shareable QR identity into a single mobile experience.

## Features

- **Faithful Mobile Portfolio**: Reproduces the dark violet atmospheric aesthetic, glass cards, bundled typography (`Sora`, `Inter`, `DM Sans`, `Allura`), profile header, social cards (`GitHub`, `LinkedIn`), `ABOUT` summary, featured project (`AirKeys`), email contact with one-tap copy, and signature footer.
- **Visiting Card Opening Experience**: Native Compose `Animatable` launch transition where a digital visiting card flows upward into place and cross-fades into the interactive portfolio (respects OS reduced-motion settings and user preferences).
- **QR Centre & Sharing**:
  - Local ZXing QR generation for all verified destinations across 4 categories (*Main Identity*, *Social Profiles*, *Projects & Applications*, *Other Resources*).
  - Full-screen high-contrast QR viewer (including original virtual-card LinkedIn QR toggle).
  - Save QR images to `Pictures/VihaanPortfolio` via `MediaStore` (no storage permission required on Android 10+).
  - Share QR images via `FileProvider` and Android's native Sharesheet.
- **Projects & Certifications**: Detailed view of `AirKeys`, web hubs, `Student Buddy Coordinator` certification, resume PDF, and secondary profiles (`Instagram`).
- **Settings & About**: Persistent preferences (DataStore) for opening animation and labelled QR exports, build metadata, and privacy summary.

## Technology Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **QR & Sharing**: ZXing Core (`3.5.3`), Android `MediaStore`, `FileProvider`
- **Persistence**: Jetpack DataStore Preferences
- **Target**: `minSdk = 29`, `targetSdk = 36`, `compileSdk = 36`, Java 17

## Documentation

- [DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md) — Measured colors, typography, radii, and spacing from the reference websites.
- [ARCHITECTURE.md](docs/ARCHITECTURE.md) — Package structure and data flow.
- [QR_CATALOG.md](docs/QR_CATALOG.md) — Verified QR entries and public HTTPS destinations.

## Build & Test

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
./gradlew assembleRelease
```

APKs are output to:
- Debug: `app/build/outputs/apk/debug/app-debug.apk`
- Release (unsigned): `app/build/outputs/apk/release/app-release-unsigned.apk`
