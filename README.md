<p align="right">English | <a href="README.tr.md">Türkçe</a></p>

<p align="center"><img src="docs/assets/logo.svg" width="88" height="88" alt="Prosona logo: an open book with text lines on the left page and a sound wave on the right"></p>

<h1 align="center">Prosona</h1>

<p align="center"><b>Who reads to you when your eyes are tired?</b><br>A free Android app that opens your own ebooks and can read them aloud, without the internet.</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img src="docs/assets/readme/button-en.svg" height="64" alt="Download the APK. Free, for Android 8.0 or later"></a>
  <a href="#google-play-closed-beta"><img src="docs/assets/readme/beta-en.svg" height="64" alt="Join the closed beta. Free, on Google Play"></a>
</p>

<p align="center">
  <img src="docs/assets/readme/hero-en.webp" width="840" alt="Glasses left on an open book. The marked sentence in the book turns into a sound wave that leads to a phone, where Prosona marks the sentence it is reading aloud">
  <br>
  <sub>Put your glasses down and the book goes on: Prosona reads aloud and marks the sentence it is at.<br>The phone shows the real app with <i>Treasure Island</i>; the paper book is a drawing.</sub>
</p>

<p align="center">
  <a href="https://github.com/order-afk/Prosona/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/order-afk/Prosona?style=flat&label=release&labelColor=292521&color=9D4725"></a>
  <img alt="Android 8.0 or later" src="https://img.shields.io/badge/Android-8.0%2B-6B5B4B?style=flat&labelColor=292521">
  <img alt="Reads aloud in 22 languages" src="https://img.shields.io/badge/reads%20aloud-22%20languages-6B5B4B?style=flat&labelColor=292521">
  <img alt="Works offline" src="https://img.shields.io/badge/internet-not%20needed-4A6636?style=flat&labelColor=292521">
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-6B5B4B?style=flat&labelColor=292521"></a>
</p>

<p align="center">
  <a href="#how-it-works">How it works</a> |
  <a href="#who-is-it-for">Screens</a> |
  <a href="#features">Features</a> |
  <a href="#installation">Installation</a> |
  <a href="#questions">Questions</a> |
  <a href="#help-and-contributing">Help</a> |
  <a href="#development">Development</a>
</p>

## Why Prosona?

A paper book stops when your eyes do. An audiobook goes on, but only if someone has recorded that book. Prosona is like
having someone sit next to you and read: you listen, and you can always look over and see which sentence they are at.

- **It reads the books you already have.** EPUB and PDF files, in 22 languages. The voice is made on the phone, so nobody
  has to record the book first.
- **You can simply read, too.** Without a voice it is a quiet e-reader with fourteen fonts and five themes.
- **It has an Easy view.** Very large buttons and few words, for anyone who reads little, sees poorly or has a small phone.
- **Your books stay with you.** The app has no permission to use the internet. No account, no ads, no tracking.
- **Every book has its own color.** Prosona takes it from the cover, so the screen changes with the book.

The name is *prose* plus *persona*: a book's text, given a voice.

## How it works

From a file to a voice takes three steps:

<p align="center"><img src="docs/assets/readme/steps-en.webp" width="840" alt="Three cuts of the app: the plus button in the Library, the Listen button under a book, and a page with the spoken sentence marked"></p>

1. **Add a book.** In Library, tap **+** and pick your EPUB or PDF files, or link a folder.
2. **Tap Listen.** If the phone has no voice yet, Prosona shows how to add one. You do that once.
3. **Listen or follow.** The sentence being read is marked and the page moves along. You can also turn the screen off.

## Who is it for?

### If you listen: Listen and Sync

Listen shows the cover, with brightness and volume next to it. Sync shows the page and follows the voice. The book goes
on with the screen off, and you control it from the notification, the lock screen or your headphones.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/en/listen-dark.webp">
    <img src="docs/screenshots/dist/readme/en/listen-light.webp" width="540" alt="Listen: the cover of a book on its own color, with brightness, volume and the playback buttons. Sync: a page with the spoken sentence marked">
  </picture>
</p>

### If you see poorly or read little: Easy view

The same books with very large buttons, few words and large text. Prosona asks for it when you first open the app, and
**Settings → Screen layout** changes it at any time.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/en/easy-dark.webp">
    <img src="docs/screenshots/dist/readme/en/easy-light.webp" width="540" alt="Easy view: the book in hand above a very large Listen button and a Read button. Next to it a page in large letters with the spoken sentence marked, and large Back, Pause and Forward buttons">
  </picture>
</p>

### If you would rather read: Read

A page without audio controls. You choose the font, the size, the spacing, the theme, and whether to turn pages or scroll.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/en/read-dark.webp">
    <img src="docs/screenshots/dist/readme/en/read-light.webp" width="540" alt="Read: a page of text without audio controls. Next to it the Text and theme sheet with themes, font, text size, line spacing and page turning">
  </picture>
</p>

### If you have many books: Library and Journal

