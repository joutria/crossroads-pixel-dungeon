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

import com.shatteredpixel.shatteredpixeldungeon.fork.quests.DwarfVault;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;

/**
 * A small dwarven keep: a yard along the room's walls, a moat, and a walled keep with a gate in the middle of
 * each side, lamps beside the gates and statues in the corners of its hall. Only in the dwarven city
 * (floors 16-19), see UndergroundRooms. The yard joins every door, and each gate has a bridge over the moat.
 */
public class CitadelRoom extends StandardRoom {

	@Override
	public float[] sizeCatProbs() {
		return new float[]{0, 2, 1};
	}

	@Override
	public int minWidth() { return Math.max(11, sizeCat.minDim); }

	@Override
	public int minHeight() { return Math.max(11, sizeCat.minDim); }

	//odd sizes only, so every gate sits in the middle of its wall
	@Override
	public Rect resize( int w, int h ) {
		super.resize(w, h);
		if (width() % 2 == 0) right--;
		if (height() % 2 == 0) bottom--;
		return this;
	}

	@Override
	public void paint( Level level ) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);  //the yard
		Painter.fill(level, this, 2, Terrain.WATER);  //the moat
		Painter.fill(level, this, 3, Terrain.WALL);   //the keep's walls
		Painter.fill(level, this, 4, Terrain.EMPTY_SP); //its hall

		for (Door door : connected.values()) door.set(Door.Type.REGULAR);

		int cx = (left + right) / 2, cy = (top + bottom) / 2;
		gate(level, new Point(cx, top + 2), new Point(cx, top + 3), 1, 0);
		gate(level, new Point(cx, bottom - 2), new Point(cx, bottom - 3), 1, 0);
		gate(level, new Point(left + 2, cy), new Point(left + 3, cy), 0, 1);
		gate(level, new Point(right - 2, cy), new Point(right - 3, cy), 0, 1);

		//statues in the corners of the hall, when it is big enough to walk around them
		if (width() - 8 >= 5 && height() - 8 >= 5){
			Painter.set(level, left + 4, top + 4, Terrain.STATUE_SP);
			Painter.set(level, right - 4, top + 4, Terrain.STATUE_SP);
			Painter.set(level, left + 4, bottom - 4, Terrain.STATUE_SP);
			Painter.set(level, right - 4, bottom - 4, Terrain.STATUE_SP);
		}

		//the vault the dwarves who fled Rodney sealed with frost, in the middle of the hall
		DwarfVault.place(level, level.pointToCell(new Point(cx, cy)));
	}

	//a bridge over the moat and an opening in the keep's wall, with a lamp on each side of it
	private static void gate( Level level, Point bridge, Point opening, int dx, int dy ){
		Painter.set(level, bridge, Terrain.EMPTY_SP);
		Painter.set(level, opening, Terrain.EMPTY_SP);
		Painter.set(level, opening.x + dx, opening.y + dy, Terrain.WALL_DECO);
		Painter.set(level, opening.x - dx, opening.y - dy, Terrain.WALL_DECO);
	}

	//the moat stays a moat and the hall stays clean
	@Override
	public boolean canPlaceWater( Point p ) {
		return false;
	}

	@Override
	public boolean canPlaceGrass( Point p ) {
		return inYard(p);
	}

	@Override
	public boolean canPlaceTrap( Point p ) {
		return super.canPlaceTrap(p) && inYard(p);
	}

	private boolean inYard( Point p ){
		return p.x == left + 1 || p.x == right - 1 || p.y == top + 1 || p.y == bottom - 1;
	}
}
