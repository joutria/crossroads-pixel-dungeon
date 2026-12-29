# Patch notes shown in the game

The main menu's **Changes** screen is laid out like Shattered Pixel Dungeon's: one block per version, newest
first, with its small updates, new content, changes and bug fixes. Its tabs are `v2`, `v1` and `v0` (our versions),
**Summary** (what the whole game adds) and **Shattered** (SPD's own notes, untouched).

**Every pull request that changes something the player can notice gets a version and adds its line** to
`core/src/main/assets/custom/patch_notes.txt`. No code is needed. Phones only download a build whose version is new, so a
change without one waits for the next version.

## Which version

Our numbers are ours alone: they have nothing to do with SPD's (`v4.0.4`).
Which number a change takes, the priority of security fixes and how to group content into updates:
[RELEASES.md](RELEASES.md).

- **New content** (a system, heroes, zones, a group of items): next middle number, `v1.8.1` -> `v1.9`. Add a
  block at the top of the file:

  ```
  = v1.9 | 2026-12-23 | Nombre corto | Short name
  == new
  ICON SKULL | Título | Texto en español. | Title | Text in English.
  == changes
  ...
  == fixes
  ...
  ```

- **Fixes, tweaks and additions to what is already there:** next last number, `v1.8.1` -> `v1.8.2`. Add a
  section right under the `= v1.8` line, above the other small updates:

  ```
  == v1.8.2
  ICON WARNING | Título | Texto en español. | Title | Text in English.
  ```

- The first number changes only when Jose says so. That also needs a new tab in `ChangesScene` and `ForkChanges`.
- One pull request is one version. If another one merges first and takes your number, take the next one.
- Never add lines to a version that is already in `master`.

The first version in the file is the current one: the main menu, the in-game menu and the name of the GitHub
Release (`Beta v1.8.1, build 270`; "Beta" because the final version is Google Play's) read it from there. The build number and the `build-N` tag stay as they are,
because the updater compares them.

## Rules

- Keep version names under about 25 letters, so that they fit in one line. Leave out empty sections.
- The icon is `ICON <name in ui/Icons.java>` or `ITEM <name in fork/ForkItemSprites.java or sprites/ItemSpriteSheet.java>`.
- `\n` starts a new line and `_text_` highlights. Don't use `|` inside the texts.
- Write for players: what changes for them, not how it was done. One to three sentences.
- Mention it if the change also applies to runs already in progress.
- Several small fixes go together in one line with `ICON WARNING`.
- Spanish is shown to players using the game in Spanish, English to everyone else.
- A line with missing parts is skipped, so check that yours shows up in the game.

If the change adds a whole new system, also update the Summary tab: `add(...)` in
`fork/ForkChanges.java` and its `fork.forkchanges.*` texts in `messages/custom/custom.properties` and
`custom_es.properties`.

The **News** button is separate: it lists the published versions from GitHub Releases, using the first line of
each merge commit. Write pull request titles so a player can understand them.
