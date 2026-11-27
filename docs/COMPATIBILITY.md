# NeoFilm compatibility

| Package | Version | Build | Status |
|---|---|---|---|
| com.zerodev.neofilm | 1.6.5 | 52 | Supported target. User-reported Galaxy A35 5G pass for tested v1.3.0 features. Final 50% default awaits device validation. |
| com.zerodev.neofilm | 1.6.6 | 53 | Testing candidate, original APK inspected |

The weekly **NeoFilm compatibility watch** runs the photography host tests on dev and compares the US Google Play listing with the reviewed target. A version difference or unreadable listing flags the run for review. The scheduled workflow must exist on the default branch. Regional staged rollouts can differ. Reviewers can also run the workflow manually.

## Antigravity handoff

1. Record the original package, version name/code, signing certificate, split list and hashes for each build.
2. Compare the ordinary patches on the originals. Record candidate counts, resolved descriptors, register layouts and before/after instruction windows. Include the three pre-border Analog sites, shutter/haptic calls, Compose Settings and mood chips, stock/catalog constructors, Camera and Darkroom callbacks and CPU/GPU LUT layout.
3. Identify the exact decision and display sites for optional upgrade reminders. Supply the per-version dismissal/repeat semantics and positive evidence distinguishing mandatory, security and minimum-supported-version flows. The existing Rate/Update Settings links do not establish an optional reminder hook.
4. Test 1.6.5 for regressions and inspect 1.6.6 ordinary hooks individually with local tooling. Capture missing, ambiguous and changed matches. Audit patched classes and verify renders, settings, restart, notifications, exports and both selectors on a device. Keep licensing and integrity code outside this investigation.
5. Submit the results for human review. Publishing a new compatibility entry requires a separate reviewed change. A store listing, host test or successful compilation alone cannot establish APK support.

## Testing the build 53 candidate

Use the CI artifact **filmcraft-1.6.6-testing-candidate** for signed build 53. Its eight ordinary features use the testing target and omit the licensing patch and dependency. The standard **filmcraft-patches-mpp** artifact retains the complete build 52 configuration. Locally, use `./gradlew clean buildAndroid checkAndroidApi -PneoFilmCandidate=true --offline --no-daemon` for build 53 and omit the property for build 52. Preserve each output before the next build.

### Antigravity acceptance checklist

1. Compare signer, version, split hashes and permissions against the original report. Apply each ordinary patch alone and combined to both originals with Morphe validation. Record match counts and reject ambiguous targets. Check the supported bundle separately with its normal dependencies.
2. Audit DEX with JADX and SDK verifier. Compare warnings with each untouched APK. In the bitmap exporter verify one filename rewrite and one quality substitution before the stock encoder. On build 52 verify the inline album. On build 53 verify the shared ContentValues album and one stem transformation at each file-copy entry.
3. Capture JPEG and RAW, export from Darkroom, Studio single/batch and Collage. Test a template containing source, timestamp and sequence. Inspect MediaStore names, MIME, album, single extensions and sequence increments. Compare source and copied RAW/pre-rendered JPEG payload hashes. Check EXIF, orientation and GPS where enabled. Verify quality changes only on bitmap encoding.
4. With the reminder switch off, test stock 24-hour repeat. Turn it on, dismiss a scraped version, advance the clock beyond 24 hours and resume. Test a different dismiss key, forced/manual check and Settings update status. Confirm Play Core immediate-only, in-progress and downloaded completion flows. Record flexible-update behavior separately.
5. On hardware exercise Camera and both Darkroom layouts, Free-only and native Color Lab together, live intensity, new GPU renderer, Analog before borders, settings migration and the 50% default/reset. Verify Camera preferences and feedback. Record APK hashes, device/OS, options and commit. Promotion needs a separate review after local and physical results.
