# PatchPilot

Personal Android automation app that pushes routine monthly patch updates (security patch notes, optimization changelogs, version bumps, and GitHub Releases) across all your GitHub-hosted apps in one tap or on an automatic monthly schedule — without modifying your main app source code.

## How It Works
1. **Link GitHub Once:** Paste a GitHub Personal Access Token (`repo` scope) in **Config**.
2. **Import Your 10+ Apps:** Open the **Apps** tab and tap **Import** to select your repositories.
3. **Choose Patch Mode (Per App):**
   - **Patch Log + Release (Default):** Updates `PATCH_LOG.md` and publishes a new auto-incremented GitHub Release (`v1.2.0` -> `v1.2.1`) with security/optimization patch notes.
   - **Bump Version + Release:** Also increments `versionCode` and `versionName` inside `app/build.gradle(.kts)` (automatically triggering any existing APK build workflow on that repo).
   - **Release Only:** Publishes a GitHub Release & tag with zero file commits.
4. **Run Anytime or Automatically:** Tap **Patch Apps Now** on the dashboard, or toggle **Auto-Patch Every Month** in Config.

## Building the APK via GitHub Actions
Push this repository to GitHub -> open the **Actions** tab -> run **Build PatchPilot APK** -> download `PatchPilot-debug-apk` from Artifacts.
