# AGENTS.md — Coding Agent Guide for `neofilm-patches`

This repository develops unofficial, reusable Android customization patches for **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm`) built on the Morphe Patcher framework (`app.morphe.patches` 2.1.2 / `morphe-patcher` 2.5.0).

## 1. Local Toolchain & Environment (Mac mini M1, ARM64)

All required development tools are installed in user-space without system-wide modifications (Apple Silicon native where applicable). Load them in any shell with:

```sh
source /Users/ido/Developer/tools/env.sh
```

Installed locations:
- **JDK 21 LTS (Temurin ARM64):** `/Users/ido/Developer/tools/jdk-21/Contents/Home`
- **Android SDK:** `/Users/ido/Library/Android/sdk`
  - `cmdline-tools/latest` (ARM64)
  - `platform-tools` (`adb` 37.0.3, universal arm64/x86_64)
  - `build-tools/36.1.0` (`apksigner`, `aapt2`, `zipalign`)
  - `platforms/android-36` (`compileSdk = 36`)
- **JADX 1.5.7:** `/Users/ido/Developer/tools/bin/jadx`
- **Apktool 3.0.3:** `/Users/ido/Developer/tools/bin/apktool`
- **Morphe Desktop / CLI 2.3.0:** `/Users/ido/Developer/tools/bin/morphe` (data root: `/Users/ido/Developer/tools/morphe/morphe-data`)
- **GitHub CLI 2.105.0 (ARM64):** `/Users/ido/Developer/tools/bin/gh`
- **Node.js 26.13.1 LTS (ARM64):** `/Users/ido/Developer/tools/bin/node` (`npm`, `npx`)
- **Local reference docs (read-only):** `/Users/ido/Developer/tools/refs/` (`morphe-documentation`, `morphe-patcher`, `morphe-desktop`, `morphe-patches-template`)

## 2. Morphe Dependencies (Local Maven & GitHub Packages)

`settings.gradle.kts` resolves `app.morphe.patches:2.1.2` and `app.morphe:morphe-patcher:2.5.0` from `mavenLocal()` first, falling back to `https://maven.pkg.github.com/MorpheApp/registry`.

On this Mac, the official upstream release tags `v2.1.2` (`morphe-patches-gradle-plugin`) and `v2.5.0` (`morphe-patcher`) have been built from `/Users/ido/Developer/tools/refs/` and published to `~/.m2/repository`, so `./gradlew buildAndroid --offline` works with zero GitHub authentication.

On CI or another machine without local Maven artifacts, configure `~/.gradle/gradle.properties` (mode `600`, never committed to the repo):

```properties
gpr.user=<GitHub username>
gpr.key=<Personal Access Token with read:packages scope only>
```

Or export `GITHUB_ACTOR` and `GITHUB_TOKEN` in the shell.

## 3. Build, Patch & Verification Commands

```sh
source /Users/ido/Developer/tools/env.sh
cd ~/Developer/neofilm-patches

# Compile patches + Android API check + .mpp bundle
./gradlew buildAndroid

# Inspect built patches and options
morphe list-patches --patches patches/build/libs/patches-*.mpp -d -p -v -o -i

# Apply patches with strict fingerprint uniqueness validation and SDK verification
morphe patch \
  --patches patches/build/libs/patches-*.mpp \
  --validate \
  --verify-with-sdk "$ANDROID_HOME" \
  --out work/apk/neofilm-patched.apk \
  --result-file work/apk/patch-result.json \
  work/apk/<original-neofilm-file>

# Verify APK signature
apksigner verify --verbose --print-certs work/apk/neofilm-patched.apk
```

## 4. Morphe Patcher 2.5.0 API Conventions

- Use the unified `patch(...)` DSL (not deprecated `bytecodePatch` / `resourcePatch`).
- Declare compatibility via `Compatibility(...)` and `AppTarget(...)` in `patches/src/main/kotlin/.../shared/Constants.kt`.
- Declare fingerprints as `object ...Fingerprint : Fingerprint(...)` using instruction filters (`string`, `methodCall`, `fieldAccess`, `literal`, `resourceLiteral`, `opcode`, `newInstance`) and `isStatic` rather than brittle access flags or obfuscated names.
- Always test with `morphe patch --validate` to guarantee single-method matches.
- Use `findFreeRegister` / `getFreeRegisterProvider` / `registersUsed` / `addPatchInterface` instead of hardcoded register assumptions.
- Put non-trivial runtime logic in Android extension Java/Kotlin classes under `extensions/` compiled into `.mpe` and merged via `extendWith(...)`.
- Preserve `LICENSE` (GPLv3) and `NOTICE` (section 7c branding requirements). Do not imply affiliation with ZERO dev (NeoFilm) or Morphe.

## 5. Non-Negotiable Engineering & Safety Boundaries

- **Never** bypass paid-feature entitlements (`NeoFilm Pro`), in-app purchase verification, Play Billing, licensing/DRM, privacy protections, or Android security controls.
- **Never** invent classes, methods, resources, or fingerprints — every target must be verified directly from the decompiled APK in `work/decompiled/`.
- **Never** commit APKs, XAPKs, decompiled proprietary code, keystores, `.mpp` binaries, or credentials. Keep all such files inside Git-ignored `work/` and `delivery/`.
- Use semantic commits on the `dev` branch (`feat:`, `fix:`, `chore:`). Do not manually edit release-generated metadata files (`patches-list.json`, `patches-bundle.json`, `CHANGELOG.md`).
- Clearly distinguish static/build/patch verification from physical-device runtime testing on Samsung Galaxy A35 5G (Android 17 / One UI 9).
