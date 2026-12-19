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

	public enum Feature {
		//enemies that avoid harmful fire and gas when pathing
		HAZARD_AI       ( "hazard_ai",      true ),
		//burning enemies run for water, gassed enemies run for clean air
		SMART_FLEEING   ( "smart_fleeing",  true ),
		//Blink, Flock, Teleportation and Avalanche wands can drop
		RESTORED_WANDS  ( "restored_wands", true ),
		//Lloyd's Beacon (same floor only) and Cape of Thorns join the artifact pool
		RESTORED_ARTIFACTS ( "restored_artifacts", true ),
		//ice, gas explosions, oil, steam and explosive barrels
		ELEMENT_COMBOS  ( "element_combos", true ),
		//per-enemy elemental weaknesses, and extra shock damage in water
		ELEMENT_WEAKNESS ( "element_weakness", true );

		public final String key;
		public final boolean defaultOn;

		Feature( String key, boolean defaultOn ){
			this.key = key;
			this.defaultOn = defaultOn;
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
