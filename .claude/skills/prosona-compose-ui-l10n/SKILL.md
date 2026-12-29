---
name: prosona-compose-ui-l10n
description: >-
  Playbook for Prosona's Jetpack Compose screens and EN/TR copy. Trigger on: editing or designing ListenBar,
  ListeningSheet, RhythmSegments, VoiceModeSegments, EngineStatus (RuntimeNotice, EnginePill), ReaderScreen,
  ReaderPager, VoiceCastScreen, SettingsScreen (its four groups, PauseScaleRow, SpeedRow), VoicePackNames,
  ThemeSwatches, Material 3 components or palettes, TalkBack semantics, 200% font-scale layout, SettingsRepository
  preferences the UI reads or writes, SonaDefaultMigration, or app/src/main/res/values and values-tr strings.xml;
  symptoms such as clipped or wrapped labels at large font scale, the listen bar changing height, a slider that
  restarts playback while dragging, TalkBack reading a percentage, a StringResourcesTest failure, a raw model id
  outside Manage voice packs, or old Quality/Eco or Standard/Power Saver wording. Do NOT trigger on: audio, JNI, tempo or actor logic inside PlaybackEngine, AudioTrackSink or ResourceGovernor (use prosona-tts-playback);
  EPUB/PDF parsing or BookCastAnalyzer heuristics (use prosona-epub-pdf-pipeline); release or CI (CLAUDE.md and
  scripts/qa-gate.sh).
---

# Prosona Compose UI & L10n

The UI reads two kinds of truth and must never blur them. The **preference** is what the user chose, held in
`SettingsRepository` and Room. The **runtime** is what really plays now: `PlaybackEngine.runtimeState`. Controls show
the preference. Runtime differences appear as a calm note beside the control and are never written back. Every
screen must also hold its shape at **200% font scale** in both English and Turkish. `CLAUDE.md` covers ViewModel,
StateFlow, Turkish-I and `Locale.ROOT` rules; this skill covers the screen-level contracts.

## Workflow

1. **Find the shared component.** Segmented rows (`VoiceModeSegments`, `RhythmSegments`), `ThemeSwatches` and the
   speed slider constants (`SPEED_RANGE`, `SPEED_INNER_STEPS`, `speedLabel`) are each used in both the Listening
   sheet and Settings, and Voice cast reuses `VoiceModeSegments`. Done when you have listed every call site of the component you change.
2. **Check the API.** Before using a Material 3 or Compose API new to this codebase, query Context7 or inspect the
   resolved Material 3 artifact (`material3` 1.5.0, `composeBom` 2026.12.00 in `gradle/libs.versions.toml`). An
   example is the `SegmentedButton` `contentPadding` parameter the segmented rows rely on. Done when the exact
   signature you call is confirmed.
3. **Design for both axes.** Check the change against the layout rules and the
   `references/accessibility-and-l10n.md` checklist: font scale 1.0 and 2.0, EN and TR, light and dark palette,
   TalkBack. Done when each checklist row is satisfied or explicitly marked NEEDS-DEVICE.
4. **Edit strings in both files at once.** Change `app/src/main/res/values/strings.xml` and
   `app/src/main/res/values-tr/strings.xml` in the same change. Done when `StringResourcesTest` passes.
5. **Run the gate:** `./gradlew :app:testDebugUnitTest :app:lintDebug`, plus `:app:assembleDebug` for resource
   changes. Done when there are no new lint errors.
6. **Report** visual and TalkBack checks as NEEDS-DEVICE, using the adb recipes in the reference file.

## Rule 1: preference vs runtime

- Controls bind to the preference: Narration to the book's `VoiceCastMode`, Rhythm to `Settings.prosodyPreset`,
  Speed to `Settings.speed`.
- **There is no engine control (v1.7.1).** The main voice (Supertonic) is always preferred; the lighter voice (Piper)
  is an automatic safety net (see prosona-tts-playback). Add no engine, Auto-Eco, Save-battery or thermal toggle, and
  no "use the main voice" override on any notice.
