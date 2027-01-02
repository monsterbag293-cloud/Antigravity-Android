<p align="center">
  <img src="docs/logo.png" width="140" alt="Antigravity for Android logo" />
</p>

<h1 align="center">Google Antigravity for Android (Unofficial Port)</h1>

<p align="center">
  <a href="https://www.android.com/"><img src="https://img.shields.io/badge/Platform-Android%208.0%2B%20%7C%20ARM64-3DDC84.svg?style=flat&logo=android" alt="Platform: Android 8.0+ | ARM64" /></a>
  <a href="https://developer.android.com/jetpack/compose"><img src="https://img.shields.io/badge/Built%20with-Kotlin%20%7C%20Jetpack%20Compose-7F52FF.svg?style=flat&logo=kotlin" alt="Built with Kotlin & Jetpack Compose" /></a>
  <a href="https://github.com/monsterbag293-cloud/Antigravity-Android/releases/latest"><img src="https://img.shields.io/github/v/release/monsterbag293-cloud/Antigravity-Android?label=latest%20stable&color=blue" alt="Latest Stable Release" /></a>
  <a href="https://github.com/monsterbag293-cloud/Antigravity-Android/stargazers"><img src="https://img.shields.io/github/stars/monsterbag293-cloud/Antigravity-Android?style=flat&logo=github" alt="GitHub Stars" /></a>
</p>

