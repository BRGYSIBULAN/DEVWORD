# AGLUMO WORD for Android — initial port scaffold

This Android project packages the WordCraft WebAssembly build inside an Android WebView. The app assets are bundled into the APK, so the editor can start without an internet connection once the APK is installed.

## Current scope

- Android application shell for phones and tablets.
- Bundled WebAssembly app; no remote web server is required at runtime.
- Android document picker for opening files.
- Android document-creation picker for saving exported files.
- Explicit `application/wasm` MIME handling for WebAssembly assets.

## Build

The GitHub Actions workflow `.github/workflows/android-debug.yml` builds the pinned upstream WordCraft web app and packages it into a debug APK.

Run it from GitHub Actions using **Android debug APK → Run workflow** on the `android-port` branch. The APK is uploaded as a workflow artifact.

## Important limitations — not yet verified

This is an initial integration scaffold, not a completed Android port. It still needs:

1. A successful CI build and installation test on real Android phones and tablets.
2. Verification that WordCraft's web host works correctly inside Android WebView.
3. End-to-end open/save tests for DOCX, PDF and other supported formats.
4. Reliable handling of large documents and binary downloads.
5. Keyboard, IME, selection handles, touch gestures, rotation and multi-window testing.
6. Offline persistence and recovery tests after force-close/restart.
7. Android print/share integration and error reporting.
8. AGLUMO's green theme applied to the editor itself, not just the Android shell.

The browser build and native Android wrapper do not by themselves prove complete Microsoft Word feature parity. Do not call this release-ready until those tests pass.
