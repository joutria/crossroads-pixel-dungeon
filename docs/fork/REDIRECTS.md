# Redirects: how Shattered's calls reach our code

Jose, Dec 29 2026: "Since we are trying to transform shattered content as it comes, we have to look for a way to translate the code
from them to us. For example, if they're using a function we have modified so much it's not the same any more, we need to make sure
our layer takes those function calls and redirects them the right way, kind of what !important does in css."

This page explains how that works, why it was built this way, and what to do with it on each Shattered release.

## The problem

Crossroads changes what some of Shattered's things mean. Shattered's own code doesn't know, so wherever it uses one of those things
in its old meaning, the game quietly does the wrong thing:

- **The Rat King** counts as each of Shattered's six heroes. Shattered writes `heroClass == HeroClass.MAGE`, which leaves him out.
  We need `heroClass.is(HeroClass.MAGE)`.
- **Trinkets** can be held as an ability or in a slot of ours. `Dungeon.hero.belongings.getItem(MossyClump.class)` misses those.
- **Floors** of our regions borrow the looks of one of Shattered's regions, are numbered differently for the player, and keep notes
  apart. Shattered reads `Dungeon.depth` for all three.
- **Keys** work in our regions and alternate paths, where Shattered's floor branch says they don't.
- **Pieces of ours replace Shattered's**: the hero's stats tab (`ForkStatsTab` for `WndHero.StatsTab`), the journal's notes
  (`NotesView` for `NotesTab`), press and hold on the map (`HoldSelector` for `CellSelector`), the badge constellations.

Until Jan 1 2027 we fixed this by hand: we edited each of Shattered's lines to call ours. That had three problems.

1. **Nothing caught a new line.** A Shattered release that adds `heroClass == HeroClass.MAGE` merges without a word, and the Rat King
   is left out until someone notices. `tools/fork/wordings.txt` only stepped in where git reported a conflict.
2. **Every fixed line was a line of ours inside Shattered's file**, so Shattered's next edit there became a merge conflict.
3. **Nobody had the list.** What we had rewired, and why, was spread over 52 files.

## What we found

Comparing every Shattered file with Shattered v4.0.4 (the release we are built on) found 490 of Shattered's methods touched by us,
almost all with a one-line hook. Among them, **121 lines in 52 files** where we had rewired a call by hand:

| What | Lines | How it is redirected |
|---|---|---|
| Hero class checks that must count the Rat King | 62 | `everywhere`: every `heroClass == / != HeroClass.X` of the six |
| Looks of a floor in our regions (`ForkHooks.visualDepth`) | 12 | one line each |
| Floor numbers a player reads (`displayDepth`, `deepestShown`) | 11 | one line each |
| Keys in our regions and paths (`ForkHooks.keysStop`) | 6 | `everywhere` for the key checks, one line for two `if`s |
| Creature lists copied before walking them | 5 | one line each, only where a creature calls others |
| Trinkets held as abilities (`ForkHooks.trinket`) | 4 | `everywhere` for any trinket of Shattered's, one line for two more |
| The ferret tuft's evasion is the defender's | 3 | one line each |
| Notes of a floor in our regions (`ForkHooks.noteDepth`) | 3 | one line each |
| Pieces of ours that replace Shattered's | 7 | one line each |
| Recipe pages of ours, the hero's path through allies | 2 | one line each |

115 of these are redirected now, and those lines are back to Shattered's own words. Six stay as hooks in Shattered's files: five
lines that also hold other code of ours, and `new DeadEndLevel()` in Dungeon.java, whose same words stay Shattered's elsewhere in
that file.

Since then, a fix can be a rule too: in v2.8.1 the attack button (`AttackIndicator`) asks the characters of a personal mission for
their own drawing, without touching Shattered's file.

**How often Shattered brings such lines.** Each of Shattered's releases since 2.0, read with today's rules
(`tools/fork/redirects.py --history`):

| Shattered release | New lines that call something we redirect |
|---|---|
| v2.0 to v2.1 | 1 |
| v2.1 to v2.2 | 4 |
| v2.2 to v2.3 | 0 |
| v2.3 to v2.4 | 6 |
| v2.4 to v2.5 | 8 |
| v2.5 to v3.0 | 23 |
| v3.0 to v3.1 | 8 |
| v3.1 to v3.2 | 3 |
| v3.2 to v3.3 | 5 |
| v3.3 to v4.0 | 14 |
| v4.0 to v4.0.4 | 3 |

