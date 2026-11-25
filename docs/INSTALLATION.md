# Installation Guide — NeoFilm Custom Patches (Non-Root)

See also `delivery/INSTALLATION_GUIDE.md` in the local delivery bundle for checksums matching your specific build.

## Prerequisites & Warnings

1. **Signing Conflict & Data Backup:**
   - Re-signed APKs cannot update a Google Play installation of NeoFilm in place.
   - **Back up custom film recipes and export any unfinished Film Roll / Studio images first.** Uninstalling the Play Store app removes NeoFilm's internal app data (photos already exported to `Pictures/NeoFilm` stay in your Gallery).
2. **Google Play PairIP License Check:**
   - NeoFilm 1.6.5 ships Google Play PairIP (`com.pairip.licensecheck.LicenseClient`), which these patches intentionally leave **completely unmodified**.
   - Make sure your Google account on the phone has already acquired free NeoFilm from Google Play before testing the patched build.
3. **One UI Auto Blocker / Sideloading Permissions:**
   - Ensure installation from unknown sources is permitted for Morphe Manager (or My Files) and review Samsung **Auto Blocker** settings if installation is blocked.

---

## Recommended Workflow: Patch On-Device with Morphe Manager

1. Copy the compiled `patches-1.0.0.mpp` bundle and the unmodified NeoFilm `1.6.5` `.xapk` onto your phone.
2. Open **Morphe Manager** → load `patches-1.0.0.mpp` as a local patch bundle.
3. Choose **Patch app → Storage** and pick the unmodified NeoFilm `1.6.5` `.xapk`.
4. Toggle any combination of the 5 patches and configure their options (volume, pitch, haptic style, naming template, album directory, JPEG quality, zoom/flash persistence, aging intensity).
5. Run **Patch** in Morphe Manager.
6. Uninstall the Play-signed NeoFilm app (after backing up), then install the newly patched APK from Morphe Manager.

## Alternative Workflow: Locally Patched Test APK

1. Copy `delivery/neofilm-1.6.5-patched-test.apk` (pre-patched with all 5 patches at default options) to your phone.
2. Verify its SHA-256 against `delivery/CHECKSUMS.sha256`.
3. Back up & uninstall Play-signed NeoFilm, then install the test APK.

## Returning to Stock NeoFilm

Export any photos/recipes you want to preserve, uninstall the patched app, and reinstall **NeoFilm — Vintage Film Camera** from the Google Play Store.
