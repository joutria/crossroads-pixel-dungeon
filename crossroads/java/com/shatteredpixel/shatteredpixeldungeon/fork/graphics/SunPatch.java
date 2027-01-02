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

package com.shatteredpixel.shatteredpixeldungeon.fork.graphics;

import java.util.Arrays;
import java.util.List;

/**
 * The sunlight that lands around one cell, as a small picture of how bright each pixel is, and never drawn:
 * {@link SunBeams} puts it on the screen. Three slanted shafts and the pool of light they leave on the floor.
 *
 * It knows where it is in the room (Jose, Jan 2 2027: "it still has to take into account the walls, view and depth"):
 *
 * - Depth: the game is seen from above and in front, so what is higher is drawn further up. A shaft comes from the back
 *   left: a pixel {@code u} above the shaft's foot is light {@code u/2} up in the air over the floor {@code u/2} further back.
 *   That tells what stands in front of the light and what behind it ({@link #on}).
 * - Walls: light only goes as far as a straight line from the foot gets, and dies out going up the wall it reaches.
 * - Close to a wall it is weaker, each shaft by where it lands ({@link #nearWall}).
 * - Chasms: a shaft doesn't land on one, and no light lies over it; the shafts that pass over it are still seen in the air.
 * - View: only the cells the hero sees are lit.
 * - Things in the sun cast their shadow away from it, to the front right, as long as they are tall.
 */
public class SunPatch {

	public static final int SIZE = 96, CELL = 16;
	//where in the picture the middle of its cell is
	static final int MX = 48, MY = 68;
	//cells on each side of the picture's cell that it touches
	static final int REACH = 4;
	//pixels to the right for each one down
	static final float SLANT = 0.5f;
	//steps of light, so that it looks drawn and not smoothed
	private static final float LEVELS = 24f;

	//the shafts: where they land from the middle of the cell, half their width, and their strength
	private static final float[][] SHAFTS = { {0, 2, 10, 0.42f}, {-15, -4, 7, 0.32f}, {14, 6, 4, 0.36f} };
	private static final float POOL = 0.4f;

	private final int width, height, cell, side;
	//the top left of the picture, in the floor's pixels
	public final int left, top;
	//light in the air and on the floor once the walls have stopped it
	final float[] shaft = new float[SIZE * SIZE], pool = new float[SIZE * SIZE];

	public SunPatch( int width, int height, int cell ){
		this.width = width;
		this.height = height;
		this.cell = cell;
		side = cell % 2 == 0 ? 1 : -1; //never two alike side by side
		left = cell % width * CELL + CELL / 2 - MX;
		top = cell / width * CELL + CELL / 2 - MY;
	}

