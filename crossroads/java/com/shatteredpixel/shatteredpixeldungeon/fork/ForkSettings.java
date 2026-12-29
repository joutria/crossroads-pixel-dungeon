/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Pixel dungeon fork additions
 * Copyright (C) 2026 fork contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.fork;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameSettings;

/**
 * On/off switches for every feature this fork adds on top of Shattered Pixel Dungeon.
 * Stored in the same preferences file as SPD's own settings, under keys prefixed with "fork_".
 * Each feature reads its switch through {@link #on(Feature)}, so turning one off restores
 * vanilla SPD behaviour for that feature.
 */
public class ForkSettings extends GameSettings {

	//features are grouped so the settings window stays short enough for phones
	//by what the player meets in the game, not by the mod it came from
	public enum Group {
		HEROES    ( "group_heroes" ),
		GEAR      ( "group_gear" ),
		MAGIC     ( "group_magic" ),
		ITEMS     ( "group_items" ),
		ALLIES    ( "group_allies" ),
		SURVIVAL  ( "group_survival" ),
		ENEMIES   ( "group_enemies" ),
		FLOORS    ( "group_floors" ),
		PATHS     ( "group_paths" ),
		NPCS      ( "group_npcs" ),
		INTERFACE ( "group_interface" );

		public final String key;
		Group( String key ){ this.key = key; }
	}

	public enum Feature {
		//enemies that avoid harmful fire and gas when pathing
		HAZARD_AI       ( "hazard_ai",      true, Group.ENEMIES ),
		//burning enemies run for water, gassed enemies run for clean air
		SMART_FLEEING   ( "smart_fleeing",  true, Group.ENEMIES ),
		//ice, gas explosions, oil, steam and explosive barrels
		ELEMENT_COMBOS  ( "element_combos", true, Group.SURVIVAL ),
		//per-enemy elemental weaknesses, and extra shock damage in water
		ELEMENT_WEAKNESS ( "element_weakness", true, Group.ENEMIES ),
		//clever enemies use terrain against the hero: shock water, light grass and oil, kick barrels
		TERRAIN_TACTICS ( "terrain_tactics", true, Group.ENEMIES ),
		//part of the above: enemies may charge up and electrify the water the hero stands in
		WATER_SHOCK     ( "water_shock",    true, Group.ENEMIES ),
		//cunning beasts call for help once per floor when badly hurt
		BEAST_CALL      ( "beast_call",     true, Group.ENEMIES ),
		//liquid flame is weaker near water, storms stronger on it, and water douses fire
		WATER_POTIONS   ( "water_potions",  true, Group.SURVIVAL ),

		//some glyphs shrug off the terrain that matches them, and allies share the hero's protection from it
		GLYPH_TERRAIN   ( "glyph_terrain",  true, Group.SURVIVAL ),

		//Blink, Flock, Teleportation and Avalanche wands can drop
		RESTORED_WANDS  ( "restored_wands", true, Group.MAGIC ),
		//Lloyd's Beacon (same floor only) and Cape of Thorns join the artifact pool
		RESTORED_ARTIFACTS ( "restored_artifacts", true, Group.MAGIC ),
		//Potion of Might and Scroll of Magical Infusion, in the fork's own list
		RESTORED_CONSUMABLES ( "restored_consumables", true, Group.ITEMS ),
		//Vorpal, Venomous, Dazzling, Eldritch and Stunning weapon enchantments
		OLD_ENCHANTMENTS ( "old_enchantments", true, Group.GEAR ),
		//rare relic drops from enemies, used to bless weapons and armor up to 3 times
		RELICS_BLESSING ( "relics_blessing", true, Group.GEAR ),

		//artifacts ported from Darkest Pixel Dungeon
		DARKEST_ARTIFACTS ( "darkest_artifacts", true, Group.MAGIC ),
		//a mild stress meter
		PRESSURE        ( "pressure",       true, Group.SURVIVAL ),
		//day, night and midnight change how far you see
		DAY_NIGHT       ( "day_night",      true, Group.SURVIVAL ),
		//Wand Guards and night-only Glow Worms
		DARKEST_MOBS    ( "darkest_mobs",   true, Group.ENEMIES ),

