# Project Status — FilmCraft NeoFilm Patches

**Last Updated:** 2026-11-26  
**Current Branch:** `dev`  
**Current Version:** `1.1.0`  
**Bundle Artifact:** `patches/build/libs/patches-1.1.0.mpp` (staged separately in `delivery-v1.1.0/`; v1.0.0 preserved intact in `delivery/`)

---

## Summary of Completed Work

| Milestone | Status | Notes |
|---|---|---|
| Apple Silicon dev environment & offline Maven build | **Complete** | JDK 21, Android SDK 36, JADX 1.5.7, Apktool 3.0.3, Morphe CLI v2.3.0; `./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon` passes AnimalSniffer API 26 cleanly. |
| Dual-Agent Cloud Handoff (ChatGPT Codex Cloud + Antigravity Mac) | **Ready for GitHub Push** | Added `scripts/codex-cloud-setup.sh`, `docs/HOOK_MAP.md`, `docs/CODEX_CLOUD_HANDOFF.md`, `.github/workflows/ci.yml`, tracked secret-free `gradle.properties`, disabled auto-release on push, and updated `AGENTS.md` for dual-agent sync. |
| **v1.1.0** `FilmCraft settings` patch + `FilmCraftSettingsDialog` | **Complete & Static-Verified** | Dedicated native **FILMCRAFT** card at top of `NeoFilm → Settings` launching dark charcoal & amber modal with all 7 categories, live filename preview, placeholder chips, album validator, haptic preview, hardware diagnostics actions, conditional hiding of unapplied patches, and safe Reset FilmCraft Settings. |
| **v1.1.0** `Free-only mode` optional patch + `FreeOnlyModeHook` | **Complete & Post-Fix Verified (`3445ea8`)** | 8 independently configurable options (enabled by default for non-Pro users) across Camera, Film Selector, Recipe Lab, Darkroom, Studio, and Settings. Post-device fixes applied: fixed `ca/g0` ART `VerifyError` when opening Settings, collapsed the empty Camera top-bar `"proSlotAnimation"` square + divider beside Settings gear (`b7/s6.c`), and fixed `u9/u` `v41` register spill in Film Selector drawer. |
| **v1.1.0** Live runtime prefs upgrade for all 5 v1.0.0 patches | **Complete & Static-Verified** | `Customize camera feedback`, `Custom export filenames`, `Remember camera preferences`, `Camera hardware info`, and `Analog imperfections` all read live settings from extended `NeoFilmPrefs` using Morphe patch options as initial defaults only. |
| **v1.1.0** Static, solo, combined, subset, SDK & 30-class JADX verification | **Complete** | All solo/combined/custom/subset `--validate` builds, `--verify-with-sdk` (**0** non-Amazon issues), `apksigner` v2 verify, `aapt2` permissions diff (**0** diff lines), and full 30-class JADX `Type inference failed` audit passed. |
| **v1.1.0** Private Google Drive delivery | **Complete & Updated** | Updated in place inside private Drive folder `FilmCraft Custom Patches v1.1.0` (`patches-1.1.0.mpp` SHA-256 `0a5fd0b9472cf0d60e68b66559c0765d36467fb4215fa005c39fa22c7ee78cc0`). |
| **v1.1.0** Physical runtime re-test (Galaxy A35 5G) | **In Progress on User Device** | Initial v1.1.0 test caught Settings `ca/g0` crash & top-bar empty Pro square (both fixed in `3445ea8`). Re-test of updated `patches-1.1.0.mpp` pending on user's Galaxy A35 5G (Android 17 / One UI 9). |

---

## Real-World Non-Root Findings (Galaxy A35 5G)

- **Google Play PairIP:** Unmodified NeoFilm `1.6.5` enforces PairIP license verification; a re-signed non-root APK with FilmCraft alone displays a permanent "Get this app from Google Play" popup unless the user combines `patches-1.1.0.mpp` in Morphe Manager with their own separate third-party PairIP compatibility setup (kept strictly outside FilmCraft).
- **Play Billing / VIP Purchases on Re-Signed APKs:** Because a non-root patched APK uses a different signing key than Google Play, existing VIP/Pro purchases do not transfer and new purchases / `Restore Purchases` do not work via Play Billing. This makes **Free-only mode** + original FilmCraft-native features the core usability path on non-root patched installs.

---

## FilmCraft Color Lab (Unreleased)

- Settings edits now preserve concurrent changes to other Color Lab controls. Recipe pickers show saved values and load occupied slots. Repeatable host tests passed for the preference callback and rendering across tile boundaries. Native integration awaits Antigravity’s selector and renderer report.

- Optional patch for NeoFilm `1.6.5` with five original film looks, live color controls, and three saved Color Lab recipes. It uses the FilmCraft Settings entry and the existing pre-border render hook. [User guide](docs/USER_GUIDE.md#filmcraft-color-lab)
- The cloud build and API 26 check passed. Bundle inspection confirmed the new optional entry, all seven existing patches and their 23 options, and the shared render dependency for Color Lab and Analog imperfections.
- On-APK Morphe patching, Mac mini JADX verification, and device testing are pending. [Validation checklist](docs/TESTING.md#filmcraft-color-lab-unreleased)

## Future Roadmap Candidates

- Optional **Free-only mode** toggle to hide the non-functional **Restore Purchases** row on re-signed non-root builds.
- **Custom film recipe backup / export / import** (so users do not lose custom recipes when reinstalling re-signed APKs).
- **Film recipe randomizer (with 1-tap Undo)** inside Recipe Lab (`x9.n`).
- **Support for future NeoFilm versions** once updates beyond `1.6.5` are released.
