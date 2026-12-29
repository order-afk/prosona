# Prosona v1.9.0: Cover Colour and Easy View

**Target version:** `v1.9.0`. The release waits for this work (order-afk, 2026-12-28).
**Status:** the look is approved by order-afk (2026-12-28); all six phases of §9 are built.
**Scope:** a new look for every main screen, in which the screen takes its colour from the open book's cover, and an
optional second layout, Easy view, with very large buttons and little text.

Lines marked *(call)* were settled while writing and can still be changed.

---

## 1. Why

- The app still looks machine-made: cream, serif titles, a terracotta accent and rows of identical rounded cards.
- One design has to suit everyone. order-afk's main audience is people in countries where internet and books are hard to
  come by, often on small, cheap phones. Some read little. Some are old, or have low vision or limited dexterity.
- Free classics come with a cover or with none. The cover is the one thing on screen that belongs to the reader, so it
  should set the mood.

**Success:** someone who has never used a reading app opens a book and starts listening without help. Nobody who uses
the app today loses a feature.

### Not in this work

- New interface languages: they have a spec of their own, [v1-9-interface-languages.md](v1-9-interface-languages.md).
- New book languages, which need an edit to the frozen `Contracts.kt` and order-afk's explicit yes.
- The other explored directions (stage, chat, radio and the rest).
- 32-bit phones, tablet layouts, new fonts for reading.

### What would make it a failure

- Easy view becomes a second app that drifts away from the first.
- A cover produces a screen on which text cannot be read.
- Colour gets in the way while reading.

## 2. Preserved invariants

- `Contracts.kt`, `TtsContracts.kt`, Room v5 and `TEXT_PIPELINE_VERSION = 2` stay as they are. No permission and no
  network code is added.
- No new library. Colour extraction is our own pure Kotlin in `:core`.
- Playback, segmentation, positions and the reader's highlight timing do not change. Only drawing does.
- The reader's four page themes (Paper, Sepia, Night, Black) keep their colours. The cover colour only reaches the
  highlight, the buttons and the progress line there. **Auto**, which follows the app, gets the app's new plain pages.
- Transport and audio progress stay left to right in every language (`MediaDirection`).

## 3. Approaches considered

| Question | Options | Choice |
|---|---|---|
| Where the colour comes from | a. our own rule in `:core`; b. `androidx.palette`; c. Android's dynamic colour | **a.** No dependency, runs in JVM tests, and it can promise contrast for every input. (b) returns swatches but promises no contrast. (c) follows the wallpaper and needs Android 12 |
| How Easy view is built | a. its own screen bodies over the same ViewModels; b. today's screens with larger sizes; c. a separate app | **a.** (b) keeps every control and only makes the crowding bigger. (c) splits the library and doubles the releases |

## 4. Cover colour

### 4.1 The rule (`:core`, pure Kotlin)

Input: the cover scaled to 48 × 72 pixels. Work in OKLCH (L 0..1, C, hue in degrees).

**Seed**

1. Skip pixels with `C < 0.045` or `L < 0.12`. When fewer than 6% of all pixels remain, the cover is **grey**.
2. Put the rest in 18 hue bins of 20°. A pixel weighs `C³`, and 0.25 of that when its hue is 55..115: old paint and old
   paper are brown and yellow everywhere, so any other real colour should win. (It was 0.3 until the app ran on the 36
   covers: at that weight the shrinking of the picture alone turned *A Study in Scarlet* from claret to yellow.)
3. The seed is the weighted mean L, C and hue of the heaviest bin. Grey uses L 0.40, C 0.03, hue 265.

**Light theme**

- When the seed is not grey and `L < 0.68`, `C = min(C × 1.15, 0.20)`: darkening dulls a colour.
- **Bright** when not grey and either `L ≥ 0.68` or the hue is 72..118. A darkened yellow is mud, so yellow is always
  light.
  - Bright: flood `L = max(L, 0.80)`, `C = clamp(C, 0.09, 0.16)`, text `#14171F`.
  - Otherwise: start at `min(L, 0.56)`; lighten while white text has more than 9.3:1, then darken until it has 7:1.
    Text is white.
