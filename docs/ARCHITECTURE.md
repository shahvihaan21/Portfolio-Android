# Architecture — Vihaan Personal Portfolio

## Overview

The app is a native Android application built with Kotlin, Jetpack Compose and Navigation Compose. It uses one shared source set and two distribution-specific source sets.

## Source-set structure

```text
app/src/
├── main/
│   ├── AndroidManifest.xml
│   ├── java/com/vihaan/portfolio/
│   │   ├── core/
│   │   │   ├── animation/
│   │   │   ├── navigation/
│   │   │   ├── qr/
│   │   │   ├── sharing/
│   │   │   └── update/       # Shared update state/models used by UI
│   │   ├── data/
│   │   │   └── models/
│   │   ├── ui/
│   │   │   ├── components/
│   │   │   ├── screens/
│   │   │   └── theme/
│   │   └── utils/
│   └── res/
├── github/
│   ├── AndroidManifest.xml  # REQUEST_INSTALL_PACKAGES
│   ├── java/.../MainActivity.kt
│   ├── java/.../core/update/ # GitHub release updater implementation
│   └── res/xml/file_paths.xml
├── play/
│   └── java/.../MainActivity.kt
├── test/                    # Shared JVM tests
├── testGithub/              # GitHub updater tests
└── androidTest/             # Instrumented UI tests
```

Gradle combines `main + github` for the GitHub distribution and `main + play` for the Play distribution. This is deliberate: the GitHub APK can retain its updater while the Play App Bundle excludes the external APK installation capability.

## Shared package responsibilities

- `core/animation`: visiting-card opening transition.
- `core/navigation`: Compose navigation host and screen routing.
- `core/qr`: local QR encoding and rendering.
- `core/sharing`: MediaStore save and FileProvider share operations.
- `core/update`: update-state and release model types shared with UI.
- `data`: portfolio configuration, repository and persisted preferences.
- `ui`: screens, reusable components and theme.
- `utils`: validated external intents and URL validation.

## Data and integration flow

- `PortfolioConfig` is the source of truth for profile, project, social, contact and QR catalogue data.
- `PortfolioRepository` exposes portfolio data and QR category queries to navigation and screens.
- `UserPreferencesRepository` persists animation and QR-label preferences through DataStore.
- `UrlValidator` validates destinations before `IntentLauncher` dispatches browser or email intents.
- `QrGenerator` creates QR bitmaps locally using ZXing.
- `QrShareManager` saves through MediaStore and shares through the manifest-declared FileProvider.
- The GitHub source set contains release checking, APK download, checksum verification and installer handoff. The Play source set does not include that implementation.

## Maintenance rules

1. Keep common UI, models and resources in `main` unless they are truly distribution-specific.
2. Keep APK update/install implementation and its install permission in `github`.
3. Keep Play-specific entry-point behaviour in `play`.
4. When moving a Kotlin file, preserve its package declaration unless deliberately changing the package; update imports and tests if the package changes.
5. When moving resources or manifests, check merged manifests and resource references for both variants.
6. Verify both variants with the Gradle tasks listed in the root README and inspect the Play APK to confirm it has no install permission or updater implementation.
