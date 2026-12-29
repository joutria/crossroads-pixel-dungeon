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
import com.shatteredpixel.shatteredpixeldungeon.fork.mobs.WandGuard;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Places the fork's own enemies when a floor is generated (Wand Guards).
 * Glow Worms are not placed here: they crawl out at night (see DayNight).
 */
public class ForkMobsSpawner {

	public static void populate( Level level ){
		if (!ForkSettings.on(ForkSettings.Feature.DARKEST_MOBS)) return;
		if (Dungeon.depth < 3 || Dungeon.bossLevel()) return;

		if (Random.Int(4) == 0){
			int cell = guardCell(level);
			if (cell != -1){
				WandGuard g = new WandGuard();
				g.setup(Dungeon.depth, Random.Int(4));
				g.pos = cell;
				level.mobs.add(g);
			}
		}
	}

	//a floor cell next to a wall, away from the entrance, so the guard stands watch over a room
	private static int guardCell( Level level ){
		for (int tries = 0; tries < 40; tries++){
			int cell = level.randomRespawnCell(null);
			if (cell == -1 || level.findMob(cell) != null) continue;
			if (level.map[cell] != Terrain.EMPTY && level.map[cell] != Terrain.EMPTY_DECO) continue;
			if (level.distance(cell, level.entrance()) < 8) continue;
			boolean byWall = false, blocksDoor = false;
			for (int n : PathFinder.NEIGHBOURS4){
				if (level.map[cell+n] == Terrain.WALL || level.map[cell+n] == Terrain.WALL_DECO) byWall = true;
				if (level.map[cell+n] == Terrain.DOOR || level.map[cell+n] == Terrain.OPEN_DOOR) blocksDoor = true;
			}
			if (byWall && !blocksDoor && com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement.leavesWayOpen(level, cell)) return cell;
		}
		return -1;
	}
}
