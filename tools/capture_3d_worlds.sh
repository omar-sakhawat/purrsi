#!/usr/bin/env bash
set -euo pipefail
OUT="${QA_OUT:?QA_OUT required}"
mkdir -p "$OUT"
# Keep diagnostics even when a launch, screenshot, or emulator itself fails.
collect_diagnostics() {
  status=$?
  timeout 20s adb shell dumpsys window windows > "$OUT/windows.txt" 2>&1 || true
  timeout 20s adb logcat -d > "$OUT/logcat.txt" 2>&1 || true
  echo "capture script exit=$status" > "$OUT/capture-status.txt"
}
trap collect_diagnostics EXIT
timeout 180s adb install -r "${QA_APK:?QA_APK required}"
timeout 20s adb shell wm size 540x1200
timeout 20s adb logcat -c
# Isolated renderer controls: the static OpenGL reference and direct Filament view
# distinguish an emulator graphics problem from the Compose embedding path.
for PROBE in static direct; do
  echo "Capturing control: $PROBE"
  timeout 20s adb shell am force-stop app.purrsi
  timeout 60s adb shell am start -W -n app.purrsi/com.purrsi.diag.scene3d.SceneProbeActivity --es world ocean --es probe "$PROBE" > "$OUT/launch-control-$PROBE.txt"
  sleep 10
  timeout 30s adb shell screencap -p /sdcard/scene3d-control.png
  timeout 30s adb pull /sdcard/scene3d-control.png "$OUT/control-$PROBE.png"
  timeout 20s adb logcat -d > "$OUT/logcat-control-$PROBE.txt" || true
done
for WORLD in ocean sakura synthwave cyber arcade holo ember gold noir glass nothing brutal matrix riggedcat; do
  echo "Capturing $WORLD"
  timeout 20s adb shell am force-stop app.purrsi
  timeout 60s adb shell am start -W -n app.purrsi/com.purrsi.diag.scene3d.SceneProbeActivity --es world "$WORLD" > "$OUT/launch-$WORLD.txt"
  grep -q 'Status: ok' "$OUT/launch-$WORLD.txt"
  sleep 20
  timeout 30s adb shell screencap -p /sdcard/scene3d.png
  timeout 30s adb pull /sdcard/scene3d.png "$OUT/$WORLD.png"
  timeout 20s adb logcat -d > "$OUT/logcat-$WORLD.txt" || true
  python3 tools/check_scene3d_capture.py "$OUT/$WORLD.png" || true
done
failed=0
for WORLD in ocean sakura synthwave cyber arcade holo ember gold noir glass nothing brutal matrix riggedcat; do
  python3 tools/check_scene3d_capture.py "$OUT/$WORLD.png" || failed=1
done
exit "$failed"
