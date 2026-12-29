#!/usr/bin/env python3
"""Tests for frame-screenshots.py. The captures here are flat colours in a temporary folder; nothing in this checkout changes.

Run from the repository root (Python 3, Pillow):

    python3 scripts/test_frame_screenshots.py
"""

from __future__ import annotations

import contextlib
import importlib.util
import io
import re
import sys
import tempfile
import unittest
from pathlib import Path

from PIL import Image

sys.dont_write_bytecode = True  # leave no scripts/__pycache__ behind
_spec = importlib.util.spec_from_file_location("frame_screenshots", Path(__file__).with_name("frame-screenshots.py"))
fs = importlib.util.module_from_spec(_spec)
sys.modules[_spec.name] = fs
_spec.loader.exec_module(fs)

RED, GREEN, BLUE = (200, 30, 30), (30, 160, 60), (30, 60, 200)
STORE = "play/en-US/images/phoneScreenshots"


def near(a: tuple[int, ...], b: tuple[int, ...]) -> bool:
    return all(abs(x - y) <= 6 for x, y in zip(a, b))


class FrameTest(unittest.TestCase):
    def setUp(self) -> None:
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.raw, self.out = Path(folder.name, "raw"), Path(folder.name, "dist")

    def capture(self, name: str, size: tuple[int, int] = (1080, 2340), colour=GREEN, language: str = "en") -> Path:
        """A capture with a red status bar (90 px) and a blue navigation bar (60 px)."""
        image = Image.new("RGB", size, colour)
        image.paste(RED, (0, 0, size[0], 90))
        image.paste(BLUE, (0, size[1] - 60, size[0], size[1]))
        path = self.raw / language / f"{name}.png"
        path.parent.mkdir(parents=True, exist_ok=True)
        image.save(path)
        return path

    def capture_all(self) -> None:
        for language in fs.LOCALES:
            for name in fs.CAPTURES:
                self.capture(name, language=language)

    def run_script(self, *args: str) -> tuple[int, str]:
        said = io.StringIO()
        with contextlib.redirect_stdout(said), contextlib.redirect_stderr(said):
            try:
                code = fs.main(["--raw", str(self.raw), "--out", str(self.out), *args])
            except SystemExit as stop:
                code = stop.code if isinstance(stop.code, int) else 1
                said.write("" if isinstance(stop.code, int) else str(stop.code))
        return code, said.getvalue()

    def written(self) -> set[str]:
        return {str(p.relative_to(self.out)) for p in self.out.rglob("*") if p.is_file()}

    def test_the_captures_are_the_ones_the_app_test_writes(self) -> None:
        source = (fs.ROOT / "app/src/test/java/app/dinle/qa/StoreScreenshotsTest.kt").read_text(encoding="utf-8")
        shots = set()
        for name in re.findall(r'shot\(language, "([^"]+)"\)', source):
            shots |= {name.replace("$look", look).replace("$dark", dark) for look, dark in (("light", ""), ("dark", "-dark"))}
        self.assertEqual(shots, set(fs.CAPTURES))

    def test_a_full_run_writes_both_sets_in_both_languages(self) -> None:
        self.capture_all()
        code, said = self.run_script()
        self.assertEqual(code, 0, said)
        expected = set()
        for language, locale in fs.LOCALES.items():
            expected |= {f"readme/{language}/{n}.webp" for n in fs.README_PAIRS}
            expected |= {f"play/{locale}/images/phoneScreenshots/{n}.jpg" for n in range(1, 9)}
        self.assertEqual(self.written(), expected)

    def test_the_readmes_show_only_pictures_that_are_written(self) -> None:
        for file, language in (("README.md", "en"), ("README.tr.md", "tr")):
            shown = set(re.findall(r'docs/screenshots/dist/readme/([^"]+)', (fs.ROOT / file).read_text(encoding="utf-8")))
            self.assertTrue(shown, file)
            self.assertLessEqual(shown, {f"{language}/{n}.webp" for n in fs.README_PAIRS}, file)

    def test_store_pictures_are_opaque_1080_by_1920(self) -> None:
        self.capture_all()
        self.run_script("--set", "play")
        for path in self.out.rglob("*.jpg"):
            with Image.open(path) as image:
                self.assertEqual((image.size, image.mode), ((1080, 1920), "RGB"), path.name)

    def test_a_store_picture_takes_its_colour_from_the_captures(self) -> None:
        self.capture("02-listen-light", colour=BLUE)
        self.run_script("--set", "play", "--language", "en", "--crop-top", "90")
        with Image.open(self.out / STORE / "1.jpg") as image:
            self.assertTrue(near(image.getpixel((20, 20)), BLUE), image.getpixel((20, 20)))

    def test_readme_images_have_a_clear_background_and_the_untouched_screen(self) -> None:
        for name in fs.README_PAIRS["listen-light"]:
            self.capture(name)
        self.run_script("--set", "readme", "--language", "en")
        with Image.open(self.out / "readme/en/listen-light.webp") as image:
            rgba = image.convert("RGBA")
            for corner in ((0, 0), (rgba.width - 1, 0), (0, rgba.height - 1)):
                self.assertEqual(rgba.getpixel(corner)[3], 0)
            self.assertEqual(rgba.getpixel((rgba.width // 2, rgba.height // 2))[3], 0, "the gap between the phones")
            for middle in (rgba.width // 4, rgba.width * 3 // 4):
                self.assertTrue(near(rgba.getpixel((middle, rgba.height // 2)), (*GREEN, 255)))

    def test_a_missing_capture_is_named_and_never_drawn(self) -> None:
        self.capture("04-library-dark")
        code, said = self.run_script("--language", "en")
        self.assertEqual(code, 1)
        self.assertIn("en/03-sync-dark.png", said)
        self.assertEqual(self.written(), {f"{STORE}/8.jpg"})

    def test_no_captures_at_all_writes_nothing(self) -> None:
        code, _ = self.run_script()
        self.assertEqual(code, 1)
        self.assertFalse(self.out.exists())

    def test_cropping_takes_the_system_bars_off(self) -> None:
        for name in fs.README_PAIRS["library-dark"]:
            self.capture(name)
        self.run_script("--crop-top", "90", "--crop-bottom", "60", "--set", "readme")
        with Image.open(self.out / "readme/en/library-dark.webp") as image:
            colours = {c[:3] for _, c in image.convert("RGBA").getcolors(1 << 24) if c[3] == 255}
        self.assertTrue(any(near(c, GREEN) for c in colours))
        self.assertFalse(any(near(c, bar) for c in colours for bar in (RED, BLUE)), "a system bar is still in the picture")

    def test_a_landscape_or_small_capture_is_refused(self) -> None:
        self.capture("04-library-light", (2340, 1080))
        code, said = self.run_script()
        self.assertEqual(code, 1)
        self.assertIn("portrait", said)
        self.capture("04-library-light", (360, 780))
        code, said = self.run_script()
        self.assertEqual(code, 1)
        self.assertIn("720", said)

    def test_a_crop_that_leaves_nothing_is_refused(self) -> None:
        self.capture("04-library-light")
        code, said = self.run_script("--crop-top", "2300")
        self.assertEqual(code, 1)
        self.assertIn("crop", said)

    def test_the_captures_are_only_read(self) -> None:
        path = self.capture("04-library-dark")
        before = path.read_bytes()
        self.run_script("--crop-top", "90")
        self.assertEqual(path.read_bytes(), before)
        self.assertEqual([p.name for p in path.parent.iterdir()], [path.name])

    def test_captions_have_four_to_six_words_and_stay_inside_the_margin(self) -> None:
        left = (fs.PLAY_SIZE[0] - fs.PLAY_SCREEN_BOX[0]) // 2
        for picture in fs.PICTURES:
            for language in fs.LOCALES:
                caption = picture.caption[language]
                self.assertTrue(4 <= len(" ".join(caption).split()) <= 6, caption)
                for line in caption:
                    self.assertLessEqual(left + fs.caption_font().getlength(line), fs.PLAY_SIZE[0] - fs.PLAY_MARGIN, line)

    def test_two_runs_write_the_same_bytes(self) -> None:
        self.capture("04-library-dark")
        self.run_script()
        first = {n: (self.out / n).read_bytes() for n in self.written()}
        self.run_script()
        self.assertEqual({n: (self.out / n).read_bytes() for n in self.written()}, first)


if __name__ == "__main__":
    unittest.main()
