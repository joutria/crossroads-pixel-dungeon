#!/usr/bin/env bash
# Publishes the APK of a master build as the GitHub Release "build-N" (.github/workflows/build-apk.yml, job publish).
# It becomes the latest release, the one the installed game downloads, only if its version in the patch notes is higher than
# every published version; otherwise it is a pre-release, which phones never download. So a build whose version failed to
# publish is published by the next build that works. Keeps the 10 newest versions and the 3 newest pre-releases.
# Tested by tools/release/test.sh, which sources this file and only calls its functions.
#
# Needs: GH_TOKEN, BUILD, COMMIT_MSG, GITHUB_REPOSITORY, GITHUB_SHA, and in the current folder
# crossroads-pixel-dungeon.apk, shattered-pixel-dungeon-fork.apk and, if it was signed, crossroads-pixel-dungeon-play.aab.
set -euo pipefail

NOTES_FILE=${NOTES_FILE:-core/src/main/assets/custom/patch_notes.txt}
KEEP_VERSIONS=10
KEEP_PRERELEASES=3

# newest version in the patch notes: its small update if it has one ("== v1.8.1"), else the version ("= v1.8 | ...")
patch_version(){
	awk '/^= /{ if (v) exit; v=$2 } /^== v/{ v=$2; exit }  /^== [^v]/{ exit } END{ print v }' "$1"
}

# version of a release title, "v2.1, build 366" -> v2.1 (nothing for a title without one, like "build 12")
title_version(){
	sed -n 's/^\(v[0-9][0-9.]*\), build [0-9]*$/\1/p' <<<"$1"
}

# prints "latest" if version $1 is higher than every version on stdin (one per line), else "prerelease"
decide(){
	local version=$1 newest
	if [ -z "$version" ]; then echo prerelease; return; fi
	newest=$( { grep -E '^v[0-9]' || true; } | sort -V | tail -n 1)
	if [ -z "$newest" ]; then echo latest; return; fi
	if [ "$version" != "$newest" ] && [ "$(printf '%s\n%s\n' "$newest" "$version" | sort -V | tail -n 1)" = "$version" ]; then
		echo latest
	else
		echo prerelease
	fi
}

# reads "tag<TAB>isPrerelease<TAB>createdAt" lines of build-* releases, prints the tags to delete
to_delete(){
	sort -t $'\t' -k3,3r | awk -F '\t' -v kv="$KEEP_VERSIONS" -v kp="$KEEP_PRERELEASES" '
		$1 !~ /^build-/ { next }
		$2 == "true"  { if (++p > kp) print $1; next }
		              { if (++v > kv) print $1 }'
}

main(){
	local version kind releases
	version=$(patch_version "$NOTES_FILE")

	releases=$(gh release list --repo "$GITHUB_REPOSITORY" --limit 100 \
		--json tagName,name,isPrerelease,createdAt \
		--jq '.[] | select(.tagName | startswith("build-")) | [.tagName, .name, (.isPrerelease|tostring), .createdAt] | @tsv')

	kind=$(cut -f2,3 <<<"$releases" | awk -F '\t' '$2 == "false" { print $1 }' |
		while IFS= read -r title; do title_version "$title"; done | decide "$version")
	echo "Build $BUILD, version ${version:-none}: $kind"

	{
		printf '%s\n' "$COMMIT_MSG" | head -n 1
		echo
		echo "---"
		echo "Fork build $BUILD, commit ${GITHUB_SHA::7}."
	} > notes.md

	local flags=(--latest)
	[ "$kind" = latest ] || flags=(--prerelease --latest=false)

	gh release create "build-$BUILD" crossroads-pixel-dungeon.apk shattered-pixel-dungeon-fork.apk \
		$(ls crossroads-pixel-dungeon-play.aab 2>/dev/null || true) \
		--repo "$GITHUB_REPOSITORY" --target "$GITHUB_SHA" \
		--title "${version:+$version, }build $BUILD" --notes-file notes.md "${flags[@]}"

	gh release list --repo "$GITHUB_REPOSITORY" --limit 100 --json tagName,isPrerelease,createdAt \
		--jq '.[] | [.tagName, (.isPrerelease|tostring), .createdAt] | @tsv' | to_delete |
	while read -r tag; do
		gh release delete "$tag" --repo "$GITHUB_REPOSITORY" --yes --cleanup-tag
	done
}

if [ "${BASH_SOURCE[0]}" = "$0" ]; then main "$@"; fi
