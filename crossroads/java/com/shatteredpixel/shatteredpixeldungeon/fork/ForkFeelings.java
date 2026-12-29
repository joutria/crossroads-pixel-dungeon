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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * YAPD-style floor feelings on top of SPD's own: Flooded, Haunted and Overgrown.
 * The feeling of a floor comes from the run's seed, so nothing has to be saved.
 * Only floors without an SPD feeling can get one.
 */
public class ForkFeelings {

	public enum Feeling { NONE, FLOODED, HAUNTED, OVERGROWN }

	public static Feeling of( int depth, Level level ){
		if (!ForkSettings.on(ForkSettings.Feature.LEVEL_FEELINGS)) return Feeling.NONE;
		if (level == null || level.feeling != Level.Feeling.NONE || depth < 2 || Dungeon.branch != 0) return Feeling.NONE;
		if (depth == 5 || depth == 10 || depth == 15 || depth == 20 || depth >= 25) return Feeling.NONE;
		Random.pushGenerator(Dungeon.seedForDepth(depth, 0) + 0xF0F0L);
		int roll = Random.Int(12);
		Random.popGenerator();
		switch (roll){
			case 0: return Feeling.FLOODED;
			case 1: return Feeling.HAUNTED;
			case 2: return Feeling.OVERGROWN;
			default: return Feeling.NONE;
		}
	}

	//applied once, right after the floor is generated
	public static void apply( Level level ){
		Feeling f = of(Dungeon.depth, level);
		switch (f){
			case FLOODED:
				spread(level, Terrain.WATER, 0.35f);
				break;
			case OVERGROWN:
				spread(level, Terrain.HIGH_GRASS, 0.30f);
				spread(level, Terrain.GRASS, 0.25f);
				for (int i = 0; i < 2; i++){
					ForkFloor.dropSomewhere(level, Generator.random(Generator.Category.SEED));
				}
				break;
			case HAUNTED:
				for (int i = 0; i < 3; i++){
					int cell = level.randomRespawnCell(null);
					if (cell == -1 || level.findMob(cell) != null) continue;
					Wraith w = new Wraith();
					w.adjustStats(Dungeon.depth);
					w.pos = cell;
					level.mobs.add(w);
				}
				ForkFloor.dropSomewhere(level, Generator.random());
				break;
			default:
		}
	}

	//turns a share of the plain floor into the given terrain, in clumps
	private static void spread( Level level, int terrain, float share ){
		int seeds = Math.max(3, (int)(level.length() * share / 40));
		for (int s = 0; s < seeds; s++){
			int cell = level.randomRespawnCell(null);
			if (cell == -1 || level.findMob(cell) != null) continue;
			for (int i = 0; i < 12; i++){
				if (isPlain(level, cell) && cell != level.entrance() && cell != level.exit()){
					Level.set(cell, terrain, level);
				}
				int next = cell + PathFinder.NEIGHBOURS4[Random.Int(4)];
				if (level.insideMap(next)) cell = next;
			}
		}
	}

	private static boolean isPlain( Level level, int cell ){
		int t = level.map[cell];
		return (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS)
				&& level.heaps.get(cell) == null && level.traps.get(cell) == null;
	}

	//hook from the first visit to a floor: announce the fork feeling like SPD does its own
	public static void announce(){
		Feeling f = of(Dungeon.depth, Dungeon.level);
		if (f != Feeling.NONE){
			GLog.w( Messages.get(ForkFeelings.class, f.name().toLowerCase()) );
		}
	}
}
