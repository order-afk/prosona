#!/usr/bin/env python3
"""Draws the pictures of the READMEs and the Play listing that are not plain screens, in English and in Turkish.

    docs/assets/readme/hero-<en|tr>.webp      glasses left on a book, and the phone reading the marked sentence on
    docs/assets/readme/steps-<en|tr>.webp     the three steps from a file to a voice, cut from real screens
    docs/assets/readme/button-<en|tr>.svg     the download button
    docs/assets/readme/beta-<en|tr>.svg       the button to the closed beta on Google Play
    docs/assets/social-preview.png            for GitHub: Settings, Social preview
    fastlane/metadata/android/<locale>/images/featureGraphic.png    the wide picture of the Play listing

Every screen in them is a capture from docs/screenshots/raw/ (StoreScreenshotsTest); only the book, the glasses and the
sound wave are drawn. The ground takes the colour of the book on the screen, as the app does. Run from the repository
root (Python 3, Pillow, fontTools and Chrome or Chromium; CHROME names another browser):

    python3 scripts/readme-artwork.py
"""

from __future__ import annotations

import base64
import io
import math
import os
import shutil
import subprocess
import sys
import tempfile
from collections import Counter
from pathlib import Path

try:
    from fontTools.pens.svgPathPen import SVGPathPen
    from fontTools.pens.transformPen import TransformPen
    from fontTools.ttLib import TTFont
    from fontTools.varLib.instancer import instantiateVariableFont
    from PIL import Image
except ImportError:
    sys.exit("readme-artwork.py needs Pillow and fontTools. Install them with: python3 -m pip install Pillow fonttools")

ROOT = Path(__file__).resolve().parent.parent
RAW = ROOT / "docs/screenshots/raw"
OUT = ROOT / "docs/assets/readme"
SOCIAL = ROOT / "docs/assets/social-preview.png"
LOGO = ROOT / "docs/assets/logo.svg"
FONT = ROOT / "app/src/main/res/font/hanken_grotesk_variable.ttf"

LANGUAGES = ("en", "tr")
DP = 390  # the width of a capture in the app's own units

INK = "#14171f"
PAPER = "#fdfcf9"
LINE = "#cfd2dc"
WAVE = "#ffb489"
BUTTON = "#9d4725"
BUTTON_EDGE = "#7c3518"
TAP = "#e2551f"

BUTTON_TEXT = {
    "en": ("Download the APK", "Free, for Android 8.0 or later"),
    "tr": ("APK’yı indirin", "Ücretsiz, Android 8.0 ve üstü"),
}
BETA = "#292521"
BETA_EDGE = "#8a7868"
BETA_TEXT = {
    "en": ("Join the closed beta", "Free, on Google Play"),
    "tr": ("Kapalı betaya katılın", "Ücretsiz, Google Play’de"),
}
# In a 64 high button, around x = 38: an arrow into a tray, and a test flask. The
# flask is ours: Google's badge may only stand for a link to the store page, and may not be changed.
ARROW = '<path d="M38 17v20m-9-9 9 9 9-9M27 46h22" fill="none" stroke="#fff" stroke-width="3.4" stroke-linecap="round" stroke-linejoin="round"/>'
FLASK = (
    f'<path d="M28.6 37.5h18.8l3.6 6.6q1.8 4.4-2.8 4.4H27.8q-4.6 0-2.8-4.4Z" fill="{WAVE}"/>'
    '<path d="M31 15.5h14M33.5 15.5v12.5L25 44.1q-1.8 4.4 2.8 4.4h20.4q4.6 0 2.8-4.4L42.5 28V15.5" '
    'fill="none" stroke="#fff" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>'
    f'<circle cx="36" cy="43" r="1.9" fill="{BETA}"/><circle cx="41.5" cy="40.5" r="1.4" fill="{BETA}"/>'
)
SOCIAL_TEXT = ("Who reads to you", "when your eyes", "are tired?")
FEATURE_TEXT = {
    "en": SOCIAL_TEXT,
    "tr": ("Gözleriniz", "yorulunca kitabı", "size kim okur?"),
}
LOCALES = {"en": "en-US", "tr": "tr-TR"}

