# The lore bible of Crossroads Pixel Dungeon

What is true in the game's story, and how to add to it without breaking it. Read this before writing any
dialogue, page, scene or ending. If a new text contradicts this file, either the text changes or this file does,
in the same pull request.

Shattered Pixel Dungeon's own story (the sewer guard, the prison warden, the caves explorer, the city warlock,
the dwarf king's pages, Yog-Dzewa) is canon here too and is never rewritten. Ours sits around it.

## The premise in four lines

1. The Amulet of Yendor lies at the bottom, next to the heart of Yog-Dzewa, and keeps it alive.
2. Through the Amulet, Yog calls people from the city in their dreams, promising each one what they lack most.
3. Everyone who follows the dream down ends up as part of Yog's body. That is how Yog, who could not enter the
   world whole, comes in piece by piece.
4. The Amulet grants wishes the way it granted Rodney's: literally, and with nobody free afterwards.
   Carrying it to the surface, away from Yog, ends the dreams.

## Timeline

| When | What happened | Where it is told |
|---|---|---|
| Long ago | Someone older than the dwarves fills the ruins with ice and leaves a guardian at the gate, so that nothing comes up | `fork.regions.forkregions.intro_ice` |
| Long ago | The **Elder**, one of those older than the dwarves, is torn apart. Its hand and its eyes wander the dungeon; the rest of its body is what the frozen ruins hold, and what the Ice Guardian keeps in | `eldereyes.whole`, this file |
| Over a century ago | Rodney takes the dwarven throne with the Amulet's help and throws the Old King into a nameless pit. The Old King asks not to die until he wins it back, and becomes the Lich | `intro_necro`, `rumors.boss_lich` |
| Over a century ago | Dwarves who keep their will flee the new King through the ice; many are still frozen there, facing the way out. Some sealed themselves in vaults in the keeps of the city, with what they could carry (v2.3.2) | `intro_ice`, `expedition.text_ice_1` |
| Three generations ago | The city's mapping expedition: master surveyor **Bram Ren**, draughtswoman **Ilsa Marn**, guide **Nell** (a guard). Nell turns back in the silk tunnels, Bram at the ice; Ilsa goes on alone and is never crossed out of Sister Ash's temple book | `fork.lore.expedition.*` |
| Years ago | Guards use the tunnels between sewers and prison to skip the gate, until they stop coming back | `intro_spiders` |
| Recently | The city orders every animal killed for fear of the plague (the Tamer leaves). Sister Ash's faithful, the Hunter's tribe and the alchemist's tribe follow the dream down | NPC `intro`/`desc` keys |
| Now | The hero goes down, for their own wish (see the 15 dreams in `fork.story.amuletvoice.voice*_<hero>`) | |

Dates stay vague on purpose ("years ago", "three generations"). Never give a year.

## Places

The way down: SPD's five regions, with ours between them. Each of ours has an intro (`fork.regions.forkregions.intro_<id>`),
a boss, and three pages of the surveyor's log (`fork.lore.expedition.*`, v2.5).

| Region id | Name | Its truth | Boss |
|---|---|---|---|
| spiders | Spider nest | Guards' secret tunnels, sewn shut by spiders fed by the dark energy | Spider Queen |
| earth | Living rock | Rock that is alive; the dwarves learned golems from it and never dug it | Primal Golem |
| ice | Frozen ruins | Older than the dwarves; built to keep something in | Ice Guardian |
| necro | Royal tombs | The dwarf kings, and the Old King's nameless pit | Lich |
| guts | Inside Yog | Where every dreamer ends up | Yog's heart |

The five alternate paths (Cisterns, Ward, Volcanic Rifts, Cold, Veil) each have one person waiting and one quest.

## People

Status means what is true at the start of a run. A person's arc may change it during the run, never between runs.

