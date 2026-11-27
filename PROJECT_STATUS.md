# Project Status — FilmCraft NeoFilm Patches

- **Last updated** 2026-11-27
- **Integration branch** `dev`
- **Development version** `1.2.0` (unreleased)
- **Development bundle** `patches/build/libs/patches-1.2.0.mpp`
- **Latest delivered version** `1.1.0` in `delivery-v1.1.0/`

---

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
- **Cloud build — Passed.** `./gradlew buildAndroid checkAndroidApi --offline --no-daemon` passed for the original integration and the `1.2.0` build. Inspection of the original integration confirmed the seven dependencies and 23 existing options. The `1.2.0` bundle uses the same patch DEX and reports the new version in its manifest and embedded runtime.
- **Physical device — Passed.** The project owner reported all seven runtime checks passed for PR #7 on the Galaxy A35 5G (Android 17 / One UI 9) before the version bump. Existing NeoFilm data and preferences survived uninstallation and reinstallation on that device. The mechanism is unverified. [Testing report](docs/TESTING.md)
- **Mac mini static verification — Pending.** Antigravity still needs to patch the authorized stock XAPK and verify the resulting APK with the SDK, APK signature and manifest checks, and the JADX/Smali audit. [Mac mini validation checklist](docs/PAIRIP_VALIDATION.md)

---

## Real-World Non-Root Findings (Galaxy A35 5G)

- **Google Play PairIP (released v1.1.0):** The Galaxy A35 5G showed a persistent "Get this app from Google Play" prompt when testing a re-signed non-root APK built with the delivered FilmCraft v1.1.0 bundle alone. The project owner reported a successful Morphe Manager test with the separate Doom patch enabled. That test predates the integration.
- **Play Billing / VIP Purchases on Re-Signed APKs:** Because a non-root patched APK uses a different signing key than Google Play, existing VIP/Pro purchases do not transfer and new purchases / `Restore Purchases` do not work via Play Billing. This makes **Free-only mode** + original FilmCraft-native features the core usability path on non-root patched installs.

---

## Future Roadmap Candidates

- Optional **Free-only mode** toggle to hide the non-functional **Restore Purchases** row on re-signed non-root builds.
- **Custom film recipe backup / export / import** (so users do not lose custom recipes when reinstalling re-signed APKs).
- **Film recipe randomizer (with 1-tap Undo)** inside Recipe Lab (`x9.n`).
- **Support for future NeoFilm versions** once updates beyond `1.6.5` are released.
