#!/usr/bin/env python3
"""Screens and shell must not import Material 3 directly. Only :design:* may."""
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCANNED = ["app", "feature"]
violations = []

for base in SCANNED:
    for path in (ROOT / base).rglob("*.kt"):
        if "build/" in path.as_posix():
            continue
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            stripped = line.strip()
            if stripped.startswith("import ") and "androidx.compose.material3" in stripped:
                violations.append(f"/{path.relative_to(ROOT)}:{lineno}: {stripped}")

if violations:
    print("material lint: " + str(len(violations)) + " violation(s)")
    print("\n".join(violations))
    sys.exit(1)
print("material lint: OK")
