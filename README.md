# FilmCraft Custom Patches for NeoFilm

Independent, unofficial photography and customization patches compatible with [Morphe](https://github.com/MorpheApp) for **NeoFilm — Vintage Film Camera**.

FilmCraft adds original film looks, adjustable aging effects and practical camera controls. It is not affiliated with ZERO dev or the Morphe project. FilmCraft does not grant paid NeoFilm features.

> **v1.3.0 release candidate — private review.** NeoFilm 1.6.5 (build 52) is the sole target for this release. NeoFilm 1.6.6 is not supported. Public release is pending final verification and distribution permission.

## Features

| Feature | What it adds |
|---|---|
| FilmCraft Color Lab | Five original film stocks in Camera and Darkroom, adjustable strength, warmth and fade, and three local recipe slots. |
| Analog imperfections | Subtle, Authentic and Expired film profiles; independent levels for emulsion color drift, dust/fibers, edge patina and vignette; optional render randomization. |
| FilmCraft settings | Configure installed features live from a dedicated settings panel, with persistent preferences and a FilmCraft-only reset. |
| Free-only mode | Optional interface decluttering for free users, including locked presets, upgrade banners and redundant badges. Does not unlock paid features. |
| Customize camera feedback | Shutter volume and pitch, reload sound toggle and haptic profiles. |
| Custom export filenames | Filename templates, export album selection and JPEG quality. |
| Remember camera preferences | Restore zoom and flash choices between launches. |
| Camera hardware info | View and copy a report of the device's Camera2 capabilities. |

### Color Lab looks

Amber Dusk · Rain Glass · Soft Jade · Dune Print · Silver Salt

Find the FilmCraft category in Camera and Darkroom, or use **Settings → FilmCraft → Color Lab**. The Original selection provides a neutral baseline.

### Analog profiles

Start with Authentic at 50% master intensity. Adjust each effect independently to suit your photos.

![Synthetic comparison of aging profiles and effects](docs/images/analog-profiles.png)

The comparison is a synthetic host-test image, not a sample captured on a phone.

## Compatibility

| Package | NeoFilm | FilmCraft | Minimum Android API |
|---|---|---|---|
| `com.zerodev.neofilm` | 1.6.5 (52) | 1.3.0 candidate | 26 |

CI build, API 26 and host checks passed on stable source commit `0ef7b89`. The owner reported successful testing on a Galaxy A35 5G, including the final 50% Analog default and reset, and an in-place same-key upgrade preserving data. These are not claims of comprehensive testing across all devices.

An altered signing identity can affect application startup, Play Billing and Restore Purchases. FilmCraft's feature patches preserve purchase-entitlement logic; this does not guarantee that Google Play recognizes a re-signed installation. Do not treat a successful compilation as evidence of runtime or purchase compatibility.

## Documentation

- [User guide](docs/USER_GUIDE.md)
- [Installation and data protection notes](docs/INSTALLATION.md)
- [Compatibility](docs/COMPATIBILITY.md)
- [Testing report](docs/TESTING.md)
- [Changelog](CHANGELOG.md)
- [Release readiness (private)](docs/RELEASE_READINESS.md)

## License and attribution

FilmCraft is licensed under GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE) for upstream attribution and branding requirements. This license does not grant permission to redistribute NeoFilm or override the rights holder's separate distribution requirements.
