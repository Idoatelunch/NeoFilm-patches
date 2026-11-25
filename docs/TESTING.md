# Testing & Verification Log

## 1. Environment Verification (Completed 2026-11-25)

Host: Mac mini M1 (`arm64`), macOS 27.2 (Build 26B123).

| Tool | Version | Architecture | Status |
|------|---------|--------------|--------|
| `git` | 2.54.0 (Apple Git-157) | native | Passed |
| `gh` | 2.105.0 | `Mach-O 64-bit arm64` | Passed |
| `node` / `npm` / `npx` | 26.13.1 LTS | `Mach-O 64-bit arm64` | Passed |
| `java` | Temurin OpenJDK 21.0.13.1 LTS | `Mach-O 64-bit arm64` | Passed |
| `jadx` | 1.5.7 | JVM | Passed |
| `apktool` | 3.0.3 | JVM | Passed |
| `adb` | 37.0.3 (1.0.41) | Universal (`arm64` + `x86_64`) | Passed |
| `apksigner` | 0.9 (`build-tools;36.1.0`) | JVM | Passed |
| `aapt2` | 2.20 (`build-tools;36.1.0`) | native | Passed |
| `morphe` | Morphe Desktop / CLI v2.3.0 | JVM | Passed |
| Gradle Wrapper | 9.9.1 | JVM | Passed (`./gradlew buildAndroid` verified end-to-end) |
| Morphe Gradle Plugin & Patcher | `2.1.2` / `2.5.0` (official tags) | JVM | Built from official `MorpheApp` source tags into `~/.m2/repository` |
| Android SDK Build-Tools & Platform | `36.0.0`, `36.1.0`, `android-36` | native / JVM | Passed (licenses accepted) |
| Homebrew | Not installed | N/A | Requires `sudo` for `/opt/homebrew` |

## 2. Build & Static Patch Verification

- [x] Template `./gradlew buildAndroid` baseline verification (`BUILD SUCCESSFUL` in 9s; `checkAndroidApi` API 26 passed; `patches-1.0.0.mpp` loaded cleanly via `morphe list-patches`)
- [x] Removed template example patches and verified clean offline `./gradlew clean buildAndroid --offline`
- [ ] NeoFilm patches `./gradlew buildAndroid` + `checkAndroidApi` (AnimalSniffer API 26)
- [ ] `morphe list-patches` metadata verification
- [ ] Individual patch application with `morphe patch --validate --verify-with-sdk`
- [ ] Combined patch application with `morphe patch --validate --verify-with-sdk`
- [ ] `apksigner verify --verbose --print-certs` validation
- [ ] Diff check of permissions, manifest, and bytecode modifications

## 3. Physical Device Runtime Testing (Requires Samsung Galaxy A35 5G, Android 17 / One UI 9)

Runtime camera and UI tests will be populated here once patches are built and applied, with a full on-device checklist.
