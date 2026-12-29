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
import com.shatteredpixel.shatteredpixeldungeon.fork.ForkSettings;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;

/**
 * The fork's own standard rooms for SPD's regions: nests in the caves (floors 11-14) and a keep in the dwarven
 * city (floors 16-19), at most one of them per floor. Hook from StandardRoom.createRoom; null keeps SPD's choice.
 */
public class UndergroundRooms {

	//about half the cave floors get a nest and half the city floors a keep, not every one of them
	private static final int NEST_ODDS = 14, KEEP_ODDS = 17; //asked of each standard room a floor makes, about a dozen

	//the floor that got one already: a floor's rooms are all made before the next floor's
	private static long madeOn = Long.MIN_VALUE;

	public static StandardRoom create(){
		if (!ForkSettings.on(ForkSettings.Feature.UNDERGROUND) || Dungeon.branch != 0) return null;
		int d = Dungeon.depth;
		boolean caves = d >= 11 && d <= 14, city = d >= 16 && d <= 19;
		if (!caves && !city) return null;
		long floor = Dungeon.seed * 31 + d;
		if (floor == madeOn) return null;
		if (Random.Int(caves ? NEST_ODDS : KEEP_ODDS) != 0) return null;
		madeOn = floor;
		return caves ? new NestRoom() : new CitadelRoom();
	}

	//Underground.decorate, once a floor is made: the next floor may have its own
	static void floorDone(){
		madeOn = Long.MIN_VALUE;
	}

	//every one of the ways reaches the given point inside the room, without crossing solid terrain
	static boolean reaches( Level level, Room room, Point from, ArrayList<Integer> ways ){
		int start = level.pointToCell(from);
		HashSet<Integer> seen = new HashSet<>();
		ArrayDeque<Integer> open = new ArrayDeque<>();
		seen.add(start);
		open.add(start);
		int w = level.width();
		while (!open.isEmpty()){
			int c = open.poll();
			for (int n : new int[]{-w, w, -1, 1}){
				int p = c + n;
				if (seen.contains(p) || !room.inside(level.cellToPoint(p))) continue;
				if ((Terrain.flags[level.map[p]] & Terrain.SOLID) != 0) continue;
				seen.add(p);
				open.add(p);
			}
		}
		return seen.containsAll(ways);
	}
}
