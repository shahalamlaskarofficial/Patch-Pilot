# PatchPilot v2.0

Personal Android release automation console for pushing daily, weekly, or monthly security and maintenance releases across your GitHub-hosted applications without modifying core source code.

## Highlights in v2.0
- **Hardware-Backed Token Vault:** GitHub PATs are encrypted at rest with Android Keystore `AES-256-GCM`, with one-tap token rotation and erasure.
- **Device Security:** Optional Biometric/PIN App Lock, `FLAG_SECURE` screen capture protection, TLS-only `network_security_config`, and blocked Android cloud backups.
- **Daily Auto-Refreshing Bulletins:** Date, advisory ID (`PP-YYYYMMDD`), and executive release notes automatically update every calendar day, with **Daily / Weekly / Monthly** background scheduling.
- **Calibrated 120Hz Interface:** Zero-wrap action buttons, clean formatted bulletin preview with Markdown toggle, and smooth edge-to-edge scrolling.