Colour = tuple[int, int, int]
Box = tuple[float, float, float, float]

# The steps, in dp of a capture: how much of each screen is shown, and what a line is drawn around.
STEP_HEIGHT = 370.0
NOW_TOP = 124.0
ADD: Box = (285, 11, 327, 53)
LISTEN: Box = (17, 295, 226, 361)


# ------------------------------------------------------------------------------------------------------ captures


def capture(language: str, name: str) -> Image.Image:
    path = RAW / language / f"{name}.png"
    if not path.is_file():
        sys.exit(f"{path.relative_to(ROOT)} is missing: docs/screenshots/README.md says how to take it")
    with Image.open(path) as image:
        return image.convert("RGB")


def hex_of(colour: Colour) -> str:
    return "#%02x%02x%02x" % colour


def shade(colour: Colour, amount: float) -> str:
    """[colour] mixed with black (below 0) or white (above 0)."""
    end = 255 if amount > 0 else 0
    return hex_of(tuple(round(c + (end - c) * abs(amount)) for c in colour))


def marked(page: Image.Image) -> tuple[str, Box]:
    """The colour behind the spoken sentence and where it stands, in dp. It is the page's most used tint."""
    small = page.resize((DP, round(page.height * DP / page.width)), Image.Resampling.NEAREST)
    pixels = small.load()
    # Between the bars of the reader; the sliders above and below are tinted too.
    rows = range(round(small.height * 0.14), round(small.height * 0.76))
    tints = Counter(c for y in rows for x in range(DP) if min(c := pixels[x, y]) > 190 and max(c) - min(c) > 12)
    if not tints:
        sys.exit("no marked sentence on the Sync capture")
    tint = tints.most_common(1)[0][0]
    spots = [(x, y) for y in rows for x in range(DP) if pixels[x, y] == tint]
    xs, ys = [x for x, _ in spots], [y for _, y in spots]
    return hex_of(tint), (min(xs), min(ys), max(xs), max(ys))


def blank(page: Image.Image, y: float) -> float:
    """The middle of the first empty stripe from [y] down, in dp, so that a cut does not go through a line of text."""
    scale = page.width / DP
    empty: list[int] = []
    for row in range(round(y * scale), page.height):
        if len(page.crop((0, row, page.width, row + 1)).getcolors(page.width)) == 1:
            empty.append(row)
        elif empty:
            return (empty[0] + empty[-1]) / 2 / scale
    return y


def picture(image: Image.Image) -> str:
    data = io.BytesIO()
    image.save(data, "PNG")
    return "data:image/png;base64," + base64.b64encode(data.getvalue()).decode()


def cut(page: Image.Image, box: Box) -> Image.Image:
    scale = page.width / DP
    return page.crop(tuple(round(v * scale) for v in box))


# ------------------------------------------------------------------------------------------------------- drawing


def lines(x: float, y: float, widths: list[float], step: float, sentence: range, tint: str) -> str:
    """Lines of a printed page as bars; those of [sentence] are marked the way the app marks them."""
    drawn = []
    for i, width in enumerate(widths):
        top = y + i * step
        if i in sentence:
            drawn.append(f'<rect x="{x - 6}" y="{top - 6}" width="{width + 12}" height="{step - 2}" rx="4" fill="{tint}"/>')
        drawn.append(f'<rect x="{x}" y="{top}" width="{width}" height="6" rx="3" fill="{INK if i in sentence else LINE}"/>')
    return "".join(drawn)


