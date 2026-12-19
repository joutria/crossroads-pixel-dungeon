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
	public enum Group {
		AI_ELEMENTS ( "group_ai" ),
		ITEMS       ( "group_items" ),
		DARKEST     ( "group_darkest" ),
		WORLD       ( "group_world" );

		public final String key;
		Group( String key ){ this.key = key; }
	}

	public enum Feature {
		//enemies that avoid harmful fire and gas when pathing
		HAZARD_AI       ( "hazard_ai",      true, Group.AI_ELEMENTS ),
		//burning enemies run for water, gassed enemies run for clean air
		SMART_FLEEING   ( "smart_fleeing",  true, Group.AI_ELEMENTS ),
		//ice, gas explosions, oil, steam and explosive barrels
		ELEMENT_COMBOS  ( "element_combos", true, Group.AI_ELEMENTS ),
		//per-enemy elemental weaknesses, and extra shock damage in water
		ELEMENT_WEAKNESS ( "element_weakness", true, Group.AI_ELEMENTS ),
		//clever enemies use terrain against the hero: shock water, light grass and oil, kick barrels
		TERRAIN_TACTICS ( "terrain_tactics", true, Group.AI_ELEMENTS ),
		//liquid flame is weaker near water, storms stronger on it, and water douses fire
		WATER_POTIONS   ( "water_potions",  true, Group.AI_ELEMENTS ),

		//Blink, Flock, Teleportation and Avalanche wands can drop
		RESTORED_WANDS  ( "restored_wands", true, Group.ITEMS ),
		//Lloyd's Beacon (same floor only) and Cape of Thorns join the artifact pool
		RESTORED_ARTIFACTS ( "restored_artifacts", true, Group.ITEMS ),
		//Potion of Might and Scroll of Magical Infusion, in the fork's own list
		RESTORED_CONSUMABLES ( "restored_consumables", true, Group.ITEMS ),
		//Vorpal, Venomous, Dazzling, Eldritch and Stunning weapon enchantments
		OLD_ENCHANTMENTS ( "old_enchantments", true, Group.ITEMS ),
		//rare relic drops from enemies, used to bless weapons and armor up to 3 times
		RELICS_BLESSING ( "relics_blessing", true, Group.ITEMS ),

		//artifacts ported from Darkest Pixel Dungeon
		DARKEST_ARTIFACTS ( "darkest_artifacts", true, Group.DARKEST ),
		//a mild stress meter
		PRESSURE        ( "pressure",       true, Group.DARKEST ),
		//day, night and midnight change how far you see
		DAY_NIGHT       ( "day_night",      true, Group.DARKEST ),
		//Wand Guards and night-only Glow Worms
		DARKEST_MOBS    ( "darkest_mobs",   true, Group.DARKEST ),

		//flooded, haunted and overgrown floors
		LEVEL_FEELINGS  ( "level_feelings", true, Group.WORLD ),
		//terrain changes stealth; a lantern lights the way but gives you away
		STEALTH_LANTERN ( "stealth_lantern", true, Group.WORLD ),
		//the old Well of Transmutation room
		TRANSMUTATION_WELL ( "transmutation_well", true, Group.WORLD );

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

	public static boolean on( Feature f ){
		return getBoolean( PREFIX + f.key, f.defaultOn );
	}

	public static void set( Feature f, boolean value ){
		put( PREFIX + f.key, value );
	}

	//the in-game dev menu: on by default in debug (INDEV) builds, off in release builds
	private static final String DEV_MENU = PREFIX + "dev_menu";

	public static boolean devMenu(){
		return getBoolean( DEV_MENU, DeviceCompat.isDebug() );
	}

	public static void devMenu( boolean value ){
		put( DEV_MENU, value );
	}

}