- `accent` (coloured text and bars on white): the flood, or for a bright flood the same hue from `min(L, 0.60)` darkened
  to 5.8:1.
- `tint` (pale surface and highlight): `L 0.93, C = min(C, 0.045)`.

**Dark theme**

- A hue of 72..118 becomes 65: brown, not olive.
- Flood: from `L 0.42, C = min(C, 0.13)`, darkened until white text has 11:1.
- `accent`: from `L 0.60, C = min(C, 0.13)`, lightened to 7:1 on `#15161A`. `tint`: `L 0.27, C ≤ 0.05`. Highlight:
  `L 0.36, C ≤ 0.08`.

**The page.** The app itself has two plain pages, white (`#FFFFFF`, ink `#14171F`) and near-black (`#15161A`, ink
`#F1F2F5`); AMOLED stays pure black. The numbers above are for those two. On the reader's own papers the flood is the same;
`accent` keeps its contrast against that page, and `tint` and highlight keep their distance from it: 0.07 of L below a light
page, 0.07 and 0.16 above a dark one, with a floor of 0.24 and 0.31 on pure black. The sentence that is tapped, not read,
is a plain grey, so the two never look alike.

**Both:** secondary text on the flood is the flood's text colour mixed 30% towards the flood, less when that would fall
under 5:1. The unfilled part of a bar is the flood mixed 28% towards its text colour. Out-of-gamut colours lose chroma
in steps of 0.004.

### 4.2 Reference values

| Seed | L, C, hue | Flood | Text | Accent | Tint | Dark flood | Dark accent | Dark highlight |
|---|---|---|---|---|---|---|---|---|
| blue | 0.42, 0.14, 266° | `#2342A3` | `#FFFFFF` | `#2342A3` | `#DEE8FF` | `#1D3580` | `#7DA0F4` | `#293B67` |
| red | 0.54, 0.18, 18° | `#B20533` | `#FFFFFF` | `#B20533` | `#FDE0E0` | `#751424` | `#EE8489` | `#60292D` |
| green | 0.64, 0.13, 124° | `#4A6000` | `#FFFFFF` | `#4A6000` | `#E1EECD` | `#314101` | `#8EAC4A` | `#34440C` |
| pink | 0.77, 0.09, 4° | `#F0A6B7` | `#14171F` | `#925061` | `#FFDEE5` | `#642739` | `#D58D9E` | `#5F2938` |
| yellow | 0.81, 0.15, 79° | `#F4B43A` | `#14171F` | `#865D00` | `#F8E5C7` | `#5A3200` | `#DC9242` | `#593301` |
| dark olive | 0.40, 0.07, 95° | `#D0BE79` | `#14171F` | `#554703` | `#F1E8C7` | `#56340E` | `#C29A75` | `#56340E` |
| grey | none | `#404858` | `#FFFFFF` | `#404858` | `#DEE8FD` | `#343C4C` | `#98A2B5` | `#353D4D` |

Allow ±2 per channel in tests: rounding differs between implementations.

A Python prototype of this rule was run on 1,981 seeds spread over the whole range and on 36 public-domain covers from
Standard Ebooks. Text on the flood never fell under 7:1, and no other text pair fell under 4.5:1.

![The rule on 36 real covers](v1-9/real-covers.jpg)

### 4.3 In the app

- The seed is computed off the main thread, once per cover, and kept beside the cover file, not in Room. It carries a
  rule version, so a later change of the rule recomputes it. It goes when the cover goes. Backups do not carry it.
- A book without a cover gets a generated cover: its title, author and first letter, very large, in a colour chosen from
  the title and author exactly as `coverClothIndex` does now, with a livelier set of colours.
- The colour follows the book in the player. With nothing playing, it is the book on Now. With no book at all, it is the
  accent.
