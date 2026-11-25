# FilmCraft Custom Patches for NeoFilm

Independent, unofficial collection of [Morphe](https://github.com/MorpheApp) customization patches for **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm`).

> **Disclaimer:** This project is an independent open-source customization repository and is not affiliated with, endorsed by, or sponsored by ZERO dev (NeoFilm) or Morphe. All patches preserve paid-feature entitlements (`NeoFilm Pro`), Google Play Billing / RevenueCat verification, Google Play PairIP license checks, user privacy protections, and Android security controls.

---

## Verified Compatible Target

- **Package Name:** `com.zerodev.neofilm`
- **Version:** `1.6.5` (`versionCode` `52`, `minSdk` `26`, `targetSdk` `36`)
- **Format:** Split APK bundle (`.xapk` with `arm64-v8a` + `xxhdpi`), automatically merged by Morphe Manager & Morphe Desktop.
- **Original Play Signing Certificate SHA-256:** `e7d22f43386f60054eb26320bd1a579a5a27c4403badca2c9e9f5b096490127f`

---

## Included Patches

| Patch | Category | Summary |
|---|---|---|
| **Customize camera feedback** | Generic | Configure shutter playback volume (`0–100%`), pitch/speed (`50–150%`), optional roll-reload sound mute, and mechanical haptic profile (`default` / `light` / `heavy` / `off`). |
| **Custom export filenames** | Generic | Customize gallery filenames across Camera, Pro, RAW DNG, Darkroom, Studio, and Collage exports using `{date}`, `{time}`, `{yyyy}`, `{MM}`, `{dd}`, `{HH}`, `{mm}`, `{ss}`, `{preset}`, `{seq}`, `{source}`, `{ts}`, plus gallery album directory and JPEG quality (`70–100`). |
| **Remember camera preferences** | Generic | Persists camera zoom ratio (clamped to active lens bounds) and flash toggle across app launches, resetting cleanly on **Reset All Settings**. |
| **Camera hardware info** | Generic | Makes **Settings → About → VERSION** clickable (`v1.6.5  •  Camera Info`) to display a dark vintage-styled `Camera2` hardware diagnostic modal (logical & physical lenses, focal lengths, apertures, OIS, RAW/manual capabilities, ISO/shutter ranges, resolutions, Camera2 Extensions, and Copy Report). |
| **Analog imperfections** | Creative | Hooks all three rendering paths of `FilmToneEngine` prior to frame borders to apply subtle, configurable 35mm organic aging (per-shot emulsion color drift, asymmetric aged-edge patina, subtle vintage optical vignette, and resolution-scaled micro-dust & cellulose fibers). |

---

## Project Structure

- `patches/src/main/kotlin/dev/filmcraft/patches/` — Morphe Patcher 2.5.0 bytecode patches & fingerprints.
  - `shared/Constants.kt` — Verified `COMPATIBILITY_NEOFILM` declaration.
  - `neofilm/shared/NeoFilmExtensionPatch.kt` — Internal extension merger + `NeoFilmApplication.onCreate()` bootstrap.
  - `neofilm/feedback/` — `Customize camera feedback` patch.
  - `neofilm/export/` — `Custom export filenames` patch.
  - `neofilm/preferences/` — `Remember camera preferences` patch.
  - `neofilm/camerainfo/` — `Camera hardware info` patch.
  - `neofilm/analog/` — `Analog imperfections` creative patch.
- `extensions/extension/src/main/java/dev/filmcraft/extension/neofilm/` — Android runtime extension DEX (`extensions/neofilm.mpe`).
- `docs/` — [APK Analysis](docs/APK_ANALYSIS.md), [Testing Report](docs/TESTING.md), and [Installation Guide](docs/INSTALLATION.md).
- `work/` & `delivery/` — Git-ignored local APK analysis workspace and phone delivery artifacts.

---

## Building Locally

Requires JDK 21 and Android SDK (`platforms;android-36`, `build-tools;36.0.0`).

```bash
source ~/Developer/tools/env.sh
./gradlew clean buildAndroid --offline
```

Compiled patch bundle output:
`patches/build/libs/patches-1.0.0.mpp`

Verify patches and patch an unmodified NeoFilm `1.6.5` `.xapk`:

```bash
morphe list-patches --patches patches/build/libs/patches-1.0.0.mpp -d -p -v -o -i
morphe patch \
  --patches patches/build/libs/patches-1.0.0.mpp \
  --validate \
  --out work/test-builds/neofilm-1.6.5-patched.apk \
  work/apk/NeoFilm_-_Vintage_Film_Camera_1.6.5_APKPure.xapk
```

---

## License & Attribution

Licensed under the **GNU General Public License v3.0** (see [LICENSE](LICENSE) and [NOTICE](NOTICE)). Built using the official [Morphe Patches Template](https://github.com/MorpheApp/morphe-patches-template) and [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher).