That is 75 lines in eleven releases, most of them hero class checks. Without the layer, each one would run Shattered's version.

## How it works

```
core/src/main/java/...      Shattered's files, in Shattered's words:   if (hero.heroClass == HeroClass.MAGE)
        |
        |   tools/fork/redirects.txt   the rules: what goes to ours, and why
        v
core/build/redirected/java  a copy the build writes before compiling:  if (hero.heroClass.is(HeroClass.MAGE))
        |
        v
compileJava                 compiles that copy, the addons and crossroads/ together. The game runs ours.
```

- `crossroads/redirects.gradle` (applied from `crossroads/layers.gradle`) does it. Every build that compiles the game goes through
  it: the Android APK, the PC version, the checks and the play bot.
- **Every line stays where it was**, so a crash report points at the right line of Shattered's file. When a redirected line needs a
  class of ours, its import goes on the line of the `package`, so no line moves.
- Comments are never changed. Lines in `//` and `/* */` comments, and the comment at the end of a line, are left as they are.
- `core/build/redirected/report.txt` lists every line the build changed, with its rule.

### The rules

`tools/fork/redirects.txt` has a comment above each rule saying why it exists. There are two kinds:

```
# The Rat King counts as each of Shattered's six heroes (HeroClass.is). A record of a past run is not the hero playing
everywhere: heroClass == HeroClass\.(WARRIOR|MAGE|ROGUE|HUNTRESS|DUELIST|CLERIC)\b  =>  heroClass.is(HeroClass.$1)
  except scenes/RankingsScene.java: rec.heroClass == HeroClass.ROGUE

# The hero's stats with icons, bars and explanations (fork/hero/ForkStatsTab replaces WndHero.StatsTab)
in windows/WndHero.java: stats = new StatsTab();  =>  stats = new ForkStatsTab(WIDTH, HEIGHT);
```

- **`everywhere:`** applies to every Shattered file, also to lines a new release brings. It is a regular expression, and the
  replacement can use its groups (`$1`). `{trinket}` stands for every trinket in Shattered's `items/trinkets/`, so a trinket
  Shattered adds tomorrow is covered too. Use it only for what is true wherever Shattered writes it.
- **`except FILE: TEXT`** under an `everywhere` rule keeps Shattered's call on the lines of FILE that hold TEXT, where Shattered's
  own call is the right one. A ranking record's hero is not the hero playing.
