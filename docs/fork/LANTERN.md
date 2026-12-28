# Lantern Night (Lunar New Year event)

A run of its own with five floors, picked on the hero screen like Santa's workshop (branch 24). It lives apart from
the main expedition: nothing in it changes the dungeon's balance, and nothing of the dungeon's story happens in it.
It is where the game tries new mechanics: light and dark, red envelope blessings, an animal companion, cooking, and
a rule that changes with each year's animal.

## When it is open

- To everybody from four days before Lunar New Year to the Lantern Festival (2027: February 2 to 20; New Year on
  February 6, the year of the Goat). The dates come from SPD's own table in `utils/Holiday`, worked out up to 2100.
- The rest of the year, once you have beaten the sewers' boss (as the workshop), or if Lunar New Year is kept on all
  year in the holiday calendar.
- Every closed button says why, and what opens it (Nian Night too, until Nian has been driven off once).
- Choosing Go in its window starts the run at once, like the workshop since v2.7.40 (`NewRun.start`); with no hero
  picked it says to pick one first, and the choice waits for the Start button.

## The story

On the last night of the year the old quarter of the city stays awake. Families hang red lanterns and wait for
midnight, when the animal of the old year walks up the lantern street and hands its lantern to the animal of the new one.
This year **Nian**, the beast that comes for the end of the year, woke first. It blew out the street's lights and
shut the twelve animals of the calendar inside paper lanterns. If the year can't turn, the night never ends.

**Lin**, the last lantern maker of the street, gives the hero her paper lantern, a string of firecrackers and the
families' red envelopes, and sends them down the market. The year's own animal hangs from Nian's horn, in its den.

Nian is never killed: it is driven back into the old year, to sleep until the next last night (as in the old
story, it fears noise, fire and the colour red).

### People

| Who | Key | Wants | Never |
|---|---|---|---|
| Lin | `lantern.lanternprops$lin` | The street lit before midnight | Leaves the street |
| Nian | `lantern.nian` | The last night to go on for ever | Dies (it runs back into the old year) |
| The twelve animals | `lantern.lanternprops$spirit` | To hand the year on | Walk with anyone who left them behind on purpose |

### Floors (each worth two of the dungeon's, as in the workshop)

1. **The lantern street.** Dark. Stalls, red lanterns to relight. Lion heads that lost their dancers, cold wisps.
2. **The reunion kitchen.** Lin's family kitchen: the hearth, flour and fillings. Steam spirits, runaway dumplings.
3. **The fireworks yard.** Rockets and spark imps. Firecrackers everywhere.
4. **The twelve gates.** One gate per animal, in the order of the great race. Stone guardians.
5. **Nian's den.** A store room to get ready in, and the den.

Eleven animals are caught on floors 1 to 4 (3, 3, 3, 2), in the order of the race; the year's own is in the den.

## The mechanics

- **Light and dark.** Every floor is night: you see 2 cells. Lin's paper lantern lights 4 while it burns (400 oil at
  most, 300 at the start, one a turn while lit; it can be put out to save it); two flasks of lamp oil (150 each) on
  each floor. Six red lanterns on each floor, one lit by the stairs: walking up to one with the lantern burning lights
  it. A lit one lets you see 4 cells within 3 of it, Nian won't step into its light if it can help it, and cubs run
  from it. Everything is in `DayNight.heroSight`, which asks `LanternNight.sight` on these floors.
