# Automatic checks

`.github/workflows/checks.yml` runs the tests in `tools/checks` on every pull request and on `master`.
They need neither Android nor a screen, and take about three minutes:

```
./gradlew -p tools/checks test
```

Before them, the workflow runs `tools/fork/spd_footprint.py`: our code stays in our own files, with blocks of at most 3
lines of code in Shattered's files, except where `tools/fork/spd-footprint.txt` says why (see [UPDATING.md](UPDATING.md)).
It needs Python and git only: `python3 tools/fork/spd_footprint.py --list`.

It runs `tools/fork/redirects.py` and `tools/fork/test_redirects.py`: every rule of `tools/fork/redirects.txt` still finds the line
of Shattered it sends to ours, and a pretend Shattered line that calls what we changed goes to ours. After the tests,
`redirects.py --same-as core/build/redirected/java` checks that the build read the list the same way. See [REDIRECTS.md](REDIRECTS.md).

It also runs `tools/fork/layers.py`: Shattered, the addons and our own code stay apart (see [LAYERS.md](LAYERS.md)),
`tools/fork/test_resolve_merge.py`: what the merge script settles by itself and what it leaves for a person,
and `tools/fork/test_release_report.py`: what the report of a new Shattered release finds.

Every check extends `Check`: **anything the game catches and reports while a check runs fails it**. On a phone those
errors become a crash report, a window that does nothing or a broken text, and the game keeps going, so a check
that ignored them would pass while the game breaks (`Headless.reported` holds them).

