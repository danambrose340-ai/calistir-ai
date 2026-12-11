#!/usr/bin/env bash
# Orchestrator gate: every phase in order. Stops at the first red phase.
set -uo pipefail
for n in $(seq 0 16); do
  script="scripts/acceptance/phase-$n.sh"
  [ -x "$script" ] || { echo "missing $script"; exit 1; }
  echo "=== phase $n"
  if ! "$script" > "/tmp/acceptance-$n.log" 2>&1; then
    echo "PHASE $n FAILED (log /tmp/acceptance-$n.log)"; tail -20 "/tmp/acceptance-$n.log"; exit 1
  fi
  echo "PHASE $n PASS"
done
echo "ALL PHASES PASS"
