#!/bin/bash
# Signs the Google Play version (an .aab) with the private key.
#   sign-play.sh in.aab out.aab private.p12       (password in FORK_KEY_PASSWORD)
# Stops unless the signature is the one of the fork's private key, whose fingerprint is public.
# Google Play checks this signature on every upload. See docs/fork/SIGNING.md.
set -euo pipefail
export FORK_KEY_PASSWORD
fingerprint=${FORK_KEY_SHA256:-fab28b8f73b74c2bfe699be231d1a2f811dac750a8d5597509d0e9afbcc2f5ee}
jarsigner -keystore "$3" -storetype PKCS12 -storepass:env FORK_KEY_PASSWORD -signedjar "$2" "$1" crossroads > /dev/null
found=$(keytool -printcert -jarfile "$2" | sed -n 's/.*SHA256: *//p' | tr -d ':' | tr A-F a-f)
[ "$found" = "$fingerprint" ] || { echo "$2 is signed with $found, not with the private key" >&2; exit 1; }
echo "Signed, SHA256: $found"
