# Known Issues & Platform Constraints

## Antigravity `v2.41.1+`: Missing `Terminal` / `Review` Buttons on Fresh Install
- **Symptom:** After a clean install, the right-panel menu only shows `Open File`, `Browser`, and `Plugins`, and New Conversation shows research/meeting prompts instead of coding tools.
- **Cause:** Upstream Antigravity `2.41.1` added **Interface Layout** in **Settings → General**, which defaults new installs to **Knowledge Work**.
- **Workaround:** Open **Settings → General → Interface Layout** and select **Software Engineering** (will be defaulted automatically in `v1.5.0`).

## PRoot Terminal Sandbox (`Auto` Execution Mode)
- **Symptom:** Settings → General → Permissions notes that `Auto` needs the terminal sandbox, which isn't available on this host.
- **Cause:** Android's app sandbox blocks unprivileged `CLONE_NEWUSER` namespaces (`exebox`) inside PRoot.
- **Status:** Expected behavior; `enableTerminalSandbox` is automatically set to `false` so commands execute inside the PRoot rootfs safely.

## Older ARM64 Devices (e.g. Galaxy Tab A8 `SM-X200`)
- **Symptom:** `language_server` crashes on startup with `SIGILL` on ARMv8.0 CPUs lacking LSE atomics.
- **Workaround:** Enable **ARMv8.0 Compatibility (QEMU)** in **Host Settings** and restart the backend.

## Conversation Header Shift When Sidebar Is Open
- **Symptom:** While the left sidebar drawer is open, the right-panel toggle button disappears and the conversation title expands, then shrinks back when closing the sidebar.
- **Cause:** Mobile drawer viewport/header layout reflow while the sidebar overlay is open.
- **Status:** Known visual quirk (tracked for a future UI polish update); functionality is unaffected once the sidebar closes.

## Workspace Picker Shows `"This Computer"` Instead of `"This Device"`
- **Symptom:** The execution environment selector in the composer displays `"This Computer"` instead of `"This Device"`.
- **Cause:** Upstream Jetski UI bundle text overrides do not catch every runtime chunk/render path across upstream versions (such as `2.41.1`).
- **Status:** Cosmetic label quirk only; selecting `"This Computer"` still runs locally on your Android device via PRoot.

## Fixed in `v1.4.0`
- **Large Chat `OutOfMemoryError` (Issue #8):** Fixed by 64 KB chunked `.pb`/`.db` scanning, `conversation_summaries.db` caching, and WebView `onTrimMemory` cleanup.
- **Non-Cloud Conversation Terminal Not Opening:** Fixed symlinked `workspaces/` vs `storage/` `workspaceUri` mismatch in `CreateTerminal` and `ListTerminals` responses.
