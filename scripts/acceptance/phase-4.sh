#!/usr/bin/env bash
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
check() { if "$@"; then echo "PASS  $*"; else echo "FAIL  $*"; FAIL=1; fi; }

check ./gradlew --console=plain :app:testDebugUnitTest
check ./gradlew --console=plain :feature:lock:testDebugUnitTest
check python3 scripts/detoken_lint.py
check python3 scripts/contrast_lint.py
check python3 scripts/secret_scan.py
check ./gradlew --console=plain checkModuleGraph detektAll
check ./gradlew --console=plain :test:screenshot:verifyRoborazziDebug

./scripts/emulator.sh start >/dev/null 2>&1 || true
if adb devices | grep -q "device$"; then
  check ./gradlew --console=plain :app:connectedDebugAndroidTest
else
  echo "FAIL  no device for cold start"; FAIL=1
fi
printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
