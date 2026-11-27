# FilmCraft Hook & Architecture Map (NeoFilm 1.6.5)

> Technical map of all verified NeoFilm `1.6.5` (`com.zerodev.neofilm`, `versionCode` `52`) hook points, fingerprints, and extension bridges. Contains **no proprietary decompiled source code** — intended so cloud agents (e.g., ChatGPT Codex Cloud) can work accurately alongside local APK verification on the Mac mini.

---

## 1. Runtime Extension Architecture (`extensions/extension/src/main/java/dev/filmcraft/extension/neofilm/`)

| Class | Role | Notes |
|---|---|---|
| `FilmCraftConfig.java` | Patch installation flags (`is*PatchInstalled()`) + patch-time initial defaults (`default*()`) | Patches override methods at patch time via `setFilmCraftConfigBoolean/Int/String` (`returnEarly`). Keep `FILMCRAFT_VERSION` and `COMPATIBLE_NEOFILM_VERSION` accurate. |
| `NeoFilmPrefs.java` | Isolated `SharedPreferences` (`filmcraft_neofilm_prefs`) + volatile in-memory caches | Initialized in `NeoFilmApplication.onCreate`. Reads user-saved key if present, else falls back to `FilmCraftConfig.default*()` so launch never overwrites user edits. `resetFilmCraftSettings(Context)` removes only `ALL_SETTING_KEYS` (never photos, recipes, or monotonic `export_sequence_number`). |
| `FilmCraftSettingsDialog.java` | Dark charcoal (`#0F0F11` / `#151518` / `#1C1C1F`) & NeoFilm amber (`#FF6D00` / `#FF9E40` / `#D4AF37`) modal | Conditionally hides categories where `FilmCraftConfig.is*PatchInstalled() == false`. Shows `● IMMEDIATE`, `↻ RESTORE ON RESTART`, and `↻ REOPEN / RESTART` badges. |
| `CameraFeedbackHook.java` | Live volume, pitch, reload-sound mute, and haptic profile (`default`/`light`/`heavy`/`off`) | Called by `SoundManagerImpl` and Compose haptic helper (`pa.a.n`). |
| `ExportFilenameHook.java` | 12-placeholder template formatter, album sanitizer (`Pictures/` or `DCIM/`), live JPEG quality, non-incrementing `previewFilename` | Tracks active film preset ID/name via `NeoFilmPrefs`. |
| `CameraPrefsHook.java` | Zoom & flash persistence across launches + safe lens clamping | Clears saved zoom/flash when NeoFilm's `Reset All Settings` runs or when user toggles them off in FilmCraft Settings. |
| `CameraInfoDialog.java` | Read-only `Camera2` hardware diagnostics modal + `copyReportToClipboard(Context)` | Queries real `CameraManager`, `CameraCharacteristics`, `StreamConfigurationMap`, and API 31+ `CameraExtensionCharacteristics`. |
| `AnalogImperfectionsEngine.java` | Pre-border 35mm organic aging (color drift, micro-dust/fibers, edge patina, off-center optical vignette) | Skips small thumbnails (`< 160px`) and reads live master switch + `0..100` intensity + 5 sub-toggles from `NeoFilmPrefs`. |
| `FreeOnlyModeHook.java` | Passive read-only `isProUser` observer + 8 per-feature UI declutter gates + `R.drawable.pro` `Painter` `WeakHashMap` + stock/mood/style-enum list filters | Automatically pauses if real `isProUser == true` is observed. Never alters entitlement state. |

---

## 2. Morphe Patches & Fingerprint Reference (`patches/src/main/kotlin/dev/filmcraft/patches/neofilm/`)

> **Rule:** Never hardcode R8 obfuscated names (`y9/i0`, `ca/g0`, `b7/s6`, etc.) in Kotlin patches — always resolve via `Fingerprint` filters and instruction/field introspection. The obfuscated class names below are for `1.6.5` orientation only.

