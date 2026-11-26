# AGENTS.md — FilmCraft NeoFilm Patches Continuity Guide

> **Dual-Agent Repository:** This repo is actively developed across **two environments**:
> 1. **ChatGPT Codex Cloud (Linux container, no local APK)** — reads this file automatically. Focus on Kotlin/Java extension & patch code, docs, and Gradle compilation/API 26 checks; open PRs targeting `dev`.
> 2. **Antigravity on Mac mini M1 (ARM64, local APK & analysis tools)** — handles NeoFilm `1.6.5` APK/Smali reverse engineering (`work/apk/`, `work/decompiled/`), Morphe CLI patching & validation, 30-class JADX `VerifyError` audits, `delivery-v*/` staging, and private Google Drive delivery.

---

## 1. Project Overview

- **Target App:** NeoFilm — Vintage Film Camera (`com.zerodev.neofilm` v`1.6.5`, `versionCode` `52`, Play-signed `.xapk`)
- **Active Integration Branch:** `dev` (do **not** make repo public or publish releases without explicit user approval)
- **Current Version:** `1.1.0` (`gradle.properties`, tracked without secrets)
- **Namespaces / Branding:** `FilmCraft Custom Patches`, Gradle group `dev.filmcraft.patches`, Android extension namespace `dev.filmcraft.extension`, extension archive `extensions/neofilm.mpe`.
- **Key Docs to Read First:** `PROJECT_STATUS.md`, `docs/HOOK_MAP.md`, `docs/TESTING.md`, `docs/USER_GUIDE.md`, and `docs/CODEX_CLOUD_HANDOFF.md`.

---

## 2. Environment Commands

### ChatGPT Codex Cloud (Linux)
- **Setup phase (internet enabled):** `bash scripts/codex-cloud-setup.sh`
- **Offline build & API 26 verification (run after every code change):**
  ```bash
  ./gradlew buildAndroid checkAndroidApi --offline --no-daemon
  ```
- **Limitations in Cloud:** The proprietary NeoFilm `.xapk` and `work/decompiled/` are intentionally excluded from Git. Consult `docs/HOOK_MAP.md` and `docs/APK_ANALYSIS.md` for verified NeoFilm `1.6.5` hook points, and clearly state in your PR/reply that on-APK Morphe patching + JADX verification must still be run on the Mac mini before device testing.

### Local Mac mini M1 (Antigravity)
- **Repo Path:** `/Users/ido/Developer/neofilm-patches/`
- **Toolchain (`/Users/ido/Developer/tools/env.sh`):**
  - JDK 21: `/Users/ido/Developer/tools/jdk-21/Contents/Home`
  - Android SDK: `/Users/ido/Library/Android/sdk` (`platforms;android-36`, `build-tools;36.1.0`)
  - Analysis: `/Users/ido/Developer/tools/bin/jadx` (1.5.7), `/Users/ido/Developer/tools/bin/apktool` (3.0.3)
  - Patching: `/Users/ido/Developer/tools/bin/morphe` (Desktop CLI v2.3.0)
  - Local Maven: `morphe-patches-gradle-plugin:2.1.2` and `morphe-patcher:2.5.0` installed in `~/.m2/repository` (`mavenLocal()` ahead of `GitHubPackages` in `settings.gradle.kts`).
- **Full Mac Verification Pipeline (run before every delivery):**
  1. `JAVA_HOME=/Users/ido/Developer/tools/jdk-21/Contents/Home ./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon`
  2. `/Users/ido/Developer/tools/bin/morphe list-patches --patches patches/build/libs/patches-<ver>.mpp -d -p -v -o -i`
  3. Solo `--exclusive -e "<Patch>" --validate` for every patch, plus combined default, custom non-default options, and partial subset builds
  4. `--verify-with-sdk /Users/ido/Library/Android/sdk` (confirm **0** non-Amazon issues)
  5. `apksigner verify --verbose` + `aapt2 dump permissions` diff (0 lines)
  6. Targeted `jadx` audit of every modified class checking specifically for **zero new `Type inference failed` or `JADX ERROR` warnings** (catches ART `VerifyError` bugs before device install).

