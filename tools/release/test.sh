#!/usr/bin/env bash
# Tests which build becomes the latest release (tools/release/publish.sh), without GitHub. Run by checks.yml.
set -euo pipefail
cd "$(dirname "$0")/../.."
source tools/release/publish.sh

fails=0
check(){ # name, expected, actual
	if [ "$2" = "$3" ]; then echo "ok   $1"; else echo "FAIL $1: expected '$2', got '$3'"; fails=$((fails+1)); fi
}

# versions from the patch notes
notes=$(mktemp); trap 'rm -f "$notes"' EXIT
printf '# comment\n\n= v2.1 | 2026-12-23 | a | b\n== new\nICON X | a | b | c | d\n= v2.0 | 2026-12-22 | a | b\n' > "$notes"
check "version without small update" v2.1 "$(patch_version "$notes")"
printf '= v2.1 | 2026-12-23 | a | b\n== v2.1.1\nICON X | a | b | c | d\n== new\nICON X | a | b | c | d\n' > "$notes"
check "small update first" v2.1.1 "$(patch_version "$notes")"
check "the game's own patch notes have a version" yes "$( [ -n "$(patch_version "$NOTES_FILE")" ] && echo yes || echo no)"

# versions from release titles
check "title" v2.0.1 "$(title_version "v2.0.1, build 363")"
check "title with Beta" v2.4 "$(title_version "Beta v2.4, build 430")"
check "title without version" "" "$(title_version "build 12")"

# latest or pre-release
check "first release" latest "$(printf '' | decide v1.0)"
check "same version again" prerelease "$(printf 'v2.1\nv2.0.1\n' | decide v2.1)"
check "small update" latest "$(printf 'v2.1\nv2.0.1\n' | decide v2.1.1)"
check "new version" latest "$(printf 'v2.1.1\nv2.1\n' | decide v2.2)"
check "numbers, not letters" latest "$(printf 'v1.9\nv1.10.8\n' | decide v1.10.9)"
check "older version" prerelease "$(printf 'v2.1\n' | decide v2.0.9)"
check "no version in the notes" prerelease "$(printf 'v2.1\n' | decide "")"
check "after a failed build" latest "$(printf 'v2.1\n' | decide v2.1.2)"

# two builds at once: the highest version stays the latest
check "highest of two at once" build-431 "$(printf 'build-432\tBeta v2.3.3, build 432\nbuild-431\tBeta v2.4, build 431\nbuild-422\tv2.3.2, build 422\n' | highest)"
check "highest by numbers" build-9 "$(printf 'build-9\tv1.10, build 9\nbuild-10\tv1.9.3, build 10\nbuild-1\tbuild 1\n' | highest)"

# what is kept
list=$(for i in $(seq 1 14); do printf 'build-%d\tfalse\t2026-12-%02dT00:00:00Z\n' "$i" "$i"; done
	for i in $(seq 15 19); do printf 'build-%d\ttrue\t2026-12-%02dT00:00:00Z\n' "$i" "$i"; done
	printf 'v1.0\tfalse\t2026-01-01T00:00:00Z\n')
check "deletes the oldest versions and pre-releases" "build-1 build-2 build-3 build-4 build-15 build-16" \
	"$(to_delete <<<"$list" | sort -V | tr '\n' ' ' | sed 's/ $//')"

if [ "$fails" -gt 0 ]; then echo "$fails failed"; exit 1; fi
echo "all passed"
