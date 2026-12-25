#!/bin/bash
# Checks on an Android emulator that a backup made in the GitHub APK (the beta) is restored in the Google Play version:
# Settings, Data, Backup & Restore in each one, with the same folder. Run by .github/workflows/test-update.yml.
#   backup.sh published.apk play-signed.apk        (emulator of 1080x1920 already running, Android 11 or newer)
set -uo pipefail
beta=com.shatteredpixel.shatteredpixeldungeon.indev; play=com.joutria.crossroadspixeldungeon
here=$(cd "$(dirname "$0")" && pwd); w=$(mktemp -d); folder=CrossroadsBackups; n=0; bad=0

say(){ echo "[$api] $*"; }
fail(){ say "FAIL $*"; bad=1; shot fail; adb logcat -d -b crash | tail -30; }
shot(){ n=$((n+1)); adb exec-out screencap -p > "$w/s.png" #written in the log, like run.sh
  python3 -c "from PIL import Image; Image.open('$w/s.png').convert('RGB').resize((360,640)).save('$w/s.jpg',quality=50)" &&
    echo "SHOT $api-b$n-$1 $(base64 -w0 "$w/s.jpg")"; }
tap(){ adb shell input tap $1; sleep "${2:-2}"; }
press(){ #taps the system button or folder with this text; the game itself draws everything and has no texts to find
  local i at
  for i in 1 2 3 4 5; do
    adb shell uiautomator dump /sdcard/u.xml > /dev/null 2>&1; adb exec-out cat /sdcard/u.xml > "$w/u.xml"
    at=$(python3 - "$w/u.xml" "$1" <<'P'
import re, sys, xml.etree.ElementTree as xml
try: nodes = list(xml.parse(sys.argv[1]).iter("node"))
except Exception: nodes = []
for e in nodes:
    if re.fullmatch(sys.argv[2], e.get("text") or e.get("content-desc") or "", re.I) and e.get("enabled") == "true":
        a, b, c, d = map(int, re.findall(r"\d+", e.get("bounds"))); print((a + c) // 2, (b + d) // 2); break
else: print("  on screen:", [e.get("text") or e.get("content-desc") for e in nodes if e.get("text") or e.get("content-desc")], file=sys.stderr)
P
)
    [ -n "$at" ] && { say "press $1 ($at)"; tap "$at" 3; return 0; }; sleep 2
  done; return 1; }
put(){ #package, folder of files
  local d=/data/data/$1; adb shell am force-stop $1; adb shell rm -rf /data/local/tmp/b; adb push "$2" /data/local/tmp/b > /dev/null
  adb shell "u=\$(stat -c %u $d); mkdir -p $d/files $d/shared_prefs; cp /data/local/tmp/b/settings.xml $d/shared_prefs/ShatteredPixelDungeon.xml
    cp /data/local/tmp/b/*.dat $d/files/ 2>/dev/null; chown -R \$u:\$u $d/files $d/shared_prefs; restorecon -R $d"; }
get(){ local f; mkdir -p "$2"; for f in $(adb shell "ls /data/data/$1/files" | tr -d '\r' | grep dat$); do adb exec-out cat /data/data/$1/files/$f > "$2/$f"; done
  adb exec-out cat /data/data/$1/shared_prefs/ShatteredPixelDungeon.xml > "$2/settings.xml"; }
start(){ adb logcat -c; adb shell am start -W -n $1/com.shatteredpixel.shatteredpixeldungeon.android.AndroidLauncher > /dev/null; sleep 12
  adb shell pidof $1 > /dev/null && say "ok   $1 starts" || fail "$1 does not start"; }
backup_window(){ tap "${TAP_SETTINGS:-300 1635}"; shot settings; tap "${TAP_DATA:-540 1500}"; shot data; tap "${TAP_BACKUP:-540 1200}"; shot window; }
choose_folder(){
  tap "${TAP_ASSIGN:-540 1150}" 5; shot picker
  press "$folder" || { press Documents || { press "Show roots" && press "$(adb shell getprop ro.product.model | tr -d '\r')" && press Documents; }; press "$folder"; }
  press "Use this folder|Select" && press "Allow" && say "ok   folder chosen" || fail "could not choose the folder"; shot folder; }
closed(){ if adb logcat -d | grep -q "AndroidCrashHandler\|FATAL EXCEPTION"; then fail "$1 closed"; fi; }

api=$(adb shell getprop ro.build.version.sdk | tr -d '\r'); adb root > /dev/null; sleep 3; adb wait-for-device
adb shell settings put secure immersive_mode_confirmations confirmed
adb shell mkdir -p /sdcard/Documents/$folder
adb uninstall $beta > /dev/null 2>&1; adb uninstall $play > /dev/null 2>&1
adb install -r "$1" | tail -1; adb install -r "$2" | tail -1
python3 "$here/backup_data.py" seed "$w/seed"

say "== backup in the beta"
start $beta; put $beta "$w/seed/beta"; start $beta; shot beta
backup_window; choose_folder
tap "${TAP_CREATE:-540 1000}"; shot confirm; sleep 4; tap "${TAP_CONFIRM_CREATE:-540 1100}" 3; shot created
adb shell ls -l /sdcard/Documents/$folder | tee "$w/ls"; grep -q backup.dat "$w/ls" && say "ok   backup.dat written" || fail "no backup.dat"
closed beta; adb shell am force-stop $beta; get $beta "$w/got/beta"

say "== restore in the Google Play version"
start $play; put $play "$w/seed/play"; start $play; shot play
backup_window; choose_folder
tap "${TAP_RESTORE:-540 1170}"; shot confirm; sleep 4; tap "${TAP_CONFIRM_RESTORE:-540 1100}" 6; shot restored
closed play; adb shell am force-stop $play; sleep 1; get $play "$w/got/play"
python3 "$here/backup_data.py" check "$w/got/beta" "$w/got/play" && say "ok   everything arrived" || fail "the progress is not the same"

say "== the Google Play version opens with it"
start $play; tap "${TAP_RANKINGS:-300 1300}" 4; shot rankings; closed play

[ $bad = 0 ] && say "BACKUP ALL GOOD" || say "BACKUP FAILED"
exit $bad
