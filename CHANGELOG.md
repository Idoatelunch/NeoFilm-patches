# Changelog

## [Unreleased] — v1.3.5 (in development)

Working toward dual NeoFilm `1.6.5` (build 52) and `1.6.6` (build 53) compatibility for FilmCraft's eight ordinary photography and customization features:

- **Custom export filenames (`1.6.5` + `1.6.6`):** Auto-detects `1.6.5`'s monolithic `CentralGalleryExportFingerprint` (`pa.a.u`) vs. `1.6.6`'s modular `ModularGalleryExportFingerprint` (`pa.a.E`, shared album builder `pa.a.f`, RAW `pa.a.k`, and Studio `pa.a.l`) at patch time so one patch bundle supports both app versions.
- **Customize camera feedback:** Replaces `MechanicalHapticHelperFingerprint` method body cleanly via `MutableMethod` so legacy `try/catch` blocks cannot linger after the early return (`1.6.5` and `1.6.6`).
- **Updates & Compatibility settings:** Adds runtime version/target status reporting (`Target`) and an opt-in **Remind once per version** toggle (`UpdateReminder`) that suppresses repeat optional reminders after tapping **Later** while preserving immediate/required Play Core flows, downloads, and pending installs.
- **Compatibility & scope boundary:** All eight ordinary photography patches remain valid on both `1.6.5` (52) and `1.6.6` (53) in static Morphe/SDK/JADX checks. The build-52 PairIP startup compatibility dependency remains restricted to NeoFilm `1.6.5` and was not modified or ported to `1.6.6`.
- **Internal patch visibility review:** Documented technical evaluation of the Morphe maintainer's feedback on unnamed internal patches and dependency handling in [`docs/COMPATIBILITY.md`](docs/COMPATIBILITY.md).

## FilmCraft 1.3.0

Initial planned public version, targeting NeoFilm 1.6.5 (build 52).

- **FilmCraft Color Lab:** Five original film looks in Camera and Darkroom, adjustable strength, warmth and fade, and three recipe slots.
- **Analog imperfections:** Subtle, Authentic and Expired profiles; adjustable color drift, dust and fibers, edge patina and vignette; 50% default master intensity.
- **FilmCraft settings:** In-app controls, saved preferences, reset and compatibility information.
- **Free-only mode:** Hide unavailable premium interface elements without unlocking paid features.
- **Camera feedback:** Adjustable shutter volume, pitch, reload sound and haptics.
- **Photo export:** Custom filename templates, gallery albums and JPEG quality.
- **Camera preferences:** Remember zoom and flash state.
- **Camera hardware info:** View and copy Camera2 diagnostics.

NeoFilm 1.6.6 is not supported.

Earlier versions were private development builds. See the Git history for detailed development changes and [NOTICE](NOTICE) for upstream attribution.
