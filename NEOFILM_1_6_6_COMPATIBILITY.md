# FilmCraft — NeoFilm 1.6.6 Compatibility & Update-Reminder Investigation

> **Scope & Boundaries:** Strictly read-only technical comparison of unmodified, official Play-signed **NeoFilm — Vintage Film Camera** `1.6.5` (`versionCode` `52`) vs. `1.6.6` (`versionCode` `53`) against **FilmCraft v1.3.0** (`dev` at `0ef7b89`).
> - Licensing, purchase entitlements, and application-integrity mechanisms are intentionally excluded from this investigation.
> - No production patches were modified, no release was published, and NeoFilm `1.6.6` is **not** declared officially supported by this report.
> - All empirical results distinguish **Confirmed Findings** (verified via `apksigner`, `aapt2`, `apktool`, `jadx`, Morphe Patcher `validate=true`, and Android SDK 36 `SdkDexVerifier`) from **Assumptions & Pending Physical-Device Verification**.

---

## 1. Verified APK Metadata (1.6.5 vs. 1.6.6)

Both builds were verified in isolated local directories (`work/apk/` for `1.6.5` and `work/apk-1.6.6/` for `1.6.6`; decompiled separately into `work/decompiled/` and `work/decompiled-1.6.6/`).

| Field | NeoFilm `1.6.5` (Current Target) | NeoFilm `1.6.6` (Candidate Under Investigation) |
|---|---|---|
| **Package Name** | `com.zerodev.neofilm` | `com.zerodev.neofilm` |
| **Version Name** | `1.6.5` | `1.6.6` |
| **Version Code** | `52` (`0x34`) | `53` (`0x35`) |
| **Min / Target / Compile SDK** | `26` / `36` / `36` | `26` / `36` / `36` |
| **Split Configuration** | Base + `config.arm64_v8a` + `config.xxhdpi` | Base + `config.arm64_v8a` + `config.xxhdpi` |
| **Signing Scheme** | APK Signature Scheme v2 + v3 + SourceStamp (no v1) | APK Signature Scheme v2 + v3 + SourceStamp (no v1) |
| **Signer #1 Certificate DN** | `CN=Android, OU=Android, O=Google Inc., L=Mountain View, ST=California, C=US` | Identical |
| **Signer #1 Cert SHA-256** | `e7d22f43386f60054eb26320bd1a579a5a27c4403badca2c9e9f5b096490127f` | `e7d22f43386f60054eb26320bd1a579a5a27c4403badca2c9e9f5b096490127f` (**Match**) |
| **Signer #1 Cert SHA-1** | `4d89c52769741bc21b7446638973d0bc055583b5` | `4d89c52769741bc21b7446638973d0bc055583b5` (**Match**) |
| **Signer #1 Public Key** | RSA 4096 (`6f3b757110512eb05b59ad089bd62fccbcd9371a4661234d75790d52e05afd42`) | Identical (**Match**) |
| **SourceStamp Cert SHA-256** | `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d` | Identical (**Match**) |
| **SourceStamp Timestamp** | `1795595698` | `1795683053` (+87,355s) |
| **Permissions Diff (`aapt2`)** | Baseline (8 base manifest permissions) | **0 diff lines** (identical) |
| **Archive Entry List (`base`)** | Baseline | **0 diff lines** (same asset/resource file paths) |
| **DEX Class Count (Base)** | `9,841` | `9,854` (+13 classes) |

### Verified File Sizes & SHA-256 Digests

| Artifact | Size (Bytes) | SHA-256 |
|---|---:|---|
| `1.6.5` XAPK (`NeoFilm_-_Vintage_Film_Camera_1.6.5_APKPure.xapk`) | `21,552,771` | `107922cd743ebd871d54e5352a0a047151d49373a62c26a46170afec49323cfb` |
| `1.6.5` `com.zerodev.neofilm.apk` | `16,383,590` | `c8d358c8590f78a265329722c46f1f6f042f970fec2e6396bf5fc750368446ec` |
| `1.6.5` `config.arm64_v8a.apk` | `5,075,722` | `558faa34fa9528fd99d78c39f9623bf12f7de94b60e56a3cf4fe7690a3b8ddac` |
| `1.6.5` `config.xxhdpi.apk` | `90,703` | `313ae0c087ee3525868f41097fbf65aed446dba9d2b84b94fbe5b5b9fd0f10de` |
| `1.6.6` XAPK (`NeoFilm+-+Vintage+Film+Camera_1.6.6_APKPure.xapk`) | `21,630,595` | `86ffbf5b06d697bfb6d4145eb707ec6548ad57d1b98cc9c1b8af5efc5e4dc93d` |
| `1.6.6` `com.zerodev.neofilm.apk` | `16,461,414` | `f909ab2ebd18c43632b6958316e59fe3241b77ea0d645aa46a60035a3a160d65` |
| `1.6.6` `config.arm64_v8a.apk` | `5,075,722` | `8d883e5eced632f3aeb3ffd8f2f4976571d6f5aa7e6ea2503f1e5e07ed978a79` |
| `1.6.6` `config.xxhdpi.apk` | `90,703` | `d05fa821885dc4eee7894f11e8046f51096f499fbaf202e9d2bad9c31424bf84` |

Both `config.arm64_v8a.apk` and `config.xxhdpi.apk` in `1.6.6` verified cleanly under the same Google Play App Signing certificate (`e7d22f43...`) via `apksigner verify`.

---

## 2. Summary of Changes Between NeoFilm 1.6.5 and 1.6.6

All findings below are confirmed from `apktool` + `jadx` diffs of the unmodified base APKs:

1. **New Full-Pipeline GPU Renderer (`FilmPassGlRenderer` + `FilmPassInput`)**
   - Added `com.zerodev.neofilm.data.film.FilmPassGlRenderer` and `FilmPassInput` inside Branch 3 of `FilmToneEngine$applyFilmFilter$2.invokeSuspend`.
   - `FilmPassGlRenderer` executes an OpenGL ES 3.0 fragment shader mirroring the full multi-stage film pass (shoulder curve, 3D LUT via 2D `GL_RGBA32F` Hald texture `uCube`, vibrance, split toning, HSL, skin protection, bloom, halation, dehaze, clarity, texture, optical acutance, 1D RGB tone curves, vignette, and dual-scale grain) before falling back to multi-core CPU stripes if GL fails.
   - **Important:** Both the new `FilmPassGlRenderer` success path and CPU fallback path still merge into the **exact same Branch 3 `applyDustAndScratches` + `applyFilmFrameBorder` tail**, so `FilmToneEngine$applyFilmFilter$2` still has exactly **3** pre-border render branches.
2. **Optical Acutance Added to `FilmGlRenderer`**
   - `FilmGlRenderer` added `uOpticalAcutanceLoc` and an extra `F` (`opticalAcutance`) parameter to `renderBitmap-_noMegs` (renamed Kotlin inline-class hash from `renderBitmap-VWy_544`).
