# Dual-Agent Setup Guide: ChatGPT Codex Cloud + Antigravity (Mac mini)

This guide sets up **ChatGPT Codex Cloud** and **Antigravity (local Mac mini)** to work cleanly on the exact same repository without stepping on each other.

---

## 1. One-Time GitHub Setup (Private Repository)

Codex Cloud requires a GitHub repository (**private** is fully supported and recommended while keeping the project unpublished).

Run these commands once on the Mac mini (or ask Antigravity to run `gh auth login` for you when GitHub is up):

```bash
cd /Users/ido/Developer/neofilm-patches

# 1. Authenticate GitHub CLI (skip if already signed in)
/Users/ido/Developer/tools/bin/gh auth login

# 2. Create a PRIVATE repository and push both main and dev
/Users/ido/Developer/tools/bin/gh repo create neofilm-patches --private --source=. --remote=origin
git push -u origin main
git push -u origin dev

# 3. Set dev as the default working branch on GitHub (recommended for Codex Cloud)
/Users/ido/Developer/tools/bin/gh repo edit --default-branch dev
```

> **Safety Check (Already Configured):**
> - `.gitignore` strictly ignores `work/`, `delivery/`, `delivery-*/`, `*.apk`, `*.xapk`, `*.mpp`, and keystores — zero proprietary APKs or binaries will ever be pushed.
> - `gradle.properties` is now tracked **without secrets** (`version = 1.1.0`, `kotlin.code.style = official`) so Codex Cloud gets the exact build version automatically.
> - `.github/workflows/release.yml` and `open_pull_request.yml` are set to **manual (`workflow_dispatch`) only**, so pushing to `dev` will never trigger unwanted automated releases.
> - `.github/workflows/ci.yml` automatically builds `patches-*.mpp` and runs `checkAndroidApi` on pushes and PRs.

---

## 2. Configure ChatGPT Codex Cloud Environment

In **ChatGPT → Codex → Settings / Environments**:

1. **Connect Repository:** Select your new private `neofilm-patches` repo (default branch: `dev`).
2. **Setup Script:** Paste this single line:
   ```bash
   bash scripts/codex-cloud-setup.sh
   ```
   - This installs/verifies JDK 21 and Android SDK 36, writes `local.properties`, resolves Morphe `2.1.2` / `2.5.0` (via `GITHUB_TOKEN` if provided, or automatically via public `mavenLocal` bootstrap with zero secrets needed!), and pre-warms Gradle caches so Codex Cloud can run `./gradlew buildAndroid checkAndroidApi --offline --no-daemon` during offline tasks.
3. **Optional Environment Secrets (speeds up setup script from ~90s to ~15s):**
   - `GITHUB_ACTOR`: your GitHub username
   - `GITHUB_TOKEN`: a classic PAT with `read:packages` scope (optional — if omitted, the setup script builds Morphe's two public open-source artifacts locally into `~/.m2/repository` automatically).

---

## 3. How to Work with Both Agents Smoothly

| Responsibility | ChatGPT Codex Cloud (from Phone / Web) | Antigravity (on Mac mini M1) |
|---|---|---|
| **Best for** | Java/Kotlin features, `FilmCraftSettingsDialog` UI improvements, `NeoFilmPrefs` logic, refactors, docs, Gradle/API 26 compile checks | Live NeoFilm `1.6.5` APK/Smali reverse engineering (`work/decompiled/`), `morphe patch --validate`, `--verify-with-sdk`, `apksigner`, 30-class JADX `VerifyError` audits, `delivery-v*/` staging & Google Drive uploads |
| **Branch rule** | Always work on Codex's task branch (`codex/...`) and open a PR into `dev` (merge PR on GitHub when ready) | Always `git fetch origin && git pull --rebase origin dev` before starting new edits; push `dev` after local verification so Codex sees latest commits |

### Golden Sync Rule (Zero Merge Conflicts)
1. **After Codex Cloud finishes a task:** Review & merge Codex's PR into `dev` on GitHub (you can do this straight from your phone).
2. **When switching back to Antigravity:** Just tell Antigravity *"Pull latest `dev` from GitHub, run full APK patching + JADX verification, and upload the updated bundle to Drive."*
3. **When Antigravity finishes a local fix/release:** Ask Antigravity to `git push origin dev` so your next Codex Cloud task starts from the exact latest state.

---

## 4. Ready-to-Paste First Prompt for Codex Cloud

> Read `AGENTS.md`, `PROJECT_STATUS.md`, and `docs/HOOK_MAP.md` first. Confirm you can run `./gradlew buildAndroid checkAndroidApi --offline --no-daemon` cleanly on branch `dev`. Then wait for my next feature/fix request (or implement `<describe your next feature here>`).
