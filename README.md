# Internet Speed Meter

Android app for monitoring device network traffic.

## Features in this build
- Live device-wide download and upload traffic rates.
- Ongoing notification while monitoring is active.
- Basic active connection status (Wi-Fi, cellular, Ethernet, or disconnected).
- Shortcuts to Android mobile-network, Wi-Fi, and wireless settings.
- Guidance to return the preferred network mode to Automatic if a manual mode causes connection problems.

## Important limitations
Android and device manufacturers control which preferred network modes are available. This app opens Android settings; it does not force LTE/5G mode changes, unlock unsupported radio modes, or amplify signal. Traffic counters are device-wide and are not the same as carrier billing totals. A real internet speed test requires a suitable test endpoint and is not included in this build.

## Build
GitHub Actions builds a debug APK with `gradle :app:assembleDebug` and uploads it as the `Internet-SPM-debug-apk` artifact.
