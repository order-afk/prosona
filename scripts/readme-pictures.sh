#!/usr/bin/env bash
# Makes every picture of the READMEs again: captures of the app, the screens in their frames, then the drawings.
# Needs ANDROID_HOME, the books in docs/screenshots/raw/books/ (docs/screenshots/README.md), Python 3 with Pillow and
# fontTools, and Chrome or Chromium.
set -euo pipefail
cd "$(dirname "$0")/.."

shots="$PWD/docs/screenshots/raw"
for language in en tr; do
  compgen -G "$shots/books/$language/*.epub" > /dev/null || { echo "No books in docs/screenshots/raw/books/$language: see docs/screenshots/README.md" >&2; exit 1; }
done

./gradlew :app:testDebugUnitTest -PreleaseQa -PreleaseQa.shots="$shots" --tests '*StoreScreenshotsTest'
python3 scripts/frame-screenshots.py --set readme
python3 scripts/readme-artwork.py
