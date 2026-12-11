#!/usr/bin/env bash
# Phase 2 finish gate. Run from repo root. Every check must pass.
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
step() { printf '\n== %s\n' "$1"; }
check() { if "$@"; then printf 'PASS  %s\n' "$*"; else printf 'FAIL  %s\n' "$*"; FAIL=1; fi; }
expect_fail() { if "$@" >/dev/null 2>&1; then printf 'FAIL (expected to fail) %s\n' "$*"; FAIL=1; else printf 'PASS  (failed as planted) %s\n' "$*"; fi; }

step "docs"
for f in docs/checklists/phase-2.md design/tokens/fonts/OFL.txt; do
  [ -s "$f" ] && echo "PASS  $f" || { echo "FAIL  $f"; FAIL=1; }
done

step "build and tests"
check ./gradlew --console=plain assembleDebug
check ./gradlew --console=plain test
check ./gradlew --console=plain detektAll
check ./gradlew --console=plain checkModuleGraph
check ./gradlew --console=plain :test:screenshot:verifyRoborazziDebug

step "screenshot pixel laws"
check python3 scripts/bitmap_contrast.py
check python3 scripts/layout_metrics.py

step "law lints"
check python3 scripts/detoken_lint.py
check python3 scripts/radius_lint.py
check python3 scripts/material_lint.py
check python3 scripts/text_overflow_lint.py
check python3 scripts/contrast_lint.py
check python3 scripts/secret_scan.py
check python3 scripts/dependency_allowlist.py

step "fonts bundled"
ls design/tokens/src/main/res/font/*.ttf >/dev/null 2>&1 && echo "PASS  ttf resources" || { echo "FAIL  no ttf"; FAIL=1; }

step "planted overflow fails"
printf 'package ai.calistir.design.components\n\nfun plantedText() { androidx.compose.material3.Text("x") }\n' > design/components/src/main/kotlin/ai/calistir/design/components/PlantedText.kt
expect_fail python3 scripts/text_overflow_lint.py
rm design/components/src/main/kotlin/ai/calistir/design/components/PlantedText.kt

step "clean tree"
if find feature design app -name 'Planted*' | grep -q .; then echo "FAIL  planted files left"; FAIL=1; else echo "PASS  clean"; fi

printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
