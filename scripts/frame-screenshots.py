#!/usr/bin/env python3
"""Frames captures of the app for the READMEs and the store listings.

Reads docs/screenshots/raw/<en|tr>/ and writes, for each language:

    docs/screenshots/dist/readme/<en|tr>/                  two screens side by side, each in a plain phone frame on a
                                                           clear background, in the light and in the dark theme
    fastlane/metadata/android/<locale>/images/phoneScreenshots/   1.jpg to 8.jpg, 1080x1920, each with a short caption

A capture that is missing is reported, never drawn. Run from the repository root (Python 3 and Pillow):

    python3 scripts/frame-screenshots.py --list
    python3 scripts/frame-screenshots.py

docs/screenshots/README.md says how to make the captures.
"""

from __future__ import annotations

import argparse
import functools
import sys
from dataclasses import dataclass
from pathlib import Path

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    sys.exit("frame-screenshots.py needs Pillow. Install it with: python3 -m pip install Pillow")

ROOT = Path(__file__).resolve().parent.parent
RAW = ROOT / "docs/screenshots/raw"
README = ROOT / "docs/screenshots/dist/readme"
FASTLANE = ROOT / "fastlane/metadata/android"
CAPTION_FONT = ROOT / "app/src/main/res/font/hanken_grotesk_variable.ttf"
CAPTION_WEIGHT = 800
LOCALES = {"en": "en-US", "tr": "tr-TR"}

Colour = tuple[int, int, int]

# The app's own page and ink; every other colour in a store picture is read from the captures.
WHITE: Colour = (255, 255, 255)
INK: Colour = (20, 23, 31)
BODY: Colour = (20, 23, 31)
RIM: Colour = (104, 109, 122)

MIN_WIDTH = 720
README_SCREEN_WIDTH = 520
PLAY_SIZE = (1080, 1920)
PLAY_MARGIN = 60
PLAY_SCREEN_BOX = (690, 1500)
CAPTION_SIZE = 82
CAPTION_LEADING = 94
SMOOTH = 4  # masks are drawn this much larger, then reduced

# Every capture, and what is on it. StoreScreenshotsTest writes these names.
CAPTURES: dict[str, str] = {
    "01-now-light": "the Now tab in the colour of the book in hand",
    "01-now-dark": "the same, dark theme",
    "02-listen-light": "Listen, playing, in the colour of another book",
    "02-listen-dark": "the same, dark theme",
    "03-sync-light": "Sync, playing: the spoken sentence is marked",
    "03-sync-dark": "the same, dark theme",
    "04-library-light": "the Library tab, as covers",
    "04-library-dark": "the same, dark theme",
    "05-easy-now": "Easy view: the Now tab",
    "05-easy-now-dark": "the same, dark theme",
    "06-easy-sync": "Easy view: Sync, playing",
    "06-easy-sync-dark": "the same, dark theme",
    "07-themes": "the Text & theme sheet over a page",
    "07-themes-dark": "the same, dark theme",
    "08-first-launch": "the question of the first launch",
    "09-journal-light": "the Journal tab with an example month",
    "09-journal-dark": "the same, dark theme",
    "10-read-light": "Read: the page without audio controls",
    "10-read-dark": "the same, dark theme",
}
# What the READMEs show, one pair for each kind of reader. Hero and steps come from readme-artwork.py.
README_PAIRS: dict[str, tuple[str, str]] = {
    "listen-light": ("02-listen-light", "03-sync-light"),
    "listen-dark": ("02-listen-dark", "03-sync-dark"),
    "easy-light": ("05-easy-now", "06-easy-sync"),
    "easy-dark": ("05-easy-now-dark", "06-easy-sync-dark"),
    "read-light": ("10-read-light", "07-themes"),
    "read-dark": ("10-read-dark", "07-themes-dark"),
    "library-light": ("04-library-light", "09-journal-light"),
    "library-dark": ("04-library-dark", "09-journal-dark"),
}


@dataclass(frozen=True)
class Picture:
    """One store picture. [ground] is a capture whose top left pixel colours the page, None for the app's ink."""

    capture: str
    ground: str | None
    caption: dict[str, tuple[str, str]]


