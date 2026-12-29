<p align="right">English | <a href="README.tr.md">Türkçe</a></p>

<p align="center"><img src="docs/assets/logo.svg" width="112" height="112" alt="Prosona icon: a bound book with a terracotta bookmark waveform"></p>

<h1 align="center">Prosona: EPUB & TTS Reader</h1>

<p align="center">A free Android reader that opens your own EPUBs and PDFs<br>and reads them aloud in 22 languages, entirely on your phone.</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img src="docs/assets/badge-github.svg" height="54" alt="Download the APK from GitHub Releases"></a>
  &nbsp;
  <img src="docs/assets/badge-play-status.svg" height="54" alt="Google Play: closed testing, coming soon">
</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/order-afk/Prosona?style=flat&labelColor=292521&color=9D4725&label=release"></a>
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-6B5B4B?style=flat&labelColor=292521"></a>
  <img alt="Android 8.0 or later" src="https://img.shields.io/badge/Android-8.0%2B-6B5B4B?style=flat&labelColor=292521">
  <img alt="100% offline" src="https://img.shields.io/badge/100%25-offline-4A6636?style=flat&labelColor=292521">
  <img alt="26 interface languages" src="https://img.shields.io/badge/interface-26_languages-6B5B4B?style=flat&labelColor=292521">
  <img alt="INTERNET permission: none" src="https://img.shields.io/badge/INTERNET%20permission-none-4A6636?style=flat&labelColor=292521">
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/en/top-dark.webp">
    <img src="docs/screenshots/dist/readme/en/top-light.webp" width="620" alt="Two Prosona screens. Now: Treasure Island on the blue of its cover, with Listen and Read. Listen: Alice’s Adventures in Wonderland on red, with the playback buttons">
  </picture>
</p>

## Why Prosona?

The name is *prose* plus *persona*: a book's text, given a calm human voice.

- **The page comes first.** You can use Prosona as a plain, quiet e-reader and never add a voice.
- **Your book sets the colour.** The app takes it from the cover, so the screen changes with the book.
- **It has an Easy view.** Very large buttons and few words, for anyone who reads little, sees poorly or has a small phone.
- **The voice stays on your phone.** Speech is made on the device. Android gives the app no way to reach the internet,
  because Prosona does not ask for the `INTERNET` permission.
- **It is free and stays free.** GPL-3.0, with no ads, no analytics, no account and nothing to buy.

