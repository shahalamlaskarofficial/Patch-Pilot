# PatchPilot v2.2

Personal Android release automation console for managing GitHub app releases with zero edits required in your other repositories.

## What's New in v2.2
- **Automatic APK Carry-Over (Zero Repo Edits):** When publishing a patch release, PatchPilot automatically scans recent releases for the app's last published `.apk` (public or private repos), streams it safely through temporary cache, renames the version tag cleanly, attaches it to the new release's **Assets**, and deletes the temporary file immediately.
- **Global & Per-Repo Controls:** Enabled by default for all existing and newly imported repos, with both a master toggle in **Config** and a per-repo switch inside **Configure** (so repos with their own CI APK builder can opt out).
