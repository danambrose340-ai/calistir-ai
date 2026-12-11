#!/usr/bin/env python3
"""Every Text in a component declares a one-line policy: maxLines or overflow."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
COMPONENTS = ROOT / "design/components/src/main/kotlin/ai/calistir/design/components"
CALL = re.compile(r"(?<!Basic)\bText\(")
POSTS = re.compile(r"maxLines\s*=|overflow\s*=")
WINDOW = 14
violations = []

for path in COMPONENTS.rglob("*.kt"):
    if "build/" in path.as_posix():
        continue
    lines = path.read_text(encoding="utf-8").splitlines()
    for index, line in enumerate(lines):
        if not CALL.search(line):
            continue
        window = "\n".join(lines[index:index + WINDOW])
        if not POSTS.search(window):
            violations.append(f"{path.name}:{index + 1}: Text without maxLines/overflow")

if violations:
    print("text overflow lint: " + str(len(violations)) + " violation(s)")
    print("\n".join(violations))
    sys.exit(1)
print("text overflow lint: OK")
