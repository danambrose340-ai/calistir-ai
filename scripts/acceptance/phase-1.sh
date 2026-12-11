#!/usr/bin/env bash
# Phase 1 exit gate: design system, shell, reference screen.
# Every check must pass; planted violations must fail.
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
step() { printf '\n== %s\n' "$1"; }
check() { if "$@"; then printf 'PASS  %s\n' "$*"; else printf 'FAIL  %s\n' "$*"; FAIL=1; fi; }
expect_fail() { if "$@" >/dev/null 2>&1; then printf 'FAIL (expected to fail) %s\n' "$*"; FAIL=1; else printf 'PASS  (failed as planted) %s\n' "$*"; fi; }

step "docs"
for f in docs/checklists/phase-1.md docs/specs/10-glossary.md; do
  [ -s "$f" ] && echo "PASS  $f" || { echo "FAIL  $f"; FAIL=1; }
done

step "build and tests"
check ./gradlew --console=plain assembleDebug
check ./gradlew --console=plain test
check ./gradlew --console=plain detektAll
check ./gradlew --console=plain checkModuleGraph
check ./gradlew --console=plain :test:screenshot:verifyRoborazziDebug

step "law lints"
check python3 scripts/detoken_lint.py
check python3 scripts/radius_lint.py
check python3 scripts/text_overflow_lint.py
check python3 scripts/material_lint.py
check python3 scripts/contrast_lint.py
check python3 scripts/secret_scan.py
check python3 scripts/dependency_allowlist.py

step "inventory complete"
ROUTES=$(grep -c "@Serializable data" app/src/main/kotlin/ai/calistir/app/nav/Routes.kt)
[ "$ROUTES" -ge 51 ] && echo "PASS  51 route types / 56 entries ($ROUTES)" || { echo "FAIL  routes: $ROUTES"; FAIL=1; }

step "snapshots committed"
GALLERY=$(find test/screenshot/src/test/screenshots/gallery -name '*.png' 2>/dev/null | wc -l)
DECOY=$(find test/screenshot/src/test/screenshots/decoy -name '*.png' 2>/dev/null | wc -l)
[ "$GALLERY" -ge 306 ] && echo "PASS  gallery covers 34 components ($GALLERY)" || { echo "FAIL  gallery: $GALLERY"; FAIL=1; }
[ "$DECOY" -ge 48 ] && echo "PASS  decoy matrix 4x6x2 ($DECOY)" || { echo "FAIL  decoy: $DECOY"; FAIL=1; }

step "planted hex fails"
printf 'package ai.feature.deck\n\nval planted = androidx.compose.ui.graphics.Color(0xFF123456)\n' > feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt
expect_fail python3 scripts/detoken_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt

step "planted dp fails"
printf 'package ai.feature.deck\n\nimport androidx.compose.ui.unit.dp\n\nval planted = 7.5.dp\n' > feature/deck/src/main/kotlin/ai/feature/deck/PlantedDp.kt
expect_fail python3 scripts/detoken_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/PlantedDp.kt

step "planted radius fails"
printf 'package ai.feature.deck\n\nimport androidx.compose.foundation.shape.RoundedCornerShape\n\nval planted = RoundedCornerShape(7.dp)\n' > feature/deck/src/main/kotlin/ai/feature/deck/PlantedRadius.kt
expect_fail python3 scripts/radius_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/PlantedRadius.kt

step "planted shadow fails"
printf 'package ai.feature.deck\n\nimport androidx.compose.ui.Modifier\nimport androidx.compose.ui.draw.shadow\n\nfun planted(m: Modifier): Modifier = m.shadow(elevation = 4.dp)\n' > feature/deck/src/main/kotlin/ai/feature/deck/PlantedShadow.kt
expect_fail python3 scripts/radius_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/PlantedShadow.kt

step "planted material import fails"
printf 'package ai.feature.deck\n\nimport androidx.compose.material3.Card\n' > feature/deck/src/main/kotlin/ai/feature/deck/PlantedMaterial.kt
expect_fail python3 scripts/material_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/PlantedMaterial.kt

stage_clean=$(git status --porcelain | wc -l)
[ "$stage_clean" -eq 0 ] && echo "PASS  planted files cleaned" || { echo "FAIL  worktree dirty after plants"; FAIL=1; }

printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