### Shared Internal Patches (`shared/`)
- `neofilmExtensionPatch` (`shared/ExtensionPatch.kt`): Bundles `extensions/neofilm.mpe` and hooks `NeoFilmApplication.onCreate` → `NeoFilmPrefs.init(this)`.
- `settingsActionDispatcherPatch` (`shared/SettingsActionDispatcherPatch.kt`): Resolves Context-capturing `Function0` (`ba.h`) from `SettingsAboutCardFingerprint` and injects sentinel `98` → `FilmCraftSettingsDialog.show` and sentinel `99` → `CameraInfoDialog.show` exactly once so `FilmCraft settings` and `Camera hardware info` never conflict.
- `FilmCraftConfigHelpers.kt`: Top-level `setFilmCraftConfigBoolean`, `setFilmCraftConfigInt`, `setFilmCraftConfigString` (note: Morphe Patcher 2.5 `execute { ... }` uses context-free `mutableClassDefBy`, not `BytecodePatchContext` receiver).

### Patch 1: `FilmCraft settings` (`settings/`)
- `SettingsModalContentFingerprint` (`y9/i0.invoke`): Emits `FILMCRAFT` `SettingsGroupCard` at `:goto_10` merge label before `CAPTURE ENGINE` via `addInstructionsAtControlFlowLabel`.
- `SettingsPlanCardLambdaFingerprint` (`y9/c.invoke`): Handles sentinel `98` → clickable `◈ FilmCraft` `SettingsRow` (`b7/y7.E`) with live subtitle and `✦ OPEN` badge lambda.
- `SettingsActionBadgeLambdaFingerprint` (`y9/a.invoke`): Handles sentinel `98` → NeoFilm amber frosted pill (`y9/l0.a`).
- `SettingsScreenLocalContextFingerprint` (`y9/l0.h`): Dynamically locates `AndroidCompositionLocals_androidKt.c()` (`LocalContext`) and `Composer.consume`.

### Patch 2: `Free-only mode` (`freeonly/`)
| Target | Fingerprint | Purpose & Key Gotcha |
|---|---|---|
| `UserSubscriptionRepositoryImpl` Flow | `SubscriptionIsProFlowEmitFingerprint` | Passive `observeRealProStatus(Z)` at `Boolean.valueOf(Z)` control-flow merge label (`addInstructionsAtControlFlowLabel` so both `true` and `false` branches flow through). |
| Paywall Nav lambda (`q4/l.invoke`) | `PaywallNavigationLambdaFingerprint` | Skips only `"paywall?isFromOnboarding="` nav calls; preserves onboarding → camera navigation. |
| Settings `ProBanner` (`b7/w7.a`) | `ProBannerComposableFingerprint` | Early `endRestartGroup()` + `return-void` right after `startRestartGroup`. |
| `FilmMood$Companion` | `FilmMoodFilterStocksFingerprint`, `FilmMoodAvailableMoodsFingerprint` | Filters Pro stocks & stores filtered list in `ThreadLocal` (`LAST_MOOD_STOCKS`) because R8 reuses `p1` before `return-object` in `availableMoods`. |
| Recipe Lab Panel (`x9/n.a`) | `RecipeLabPanelFingerprint` | Nulls `onSaveRecipeClick` (`p22`) when `observedUserPresetCount >= 1`. |
| Camera Film Selector Drawer (`u9/u.a`) | `CameraFilmSelectorDrawerFingerprint` | Skips Pro `Import LUT` button; preserves only high registers (`>= 40`) first-written inside the block (`readBeforeWrite` guard so `v41` `RoundedCornerShape` is never overwritten). |
| Darkroom Overflow Menu (`ca/h0.invoke`) | `DarkroomOverflowMenuFingerprint` | Skips `Import .CUBE LUT` `DropdownMenuItem`. |
| Settings Storage Card (`y9/d0.invoke`) | `SettingsStorageCardFingerprint` | Skips Custom Stamp row & its preceding divider; jumps to `SGET_OBJECT` directly followed by `RETURN_OBJECT`. |
| Settings Style Tiles & Carousels (`y9/l0.g`, `y9/c0`, `y9/g0`) | `SettingsStyleTileCardFingerprint`, `SettingsHardwareCardFingerprint`, `SettingsSoundCardFingerprint` | Filters `getEntries()` lists and early-returns locked Pro tiles. |
| Global `R.drawable.pro` tracker & `Image` (`b7/b7.c`, `b7/g7.a`) | `PainterResourceFingerprint`, `ComposeImageComposableFingerprint` | Tracks `Painter`s dynamically via `getIdentifier("pro", "drawable", pkg)` (zero hardcoded resource IDs) and early-returns in Compose `Image`. |
| Gold `PRO` pill & badge spacer (`ca/g0.invoke`) | `ProBadgeAndPillLambdaFingerprint` | Skips gold `PRO` pill in `case 2` by jumping to the **first** `RETURN_OBJECT` after `pillStartIdx` (`:goto_c` — never jump across `packed-switch` branches!) and collapses leading `Spacer` in `case 1`. |
| Studio button badge spacers (`ha/d`, `ia/m`) | `StudioExportButtonContentFingerprint`, `StudioContactSheetModalFingerprint` | Collapses leading `Spacer`s before hidden `R.drawable.pro` icons. |
| Camera Top-Bar Pro Slot + Divider (`b7/s6.c`) | `CameraTopBarProSettingsPillFingerprint` | Collapses `"proSlotAnimation"` width (`40.dp` → `0.dp`) via `resolveTopBarProSlotWidth` (keeping `40.dp` register untouched for Settings gear) and skips the `1.dp` vertical divider `Lr0/o;->a`. |

