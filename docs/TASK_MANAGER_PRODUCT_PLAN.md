# TaskLens product direction: Android Task Manager

## Product objective

TaskLens is intended to provide a Windows Task Manager-like view of Android device resource use, within Android's application sandbox and permission model.

The primary screens are:
- **Overview**: live aggregate CPU and RAM, device resource history, and a concise summary of application activity.
- **Apps**: application inventory with per-app CPU and RAM when the device and access mode make those metrics genuinely available.

There is no Diagnostics tab. Technical source/access information belongs inline beside the affected metric or in a small detail area within Overview or Apps.

## Metric truthfulness rules

- System CPU and TaskLens process CPU are different measurements. Never substitute one for the other without changing the label.
- System RAM comes from Android's system memory information API.
- Per-app CPU and per-app RAM are separate capabilities and must each report their own availability.
- Do not display zero when a metric is unavailable or access is denied. Display "Unavailable" with a concise reason.
- Show sampling time and metric source where it materially affects interpretation.
- Group multiple processes belonging to the same application/UID before presenting an application total. Avoid double-counting shared processes.

## Access tiers

### Tier 1 — ordinary application access (default)
- Aggregate CPU: attempt readable Linux aggregate counters (for example `/proc/stat`); validate on each device.
- System RAM: `ActivityManager.MemoryInfo`.
- App inventory: launcher-visible applications.
- Per-app CPU/RAM: Android 10+ restricts `ActivityManager.getProcessMemoryInfo()` to processes sharing the caller UID; it cannot provide general third-party app RAM values for a normal app.
- Per-app CPU: do not assume that running-process enumeration or UsageStats exposes live CPU counters. UsageStats foreground duration is not CPU utilisation.

### Tier 2 — optional Shizuku (ADB/shell-backed)
- User explicitly installs and starts Shizuku, then grants TaskLens access.
- Use a persistent Shizuku UserService rather than repeatedly spawning shell commands.
- Probe access to process enumeration and per-process CPU/RAM sources at runtime.
- Aggregate process counters by package/UID and calculate deltas over a measured interval.
- Treat shell access as device/version-dependent, not root. If a counter is blocked, report it unavailable.
- Never silently fall back to TaskLens's own process CPU and call it app/system CPU.

### Tier 3 — root (future, not required)
- Optional future extension for rooted devices only. Not part of the default experience and not required to use TaskLens.

## Per-app metric feasibility

Android's public `ActivityManager.getProcessMemoryInfo(int[])` documentation explicitly states that, for ordinary apps on Android 10+, memory information for processes outside the caller UID is returned as zero. It also limits the sampling rate. Therefore a conventional app-only implementation cannot promise Windows-like per-app RAM on modern Android.

Shizuku may provide a shell-identity path to additional process information, but ADB permissions differ by Android version and OEM. A working path must be proven on the target Vivo device before the UI advertises it.

Per-app CPU is similarly conditional: it requires access to per-process CPU time counters and a stable process-to-package mapping. The implementation must handle process restarts, PID reuse, multiple processes per app, inaccessible counters, and sampling gaps.

## Delivery plan

1. Remove the Diagnostics destination and all diagnostics-only UI/data collection. Keep two destinations: Overview and Apps.
2. Establish metric models with independent source, availability, timestamp and reason for system CPU, TaskLens CPU, per-app CPU and per-app RAM.
3. Add tests for CPU counter deltas, reset/wrap conditions, PID reuse, multi-process aggregation and unavailable data.
4. Keep ordinary-access monitoring as the default.
5. Add optional Shizuku integration behind an explicit connection/permission flow and a persistent UserService.
6. Validate ordinary and Shizuku modes on the Vivo T4 (Android 16), recording which per-app metrics are actually available.
7. Only then expose per-app columns/cards and charts. Do not ship fabricated placeholders as live metrics.

## Current implementation status

- Overview and Apps are retained.
- Diagnostics tab and its screen have been removed on the feature branch.
- Diagnostics-only Usage Access collection has been removed.
- Existing aggregate CPU and system RAM collection remain baseline implementations.
- Per-app CPU/RAM and Shizuku integration are not yet implemented; device validation is required before claiming support.