3. **MediaStore Gallery Export Refactored (`pa/a`) — Causes the Only Broken Fingerprint**
   - Removed the temporary `gallery_staging` disk-staging workflow and refactored `pa/a.u` (1.6.5) into modular, in-memory EXIF-streaming helpers:
     - `Lpa/a;->E(Context, Bitmap, String, J, ExifMetadata)Lpa/g;` — central JPEG bitmap gallery exporter (same 5 parameters as `1.6.5`'s `pa/a.u`).
     - `Lpa/a;->f(IJLjava/lang/String;Ljava/lang/String;)Landroid/content/ContentValues;` — shared `ContentValues` factory holding `"_display_name"` and `"relative_path" = "Pictures/NeoFilm"` (called by `E`, `k`, and `l`).
     - `Lpa/a;->j(Bitmap, I, BufferedOutputStream, ExifMetadata, String, String, I)J` — shared in-memory JPEG+EXIF encoder (called by `E` with `quality = 95`).
     - `Lpa/a;->k(Context, File, String, J, I)Lpa/g;` — new RAW `.dng` file-to-MediaStore streamer (called by `CameraManagerImpl$takePhoto$3$1$2$onCaptureSuccess$1$2`).
     - `Lpa/a;->l(Context, String, String, J)Lpa/g;` — new pre-rendered JPEG file-to-MediaStore copy helper (called by Studio batch/single export `androidx/compose/ui/platform/e3`).
4. **Camera Capture & Frame Storage Refactors**
   - Removed `data/camera/HighlightProtectionController`.
   - Added `CameraManagerImpl.orientAndCropBitmap`, `generateDoubleExposureThumbnailFromBitmap`, `processCaptureTask$renderResolvedMaster`, and `FrameRepositoryImpl.savePreRenderedFrame` / `saveFramesToStorageNow`.
5. **Version Constants & R8 Renumbering**
   - `AppUpdateService` updated hardcoded current version `"1.6.5"` / `52` (`0x34`) → `"1.6.6"` / `53` (`0x35`).
   - `Settings → About` (`y9/h0`) updated version string arg `"1.6.5"` → `"1.6.6"`.
   - `strings.xml` diff is **only 1 line**: `com.google.firebase.crashlytics.mapping_file_id`.
   - R8 shifted several obfuscated names: `s9/n1` → `s9/m1`, `ba/o1` → `ba/p1`, `u9/p` → `u9/o`, `u9/u` → `u9/t`, `b1/j` → `b1/i`, `pa/a.n` → `pa/a.u`, `pa/a.u` → `pa/a.E`/`f`/`j`, `aa/z1` → `aa/d2`, `aa/s1` → `aa/v1`, `m0/a` → `m0/d`.
6. **Byte-for-Byte Unchanged Subsystems**
   - `FilmPresets`, `FilmStockItem`, `FilmMood`, `FilmMood$Companion`, `FilmMood$Companion$WhenMappings`, `CubeLutData`, `CubeLutParser`, `Lut3DCatalog`, `Lut3DManager`, `ToneCurveEngine`, `SoundManagerImpl`, `SettingsRepositoryImpl`, `SettingsRepositoryImpl$resetAllSettings$2`, `AvailableAppUpdate`, all `assets/luts/*`, all UI string/drawable resources, and `AndroidManifest.xml`.

---

## 3. Compatibility Matrix — All 9 Ordinary FilmCraft Features

Tested directly using the compiled `patches-1.3.0.mpp` (`dev` at `0ef7b89`) against unmodified `1.6.5` and `1.6.6` base APKs with Morphe Patcher (`validate = true`), JADX decompilation of all patched classes, and Android SDK 36 `SdkDexVerifier` (excluding licensing/integrity code):

| # | Feature | 1.6.5 Baseline | 1.6.6 Fingerprint & Patch Status | Changes Required for 1.6.6 | Confidence |
|---|---|---|---|---|---|
| 1 | **Customizable camera feedback** | **PASS** (4/4 unique) | **PASS** (4/4 unique; solo + combined + SDK + JADX pass) | **None** for hooks (`SoundManagerImpl` identical; `pa/a.n` → `pa/a.u` resolved cleanly) | **High** (verified static + SDK + JADX) |
| 2 | **Custom export filenames & options** | **PASS** (6/6 unique) | **FAIL** (5/6 unique; **`CentralGalleryExportFingerprint` count=0**) | **Required:** Update central gallery export hook for `pa/a.E` + `pa/a.f` (and optionally cover new `pa/a.k` DNG & `pa/a.l` Studio pre-rendered file exports) | **High** (root cause + replacement targets verified) |
| 3 | **Remember camera preferences** | **PASS** (6/6 unique) | **PASS** (6/6 unique; solo + combined + SDK + JADX pass) | **None** required (`s9/m1`, `s9/j0`, `CameraManagerImpl`, `ResetAllSettings` all resolved cleanly). Optional resilience hardening for `CameraViewModelInitFingerprint`. | **High** (verified static + SDK + JADX) |
| 4 | **Camera hardware information** | **PASS** (1/1 unique) | **PASS** (1/1 unique; solo + combined + SDK + JADX pass) | **None** (`y9/h0` + `ba/h` sentinel `99` identical structure; displays `1.6.6` version subtitle cleanly) | **High** (verified static + SDK + JADX) |
| 5 | **Analog imperfections (all 3 render paths)** | **PASS** (1/1 unique, 3/3 sites) | **PASS** (1/1 unique, 3/3 sites; solo + combined + SDK + JADX pass) | **None** (`FilmToneEngine$applyFilmFilter$2` still has 3 pre-border `applyDustAndScratches` sites; new `FilmPassGlRenderer` merges into Branch 3 before `RenderEffectsHook.apply` and frame border) | **High** (verified smali + JADX + SDK) |
| 6 | **Free-only interface decluttering** | **PASS** (18/18 unique) | **PASS** (18/18 unique; solo + combined + SDK + JADX pass) | **None required for 1.6.6**, but **strongly recommended** to replace hardcoded Compose group-key literals and `Lv1/`/`Lr0/` class checks before 1.6.7+ | **High** (static/JADX); **Medium** until UI verified on device |
| 7 | **FilmCraft Settings** | **PASS** (4/4 + shared dispatcher unique) | **PASS** (4/4 + dispatcher unique; solo + combined + SDK + JADX pass) | **None required for 1.6.6** (`y9/i0`, `y9/c`, `y9/a`, `y9/l0.h`, `ba/h` resolved cleanly). Replace `startsWith("Lv1/")` for future resilience. | **High** (verified static + SDK + JADX) |
| 8 | **Native FilmCraft Color Lab** | **PASS** (2/2 + named hooks unique) | **PASS** (2/2 + named hooks unique; solo + combined + SDK + JADX pass) | **None required for 1.6.6.** Verified compatible with `FilmPresets`, `FilmStockItem`, `FilmMood` (`FILMCRAFT` ordinal 7), `u9/o.b` chip label, `s9/m1.A`, `ba/p1.j`, `Lut3DCatalog`, `Lut3DManager`, AGSL `aa/d2`, `FilmGlRenderer`, **and new `FilmPassGlRenderer`**. | **High** (static/JADX/LUT layout); **Medium** until live render verified on device |
| 9 | **Updates & Compatibility** | **PASS** (targets `1.6.5` / build `52`) | **Needs target-list update when 1.6.6 is approved** | `Constants.kt`, `FilmCraftConfig.java`, `FilmCraftSettingsDialog.buildCompatibilityCard()` (hardcodes `info.versionCode == 52`), and `scripts/check-neofilm-listing.py` currently support only single version `1.6.5` (`52`). Keep `1.6.6` unverified until device testing passes. | **High** (verified in source) |

### Verification Harness Summary (Ordinary Patches Only)

- **1.6.5 Baseline (all 8 ordinary patches):**
  - `43 / 43` ordinary fingerprints matched uniquely (`count = 1`).
  - `8 / 8` solo passes (`validate = true`); combined 8-patch pass (`40` mutable classes).
  - Android SDK 36 `SdkDexVerifier`: **0** issues in patched classes or `dev.filmcraft.extension.*` (only the 144 pre-existing untouched `com.amazon.device.iap` optional stubs).
- **1.6.6 Candidate (all 8 ordinary patches tested solo; 7 passing patches tested combined):**
  - `42 / 43` ordinary fingerprints matched uniquely (`count = 1`); **1** missed (`CentralGalleryExportFingerprint`, `count = 0`); **0** ambiguous (`count > 1`).
  - `7 / 8` solo passes (`validate = true`); `Custom export filenames` failed on `CentralGalleryExportFingerprint`.
  - Combined 7-patch build (`neofilm-1.6.6-ordinary-7.apk`) passed `validate = true`, `dexdump`/`d8`, and Android SDK 36 `SdkDexVerifier` with **0** issues in patched classes or `dev.filmcraft.extension.*` (exact same 144 pre-existing `amazon` stubs).
  - JADX audit of all `34` patched classes in `1.6.6` `classes2.dex`: **0 new JADX errors or `Type inference failed` warnings** (the 2 errors in `pa/a.java` and `CameraManagerImpl.java` were confirmed pre-existing on untouched methods in unmodified stock `1.6.6`).

---

## 4. Complete Fingerprint Evidence Table (All 43 Ordinary Fingerprints)

| Fingerprint | 1.6.5 Resolved Target (`count=1`) | 1.6.6 Resolved Target | 1.6.6 Count | Regs (1.6.5 → 1.6.6) | Instruction Match Indices (1.6.5 → 1.6.6) | Status |
|---|---|---|---:|---|---|---|
| `shared.NeoFilmApplicationOnCreateFingerprint` | `NeoFilmApplication;->onCreate()V` | Same | 1 | 6 → 6 | `[0]` → `[0]` | **Valid** |
| `shared.SettingsAboutCardFingerprint` | `Ly9/h0;->invoke(O,O,O)O` | Same | 1 | 28 → 28 | `[9,234,430,433]` → `[9,234,430,433]` | **Valid** |
| `shared.FilmToneEngineRenderCoroutineFingerprint` | `FilmToneEngine$applyFilmFilter$2;->invokeSuspend(O)O` | Same | 1 | 143 → 155 | `[1037]` → `[1067]` | **Valid** |
| `feedback.PlayShutterSoundFingerprint` | `SoundManagerImpl;->playShutterSound(ShutterSoundStyle)V` | Same | 1 | 10 → 10 | `[33]` → `[33]` | **Valid** |
| `feedback.PreviewShutterSoundFingerprint` | `SoundManagerImpl;->previewShutterSound(ShutterSoundStyle)V` | Same | 1 | 10 → 10 | `[33]` → `[33]` | **Valid** |
| `feedback.PlayReloadSoundFingerprint` | `SoundManagerImpl;->playReloadSound()V` | Same | 1 | 9 → 9 | `[12]` → `[12]` | **Valid** |
| `feedback.MechanicalHapticHelperFingerprint` | `Lpa/a;->n(View)V` | `Lpa/a;->u(View)V` | 1 | 4 → 4 | `[0,3,6,7,9]` → `[0,3,6,7,9]` | **Valid (renamed)** |
| `export.CentralGalleryExportFingerprint` | `Lpa/a;->u(Context,Bitmap,String,J,ExifMetadata)Lpa/e;` | **NO MATCH** (refactored to `pa/a.E` + `pa/a.f` + `pa/a.j`) | **0** | 25 → N/A | `[29,56,59,99,114]` → N/A | **BROKEN** |
| `export.SaveDngToMediaStoreFingerprint` | `CameraManagerImpl$saveDngToMediaStore$2;->invokeSuspend(O)O` | Same | 1 | 19 → 19 | `[23,32,36,37,39,51]` → `[23,32,36,37,39,51]` | **Valid** |
| `export.TakePhotoDirectExportFingerprint` | `CameraManagerImpl;->takePhoto-PTBj8rc(...)O` | Same | 1 | 37 → 37 | `[71,175,180,181,189]` → `[67,173,178,179,187]` | **Valid** |
| `export.CollageExportFingerprint` | `Lb1/j;->invokeSuspend(O)O` | `Lb1/i;->invokeSuspend(O)O` | 1 | 45 → 15 | `[131,136,137,145]` → `[133,138,139,147]` | **Valid (renamed)** |
| `export.FilmToneEngineApplyFilterFingerprint` | `FilmToneEngine;->applyFilmFilter-1gAL6Lg(...)O` | Same | 1 | 23 → 23 | `[]` → `[]` | **Valid** |
| `export.SetSelectedFilmIdFingerprint` | `SettingsRepositoryImpl;->setSelectedFilmId(String,Ldb/d;)O` | Same | 1 | 6 → 6 | `[]` → `[]` | **Valid** |
| `preferences.CameraManagerInitFingerprint` | `CameraManagerImpl;-><init>(Context,FrameRepository)V` | Same | 1 | 21 → 21 | `[168]` → `[160]` | **Valid** |
| `preferences.CameraManagerSetZoomRatioFingerprint` | `CameraManagerImpl;->setZoomRatio(F)V` | Same | 1 | 2 → 2 | `[]` → `[]` | **Valid** |
| `preferences.CameraManagerSetFlashEnabledFingerprint` | `CameraManagerImpl;->setFlashEnabled(Z)V` | Same | 1 | 7 → 7 | `[]` → `[]` | **Valid** |
| `preferences.CameraViewModelInitFingerprint` | `Ls9/n1;-><init>(8 params)V` | `Ls9/m1;-><init>(8 params)V` | 1 | 124 → 124 | `[9,13,33]` → `[9,13,33]` | **Valid (renamed)** |
| `preferences.CameraUiStateToStringFingerprint` | `Ls9/j0;->toString()String` | Same | 1 | 7 → 7 | `[12,140]` → `[12,140]` | **Valid** |
| `preferences.ResetAllSettingsFingerprint` | `SettingsRepositoryImpl$resetAllSettings$2;->invokeSuspend(O)O` | Same | 1 | 5 → 5 | `[]` → `[]` | **Valid** |
| `settings.SettingsModalContentFingerprint` | `Ly9/i0;->invoke(O,O)O` | Same | 1 | 79 → 79 | `[546,577,757]` → `[545,576,757]` | **Valid** |
| `settings.SettingsActionBadgeLambdaFingerprint` | `Ly9/a;->invoke(O,O)O` | Same | 1 | 15 → 15 | `[30,59,127]` → `[30,59,127]` | **Valid** |
| `settings.SettingsPlanCardLambdaFingerprint` | `Ly9/c;->invoke(O,O,O)O` | Same | 1 | 30 → 30 | `[114,152,187]` → `[114,152,187]` | **Valid** |
| `settings.SettingsScreenLocalContextFingerprint` | `Ly9/l0;->h(55 params)V` | Same | 1 | 125 → 126 | `[531,554]` → `[545,568]` | **Valid** |
| `colorlab.DarkroomSelect` | `Lba/o1;->j(FilmStockItem)V` | `Lba/p1;->j(FilmStockItem)V` | 1 | 102 → 102 | `[]` → `[]` | **Valid (renamed)** |
| `colorlab.MoodChip` | `Lu9/p;->b(FilmMood,Z,Lnb/a;,Lj1/o;,I)V` | `Lu9/o;->b(FilmMood,Z,Lnb/a;,Lj1/o;,I)V` | 1 | 35 → 35 | `[138]` → `[138]` | **Valid (renamed)** |
| `freeonly.SubscriptionIsProFlowEmitFingerprint` | `UserSubscriptionRepositoryImpl$special$$inlined$map$1$2;->emit(O,Ldb/d;)O` | Same | 1 | 7 → 7 | `[39]` → `[39]` | **Valid** |
| `freeonly.PaywallNavigationLambdaFingerprint` | `Lq4/l;->invoke()O` | Same | 1 | 6 → 6 | `[2,24,37,49]` → `[2,24,37,49]` | **Valid** |
| `freeonly.ProBannerComposableFingerprint` | `Lb7/w7;->a(I,Lj1/o;,Lnb/a;,Lv1/q;)V` | Same | 1 | 44 → 44 | `[306,411]` → `[306,411]` | **Valid** |
| `freeonly.FilmMoodFilterStocksFingerprint` | `FilmMood$Companion;->filterStocks(List,FilmMood)List` | Same | 1 | 7 → 7 | `[]` → `[]` | **Valid** |
| `freeonly.FilmMoodAvailableMoodsFingerprint` | `FilmMood$Companion;->availableMoods(List)List` | Same | 1 | 10 → 10 | `[]` → `[]` | **Valid** |
| `freeonly.RecipeLabPanelFingerprint` | `Lx9/n;->a(28 params)V` | Same | 1 | 96 → 96 | `[614,671,1522,1536,1545]` → `[612,669,1518,1532,1541]` | **Valid** |
| `freeonly.CameraFilmSelectorDrawerFingerprint` | `Lu9/u;->b(18 params)V` | `Lu9/t;->b(18 params)V` | 1 | 79 → 79 | `[615,837,871,874]` → `[613,835,869,872]` | **Valid (renamed)** |
| `freeonly.DarkroomOverflowMenuFingerprint` | `Lca/h0;->invoke(O,O,O)O` | Same | 1 | 14 → 14 | `[6,104,164]` → `[6,104,164]` | **Valid** |
| `freeonly.SettingsStorageCardFingerprint` | `Ly9/d0;->invoke(O,O,O)O` | Same | 1 | 11 → 11 | `[6,17,55]` → `[6,17,55]` | **Valid** |
| `freeonly.SettingsHardwareCardFingerprint` | `Ly9/c0;->invoke(O,O,O)O` | Same | 1 | 84 → 84 | `[12,72,489]` → `[12,72,489]` | **Valid** |
| `freeonly.SettingsSoundCardFingerprint` | `Ly9/g0;->invoke(O,O,O)O` | Same | 1 | 50 → 50 | `[9,20,100]` → `[9,20,100]` | **Valid** |
| `freeonly.SettingsStyleTileCardFingerprint` | `Ly9/l0;->g(8 params)V` | Same | 1 | 38 → 38 | `[254,257]` → `[255,258]` | **Valid** |
| `freeonly.PainterResourceFingerprint` | `Lb7/b7;->c(I,Lj1/o;)Lh2/b;` | Same | 1 | 48 → 48 | `[8,23]` → `[8,23]` | **Valid** |
| `freeonly.ComposeImageComposableFingerprint` | `Lb7/g7;->a(10 params)V` | Same | 1 | 26 → 26 | `[4]` → `[4]` | **Valid** |
| `freeonly.ProBadgeAndPillLambdaFingerprint` | `Lca/g0;->invoke(O,O)O` | Same | 1 | 57 → 57 | `[90,156,364,397,400]` → `[90,156,364,397,400]` | **Valid** |
| `freeonly.StudioExportButtonContentFingerprint` | `Lha/d;->invoke(O,O,O)O` | Same | 1 | 37 → 37 | `[9,152,362,365]` → `[9,152,362,365]` | **Valid** |
| `freeonly.StudioContactSheetModalFingerprint` | `Lia/m;->a(13 params)V` | Same | 1 | 71 → 71 | `[1333,1567,1604,1607]` → `[1325,1559,1596,1599]` | **Valid** |
| `freeonly.CameraTopBarProSettingsPillFingerprint` | `Lb7/s6;->c(9 params)V` | Same | 1 | 47 → 47 | `[107,123,366,506]` → `[107,123,366,506]` | **Valid** |

---

## 5. Deep-Dive Technical Findings by Subsystem

### 5.1 Custom Export Filenames — Exact 1.6.6 Refactor Details (`pa/a`)

In `1.6.5`, `CentralGalleryExportFingerprint` required `"gallery_staging"`, `literal(95)`, `Bitmap.compress`, `"_display_name"`, and `"Pictures/NeoFilm"` inside a single method (`Lpa/a;->u`). In `1.6.6`, NeoFilm removed `"gallery_staging"` completely and factored gallery export into four clean methods on `Lpa/a;`:

1. **Central JPEG Bitmap Exporter — `Lpa/a;->E(Landroid/content/Context;Landroid/graphics/Bitmap;Ljava/lang/String;JLcom/zerodev/neofilm/data/film/ExifMetadata;)Lpa/g;`** (`.locals 12`, total 18 regs; called by `CameraManagerImpl$launchGalleryExport$1`, `CameraManagerImpl$saveProCapture$2`, Darkroom `ba/n1`, Studio `ga/k`, and `androidx/compose/ui/platform/e3`):
   - Entry params match `1.6.5` `pa/a.u` identically: `p0 = Context`, `p1 = Bitmap`, `p2 = displayNamePrefix (String)`, `p3/p4 = timestamp (J)`, `p5 = ExifMetadata`.
   - Strings inside `E`: `"context"`, `"bitmap"`, `"displayNamePrefix"`, `".jpg"`, `".jpeg"`, `"image/jpeg"`.
   - Calls `Lpa/a;->f(IJLjava/lang/String;Ljava/lang/String;)Landroid/content/ContentValues;` to build `ContentValues`.
   - Calls `Lpa/a;->j(Bitmap, I, BufferedOutputStream, ExifMetadata, String, String, I)J` with literal `const/16 v6, 0x5f` (`95`) for JPEG quality:
     ```smali
     sget-object v9, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;
     sget-object v10, Landroid/os/Build;->MODEL:Ljava/lang/String;
     const/16 v6, 0x5f
     const/4 v11, 0x1
     move-object v5, p1
     move-object/from16 v8, p5
     invoke-static/range {v5 .. v11}, Lpa/a;->j(Landroid/graphics/Bitmap;ILjava/io/BufferedOutputStream;Lcom/zerodev/neofilm/data/film/ExifMetadata;Ljava/lang/String;Ljava/lang/String;I)J
     ```
   - **Hook plan:**
     - Insert `ExportFilenameHook.formatGalleryName(p0, p2, p3)` at index `0` to rewrite `p2` (identical to `1.6.5`).
     - Insert `ExportFilenameHook.getJpegQuality()` immediately after `const/16 v6, 0x5f` (`literal(95)`) to replace `v6`.

2. **Shared Gallery `ContentValues` Builder — `Lpa/a;->f(IJLjava/lang/String;Ljava/lang/String;)Landroid/content/ContentValues;`** (`.locals 2`, total 7 regs; called by `E`, `k`, and `l`):
   - Exact smali window:
     ```smali
     const-string v1, "_display_name"
     invoke-virtual {v0, v1, p3}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V
     ...
     sget p0, Landroid/os/Build$VERSION;->SDK_INT:I
     const/16 p1, 0x1d
     if-lt p0, p1, :cond_0
     const-string p0, "relative_path"
     const-string p1, "Pictures/NeoFilm"
     invoke-virtual {v0, p0, p1}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V
     ```
   - **Hook plan:** Match statically by `returnType = "Landroid/content/ContentValues;"`, `parameters = listOf("I", "J", "Ljava/lang/String;", "Ljava/lang/String;")`, and strings `"_display_name"`, `"mime_type"`, `"datetaken"`, `"relative_path"`, `"Pictures/NeoFilm"`, `"is_pending"`. Inject `ExportFilenameHook.getExportAlbum()` right after `const-string p1, "Pictures/NeoFilm"`. This single hook updates the gallery album for `E` (JPEG Bitmap), `k` (RAW DNG File), **and** `l` (Studio pre-rendered JPEG copy)!

3. **New 1.6.6 File-Based Gallery Exporters (Recommended Optional Coverage):**
   - `Lpa/a;->k(Landroid/content/Context;Ljava/io/File;Ljava/lang/String;JI)Lpa/g;` — streams an internal `.dng` file into MediaStore (`"image/x-adobe-dng"`, `".dng"`), called from `CameraManagerImpl$takePhoto$3$1$2$onCaptureSuccess$1$2`. Format `p2` (`displayNamePrefix`) via `formatDirectRawName` or `formatGalleryName` so RAW captures saved via this new path also honor the custom naming template.
   - `Lpa/a;->l(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;J)Lpa/g;` — copies an already-rendered JPEG file URI (`"sourceUriString"`, `"displayNamePrefix"`) into MediaStore (`androidx/compose/ui/platform/e3`). Format `p2` via `formatGalleryName(p0, p2, p3)` so Studio exports of pre-rendered frames also honor custom filenames.

4. **Existing Direct Exporters (Still Valid in 1.6.6):**
   - `SaveDngToMediaStoreFingerprint` (`CameraManagerImpl$saveDngToMediaStore$2`): unchanged indices `[23,32,36,37,39,51]`.
   - `TakePhotoDirectExportFingerprint` (`CameraManagerImpl.takePhoto-PTBj8rc`): valid (`[67,173,178,179,187]`).
   - `CollageExportFingerprint` (`Lb1/i;->invokeSuspend`): valid (`[133,138,139,147]`; register count dropped cleanly from `45` to `15`).
   - Note: `Lm0/d;` (formerly `Lm0/a;`) also contains `"Pictures/NeoFilm"` for `NeoFilm_Recipe_*.png` QR card exports — intentionally out of scope for photo export filenames.

---

### 5.2 Native FilmCraft Color Lab & Rendering Pipeline Verification

Every single Color Lab integration surface was verified in `1.6.6`:

1. **Catalog, Model & Mood Enum:**
   - `FilmPresets.smali`, `FilmStockItem.smali`, `FilmMood.smali`, `FilmMood$Companion.smali`, `FilmMood$Companion$WhenMappings.smali`, `ToneCurveEngine.smali`, `CubeLutData.smali`, `CubeLutParser.smali`, `Lut3DCatalog.smali`, and `Lut3DManager.smali` are **byte-for-byte identical** to `1.6.5`.
   - `FilmStockItem`'s 17-parameter synthetic constructor used by `ColorLabCatalog.stock()` via reflection is unchanged (`args.length == 17`, `args[7] == long.class`, `args[8] == float[].class`, `args[10] == CustomRecipe.class`).
   - `FilmMood` patching produced clean JADX output in `1.6.6`:
     - `FILMCRAFT` appended at ordinal `7` in `$values()` via `ColorLabCatalog.registerMood(...)` and stored in `FilmMood.FILMCRAFT` in `<clinit>`.
     - `WhenMappings.$EnumSwitchMapping$1` dynamically sizes from `FilmMood.values().length` (`8`), routing ordinal `7` cleanly through `moodForStock()`.
     - Shared mood chip composable moved from `Lu9/p;->b` to `Lu9/o;->b` (exact same signature `(FilmMood, Z, Lnb/a;, Lj1/o;, I)V`, exact same `getLabelRes` match index `[138]`). Patched JADX confirmed: `labelRes == 0 ? "FilmCraft" : f7.b(labelRes, oVar)`.
2. **Camera & Darkroom ViewModels and Callbacks:**
   - Camera ViewModel moved `Ls9/n1;` → `Ls9/m1;`; constructor still takes the exact 8 DI parameters (`regs = 124`); stock selection method is still `A(FilmStockItem)V` (`ColorLabSelection.bindCamera(this, "A")` + `ColorLabSelection.cameraSelected(filmStockItem)` verified cleanly in patched JADX).
   - Darkroom ViewModel moved `Lba/o1;` → `Lba/p1;`; `DarkroomSelect` uniquely matched `Lba/p1;->j(FilmStockItem)V` (`regs = 102`, nullable `FilmStockItem` where `null` = Original; `ColorLabSelection.bindDarkroom(this, "j")` + `ColorLabSelection.darkroomSelected(...)` verified cleanly in patched JADX).
3. **All Four 3D LUT Consumers in `1.6.6` (Including New `FilmPassGlRenderer`):**
   - **OpenGL ES 3.0 Fast Path (`FilmGlRenderer`):** Still consumes `CubeLutData.getHalfFloatBuffer()` via `Lut3DManager.createGlTexture3D` (`GL_RGBA16F`, `GL_TEXTURE_3D`, R-fastest/G-middle/B-slowest). Added `opticalAcutance` float param does not affect `Lut3DManager` or `ColorLabCatalog`.
   - **NEW OpenGL ES 3.0 Full-Pass (`FilmPassGlRenderer`):** Verified at `FilmPassGlRenderer.smali:1778–1845`. Uploads `CubeLutData.getRawFloatData()[F` (`float[N^3 * 4]`, RGBA, R-fastest/G-middle/B-slowest) as a 2D `GL_RGBA32F` (`0x8814`) Hald texture (`width = N, height = N * N`) into `uCube`, sampling `texelFetch(uCube, ivec2(r0, b0 * n + g0), 0).rgb`. Caches by **object reference identity** (`if (cube == uploadedCube) return;`). Because `ColorLabCatalog.lut()` allocates a fresh `CubeLutData` instance with both `rawFloatData` and `halfFloatBuffer` whenever look/strength/warmth/fade changes, **`FilmPassGlRenderer` is 100% compatible with Color Lab with zero extra hooks needed**.
   - **AGSL Live Viewfinder (API 33+):** Moved `Laa/z1;` → `Laa/d2;` and `Laa/s1;` → `Laa/v1;`. Shader string (`uLutHald`, `vec2(r0 + 0.5, b0 * uLutDim + g0 + 0.5)`) and `CubeLutData.getOrCreateHaldBitmap()` (`RGBA_F16`) are unchanged.
   - **CPU Fallback & API 26–32 Matrix Fit:** `CubeLutData.sampleTrilinear255()` and `Lut3DManager.approximateColorMatrix-X5TUJXE()` are unchanged.
4. **Interaction Between `Free-only mode` and `Color Lab`:**
   - Verified in patched `FilmMood.java` (`1.6.6`): `availableMoods` calls `ColorLabCatalog.pickerStocks(FreeOnlyModeHook.filterFilmStocks(list))` and returns `FreeOnlyModeHook.filterAvailableMoods(this, ColorLabCatalog.availableMoods(...))`. Inside `filterAvailableMoods`, calling `filterStocks(LAST_MOOD_STOCKS, FILMCRAFT)` re-runs `ColorLabCatalog.pickerStocks(...)`, preserving the `FilmCraft` tab even if `LAST_MOOD_STOCKS` was captured before `pickerStocks`. Physical-device verification of live toggling `showColorLabStocks` with `Free-only mode` active is still recommended.

---

### 5.3 Analog Imperfections — All Three Pre-Border Render Sites in 1.6.6

`FilmToneEngine$applyFilmFilter$2.invokeSuspend` grew from `regs = 143` to `regs = 155` due to `FilmPassGlRenderer` integration inside Branch 3, but **still has exactly 3 `applyDustAndScratches` sites**, each immediately followed by `iget-object ..., $recipe:CustomRecipe` at the pre-border merge label:

| Branch | Render Path | 1.6.6 Smali Line (`applyDustAndScratches`) | Merge Label & Patched Call (`RenderEffectsHook.apply`) |
|---|---|---:|---|
| Branch 1 | Fast Canvas 4×5 Matrix | `2548` (`v7.applyDustAndScratches(v0, v4, v2..v3)`) | `:cond_36` → `RenderEffectsHook.apply(v0, $timestamp, $grainSeed)` before `getFrameBorder()` |
| Branch 2 | OpenGL ES 3.0 `FilmGlRenderer` | `2950` (`v7.applyDustAndScratches(v8, v0, v2..v3)`) | `:cond_43` → `RenderEffectsHook.apply(v8, $timestamp, $grainSeed)` before `getFrameBorder()` |
| Branch 3 | **NEW `FilmPassGlRenderer`** (line `6468`) OR CPU multi-core stripes | `6977` (`v3.applyDustAndScratches(v0, v2, v5..v6)`) | `:cond_b7` → `RenderEffectsHook.apply(v0, $timestamp, $grainSeed)` before `getFrameBorder()` |

Confirmed via `grep` across `com/zerodev/neofilm/`: every capture/render entry point (`CameraManagerImpl`, `renderMaster`, `renderResolvedMaster`, `saveProCapture`, `FrameRepositoryImpl.renderAndUpdateFrame`) still routes through `FilmToneEngine.applyFilmFilter-1gAL6Lg`. There is **no** 4th render path bypassing `RenderEffectsPatch`.

---

### 5.4 Camera Feedback, Preferences, Settings, Camera Info & Free-Only Details

- **Camera Feedback:** `SoundManagerImpl` is byte-for-byte identical. `MechanicalHapticHelperFingerprint` cleanly resolved `Lpa/a;->u(Landroid/view/View;)V` (was `pa/a.n` in `1.6.5`), identical body (`Build.VERSION.SDK_INT >= 30` → haptic `12`, else `3`).
- **Remember Camera Preferences:** `CameraManagerImpl.<init>` `iput targetZoomRatio` shifted cleanly from index `168` → `160` (`regs = 21`). `CameraViewModel` moved `s9/n1` → `s9/m1` (`regs = 124`), `CameraUiState` (`s9/j0`) unchanged. Patched JADX confirmed `CameraPrefsHook.getInitialFlash(false)` and `CameraPrefsHook.getInitialZoom(1.0f)` injected into the exact `isFlashEnabled` and `zoomRatio` arguments of `new j0(...)`.
- **Settings & Camera Info:** `y9/i0`, `y9/c`, `y9/a`, `y9/h0`, `y9/l0.h`, and `ba/h` retained identical structure (`ba/h` still has cases `0..7`; sentinels `98` and `99` cleanly dispatched before `switch`).
- **Free-Only Mode:** All 18 fingerprints matched uniquely (`u9/u` → `u9/t`). Patched JADX verified `u9/t` (Import LUT skip preserving `Alignment.Center`), `ca/h0` (Darkroom Import `.CUBE` LUT menu item skip), `ca/g0` (`case 1` spacer collapse + `case 2` gold `PRO` pill skip jumping to `case 2`'s own `return-object`), `b7/s6` (top-bar Pro slot width + vertical divider collapse), and `y9/d0` (Storage Custom Stamp row + divider collapse).

---

## 6. Recommended Fingerprint & Compatibility Resilience Improvements

These hardening improvements make ordinary patches substantially more resilient to future R8 renames and Compose compiler hash churn **without** loosening `Constants.COMPATIBILITY_NEOFILM` version pinning or declaring untested versions compatible:

1. **Split `CentralGalleryExportFingerprint` (Required for 1.6.6, resilient across 1.6.5 & 1.6.6+):**
   - Replace the monolithic `"gallery_staging"` fingerprint with:
     - `GalleryBitmapExportFingerprint`: static method with exact parameters `(Context, Bitmap, String, J, ExifMetadata)`, strings `".jpg"`, `"image/jpeg"`, and `literal(95)`. Matches `pa/a.u` on `1.6.5` **and** `pa/a.E` on `1.6.6`!
     - `GalleryContentValuesAlbumFingerprint`: optional/dedicated match for `pa/a.f` (`returnType = "Landroid/content/ContentValues;"`, params `("I", "J", "Ljava/lang/String;", "Ljava/lang/String;")`, strings `"_display_name"`, `"relative_path"`, `"Pictures/NeoFilm"`, `"is_pending"`). When `GalleryBitmapExportFingerprint` itself contains `"Pictures/NeoFilm"` (`1.6.5`), patch inline; otherwise patch `GalleryContentValuesAlbumFingerprint` (`1.6.6`).
     - Optional `GalleryDngFileExportFingerprint` (`pa/a.k`) and `GalleryPreRenderedFileExportFingerprint` (`pa/a.l`) matched with `matchOrNull()` so `1.6.5` stays supported while `1.6.6`'s new file exporters also get custom filenames.
2. **Eliminate Hardcoded Obfuscated Compose Class Names (`Lv1/`, `Lr0/`):**
   - `FilmCraftSettingsPatch.kt:111`: Replace `ref.definingClass.startsWith("Lv1/")` with matching `ref.type == modifierParamType` (or checking `modifierParamType` derived from `resolvedSettingsRow.parameterTypes[2]`).
   - `FreeOnlyModePatch.kt:162, 350, 370–371, 403, 736–738, 763–765`: Derive `modifierType` from `method.parameterTypes[0]` (both `u9/t.b` and `b7/s6.c` take `Modifier` as `p0`) and `composerType` from `findRestartGroupMethods(method)` instead of hardcoding `"Lv1/q;"`, `"Lv1/b;"`, `"Lv1/i;"`, `"Lr0/b;"`, and `"Lr0/o;"`.
3. **Eliminate Compose Compiler Source-Hash Group Keys in `freeonly/Fingerprints.kt`:**
   - Currently 4 fingerprints depend on Compose compiler-generated source-hash literals (`-1011766653`, `1329687813`, `1142754848`, `-1570796549`), which can change if a single source line shifts in a future NeoFilm build:
     - `ComposeImageComposableFingerprint`: replace `literal(1142754848)` by checking `parameterTypes[0] == PainterResourceFingerprint.originalMethod.returnType` + `parameterTypes[1] == "Ljava/lang/String;"` + `parameterTypes[5] == "F"` + `"Image"`/`ContentScale` semantics.
     - `ProBadgeAndPillLambdaFingerprint`: remove `literal(-1570796549)` (the 4 resource literals `common_pro`, `darkroom_menu_import_lut`, `R.drawable.pro`, `common_pro_badge` already identify `ca/g0.invoke` uniquely) and locate `pillStartIdx` by walking backward from `common_pro` to the `IF_NEZ` guard.
     - `DarkroomOverflowMenuFingerprint`: replace `-1011766653` / `1329687813` by matching `string("$this$DropdownMenu")` plus a `NEW_INSTANCE` of `ProBadgeAndPillLambdaFingerprint.originalClassDef.type`.
4. **Decouple `CameraViewModelInitFingerprint` & `RecipeLabPanelFingerprint` from Fixed Argument Counts:**
   - `CameraViewModelInitFingerprint`: use `custom = { m, _ -> m.parameterTypes.contains("Lcom/zerodev/neofilm/data/camera/CameraManager;") && m.parameterTypes.contains("Lcom/zerodev/neofilm/data/settings/SettingsRepository;") }` with strings `"cameraManager"`, `"settingsRepository"`, `"android.permission.CAMERA"` so appending a 9th DI dependency in a future release doesn't break Preferences + Color Lab.
   - `RecipeLabPanelFingerprint`: instead of assuming `saveParamIdx = parameterTypes.size - 6`, locate the exact nullable `Function0` (`nb/a`) parameter checked right before `recipe_save` / Save button rendering.
5. **Multi-Target Compatibility Metadata (`Updates & Compatibility`):**
   - When `1.6.6` is ready to be approved after device verification, generalize `FilmCraftConfig` and `FilmCraftSettingsDialog.buildCompatibilityCard()` from a single hardcoded `info.versionCode == 52` check to a supported-target table (e.g., `1.6.5 (52)` and `1.6.6 (53)`) rather than a single scalar, and update `scripts/check-neofilm-listing.py` to check against the list of declared `AppTarget` versions in `Constants.kt`.

---

## 7. Phase 3 — Update Reminder Investigation (`AppUpdateService`)

### 7.1 Source, Trigger, Version Lookup & Dismissal Semantics (Confirmed)

NeoFilm's repetitive upgrade popup comes exclusively from **`com.zerodev.neofilm.data.update.AppUpdateService`** (identical logic in `1.6.5` and `1.6.6`, differing only in the hardcoded current version `"1.6.5"`/`52` vs. `"1.6.6"`/`53`). There is **no** Firebase Remote Config, **no** custom update backend, and **no** second update checker anywhere in the APK.

| Aspect | Verified Implementation in `1.6.5` & `1.6.6` |
|---|---|
| **Automatic Trigger** | `Lda/m;->e(Landroidx/lifecycle/t;Landroidx/lifecycle/n;)V` (`case 2`, Camera screen `LifecycleEventObserver`) calls `AppUpdateService.checkForUpdatesIfNeeded(context, force = false)` on every **`ON_RESUME`**. |
| **Check Throttle** | `CHECK_INTERVAL_MS = 21,600,000L` (**6 hours**), stored in `SharedPreferences("neofilm_update_prefs")` key `"last_check_timestamp"`. |
| **Version Discovery (`resolveAvailableUpdate`)** | **1) Play Core In-App Updates** (`fetchPlayUpdateInfo`): queries `AppUpdateManager.getAppUpdateInfo()`. If `installStatus == 11` (`DOWNLOADED`), calls `completeUpdate()`. If `(updateAvailability == 2 || 3) && availableVersionCode > 52` (or `53` in `1.6.6`), fetches display string via step 2 and returns `AvailableAppUpdate(versionLabel, "${code}_${label}", playUpdateInfo)`.<br>**2) Public Play Store HTML Scraper Fallback (`fetchPlayStoreVersionName`):** Whenever Play Core fails, returns `null`, or does not report a newer version code (which is **always** what happens on sideloaded/patched APKs!), NeoFilm executes an unauthenticated HTTP `GET https://play.google.com/store/apps/details?id=com.zerodev.neofilm&hl=en&gl=US&t=<now>`, extracts version text with regex `\[\[\["(\d+(?:\.\d+)+)"]]`, and compares it numerically against hardcoded `"1.6.5"`/`"1.6.6"` via `isStoreVersionNewer(String)`. |
| **Why It Repeats Forever** | Tapping `"Later"` (`update_dialog_later`) invokes `ba/h` (`case 5`) → `AppUpdateService.dismissUpdatePrompt(context)`, which saves `"dismissed_version_key"` and `"dismissed_timestamp" = now` to `"neofilm_update_prefs"`. In `AppUpdateService$checkForUpdatesIfNeeded$1.invokeSuspend`, the modal is shown whenever:<br>`force \|\| dismissedKey != available.dismissKey \|\| (now - dismissedTimestamp >= 86_400_000L)` (**24-hour `SNOOZE_INTERVAL_MS`**). After 24 hours, the exact same version re-triggers the popup on `ON_RESUME` indefinitely. |
| **Optional vs. Mandatory** | **100% optional and dismissible.** The dialog (`s9/d0` → `b7/x.a` + `ba/r0`) displays `update_dialog_title` (`"Update Available"`), `update_dialog_desc` (`"A new version of NeoFilm is available with the latest film engine improvements and bug fixes."`), `"Update Now"` (`ba/h` `case 4` → `startUpdate(activity)`), and `"Later"` (`dismissUpdatePrompt`). Even `startUpdate()` is only invoked after the user clicks `"Update Now"`, and it prefers `FLEXIBLE` (`num = 0`) over `IMMEDIATE` (`num = 1`) before falling back to opening Play Store (`market://` / `https://`). |
| **Manual Check Path** | Settings → About (`y9/h0`) observes `AppUpdateService.getAvailableUpdate()` and `isChecking()`. Tapping invokes `ba/l` → `AppUpdateService.checkForUpdatesManually(context, onUpToDate)` (separate coroutine class `AppUpdateService$checkForUpdatesManually$1`), which always sets `_isUpdateDialogPresented = true` if an update exists or calls `onUpToDate`. |

