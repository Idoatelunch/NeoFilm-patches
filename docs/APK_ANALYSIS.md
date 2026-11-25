# NeoFilm (`com.zerodev.neofilm`) APK Analysis Report

Status: **Awaiting unmodified APK/XAPK for local static analysis.**

## Pre-Analysis Verification (Public Metadata)

- **Application:** NeoFilm — Vintage Film Camera
- **Developer:** ZERO dev (`https://neofilm.cam/`)
- **Expected Package Name:** `com.zerodev.neofilm`
- **Distribution:** Free download on Google Play with optional in-app purchases (`NeoFilm Pro`).
- **Mirror Availability:** Not listed on APKMirror or Uptodown. Indexed on APKPure up to `v1.6.3` (CLI download blocked by Cloudflare HTTP 403).

## Pending Local Analysis Checklist

Once the unmodified APK/XAPK is placed in `work/apk/`, this document will record verified findings from `aapt2`, `apksigner`, `apktool`, `jadx`, and `shasum`:

- [ ] Verified package name, `versionName`, and `versionCode`
- [ ] APK/XAPK SHA-256 checksums and signing certificate fingerprint
- [ ] Supported ABIs and split APK structure (base + config splits)
- [ ] Native libraries (`lib/`) and rendering/camera frameworks
- [ ] UI framework (Jetpack Compose / XML Views / Flutter / React Native / etc.)
- [ ] Languages, third-party libraries, and obfuscation level
- [ ] Camera & image-processing pipeline
- [ ] Local preferences and settings persistence
- [ ] Photo export and filename generation paths
- [ ] Film recipe model and user-accessible parameters
- [ ] Verified patch targets, technical challenges, and feasibility ranking
