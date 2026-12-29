# Screenshots

The pictures in both READMEs and in the store listings are made in three steps, in English and in Turkish:

1. `StoreScreenshotsTest` opens the real app on the JVM (Robolectric) and saves nineteen captures per language.
2. `scripts/frame-screenshots.py` puts them into a plain phone frame, for the READMEs in pairs. It never draws a screen: a
   capture that is missing is reported and left out.
3. `scripts/readme-artwork.py` makes the READMEs' hero, steps and download button, and the social preview. Only the book,
   the glasses and the sound wave are drawn; every screen in them is a capture.

| Folder | Holds |
|---|---|
| `raw/books/en/`, `raw/books/tr/` | the EPUB files on the shelf. Git ignores `raw/` |
| `raw/en/`, `raw/tr/` | the captures |
| `dist/readme/en/`, `dist/readme/tr/` | the framed pairs the READMEs show, light and dark |
| `docs/assets/readme/` | hero, steps and download button |
| `docs/assets/social-preview.png` | for GitHub, uploaded by hand under **Settings → General → Social preview** |
| `fastlane/metadata/android/<locale>/images/phoneScreenshots/` | the store pictures, `1.jpg` to `8.jpg` |

## Where the current pictures come from

They are v1.9.0, made on a computer in December 2026, not photographed from a phone. The app draws its own screens there,
without the status and navigation bars. No voice runs on the JVM, so the test tells the player which sentence it is
speaking; everything on the screen follows from that as it does on a phone. The days and minutes in the Journal are an
example, and the month is the one in which the captures were taken.

The books are in the public domain, the Turkish ones in Türkiye. The painted covers and the English texts are from
[Standard Ebooks](https://standardebooks.org) (CC0), the covers with one large letter are the app's own. The Turkish page
is the opening of Ömer Seyfettin's *Kaşağı* (1919).

## Make them again

1. Put six or more EPUB files in `raw/books/en/` and in `raw/books/tr/`, named so that they sort in the order you want:
   the first is on Now, in Sync and in Easy view, the second in Listen, the sixth is shown as finished. Use books you may
   show, with covers of different colors, and a real text in the first one.
2. For the READMEs, one command does the rest. It needs `ANDROID_HOME`, Python 3 with Pillow and fontTools
   (`python3 -m pip install Pillow fonttools`), and Chrome or Chromium:

   ```bash
   scripts/readme-pictures.sh
   ```

   The hero and the steps read the marked sentence and the color of the book from the captures, so they follow the app.

For the store pictures, or to do it step by step:

1. Capture:

   ```bash
   ./gradlew :app:testDebugUnitTest -PreleaseQa -PreleaseQa.shots="$PWD/docs/screenshots/raw" --tests '*StoreScreenshotsTest'
   ```

2. Frame:

   ```bash
   python3 scripts/frame-screenshots.py
   ```

3. Look at every picture, then run the script's tests:

   ```bash
   python3 scripts/test_frame_screenshots.py
   ```

`--list` shows which captures are there, `--set readme` or `--set play` writes one set, `--language tr` one language. The
captions and their order are in `PICTURES` at the top of the script; the test keeps them at four to six words and inside
the margin. A store picture takes its color from the captures.

## With a real phone instead

Any capture can be replaced by one from a phone. Turn on USB debugging, open the screen and save it under the same name:

```bash
adb exec-out screencap -p > docs/screenshots/raw/en/02-listen-light.png
```

Then cut off the phone's own bars, in capture pixels. 130 and 140 fit a 1220 × 2712 phone with three-button navigation:

```bash
python3 scripts/frame-screenshots.py --language en --crop-top 130 --crop-bottom 140
```

The crop applies to every capture of that run, so take all of a language's captures the same way.

## Stores

F-Droid and IzzyOnDroid read the pictures from `fastlane/`. For Google Play, upload the same files under
**Store presence → Main store listing → Phone screenshots**, once for English and once for the Turkish translation. Play
takes two to eight.
