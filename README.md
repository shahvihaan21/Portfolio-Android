# TaskLens — Android Task Manager (`0.1.0-m0`)

TaskLens is an independently implemented Android system-observability and device-monitoring application built with Kotlin and Jetpack Compose, inspired by the product direction of [Argus](https://github.com/ray-lea/argus). It is not a port of Argus and contains no copied Argus source code; Argus remains a Windows application, whereas TaskLens uses native public Android APIs.

## Features

- **Overview**:
  - System-wide CPU usage via `/proc/stat` delta sampling when the device permits access.
  - If firmware blocks system-wide CPU statistics, a clearly labelled fallback reports **TaskLens app-process CPU usage only** using Android process CPU time. It never presents app CPU as total device CPU.
  - System RAM usage (used, total, percentage, available, and low-memory pressure) via `ActivityManager.MemoryInfo`.
  - Battery level and charging status (`Charging`, `Full`, `On battery`, `Not charging`).
  - Android thermal severity status via `PowerManager.currentThermalStatus`.
  - Live refresh/update timestamp and manual refresh trigger, with lifecycle-aware polling that stops when the app is backgrounded.
- **Apps**:
  - Launcher-visible application inventory (`ACTION_MAIN` / `CATEGORY_LAUNCHER`), clearly noting that it is not an exhaustive list of all installed packages.
  - Filter chips (`All`, `User`, `System`) with counts.
- **Diagnostics**:
  - Device and OS metadata (Android version, API level, manufacturer, model, build display, app version, own PID).
  - `/proc/stat` readability status and CPU sampling state.
  - Best-effort running process visibility (`ActivityManager.runningAppProcesses`) with explicit Android limitation notices.
  - Optional **Usage Access** (`PACKAGE_USAGE_STATS`) settings shortcut and 24-hour foreground usage total.

## Requirements

- **Device**: Android 10+ (`minSdk = 29`), targeting Android 16 (`targetSdk = 36`).
- **Build environment**: JDK 17, Android SDK Platform 36 (`platforms;android-36`), Build Tools `36.0.0`, Gradle `8.13` (included via Gradle Wrapper).

## Build Instructions

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Latest APK Download

You can download the verified debug APK from:
1. **GitHub Releases**: Download `app-debug.apk` from the [`TaskLens v0.1.0-m0`](https://github.com/shahvihaan21/TaskFlow-Android/releases/tag/v0.1.0-m0) release.
2. **GitHub Actions Releases**: Each successful CI build publishes `app-debug.apk` as a direct GitHub Release asset. Download the APK itself—no ZIP extraction is required.

## Installation Instructions (Vivo T4 / Android 16)

1. Download `app-debug.apk` to your Vivo T4 (or transfer it via USB / `adb install app-debug.apk`).
2. Tap the APK file in the **Files** app. If prompted, enable **Install unknown apps** for your browser or file manager in Android Settings.
3. Confirm installation and open **TaskLens**.
4. Open **Overview** and allow a few seconds for CPU sampling. If Funtouch OS blocks `/proc/stat`, the CPU card switches to a clearly labelled **APP CPU** reading instead of showing a misleading device-wide figure.
5. Optionally open **Diagnostics -> Open Usage Access settings** to grant Usage Access if you want 24-hour foreground usage totals.

## Android Limitations

TaskLens operates strictly with ordinary Android app privileges:
- No root access, Shizuku, ADB service, accessibility service, hidden APIs, or privileged permissions.
- No force-stop, kill, suspend, or reprioritize controls for other applications.
- No claim of complete process enumeration (`getRunningAppProcesses()` is restricted on modern Android).
- No fabricated per-app CPU or other-app process RAM figures.
- `/proc/stat` may be restricted on some OEM firmwares/Android versions. In that case TaskLens reports this app's own process CPU usage as a separate fallback; this is not system-wide CPU usage.
- App inventory is limited to launcher-visible activities to avoid requesting `QUERY_ALL_PACKAGES`.

## Testing Status

- **Unit tests (`./gradlew testDebugUnitTest`)**: Passing (`CpuStatParserTest`).
- **Android Lint (`./gradlew lintDebug`)**: Passing.
- **Debug APK (`./gradlew assembleDebug`)**: Built and verified (`com.vihaan.tasklens`, `0.1.0-m0`).
- **Physical device testing (Vivo T4, Android 16)**: Pending manual installation and verification (see [docs/M0_TEST_REPORT_TEMPLATE.md](docs/M0_TEST_REPORT_TEMPLATE.md)).

## Safety and Privacy

TaskLens does not collect or transmit telemetry to any server. Usage Access is completely optional. No background foreground service is started; live sampling runs only while the app is in the foreground.

## License

This independent project is licensed under the Apache License 2.0 (see [LICENSE](LICENSE)). It does not include Argus source code; Argus is separately licensed under AGPL-3.0-or-later (see the [Argus repository](https://github.com/ray-lea/argus)).