- What plays comes from `PlaybackEngine.runtimeState` (`EffectivePlaybackState`). `runtimeNotice(runtime)` turns it
  into a `RuntimeNotice` (`AUTO_HOT`, `AUTO_RUNWAY`, `LOWERED`, `LOWERED_HOT`, `OTHER_ENGINE`), shown as a plain card
  at the top of the Listening sheet. `enginePill(...)` gives the Listen stage's voice button (`SpeakerButton`) its `EnginePill` (`MAIN`, `MAIN_LOWERED`,
  `LIGHTER`, `LIGHTER_AUTO` = "Lighter voice · auto"). The Auto-Eco snackbar has no action.
- A runtime value is never saved, and the UI has no path back to `switchEngine`.
- The Persona fallback note is the shared `PersonaFallback.noteRes()`. The Listening sheet and Voice cast must
  always say the same thing.

## Rule 2: ListeningSheet and Settings hierarchy

- **Listening sheet** (fixed order): runtime notice (if any) → **Narration** (`Sona` | `Persona`, three availability
  states) → **Rhythm** (`Calm` · `Natural` · `Brisk`) → **Speed** → Voice → Sleep → Pronunciation. Persona
  availability comes only from `personaAvailability(...)`: Persona is disabled with `narration_no_cast` in
  `NO_DISTINCT_CAST`, never because of a character count.
- **Settings** is exactly four groups: **Appearance & Reading** (screen layout, colour, app theme, reader theme, text, follow voice) ·
  **Listening & Voices** (default narration, skip cues, Rhythm, Default speed, pause scale, background playback help;
  then the voices card: the safety-net note, one row per engine × language that has a book or its
  own voice pack (`voiceLanguages`), Manage voice packs, Pronunciation) ·
  **Data & Language** (app language, backup) · **About** (licences, version, offline note).
- **No cards on the tabs and in Settings (v1.9.0).** Rows stand on the page: `SettingsGroup` draws the lines between them
  and reaches 16 dp past its column, so a row keeps its own 16 dp side padding. Colour comes in full-width `FloodArea`s,
  square and flat, with `FloodButton` on them. Buttons are `ButtonShape` (8 dp).
- **Raw model ids** (`sherpa-onnx-supertonic-…`, `vits-piper-…`) appear only in Manage voice packs
  (`ui/models/ModelsScreen.kt`). Elsewhere a pack is named by `VoicePackNames.labels(...)`: the Piper speaker
  ("Lessac") or `voice_pack_default`, numbered when repeated.

## Rule 3: layout stability at 200%

- **`ListenBar` is one row, the transport between speed and sleep, and never changes height with playback or sleep.**
  Only an error adds a row, on top, so the transport never moves. The bars float over the text (D14), so no height of
  theirs may move a line of it.
- **The Listen stage's room is decided in `ListenStagePlan.kt`** (pure, dp): the cover shrinks before the brightness and
  volume bars lie down, and goes before a control must be scrolled to. A new part of the stage is measured there too.
  Nothing on it may change height from one speaker or sentence to the next (`speakerBlockHeight`).
- **Never clamp label columns to a rigid width.** `ThemeSwatches` scrolls horizontally (`horizontalScroll`). Each
  swatch is `widthIn(min = 64.dp)` and widens to a one-line label (`maxLines = 1`, `softWrap = false`), so
  "Otomatik" and "Siyah" never clip.
- **A segmented choice is an `AdaptiveSegments`** (`ui/common`), never a bare `SingleChoiceSegmentedButtonRow`. It
  measures the longest word of every option and stacks full-width rows when one would not fit, so no word breaks. It
  also holds the equal-height row and Material 3 1.5.0's label fix (the label is measured at the full width but
  drawn after the check-mark slot). The app's tabs and `ReaderModeBar` are a `NameBar`: names in one fitted size.
