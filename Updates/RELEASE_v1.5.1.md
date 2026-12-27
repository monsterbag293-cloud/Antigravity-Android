# Antigravity for Android (Unofficial) — v1.5.1

**Version:** `1.5.1` (`versionCode = 9`)  
**Target Upstream Runtime:** Antigravity `2.43.1` (`2.43.1-4643048328658944`)  
**Release Artifact:** *(populated automatically by GitHub Actions)*  
**Size:** *(populated automatically by GitHub Actions)*  
**SHA-256:** *(populated automatically by GitHub Actions)*

> **Unofficial Notice:** This is an **unofficial community port** of Google Antigravity and is **not affiliated with, endorsed by, or sponsored by Google**. All APKs are signed by this project's CI release pipeline (`Antigravity (Unofficial)`).
>
> **Maintenance Mode:** Following `v1.5.0`, this repository is in maintenance mode — receiving critical hot fixes and minor polish only.

---

## What's Fixed & Updated in v1.5.1

- **Fixed Fresh-Launch Black Screen:**
  - Previously, on a fresh install after downloading the runtime, `patchMainJsForMobile()` took ~33 seconds on first run while the loading overlay timed out after 24 seconds and forcibly dismissed itself — leaving a blank black WebView until React finished mounting.
  - The loading splash now stays visible until `#root` actually mounts (while still surfacing genuine WebView errors immediately via the error/reload card if one occurs).
  - First-boot dialogs (**Device Theme**, **Update Available**, and **Git Login**) now wait until the workspace UI is loaded instead of popping up over the loading screen.
  - Guarded the `hideThinkingEffort` runtime regex with a fast `contains(...)` check to avoid unnecessary full-bundle regex scans on first run.
- **New Year 2027 Seasonal Theme (Automatic Date Schedule):**
  - **Dec 1 – Dec 28:** Christmas theme (Santa-hat logo, falling snow, bottom presents, holiday launcher icon).
  - **Dec 29 – Jan 4:** New Year 2027 theme (gold party-hat logo, subtle twinkling starfield, occasional sleek gold/silver fireworks framing the upper sky, no snow/presents, standard launcher icon).
  - **Jan 5 – Nov 30:** Standard theme (normal logo, no seasonal animations, standard launcher icon).
- **Version Consistency:**
  - Bumped `appVersion` override and bundle cache prefix to `1.5.1` (`patched_v151_p1_`).

---

> **Install Note:** Signed CI release build (`versionCode = 9`, `versionName = "1.5.1"`). Built and SHA-256 verified automatically by GitHub Actions. If upgrading from an older debug-signed build, uninstall the debug APK first.
