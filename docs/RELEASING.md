# Release & Automatic Update Guide

## Canonical repository

The Android application repository is:

`https://github.com/shahvihaan21/Portfolio-Android`

The in-app updater uses the latest stable release endpoint:

`https://api.github.com/repos/shahvihaan21/Portfolio-Android/releases/latest`

Do not change this endpoint unless the repository is renamed again.

## How in-app updates work

1. On app launch, `MainActivity` starts a non-blocking update check.
2. `AppUpdateManager` queries the GitHub latest-release API above.
3. `ReleaseParser` ignores drafts and prereleases and extracts the numeric `Version Code: <integer>` from release notes.
4. The app compares that integer with the installed Android `BuildConfig.VERSION_CODE`.
5. A newer release produces the native Update Available prompt.
6. UPDATE NOW downloads the release APK and `SHA256SUMS.txt`, then verifies the APK checksum.
7. The app hands the verified APK to Android's package installer. The user must approve installation; ordinary apps cannot silently install their own updates.

## One-time release signing setup

A release signing key is a long-lived identity. Create it once and retain it securely. Do not generate a new key for each release.

Before creating a key, confirm no production-signed APK has already been distributed. If a production APK exists, its original signing key must be recovered and reused. Never replace a key that has already signed a public release.

If this is the first production release and no release key exists, create a new key locally with Java's `keytool`. On Windows PowerShell:

```powershell
keytool -genkeypair -v -keystore vihaan-portfolio-release.jks -alias vihaan-portfolio -keyalg RSA -keysize 4096 -validity 10000
```

Keep the keystore outside the repository. Store it in at least two secure backups (one offline). Never send it in chat, commit it, or upload it as a normal repository file.

Create the Base64 value for the GitHub Actions secret:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes(".\vihaan-portfolio-release.jks"))
```

In GitHub, open **Portfolio-Android → Settings → Secrets and variables → Actions → New repository secret** and add these four secrets:

| Secret | Value |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | Base64 output from the command above |
| `RELEASE_KEYSTORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | `vihaan-portfolio` (or the alias you actually created) |
| `RELEASE_KEY_PASSWORD` | Password for that key |

Do not disclose the passwords or Base64 keystore value. GitHub does not show a secret's saved value again; retain the original secure backup.

The release workflow fails closed if any secret is missing, the keystore cannot be opened, or the APK is not signed.

## First installation on the current phone

The currently installed app is a debug build. Android debug builds use a different signing certificate from the new production release key.

Therefore, the first production APK generally **cannot update the debug installation in place**. Before installing App V1.0:

1. Back up anything important that is stored only inside the app (uninstalling removes app-local data).
2. Uninstall the debug version from the phone.
3. Install the signed `VihaanPortfolio-v1.0.0.apk` from the public release.
4. Approve Android's installer prompts.

After that one-time transition, future releases signed with the same release key and application ID can update the installed app without uninstalling it.

Application ID: `com.vihaan.portfolio`.

## Automated release workflow

The workflow `.github/workflows/release.yml` runs when a version tag matching `v*` is pushed.

It:

1. Confirms the tag commit is already contained in `main`.
2. Requires all four signing secrets.
3. Decodes the permanent keystore into the temporary GitHub Actions runner directory.
4. Runs unit tests and Android lint.
5. Builds the release APK using the configured release signing identity.
6. Verifies the APK signature, application ID, versionName and versionCode.
7. Creates `VihaanPortfolio-v<versionName>.apk`.
8. Generates `SHA256SUMS.txt` from that final signed APK.
9. Publishes a public, stable, non-draft GitHub Release with both assets using the workflow's built-in `GITHUB_TOKEN`.

No local `gh auth login` is required. The workflow has `contents: write` permission for release publication.

The separate `.github/workflows/android.yml` workflow runs tests, lint and a debug build on `main`; it does not attempt release signing.

## App V1.0 release values

For the first production release:

- Release title: `App V1.0`
- Tag: `v1.0.0`
- Version name: `1.0.0`
- Version code: `1`
- Application ID: `com.vihaan.portfolio`
- APK: `VihaanPortfolio-v1.0.0.apk`
- Checksum asset: `SHA256SUMS.txt`
- Draft: false
- Prerelease: false

The release notes must include this exact metadata line because the app's updater reads it:

`Version Code: 1`

The workflow obtains the actual version values from the built APK and checks that the tag and APK versionName match. It writes the actual APK versionCode into the release notes.

## Publishing

After configuring and verifying the four GitHub Actions secrets, ensure the intended release commit is on `main`, then push the tag:

```bash
git checkout main
git pull --ff-only
git tag v1.0.0
git push origin v1.0.0
```

The tag push starts the release workflow. Watch **GitHub → Actions → Signed Android Release**. If any test, signing, identity, version or asset check fails, no release is published.

Do not manually create the release before the workflow completes successfully.

## Future releases

For every subsequent release:

1. Increment `versionCode` by at least one.
2. Update `versionName`.
3. Commit and push the changes to `main`.
4. Create and push a matching version tag (for example, `v1.1.0`).
5. Let the release workflow build, sign, verify and publish the APK and checksum.

**Never rotate or replace the production keystore casually.** Losing it means future APKs cannot update installations signed with it. Keep the original keystore and credentials backed up for the lifetime of the app.
