# The layers of the game

Jose, Dec 29 2026: Shattered as a base apart from everything else, the other versions as addons, and a last layer of ours that
decides which pieces go in and in which order.

| Folder | What it is | What it may use |
|---|---|---|
| `core/`, `SPD-classes/` | **The base.** Shattered's code, with small hooks of ours | itself, and our hooks (`ForkHooks`, `ForkUi`) |
| `addons/<version>/` | **The addons.** What comes from each other version of Pixel Dungeon | the base and `crossroads/`, but no other addon |
| `crossroads/` | **Ours.** Our own content, and what puts everything together | everything |

`crossroads/layers.gradle` compiles them as one game, so they are layers of the source and not separate programs: an addon can't be
deleted without taking its pieces out of `crossroads/` too. `tools/fork/layers.py` runs on every pull request and fails if a layer
uses one it shouldn't, if a file of ours lands in Shattered's folders, or if an `addon.txt` is not complete.

## An addon

```
addons/remixed/addon.txt    whose it is, its license, what it brings and up to which commit of theirs we have looked
addons/remixed/java/...     its code: classes of the package ...shatteredpixeldungeon.fork, wherever they already were
```

- **Its pieces** are in `<Name>Addon.java` (`SummoningAddon`): loot with its chances, bombs, enchantments, armor abilities. It only says what
  there is. It decides nothing about the rest of the game.
- **An addon doesn't use another addon.** When one has to know about another, it asks `fork/AddonLinks`. If it is really built on
  another (the Rat King is made of the other heroes), its `addon.txt` says `needs`, never in a circle.
- **What several share is ours**, in `crossroads/`: `DarkestAddon`'s and `CursedAddon`'s artifacts have the same base there, and so have the
  enemies of the regions and the rivals. Things that mix several versions in one file (trinkets, helmets) are ours too.
- **Only the picture is borrowed?** Then the class is ours, and the picture is named in `CREDITS.md`.
- Pictures and texts of all of them stay in `core/src/main/assets/custom/` and `messages/custom/`, where Shattered leaves room for forks.

## The assembly

- `fork/Assembly` lists the pieces, in order. **New loot goes at the end of the list**: runs saved up to v2.7.41 keep the
  chances of the artifacts by place (newer builds name each thing, `ForkLoot.store`).
- `fork/ForkHooks` and `fork/ForkUi` are what Shattered's files call. Each method is a moment of the game (a hit, a new floor, a
  turn), and the order of its lines is the order in which the systems act.
- `fork/ForkSettings` has the switch that turns each piece off.
- `tools/fork/redirects.txt` lists Shattered's calls that go to ours wherever Shattered writes them (our layer's "!important"):
  the build applies it to Shattered's code as it compiles it, and Shattered's files keep their own words. See
  [UPDATING.md](UPDATING.md#redirects-our-layers-important).

## Never change the package or the name of a class

Saved games name the classes of what they hold, and texts are found by them too. Between layers, files move with their package as
it is. If a name has to change, add `Bundle.addAlias` for the old one. ConsistencyTest (`savesFindTheirClasses`) catches it.

## Bringing in what is new

- **From Shattered:** its releases are merged whole into the base, see [UPDATING.md](UPDATING.md). Conflicts can only happen where our
  hooks touch its lines: `tools/fork/spd_footprint.py` counts them, and that number should only go down.
- **From the other versions:** they can't be merged. Each is built on its own old copy of Shattered, so its files don't fit ours. Instead:
  1. `tools/fork/addon_news.py` lists what each one changed since we last looked.
  2. What is worth having is written again as a piece of its addon, and listed in `Assembly`. This can't conflict with Shattered.
  3. `tools/fork/addon_news.py --seen remixed` remembers that we have looked.
- **A version we didn't have:** a new folder in `addons/` with its `addon.txt` (check the license first, see [CREDITS.md](../../CREDITS.md)), its
  pieces in a class of its own, and their lines in `Assembly`. Gradle finds the folder by itself.

## It must play the same

Work on the layers must not change the game. ConsistencyTest and RecordedFightsTest compare it with a record made before the split:
see [CHECKS.md](CHECKS.md#the-game-plays-as-it-was-recorded).
