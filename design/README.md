# Brand studies

Open [`brand-preview.html`](brand-preview.html) in a browser. It needs no server and no network. It shows the
earlier icon, four concepts for a new one and two layouts for the Google Play feature graphic.

**Locked: concept D and layout 2 (halftone).** The app icon and `docs/assets/logo.svg` use concept D; store images use both. Concepts A, B and C and layout 1 stay only as a record.

| Concept | Idea |
|---|---|
| `concept-a` | An open spread on ink. The gutter and one curve leave a P between the pages. |
| `concept-b` | A bound cover in charcoal. Its terracotta ribbon is the tallest bar of a waveform. |
| `concept-c` | The earlier open book as a linoprint. Its lines bend into arcs around a copper centre. |
| `concept-d` | An open book on warm charcoal: parchment prose with one lit terracotta line facing a terracotta voice page, over a light lower page stack. |

## Export

This writes `play-icon-512.png` and `feature-graphic-1024x500.png`, with their SVGs, to `design/export/concept-d/`, which
Git ignores:

```bash
scripts/export-brand-assets.sh concept-d
```

The feature graphic is layout 2 unless `--feature 1` asks for the title page; `--feature 2-tr` is layout 2 in Turkish. The script uses `rsvg-convert`, `resvg`,
Inkscape or Playwright, whichever it finds, and says what to install if there is none.

The artwork is in `brand-preview.html` itself: the shapes in the SVG with the id `masters`, the colours in the JSON with
the id `tokens`. Change it there, and the page and the exports follow. The lettering is outlined, so changing the words
means outlining them again.

## Concept D in the app

The launcher icon is concept D, drawn on the 108 dp canvas with everything inside the 66 dp circle that no mask cuts (farthest point: 30.5 of 33 dp):

- `ic_launcher_background.xml` and `ic_launcher_foreground.xml` in `app/src/main/res/drawable/` carry the page's paths
  and colours. `ic_launcher_monochrome.xml`, for themed icons, uses the single-layer open spread without the lower page stack, with the prose lines and voice bars cut out.
- `ic_launcher.png` and `ic_launcher_round.png` in `mipmap-mdpi` to `mipmap-xxxhdpi` are the same art, for tools that
  want a bitmap. Android 8 and later, all the app supports, uses the adaptive icon in `mipmap-anydpi`.

These are copies: a change to concept D on the page has to be made in them too.

The notification icon, `ic_stat_dinle.xml`, is a 24 dp cut of the single-layer open spread: three prose lines on the left page and three voice bars on the right, thickened so every bar and gap stays distinct at 24 dp.

The colours are in the app's Paper and Night palettes (`Color.kt`):

| Colour | Paper (light) | Night (dark) |
|---|---|---|
| Parchment `#E9E0CF` (icon `#F2E9D8`) | raised containers, text on dark | text, inverse surface |
| Charcoal `#292521` (icon `#231F1B`) | text, inverse surface | raised containers, text on the accent |
| Terracotta `#CF5F33` (icon `#D46134`) | deepened to `#9D4725` | lightened to `#E3845F` |

Terracotta itself is 3.0:1 on parchment and 3.9:1 on charcoal, under the 4.5:1 that text needs. It stays as it is only in
the artwork. Sepia and AMOLED keep their own colours.

## The store images

In `fastlane/metadata/android/en-US/images/` and `tr-TR/images/`:

- `icon.png` is the export above, the same in both: `scripts/export-brand-assets.sh concept-d --out design/export/en`.
- `featureGraphic.png` is the picture of the README, drawn by `scripts/readme-artwork.py` in each language. The page's
  layout 2 stood there up to v1.9.1.
- `phoneScreenshots/` come from `scripts/frame-screenshots.py --set play`.
