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

package com.shatteredpixel.shatteredpixeldungeon.fork.elements;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Adds the fork's environmental objects to freshly generated floors:
 * explosive barrels in open spots, some with an oil slick around them.
 */
public class ForkLevelFeatures {

	/**
	 * Hook from Dungeon.newLevel, right after level.create().
	 */
	public static void decorate( Level level ){
		if (!ForkSettings.on(ForkSettings.Feature.ELEMENT_COMBOS)) return;
		if (!(level instanceof RegularLevel) || Dungeon.branch != 0 || Dungeon.depth < 2) return;

		int barrels = Random.chances(new float[]{3, 4, 2, 1}); //0-3, usually 1
		for (int i = 0; i < barrels; i++){
			int cell = openCell(level);
			if (cell == -1) break;

			ExplosiveBarrel barrel = new ExplosiveBarrel();
			barrel.pos = cell;
			level.mobs.add(barrel);

			if (Random.Int(2) == 0){
				spillOil(level, cell, Random.IntRange(3, 6));
			}
		}
	}

	//a cell in the middle of open floor, so a barrel never blocks a path
	private static int openCell( Level level ){
		for (int tries = 0; tries < 30; tries++){
			int cell = level.randomRespawnCell(null);
			if (cell == -1) continue;
			if (cell == level.entrance() || cell == level.exit()) continue;
			if (level.findMob(cell) != null || level.heaps.get(cell) != null || level.traps.get(cell) != null || level.plants.get(cell) != null) continue;
			if (level.map[cell] != Terrain.EMPTY && level.map[cell] != Terrain.EMPTY_DECO
					&& level.map[cell] != Terrain.GRASS) continue;

			boolean open = true;
			for (int n : PathFinder.NEIGHBOURS8){
				int c = cell + n;
				if (!level.passable[c] || level.solid[c] || level.map[c] == Terrain.DOOR
						|| level.findMob(c) != null || c == level.entrance() || c == level.exit()){
					open = false;
					break;
				}
			}
			if (open) return cell;
		}
		return -1;
	}

	private static void spillOil( Level level, int center, int amount ){
		int placed = 0;
		for (int tries = 0; tries < 20 && placed < amount; tries++){
			int c = center + PathFinder.NEIGHBOURS8[Random.Int(8)];
			if (Random.Int(3) == 0) c += PathFinder.NEIGHBOURS8[Random.Int(8)];
			if (!level.insideMap(c) || level.solid[c] || !level.passable[c]) continue;
			Blob.seed(c, 1, Oil.class, level);
			placed++;
		}
	}
}
