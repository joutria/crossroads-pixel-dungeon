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

package com.shatteredpixel.shatteredpixeldungeon.fork.workshop;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

/** A hall of the toy factory, with a belt from one side to the other. */
public class BeltRoom extends StandardRoom {

	@Override
	public int minWidth(){
		return Math.max(super.minWidth(), 9);
	}

	@Override
	public int minHeight(){
		return Math.max(super.minHeight(), 7);
	}

	@Override
	public float[] sizeCatProbs(){
		return new float[]{ 2, 1, 0 };
	}

	@Override
	public boolean canMerge( Level l, Room other, Point p, int mergeTerrain ){
		return false;
	}

	@Override
	public boolean canPlaceItem( Point p, Level l ){
		return super.canPlaceItem(p, l) && p.y != row();
	}

	@Override
	public boolean canPlaceCharacter( Point p, Level l ){
		return super.canPlaceCharacter(p, l) && p.y != row();
	}

	private int row(){
		return (top + bottom) / 2;
	}

	@Override
	public void paint( Level level ){
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);
		int way = Random.Int(2) == 0 ? Belts.EAST : Belts.WEST, y = row();
		for (int x = left + 1; x < right; x++){
			int cell = x + y*level.width();
			level.map[cell] = Terrain.EMPTY_SP;
			Blob.seed(cell, way, Belts.class, level);
		}
		BeltTile tile = new BeltTile();
		tile.way = way;
		tile.setRect(left + 1, y, right - left - 1, 1);
		level.customTiles.add(tile);
		for (Door door : connected.values()) door.set(Door.Type.REGULAR);
	}
}
