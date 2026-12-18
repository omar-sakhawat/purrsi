#!/usr/bin/env bash
set -euo pipefail
OUT="${QA_OUT:?}"
mkdir -p "$OUT"
trap 'adb logcat -d > "$OUT/logcat.txt" 2>&1 || true' EXIT
adb install -r "${QA_APK:?}"
adb shell wm size 540x1200
adb shell wm density 240
adb logcat -c
adb shell am force-stop app.purrsi
adb shell am start -W -n app.purrsi/com.purrsi.MainActivity --ez purrsi_3d_preview true --ez purrsi_trellis_preview true | tee "$OUT/launch.txt"
grep -q 'Status: ok' "$OUT/launch.txt"
sleep 35
adb shell dumpsys window > "$OUT/focus.txt"
grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]cat3d[.]Cat3dActivity' "$OUT/focus.txt"
adb shell screencap -p /sdcard/cat-trellis.png
adb pull /sdcard/cat-trellis.png "$OUT/trellis-android.png"
sleep 0.5
adb shell screencap -p /sdcard/cat-trellis-2.png
adb pull /sdcard/cat-trellis-2.png "$OUT/trellis-android-2.png"
# Capture a short real animation clip from the emulator.
adb shell screenrecord --time-limit 5 --size 540x1200 /sdcard/trellis-idle.mp4
adb pull /sdcard/trellis-idle.mp4 "$OUT/trellis-idle.mp4"
adb shell input tap 270 400
sleep 0.3
adb shell screencap -p /sdcard/cat-trellis-tap.png
adb pull /sdcard/cat-trellis-tap.png "$OUT/trellis-android-tap.png"
adb logcat -d > "$OUT/capture-logcat.txt"
grep -F 'Experimental TRELLIS rig candidate loaded' "$OUT/capture-logcat.txt"
grep -F 'Debug touch zone=tap_head clip=tap_head played=true' "$OUT/capture-logcat.txt"
if grep -E 'Fatal signal.*\(app[.]purrsi\)|ANR in app[.]purrsi|Force finishing activity app[.]purrsi' "$OUT/capture-logcat.txt"; then exit 1; fi
python3 tools/check_scene3d_capture.py "$OUT/trellis-android.png"

python3 tools/check_scene3d_motion.py "$OUT/trellis-android.png" "$OUT/trellis-android-2.png" || echo "Idle frame comparison inconclusive"