# In the order of the listing. A store shows the first three before anyone scrolls.
PICTURES: tuple[Picture, ...] = (
    Picture("01-now-light", "05-easy-now", {"en": ("The cover colours", "your screen"), "tr": ("Rengi kitabınızın", "kapağı verir")}),
    Picture("02-listen-light", "02-listen-light", {"en": ("Books read aloud,", "without internet"), "tr": ("Sesli okuma,", "internet olmadan")}),
    Picture("03-sync-light", "01-now-light", {"en": ("Follow the voice,", "sentence by sentence"), "tr": ("Okunan cümleyi", "gözünüzle izleyin")}),
    Picture("05-easy-now", "01-now-light", {"en": ("Easy view:", "very large buttons"), "tr": ("Kolay görünüm:", "kocaman düğmeler")}),
    Picture("06-easy-sync", "05-easy-now", {"en": ("Large text,", "one clear sentence"), "tr": ("Büyük yazı,", "belirgin cümle")}),
    Picture("04-library-light", "02-listen-light", {"en": ("EPUBs and PDFs", "on one shelf"), "tr": ("EPUB ve PDF’ler", "aynı rafta")}),
    Picture("07-themes", "05-easy-now", {"en": ("Fourteen fonts,", "five reading themes"), "tr": ("On dört font,", "beş okuma teması")}),
    Picture("04-library-dark", None, {"en": ("Dark themes", "for the night"), "tr": ("Geceye uygun", "koyu temalar")}),
)


class CaptureError(Exception):
    """A capture that cannot be framed; the message says what to do."""


@functools.cache
def caption_font() -> ImageFont.FreeTypeFont:
    font = ImageFont.truetype(str(CAPTION_FONT), CAPTION_SIZE)
    font.set_variation_by_axes([CAPTION_WEIGHT])
    return font


def rounded_mask(size: tuple[int, int], radius: float) -> Image.Image:
    big = Image.new("L", (size[0] * SMOOTH, size[1] * SMOOTH), 0)
    ImageDraw.Draw(big).rounded_rectangle((0, 0, big.width - 1, big.height - 1), radius * SMOOTH, fill=255)
    return big.resize(size, Image.Resampling.LANCZOS)


def load(path: Path, crop_top: int, crop_bottom: int) -> Image.Image:
    with Image.open(path) as opened:
        image = opened.convert("RGB")
    if image.width >= image.height:
        raise CaptureError(f"{path.name} is {image.width}x{image.height}: hold the phone upright, the capture must be portrait")
    if image.width < MIN_WIDTH:
        raise CaptureError(f"{path.name} is {image.width} px wide: it needs at least {MIN_WIDTH}, so capture it on the phone itself")
    if image.height - crop_top - crop_bottom < image.width:
        raise CaptureError(f"{path.name} is {image.height} px tall: --crop-top and --crop-bottom crop too much of it")
    return image.crop((0, crop_top, image.width, image.height - crop_bottom))


def phone(capture: Image.Image, screen_width: int) -> Image.Image:
    """The capture, resized and otherwise untouched, in a plain dark body with a thin rim that shows on dark pages."""
    screen = capture.resize((screen_width, round(capture.height * screen_width / capture.width)), Image.Resampling.LANCZOS)
    bezel, rim = max(6, round(screen_width * 0.022)), max(1, round(screen_width / 320))
    radius = screen_width * 0.085
    size = (screen.width + 2 * (bezel + rim), screen.height + 2 * (bezel + rim))
    body = Image.new("RGBA", size, (*RIM, 255))
    inner = (size[0] - 2 * rim, size[1] - 2 * rim)
    body.paste(Image.new("RGBA", inner, (*BODY, 255)), (rim, rim), rounded_mask(inner, radius + bezel))
    body.paste(screen, (rim + bezel, rim + bezel), rounded_mask(screen.size, radius))
    body.putalpha(rounded_mask(size, radius + bezel + rim))
    return body


def side_by_side(devices: list[Image.Image], gap: int) -> Image.Image:
    sheet = Image.new("RGBA", (sum(d.width for d in devices) + gap * (len(devices) - 1), max(d.height for d in devices)), (0, 0, 0, 0))
    x = 0
    for device in devices:
        sheet.paste(device, (x, 0))
        x += device.width + gap
    return sheet


def luminance(colour: Colour) -> float:
    r, g, b = ((c / 255 / 12.92) if c <= 10 else ((c / 255 + 0.055) / 1.055) ** 2.4 for c in colour)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contrast(a: Colour, b: Colour) -> float:
    low, high = sorted((luminance(a), luminance(b)))
    return (high + 0.05) / (low + 0.05)


