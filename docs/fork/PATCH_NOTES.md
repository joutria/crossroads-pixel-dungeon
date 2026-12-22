# Patch notes shown in the game

The main menu's **Changes** screen opens on the **Crossroads** tab: a short summary of the whole game, then
our patch notes by day. Shattered Pixel Dungeon's own notes stay in the `v4`, `v3`... tabs next to it.

**Every pull request that changes something the player can notice adds its line** to
`core/src/main/assets/custom/patch_notes.txt`. No code is needed.

1. Look for today's date at the top (`== 2026-12-21`). If it isn't there, add it above the others.
2. Add one line under it, with five parts separated by ` | `:

   ```
   ICON SKULL | Título | Texto en español. | Title | Text in English.
   ```

Rules:
- The icon is `ICON <name in ui/Icons.java>` or `ITEM <name in sprites/ItemSpriteSheet.java>`.
- `\n` starts a new line and `_text_` highlights. Don't use `|` inside the texts.
- Write for players: what changes for them, not how it was done. One to three sentences.
- Mention it if the change also applies to runs already in progress.
- Several small fixes go together in one line with `ICON WARNING`.
- Spanish is shown to players using the game in Spanish, English to everyone else.
- A line with missing parts is skipped, so check that yours shows up in the game.

If the change adds a whole new system, also update the summary at the top of the tab: `add(...)` in
`fork/ForkChanges.java` and its `fork.forkchanges.*` texts in `messages/custom/custom.properties` and
`custom_es.properties`.

The **News** button is separate: it lists the published builds from GitHub Releases, using the first line of
each merge commit. Write pull request titles so a player can understand them.
