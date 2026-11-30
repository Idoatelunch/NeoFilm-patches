# FilmCraft compatibility

| FilmCraft | NeoFilm | Target build | Ordinary photography patches |
|---|---|---|---|
| v1.3.0 | 1.6.5 | 52 | Supported (verified on Galaxy A35 5G) |
| v1.3.5 (in development) | 1.6.5 | 52 | Supported (regression verification in progress) |
| v1.3.5 (in development) | 1.6.6 | 53 | Ordinary candidate — all 8 photography patches match and validate locally on unmodified stock XAPK; hardware verification pending |

Only NeoFilm `1.6.5` (build `52`) is currently an officially supported target. NeoFilm `1.6.6` (build `53`) remains a testing candidate until device verification and authorized launch requirements are settled.

## Scope & PairIP limitation on NeoFilm 1.6.6

- The build `52` startup compatibility dependency (`PairIpCompatibilityPatch.kt`) remains restricted to NeoFilm `1.6.5` (`versionCode` `52`), both in its compatibility declaration and execution guard, and was **not** modified or ported to NeoFilm `1.6.6`.
- Building the ordinary dual-target test bundle (`./gradlew :patches:buildAndroid :patches:checkAndroidApi -PneoFilmCandidate=true --no-daemon`) excludes `PairIpCompatibilityPatch.kt` and wires all eight ordinary patches to `Constants.COMPATIBILITY_NEOFILM_ORDINARY` (`1.6.5` build `52` + `1.6.6` build `53`).
- On unmodified Morphe-signed build `53` installations without an authorized test arrangement, Google Play licensing / installer checks can interrupt launch; all 8 ordinary patches still target `1.6.6` cleanly at the bytecode level (`validate=true`, Android SDK 36 DEX verifier, JADX audit).

## Dual-version ordinary patch architecture (`1.6.5` + `1.6.6`)

1. **Custom export filenames (`CustomExportFilenamesPatch.kt`):**
   - Uses runtime fingerprint detection (`CentralGalleryExportFingerprint.matchOrNull()`) rather than a compile-time flag, so one `.mpp` handles both versions.
   - On `1.6.5`, hooks the monolithic `CentralGalleryExportFingerprint` (`pa/a.u`).
   - On `1.6.6`, hooks `ModularGalleryExportFingerprint` (`pa/a.E`), resolves the shared `ContentValues` album helper (`pa/a.f`), and patches entry stems (`galleryStem`, `rawStem`, `studioStem`) across JPEG, DNG (`pa/a.k`), and Studio (`pa/a.l`) exporters.
2. **Customize camera feedback (`CustomizeCameraFeedbackPatch.kt`):**
   - Replaces `MechanicalHapticHelperFingerprint` with a clean `MutableMethod` body (`MutableMethodImplementation(1)`) invoking `performLiveHaptic(Landroid/view/View;)V` + `return-void`, removing legacy `try/catch` regions cleanly on both `1.6.5` and `1.6.6`.
3. **Optional update reminder control & compatibility reporting (`UpdateReminder.kt` / `UpdateReminder.java`):**
   - Adds **Remind once per version** in **NeoFilm → Settings → FilmCraft → Updates & Compatibility**.
   - Hooks `AppUpdateService$checkForUpdatesIfNeeded$1.invokeSuspend` after resolving obfuscated `PlayUpdateInfo` field names from the 9-parameter constructor.
   - Skips repeat automatic reminders only when `fc_remind_once` is enabled, `dismissedKey` matches `AvailableAppUpdate.getDismissKey()`, and either `playUpdateInfo == null` (optional remote notice) or Play info is idle (`status` `0`/`4`), `availability == 2`, `!started`, and a flexible `PendingIntent` is present. Immediate/required flows, downloads, and pending installs are preserved; NeoFilm provides no security-release classification metadata, which is disclosed in the UI.

## Internal patch visibility and dependency review (Morphe feedback)

The Morphe Patches maintainer suggested turning the required startup compatibility patch into a Morphe **internal patch** (removing its `name = "..."` property) and adding it to `dependsOn(...)` on every other patch so it is hidden from Morphe's patch-selection UI while always applied alongside any user-selected patch.

Comparison against the current `origin/dev` (`v1.3.0`) codebase:

1. **Dependency wiring is already complete:** All eight ordinary patches (`Analog imperfections`, `Camera hardware info`, `Custom export filenames`, `Customize camera feedback`, `FilmCraft Color Lab`, `FilmCraft settings`, `Free-only mode`, `Remember camera preferences`) already declare `dependsOn(pairIpCompatibilityPatch, ...)` via `featureDependencies(...)`, matching the existing internal-dependency pattern used by `neofilmExtensionPatch`, `renderEffectsPatch`, and `settingsActionDispatcherPatch`.
2. **Visibility currently differs:** `pairIpCompatibilityPatch` still declares `name = "[REQUIRED] Disable PairIP license check"` and `default = false`. Because `morphe-patcher` `2.5.0` (`PatchLoader.kt` / `Patch.kt`) filters loaded patches with `.filter { it.name != null }`, giving it a non-null `name` surfaces it as a 9th checkbox in Morphe Manager/Desktop (appearing unchecked by default despite being auto-resolved as a dependency) and writes it as a 9th entry in `patches-list.json`.
3. **Catalog & tooling compatibility:** Making an internal dependency unnamed (`name` omitted / `null`) is natively supported by `morphe-patcher` `2.5.0` (`nameUnnamedPatches()` assigns `declaredAs` internally, excludes `it.name == null` from `loadPatchesFromJar`, and still attaches the bundle and executes dependencies). `PatchListGenerator.kt` (`name = patch.name!!`) and `.github/workflows/ci.yml` would continue to work without modification, emitting the eight user-facing photography patches.
4. **Transparency requirement & current status:** Hiding the required startup patch in Morphe's UI improves user experience and prevents accidental deselection confusion **only if** repository documentation (`README.md`, `docs/COMPATIBILITY.md`, `docs/INSTALLATION.md`, `docs/HOOK_MAP.md`, `docs/PAIRIP_VALIDATION.md`) continues to clearly disclose that NeoFilm `1.6.5` applies a required startup compatibility dependency and explains how it affects signing and Google Play / Restore Purchases behavior. In this v1.3.5 development branch, `PairIpCompatibilityPatch.kt` is intentionally left unmodified for the repository maintainer to decide whether to apply that visibility change directly on `1.6.5`.

[FilmCraft releases](https://github.com/Idoatelunch/NeoFilm-patches/releases)
