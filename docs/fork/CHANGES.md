# Changes from Shattered Pixel Dungeon

Base: SPD v4.0.4

## Infrastructure
- GitHub Actions workflow that builds a debug APK on every push (`.github/workflows/build-apk.yml`).
- PC test build (`.github/workflows/build-desktop.yml`): self-contained Windows and Linux apps on every push.
  `-Pindev` in `desktop/build.gradle` makes an INDEV desktop build like the debug APK (title
  "Shattered Pixel Dungeon INDEV", so a separate save folder; debug update/news services).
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

## Testing tools
- **Dev menu** (`fork/dev/`): a "Dev menu" button in the in-game menu. Spawn any item (read from SPD's own
  loot tables, so new SPD items appear automatically) or enemy (optionally forced cunning), place gases,
  elements, water, grass and explosive barrels, kill all enemies, god mode, heal, levels, strength, gold,
  upgrade/identify items, reveal the map, teleport and jump to any floor. On by default in debug builds and
  off in release builds; the "Dev menu" checkbox in the title-screen fork window overrides that.
  Hooks: `windows/WndGame.java` (button) and `actors/hero/Hero.java` (god mode). Spanish texts in
  `messages/custom/custom_es.properties`.
