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
| NeoFilm 1.6.5 APK analysis & Pro/Settings mapping | **Complete** | Verified Play-signed `.xapk` (`com.zerodev.neofilm` v1.6.5, code 52, `arm64-v8a` + `xxhdpi`); v1.0.0 confirmed launching on Galaxy A35 5G alongside Doom's third-party Morphe patches. |
| **v1.1.0** `FilmCraft settings` patch + `FilmCraftSettingsDialog` | **Complete & Static-Verified** | Dedicated native **FILMCRAFT** card at top of `NeoFilm → Settings` launching dark charcoal & amber modal with all 7 categories, live filename preview, placeholder chips, album validator, haptic preview, hardware diagnostics actions, conditional hiding of unapplied patches, and safe Reset FilmCraft Settings. |
| **v1.1.0** `Free-only mode` optional patch + `FreeOnlyModeHook` | **Complete & Static-Verified** | 8 independently configurable options (enabled by default for non-Pro users) decluttering popups, banners, locked presets & empty mood tabs, unavailable Recipe Lab & Darkroom controls, Settings upgrade buttons/tiles, Pro badges, and empty spaces — while passively preserving real `isProUser` entitlements and **Restore Purchases**. |
| **v1.1.0** Live runtime prefs upgrade for all 5 v1.0.0 patches | **Complete & Static-Verified** | `Customize camera feedback`, `Custom export filenames`, `Remember camera preferences`, `Camera hardware info`, and `Analog imperfections` all read live settings from extended `NeoFilmPrefs` using Morphe patch options as initial defaults only. |
| **v1.1.0** Static, solo, combined, subset, SDK & JADX verification | **Complete** | All 7 solo runs, combined default, combined custom-options, partial subset, cross-DEX SDK check (**0** non-Amazon issues), `apksigner` v2 verify, `aapt2` permissions diff (**0** diff lines), and 21-class JADX audit passed (3 subtle defects caught and fixed during audit). |
| **v1.1.0** Documentation & separate delivery folder | **Complete** | Updated `README.md`, `CHANGELOG.md`, `AGENTS.md`, `PROJECT_STATUS.md`, `docs/INSTALLATION.md`, `docs/TESTING.md`, added `docs/USER_GUIDE.md`; staged separately in `delivery-v1.1.0/` and uploaded to private Google Drive folder `FilmCraft Custom Patches v1.1.0`. |
| **v1.1.0** Physical runtime testing (Galaxy A35 5G) | **Pending User Device Test** | On-device verification of Compose UI rendering, live sliders/toggles, restarts, camera switching, exports, Free-only mode screens, and Doom third-party patch coexistence pending on physical Galaxy A35 5G (Android 17 / One UI 9). |

---

## Future Roadmap Candidates

- **Film recipe randomizer (with 1-tap Undo)** inside Recipe Lab (`x9.n`).
- **Support for future NeoFilm versions** once updates beyond `1.6.5` are released.
