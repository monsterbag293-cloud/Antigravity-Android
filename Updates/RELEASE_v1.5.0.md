# Antigravity for Android (Unofficial) — v1.5.0

**Version:** `1.5.0` (`versionCode = 8`)  
**Target Upstream Runtime:** Antigravity `2.43.1` (`2.43.1-4643048328658944`)  
**Release Artifact:** *(populated automatically by GitHub Actions)*  
**Size:** *(populated automatically by GitHub Actions)*  
**SHA-256:** *(populated automatically by GitHub Actions)*

> **Maintenance Mode Notice:** Starting with `v1.5.0`, **Antigravity for Android enters maintenance mode** — **hot fixes only**, with no more major feature updates planned. Stay tuned for any unexpected future updates (such as exploring a separate **`v2.0.0`** APK pairing local/non-cloud conversations alongside Google's official mobile app).

---

## What's New in v1.5.0

- **Antigravity `2.43.1` Support & Migration:**
  - Upgraded `TARGET_UPSTREAM_VERSION` to `2.43.1` (`2.43.1-4643048328658944`, `268,063,720` bytes) with legacy `2.42.0` / `2.41.1` detection and smooth in-app migration.
  - Added `(restart for vX)` clarity note on Host Settings after migrating while an older process is still running, and fixed duplicate `"Downloading: Downloading backend runtime"` text.
  - All `10/10` core Jetski mobile patches match cleanly on `2.43.1`.
- **Full Material 3 Dynamic Theme Harmony & Live Appearance Sync:**
  - Extended M3 theme overrides to `--onyx-frame`, `--onyx-raised`, `--onyx-well`, `--onyx-key`, `--onyx-selected`, `--shell`, `--sidebar-muted`, and `--sidebar-secondary` so the composer, sidebar drawer, active rows, and segmented pills match the active Material You palette across Light and Dark modes.
  - Fixed **Issue #10**: **Default Device Theme** switch now matches the exact pixel dimensions of **Seasonal touches** (`44×24px`, `16×16px` knob) and keeps its knob crisp white (`#FFFFFF`) unless the track is pure white.
  - Eliminated the 1-frame opposite-color flash when toggling M3 ON by always supplying `dark`/`light` palettes upfront on Android 12+ (`API 31+`) and guarding missing color values.
  - Live **Dark Theme / Light Theme** card sync updates `Preset`, `Background`, `Foreground`, `Accent`, and swatches cleanly on both ON and OFF.
  - Hex pills in **Appearance** now open the native color slider popover directly when tapped anywhere on the pill (read-only, no accidental keyboard popup).
- **Major Performance & Animation Overhaul:**
  - **88.6% WebView idle CPU reduction** on Pixel 10 Pro (`132%` / `1.3 GB` → `15.1%` / `410–502 MB`) by fixing the full-subtree `MutationObserver` storm, short-circuiting `m3SyncTimer` outside Appearance, caching `applyActiveM3Styles` signatures, and stripping repeated tooltip DOM mutations.
  - **Instant 120Hz edge-to-edge bars:** Disabled the delayed Compose `PixelCopy` `Canvas` overlay that lagged behind drawers, sidebars, and theme toggles.
  - **Smooth keyboard / chatbox slide-up:** Animated the single composer container directly via GPU-composited `translate3d` (`cubic-bezier(0.2, 0, 0, 1)`) instead of invalidating `:root` CSS vars and `form:has(textarea)`.
  - Added subtle `EFFECT_TICK` send-message haptic when tapping Send or pressing `Enter`.
- **Mobile Terminal Quick-Key Bar & One-Tap Diagnostics Exporter:**
  - Compact floating quick-key bar above Gboard (`Esc`, `Tab`, `Ctrl+C`, `Ctrl+D`, `↑`, `↓`, `←`, `→`, `/`) with smooth IME resizing.
  - One-tap **Export Logs & Diagnostics (`.zip`)** in Host Settings with `clipData` read-grant support for all Android share targets.
  - Fixed non-base64 `data:` URL decoding (`Uri.decode`) and automatic MIME extension inference for WebView exports/downloads.
- **Unofficial Branding, Localization & UI Polish:**
  - Updated launcher names to `Antigravity (Unofficial)` and `Antigravity Nightly (Unofficial)` and added `unofficial` to the release APK filename.
  - Localized `"This Computer"` / `"your computer"` / `"the computer"` references to `"This Device"` / `"your device"` / `"the device"` across `main.js` and `i18n/en.json` (preserving `"Computer Use"` and `"computer view"`).
  - Seeded fresh installs to **Software Engineering** (`productSkin = 1`) instead of **Knowledge Work** (`2`).
  - Fixed **Issue #9** (ghost `Toggle Side Panel` on open sidebar), removed the tinted top-right `[|]` overlay box, hid the duplicate background `X` while the Settings drawer is open, improved sidebar row spacing, and themed the **Create or Open Project** modal without jarring auto-focus keyboard popup.
- **Stability & Automation:**
  - Eliminated repeating `SQLiteLog: (10) POSIX Error : 9 / SQLite Error : 3850` warnings by snapshotting live WAL-mode `conversation_summaries.db` (+ `-wal`/`-shm`) before read-only inspection.
  - Silenced startup `android_proot.md` `ENOENT` warnings and replaced the outdated `"Liquid Glass Mode"` loading tip.
  - Updated Gemini-powered **`Antigravity Bot`** with `.zip` diagnostics analysis and Google's official mobile app routing for Remote Control / cloud-only requests.

---

> **Install Note:** Signed CI release build (`versionCode = 8`, `versionName = "1.5.0"`). Built and SHA-256 verified automatically by GitHub Actions. If upgrading from an older debug-signed build, uninstall the debug APK first.
