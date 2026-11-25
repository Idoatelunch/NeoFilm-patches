# Project Status — FilmCraft NeoFilm Patches

**Last Updated:** 2026-11-25  
**Current Branch:** `dev`  
**Bundle Artifact:** `patches/build/libs/patches-1.0.0.mpp` (also staged in `delivery/patches-1.0.0.mpp`)

---

## Summary of Completed Work

| Milestone | Status | Notes |
|---|---|---|
| Apple Silicon dev environment setup | **Complete** | JDK 21, Android SDK 36 (`build-tools` 36.0.0/36.1.0, `adb`, `apksigner`, `aapt2`), JADX 1.5.7, Apktool 3.0.3, Morphe CLI v2.3.0, Git, `gh`, Node 26. |
| Morphe template project & offline Maven build | **Complete** | Built official `morphe-patches-gradle-plugin` v2.1.2 + `morphe-patcher` v2.5.0 to `mavenLocal()`; `./gradlew clean buildAndroid --offline` passes `checkAndroidApi` (API 26). |
| NeoFilm 1.6.5 APK acquisition & verification | **Complete** | Unmodified Google Play-signed `.xapk` (`com.zerodev.neofilm` v1.6.5, code 52, `arm64-v8a` + `xxhdpi`) verified with `apksigner` (v2+v3 + SourceStamp). |
| Static APK analysis report | **Complete** | Full architecture, subsystems, PairIP analysis, and 10-feature audit recorded in [docs/APK_ANALYSIS.md](docs/APK_ANALYSIS.md). |
| Patch 1: `Customize camera feedback` | **Complete & Static-Verified** | Configurable shutter volume (%), pitch (%), reload sound mute, and mechanical haptic profile. |
| Patch 2: `Custom export filenames` | **Complete & Static-Verified** | Configurable naming template with 12 placeholders across Camera, Pro, RAW DNG, Darkroom, Studio, and Collage exports, plus gallery album directory and JPEG quality. |
| Patch 3: `Remember camera preferences` | **Complete & Static-Verified** | Persists & restores zoom ratio and flash toggle across launches; integrates with native bounds clamping and Reset All Settings. |
| Patch 4: `Camera hardware info` | **Complete & Static-Verified** | Clickable Settings → About → VERSION row opening vintage-styled `Camera2` hardware diagnostic viewer with Copy Report. |
| Patch 5: `Analog imperfections` (Creative) | **Complete & Static-Verified** | Hooks all 3 `FilmToneEngine` render paths pre-border for subtle organic film color drift, aged edge patina, optical vignette, and micro-dust/fibers. |
| Static/Build/Patch/Signing verification | **Complete** | All 5 solo runs, combined default run, combined custom-options run, cross-DEX SDK check (0 patch/extension issues), `apksigner` v2 verify, `aapt2` permission diff (identical), and `jadx` bytecode audit passed. |
| Delivery folder & phone docs | **Complete** | Staged in local Git-ignored `delivery/` with `.mpp`, locally patched signed test APK, SHA-256 checksums, patch options guide, installation guide, and Galaxy A35 runtime checklist. |
| On-device runtime testing (Galaxy A35 5G) | **Pending User Device Test** | No local Android emulator is installed; physical camera, PairIP Play licensing, haptics, and MediaStore behavior must be tested on the Galaxy A35 5G (Android 17 / One UI 9). |

---

## Future Roadmap Candidates (Deferred After Core 5)

- **Film recipe randomizer (with 1-tap Undo)** inside Recipe Lab (`x9.n`) — deferred pending on-device verification of the initial 5-patch release and Compose slot-table design review.
- **Optional cleaner Settings chrome** — hiding non-essential Settings prompts (e.g. `Rate NeoFilm` / `Check for Updates`) while keeping all billing & Pro locks untouched.
- **Future NeoFilm version updates** — re-validate fingerprints against new NeoFilm versions once released.
