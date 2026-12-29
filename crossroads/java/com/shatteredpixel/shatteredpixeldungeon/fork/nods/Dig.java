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

package com.shatteredpixel.shatteredpixeldungeon.fork.nods;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.fork.quests.Placement;
import com.shatteredpixel.shatteredpixeldungeon.fork.zones.GasControl;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A square room dug into solid rock, seen from its door: u runs along the door's wall and v away from it, both
 * from 0 to n-1. Whatever is laid out with at(u, v) comes out right whichever side the door is on.
 */
public class Dig {

	final Level level;
	final int n, door;
	private final int left, top, side;

	private Dig( Level level, int n, int[] dug ){
		this.level = level;
		this.n = n;
		left = dug[0] + 1;
		top = dug[1] + 1;
		door = dug[2];
		int x = door % level.width(), y = door / level.width();
		side = y < top ? 0 : y >= top + n ? 1 : x < left ? 2 : 3;
	}

	//null if no part of the floor has enough rock left
	static Dig room( Level level, int n ){
		int[] dug = GasControl.dig(level, n + 2);
		return dug == null ? null : new Dig(level, n, dug);
	}

	int at( int u, int v ){
		switch (side){
			case 0:  return cell(u, v);
			case 1:  return cell(u, n - 1 - v);
			case 2:  return cell(v, u);
			default: return cell(n - 1 - v, u);
		}
	}

	private int cell( int x, int y ){
		return left + x + (top + y) * level.width();
	}

	//where the door is along its wall
	int doorU(){
		return side < 2 ? door % level.width() - left : door / level.width() - top;
	}

	int middle(){
		return cell(n/2, n/2);
	}

	//left, top, right and bottom of the floor inside, for those who stay in their room
	int[] bounds(){
		return new int[]{ left, top, left + n - 1, top + n - 1 };
	}

	static boolean inside( int[] bounds, int cell ){
		if (bounds == null || bounds.length < 4) return false;
		int x = cell % Dungeon.level.width(), y = cell / Dungeon.level.width();
		return x >= bounds[0] && y >= bounds[1] && x <= bounds[2] && y <= bounds[3];
	}

	//plain walls whose face can be seen: rock with floor the hero can walk to right below it, away from the stairs
	//and from each other. Fewer than asked for if there aren't enough
	public static ArrayList<Integer> faces( Level level, int count ){
		boolean[] rock = GasControl.rock(level), reach = Placement.reachable(level);
		int w = level.width();
		ArrayList<Integer> good = new ArrayList<>();
		for (int c = w; c < level.length() - w; c++){
			if (!rock[c] || !level.insideMap(c) || level.findMob(c) != null) continue;
			if (!GasControl.opensTo(level, reach, c + w) || level.distance(c, level.entrance()) < 4) continue;
			good.add(c);
		}
		Random.shuffle(good);
		ArrayList<Integer> picked = new ArrayList<>();
		for (int c : good){
			boolean far = true;
			for (int p : picked) far &= level.distance(c, p) >= 6;
			if (far) picked.add(c);
			if (picked.size() == count) break;
		}
		return picked;
	}

}
