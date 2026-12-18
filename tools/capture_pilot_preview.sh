#!/usr/bin/env bash
set -euo pipefail
OUT="${QA_OUT:?}"
mkdir -p "$OUT"
collect() { adb logcat -d > "$OUT/logcat.txt" 2>&1 || true; adb shell dumpsys window > "$OUT/windows.txt" 2>&1 || true; }
trap collect EXIT
adb install -r "${QA_APK:?}"
adb shell wm size 540x1200
adb shell wm density 240
adb logcat -c
adb shell am force-stop app.purrsi
adb shell am start -W -n app.purrsi/com.purrsi.MainActivity --ez purrsi_3d_preview true --ez purrsi_gray_preview true --es purrsi_preview_clip idle | tee "$OUT/launch.txt"
grep -q 'Status: ok' "$OUT/launch.txt"
sleep 30
adb shell dumpsys window > "$OUT/focus.txt"
grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]cat3d[.]Cat3dActivity' "$OUT/focus.txt"
adb shell screencap -p /sdcard/catpilot.png
adb pull /sdcard/catpilot.png "$OUT/pilot-walk-1.png"
sleep 1
adb shell screencap -p /sdcard/catpilot2.png
adb pull /sdcard/catpilot2.png "$OUT/pilot-walk-2.png"
# After sampling the walk cycle, tap the screen-space head zone. This checks
# routing and clip selection, not accurate 3D mesh picking or natural animation.
adb shell input tap 270 400
sleep 2
adb shell screencap -p /sdcard/catpilot-touch.png
adb pull /sdcard/catpilot-touch.png "$OUT/pilot-touch-head.png"
adb logcat -d > "$OUT/capture-logcat.txt"
grep -F 'Experimental cat loaded: gray blockout' "$OUT/capture-logcat.txt"
grep -F 'Debug touch zone=tap_head clip=tap_head played=true' "$OUT/capture-logcat.txt"
if grep -E 'Fatal signal.*\(app[.]purrsi\)|ANR in app[.]purrsi|Force finishing activity app[.]purrsi' "$OUT/capture-logcat.txt"; then exit 1; fi
python3 tools/check_scene3d_capture.py "$OUT/pilot-walk-1.png"
# Sampling two periodic idle poses one second apart can coincide; record this
# diagnostic without claiming that a passing comparison proves animation quality.
python3 tools/check_scene3d_motion.py "$OUT/pilot-walk-1.png" "$OUT/pilot-walk-2.png" || echo "Idle frame sample inconclusive"
# Test accessory visibility independently of the fur-colour override.
adb shell am force-stop app.purrsi
adb logcat -c
adb shell am start -W -n app.purrsi/com.purrsi.MainActivity --ez purrsi_3d_preview true --ez purrsi_gray_preview true --ez purrsi_gray_hide_glasses true --es purrsi_preview_clip idle > "$OUT/launch-no-glasses.txt"
grep -q 'Status: ok' "$OUT/launch-no-glasses.txt"
sleep 25
adb shell dumpsys window > "$OUT/focus-no-glasses.txt"
grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]cat3d[.]Cat3dActivity' "$OUT/focus-no-glasses.txt"
adb shell screencap -p /sdcard/cat-no-glasses.png
adb pull /sdcard/cat-no-glasses.png "$OUT/cat-no-glasses.png"
adb logcat -d > "$OUT/no-glasses-logcat.txt"
grep -E 'Hidden glasses nodes=[1-9][0-9]*' "$OUT/no-glasses-logcat.txt"
if grep -E 'Fatal signal.*\(app[.]purrsi\)|ANR in app[.]purrsi|Force finishing activity app[.]purrsi' "$OUT/no-glasses-logcat.txt"; then exit 1; fi
# Compare eye-region pixels, not just a function call or log message.
python3 tools/check_gray_cat_glasses.py "$OUT/pilot-walk-1.png" "$OUT/cat-no-glasses.png"
# Test a fur colour change separately while retaining the default glasses.
adb shell am force-stop app.purrsi
adb logcat -c
adb shell am start -W -n app.purrsi/com.purrsi.MainActivity --ez purrsi_3d_preview true --ez purrsi_gray_preview true --ez purrsi_gray_warm_fur true --es purrsi_preview_clip idle > "$OUT/launch-custom.txt"
grep -q 'Status: ok' "$OUT/launch-custom.txt"
sleep 25
adb shell dumpsys window > "$OUT/focus-custom.txt"
grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]cat3d[.]Cat3dActivity' "$OUT/focus-custom.txt"
adb shell screencap -p /sdcard/catpilot-custom.png
adb pull /sdcard/catpilot-custom.png "$OUT/cat-custom.png"
adb logcat -d > "$OUT/custom-logcat.txt"
grep -E 'Recolored fur materials=[1-9][0-9]*' "$OUT/custom-logcat.txt"
if grep -E 'Fatal signal.*\(app[.]purrsi\)|ANR in app[.]purrsi|Force finishing activity app[.]purrsi' "$OUT/custom-logcat.txt"; then exit 1; fi
python3 tools/check_scene3d_motion.py "$OUT/pilot-walk-1.png" "$OUT/cat-custom.png"
