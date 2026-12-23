#!/bin/bash
# Signs an APK of the fork with the private key, keeping the proof that the old public key handed over to it.
#   sign-apk.sh in.apk out.apk private.p12
# The password of private.p12 is read from FORK_KEY_PASSWORD. Needs the Android build tools (ANDROID_HOME).
# Android 9 and newer check the private key. Android 5 to 8 don't know about key changes: they get the old signature.
# Not used for the published APK, only by the test of a possible change of key. See docs/fork/SIGNING.md.
set -euo pipefail
in=$1 out=$2 key=$3
root=$(cd "$(dirname "$0")/../.." && pwd)
export FORK_KEY_PASSWORD
signer=$(ls -d "$ANDROID_HOME"/build-tools/*/ | sort -V | tail -1)apksigner
old=(--ks "$root/android/fork-signing.keystore" --ks-key-alias fork --ks-pass pass:spdfork)
new=(--ks "$key" --ks-type PKCS12 --ks-key-alias crossroads --ks-pass env:FORK_KEY_PASSWORD)
lineage=$(mktemp -u)
trap 'rm -f "$lineage"' EXIT

"$signer" rotate --out "$lineage" --old-signer "${old[@]}" --new-signer "${new[@]}"
# never raise --rotation-min-sdk-version again: Android 9 to 12 phones that already changed key would stop updating
"$signer" sign "${old[@]}" --next-signer "${new[@]}" --lineage "$lineage" \
  --rotation-min-sdk-version 28 --v4-signing-enabled false --out "$out" "$in"
"$signer" verify --min-sdk-version 28 --print-certs "$out"
