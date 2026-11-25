# FilmCraft Custom Patches for NeoFilm

Unofficial, third-party customization patches for **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm`), built for use with [Morphe](https://github.com/MorpheApp).

> **Disclaimer:** This is an independent project and is **not affiliated with, endorsed by, or authored by ZERO dev (NeoFilm) or the Morphe open-source project**. All patches are designed to preserve paid-feature entitlements (`NeoFilm Pro`), purchase verification, privacy protections, and Android security controls.

## Documentation

- [Project Status](PROJECT_STATUS.md) — current progress, blockers, and next steps
- [Agent Guide](AGENTS.md) — toolchain paths, build commands, and coding conventions
- [APK Analysis](docs/APK_ANALYSIS.md) — verified findings from static analysis of NeoFilm
- [Testing Log](docs/TESTING.md) — environment, build, static, and runtime test results
- [Installation Guide](docs/INSTALLATION.md) — non-root patching and installation instructions for Morphe Manager

## Building Locally

1. Ensure JDK 21 and Android SDK (Platform 36) are configured (`source ~/Developer/tools/env.sh`).
2. Configure GitHub Packages read credentials in `~/.gradle/gradle.properties` (`gpr.user` and `gpr.key` with `read:packages` scope).
3. Run:

```sh
./gradlew buildAndroid
```

The compiled `.mpp` bundle is written to `patches/build/libs/patches-*.mpp`.

## License & Attribution

Licensed under the [GNU General Public License v3.0](LICENSE). Based on the [Morphe Patches Template](https://github.com/MorpheApp/morphe-patches-template); see [NOTICE](NOTICE) for project naming and attribution terms.