def book(tint: str, dark: str) -> str:
    """An open book from above, its spine at 0,0, 372 wide and 262 high, with a pair of glasses left on it."""
    left = lines(-160, -92, [132, 126, 134, 118, 130, 124, 72, 0, 132, 128, 134, 96], 17, range(0), tint)
    right = lines(26, -92, [134, 128, 132, 60, 0, 134, 126, 132, 104, 0, 130, 88], 17, range(5, 9), tint)
    return f"""
  <path d="M-192-124 Q-96-140 0-124 Q96-140 192-124 V138 Q96 122 0 138 Q-96 122-192 138 Z" fill="{dark}"/>
  <path d="M0-120 Q-92-138-184-122 V126 Q-92 110 0 128 Z" fill="{PAPER}"/>
  <path d="M0-120 Q92-138 184-122 V126 Q92 110 0 128 Z" fill="{PAPER}"/>
  <path d="M0-120 Q-5-121-9-122 V126 Q-5 127 0 128 Z" fill="#e6e5e6"/>
  <path d="M0-120 Q3-120 5-121 V127 Q3 127 0 128 Z" fill="#f1f0f0"/>
  {left}{right}
  <g transform="translate(-92 34) rotate(-9)">
    <g fill="none" stroke="#000" stroke-opacity=".16" stroke-width="8" transform="translate(5 8)">{frame_of_glasses()}</g>
    <g fill="#ffffff" fill-opacity=".34" stroke="{INK}" stroke-width="8" stroke-linecap="round">{frame_of_glasses()}</g>
  </g>"""


def frame_of_glasses() -> str:
    return (
        '<path d="M-84-14 L-70-74 Q-67-84-58-82" fill="none" stroke-width="7"/>'
        '<path d="M84-14 L70-74 Q67-84 58-82" fill="none" stroke-width="7"/>'
        '<rect x="-84" y="-32" width="70" height="60" rx="27"/><rect x="14" y="-32" width="70" height="60" rx="27"/>'
        '<path d="M-14-8 Q0-20 14-8" fill="none"/>'
    )


def wave(start: tuple[float, float], end: tuple[float, float], heights: list[float]) -> str:
    """Bars of sound from one point to another, on a line that leaves and arrives level."""
    drawn = []
    for i, height in enumerate(heights):
        t = i / (len(heights) - 1)
        x, y = start[0] + (end[0] - start[0]) * t, start[1] + (end[1] - start[1]) * (3 * t * t - 2 * t**3)
        drawn.append(f'<rect x="{x - 4:.1f}" y="{y - height / 2:.1f}" width="8" height="{height}" rx="4"/>')
    return f'<g fill="{WAVE}">{"".join(drawn)}</g>'


def phone(page: Image.Image, x: float, bottom: float, width: float, height: float, name: str) -> str:
    """The capture in a plain body; whatever is above the picture is simply out of it."""
    return f"""
  <rect x="{x - 9}" y="{bottom - height - 9}" width="{width + 18}" height="{height + 18}" rx="36" fill="{INK}"/>
  <clipPath id="{name}"><rect x="{x}" y="{bottom - height}" width="{width}" height="{height}" rx="28"/></clipPath>
  <image href="{picture(page)}" x="{x}" y="{bottom - height}" width="{width}" height="{height}" clip-path="url(#{name})"/>"""


def scene(language: str, width: float, height: float) -> str:
    """The idea of the README in one picture: the eyes rest, the sentence goes on as a voice."""
    page = capture(language, "03-sync-light")
    tint, spot = marked(page)
    screen = 280.0
    tall = screen * page.height / page.width
    x, bottom = width - 40 - screen, height - 44
    sentence = bottom - tall + (spot[1] + spot[3]) / 2 * screen / DP
    # The book lies a little lower than the sentence on the phone, so that the wave has a way to go.
    size, turn = 0.9, math.radians(-6)
    middle = (34 + 192 * size, height * 0.53)
    end = (180 * size, 18 * size)  # of the marked lines, from the spine
    start = (middle[0] + end[0] * math.cos(turn) - end[1] * math.sin(turn), middle[1] + end[0] * math.sin(turn) + end[1] * math.cos(turn))
    heights = [10, 18, 32, 22, 50, 78, 54, 96, 62, 40, 56, 26, 14]
    return f"""
  <g transform="translate({middle[0]} {middle[1]}) rotate(-6) scale({size})">{book(tint, shade(ground_of(language), -0.45))}</g>
  {phone(page, x, bottom, screen, tall, "screen")}
  {wave(start, (x - 24, sentence), heights)}"""


def ground_of(language: str) -> Colour:
    """The colour that the app took from the cover of the book in hand."""
    return capture(language, "01-now-light").getpixel((8, 8))


