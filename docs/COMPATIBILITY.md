# NeoFilm compatibility

| Package | Version | Build | Status |
|---|---|---|---|
| com.zerodev.neofilm | 1.6.5 | 52 | Supported target. The user verified the final 50% Analog default and reset on the Galaxy A35 5G. |
| com.zerodev.neofilm | 1.6.6 | 53 | All eight feature patches applied to the original XAPK. The tester reported a Google Play licensing prompt at the Morphe-patched launch. |

The weekly **NeoFilm compatibility watch** runs the photography host tests on dev and compares the US Google Play listing with the reviewed target. A version difference or unreadable listing flags the run for review. The scheduled workflow must exist on the default branch. Regional staged rollouts can differ. Reviewers can also run the workflow manually.

## Antigravity handoff

1. Record the original package, version name/code, signing certificate, split list and hashes for each build.
2. Compare the ordinary patches on the originals. Record candidate counts, resolved descriptors, register layouts and before/after instruction windows. Include the three pre-border Analog sites, shutter/haptic calls, Compose Settings and mood chips, stock/catalog constructors, Camera and Darkroom callbacks and CPU/GPU LUT layout.
3. Identify the exact decision and display sites for optional upgrade reminders. Supply the per-version dismissal/repeat semantics and positive evidence distinguishing mandatory, security and minimum-supported-version flows. The existing Rate/Update Settings links do not establish an optional reminder hook.
4. Test 1.6.5 for regressions and inspect 1.6.6 ordinary hooks individually with local tooling. Capture missing, ambiguous and changed matches. Audit patched classes and verify renders, settings, restart, notifications, exports and both selectors on a device. Keep licensing and integrity code outside this investigation.
5. Submit the results for human review. Publishing a new compatibility entry requires a separate reviewed change. A store listing, host test or successful compilation alone cannot establish APK support.

## Testing the build 53 candidate

For offline patch verification, use the **FilmCraft Custom Patches (NeoFilm 1.6.6 Testing)** patch source with the original Play-signed build 53 XAPK. Locally, use `./gradlew clean buildAndroid checkAndroidApi -PneoFilmCandidate=true --offline --no-daemon` for build 53 and omit the property for build 52. Preserve each output before the next build.

PR #7 records rights-holder authorization for the PairIP compatibility change on NeoFilm 1.6.5 and for sharing it in the private repository. The dependency has a build 52 compatibility declaration and execution guard. The build 53 artifact excludes that patch and its dependency. Its Free-only observer reads the Pro status emitted by NeoFilm and leaves the emitted value intact. Runtime acceptance requires a test installation where the normal licensing and entitlement checks succeed. [PR #7](https://github.com/Idoatelunch/NeoFilm-patches/pull/7)

### Morphe launch on the Galaxy A35

The project owner confirmed authorization to test build 53 and reported a Google Play licensing prompt when launching the PR #11 candidate installed by Morphe. The exact dialog text and startup logs are pending. Google Play documents an installer check that can display this prompt, and Morphe signs its output with the user's keystore. The device result is needed to diagnose which check stopped launch. [Google Play installer check](https://support.google.com/googleplay/android-developer/answer/15621622) · [Morphe patching process](https://github.com/MorpheApp/morphe-manager/blob/main/docs/patching-process.md)

Acceptance applies to the APK that Morphe patches, signs and installs. If a stock Play installation is available for comparison, record its launch result on the same Play account. Capture the full prompt, device OS, Morphe version and installer, candidate commit, and APK signing certificate fingerprint. An authorization arrangement must support the Morphe-signed artifact through NeoFilm’s normal launch checks. No such arrangement is currently confirmed for build 53.

Keep PR #11 in draft until the Morphe installation opens to the camera, reopens after a force-stop, exercises all eight FilmCraft features and preserves legitimate purchase entitlements.

### Changes required for build 53

The build 53 bitmap exporter calls a shared MediaStore album builder and a separate JPEG encoder. The candidate targets those calls and the new RAW and Studio file-copy entry points. The build 52 export path still uses the original staging fingerprint. The candidate also adds build 53 target reporting and carries PR #10’s opt-in per-version reminder.

The verified Free-only, Camera preferences, Color Lab, Settings layout, Camera feedback, Camera hardware and three Analog render fingerprints still match build 53. PR #10's Darkroom Free-only matcher collected multiple lambda captures for one menu and aborted at `single()`. The restored menu anchors select the Import LUT block. Both the solo patch and the full set now apply to the uploaded XAPK. The haptic hook replaces the delegated helper body so the obsolete exception regions are removed. [Original APK comparison](../NEOFILM_1_6_6_COMPATIBILITY.md)

### Antigravity acceptance checklist

1. Compare signer, version, split hashes and permissions against the original report. Apply each ordinary patch alone and combined to both originals with Morphe validation. Record match counts and reject ambiguous targets. Check the supported bundle separately with its normal dependencies.
2. Audit DEX with JADX and SDK verifier. Compare warnings with each untouched APK. In the bitmap exporter verify one filename rewrite and one quality substitution before the stock encoder. On build 52 verify the inline album. On build 53 verify the shared ContentValues album and one stem transformation at each file-copy entry.
3. Capture JPEG and RAW, export from Darkroom, Studio single/batch and Collage. Test a template containing source, timestamp and sequence. Inspect MediaStore names, MIME, album, single extensions and sequence increments. Compare source and copied RAW/pre-rendered JPEG payload hashes. Check EXIF, orientation and GPS where enabled. Verify quality changes only on bitmap encoding.
4. With the reminder switch off, test stock 24-hour repeat. Turn it on, dismiss a scraped version, advance the clock beyond 24 hours and resume. Test a different dismiss key, forced/manual check and Settings update status. Confirm Play Core immediate-only, in-progress and downloaded completion flows. Record flexible-update behavior separately.
5. On hardware exercise Camera and both Darkroom layouts, Free-only and native Color Lab together, live intensity, new GPU renderer, Analog before borders, settings migration and the 50% default/reset. Verify Camera preferences and feedback. Record APK hashes, device/OS, options and commit. Promotion needs a separate review after local and physical results.
