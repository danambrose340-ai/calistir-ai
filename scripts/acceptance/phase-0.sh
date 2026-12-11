#!/usr/bin/env bash
# Phase 0 exit gate. Every check must pass; planted violations must fail CI
# scripts. Run from the repo root.
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
step() { printf '\n== %s\n' "$1"; }
check() { if "$@"; then printf 'PASS  %s\n' "$*"; else printf 'FAIL  %s\n' "$*"; FAIL=1; fi; }
expect_fail() { if "$@" >/dev/null 2>&1; then printf 'FAIL (expected to fail) %s\n' "$*"; FAIL=1; else printf 'PASS  (failed as planted) %s\n' "$*"; fi; }

step "ADRs present"
for n in 001 002 003 004 005; do
  if ls docs/adr/ADR-"$n"-* >/dev/null 2>&1; then echo "PASS  ADR-$n"; else echo "FAIL  ADR-$n"; FAIL=1; fi
done

step "documentation"
for f in docs/phase-log.md docs/phase-log-template.md CONTRIBUTING.md .github/pull_request_template.md; do
  [ -s "$f" ] && echo "PASS  $f" || { echo "FAIL  $f"; FAIL=1; }
done

step "build and tests"
check ./gradlew --console=plain assembleDebug
check ./gradlew --console=plain test
check ./gradlew --console=plain :test:screenshot:verifyRoborazziDebug

step "law lints"
check python3 scripts/detoken_lint.py
check python3 scripts/contrast_lint.py
check python3 scripts/radius_lint.py
check python3 scripts/secret_scan.py
check python3 scripts/dependency_allowlist.py
check ./gradlew --console=plain checkModuleGraph
check ./gradlew --console=plain detektAll

step "rust core"
check bash -c 'cd core/crypto/rust && cargo clippy --all-targets -- -D warnings'
check bash -c 'cd core/crypto/rust && cargo test --quiet'

step "planted token violation fails"
printf 'package ai.feature.deck\n\nval planted = androidx.compose.ui.graphics.Color(0xFF123456)\n' > feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt
expect_fail python3 scripts/detoken_lint.py
rm feature/deck/src/main/kotlin/ai/feature/deck/Planted.kt

step "planted banned dependency fails"
cp app/build.gradle.kts /tmp/app.gradle.bak
sed -i 's|implementation(libs.androidx.core.ktx)|implementation("com.google.firebase:firebase-analytics:23.0.0")|' app/build.gradle.kts
expect_fail python3 scripts/dependency_allowlist.py
cp /tmp/app.gradle.bak app/build.gradle.kts

step "planted secret fails"
printf 'token AKIAABCDEFGHIJKLMNOP\n' > SECRET_PLANTED.md
expect_fail python3 scripts/secret_scan.py
rm SECRET_PLANTED.md

step "branch protection"
if command -v gh >/dev/null && gh api repos/:owner/:repo/branches/main/protection >/dev/null 2>&1; then
  echo "PASS  main is protected"
else
  echo "FAIL  main has no branch protection"
  FAIL=1
fi

printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