	//works out what the walls let through, and that there is no floor to light in a chasm: again only when one of them changes
	public void walls( LightField rays, boolean[] solid, boolean[] pit ){
		Arrays.fill(shaft, 0);
		Arrays.fill(pool, 0);
		float cx = (left + MX) / (float) CELL, cy = (top + MY) / (float) CELL;
		for (float[] s : SHAFTS){
			float footX = MX + side * s[0], footY = MY + s[1];
			float fx = (left + footX) / CELL, fy = (top + footY) / CELL;
			//a shaft that would land in a wall or past it isn't there
			if (blocked(solid, fx, fy) || pit[(int) fy * width + (int) fx] || !rays.clear(cx, cy, fx, fy)) continue;
			float strength = s[3] * nearWall(solid, fx, fy);
			for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++){
				float a = shaftAt(x + 0.5f, y + 0.5f, footX, footY, s[2]);
				if (a > 0) shaft[y * SIZE + x] += strength * a * through(rays, solid, fx, fy, x, y);
			}
		}
		float strength = POOL * nearWall(solid, cx, cy);
		for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++){
			float dy = (y + 0.5f - MY) / 13f, dx = (x + 0.5f - MX - (y - MY) * SLANT) / 19f;
			float d = (float) Math.sqrt(dx * dx + dy * dy);
			if (d >= 1) continue;
			int c = ((top + y) >> 4) * width + ((left + x) >> 4);
			if (c >= 0 && c < pit.length && pit[c]) continue;
			pool[y * SIZE + x] = strength * (float) Math.pow(1 - d, 0.8) * through(rays, solid, cx, cy, x, y);
		}
	}

	//sunlight is weaker close to a wall (Jose, Jan 2 2027: "make the Sunbeam weaker if it's close to a wall"): NEAR_WALL of it
	//in a cell beside one, all of it from OPEN cells away. What stops it is what is in both lists
	static final float NEAR_WALL = 0.35f, OPEN = 2.5f;

	static float nearWall( boolean[] solid, boolean[] tall, int width, int x0, int y0, float x, float y ){
		float closest = OPEN * OPEN;
		int height = solid.length / width;
		for (int cy = y0 - 2; cy <= y0 + 2; cy++) for (int cx = x0 - 2; cx <= x0 + 2; cx++){
			if (cx >= 0 && cy >= 0 && cx < width && cy < height && !(solid[cy * width + cx] && tall[cy * width + cx])) continue;
			float dx = Math.max(0, Math.max(cx - x, x - cx - 1)), dy = Math.max(0, Math.max(cy - y, y - cy - 1));
			closest = Math.min(closest, dx * dx + dy * dy);
		}
		float open = Math.max(0, Math.min(1, ((float) Math.sqrt(closest) - 0.5f) / (OPEN - 0.5f)));
		return NEAR_WALL + (1 - NEAR_WALL) * open;
	}

	private float nearWall( boolean[] solid, float x, float y ){
		return nearWall(solid, solid, width, (int) x, (int) y, x, y);
	}

	//thin where it comes in, a little wider at the floor; it fades in from above and ends round at the floor
	private static float shaftAt( float x, float y, float footX, float footY, float half ){
		float up = footY - y;
		if (up > 52 || up < -5) return 0;
		float wide = half * (up > 0 ? 1f - 0.3f * up / 52 : 1f);
		float across = Math.abs(x - footX + up * SLANT) / wide;
		float down = up > 0 ? Math.min(1, (float) Math.pow((52 - up) / 36, 1.3)) : 1 + up / 5;
		if (up < 0) across = (float) Math.hypot(across, up / 5);
		if (across >= 1 || down <= 0) return 0;
		return down * (across < 0.55f ? 1 : (1 - across) / 0.45f);
	}

	//how much gets from a point of the floor, in cells, to a pixel
	private float through( LightField rays, boolean[] solid, float fx, float fy, int x, int y ){
		float px = (left + x + 0.5f) / CELL, py = (top + y + 0.5f) / CELL;
		if (px < 0 || py < 0 || px >= width || py >= height || !rays.clear(fx, fy, px, py)) return 0;
		if (!blocked(solid, px, py)) return 1;
		//the face of the wall it reaches: less and less going up, and only if the wall's face looks this way
		if (!LightField.facing(fy, (int) py, true)) return 0;
		return Math.min(1, (py - (int) py) * 1.3f);
	}

	private boolean blocked( boolean[] solid, float x, float y ){
		if (x < 0 || y < 0 || x >= width || y >= height) return true;
		return solid[(int) y * width + (int) x];
	}

	//the floor, in cells from the top, over which the light of a pixel of a shaft hangs
	private float floorUnder( int y ){
		float up = Math.max(0, MY - (y + 0.5f));
		return (top + MY - up / 2) / CELL;
	}

	/**
	 * The picture now, 0 to 1: what the hero sees (1 a cell in sight, 0 one out of it, for the cells of the floor) less the
	 * shadows of things.
	 */
	public void light( float[] seen, List<LightField.Occluder> things, float[] out ){
		for (int y = 0; y < SIZE; y++){
			int row = (top + y) >> 4;
			for (int x = 0; x < SIZE; x++){
				int i = y * SIZE + x;
				out[i] = 0;
				if (shaft[i] == 0 && pool[i] == 0) continue;
				float sees = seen[row * width + ((left + x) >> 4)];
				if (sees <= 0) continue;
				float gx = (left + x + 0.5f) / CELL, gy = (top + y + 0.5f) / CELL;
				float a = pool[i];
				if (a > 0) a *= sun(things, gx, gy, 0);
				if (shaft[i] > 0){
					float floor = Math.min(gy + 9, floorUnder(y));
					a += shaft[i] * sun(things, gx, floor, Math.max(0, floor - gy));
				}
				out[i] = Math.round(Math.min(1, a * sees) * LEVELS) / LEVELS;
			}
		}
	}

	//how much sun gets to a point over the floor, in cells: the way to the sun goes one cell back and one to the left for
	//each one up, and a thing stops it as far up as it is tall
	static float sun( List<LightField.Occluder> things, float x, float y, float up ){
		float light = 1;
		for (int i = 0; i < things.size(); i++){
			LightField.Occluder o = things.get(i);
			float tall = o.height - up;
			if (tall <= 0) continue;
			float dx = x - o.x, dy = y - o.y;
			//the closest the way to the sun passes to it
			float s = Math.max(0, Math.min(tall, (dx + dy) / 2));
			dx -= s;
			dy -= s;
			float d = (float) Math.sqrt(dx * dx + dy * dy) / o.radius;
			if (d >= 1.2f) continue;
			light *= 1 - o.strength * (d < 0.7f ? 1 : (1.2f - d) / 0.5f);
		}
		return light;
	}

	/**
	 * The light on something whose picture has its middle at (x, y) and stands at feet, all in the floor's pixels: what
	 * is on the floor at its feet, and the shafts that pass in front of it. A shaft that passes behind it gives it nothing.
	 */
	public float on( float x, float y, float feet ){
		float a = at(pool, x, feet);
		int py = (int) Math.floor(y) - top;
		if (py >= 0 && py < SIZE && feet / CELL <= floorUnder(py) + 0.35f) a += at(shaft, x, y);
		return Math.min(1, a);
	}

	private float at( float[] picture, float x, float y ){
		int px = (int) Math.floor(x) - left, py = (int) Math.floor(y) - top;
		return px < 0 || py < 0 || px >= SIZE || py >= SIZE ? 0 : picture[py * SIZE + px];
	}

	//for checks: the light the walls let through at a point of the floor, in cells
	public float raw( float x, float y ){
		return at(shaft, x * CELL, y * CELL) + at(pool, x * CELL, y * CELL);
	}
}
