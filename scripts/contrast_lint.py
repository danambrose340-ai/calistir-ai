#!/usr/bin/env python3
"""WCAG contrast gate over the locked theme palettes (7:1 body, 4.5:1 large)."""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TOKENS = ROOT / "design/tokens/tokens"
REQUIRED = {"bg", "surface", "text", "textDim", "textMuted", "hud", "action", "alarm", "motion"}


def channel(value: int) -> float:
    c = value / 255
    return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4


def luminance(hex_colour: str) -> float:
    raw = hex_colour.lstrip("#")
    if len(raw) != 6:
        raise ValueError(f"bad colour {hex_colour}")
    r, g, b = (int(raw[i:i + 2], 16) for i in (0, 2, 4))
    return 0.2126 * channel(r) + 0.7152 * channel(g) + 0.0722 * channel(b)


def ratio(fg: str, bg: str) -> float:
    a, b = luminance(fg), luminance(bg)
    lo, hi = sorted((a, b))
    return (hi + 0.05) / (lo + 0.05)


def main() -> int:
    files = sorted(TOKENS.glob("*.json"))
    if len(files) != 6:
        print(f"contrast lint: expected 6 theme files, found {len(files)}")
        return 1
    errors, report = [], []
    for path in files:
        theme = json.loads(path.read_text(encoding="utf-8"))
        missing = REQUIRED - theme.keys()
        if missing:
            errors.append(f"{path.name}: missing {sorted(missing)}")
            continue
        body = ratio(theme["text"], theme["bg"])
        dim = ratio(theme["textDim"], theme["bg"])
        action = ratio(theme["action"], theme["bg"])
        alarm = ratio(theme["alarm"], theme["bg"])
        report.append(f"{path.stem:14s} body {body:5.2f}  dim {dim:5.2f}  action {action:5.2f}  alarm {alarm:5.2f}")
        if body < 7.0:
            errors.append(f"{path.name}: body {body:.2f} < 7.0")
        if dim < 4.5:
            errors.append(f"{path.name}: textDim {dim:.2f} < 4.5")
        if max(action, alarm) < 3.0:
            errors.append(f"{path.name}: action/alarm below 3.0")
        muted = ratio(theme["textMuted"], theme["bg"])
        hud = ratio(theme["hud"], theme["bg"])
        ink = ratio(theme["bg"], theme["action"])
        if muted < 4.5:
            errors.append(f"{path.name}: textMuted {muted:.2f} < 4.5")
        if hud < 3.0:
            errors.append(f"{path.name}: hud {hud:.2f} < 3.0")
        if ink < 4.5:
            errors.append(f"{path.name}: ink on action {ink:.2f} < 4.5")
        if theme["bg"].lower() == theme["text"].lower():
            errors.append(f"{path.name}: text equals bg")
    print("\n".join(report))
    if errors:
        print("\n".join(errors))
        return 1
    print("contrast lint: OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
