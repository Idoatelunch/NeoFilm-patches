# Project Status — FilmCraft Custom Patches for NeoFilm

Last updated: 2026-11-25

## Completed

1. **Development environment (Mac mini M1, macOS 27.2, ARM64)**
   - Verified preinstalled `git` 2.54.0 and Apple Command Line Tools.
   - Installed Apple Silicon native user-space toolchain under `/Users/ido/Developer/tools` and `/Users/ido/Library/Android/sdk` (no admin password or system modifications required):
     - Eclipse Temurin JDK 21.0.13.1 LTS (`arm64`)
     - GitHub CLI `v2.105.0` (`arm64`)
     - Node.js `v26.13.1` LTS (`arm64`)
     - JADX `1.5.7`
     - Apktool `3.0.3`
     - Morphe Desktop / CLI `v2.3.0`
     - Android SDK `cmdline-tools;latest` (`arm64`), `platform-tools` (`adb` 37.0.3), `build-tools;36.1.0` (`apksigner`, `aapt2`, `zipalign`), `platforms;android-36`
   - Verified execution of every installed tool.
   - Cloned official Morphe documentation and reference repos to `/Users/ido/Developer/tools/refs/`.
   - Note: Homebrew (`/opt/homebrew`) is not installed because creating `/opt/homebrew` requires `sudo` administrator authentication; all required tools are operational without it.

2. **Project initialization (`~/Developer/neofilm-patches/`)**
   - Initialized from `MorpheApp/morphe-patches-template` (`app.morphe.patches` 2.1.2, `morphe-patcher` 2.5.0, Gradle 9.9.1).
   - Preserved `LICENSE` (GPLv3) and `NOTICE` (Morphe section 7c attribution and naming rules).
   - Configured independent branding (`FilmCraft Custom Patches`, `dev.filmcraft.patches`).
   - Created independent Git repository with `main` and `dev` branches and `.gitignore` rules for `work/`, `delivery/`, `*.apk`, `*.xapk`, `*.mpp`, and keystores.
   - Kept template `ExamplePatch` temporarily so the first Gradle build can validate the template toolchain before removing it.

3. **Preliminary NeoFilm source lookup**
   - Confirmed package name: `com.zerodev.neofilm` (NeoFilm — Vintage Film Camera by ZERO dev; free on Google Play with optional NeoFilm Pro IAP).
   - Verified via real Google Chrome (158.0.8127.88) that `com.zerodev.neofilm` is **not** hosted on APKMirror ("No results found matching your query") or Uptodown.
   - APKPure (`https://apkpure.com/neofilm-vintage-film-camera/com.zerodev.neofilm/download`) presented a Cloudflare interactive verification page in Chrome; automated bypass is intentionally not attempted. User will export the unmodified APKs from Google Play on their Galaxy A35.

## Current Blockers (User Action Needed)

1. **GitHub Packages authentication (`read:packages`)**
   - Gradle 9.9.1 downloaded and launched cleanly on JDK 21, then failed to resolve `app.morphe.patches:2.1.2` from `https://maven.pkg.github.com/MorpheApp/registry` because GitHub Packages requires authentication even for public packages.
   - Needed: GitHub username + minimal Personal Access Token (`read:packages` scope only) written to `~/.gradle/gradle.properties` (or `gh auth login --scopes read:packages`).

2. **Unmodified NeoFilm APK / XAPK**
   - Automated CLI download is blocked by Cloudflare 403 on APKPure and the app is not listed on APKMirror or Uptodown.
   - Needed: An unmodified `com.zerodev.neofilm` APK / XAPK / APKS file placed in `~/Developer/neofilm-patches/work/apk/` (or downloaded via browser / extracted from the Galaxy A35).

## Next Steps

1. Verify `./gradlew buildAndroid` succeeds on the template once GitHub Packages credentials are configured, then remove `ExamplePatch`.
2. Verify SHA-256 hash, signing certificate, manifest, architecture, splits, and native libraries of the supplied NeoFilm APK.
3. Decompile with JADX and Apktool into `work/decompiled/` and complete `docs/APK_ANALYSIS.md`.
4. Implement initial workflow-validation patch + top 3–5 achievable generic & creative patches.
5. Build `.mpp` bundle, test individual and combined patching with `morphe patch --validate --verify-with-sdk`, and verify APK signing with `apksigner`.
6. Assemble `delivery/` package, checksums, `docs/INSTALLATION.md`, and `docs/TESTING.md`.
