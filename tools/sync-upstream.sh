#!/usr/bin/env bash
# Merge an official Shattered Pixel Dungeon release into this fork.
# Usage: tools/sync-upstream.sh            (merges the newest release tag)
#        tools/sync-upstream.sh v4.0.5     (merges a specific tag)
set -euo pipefail

UPSTREAM_URL="https://github.com/00-Evan/shattered-pixel-dungeon.git"

if ! git remote get-url upstream >/dev/null 2>&1; then
  git remote add upstream "$UPSTREAM_URL"
fi

if [ -n "$(git status --porcelain)" ]; then
  echo "You have uncommitted changes. Commit or stash them first." >&2
  exit 1
fi

git fetch --quiet upstream --tags

TAG="${1:-$(git tag --list 'v*' --sort=-v:refname | grep -vE -- '-(BETA|beta|RC|rc)' | head -1)}"
echo "Merging upstream release $TAG into $(git rev-parse --abbrev-ref HEAD)..."

# what git won't stop at: names, floors and wordings that clash, classes that saves look for
python3 tools/fork/release_report.py "$TAG" || echo "The report failed, see above. The merge goes on without it." >&2
echo
echo "The list above is also in build/release-report.md. What to do with it: docs/fork/UPDATING.md"
echo

# the release our code in Shattered's files is measured against (tools/fork/spd_footprint.py)
set_footprint_base() {
  sed -i.bak "s/^base .*/base $TAG/" tools/fork/spd-footprint.txt && rm -f tools/fork/spd-footprint.txt.bak
  git add tools/fork/spd-footprint.txt
}

BEFORE=$(git rev-parse HEAD)
if git merge --no-ff -m "Merge upstream Shattered Pixel Dungeon $TAG" "$TAG"; then
  if [ "$(git rev-parse HEAD)" != "$BEFORE" ]; then
    set_footprint_base
    git diff --cached --quiet || git commit --quiet --amend --no-edit
  fi
  python3 tools/fork/release_report.py --after
  python3 tools/fork/spd_footprint.py || echo "Our blocks in Shattered's files grew with the merge: see above." >&2
  echo "Done. Build and test, then: git push"
elif [ -z "$(git ls-files -u)" ]; then
  echo "The merge did not start or stopped for another reason; see git's message above." >&2
  exit 1
elif python3 tools/fork/resolve_merge.py; then
  set_footprint_base
  python3 tools/fork/release_report.py --after
  echo "Every conflict was settled. Read build/merge-report.txt, build and test, then: git commit && git push"
  echo "To give up on this merge: git merge --abort"
else
  set_footprint_base
  echo
  echo "Fix the files listed above, then: git add <files> && git commit && git push"
  echo "Before that commit: tools/fork/release_report.py --after"
  echo "Read build/merge-report.txt too: it holds what was settled without you."
  echo "To give up on this merge: git merge --abort"
  exit 1
fi
