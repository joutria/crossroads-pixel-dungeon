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

package com.shatteredpixel.shatteredpixeldungeon.fork.abyss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.AltStairsTile;
import com.shatteredpixel.shatteredpixeldungeon.levels.LastLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;

/**
 * The infinite Abyss, from Summoning PD: stairs behind the Amulet that go down forever. It is a branch of its own whose
 * depth simply keeps counting from the Amulet's floor; every enemy gets stronger with it (see mult).
 */
public class Abyss {

	public static final int BRANCH = 20;
	private static final int TOP = 26; //the Amulet's floor

	public static final float PER_FLOOR = 0.04f;

	public static boolean on(){
		return ForkSettings.on(ForkSettings.Feature.ABYSS);
	}

	public static boolean is( int branch ){
		return branch == BRANCH;
	}

	public static boolean in(){
		return Dungeon.branch == BRANCH;
	}

	//1 for its first floor
	public static int floor( int depth ){
		return depth - TOP;
	}

	public static int floor(){
		return floor(Dungeon.depth);
	}

	//every fifth floor has a guardian by the stairs, and the floor after it a shop
	public static boolean guarded( int depth ){
		return floor(depth) % 5 == 0;
	}

	public static boolean shop( int depth ){
		return floor(depth) % 5 == 1;
	}

	//tile sheets and room lists end with the Halls
	public static int visualDepth(){
		return 21 + (floor() - 1) % 4;
	}

	//AscensionChallenge.statModifier: health, damage, armor, accuracy and evasion of every enemy down here
	public static float mult( Char ch ){
		if (!in() || !(ch instanceof Mob) || ch.alignment != Char.Alignment.ENEMY) return 1f;
		return 1f + PER_FLOOR * (floor() - 1);
	}

	//LevelTransition: the first floor's stairs up lead back to the Amulet
	public static void remap( LevelTransition t ){
		if (in() && t.type == LevelTransition.Type.REGULAR_ENTRANCE && floor() == 1){
			t.destDepth = TOP;
			t.destBranch = 0;
			t.destType = LevelTransition.Type.BRANCH_EXIT;
		}
	}

	//ForkWorld.retrofit, on new floors and on saved ones: the stairs behind the Amulet
	public static void openStairs( Level level ){
		if (!(level instanceof LastLevel) || Dungeon.branch != 0 || !on()) return;
		int cell = LastLevel.AMULET_POS - 2*level.width();
		boolean there = false;
		for (LevelTransition t : level.transitions) if (t.destBranch == BRANCH) there = true;
		if (!there){
			Level.set(cell, Terrain.EXIT, level);
			level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.BRANCH_EXIT,
					TOP + 1, BRANCH, LevelTransition.Type.REGULAR_ENTRANCE));
		}
		for (CustomTilemap c : level.customTiles) if (c instanceof AltStairsTile) return;
		AltStairsTile.add(level, AltStairsTile.ABYSS_ROW, cell);
	}
}
