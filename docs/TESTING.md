# Testing & Verification Report

## FilmCraft v1.2.0 (Unreleased)

| Verification | Status | Evidence |
|---|---|---|
| Codex Cloud build and API 26 check | **Passed** | `./gradlew buildAndroid checkAndroidApi --offline --no-daemon` rebuilt `patches-1.2.0.mpp` with the corrected `Source` manifest entry. The compiled patch DEX and embedded extension matched the pre-correction bundle byte for byte. |
| Independent Mac mini bundle and code QA | **9 passed, 0 failed, 3 skipped** | Antigravity tested PR #7 at `213f8b6`. Passing coverage included local compilation, the Android API 26 check, `.mpp` integrity, a JADX audit of the compiled extension, feature and option parity, and a subscription-code audit. |
| Earlier physical-device runtime | **Passed** | The project owner reported that all seven checks passed on a Samsung Galaxy A35 5G running Android 17 / One UI 9. The test covered the PR integration before the version bump. |
| APK-level verification | **Outstanding** | Apply the v1.2.0 bundle to the authorized stock XAPK, then complete SDK, signature, manifest, and patched-APK JADX/Smali checks. [Mac mini validation checklist](PAIRIP_VALIDATION.md) |
| Functional PairIP review | **Outstanding** | Compare PairIP behavior with the working two-source setup and review retained VM callers on the patched NeoFilm APK. [Mac mini validation checklist](PAIRIP_VALIDATION.md) |
| Final v1.2.0 runtime testing | **Outstanding** | Run the final v1.2.0 build in Morphe Manager and on the Galaxy A35 5G. [Mac mini validation checklist](PAIRIP_VALIDATION.md) |

Existing NeoFilm data and preferences survived uninstallation and reinstallation on the tested device. The mechanism is unverified, and the observation applies to this test run.

## FilmCraft v1.1.0 (Delivered)

The following sections record earlier testing of the delivered v1.1.0 bundle.

---

## 1. Completed Static, Build & Patching Tests (Mac mini M1 — v1.1.0)

All tests below were executed against the verified unmodified Play-signed `NeoFilm_-_Vintage_Film_Camera_1.6.5_APKPure.xapk` (`com.zerodev.neofilm` v`1.6.5`, `versionCode` `52`, `arm64-v8a` + `xxhdpi`) using `patches-1.1.0.mpp`.