		//flooded, haunted and overgrown floors
		LEVEL_FEELINGS  ( "level_feelings", true, Group.FLOORS ),
		//terrain changes stealth; a lantern lights the way but gives you away
		STEALTH_LANTERN ( "stealth_lantern", true, Group.SURVIVAL ),
		//the old Well of Transmutation room
		TRANSMUTATION_WELL ( "transmutation_well", true, Group.FLOORS ),

		//the shared quest system: quest list in the journal, random NPC picks per run
		QUESTS          ( "quests",         true, Group.NPCS ),
		//Sister Ash blesses weapons and armor for relics
		NPC_ASH         ( "npc_ash",        true, Group.NPCS ),
		//the gnoll Hunter and his bounty contracts
		NPC_HUNTER      ( "npc_hunter",     true, Group.NPCS ),
		//a chained captive who fights for you once freed
		NPC_PRISONER    ( "npc_prisoner",   true, Group.NPCS ),
		//a lost adventurer to escort to the stairs
		NPC_ADVENTURER  ( "npc_adventurer", true, Group.NPCS ),
		//the wandering alchemist who sells the fork's restored consumables
		NPC_ALCHEMIST   ( "npc_alchemist",  true, Group.NPCS ),
		//the echo of your last dead hero asks to be avenged
		NPC_FALLEN_ECHO ( "npc_fallen_echo", true, Group.NPCS ),
		//the Chronicler and the Echoes of the past, with the old bosses
		NPC_CHRONICLER  ( "npc_chronicler", true, Group.NPCS ),
		//bestiary knowledge levels from kills
		BESTIARY_KNOWLEDGE ( "bestiary_knowledge", true, Group.ENEMIES ),
		//oath altars: keep an oath until the region boss for a perk
		OATHS           ( "oaths",          true, Group.NPCS ),
		//the Gambler: dice and mystery bags for gold (off unless you want it)
		NPC_GAMBLER     ( "npc_gambler",    false, Group.NPCS ),
		//the Cartographer sells maps of the floor
		NPC_CARTOGRAPHER ( "npc_cartographer", true, Group.NPCS ),
		//the Tamer gives you a pet that fights with you
		NPC_TAMER       ( "npc_tamer",      true, Group.ALLIES ),
		//the Bard plays songs that give short boosts
		NPC_BARD        ( "npc_bard",       true, Group.NPCS ),
		//the Relic Trader swaps relics for items
		NPC_RELIC_TRADER ( "npc_relic_trader", true, Group.NPCS ),

		//the Volcanic Rifts, an optional 2-floor zone off the caves
		ZONE_VOLCANIC   ( "zone_volcanic",  true, Group.PATHS ),
		//the Flooded Cisterns, off the sewers
		ZONE_CISTERNS   ( "zone_cisterns",  true, Group.PATHS ),
		//the Quarantine Ward, off the prison
		ZONE_QUARANTINE ( "zone_quarantine", true, Group.PATHS ),
		//a guarded control room that shuts a floor's gas vents for good
		GAS_CONTROL     ( "gas_control",    true, Group.FLOORS ),
		//the Cold Vaults, off the dwarven city
		ZONE_COLD       ( "zone_cold",      true, Group.PATHS ),
		//the Veil, off the demon halls
		ZONE_VEIL       ( "zone_veil",      true, Group.PATHS ),
		//the fork's new enemies on the normal path (salamanders, mud slugs, gargoyles...)
		ZONE_ENEMIES    ( "zone_enemies",   true, Group.ENEMIES ),
		//archer skeletons, slinger gnolls and other small variants with a ranged shot
		ENEMY_VARIANTS  ( "enemy_variants", true, Group.ENEMIES ),

