#!/usr/bin/env python3
"""Measured contrast gate: count real token pixels in captured screenshots.

The colour equations are only half the law. This reads the six token files,
resolves the theme from each PNG filename suffix, counts pixels that are
exactly one of the four governed tokens, and evaluates a pair only when both
sides are actually on screen (>= 50 px each).

    text/bg     >= 7.0
    textDim/bg  >= 4.5
    bg/action   >= 4.5
    action/bg   >= 3.0

Captures land while tests are still writing, so every open is retried.
"""
import json
import sys
import time
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TOKENS = ROOT / "design/tokens/tokens"
SHOTS = ROOT / "test/screenshot/src/test/screenshots"
PAIRS = (
    ("text", "bg", 7.0),
    ("textDim", "bg", 4.5),
    ("bg", "action", 4.5),
    ("action", "bg", 3.0),
)
MIN_PIXELS = 50
RETRIES = 5


def channel(value: int) -> float:
    c = value / 255
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def luminance(rgb) -> float:
    return sum(weight * channel(c) for weight, c in zip((0.2126, 0.7152, 0.0722), rgb))


def ratio(fg, bg) -> float:
    low, high = sorted((luminance(fg), luminance(bg)))
    return (high + 0.05) / (low + 0.05)


def rgb(hex_colour: str):
    raw = hex_colour.lstrip("#")
    if len(raw) != 6:
        raise ValueError(f"bad colour {hex_colour}")
    return np.array([int(raw[i:i + 2], 16) for i in (0, 2, 4)], dtype=np.uint8)


def load_themes() -> dict:
    themes = {}
    for path in sorted(TOKENS.glob("*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        missing = {"text", "textDim", "bg", "action"} - data.keys()
        if missing:
            raise SystemExit(f"bitmap contrast: {path.name} missing {sorted(missing)}")
        themes[path.stem.replace("-", "_")] = data
    if len(themes) != 6:
        raise SystemExit(f"bitmap contrast: expected 6 theme files, found {len(themes)}")
    return themes


def theme_of(path: Path) -> str:
    suffix = path.stem.rsplit("-", 1)[-1]
    return suffix


def load_pixels(path: Path) -> np.ndarray:
    last = None
    for attempt in range(RETRIES):
        image = None
        try:
            image = Image.open(path)
            image.load()
            pixels = np.asarray(image.convert("RGB"), dtype=np.uint8).copy()
            if pixels.size:
                return pixels
            last = "empty bitmap"
        except (OSError, ValueError, SyntaxError) as exc:  # half-written PNG
            last = str(exc)
        finally:
            if image is not None:
                image.close()
        time.sleep(0.2 * (attempt + 1))
    raise OSError(f"unreadable after {RETRIES} attempts: {last}")


def main() -> int:
    themes = load_themes()
    files = sorted(
        path
        for base in ("decoy", "gallery")
        for path in (SHOTS / base).rglob("*.png")
    )
    if not files:
        print(f"bitmap contrast: no screenshots under {SHOTS}")
        return 1

    errors = []
    evaluated = skipped = 0
    for path in files:
        rel = path.relative_to(ROOT)
        theme_key = theme_of(path)
        if theme_key not in themes:
            errors.append(f"{rel}: unknown theme suffix '{theme_key}'")
            continue
        theme = themes[theme_key]
        try:
            pixels = load_pixels(path)
        except OSError as exc:
            errors.append(f"{rel}: {exc}")
            continue

        counts = {
            name: int(np.all(pixels == rgb(theme[name]), axis=2).sum())
            for name in ("text", "textDim", "bg", "action")
        }
        for fg, bg, minimum in PAIRS:
            if counts[fg] < MIN_PIXELS or counts[bg] < MIN_PIXELS:
                skipped += 1
                continue
            evaluated += 1
            measured = ratio(rgb(theme[fg]), rgb(theme[bg]))
            if measured < minimum:
                errors.append(
                    f"{rel}: {fg}/{bg} = {measured:.2f} < {minimum:.1f} "
                    f"({fg} {counts[fg]} px, {bg} {counts[bg]} px)"
                )

    for error in errors:
        print(f"FAIL  {error}")
    print(
        f"bitmap contrast: {len(files)} files, {evaluated} pairs evaluated, "
        f"{skipped} pairs absent (<{MIN_PIXELS} px), {len(errors)} failure(s)"
    )
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
