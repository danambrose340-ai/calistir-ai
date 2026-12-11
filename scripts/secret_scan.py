#!/usr/bin/env python3
"""Deterministic secret scan for the repo (no external service)."""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PATTERNS = [
    ("private key", re.compile(r"-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----")),
    ("aws key", re.compile(r"\bAKIA[0-9A-Z]{16}\b")),
    ("google api key", re.compile(r"\bAIza[0-9A-Za-z\-_]{35}\b")),
    ("stripe live", re.compile(r"\bsk_live_[0-9A-Za-z]{20,}\b")),
    ("github token", re.compile(r"\bgh[pousr]_[0-9A-Za-z]{30,}\b")),
    ("slack token", re.compile(r"\bxox[abpsr]-[0-9A-Za-z\-]{10,}\b")),
]
SKIP_DIRS = {".git", "build", ".gradle", "target", "node_modules", ".worktrees"}
SKIP_FILES = {".gitleaks.toml"}
SKIP_PREFIXES = ("scripts/acceptance/",)


def candidates():
    try:
        out = subprocess.run(
            ["git", "ls-files", "-co", "--exclude-standard", "-z"], cwd=ROOT, capture_output=True, check=True
        ).stdout
        for raw in out.split(b"\0"):
            if raw:
                yield ROOT / raw.decode()
        return
    except Exception:
        pass
    for path in ROOT.rglob("*"):
        if path.is_file() and not any(part in SKIP_DIRS for part in path.parts):
            yield path


hits = []
for path in candidates():
    rel = path.relative_to(ROOT).as_posix()
    if path.name in SKIP_FILES or rel.startswith(SKIP_PREFIXES):
        continue
    if path.suffix in {".png", ".jpg", ".so", ".jar", ".zip", ".pmtiles"}:
        continue
    try:
        text = path.read_text(encoding="utf-8")
    except (UnicodeDecodeError, OSError):
        continue
    for lineno, line in enumerate(text.splitlines(), 1):
        for label, pattern in PATTERNS:
            if pattern.search(line):
                hits.append(f"{path.relative_to(ROOT)}:{lineno}: {label}")

if hits:
    print("secret scan: " + str(len(hits)) + " hit(s)")
    print("\n".join(hits))
    sys.exit(1)
print("secret scan: OK")
