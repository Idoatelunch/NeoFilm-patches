# AGENTS.md — FilmCraft NeoFilm Patches Continuity Guide

## Project Overview

- **Repo Path:** `/Users/ido/Developer/neofilm-patches/`
- **Active Branch:** `dev` (independent Git repo; do not publish publicly without user approval)
- **Target App:** NeoFilm — Vintage Film Camera (`com.zerodev.neofilm` v`1.6.5`, `versionCode` `52`, Play-signed `.xapk`)
- **Branding / Namespaces:** `FilmCraft Custom Patches`, Gradle group `dev.filmcraft.patches`, Android extension namespace `dev.filmcraft.extension`, extension path `extensions/neofilm.mpe`.

## Local Apple Silicon Toolchain

All local tools are configured in `/Users/ido/Developer/tools/env.sh` (sourced by `~/.zshrc`):
- **JDK:** Temurin `21.0.13.1 LTS` (`arm64`) at `/Users/ido/Developer/tools/jdk-21/Contents/Home`
- **Android SDK:** `/Users/ido/Library/Android/sdk` (`platform-tools`, `build-tools;36.0.0`, `build-tools;36.1.0`, `platforms;android-36`)
- **Analysis:** `jadx` 1.5.7 (sandbox-safe wrapper), `apktool` 3.0.3
- **Patching:** `morphe` Desktop CLI `v2.3.0` (`MORPHE_DATA_DIR=/Users/ido/Developer/tools/morphe/morphe-data`)
- **Local Maven Dependencies:** Official release tags `morphe-patches-gradle-plugin` `v2.1.2` and `morphe-patcher` `v2.5.0` are installed in `~/.m2/repository` (`mavenLocal()` ahead of `GitHubPackages` in `settings.gradle.kts`), so `./gradlew clean buildAndroid --offline` works offline without GitHub Packages auth.

## Hard Safety & Engineering Rules

1. **Never bypass paywalls, `NeoFilm Pro` locks, RevenueCat/Play Billing, or Google Play PairIP (`com.pairip.*`).**
2. **Never commit APKs, XAPKs, decompiled proprietary code, keystores, `.mpp` outputs, or `delivery/`** — keep `work/` and `delivery/` Git-ignored.
3. **Never hardcode obfuscated R8 names** (`pa.a`, `s9.n1`, `y9.h0`, `ba.h`, `b7.y7`) in patch bytecode — resolve via Morphe `Fingerprint` filters and instruction/field introspection.
4. **Never use `floatOption` or option keys containing Morphe Desktop's `FILE`/`FOLDER` heuristics (`file`, `path`, `folder`, `icon`, `image`, `logo`, `banner`, `png`, `jpg`)** unless an actual file/folder picker is intended. Use `intOption` percentages for numeric sliders/values so CLI/JSON/Manager deserialization never hits `Float` vs `Double` mismatches.
5. **Verify every change** with:
   - `./gradlew clean buildAndroid --offline` (includes R8 extension minification + AnimalSniffer API 26 `checkAndroidApi`)
   - `morphe patch --exclusive -e "<Patch>" --validate` per patch
   - Combined `morphe patch --validate` (default + non-default options)
   - `--verify-with-sdk /Users/ido/Library/Android/sdk` confirming zero issues outside NeoFilm's pre-existing `com.revenuecat.purchases.amazon` / `com.amazon.device.iap` stubs
   - `apksigner verify`, `aapt2 dump permissions` diff, and targeted `jadx` decompile check.
6. **Always distinguish static/build verification from physical Galaxy A35 runtime testing.**
