# Known Issues & Platform Constraints

## PRoot Terminal Sandbox (`Auto` Execution Mode)
- **Symptom:** Settings → General → Permissions notes that `Auto` needs the terminal sandbox, which isn't available on this host.
- **Cause:** Android's app sandbox blocks unprivileged `CLONE_NEWUSER` namespaces (`exebox`) inside PRoot.
- **Status:** Expected behavior; `enableTerminalSandbox` is automatically set to `false` so commands execute inside the PRoot rootfs safely.

## Older ARM64 Devices (e.g. Galaxy Tab A8 `SM-X200`)
- **Symptom:** `language_server` crashes on startup with `SIGILL` on ARMv8.0 CPUs lacking LSE atomics.
- **Workaround:** Enable **ARMv8.0 Compatibility (QEMU)** in **Host Settings** and restart the backend.

## Remote Control & Cloud-Chat Sessions
- **Note:** Google has released an official [Antigravity app on Google Play](https://play.google.com/store/apps/details?id=com.google.android.apps.antigravity) focused on Remote Control and cloud-hosted chats. This unofficial port focuses on running the full Antigravity workspace locally on-device via PRoot.

## Fixed in `v1.5.0`
- **Default Device Theme Toggle Knob Color (Issue #10):** Fixed the **Default Device Theme** switch knob turning black on non-white accent colors; it now stays white unless the toggle track is pure white (`#FFFFFF`).
- **Conversation Header Shift / Ghost Side-Panel Button (Issue #9):** Removed the `agy-sidebar-open` rule that hid `Toggle Side Panel` into a blank bordered box while the left drawer was open.
- **Missing `Terminal` / `Review` Buttons on Fresh Install (`2.41.1+`):** Fresh installs now automatically seed **Interface Layout** to **Software Engineering** (`productSkin = 1`) instead of **Knowledge Work** (`2`).
- **`"This Computer"` Showing in Composer & Settings:** Now patches both `main.js` and `i18n/en.json` so local device picker strings read `"This Device"` (while leaving `"Computer Use"` intact).
- **SQLite `POSIX Error : 9` / Error `3850` Log Spam:** `LocalBackendLifecycleManager.readConversationSummaryMap()` now snapshots WAL-mode `conversation_summaries.db` (+ `-wal`/`-shm`) to a temp folder before opening read-only.
- **Dynamic Material 3 Surface Harmony:** Theme overrides now cover `--onyx-frame`, `--onyx-raised`, `--onyx-well`, `--onyx-key`, `--onyx-selected`, `--shell`, `--sidebar-muted`, and `--sidebar-secondary` so the composer, sidebar, and segmented pills match the active Material You palette.
- **Settings Segmented Pill Wrapping on Narrow Phones:** Rows with segmented controls (`Queued messages`, `Send message`) now wrap cleanly instead of squishing labels into narrow columns.
- **Phone Startup Layout & Nightly Freeze Fix:** Fixed startup `body.agy-layout-phone` race and synchronized `getOrPatchMainJs()` to eliminate concurrent patch heap thrash.

## Fixed in `v1.4.0`
- **Large Chat `OutOfMemoryError` (Issue #8):** Fixed by 64 KB chunked `.pb`/`.db` scanning, `conversation_summaries.db` caching, and WebView `onTrimMemory` cleanup.
- **Non-Cloud Conversation Terminal Not Opening:** Fixed symlinked `workspaces/` vs `storage/` `workspaceUri` mismatch in `CreateTerminal` and `ListTerminals` responses.
