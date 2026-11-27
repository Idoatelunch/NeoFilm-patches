# Installation Guide — FilmCraft Custom Patches v1.1.0 (Non-Root)

See also `delivery-v1.1.0/INSTALLATION_GUIDE.md` in the v1.1.0 delivery bundle for exact SHA-256 checksums matching your build, and [docs/USER_GUIDE.md](USER_GUIDE.md) for in-app navigation and feature instructions.

## Unreleased One-Bundle Workflow

For authorized testing with a build from the integration branch, load its FilmCraft `.mpp` as the only patch source. Select any of the seven features using the unmodified NeoFilm `1.6.5` `.xapk` (version code `52`). Morphe adds `Disable PairIP license check` automatically. Use the build's SHA-256 to distinguish it from the delivered v1.1.0 file, which has the same filename. [Mac mini validation checklist](PAIRIP_VALIDATION.md)

The remaining steps describe the delivered v1.1.0 bundle.

## Prerequisites & Warnings

1. **Signing Conflict & Data Backup:**
   - Re-signed APKs cannot update a Google Play installation of NeoFilm in place.
   - Upgrading from a previous Morphe-patched v1.0.0 build signed with the **same** Morphe Manager keystore usually works in place, while switching between a locally signed test APK and a Morphe Manager APK requires uninstalling first.
   - **Always back up custom film recipes and export any unfinished Film Roll / Studio images first.** Photos already exported to `Pictures/NeoFilm` (or your custom album) stay in your Gallery when uninstalling.
2. **Compatibility with Doom's Third-Party Morphe Patches:**
   - FilmCraft v1.1.0 preserves NeoFilm's purchase entitlement verification and leaves Google Play PairIP (`com.pairip.*`) completely untouched.
   - If your Galaxy A35 setup uses Doom's separate third-party Morphe bundle alongside FilmCraft, keep them as separate `.mpp` sources in Morphe Manager and select compatible patches from each bundle on the same unmodified NeoFilm `1.6.5` `.xapk`.
   - Do not apply two different patches from separate bundles that target the exact same Settings card or MediaStore exporter (`pa.a.u`).
3. **One UI Auto Blocker / Sideloading Permissions:**
   - Ensure installation from unknown sources is permitted for Morphe Manager (or My Files) and review Samsung **Auto Blocker** settings if installation is blocked.

---

## Recommended Workflow: Patch On-Device with Morphe Manager

1. Download `patches-1.1.0.mpp` (and the unmodified NeoFilm `1.6.5` `.xapk` if not already on your phone).
2. Open **Morphe Manager** → load `patches-1.1.0.mpp` as a local patch bundle (keep any third-party bundle separate if you use one).
3. Choose **Patch app → Storage** and select the unmodified NeoFilm `1.6.5` `.xapk`.
4. Select any combination of the **7 FilmCraft patches** (all enabled by default):
   - **FilmCraft settings** (enables `NeoFilm → Settings → FilmCraft` so you can tune every installed patch live in-app!)
   - **Free-only mode** (optional; 8 per-area decluttering options enabled by default)
   - **Customize camera feedback**
   - **Custom export filenames**
   - **Remember camera preferences**
   - **Camera hardware info**
   - **Analog imperfections**
5. Optionally customize Morphe patch-time options — these become your **initial defaults** (and reset targets) inside `NeoFilm → Settings → FilmCraft`.
6. Run **Patch** in Morphe Manager and install the resulting APK (uninstalling Play-signed NeoFilm first if switching signatures).
7. Open **NeoFilm → Settings → FILMCRAFT → ◈ FilmCraft** to customize settings anytime without repatching.

---

## Alternative Workflow: Locally Patched Test APK

1. Download `neofilm-1.6.5-v1.1.0-patched-test.apk` (pre-patched with all 7 FilmCraft v1.1.0 patches at default options; does **not** include any third-party bundles).
2. Verify its SHA-256 against `CHECKSUMS.sha256`.
3. Back up & uninstall any differently signed NeoFilm installation, then install the test APK.

---

## Returning to Stock NeoFilm

Export any photos/recipes you want to preserve, uninstall the patched app, and reinstall **NeoFilm — Vintage Film Camera** from the Google Play Store.
