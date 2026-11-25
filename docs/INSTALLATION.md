# Installation Guide (Android / Morphe Manager — Non-Root)

*This guide will be finalized with the exact compatible NeoFilm version, SHA-256 checksums, and implemented patch options once the bundle is compiled and verified.*

## Prerequisites

- Samsung Galaxy A35 5G (or compatible Android device) with **Morphe Manager** installed.
- The compiled `patches-*.mpp` bundle from this project's `delivery/` directory.
- A matching, unmodified original **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm`) APK / split bundle.

## Important Warnings Before Installing

- **Android Signature Conflict:** Because a patched APK is signed with your local Morphe keystore rather than ZERO dev's Google Play signing key, Android will refuse to install it directly over the Play Store version.
- **Potential Data Loss:** Uninstalling the original Play Store version to resolve a signature conflict deletes local app data (including locally saved custom film recipes and preferences) unless you back them up or export your recipes (e.g., via QR recipe cards) beforehand. **Never uninstall without backing up your recipes first.**
- **No Root Required:** Non-root installation works by patching the original APK/bundle inside Morphe Manager and installing the signed output APK.
