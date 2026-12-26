# When an update is a patch, a minor or a major version

Our versions are `vMAJOR.MINOR.PATCH` (`v2.1`, `v2.0.1`). How to write the notes is in [PATCH_NOTES.md](PATCH_NOTES.md);
this file says which number a change takes and how changes are grouped into updates.

**Jose's rule for content (2026-12-23) comes before anything here:** new content is held back until three updates are ready,
and the three go out together as one minor version. Fixes don't wait.

## Priority

When two things are ready at once, the higher one ships first and never waits for the lower one:

1. **Security**: a leaked secret, a key or password in the repository, an unsafe permission, a way for others to
   write to our services, a malicious dependency, or SPD shipping a security fix.
2. **Saves and crashes**: anything that loses a run, a save or progress, or closes the game.
3. **SPD releases** (merged as their own update, see below).
4. **Other fixes and balance.**
5. **New content.**

## Security fixes: a patch of their own, at once

- A security fix is always its **own patch version**, released as soon as it is merged and the checks pass, the same day
  if possible. It is never held back for a content update, and a content branch waits for it, not the other way round.
- It goes alone: nothing else is added to that version beyond what is already in `master` and tested.
- Its patch note says what players need to do (usually nothing, or "update"), with `ICON WARNING`. It doesn't explain how
  to exploit the problem.
- If the fix needs players to do something (reinstall, a new signing key), the note says so in its first sentence, and the
  README's download section is updated in the same pull request.
- The weekly security check feeds this lane: whatever it finds is fixed before any other work.

## Patch: `v2.1` -> `v2.1.1`

A change to something that already exists, which a player of the last version would understand without being told
about a new system.

- Bug fixes, crash fixes, text corrections, translations.
- Balance: numbers, prices, floors, drop chances.
- Small additions to what already exists: one more rumor line, a verse for the Bard, a new page text replacing an old one,
  an extra option in an NPC's talk that uses what is already there.
- An SPD patch release (`v4.0.4` -> `v4.0.5`) with nothing of ours.
- No new switch in "New content", no new journal tab, no new region, zone, hero, NPC or quest, and nothing an older
  version of the game can't load.

Patches ship when they are ready. One pull request is one version, as PATCH_NOTES.md says; several small fixes merged the
same day can share one version if their pull requests are combined first.

## Minor: `v2.1` -> `v2.2`

New content, or anything that changes how a part of the game works.

- A new system, switch, NPC, quest, region, zone, hero, item group, lore arc (a set of pages, a new person's story) or ending
  variant.
- A change to the interface that players have to find again (a renamed journal tab, a new menu).
- An SPD minor release (`v4.0.x` -> `v4.1.0`), always as its **own** minor version ("Shattered v4.1"), never in the same
  version as our own content, so that when something breaks we know which side it came from.
- New save data is allowed, as long as runs from the previous version still load (`tools/update-test`).

Each of the three updates of a minor version tells one story or serves one goal ("The lost log", "Option profiles").
An update is ready when:

1. it works with every profile, including Classic (switched off) and Complete;
2. the checks pass (`./gradlew -p tools/checks test`) and a run from the previous version loads;
3. Spanish and English texts are complete, and the lore bible ([LORE.md](LORE.md)) is updated;
4. someone has played it once on a phone, from the first floor of its region to the end of the feature;
5. the README guide and the patch notes say what is new.

Fixes found in the meantime go out as patches of the current version.

## Major: `v2` -> `v3`

Only Jose decides it (it also needs a new tab in `ChangesScene` and `ForkChanges`). It is worth proposing when the update
changes the spine of the game:

- the way down itself (number of floors, where the regions go, the Abyss), or the main story (a new act, like the Amulet's
  voice was for v2);
- an SPD major release (`v4` -> `v5`);
- anything that can't keep older saves, or needs players to reinstall.

A major version is a set of minor versions planned together. It is announced in the patch notes of the minor before it.

## Quick table

| Change | Version |
|---|---|
| Leaked key, unsafe workflow permission, exploit in the run log | patch, at once, alone |
| Crash when loading a run | patch, next |
| SPD v4.0.5 | patch (on its own) |
| A wrong text, a price, a drop chance | patch |
| A new rumor line or Bard verse about existing content | patch |
| The surveyor's log (new pages, switch, journal tab renamed) | minor |
| SPD v4.1.0 | minor (on its own) |
| A new NPC with a quest | minor |
| A new region or a new ending | minor, or major if it changes the way down |
| SPD v5, or saves that can't load | major (Jose decides) |

## Numbers that never go back

The build number and `appVersionCode` only go up. A version name that reached `master` is never reused or edited; if two
pull requests take the same number, the second takes the next one.
