# Handover — Vihaan Personal Portfolio Android App

## Repository and application identity

- Canonical repository: https://github.com/shahvihaan21/Portfolio-Android
- Default branch: `main`
- Application ID: `com.vihaan.portfolio`
- Current source version: `versionCode = 1`, `versionName = "1.0.0"`
- Current user installation: debug-signed APK (confirmed by user).
- Production release: not yet published.

## Implementation state

The portfolio UI and in-app updater are implemented. The updater checks the GitHub latest stable release, compares numeric versionCode, downloads the APK and checksum, verifies SHA-256, and hands the APK to Android's package installer.

The updater endpoint must remain:

`https://api.github.com/repos/shahvihaan21/Portfolio-Android/releases/latest`

The repository was renamed from TaskFlow-Android to Portfolio-Android. The updater's old TaskFlow-Android API endpoint was stale and has been corrected in the source.

## Repository-side release infrastructure

- `.github/workflows/android.yml`: CI workflow for main branch tests, lint and debug APK.
- `.github/workflows/release.yml`: tag-triggered signed release workflow. It verifies the tag is contained in main, requires signing secrets, builds and verifies the signed APK, generates SHA-256, and publishes a public stable GitHub Release using the workflow token. It does not require local GitHub CLI authentication.
- `docs/RELEASING.md`: signing setup, GitHub Actions secret configuration, first-install transition, and future release procedure.

## Remaining user action — establish permanent signing key

No production release signing keystore is currently available. The repository-side workflow is prepared, but it cannot publish a signed release until the owner creates or recovers the permanent keystore and configures these repository Actions secrets:

- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

Follow `docs/RELEASING.md` exactly. If no production APK has ever been distributed, create one permanent key and keep multiple secure backups. Never commit the keystore or passwords.

Do not create `v1.0.0` tag or publish a release until all four secrets are configured and verified.

## Important first-install transition

The user's phone currently has the debug-signed application. The first production APK will use the permanent release signing key and cannot normally update a debug-signed installation in place.

For the first production installation only:
1. Back up any important app-local data.
2. Uninstall the debug APK.
3. Install the signed App V1.0 APK.
4. Approve Android's installation prompts.

Future updates will install over the production app as long as the application ID and signing key remain unchanged and versionCode increases.

## Verification status

The previous handover reported passing unit tests, lint and debug/release build tasks in the development environment. Those historical results have not been independently rerun by this repository-side change.

The newly added release workflow has not yet run because the signing secrets are not configured and no release tag has been pushed.

Physical-device checks still require the owner's phone:
- WhatsApp Sharesheet.
- MediaStore gallery save.
- QR scanning.
- First production installation.
- Subsequent in-place signed update.

## Release target

- Public release title: `App V1.0`
- Tag: `v1.0.0`
- Version name: `1.0.0`
- Version code: `1`
- APK: `VihaanPortfolio-v1.0.0.apk`
- Checksum: `SHA256SUMS.txt`
- Stable, public, non-draft, non-prerelease.

The release workflow writes the actual APK versionCode into release notes in the exact format required by ReleaseParser.