Prosona comes without books. It opens your own DRM-free EPUB files and PDFs that contain text.
[Standard Ebooks](https://standardebooks.org), [Project Gutenberg](https://www.gutenberg.org) and
[Wikisource](https://wikisource.org) offer free, legal ones.

## Features

<table>
  <tr>
    <th width="25%">Library</th>
    <th width="25%">Following the voice</th>
    <th width="25%">Easy view</th>
    <th width="25%">Fonts & themes</th>
  </tr>
  <tr>
    <td align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/en/04-library-dark.webp"><img src="docs/screenshots/dist/readme/en/04-library-light.webp" width="210" alt="Library tab: book covers, each with a thin bar in its own colour"></picture></td>
    <td align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/en/03-sync-dark.webp"><img src="docs/screenshots/dist/readme/en/03-sync-light.webp" width="210" alt="Sync: a page of Treasure Island with the spoken sentence marked, and one row of playback buttons"></picture></td>
    <td align="center"><img src="docs/screenshots/dist/readme/en/05-easy-now.webp" width="210" alt="Easy view: the book at the top, a very large Listen button and Read below it"></td>
    <td align="center"><img src="docs/screenshots/dist/readme/en/07-themes.webp" width="210" alt="Text and theme sheet: reader themes, font, text size, line spacing and page turning"></td>
  </tr>
  <tr>
    <td valign="top">Covers or spines, custom shelves, search and reading status</td>
    <td valign="top">The spoken sentence is marked and the page turns itself</td>
    <td valign="top">The same books with large buttons; switch back and forth at any time</td>
    <td valign="top">Fourteen fonts, your own font files, five reader themes</td>
  </tr>
</table>

Everything below is in v1.9.0. The last column says where a feature ends.

| Feature | What it does | Limits |
|---|---|---|
| **Books** | Opens EPUB and PDF files, with their tables of contents | No DRM, no scanned PDFs |
| **Adding books** | Several files at once, or a linked folder whose new books come in when you tap Sync now | One folder; sync only adds. Android does not allow Download itself, but a folder inside it works |
| **Languages** | The interface in 26. The voices read books in 22 of them: English, Turkish, Spanish, German, French, Italian, Portuguese, Romanian, Dutch, Swedish, Danish, Finnish, Polish, Czech, Hungarian, Croatian, Ukrainian, Russian, Indonesian, Vietnamese, Hindi and Arabic. The interface adds Urdu, Bengali, Nepali and Swahili | A book in one of those four opens and can be read, but no voice reads it aloud yet |
| **Right to left** | Arabic books, menus, page turns and PDFs run from right to left, and so do the menus in Urdu | For an Urdu book, set the book's language to Arabic to turn its pages from right to left |
| **TalkBack** | Labelled controls, read in the right order in both directions; labels stay whole at 200% text size | Prosona is a reader, not a screen reader |
| **Easy view** | Its own screens for Now, Library, Journal and the reader. The first launch asks; Settings → Screen layout changes it, and the book, the place and the voice carry on | Search, shelves and the choice of character voices are in Full view |
| **Fonts** | 14 fonts from 40 embedded font files plus the phone's Roboto, among them Atkinson Hyperlegible and OpenDyslexic; import your own `.ttf` or `.otf` | 15 MB per file. Hindi, Nepali, Bengali, Arabic and Urdu use the phone's font |
| **Colour** | From the cover of the open book, or one of eight fixed colours. Books without a cover get a bright one | |
| **Themes** | App: System, Paper, Night, AMOLED. Reader: Auto, Paper, Sepia, Night, Black | |
| **Listen, Sync, Read** | A cover view with brightness and volume at hand that shows who is speaking, text that follows the voice, or a page with no audio controls | |
| **Full screen** | In Sync and Read the text fills the display; a tap shows or hides the controls without moving it | |
| **Background playback** | Goes on with the screen off, with controls in the notification, on the lock screen and over Bluetooth | |
| **Instant stop** | Skip, Stop and the sleep timer silence the voice at once. The timer runs 5 to 60 minutes or to the end of the chapter | |
| **Pace** | 0.8× to 1.5×, with a Calm, Natural or Brisk rhythm | |
| **Numbers** | Numbers, percentages, dates and times are spelled out in the book's language before the main voice reads them | English goes in as written, which the voice reads well |
| **Pronunciation** | Your own rules for names and terms, for one book or for all | |
| **Character voices** | Persona finds the speakers in a play or novel and gives each a voice | English and Turkish books, main voice only |
| **Journal** | Reading and listening time, a daily goal, streaks, bookmarks and quotes; exports to `.txt` or `.md` | |
| **Backup** | One file you save yourself: `.prosona.json`, or `.prosona.zip` with your books and fonts | Voice packs are not included |

## Offline voices

Voices are optional. The standard APK comes without them; the `-with-voice` APK on GitHub and the Google Play version have
the main voice and two lighter English voices (British and American) built in. Prosona runs them with
[sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx).

| | Main voice | Lighter voice (optional) |
|---|---|---|
| Model | Supertonic 3 | Piper |
| Languages | All 22, from one pack | One language per pack, every language but Croatian |
| Voices | 10 | Depends on the pack |
| When it reads | Normally | For a while, when the phone is hot or the main voice cannot keep up |
| License | BigScience OpenRAIL-M | In each pack's `MODEL_CARD`; some are non-commercial |

To add one:

1. In Prosona, open **Settings → Manage voice packs → Open download page**. Your browser opens the
   [sherpa-onnx voice list](https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models).
2. Download `sherpa-onnx-supertonic-3-tts-int8-2026-05-11.tar.bz2`. For a lighter voice, take a `vits-piper-…` pack
   in your language.
3. Go back to Prosona, tap **Add voice** and choose the file.

The download happens in your browser. Prosona only reads the file you pick.

## Installation & verification

You need Android 8.0 or later on a 64-bit ARM phone (`arm64-v8a`).

1. Open the [latest release](https://github.com/order-afk/Prosona/releases/latest) and download
   `Prosona-<version>-arm64-v8a.apk` (about 40 MB) and the `.sha256` file next to it. For voices that work straight away,
   take `Prosona-<version>-with-voice.apk` (about 320 MB) instead. You can switch later: each installs over the other.
2. Check the download on a computer, with both files in one folder. The answer should end in `OK`.

   ```bash
   sha256sum -c Prosona-*-arm64-v8a.apk.sha256
   ```

3. Open the APK on the phone. Android asks once whether this source may install apps.
4. Choose **Easy** or **Full**, tap **Add book** and pick a file.

**Check the permissions yourself.** `aapt2` comes with the Android SDK build tools:

```bash
aapt2 dump permissions Prosona-*-arm64-v8a.apk
```

It lists four: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK` and `POST_NOTIFICATIONS`. The
fifth line, `app.prosona.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, is internal to the app. `INTERNET` is not there.
[`PRIVACY.md`](PRIVACY.md) explains each one.

**Google Play** is in closed testing and not open to everyone yet. Until it is, GitHub is the place to get Prosona.

**Coming from Dinle?** That was Prosona's name up to v1.5.3. Prosona installs next to it. Make a backup in Dinle, restore
it in Prosona under **Settings → Backup and restore**, then uninstall Dinle.

## Building from source

You need JDK 17 or later and the Android SDK with platform `android-37.1`. The native speech libraries are in `app/libs/`,
so the NDK is not needed. Point `ANDROID_HOME` at the SDK, or set `sdk.dir` in `local.properties`.

Build a debug APK:

```bash
./gradlew :app:assembleDebug
```

Run what CI runs (offline and architecture checks, unit tests, lint):

```bash
scripts/qa-gate.sh
```

The database and PDF tests need an emulator or a phone:

```bash
./gradlew :app:connectedDebugAndroidTest
```

There are two modules. `:core` is plain Kotlin with no Android imports; it turns a book into text, sentences and speakable
words. `:app` is the Android side: Jetpack Compose, Room, Media3 and the speech engine. [`docs/PLAN.md`](docs/PLAN.md)
holds the original design and [`docs/specs/`](docs/specs) the decisions since.

## Contributing

[Open an issue](https://github.com/order-afk/Prosona/issues) for a bug, with your phone, Android version and the book's
language. Corrections to a translation are welcome too; the texts are in `app/src/main/res/values-*/strings.xml`.

For a pull request:

- Run `scripts/qa-gate.sh` first. CI runs the same script.
- Keep the app offline. A change that needs the network will not be merged.
- A change to sentence splitting or spoken text comes with updated golden files in `core/src/test/resources/golden/`.
- [`CLAUDE.md`](CLAUDE.md) lists the architecture rules and the two contract files that stay frozen.

The icon studies are in [`design/`](design/README.md), and [`docs/screenshots/`](docs/screenshots/README.md) explains how
the pictures above are made.

## License (GPL-3.0)

Prosona is free software under the [GNU General Public License, version 3](LICENSE) or, at your option, any later version.
It comes with no warranty. © The Prosona contributors.

The fonts, libraries and icons keep their own licenses, listed in
[`licenses.md`](app/src/main/assets/licenses.md) and in the app under **Settings → Licenses**. Voices, built in or
downloaded, have their own terms. Supertonic 3's license forbids impersonating real people and asks you to say so when you
share speech a machine made.
