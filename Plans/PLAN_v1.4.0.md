# Antigravity for Android — v1.4.0 Release Plan

**Target Version:** `1.4.0` (`versionCode = 6`)  
**Theme:** Material 3 Dynamic Device Theme, In-App Auto-Updater, PRoot Plugin Reliability & Performance

---

## Overview

**v1.3.0** delivered Antigravity `2.38.0` support, fast cold-start, edge-to-edge UI, OS-style Aurora onboarding, embedded Git OAuth (with Google Sign-In) + on-demand PRoot Git login prompting, duplicate conversation cleanup, and landscape inset fixes.

**v1.4.0** is a major polish & platform release structured across 6 phases.

---

## Phase 1: Material 3 Dynamic Color ("Default Device Theme") & UI Polish

- [x] Add **"Default Device Theme"** on/off switch in Host Settings (`SettingsScreen.kt`) using the official Antigravity switch style, persisted in `SharedPreferences`.
- [x] Auto-detect `isSystemInDarkTheme()` on Android 12+ (`API 31+`) to pick `dynamicLightColorScheme(context)` vs `dynamicDarkColorScheme(context)` (falling back gracefully to Antigravity's default palette on older Android).
- [x] Map **Background** (`colorScheme.background`), **Foreground** (`colorScheme.onBackground`), and **Accent** (`colorScheme.primary` paired with `onPrimary`) into both Compose `MaterialTheme` and `jetski-web` CSS custom properties (`--background`, `--foreground`, `--primary`, `--sidebar`, etc.) without oversaturating backgrounds or breaking code-block/semantic contrast.
- [x] Apply live theme updates to the WebView and native Compose sheets without requiring an app restart.

---

## Phase 2: In-App Nightly & Stable Auto-Updater

- [ ] Add GitHub Actions workflow to build signed nightly/release APKs and publish `nightly.json` metadata (`commitSha`, `versionCode`, `sha256`, `apkUrl`).
- [ ] Add **Release Channel (Stable / Nightly)** toggle in Host Settings.
- [ ] Implement in-app update check, SHA-256 verification, and one-tap `FileProvider` + `REQUEST_INSTALL_PACKAGES` Package Installer flow with **"Skip this build"** support.

---

## Phase 3: On-Device Performance & Memory Optimization

- [ ] Profile large `.md` file opening, diff rendering, and cloud conversation hydration.
- [ ] Reduce WebView/JS memory churn and tune PRoot background polling under battery/thermal pressure.
- [ ] Verify smooth scrolling and zero UI jank on mid-range phones and tablets.

---

## Phase 4: Plugin & Context Provider Reliability inside PRoot

- [ ] Investigate and resolve PRoot sandbox `fork/exec /usr/bin/language_server: operation not permitted` edge cases for plugin CLIs (e.g. `gdrive`) and sidecar tools.
- [ ] Verify end-to-end plugin auth, attachment handling, and Context Providers inside PRoot.

---

## Phase 5: Multi-Device & Multi-Backend Verification

- [ ] Verify On-Device Standalone, Online/Cloud Remote mode, Desktop Hub pairing, and Gemini API (BYOK) end-to-end.
- [ ] Test **Pixel 10 Pro** (Android 15/16 M3 Light & Dark dynamic themes, portrait & landscape) and **Galaxy Tab A8 (SM-X200)** (`ARMv8.0` QEMU mode).

---

## Phase 6: Release Prep, Version Bump & Release Notes

- [ ] Bump `app/build.gradle.kts` to `versionCode = 6` / `versionName = "1.4.0"`.
- [ ] Run full unit test suites (`testDebugUnitTest`) and `assembleRelease`.
- [ ] Update `README.md` and write `Updates/RELEASE_v1.4.0.md` with final APK size & SHA-256.
- [ ] Audit `git status` & `.gitignore` (zero APKs, upstream binaries, or secrets) before pushing `v1.4.0`.
