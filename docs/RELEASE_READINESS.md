# FilmCraft v1.3.0 release checklist

Target: NeoFilm 1.6.5 (build 52).

## Verified

- CI, host tests and Android API 26 check passed for the latest metadata commit before this documentation cleanup.
- Device owner confirmed exercised features, the 50% Analog reset and same-key upgrade.
- Gitleaks scan reported no leaks across 42 reachable commits; historical filename review found no APK/XAPK, compiled patch bundle or signing-key files.
- Public-facing documentation, compatibility page, issue forms and feature descriptions reviewed. Existing source and patch behavior unchanged.

## Before publication

- Confirm public distribution permission; the current documented scope covers private sharing only.
- Confirm an authorized clean installation of the exact final candidate and record purchase limitations.
- Review private PR attachments, commit author metadata and historical documents if they should not become public. Removing text from a current file does not remove it from history.
- Verify release version and generated catalog/feed. Do not publish placeholders or run the release workflow before authorization and review.
- Review CI for the latest documentation commit.

Repository remains private. No public release has been created.