		//the pet eats fish and changes shape for a while (or for good)
		PET_FISH        ( "pet_fish",       true, Group.ALLIES ),
		//fish in deep water with a fishing rod
		FISHING         ( "fishing",        true, Group.ITEMS ),
		//gems you set into weapons and armor
		GEMS            ( "gems",           true, Group.GEAR ),
		//when a hero dies, the next one finds an heirloom from them
		HEIRLOOM        ( "heirloom",       true, Group.HEROES ),
		UNIQUES         ( "uniques",        true, Group.GEAR ),
		//playable classes from other forks: Sorceress and Exile (Darkest PD), Necromancer and Elf (Remixed PD)
		FORK_CLASSES    ( "fork_classes",   true, Group.HEROES ),
		//twice the backpack slots, with penalties past the first 25
		BIG_BACKPACK    ( "big_backpack",   true, Group.ITEMS ),
		//a bag for relics, gems and other tokens that every hero starts with
		TOKEN_POUCH     ( "token_pouch",    true, Group.ITEMS ),

		//orders and stances for pets, summons and every other ally, with a command whistle
		ALLY_ORDERS     ( "ally_orders",    true, Group.ALLIES ),
		//allies near you heal while you rest
		ALLY_CARE       ( "ally_care",      true, Group.ALLIES ),
		//shackled prisoners you can free to fight beside you
		CAPTIVES        ( "captives",       true, Group.ALLIES ),
		//walking to a spot goes through allies (swapping places) instead of around them
		ALLY_SWAP       ( "ally_swap",      true, Group.ALLIES ),
		//allies gain experience and levels, can carry items, and wear gear that only drops while you have an ally
		ALLY_PROGRESS   ( "ally_progress",  true, Group.ALLIES ),

		//enemies you have outgrown (hero level well past theirs) get tougher
		OVERLEVEL_MOBS  ( "overlevel_mobs", true, Group.ENEMIES ),

		//enemies from floor 11 on are stronger, to match what the extra regions give the hero
		REGION_STRENGTH ( "region_strength", true, Group.ENEMIES ),
		//notes on every floor of the run, kept on the device, to balance the game with
		RUN_LOG         ( "run_log",        true, Group.INTERFACE ),

		//seven weapons from Renewed PD
		RENEWED_WEAPONS ( "renewed_weapons", true, Group.GEAR ),
		//culling, initializing and binding weapons; melding and charging armor
		RENEWED_ENCHANTS ( "renewed_enchants", true, Group.GEAR ),
		//melee weapons deal damage when thrown
		THROWN_MELEE    ( "thrown_melee",   true, Group.GEAR ),
		//five wands from Summoning PD
		SUMMONING_WANDS ( "summoning_wands", true, Group.MAGIC ),
		//fourteen more recipes for the alchemy pot
		ALCHEMY         ( "alchemy",        true, Group.ITEMS ),
		//web, shock, dizzy and demolition bombs
		MOD_BOMBS       ( "mod_bombs",      true, Group.ITEMS ),
		//fifteen staffs that call creatures, from Summoning PD
		SUMMON_STAFFS   ( "summon_staffs",  true, Group.MAGIC ),
		//Gnoll, Doctor, High Priest, Conjurer and Rat King, from Remixed, Summoning and RKPD2
		MOD_CLASSES     ( "mod_classes",    true, Group.HEROES ),
		//Knight, Scribe, Crawler and Chaser, from Renewed PD
		THIRD_SUBCLASSES ( "third_subclasses", true, Group.HEROES ),
		//helmet and shield slots, with eight helmets and five shields
		GEAR_SLOTS      ( "gear_slots",     true, Group.GEAR ),
		//each class has a special attack with a price and a recharge
		COMBAT_STYLES   ( "combat_styles",  true, Group.HEROES ),
		//bonuses for matching helmet, shield, armor and weapon
		GEAR_SETS       ( "gear_sets",      true, Group.GEAR ),
		//one of three class-themed items at the start of a run
		START_GIFT      ( "start_gift",     true, Group.HEROES ),
		//stairs behind the Amulet that go down forever, from Summoning PD
		ABYSS           ( "abyss",          true, Group.PATHS ),
		//fame ranks from bosses, champions, quests and floors
		FAME            ( "fame",           true, Group.HEROES ),
		//thirteen reusable spellbooks, from ARranged PD
		SPELL_BOOKS     ( "spell_books",    true, Group.MAGIC ),
		//the vine rope, from ARranged PD
		VINE_ROPE       ( "vine_rope",      true, Group.ITEMS ),
		//fifteen trinkets from ARranged PD and Magic Ling PD
		MOD_TRINKETS    ( "mod_trinkets",   true, Group.MAGIC ),
		//barricade, x-ray and weapon evolution spells, from ARranged PD
		MOD_SPELLS      ( "mod_spells",     true, Group.MAGIC ),
		//raising the shield to parry, and eight shields from Cursed PD
		PARRY           ( "parry",          true, Group.GEAR ),
		//six wands from Cursed PD
		CURSED_WANDS    ( "cursed_wands",   true, Group.MAGIC ),
		//Cup of Suffering, Garb of Retribution and Tome of Greed, from Cursed PD
		CURSED_ARTIFACTS ( "cursed_artifacts", true, Group.MAGIC ),
		//pendants that call a small dragon, from Cursed PD
		DRAGONS         ( "dragons",        true, Group.ALLIES ),
		//the temple of riddles, an optional path from ARranged PD
		TEMPLE          ( "temple",         true, Group.PATHS ),
		//four bosses from Magic Ling PD, behind their own portals
		RIVAL_BOSSES    ( "rival_bosses",   true, Group.PATHS ),
		//items that wink at famous games, each behind its own challenge
		NODS            ( "nods",           true, Group.ITEMS ),
		//what the holidays of the year leave in the dungeon, SPD's festive food included
		SEASONS         ( "seasons",        true, Group.ITEMS ),
		//the Christmas expedition, a run of its own, and the looks it unlocks
		WORKSHOP        ( "workshop",       true, Group.HEROES ),
		//the Lunar New Year expedition, a run of its own where new mechanics are tried, and the looks it unlocks
		LANTERN_NIGHT   ( "lantern_night",  true, Group.HEROES ),
		//hired fighters
		MERCENARIES     ( "mercenaries",    true, Group.ALLIES ),

