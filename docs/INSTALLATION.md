# FilmCraft v1.3.0 — Installation and data protection

**Release status:** Private release candidate for NeoFilm 1.6.5 (versionCode 52). No public release or update feed has been published. These notes describe prerequisites and acceptance criteria, not a public download or activation workflow.

## Before testing

- Confirm that the NeoFilm package is `com.zerodev.neofilm` and the version is 1.6.5 (52).
- Use an authorized test environment and the exact candidate under review. NeoFilm 1.6.6 and other versions are outside this release's scope.
- Export important photos, unfinished edits and recipes before changing installations. Do not assume that app-private data survives uninstall.
- Android requires the same signing identity for an in-place upgrade. A differently signed installation may require uninstalling the existing app; this can remove app data.
- Keep signing keys and credentials private. Never include them in a release or issue attachment.

## Acceptance checks

1. Record candidate identity, NeoFilm version, device/Android version and installation type.
2. Verify an authorized clean installation starts and opens the camera.
3. Verify an in-place same-key upgrade preserves existing photos, recipes and settings.
4. Check camera capture, Darkroom and export, Free-only mode alongside Color Lab, Analog controls and the 50% reset default.
5. Record the observed status of legitimate purchases and Restore Purchases. Re-signing may prevent Google Play Billing from functioning; do not promise that purchases transfer.
6. Verify the app reopens after force-stop.

The owner reports the same-key upgrade passed and the 50% reset works on a Galaxy A35 5G. Exact final-bundle clean-install evidence remains outstanding.

## Using FilmCraft

The eight feature controls are described in the [user guide](USER_GUIDE.md). Open **NeoFilm → Settings → FilmCraft** to configure installed features, and **Updates & Compatibility** to see version information.

## Returning to the original app

Back up anything stored in the app, then follow NeoFilm's official installation and support guidance. A change of signing identity can require uninstalling the current installation.

## Distribution

Do not redistribute NeoFilm APK/XAPK files, private signing keys, or other proprietary test artifacts. Publication is subject to the scope of rights-holder authorization and the [release readiness review](RELEASE_READINESS.md).
