#!/bin/bash
# Checks on an Android emulator that players can update without losing anything, and that the change of
# signing key works. Uses throwaway keys, never the real one. Run by .github/workflows/test-update.yml.
#   run.sh published.apk new.apk play-unsigned.apk        (emulator of 1080x1920 already running, ANDROID_HOME set)
set -uo pipefail
pkg=com.shatteredpixel.shatteredpixeldungeon.indev
here=$(cd "$(dirname "$0")" && pwd); root=$(cd "$here/../.." && pwd)
w=$(mktemp -d); data=/data/data/$pkg
signer=$(ls -d "$ANDROID_HOME"/build-tools/*/ | sort -V | tail -1)apksigner
shots=${SHOTS:-}; n=0; bad=0

say(){ echo "[$api] $*"; }
fail(){ say "FAIL $*"; bad=1; shot "fail"; adb logcat -d -b crash | tail -40; }
shot(){ #a small picture of the screen, written in the log because it's the only place everybody can read
  [ -z "$shots" ] && [ "$1" != fail ] && return
  n=$((n+1)); adb exec-out screencap -p > "$w/s.png"
  python3 -c "from PIL import Image; Image.open('$w/s.png').convert('RGB').resize((360,640)).save('$w/s.jpg',quality=45)" &&
    echo "SHOT $api-$n-$1 $(base64 -w0 "$w/s.jpg")"; }
install(){ timeout 60 adb install -r "$1" 2>&1 | tail -1 | grep . || { echo retry >&2; adb kill-server; adb wait-for-device; timeout 60 adb install -r "$1" 2>&1 | tail -1; }; } #adb hangs now and then
must_install(){ local r; r=$(install "$1"); [ "$r" = Success ] && say "ok   $2" || fail "$2: $r"; }
start(){ adb shell am force-stop $pkg; adb logcat -c; adb shell am start -W -n $pkg/com.shatteredpixel.shatteredpixeldungeon.android.AndroidLauncher > /dev/null; sleep "${1:-12}"
  adb shell pidof $pkg > /dev/null && ! adb logcat -d | grep -q "AndroidCrashHandler" && say "ok   starts" || fail "does not start"; }
seed(){ #a player with two runs in progress
  adb shell am force-stop $pkg; adb shell "rm -rf /data/local/tmp/save $data/files/fork_errors"; adb push "$here/save" /data/local/tmp/save > /dev/null; adb push "$here/settings.xml" /data/local/tmp/save/ > /dev/null
  adb shell "u=\$(stat -c %u $data); mkdir -p $data/files $data/shared_prefs; cp -r /data/local/tmp/save/game1 /data/local/tmp/save/game2 /data/local/tmp/save/journal.dat $data/files/
    cp /data/local/tmp/save/settings.xml $data/shared_prefs/ShatteredPixelDungeon.xml; chown -R \$u:\$u $data/files $data/shared_prefs; restorecon -R $data"; }
sum(){ adb shell "md5sum $data/files/game2/game.dat" | cut -c1-32; }
keeps_run(){ #opens the first run of the list (game2) and leaves the game, which saves it again: only a run that loaded well is written
  local before; before=$(sum); start; shot title
  adb shell input tap ${TAP_PLAY:-540 1010}; sleep 3; shot runs
  adb shell input tap ${TAP_RUN:-540 750}; sleep 3; shot window
  adb shell input tap ${TAP_CONTINUE:-325 1350}; sleep 10; shot game
  adb shell input keyevent HOME; sleep 4
  [ -n "$before" ] && [ "$before" != "$(sum)" ] && [ "$(adb shell "ls $data/files" | grep -c '^game[12]')" = 2 ] &&
    say "ok   the run is still there and loads" || fail "the run was lost or does not load"
  if adb logcat -d | grep -q "AndroidCrashHandler"; then fail "closed while playing"; fi; no_errors; }
no_errors(){ #the reports the game keeps of the errors it met, even those it went on from
  local r; r=$(adb shell "cat $data/files/fork_errors/*.txt 2>/dev/null"); adb shell "rm -rf $data/files/fork_errors"
  [ -z "$r" ] && say "ok   the game met no error" || { fail "the game met an error"; echo "$r" | cut -c1-300 | head -80; }; }
tester(){ local t; t=$(adb shell "grep fork_tester $data/shared_prefs/ShatteredPixelDungeon.xml")
  [[ "$t" == *"\"$1\""* ]] && say "ok   dev menu by default: $1" || fail "dev menu by default should be $1: $t"; }

api=$(adb shell getprop ro.build.version.sdk | tr -d '\r'); adb root > /dev/null; sleep 3; adb wait-for-device
adb shell settings put global window_animation_scale 0
adb shell settings put secure immersive_mode_confirmations confirmed

oldkey(){ "$signer" sign --ks "$root/android/fork-signing.keystore" --ks-key-alias fork --ks-pass pass:spdfork --v4-signing-enabled false --out "$2" "$1"; }
oldkey "$1" "$w/published.apk"; oldkey "$2" "$w/next.apk"
bash "$root/tools/signing/new-key.sh" "$w/key" > /dev/null
export FORK_KEY_PASSWORD; FORK_KEY_PASSWORD=$(cat "$w/key/clave.txt")
for f in changed later; do bash "$root/tools/signing/sign-apk.sh" "$2" "$w/$f.apk" "$w/key/crossroads.p12" > "$w/$f.txt" || fail "signing"; done
[ "$api" = "${SHOW_CERTS:-34}" ] && cat "$w/changed.txt"

say "== step by step: published, new build, change of key, one more build"
must_install "$w/published.apk" "published build"; start 6; seed
must_install "$w/next.apk" "update to the new build"; keeps_run; tester true
must_install "$w/changed.apk" "update with the change of key"; keeps_run; tester true
must_install "$w/later.apk" "next update with the new key"; start
r=$(install "$w/next.apk")
if [ "$api" -ge 28 ]; then [ "$r" != Success ] && say "ok   the old key is no longer accepted" || fail "the old public key can still replace the game"
else say "info Android older than 9 still takes the old key: $r"; fi

say "== straight from the published build to the change of key"
adb uninstall $pkg > /dev/null; must_install "$w/published.apk" "published build"; start 6; seed
must_install "$w/changed.apk" "update with the change of key"; keeps_run

say "== new player"
adb uninstall $pkg > /dev/null; must_install "$w/changed.apk" "first install"; start; tester false
must_install "$w/later.apk" "update"; start; shot new
say "== the Google Play version next to the one from GitHub"
seed; runs=$(sum); play=com.joutria.crossroadspixeldungeon
"$signer" sign --ks "$w/key/crossroads.p12" --ks-type PKCS12 --ks-key-alias crossroads --ks-pass env:FORK_KEY_PASSWORD --v4-signing-enabled false --out "$w/play.apk" "$3"
must_install "$w/play.apk" "installs next to it"
github=$pkg; pkg=$play; data=/data/data/$play; start; tester false; seed; keeps_run; pkg=$github; data=/data/data/$github
adb shell dumpsys package $play | grep -q REQUEST_INSTALL_PACKAGES && fail "the Google Play version can install apps" || say "ok   it can't install apps"
[ "$runs" = "$(sum)" ] && say "ok   each keeps its own runs" || fail "the runs got mixed"

[ $bad = 0 ] && say "ALL GOOD" || say "SOMETHING FAILED"
exit $bad
