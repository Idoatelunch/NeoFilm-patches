# FilmCraft Custom Patches for NeoFilm

Independent, unofficial collection of [Morphe](https://github.com/MorpheApp) customization patches for **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm`).

FilmCraft is an independent customization project unaffiliated with ZERO dev (NeoFilm) and Morphe. Its patches preserve NeoFilm Pro/VIP entitlements and Play Billing and RevenueCat verification.

---

## Verified Compatible Target

- **Package Name:** `com.zerodev.neofilm`
- **Version:** `1.6.5` (`versionCode` `52`, `minSdk` `26`, `targetSdk` `36`)
- **Format:** Split APK bundle (`.xapk` with `arm64-v8a` + `xxhdpi`), automatically merged by Morphe Manager & Morphe Desktop.
- **Original Play Signing Certificate SHA-256:** `e7d22f43386f60054eb26320bd1a579a5a27c4403badca2c9e9f5b096490127f`
- **Latest delivered FilmCraft version** `v1.1.0`
- **Development version** `v1.3.0` (unreleased)

---

## v1.3.0 beta preparation

Native Color Lab remains available in Camera and Darkroom. Analog imperfections adds Subtle, Authentic and Expired film profiles, plus independent effect levels. Start with Authentic at 50% master intensity. Open **Settings → FilmCraft → Updates & Compatibility** to check the installed and supported versions. [Compatibility review](docs/COMPATIBILITY.md) · [Synthetic Analog comparison](docs/images/analog-profiles.png)

NeoFilm 1.6.6 build 53 has a separate ordinary-feature testing artifact. The standard bundle targets 1.6.5 build 52. [Candidate instructions](docs/COMPATIBILITY.md#testing-the-build-53-candidate)

## Included Patches (`v1.1.0`)

| Patch | Category | Summary |
|---|---|---|
| **FilmCraft settings** *(New in v1.1.0)* | Core UI | Adds a dedicated **FILMCRAFT** card at the top of `NeoFilm → Settings` opening a dark charcoal & amber settings UI to configure all installed FilmCraft patches live without repatching. Automatically hides sections for unapplied patches and safely resets only FilmCraft settings. |
| **Free-only mode** *(New in v1.1.0)* | Declutter | Optional patch (8 independently configurable options) that hides unavailable Pro/VIP popups, upgrade banners, locked film presets & empty mood tabs, unavailable Recipe Lab/Darkroom actions, locked Settings style tiles/upgrade buttons, redundant Pro badges, and leftover empty spaces for free users — while passively preserving real Pro entitlements and **Restore Purchases**. |
| **Customize camera feedback** | Generic | Configure shutter playback volume (`0–100%`), pitch/speed (`50–150%`), reload sound toggle, and mechanical haptic profile (`default` / `light` / `heavy` / `off`) — configurable at patch time and live in-app. |
| **Custom export filenames** | Generic | Customize gallery filenames across Camera, Pro, RAW DNG, Darkroom, Studio, and Collage exports using 12 placeholders (`{date}`, `{time}`, `{yyyy}`, `{MM}`, `{dd}`, `{HH}`, `{mm}`, `{ss}`, `{preset}`, `{seq}`, `{source}`, `{ts}`), plus gallery album directory (`Pictures/...` or `DCIM/...`) and JPEG quality (`70–100`) — with live preview and tap-to-insert chips in-app. |
| **Remember camera preferences** | Generic | Persists camera zoom ratio (clamped to active lens bounds) and flash toggle across app launches, resetting cleanly on **Reset All Settings** and toggleable in-app. |
| **Camera hardware info** | Generic | Makes **Settings → About → VERSION** clickable (`v1.6.5  •  Camera Info`) and adds **Open Diagnostics** / **Copy Hardware Report** buttons inside FilmCraft Settings to inspect real `Camera2` hardware capabilities. |
| **Analog imperfections** | Creative | Hooks all three rendering paths of `FilmToneEngine` prior to frame borders to apply subtle, configurable 35mm organic aging (master switch, `0–100%` intensity, emulsion color drift, organic micro-dust/fibers, aged edge patina, vintage optical vignette, and per-render randomization) — adjustable live in-app. |

---

## Unreleased PairIP Compatibility

The development bundle includes Doom's adapted `Disable PairIP license check` for authorized re-signed NeoFilm `1.6.5` builds. Selecting any FilmCraft feature adds it automatically from the same `.mpp`. The delivered v1.1.0 bundle predates the integration. [Installation guide](docs/INSTALLATION.md) · [Mac mini validation checklist](docs/PAIRIP_VALIDATION.md)

---

## Project Structure

- `patches/src/main/kotlin/dev/filmcraft/patches/` — Morphe Patcher 2.5.0 bytecode patches & fingerprints.
  - `shared/Constants.kt` — Verified `COMPATIBILITY_NEOFILM` declaration.
  - `neofilm/shared/` — PairIP compatibility, extension merger, patch-time configuration helpers, and shared Settings action dispatcher.
  - `neofilm/settings/` — `FilmCraft settings` patch.
  - `neofilm/freeonly/` — `Free-only mode` patch.
  - `neofilm/feedback/` — `Customize camera feedback` patch.
  - `neofilm/export/` — `Custom export filenames` patch.
  - `neofilm/preferences/` — `Remember camera preferences` patch.
  - `neofilm/camerainfo/` — `Camera hardware info` patch.
  - `neofilm/analog/` — `Analog imperfections` creative patch.
- `extensions/extension/src/main/java/dev/filmcraft/extension/neofilm/` — Android runtime extension DEX (`extensions/neofilm.mpe`), including `FilmCraftConfig`, `NeoFilmPrefs`, `FilmCraftSettingsDialog`, `FreeOnlyModeHook`, `CameraFeedbackHook`, `ExportFilenameHook`, `CameraPrefsHook`, `CameraInfoDialog`, and `AnalogImperfectionsEngine`.
- `docs/` — [User Guide](docs/USER_GUIDE.md), [APK Analysis](docs/APK_ANALYSIS.md), [Testing Report](docs/TESTING.md), and [Installation Guide](docs/INSTALLATION.md).
- `CHANGELOG.md` — Version history (`v1.0.0`, `v1.1.0`).
- `work/`, `delivery/`, and `delivery-v1.1.0/` — Git-ignored local APK analysis workspace and release delivery bundles.

---

## Building Locally

Requires JDK 21 and Android SDK (`platforms;android-36`, `build-tools;36.0.0`).

```bash
source ~/Developer/tools/env.sh
./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon
```

Compiled patch bundle output:
`patches/build/libs/patches-1.3.0.mpp`

Verify patches and patch an unmodified NeoFilm `1.6.5` `.xapk`:

```bash
morphe list-patches --patches patches/build/libs/patches-1.3.0.mpp -d -p -v -o -i
morphe patch \
  --patches patches/build/libs/patches-1.3.0.mpp \
  --validate \
  --out work/test-v12/neofilm-1.6.5-v1.3.0-patched-test.apk \
  work/apk/NeoFilm_-_Vintage_Film_Camera_1.6.5_APKPure.xapk
```

---

## License & Attribution

Licensed under the **GNU General Public License v3.0**. Built using the official Morphe Patches Template and Morphe Patcher. The PairIP compatibility patch is adapted from Doom's Morphe Patches. [LICENSE](LICENSE) · [NOTICE and upstream source](NOTICE) · [Morphe Patches Template](https://github.com/MorpheApp/morphe-patches-template) · [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher)
