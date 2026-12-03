# Full Lock LSPatch Edition — Lab 0 (2026-11-08)

## Current delivery
- Experimental APK assembled and installed on non-root Infinix X6856 (Android 16), serial 140712553K101646.
- Separate package: `com.fulllock.app.lspatch`; normal Full Lock package `com.fulllock.app` remains installed.
- Build: `gradlew.bat :app:assembleDebug -PlspatchEdition=true --offline`.
- Output copy: `app/build/lspatch-lab/FullLock-LSPatch-Lab-v0.1.47.apk`.
- No release publication, no existing Full Lock uninstall, no modification or patch of Driver APK.
- The app launches and MainActivity is top-resumed. Android/Gradle smoke tests passed.
- Unmodified `:app:assembleDebug` also builds successfully.

## Explicit limitations
- **This is an installed edition shell, NOT a working LSPatch Hook integration.**
- Root mode is intentionally disabled for the experimental application. A drawer banner identifies its unsupported driver-probe features.
- The legacy Probe currently requires `RelayEndpoint` connected through a root helper; LSPatch alone does not implement that relay.
- No target APK was patched; there is no claim of real Driver data being available.
- No LSPatch runtime injection / IPC / acceptance tests have been run.
- The debug APK is not release signed. AppIntegrity permits debug builds; production requires a separate correctly signed edition policy.

## Design for the next isolated implementation
1. Build a developer-owned sample target app + Legacy Xposed canary module. Prove that the installed LSPatch runtime loads an API-82 module on Android 16. Record diagnostics without touching a third-party APK.
2. Design a non-root IPC with explicit user pairing and strong caller verification. Do NOT reuse the root relay bootstrap or expose action operations from an unpaired process.
3. Move Probe transport behind a stable interface while leaving existing Root bridge unchanged. Validate message bounds, identity, freshness, race conditions, and lifecycle.
4. Enable only read-only snapshots first. Authorizations for UI actions require a separate security review.
5. Add LSPatch installation diagnostics and failure states, then on-device tests of restart, screen off, data continuity, and teardown.
6. Only with authorization and application compatibility confirmation, evaluate target-app patching, update/signature constraints, and product distribution.

## Source changes in the existing dirty working tree
- app/build.gradle: opt-in `lspatchEdition` experimental debug package and BuildConfig flag.
- app/src/main/AndroidManifest.xml: app-label manifest placeholder.
- app/src/main/java/com/fulllock/app/RootMode.java: root mode disabled in lab edition.
- app/src/main/java/com/fulllock/app/MainActivity.java: skip root auto-upgrade and show explicit lab status instead of root toggle.

No Git commit, push, publication or existing release update was performed.

## Follow-up: Module discovery fix
- Initial controller APK was not an Xposed module; LSPatch cannot list it as one.
- Added independent debug Probe module build with `-PlspatchEdition=true`, package `com.fulllock.driverprobe.lspatch` and label `Full Lock LSPatch Module (Lab)`.
- Verified `xposedmodule`, `xposeddescription`, `xposedminversion`, and `xposedscope` are present in compiled APK manifest using Android SDK aapt.
- Installed the standalone module through ADB on connected device successfully, without uninstalling original apps.
- APK: `app/build/lspatch-lab/FullLock-LSPatch-Module-v0.0.44.apk`; SHA-256: `9eedd77de4804e47cdc3d517780b073ed3f6e785cbcB4E600335CC85BA3E63CD` (case-insensitive).
- Normal non-LSPatch Driver Probe debug build still passes.
- This proves Android package/module metadata installation, **not** the LSPatch Manager's UI discovery or runtime injection. Target APK has not been patched; legacy Probe still relies on root-only relay and cannot deliver data to this edition yet.
