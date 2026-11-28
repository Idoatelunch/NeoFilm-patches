# FilmCraft v1.3.0 — private release readiness

Target: NeoFilm 1.6.5 (52). Stable tested source: `0ef7b89719cda837a6d6ea8ec9b1bc7fe7624250`. PR #10 and PR #11 are out of scope.

## Evidence recorded

- [x] Eight feature patches implemented; device owner reports tested features work.
- [x] Final Analog 50% default and reset confirmed by owner.
- [x] Same-key upgrade preserving app data/settings confirmed by owner.
- [x] Stable CI build, Android API 26 check and host tests passed ([run](https://github.com/Idoatelunch/NeoFilm-patches/actions/runs/46042088715)).
- [x] Source-license and upstream notice files present.
- [x] Documentation revised for v1.3.0 candidate; scheduled listing check paused.
- [ ] Original 1.6.5 XAPK and exact final-candidate clean-install evidence, including purchase/Restore Purchases limitations.
- [ ] Review candidate PR and new CI result. The existing CI pass is not a test of this documentation commit.
- [ ] Complete history, all branches and attachment audit before any visibility change. The stable tree has no files matching APK/XAPK/MPP/private-key/work/delivery names; this is a filename-only check, not a secret scan.
- [ ] Confirm written public distribution scope for third-party compatibility code and modified-app testing. The current authorization record covers private sharing ([PR #7](https://github.com/Idoatelunch/NeoFilm-patches/pull/7)). Source licensing and separate rights-holder permissions are different questions.

## Release configuration review

- Intended version: FilmCraft **1.3.0**, stable, not a development prerelease. The Gradle property is already 1.3.0.
- No GitHub release currently exists. The existing workflow uses semantic-release on main (stable) and dev (prerelease); on a first release it may compute a version other than 1.3.0. The workflow must be reviewed in a non-publishing preflight before any use.
- `patches-list.json` is presently an empty generated placeholder. A valid catalog requires generation from the actual reviewed bundle, not a hand-authored guess.
- `patches-bundle.json` is an empty unpublished feed. It must not claim an artifact exists before authorized publication. Do not fabricate a download URL, checksum, signature or version.
- Public distribution and repository visibility remain blocked pending confirmation. Do not merge or publish on the basis of this checklist alone.

## Scope of this preparation

Documentation and the optional listing workflow only; no changes to patch code, application licensing, purchase handling, Gradle dependencies, the 1.6.6 branches or stable dev. No public release assets have been created.
