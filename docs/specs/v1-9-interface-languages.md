# v1.9: Nepali, Bengali, Urdu and Swahili in the interface

Status: built. order-afk's decision, 2026-12-29: these four come before v1.9.0.

## 1. Scope

The app's own words, the store listings and the READMEs. `AppLanguage` has 26 languages now; `BookLanguage` keeps its 22,
because a book language needs an edit to the frozen `Contracts.kt`, a normalizer, sentence marks and a voice that can read it.

What a reader of these languages gets today:

| | Nepali, Bengali, Swahili | Urdu |
|---|---|---|
| Interface | Every screen | Every screen, right to left |
| A book in the language | Opens and can be read | The same; its pages turn from right to left once its language is set to Arabic |
| Reading it aloud | No: Prosona takes the book for an English one | No |

The listings and the release notes say so in plain words.

![Now, Listen, Easy view, the first launch and the Journal in Nepali, Bengali, Urdu and Swahili](v1-9/languages.jpg)

## 2. Decisions

- **Terms.** One word per idea, the same on every screen: the three reader modes, Easy and Full, shelf, bookmark, quote.
  Prosona, Sona and Persona stay in Latin letters.
- **Figures.** Android writes `%d` in Devanagari figures for Nepali and in Bengali ones for Bengali; Urdu and Swahili get
  Latin ones. `CalendarText.kt` gives the Journal's calendar the same figures, which java.time does not do by itself.
  Machine numbers (`1.0×`, `MB`) stay Latin everywhere, as before.
- **Weekdays.** Unicode's one-letter days for Urdu and Swahili are the English ones, so these two have their own.
- **Direction.** Urdu goes the way Arabic does (`ldrtl`). Lines that begin with a Latin name carry an RLM and file endings
  an LRM, as in `values-ar`.
- **Font.** Hanken Grotesk has no Devanagari, Bengali or Arabic letters, so Nepali, Bengali and Urdu use the phone's font.
  Swahili uses Hanken Grotesk.

## 3. Checks

- `StringResourcesTest`: every key, placeholder and plural; retired and banned words; plain color names.
- Fit: `FontAdvances` measures Bengali and Urdu now. The layout, dock and function audits read all 26 at 100% and 200%.
- `CalendarTextTest`, `StoreMetadataTest`, `AppLanguageTest`, `LanguageChoicesTest`.

## 4. Open

- No native speaker has read the four translations. Corrections go into `values-*/strings.xml` and
  `fastlane/metadata/android/*` of that language.
- NEEDS-DEVICE: Urdu in the phone's own font. Some phones draw it in Nastaliq, which is taller and slants; look at Now,
  the tab bar and Settings at the largest text size.