- **Settings → Colour:** *From the book's cover* (default) or one fixed accent, with the eight names of today. Someone
  who has picked an accent other than Terracotta keeps it *(call)*. Terracotta itself says nothing: `write(...)` stores
  the accent with every settings change, so most people have it stored without having chosen it. On new installs the
  accent behind "no book yet" is Indigo instead of Terracotta *(call)*. Picking one of the eight is what fixes the colour;
  there is no second switch. The eight go through the rule of §4.1 like a cover does.
- The reader shows its own book's colour, whichever book the rest of the app shows.
- A cold start waits for the book's colour, at most 0.7 s, so that no other colour flashes first.

## 5. Full view

![Full view](v1-9/full-view.jpg)

| Screen | What changes |
|---|---|
| Now | The upper part is the cover's colour: cover, percent, time left in the chapter, title, and **Listen** and **Read** as real buttons. Below: today's goal as one line, then the desk as covers (§5.3) |
| Library | Covers without cards, each with a thin bar in its own colour. Same filters, shelves and spine view (§5.3) |
| Listen | The whole screen in the cover's colour. **Brightness** and **volume** are two tall bars in the space beside the cover, above the voice (§5.1). Contents, bookmark and quote stay below; the sun button of #81 goes |
| Sync, Read | The page stays plain. Highlight, progress line and play button take the colour |
| Journal | The streak on the cover's colour, then totals, month, saved sentences and finished books, without cards |
| Settings | Plain rows with dividers instead of cards. New at the top: **Screen layout** |
| Mini-player | A strip in the cover's colour |

- Interface type: Hanken Grotesk (OFL, 133 KB variable), bundled once. It has no Cyrillic, Devanagari or Arabic, so
  Russian, Ukrainian, Hindi, Nepali, Bengali, Arabic and Urdu keep the system font. Literata stays the
  default for books and leaves the interface.
- `ic_spark` goes. Persona gets the two theatre masks (§5.2).
- Corners: 8 dp on buttons, none on colour areas. No cards with shadows.

### 5.1 The two bars in Listen

order-afk's request (2026-12-28): use the empty space above the voice name; long and slim, but not too thin.

- Each bar is 28 dp wide with a 48 dp touch area, as tall as the space above the voice allows, and fills from the foot. The
  icon (sun, loudspeaker) stands under it. Always visible: no button opens or closes them.
- Brightness is the reader's own brightness of #81: same value, same limits, same way back to the phone's.
- Volume is the phone's media volume *(call)*, so the bar and the volume keys always agree. It needs no
  permission; Android refuses only a change that would switch Do Not Disturb, and that refusal is caught. On a device
  whose volume is fixed (`isVolumeFixed`) the bar is not drawn.
- Where the two do not fit beside the cover (narrow or low phones, large text), they lie flat below the chapter's
  progress, at the same thickness *(call)*. On a phone on its side they stand between the cover and the words (§5.4).
- TalkBack: two sliders named Brightness and Volume, with a percentage.
- Easy view keeps its large Brightness button and has no volume bar *(call)*: the phone's own keys do that.

### 5.2 Who is speaking

![Persona's masks trading places, and Sona's page turning](v1-9/speaker-icons.jpg)

