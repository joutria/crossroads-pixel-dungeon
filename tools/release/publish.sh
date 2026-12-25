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

# version of a release title, "Beta v2.4, build 430" -> v2.4 (nothing for a title without one, like "build 12").
# Titles start with "Beta" since v2.4, because Google Play has the final version; the older ones don't
title_version(){
	sed -n 's/^\(Beta \)\{0,1\}\(v[0-9][0-9.]*\), build [0-9]*$/\2/p' <<<"$1"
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

# reads "tag<TAB>title" lines of the published versions, prints the tag of the highest one; of two alike, the newest build
highest(){
	local tag title version
	while IFS=$'\t' read -r tag title; do
		version=$(title_version "$title")
		if [ -n "$version" ]; then printf '%s\t%s\t%s\n' "$version" "${tag#build-}" "$tag"; fi
	done | sort -t $'\t' -k1,1V -k2,2n | tail -n 1 | cut -f3
}

# reads "tag<TAB>isPrerelease<TAB>createdAt" lines of build-* releases, prints the tags to delete
to_delete(){
	sort -t $'\t' -k3,3r | awk -F '\t' -v kv="$KEEP_VERSIONS" -v kp="$KEEP_PRERELEASES" '
		$1 !~ /^build-/ { next }
		$2 == "true"  { if (++p > kp) print $1; next }
		              { if (++v > kv) print $1 }'
}

main(){
	local version kind releases best
	version=$(patch_version "$NOTES_FILE")

	# without drafts: an upload cut halfway leaves one, and its version is not published yet
	releases=$(gh release list --repo "$GITHUB_REPOSITORY" --limit 100 --exclude-drafts \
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
		--title "Beta ${version:+$version, }build $BUILD" --notes-file notes.md "${flags[@]}"

	# two builds can publish at the same moment: the last one to end leaves the highest version as the latest
	if [ "$kind" = latest ]; then
		best=$(gh release list --repo "$GITHUB_REPOSITORY" --limit 100 --exclude-drafts --exclude-pre-releases \
			--json tagName,name --jq '.[] | select(.tagName | startswith("build-")) | [.tagName, .name] | @tsv' | highest)
		if [ -n "$best" ] && [ "$best" != "build-$BUILD" ]; then
			echo "$best has a higher version, it stays the latest"
			gh release edit "$best" --repo "$GITHUB_REPOSITORY" --latest
		fi
	fi

	gh release list --repo "$GITHUB_REPOSITORY" --limit 100 --json tagName,isPrerelease,createdAt \
		--jq '.[] | [.tagName, (.isPrerelease|tostring), .createdAt] | @tsv' | to_delete |
	while read -r tag; do
		gh release delete "$tag" --repo "$GITHUB_REPOSITORY" --yes --cleanup-tag
	done
}

if [ "${BASH_SOURCE[0]}" = "$0" ]; then main "$@"; fi
