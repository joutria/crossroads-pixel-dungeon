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

package com.shatteredpixel.shatteredpixeldungeon.fork.underground;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.ForkRegions;
import com.shatteredpixel.shatteredpixeldungeon.fork.regions.Region;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Makes the edges of a new floor look dug out of the rock rather than built: here and there a room's wall gets an
 * alcove with a boulder, a statue or a pit, a thin waterfall pours from the rock into a pool, and moss or rubble
 * runs along the foot of the walls. The middle of the floor, its corridors and its layout stay as they were.
 *
 * Only SPD's own terrain is used, so every region's tile sheet already has the art. Nothing here can block a way:
 * an alcove is only cut into rock that was already solid and stays closed on three sides, and pools, moss and
 * rubble only change open floor into other open floor. Special, quest, entrance and exit rooms and the cells
 * next to doors and stairs are left alone. It is done once, when a floor is made, so a floor saved before stays
 * as it was. Switch: UNDERGROUND (Floors).
 */
public class Underground {

	//which set of decorations a floor gets: SPD's regions, and the fork's new ones by their own look
	public enum Look {
		//         falls  pits  alcoves moss rubble
		SEWERS   ( 1, 2,  0, 1,  0, 0,  3, 5,  0, 0 ),
		PRISON   ( 0, 1,  0, 1,  0, 1,  2, 3,  0, 0 ),
		CAVES    ( 1, 2,  1, 2,  3, 5,  2, 3,  4, 6 ),
		CITY     ( 0, 1,  0, 1,  2, 4,  0, 1,  0, 0 ),
		HALLS    ( 0, 0,  1, 3,  1, 2,  0, 0,  0, 0 ),
		SPIDERS  ( 0, 1,  1, 1,  0, 1,  2, 3,  1, 2 ),
		EARTH    ( 1, 2,  1, 2,  3, 5,  1, 2,  4, 6 ),
		ICE      ( 0, 0,  1, 2,  1, 3,  0, 0,  0, 0 ),
		NECRO    ( 0, 0,  1, 2,  1, 2,  1, 2,  0, 0 ),
		GUTS     ( 0, 0,  1, 2,  1, 2,  0, 0,  0, 0 );

		final int fallsMin, fallsMax, pitsMin, pitsMax, alcovesMin, alcovesMax, mossMin, mossMax, rubbleMin, rubbleMax;

		Look( int fallsMin, int fallsMax, int pitsMin, int pitsMax, int alcovesMin, int alcovesMax,
				int mossMin, int mossMax, int rubbleMin, int rubbleMax ){
			this.fallsMin = fallsMin;
			this.fallsMax = fallsMax;
			this.pitsMin = pitsMin;
			this.pitsMax = pitsMax;
			this.alcovesMin = alcovesMin;
			this.alcovesMax = alcovesMax;
			this.mossMin = mossMin;
			this.mossMax = mossMax;
			this.rubbleMin = rubbleMin;
			this.rubbleMax = rubbleMax;
		}

		//what stands in a rock alcove: boulders in the caves, statues and broken columns in the city, skull pillars below
		int[] alcoveTerrains(){
			switch (this){
				case CAVES: case EARTH: return new int[]{ Terrain.REGION_DECO, Terrain.REGION_DECO_ALT };
				case CITY:  case ICE:   return new int[]{ Terrain.STATUE, Terrain.REGION_DECO };
				case PRISON:            return new int[]{ Terrain.STATUE };
				case HALLS: case NECRO: case GUTS: return new int[]{ Terrain.REGION_DECO };
				default:                return new int[0];
			}
		}
	}

	//the look of the floor being made, null where nothing is added
	public static Look look( Level level ){
		if (!(level instanceof RegularLevel)) return null;
		if (ForkRegions.inRegion()){
			if (ForkRegions.bossFloor()) return null;
			Region r = ForkRegions.current();
			if (r == null) return null;
			switch (r){
				case SPIDERS: return Look.SPIDERS;
				case EARTH:   return Look.EARTH;
				case ICE:     return Look.ICE;
				case NECRO:   return Look.NECRO;
				default:      return Look.GUTS;
			}
		}
		int d = Dungeon.depth;
		if (Dungeon.branch != 0 || d < 1 || d > 24 || Dungeon.bossLevel(d)) return null;
		if (d < 5)  return Look.SEWERS;
		if (d < 10) return Look.PRISON;
		if (d < 15) return Look.CAVES;
		if (d < 20) return Look.CITY;
		return Look.HALLS;
	}