- **FloorsTest** plays no turns. It walks whole runs by their stairs (one per hero with every switch on, two as
  shipped, two with every switch off, two with each option profile, two that change profile on every floor, the tutorial,
  the boss rush and Santa's workshop), with the alternate paths and side areas.
  Each floor is made, entered, saved to disk and loaded again. It fails on any exception, on stairs that lead
  nowhere, on a floor that changes when it is loaded or is never finished, and if the way down stops having 51 floors.
- **PlacementTest** walks whole runs and fails if a quest giver, altar or prop that never moves stands in a corridor, right in
  front of any door (locked, crystal and secret ones and barricades too) or where it cuts off part of the floor.
  It also puts each of them in front of a door, as older versions did, and checks that it makes way when the hero comes in.
  More floors: `--tests '*PlacementTest*' -Pruns=40 -Pseed=7000`.
- **RedirectsTest** reads the game as it was compiled: no class of Shattered's compares the hero's class in a way that leaves
  the Rat King out, looks up a trinket without `ForkHooks.trinket`, or makes a piece of Shattered's that one of ours replaces
  (`tools/fork/redirects.txt`, Dec 29 2026).
- **SaveFolderTest**: the PC version keeps using the save folder of its old name.
- **NewRunTest** checks that nothing of one run reaches the next. It finds every static field of `fork/` that the game
  writes while playing, gives it a value no run would leave, then starts a new run and continues a saved one: a field
  that still holds that value was not put back (the New Stem's counter and the unique weapons' power once carried
  over). A new static field fails it until it is put back in `ForkHooks.resetRun`/`resetQuests`, kept in the save, or
  named in `OUTLIVE` with the reason it belongs to the app and not to a run.
- **NewReleaseTest** loads runs saved before a thing existed, with each item of the loot in turn as the new one, as on the day a Shattered
  release that adds it is merged: everything else keeps the chance it had, so an artifact already found doesn't come out again.
- **StraysTest** checks who comes down the stairs with the hero, and that the rivals piled up in older saves go away.
- **SeasonsTest** checks the dates of the holidays of `fork/seasons`, and that each leaves its things on new floors, within reach.
- **WorkshopTest** checks that every run of Santa's workshop has its six elves, Grumblers, letters, belts and upgrades within reach,
  and when each hero look opens.
  It also checks that the workshop is open to everybody from December 15 to 31 (also with another holiday kept on all year or the
  holidays switched off), that its shut message says when it opens and what opens it, and that picking it after the tutorial
  starts the run there and not at the farewell (Dec 28 2026).
- **WorkshopStartTest** builds the real hero screen and taps its workshop and boss rush buttons the way a finger does: choosing to go
  starts the run at once, and with no hero picked it says what to do (Dec 28 2026: "Go to the workshop does nothing").
  It also goes through every order of choices (one waiting for a hero, then another): the last one is what the new run is, Lantern Night's
  window included (Dec 29 2026).
  It also taps Lantern Night's button during the festival: Go starts the run, with no hero it says what to do, and the
  shut Nian Night option says why it is shut.
- **MinuteHandTierTest**: the Minute Hand's tier doesn't grow with the hero's level; it costs +2, +3, +4 and +5 upgrades for tiers
  2 to 5 (a tier bought at v2.7.42's lower prices stays), keeps its enchantment, says why when it can't move on, and survives a save. A Minute Hand saved before (no tier saved)
  keeps the tier its hero's level gave it, waits until it reaches its hero to decide, and pays from the next step on (Dec 29 2026).
- **ItemPicturesTest**: every item the game can make draws a picture of its own: its image number has a rectangle inside its
  256x512 sheet, and the rectangle is not empty. Every screen that shows an item draws it by that number, so numbers that move
  between files (`ForkItemSprites`, Dec 29 2026) can't end up pointing at an empty cell. ConsistencyTest keeps the numbers; this
  keeps the pictures behind them.
- **ExplainedLocksTest** reads the game's source so that nothing locks the player out in silence: every window that locks options
  (`WndOptions.enabled`) gives a `lockedReason`, every button that fork code switches off goes through `Locks.set` or is marked
  `//not a lock: why`, and NPCs lock their options only with `lockIf` and a reason. It also checks what the stairs say when the floor is
  sealed by its boss or the hero is rooted, and the Imp's vault.
- **MoreChallengesTest** turns on each of the 23 challenges beyond Shattered's nine (Dec 29 2026) and looks for its effect on
  real floors or in a room: twice the enemies, every enemy one champion, deeper enemies, rare kinds, two more per kill, nobody
  asleep, enemies at the stairs, faster refills, no surprise attacks, rage, lower rolls, bleeding instead of damage, arrowhead
  stacks, damage only in straight lines, the +3 ceiling, cursed gear, mimics for chests, less water and grass, more traps,
  traps that stay armed, traps and lit bombs where enemies die. With none chosen nothing changes, and they are saved with the run.
- **SpeedrunTest**: the speedrun timer starts off, counts only runs started with it on, not the time in the background, is
  saved with the run, stops at the end, and puts wins (not losses) on its own board of the 20 fastest (Dec 29 2026).
- **BordersTest** checks what holds each floor in (BORDERS.md): which floors get a look of their own and which stay Shattered's, that
  every look has all its pictures, that the guts' walls don't repeat a body close to itself, that a hidden door is called and drawn
  as the wall round it, and that the Abyss's void looks the same over an unknown room as over a wall.
- **LightsTest** checks light and shadow (GRAPHICS.md): which devices start with it off, that automatic comes down when
  the game draws slowly and a quality picked by hand never does, that rays stop at walls, never slip through a corner
  and pass an opened door, that a thing casts its shadow away from the light and up the wall behind it while other
  lights still reach into it, that a flickering flame moves its shadows, that the fork's torches hang on walls, that
  everything drawn burning gives light and nothing out of the hero's sight does, that the picture is only made again
  when something changed, what the busiest halls floor costs, and that GameScene adds it once, over the walls and under
  the flames and the fog (Jan 1 2027). Round 3 adds: a tall thing's shadow reaches further than a low one's, flames
  glow and wall torches don't get a second halo, a big pool of the halls' fire gives one light per 3x3 block, what
  stands in or at the edge of water is reflected and dry floor isn't, glints come about four a second on lit water, and
  the water is hooked in once, over Shattered's water and under its ripples.
  Sunlight never gets past a wall or shows where the hero doesn't see, a thing in it casts a shadow as long as it is tall, it
  falls on who stands behind it and not on who stands in front, and a light behind a wall doesn't light its face.
- **FootprintsTest** checks wet footprints (FOOTPRINTS.md): fainter each step and dry after a while, none from what flies, is
  invisible or out of sight, none in the halls, each floor's porosity, and that the shine dries first.
- **GrassTest** checks grass that sways (GRASS.md): a step bends it and it settles, not by what flies or is invisible, none out of
  sight, Low draws it only while it moves, each region's own colours, its layer, and what it costs.
- **IceTest** checks that the hero can pick up an item on ice from anywhere around it, stops on items and stairs, and still slides otherwise.
- **UndergroundTest** checks that the underground look never closes a way, and that its switch turns it off.
- **TutorialTest** checks that no enemy of the tutorial is cunning or calls for help (and that one still does in a real run),
  and that the key's room marks where a search finds its hidden door. The statue's and key's rooms are played with real
  taps by the bot (`tools/bot`, `mode=tutorial`).
- **TransmutationWellTest** checks what the well of transmutation gives back: gems, potions and scrolls better, never worse.
- **ItemsTest** (artifact levels, bag sizes, the hollow rose), **ItemLinksTest** (items that join), **SkillsTest** and
  **TrinketSkillsTest** (what becomes an ability, also in older saves), **BossStrengthTest** (bosses that grow with
  their region) and **ExpeditionTest** (the surveyor's log) check one system each.
- **KillswitchTest** forces each way the game can get stuck on an actor thread like the game's: turns that never let
  time move on, an overflow, one turn that never ends, a frame that never ends (and one in the background, which must not
  count), a turn blocked on a lock or waiting forever, a sprite that never arrives, and a turn that nothing ends. Each must be stopped (the last two only put right), reported once, and leave the
  last normal save untouched with the moment it stopped beside it, which can be put back. An enemy killed in the middle of its own attack ends its turn. It also checks that every
  crash, error message, caught error and stop becomes a report, that a death's run log says how the run ended.
  Cut reports never split an emoji in two. Waiting for the player, or in the background, never counts as stuck, and gravity chaos
  never waits forever for someone to land.
- **ActorIdsTest** checks that an actor added again while it was being removed (by its own removal or by the other
  thread) can still be found by its id.
- **LocksTest** checks that an enemy marking cells never holds what the screen needs to draw older marks, and that
  adding or removing a creature never holds the list of actors while it waits for that creature, nor the creature while its buffs go, and
  that a frozen creature leaving the screen never holds its sprite while it waits for the screen: enemies and
  screen run in two threads, and waiting for each other freezes the game with no error. Rule: a group of the screen
  is taken before any list of ours, never after. The bot finds new ones with `locks=1`.
- **BagsTest** hands out random items and bags with a full backpack: nothing is lost or doubled, and it always ends.
- **RushTest** checks that what the boss rush's bosses put on the floor (banner, crystals, portal, jar) is in the arena
  and not in the camp, also in fights already saved, and that a run lost to that bug goes back to its fight.
- **AttackButtonTest** checks that the attack button can show every character of the personal missions, whose look has no class of
  its own (v2.8.1: aiming a weapon ability at one stalled the hero's turn; found by the play bot).
- **EelMotherTest** checks that the Eel Mother is always put in water (cisterns, saved floors, boss rush), never leaves it
  on her own, dies when dragged onto dry ground or levitating, and swims back if an older save left her on land.
- **BarricadeFireTest** checks that a fire potion opens a wooden barricade next to water from every tile it can land on, drunk or
  thrown, and that open water still doesn't burn. More floors: `--tests '*BarricadeFireTest*' -Pruns=60 -Pseed=9000`.
- **FireRefundTest** checks that runs from before that fix get their fire potions back once, only for barricades still
  standing, waiting until the potion is identified, and that a missing or damaged floor file never stops a run from opening.
- **RiftTest** checks that each rival's rift is there, can be walked to, is named, shows on a mapped floor and is on the route
  map, also in runs begun before that, and that it closes once the rival is beaten. In the four dens, the rival is in
  sight from the door, also at midnight.
- **JournalPrizeTest** checks that every challenge's note names its prize and, once won, where it went, that the other quests
  say what they give, and that an ability learnt with full quickslots is announced. A new quest needs a `prize_` line in
  `QuestLog.PRIZES`, or a place in the test's `NO_PRIZE`.
- **MessageHistoryTest** checks that every message of the run is kept with its colour, floor and repeats through saving and closing,
  that saves from before the history load and start one, and that a new run starts empty.
- **RewardTest** checks that a rival's reward, the temple's treasure and the lost adventurer's thanks are in the backpack by the end of the
  turn that earns them, that a bag used from two threads at once neither breaks nor loses items (`fork/PackList`), and that changes
  asked for while turns are played wait in order and are saved (`fork/TurnQueue`). Rule: change the run inside a turn; from the
  screen (`Game.runOnRenderThread`, an animation's callback), through `TurnQueue.run`.
- **FightTest** plays real turns, with the real game screen that is never drawn (`Arena`): every creature of the developer
  menu fights a warrior, every subclass fights with its talents and its combat style, and 60 random crowds fight on
  random ground. After each turn, everyone must have health, stand on a free cell of their own and have had their turn.
  More crowds: `--tests '*FightTest.crowds*' -Pruns=300 -Pseed=2000`. It also wakes every rival with every alarm.
  Rule: `beckon` and `notice` can add creatures to the floor, so walk a copy (`level.mobs.toArray(new Mob[0])`).
- **EnemyChoiceTest** checks who an enemy goes for (within reach, then the closest, then the hero) and that it steps closer.
- **SightAndPathTest** compares what is seen, how shots fly and the paths found with slow and simple ways of working them out.
- **DamageTest** checks the sums of an attack: hits, armor, shields, shared damage and death.
- **TacticsTest** checks that enemies use the ground, avoid its dangers and get out of lava without harming themselves.
- **SecurityTest** checks that only the published APK is installed, that a backup never carries the permission to send, and
  that the actions of others in the workflows are pinned to a commit.
- **JsonTest** checks that a damaged file nested without end is refused by the PC version's org.json instead of closing the
  game, that saves keep their numbers and texts, and that the game only calls org.json methods that Android has.
- **TextsTest** reads the compiled game for the text keys the code asks for, asks every item, creature, trap,
  plant and visible buff for its name and description, and compares `custom.properties` with
  `custom_es.properties` (same keys, same `%s` and `%d`). Keys built while playing can only be seen if they
  follow a list that `textsOfLists` goes through: heroes, subclasses, talents, feature switches, option profiles, interface styles
  and menu backgrounds. A thing that can't give its name or description on its own fails, unless it is one of the
  few in `NEED_OWNER` (buffs that only exist on someone): a description that crashes is what closed the journal twice.

## The game plays as it was recorded

Work on the code must not change the way the game plays unless that is the point (Jose, Dec 29 2026). `tools/checks/src/test/resources/recorded/`
holds how it plays, first recorded with the code as it was before it was split in layers:

- **ConsistencyTest**: the names saved games look for (`saved-classes`); loot and its chances, recipes, bombs, enchantments, badges, switches, and what
  each hero starts with (`contents`); price, damage, armor and health of every item and creature (`numbers`); and every floor of four
  whole runs: walls, creatures, things, traps and stairs (`floors`).
- **RecordedFightsTest**: how each fight of FightTest ends (`fights`).

A red one says which lines changed. If the change is not on purpose, it is a bug. If it is (a new item, another number, or anything that
takes a random number while floors are made or turns are played), record it again and commit the files, so that the pull request shows
exactly what changes for the player:

```
./gradlew -p tools/checks test --tests '*ConsistencyTest*' --tests '*RecordedFightsTest*' -Precord
```

A line that disappears from `saved-classes` is never on purpose: it breaks the runs that hold that thing.

## Every fix comes with its check

A fix whose test stays on someone's computer protects nothing: the next change can bring the bug back and nobody
notices. Up to v2.7 about 30 bugs reached players and only 3 of their fixes left a check here, although many were
tested with checks that were never committed. So:

- **A pull request that fixes a bug adds a check to `tools/checks` that fails without the fix and passes with it**,
  or says in its description why the bug can't be checked without a screen (then it names how it was tested).
- A check written to find or reproduce the bug is committed, not thrown away.
- A new system gets at least one check of what the player relies on: that it saves and loads, and that it works in a
  run begun before it existed.

The same code always gives the same result: seeds are fixed (`Random.fixed`), and there are no holidays. The
"sum of the floors" in the output is the same in every pass. If it ever isn't, find what is random before
trusting the check. To look for rare faults with other seeds:

```
./gradlew -p tools/checks test --tests '*FloorsTest*' -Pruns=100 -Pseed=5000
```

When a check fails: a missing text is fixed in the `.properties` files. `KNOWN` and `SHELLS` in TextsTest are only
for classes whose text the player can never see. A new way down or a new number of floors has to be told to
FloorsTest.

## Downloads refused on GitHub (HTTP 429)

Maven Central limits how much GitHub's shared machines may download. The checks and the play bot take the same libraries from
Google's mirror of it (`tools/ci/maven-mirror.gradle`); the builds of the APK and the PC version still use Central itself.
