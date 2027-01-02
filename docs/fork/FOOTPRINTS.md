# Footprints, and what realistic Minecraft shader packs teach a 2D game

Jose, Jan 1 2027: "small details like mud marks or water marks from your steps, that vanishes as you walk from
puddles". Jan 2: "One thing you could look at is how hyper realistic Minecraft mods are developed".

## Footprints (`fork/graphics/Footprints.java`)

- Whoever walks out of water (the hero, creatures, not what flies) leaves two small prints a step on the dry floor for
  the next 4 steps, each fainter than the one before. In the sewers and the caves the water is muddy, so they are mud.
  The halls' "water" is fire: no prints there.
- Each print dries away by itself. How fast, how dark and how shiny depends on the floor's **porosity**, the idea
  realistic Minecraft materials use (LabPBR: how much water a surface drinks; a porous one goes darker and duller when
  wet, a smooth one shines). Sewers 0.55, prison 0.3, caves 0.8, city 0.1.
- On High, a fresh wet print has a **sheen**: one bright pixel in the colour of the light that reaches it (a torch, the
  hero's own light), past walls only. Like real stone, the shine goes first (in the first 40% of its life) and the dark
  mark after.
- It is drawn with the sunlight (`ForkUi.sunlight`), under items and creatures: no Shattered file changes. An enemy that is
  invisible leaves none, or they would tell where it is. Off with the graphics setting.
  At most 96 prints on a floor; the oldest goes first.
- Checks: `FootprintsTest`. Pictures: `tools/bot/play.sh OUT mode=lights water=1 prints=1 floors=2,12`.

## What Minecraft shader packs do, and what carries over

Realistic packs (BSL, Complementary, Photon and others) add light, shadows, reflections, fog, bloom and ambient
occlusion, and read materials from resource packs in the LabPBR format: a normal map (with ambient occlusion and
height) and a specular map (smoothness, reflectance, porosity, glow) for every texture. The game itself stays blocks;
the look comes from these passes. For a top-down pixel game on phones (OpenGL ES 2):

| Technique | Here | Cost on phones |
|---|---|---|
| Coloured light per pixel, shadows from every light | Done (ray casting, rounds 1 to 3) | Tuned (phone tuning) |
| Porosity and wetness | Done for footprints; could spread to floors near water and to rain | Low |
| Glow (emissive) maps: eyes, runes, potions stay bright in the dark | Not yet: a glow mask drawn after the light map | Low |
| Ambient occlusion: soft dark where walls meet floor | Not yet: worked out once per floor into the light map | Low |
| Softer shadow edges farther from what casts them | Partly: the cones are soft; could widen with distance | Low |
| Waving plants | Queued: swaying grass | Low |
| Normal maps: bricks and stones catch torchlight by their bumps | Not yet: needs a shader and a normal picture per tileset (can be made from the pixel art) | Medium, the biggest step in looks |
| Volumetric light: dust and haze glowing in torch beams | Partly: the slanted sunlight; could add to torches and caves | Medium |
| Bloom | Partly: glows around flames; real bloom needs drawing to a texture first | Medium |
| Reflections of light in water | Partly: things and glints reflect; flames could too | Low |
| Depth of field, motion blur, temporal anti-aliasing, parallax | Not for this game: they need 3D depth or blur pixel art | - |
