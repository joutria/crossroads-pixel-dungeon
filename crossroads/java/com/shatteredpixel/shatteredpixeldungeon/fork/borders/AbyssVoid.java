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

package com.shatteredpixel.shatteredpixeldungeon.fork.borders;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

import java.util.Arrays;

/**
 * The Abyss has no walls: its floor breaks off over the void (Jose, Jan 1 2027: "I like the idea of abyss not having walls").
 * Two layers: the floor's broken edge, over the walls' own pictures; and the void's smoke, over the fog of war, on every cell that is a
 * wall or that the hero doesn't know yet. An unknown room and a known wall look the same, so the void never gives the map away.
 */
public class AbyssVoid {

	private static final int SIZE = DungeonTilemap.SIZE;
	//the smoke goes on past the floor's edge, as far as a screen shows
	static final int MARGIN = 14;

	public static boolean here(){
		return Borders.here() == Borders.Look.ABYSS;
	}

	//a bookshelf can be read and burnt, so it is still there to see
	static boolean gone( int tile ){
		return tile == Terrain.WALL || tile == Terrain.WALL_DECO || tile == Terrain.SECRET_DOOR;
	}

	//GameScene: the first of the layers over the floor
	public static Group edge( Group customTiles ){
		if (here()) customTiles.add(new Edge());
		return customTiles;
	}

	//GameScene: right over the fog of war
	public static Gizmo smoke(){
		return here() ? new Smoke() : new Group();
	}

	//+1 floor above, +2 left, +4 right, +8 below: the rows of abyss_rim.png; -1 where there is floor
	static int rim( int[] map, int w, int cell ){
		if (!gone(map[cell])) return -1;
		int mask = 0;
		if (cell >= w && !gone(map[cell - w])) mask += 1;
		if (cell % w > 0 && !gone(map[cell - 1])) mask += 2;
		if (cell % w < w - 1 && !gone(map[cell + 1])) mask += 4;
		if (cell + w < map.length && !gone(map[cell + w])) mask += 8;
		return mask * 16 + cell % w % 16;
	}

	static boolean smokes( Level l, int cell ){
		return gone(l.map[cell]) || !(l.visited[cell] || l.mapped[cell] || l.heroFOV[cell]);
	}

	private static class Edge extends Tilemap {

		private final Level level = Dungeon.level;

		Edge(){
			super(Borders.Look.ABYSS.file("_rim"), new TextureFilm(Borders.Look.ABYSS.file("_rim"), SIZE, SIZE));
			int[] d = new int[level.length()];
			for (int i = 0; i < d.length; i++) d[i] = rim(level.map, level.width(), i);
			map(d, level.width());
		}

		//a door found or a wall broken changes the edge
		@Override
		public void update(){
			super.update();
			boolean changed = false;
			for (int i = 0; i < data.length; i++){
				int v = rim(level.map, mapWidth, i);
				if (v != data[i]){
					data[i] = v;
					changed = true;
				}
			}
			if (changed) updateMap();
		}
	}

	private static class Smoke extends Tilemap {

		private final Level level = Dungeon.level;

		Smoke(){
			super(Borders.Look.ABYSS.file("_void"), new TextureFilm(Borders.Look.ABYSS.file("_void"), SIZE, SIZE));
			int w = level.width() + 2 * MARGIN, h = level.height() + 2 * MARGIN;
			int[] d = new int[w * h];
			Arrays.fill(d, -1);
			for (int i = 0; i < d.length; i++) d[i] = at(i % w, i / w);
			x = y = -MARGIN * SIZE;
			map(d, w);
		}

		private int at( int x, int y ){
			int lx = x - MARGIN, ly = y - MARGIN;
			boolean inside = lx >= 0 && ly >= 0 && lx < level.width() && ly < level.height();
			return !inside || smokes(level, lx + ly * level.width()) ? x % 16 + y % 16 * 16 : -1;
		}

		@Override
		public void update(){
			super.update();
			boolean changed = false;
			for (int ly = 0; ly < level.height(); ly++) for (int lx = 0; lx < level.width(); lx++){
				int i = lx + MARGIN + (ly + MARGIN) * mapWidth, v = at(lx + MARGIN, ly + MARGIN);
				if (v != data[i]){
					data[i] = v;
					changed = true;
				}
			}
			if (changed) updateMap();
		}

		//added to what is there: under it, walls and fog are black
		@Override
		public void draw(){
			Blending.setLightMode();
			super.draw();
			Blending.setNormalMode();
		}
	}
}
