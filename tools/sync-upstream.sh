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

git fetch upstream --tags

TAG="${1:-$(git tag --list 'v*' --sort=-v:refname | grep -vE -- '-(BETA|beta|RC|rc)' | head -1)}"
echo "Merging upstream release $TAG into $(git rev-parse --abbrev-ref HEAD)..."

if git merge --no-ff -m "Merge upstream Shattered Pixel Dungeon $TAG" "$TAG"; then
  echo "Done. Build and test, then: git push"
elif [ -z "$(git ls-files -u)" ]; then
  echo "The merge did not start or stopped for another reason; see git's message above." >&2
  exit 1
elif python3 tools/fork/resolve_merge.py; then
  echo "Every conflict was settled. Read build/merge-report.txt, build and test, then: git commit && git push"
  echo "To give up on this merge: git merge --abort"
else
  echo
  echo "Fix the files listed above, then: git add <files> && git commit && git push"
  echo "Read build/merge-report.txt too: it holds what was settled without you."
  echo "To give up on this merge: git merge --abort"
  exit 1
fi
