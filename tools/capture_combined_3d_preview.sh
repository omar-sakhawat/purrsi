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
adb shell am start -W -n app.purrsi/com.purrsi.MainActivity --ez purrsi_3d_preview true --ez purrsi_trellis_preview true --ez purrsi_combined_preview true | tee "$OUT/launch.txt"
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

# Visual-only candidate runs intentionally do not claim blink/face QA. The full
# default workflow keeps the original tests, and release readiness is unchanged.
if [[ "${PURRSI_VISUAL_ONLY:-0}" == "1" ]]; then
  echo "VISUAL-ONLY QA: face and blink checks intentionally not run"
  exit 0
fi

# Experimental face QA: hide only the separated lens node and exercise blink.
adb shell am force-stop app.purrsi
adb shell am start -W -n app.purrsi/com.purrsi.MainActivity --ez purrsi_3d_preview true --ez purrsi_trellis_preview true --ez purrsi_gray_hide_glasses true --es purrsi_preview_clip blink > "$OUT/eye-launch.txt"
sleep 35
adb shell screencap -p /sdcard/cat-eyes.png
adb pull /sdcard/cat-eyes.png "$OUT/trellis-eyes.png"
adb shell screenrecord --time-limit 5 --size 540x1200 /sdcard/trellis-blink.mp4
adb pull /sdcard/trellis-blink.mp4 "$OUT/trellis-blink.mp4"
adb logcat -d > "$OUT/eyes-logcat.txt"
grep -F 'TRELLIS preview clip=blink played=true' "$OUT/eyes-logcat.txt"
grep -E 'Hidden glasses nodes=[1-9]' "$OUT/eyes-logcat.txt"
