# Hero looks and animation drawings

Made from Jose's reference pictures (Gemini, Dec 27), turned into the game's own pixel size and palette.
Run from `core/src/main/assets`, with `L=../../../../tools/art/looks`:

- `python3 $L/grumbler.py sprites/rogue.png custom/workshop/skin_grumbler.png`: the Rogue's frames and armor rows with a grey hood
  and two horns, blue fur, yellow eyes; with no armor, a grey hooded coat.
- `python3 $L/elf.py custom/rmx_elf.png OLD_SKIN custom/workshop/skin_elf.png`: the Elf's head with a red cap, white band and
  pom-pom, no beard; with no armor a green tunic, belt and cream trousers. OLD_SKIN is the costume before Dec 27
  (`git show f2ab10a07:core/src/main/assets/custom/workshop/skin_elf.png`), whose armor rows are kept.
- `python3 $L/splash.py $L/ref/grumbler-splash.jpg splashes/fork_skin_grumbler.png 96 0.39` and
  `python3 $L/splash.py $L/ref/elf-splash.jpg splashes/fork_skin_elf.png 96 0.36`: 960x540 pixel art, 4 texels a pixel
  (ForkUi.SPLASH_PIXEL), cut so the hero stands in the middle.
- `python3 $L/crescent.py $L/ref/guandao-crescent.jpg custom/fx/crescent.png`, `python3 $L/clock.py custom/fx/clock.png`,
  `python3 $L/lantern.py custom/fx/lantern.png`: the animation strips (square frames side by side) for fork/fx/ForkFx.Strip.
