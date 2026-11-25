# Testing & Verification Report

This report clearly distinguishes between **static / compilation / patching verification completed on Mac** and **physical runtime verification pending on the Samsung Galaxy A35 5G (Android 17 / One UI 9)**.

---

## 1. Completed Static, Build & Patching Tests (Mac mini M1)

All tests below were executed locally against the verified unmodified Play-signed `NeoFilm_-_Vintage_Film_Camera_1.6.5_APKPure.xapk` (`com.zerodev.neofilm` v1.6.5, versionCode 52).

| Test | Command / Tool | Result | Details |
|---|---|---|---|
| **Clean Build + Android API 26 Check** | `./gradlew clean buildAndroid --offline` | **PASS** | Compiled `extensions/neofilm.mpe` (R8 release minification) + `patches-1.0.0.mpp` (134 KB); AnimalSniffer `checkAndroidApi` (API 26) passed with 0 violations. |
| **Bundle Metadata & Option Type Audit** | `morphe list-patches --patches patches-1.0.0.mpp -d -p -v -o -i` | **PASS** | All 5 patches loaded cleanly; all option types verified (`String`, `Int`, `Boolean` — fixed initial Morphe Desktop `FILE` keyword heuristic & `Float`/`Double` CLI mismatch). |
| **Solo Patch 1 (`Customize camera feedback`)** | `morphe patch --exclusive -e "Customize camera feedback" --validate` | **PASS** | All fingerprints matched uniquely; APK merged, compiled, and signed in 1.1s. |
| **Solo Patch 2 (`Custom export filenames`)** | `morphe patch --exclusive -e "Custom export filenames" --validate` | **PASS** | All 7 fingerprints matched uniquely; APK merged, compiled, and signed in 1.2s. |
| **Solo Patch 3 (`Remember camera preferences`)** | `morphe patch --exclusive -e "Remember camera preferences" --validate` | **PASS** | Dynamic `CameraUiState` field/parameter resolution succeeded; APK signed cleanly. |
| **Solo Patch 4 (`Camera hardware info`)** | `morphe patch --exclusive -e "Camera hardware info" --validate` | **PASS** | Dynamic resolution of Settings About row, `Context` field, `clickable` helper, `Unit.INSTANCE`, and `ba.h` lambda succeeded in 47ms; APK signed cleanly. |
| **Solo Patch 5 (`Analog imperfections`)** | `morphe patch --exclusive -e "Analog imperfections" --validate` | **PASS** | All 3 render branches in `FilmToneEngine$applyFilmFilter$2` matched and hooked at control-flow merge labels before frame border rendering. |
| **Combined Suite (Default Options)** | `morphe patch --validate` (all 5 patches) | **PASS** | All 5 patches applied together in 1.3s; 15 modified classes + 45 extension classes compiled into `neofilm-1.6.5-patched-test.apk`. |
| **Combined Suite (Non-Default Options)** | `morphe patch --validate` with custom `-O` values across all configurable patches | **PASS** | Zero warnings, zero errors (`shutterVolumePercent=45`, `shutterPitchPercent=85`, `disableReloadSound=true`, `hapticStyle=light`, `nameTemplate={yyyy}-{MM}-{dd}_{preset}_{seq}`, `exportAlbum=DCIM/NeoFilm`, `jpegQuality=90`, `intensity=55`, `randomizeEveryRender=true`). |
| **Cross-DEX Hierarchy & D8/dexdump Verification** | `morphe patch --validate --verify-with-sdk ~/Library/Android/sdk` (default & custom builds) | **PASS (0 patch/extension issues)** | Verified all 3 DEX files against Android SDK 36; the 144 reported missing-class warnings come exclusively from NeoFilm's untouched original `com.revenuecat.purchases.amazon.*` optional Amazon IAP references (`com.amazon.device.iap.*`). Zero issues in any patched class or `dev.filmcraft.extension.*`. |
| **APK Signature Verification** | `apksigner verify --verbose --print-certs` | **PASS** | APK Signature Scheme v2 verified (`CN=Morphe`, RSA 4096). |
| **Permissions & Component Diff** | `aapt2 dump permissions` & `aapt2 dump badging` diff vs original base APK | **PASS** | Permissions are **100% identical**; zero unexpected permissions or unrelated components added (merged APK naturally adds `native-code: 'arm64-v8a'` from `config.arm64_v8a.apk`). |
| **Decompiled Bytecode Audit** | `jadx --no-res --single-class` + `dexdump` | **PASS** | Confirmed exact clean Java decompilation of `NeoFilmApplication`, `SoundManagerImpl`, `pa.a`, `y9.h0`, `ba.h`, `s9.n1`, `ExportFilenameHook`, `AnalogImperfectionsEngine`, `CameraInfoDialog`, and verified exactly `3` `AnalogImperfectionsEngine.apply` call sites in `classes2.dex`. |

---

## 2. Pending Physical Runtime Verification (Galaxy A35 5G)

No Android emulator/AVD is installed on the Mac mini (and an emulator would not represent physical Samsung Galaxy A35 multi-lens Camera2 HAL, OIS, RAW DNG, haptics, or Play Licensing). The following must be verified directly on the Galaxy A35 5G using `delivery/RUNTIME_TESTING_CHECKLIST.md`:

- Installation & Google Play PairIP license check behavior on Android 17 / One UI 9.
- Live multi-lens viewfinder, shutter volume/pitch/haptic feel, and roll-reload mute.
- MediaStore custom filenames, album directory, EXIF preservation, and persistent `{seq}` numbering across Camera, Darkroom, Studio, Collage, and RAW DNG.
- Zoom & flash persistence across force-close/relaunch, front-lens switching, and **Reset All Settings**.
- **Settings → About → VERSION** tap launching **Camera Hardware Diagnostics** and reading real Galaxy A35 Camera2 sensors + Copy Report.
- Visual quality, shot-to-shot variation, and border cleanliness of **Analog imperfections** on real captured photos.
