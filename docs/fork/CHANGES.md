# Changes from Shattered Pixel Dungeon

Base: SPD v4.0.4

## Infrastructure
- GitHub Actions workflow that builds a debug APK on every push (`.github/workflows/build-apk.yml`).
- `tools/sync-upstream.sh` and `docs/fork/UPDATING.md` for merging new SPD releases.

## Gameplay
Every feature can be switched off from the button in the top-left corner of the title screen
(`fork/ForkSettings.java`). Fork code lives in `core/.../shatteredpixeldungeon/fork/`; SPD files only get
one-line hooks marked `//fork:`.

- **Enemies avoid hazards**: clever enemies (casters, thieves, golems, DMs, elementals, bosses, champions,
  allies) and ~20% "cunning" regular enemies won't path through harmful fire, gas, frost or electricity.
- **Smart fleeing**: those enemies run for water when burning and step out of harmful gas.
- **Restored wands**: Blink, Flock, Teleportation and Avalanche (removed in SPD 0.3.0).
- **Restored artifacts**: Lloyd's Beacon (same floor only, blocked in boss arenas) and Cape of Thorns.
- **Element combos**: toxic gas explodes in fire, oil slicks burn, fire by water makes steam,
  frozen water becomes slippery ice, explosive barrels on floors 2+.
- **Element weaknesses**: some enemies take +50% from fire, frost or shock; anything in water takes +50% shock.
