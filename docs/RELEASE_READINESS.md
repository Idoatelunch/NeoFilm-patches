# v1.3.0 release checklist

**Target:** NeoFilm 1.6.5 (52). Stable patch source: `0ef7b89`. No changes to 1.6.6.

## Done

- Eight customization features and existing patch behavior preserved; their descriptions have been expanded for direct display in the patch manager.
- Owner reports passing device tests, 50% Analog reset and same-key upgrade.
- Stable CI and first release-preparation PR CI passed ([PR CI](https://github.com/Idoatelunch/NeoFilm-patches/actions/runs/46158106567)).
- Public-facing feature description, user guide, data protection notes and changelog revised.
- Scheduled compatibility checking paused; in-app version information retained.
- License and upstream attribution retained.

## Before publishing

1. Confirm rights-holder permission for public redistribution of the bundled startup compatibility component; the documented permission covers private sharing. Keep the repository private until resolved.
2. Record the exact final candidate's clean-install and purchase limitations; no repeat of already confirmed upgrade or reset tests is needed. Review the repository history and private attachments for secrets or proprietary files before changing visibility. Current stable-tree filename checks found no APKs or private keys, but are not a complete audit.
3. Confirm the first release version and generated catalog/feed. Gradle is set to 1.3.0, but the automatic semantic-release version is unverified and the generated metadata is still empty. Do not publish placeholder links. Review CI for the metadata changes and verify the resulting patch descriptions in the generated catalog.

No public release has been created. PairIP's existing dependency and implementation are unchanged. Actual device screenshots are optional; the existing illustration is labeled as synthetic.
