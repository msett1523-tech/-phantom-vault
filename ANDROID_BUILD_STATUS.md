# PHANTOM VAULT — Android native foundation

This repository now contains the first native Android module alongside the existing browser experiment.

## Included in v0.1.0
- Kotlin Android application skeleton.
- Explicit Android special-access screen for MANAGE_EXTERNAL_STORAGE.
- A user-triggered inventory scan of readable shared-storage files.
- Skips Android/data and Android/obb, which remain restricted by Android.
- Shows file paths and aggregate size locally on the source device.

## Not implemented yet
- Device pairing / invite and authenticated session protocol.
- Encrypted network transport and receiver-side file reconstruction.
- Background transfer service, resumable transfers, duplicate detection, and integrity verification.
- APK build, installation, or real-device testing.

## Important Android behavior
The all-files special access is granted by the user in Android Settings; an app cannot silently grant itself that access. Google Play distribution also has policy restrictions for this permission. Even with it, Android does not expose other apps' private internal data, and some system-managed locations remain inaccessible.

## Build
Open this repository in Android Studio (Giraffe or newer), allow Gradle sync, then build the app module. This repository commit is source code, not a compiled or tested APK.