Covers or spines, your own shelves and a search. The Journal adds up the days and minutes, and keeps your bookmarks and
quotes.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/dist/readme/en/library-dark.webp">
    <img src="docs/screenshots/dist/readme/en/library-light.webp" width="540" alt="Library: book covers, each with a thin progress bar in its own color. Journal: days in a row, listening and reading time, and a month in which darker days had more reading">
  </picture>
</p>

<sub>All screens are the app's own, drawn on a computer, which is why the phone's status bar is missing. The books are in the public domain, the reading times are an example, and the painted covers come from <a href="https://standardebooks.org">Standard Ebooks</a>.</sub>

## Features

| Feature | What it does |
|---|---|
| **Books** | Opens EPUB and PDF files with their tables of contents. Add several at once, or link a folder and tap Sync now to bring in what is new |
| **Voices** | Ten voices for all 22 languages, from 0.8× to 1.5×, in a Calm, Natural or Brisk rhythm |
| **Character voices** | Persona finds who is speaking in a play or a novel and gives each of them a voice |
| **Numbers and names** | Reads numbers, dates and times as words. You can teach it how to say a name, for one book or for all |
| **Playback** | Runs in the background and over Bluetooth. A sleep timer stops it after 5 to 60 minutes or at the end of the chapter |
| **Full screen** | In Sync and Read the text fills the display. A tap shows or hides the controls and the text stays where it is |
| **Fonts** | Fourteen, among them Atkinson Hyperlegible and OpenDyslexic, plus your own `.ttf` or `.otf` files |
| **Color and themes** | The color comes from the cover, or you pick one of eight. Light, dark, sepia and black pages |
| **Journal** | Reading and listening time, a daily goal, bookmarks and quotes, which you can export as `.txt` or `.md` |
| **TalkBack** | Every control has a name and is read in the right order. Words stay whole at 200% text size |
| **Right to left** | Arabic books, menus and PDFs, and the menus in Urdu |
| **Backup** | One file that you save yourself: `.prosona.json`, or `.prosona.zip` with your books and fonts |

<details>
<summary><b>All languages</b></summary>

<br>

- **Books read aloud, and the app itself (22):** Arabic, Croatian, Czech, Danish, Dutch, English, Finnish, French, German,
  Hindi, Hungarian, Indonesian, Italian, Polish, Portuguese, Romanian, Russian, Spanish, Swedish, Turkish, Ukrainian and
  Vietnamese.
- **The app itself only (4):** Bengali, Nepali, Swahili and Urdu.

</details>

**Limits to know about:**

- Copy-protected (DRM) files, Kindle formats and scanned PDFs without text do not open.
- No voice reads Bengali, Nepali, Swahili or Urdu yet. Books in these languages open and can be read. For an Urdu book,
  set **Book language** to Arabic so that its pages turn from right to left.
- Character voices work in English and Turkish books, with the main voice.
- You can link one folder, and syncing only adds books. Android does not allow the Download folder itself, but a folder
  inside it works.
- Search, shelves and the choice of character voices are in Full view, not in Easy view.
- Arabic, Bengali, Hindi, Nepali and Urdu use the phone's own font. A font file that you add can be up to 15 MB.
- Prosona reads books. It is not a screen reader for the rest of the phone.

## Installation

**You need:** a phone with Android 8.0 or later and a 64-bit ARM processor (`arm64-v8a`), and the internet for the download.

