#!/usr/bin/env bash
set -euo pipefail
OUT="${QA_OUT:?}"
mkdir -p "$OUT"
trap 'adb logcat -d > "$OUT/logcat-tail.txt" 2>&1 || true' EXIT
adb install -r "${QA_APK:?}"
adb shell wm size 540x1200
adb shell wm density 240
adb logcat -c
adb shell am force-stop app.purrsi
adb shell am start -W -n app.purrsi/com.purrsi.MainActivity \
  --ez purrsi_3d_preview true \
  --ez purrsi_motion_stage_preview true \
  --es purrsi_preview_clip wave | tee "$OUT/launch.txt"
grep -q 'Status: ok' "$OUT/launch.txt"
sleep 25
adb shell dumpsys window > "$OUT/focus.txt"
grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]cat3d[.]Cat3dActivity' "$OUT/focus.txt"
adb shell screencap -p /sdcard/cyber-motion-wave-a.png
adb pull /sdcard/cyber-motion-wave-a.png "$OUT/cyber-motion-wave-a.png"
sleep 1
adb shell screencap -p /sdcard/cyber-motion-wave-b.png
adb pull /sdcard/cyber-motion-wave-b.png "$OUT/cyber-motion-wave-b.png"
adb shell screenrecord --time-limit 5 --size 540x1200 /sdcard/cyber-motion-wave.mp4
adb pull /sdcard/cyber-motion-wave.mp4 "$OUT/cyber-motion-wave.mp4"
# Test touch routing to the real experimental tap_belly clip (not a hard-coded alias).
adb shell input tap 270 690
sleep 0.5
adb logcat -d > "$OUT/capture-logcat.txt"
grep -F 'Experimental Cyber motion-stage asset loaded' "$OUT/capture-logcat.txt"
grep -F 'Cyber motion-stage preview clip=wave played=true' "$OUT/capture-logcat.txt"
grep -F 'Debug touch zone=tap_belly clip=tap_belly played=true' "$OUT/capture-logcat.txt"
if grep -E 'Fatal signal.*\(app[.]purrsi\)|ANR in app[.]purrsi|Force finishing activity app[.]purrsi' "$OUT/capture-logcat.txt"; then exit 1; fi
python3 tools/check_scene3d_capture.py "$OUT/cyber-motion-wave-a.png"
python3 tools/check_scene3d_motion.py "$OUT/cyber-motion-wave-a.png" "$OUT/cyber-motion-wave-b.png"
echo 'Experimental Cyber motion-stage Android preview checks passed.'
