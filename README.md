# PatchPilot v2.1

Personal Android release automation console built for 120Hz fluidity and hardware-backed GitHub token security.

## What's New in v2.1 (120Hz Smoothness Overhaul)
- **Explicit 120Hz Display Lock:** Requests the highest native display refresh mode (`preferredDisplayModeId`) on launch and resume.
- **Zero-Rebuild Tab Engine:** Replaced tearing-down `AnimatedContent` with `HorizontalPager(beyondBoundsPageCount = 3)` so all 4 screens stay live and swipeable with zero frame drops.
- **GPU-Accelerated Capsule Bar:** Fixed-width capsule with a single white pill translated via `graphicsLayer { translationX }` synced 1:1 to swipe/tap motion (zero layout passes).
- **Strong Skipping + Lean Card Layers:** Enabled Compose Strong Skipping, added `profileinstaller`, and removed unnecessary `animateContentSize` / `Surface` wrappers from static cards.
