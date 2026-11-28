# Changelog

All notable changes to **FilmCraft Custom Patches for NeoFilm** are documented in this file.

## [1.3.0] (Unpublished)

First planned public version for NeoFilm 1.6.5 (build 52), incorporating all eight FilmCraft customization features.

- Five original native Color Lab looks in Camera and Darkroom, plus strength, warmth, fade and three recipe slots.
- Integrated FilmCraft settings, optional Free-only interface, configurable camera feedback, custom export filenames, remembered camera preferences and camera diagnostics.
- Raised the recommended Analog master intensity to 50% for new installations and resets. Existing saved intensities are preserved.
- Added three Analog aging profiles and four effect levels. Existing saved Analog overrides migrate to Subtle.
- Added installed-version and compatibility information in FilmCraft Settings.
- NeoFilm 1.6.6 is not supported.

## [1.2.0] (Unreleased)

### Added

- Added the optional FilmCraft Color Lab patch with five original film looks, adjustable strength, warmth and fade, and three local recipe slots. The five stocks use native canisters under a FilmCraft category in Camera and Darkroom, an Original baseline and independently generated LUTs. Each saved slot displays its controls, and individual settings edits preserve the latest selection and other adjustments.

- Adapted Doom's `Disable PairIP license check` for NeoFilm `1.6.5` (version code `52`). Every FilmCraft feature requires it automatically from the same `.mpp`.
- Added upstream attribution and the [Mac mini validation checklist](docs/PAIRIP_VALIDATION.md).

### Fixed

- Corrected the bundle's `Source` metadata to point to the FilmCraft GitHub repository.

## [1.1.0] - 2026-11-26

### Added
- **In-App FilmCraft Settings (`FilmCraft settings` patch):**
  - Injects a native NeoFilm **FILMCRAFT** `SettingsGroupCard` at the top of `NeoFilm → Settings` (`◈ FilmCraft` with live patch-count subtitle and NeoFilm amber `✦ OPEN` pill badge).
  - Full dark charcoal & amber modal settings interface (`FilmCraftSettingsDialog`) organized into 7 categories: **Camera feedback**, **Photo export**, **Camera preferences**, **Camera hardware**, **Analog imperfections**, **Free-only mode**, and **About FilmCraft**.
  - Dynamically hides categories for any patch not installed in the patched APK.
  - Interactive live filename preview (`ExportFilenameHook.previewFilename`) with tap-to-insert placeholder chips, album directory validation (`Pictures/` or `DCIM/`), live haptic preview selector, Camera Hardware Diagnostics launcher + one-tap clipboard copy, and safe **Reset FilmCraft settings to defaults** (resets only `filmcraft_neofilm_prefs`, preserving NeoFilm photos, recipes, export sequence counter, and NeoFilm DataStore settings).
  - Explicit `● IMMEDIATE` vs `↻ RESTORE ON RESTART` / `↻ REOPEN / RESTART` indicators on every section header.
- **Free-Only Mode (`Free-only mode` optional patch):**
  - 8 independently configurable Morphe options (enabled by default for non-Pro users) and matching in-app toggles: `hideProPopups`, `hideUpgradeBanners`, `hideLockedPresets`, `hideUnavailableRecipeControls`, `hideUnavailableDarkroomFeatures`, `hideUpgradeButtons`, `removePremiumBadges`, and `collapseEmptySpaces`.
  - Passively observes NeoFilm's real `isProUser` Flow (`UserSubscriptionRepositoryImpl`) without modifying purchase entitlements — automatically pauses if a real Pro entitlement is active and preserves **Restore Purchases** in Settings.
  - Filters Pro-locked film stocks and empty mood tabs across both Camera Film Selector and Darkroom Film Picker (`FilmMood$Companion`), hides Settings ProBanner/Custom Stamp/Pro style tiles, collapses the Camera top-bar Pro upgrade slot and its divider next to the Settings gear (`b7/s6.c`), hides Darkroom Import `.CUBE LUT` and Film Drawer Import LUT, hides Recipe Lab Save once the free 1-recipe limit is reached, removes `R.drawable.pro` badges globally via dynamic Painter tracking, and collapses adjacent spacers/dividers.
- **Shared Runtime Configuration & Dispatcher:**
  - Added `FilmCraftConfig` for patch-time installation flags and patch-time defaults.
  - Added shared internal `settingsActionDispatcherPatch` so `FilmCraft settings` (sentinel `98`) and `Camera hardware info` (sentinel `99`) share NeoFilm's Settings action lambda cleanly with zero conflict whether applied solo or together.
- **Documentation:**
  - Added comprehensive [User Guide](docs/USER_GUIDE.md) detailing exact navigation paths, controls, defaults, immediate vs restart behavior, verification steps, and compatibility notes for third-party Morphe bundles (including Doom's patches).

### Changed
- Extended `NeoFilmPrefs` with persistent runtime preference storage and fast volatile caching for all FilmCraft patches; Morphe patch-time options now serve strictly as initial defaults and never overwrite user changes on launch.
- Upgraded all five v1.0.0 patches (`Customize camera feedback`, `Custom export filenames`, `Remember camera preferences`, `Camera hardware info`, `Analog imperfections`) to read live settings from `NeoFilmPrefs` so ordinary setting edits apply immediately without repatching.
- Exposed `CameraInfoDialog.copyReportToClipboard(Context)` for one-tap clipboard export from FilmCraft Settings.
- Updated `Analog imperfections` intensity validation range from `5..100` to `0..100` (with `0` cleanly disabling the effect alongside the new master enable/disable switch).

---

## [1.0.0] - 2026-11-25

### Added
- Initial release targeting **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm` v`1.6.5`, `versionCode` `52`).
- Five custom Morphe patches:
  - **Customize camera feedback** (shutter volume, shutter pitch, reload sound mute, haptic profile).
  - **Custom export filenames** (12-placeholder filename template, gallery album directory, JPEG quality across Camera, Pro, RAW DNG, Darkroom, Studio, and Collage exports).
  - **Remember camera preferences** (zoom ratio and flash toggle persistence across launches with bounds clamping and Reset All Settings support).
  - **Camera hardware info** (clickable `Settings → About → VERSION` opening Camera2 hardware diagnostics viewer with Copy Report).
  - **Analog imperfections** (creative 35mm post-processing across all 3 `FilmToneEngine` render paths prior to frame borders).
- Isolated `NeoFilmPrefs` runtime extension (`extensions/neofilm.mpe`), full static APK analysis (`docs/APK_ANALYSIS.md`), installation guide, and testing documentation.
