#!/usr/bin/env bash
# Phase 3 exit gate: tokens, 34 components, gallery, lints, planted failures.
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
check() { if "$@"; then echo "PASS  $*"; else echo "FAIL  $*"; FAIL=1; fi; }
expect_fail() { if "$@" >/dev/null 2>&1; then echo "FAIL (expected to fail) $*"; FAIL=1; else echo "PASS  (failed as planted) $*"; fi; }

check python3 scripts/contrast_lint.py
check python3 scripts/contrast_matrix.py
check python3 scripts/radius_lint.py
check python3 scripts/detoken_lint.py
check ./gradlew --console=plain :design:components:testDebugUnitTest
check ./gradlew --console=plain :test:screenshot:verifyRoborazziDebug
check ./gradlew --console=plain checkModuleGraph detektAll

echo "== planted token violation"
echo 'package ai.feature.deck
val planted = androidx.compose.ui.graphics.Color(0xFF123456)' > feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt
expect_fail python3 scripts/detoken_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt

echo "== planted radius violation"
echo 'package ai.feature.deck
val planted = androidx.compose.foundation.shape.RoundedCornerShape(11)' > feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt
expect_fail python3 scripts/radius_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt

echo "== planted contrast violation"
cp design/tokens/tokens/wire.json /tmp/wire.json
sed -i 's/"text": "#EDF1F2"/"text": "#151515"/' design/tokens/tokens/wire.json
expect_fail python3 scripts/contrast_lint.py
cp /tmp/wire.json design/tokens/tokens/wire.json

printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
