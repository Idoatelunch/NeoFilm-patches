# AGENTS.md — FilmCraft NeoFilm Patches Continuity Guide

## Project Overview

- **Repo Path:** `/Users/ido/Developer/neofilm-patches/`
- **Active Branch:** `dev` (independent Git repo; do not publish publicly without user approval)
- **Current Version:** `1.1.0` (`gradle.properties`)
- **Target App:** NeoFilm — Vintage Film Camera (`com.zerodev.neofilm` v`1.6.5`, `versionCode` `52`, Play-signed `.xapk`)
- **Branding / Namespaces:** `FilmCraft Custom Patches`, Gradle group `dev.filmcraft.patches`, Android extension namespace `dev.filmcraft.extension`, extension path `extensions/neofilm.mpe`.

## Local Apple Silicon Toolchain

All local tools are configured in `/Users/ido/Developer/tools/env.sh` (sourced by `~/.zshrc`):
- **JDK:** Temurin `21.0.13.1 LTS` (`arm64`) at `/Users/ido/Developer/tools/jdk-21/Contents/Home`
- **Android SDK:** `/Users/ido/Library/Android/sdk` (`platform-tools`, `build-tools;36.0.0`, `build-tools;36.1.0`, `platforms;android-36`)
- **Analysis:** `jadx` 1.5.7 (sandbox-safe wrapper), `apktool` 3.0.3
- **Patching:** `morphe` Desktop CLI `v2.3.0` (`MORPHE_DATA_DIR=/Users/ido/Developer/tools/morphe/morphe-data`)
- **Local Maven Dependencies:** Official release tags `morphe-patches-gradle-plugin` `v2.1.2` and `morphe-patcher` `v2.5.0` are installed in `~/.m2/repository` (`mavenLocal()` ahead of `GitHubPackages` in `settings.gradle.kts`), so `./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon` works offline inside the sandbox without GitHub Packages auth.

## Hard Safety & Engineering Rules

1. **Never bypass paywalls, unlock `NeoFilm Pro` / VIP features for free, alter RevenueCat/Play Billing entitlements, or modify Google Play PairIP (`com.pairip.*`).** Free-only mode must only declutter unavailable Pro UI while passively observing real `isProUser` status and preserving **Restore Purchases**.
2. **Keep third-party patches separate.** Do not bundle Doom's or any other third-party patches into FilmCraft.
3. **Never commit APKs, XAPKs, decompiled proprietary code, keystores, `.mpp` outputs, or `delivery*` folders** — keep `work/`, `delivery/`, and `delivery-*/` Git-ignored. Do not overwrite prior release delivery folders (`delivery/` = v1.0.0, `delivery-v1.1.0/` = v1.1.0).
4. **Never hardcode obfuscated R8 names** (`pa.a`, `s9.n1`, `y9.h0`, `y9.i0`, `ba.h`, `b7.y7`, `q4.l`, etc.) in patch bytecode — resolve via Morphe `Fingerprint` filters and instruction/field introspection.
5. **Never use `floatOption` or option keys containing Morphe Desktop's `FILE`/`FOLDER` heuristics (`file`, `path`, `folder`, `icon`, `image`, `logo`, `banner`, `png`, `jpg`)** unless an actual file/folder picker is intended. Use `intOption` percentages for numeric sliders/values.
6. **Runtime Settings Architecture:**
   - All patch-time options bake into `FilmCraftConfig.default*()`, and each applied patch overrides `FilmCraftConfig.is*PatchInstalled() = true`.
   - `NeoFilmPrefs` (`filmcraft_neofilm_prefs`) reads persisted user keys first and falls back to `FilmCraftConfig` defaults so user edits persist across restarts and are never overwritten on launch.
   - `FilmCraftSettingsDialog` conditionally hides sections whose `is*PatchInstalled()` is `false`.
   - `settingsActionDispatcherPatch` centralizes `ba.h` sentinel routing (`98` = FilmCraft Settings, `99` = Camera Hardware Info) so those patches never conflict.
7. **Verify every change** with:
   - `./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon`
   - `morphe list-patches --patches patches/build/libs/patches-<ver>.mpp -d -p -v -o -i`
   - `morphe patch --exclusive -e "<Patch>" --validate` for every patch solo
   - Combined `morphe patch --validate` (default + non-default options + partial subset)
   - `--verify-with-sdk /Users/ido/Library/Android/sdk` confirming 0 non-Amazon issues
   - `apksigner verify`, `aapt2 dump permissions` diff (0 lines), and targeted `jadx` bytecode audit of every patched class.
8. **Always distinguish static/build verification from physical Galaxy A35 runtime testing.**
