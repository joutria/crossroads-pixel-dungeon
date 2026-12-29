# Keeping this fork up to date with Shattered Pixel Dungeon

This repository is a personal fork of
[Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon) (SPD).
Our own changes live on `master`, and each official SPD release is merged in on top.

## Getting an APK

Every push builds a release APK on GitHub Actions. The published one is in the repository's Releases;
this is how to try the one of a branch (see [SIGNING.md](SIGNING.md) for when it installs over the game):

1. Open the **Actions** tab, pick the latest **Build Android APK** run.
2. Download the `apk-...` artifact (a zip), unzip it, and copy the `.apk` to the phone.
3. On the phone, allow "Install unknown apps" for your file manager, then tap the APK.

The APK uses the package `com.shatteredpixel.shatteredpixeldungeon.indev`, so it
installs **next to** the official game and keeps its own saves.
You can also start a build by hand: Actions > Build Android APK > Run workflow.

## Pulling in a new SPD release

SPD tags each release (`v4.0.4`, `v4.1.0`, ...). We merge tags, not upstream `master`,
because `master` often holds unfinished beta work.

One-time setup on a computer:

```
git clone https://github.com/joutria/crossroads-pixel-dungeon.git
cd crossroads-pixel-dungeon
git remote add upstream https://github.com/00-Evan/shattered-pixel-dungeon.git
```

Every release goes through the same steps, in this order. Nothing is skipped because a release looks small.

1. **Report.** `tools/fork/release_report.py v4.1.0` changes nothing. It lists what git would merge without a word and break
   later, as boxes to tick, and what is new. Paste its "To settle before merging" part in the pull request.
2. **Merge**, on a branch from an up to date `master`: `tools/sync-upstream.sh` (newest release tag, or `tools/sync-upstream.sh
   v4.1.0`). It prints the report again, merges, settles the harmless conflicts and leaves the rest listed (below).
3. **Settle the boxes** of the report:

   | The report says | What to do |
   |---|---|
   | A class with the name of one of ours | If it is the same thing, keep Shattered's, and `Bundle.addAlias` ours to it so that saves find it. If not, ours keeps its name (saves) and gets another text |
   | A new value under a name we use | Rename nothing that is saved: ask Jose before merging |
   | A new hero | Look at every `ordinal()` of `HeroClass`, `HeroClass.is` and `wordings.txt` |
   | Texts that both have | Remove ours, unless the change is on purpose |
   | Classes removed or moved | `Bundle.addAlias` for those a save can hold; ConsistencyTest names them too |
   | A floor branch from 2 up | Ours are saved in runs and can't move: give Shattered's new area a free number, 30 or more |
   | Lines that need our wording | `tools/fork/release_report.py --after` lists the ones still left once merged |

4. **Adapt what is new**: items, enemies and talents in our regions, heroes, allies, gems and alchemy. What Shattered now has and we
   had borrowed stays only once.
5. **Check**: `./gradlew -p tools/checks test`. ConsistencyTest turns red if the release changes how the game plays: read each changed
   line, it is exactly what changes for the player, and record it again (`-Precord`) once each has a reason. A line gone from
   `saved-classes` is always a mistake.
6. **An old run**: load a run saved with the published version (`tools/update-test`), as well as a new one.
7. **Publish it alone**, as its own version with its patch note ([RELEASES.md](RELEASES.md)), with a merge commit, never a squash.

### Redirects: our layer's "!important"

Jose, Dec 29 2026: "If they're using a function we have modified so much it's not the same any more, we need to make sure our
layer takes those function calls and redirects them the right way, kind of what !important does in css."

Some of Shattered's calls must reach our version wherever Shattered writes them: a check of the hero's class has to count the
Rat King (`heroClass.is`), a trinket can be held as an ability (`ForkHooks.trinket`), keys work in our regions, a floor number a
player reads is counted with the new regions, and some windows and pieces of Shattered are replaced by ours (the stats tab, the
notes, press and hold on the map). These are listed in `tools/fork/redirects.txt`, and **Shattered's files keep Shattered's words**:
`crossroads/redirects.gradle` applies the list to a copy of Shattered's code as the game is compiled (`core/build/redirected/java`,
with a list of every line it changed in `core/build/redirected/report.txt`). Lines keep their numbers, so crash reports point at
the right line of Shattered's file.

