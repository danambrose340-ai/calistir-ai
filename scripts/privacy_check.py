#!/usr/bin/env python3
"""Privacy invariants that must hold in the tree."""
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
banned = ["firebase-analytics", "firebase-crashlytics", "sentry", "bugsnag", "amplitude", "mixpanel"]
hits = []
for path in ROOT.glob("**/build.gradle.kts"):
    if "build/" in path.as_posix():
        continue
    text = path.read_text()
    for name in banned:
        if name in text:
            hits.append(f"{path.relative_to(ROOT)}: {name}")
extra = []
if not (ROOT / "feature/settings/src/main/kotlin/ai/calistir/feature/settings/hardening/ExifStripper.kt").exists():
    extra.append("EXIF stripper missing")
if not (ROOT / "feature/settings/src/main/kotlin/ai/calistir/feature/settings/hardening/CertPins.kt").exists():
    extra.append("cert pins missing")
if hits or extra:
    print("\n".join(hits + extra))
    sys.exit(1)
print("privacy check: OK (no analytics/crash SDKs, EXIF stripper, pins present)")