| Who | Key | Wants | Secret or arc | Never |
|---|---|---|---|---|
| Sister Ash | `sisterash` | Her faithful back | Must put them to rest one by one; Aldo is the last. From v2.3 she also lays to rest the owners of the relics you give her, instead of blessing with them | Leaves before Aldo is at rest |
| The Hunter | `hunter` | To know what the voice does to beasts | His brother is the last beast he marks | Goes below floor of his last contract |
| Wandering alchemist | `wanderingalchemist` | A brew to make her tribe remember their names | Same tribe as the Hunter | Gives up |
| Tamer | `tamer` | A place where her animals are safe | Fled the city's cull | Trusts the voice (animals aren't fooled by it) |
| Cartographer | `cartographer` | To finish her great-grandfather's maps | Bram Ren's great-granddaughter; learns from Ilsa's last page that a finished map is a door, and leaves the bottom of hers blank | Finishes the bottom of a map, once she has read every page |
| Relic trader | `relictrader` | To pay off his debts | Knows whose relics they were and would rather not; once owned Ilsa's compass | Reads the names |
| Bard | `bard` | To stay away from the nobleman who hated his song | Sings of those you helped | Sings of someone you didn't help |
| The Chronicler | `chronicler` | To keep the book of the missing | Erases names in pencil when someone comes back | |
| Prisoner | `prisoner` | Freedom | Chained for stealing a loaf of bread. Leaves his broken shackle behind when freed (v2.3.1) | |
| Lost adventurer | `adventurer` | The stairs | Came for riches, goes home with none | |
| Your rival | `rival` | To beat you | Thinks it is a race | |
| A dwarf of the exodus | `dwarfvault$exile` (v2.3.2) | Not to run again | Fled Rodney through the ice a century ago and slept in the frost of a keep's vault; doesn't know how long it has been. Walks with the hero three floors, then goes their own way | Goes back up, or forgives the King |
| Bram Ren | (pages only) | Half the maps and his life | Turned back at the ice; asked Ilsa twice; never slept well again | Appears alive |
| Ilsa Marn | (pages only) | A finished map | Followed the voice to the bottom and became part of Yog; her last page warns against finishing the map. Her compass (`ilsacompass`, v2.3) reached the Relic trader; the Cartographer sells nothing to whoever carries it, but still reads the log's pages: they are her family's | Is rescued (her story is a warning, not a quest) |
| Nell | (pages only) | Her pay | Turned back on day 6 after dreaming of her mother's house | |
| Rodney | (SPD) | Everything, and got it | The dwarf King the hero defeats; the example of a granted wish | |
| Hollow soul | `hollowrose$hollowsoul` (v2.2.2) | Nothing it can name | The dried rose's ghost (the sad ghost, whose love stayed on the surface) and the abyss warrior, forced into one by the hero with the hollow rose. Keeps scraps: a flower, the cold below, someone waiting above. Fights out of habit, forgets one order in three | Says a whole sentence, remembers a name, is split apart again |

Names already used: Aldo, Varo, Sela, Rodney, Bram Ren, Ilsa Marn, Nell, Lin. Check `git grep -w <Name> -- core/src/main/assets/messages`
before naming anyone new, in both languages.

### Apart from the descent

Santa's workshop and Lantern Night (`docs/fork/LANTERN.md`) are runs of their own, not part of the way down: nothing in
them touches the Amulet's story, and none of the dungeon's people appear in them. Lantern Night happens in the city's
old quarter on the last night of the year (the city is still never named).

| Who | Key | Wants | Secret or arc | Never |
|---|---|---|---|---|
| Lin | `lantern.lanternprops$lin` | The street lit before midnight | The last lantern maker of the street; her family's table is laid and every chair is empty | Leaves the street |
| Nian | `lantern.nian` | The last night to go on for ever | The beast of the old story: fears noise, fire and red | Dies (it runs back into the old year) |
| The twelve animals | `lantern.lanternprops$cagedspirit` | To hand the year on | The old year's animal can't leave until it hands its lantern to the new one | Walk with anyone after another takes its place |

## Rules of the world

- The voice never lies about what it offers. It lies about what it costs.
- Animals are not fooled by the voice; beasts driven mad by it still are not happy.
- Nobody comes back from the bottom. People can only be stopped before it, or helped to rest.
- The city is never named, and nobody from the surface has seen the bottom and returned.
- Souls forced together lose themselves. A fusion of souls (the hollow rose) is a cost, never a gift: stronger, and no one.
- Rewards follow the story, never the other way round: the Cartographer maps the floor because the page matters to her.
- Everyone knows the Amulet when they see it in the hero's pack, and nobody wants it: each person says so in their own
  voice (`fork.story.amulettalk.<id>`, `fork/story/AmuletTalk`). A new person who can be met on the way up gets a line
  there too.
- Shattered's own people (the ghost, the wand maker, the troll blacksmith...) can get new lines, but never by editing
  Shattered's files: the text goes in `messages/custom/` (which Shattered never changes) and the code in `fork/`, reached
  from at most one hook line. Their own talk stays Shattered's, so new Shattered versions merge cleanly. Jose, Dec 28:
  "This should be the approach for shattered related content."

## Items that join

Some items belong together in the story, and carrying them together links them. A link always costs something,
and the cost comes from the story, never from balance alone: "the voice never lies about what it offers. It lies
about what it costs." Each row is one link; its texts are under the keys named.

