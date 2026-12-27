# Antigravity for Android — v1.5.0 Release Plan

**Target Version:** `1.5.0` (`versionCode = 8`)  
**Theme:** `iDroid`-Style Rolling Nightlies, Gemini-Powered `Antigravity Bot`, `v2.41.1` Support & Power Mobile Features

---

## Release & Git Discipline
- **Atomic Commits:** Commit and push **every completed, tested feature (or small cohesive feature group)** directly to `main` instead of batching thousands of lines at once.
- **Benefits:** Keeps diffs small and reviewable, makes `git bisect` / reverts trivial, and automatically triggers a verified rolling Nightly APK on each push.

---

## Phase 1: `iDroid`-Style Nightly CI & Gemini `Antigravity Bot`

- [x] **Push-to-Main Rolling Nightly ([.github/workflows/nightly.yml](.github/workflows/nightly.yml)):**
  - Trigger on `push` to `main` (with `paths-ignore` for `*.md`, `Plans/`, `Updates/`, `.github/ISSUE_TEMPLATE/`), `workflow_dispatch`, and daily `cron` fallback.
  - Skip duplicate builds on `cron` if `nightly.json`'s `commitSha` already equals `$GITHUB_SHA`.
  - Add `concurrency` cancellation for PRs, Gradle/JDK caching, `:core:network:testDebugUnitTest` + `:app:assembleRelease` + `apksigner verify` gate before publishing, and recent commit summaries in `nightly.json`.
- [x] **Gemini-Powered Issue Triage Bot ([.github/workflows/issue-triage.yml](.github/workflows/issue-triage.yml)):**
  - Upgrade keyword-only triage into **`Antigravity Bot`** powered by `GEMINI_API_KEY` (Gemini Flash).
  - Auto-check for attached logs/screenshots (`needs-logs` when missing), cross-check `KNOWN-ISSUES.md` and recent releases, apply `bug` / `duplicate` / `fixed` / `device:*` / `area:*` labels, and post a helpful reply.
- [x] **PR Review & Build Gate ([.github/workflows/pr-review.yml](.github/workflows/pr-review.yml)):**
  - Run unit tests + debug/release build check and Gemini Flash advisory PR review (checking for regressions, OOM risks, and accidental secrets/PII).
- [x] **Add [KNOWN-ISSUES.md](KNOWN-ISSUES.md):** Document current platform constraints (PRoot `exebox` / `CLONE_NEWUSER`, `ARMv8.0` QEMU mode, `Knowledge Work` default in `2.41.1`).

---

## Phase 2: Antigravity `v2.41.1` Support & Migration

- [x] Update `TARGET_UPSTREAM_VERSION` in [BackendProvisioningManager.kt](core/network/src/main/kotlin/dev/agentic/core/network/hub/BackendProvisioningManager.kt) to `"2.41.1"` (`2.41.1-6030960702128128`, `251,745,256` bytes) with `2.40.0` legacy detection and migration prompt support.
- [x] Verify existing `JetskiBundleLoader` mobile/theme/terminal patches against `2.41.1` on Pixel 10a.

---

## Phase 3: High-Impact Mobile Features

- [x] **One-Tap Log & Diagnostics `.zip` Exporter:** Export sanitized app, WebView, PRoot `language_server`, RAM, and device/QEMU info into a shareable `.zip` for GitHub issues (once shipped, require attached logs in `Antigravity Bot` before full triage).
- [x] **Mobile Terminal Quick-Key Bar:** Compact toolbar above the keyboard (`Esc`, `Tab`, `Ctrl+C`, `↑`, `↓`, `/`, `|`) for fast terminal control on mobile.
- [x] **Rich Nightly Updater:** Show commit changelog summaries in the update prompt and add one-tap **Switch to Stable / Reinstall Stable** recovery in Host Settings.

---

## Phase 4: Multi-Device Verification & `v1.5.0` Release

- [x] Update launcher `app_name` in `app/src/main/res/values/strings.xml` and `app/src/nightly/res/values/strings.xml` to `Antigravity (Unofficial)` / `Antigravity Nightly (Unofficial)` so unofficial status is clear at a glance.
- [x] Bump `app/build.gradle.kts` to `versionCode = 8` / `versionName = "1.5.0"` and in-app `appVersion` to `"1.5.0"`.
- [x] Upgrade target upstream runtime to `2.43.1` (`2.43.1-4643048328658944`, legacy `2.42.0` migration verified live on Pixel 10 Pro).
- [x] Fix Issue #9 (ghost `Toggle Side Panel` on open sidebar), Issue #10 (white **Default Device Theme** switch knob), WAL SQLite `3850` log spam, `i18n/en.json` `"This Device"` localization, `Software Engineering` default skin seeding, and Material 3 `--onyx-*` / sidebar / composer surface harmony.
- [x] Verify Nightly `v1.5.0` on **Pixel 10 Pro** (`0.73%` janky frames, `p50=5ms`, `p95=8ms`, `0` SQLite/OOM/fatal errors).
- [ ] User final verification before tagging `v1.5.0` for signed CI release.
- [ ] Prepare `Updates/RELEASE_v1.5.0.md` *(drafted)* and tag `v1.5.0` for signed CI release (entering maintenance mode: hot fixes only).
- [ ] *(After `v1.5.0` Stable ships)* Update `.github/ISSUE_TEMPLATE/bug_report.yml` to include a Diagnostics `.zip` attachment field.
