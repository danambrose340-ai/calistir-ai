#!/usr/bin/env bash
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
check() { if "$@"; then echo "PASS  $*"; else echo "FAIL  $*"; FAIL=1; fi; }
check python3 scripts/privacy_check.py
check python3 scripts/dependency_allowlist.py
check ./gradlew --console=plain :feature:settings:testDebugUnitTest
check ./gradlew --console=plain :design:components:testDebugUnitTest
check ./gradlew --console=plain :test:screenshot:verifyRoborazziDebug
check ./gradlew --console=plain checkModuleGraph detektAll
./scripts/emulator.sh start >/dev/null 2>&1 || true
if adb devices | grep -q "device$"; then
  check ./gradlew --console=plain :app:connectedDebugAndroidTest
else
  echo "FAIL  no device"; FAIL=1
fi
printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
