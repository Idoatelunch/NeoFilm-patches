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

## FilmCraft Color Lab (Unreleased)

### Cloud verification

Run `scripts/test-color-lab.sh` with JDK 21, then `./gradlew buildAndroid checkAndroidApi --offline --no-daemon`. Both passed. The MPP was loaded with Morphe Patcher and its embedded extension inspected.

The host fixtures exercise category registration, all five stock IDs, stable list membership, visibility, selecting in both directions, returning to Original, saved recipes and preference reload. A 25,600-color synthetic chart compared the 17³ LUT with the original direct grade at strength 85, warmth −20 and fade 10. Maximum channel differences on the 8-bit scale were 3 for Amber Dusk and 2 for each other look. The CPU lattice and native-order FP16 upload buffer agree within half-float rounding. The two persistent payloads total 117,912 bytes per generated cube before NeoFilm’s Hald bitmap, fitted matrix and GPU texture caches.

### Mac mini and device checklist

1. Apply Color Lab alone, Analog alone, both together, and both with Free-only to stock 1.6.5. Run Morphe validation, SDK and signature checks and compare permissions. Review patched classes in JADX and Smali for register errors and new decompiler warnings.
2. Check that FILMCRAFT has ordinal 7, appears in `values()` and Kotlin entries, and gets a switch-table slot. Exercise both native chip branches. Check restored stock IDs, the Camera and nullable Darkroom callbacks, and all LUT lookups. With Color Lab alone there should be zero FilmCraft bitmap post-processing injections. With Analog installed expect one Analog hook per pre-border path.
3. In Camera Select Film and both Darkroom layouts, check five cards under FilmCraft and All, including with Free-only enabled. Compare canister tints, look names and codes. Change to a strongly colored official stock, then the same FilmCraft look, and compare with starting from Original. Confirm the official stock resumes its own appearance when selected again.
4. Alternate selection from Settings, Camera and Darkroom. Check highlights, Off, hiding stocks, disabling the master, back navigation, cold launch, restored editing sessions and returning from background. Save different strengths in slots 1 and 3, load slot 3, cancel an overwrite and perform a scoped reset. Confirm Android disk persistence after force-stop. Check that omitting Color Lab removes its settings.
5. Capture a fixed chart and compare the API 33+ live preview, Darkroom preview, full-size export and CPU fallback at native LUT intensities 0, 100 and 150. On API 26–32, quantify the error from the fitted matrix. Confirm a control adjustment refreshes the viewfinder after returning from Settings and inspect native LUT cache eviction under memory pressure.
6. Measure cold selection time, sustained preview frame times, peak heap and GPU memory while switching looks and scrubbing controls. Compare with the stock app and repeat with Analog enabled. Verify alpha, borders, grain and export output. The cloud tests do not measure device performance or on-APK behavior.

## v1.3.0 Analog and compatibility

Run `scripts/test-analog.sh` and `scripts/test-color-lab.sh` with JDK 21, then `./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon`. To regenerate the contact sheet, pass `docs/images/analog-profiles.png` to the Analog test. The host rasterizer exercises production Android draw commands using Java2D. Tests cover migrated legacy intensity, profile defaults, deterministic output, per-effect isolation and zero levels.

On the device compare Subtle with v1.2.0 using a fixed shot, then evaluate Authentic and Expired film at default and full master strength. Check borders, capture latency, full-size Darkroom previews, randomization and restart persistence. Verify all three update links and status rows. [Review checklist](COMPATIBILITY.md)

### Galaxy A35 5G result

The user reported a physical-device pass for the FilmCraft v1.3.0 features exercised on their Samsung Galaxy A35 5G with NeoFilm 1.6.5. They subsequently confirmed that the final 50% Analog default and reset work on the same device. Host checks also cover preservation of saved 35% and legacy 68% values.

### Build 53 candidate

Antigravity’s baseline matched 42 of 43 fingerprints and validated seven of eight ordinary patches on build 53. The follow-up branch reproduced the Free-only failure in PR #10 and then applied all eight patches individually and together to the original, Play-signed build 53 XAPK in Morphe Desktop 2.4.0 with `--validate`. The combined APK used all feature patches, including Color Lab. Its package, version and permissions match the stock APK. The Galaxy A35 launch and feature tests remain pending. [Mac and device checklist](COMPATIBILITY.md#antigravity-acceptance-checklist)

The stock and combined output had the same 144 SDK verifier findings for optional Amazon IAP references. JADX comparison of 42 rewritten original classes found no additional errors or type-inference warnings after normalizing generated variable names. The PairIP, Play Billing and RevenueCat classes matched stock in Smali. The subscription class diff contained a single call to observe the existing emitted status.

Reminder fixtures cover the disabled preference, first offer, different version, same-version dismissal, flexible and immediate-only Play updates, availability 3, a started flow, downloaded status, unknown field layout and reset. The Mac audit must confirm both branch destinations and constructor parameter stores in the patched APKs.
