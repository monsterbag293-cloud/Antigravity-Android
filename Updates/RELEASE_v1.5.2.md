# Antigravity for Android (Unofficial) — v1.5.2

**Version:** `1.5.2` (`versionCode = 10`)  
**Target Upstream Runtime:** Antigravity `2.43.1` (`2.43.1-4643048328658944`)  
**Release Artifact:** *(populated automatically by GitHub Actions)*  
**Size:** *(populated automatically by GitHub Actions)*  
**SHA-256:** *(populated automatically by GitHub Actions)*

> **Unofficial Notice:** This is an **unofficial community port** of Google Antigravity and is **not affiliated with, endorsed by, or sponsored by Google**. All APKs are signed by this project's CI release pipeline (`Antigravity (Unofficial)`).
>
> **Maintenance Mode:** Following `v1.5.0`, this repository is in maintenance mode — receiving critical hot fixes, stability fixes, and performance improvements.

---

## What's Fixed & Improved in v1.5.2

- **Issue #11 Fixed (Remote/Computer Projects, Models & Settings Persistence):**
  - Merged **all** decoded frames from `JetboxSubscribeToSummaries` (`transformMergedSummariesStreamResponse`) instead of dropping secondary frames — fixing missing conversations across multiple paired computers/peers on `backend=2`/`backend=4`.
  - Increased the inter-frame grace window for remote summary/project streams (`20ms` → `350ms`) and preserved peer summaries in sorted `TreeMap` order inside `ConversationCacheStore` so incremental updates from one paired computer neither wipe another peer's chats nor thrash `persistToDisk()`.
  - Routed **`SubscribeToRemoteControlLocations`**, **`ProjectUpdatesStream`**, and **`GetUserStatus`** over `LocalStreamProxyServer` (persistent loopback TCP) — eliminating the `1.09s` `[ProjectUpdates] Remote Control disconnected` reconnect storm that repeatedly aborted in-flight `GetUserStatus({ remoteControlInstanceId })` calls and left remote conversations stuck on **`Loading models...` / `No Model Selected`**.
  - Added a `200 OK` cached `cascadeModelConfigData` / `remoteCascadeModelConfigOverride` fallback in `RemoteHubProxyHandler` and a `10s` `GetUserStatus` timeout.
  - Made `nativeStorage` (`app_storage.json`) **synchronized, in-memory cached, and atomically written** (`.tmp` → rename with `.bak` recovery) so concurrent writes can no longer truncate or reset user settings.
- **New Year 2027 Logo, Monochrome Icon & Unified Splash (Extended Through Jan 7):**
  - Added adaptive color + custom **monochrome** New Year 2027 launcher icons (`ic_launcher_new_year`, `ic_launcher_new_year_monochrome`) scaled cleanly to match normal & Christmas icon weight, plus `.MainActivityNewYear` activity-alias (enabled before disabling old aliases).
  - Updated `SettingThingsUpLoadingScreen` (`90%` stage) and unified `MainActivity`'s pre-bundle splash with `JetskiWebViewHost`'s `#000000` New Year loading screen so the logo no longer flickers between New Year and normal during startup.
  - Updated `docs/logo_new_year.png`, `docs/logo.png`, and `.github/workflows/seasonal-logo.yml`: **Dec 1–28** Christmas, **Dec 29–Jan 7** New Year 2027, **Jan 8–Nov 30** Standard.
- **Major Performance Overhaul (Up to 7× Lower CPU, 25× Lower WebView CPU):**
  - Killed the idle reconnect/GC storm (WebView idle dropped from `77.4%` → `0–3%`, app from `154%` → `~24%` active / low idle).
  - Eliminated per-frame `querySelector()`, `getComputedStyle()`, `offsetWidth` forced reflows, and `:root` `--agy-sb-blur` invalidations during sidebar & Settings drawer swiping; now caches elements on `touchstart`, drives `#agy-sidebar-scrim` opacity directly on the GPU compositor layer, and throttles via `requestAnimationFrame`.
  - Upgraded mobile drawer containment to `contain: layout style paint !important`, replaced O(n²) Base64 concatenation with **32 KB chunked encoding**, cached `observeVp`, fixed the unescaped `.bg-black/45.z-40` `closest()` `SyntaxError`, set `WebView.RENDERER_PRIORITY_IMPORTANT`, and added `&agyp=v152p6` cache-busting so WebView always loads the latest patched `main.js`.
  - Bumped `appVersion` override and bundle cache prefix to `1.5.2` (`patched_v152_p6_`).
- **Remote Control Deep Link / QR Code Support (`https://antigravity.google.com/r/*`):**
  - Registered `https://antigravity.google.com/r/` (and unwrapped `AccountChooser?continue=...` URLs) in `AndroidManifest.xml` / `MainActivity` / `JetskiWebViewHost`.
  - > **Notice:** Because Google's official Android app holds verified domain ownership (`autoVerify` / Digital Asset Links) for `antigravity.google.com`, scanning a Remote Control QR code opens Google's official app by default when it is installed. To open links in **Antigravity (Unofficial)** instead, disable *"Open supported links"* for the official app under **App info → Open by default**. Also note that opening a `/r/<id>` link directly currently loads the web view inside the app, while signing into the same Google account already syncs paired computers natively in the sidebar (💻 icon).

---

> **Install Note:** Signed CI release build (`versionCode = 10`, `versionName = "1.5.2"`). Built and SHA-256 verified automatically by GitHub Actions. If upgrading from an older debug-signed build, uninstall the debug APK first.
