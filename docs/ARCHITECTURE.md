# Architecture — Vihaan Personal Portfolio

## Overview

The application is a self-contained, offline-capable native Android application built with Kotlin, Jetpack Compose, and Navigation Compose under `com.vihaan.portfolio`.

## Package Structure

```text
app/src/main/java/com/vihaan/portfolio/
├── MainActivity.kt
├── core/
│   ├── animation/
│   │   └── OpeningCardTransition.kt   # 900–1300 ms visiting-card launch transition
│   ├── navigation/
│   │   └── PortfolioNavHost.kt        # Compose Navigation routes & transitions
│   ├── qr/
│   │   └── QrGenerator.kt             # Local ZXing QR encoding, card rendering & decoding
│   ├── sharing/
│   │   └── QrShareManager.kt          # MediaStore gallery save & FileProvider share
│   └── update/
│       ├── AppUpdateManager.kt        # Background GitHub release check, download & install handoff
│       ├── ChecksumVerifier.kt        # SHA-256 verification against SHA256SUMS.txt
│       ├── ReleaseModels.kt           # Release metadata and UpdateState models
│       └── ReleaseParser.kt           # /releases/latest JSON & versionCode parser
├── data/
│   ├── models/
│   │   └── PortfolioModels.kt         # Strongly typed domain & QR models
│   ├── PortfolioConfig.kt             # Single source of truth for all links, bio & QR entries
│   ├── PortfolioRepository.kt         # Read-only repository & QR category queries
│   └── UserPreferencesRepository.kt   # DataStore Preferences for animation & QR export options
├── ui/
│   ├── components/
│   │   ├── AtmosphericBackground.kt   # #06060A base + top/bottom violet radial glows
│   │   └── GlassSurface.kt            # Translucent glass card with subtle border & highlight
│   ├── screens/
│   │   ├── PortfolioScreen.kt         # Primary mobile Linktree Replica layout
│   │   ├── QRScreen.kt                # QR Centre + full-screen QR viewer & sharing
│   │   ├── ProjectsScreen.kt          # Projects, certifications & secondary links
│   │   └── SettingsScreen.kt          # App info, preferences & privacy details
│   └── theme/
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt                    # Bundled Sora, Inter, DM Sans, Allura font families
└── utils/
    ├── IntentLauncher.kt              # Safe external browser, email, dialer & clipboard actions
    └── UrlValidator.kt                # Strict https / mailto / tel URI validation
```

## Data Flow & Single Source of Truth

- `PortfolioConfig.data` holds all verified profile, social, project, certification, contact, and QR catalogue entries.
- `PortfolioRepository` exposes `PortfolioData` and grouped QR queries to `PortfolioNavHost` and all screens.
- `UserPreferencesRepository` persists user-configurable settings (`openingAnimationEnabled`, `includeLabelInSharedQr`) using Jetpack DataStore Preferences.
- `UrlValidator` validates all external URLs before `IntentLauncher` dispatches `ACTION_VIEW` or `ACTION_SENDTO`.
- Every QR entry encodes a public `https://` URL so any external device (iOS, Android, desktop) can scan it without requiring this app to be installed.
