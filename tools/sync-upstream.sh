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
else
  echo
  echo "Merge has conflicts. Files to fix:"
  git diff --name-only --diff-filter=U
  echo
  echo "Fix them, then: git add <files> && git commit && git push"
  echo "To give up on this merge: git merge --abort"
  exit 1
fi
