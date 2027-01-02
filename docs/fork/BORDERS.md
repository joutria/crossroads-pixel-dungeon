# What holds each floor in

Jose, Jan 1 2027: "think about new exterior walls that contain the maze/dungeon ... not everything has to be a type of wall, think about cave,
forests, fences". And after the first pictures: "remember you are in a dungeon" (no walls made only of trees), "evaluate color palette using
professional concepts of level design and color composition". Only pictures change: nothing is saved, and floors already made get it too.

## The looks (`fork/borders/Borders`)

| Look | Floors | What it is |
|---|---|---|
| SEWERS | sewers | worn brick, moss on some stretches |
| SPIDERS | spider nest | old stone with roots through it; cocoons for cages, webs on statues, niches and shelves |
| EARTH | earth depths | ochre rock, umber soil, pale fungi |
| CAVES | caves | Shattered's rock, stretches of it held by planks |
| CITY | dwarven city, last shop | beams and plaster, slate water, windows for vents |
| ICE, NECRO, GUTS | the regions | ice, bones, flesh bricks with bodies walled up |
| VOLCANIC, COLD | the zones | basalt with glowing cracks; one family of blue greys, carpets too |
| ABYSS | the Abyss | no walls: see below |

Prison, halls, cisterns, quarantine, the Veil and every boss floor of Shattered stay as they were (a boss floor has big pictures drawn to
match its old walls).

- **Color rule**: one muted hue for stone, a second for water and plants, and vivid color (HSV s > .6, v > .3) in about 10% of the
  picture at most, kept for hazards, items and creatures. Sources: Valve's "Color theory (level design)", Game Developer's "Color
  contrast" and the Dead Cells art article.
- **Drawn, not asked**: `Level.tilesTex()` still says which region a floor is (the lights ask it). What is drawn is `Borders.tiles()`,
  `water()`, `features()`, `tallPlants()` and `carpet()`, sent there by rules in `tools/fork/redirects.txt`.
- **Plants, doors and statues** are in two sheets that every region shares. Each look brings a strip with its row only
  (`*_things.png`), put over Shattered's sheets when they are loaded, so a new trap or plant of Shattered's shows up by itself.
- **Stretches** (`stretch`): the second picture of a wall comes in stretches of up to 5 cells, not cell by cell.
- **No repeats**: a figure repeated in a row looks like wallpaper. The old guts sheet had no plain wall at all: its four plain pictures
  were niches, and the game picks among them only by which sides are open, so the middle of every wall was the same body. Now rows 16
  and 17 of that sheet hold plain bricks and bodies, and `guts` deals them: two bricks or more between bodies, and the same body never
  closer than three cells. A wall tends to have one or two (`variance < 60` there sets how many). The nest's roots have eight pictures (row 16 of its sheet) and its cocoons three.

## The Abyss (`fork/borders/AbyssVoid`)

Two layers: the floor's broken edge over the walls' pictures, and the void's smoke *over the fog of war*, added to it, on every wall and every cell
the hero doesn't know. Both are black underneath, so an unknown room looks exactly like the void. Bookshelves are still drawn.

## Making the pictures

`python3 tools/art/borders/make_borders.py MAGIC_LING_CLONE REMIXED_CLONE` writes `core/src/main/assets/custom/borders/` from
[Magic Ling](https://github.com/LingASDJ/Magic_Ling_Pixel_Dungeon)'s and [Remixed](https://github.com/NYRDS/remixed-dungeon)'s sheets (both
GPL-3.0) and ours. Run it again after Shattered redraws one of its sheets.
