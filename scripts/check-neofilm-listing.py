"""Report a Play listing change without editing compatibility metadata."""
import os
import re
from pathlib import Path

from google_play_scraper import app

source = next(Path("extensions").rglob("FilmCraftConfig.java")).read_text()
targets = dict(re.findall(r'\w+\("([0-9.]+)", \d+, (true|false)\)', source))
if not targets:
    raise SystemExit("Missing reviewed target table")
version = app("com.zerodev.neofilm", lang="en", country="us").get("version")
if not version or not re.fullmatch(r"[0-9]+(?:\.[0-9]+)+", version):
    raise SystemExit("Play did not report a specific version. Inspect the official listing manually.")
status = {"true": "supported", "false": "known testing candidate"}.get(targets.get(version), "new version requires review")
message = f"US Google Play lists NeoFilm {version} ({status})."
print(message)
if summary := os.getenv("GITHUB_STEP_SUMMARY"):
    with open(summary, "a") as report:
        print(message, file=report)
if version not in targets:
    raise SystemExit("New listing detected. See docs/COMPATIBILITY.md.")