> [!IMPORTANT]
> **Maintenance Mode Notice (`v1.5.0` — Final Major Release):** Starting with `v1.5.0`, **Antigravity for Android is entering maintenance mode** and will no longer receive major feature updates—**only critical hot fixes** going forward. Thanks to everyone who tested, filed issues, and followed along!
>
> *Stay tuned* — an unexpected update could still arrive in the future (such as exploring a separate **`v2.0.0`** APK that brings local/non-cloud conversations alongside Google's official mobile app).

> [!NOTE]
> **Official Mobile App vs. This Port:** Google has released an official [Google Antigravity app on Google Play](https://play.google.com/store/apps/details?id=com.google.android.apps.antigravity). While the official app is great for managing remote cloud agents and pairing with a desktop workstation, it only supports cloud chats and remote sessions on mobile.
>
> **This unofficial port runs the full Antigravity workspace locally on-device** using a self-contained PRoot Linux environment—no cloud VM or tethered PC required.

An unofficial native Android port and mobile compatibility runtime for **Google Antigravity**, running Antigravity's autonomous agent environment and workspace directly on Android phones and tablets.


> **Latest Stable Release:** `v1.5.2` (Antigravity `2.43.1`) · **Nightly:** `Antigravity Nightly (Unofficial)` (installs side-by-side)

---

## 📥 Download

<p align="left">
  <a href="https://github.com/monsterbag293-cloud/Antigravity-Android/releases/latest"><img src="https://img.shields.io/badge/Download-Stable%20(Latest)-blue?style=for-the-badge&logo=github" alt="Download Stable" /></a>
  <a href="https://github.com/monsterbag293-cloud/Antigravity-Android/releases/tag/nightly"><img src="https://img.shields.io/badge/Download-Nightly%20(Preview)-purple?style=for-the-badge&logo=github" alt="Download Nightly" /></a>
</p>

| Channel | Android App | Antigravity Runtime | Package ID | App Data & PRoot |
|---|---|---|---|---|
| **[Stable (`v1.5.2`)](https://github.com/monsterbag293-cloud/Antigravity-Android/releases/latest)** | `v1.5.2` (`Antigravity (Unofficial)`) | `2.43.1` | `dev.agentic.workspace` | Separate |
| **[Nightly (Preview)](https://github.com/monsterbag293-cloud/Antigravity-Android/releases/tag/nightly)** | Rolling builds (`Antigravity Nightly (Unofficial)`) | `2.43.1` (Nightly Preview) | `dev.agentic.workspace.nightly` | Separate |

> [!WARNING]
> **Unofficial Client Disclaimer & Account Risk:** This project is an unofficial community port and is not affiliated with or supported by Google. Although it runs the official unmodified upstream `language_server` binary locally inside PRoot and supports BYOK API keys in Settings, running an unofficial client carries potential Terms of Service and account risks (and using BYOK does not necessarily eliminate all service or account risks). **Use at your own risk** (or use a secondary Google account).

---

## Screenshots

<p align="center">
  <img src="docs/screenshots/antigravity_android_showcase.png" alt="Antigravity for Android UI Showcase" width="100%" />
</p>

| Splash / Loading | Chat View | Sidebar Drawer | File Viewer |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/loading_screen.png" width="200" alt="Loading screen" /> | <img src="docs/screenshots/chat_view.png" width="200" alt="Chat view" /> | <img src="docs/screenshots/sidebar_drawer.png" width="200" alt="Sidebar Drawer" /> | <img src="docs/screenshots/Screenshot_20261122-175940.png" width="200" alt="Files and Web View" /> |

---

## Key Features

- **On-Device ARM64 PRoot Runtime (`2.43.1`):** Runs the official `language_server`, Python 3.12, Node.js v22, and Git natively inside an unprivileged Debian 12 PRoot container with `Range`-resumable downloads and runtime migration.
- **Material 3 Dynamic "Default Device Theme":** Live Android 12+ Material You theme toggle inside **Settings → Appearance** (Light & Dark), now harmonizing `--onyx-*`, sidebar, composer, and segmented pill surfaces plus crisp white switch knobs and edge-to-edge `PixelCopy` status/gesture bar blending.
- **Mobile Terminal Quick-Key Bar & Diagnostics Exporter:** Compact toolbar above the keyboard (`Esc`, `Tab`, `Ctrl+C`, `Ctrl+D`, `↑`, `↓`, `←`, `→`, `/`) plus one-tap sanitized **Export Logs & Diagnostics (`.zip`)** in Host Settings.
- **Mobile-First Workspace & Gestures:** Smooth finger-tracked sidebar drawer, always-visible **Add Project (`Folder+`)**, **Host** settings button beside **Settings**, **Software Engineering** default layout, `"This Device"` localization, native voice dictation (`SpeechRecognizer`), launcher shortcuts, and automatic Phone/Tablet layout switching.
- **Swarm & Automations Support:** Full Swarm sidecar UI, persistent scheduled automations with conversation reuse, and rich Android notifications showing the assistant's response.
- **In-App Stable & Nightly Updater:** Switch between Stable and Nightly channels in Host Settings with SHA-256 verified downloads, commit changelog summaries, and one-tap **Switch to / Install Latest Stable** recovery.
- **Fluid Popups & Seasonal Touches:** Unified `AntigravityModalDialog` with spring buttons, optional home-screen shortcut, and automatic seasonal themes (Dec 1–28 Christmas, Dec 29–Jan 7 New Year 2027, Jan 8+ standard — including README & launcher icons).
- **ARMv8.0 Compatibility Mode (QEMU):** Bundles `libqemu-aarch64.so` (with automatic `SIGILL` fallback and a manual Host Settings toggle) to help older ARMv8.0 devices lacking LSE atomics run the standalone backend (compatibility varies by device).
- **Plugins, Skills & Customizations:** Remote HTTP/SSE MCP servers, skills, and Chrome Custom Tab OAuth flows — see [PLUGIN_COMPATIBILITY.md](PLUGIN_COMPATIBILITY.md) for PRoot limitations.
- **Performance & System Integrations:** 64 KB chunked chat sync (helps prevent large-chat `OutOfMemoryError` crashes), WAL-safe SQLite snapshotting, WebView memory-trim handling, Quick Settings tile, Share Sheet (`ACTION_SEND`) receiver, and optional Biometric app lock.

---

## Installation

### Method 1: Direct Install on Android (Recommended)
1. Download the APK from **[Stable Releases](https://github.com/monsterbag293-cloud/Antigravity-Android/releases/latest)** or **[Nightly (Beta)](https://github.com/monsterbag293-cloud/Antigravity-Android/releases/tag/nightly)**.
2. Tap the downloaded `.apk` in your browser or File Manager and allow "Install from unknown sources" if prompted.
3. Tap **Install**. *(Nightly uses `dev.agentic.workspace.nightly`, so it installs side-by-side with Stable and keeps separate app data, PRoot storage, and logins. If upgrading from an older debug build to a release-signed build, uninstall the debug build first.)*

### Method 2: Via ADB
```bash
# Install Stable or Nightly APK:
adb install -r path/to/antigravity.apk

# Launch Stable:
adb shell am start -n dev.agentic.workspace/.MainActivity

# Launch Nightly:
adb shell am start -n dev.agentic.workspace.nightly/.MainActivity
```

---

## Project Structure

```text
Antigravity-Port/
├── app/                        # Android app module (Compose UI, MainActivity, WebView host)
├── core/
│   ├── data/                   # Local storage and repositories
│   ├── designsystem/           # Themes, fluid buttons, modal dialogs, typography
│   ├── model/                  # Shared domain models
│   └── network/                # Jetski bundle loader, gRPC-Web proxy, PRoot lifecycle
├── feature/                    # Conversations, projects, files, browser, settings, terminal
├── docs/                       # Seasonal logos & README screenshots
└── .github/                    # Issue/PR bots, Nightly & Release CI workflows
```

---

## Building from Source

- **Requirements:** `arm64-v8a` Android 8.0+ (API 26+), JDK 17, Android SDK API 34.
- **Recommended RAM:** 6 GB+ recommended for local PRoot (`4 GB+` recommended for remote mode; these are recommendations, not hard minimums).

```bash
# Debug build
./gradlew :app:assembleDebug

# Release / Nightly builds (uses keystore.properties if signing locally)
./gradlew :app:assembleRelease
./gradlew :app:assembleNightly
```

---

## Community, Known Issues & Feedback

- **Known Issues:** Check [KNOWN-ISSUES.md](KNOWN-ISSUES.md) and [PLUGIN_COMPATIBILITY.md](PLUGIN_COMPATIBILITY.md) before filing.
- **Bug Reports:** Open a [Bug Report](https://github.com/monsterbag293-cloud/Antigravity-Android/issues/new?template=bug_report.yml) with your device model, Android/app version, and steps to reproduce.
- **Feature Requests & Ideas:** Submit a [Feature Request](https://github.com/monsterbag293-cloud/Antigravity-Android/issues/new?template=feature_request.yml&labels=enhancement) or join [GitHub Discussions](https://github.com/monsterbag293-cloud/Antigravity-Android/discussions).

---

## Credits & Acknowledgements

- **Fluid Spring Buttons:** Spring-squish popup button physics are inspired by [bilalgursen/liquid-glass](https://github.com/bilalgursen/liquid-glass) (MIT License).

---

> [!IMPORTANT]
> ### Legal Disclaimer & Trademark Notice
> This project is an **independent, community-maintained compatibility layer** and is **not** created, endorsed, sponsored, or affiliated with Google LLC or Alphabet Inc.
>
> * **Google Antigravity**, **Gemini**, and related trademarks, logos, and service assets are the exclusive intellectual property of **Google LLC**.
> * This repository **does NOT claim any ownership or license** over Google's proprietary binaries, assets, or trademarks.
> * All rights to the underlying Antigravity software remain reserved by their respective copyright holders.
