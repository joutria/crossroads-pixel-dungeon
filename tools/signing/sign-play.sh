#!/bin/bash
# Signs the Google Play version (an .aab) with the private key.
#   sign-play.sh in.aab out.aab private.p12       (password in FORK_KEY_PASSWORD)
# Google Play checks this signature on every upload. See docs/fork/SIGNING.md.
set -euo pipefail
export FORK_KEY_PASSWORD
jarsigner -keystore "$3" -storetype PKCS12 -storepass:env FORK_KEY_PASSWORD -signedjar "$2" "$1" crossroads > /dev/null
[ "$(keytool -printcert -jarfile "$2" | grep -c 'SHA256:')" = 1 ] || { echo "$2 is not signed with one key" >&2; exit 1; }
keytool -printcert -jarfile "$2" | grep 'SHA256:'