def hero(language: str) -> str:
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="840" height="520" viewBox="0 0 840 520">
  <rect width="840" height="520" rx="20" fill="{hex_of(ground_of(language))}"/><clipPath id="all"><rect width="840" height="520" rx="20"/></clipPath>
  <g clip-path="url(#all)">{scene(language, 840, 520)}</g></svg>"""


def steps(language: str) -> str:
    """Add, listen, follow: three cuts of real screens, each as wide as the phone, with a line around what to tap."""
    ground = shade(ground_of(language), -0.5)
    sync = capture(language, "03-sync-light")
    _, spot = marked(sync)
    top = blank(sync, (spot[1] + spot[3]) / 2 - STEP_HEIGHT / 2)
    cards: tuple[tuple[Image.Image, Box | None], ...] = (
        (cut(capture(language, "04-library-light"), (0, 0, DP, STEP_HEIGHT)), ADD),
        (cut(capture(language, "01-now-light"), (0, NOW_TOP, DP, NOW_TOP + STEP_HEIGHT)), LISTEN),
        (cut(sync, (0, top, DP, top + STEP_HEIGHT)), None),
    )
    size, gap = 248.0, 24.0
    scale, drawn = size / DP, []
    for i, (image, target) in enumerate(cards):
        x, y, tall = 24 + i * (size + gap), 64.0, STEP_HEIGHT * scale
        drawn.append(
            f'<clipPath id="c{i}"><rect x="{x}" y="{y}" width="{size}" height="{tall:.1f}" rx="14"/></clipPath>'
            f'<image href="{picture(image)}" x="{x}" y="{y}" width="{size}" height="{tall:.1f}" clip-path="url(#c{i})"/>'
        )
        if target:
            left, up, right, down = (v * scale for v in target)
            drawn.append(
                f'<rect x="{x + left:.1f}" y="{y + up:.1f}" width="{right - left:.1f}" height="{down - up:.1f}" rx="{min(right - left, down - up, 34) / 2:.1f}" '
                f'fill="none" stroke="{TAP}" stroke-width="4.5"/>'
            )
        drawn.append(f'<circle cx="{x + 14}" cy="{y - 16}" r="23" fill="{WAVE}" stroke="{ground}" stroke-width="5"/>')
        drawn.append(f'<g transform="translate({x + 14} {y - 7})" fill="{INK}">{outline(str(i + 1), 25, 800, centred=True)[0]}</g>')
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="840" height="320" viewBox="0 0 840 320">
  <rect width="840" height="320" rx="20" fill="{ground}"/>{"".join(drawn)}</svg>"""


def social() -> str:
    logo = "data:image/svg+xml;base64," + base64.b64encode(LOGO.read_bytes()).decode()
    question = "".join(f'<g transform="translate(64 {252 + 54 * i})">{outline(line, 44, 700)[0]}</g>' for i, line in enumerate(SOCIAL_TEXT))
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="1280" height="640" viewBox="0 0 1280 640">
  <rect width="1280" height="640" fill="{hex_of(ground_of("en"))}"/>
  <image href="{logo}" x="64" y="64" width="92" height="92"/>
  <g fill="#fff"><g transform="translate(180 128)">{outline("Prosona", 54, 800)[0]}</g>{question}</g>
  <g transform="translate(424 56)">{scene("en", 840, 584)}</g></svg>"""


def feature(language: str) -> str:
    """The question and the scene, for Play: 1024x500 without rounded corners, words clear of the edges Play may cut."""
    logo = "data:image/svg+xml;base64," + base64.b64encode(LOGO.read_bytes()).decode()
    question = "".join(f'<g transform="translate(56 {262 + 46 * i})">{outline(line, 34, 700)[0]}</g>' for i, line in enumerate(FEATURE_TEXT[language]))
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="500" viewBox="0 0 1024 500">
  <rect width="1024" height="500" fill="{hex_of(ground_of(language))}"/>
  <image href="{logo}" x="56" y="92" width="84" height="84"/>
  <g fill="#fff"><g transform="translate(158 151)">{outline("Prosona", 48, 800)[0]}</g>{question}</g>
  <g transform="translate(352 0) scale(.8)">{scene(language, 840, 625)}</g></svg>"""


