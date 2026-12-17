#!/usr/bin/env bash
set -euo pipefail
OUT="${QA_OUT:?QA_OUT required}"
mkdir -p "$OUT"
adb install -r "${QA_APK:?QA_APK required}"
adb logcat -c
for WORLD in ocean sakura synthwave cyber arcade holo ember gold; do
  adb shell am force-stop app.purrsi
  adb shell am start -W -n app.purrsi/com.purrsi.diag.scene3d.SceneProbeActivity --es world "$WORLD" > "$OUT/launch-$WORLD.txt"
  grep -q 'Status: ok' "$OUT/launch-$WORLD.txt"
  sleep 20
  adb shell screencap -p /sdcard/scene3d.png
  adb pull /sdcard/scene3d.png "$OUT/$WORLD.png"
done
adb shell dumpsys window windows > "$OUT/windows.txt"
adb logcat -d > "$OUT/logcat.txt"
for WORLD in ocean sakura synthwave cyber arcade holo ember gold; do
  python3 tools/check_scene3d_capture.py "$OUT/$WORLD.png"
done
