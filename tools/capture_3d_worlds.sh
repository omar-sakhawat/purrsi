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
DEFAULT_WORLDS="riggedcat ocean_rigged sakura_rigged synthwave_rigged cyber_rigged arcade_rigged holo_rigged ember_rigged gold_rigged noir_rigged glass_rigged nothing_rigged brutal_rigged matrix_rigged ocean sakura synthwave cyber arcade holo ember gold noir glass nothing brutal matrix"
read -r -a WORLDS <<< "${QA_WORLDS:-$DEFAULT_WORLDS}"
for WORLD in "${WORLDS[@]}"; do
  case "$WORLD" in
    riggedcat|mainecat|blinkcat|ocean|sakura|synthwave|cyber|arcade|holo|ember|gold|noir|glass|nothing|brutal|matrix|ocean_rigged|sakura_rigged|synthwave_rigged|cyber_rigged|arcade_rigged|holo_rigged|ember_rigged|gold_rigged|noir_rigged|glass_rigged|nothing_rigged|brutal_rigged|matrix_rigged) ;;
    *) echo "Unknown scene: $WORLD" >&2; exit 1 ;;
  esac
done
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
for WORLD in "${WORLDS[@]}"; do
  echo "Capturing $WORLD"
  timeout 20s adb shell am force-stop app.purrsi
  timeout 20s adb logcat -c
  clip_args=()
  if [ "$WORLD" = riggedcat ]; then clip_args=(--es clip walk); fi
  if [ "$WORLD" = blinkcat ]; then clip_args=(--es clip open); fi
  timeout 60s adb shell am start -W -n app.purrsi/com.purrsi.diag.scene3d.SceneProbeActivity --es world "$WORLD" "${clip_args[@]}" > "$OUT/launch-$WORLD.txt"
  grep -q 'Status: ok' "$OUT/launch-$WORLD.txt"
  sleep 20
  timeout 20s adb shell dumpsys window > "$OUT/window-$WORLD.txt"
  # On overloaded Google API emulators, the unrelated Pixel Launcher can ANR
  # behind the app, then pop a system dialog over the probe. Dismiss ONLY that
  # specific launcher dialog, never an app.purrsi crash/ANR.
  if grep -E 'mCurrentFocus=.*Application Not Responding: com[.]google[.]android[.]apps[.]nexuslauncher' "$OUT/window-$WORLD.txt"; then
    timeout 30s adb shell uiautomator dump /sdcard/purrsi-window.xml >/dev/null
    timeout 20s adb pull /sdcard/purrsi-window.xml "$OUT/launcher-anr-$WORLD.xml" >/dev/null
    coords=$(python3 tools/find_launcher_anr_close.py "$OUT/launcher-anr-$WORLD.xml")
    echo "Dismissing verified Pixel Launcher ANR at $coords"
    timeout 20s adb shell input tap $coords
    sleep 3
    timeout 20s adb shell dumpsys window > "$OUT/window-$WORLD.txt"
  fi
  timeout 30s adb shell screencap -p /sdcard/scene3d.png
  timeout 30s adb pull /sdcard/scene3d.png "$OUT/$WORLD.png"
  if [ "$WORLD" = riggedcat ]; then
    sleep 0.6
    timeout 30s adb shell screencap -p /sdcard/scene3d-second.png
    timeout 30s adb pull /sdcard/scene3d-second.png "$OUT/riggedcat-second.png"
  fi
  if [ "$WORLD" = blinkcat ]; then
    # The activity does not handle onNewIntent, so launch a fresh instance.
    timeout 20s adb shell am force-stop app.purrsi
    timeout 60s adb shell am start -W -n app.purrsi/com.purrsi.diag.scene3d.SceneProbeActivity --es world blinkcat --es clip closed > "$OUT/launch-blinkcat-closed.txt"
    sleep 3
    timeout 30s adb shell screencap -p /sdcard/scene3d-closed.png
    timeout 30s adb pull /sdcard/scene3d-closed.png "$OUT/blinkcat-closed.png"
    timeout 20s adb shell dumpsys window > "$OUT/window-blinkcat-closed.txt"
    grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]diag[.]scene3d[.]SceneProbeActivity' "$OUT/window-blinkcat-closed.txt"
    python3 tools/check_scene3d_motion.py "$OUT/blinkcat.png" "$OUT/blinkcat-closed.png"
  fi
  timeout 20s adb logcat -d > "$OUT/logcat-$WORLD.txt" || true
  # A launcher, crash or ANR dialog can be nonblank. Require the actual probe
  # window to have focus and reject explicit crashes as well as blank frames.
  if ! grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]diag[.]scene3d[.]SceneProbeActivity' "$OUT/window-$WORLD.txt"; then
    echo "Foreground is not the 3D probe for $WORLD" >&2
    exit 1
  fi
  if grep -E 'Fatal signal.*\(app[.]purrsi\)|ANR in app[.]purrsi|Force finishing activity app[.]purrsi' "$OUT/logcat-$WORLD.txt"; then
    echo "Crash or ANR during $WORLD" >&2
    exit 1
  fi
  python3 tools/check_scene3d_capture.py "$OUT/$WORLD.png" || true