### 7.2 Honest Limitation — Security vs. Nonessential Update Classification

- **Confirmed positive evidence:**
  - NeoFilm `1.6.5` and `1.6.6` contain **no** minimum-supported-version enforcement, **no** force-update screen, and **no** security-advisory feed.
  - Play Core's `AppUpdateInfo` (`Lh7/a;`) had `updatePriority()` and `clientVersionStalenessDays()` **completely stripped by R8** because NeoFilm never reads them (`h7/a` retains only `availableVersionCode`, `updateAvailability`, `installStatus`, `blockingIntent`, `nonblockingIntent`, and `isUpdateFlowStarted`).
- **Important limitation (do not guess):**
  - Because `AppUpdateService` obtains **only** a bare version string/code (Play Store HTML scrape or `availableVersionCode`) and **zero** release-severity or security metadata, **neither NeoFilm nor a local patch can reliably distinguish a routine feature release from a security-fix release** from the data `AppUpdateService` fetches.
  - The only Play Core signal present in `h7/a` that can distinguish an immediate/mandatory store configuration from a flexible reminder is when `playUpdateInfo != null` and **`updateAvailability == 3` (`DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS`)** OR **`nonblockingIntent (f8732e) == null && blockingIntent (f8731d) != null`** (meaning Play Console explicitly disallowed flexible updates and configured an `IMMEDIATE`-only update).

