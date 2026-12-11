#!/usr/bin/env bash
# Phase 2 exit gate: lock machine, credentials, attestation.
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
check() { if "$@"; then echo "PASS  $*"; else echo "FAIL  $*"; FAIL=1; fi; }

check ./gradlew --console=plain :feature:lock:testDebugUnitTest
check ./gradlew --console=plain :app:testDebugUnitTest
check python3 scripts/detoken_lint.py
check python3 scripts/contrast_lint.py
check python3 scripts/secret_scan.py
check python3 scripts/dependency_allowlist.py
check ./gradlew --console=plain checkModuleGraph detektAll

./scripts/emulator.sh start >/dev/null 2>&1 || true
if adb devices | grep -q "device$"; then
  check ./gradlew --console=plain :feature:lock:connectedDebugAndroidTest
else
  echo "FAIL  no device for escalation run"; FAIL=1
fi

printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
