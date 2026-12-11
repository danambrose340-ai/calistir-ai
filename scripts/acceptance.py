#!/usr/bin/env python3
"""Phase acceptance. Run by the orchestrator before opening the next phase."""
import argparse
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
GRADLE = str(ROOT / "gradlew")

CHECKS = {
    0: [
        ("./gradlew assembleDebug", "skeleton builds"),
        ("./gradlew test", "unit tests green"),
        ("./gradlew checkModuleGraph", "module graph clean"),
        ("./gradlew detokenLint contrastLint secretScan", "design and secret lint"),
        ("./gradlew detektAll", "detekt clean"),
        ("./gradlew :test:screenshot:verifyPaparazziDebug", "theme snapshots"),
        ("cargo clippy --all-targets -- -D warnings", "rust clippy", "core/crypto/rust"),
    ],
}

FILES = {
    0: [
        "docs/adr/ADR-001-local-first-no-plaintext.md",
        "docs/adr/ADR-002-theming.md",
        "docs/adr/ADR-003-wire-first-map.md",
        "docs/adr/ADR-004-single-tenant-licensing.md",
        "CONTRIBUTING.md",
    ],
}


def run(cmd: str, cwd: Path) -> bool:
    print(f"== {cmd}")
    proc = subprocess.run(cmd, shell=True, cwd=cwd)
    if proc.returncode != 0:
        print(f"FAILED: {cmd}")
        return False
    return True


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--phase", type=int, required=True)
    args = parser.parse_args()
    ok = True
    for path in FILES.get(args.phase, []):
        exists = (ROOT / path).exists()
        print(f"{'ok  ' if exists else 'FAIL'} {path}")
        ok &= exists
    for check in CHECKS.get(args.phase, []):
        cmd, label = check[0], check[1]
        cwd = ROOT / check[2] if len(check) > 2 else ROOT
        ok &= run(cmd, cwd)
    print("ACCEPTANCE", "PASS" if ok else "FAIL")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
