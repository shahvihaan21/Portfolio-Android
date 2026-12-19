# Project Handover — Vihaan Portfolio Android

## Repository identity

- Repository: https://github.com/shahvihaan21/Portfolio-Android
- Default branch: `main`
- Application ID: `com.vihaan.portfolio`
- Current source version: `versionCode = 3`, `versionName = "1.0.2"`
- Minimum Android version: API 29
- Compile and target SDK: 36

## Distribution variants

The Android module has two product flavors:

- `github`: includes the GitHub release updater, checksum verification, APK download and Android installer handoff. Its flavor manifest declares `REQUEST_INSTALL_PACKAGES`.
- `play`: excludes the GitHub updater implementation and its install permission. This is the variant intended for a Google Play App Bundle.

Shared app functionality lives in `app/src/main`. Do not move GitHub updater implementation back into the shared source set.

## Build and CI

The `.github/workflows/android.yml` workflow runs on pushes to `main`. It tests, lints and builds both debug variants, checks the Play APK for the sideloading permission/updater, and uploads both debug APKs as an artifact.

The `.github/workflows/release.yml` workflow is tag-triggered. It:
1. Validates the release signing secrets and decodes the permanent keystore into the temporary runner directory.
2. Runs tests and lint for both variants.
3. Builds a signed GitHub APK and a Play App Bundle.
4. Verifies the GitHub APK's signature, application ID and version.
5. Publishes the GitHub APK and SHA-256 checksum as a GitHub Release.
6. Uploads the Play App Bundle as a workflow artifact for manual Play Console submission.

The release keystore must remain private and must be backed up securely. Never commit it or its passwords.

## Update system

The GitHub updater checks:

`https://api.github.com/repos/shahvihaan21/Portfolio-Android/releases/latest`

It reads the numeric `Version Code` from the release notes, downloads the APK and checksum, verifies SHA-256 and hands installation to Android. User approval is required.

The Play variant does not use this external updater. Google Play is responsible for distributing its updates.

## Important maintenance constraints

- Keep `applicationId = "com.vihaan.portfolio"` unchanged.
- Keep using the same production signing key for GitHub APK releases and the Play App Bundle.
- Increase `versionCode` for every new release.
- Ensure the tag version matches `versionName`.
- Preserve the GitHub release-note line format: `Version Code: <integer>`.
- Do not create a release tag as part of ordinary code maintenance.
- Test both variants after source-set, manifest, resource or workflow changes.

## Physical-device checks

CI cannot fully replace device testing. Before publishing a significant update, check:
- Portfolio navigation and opening animation.
- QR generation, scan, save and share.
- External links and email intent handling.
- GitHub updater download, checksum and installer handoff on the GitHub build.
- Play installation/update behaviour on the Play build.
