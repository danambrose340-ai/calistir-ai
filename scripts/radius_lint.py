#!/usr/bin/env python3
"""2 px radius is law. Any other radius outside tokens is a failure."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PATTERN = re.compile(r"(RoundedCornerShape|CornerSize)\(\s*([^)]*)\)")
violations = []

for path in list(ROOT.glob("app/**/*.kt")) + list(ROOT.glob("feature/**/*.kt")) + list(ROOT.glob("design/components/**/*.kt")):
    if "build/" in path.as_posix():
        continue
    for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        if line.strip().startswith("//"):
            continue
        for match in PATTERN.finditer(line):
            args = match.group(2).strip()
            numbers = re.findall(r"\d+(?:\.\d+)?", args)
            bad = [n for n in numbers if n not in ("2", "2.0")]
            if bad:
                violations.append(f"{path.relative_to(ROOT)}:{lineno}: radius {args} (allowed: 2.dp)")

SHADOW = re.compile(r"Modifier\.shadow\(|\bshadow\(")
for base in ("app", "feature", "design/components"):
    for path in ROOT.glob(base + "/**/*.kt"):
        if "build/" in path.as_posix() or "Previews.kt" in path.name:
            continue
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if line.strip().startswith("//"):
                continue
            if "Modifier.shadow(" in line:
                violations.append(f"{path.relative_to(ROOT)}:{lineno}: Modifier.shadow (use hardShadow)")

if violations:
    print("radius lint: " + str(len(violations)) + " violation(s)")
    print("\n".join(violations))
    sys.exit(1)
print("radius lint: OK")