---

## 3. Dual-Agent Git & Sync Rules

1. **Always integrate through `dev`.** Never force-push `dev` or `main`.
2. **Codex Cloud:** Work on a clean task branch (`codex/<topic>`) branched from latest `dev` and open a PR into `dev`.
3. **Antigravity (Mac):** Before starting new edits when a remote is configured, run `git fetch origin && git status` and pull/merge latest `dev` first. Push `dev` after local verification when the user approves syncing back to GitHub.
4. **Never commit secrets or binaries:** Never put `gpr.user`/`gpr.key` into tracked `gradle.properties`. Never commit `*.apk`, `*.xapk`, `*.mpp`, keystores, `work/`, `delivery/`, or `delivery-*/`. Never overwrite previous delivery folders (`delivery/` = v1.0.0, `delivery-v1.1.0/` = v1.1.0).
5. **Keep `PROJECT_STATUS.md` and `CHANGELOG.md` updated** concisely when landing user-visible changes.

---

## 4. Hard Safety & Engineering Rules

1. **Never bypass paywalls, unlock `NeoFilm Pro` / VIP features for free, alter RevenueCat/Play Billing entitlements, or modify Google Play PairIP (`com.pairip.*`).** Free-only mode must only declutter unavailable Pro UI while passively observing read-only `isProUser` status.
2. **Keep third-party patches strictly separate.** Do not copy or bundle Doom's or any other third-party patches into FilmCraft.
3. **Never hardcode obfuscated R8 names** (`y9/i0`, `ca/g0`, `b7/s6`, `pa/a`, `ba/h`, etc.) in Kotlin patches — resolve dynamically via Morphe `Fingerprint` filters and instruction/field introspection.
4. **Never use `floatOption`** or option keys containing Morphe Desktop's `FILE`/`FOLDER` heuristics (`file`, `path`, `folder`, `icon`, `image`, `logo`, `banner`, `png`, `jpg`) unless an actual file/folder picker is intended. Use `intOption` percentages instead.
5. **Bytecode Safety Rules (Lessons Learned from v1.1.0):**
   - Never search backward for `SGET_OBJECT` to find a method's return inside a `packed-switch` lambda — always target the case's own `RETURN_OBJECT` (or verify `SGET_OBJECT` directly precedes `RETURN_OBJECT`) to avoid ART `VerifyError`.
   - When skipping a Compose block that spills/restores high registers (`>= 40`), track `readBeforeWrite` so you never overwrite a register that already held its value prior to the skipped block (e.g., `u9/u` `v41`).
   - Use `addInstructionsAtControlFlowLabel` whenever injecting at a branch merge point (e.g., `UserSubscriptionRepositoryImpl` `Boolean.valueOf(Z)` or `y9/i0` `:goto_10`).
   - Morphe Patcher 2.5 `execute { ... }` uses top-level `mutableClassDefBy(...)`, not `BytecodePatchContext` receiver functions.
6. **Runtime Settings Architecture:**
   - Morphe patch-time options bake into `FilmCraftConfig.default*()`, and each applied patch overrides `FilmCraftConfig.is*PatchInstalled() = true`.
   - `NeoFilmPrefs` (`filmcraft_neofilm_prefs`) reads persisted user keys first and falls back to `FilmCraftConfig` defaults so user edits persist across restarts and are never overwritten on launch.
   - `FilmCraftSettingsDialog` automatically hides sections whose `is*PatchInstalled()` is `false`.
   - `settingsActionDispatcherPatch` centralizes `ba.h` sentinel routing (`98` = FilmCraft Settings, `99` = Camera Hardware Info).
7. **Honest Verification Reporting:** Always distinguish **Gradle/compile checks (Cloud)**, **APK/JADX static verification (Mac)**, and **physical Samsung Galaxy A35 5G (Android 17 / One UI 9) runtime testing**.