- **A new release** that writes `heroClass == HeroClass.MAGE`, or looks up a new trinket in the belongings, runs ours without anyone
  touching its lines, and a line of theirs that we redirect can't conflict, as we don't change it. The report of the release
  (step 1) lists each such new line once, to read: where Shattered's own call is the right one, add `except FILE: TEXT` under the rule.
- **A line we redirect that the release changes** (an `in FILE:` rule) stops the build, with the rule's line in `redirects.txt` and
  what to do: read what Shattered did with the line, write the rule again for the new line, or remove it if the call is gone. It
  never runs their line in silence. The report lists these too, before merging.
- **A new redirect** of ours: put Shattered's line back as Shattered wrote it and add the rule, rather than editing its line.
  `everywhere:` for what is true wherever Shattered writes it, `in FILE:` for one line. `tools/fork/redirects.py --show FILE`
  prints a file as it is compiled, `--list` every redirected line.
- **A method whose body we changed** is redirected from inside: Shattered's method keeps its name and calls ours in one line, and
  its own body moves to a private method beside it (`ScrollOfTransmutation.changeItem` -> `ForkHooks.changeItem(item,
  ScrollOfTransmutation::changeItemBase)`, `AscensionChallenge.statModifier`). Every caller, old or new, gets ours.
- `tools/fork/rehearse_redirects.sh` merges a pretend release (a changed line of ours and a new trinket, then a changed line we
  replace) and checks what the compiled game calls. Run it after changing the redirects or the merge scripts.

### Why saved games are safe

Shattered keeps the chances of the loot by place, so a new item of its own would move all of ours. Since Dec 28 2026 each
save also says whose chance is whose (`ForkLoot.store` and `restore`), and NewReleaseTest loads runs saved before each thing existed.
**Rule: what we save names things, it never counts places in a list of Shattered's.**

### Conflicts

