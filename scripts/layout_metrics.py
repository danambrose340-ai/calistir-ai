#!/usr/bin/env python3
"""Centring gate for gallery captures.

Every gallery shot centres one component on a plain background, with the
component name in a label band across the top. The label band is masked
(top 10 %), the remaining foreground bounding box must sit on the canvas
centre: +/- 12 px horizontally and +/- 10 % of the height vertically.

Dead space is printed per shot. An empty bbox (the component lives entirely
inside the masked band, e.g. chrome-rail) is skipped.
"""
import json
import sys
import time
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TOKENS = ROOT / "design/tokens/tokens"
SHOTS = ROOT / "test/screenshot/src/test/screenshots/gallery"
BAND = 0.10
H_TOLERANCE = 12
FULL_BLEED = 0.8
V_TOLERANCE = 0.10
# HIGH-CONTRAST puts surface (#0A0A0A) exactly 10/255 above bg (#000000),
# so the foreground threshold has to stay below that.
DIFF = 4
RETRIES = 5


def background(theme: str):
    raw = theme.lstrip("#")
    if len(raw) != 6:
        raise ValueError(f"bad colour {theme}")
    return np.array([int(raw[i:i + 2], 16) for i in (0, 2, 4)], dtype=np.int16)


def load_themes() -> dict:
    themes = {}
    for path in sorted(TOKENS.glob("*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        if "bg" not in data:
            raise SystemExit(f"layout metrics: {path.name} missing bg")
        themes[path.stem.replace("-", "_")] = data["bg"]
    if len(themes) != 6:
        raise SystemExit(f"layout metrics: expected 6 theme files, found {len(themes)}")
    return themes


def load_pixels(path: Path) -> np.ndarray:
    last = None
    for attempt in range(RETRIES):
        image = None
        try:
            image = Image.open(path)
            image.load()
            pixels = np.asarray(image.convert("RGB"), dtype=np.int16).copy()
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
    files = sorted(SHOTS.glob("*.png"))
    if not files:
        print(f"layout metrics: no gallery screenshots under {SHOTS}")
        return 1

    errors = []
    skipped = checked = 0
    for path in files:
        rel = path.relative_to(ROOT)
        suffix = path.stem.rsplit("-", 1)[-1]
        if suffix not in themes:
            errors.append(f"{rel}: unknown theme suffix '{suffix}'")
            continue
        try:
            pixels = load_pixels(path)
        except OSError as exc:
            errors.append(f"{rel}: {exc}")
            continue

        height, width = pixels.shape[:2]
        band = int(height * BAND)
        mask = (np.abs(pixels[band:] - background(themes[suffix])) > DIFF).any(axis=2)
        rows, cols = np.nonzero(mask)
        if not len(cols):
            skipped += 1
            print(f"SKIP  {rel}: empty bbox after label mask")
            continue

        x0, x1 = int(cols.min()), int(cols.max())
        y0, y1 = int(rows.min()) + band, int(rows.max()) + band
        cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
        bbox_width = x1 - x0 + 1
        dx = 0.0 if bbox_width >= width * FULL_BLEED else cx - width / 2
        dy = cy - height / 2
        dead = 100 * (1 - ((x1 - x0 + 1) * (y1 - y0 + 1)) / (width * height))
        checked += 1
        print(
            f"{rel}: bbox=({x0},{y0},{x1},{y1}) "
            f"offset=({dx:+.1f},{dy:+.1f})px dead-space={dead:.1f}%"
        )
        if abs(dx) > H_TOLERANCE:
            errors.append(f"{rel}: horizontal drift {dx:+.1f}px > {H_TOLERANCE}px")
        if abs(dy) > height * V_TOLERANCE:
            errors.append(
                f"{rel}: vertical drift {dy:+.1f}px > {height * V_TOLERANCE:.0f}px"
            )

    for error in errors:
        print(f"FAIL  {error}")
    print(
        f"layout metrics: {checked} checked, {skipped} skipped, "
        f"{len(errors)} failure(s)"
    )
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
