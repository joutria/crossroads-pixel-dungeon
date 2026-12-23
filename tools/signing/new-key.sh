#!/bin/bash
# Makes the fork's private signing key on your own computer. Only needs openssl.
#   new-key.sh [folder]     (default: ~/crossroads-firma)
# Leaves crossroads.p12 (the key) and clave.txt (its password) in the folder, and prints the fingerprint of the
# certificate, which is public. Never put those two files in the repository or in a chat. See docs/fork/SIGNING.md.
set -euo pipefail
umask 077
dir=${1:-$HOME/crossroads-firma}
[ -e "$dir/crossroads.p12" ] && { echo "Ya hay una clave en $dir: no se toca." >&2; exit 1; }
mkdir -p "$dir"
tmp=$(mktemp -d); trap 'rm -rf "$tmp"' EXIT
openssl rand -hex 24 > "$dir/clave.txt"
openssl req -x509 -newkey rsa:4096 -sha256 -days 36500 -nodes -subj "/CN=Crossroads Pixel Dungeon" \
  -keyout "$tmp/key.pem" -out "$tmp/cert.pem" 2>/dev/null
openssl pkcs12 -export -name crossroads -inkey "$tmp/key.pem" -in "$tmp/cert.pem" \
  -passout "file:$dir/clave.txt" -out "$dir/crossroads.p12"
echo "Clave creada en $dir"
echo "Huella: $(openssl x509 -in "$tmp/cert.pem" -outform DER | sha256sum | cut -d' ' -f1)"