### 7.3 Recommended Design for Optional FilmCraft Reminder Suppression

If FilmCraft adds an **opt-in** setting in FilmCraft Settings (default **Off**, or default **Once per version**):

1. **Hook ONLY `AppUpdateService$checkForUpdatesIfNeeded$1.invokeSuspend`** (never hook `checkForUpdatesManually$1`, `resolveAvailableUpdate`, `startUpdate`, or `_availableUpdate`):
   - `_availableUpdate` continues updating normally so **Settings → About → Check for Updates** still passively displays `"Version X.Y.Z is ready to install"` and manual checks work identically.
2. **Preserve Mandatory / In-Progress / Forced Flows Explicitly:**
   - **Never suppress** when `$force == true`.
   - **Never suppress** if `availableAppUpdate.getPlayUpdateInfo()` indicates `updateAvailability == 3` (`DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS`) or `IMMEDIATE`-only (`nonblockingIntent == null && blockingIntent != null`).
   - Do **not** touch `installStatus == 11` (`completeUpdate()`).
3. **Recommended Setting Behavior (Two Clean Safe Modes or Single Per-Version Mode):**
   - **Safest option — "Remind once per version (disable 24h repeat)":** Suppress `_isUpdateDialogPresented = true` **only** when `dismissed_version_key == availableAppUpdate.getDismissKey()` (i.e., remove the 24-hour `SNOOZE_INTERVAL_MS` re-nag once the user has already dismissed that exact version, while still alerting once when a *newer* version ships).
   - **Optional stricter mode — "Suppress automatic update popups":** Suppress automatic `_isUpdateDialogPresented = true` for scraped/flexible optional updates while keeping the passive status row and manual check in Settings → About intact — with clear UI disclosure noting that Play Store version checks do not carry security-severity metadata.