- **`in FILE: LINE  =>  OURS`** redirects one line of one file, as Shattered wrote it (spaces around it don't count). For what only
  holds in that place: a floor number on one screen, the one line that makes a window.
- FILE is under `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/`. The replacement stays on one line.
- The `import` lines at the top name the classes the replacements use.

### When a rule no longer fits

An `in FILE:` rule that finds no line stops the build:

```
redirects.txt:98: Shattered no longer has the line `stats = new StatsTab();` in windows/WndHero.java, which we send to
`stats = new ForkStatsTab(WIDTH, HEIGHT);`. Read what Shattered did with it, then write this rule for its new line, or remove it
if the call is gone. Until then the game would run Shattered's line there.
```

That is on purpose. When Shattered changes a line we redirect, a person has to see what they changed, so the game never runs their
new line in silence. An `except` that finds nothing stops it too, as a sign that the exception is out of date.

### Methods whose body we changed

Where a whole method means something else for us, the redirect sits inside the method: Shattered's method keeps its name and calls
ours in one line, and Shattered's own body moves to a private method beside it.

```java
public static Item changeItem( Item item ){
    return ForkHooks.changeItem(item, ScrollOfTransmutation::changeItemBase);
}
private static Item changeItemBase( Item item ){ ...Shattered's body... }
```

Every caller, old or new, gets ours, and Shattered's edits to its body still merge into `changeItemBase`.
`ScrollOfTransmutation.changeItem` and `AscensionChallenge.statModifier` work this way.

## Why this way

| Way | Why or why not |
|---|---|
| **Rewrite the calls as the game compiles** (chosen) | Covers method calls, `==` checks, fields and `new`. Shattered's files stay theirs, so fewer conflicts. Checks prove nothing slips. |
| A factory or a table of ours that Shattered's code asks at run time | Java can't catch `heroClass == MAGE`, a field read or a `new` at run time, and every Shattered class would need a hook of ours. |
| Rewrite the lines when merging a release | The code would read as it runs, but every redirect would stay a changed line in Shattered's files, where its next edit conflicts. |

Our code inside Shattered's files went from 1,547 lines to 1,415 with this change.

**The trade.** A Shattered file in `core/` now reads as Shattered wrote it, and not as it runs. To see it as it runs:

```
python3 tools/fork/redirects.py --show core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows/WndHero.java
python3 tools/fork/redirects.py --list      every redirected line, rule by rule
```

or open `core/build/redirected/java` after a build.

## On each Shattered release

The steps of [UPDATING.md](UPDATING.md) already take the redirects in:

1. **The report** (`tools/fork/release_report.py v4.1.0`) lists, before merging:
   - under "To settle", **the lines we redirect that the release changes or removes**. Each rule has to be written again for the
     new line (or removed, if the call is gone).
   - under "To know", **the new lines that the build will send to ours**. Read each once: where Shattered's own call is the right
     one, add an `except` under its rule.
2. **The merge** (`tools/sync-upstream.sh`): lines of Shattered that we redirect can't conflict, as we no longer change them. After
   the merge it says how many lines are redirected, and which rules need a look.
3. **The build** stops on a rule that no longer fits, with what to do (above).
4. **The checks** (below) fail if a hero class check, a trinket lookup or a replaced piece slipped through anyway.

## Adding a redirect

When a new system of ours changes what one of Shattered's things means:

1. Write ours in our own files, as always (`crossroads/` or the addon).
2. Leave Shattered's line as Shattered wrote it, and add the rule to `tools/fork/redirects.txt` with a comment saying why. Use
   `everywhere:` for what is true wherever Shattered writes it, and `in FILE:` for one place.
3. Run `python3 tools/fork/redirects.py --list` to see what the rule changes, and `python3 tools/fork/test_redirects.py`.
4. If the rule is about something RedirectsTest can see in the compiled game (a class check, a trinket lookup, a replaced piece),
   add it there too.

## The checks

- `python3 tools/fork/redirects.py` (checks workflow, before the build): every rule still finds its line, every exception its text.
- `tools/fork/test_redirects.py`: a pretend Shattered line that calls what we changed goes to ours (a new class check, a trinket
  that doesn't exist yet), comments and line numbers stay as they are, and a changed line stops the checks with what to do.
- **RedirectsTest** (`tools/checks`) reads the game as it was compiled, not its source: no class of Shattered's compares the hero's
  class in a way that leaves the Rat King out, looks up a trinket without `ForkHooks.trinket`, or makes a piece that one of ours
  replaces. With the hero class rule taken out on purpose, it fails and names all 26 places.
- `python3 tools/fork/redirects.py --same-as core/build/redirected/java` (after the build): the build and the Python tools read
  the rules the same way.
- `tools/fork/rehearse_redirects.sh` (by hand, after changing the redirects or the merge scripts): it makes a pretend Shattered
  release that changes Shattered's hero check in HoldFast and adds a new trinket, GlassEye. It merges that release with
  `tools/sync-upstream.sh` (no conflict), compiles it, and checks that the new code calls `HeroClass.is` and `ForkHooks.trinket`.
  A second pretend release rewrites WndHero's stats line, and the build must stop with the rule to write again.

When the layer was added (on top of v2.8, Jan 1 2027), the compiled game was checked against the one before, class by class (`javap`
of all 4,537 classes): the same instructions, so the game plays exactly as it did. All 330 checks and the play bot's games passed.

## The files

| File | What it is |
|---|---|
| `tools/fork/redirects.txt` | The rules |
| `crossroads/redirects.gradle` | What the build runs: the redirected copy, its report, and the stop when a rule doesn't fit |
| `tools/fork/redirects.py` | The same rules read by Python: the checks, `--list`, `--show`, `--release`, `--history`, `--same-as` |
| `tools/fork/test_redirects.py` | Tests of the rules |
| `tools/checks/.../RedirectsTest.java` | The compiled game calls ours |
| `tools/fork/rehearse_redirects.sh` | A pretend Shattered release, merged and compiled |
| `tools/fork/release_report.py` | Lists what each release brings that is redirected, and the rules it breaks |
| `tools/fork/wordings.txt` | Only wordings that matter for settling conflicts. Calls that must reach ours are in `redirects.txt` |