| Items | What the link means | Its cost | Version, keys |
|---|---|---|---|
| Hand of Midas, Shield of Midas, Gold-Plated Statue, Cracked Coin | One merchant's wish to have more, split in four. Together the gold flows between them, and with all four every death leaves gold | The wish is granted literally, as the Amulet granted Rodney's: food you pick up turns to gold | v2.3, `midasset.*` |
| Hand of the Elder, Eyes of the Elder | The Elder, one of those older than the dwarves, whole again: the hand points where the eyes stare | The Elder wants the rest of its body back, from under the ice, and sometimes stares on its own, at friend or foe | v2.3, `eldereyes.whole`, `acts_alone` |
| Ilsa Marn's compass, the Magical Compass | The compass that led Ilsa to the bottom. Its needle finds pages and hidden doors, and with the trinket always the exit | A finished map is a door: every floor explored whole raises Pressure, and Bram Ren's great-granddaughter sells nothing to its bearer (she still reads the log's pages, v2.5) | v2.3, `ilsacompass.*`, `cartographer.ilsa_compass`, `relictrader.compass_sold` |
| A relic, Sister Ash | A relic was carried by someone the dream took. Given to her instead of spent on a blessing, it lets its owner rest | You give up the blessing. In exchange: fame, a little more health (up to 25 a run) and a verse from the Bard | v2.3, `sisterash.opt_rest`, `rested_*`, `bard.verse_rested` |
| Cloak of Shadows, Cloak of Sheep | A wolf in sheep's clothing: hidden, you leave the sheep behind and your hunters take it for you | Animals are not fooled (a rule of the world): beasts come straight for you | v2.3.1, `cloakofsheep.wolf*`, `beasts` |
| Cup of Suffering, Chalice of Blood | The blood the cup gathered is offered to the chalice in place of yours | Blood offered to the dark never comes back as a gift: the chalice never comes off again, and the cup fills only from your own wounds | v2.3.1, `cupofsuffering.*pour*`, `bound` |
| The prisoner's broken shackle, Ethereal Chains | He was chained for stealing a loaf of bread; the chain that held him now frees others: friends and captives are pulled free of roots and webs | The shackle remembers being a prison: the chains no longer drag you anywhere | v2.3.1, `brokenshackle.*` |
| Timekeeper's Hourglass, day and night | The hourglass already bends time; here it turns the dungeon's sky to dawn or dusk. The sudden dawn burns the undead and wakes the sleepers | Time passes for your stomach | v2.3.1, `daynight.turn*` |
| Unstable Spellbook, the spellbooks (fire, frost, thunder...) | The book that can't keep its own pages steals others: each spellbook fed to it becomes a spell it can cast instead of a scroll | The spellbook is used up, and the mind rests longer after a stolen spell | v2.3.2, `borrowedspells.*` |
| Suspicious Key, the dwarf keeps of v2.2 | The key opens nothing you know: the vaults sealed with frost by the dwarves who fled Rodney through the ice. Inside, one of that exodus wakes | Help them (an ally for three floors, then the vault's treasure) or loot the vault and leave them in the frost | v2.3.2, `dwarfvault.*`, `q_dwarf_exile` |
| Talisman of Foresight, Crystal Ball | The voice reaches dreamers through sight: together they show what waits by the stairs down | What you look at looks back: Pressure rises and the Amulet's next line comes sooner (one floor sooner every two glimpses, up to five) | v2.3.2, `crystalball.glimpse*`, `AmuletVoice.nearer` |

## Voice and style

- Short, plain sentences. One feeling per line. No exclamation marks except from cheerful people (the Tamer, the trader).
- People speak like themselves: the Hunter growls ("Grr.") and uses few words; Sister Ash is gentle and formal;
  the trader jokes to avoid the truth.
- Sadness is shown, not named: "he says the smoke got in his eyes", not "he is sad".
- Spanish is the first language of the game. Write both, and read the Spanish aloud. Use `«»` for quotes in
  Spanish and `""` in English, `_text_` for highlights.
- Ilsa's pages in the guts region are in lower case, on purpose, until her last page.

## Keys and ids

- Every person, place and page has one lower-case id that never changes once it is in `master`
  (saves and preferences store ids, not names or positions).
- Texts live under the class that says them: `fork.<package>.<class>.<key>`. Story keys use these endings:
  `intro`, `hello_<n>`, `quest_start_<n>`, `quest_done_<n>` (NPCs); `rumors.boss_<boss>`, `rumors.friend_<speaker>`,
  `rumors.log_<speaker>` (rumors); `amuletvoice.back_<who>` and `below_<who>` (endings);
  `expedition.title_<page>` and `text_<page>` (pages).
- A key built while playing (`"log_read_" + page`) needs a line in `TextsTest.textsOfLists`, or the checks can't see it.
- New texts go at the end of `custom.properties` and `custom_es.properties`, under a `######` heading that names the
  version and this file.

## Adding to the lore: checklist

1. Write the new piece here first: a line in the timeline, a row in People, or a page id.
2. Check it against the rules of the world and the "Never" column.
3. Write the texts in Spanish and English.
4. If someone reacts to it (rumors, the Bard, an ending), add the reaction in the same pull request, or a line in
   "Loose ends" below.
5. Run `./gradlew -p tools/checks test` (same keys in both languages, dynamic keys listed).
6. Patch notes and README guide, as [PATCH_NOTES.md](PATCH_NOTES.md) and [GUIDE.md](GUIDE.md) say.

## Loose ends (ideas that fit, not yet written)

- The Chronicler's book could list the expedition, with Ilsa's name never erased.
- An echo of Ilsa in the guts region, drawing, who does not answer.
- A badge for reading the whole log (needs a line in the Heart constellation).
- The Bard, the Gambler and the Recruiter have no rumors yet.
- What the Ice Guardian keeps in is the rest of the Elder (v2.3). Still untold: the guardian's own side, and whether the Elder's body could be met.