---

## 8. Prioritized Implementation Checklist for Codex Cloud

1. **[P0 — Blocker for 1.6.6] Update `CustomExportFilenamesPatch` (`export/Fingerprints.kt` + `CustomExportFilenamesPatch.kt`):**
   - Replace `CentralGalleryExportFingerprint` with `GalleryBitmapExportFingerprint` (matching `pa/a.u` on `1.6.5` and `pa/a.E` on `1.6.6` without `"gallery_staging"`) + `GalleryContentValuesAlbumFingerprint` (matching `pa/a.f` on `1.6.6` for `"Pictures/NeoFilm"`).
   - Keep `1.6.5` inline `"Pictures/NeoFilm"` support intact so both `1.6.5` and `1.6.6` patch cleanly.
   - Optionally add `matchOrNull()` hooks for `pa/a.k` (RAW DNG file export) and `pa/a.l` (Studio pre-rendered JPEG file export) on `1.6.6`.
2. **[P1 — Resilience] Remove Hardcoded Obfuscated Compose Types & Source-Hash Literals:**
   - `FilmCraftSettingsPatch.kt`: derive `Modifier.Companion` without `startsWith("Lv1/")`.
   - `FreeOnlyModePatch.kt` + `freeonly/Fingerprints.kt`: derive `Modifier`/`Composer` types dynamically instead of `"Lv1/q;"`, `"Lv1/b;"`, `"Lv1/i;"`, `"Lr0/b;"`, `"Lr0/o;"`, and replace the 4 Compose group-key literals (`-1011766653`, `1329687813`, `1142754848`, `-1570796549`) with structural matches.
   - `preferences/Fingerprints.kt`: relax `CameraViewModelInitFingerprint` from fixed 8-parameter count to required-type containment + strings.
