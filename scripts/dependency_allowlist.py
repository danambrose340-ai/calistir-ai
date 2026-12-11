#!/usr/bin/env python3
"""Banned analytics/crash SDKs; module deps must come from the catalog."""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BANNED = {
    "com.google.firebase:firebase-analytics": "Firebase Analytics",
    "com.google.firebase:firebase-crashlytics": "Crashlytics",
    "com.google.firebase:firebase-crashlytics-ndk": "Crashlytics NDK",
    "io.sentry": "Sentry (hosted crash)",
    "com.bugsnag": "Bugsnag (hosted crash)",
    "com.datadoghq": "Datadog",
    "com.amplitude": "Amplitude",
    "com.mixpanel": "Mixpanel",
    "com.google.android.gms:play-services-maps": "Google Maps (must be deliberate, ADR-003)",
}
# Banned but explicitly allowed by ADR-003: Maps is opt-in, so warn-only.
WARN = {"com.google.android.gms:play-services-maps"}

violations = []
scanned = [ROOT / "build.gradle.kts", ROOT / "app/build.gradle.kts"] + [p for p in ROOT.glob("*/*/build.gradle.kts")]
for path in scanned:
    for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        stripped = line.strip()
        if stripped.startswith("//"):
            continue
        for token, label in BANNED.items():
            if token in stripped:
                severity = "warn" if token in WARN else "fail"
                violations.append((severity, f"{path.relative_to(ROOT)}:{lineno}: {label} ({token})"))
        literal = re.search(r'(?:implementation|api)\(\s*"([^":]+:[^":]+)', stripped)
        if literal and path.name == "build.gradle.kts" and path.parent != ROOT:
            violations.append(("fail", f"{path.relative_to(ROOT)}:{lineno}: literal dep {literal.group(1)} — use libs.*"))
        if "libs." in stripped and path.name == "build.gradle.kts" and path.parent != ROOT:
            pass

fails = [v for s, v in violations if s == "fail"]
warns = [v for s, v in violations if s == "warn"]
print("\n".join(f"warn {w}" for w in warns))
if fails:
    print("\n".join(f"fail {f}" for f in fails))
    print("dependency allowlist: FAIL")
    sys.exit(1)
print("dependency allowlist: OK")