### Patches 3–7 (Upgraded from v1.0.0)
- `Customize camera feedback` (`feedback/`): Hooks `SoundManagerImpl` (`playShutterSound`, `previewShutterSound`, `playReloadSound`) and haptic helper (`pa/a.n`) using live `CameraFeedbackHook` getters.
- `Custom export filenames` (`export/`): Hooks gallery saver (`pa/a.u`), RAW DNG (`CameraManagerImpl$saveDngToMediaStore$2`), `CameraManagerImpl.takePhoto`, and Collage saver (`b1/j`) for live template, `getExportAlbum()`, and `getJpegQuality()`.
- `Remember camera preferences` (`preferences/`): Hooks camera UI state (`s9/n1`) and `SettingsRepositoryImpl$resetAllSettings$2` via `CameraPrefsHook`.
- `Camera hardware info` (`camerainfo/`): Hooks Settings → About → VERSION (`y9/h0.invoke`) with `CameraInfoDialog.formatVersionSubtitle` and `ba.h` sentinel `99`.
- `Analog imperfections` (`analog/`) and `FilmCraft Color Lab` (`colorlab/`) share `shared/RenderEffectsPatch.kt`. It injects one `RenderEffectsHook.apply` call into each of the three pre-border merge points in `FilmToneEngine$applyFilmFilter$2`. The extension runs Color Lab first and Analog imperfections second according to the installed-patch flags.

---

## 3. Known Bytecode & Morphe Pitfalls (Always Check Before Merging)

1. **Never search backward for `SGET_OBJECT` in `packed-switch` lambdas** — always target the case's own `RETURN_OBJECT` (or verify `SGET_OBJECT` is immediately followed by `RETURN_OBJECT`).
2. **Always audit JADX output on Mac for `Type inference failed`** across every modified class — it catches ART `VerifyError` register-type merge bugs before they ever reach the phone.
3. **Never use `floatOption`** or option keys containing Morphe Desktop's file/folder picker heuristic words (`file`, `path`, `folder`, `icon`, `image`, `logo`, `banner`, `png`, `jpg`).
4. **Never touch `com.pairip.*`, Play Billing, or RevenueCat entitlements** — keep third-party patches strictly separate in Morphe Manager.


### Color Lab native selector investigation (1.6.5)

The existing export fingerprint identifies `SettingsRepositoryImpl.setSelectedFilmId(String, Continuation)`. Color Lab observes this setter directly to clear an active grade when NeoFilm records a film selection. Selector coverage and callback timing require validation on the stock APK.

The Free-only fingerprints identify list filtering in `FilmMood.Companion`. They do not describe construction of a new category or stock, the two pickers’ selection callbacks, or the lookup used by camera and Darkroom when restoring a stock ID. The existing render hook runs after the stock processing stage. At that point the source colors, before the stock curve and LUT, cannot be recovered reliably. Native integration needs the stock catalog and mood definitions, the two picker call sites, the identity recipe or neutral render input, and the thumbnail and live-preview render paths from the authorized 1.6.5 build. Until those are identified the selectable looks in FilmCraft Settings use the existing post-processing path.
