# Hero looks and animation drawings

The sprites follow Jose's reference pictures (Dec 27), drawn in the game's own pixel size and palette.
Run from `core/src/main/assets`, with `L=../../../../tools/art/looks`:

- `python3 $L/grumbler.py sprites/rogue.png custom/workshop/skin_grumbler.png`: the Rogue's frames and armor rows with a grey hood
  and two horns, blue fur, yellow eyes; with no armor, a grey hooded coat.
- `python3 $L/elf.py custom/rmx_elf.png OLD_SKIN custom/workshop/skin_elf.png`: the Elf's head with a red cap, white band and
  pom-pom, no beard; with no armor a green tunic, belt and cream trousers. OLD_SKIN is the costume before Dec 27
  (`git show f2ab10a07:core/src/main/assets/custom/workshop/skin_elf.png`), whose armor rows are kept.
- From the repository root: `python3 tools/art/looks/portraits.py` makes the looks' 24x32 portraits
  (custom/workshop/skin_portraits.png) from the heroes' own victory portraits, and
  `python3 tools/art/looks/places.py core/src/main/assets/splashes` draws their hero-select places
  (fork_skin_grumbler.png: a snowed-in crypt; fork_skin_elf.png: a toy workshop) the same way as tools/art/hero-places.
- `python3 $L/crescent.py $L/ref/guandao-crescent.jpg custom/fx/crescent.png`, `python3 $L/clock.py custom/fx/clock.png`,
  `python3 $L/lantern.py custom/fx/lantern.png`: the animation strips (square frames side by side) for fork/fx/ForkFx.Strip.
