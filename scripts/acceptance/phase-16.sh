#!/usr/bin/env bash
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
check() { if "$@"; then echo "PASS  $*"; else echo "FAIL  $*"; FAIL=1; fi; }
for f in docs/manual/tenant-manual.md docs/manual/claims-matrix.md docs/manual/burn-drill.md docs/release-checklist.md; do
  [ -s "$f" ] && echo "PASS  $f" || { echo "FAIL  $f"; FAIL=1; }
done
check ./gradlew --console=plain :feature:leakreport:testDebugUnitTest
check ./gradlew --console=plain quality
printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
