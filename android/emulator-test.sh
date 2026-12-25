#!/usr/bin/env bash
# On an emulator: starts the app, sets the wallpaper through Android's own screens, and takes pictures.
set -x
mkdir -p shots; PKG=se.jonsolberg.dager
sleep 75; adb install -r app/build/outputs/apk/release/app-release.apk; adb logcat -c
shot() { adb exec-out screencap -p > "shots/$1.png"; }
tap() { # the first thing on screen whose text matches
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null; adb pull /sdcard/ui.xml "shots/ui.xml" >/dev/null
  XY=$(python3 - "$1" <<'PY'
import re, sys, xml.etree.ElementTree as ET
for n in ET.parse('shots/ui.xml').iter('node'):
    if re.search(sys.argv[1], n.get('text', '') + '|' + n.get('content-desc', ''), re.I):
        a = list(map(int, re.findall(r'\d+', n.get('bounds')))); print((a[0] + a[2]) // 2, (a[1] + a[3]) // 2); break
PY
)
  if [ -n "$XY" ]; then adb shell input tap $XY; else echo "NOT FOUND: $1"; fi
}
adb shell am start -W -n $PKG/.MainActivity; sleep 12
tap 'got it'; sleep 1; adb shell input tap 540 900; sleep 1; shot 1-app
adb shell input tap 588 2290; sleep 3; shot 1b-button; tap '^Moving'; sleep 8; shot 1c-moving; adb shell input keyevent BACK; sleep 2
adb shell am start -a android.service.wallpaper.CHANGE_LIVE_WALLPAPER --ecn android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT $PKG/.DagerWallpaper
sleep 12; shot 2-preview
tap 'set wallpaper|^apply|^done'; sleep 3; shot 3-choose
tap 'home screen and lock|home and lock|^home screen'; sleep 5
adb shell input keyevent HOME; sleep 8; shot 4-home; sleep 25; shot 4b-home
adb shell dumpsys wallpaper | grep -iE "mWallpaperComponent|dager" | head -5 | tee shots/wallpaper.txt
# a setting changed in the app has to reach the wallpaper
adb shell am start -W -n $PKG/.MainActivity; sleep 3
adb shell input tap 540 900; sleep 1; adb shell input tap 832 2290; sleep 2; shot 6-settings
adb shell input tap 803 1079; sleep 2; tap '^Snow'; sleep 2; shot 7-snow-app
adb shell input keyevent HOME; sleep 8; shot 8-snow-home
A=$(adb shell pidof $PKG); echo "pid $A" >> shots/wallpaper.txt
sleep 4; adb exec-out screencap -p > shots/5-home-later.png
echo "seen: $(adb shell top -b -n 1 -d 5 | grep -E 'dager|sandboxed' | head -3)" >> shots/wallpaper.txt
adb shell am start -W -a android.settings.SETTINGS; sleep 8
echo "hidden: $(adb shell top -b -n 2 -d 5 | grep -E 'dager|sandboxed' | tail -3)" >> shots/wallpaper.txt
# a phone without Android's wallpaper screen: the explanation, then a still picture
adb shell pm disable-user --user 0 com.android.wallpaper.livepicker
adb shell am force-stop $PKG; adb shell am start -W -n $PKG/.MainActivity; sleep 8; adb shell input tap 540 300; sleep 1
adb shell input tap 588 2290; sleep 3; tap '^Moving'; sleep 3; shot 9-no-picker
tap 'still picture, home'; sleep 12; adb shell input keyevent HOME; sleep 15; shot 10-still-home
adb shell dumpsys wallpaper | grep mWallpaperComponent >> shots/wallpaper.txt
# the half-hourly job on its own, with the app not running
adb shell am kill $PKG; sleep 2; echo "app before the job: [$(adb shell pidof $PKG)]" >> shots/wallpaper.txt
adb shell cmd jobscheduler run -f $PKG 1; sleep 25
adb shell dumpsys jobscheduler | grep -A12 "dager/.StillPicture" | grep -E "PERIODIC|PERSISTED" | head -3 >> shots/wallpaper.txt
adb logcat -d -s Dager >> shots/wallpaper.txt
adb logcat -d > shots/logcat.txt; grep -E "FATAL|AndroidRuntime|chromium.*(Error|error)" shots/logcat.txt > shots/problems.txt || true
cp app/build/outputs/apk/release/app-release.apk shots/Dager-test.apk
exit 0
