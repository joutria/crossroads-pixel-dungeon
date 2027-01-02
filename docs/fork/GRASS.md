# Swaying grass, and ideas from Core Keeper

Jose, Jan 1 2027: "Grass that moves as characters or enemies walk through". Jan 2: "Swaying grass", and "Some
graphics and mechanics you could look at are the ones from corekeeper".

## Swaying grass (`fork/graphics/Grass.java`)

- Over Shattered's own grass tiles, near the hero and in sight, stand thin blades: four on tall grass, two on
  short grass. Their colours are read from the picture each floor is drawn with (`Grass.colors`), so every region's blades match
  its plants, and a new region needs nothing here. Where the "grass" is mushrooms, polyps or embers (halls, guts, Abyss, Nian's
  den: `Grass.hasBlades`) there are none, only bits that fly when it is trampled.
- **A step pushes them**: whoever walks into or out of grass (not what flies, nor an invisible enemy, which it would
  give away) kicks its blades away from the step;
  a damped spring swings them past upright and settles them in about a second.
- **A breeze on High**: a slow wave passes through the field, each tuft a little after its neighbour.
- **Low draws blades only while a step moves them**, so still grass costs a phone nothing more.
- **Trampled tall grass** (Shattered makes it short when walked on) throws five cut leaves.
- The blades sit under the light map, so they are lit, dark and shadowed like the floor around them (Core Keeper's
  rule: everything lives in the light).
- Caps: 6 cells around the hero and 180 blades on High, 4 cells and 60 blades on Low. 180 blades cost 0.02 ms a frame
  on the CI machine; the graphics card's side can only be seen on a phone.
- Tall blades go over Shattered's tall grass and under the walls (`ForkUi.grass`, one line in GameScene); short ones lie on
  the floor under items and creatures (`ForkUi.sunlight`). Checks: `GrassTest`. Pictures:
  `tools/bot/play.sh OUT mode=lights grass=1 floors=2,12`.

## From Core Keeper

Core Keeper (Pugstorm, 2022) is a top-down pixel mining and crafting game underground. What it does, from its
descriptions: light is worked out per cell and fades with the distance to torches; what the light doesn't reach stays
dark, so torches reveal ore and enemies; each biome has its own enemies, materials and hazards; skills grow by use
(mining, combat, fishing, gardening, moving); farming, cooking and fishing give food and buffs; bosses unlock new
technology; after death the player's things wait where they fell.

Graphics still to try, in the same spirit: ore and crystal veins that glow in their own colour; darkness that truly
hides enemies beyond the light (a look, or a challenge); plants and mushrooms that bob as things pass, like the grass.

Mechanics that could suit Crossroads (ideas only, our own designs, nothing of Core Keeper's art, names or content):

- **Your own light**: a dark-floor challenge where the hero carries a few torches to set on walls, and unlit corners
  hide what is there.
- **Practice**: small run-long perks that grow from doing a thing (searching, throwing, alchemy) rather than from
  levels.
- **A garden and a kitchen**: seeds planted in a safe room grow between floors; meals from two or three ingredients
  give a timed buff.
- **Fishing** in the new living water: a cast for food, a key or a mimic.
- **Boss trophies** that unlock recipes for later runs.
- **A marked grave** in expedition modes: fall, and your pack waits on that floor for one try back.
