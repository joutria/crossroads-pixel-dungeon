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

import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature;

import java.util.EnumSet;

import static com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings.Feature.*;

/**
 * Ready-made sets of the fork's switches, so nobody has to go through all of them one by one.
 * A profile is only a way to set switches: the game itself never asks which one is in use.
 * The interface group is personal taste and privacy (the run log), so no profile touches it.
 *
 * A new switch is on in every profile but CLASSIC; if it is a rule to learn, makes the game
 * harder or helps the hero, add it to SIMPLE, RELAXED or HARD.
 */
public enum ForkProfile {

	//how the fork ships
	COMPLETE ( "complete" ),
	//heroes, items, allies and places, without the systems that ask to be learned
	SIMPLE   ( "simple",
			PRESSURE, DAY_NIGHT, STEALTH_LANTERN, LIGHT_SHADOW, FLOOR_WEATHER, ELEMENT_COMBOS,
			TERRAIN_TACTICS, WATER_SHOCK, FLOOR_EVENTS, BOSS_LEGACY, FACTIONS, OATHS,
			FAME, MASTERIES, GEAR_SETS, PARRY ),
	//without what makes enemies stronger or smarter, or wears the hero down
	RELAXED  ( "relaxed",
			REGION_STRENGTH, OVERLEVEL_MOBS, HAZARD_AI, SMART_FLEEING, TERRAIN_TACTICS, WATER_SHOCK,
			BEAST_CALL, FRIENDLY_FIRE, LOOT_BEARERS, ENEMY_VARIANTS, DARKEST_MOBS,
			PRESSURE, DAY_NIGHT, BOSS_LEGACY ),
	//without the fork's helping hands
	HARD     ( "hard",
			SLOW_HUNGER, START_GIFT, HEIRLOOM, FAME, ALLY_CARE, MERCENARIES, BEAST_BAIT ),
	//as close to Shattered as the switches go
	CLASSIC  ( "classic", EnumSet.allOf(Feature.class) );

	public final String key;
	private final EnumSet<Feature> off;

	ForkProfile( String key, Feature... off ){
		this( key, EnumSet.noneOf(Feature.class) );
		for (Feature f : off) this.off.add(f);
	}

	ForkProfile( String key, EnumSet<Feature> off ){
		this.key = key;
		this.off = off;
	}

	public static boolean touches( Feature f ){
		return f.group != ForkSettings.Group.INTERFACE;
	}

	public boolean on( Feature f ){
		return f.defaultOn && !off.contains(f);
	}

	//how many switches would be turned on, or off, by using this profile now
	public int changes( boolean toOn ){
		int n = 0;
		for (Feature f : Feature.values()){
			if (touches(f) && on(f) == toOn && ForkSettings.on(f) != toOn) n++;
		}
		return n;
	}

	public void use(){
		for (Feature f : Feature.values()){
			//each write goes to the phone's storage, so only the ones that change
			if (touches(f) && ForkSettings.on(f) != on(f)) ForkSettings.set( f, on(f) );
		}
	}

	//the profile that matches the switches as they are, null if they were set by hand
	public static ForkProfile current(){
		for (ForkProfile p : values()){
			if (p.changes(true) + p.changes(false) == 0) return p;
		}
		return null;
	}
}