		//throw raw or mystery meat and hungry beasts go for it
		BEAST_BAIT      ( "beast_bait",     true, Group.ENEMIES ),
		//clever enemies hold back gas, fire and blasts that would hit their own side
		FRIENDLY_FIRE   ( "friendly_fire",  true, Group.ENEMIES ),
		//humid, dry and foggy spells, announced a little before
		FLOOR_WEATHER   ( "floor_weather",  true, Group.SURVIVAL ),
		//floors look dug out of the rock: alcoves, waterfalls, pits and moss, nests in the caves and keeps in the city
		UNDERGROUND     ( "underground",    true, Group.FLOORS ),
		//migrations, plague nests and shop raids, at most one per region
		FLOOR_EVENTS    ( "floor_events",   true, Group.FLOORS ),
		//the twin altars swap the upgrades of two items, once per run
		TWIN_ALTARS     ( "twin_altars",    true, Group.FLOORS ),
		//a forge deep down takes the drawback out of a +3 trinket, for part of your max health
		TRINKET_FORGE   ( "trinket_forge",  true, Group.FLOORS ),
		//after each boss, pick one of two changes for the next region
		BOSS_LEGACY     ( "boss_legacy",    true, Group.FLOORS ),
		//one enemy per region uses a weapon, armor or wand it found
		LOOT_BEARERS    ( "loot_bearers",   true, Group.ENEMIES ),
		//torches you can put out and rays of daylight
		LIGHT_SHADOW    ( "light_shadow",   true, Group.SURVIVAL ),
		//three milestones for each family of weapons
		MASTERIES       ( "masteries",      true, Group.HEROES ),
		//the fork's own weapons join the loot
		FORK_WEAPONS    ( "fork_weapons",   true, Group.GEAR ),
		//floors with about 45% more room
		BIG_FLOORS      ( "big_floors",     true, Group.FLOORS ),
		//hunger comes 30% slower
		SLOW_HUNGER     ( "slow_hunger",    true, Group.SURVIVAL ),
		//the hero is seen off by their own before going in, once the tutorial is done
		FAREWELL        ( "farewell",       true, Group.NPCS ),
		//the pages of the old expedition's log in the new regions, and what the Cartographer makes of them
		EXPEDITION_PAGES ( "expedition_pages", true, Group.NPCS ),
		//another adventurer goes down with you
		RIVAL           ( "rival",          true, Group.NPCS ),
		//short scenes acted by the characters at key moments of the story
		CUTSCENES       ( "cutscenes",      true, Group.INTERFACE ),
		//each hero's own mission in three chapters, and the errands of those who see them off
		PERSONAL_MISSIONS ( "personal_missions", true, Group.HEROES ),
		//gnolls, dwarves and undead remember what you do
		FACTIONS        ( "factions",       true, Group.ENEMIES ),

