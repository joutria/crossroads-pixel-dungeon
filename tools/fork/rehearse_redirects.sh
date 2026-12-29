#!/usr/bin/env bash
# A pretend Shattered release, merged the way a real one is (tools/sync-upstream.sh), to see that our layer still sends its calls to
# ours (tools/fork/redirects.txt). Changes nothing here: it works in two temporary worktrees and a temporary tag, removed at the end.
#   1. "v4.0.5-pretend" changes Shattered's own line in HoldFast (which we redirect) and brings a new trinket, GlassEye, that checks
#      the hero's class and looks itself up the way Shattered does. The merge must have no conflict, the game must compile, and the
#      compiled code must call ours (HeroClass.is, ForkHooks.trinket).
#   2. "v4.0.6-pretend" then rewrites a line we replace (WndHero's stats tab): the build must stop and say which rule to write again.
# Needs git, Python and Java; the first run fetches Shattered's tags. Takes a few minutes.
#   tools/fork/rehearse_redirects.sh
set -euo pipefail

ROOT=$(cd "$(dirname "$0")/../.." && pwd)
cd "$ROOT"
BASE=$(sed -n 's/^base //p' tools/fork/spd-footprint.txt)
TMP=$(mktemp -d)
SPD=core/src/main/java/com/shatteredpixel/shatteredpixeldungeon
ok=0

cleanup() {
  cd "$ROOT"
  git -C "$ROOT" worktree remove --force "$TMP/shattered" >/dev/null 2>&1 || true
  git -C "$ROOT" worktree remove --force "$TMP/fork" >/dev/null 2>&1 || true
  git -C "$ROOT" tag -d v4.0.5-pretend v4.0.6-pretend >/dev/null 2>&1 || true
  git -C "$ROOT" branch -D rehearsal >/dev/null 2>&1 || true
  rm -rf "$TMP"
}
trap cleanup EXIT

git remote get-url upstream >/dev/null 2>&1 || git remote add upstream https://github.com/00-Evan/shattered-pixel-dungeon.git
git rev-parse -q --verify "$BASE^{commit}" >/dev/null || git fetch --quiet upstream --tags

echo "== 1. A pretend Shattered release on top of $BASE"
git worktree add --quiet --detach "$TMP/shattered" "$BASE"
cd "$TMP/shattered"
sed -i 's/if (((Hero) target).heroClass == HeroClass.WARRIOR){/if (((Hero) target).heroClass == HeroClass.WARRIOR \&\& pos != -1){/' $SPD/actors/buffs/HoldFast.java
grep -q 'WARRIOR && pos != -1' $SPD/actors/buffs/HoldFast.java
cat > $SPD/items/trinkets/GlassEye.java <<'EOF'
package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

//a trinket of a pretend Shattered release (tools/fork/rehearse_redirects.sh)
public class GlassEye extends Trinket {

	{
		image = ItemSpriteSheet.RAT_SKULL;
	}

	@Override
	protected int upgradeEnergyCost() {
		return 6;
	}

	@Override
	public String statsDesc() {
		return "";
	}

	public static boolean seesFar(){
		GlassEye eye = Dungeon.hero.belongings.getItem(GlassEye.class);
		return eye != null && Dungeon.hero.heroClass == HeroClass.HUNTRESS;
	}

}
EOF
git -c user.name=rehearsal -c user.email=rehearsal@localhost commit --quiet -am "pretend v4.0.5" && git add -A && \
  git -c user.name=rehearsal -c user.email=rehearsal@localhost commit --quiet --amend --no-edit
git tag v4.0.5-pretend "$(git rev-parse HEAD)"

echo "== Merging it into a copy of this branch with tools/sync-upstream.sh"
git -C "$ROOT" worktree add --quiet --detach "$TMP/fork" HEAD
cd "$TMP/fork"
git checkout --quiet -b rehearsal
# sync-upstream fetches the real tags first; the pretend tag is local
if ! GIT_COMMITTER_NAME=rehearsal GIT_COMMITTER_EMAIL=rehearsal@localhost GIT_AUTHOR_NAME=rehearsal GIT_AUTHOR_EMAIL=rehearsal@localhost \
     tools/sync-upstream.sh v4.0.5-pretend > "$TMP/merge.txt" 2>&1; then
  cat "$TMP/merge.txt"; echo "FAILED: the pretend release did not merge by itself"; exit 1
fi
grep -A6 'that the build sends to ours' "$TMP/merge.txt" || true
git log -1 --format='merged: %s'

echo "== Compiling the merged game"
./gradlew --quiet -p tools/checks :core:compileJava > "$TMP/build.txt" 2>&1 || { cat "$TMP/build.txt"; echo "FAILED: it did not compile"; exit 1; }
REPORT=core/build/redirected/report.txt
grep -A2 'actors/buffs/HoldFast.java' $REPORT
grep -A2 'items/trinkets/GlassEye.java' $REPORT
CLASSES=core/build/classes/java/main/com/shatteredpixel/shatteredpixeldungeon
javap -c -p $CLASSES/items/trinkets/GlassEye.class 2>/dev/null > "$TMP/eye.txt"
javap -c -p $CLASSES/actors/buffs/HoldFast.class 2>/dev/null > "$TMP/hold.txt"
grep -q 'ForkHooks.trinket' "$TMP/eye.txt" && grep -q 'HeroClass.is' "$TMP/eye.txt" && ! grep -q 'Belongings.getItem' "$TMP/eye.txt" \
  || { echo "FAILED: GlassEye does not call ours"; exit 1; }
grep -q 'HeroClass.is' "$TMP/hold.txt" || { echo "FAILED: HoldFast does not call HeroClass.is"; exit 1; }
echo "OK: Shattered's new and changed lines run ours (GlassEye: ForkHooks.trinket and HeroClass.is; HoldFast: HeroClass.is)"

echo "== 2. A second pretend release rewrites a line we replace"
cd "$TMP/shattered"
sed -i 's/stats = new StatsTab();/stats = new StatsTab(); stats.setRect(0, 0, WIDTH, HEIGHT);/' $SPD/windows/WndHero.java
git -c user.name=rehearsal -c user.email=rehearsal@localhost commit --quiet -am "pretend v4.0.6"
git tag v4.0.6-pretend "$(git rev-parse HEAD)"
cd "$TMP/fork"
GIT_COMMITTER_NAME=rehearsal GIT_COMMITTER_EMAIL=rehearsal@localhost GIT_AUTHOR_NAME=rehearsal GIT_AUTHOR_EMAIL=rehearsal@localhost \
  tools/sync-upstream.sh v4.0.6-pretend > "$TMP/merge2.txt" 2>&1 || true
grep -A3 'Lines we send to ours that Shattered changes' "$TMP/merge2.txt" || true
if ./gradlew --quiet -p tools/checks :core:compileJava > "$TMP/build2.txt" 2>&1; then
  echo "FAILED: the build ran Shattered's changed line without a word"; exit 1
fi
grep -A2 "Shattered no longer has the line" "$TMP/build2.txt"
echo "OK: the build stopped and said which rule to write again"
echo
echo "Rehearsal passed."
