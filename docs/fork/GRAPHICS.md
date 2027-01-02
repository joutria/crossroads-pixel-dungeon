# Graphics

Jose, Jan 1 2027: "We need to make the jump in graphics": light from torches and lamps, dynamic shadows, water reflections,
highlights, mud and water marks from the hero's steps, grass that moves when someone walks through it.

Everything here changes only what is drawn, never the game: the same run plays the same with it on or off
(ConsistencyTest and RecordedFightsTest don't see it). It runs on OpenGL ES 2, like the rest of the game, so on every phone
Shattered runs on.

## The setting

Settings of the fork > Interface > **Graphics**: Automatic, High, Low or Off (`fork/graphics/GraphicsSettings`).
It is not one of the feature switches: profiles don't touch it, and it is kept for the device, not for the run.

- **Automatic** (until the player picks one) is what the device can take: computers High, phones and tablets Low, and
  Off on phones from before Android 8 or that give the game less than 192 MB, the ones that already struggle with
  Shattered alone. If the game then draws under 28 frames a second for 5 seconds in a row with it on, automatic comes one
  step down and remembers it on that device. A quality picked by hand never changes by itself.
- **Low**: light, shadows of walls and things, flames that flicker, water that moves, reflects and splashes; 2 light
  pixels a cell, the light made again at most 10 times a second.
- **High**: the same at 4 light pixels a cell (sharper shadows), made again up to 30 times a second (smooth shadows
  behind walking creatures), tall grass casts shadows too, flames glow and torchlight glints on water.
- **Off**: the game as Shattered draws it. The fork's torches are still drawn on their walls: they are part of the game.

## Light and shadow (`fork/graphics`)

Jose reviewed the first version the same day: "Torches should be torches on the wall not just glowing spots on the
floor, fix all those inconsistencies in the game. Some light sources should flicker and that will impact shadows. If the
character emits light, then shadows should be casted away from the objects to the walls. This includes tall grass,
obstacles, chests, enemies, etc", and "You may need to implement ray casting tech". So:

- **The picture** (`LightMap`): one small picture over the whole floor, 2 or 4 pixels a cell, stretched smoothly by the
  graphics card and *multiplied* with what is under it (`glBlendFunc(DST_COLOR, SRC_COLOR)`): 128 leaves a pixel as it
  was, less darkens it, more brightens it up to twice. No shader of its own. `GameScene` adds it, with the fork's torches,
  right after the walls' own visuals (`ForkUi.lights()`, one line): it lights the floor, items, creatures and walls, and
  stays under flames, sparks, gases and the fog of war, which keep their own glow.
- **Ray casting** (`LightField`): for every light pixel within a light's reach, a ray walks the grid from the light to it,
  cell by cell (a DDA walk, as in Wolfenstein-style ray casting), and stops at the first cell that blocks sight; the
  pixel's own cell may block, which is a wall's face being lit. A ray that passes exactly through a corner checks both
  cells beside it, so no light slips between two walls. What each light reaches past the walls is kept until a door opens
  or a wall falls.
- **Shadows of things**: creatures and the hero (where their picture is, so shadows follow them as they walk), items,
  statues, barricades, alchemy pots, pedestals and, on High, tall grass are small discs. A light pixel behind a disc,
  inside the cone the disc makes from the light, gets less of that light: each thing casts a shadow away from each light
  that reaches it, as long as the light's reach, across the floor and up the walls behind it, soft at the edges. Other
  lights still reach into it, so a torch's shadow is lit by the hero's light. A light never shades what carries it (the
  hero's own light, a burning creature). A mimic that still hides casts a chest's shadow, so light never gives it away.
- **Flicker**: flames change strength and move a little several times a second (`LightSources.flame`), and the rays and
  cones are cast again from where they are, so their shadows sway with them.
- **Every light has a source, every flame gives light** (`LightSources`): the prison's wall torches, the city's green
  flames, the halls' streams of fire, the glints in the caves' walls, fire and inferno in sight, sacrificial fire, the
  Veil's lit braziers, the rifts' lava, fire elementals, glow worms and anything burning, the fork's torches and
  sunbeams, the holidays' candles and burning doll, the workshop's lit stoves, Lantern Night's lit red lanterns, and the hero,
  whose light is larger and warmer with a lantern (the paper one too) or a Light buff. **A new thing that burns or glows needs
  its line in `LightSources.collect`.**
- **The fork's torches** (`fork/living/LightSpots`, `TorchProps`): they hang on the wall over the nearest floor cell
  under a wall, within 6 steps of where the floor picked them (the same every time), drawn as iron and wood
  (`custom/fork_torches.png`, `tools/art/torches/make_torches.py`) with Shattered's flames, or smoke once cold. Only in a
  room with no such wall does one stand on a pole. Torches of older saves stay where they were, on their wall if there is
  one above them, on a pole if not. Their gameplay is the same: what they light for stealth is around their cell.
- **Sunlight** (`SunBeams`, `SunPatch`): the fork's sunbeams and Shattered's
  gardens get slanted shafts that end in a pool of light, with dust drifting down them, in place of Shattered's upright lines
  (Jose: "look for hdri light and get ideas from it. Diagonal is the way"). From HDRI light: one sun, so every shaft leans the
  same way; warm and much stronger than what is around it, with a soft edge. At night gardens get the moon's light. It is drawn
  whatever the setting; Shattered's line for the gardens is redirected (`tools/fork/redirects.txt`). Healing and ghosts keep the
  upright lines: those are magic, not sun.
- **Sunlight in the room** (Jose, Jan 2: "it still has to take into account the walls, view and depth"): `SunPatch` works out
  one 96x96 picture per group of shafts. *Walls*: a pixel is lit only if a straight line from the shaft's foot gets there, and
  light dies out going up the wall it reaches, so none gets to the next room; no light lands on a chasm. Close
  to a wall it is weaker (Jose, Jan 2): 35% in the cell beside one, all of it from 2.5 cells away, light map included. *View*: only cells the hero sees, coming and
  going softly. *Depth*: a pixel `u` above the foot is light `u/2` up over the floor `u/2` further back. The light is drawn
  under items, creatures and the tops of walls, so whoever stands in front hides it, and who stands in it or behind it gets
  it on them (`SunBeams.lit`, a second copy of their picture in the light's colour). Things cast a shadow in the sun, away
  from it and as long as they are tall (with light and shadow on). A picture is made again only when something near it changes,
  at most 10 times a second, and only if the hero sees it. A hidden mimic gets the same as a chest.
- **Walls are lit from the front** (`LightField.facing`): the picture of a wall with floor below it is its front, so a light
  behind that wall, in the next room, doesn't light it.
- **Footprints** (`Footprints`): wet or muddy prints out of water, see [FOOTPRINTS.md](FOOTPRINTS.md).
- **Grass** (`Grass`): sways in the breeze and bends at each step, see [GRASS.md](GRASS.md).
- **Highlights**: light above 1 is tone mapped (`LightField.toneMap`): it keeps rising, more and more slowly, up to 1.6,
  so two torches side by side warm a wall without burning it white. This is what HDR lighting does in 3D games; a 2D
  game has no scene to capture an HDR image from, so bright light with tone mapping is the way to the same look.
- **Height** (round 3, Jan 1 2027, after Jose's "Both"): lights and things have a height, in cells. A thing's shadow
  reaches `height x distance / (light's height - height)` past it and fades out over half a cell, so a chest's shadow is
  short and a statue's long, and a thing as tall as the light casts its shadow to the light's reach. Wall torches hang at
  1.35, the hero's light at 0.9, fire at 0.5, lava and the halls' fire at 0.1; a creature is as tall as its picture.
- **Glow** (`Glows`, High only): a soft halo in the light's colour around flames, fire, lava, braziers and whatever
  burns, over the light map, as bloom does in 3D games; it flickers with the light. One for each 3x3 block, so a field of
  fire gets a few and not a sheet of them. Wall torches already carry Shattered's halo and get none more.
- **Big pools of fire**: the halls' burning water gives one light for each 3x3 block of it (`LightSources.poolCenter`),
  so a large pool keeps its look instead of adding up to a flat red.
- **Cost** (LightsTest, CI machine, the busiest halls floor: 104 lights, 30 things): a new floor 1.4 ms at 2 pixels a
  cell, 2.8 ms at 4; each change (a flicker, a creature moving) 0.35 ms and 0.6 ms. A mid-range phone is about ten
  times slower, so about 4 ms a change on Low, at most ten times a second. The picture sent to the graphics card is at
  most 256x256 on High.

## Water (`fork/graphics/Water`)

Jose, Jan 1 2027: "Not only the reflection but movement and effects". `GameScene` adds it in the terrain, over
Shattered's water and under its ripples (`ForkUi.water()`, one line). Shattered's floor tiles are see-through where the
water is, so all of it only shows on water. Off with the graphics setting.

- **Movement**: a second, faint layer of the floor's water drifts the other way from Shattered's, so the surface seems to
  move in two directions, as waves do.
- **Reflections**: the hero, creatures and items standing in water, or at its edge with water right below, are drawn
  again upside down under their feet, faded, tinted like the water and swaying (`Water.reflects`).
- **Splashes**: a creature stepping into water in sight, or an item falling in, throws up drops (Shattered already draws
  the ring of ripples).
- **Torchlight on the water**: where a light reaches the water, short streaks of its colour come and go on the surface,
  about four a second on a brightly lit cell, fewer where the light is dim (`Water.glintChance`), High only.
- The halls' "water" is fire: it gets the moving layer but no reflections or glints.

## Next

In the order proposed to Jose (Jan 1 2027):

1. **Footprints**: wet or muddy prints after walking out of water or mud, fading after a few steps (`Decals` group on the
   floor layer).
2. **Grass that moves**: tall grass cells drawn as their own sprites that bend away from whoever walks in, and spring back.
3. **Lights on spells**: magic bolts and explosions carry light for a moment.

## Pictures

`tools/bot/play.sh OUT mode=lights w=1280 h=720 scale=4 zoom=4` stands the hero near each region's lights (floors
`floors=3,7,12,17,22`) and takes the same picture with the setting Off and High (`shots/NNN-FLOOR-off.png`, `-on.png`). `props=1` puts a chest and a
sleeping rat beside the hero, to show their shadows; `fire=1` adds a fire two cells away; `water=1` stands the hero at
the edge of water, to show reflections and glints.
