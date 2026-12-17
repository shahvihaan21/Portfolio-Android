# M0 scope and known limits

## Intended device

- First validation device: Vivo T4 (user-reported Android 16).
- The app reports its actual runtime manufacturer, model, Android release, API level and build display. These runtime values are authoritative for the test session.
- Minimum supported API is currently 29. Compatibility and target SDK decisions must be revisited before release.

## Implemented in this prototype

| Capability | Implementation | Caveat |
|---|---|---|
| Aggregate CPU | `/proc/stat` counters, 1-second sampling | Experimental; OEM may deny access; first sample is baseline only |
| System RAM | `ActivityManager.MemoryInfo` | Used RAM is total minus available; not a sum of per-app memory |
| Battery | Sticky battery broadcast | Level and charging state only |
| Thermal | `PowerManager.currentThermalStatus` | Thermal severity category, not a temperature in degrees |
| App inventory | Launcher intent query | Launcher-visible apps only; no broad installed-package permission |
| Processes | `getRunningAppProcesses()` | Best-effort and potentially incomplete |
| Usage | `UsageStatsManager` | Optional special access; aggregated foreground duration, not live CPU |

## Explicitly not implemented

- Force-stop or kill of other apps.
- Per-app CPU utilization.
- Per-app RAM for other UIDs.
- Complete process enumeration.
- CPU temperature, GPU temperature or hardware sensor scraping.
- Background foreground-service monitoring.
- Network transmission, analytics or account system.

## Safety posture

The prototype uses public Android APIs, does not request root or accessibility access, does not call hidden APIs, and does not perform destructive actions on other apps. The optional Usage Access permission is initiated by the user through Android Settings.
