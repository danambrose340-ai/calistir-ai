#!/usr/bin/env python3
"""Fails when a UI module hardcodes a token (colour, dp, sp, ms, radius)."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCANNED = ["app", "design/components", "design/themes", "feature"]
EXEMPT = ("/design/tokens/", "/test/", "Test.kt")
PATTERNS = [
    (re.compile(r"Color\(0x[0-9A-Fa-f]{8}\)"), "raw colour"),
    (re.compile(r"0x[0-9A-Fa-f]{8}"), "raw ARGB literal"),
    (re.compile(r"\b\d+(?:\.\d+)?\.dp\b"), "raw dp"),
    (re.compile(r"\b\d+(?:\.\d+)?\.sp\b"), "raw sp"),
    (re.compile(r"\b\d+\.milliseconds\b"), "raw duration"),
    (re.compile(r"RoundedCornerShape\(\s*\d"), "raw radius"),
]
ALLOW_DP = {"2.dp", "4.dp"}  # the one permitted radius, the one permitted shadow offset
violations = []

for base in SCANNED:
    for path in (ROOT / base).rglob("*.kt"):
        rel = "/" + path.relative_to(ROOT).as_posix()
        if any(x in rel for x in EXEMPT):
            continue
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            stripped = line.strip()
            if stripped.startswith("//") or stripped.startswith("*"):
                continue
            for pattern, label in PATTERNS:
                for match in pattern.finditer(line):
                    if label == "raw dp" and match.group(0) in ALLOW_DP:
                        continue
                    violations.append(f"{rel}:{lineno}: {label}: {match.group(0)}")

if violations:
    print("detoken lint: " + str(len(violations)) + " violation(s)")
    print("\n".join(violations))
    sys.exit(1)
print("detoken lint: OK")
