# Changelog

All notable changes to Prosona are listed here. The format is based on
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

This file starts with v1.8.0. Earlier notes are in [`docs/releases`](docs/releases) and on the
[GitHub Releases](https://github.com/order-afk/Prosona/releases) page.

## [Unreleased]

## [1.9.1] - 2026-12-29

### Changed

- A new app icon: an open book with text on one page and a sound wave on the other. The themed icon, the notification and the
  store pictures match.

## [1.9.0] - 2026-12-29

### Added

- The app takes its color from the cover of the open book. Settings → Color goes back to one fixed color; anyone who had
  picked an accent keeps it.
- New covers for books that have none: the first letter, very large, in one of eight bright colors.
- Now has two large buttons: Listen starts the voice where you left off, Read opens the page in silence. A book you have
  just added waits there for you.
- Listen has two tall bars beside the cover, brightness and volume. Volume is the phone's own, so the bar and the volume keys
  always agree. On small phones and at large text sizes the bars lie flat under the chapter's progress.
- Listen shows who is speaking. In Persona the masks of comedy and tragedy trade places when the character changes; in Sona
  a book turns a page at every new paragraph. With animations turned off in Android they change without moving.
- Easy view: large buttons and few words, for anyone who reads little, sees poorly or has a small phone. The colored area is
  the one to press. It has screens of its own for Now, Library, Journal, Listen, Sync and Read, with a text size of its own.
  Settings → Screen layout turns it on and off, and the book, the place and the voice carry on.
- The first launch asks how the screen should look, Easy or Full, once and only while there are no books. The app's language
  can be changed on the same screen.
- The interface in Nepali, Bengali, Urdu and Swahili, 26 languages in all, with store listings to match. Urdu runs from
  right to left. The voices still read books in 22 languages.
- Backups keep the screen layout and Easy view's text size.
- Import several books at once: pick any number of EPUB and PDF files. A bar shows how far it is and can stop it, and a
  summary lists what was added, what was there already and what could not be read.
- Link a book folder and tap Sync to add its new books, subfolders included. Sync only adds: a file that leaves the folder
  never takes a book, position, bookmark or quote with it. A book you removed stays away until you import it yourself.

### Changed

- The app's own pages are plain white and near-black instead of cream and brown. Paper, Sepia, Night and Black in the reader
  stay as they were; Auto follows the app.
- A new look for Now, Library, Journal and Settings: large areas in the book's color and plain lists instead of rounded
  cards. The mini-player shows the time left in the chapter.
- Listen fills the screen with the book's color, says how many minutes are left in the chapter, and names Contents, Bookmark
  and Quote under their icons. On a phone held sideways every control fits without scrolling.
- In Sync the controls are one row: speed, previous, play, next and sleep. The voice's name is in Listen and in Listening.
- In the Library every book has a thin bar in its own color, filters are tabs, and the plus adds a book.
- The streak and the daily goal live in the Journal; Now keeps today's minutes. Voices moved from the top bar into Settings.
- The interface is set in Hanken Grotesk. Russian, Ukrainian, Hindi, Nepali, Bengali, Arabic and Urdu
  use the phone's own font.
- The Library's title stands where Now's and Journal's do, instead of sliding up as you scroll.
- The blue, green and red accents have names of their own in every language: Indigo, Pine and Claret in English.
- The reader is full screen: in Read and Sync the text fills the display, and a tap shows or hides the controls together
  with the clock and battery. The text never moves when they do.
- In Sync with scrolling, a tap no longer selects a sentence. Long-press it for "Listen from here", bookmarks and quotes.
- With automatic brightness on, the reader's slider shows the phone's own level, and it follows Android's brightness curve.

### Fixed

- Leafing through one book while another is read aloud could lose the latest place in one of them.
- The Journal's calendar writes the year in the figures of the app's language.
- A bookmark added in Listen shows at once instead of at the next sentence.
- The Now tab could open scrolled past the book in hand, most of all with large text.
- The Library and the Journal no longer show an empty shelf or a zero for a moment when first opened.
- On a phone held sideways, the buttons on Now no longer need scrolling.
- Words no longer break in the middle at large text sizes in color names, the Journal and the import bar.
- Listen on narrow phones (360 dp): the next-sentence button was cut off and Play was squeezed beside the cover. The cover
  now stands above the controls, and makes itself smaller so that every control fits.
- In landscape at large text sizes, the Sync controls no longer leave the text almost no room.
- The brightness slider no longer jumps back under the finger, and phones that keep an app's brightness after it closes
  (HyperOS 4) get their own level back when you leave a book.
- Turkish numbers soften before a vowel suffix: "4'e" is read as "dörde" and "4'ü" as "dördü", not "dörte" and "dörtü".

## [1.8.1] - 2026-12-24

### Added

- Persona finds the characters in plays from Standard Ebooks. Plays already in the library are analysed again.
- A second APK, `Prosona-v1.8.1-with-voice.apk`, and the Google Play version come with the main voice and two lighter
  English voices built in. The standard APK stays as small as before.

### Changed

- New app icon, themed icon and notification icon: a bound book whose bookmark is part of a waveform.
- The light and dark themes take the icon's parchment, charcoal and terracotta. Sepia and AMOLED keep their colours.
- Clearer voice screens: voice packs, voice cast, the Listening sheet and the no-voices banner.
- Store listings in all 22 languages describe the lighter voice as an automatic stand-in, not a mode to choose, and use
  the new icon and feature graphic.

### Fixed

- The Amber (Ochre) accent is darker in the light themes, so its text reaches a contrast of 4.5:1 in dialogs.

## [1.8.0] - 2026-12-23

### Added

- Twenty more book and voice languages, for 22 in total: Spanish, German, French, Portuguese, Indonesian, Vietnamese,
  Swedish, Danish, Finnish, Italian, Dutch, Polish, Czech, Hungarian, Croatian, Romanian, Ukrainian, Russian, Hindi and
  Arabic join English and Turkish. The main voice (Supertonic 3) reads all of them from the pack already installed.
  Lighter Piper voices are accepted for all but Croatian. Automatic Persona casting stays limited to English and Turkish.
- The app's interface in all 22 languages, with a searchable language picker, and store listings to match.
- Right-to-left support for Arabic: page direction, tap zones, page scrubber, highlights and cover follow the book, and
  the menus follow the app language. Arabic PDFs are read in the right order, and search ignores harakat and tatweel.
- Listen, Sync and Read modes in the reader.
- Cyrillic letters in the Literata font, and a note in the font picker when the phone's font fills in missing letters.
- An automated release QA suite, run by hand: screens at two font scales, right-to-left layout, TalkBack order, PDFs and
  recognised speech in 22 languages. CI checks its voice settings on every pull request.
- A manually started workflow that builds and verifies the Google Play bundle (`.aab`) of an existing tag. The bundle
  keeps all 22 interface languages in the base APK.

### Changed

- Skipping, Stop and the sleep timer silence the old sentence at once, without waiting for the running synthesis call.
- Preparing a sentence for speech skips the rules it cannot need. The resulting text is identical.
- CI actions run on Node 24, and a dependency snapshot is submitted on every push to `main`.

### Fixed

- The main voice garbled digits in 19 of the new languages; it now receives numbers as words.
- The Ukrainian lighter voice came out as noise because it was given phonemes; it now receives letters.
- The main voice stalled and repeated words in long Vietnamese sentences; its tempo is now corrected by text length.
- TalkBack reads Arabic rows and dialogs in right-to-left order.
- Labels in the player dock, Settings and segmented buttons are no longer cut or broken inside a word at large font
  sizes, and stacked segments keep 48 dp touch targets.

### Security

- Vulnerable build-time libraries (among them BouncyCastle, Guava and jose4j) are raised to fixed versions. They are not
  part of the app.

[1.9.1]: https://github.com/order-afk/Prosona/compare/v1.9.0...v1.9.1
[1.9.0]: https://github.com/order-afk/Prosona/compare/v1.8.1...v1.9.0
[1.8.1]: https://github.com/order-afk/Prosona/compare/v1.8.0...v1.8.1
[1.8.0]: https://github.com/order-afk/Prosona/compare/v1.7.1...v1.8.0