3. **[P2 — Optional Feature] Implement Safe Update-Reminder Control (Optional, User-Controlled):**
   - Hook `AppUpdateService$checkForUpdatesIfNeeded$1.invokeSuspend` right before `_isUpdateDialogPresented = true`.
   - Preserve `force == true`, manual checks (`checkForUpdatesManually$1`), `_availableUpdate` Settings row, `DOWNLOADED` completion, and any Play Core `DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS` / `IMMEDIATE`-only update.
   - Default to disabling the 24-hour repeat after per-version dismissal (with clear Settings copy explaining the metadata limitation).
4. **[P3 — After Local Mac & Physical Device Validation ONLY] Compatibility Metadata Update:**
   - Do **not** add `1.6.6` (`versionCode` `53`) to `Constants.COMPATIBILITY_NEOFILM`, `FilmCraftConfig`, `FilmCraftSettingsDialog.buildCompatibilityCard()`, `scripts/check-neofilm-listing.py`, or `docs/COMPATIBILITY.md` until Mac mini patching validation and physical-device verification of `1.6.6` pass.

---

## 9. Remaining Uncertainties & Required Physical-Device Tests

### Confirmed vs. Unverified Boundaries
- **Confirmed statically (Mac mini):** APK authenticity & signatures, 43/43 fingerprint resolution on `1.6.5`, 42/43 fingerprint resolution + exact root cause of `CentralGalleryExportFingerprint` on `1.6.6`, 7/8 ordinary patches passing Morphe `validate=true`, JADX bytecode audit (0 new errors), Android SDK 36 `SdkDexVerifier` (0 patch/extension issues), `FilmPassGlRenderer` `CubeLutData` RGBA float layout compatibility, and complete `AppUpdateService` control flow.
- **Unverified / Requires Follow-Up:**
  1. Runtime behavior of **new `FilmPassGlRenderer`** on physical GPUs (Adreno/Mali/Xclipse) with Color Lab 3D LUTs + Analog pre-border imperfections + native borders + live intensity scrubbing (`0 / 100 / 150`).
  2. Live runtime testing of the updated `CustomExportFilenamesPatch` across all `1.6.6` export paths: Camera auto-save (`pa/a.E`), Pro/RAW DNG (`pa/a.k` & `saveDngToMediaStore`), Darkroom export (`pa/a.E`), Studio single/batch export (`pa/a.E` & `pa/a.l`), and Collage (`b1/i`).
  3. Live interaction between `Color Lab` (`showColorLabStocks` toggle + `FILMCRAFT` mood tab + Camera `s9/m1.A` / Darkroom `ba/p1.j` weak-ref sync) and `Free-only mode` (`u9/t`, `ca/h0`, `ca/g0`, `b7/s6`) on `1.6.6`.
  4. Final 50% Analog master-intensity default visual check and restart persistence on Galaxy A35 5G (carried over from `docs/COMPATIBILITY.md`).
  5. Runtime test of `AppUpdateService` reminder suppression (verifying Settings → About manual check still works and per-version dismissal stops the 24-hour repeat).
  6. Note that licensing/integrity compatibility for `1.6.6` is outside this report's scope and was not evaluated here.

### Cloud implementation follow-up

The tables above describe Antigravity’s original comparison at dev commit 0ef7b89. The candidate PR introduces a separate ordinary-feature MPP for build 53. The new bytecode edits require fresh local validation. See [the two-version checklist](docs/COMPATIBILITY.md).

Antigravity subsequently verified identical automatic coroutine and Play info bodies for builds 52 and 53. The hook branches after the force guard and before getDismissKey overwrites the update register. Its skip destination is the stock isChecking cleanup. Constructor parameter stores provide the availability, install status and flexible intent fields. A dismissed idle flexible update is eligible only with availability 2 and a flexible intent. A started flow, downloaded or active install, different version key, or unknown metadata retains stock behavior. The manual coroutine and passive update state are outside the hook.
