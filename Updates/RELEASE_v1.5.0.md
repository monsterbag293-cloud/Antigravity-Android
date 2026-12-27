# Antigravity for Android — v1.5.0 (Final Major Release)

**Version:** `1.5.0` (`versionCode = 8`)  
**Status:** Pre-release verification candidate (pending final sign-off before tagging `v1.5.0` official release)  
**Target Upstream Runtime:** Antigravity `2.43.1` (`2.43.1-4643048328658944`)

> **Maintenance Mode Notice:** Starting with `v1.5.0`, Antigravity for Android enters **maintenance mode** — **hot fixes only**, with no more major feature updates planned. Stay tuned for any unexpected future updates (such as exploring a separate `v2.0.0` APK pairing local/non-cloud conversations alongside Google's official mobile app).

---

## What's New in v1.5.0

- **Antigravity `2.43.1` Support & Migration:**
  - Upgraded `TARGET_UPSTREAM_VERSION` to `2.43.1` (`2.43.1-4643048328658944`, `268,063,720` bytes) with legacy `2.42.0` / `2.41.1` detection and smooth in-app migration.
  - All `10/10` core Jetski mobile patches match cleanly on `2.43.1`.
- **Full Material 3 Dynamic Theme Surface Harmony:**
  - Extended `applyActiveM3Styles` to theme `--onyx-frame`, `--onyx-raised`, `--onyx-well`, `--onyx-key`, `--onyx-selected`, `--shell`, `--sidebar-muted`, and `--sidebar-secondary` so the composer, left sidebar drawer, active rows, and segmented pills match the active Material You palette across Light and Dark modes.
  - Fixed **Issue #10**: the **Default Device Theme** switch knob now stays crisp white (`#FFFFFF`) unless the track color is pure white.
- **Mobile Terminal Quick-Key Bar & One-Tap Diagnostics Exporter:**
  - Compact floating quick-key bar above Gboard (`Esc`, `Tab`, `Ctrl+C`, `Ctrl+D`, `↑`, `↓`, `←`, `→`, `/`) with smooth IME resizing and zero overlap.
  - One-tap **Export Logs & Diagnostics (`.zip`)** in Host Settings for sanitized issue triage.
- **Unofficial Branding & Localization Polish:**
  - Updated launcher names to `Antigravity (Unofficial)` and `Antigravity Nightly (Unofficial)`.
  - Patched both `main.js` and `i18n/en.json` so local device picker strings read `"This Device"` while keeping `"Computer Use"` intact.
  - Seeded fresh installs to **Software Engineering** (`productSkin = 1`) instead of **Knowledge Work** (`2`) so `Terminal` and `Review` appear out of the box.
- **Stability, Performance & Bug Fixes:**
  - Fixed **Issue #9**: removed the `agy-sidebar-open` rule that hid `Toggle Side Panel` into a blank bordered box when the sidebar opened.
  - Eliminated repeating `SQLiteLog: (10) POSIX Error : 9 / SQLite Error : 3850` warnings by snapshotting live WAL-mode `conversation_summaries.db` (+ `-wal`/`-shm`) before read-only inspection.
  - Synchronized `getOrPatchMainJs()` and guarded startup phone-vs-tablet layout detection (`body.agy-layout-phone`), eliminating Nightly startup heap-thrash freezes.
  - Added Gemini-powered **`Antigravity Bot`** issue triage with `.zip` diagnostics analysis, spam handoff, and Google's official mobile app routing for Remote Control / cloud-only requests.
  - Added rich Nightly updater changelogs and one-tap **Switch to / Install Latest Stable** recovery in Host Settings.

---

## Verification Snapshot (Pixel 10 Pro · `2.43.1` + `v1.5.0-nightly`)
- **Unit tests (`:core:network:testDebugUnitTest`):** `99` total, `0` failures, `0` errors, `3` skipped.
- **Nightly APK (`app/build/outputs/apk/nightly/app-nightly.apk`):** `44,056,917` bytes.
- **Rendering (`gfxinfo`):** `5,765` frames, `42` janky (`0.73%`), `p50 = 5ms`, `p90 = 7ms`, `p95 = 8ms`, `p99 = 20ms`.
- **Logs (`logcat`):** `0` `SQLiteLog 3850`, `0` `OutOfMemory`, `0` `FATAL EXCEPTION`.