- **A line that must stay one line shrinks, it is never cut:** `FittedText`, or `rememberFittedStyle` for a row of labels
  that must share one size (the tab bar). `cramped = true` lets a small label in a fixed place go down to its size at 100%.
  Longer text whose words may not break is `WholeWordText`. New tab content goes
  into `LayoutMatrixTest.SURFACES` with its widest state.
- **Speed and sleep share what the three transport buttons leave**; sleep is the moon alone while it is off, with its
  words under it when set, and always with its full `contentDescription`.

## Rule 4: sliders and TalkBack

- A slider that affects synthesis holds a **local draft** and **commits once**:
  - `var draft by remember(saved) { mutableFloatStateOf(saved) }`;
  - `onValueChange` updates only the draft;
  - `onValueChangeFinished` commits if it changed.
  Committing per drag step rewrites DataStore and restarts the sentence via `restartAt`. `PauseScaleRow`
  and `SpeedRow` (Settings) and `SpeedSection` (Listening sheet) all follow this.
- Give it `Modifier.semantics { stateDescription = label }`, with the label formatted using `Locale.ROOT` (`"%.2f×"`
  for pause, `"%.1f×"` for speed). TalkBack then says "1.25×", not a raw percentage.
- The Listen stage's volume bar is the phone's `STREAM_MUSIC`, in the phone's own steps, and never a volume of the app's.
  Give a slider with few steps its `steps`: TalkBack moves by a twentieth, which can round back to the same step.
- **Motion** (spec v1.9 §5.2): half a second at a change, nothing in between. Read the animated value in the draw phase
  (`Canvas`, `graphicsLayer`), never in composition. "Remove animations" ends a Compose animation in the next frame by itself.
- Decorative icons get `contentDescription = null` when the label already names the action.

## Rule 5: ReaderPager split turns

Both split-turn `LaunchedEffect`s in `ReaderPager` include `prosodyPreset` in their keys, next to `speed` and
`listen.status`. A Rhythm change restarts the sentence at a new tempo, so the pending turn must be re-planned. Any
new input to the turn estimate becomes a key too.

## Rule 6: EN / TR terminology

- The user-facing terms are: `Sona` / `Persona` (both languages); `Calm` / `Natural` / `Brisk` = `Sakin` / `Doğal` /
  `Akıcı`; `Main voice` / `Lighter voice` = `Ana ses` / `Hafif ses` (v1.7.1); `Manage voice packs` = `Ses
  paketlerini yönet`. Safety-net copy says the device is warm or playback is kept smooth, never "Piper",
  "Supertonic", "Eco" or "Power Saver".
- The resource **keys** keep legacy names (`engine_quality`, `engine_eco`, `cast_mode_single`, `cast_mode_multi`,
  `narration_fallback_power_saver`). Change values, never keys. `StringResourcesTest` rejects `Quality` / `Eco` /
  `Standard` / `Power Saver` (and the Turkish words) in any value, and engine or model names outside `voices_*` /
  `reject_*`.
- There are 22 book languages: never list them inline, open the shared `LanguageSheet` (`bookLanguageOptions`).
- Never add a string per book language: pass `LanguageProfile.endonym` to a template (`pron_scope_global`). Book languages
  (`BookLanguage`, rows in `core/.../language/LanguageProfiles.kt`) and UI languages (`AppLanguage`, `values-*`,
  `locales_config`) are separate lists: 22 and 26 of them, since Urdu, Bengali, Nepali and Swahili are interface only.
  `StringResourcesTest` finds translations by folder.
- Write calm, inclusive copy: say what happens and that the user's choice stands. Avoid alarm and blame.
- `StringResourcesTest` rules are summarised with their exact keys in `references/accessibility-and-l10n.md`.

## Rule 7: preferences the UI writes

- Add a preference to `Settings`, `Keys`, `toSettings()` and `write(...)` in
  `app/src/main/java/app/dinle/data/SettingsRepository.kt`. Unknown or missing values read the default (enum by name
  with a fallback).