	//no pits on the floor just before a boss: falling should not skip the way into a boss's floor
	private static boolean pitsAllowed(){
		if (ForkRegions.inRegion()) return ForkRegions.floorOf(Dungeon.depth) < 4;
		return !Dungeon.bossLevel(Dungeon.depth + 1);
	}

	/** Hook from ForkFloor.decorate, right after a floor is made. */
	public static void decorate( Level level ){
		UndergroundRooms.floorDone();
		if (!ForkSettings.on(ForkSettings.Feature.UNDERGROUND)) return;
		Look look = look(level);
		if (look == null) return;
		RegularLevel l = (RegularLevel) level;

		int falls = Random.IntRange(look.fallsMin, look.fallsMax);
		for (int i = 0; i < falls; i++) waterfall(l, look);

		if (pitsAllowed()){
			int pits = Random.IntRange(look.pitsMin, look.pitsMax);
			for (int i = 0; i < pits; i++) alcove(l, Terrain.CHASM);
		}

		int[] kinds = look.alcoveTerrains();
		if (kinds.length > 0){
			int alcoves = Random.IntRange(look.alcovesMin, look.alcovesMax);
			for (int i = 0; i < alcoves; i++) alcove(l, kinds[Random.Int(kinds.length)]);
		}

		int moss = Random.IntRange(look.mossMin, look.mossMax);
		for (int i = 0; i < moss; i++) footOfWall(l, Terrain.GRASS, 2, 4);

		int rubble = Random.IntRange(look.rubbleMin, look.rubbleMax);
		for (int i = 0; i < rubble; i++) footOfWall(l, Terrain.EMPTY_DECO, 1, 2);
	}

	private static final int TRIES = 300;

	//a pit, boulder or statue cut into a room's wall, with rock behind it and on both sides
	private static boolean alcove( RegularLevel level, int terrain ){
		int w = level.width();
		for (int t = 0; t < TRIES; t++){
			int c = Random.Int(level.length());
			if (!plainWall(level, c)) continue;
			int[] dirs = {-w, w, -1, 1};
			int d = dirs[Random.Int(4)];
			int side = (d == -w || d == w) ? 1 : w;
			if (!edge(level, c, d, side)) continue;
			Level.set(c, terrain, level);
			return true;
		}
		return false;
	}

	//c is wall, the floor on side d of it is open, and behind it (the other way) there are two rows of rock
	private static boolean edge( RegularLevel level, int c, int d, int side ){
		int o = c + d, b = c - d;
		if (!inside(level, o + side) || !inside(level, o - side) || !inside(level, b - d + side) || !inside(level, b - d - side)) return false;
		if (!plainFloor(level, o) || !plainFloor(level, o + side) || !plainFloor(level, o - side)) return false;
		if (!rock(level, c + side) || !rock(level, c - side)) return false;
		for (int k = -1; k <= 1; k++){
			if (!rock(level, b + k*side) || !rock(level, b - d + k*side)) return false;
		}
		return quietRoom(level, o) && awayFromWays(level, c) && awayFromWays(level, o);
	}

	//a thin waterfall from the wall's face into a pool of a few cells
	private static boolean waterfall( RegularLevel level, Look look ){
		int w = level.width();
		for (int t = 0; t < TRIES; t++){
			int c = Random.Int(level.length());
			if (!plainWall(level, c)) continue;
			int o = c + w;
			//only a wall seen from the south shows its face, which is where the water runs down
			if (!inside(level, o + w + 1) || !inside(level, c - w - 1)) continue;
			if (!rock(level, c - 1) || !rock(level, c + 1)) continue;
			if (!plainFloor(level, o) || !free(level, o)) continue;
			if (!quietRoom(level, o) || !awayFromWays(level, c) || !awayFromWays(level, o)) continue;

			Level.set(o, Terrain.WATER, level);
			int[] around = {o - 1, o + 1, o + w, o + w - 1, o + w + 1};
			int extra = Random.IntRange(2, 4);
			for (int n = 0; n < around.length && extra > 0; n++){
				int p = around[Random.Int(around.length)];
				if (level.map[p] != Terrain.WATER && plainFloor(level, p) && free(level, p) && awayFromWays(level, p)){
					Level.set(p, Terrain.WATER, level);
					extra--;
				}
			}
			//in the sewers the water comes out of a drain, the pipes of SPD's own tiles
			if (look == Look.SEWERS) Level.set(c, Terrain.WALL_DECO, level);
			Blob.seed(c, 1, Waterfall.class, level);
			return true;
		}
		return false;
	}