When git finds conflicts, the script runs `tools/fork/resolve_merge.py`, which settles the harmless ones: files where
only our version counts (README, icons, `custom/` assets and texts), and lines where SPD and we changed different
words. In Java it also puts our fixed wordings (`tools/fork/wordings.txt`, such as `heroClass.is(MAGE)` for
`heroClass == MAGE`) on SPD's new lines, and keeps whole lines of ours beside the ones SPD changed.
**Read `build/merge-report.txt` before committing**: it shows each of those with both versions and the result.
Fix the files it leaves listed (keep both SPD's change and ours), then `git add` them, `git commit`, and `git push`.
`git merge --abort` cancels. To count conflicts without merging anything:
`tools/fork/resolve_merge.py --simulate v4.1.0 v4.0.4` (the new release and the last one merged).
After pushing, check that the Actions build is green and play a quick run.

To see what a release changed before merging: `git log --oneline master..v4.1.0`.

## Keeping our changes easy to merge

SPD's code is in `core/` and `SPD-classes/`, what comes from other versions in `addons/`, and ours in `crossroads/`: see
[LAYERS.md](LAYERS.md). Below, `fork/` is the package `...shatteredpixeldungeon.fork`, in either of the last two.

Conflicts only happen where we and SPD edit the same lines. To keep them rare, **our content lives in our own files, and
SPD's files only call it** (Jose, Dec 28 2026: "Create a separate file with additional dialogs, in that way you can bring
shattered while keeping our changes in the future. This should be the approach for shattered related content.").

- **A block of ours inside an SPD file has at most 3 lines of code.** `tools/fork/spd_footprint.py` checks it on every
  pull request (checks workflow): it compares each SPD file with the SPD release we last merged and fails on a larger
  block, unless `tools/fork/spd-footprint.txt` names that file with the reason (an enum's values, a fix to SPD's own
  code, a field SPD's class must hold). It also keeps the total under a ceiling, today's count with room for a few dozen more one-line hooks. `--list`
  shows every larger block.
- **Where moved code lives:** what used to be written inside an SPD file now sits in a fork class beside the system it
  belongs to, or in `fork/spd/<SpdFile>Fork.java` when it is about that file alone (`TalentFork`, `HeroClassFork`,
  `MobFork`, `MessagesFork`, `HeroSelectSceneFork`, `HeroWindowFork`). Our item pictures are numbered in `fork/ForkItemSprites`
  (not in `ItemSpriteSheet`), our asset paths in `fork/ForkAssets` (not in `Assets`), and the launchers start
  `fork/CrossroadsGame`, SPD's game with our watch over frames and errors.
- **When a private part of SPD's class is needed**, pass it to the fork method (`HeroSelectSceneFork.rowsInPortrait`
  gets the buttons and sizes), hand over a method reference (`ForkItemSprites.assign(ItemSpriteSheet::assignItemRect)`,
  `ForkCredits.addCredits(..., CreditsBlock::new)`), or add a one-line accessor named `fork...` (`Mob.forkSpend`).
- **To replace what SPD lays out**, let SPD's lines run untouched and move the result on the next line
  (`TalentButtonRows.place`, `SpellRows.place`), instead of rewriting SPD's loop.

- **Add, don't rewrite.** Put new items, mobs, and mechanics in new files where possible.
  Prefer a new `Foo.java` over reworking SPD's existing classes.
- **Keep edits to SPD files small.** When we must touch an SPD file, change as few lines
  as possible and mark them with a `//fork:` comment so they are easy to find
  (`git grep "//fork"`).
- **Leave SPD's lines as they are and correct the result afterwards.** Instead of rewriting a block of theirs, let it
  run and add one line after it that moves, resizes or replaces what it made (`HeroSelectScene`, `AlchemyScene`,
  `WndBag`). When we replace a whole piece, keep theirs untouched even if unused, write ours beside it and change
  only the line that creates it (`WndHero.ForkStatsTab`, `NotesView`, `ForkCrashHandler` on PC and Android).
- **A call of Shattered's that must reach ours** wherever it is written (a class check, a replaced window) goes in
  `tools/fork/redirects.txt`, and Shattered's line stays as Shattered wrote it (see "Redirects" above).
- **The same small change in many SPD lines** that only matters for merging goes in `tools/fork/wordings.txt`, so that a merge
  repeats it by itself.
- **Use what SPD already has** for our content before writing our own: `TargetActTriggerBuff` for effects that last
  until the next action, `GameScene.targetedCell` to warn of an attack, `Blob.onUpdateCellFlags` and
  `onBuildFlagMaps` for blobs that close or open cells.
- **SPD files only call `ForkHooks`, `ForkUi`** (scenes, windows, interface) **and their own companion in `fork/spd`**,
  never one of our systems by its name. A new system that acts where another already does goes inside the existing hook, not on a second line; the
  order inside a hook matters. Only a type that an SPD file has to declare (a field such as `Belongings.helmet`)
  is named there. To see what is left: `git grep "shatteredpixeldungeon\.fork\." -- core/src/main/java`.
- **New text goes in new message files** or at the end of existing `.properties` files.
- **Restored/removed SPD content:** copy the old class back in from an older tag
  (for example `git show v0.9.4:core/src/.../Foo.java`) into a new file of `addons/old-shattered/`, rather than
  reverting SPD commits.
- **Patch notes:** a change players can notice gets a version and a line in the in-game notes, see
  [PATCH_NOTES.md](PATCH_NOTES.md).
- **One feature per branch/PR**, merged into `master` when it works. Smaller changes,
  easier conflicts.
- **Merge each SPD release soon after it ships.** Small, frequent merges are much easier
  than catching up on several releases at once.
- Keep a short list of what we changed in `docs/fork/CHANGES.md`.

## Name and identity

- The game and the repository are called Crossroads Pixel Dungeon. New texts, links and files use that name;
  "Shattered Pixel Dungeon" stays only where it means the original game (credits, licence headers, its own
  patch notes, upstream merges).
- Never change these old names, or players lose their saves or stop getting updates: the Android package
  `com.shatteredpixel.shatteredpixeldungeon.indev`, the signing key of the APK on GitHub, the desktop save folder
  "Shattered Pixel Dungeon INDEV", the preferences name `ShatteredPixelDungeon`, and the second release file
  `shattered-pixel-dungeon-fork.apk`.
- Never create another repository called `shattered-pixel-dungeon`: GitHub would stop forwarding the old links.
- Keep `appVersionCode` at SPD's value or higher; never lower it.
- SPD is GPLv3: anyone you give the APK to is entitled to the source, which this repository already covers.