done
if [[ " ${WORLDS[*]} " == *" blinkcat "* ]]; then
  # Check explicit open/closed frames in all newly animated themed cats.
  for THEME in sakura arcade glass; do
    for FRAME in open closed; do
      timeout 20s adb shell am force-stop app.purrsi
      timeout 60s adb shell am start -W -n app.purrsi/com.purrsi.diag.scene3d.SceneProbeActivity --es world "illustrated-$THEME" --es clip "$FRAME" > "$OUT/launch-$THEME-$FRAME.txt"
      sleep 3
      timeout 20s adb shell dumpsys window > "$OUT/window-$THEME-$FRAME.txt"
      grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]diag[.]scene3d[.]SceneProbeActivity' "$OUT/window-$THEME-$FRAME.txt"
      timeout 30s adb shell screencap -p /sdcard/purrsi-frame.png
      timeout 30s adb pull /sdcard/purrsi-frame.png "$OUT/$THEME-$FRAME.png" >/dev/null
    done
    python3 tools/check_scene3d_motion.py "$OUT/$THEME-open.png" "$OUT/$THEME-closed.png"
  done
  # Also capture the actual app home, not just the isolated animation probe.
  # Initial launch creates preferences; every captured theme is selected explicitly below.
  # 540x1200 at the Pixel 6 default density is only ~206dp wide, which is not a
  # representative phone layout. 240dpi makes the screenshot 360x800dp.
  timeout 20s adb shell wm density 240
  timeout 20s adb shell am force-stop app.purrsi
  timeout 60s adb shell am start -W -n app.purrsi/com.purrsi.MainActivity > "$OUT/launch-home.txt"
  sleep 20
  timeout 20s adb shell dumpsys window > "$OUT/window-home-before.txt"
  if grep -q 'mCurrentFocus=.*DexOnboardingActivity' "$OUT/window-home-before.txt"; then
    timeout 20s adb shell input keyevent KEYCODE_BACK
    sleep 10
  fi
  timeout 20s adb shell dumpsys window > "$OUT/window-home.txt"
  timeout 30s adb shell screencap -p /sdcard/purrsi-home.png
  timeout 30s adb pull /sdcard/purrsi-home.png "$OUT/initial-home.png"
  timeout 20s adb logcat -d > "$OUT/logcat-home.txt" || true
  # This is a fresh CI emulator only. Root access lets us switch real app
  # preferences without embedding fake navigation or hard-coded sample stats.
  timeout 30s adb root
  timeout 60s adb wait-for-device
  PREF=/data/data/app.purrsi/shared_prefs/purrsi_companion_prefs.xml
  OWNER=$(timeout 20s adb shell stat -c '%u:%g' /data/data/app.purrsi | tr -d '\r')
  for THEME in ocean cyber sakura arcade glass synthwave noir nothing brutal holo matrix ember gold; do
    timeout 20s adb shell am force-stop app.purrsi
    timeout 20s adb pull "$PREF" "$OUT/qa-prefs.xml" >/dev/null
    python3 tools/set_qa_theme.py "$OUT/qa-prefs.xml" "$THEME"
    timeout 20s adb push "$OUT/qa-prefs.xml" /data/local/tmp/purrsi-prefs.xml >/dev/null
    timeout 20s adb shell cp /data/local/tmp/purrsi-prefs.xml "$PREF"
    timeout 20s adb shell chown "$OWNER" "$PREF"
    timeout 20s adb shell chmod 660 "$PREF"
    timeout 20s adb logcat -c
    timeout 60s adb shell am start -W -n app.purrsi/com.purrsi.MainActivity > "$OUT/launch-home-$THEME.txt"
    sleep 12
    timeout 20s adb shell dumpsys window > "$OUT/window-home-$THEME.txt"
    grep -E 'mCurrentFocus=.*app[.]purrsi/com[.]purrsi[.]MainActivity' "$OUT/window-home-$THEME.txt"
    timeout 30s adb shell screencap -p /sdcard/purrsi-home.png
    timeout 30s adb pull /sdcard/purrsi-home.png "$OUT/$THEME-home.png" >/dev/null
    timeout 20s adb logcat -d > "$OUT/logcat-home-$THEME.txt"
    if [ "${QA_REFERENCE_STUDY:-false}" = "true" ]; then
      EXPECTED="ConceptHome rendered theme=$THEME"
    else
      EXPECTED="ShowcaseHome rendered theme=$THEME"
    fi
    if ! grep -F "$EXPECTED" "$OUT/logcat-home-$THEME.txt"; then
      echo "The expected QA home did not render for $THEME" >&2; exit 1
    fi
    python3 tools/check_scene3d_capture.py "$OUT/$THEME-home.png"
  done
  rm -f "$OUT/qa-prefs.xml"
fi
if [[ " ${WORLDS[*]} " == *" riggedcat "* ]]; then
  python3 tools/check_scene3d_motion.py "$OUT/riggedcat.png" "$OUT/riggedcat-second.png"
fi
failed=0
for WORLD in "${WORLDS[@]}"; do
  python3 tools/check_scene3d_capture.py "$OUT/$WORLD.png" || failed=1
done
exit "$failed"