# ---------------------------------------------------------------------------------------------------------- text


def outline(text: str, size: float, weight: int, centred: bool = False) -> tuple[str, float]:
    """[text] as one path and its width: GitHub loads no font for a picture."""
    font = instantiateVariableFont(TTFont(FONT), {"wght": weight})
    glyphs, letters, scale = font.getGlyphSet(), font.getBestCmap(), size / font["head"].unitsPerEm
    names = [letters[ord(character)] for character in text]
    width = sum(glyphs[name].width for name in names) * scale
    pen, x = SVGPathPen(glyphs, ntos=lambda v: f"{v:.2f}".rstrip("0").rstrip(".")), -width / 2 if centred else 0.0
    for name in names:
        glyphs[name].draw(TransformPen(pen, (scale, 0, 0, -scale, x, 0)))
        x += glyphs[name].width * scale
    return f'<path d="{pen.getCommands()}"/>', width


def button(text: tuple[str, str], drawing: str, fill: str, edge: str) -> str:
    big, small = text
    (top, top_width), (below, below_width) = outline(big, 22, 700), outline(small, 13.5, 500)
    width = round(72 + max(top_width, below_width) + 26)
    label = f"{big}. {small}"
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="64" viewBox="0 0 {width} 64" role="img" aria-label="{label}">
  <title>{label}</title>
  <rect x="1" y="1" width="{width - 2}" height="62" rx="14" fill="{fill}" stroke="{edge}" stroke-width="2"/>
  {drawing}
  <g fill="#fff"><g transform="translate(68 31)">{top}</g><g transform="translate(68 49)">{below}</g></g>
</svg>
"""


# -------------------------------------------------------------------------------------------------------- output


def browser() -> str:
    names = ("google-chrome", "google-chrome-stable", "chromium", "chromium-browser", "chrome")
    found = os.environ.get("CHROME") or next((path for name in names if (path := shutil.which(name))), None)
    if not found:
        sys.exit("readme-artwork.py needs Chrome or Chromium. Install one, or set CHROME to its program file")
    return found


def render(svg: str, width: int, height: int, scale: int) -> Image.Image:
    with tempfile.TemporaryDirectory() as folder:
        page, shot = Path(folder, "page.html"), Path(folder, "shot.png")
        page.write_text(f"<!doctype html><meta charset=utf-8><style>*{{margin:0}}svg{{display:block}}</style>{svg}", encoding="utf-8")
        subprocess.run(
            [
                browser(), "--headless=new", "--no-sandbox", "--hide-scrollbars", "--default-background-color=00000000",
                f"--force-device-scale-factor={scale}", f"--window-size={width},{height}", f"--user-data-dir={folder}/profile",
                f"--screenshot={shot}", page.as_uri(),
            ],
            check=True, capture_output=True, timeout=120,
        )
        with Image.open(shot) as image:
            return image.convert("RGBA").crop((0, 0, width * scale, height * scale))


def save(image: Image.Image, path: Path, **options: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, **options)
    print(f"  {path.relative_to(ROOT)}  {image.width}x{image.height}  {path.stat().st_size // 1024} KB")


def main() -> int:
    webp = {"quality": 88, "method": 6}
    for language in LANGUAGES:
        save(render(hero(language), 840, 520, 2), OUT / f"hero-{language}.webp", **webp)
        save(render(steps(language), 840, 320, 2), OUT / f"steps-{language}.webp", **webp)
        wide = ROOT / "fastlane/metadata/android" / LOCALES[language] / "images/featureGraphic.png"
        save(render(feature(language), 1024, 500, 1).convert("RGB"), wide, optimize=True)
        (OUT / f"button-{language}.svg").write_text(button(BUTTON_TEXT[language], ARROW, BUTTON, BUTTON_EDGE), encoding="utf-8")
        (OUT / f"beta-{language}.svg").write_text(button(BETA_TEXT[language], FLASK, BETA, BETA_EDGE), encoding="utf-8")
    save(render(social(), 1280, 640, 1).convert("RGB"), SOCIAL, optimize=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
