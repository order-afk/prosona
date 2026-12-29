#!/usr/bin/env python3
"""Writes the texts Play Console needs, from the fastlane files.

The fastlane listings describe the light APK (GitHub, F-Droid), where a voice is something the reader adds. The Play
bundle brings its voices along, so two passages of each description change: docs/play/voices-included.json holds them.

    python3 scripts/play_texts.py --version-code 21 --out build/play

Output: release-notes.txt (paste it whole into the release) and listing/<locale>/{title,short,full}.txt.
"""

from __future__ import annotations

import argparse
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
FASTLANE = ROOT / "fastlane/metadata/android"
VOICES = json.loads((ROOT / "docs/play/voices-included.json").read_text(encoding="utf-8"))
LIMITS = {"title": 30, "short": 80, "full": 4000, "notes": 500}

# The introduction: "Bring your own files (no preloaded books) and read at your own pace." + the sentence on voices.
INTRO = re.compile(r"^([^\n]*?\([^)\n]*\)[^\n]*?[.।۔]) [^\n]+$", re.MULTILINE)
BULLET = re.compile(r"^- [^\n]*Supertonic 3[^\n]*$", re.MULTILINE)


def full_description(locale: str) -> str:
    text = (FASTLANE / locale / "full_description.txt").read_text(encoding="utf-8").strip()
    text, intros = INTRO.subn(lambda m: f"{m[1]} {VOICES[locale]['sentence']}", text, count=1)
    text, bullets = BULLET.subn(lambda _: VOICES[locale]["bullet"], text)
    if (intros, bullets) != (1, 1):
        raise SystemExit(f"{locale}: replaced {intros} introductions and {bullets} voice bullets, expected one of each")
    return text


def texts(locale: str, version_code: int) -> dict[str, str]:
    read = lambda name: (FASTLANE / locale / name).read_text(encoding="utf-8").strip()  # noqa: E731
    result = {
        "title": read("title.txt"),
        "short": read("short_description.txt"),
        "full": full_description(locale),
        "notes": read(f"changelogs/{version_code}.txt"),
    }
    for name, limit in LIMITS.items():
        if len(result[name]) > limit:
            raise SystemExit(f"{locale}/{name}: {len(result[name])} characters, Play allows {limit}")
    return result


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--version-code", type=int, required=True)
    parser.add_argument("--out", type=Path, required=True)
    args = parser.parse_args()
    locales = sorted(d.name for d in FASTLANE.iterdir() if d.is_dir())
    if locales != sorted(VOICES):
        raise SystemExit(f"docs/play/voices-included.json and fastlane differ: {sorted(set(locales) ^ set(VOICES))}")
    notes = []
    for locale in locales:
        found = texts(locale, args.version_code)
        folder = args.out / "listing" / locale
        folder.mkdir(parents=True, exist_ok=True)
        for name in ("title", "short", "full"):
            (folder / f"{name}.txt").write_text(found[name] + "\n", encoding="utf-8")
        notes.append(f"<{locale}>\n{found['notes']}\n</{locale}>")
    (args.out / "release-notes.txt").write_text("\n".join(notes) + "\n", encoding="utf-8")
    print(f"{len(locales)} languages written to {args.out}")


if __name__ == "__main__":
    main()