- `SonaDefaultMigration` (`FLAG_KEY = "sona_default_migrated_v1"`) runs once and sets the global
  `defaultVoiceCastMode` to `SINGLE_VOICE`. `write(...)` always re-stamps the flag, so a Persona chosen or restored
  later survives. Keep the flag written on every path, backup restore included. Never re-run the migration, and
  never touch Room per-book modes from it.
- A preference exported to backups is a nullable additive field on `BackupPreferences`. Older payloads keep their
  bytes and hash.

## Rule 8: three directions

`ui/common/LayoutDirections.kt` is the only place that sets a layout direction. Say which one a new element belongs to:

- **The UI's** (Android, from the app language): every screen, sheet and dialog. Inside the reader canvas,
  `UiDirection` returns to it (go-to-page dialog, return chip, the `9 / 40` counter).
- **The book's** (`LanguageProfile.isRtl`, via `BookDirection`): pages, swipe, `tapZone`, `ReaderBlock` bars, the page
  scrubber, the Read-mode progress bar and the generated cover. Never derive it from the UI.
- **Time's** (`MediaDirection`, always left to right, Material's rule for media): the transport (speed and sleep
  included) and the audio progress in `ListenBar`, the Listen stage and Easy view. Their icons are never `autoMirrored`.

TalkBack reads a window left to right unless a traversal group says otherwise (Material's `Surface` is not one):
`DinleTheme` sets it for the app; every `AlertDialog` / `Dialog` needs `Modifier.readInLayoutDirection()`.

A book's title in the chrome takes `forBookText()`, a figure such as `1.2×` takes `forFigures()`, a hand-drawn progress
bar goes through `progressSpan`. Tests: `LayoutDirectionsTest`, `RtlAuditTest`, `HighlightGeometryTest`.

## Rule 9: Easy view

Easy view (v1.9.0 spec §6, `ui/easy`) is a second set of bodies over the same hosts and ViewModels. `Settings.easyView` says
which one is shown; the app reads it from `AppContainer.openingView`, so the first frame is already right.

- **The coloured area is the one to press.** One `EasyTone.MAIN` action per screen, the largest thing on it (the Journal's two
  doors share it); everything else is `PALE` or `PLAIN`. Every picture has a word, except in a top bar and on a panel.
- Build with `EasyArea` (picture and word share a bounded area), `EasyFill` (the main area takes what the rest leaves, and the
  screen scrolls before anything is cut), `EasyRow` and `EasyChoice`. Touch targets are at least 56 dp.
- Sizes follow the window: `easyTall()` (640 dp), `easyRoomy()` (720 dp), `easyWide()` (on its side).
- In the reader the bars never hide, Listen, Sync and Read share one page box, and pages always turn.
- A new Full view feature needs no Easy twin: "Switch to full view" is the way to it. A new **setting** must make sense in both.
- Every Easy screen goes into `EasySurfaces.ALL` in its widest state: `LayoutMatrixTest` reads it in every UI language,
  `EasyScreensTest` on six phone sizes. Behaviour is in `EasyViewTest`.
- `null` in `Settings.screenLayout` means nobody has chosen; `write(...)` leaves the key out. Never store a default there.
- With `null` and an empty library the app opens on the first launch's question (§7, `ui/start/FirstLaunch.kt`). A test that
  starts `MainActivity` without books has to store a layout first, or it waits for tabs that never come.
- After a visible change, make the README and store pictures again: `docs/screenshots/README.md`.

## Key file map

| Concern | File |
|---|---|
| Dock, the shared transport (`Controls`), `LARGE_FONT_SCALE` | `app/src/main/java/app/dinle/ui/reader/ListenBar.kt` |
| Listen stage and its room | `app/src/main/java/app/dinle/ui/reader/ReaderListenStage.kt`, `ListenStagePlan.kt` |
| Brightness and volume bars; the phone's media volume | `app/src/main/java/app/dinle/ui/reader/LevelBar.kt`, `MediaVolume.kt` |
| Who is speaking: button, masks and book, their motion | `app/src/main/java/app/dinle/ui/reader/SpeakerButton.kt`, `SpeakerIcons.kt`, `SpeakerMotion.kt` |
| Listening sheet, `RuntimeNoticeCard`, `SpeedSection`, speed constants | `app/src/main/java/app/dinle/ui/reader/ListeningSheet.kt` |
| `RuntimeNotice`, `EnginePill` | `app/src/main/java/app/dinle/ui/reader/EngineStatus.kt` |
| Rhythm row and help strings | `app/src/main/java/app/dinle/ui/reader/RhythmSegments.kt` |
| Segmented choices that stack instead of breaking a word | `app/src/main/java/app/dinle/ui/common/AdaptiveSegments.kt` |
| Language picker (app and book language): list, pinning and search | `app/src/main/java/app/dinle/ui/settings/LanguageSheet.kt`, `app/src/main/java/app/dinle/ui/settings/LanguageChoices.kt` |
| Narration row, fallback notes | `app/src/main/java/app/dinle/ui/cast/VoiceModeSegments.kt` |
| Voice cast screen | `app/src/main/java/app/dinle/ui/cast/VoiceCastScreen.kt` |
| Persona availability and fallback | `app/src/main/java/app/dinle/ui/cast/VoiceCastViewModel.kt` |
| Reader host and pager | `app/src/main/java/app/dinle/ui/reader/ReaderScreen.kt`, `app/src/main/java/app/dinle/ui/reader/ReaderPager.kt` |
| Reader state | `app/src/main/java/app/dinle/ui/reader/ReaderViewModel.kt` |
| Settings (four groups), `SpeedRow`, `PauseScaleRow` | `app/src/main/java/app/dinle/ui/settings/SettingsScreen.kt` |
| Settings state, `setSpeed` | `app/src/main/java/app/dinle/ui/settings/SettingsViewModel.kt` |
| Friendly voice-pack labels | `app/src/main/java/app/dinle/ui/common/VoicePackNames.kt` |
| Manage voice packs (the only raw ids) | `app/src/main/java/app/dinle/ui/models/ModelsScreen.kt` |
| Easy view: areas and bars; tabs; reader; More, sleep, voices | `app/src/main/java/app/dinle/ui/easy/EasyArea.kt`; `EasyNow.kt`, `EasyLibrary.kt`, `EasyJournal.kt`; `EasyReader.kt`, `EasyListen.kt`; `EasyMore.kt` |
| Tabs: top bar, tab bar, coloured areas | `app/src/main/java/app/dinle/ui/common/TabTopBar.kt`, `Flood.kt`, `ThinBar.kt`, `app/src/main/java/app/dinle/ui/navigation/MainShell.kt` |
| Status-bar icons over the book's colour | `StatusBarOnFlood` in `app/src/main/java/app/dinle/ui/theme/SystemBars.kt` |
| Place, percent and time left of a book | `app/src/main/java/app/dinle/domain/library/BookPlace.kt` |
| Theme swatches | `app/src/main/java/app/dinle/ui/common/ThemeSwatches.kt` |
| Pages and the book's colour | `app/src/main/java/app/dinle/ui/theme/Theme.kt`, `Color.kt`, `BookColors.kt`, `ScreenSeed.kt`; the rule is `core/.../cover/CoverColors.kt` |
| Covers for books without one | `app/src/main/java/app/dinle/ui/common/GeneratedCover.kt`, `CoverDesign.kt` |
| Preferences, `SonaDefaultMigration`, `withAutomaticSafetyNet` | `app/src/main/java/app/dinle/data/SettingsRepository.kt` |
| String gate | `app/src/test/java/app/dinle/StringResourcesTest.kt` |

## References

- `references/accessibility-and-l10n.md`: the palette and contrast map, the StringResourcesTest rule table, the
  protected Turkish keys, the 200% / TalkBack device checklist and the UI tests to run.