1. Open the [latest release](https://github.com/order-afk/Prosona/releases/latest) on your phone and download one of the two files:
   - `Prosona-<version>-with-voice.apk`, about 320 MB: the voices are inside, so listening works straight away.
   - `Prosona-<version>-arm64-v8a.apk`, about 40 MB: for reading. You can add a voice later.
2. Open the file. Android asks once whether this source may install apps.
3. Choose **Easy** or **Full**, tap **Add book** and pick a file.

You can change your mind: each file installs over the other, and your books stay.

### Google Play closed beta

Prosona is in closed testing on Google Play, and new testers are welcome. The voices come with the app.

1. Join the [Prosona Testers group](https://groups.google.com/g/prosona-testers) with the Google account you use on Google Play.
2. Open the pinned post in the group, opt in and install Prosona from Google Play.
3. Keep it installed for 14 days. Google asks for that before an app can open to everyone.

Google Play does not offer it in the United Kingdom and Singapore for now. The APKs from GitHub work anywhere.

If you already have the APK from GitHub and Google Play cannot install over it, save a backup under **Settings → Backup and
restore**, uninstall the app and install it again.

### Adding a voice

You can skip this if you took the file with voices inside.

1. In Prosona, open **Settings → Manage voice packs → Open download page**. Your browser opens the
   [list of voices](https://github.com/k2-fsa/sherpa-onnx/releases/tag/tts-models).
2. Download `sherpa-onnx-supertonic-3-tts-int8-2026-05-11.tar.bz2`. This is the main voice, for all 22 languages.
3. Go back to Prosona, tap **Add voice** and choose the file.

A lighter voice is optional. It reads for a while when the phone is hot or the main voice cannot keep up. Each language
has its own `vits-piper-…` pack in the same list; there is none for Croatian.

### Checking the download

Every APK has a `.sha256` file next to it. On a computer, with both files in one folder, the answer should end in `OK`:

```bash
sha256sum -c Prosona-*.apk.sha256
```

### Updating

Install the new APK over the old one. Your books, places and quotes stay. The app has no internet and cannot look for
updates itself; **Watch → Custom → Releases** on this page tells you about new versions.

**Coming from Dinle?** That was Prosona's name up to v1.5.3. Prosona installs next to it. Make a backup in Dinle, restore
it in Prosona under **Settings → Backup and restore**, then uninstall Dinle.

## Questions

**Does it cost anything?**<br>
No. There is nothing to buy and there are no ads.

**Does it need the internet?**<br>
Only to download the app and, if you want one, a voice. Reading and listening work without it.

**Where do I find books?**<br>
Prosona comes without books. [Standard Ebooks](https://standardebooks.org), [Project Gutenberg](https://www.gutenberg.org)
and [Wikisource](https://wikisource.org) have free, legal ones, and some shops sell EPUB files without copy protection.

**Is it on Google Play?**<br>
Not for everyone yet, but you can [join the closed beta](#google-play-closed-beta). The APK on GitHub is open to all.

**Does it run on an iPhone?**<br>
No, only on Android.

**What if I lose my phone or get a new one?**<br>
Everything is on the phone, and Android's own cloud backup is off. Save a backup now and then with **Settings → Backup and
restore**, keep it somewhere else, and open it on the new phone. Voice packs are not in it.

## Privacy and security

- Your books, notes and reading times stay on the phone. Prosona collects nothing and sends nothing.
- It opens a file only when you pick it, and a folder only when you link it.
- A backup is an ordinary file without encryption. Whoever can open the place where you keep it can read it.
- [`PRIVACY.md`](PRIVACY.md) has the whole policy.

<details>
<summary><b>Technical details</b></summary>

<br>

- The app does not ask for the `INTERNET` permission, so Android gives it no way to open a connection.
- It asks for four: `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK` and `POST_NOTIFICATIONS`. All of
  them are for playing audio. A fifth line, `app.prosona.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, is internal to the app.
- You can check this yourself. `aapt2` comes with the Android SDK build tools:

  ```bash
  aapt2 dump permissions Prosona-*-arm64-v8a.apk
  ```

- The voices are neural models, Supertonic 3 and Piper, and run on the phone with
  [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx).

</details>

## Help and contributing

- **For a bug or an idea,** [open an issue](https://github.com/order-afk/Prosona/issues/new) (you need a free GitHub account).
  Write your phone, its Android version and the language of the book. Everyone can see issues, so do not attach a backup,
  private documents or books that you may not share.
- **For a security problem,** [send a private report](https://github.com/order-afk/Prosona/security/advisories/new).
- **For a translation,** correct the texts in `app/src/main/res/values-*/strings.xml` or tell us in an issue.
- **For code,** read the rules in [`CLAUDE.md`](CLAUDE.md) first and run `scripts/qa-gate.sh`; CI runs the same script. The app
  stays offline, so a change that needs the network will not be merged.

## Development

| Folder | What is in it |
|---|---|
| `core` | Plain Kotlin without Android: turns a book into text, sentences and speakable words |
| `app` | The Android app: Jetpack Compose, Room, Media3 and the speech engine |
| `docs` | [`PLAN.md`](docs/PLAN.md) with the first design, [`specs`](docs/specs) with the decisions since |
| `design` | [Studies for the icon](design/README.md) |

You need JDK 17 or later and the Android SDK with platform `android-37.1`. Point `ANDROID_HOME` at the SDK. The speech
libraries are in `app/libs`, so the NDK is not needed.

```bash
# a debug APK
./gradlew :app:assembleDebug

# what CI runs: offline and architecture checks, unit tests, lint
scripts/qa-gate.sh

# database and PDF tests, on an emulator or a phone
./gradlew :app:connectedDebugAndroidTest
```

A change to sentence splitting or spoken text comes with updated golden files in `core/src/test/resources/golden/`.

The pictures on this page are made from the app with `scripts/readme-pictures.sh`;
[`docs/screenshots`](docs/screenshots/README.md) explains how.

## Legal notice and license

Prosona is free software under the [GNU General Public License, version 3](LICENSE) or, at your option, any later version:
you may use, study, share and change it, and if you pass on a changed version, its source goes along under the same
license. It comes with no warranty. © The Prosona contributors.

The fonts, libraries and icons keep their own licenses, listed in [`licenses.md`](app/src/main/assets/licenses.md) and in the
app under **Settings → Licenses**. Voices, built in or downloaded, have their own terms, and some Piper voices are for
non-commercial use only. Supertonic 3's license forbids impersonating real people and asks you to say so when you share
speech a machine made.
