# The play bot

`tools/checks` makes every floor but plays no turn and opens no window. Most bugs that reached players up to v2.7
were in what it can't see: a window that crashes (the journal, the route map, the hero's details), a fight or an
order that freezes the game, a run that changes when it is saved in the middle of play, text cut off on a small
phone. The bot plays the real desktop game on a virtual phone screen, like a careless player, and records all that.

- **play**: random but plausible moves on every floor, every item handed out and used, every window's buttons
  pressed, saving and continuing now and then. 10 minutes reach about 20 floors.
- **ui**: opens the screens and windows on its list in `Ui.java` (most of SPD's, 10 of the fork's 29 window files, the message history also with a long run's messages)
  and every item's window, and checks their layout. Random play reaches some of the rest; of the tutorial, only `tutorial` mode's statue and key rooms.
- **scenario=mine** (with play): goes straight to the blacksmith's mine with the gnoll quest, digs to the gnoll
  geomancer, fights its sappers and kills it, then keeps playing. Added after a player's game froze there (v2.7, floor 22).
  With `varied=1` it also uses items and skills in that fight, and makes the screen again once with boulders in the
  air, which froze the mine for good up to v2.7.
- **scenario=bosses** (with play): every boss on the way down and on the other paths, one after another (`first=N`
  starts later, `fight=SECONDS` is the longest a fight may take). Each fight must end, and what it leaves and the
  way down must be in reach. The bot hits hard: it checks that a fight can be finished, not how hard it is.
- **scenario=abilities** (with play): every armor ability of the heroes from `hero=N` to `to=M`, with a subclass and all
  talents, `taps=60` actions each. Random play hardly ever gets to them.
- **scenario=swaps** (with play): every ring and artifact swapped out of full misc slots, from its own slot and from the
  shared one, and then put on instead of another, through the window that asks which one goes.
- **scenario=freeze-endless|overflow|turn|sprite** (with play): breaks the turns with the dev menu's Killswitch tests
  after 40 hero actions. The game must stop by itself, ask on the title which copy to continue from, and continue from the
  moment it stopped (for `turn` it closes, as for players, with its copy kept; for `sprite` the turns go on by themselves).
- **tutorial**: the tutorial's statue and key rooms with real taps, as a phone sends them: the magnifying glass and then
  the statue, then pressing and holding the statue (each must open the plaque and count); in the key's room a search
  from the wrong wall (it must say where to stand), the marked floor and the magnifying glass twice, the key and the
  locked gate. It also checks that no tutorial enemy is cunning (they could call for help). Added after a player couldn't get past that room on a phone.
- **run=workshop|krampus|rush**: plays Santa's workshop, Krampus Night or the boss rush instead of the dungeon, as the hero screen's
  buttons pick them. On the last floor of a run of its own it starts again instead of going straight down, which those runs don't have.
- **run=lantern|nian**: plays Lantern Night or Nian Night instead of the dungeon, as the hero screen's button picks them.
- **challenges=all** or some by name (`challenges=HORDE,HYDRA`): new runs have the challenges beyond Shattered's nine.
- **lights**: no play: stands the hero near each region's lights (`floors=3,7,12,17,22`) and takes the same picture with the
  graphics setting Off and High, for before-and-after pictures of graphics work (docs/fork/GRAPHICS.md). `zoom=4` comes closer,
  `props=1` puts a chest and a sleeping rat beside the hero to show shadows (`fire=1` adds a fire two cells away),
  `sun=1` adds a sunbeam and a garden,
  `water=1` stands the hero at the edge of water for reflections, `prints=1` with it leaves wet footprints, `grass=1` stands the hero by tall grass and bends it, `again=1` takes a second picture with it off.
- **continue**: continues a run saved by an older version (`saveAt=FLOOR` saves one). To make one: `git worktree add DIR COMMIT`,
  copy this folder into its `tools/`, build and play there, then copy the `data` folder of its output into the output
  folder of the new run. Tried with saves of v2.0, v2.5 and v2.7.

It fails (`verdict.py`) on any error the game reports, a freeze (the hero waits more than 2000 frames, or the game
draws no frame for 60 seconds), the bot stuck outside the game, and text or
buttons cut off or off the screen. What was looked at and is fine is in `known.txt`.

## Running it

Needs Java 21 and Xvfb (`apt install xvfb`). From the repository's root:

```
./gradlew -p tools/bot bot:installDist
tools/bot/play.sh /tmp/bot mode=play lang=es w=720 h=1280 scale=5 minutes=10 seed=1
```

`w`, `h` and `scale` set the screen: 720x1280 at scale 5 is 144x256 game pixels, a common 16:9 phone; 675x1200 at
scale 5 is 135x240, a small one. `features=all|default|none` sets the switches, `hero=N` the class.
`graphics=HIGH|LOW|OFF` holds the graphics setting: automatic comes down by itself on a machine without a graphics card.
The output folder has `errors.txt`, `layout.txt`, `summary.txt`, `log.txt` and pictures of each new window in `shots/`.

`locks=1` also watches the order in which the game's threads take locks (`locks/`). The enemies and the screen run in two
threads, and when each waits for what the other holds, the game freezes with no error. That needs bad luck, but the
wrong order can be seen in any run: it is told as a `CYCLE` in `stdout.txt`, with both places, and the run fails.

`.github/workflows/play.yml` runs it on every pull request that changes the game. Its output is kept as the
`bot-*` artifacts of the run.

The bot's moves are random, so a run can find what another missed: a failure it shows once is still a bug, and
`errors.txt` says the floor, the last action and the stack.
