# Project Status — FilmCraft NeoFilm Patches

- **Last updated** 2026-11-28
- **Integration branch** `dev`
- **Development version** `1.3.0` (unreleased)
- **Development bundle** `patches/build/libs/patches-1.3.0.mpp`
- **Latest delivered version** `1.1.0` in `delivery-v1.1.0/`

---

## v1.3.0 beta preparation

The user confirmed the 50% Analog default and reset on the Galaxy A35 5G with NeoFilm 1.6.5. On the build 53 branch, the uploaded Play-signed XAPK matched the original analysis and all eight ordinary patches applied individually and together. Restoring the Free-only hooks from `0ef7b89` resolved the Darkroom matcher failure reproduced at PR #10. The user reported a Google Play licensing prompt at launch on the Morphe-patched build 53 candidate. Launch, feature behavior and purchase entitlements remain pending on that installation workflow. [Compatibility investigation](docs/COMPATIBILITY.md)

## Summary of Completed Work

| Milestone | Status | Notes |
|---|---|---|
| Apple Silicon dev environment & offline Maven build | **Complete** | JDK 21, Android SDK 36, JADX 1.5.7, Apktool 3.0.3, Morphe CLI v2.3.0; `./gradlew clean buildAndroid checkAndroidApi --offline --no-daemon` passes AnimalSniffer API 26 cleanly. |
| Dual-Agent Cloud Handoff (ChatGPT Codex Cloud + Antigravity Mac) | **Ready for GitHub Push** | Added `scripts/codex-cloud-setup.sh`, `docs/HOOK_MAP.md`, `docs/CODEX_CLOUD_HANDOFF.md`, `.github/workflows/ci.yml`, tracked secret-free `gradle.properties`, disabled auto-release on push, and updated `AGENTS.md` for dual-agent sync. |
| **v1.1.0** `FilmCraft settings` patch + `FilmCraftSettingsDialog` | **Complete & Static-Verified** | Dedicated native **FILMCRAFT** card at top of `NeoFilm → Settings` launching dark charcoal & amber modal with all 7 categories, live filename preview, placeholder chips, album validator, haptic preview, hardware diagnostics actions, conditional hiding of unapplied patches, and safe Reset FilmCraft Settings. |
| **v1.1.0** `Free-only mode` optional patch + `FreeOnlyModeHook` | **Complete & Post-Fix Verified (`3445ea8`)** | 8 independently configurable options (enabled by default for non-Pro users) across Camera, Film Selector, Recipe Lab, Darkroom, Studio, and Settings. Post-device fixes applied: fixed `ca/g0` ART `VerifyError` when opening Settings, collapsed the empty Camera top-bar `"proSlotAnimation"` square + divider beside Settings gear (`b7/s6.c`), and fixed `u9/u` `v41` register spill in Film Selector drawer. |
| **v1.1.0** Live runtime prefs upgrade for all 5 v1.0.0 patches | **Complete & Static-Verified** | `Customize camera feedback`, `Custom export filenames`, `Remember camera preferences`, `Camera hardware info`, and `Analog imperfections` all read live settings from extended `NeoFilmPrefs` using Morphe patch options as initial defaults only. |
| **v1.1.0** Static, solo, combined, subset, SDK & 30-class JADX verification | **Complete** | All solo/combined/custom/subset `--validate` builds, `--verify-with-sdk` (**0** non-Amazon issues), `apksigner` v2 verify, `aapt2` permissions diff (**0** diff lines), and full 30-class JADX `Type inference failed` audit passed. |
| **v1.1.0** Private Google Drive delivery | **Complete & Updated** | Updated in place inside private Drive folder `FilmCraft Custom Patches v1.1.0` (`patches-1.1.0.mpp` SHA-256 `0a5fd0b9472cf0d60e68b66559c0765d36467fb4215fa005c39fa22c7ee78cc0`). |
| **v1.1.0** Initial physical runtime test (Galaxy A35 5G) | **Historical** | Initial v1.1.0 test caught the Settings `ca/g0` crash and empty Pro square, both fixed in `3445ea8`. The current PR #7 device result is recorded below. |

## v1.2.0 PairIP Integration (Unreleased)

- The project owner confirmed NeoFilm rights-holder authorization to modify the PairIP license and integrity checks for `1.6.5` and share the patch in this private repository.
- Each of the seven NeoFilm feature patches declares Doom's adapted compatibility patch as a required dependency. All eight patch entries target `com.zerodev.neofilm` `1.6.5` (version code `52`). The bundle uses the existing FilmCraft extension and Gradle configuration.
- **Cloud build — Passed.** The rebuilt `1.2.0` bundle advertises the FilmCraft GitHub repository in its `Source` metadata. The patch code and embedded extension match the pre-correction bundle byte for byte.
- **Independent Mac mini QA — 9 passed, 0 failed, 3 skipped.** Antigravity verified local compilation, API 26, `.mpp` integrity, the compiled extension in JADX, feature and option parity, and subscription code at PR #7 commit `213f8b6`. [Testing report](docs/TESTING.md)
- **Earlier physical-device testing — Passed.** All seven runtime checks passed on the Galaxy A35 5G (Android 17 / One UI 9) before the version bump. NeoFilm data and preferences survived uninstallation and reinstallation in that test. The mechanism is unverified. [Testing report](docs/TESTING.md)
- **Outstanding for v1.2.0** APK-level verification, functional PairIP review, and final runtime testing. [Mac mini validation checklist](docs/PAIRIP_VALIDATION.md)

---

## Real-World Non-Root Findings (Galaxy A35 5G)

- **Google Play PairIP (released v1.1.0):** The Galaxy A35 5G showed a persistent "Get this app from Google Play" prompt when testing a re-signed non-root APK built with the delivered FilmCraft v1.1.0 bundle alone. The project owner reported a successful Morphe Manager test with the separate Doom patch enabled. That test predates the integration.
- **Play Billing / VIP Purchases on Re-Signed APKs:** Because a non-root patched APK uses a different signing key than Google Play, existing VIP/Pro purchases do not transfer and new purchases / `Restore Purchases` do not work via Play Billing. This makes **Free-only mode** + original FilmCraft-native features the core usability path on non-root patched installs.

---

## FilmCraft Color Lab (Unreleased)

- PR #8 now targets both native film pickers, with a dedicated FilmCraft mood, five original stock cards and native LUT rendering. Settings and saved recipes use the same controls. [User guide](docs/USER_GUIDE.md#filmcraft-color-lab)
- Antigravity confirmed the enum, resource lookup, neutral baseline and CPU/GPU cube layout in stock 1.6.5. The offline build, API 26 check, bundle inspection and repeatable host fixtures passed. Mac patch application, patched-APK audit, device synchronization, preview fidelity and performance remain pending. [Validation checklist](docs/TESTING.md#filmcraft-color-lab-unreleased)

## Future Roadmap Candidates

- Optional **Free-only mode** toggle to hide the non-functional **Restore Purchases** row on re-signed non-root builds.
- **Custom film recipe backup / export / import** (so users do not lose custom recipes when reinstalling re-signed APKs).
- **Film recipe randomizer (with 1-tap Undo)** inside Recipe Lab (`x9.n`).
- **Support for future NeoFilm versions** once updates beyond `1.6.5` are released.