		//a blue ring on the floor under allies
		ALLY_MARKS      ( "ally_marks",     true, Group.INTERFACE ),
		//a green ring on the floor under the characters you can talk to
		NPC_MARKS       ( "npc_marks",      true, Group.INTERFACE ),
		//the map of floors and paths, and travelling from it with teleport items
		ROUTE_MAP       ( "route_map",      true, Group.INTERFACE ),
		//level and experience of the items that grow with you, in their window and on their slot
		ITEM_GROWTH     ( "item_growth",    true, Group.INTERFACE ),
		//weapons and armor are compared with the ones you wear
		ITEM_COMPARE    ( "item_compare",   true, Group.INTERFACE ),
		//larger numbers on the health, pressure and experience bars
		BIG_NUMBERS     ( "big_numbers",    false, Group.INTERFACE ),
		//a speedrun clock on screen, and a board of the fastest wins (Jose, Dec 29 2026: it starts off)
		SPEEDRUN_TIMER  ( "speedrun_timer", false, Group.INTERFACE );

		public final String key;
		public final boolean defaultOn;
		public final Group group;

		Feature( String key, boolean defaultOn, Group group ){
			this.key = key;
			this.defaultOn = defaultOn;
			this.group = group;
		}
	}

	private static final String PREFIX = "fork_";

	private static final Boolean[] cache = new Boolean[Feature.values().length];

	public static boolean on( Feature f ){
		//asked many times per enemy and turn: read the phone's preferences once, not every time
		Boolean value = cache[f.ordinal()];
		if (value == null) cache[f.ordinal()] = value = getBoolean( PREFIX + f.key, f.defaultOn );
		return value;
	}

	public static void set( Feature f, boolean value ){
		cache[f.ordinal()] = value;
		put( PREFIX + f.key, value );
	}

	//after a backup is restored: read every switch from the preferences again
	public static void forget(){
		java.util.Arrays.fill( cache, null );
		com.shatteredpixel.shatteredpixeldungeon.fork.ui.InterfaceStyle.reload();
	}

	public static int count( Group g, boolean onlyOn ){
		int n = 0;
		for (Feature f : Feature.values()) if (f.group == g && (!onlyOn || on(f))) n++;
		return n;
	}

	//loot tables are fixed when a game starts (ForkLoot.applySettings), so these only matter to new games
	public static boolean newGamesOnly( Feature f ){
		return f == Feature.RESTORED_WANDS || f == Feature.RESTORED_ARTIFACTS || f == Feature.DARKEST_ARTIFACTS
				|| f == Feature.CURSED_WANDS || f == Feature.CURSED_ARTIFACTS;
	}

	//every feature back to how the fork ships; the dev menu switch is left alone
	public static void reset(){
		for (Feature f : Feature.values()) set( f, f.defaultOn );
	}

	//Until v1.10.4 every published APK was a debug build. Whoever played one of those keeps what it had (dev menu,
	// every hero unlocked) after updating to the release builds; games installed later start without it.
	private static final String TESTER = PREFIX + "tester";

	//call once at launch, before the welcome screen stores the version for the first time
	public static void keepTester(){
		if (!contains( TESTER )) put( TESTER, SPDSettings.version() != 0 );
		DeviceCompat.tester = getBoolean( TESTER, false );
	}

	//the in-game dev menu: on by default in debug (INDEV) builds and for testers, off for everybody else
	private static final String DEV_MENU = PREFIX + "dev_menu";

	public static boolean devMenu(){
		return getBoolean( DEV_MENU, DeviceCompat.isDebug() );
	}

	public static void devMenu( boolean value ){
		put( DEV_MENU, value );
	}

}