	//moss or rubble along the foot of a wall, a few cells long
	private static boolean footOfWall( RegularLevel level, int terrain, int minLen, int maxLen ){
		int w = level.width();
		for (int t = 0; t < TRIES; t++){
			int c = Random.Int(level.length());
			if (level.map[c] != Terrain.EMPTY || !free(level, c) || !quietRoom(level, c)) continue;
			int wallDir = 0;
			for (int d : new int[]{-w, w, -1, 1}){
				if (inside(level, c + d) && rock(level, c + d)) { wallDir = d; break; }
			}
			if (wallDir == 0) continue;
			int step = (wallDir == -w || wallDir == w) ? 1 : w;
			if (Random.Int(2) == 0) step = -step;
			int len = Random.IntRange(minLen, maxLen);
			int placed = 0;
			for (int p = c; placed < len; p += step){
				if (!inside(level, p) || level.map[p] != Terrain.EMPTY || !free(level, p)
						|| !rock(level, p + wallDir) || level.room(p) != level.room(c)) break;
				Level.set(p, terrain, level);
				placed++;
			}
			if (placed > 0) return true;
		}
		return false;
	}

	private static boolean inside( Level level, int cell ){
		return cell >= 0 && cell < level.length() && level.insideMap(cell);
	}

	private static boolean plainWall( Level level, int c ){
		return inside(level, c) && level.map[c] == Terrain.WALL && !underCustomTiles(level, c);
	}

	private static boolean rock( Level level, int c ){
		return level.map[c] == Terrain.WALL || level.map[c] == Terrain.WALL_DECO;
	}

	private static boolean plainFloor( Level level, int c ){
		int t = level.map[c];
		return (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.GRASS || t == Terrain.WATER)
				&& !underCustomTiles(level, c);
	}

	//nothing stands or lies there
	private static boolean free( Level level, int c ){
		return level.heaps.get(c) == null && level.plants.get(c) == null && level.traps.get(c) == null
				&& level.findMob(c) == null && !hasBlob(level, c);
	}

	private static boolean hasBlob( Level level, int c ){
		for (Blob b : level.blobs.values()){
			if (b.cur != null && b.cur[c] > 0) return true;
		}
		return false;
	}

	//an ordinary room or corridor: not a shop, vault, quest or secret room, and not where the stairs are
	private static boolean quietRoom( RegularLevel level, int c ){
		Room r = level.room(c);
		if (r == null || r.isEntrance() || r.isExit()) return false;
		if (r instanceof ConnectionRoom) return r.getClass().getName().contains(".rooms.connection.");
		if (!(r instanceof StandardRoom)) return false;
		String name = r.getClass().getName();
		return name.contains(".rooms.standard.") || name.contains(".fork.underground.");
	}

	//no doors, stairs or other ways within a step
	private static boolean awayFromWays( Level level, int c ){
		for (int n : PathFinder.NEIGHBOURS9){
			int p = c + n;
			if (p < 0 || p >= level.length()) return false;
			int t = level.map[p];
			if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR || t == Terrain.CRYSTAL_DOOR || t == Terrain.HERO_LKD_DR
					|| t == Terrain.SECRET_DOOR || t == Terrain.ENTRANCE || t == Terrain.ENTRANCE_SP || t == Terrain.EXIT
					|| t == Terrain.UNLOCKED_EXIT || t == Terrain.LOCKED_EXIT || t == Terrain.WELL || t == Terrain.ALCHEMY) return false;
			Point pt = level.cellToPoint(p);
			for (LevelTransition tr : level.transitions){
				if (tr.inside(pt)) return false;
			}
		}
		return true;
	}

	private static boolean underCustomTiles( Level level, int c ){
		int x = c % level.width(), y = c / level.width();
		ArrayList<CustomTilemap> all = new ArrayList<>();
		if (level.customTiles != null) all.addAll(level.customTiles);
		if (level.customWalls != null) all.addAll(level.customWalls);
		for (CustomTilemap m : all){
			if (x >= m.tileX && x < m.tileX + m.tileW && y >= m.tileY && y < m.tileY + m.tileH) return true;
		}
		return false;
	}
}