| Test | Command / Tool | Result | Details |
|---|---|---|---|
| **Clean Build + Android API 26 Check** | `./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon` | **PASS** | Compiled `extensions/neofilm.mpe` (R8 release minification) + `patches-1.1.0.mpp` (~220 KB); AnimalSniffer `checkAndroidApi` (API 26) passed with 0 violations. |
| **Bundle Metadata & Option Type Audit** | `morphe list-patches --patches patches-1.1.0.mpp -d -p -v -o -i` | **PASS** | All 7 patches and all 23 options verified cleanly (`Int`, `Boolean`, `String` only — zero `Float` or accidental `File` picker heuristic triggers). |
| **Solo Patch 1 (`FilmCraft settings`)** | `morphe patch --exclusive -e "FilmCraft settings" --validate` | **PASS** | Unique fingerprint matches on Settings modal, action badge lambda, plan card lambda, `LocalContext`, and shared `ba.h` sentinel dispatcher. |
| **Solo Patch 2 (`Customize camera feedback`)** | `morphe patch --exclusive -e "Customize camera feedback" --validate` | **PASS** | Live `CameraFeedbackHook` getters injected in `playShutterSound`, `previewShutterSound`, `playReloadSound`, and `pa.a.n`. |
| **Solo Patch 3 (`Custom export filenames`)** | `morphe patch --exclusive -e "Custom export filenames" --validate` | **PASS** | Dynamic filename, `getExportAlbum()`, and `getJpegQuality()` injected across `pa.a.u`, RAW DNG, `takePhoto`, and Collage exporters. |
| **Solo Patch 4 (`Remember camera preferences`)** | `morphe patch --exclusive -e "Remember camera preferences" --validate` | **PASS** | Dynamic `CameraUiState` discovery + live toggle checks in `CameraPrefsHook`; integrates with `Reset All Settings`. |
| **Solo Patch 5 (`Camera hardware info`)** | `morphe patch --exclusive -e "Camera hardware info" --validate` | **PASS** | Shared `settingsActionDispatcherPatch` sentinel `99` + clickable Settings → About → VERSION row verified solo without conflict. |
| **Solo Patch 6 (`Analog imperfections`)** | `morphe patch --exclusive -e "Analog imperfections" --validate` | **PASS** | All 3 `FilmToneEngine$applyFilmFilter$2` render paths hooked pre-border; live master toggle & `0..100` intensity read from `NeoFilmPrefs`. |
| **Solo Patch 7 (`Free-only mode`)** | `morphe patch --exclusive -e "Free-only mode" --validate` | **PASS** | All 15 fingerprints matched uniquely across Subscription Flow, Paywall Nav, ProBanner, `FilmMood`, Recipe Lab, Film Selector, Darkroom Menu, Settings cards/tiles, `painterResource`, Compose `Image`, and Studio buttons. |
| **Combined Suite (All 7 Patches, Default Options)** | `morphe patch --validate` | **PASS** | All 7 patches applied together cleanly with 0 warnings and 0 errors (16 MB merged `arm64-v8a` APK). |
| **Combined Suite (All 7 Patches, Custom Non-Default Options)** | `morphe patch --validate` with custom `-O` values across all configurable patches | **PASS** | Zero warnings, zero errors; JADX confirmed every custom value baked into `FilmCraftConfig.default*()` (`volume=45`, `pitch=85`, `disableReloadSound=true`, `haptic=heavy`, custom template, `DCIM/NeoFilm`, `jpegQuality=90`, `rememberFlash=false`, `intensity=55`, `edgePatina=false`, `randomize=true`, `hideUpgradeButtons=false`). |
| **Partial Subset Test (Settings + Feedback + Analog Only)** | `morphe patch --exclusive -e "FilmCraft settings" -e "Customize camera feedback" -e "Analog imperfections" --validate` | **PASS** | Verified via JADX on `FilmCraftConfig`: `isSettingsPatchInstalled`, `isFeedbackPatchInstalled`, and `isAnalogPatchInstalled` returned `true` while `isExportPatchInstalled`, `isPreferencesPatchInstalled`, `isCameraInfoPatchInstalled`, and `isFreeOnlyPatchInstalled` returned `false` so unapplied categories stay hidden in Settings. |
| **Cross-DEX Class Hierarchy Verification** | `morphe patch --validate --verify-with-sdk ~/Library/Android/sdk` (default & custom builds) | **PASS (0 patch/extension issues)** | Verified all 3 DEX files against Android SDK 36; **0** issues in any patched class or `dev.filmcraft.extension.*` (only the 144 pre-existing untouched `com.revenuecat.purchases.amazon` / `com.amazon.device.iap` optional stubs remain). |
| **APK Signature Verification** | `apksigner verify --verbose --print-certs` | **PASS** | APK Signature Scheme v2 verified (`CN=Morphe`, RSA 4096). |
| **Permissions & Component Diff** | `aapt2 dump permissions` & `aapt2 dump badging` diff vs unmodified base APK | **PASS** | Permissions are **100% identical (0 diff lines)**; `com.zerodev.neofilm` v`1.6.5` (`versionCode=52`, `targetSdk=36`, `arm64-v8a`). |
| **Decompiled Bytecode Audit (JADX)** | `jadx --no-res --single-class` across 21 patched classes | **PASS (after fixing 3 defects found during audit)** | Verified clean decompilation with 0 JADX errors on `FilmCraftConfig`, `ba.h`, `y9.{a,c,d0,g0,h0,i0,l0}`, `q4.l`, `b7.{b7,g7,w7}`, `ca.{g0,h0}`, `ha.d`, `u9.u`, `x9.n`, `pa.a`, `FilmMood`, `SoundManagerImpl`, and `UserSubscriptionRepositoryImpl`. |

