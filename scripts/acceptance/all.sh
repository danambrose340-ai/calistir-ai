#!/usr/bin/env bash
# Orchestrator gate: every phase in order. Stops at the first red phase.
# Phase 6 was split into 6a/6b; the sequence is explicit so a missing script
# cannot masquerade as a passed phase.
set -uo pipefail
PHASES=(0 1 2 3 4 5 6a 6b 7 8 9 10 11 12 13 14 15 16)
for n in "${PHASES[@]}"; do
  script="scripts/acceptance/phase-$n.sh"
  [ -x "$script" ] || { echo "missing $script"; exit 1; }
  echo "=== phase $n"
  if ! "$script" > "/tmp/acceptance-$n.log" 2>&1; then
    echo "PHASE $n FAILED (log /tmp/acceptance-$n.log)"; tail -20 "/tmp/acceptance-$n.log"; exit 1
  fi
  echo "PHASE $n PASS"
done
echo "ALL PHASES PASS"
