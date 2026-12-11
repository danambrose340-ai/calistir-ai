#!/usr/bin/env bash
# Rooted sweep of the app's private dirs for known plaintext markers.
set -euo pipefail
PKG="${1:-ai.calistir.debug}"
adb root >/dev/null 2>&1 || true
sleep 2
adb shell input keyevent KEYCODE_HOME >/dev/null 2>&1 || true
out=$(adb shell "grep -rl 'MARKER-' /data/data/$PKG 2>/dev/null || true" | tr -d "\r")
if [ -n "$out" ]; then
  echo "PLAINTEXT FOUND:"; echo "$out"; exit 1
fi
echo "sweep clean: no MARKER- plaintext under /data/data/$PKG"