### Bugs Caught & Fixed During v1.1.0 Verification
1. **Patch ordering interaction (`Camera hardware info` + `FilmCraft settings`):** When both patches ran together, `Camera hardware info`'s instructions before `SettingsRow` shifted `SettingsRow` past `FilmCraft settings`'s initial 15-instruction scan window. Fixed by scanning to the end of `SettingsAboutCardFingerprint`.
2. **Real Pro observer merge-label placement (`UserSubscriptionRepositoryImpl`):** JADX audit revealed `observeRealProStatus` initially sat inside only the `bool == null` branch instead of the control-flow merge label before `Boolean.valueOf(z)`. Fixed using `addInstructionsAtControlFlowLabel` so both `true` and `false` values are passively observed.
3. **Register reuse in `FilmMood.availableMoods`:** JADX audit revealed R8 reused `p1` for the return list before `return-object`, which would have passed `List<FilmMood>` as `stocks` to `filterAvailableMoods`. Fixed by storing the filtered stock list in a `ThreadLocal` inside `FreeOnlyModeHook.filterFilmStocks` and consuming it cleanly in `filterAvailableMoods(companion, moods)`.
4. **Settings crash (`ca/g0` ART `VerifyError` caught on Galaxy A35):** `ProBadgeAndPillLambdaFingerprint` searched backward for `SGET_OBJECT` to jump to `Unit.INSTANCE` and accidentally landed inside `case 0` of `ca/g0.invoke`, causing ART to reject `ca/g0` when Settings opened. Fixed to jump directly to `case 2`'s own `RETURN_OBJECT` (`:goto_c`), and hardened `y9/d0` to match only `SGET_OBJECT` immediately preceding `RETURN_OBJECT`.
5. **Camera top-bar empty Pro slot beside Settings gear (`b7/s6.c` caught on Galaxy A35):** Hiding `R.drawable.pro` left the `40dp` `"proSlotAnimation"` container and `1dp` divider visible beside Settings. Added `CameraTopBarProSettingsPillFingerprint` + `FreeOnlyModeHook.resolveTopBarProSlotWidth` / `shouldHideTopBarProSlot` to collapse both to `0dp` for free users.
6. **Camera Film Selector Drawer (`u9/u`) `v41` register preservation bug (caught during post-fix JADX `Type inference failed` audit):** Skipping the `Import LUT` button copied `move-object/from16 v41, v3` even though `v41` already held `RoundedCornerShape` before the block and `v3` held a `boolean`. Fixed to preserve only high registers first-written inside the block.

---

## 2. Historical v1.1.0 Device Test Plan (Galaxy A35 5G)

The v1.1.0 device test plan in `delivery-v1.1.0/RUNTIME_TESTING_CHECKLIST.md` covered the following items.

- App launch stability on Android 17 / One UI 9 (including alongside Doom's separate Morphe patches).
- `NeoFilm → Settings → FILMCRAFT → ◈ FilmCraft` visual match (dark charcoal/amber theme), scrolling, sliders, switches, live filename preview, placeholder chips, album validation, haptic preview, and safe Reset FilmCraft Settings.
- Persistence across force-close and app restarts without resetting user changes back to patch defaults.
- Live runtime updates for Camera feedback, Photo export (Camera, Darkroom, Studio, Collage, RAW DNG), Camera preferences (zoom/flash across restarts & lens switches), Camera hardware diagnostics & Copy Report, and Analog imperfections (master switch + 0–100 intensity + individual toggles).
- Free-only mode across Camera, Film Selector, Recipe Lab, Darkroom, Studio, and Settings (no empty spaces, no empty mood tabs, no dead buttons, **Restore Purchases** still visible & working, and clean restoration if toggled off).
