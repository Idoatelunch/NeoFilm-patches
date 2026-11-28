# FilmCraft v1.3.0 release checklist

Target: NeoFilm 1.6.5 (build 52).

## Verified or reported complete

- CI, host tests, Android API 26 and generated catalog validation passed after the history rewrite ([CI](https://github.com/Idoatelunch/NeoFilm-patches/actions/runs/46166186448)).
- The rewritten candidate has the same source tree as the previous candidate. No functional code changes were introduced by the rewrite.
- Device owner confirmed exercised features, the 50% Analog reset, same-key upgrade and final candidate clean installation.
- Maintainer confirms having public distribution permission; the underlying authorization has not been independently inspected.
- Gitleaks reported no leaks across 42 reachable commits before the rewrite. Historical filename review found no APK/XAPK, compiled patch bundle or signing-key files.
- All 15 remote branch histories were checked after the rewrite. The personal email is absent from those histories. Old commits remain accessible through closed pull requests #7, #8 and #9. The maintainer chose to retain the repository despite this remaining risk.
- Public-facing documentation, compatibility page, issue forms and feature descriptions reviewed.
- No private attachment-link indicators found in the inspected PR descriptions or accessible discussion results.

## Outstanding

- The public catalog and bundle feed have not been published. CI validated the generated catalog privately, but the checked-in files remain placeholders.
- Gradle declares version 1.3.0; the existing automatic first-release version selection is unresolved. No release workflow has been run.
- Purchase and Restore Purchases behavior remains not fully verified.

No public release or download feed has been created. No functional patch changes are made by this review.
