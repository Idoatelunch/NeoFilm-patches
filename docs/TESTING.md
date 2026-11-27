# Testing & Verification Report (v1.1.0)

This report strictly separates **static, compilation, patching, and bytecode verification completed on Mac mini M1** from **physical on-device runtime testing pending on the Samsung Galaxy A35 5G (Android 17 / One UI 9)**.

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

## 2. Pending Physical Device Runtime Verification (Galaxy A35 5G)

No Android emulator/AVD is installed on the Mac mini, and real hardware validation on the **Samsung Galaxy A35 5G (Android 17 / One UI 9)** — including compatibility alongside Doom's third-party Morphe patches — must be executed on-device using `delivery-v1.1.0/RUNTIME_TESTING_CHECKLIST.md`:

- App launch stability on Android 17 / One UI 9 (including alongside Doom's separate Morphe patches).
- `NeoFilm → Settings → FILMCRAFT → ◈ FilmCraft` visual match (dark charcoal/amber theme), scrolling, sliders, switches, live filename preview, placeholder chips, album validation, haptic preview, and safe Reset FilmCraft Settings.
- Persistence across force-close and app restarts without resetting user changes back to patch defaults.
- Live runtime updates for Camera feedback, Photo export (Camera, Darkroom, Studio, Collage, RAW DNG), Camera preferences (zoom/flash across restarts & lens switches), Camera hardware diagnostics & Copy Report, and Analog imperfections (master switch + 0–100 intensity + individual toggles).
- Free-only mode across Camera, Film Selector, Recipe Lab, Darkroom, Studio, and Settings (no empty spaces, no empty mood tabs, no dead buttons, **Restore Purchases** still visible & working, and clean restoration if toggled off).

## FilmCraft Color Lab (Unreleased)

`./gradlew buildAndroid checkAndroidApi --offline --no-daemon` passed in Codex Cloud. Bundle inspection confirmed the optional patch and embedded extension. A JVM check with synthetic bitmaps covered the five grades, strength interpolation, alpha, tiled processing, and recipe serialization. Local APK and device validation are pending.

- On the Mac mini, run Morphe with `--validate` on NeoFilm `1.6.5` for Color Lab alone, Analog imperfections alone, and both together. Check with JADX or Smali that exactly one `RenderEffectsHook.apply` call reaches each of the three pre-border render paths. Run the project SDK, signature and manifest checks.
- On-device, try all five looks from FilmCraft Settings with the same stock and image. Check a new capture, a Darkroom re-render, and a full-size export. Verify the grade stays inside the image boundary and compare Off, 0% and 100% strength. Confirm small stock swatches remain legible and check capture and export latency on full-size images.
- Save distinct settings in all three recipe slots and confirm they survive a restart. Load and check all controls and the next render. Verify that cancelling a replacement keeps the recipe and that resetting FilmCraft Settings restores the active defaults while preserving all slots.
- With Color Lab and Analog imperfections installed, toggle each separately and verify the combined image. With Free-only mode installed, verify the Color Lab controls and saved recipes remain available and NeoFilm continues to apply its existing subscription state.

- The PR follow-up passed the offline build, API 26 and bundle inspection. With in-memory Android test doubles, all five looks produced distinct outputs. Preference reload restored the switch and controls, the selected-film callback cleared the grade, and scoped reset preserved all three saved recipes. A synthetic 4000 × 3000 sRGB render on the cloud JVM took 134 ms median over five warm runs with a 64,000-byte pixel tile. Device latency, frame rate, and actual selection callbacks in both pickers are unverified.
- Native category registration, stock cards, thumbnails, neutral-baseline rendering, native intensity, two-way selection, and live viewfinder preview are still implementation work. [Native selector investigation](HOOK_MAP.md#color-lab-native-selector-investigation-165)


### Repeatable host checks

Run `scripts/test-color-lab.sh` with JDK 21 on Linux or macOS. The script compiles the extension’s Color Lab and preference code against in-memory bitmap and preference fixtures. It checks distinct grades, strength interpolation, alpha preservation, and matching pixel results for a color ramp across image sizes and tile boundaries. Preference checks cover saving, replacing and loading slots, cache reload, scoped reset, and a slider edit after the official-film callback. These checks passed in Codex Cloud.

On device, save two recipes with the same look and different strengths in slots 1 and 3. Check the values in the picker, load slot 3 with slot 2 empty, and confirm the displayed controls and rendered result. Force-stop and reopen NeoFilm to verify Android disk persistence. Native selector and renderer integration awaits Antigravity’s analysis of the original APK.