- **Red envelopes.** Three on each floor (four in the Rat's year). Opening one shows three blessings (four in the
  Monkey's year); the one you pick stays for the run, and picking one again counts twice. Nine blessings
  (`Blessings.Kind`): long life (+10 most health), iron skin (10% less damage), strong arm (10% more), sharp eyes
  (see one cell further), warm light (the lantern lights one further), slow wick (a quarter less oil), loud luck (two
  firecrackers, and they scare from one cell further), good harvest (dishes half again), loyal friend (your animal
  half again its health).
- **Animal companion.** A freed animal offers to walk with you, one at a time; freeing another lets you swap. Each has
  its own power (rat finds hidden doors, ox draws the blows, tiger bites hard, rabbit mends you, dragon breathes
  fire, snake poisons, horse shows the stairs, goat butts enemies back, monkey snatches what enemies carry, rooster
  shows who is near, dog guards you, pig digs up food).
- **Cooking.** Flour and fillings drop on every floor (two of each, four in the kitchen). A cook's hearth stands on every
  floor (two in the kitchen, one in the den's store room): flour and a filling make a dish, in 2 turns. Pork dumplings
  (blessed 30 turns), greens dumplings (heal 30%), steamed fish (one more red envelope), shrimp dumplings (haste 10
  turns), sweet rice balls (heal 15%, and your animal whole). Each is also food.
- **The year's animal.** One rule for the whole event, by the lunar year:
  Rat one more envelope per floor; Ox everybody 10% weaker and the stone guardians sleep until struck; Tiger everybody
  15% stronger and half again the experience; Rabbit the lantern burns half as fast; Dragon firecrackers scare from
  twice as far and the spark imps' sparks hit twice as hard; Snake your animal poisons what it bites; Horse 10 turns
  of haste on each new floor; Goat dishes do twice as much; Monkey envelopes show four blessings; Rooster every
  floor shows its enemies for 3 turns; Dog your animal has twice the health; Pig one more flour and filling per floor.
  The year is the lunar year of the day the run starts (from four days before New Year it is the new one), kept in
  the save (`lantern_year`), so a run never changes its year halfway.

## Nian

220 health (Nian Night: everybody 1.4x, as Krampus Night). Its hide takes half of every blow, unless it is
**afraid**: burning, within 3 cells of a firecracker that just went off, or standing in red light. Afraid, it takes
blows in full and half again. It **pounces**: it marks a line and leaps along it a turn later; step aside. At two
thirds and one third of its health it roars: every red lantern goes out and two cubs come. Its cubs fear the same
things, and flee from red light and firecrackers.

## What it unlocks (kept between attempts)

- Free all twelve animals (eleven on the floors, the year's one by driving Nian off): the **lion dancer** look for the Warrior.
- Drive Nian off: the **new year robe** look for the Mage, and **Nian Night** (everybody tougher).
- Drive Nian off on Nian Night: counted for later, like the Krampus goal.

## Cutscenes

1. `opening`: the street at the last night, Lin, the lights going out, Nian's breath, what Lin gives you.
2. `kitchen`: the table laid for the reunion dinner, every chair empty.
3. `gates`: the twelve gates; the freed animals wait at theirs, the year's gate is dark.
4. `ending`: Nian runs into the old year, the year's animal is free, the old animal hands it the lantern, midnight.

They follow the cutscene switch (`StoryScene.LANTERN_*`); once seen they are kept, and the journal can play them again.

## Code and art

- `fork/lantern`: `LanternNight` (the run, dates, goals, the dark), `StreetLevel` (floors 1 to 4), `NianDen`, `Nian`,
  `LanternMobs`, `LanternProps` (the animals' lanterns, Lin, hearths), `Spirit` (your animal), `PaperLantern`,
  `RedLanterns` (a blob, like the workshop's stoves), `Blessings`, `LanternItems`, `Animal`, `WndLanternNight`,
  `LanternSprites`; the scenes are `fork/cutscene/LanternScene`.
- Kept between attempts in the settings: `lantern_spirits` (one bit per animal), `lantern_wins`, `lantern_nights`.
- Art: `tools/art/lantern/lantern_art.py` (creatures, Nian, red lanterns, items in row 29 of `items_custom.png`, the floors'
  tiles recoloured from SPD's), `looks.py` (the two hero sheets), `places.py` (portraits 2 and 3, and the two
  hero-select pictures). Then `gemini.py` (Jose's Gemini pictures of Dec 28, kept outside the repository: run it with
  their folder) redraws over them: creatures, Lin, the hearth, Nian, the twelve animals and their lanterns, the items and
  red lanterns, the two portraits and the two hero-select pictures, and gives the floors the pictures' colours. Each
  figure is cut from its magenta background, drawn three times bigger, cut to 8 to 10 colours, and each sprite pixel
  takes its 3x3 block's commonest colour, then a dark rim. The hero sheets keep `looks.py`'s frames (at 12x15 the
  pictures came out too dark to read), and the floors keep SPD's tile shapes (the picture's squares repeat badly).
  All made for this game from our own prompts; Nian follows the old folk story, not any other game.
- Checks: `LanternNightTest` (dates and years, what each run has, each mechanic, Nian), and `FloorsTest.lanternNight`.
