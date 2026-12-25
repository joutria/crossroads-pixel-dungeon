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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * A round cave with a nest in the middle: a bowl of bones and litter ringed by tall straw, moss on the ground and
 * a few mossy boulders against the rock. Only in the caves (floors 11-14), see UndergroundRooms.
 * The straw can be walked through and burns; every door always reaches the nest.
 */
public class NestRoom extends StandardRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{2, 1, 0};
	}

	@Override
	public int minWidth() { return Math.max(7, sizeCat.minDim); }

	@Override
	public int minHeight() { return Math.max(7, sizeCat.minDim); }

	@Override
	public void paint( Level level ) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fillEllipse(level, this, 1, Terrain.EMPTY);

		Point center = center();
		ArrayList<Integer> ways = new ArrayList<>();
		for (Door door : connected.values()){
			door.set(Door.Type.REGULAR);
			Point in = pointInside(door, 1);
			Painter.drawLine(level, in, center, Terrain.EMPTY);
			ways.add(level.pointToCell(in));
		}

		float cx = (left + right) / 2f, cy = (top + bottom) / 2f;
		for (int y = top + 1; y < bottom; y++){
			for (int x = left + 1; x < right; x++){
				int cell = level.pointToCell(new Point(x, y));
				if (level.map[cell] != Terrain.EMPTY) continue;
				float d = (float) Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy));
				if (d < 1.3f) {
					level.map[cell] = Terrain.EMPTY_DECO; //bones and litter in the bowl
				} else if (d < 2.6f) {
					level.map[cell] = Random.Int(4) == 0 ? Terrain.GRASS : Terrain.HIGH_GRASS; //the straw rim
				} else if (Random.Int(8) == 0) {
					level.map[cell] = Random.Int(2) == 0 ? Terrain.GRASS : Terrain.EMPTY_DECO;
				}
			}
		}

		//mossy boulders against the rock, only where every door still reaches the nest
		int boulders = Random.IntRange(1, 3);
		for (int t = 0; t < 40 && boulders > 0; t++){
			Point p = random(1);
			int cell = level.pointToCell(p);
			if (level.map[cell] != Terrain.EMPTY || ways.contains(cell)) continue;
			int w = level.width();
			boolean byRock = level.map[cell - 1] == Terrain.WALL || level.map[cell + 1] == Terrain.WALL
					|| level.map[cell - w] == Terrain.WALL || level.map[cell + w] == Terrain.WALL;
			if (!byRock) continue;
			level.map[cell] = Random.Int(2) == 0 ? Terrain.REGION_DECO : Terrain.REGION_DECO_ALT;
			if (UndergroundRooms.reaches(level, this, center, ways)) boulders--;
			else level.map[cell] = Terrain.EMPTY;
		}
	}

	//the straw and the bones are not floor that a trap or a puddle should go on
	@Override
	public boolean canPlaceTrap( Point p ) {
		return super.canPlaceTrap(p) && !nearCenter(p);
	}

	@Override
	public boolean canPlaceWater( Point p ) {
		return super.canPlaceWater(p) && !nearCenter(p);
	}

	private boolean nearCenter( Point p ){
		float cx = (left + right) / 2f, cy = (top + bottom) / 2f;
		return (p.x - cx) * (p.x - cx) + (p.y - cy) * (p.y - cy) < 2.6f * 2.6f;
	}
}