**Persona** (order-afk's request, 2026-12-28): the masks of comedy and tragedy, one in front of the other. When the character
changes, the one behind comes to the front.

- Comedy stays on the left and tragedy on the right. The front one is full size and bright, the back one smaller and dim.
- The change takes 0.52 s: the masks part (0.19 s), trade depth while they do not touch, and close (0.33 s). The name and
  the voice fade over at the same moment.
- It follows `activeSpeaker`, so at most once per sentence, and only when the speaker is another one. The narrator counts
  as a speaker. A change that arrives during the motion is taken into it; motions never queue.
- Which mask is in front says nothing about the character or the mood *(call)*.

**Sona** (order-afk's choice, 2026-12-28): an open book. At the start of a new paragraph one page turns (0.56 s). The other
drawing, a single calm mask whose mouth moves, was left out: too close to Persona.

**Both:** nothing moves between changes, while paused, or off screen, so a cheap phone pays for half a second at a time.
With animations removed in the phone's settings the icon changes at once. TalkBack reads the new name when the control is
focused and never announces the change by itself, which would talk over the book.

### 5.3 What the tabs settled while they were built

- **Listen** opens the reader on the Listen stage and starts the voice at the saved place, once per press: a rotation, or an
  app brought back by the system, never starts talking. **Read** opens a silent page. While the book plays the first
  button is Pause, while it is paused Resume. The cover and the title open the book as before.
- Before any book was opened, the newest one waits on Now, so that the first book somebody adds has its Listen button. It
  also gives the app its colour *(call)*.
- On a window at least 600 dp wide (a phone on its side) the words and the buttons stand beside the cover.
- The status bar's icons follow the text on the coloured area, not the theme.
- Library: a finished book has a full bar and a tick instead of the word "Finished", which is too long for a third of a
  phone in half of the languages *(call)*. The options dots stay beside the bar: a long press alone is hard to find. "Add
  book" is the plus in the top bar. At 150% text and above there are two columns.
- Voices has no button of its own on the tabs any more. It is in Settings, and in a strip under the book while no voice is
  installed *(call)*.
- Journal: the split by mode and language and the daily goal stay, below the finished books.
- The tab bar has names without pictures, all in one size, the largest at which the longest is whole.
- Settings rows are plain on every sub-screen too. **Screen layout** comes with Easy view (phase 5): before that it would
  have nothing to switch.

### 5.4 What the reader settled while it was built

- **Room.** The controls come first, then the bars, then the cover: a lower screen takes from the cover before the bars lie
  down, and a cover lower than 72 dp goes. From 130% text on the bars always lie flat: 96 dp beside the cover is too narrow
  for large letters.
- The voice under the bars keeps room for a name of two lines while Persona reads, so the bars do not jump from one speaker
  to the next. They are a little shorter for it than in the drawing: 159 dp instead of 203 on a 390 dp phone, 183 with Sona.
- The sun under the brightness bar is the reader's own switch: a tap goes back to the phone's brightness and shows "A".
- A standing bar follows the first touch. A flat one lies in a page that may scroll, so it waits for a finger that goes
  along it or lifts again, and a finger that scrolls past changes nothing.
- On a phone on its side Contents, bookmark and quote stand in the top bar, and nothing has to be scrolled to *(call)*.
- Listen's top bar has only Back and the Listening sheet. Search and Text & theme are about the page and stay in Sync and
  Read.
- The minutes left and the bar count from the reading place before the first Play, not from an empty bar.
- **Sync** has one row: speed, previous, play, next and sleep. The voice's name left it; it is on the Listen stage and in
  the Listening sheet, where "Lighter voice · auto" still says that nobody chose it. The switch itself is announced as
  before. A set sleep timer says when under the moon *(call)*.
- An error adds a row on top of Sync's dock. The transport does not move, and neither does the text, which has run under the
  controls since issue #75.
- The play button has the colour of the coloured area in both themes, as on Now and in the mini-player.
- Listen, Sync and Read are the app's own tab bar: names without pictures, all in one size.

## 6. Easy view

![Easy view](v1-9/easy-view.jpg)

**One rule: the coloured area is the one to press.** Everything else is plain or pale.

| Screen | Contents |
|---|---|
| Now | Cover, title, time left. **Listen** fills most of the screen, **Read** below it |
| Library | Two columns of tiles, each in its own book's colour, with percent and a bar |
| Listen | **Pause** fills the middle; Back and Forward; Speed, Sleep, Brightness, More |
| Sync | Large text. The spoken sentence is dark on a highlight, the rest is quieter. Back, **Pause**, Forward |
| Read | Large text, A− and A+, Back and **Forward** for pages |
| More | Contents, Add bookmark, Save sentence, Change voice, Text and theme, Switch to full view |
| Journal | The streak as one number, the last seven days as ticks, today's goal, bookmarks, finished books |

- It shares ViewModels, settings, positions and voices with Full view. Switching keeps the book, the place and playback.
- Every icon has a word. Colour never carries meaning alone.
- Touch targets are at least 56 dp; the main action is the largest thing on the screen.
- Text starts at 28 sp in the reader and at least 16 sp elsewhere. The reader's size here is its own setting, so
  switching does not disturb the size chosen in Full view *(call)*.
- On a short screen (under 640 dp) the cover goes first, then sizes shrink. Pause stays the largest. Checked in the
  drawings at 320 × 568.
- Everything Easy view leaves out (search, go to page, voice cast, pronunciation, rhythm) is one tap away through
  "Switch to full view", and in Settings.

Easy view does not replace TalkBack, Switch Access or the system font size. It has to work with all three.

### 6.1 Names

English *Full* / *Easy*, Turkish *Tam* / *Kolay*. Not "Standard": `StringResourcesTest` keeps that word for the engine
choice retired in v1.7.1.

### 6.2 What Easy view settled while it was built

- **Same ViewModels, other bodies.** Now, Library, Journal and the reader keep one host each, with its pickers, sheets and
  messages; only the bars and the body are Easy view's (`ui/easy`). A switch changes one setting and nothing else.
- **Sizes.** An area shares its height between a picture and a word. The word comes first: it shrinks to its line, and two
  words stand on two lines before they get small. The picture takes the rest and goes last. Where even that is not enough
  (200% on a small phone) the screen scrolls; no word is ever cut.
- From 720 dp of height on, the book and the streak are as large as drawn. Between 640 and 720 dp they give way, so that
  the coloured button stays the largest thing.
- **On its side** a phone has no height for areas over each other: they stand beside each other, and in Sync and Read the
  page has the whole height with the buttons at its end.
- Four dp of the page's own colour separate the Library's tiles, which the drawing sets edge to edge: two books of one
  colour, or one fixed colour for the app, would run into each other *(call)*.
- A finished book says 100%. "Finished" is too long for a tile in half of the languages.
- **Listen and the modes share a word.** The button in the reader says Play and Pause; "Listen" there would be the name of
  the mode one bar below. On Now it stays Listen, because it opens Listen *(call)*.
- Without a voice the large button says Get voices and opens them, on Now and in the reader. A Play that cannot speak is a
  dead end for somebody who does not read messages.
- **Listen, Sync and Read share one page.** Their bars never hide and take the same height, so a change of mode moves no
  word. Easy view always turns pages, whatever Full view does, or Back and Forward would have nothing to turn.
- **Sync** draws the sentence heard a second time in ink over the quieter text, so no line breaks anew. A paused sentence
  stays lit: it is where the voice goes on. A stopped voice says why over the foot of the page.
- Back and Forward turn the pages in the book's direction; the transport is left to right in every UI, as in Full view.
- **Speed** and **Brightness** take the row of four's place, with a cross to leave. **Sleep** and **Change voice** are pages
  of large rows. Sleep offers Off, 15, 30 and 60 minutes and End of chapter; the rest is in the Listening sheet.
- In **More**, Add bookmark and Save sentence say so when it is done, and a second press takes it back.
- The text size is 20 to 44 sp in steps of 4, starting at 28. Settings and Text & theme change the size of the layout in use.
- The words for the reader's sheets (Contents, Text & theme, Listening) are Full view's: Easy view opens the same ones.

## 7. First launch

![First launch](v1-9/first-launch.jpg)

- One question, "How should the screen look?", with Easy and Full as two large areas, each with a small picture. A tap
  chooses and continues. Below, the interface language, which opens the existing `LanguageSheet`.
- Asked once: when no choice is stored **and** the library is empty. People who update with books in their library are
  not interrupted; they stay in Full view and find the choice in Settings *(call)*.
- Easy comes first because the people who need it are the least likely to look for it *(call)*.
- Back leaves the app and asks again next time. TalkBack reads the question first, then each choice with its
  description.
- Then Now with no book: "Add a book" as the one large action.

### 7.1 What the first launch settled while it was built

- **Whether to ask is decided once, when the app starts** (`openingView`). Removing the last book in the middle of a session
  asks nothing. The question and the answer are one flow, so nobody who picks Easy sees Full view for a moment first.
- **The answers look alike.** Both take one size of word and picture, measured from the longer one, and split the height
  evenly. The picture shrinks first. Where a word would not fit beside it (200% on a phone) both go without.
- With large text the question itself gets smaller, down to two lines, so that both answers and the language stay on the
  screen. On the smallest phones at 200% it scrolls.
- **On its side** the question and the language share the first column and the answers stand beside it. That column is one
  traversal group: TalkBack reads the language before the answers, not after them.
- The language row names the language on the screen in its own words ("Türkçe"), not "System default", which would tell a
  newcomer nothing. On a phone in a language without a translation it says English.
- The small pictures mirror in a right-to-left UI, except the play triangle.

### 7.2 Pictures for the READMEs and the stores

- `StoreScreenshotsTest` draws the captures with the app itself, in English and Turkish, and `scripts/frame-screenshots.py`
  frames them. A redesign no longer needs an evening with a phone and adb. They show no status bar and no real voice; the
  guide in `docs/screenshots/README.md` says so.
- Store pictures are flat pages in the colours of the captures, with captions in the interface font, instead of the cream
  and brown ones. The icon, the feature graphic and the badges keep the brand's colours *(call)*.

## 8. Settings and backup

| Preference | Values | Default | Backup |
|---|---|---|---|
| Screen layout | not chosen, Full, Easy | not chosen, treated as Full | nullable, additive |
| Colour source | Cover, Accent | Cover, or Accent when the stored accent is not Terracotta | nullable, additive |
| Easy view text size | as today's reader size | large | nullable, additive |

`write(...)` must leave "not chosen" out of the store instead of writing a default, or first launch never asks. Older
backups keep their bytes and hash. An unknown value reads as the default. A backup without any colour (v1.3 to v1.6.0)
leaves this phone's choice alone; it used to bring Terracotta back, the only look those versions had, which is gone.

## 9. Phases

Each phase is one PR that leaves `main` usable.

1. **Colour rule** in `:core` with its tests; seeds computed and stored in `:app`. Nothing visible yet.
2. **Theme:** book colours beside the Material scheme, the interface font, Settings → Colour, new generated covers.
3. **Full view, tabs:** Now, Library, Journal, Settings, mini-player, empty states.
4. **Full view, reader:** Listen, Sync, Read.
5. **Easy view:** the setting, then its seven screens.
6. **First launch**, then README, screenshots, store pictures and the v1.9.0 notes in 22 languages.

## 10. Checks

- `:core`: the reference values of §4.2; contrast over a grid of seeds in both themes; grey, single-colour and
  transparent covers.
- `PaletteContrastTest` and `AccentPaletteSchemeTest` extended to book colours.
- `LayoutMatrixTest` for both layouts: 320 × 568 to 412 × 915, font scale 1.0 and 2.0, and every interface language.
- `RtlAuditTest`: Easy view mirrors, transport does not.
- `StringResourcesTest`: new keys in all 22 languages.
- Switching layout during playback: no gap in the sound, same sentence.
- Backup: a v1.8.1 file restores unchanged; a new file restores both choices.
- `EasyScreensTest`: every Easy screen from 320 × 568 to 412 × 915 and on its side, at 100% and 200%; every button at
  least 56 dp and on the screen, the main one the largest. `EasyViewTest`: what the buttons do, in the real app.
- `OpeningViewTest` and `FirstLaunchTest`: who is asked, that nobody is asked twice, and that Back leaves the app.
- **NEEDS-DEVICE:** TalkBack through first launch, Now, Listen and Sync in Easy view; 200% font; Paper in sunlight and
  Night in the dark; the Poco X7 Pro.
- **NEEDS-PEOPLE:** at least two or three people who read little, are old or have low vision start a book in Easy view
  without help. The drawings are a guess until then.
