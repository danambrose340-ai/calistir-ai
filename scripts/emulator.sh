#!/usr/bin/env bash
# Headless emulator for instrumented tests. start|stop
set -euo pipefail
SDK="${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}"
AVD="calistir-api35"
case "${1:-start}" in
  start)
    if ! adb devices | grep -q "emulator-.*device"; then
      [ -d "$HOME/.android/avd/$AVD.avd" ] || \
        echo no | "$SDK/cmdline-tools/22.0/bin/avdmanager" create avd -n "$AVD" \
          -k "system-images;android-35;google_apis;x86_64" -d pixel_5
      nohup "$SDK/emulator/emulator" -avd "$AVD" -no-window -no-audio -no-boot-anim \
        -gpu swiftshader_indirect -no-snapshot > /tmp/emulator.log 2>&1 &
      adb wait-for-device
      for _ in $(seq 1 90); do
        [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
        sleep 2
      done
      adb root >/dev/null 2>&1 || true
    fi
    echo "emulator ready"
    ;;
  stop)
    adb emu kill >/dev/null 2>&1 || true
    echo stopped
    ;;
esac