def ground_of(picture: Picture, captures: dict[str, Image.Image]) -> Colour:
    return captures[picture.ground].getpixel((8, 8)) if picture.ground else INK


def play_image(picture: Picture, captures: dict[str, Image.Image], language: str) -> Image.Image:
    """The whole phone on a flat page of the app's own colours, under two lines that start at its edge."""
    ground = ground_of(picture, captures)
    ink = max((WHITE, INK), key=lambda colour: contrast(colour, ground))
    page = Image.new("RGB", PLAY_SIZE, ground)
    capture = captures[picture.capture]
    device = phone(capture, min(PLAY_SCREEN_BOX[0], round(PLAY_SCREEN_BOX[1] * capture.width / capture.height)))
    left, top = (PLAY_SIZE[0] - device.width) // 2, PLAY_SIZE[1] - device.height - PLAY_MARGIN
    page.paste(device, (left, top), device)
    draw = ImageDraw.Draw(page)
    lines = picture.caption[language]
    first = (top - CAPTION_LEADING * (len(lines) - 1)) / 2
    for index, line in enumerate(lines):
        draw.text((left, first + index * CAPTION_LEADING), line, font=caption_font(), fill=ink, anchor="lm")
    return page


def save(image: Image.Image, path: Path, **options: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path, **options)
    shown = path.relative_to(ROOT) if path.is_relative_to(ROOT) else path
    print(f"  {shown}  {image.width}x{image.height}  {path.stat().st_size // 1024} KB")


def frame(language: str, captures: dict[str, Image.Image], sets: str, readme: Path, store: Path) -> None:
    webp = {"quality": 88, "method": 6}
    if sets in ("readme", "all"):
        for name, pair in README_PAIRS.items():
            if all(part in captures for part in pair):
                devices = [phone(captures[part], README_SCREEN_WIDTH) for part in pair]
                save(side_by_side(devices, round(README_SCREEN_WIDTH * 0.12)), readme / language / f"{name}.webp", **webp)
    if sets in ("play", "all"):
        for number, picture in enumerate(PICTURES, start=1):
            if picture.capture in captures and (picture.ground is None or picture.ground in captures):
                path = store / LOCALES[language] / "images/phoneScreenshots" / f"{number}.jpg"
                save(play_image(picture, captures, language), path, quality=92, subsampling=0, optimize=True)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Frame captures for the READMEs and the stores. Missing screens are reported, never drawn.")
    parser.add_argument("--set", choices=("readme", "play", "all"), default="all", help="which set to write (default: all)")
    parser.add_argument("--language", choices=(*LOCALES, "all"), default="all", help="which language to write (default: all)")
    parser.add_argument("--crop-top", type=int, default=0, metavar="PX", help="cut a phone's status bar: capture pixels to drop from the top")
    parser.add_argument("--crop-bottom", type=int, default=0, metavar="PX", help="cut a phone's navigation bar: capture pixels to drop from the bottom")
    parser.add_argument("--raw", type=Path, default=RAW, help="folder with the captures, one folder per language in it")
    parser.add_argument("--out", type=Path, help="write to readme/ and play/ in this folder instead of the repository's own places")
    parser.add_argument("--list", action="store_true", help="show which captures are there, and stop")
    args = parser.parse_args(argv)
    if args.crop_top < 0 or args.crop_bottom < 0:
        parser.error("--crop-top and --crop-bottom cannot be negative")

    readme, store = (args.out / "readme", args.out / "play") if args.out else (README, FASTLANE)
    missing: list[str] = []
    for language in LOCALES if args.language == "all" else (args.language,):
        folder = args.raw / language
        there = [name for name in CAPTURES if (folder / f"{name}.png").is_file()]
        missing += [f"{language}/{name}.png: {shows}" for name, shows in CAPTURES.items() if name not in there]
        if args.list:
            for name, shows in CAPTURES.items():
                print(f"{'ready  ' if name in there else 'missing'}  {language}/{name}.png  {shows}")
            continue
        try:
            captures = {name: load(folder / f"{name}.png", args.crop_top, args.crop_bottom) for name in there}
        except CaptureError as error:
            sys.exit(str(error))
        frame(language, captures, args.set, readme, store)
    if missing and not args.list:
        print(f"\n{len(missing)} captures are missing, so nothing was written for them:", file=sys.stderr)
        print("\n".join(f"  {line}" for line in missing), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
