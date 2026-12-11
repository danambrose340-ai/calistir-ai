#!/usr/bin/env bash
set -uo pipefail
export JAVA_HOME="${JAVA_HOME:-/usr/lib/jvm/java-21-openjdk-amd64}"
FAIL=0
check() { if "$@"; then echo "PASS  $*"; else echo "FAIL  $*"; FAIL=1; fi; }
check ./gradlew --console=plain :core:model:test
check ./gradlew --console=plain :adapter:sms:testDebugUnitTest
check ./gradlew --console=plain :adapter:whatsapp:testDebugUnitTest
check ./gradlew --console=plain :adapter:telegram:testDebugUnitTest
check ./gradlew --console=plain checkModuleGraph detektAll
check python3 scripts/detoken_lint.py
printf '\nACCEPTANCE %s\n' "$([ $FAIL -eq 0 ] && echo PASS || echo FAIL)"
exit $FAIL
