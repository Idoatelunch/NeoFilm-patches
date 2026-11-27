# NeoFilm PairIP validation on the Mac mini

Use the exact PR commit and the authorized, unmodified Play-signed NeoFilm `1.6.5` XAPK (`com.zerodev.neofilm`, version code `52`, `arm64-v8a` and `xxhdpi`). Record the commit, input and output SHA-256 hashes, Mac CLI version, Manager version, and device OS. Keep the XAPK, generated APKs, logs, diffs, and decompiled output in ignored `work/` directories. The unreleased artifact is `patches-1.2.0.mpp`.

Antigravity completed independent bundle and code QA at `213f8b6` with 9 passed, 0 failed, and 3 skipped. APK-level verification, functional PairIP review, and final v1.2.0 runtime testing remain outstanding. [Testing report](TESTING.md)

## 1. Build and inspect the bundle

- [ ] Fetch `origin`, check out the PR head, confirm the working tree is clean, and load the Mac toolchain. Run the offline build and record the artifact hash.

  ```bash
  cd /Users/ido/Developer/neofilm-patches
  source /Users/ido/Developer/tools/env.sh
  ./gradlew buildAndroid checkAndroidApi --offline --no-daemon
  MPP=patches/build/libs/patches-1.2.0.mpp
  shasum -a 256 "$MPP"
  unzip -t "$MPP"
  unzip -Z1 "$MPP" | grep -E '^classes[0-9]*\.dex$|^extensions/neofilm\.mpe$'
  morphe list-patches --patches "$MPP" -d -p -v -o -i
  ```

- [ ] Confirm the bundle has eight entries. The seven existing features keep their defaults and all 23 patch options. `Disable PairIP license check` has no options and defaults off for standalone selection. Each feature requires it, including `Free-only mode`, `FilmCraft settings`, and `Camera hardware info`. All entries show the same NeoFilm package and version scope. Confirm the `.mpp` embeds `extensions/neofilm.mpe` once.
- [ ] In Morphe Manager, start a session with only this local bundle enabled. Check that the app and version match and that selecting one feature brings in PairIP automatically. Check version filtering with an available authorized mismatched app version or package if one is available.

## 2. Patch the XAPK and audit the APKs

- [ ] Use the CLI with the new `.mpp` as the only source. Build the compatibility patch alone as a control, then run a solo build for each feature. Select only the named feature for each solo run. Check the log for one execution of the compatibility dependency and no unexpected warnings or errors. Use the same XAPK for all builds.

  ```bash
  XAPK=work/apk/NeoFilm_-_Vintage_Film_Camera_1.6.5_APKPure.xapk
  OUT=work/pairip-validation
  mkdir -p "$OUT"
  shasum -a 256 "$XAPK"

  morphe patch --patches "$MPP" --exclusive -e 'Disable PairIP license check' \
    --validate --out "$OUT/pairip-only.apk" "$XAPK"
  morphe patch --patches "$MPP" --exclusive -e 'FilmCraft settings' \
    --validate --out "$OUT/settings-only.apk" "$XAPK"
  morphe patch --patches "$MPP" --validate \
    --verify-with-sdk /Users/ido/Library/Android/sdk --out "$OUT/all-defaults.apk" "$XAPK"
  ```

- [ ] Repeat the Settings-only command for `Free-only mode`, `Customize camera feedback`, `Custom export filenames`, `Remember camera preferences`, `Camera hardware info`, and `Analog imperfections`, with distinct output filenames.
- [ ] Build all seven with non-default options and build a three-feature subset with `FilmCraft settings`, `Customize camera feedback`, and `Analog imperfections`. Use the local CLI help for its `-O` syntax. Confirm how each value is recorded in `FilmCraftConfig.default*()` and how the subset controls installed flags and category visibility. Run `--verify-with-sdk /Users/ido/Library/Android/sdk` on all default, custom, and subset outputs. Require zero new SDK/class-hierarchy errors beyond the optional Amazon stubs recorded for v1.1.0.
- [ ] Run `apksigner verify --verbose --print-certs` on each output. Compare `aapt2 dump badging`, `aapt2 dump permissions`, and the decoded manifest against the stock merged input. Confirm package/version, min/target SDK, Application class, manifest permissions, and component declarations. Account for split-merge differences using the same stock input.
- [ ] Use JADX and Smali to review every touched PairIP class and the existing FilmCraft hook set documented in the project. Require zero new `Type inference failed`, `JADX ERROR`, invalid try-range, register, or method-reference errors. Check the license-init state field resolves, the static repeated-check flag is disabled after initialization, and NeoFilm's `onCreate` still initializes `NeoFilmPrefs`. [Hook map](HOOK_MAP.md) · [v1.1.0 testing report](TESTING.md)
- [ ] Compare with a local build made using the exact Doom bundle and FilmCraft options from the known-good two-source session. Inspect any non-PairIP callers of `VMRunner.invoke` in the stock APK. The integrated patch preserves those method bodies, so check how any retained caller handles the patched VM runner return. Compare RevenueCat, Play Billing, and subscription method bodies against stock. The existing `Free-only mode` adds a passive `isProUser` observer when selected.

## 3. Final v1.2.0 runtime verification on the Galaxy A35

The earlier PR #7 physical-device pass covered the build before the version bump. Run these checks on the final v1.2.0 bundle.

- [ ] Back up custom recipes and unexported photos first. Patch the authorized XAPK in Morphe Manager using only the verified PR `.mpp`. Test a fresh install and, if available, an update signed with the same Manager keystore. Record the signer used for each run.
- [ ] Cold-launch after fresh install. Complete onboarding and enter the camera. Repeat after force-stop, after background/foreground, and with the network disconnected and reconnected. Leave the app running long enough to cover the repeated-check interval observed in local analysis. Look for a persistent Google Play prompt, process exit, or startup crash. Compare with the already working two-source build and retain relevant Logcat excerpts for any discrepancy.
- [ ] Open FilmCraft Settings and verify custom defaults, live edits, persistence across force-stop and same-key updates, category visibility on the subset, and FilmCraft reset without losing recipes, exported media, or the export sequence. Exercise shutter sound and haptics, camera zoom/flash restoration, hardware report, and the Camera, Darkroom, and Studio export paths. Check analog effects across the three render paths and Free-only decluttering in the affected screens. [Feature verification steps](USER_GUIDE.md)
- [ ] On a non-Pro account, verify VIP/Pro features stay gated with Free-only mode both on and off. Confirm **Restore Purchases** remains visible and the app never reports a successful entitlement without a legitimate purchase. Record the re-signed build's billing behavior without making a purchase. If a legitimately entitled test account and usable stock baseline are available, compare the passive entitlement observer and record any signing-related difference.
- [ ] Record the Mac static and device results independently on the private PR. Keep the review pending if the single-bundle build diverges from the working control or if any remaining VM caller, verification error, or entitlement behavior is unresolved. Keep `LICENSE`, `NOTICE`, and the exact corresponding source accessible to authorized recipients of any candidate bundle. The private PR is the delivery for this integration.
